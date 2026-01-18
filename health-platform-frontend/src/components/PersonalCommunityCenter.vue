<template>
  <div class="personal-community-center">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="5" animated />
    </div>

    <!-- 主要内容 -->
    <div v-else class="community-content">
      <!-- 我的文章 -->
      <div class="my-articles-section">
        <div class="section-header">
          <h3 class="section-title">
            <el-icon><Document /></el-icon>
            我的文章
          </h3>
          <div class="header-actions">
            <el-button @click="goToMyHomePage">
              <el-icon><HomeFilled /></el-icon>
              进入主页
            </el-button>
            <el-button type="primary" @click="goToCreateArticle">
              <el-icon><Plus /></el-icon>
              写文章
            </el-button>
          </div>
        </div>
        
        <div v-if="myArticles.length === 0" class="empty-state">
          <el-icon class="empty-icon"><Document /></el-icon>
          <p>还没有发布任何文章</p>
          <el-button type="primary" @click="goToCreateArticle">开始创作</el-button>
        </div>
        
        <div v-else class="articles-list">
          <div v-for="article in myArticles" :key="article.id" class="article-item">
            <div class="article-content">
              <h4 class="article-title" @click="viewArticle(article.id)">{{ article.title }}</h4>
              <p class="article-summary">{{ getPlainText(article.content)?.substring(0, 100) }}{{ getPlainText(article.content)?.length > 100 ? '...' : '' }}</p>
              <div class="article-meta">
                <span class="article-date">{{ formatDate(article.createdAt) }}</span>
                <div class="article-stats">
                  <span class="stat">
                    <el-icon><Star /></el-icon>
                    {{ article.likeCount || 0 }}
                  </span>
                  <span class="stat">
                    <el-icon><ChatDotRound /></el-icon>
                    {{ article.commentCount || 0 }}
                  </span>
                  <span class="stat">
                    <el-icon><Collection /></el-icon>
                    {{ article.collection || 0 }}
                  </span>
                </div>
              </div>
            </div>
            <div class="article-actions">
              <el-button size="small" @click="editArticle(article.id)">编辑</el-button>
              <el-button size="small" type="danger" @click="deleteArticle(article.id)">删除</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 我的收藏 -->
      <div class="my-collections-section">
        <div class="section-header">
          <h3 class="section-title">
            <el-icon><Collection /></el-icon>
            我的收藏
          </h3>
        </div>
        
        <div v-if="myCollections.length === 0" class="empty-state">
          <el-icon class="empty-icon"><Collection /></el-icon>
          <p>还没有收藏任何文章</p>
        </div>
        
        <div v-else class="collections-list">
          <div v-for="article in myCollections" :key="article.id" class="collection-item">
            <div class="collection-content">
              <h4 class="collection-title" @click="viewArticle(article.id)">{{ article.title }}</h4>
              <p class="collection-author">作者：{{ article.author?.nickname || '匿名用户' }}</p>
              <p class="collection-summary">{{ getPlainText(article.content)?.substring(0, 80) }}{{ getPlainText(article.content)?.length > 80 ? '...' : '' }}</p>
              <div class="collection-meta">
                <span class="collection-date">{{ formatDate(article.createdAt) }}</span>
                <div class="collection-stats">
                  <span class="stat">
                    <el-icon><Star /></el-icon>
                    {{ article.likeCount || 0 }}
                  </span>
                  <span class="stat">
                    <el-icon><ChatDotRound /></el-icon>
                    {{ article.commentCount || 0 }}
                  </span>
                  <span class="stat">
                    <el-icon><Collection /></el-icon>
                    {{ article.collection || 0 }}
                  </span>
                </div>
              </div>
            </div>
            <div class="collection-actions">
              <el-button size="small" type="primary" @click="viewArticle(article.id)">查看详细</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 我关注的用户 -->
      <div class="following-section">
        <div class="section-header">
          <h3 class="section-title">
            <el-icon><User /></el-icon>
            我关注的用户
          </h3>
        </div>
        
        <div v-if="followingUsers.length === 0" class="empty-state">
          <el-icon class="empty-icon"><User /></el-icon>
          <p>还没有关注任何用户</p>
        </div>
        
        <div v-else class="following-list">
          <div v-for="user in followingUsers" :key="user.id" class="following-item">
            <div 
              class="user-avatar" 
              @click="goToUserProfile(user.id)" 
              style="cursor: pointer;"
              :title="`进入${user.nickname}的主页`"
            >
              <img :src="user.avatar ? getFileUrl(user.avatar) : defaultAvatar" :alt="user.nickname" />
            </div>
            <div class="user-info">
              <h4 
                class="user-name" 
                @click="goToUserProfile(user.id)" 
                style="cursor: pointer;"
                :title="`进入${user.nickname}的主页`"
              >{{ user.nickname }}</h4>
              <div class="user-stats">
                <span>{{ user.articleCount || 0 }} 文章</span>
                <span>{{ user.followerCount || 0 }} 粉丝</span>
              </div>
            </div>
            <div class="user-actions">
              <el-button 
                size="small" 
                :loading="unfollowLoading[user.id]"
                @click="unfollowUser(user.id)"
              >取消关注</el-button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- 编辑文章弹窗 -->
  <Teleport to="body">
    <el-dialog
      v-model="showEditDialog"
      title="编辑文章"
      width="800px"
      :before-close="closeEditDialog"
      append-to-body
      class="top-layer-dialog"
    >
    <el-form :model="editForm" label-width="80px">
      <el-form-item label="标题" required>
        <el-input
          v-model="editForm.title"
          placeholder="请输入文章标题"
          maxlength="100"
        />
      </el-form-item>
      
      <el-form-item label="内容" required>
        <el-input
          v-model="editForm.content"
          type="textarea"
          :rows="10"
          placeholder="请输入文章内容"
          maxlength="5000"
        />
      </el-form-item>
      
      <el-form-item label="标签">
        <el-select
          v-model="editForm.tags"
          multiple
          placeholder="请选择标签"
          style="width: 100%"
        >
          <el-option label="健康知识" value="健康知识" />
          <el-option label="日常生活" value="日常生活" />
          <el-option label="健身锻炼" value="健身锻炼" />
          <el-option label="营养饮食" value="营养饮食" />
          <el-option label="心理健康" value="心理健康" />
        </el-select>
      </el-form-item>
    </el-form>
    
    <template #footer>
      <span class="dialog-footer">
        <el-button @click="closeEditDialog">取消</el-button>
        <el-button type="primary" @click="saveEditArticle" :loading="saving">保存</el-button>
      </span>
    </template>
    </el-dialog>
  </Teleport>
</template>

<script setup>
import { ref, onMounted, computed, Teleport } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Document, Plus, Star, Collection, User, ChatDotRound, HomeFilled
} from '@element-plus/icons-vue';
import axios from '@/utils/axios.js';
// import defaultAvatar from '@/assets/default-avatar.jpg';
const defaultAvatar = '/logo.png';
import { articleApi } from '@/api/article.js';
import { emitter } from '@/utils/eventBus.js';
import { getFileUrl } from '@/utils/filePath.js';

const router = useRouter();

// 响应式数据
const loading = ref(true);
const myArticles = ref([]);
const myCollections = ref([]);
const followingUsers = ref([]);
const unfollowLoading = ref({}); // 用于跟踪每个用户的取消关注加载状态

// 编辑弹窗相关
const showEditDialog = ref(false);
const saving = ref(false);
const editForm = ref({
  id: null,
  title: '',
  content: '',
  tags: [],
  mainTag: ''
});

// 获取我的文章
const loadMyArticles = async () => {
  try {
    // 获取当前用户信息 - 修正存储键名
    const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
    const userId = userInfo.id;
    
    if (!userId) {
      console.error('用户ID获取失败，用户信息:', userInfo);
      return;
    }

    console.log('获取用户文章，用户ID:', userId);

    const response = await axios.get('/api/article/getAllArticles', {
      params: {
        page: 1,
        size: 10,
        sort: 'newest',
        authorId: userId  // 添加authorId参数，只获取当前用户的文章
      }
    });
    
    console.log('文章API响应:', response.data);
    
    if (response.content) {
      myArticles.value = response.content;
    }
  } catch (error) {
    console.error('获取我的文章失败:', error);
  }
};

// 获取我的收藏
const loadMyCollections = async () => {
  try {
    const token = sessionStorage.getItem('token');
    if (!token) {
      console.warn('未登录，无法获取收藏文章');
      myCollections.value = [];
      return;
    }

    // 获取较大数量的文章，然后过滤出收藏的文章
    const response = await axios.get('/api/article/getAllArticles', {
      params: {
        page: 1,
        size: 100, // 获取更多文章以确保能获取到所有收藏
        sort: 'newest'
      },
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });
    
    console.log('收藏文章API响应:', response);
    
    // 处理不同的返回格式
    // axios拦截器已经返回了response.data，所以response就是数据本身
    let articles = [];
    if (response?.content && Array.isArray(response.content)) {
      // 直接是Page格式：{content: [], ...}
      articles = response.content;
    } else if (response?.data?.content && Array.isArray(response.data.content)) {
      // Result<Page>格式：{success: true, data: {content: [], ...}}
      articles = response.data.content;
    } else if (Array.isArray(response)) {
      // 直接是数组
      articles = response;
    } else if (response?.data && Array.isArray(response.data)) {
      // Result格式：{success: true, data: [...]}
      articles = response.data;
    }
    
    // 过滤出收藏的文章（注意字段名是isCollected，不是isCollected === true）
    myCollections.value = articles.filter(article => article.isCollected === true);
    console.log('过滤后的收藏文章:', myCollections.value);
  } catch (error) {
    console.error('获取我的收藏失败:', error);
    myCollections.value = [];
  }
};

// 获取我关注的用户
const loadFollowingUsers = async () => {
  try {
    const token = sessionStorage.getItem('token');
    if (!token) {
      console.warn('未登录，无法获取关注用户');
      followingUsers.value = [];
      return;
    }

    // 获取当前用户信息
    const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
    const userId = userInfo.id;
    
    if (!userId) {
      console.error('用户ID获取失败');
      followingUsers.value = [];
      return;
    }

    // 通过获取所有文章，提取作者信息来获取关注的用户
    // 由于后端可能没有专门的关注列表API，这里使用临时方案
    const response = await axios.get('/api/article/getAllArticles', {
      params: {
        page: 1,
        size: 100,
        sort: 'newest'
      },
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });
    
    console.log('关注用户API响应:', response);
    
    // 处理不同的返回格式
    // axios拦截器已经返回了response.data，所以response就是数据本身
    let articles = [];
    if (response?.content && Array.isArray(response.content)) {
      // 直接是Page格式：{content: [], ...}
      articles = response.content;
    } else if (response?.data?.content && Array.isArray(response.data.content)) {
      // Result<Page>格式：{success: true, data: {content: [], ...}}
      articles = response.data.content;
    } else if (Array.isArray(response)) {
      // 直接是数组
      articles = response;
    } else if (response?.data && Array.isArray(response.data)) {
      // Result格式：{success: true, data: [...]}
      articles = response.data;
    }
    
    // 提取所有已关注的作者，去重
    const followedAuthorsMap = new Map();
    articles.forEach(article => {
      if (article.isFollowed === true && article.author) {
        const authorId = article.author.id;
        if (!followedAuthorsMap.has(authorId)) {
          followedAuthorsMap.set(authorId, {
            id: article.author.id,
            nickname: article.author.nickname || '匿名用户',
            avatar: article.author.avatar ? getFileUrl(article.author.avatar) : defaultAvatar,
            bio: article.author.bio || '暂无简介',
            articleCount: article.author.articleCount || 0,
            followerCount: article.author.followerCount || 0
          });
        }
      }
    });
    
    followingUsers.value = Array.from(followedAuthorsMap.values());
    console.log('提取的关注用户:', followingUsers.value);
  } catch (error) {
    console.error('获取关注用户失败:', error);
    followingUsers.value = [];
  }
};

// 初始化数据
const loadData = async () => {
  loading.value = true;
  try {
    await Promise.all([
      loadMyArticles(),
      loadMyCollections(),
      loadFollowingUsers()
    ]);
  } catch (error) {
    ElMessage.error('加载数据失败');
  } finally {
    loading.value = false;
  }
};

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return date.toLocaleDateString('zh-CN');
};

// 从HTML内容中提取纯文本（用于显示摘要）
const getPlainText = (htmlContent) => {
  if (!htmlContent) return '';
  
  // 如果是纯文本，直接返回
  if (!htmlContent.includes('<')) {
    return htmlContent.trim();
  }
  
  // 如果是HTML，创建一个临时DOM元素来提取纯文本
  const tempDiv = document.createElement('div');
  tempDiv.innerHTML = htmlContent;
  const plainText = tempDiv.textContent || tempDiv.innerText || '';
  
  // 清理多余的空白字符
  return plainText.replace(/\s+/g, ' ').trim();
};

// 查看文章
const viewArticle = (articleId) => {
  router.push(`/article/${articleId}`);
};

// 进入用户主页
const goToUserProfile = (userId) => {
  router.push({
    path: `/community/author/${userId}`,
    query: { from: 'personal' }
  });
};

// 编辑文章 - 使用弹窗编辑，而不是跳转页面
const editArticle = (articleId) => {
  // 找到要编辑的文章
  const article = myArticles.value.find(a => a.id === articleId);
  if (!article) {
    ElMessage.error('文章不存在');
    return;
  }
  
  // 打开编辑弹窗
  showEditDialog.value = true;
  editForm.value = {
    id: article.id,
    title: article.title,
    content: article.content,
    tags: article.tags || [],
    mainTag: article.mainTag || ''
  };
};

// 删除文章
const deleteArticle = async (articleId) => {
  try {
    await ElMessageBox.confirm('确定要删除这篇文章吗？', '确认删除', {
      type: 'warning'
    });
    
    // 获取当前用户信息 - 修正存储键名
    const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
    const userId = userInfo.id;
    
    if (!userId) {
      ElMessage.error('用户信息获取失败');
      return;
    }
    
    const response = await axios.delete(`/api/article/deleteArticle/${userId}/${articleId}`);
    
    // 检查响应格式：后端返回 {"code": 200, "message": "删除成功"} 或 {"error": "..."}
    if (response.data && (response.code === '200' || response.data.code === '200')) {
      ElMessage.success('删除成功');
      // 立即从列表中移除，避免等待重新加载
      myArticles.value = myArticles.value.filter(article => article.id !== articleId);
      // 重新加载文章列表以确保数据同步
      await loadMyArticles();
    } else if (response.data && response.data.error) {
      ElMessage.error(response.data.error || '删除失败');
    } else {
      ElMessage.error('删除失败');
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除文章失败:', error);
      const errorMessage = error.response?.data?.error || error.response?.data?.message || '删除失败';
      ElMessage.error(errorMessage);
    }
  }
};

// 取消收藏
const uncollectArticle = async (articleId) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏这篇文章吗？', '确认取消收藏', {
      type: 'warning'
    });
    
    const response = await axios.post(`/api/article/toggleCollect/${articleId}`);
    if (response.data.success) {
      ElMessage.success('取消收藏成功');
      await loadMyCollections(); // 重新加载收藏列表
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消收藏失败');
    }
  }
};

// 取消关注 - 参考作者主页的逻辑
const unfollowUser = async (userId) => {
  try {
    await ElMessageBox.confirm('确定要取消关注这个用户吗？', '确认取消关注', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    });
    
    // 设置加载状态
    unfollowLoading.value[userId] = true;
    
    // 使用 articleApi.followAuthor，与作者主页保持一致
    const response = await articleApi.followAuthor(userId);
    
    // 检查响应格式（参考作者主页的逻辑）
    if (response && response.success) {
      // 从列表中移除该用户
      followingUsers.value = followingUsers.value.filter(user => user.id !== userId);
      ElMessage.success('取消关注成功');
      
      // 广播跨页面同步事件（与作者主页保持一致）
      emitter.emit('follow-changed', { 
        authorId: userId, 
        isFollowing: false, 
        delta: -1 
      });
    } else {
      ElMessage.error(response?.data?.message || response?.message || '取消关注失败');
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消关注失败:', error);
      ElMessage.error('取消关注失败，请稍后重试');
    }
  } finally {
    unfollowLoading.value[userId] = false;
  }
};

// 进入我的主页
const goToMyHomePage = () => {
  // 获取当前用户ID
  const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
  const userId = userInfo.id;
  
  if (!userId) {
    ElMessage.error('用户信息获取失败');
    return;
  }
  
  // 跳转到用户主页
  router.push({
    path: `/community/author/${userId}`,
    query: { from: 'personal' }
  });
};

// 去写文章 - 提示前往社区动态
const goToCreateArticle = () => {
  ElMessageBox.confirm(
    '写文章功能在社区动态页面，是否前往社区动态？',
    '提示',
    {
      confirmButtonText: '前往社区动态',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(() => {
    router.push('/community');
  }).catch(() => {
    // 用户取消
  });
};

// 关闭编辑弹窗
const closeEditDialog = () => {
  showEditDialog.value = false;
  editForm.value = {
    id: null,
    title: '',
    content: '',
    tags: [],
    mainTag: ''
  };
};

// 保存编辑的文章
const saveEditArticle = async () => {
  if (!editForm.value.title || !editForm.value.content) {
    ElMessage.warning('请填写标题和内容');
    return;
  }

  saving.value = true;
  try {
    const updateData = {
      title: editForm.value.title,
      content: editForm.value.content,
      tags: editForm.value.tags,
      mainTag: editForm.value.mainTag
    };

    const response = await axios.put(`/api/article/updateArticle/${editForm.value.id}`, updateData);
    console.log("shuju:",response);
    console.error(response.code)
    // 检查响应格式：后端返回 {"code": 200, "message": "修改成功", "data": {...}}
    if (response.code === '200') {
      ElMessage.success('文章更新成功');
      
      // 立即更新本地列表中的文章，避免等待重新加载
      const articleIndex = myArticles.value.findIndex(a => a.id === editForm.value.id);
      if (articleIndex !== -1 && response.data) {
        // 更新文章数据
        myArticles.value[articleIndex] = {
          ...myArticles.value[articleIndex],
          title: response.data.title || editForm.value.title,
          content: response.data.content || editForm.value.content,
          tags: response.data.tags || editForm.value.tags,
          mainTag: response.data.mainTag || editForm.value.mainTag
        };
      }
      
      closeEditDialog();
      // 重新加载文章列表以确保数据同步
      await loadMyArticles();
    } else if (response.data && response.data.error) {
      ElMessage.error(response.data.error || '更新失败');
    } else {
      ElMessage.error(response.data?.message || '更新失败');
    }
  } catch (error) {
    console.error('更新文章失败:', error);
    const errorMessage = error.response?.data?.error || error.response?.data?.message || '更新失败，请重试';
    ElMessage.error(errorMessage);
  } finally {
    saving.value = false;
  }
};

// 组件挂载时加载数据
onMounted(() => {
  loadData();
});
</script>

<style scoped>
.personal-community-center {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.loading-container {
  padding: 40px;
}

.community-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 章节样式 */
.my-articles-section,
.my-collections-section,
.following-section {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 40px;
  color: #666;
}

.empty-icon {
  font-size: 48px;
  color: #ddd;
  margin-bottom: 16px;
}

.empty-state p {
  margin: 16px 0;
  font-size: 16px;
}

/* 文章列表 - 限制显示4个，超过的可滚动 */
.articles-list,
.collections-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  /* 4个项目的高度：每个项目约140px（padding 32px + 标题24px + 摘要40px + 元数据24px + 间距20px），4个 = 560px + 3个gap 48px = 608px */
  max-height: calc(4 * 140px + 3 * 16px);
  overflow-y: auto;
  overflow-x: hidden;
  scrollbar-width: thin;
  scrollbar-color: rgba(16, 185, 129, 0.3) transparent;
  padding-right: 4px; /* 为滚动条留出空间 */
}

.articles-list::-webkit-scrollbar,
.collections-list::-webkit-scrollbar {
  width: 6px;
}

.articles-list::-webkit-scrollbar-track,
.collections-list::-webkit-scrollbar-track {
  background: transparent;
  border-radius: 3px;
}

.articles-list::-webkit-scrollbar-thumb,
.collections-list::-webkit-scrollbar-thumb {
  background: rgba(16, 185, 129, 0.3);
  border-radius: 3px;
}

.articles-list::-webkit-scrollbar-thumb:hover,
.collections-list::-webkit-scrollbar-thumb:hover {
  background: rgba(16, 185, 129, 0.5);
}

/* 关注用户列表 - 网格布局，限制两行高度，超过的可滚动 */
.following-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  gap: 16px;
  /* 两行的高度：每个项目约170px（padding 32px + 头像64px + 间距12px + 昵称24px + 统计24px + 按钮32px + 间距），2行 = 340px + 1个gap 16px = 356px */
  max-height: calc(2 * 170px + 1 * 16px);
  overflow-y: auto;
  overflow-x: hidden;
  scrollbar-width: thin;
  scrollbar-color: rgba(16, 185, 129, 0.3) transparent;
  padding-right: 4px; /* 为滚动条留出空间 */
}

.following-list::-webkit-scrollbar {
  width: 6px;
}

.following-list::-webkit-scrollbar-track {
  background: transparent;
  border-radius: 3px;
}

.following-list::-webkit-scrollbar-thumb {
  background: rgba(16, 185, 129, 0.3);
  border-radius: 3px;
}

.following-list::-webkit-scrollbar-thumb:hover {
  background: rgba(16, 185, 129, 0.5);
}

.article-item,
.collection-item,
.following-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px;
  border: 1px solid #e9ecef;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.article-item:hover,
.collection-item:hover,
.following-item:hover {
  border-color: #10b981;
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.1);
}

.article-content,
.collection-content {
  flex: 1;
}

.article-title,
.collection-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
  cursor: pointer;
  transition: color 0.3s ease;
}

.article-title:hover,
.collection-title:hover {
  color: #10b981;
}

.article-summary,
.collection-summary {
  font-size: 14px;
  color: #666;
  margin: 0 0 12px 0;
  line-height: 1.5;
}

.article-meta,
.collection-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
}

.article-stats,
.collection-stats {
  display: flex;
  gap: 16px;
}

.stat {
  display: flex;
  align-items: center;
  gap: 4px;
}

.article-actions,
.collection-actions {
  display: flex;
  gap: 8px;
  margin-left: 16px;
}

.user-actions {
  display: flex;
  gap: 8px;
  width: 100%;
  justify-content: center;
  margin-top: auto;
}

/* 关注用户样式 - 卡片式布局 */
.following-item {
  flex-direction: column;
  align-items: center;
  text-align: center;
  width: 100px;
  max-width: 100%;
}

.user-avatar {
  width: 64px;
  height: 64px;
  margin: 0 auto 12px;
  transition: transform 0.2s ease;
}

.user-avatar:hover {
  transform: scale(1.1);
}

.user-avatar img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
}

.user-info {
  flex: 1;
  width: 100%;
  margin-bottom: 12px;
}

.user-name {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 4px 0;
  transition: color 0.2s ease;
}

.user-name:hover {
  color: #10b981;
}


.user-stats {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #999;
  justify-content: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .personal-community-center {
    padding: 16px;
  }
  
  .article-item,
  .collection-item {
    flex-direction: column;
    align-items: stretch;
  }
  
  .following-list {
    grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
    gap: 12px;
  }
  
  .following-item {
    width: 100%;
  }
  
  .article-actions,
  .collection-actions {
    margin-left: 0;
    margin-top: 12px;
    justify-content: flex-end;
  }
  
  .user-actions {
    margin-top: 8px;
  }
}

/* 顶层弹窗样式 */
:deep(.top-layer-dialog) {
  z-index: 2147483647 !important;
}

:deep(.top-layer-dialog .el-dialog__wrapper) {
  z-index: 2147483647 !important;
}

:deep(.top-layer-dialog .el-overlay) {
  z-index: 2147483646 !important;
}
</style>

