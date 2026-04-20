<template>
  <div class="author-profile">
    <!-- 加载动画 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="3" animated >
        <template #template>
          <el-skeleton-item variant="image" style="height: 500px" />
          <div style="padding: 14px">
            <el-skeleton-item variant="h3" style="width: 50%" />
            <div style="margin: 16px 0">
              <el-skeleton-item variant="text" style="width: 30%" />
              <el-skeleton-item variant="text" style="width: 40%" />
            </div>
            <el-skeleton-item variant="text" style="width: 80%" />
            <el-skeleton-item variant="text" style="width: 70%" />
          </div>
        </template>
      </el-skeleton>
    </div>
    <div v-else>
      <!-- 作者卡片 -->
      <div class="author-card">
        <!-- 返回按钮 -->
        <el-button
            @click="router.push('/community')"
            class="back-btn"

            icon="el-icon-arrow-left"
            circle
        >
          返回
        </el-button>
        <!-- 封面区域 -->
        <div class="author-cover" :style="{ backgroundImage: `url(${fm})` }"></div>

        <!-- 头像区域 -->
        <div class="author-avatar-container">
          <img
              :src="authorData.avatar ? getFileUrl(authorData.avatar) : defaultAvatar"
              class="author-avatar"
              @click.stop
          >
        </div>

        <!-- 详细信息 -->
        <div class="author-details">
          <h2 class="author-name">{{ authorData.nickname }}</h2>

          <!-- 统计信息 -->
          <div class="stats-grid">
            <div class="stat-item">
              <div class="stat-number">{{ authorArticles.length }}</div>
              <div class="stat-label">文章</div>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <div class="stat-number">{{ totalViews }}</div>
              <div class="stat-label">收藏</div>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <div class="stat-number">{{ totalLikes }}</div>
              <div class="stat-label">点赞</div>
            </div>
          </div>

          <!-- 简介 -->
          <div class="author-bio">
            <el-icon><InfoFilled /></el-icon>
            <p>{{ authorData.bio || '该作者暂时没有留下简介' }}</p>
          </div>

          <!-- 操作按钮 -->
          <div class="action-buttons">

            <el-button class="message-btn" @click="logout">
              <el-icon style="padding-bottom: 5px;color: white"><SwitchButton /></el-icon>
              退出登录
            </el-button>
          </div>
        </div>
      </div>

      <!-- 文章列表 -->
      <div class="article-list">
        <h3>文章列表</h3>
        <ArticleList
            :articles="authorArticles"
            :disable-avatar-click="true"
            @article-deleted="loadAuthorData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { getAuthorArticles } from '@/api/article';
import { InfoFilled, Plus, ChatDotRound } from '@element-plus/icons-vue';
import ArticleList from '@/components/ArticleList.vue';
// import defaultAvatar from '@/assets/default-avatar.jpg';
const defaultAvatar = '/logo.png';
import fm from '@/assets/cover_personal.png';
import { ElMessage } from 'element-plus'
import axios from '@/utils/axios.js';
import { watch } from 'vue' // 新增 watch

import { emitter } from "@/utils/eventBus.js";
import { getFileUrl } from '@/utils/filePath.js';
import { openLoginDialog } from '@/utils/authDialog';
const loading = ref(true);
const route = useRoute();
const router = useRouter();
const authorId = ref(route.params.id) // 改为响应式
const authorData = ref({});
const authorArticles = ref([]);
const totalViews = computed(() => authorArticles.value.reduce((sum, a) => sum + a.collection, 0));
const totalLikes = computed(() => authorArticles.value.reduce((sum, a) => sum + a.likeCount, 0));

// 新增统一数据加载方法
const loadAuthorData = async () => {
  loading.value = true;
  try {
    const res = await getAuthorArticles(authorId.value, Date.now());

    // 更新作者信息
    if (res.length) {
      const first = res[0];
      authorData.value = {
        avatar: first.author?.avatar ? getFileUrl(first.author.avatar) : defaultAvatar,
        nickname: first.author?.nickname || '匿名作者',
        bio: first.author?.bio || ''
      };
    }

    // 直接赋值保持响应性
    authorArticles.value = res.map(article => ({
      id: article.id,
      title: article.title,
      views: article.views,
      content: article.content || '无内容',
      tags: article.tags,
      media: article.media,
      isLiked: article.isLiked || false,
      likeCount: article.likeCount || 0,
      commentCount: article.commentCount || 0,
      collection: article.collection || 0,
      isCollected: article.isCollected || false,
      author: {
        id: article.author.id,
        avatar: article.author.avatar ? getFileUrl(article.author.avatar) : defaultAvatar,
        nickname: article.author.nickname
      },
      createdAt: article.createdAt
    }));

    requestAnimationFrame(() => {
      // 平滑滚动到顶部
      window.scrollTo({
        top: 500,
        behavior: 'smooth'
      });
    });

  } catch (error) {
    ElMessage.error('加载文章失败: ' + (error.response?.data?.message || '服务器错误'));
  } finally {
    loading.value = false;
  }
};

// 初始化加载
onMounted(loadAuthorData);
// 新增路由参数监听
watch(() => route.params.id, (newId) => {
  authorId.value = newId;
  loadAuthorData();
});

const logout = () => {
  axios.post('/api/auth/logout', {}, {
    headers: {
      'Authorization': `Bearer ${sessionStorage.getItem('token')}`
    },
    params: {
      isLogout: true
    }
  }).then(() => {
    // 清除前端存储的 token 和用户信息
    sessionStorage.removeItem('token');
    sessionStorage.removeItem('userId');
    ElMessage.success('退出登录成功');
    sessionStorage.clear();
    // 跳转后延迟500ms刷新
    router.push('/').then(() => {
      setTimeout(() => {
        window.location.reload();
      }, 500);
    });
  }).catch((error) => {
    // 这里根据后端返回的错误信息进一步判断处理
    if (error.response?.data?.message.includes('过期')) {
      ElMessage.error('Token已过期，请重新登录');
    } else {
      ElMessage.error('身份认证已过期！：' + (error.response?.data?.message || '重新登录'));
    }
    openLoginDialog();
  });
};


onMounted(() => {
  loadAuthorData();

  // 监听文章刷新事件
  emitter.on('refresh-author-articles', (articleId) => {
    // 延迟加载以确保后端数据已更新
    setTimeout(() => {
      loadAuthorData();
    }, 300);
  });
});

onBeforeUnmount(() => {
  emitter.off('refresh-author-articles');
});
</script>

<style scoped>
/* 保持原有布局结构 */
.author-profile {
  width: 740px;
  margin: 0 auto;
  padding: 0;
  min-height: 100vh;
  transition: all 0.3s ease;
  animation: page-enter 0.6s cubic-bezier(0.22, 0.61, 0.36, 1);
}
@keyframes page-enter {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.back-btn {
  margin-bottom: -30px;
}

/* 作者卡片样式 */
.author-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
  overflow: hidden;
  position: relative;
  transition: transform 0.3s ease;
  animation: card-enter 0.8s 0.2s cubic-bezier(0.22, 0.61, 0.36, 1) both;
}

.author-card:hover {
  transform: translateY(-5px);
}
@keyframes card-enter {
  from {
    opacity: 0;
    transform: translateY(40px) scale(0.98);
  }
}
/* 封面优化 */
.author-cover {
  height: 350px;
  background-size: cover;
  position: relative;
  width: 100%;
  &::after {
    content: '';
    position: absolute;
    inset: 0;
    background: linear-gradient(180deg, rgba(239, 228, 228, 0.2) 0%, transparent 100%);
  }
}

/* 返回按钮样式 */
/* 修改返回按钮样式 */
.back-btn {
  position: fixed;
  top: 20px;
  left: 20px;
  z-index: 1000;
  backdrop-filter: blur(4px);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  width: 60px;
  height: 40px;
  font-size: 18px;
}

.back-btn:hover {
  transform: scale(1.05) rotate(-5deg);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.3);
}

/* 头像区域改造 */
.author-avatar-container {
  position: relative;
  width: 80px;
  height: 80px;
  margin: -60px auto 25px;
  z-index: 2;
}

.author-avatar {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  border: 4px solid white;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: default;
}

.author-avatar:hover {
  transform: scale(1.05) rotate(3deg);
  box-shadow: 0 12px 25px rgba(0, 0, 0, 0.15);
}

/* 详细信息优化 */
.author-details {
  text-align: center;
  transition: all 0.3s ease;
}

.author-name {
  font-size: 18px;
  color: #333;
  font-weight: 600;
  letter-spacing: 0.5px;
  transition: color 0.3s ease;
}

.author-name:hover {
  color: #409eff;
}

.stats-grid {
  display: inline-grid;
  grid-template-columns: repeat(5, auto);
  align-items: center;
  gap: 24px;
  background: #f8f9fa;
  border-radius: 12px;
  padding: 0px 42px;
  margin-bottom: 14px;
  transition: all 0.3s ease;
}

.stats-grid:hover {
  background: #f0f2f5;
  transform: translateY(-2px);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-number {
  font-size: 15px;
  font-weight: 700;
  color: #2c3e50;
  line-height: 1.2;
  transition: color 0.3s ease;
}

.stat-number:hover {
  color: #409eff;
}

.stat-label {
  font-size: 12px;
  color: #7f8c8d;
  letter-spacing: 0.5px;
}

.stat-divider {
  width: 1px;
  height: 32px;
  background: #e0e0e0;
}

.author-bio {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  max-width: 600px;
  margin: 0 auto 32px;
  padding: 6px;
  background: #f8f9fa;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.author-bio:hover {
  background: #f0f2f5;
  transform: translateY(-2px);
}

.el-icon {
  color: #409eff;
  margin-top: 3px;
  transition: color 0.3s ease;
}

.author-bio:hover .el-icon {
  color: #337ecc;
}

.author-bio p {
  margin: 0;
  color: #666;
  line-height: 1.6;
  transition: color 0.3s ease;
}

.author-bio:hover p {
  color: #409eff;
}

.action-buttons {
  display: flex;
  justify-content: right;
  gap: 20px;
  margin-bottom: 14px;
  padding: 12px 32px;
}



.message-btn {
  padding: 12px 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, rgba(243, 192, 167, 0.98), #ee8c60);
  transition: all 0.3s ease;
  color: white;
}

.message-btn:hover {
  background: linear-gradient(135deg, rgba(243, 172, 123, 0.98), #ee400b);
  color: white;
  transform: translateY(-2px);
}

.el-icon {
  margin-right: 8px;
  transition: transform 0.3s ease;
}

.message-btn:hover .el-icon {
  transform: scale(1.1);
}

/* 文章列表样式 */
.article-list {
  margin-top: 30px;
  transition: all 0.3s ease;
}

.article-list h3 {
  font-size: 24px;
  color: #333;
  margin-bottom: 20px;
  transition: color 0.3s ease;
}

.article-list h3:hover {
  color: #409eff;
}

/* 响应式设计 - 移动端 iOS 风格（2026 规范） */
@media (max-width: 768px) {
  .author-profile {
    width: 100%;
    padding-left: max(16px, env(safe-area-inset-left));
    padding-right: max(16px, env(safe-area-inset-right));
    padding-bottom: max(24px, env(safe-area-inset-bottom));
  }

  .back-btn {
    top: max(12px, env(safe-area-inset-top));
    left: max(16px, env(safe-area-inset-left));
    transition: transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1), box-shadow 0.3s ease;
  }

  .back-btn:active {
    transform: scale(0.95);
  }

  .author-cover {
    height: 280px;
    border-radius: 0 0 24px 24px;
  }

  .author-card {
    border-radius: 24px;
    border: none;
    box-shadow: 0 8px 24px -4px rgba(16, 185, 129, 0.15), 0 4px 12px -2px rgba(0, 0, 0, 0.06), inset 0 1px 0 0 rgba(255, 255, 255, 0.5);
    margin: 0 max(16px, env(safe-area-inset-left));
    margin-top: -20px;
    padding: 20px 16px;
    background: rgba(255, 255, 255, 0.9);
    backdrop-filter: blur(12px);
    -webkit-backdrop-filter: blur(12px);
  }

  .author-avatar-container {
    width: 64px;
    height: 64px;
    margin: -48px auto 20px;
  }

  .author-avatar {
    border-radius: 50%;
    box-shadow: 0 8px 24px -4px rgba(16, 185, 129, 0.2);
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
    padding: 16px;
    margin-bottom: 16px;
    border-radius: 20px;
    border: none;
    background: rgba(240, 253, 244, 0.6);
    box-shadow: 0 2px 12px -2px rgba(16, 185, 129, 0.1), inset 0 1px 0 0 rgba(255, 255, 255, 0.5);
    transition: transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  }

  .stats-grid:hover {
    transform: none;
  }

  .stat-item {
    padding: 8px;
    border-radius: 16px;
    background: rgba(255, 255, 255, 0.7);
    box-shadow: 0 1px 4px rgba(16, 185, 129, 0.06);
  }

  .stat-divider {
    display: none;
  }

  .author-bio {
    border-radius: 20px;
    padding: 14px 16px;
    margin-bottom: 24px;
    border: none;
    background: rgba(240, 253, 244, 0.5);
    box-shadow: 0 2px 8px -2px rgba(16, 185, 129, 0.08), inset 0 1px 0 0 rgba(255, 255, 255, 0.4);
  }

  .author-bio:hover {
    transform: none;
  }

  .action-buttons {
    padding: 0 0 16px;
    justify-content: center;
  }

  .message-btn {
    border-radius: 20px;
    padding: 14px 28px;
    transition: transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1), box-shadow 0.3s ease;
  }

  .message-btn:active {
    transform: scale(0.96);
  }

  .article-list {
    margin-top: 24px;
    padding-left: max(16px, env(safe-area-inset-left));
    padding-right: max(16px, env(safe-area-inset-right));
  }

  .article-list h3 {
    font-size: 1.25rem;
    margin-bottom: 16px;
  }
  
  .author-profile {
    padding-top: max(12px, env(safe-area-inset-top));
  }
}
/* 添加骨架屏加载动画 */
@keyframes shimmer {
  100% {
    transform: translateX(100%);
  }
}

.loading-container {
  position: relative;
  overflow: hidden;
}

.loading-container::after {
  content: '';
  position: absolute;
  inset: 0;
  transform: translateX(-100%);
  background: linear-gradient(
      90deg,
      transparent,
      rgba(255, 255, 255, 0.6),
      transparent
  );
  animation: shimmer 1.5s infinite;
}
</style>