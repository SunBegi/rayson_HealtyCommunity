<template>
  <div class="author-profile">
    <!-- 加载动画 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="3" animated >
        <template #template>
          <el-skeleton-item variant="image" style="height: 300px" />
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
            @click="router.back()"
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
              :src="authorData.avatar || defaultAvatar"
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
              <div class="stat-number">{{ totalFollowers }}</div>
              <div class="stat-label">粉丝</div>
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

          <!-- 操作按钮 - 只在不是当前用户时显示 -->
          <div v-if="!isCurrentUser" class="action-buttons">
            <el-button 
              :type="isFollowing ? 'default' : 'primary'" 
              :loading="followLoading"
              :class="isFollowing ? 'unfollow-btn' : 'follow-btn'" 
              @click="followAuthor"
            >
              <el-icon v-if="!followLoading && !isFollowing" style="color: white;padding-bottom: 5px" size="17">
                <Plus />
              </el-icon>
              {{ isFollowing ? '已关注（取消关注）' : '关注' }}
            </el-button>
            <el-button class="message-btn" @click="goToDirectMessage">
              <el-icon style="padding-bottom: 5px"><ChatDotRound /></el-icon>
              私信
            </el-button>
          </div>
        </div>
      </div>

      <!-- 文章列表 -->
      <div id="articles-container" class="article-list">
        <h3>文章列表</h3>
        <ArticleList :articles="authorArticles" :disable-avatar-click="true" :disable-interactions="true"/>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { getAuthorArticles, articleApi } from '@/api/article';
import { InfoFilled, Plus, ChatDotRound } from '@element-plus/icons-vue';
import { emitter } from '@/utils/eventBus.js';
import ArticleList from '@/components/ArticleList.vue';
import defaultAvatar from '@/assets/default-avatar.jpg';
import fm from '@/assets/article_2.png';
import { ElMessage } from 'element-plus'

const props = defineProps({
  disableAvatarClick: {
    type: Boolean,
    default: false
  }
})
// 原有业务逻辑保持不变
const loading = ref(true);
const route = useRoute();
const router = useRouter();
const authorId = route.params.id;

const authorData = ref({});
const authorArticles = ref([]);
const showAvatarModal = ref(false);
const isFollowing = ref(false);
const followLoading = ref(false);

// 当前用户信息
const currentUser = ref(null);

const totalFollowers = computed(() => {
  // 获取作者的粉丝数，从第一篇文章的作者信息中获取
  if (authorArticles.value.length > 0 && authorArticles.value[0].author) {
    return authorArticles.value[0].author.followerCount || 0;
  }
  return 0;
});
const totalLikes = computed(() => authorArticles.value.reduce((sum, a) => sum + a.likeCount, 0));

// 判断是否是当前用户自己的页面
const isCurrentUser = computed(() => {
  return currentUser.value && currentUser.value.id === parseInt(authorId);
});

onMounted(async () => {
  try {
    // 获取当前用户信息
    const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
    currentUser.value = userInfo;
    
    const res = await getAuthorArticles(authorId, Date.now());
    if (res.length) {
      const first = res[0];
      authorData.value = {
        avatar: first.author?.avatar || defaultAvatar,
        nickname: first.author?.nickname || '匿名作者',
        bio: first.author?.bio || ''
      };
      // 初始化是否已关注（来自后端）
      isFollowing.value = !!first.isFollowed;
    }
    authorArticles.value = res.map(article => ({
      id: article.id,
      title: article.title,
      content: article.content,
      views: article.views,
      viewCount: article.viewCount || 0,
      isLiked: article.isLiked || false,
      likeCount: article.likeCount || 0,
      commentCount: article.commentCount || 0,
      collection: article.collection || 0,
      isCollected: article.isCollected || false ,
      tags: article.tags,
      media: article.media,
      author: {
        id: article.author.id,
        avatar: article.author.avatar,
        nickname: article.author.nickname,
        followerCount: article.author.followerCount || 0
      },
      createdAt: article.createdAt
    }));

    // 等待DOM渲染完成后滚动到页面顶部
    await nextTick();
    setTimeout(() => {
      window.scrollTo({ 
        top: 0, 
        behavior: 'smooth' 
      });
    }, 100);
  } finally {
    loading.value = false;
    // 移除原有的setTimeout滚动逻辑
  }
});

// 简化登录检查方法
const checkLogin = () => {
  if (!sessionStorage.getItem('token')) {
    ElMessage.warning('请先登录后再发送私信')
    router.push({
      path: '/login',
      query: { redirect: route.fullPath } // 携带当前路径用于登录后跳回
    })
    return false
  }
  return true
}

// 跳转到私信页面
const goToDirectMessage = () => {
  if (!checkLogin()) {
    return;
  }
  router.push(`/directMessage?id=${authorId}`);
};

// 关注作者功能
const followAuthor = async () => {
  if (!checkLogin()) return;
  
  try {
    followLoading.value = true;
    const response = await articleApi.followAuthor(authorId);
    
    // 修复：检查 response.data.success 而不是 response.success
    if (response.data && response.success) {
      // 切换关注状态
      isFollowing.value = !isFollowing.value;
      
      // 更新粉丝数
      if (authorArticles.value.length > 0 && authorArticles.value[0].author) {
        const currentFollowers = authorArticles.value[0].author.followerCount || 0;
        authorArticles.value[0].author.followerCount = isFollowing.value 
          ? currentFollowers + 1 
          : Math.max(0, currentFollowers - 1);
      }
      
      ElMessage.success(isFollowing.value ? '关注成功' : '取消关注成功');

      // 注意：后端通过MQ异步落库，立即刷新会拿到旧值，导致按钮又跳回。
      // 这里采取"延迟校准"：延迟短暂时间再校准，且仅当服务端值与期望不一致时才覆盖本地。
      const expected = isFollowing.value;
      // 广播跨页面同步事件（文章详情、列表等）
      const delta = expected ? 1 : -1;
      emitter.emit('follow-changed', { authorId: Number(authorId), isFollowing: expected, delta });
      setTimeout(() => {
        refreshAuthorData({ soft: true, expected });
      }, 1500); // 增加延迟时间，确保MQ处理完成
    } else {
      ElMessage.error(response.data?.message || '操作失败');
    }
  } catch (error) {
    console.error('关注操作失败:', error);
    ElMessage.error('操作失败，请稍后重试');
  } finally {
    followLoading.value = false;
  }
}

// 重新拉取作者文章与关注状态
// options.soft = true 表示“软刷新”：仅校准 isFollowing，不替换文章列表，避免粉丝数被旧值覆盖
const refreshAuthorData = async (options = { soft: false, expected: undefined }) => {
  const res = await getAuthorArticles(authorId, Date.now());
  if (res.length) {
    const first = res[0];
    const serverIsFollowed = !!first.isFollowed;
    if (options.soft) {
      // 软刷新：只在与期望一致时校准 isFollowing，不替换列表，避免 UI 抖动
      if (options.expected === undefined || serverIsFollowed === options.expected) {
        isFollowing.value = serverIsFollowed;
      }
      return; // 提前返回，不用重建 authorArticles
    } else {
      isFollowing.value = serverIsFollowed;
    }
    authorArticles.value = res.map(article => ({
      id: article.id,
      title: article.title,
      content: article.content,
      views: article.views,
      viewCount: article.viewCount || 0,
      isLiked: article.isLiked || false,
      likeCount: article.likeCount || 0,
      commentCount: article.commentCount || 0,
      collection: article.collection || 0,
      isCollected: article.isCollected || false ,
      tags: article.tags,
      media: article.media,
      author: {
        id: article.author.id,
        avatar: article.author.avatar,
        nickname: article.author.nickname,
        followerCount: article.author.followerCount || 0
      },
      createdAt: article.createdAt
    }));
  }
}

const sendMessage = () => {
  if (!checkLogin()) return
  console.log('执行私信逻辑')
}

// 原有方法保持不变
const toggleAvatarModal = () => showAvatarModal.value = !showAvatarModal.value;

const isHome=() =>{
  return false
}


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
  justify-content: center;
  gap: 20px;
  margin-bottom: 14px;
}

.follow-btn {
  padding: 12px 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, #409eff, #337ecc);
  transition: all 0.3s ease;
}

.follow-btn:hover {
  background: linear-gradient(135deg, #337ecc, #409eff);
  transform: translateY(-2px);
}

/* 取消关注按钮：与关注按钮形成明显区分（灰边+文字色） */
.unfollow-btn {
  padding: 12px 32px;
  border-radius: 8px;
  background: #ffffff;
  color: #606266;
  border: 1px solid #dcdfe6;
  transition: all 0.3s ease;
}

.unfollow-btn:hover {
  color: #f56c6c;
  border-color: #f56c6c;
  background: #fff5f5;
  transform: translateY(-2px);
}

.message-btn {
  padding: 12px 32px;
  border-radius: 8px;
  border-color: #dcdfe6;
  color: #606266;
  transition: all 0.3s ease;
}

.message-btn:hover {
  border-color: #409eff;
  color: #409eff;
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

/* 响应式设计 */
@media (max-width: 768px) {
  .author-cover {
    height: 300px;
  }

  .author-avatar-container {
    width: 60px;
    height: 60px;
    margin: -40px auto 20px;
  }

  .stats-grid {
    grid-template-columns: 1fr;
    gap: 10px;
    padding: 10px;
  }

  .stat-divider {
    display: none;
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