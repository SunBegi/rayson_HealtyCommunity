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
            @click="handleBack"
            class="back-btn"
            icon="el-icon-arrow-left"
            circle
        >
          返回
        </el-button>

        <!-- 更换封面按钮（仅当前用户可见） -->
        <el-button
            v-if="isCurrentUser"
            @click="showCoverUploadDialog = true"
            class="change-cover-btn"
            type="primary"
            size="small"
        >
          <el-icon><Camera /></el-icon>
          更换封面
        </el-button>

        <!-- 封面区域（作为背景，覆盖整个author-card） -->
        <div 
          class="author-cover" 
          :class="{ 'cover-bright': isContentLoaded }"
          :style="{ backgroundImage: `url(${authorData.cover ? getFileUrl(authorData.cover) : fm})` }"
        ></div>

        <!-- 内容区域（覆盖在封面上） -->
        <div class="author-content-overlay">
          <!-- 第一行：头像 -->
          <div class="author-avatar-row fade-in-up" style="animation-delay: 0.2s">
            <div class="author-avatar-container">
              <img
                  :src="authorData.avatar ? getFileUrl(authorData.avatar) : defaultAvatar"
                  class="author-avatar"
                  @click.stop
              >

              <div v-if="isOfficialAuthor" class="official-crown" aria-label="官方认证">
                <svg viewBox="0 0 1024 1024" xmlns="http://www.w3.org/2000/svg">
                  <path d="M512 512m-480 0a480 480 0 1 0 960 0 480 480 0 1 0-960 0Z" fill="#15D226"></path>
                  <path d="M702.4 737.6H321.6c-8 0-14.4-4.8-16-12.8l-46.4-220.8c-8 0-16-1.6-24-4.8-8-3.2-16-8-22.4-14.4-6.4-6.4-11.2-14.4-14.4-22.4-3.2-8-4.8-17.6-4.8-27.2 0-9.6 1.6-17.6 4.8-27.2 3.2-8 8-16 14.4-22.4 6.4-6.4 14.4-11.2 22.4-14.4 8-3.2 17.6-4.8 27.2-4.8 9.6 0 19.2 1.6 27.2 4.8 8 3.2 16 8 22.4 14.4 6.4 6.4 11.2 14.4 14.4 22.4 3.2 8 4.8 17.6 4.8 27.2 0 8-1.6 16-3.2 22.4l84.8 62.4 57.6-134.4c-17.6-12.8-27.2-33.6-27.2-56 0-9.6 1.6-17.6 4.8-27.2 3.2-8 8-16 14.4-22.4 6.4-6.4 14.4-11.2 22.4-14.4 8-3.2 17.6-4.8 27.2-4.8s19.2 1.6 27.2 4.8c8 3.2 16 8 22.4 14.4 6.4 6.4 11.2 14.4 14.4 22.4 3.2 8 4.8 17.6 4.8 27.2 0 22.4-11.2 43.2-27.2 56l57.6 134.4 84.8-62.4c-3.2-8-3.2-14.4-3.2-22.4 0-9.6 1.6-17.6 4.8-27.2 3.2-8 8-16 14.4-22.4 6.4-6.4 14.4-11.2 22.4-14.4 8-3.2 17.6-4.8 27.2-4.8 9.6 0 19.2 1.6 27.2 4.8 8 3.2 16 8 22.4 14.4 6.4 6.4 11.2 14.4 14.4 22.4 3.2 8 4.8 17.6 4.8 27.2 0 9.6-1.6 17.6-4.8 27.2-3.2 8-8 16-14.4 22.4-6.4 6.4-14.4 11.2-22.4 14.4-8 3.2-16 4.8-24 4.8L720 724.8c-1.6 6.4-9.6 12.8-17.6 12.8z" fill="#FCFCFC"></path>
                  <path d="M512 64c246.4 0 448 201.6 448 448S758.4 960 512 960 64 758.4 64 512 265.6 64 512 64m0-64C228.8 0 0 228.8 0 512s228.8 512 512 512 512-228.8 512-512S795.2 0 512 0z" fill="#FFFFFF"></path>
                  <path d="M512 0h25.6H512zM0 512v0zM291.2 660.8l-33.6-158.4c-8 0-16-1.6-24-4.8-8-3.2-16-8-22.4-14.4-6.4-6.4-11.2-14.4-14.4-22.4-3.2-8-4.8-17.6-4.8-27.2 0-9.6 1.6-17.6 4.8-27.2 3.2-8 8-16 14.4-22.4 6.4-6.4 14.4-11.2 22.4-14.4 8-3.2 17.6-4.8 27.2-4.8 9.6 0 19.2 1.6 27.2 4.8 8 3.2 16 8 22.4 14.4 6.4 6.4 11.2 14.4 14.4 22.4 3.2 8 4.8 17.6 4.8 27.2 0 8-1.6 16-3.2 22.4l84.8 62.4 57.6-134.4c-17.6-12.8-27.2-33.6-27.2-56 0-9.6 1.6-17.6 4.8-27.2 3.2-8 8-16 14.4-22.4 6.4-6.4 14.4-11.2 22.4-14.4 8-3.2 17.6-4.8 27.2-4.8s19.2 1.6 27.2 4.8c8 3.2 16 8 22.4 14.4 6.4 6.4 11.2 14.4 14.4 22.4 3.2 8 4.8 17.6 4.8 27.2 0 22.4-11.2 43.2-27.2 56l19.2 44.8c41.6-75.2 67.2-160 67.2-252.8 0-32-3.2-65.6-9.6-96-38.4-11.2-78.4-16-118.4-16C265.6 64 64 265.6 64 512c0 62.4 12.8 121.6 35.2 174.4 9.6 1.6 19.2 1.6 28.8 1.6 57.6 0 112-9.6 163.2-27.2zM560 1.6h3.2c-1.6 1.6-1.6 1.6-3.2 0zM6.4 595.2c0 1.6 1.6 4.8 1.6 6.4 0-1.6 0-3.2-1.6-6.4zM1.6 545.6c0 4.8 0 9.6 1.6 14.4-1.6-4.8-1.6-9.6-1.6-14.4zM3.2 571.2c0 3.2 1.6 8 1.6 11.2 0-4.8-1.6-8-1.6-11.2z" fill="#5BDF67"></path>
                </svg>
              </div>
            </div>
          </div>

          <!-- 第二行：昵称和统计信息 -->
          <div class="author-main-row fade-in-up" style="animation-delay: 0.4s">
            <!-- 左侧：昵称 -->
            <div class="author-left-section">
              <h2 class="author-name">
                <span class="name-badge">
                  <el-icon v-if="isTopBlogger" class="top-blogger-icon">
                    <svg t="1764694981409" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="3869" width="20" height="20">
                      <path d="M0 0m512 0l0 0q512 0 512 512l0 0q0 512-512 512l0 0q-512 0-512-512l0 0q0-512 512-512Z" fill="#3afa46" p-id="3870" data-spm-anchor-id="a313x.search_index.0.i2.420d3a81j4XbAh" class="selected"></path>
                      <path d="M220.5696 312.9344H479.232v21.8112c-15.5648 2.0992-26.4192 5.4272-32.3072 10.1888-6.0416 4.6592-9.0624 12.032-9.0624 22.0672 0 14.2848 9.984 44.544 30.0544 90.8288 20.0704 46.2336 48.1792 104.1408 84.48 173.7216 37.9392-84.1216 64-144.7936 78.0288-181.9648 14.0288-37.3248 20.992-62.8736 20.992-76.8 0-11.6224-3.584-20.48-10.752-26.2144-7.168-5.888-19.1488-9.728-35.9424-11.52v-22.1184h199.5776v22.1184c-19.5584 1.4848-35.84 7.5776-48.9984 18.2272-13.056 10.8032-28.16 32.4608-45.056 65.28a4548.8128 4548.8128 0 0 0-75.9296 158.208 6932.5824 6932.5824 0 0 0-85.3504 194.4576c-13.568 24.832-56.5248 25.6512-68.4032 0-15.6672-32.1536-37.1712-76.3904-64.3584-132.9664-97.28-202.0864-161.3824-303.2064-192.0512-303.2064h-3.5328v-22.1184z" fill="#FFFFFF" p-id="3871" data-spm-anchor-id="a313x.search_index.0.i1.420d3a81j4XbAh" class=""></path>
                    </svg>
                  </el-icon>
                  {{ authorData.nickname }}

                </span>

              </h2>
            </div>

            <!-- 右侧：统计信息和操作按钮 -->
            <div class="author-right-section">
              <!-- 统计信息和操作按钮合并 -->
              <div class="stats-actions-merged">
                <!-- 统计信息 -->
                <div class="stats-section">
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

                <!-- 操作按钮 - 只在不是当前用户时显示 -->
                <div v-if="!isCurrentUser" class="actions-section">
                  <el-button
                    :type="isFollowing ? 'default' : 'primary'"
                    :loading="followLoading"
                    :class="isFollowing ? 'unfollow-btn' : 'follow-btn'"
                    @click="followAuthor"
                    size="small"
                  >
                    <el-icon v-if="!followLoading && !isFollowing" style="color: white;padding-bottom: 3px" size="14">
                      <Plus />
                    </el-icon>
                    {{ isFollowing ? '已关注' : '关注' }}
                  </el-button>
                  <el-button class="message-btn" @click="goToDirectMessage" size="small">
                    <el-icon style="padding-bottom: 3px" size="14"><ChatDotRound /></el-icon>
                    私信
                  </el-button>
                </div>

              </div>
            </div>
          </div>
          
          <!-- 简介 - 放在最底下，支持编辑 -->
          <div
            v-if="shouldShowBio"
            class="author-bio fade-in-up"
            style="animation-delay: 0.6s"
          >
            <el-icon><InfoFilled /></el-icon>
            <div v-if="!isEditingBio && isCurrentUser" class="bio-content">
              <p>{{ authorData.bio || '该作者暂时没有留下简介' }}</p>
              <el-button 
                type="text" 
                size="small" 
                class="edit-bio-btn"
                @click="startEditBio"
              >
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
            </div>
            <div v-else-if="isEditingBio && isCurrentUser" class="bio-edit">
              <el-input
                v-model="editingBio"
                type="textarea"
                :rows="3"
                placeholder="请输入简介"
                maxlength="200"
                show-word-limit
              />
              <div class="bio-edit-actions">
                <el-button size="small" @click="cancelEditBio">取消</el-button>
                <el-button type="primary" size="small" :loading="bioSaving" @click="saveBio">保存</el-button>
              </div>
            </div>
            <div v-else class="bio-content">
              <p>{{ authorData.bio || '该作者暂时没有留下简介' }}</p>
            </div>
          </div>
          
          <!-- IP地址显示 -->
          <div class="author-ip fade-in-up" style="animation-delay: 0.8s">
            <el-icon><Location /></el-icon>
            <span>IP地址: {{ authorData.ipAddress || '未知' }}</span>
          </div>
        </div>
      </div>

      <!-- 更换封面对话框 -->
      <el-dialog
        v-model="showCoverUploadDialog"
        title="更换封面"
        width="400px"
        :close-on-click-modal="false"
      >
        <div class="cover-upload-container">
          <el-upload
            class="cover-upload"
            :auto-upload="false"
            :on-change="handleCoverFileChange"
            :show-file-list="false"
            accept="image/*"
            drag
          >
            <img v-if="coverPreview" :src="coverPreview" class="cover-preview-img" />
            <div v-else class="cover-upload-placeholder">
              <el-icon class="cover-upload-icon"><upload-filled /></el-icon>
              <div class="cover-upload-text">
                将图片拖到此处，或<span class="upload-link">点击上传</span>
              </div>
            </div>
          </el-upload>
          <p class="cover-upload-tip">支持 JPG、PNG、GIF、WEBP、BMP 格式，大小不超过 10MB</p>
        </div>
        <template #footer>
          <el-button @click="showCoverUploadDialog = false">取消</el-button>
          <el-button type="primary" @click="uploadCover" :loading="coverUploading">
            确定上传
          </el-button>
        </template>
      </el-dialog>

      <!-- 文章列表 -->
      <div id="articles-container" class="article-list">
        <h3>文章列表</h3>
        <ArticleList :articles="authorArticles" :disable-avatar-click="true" :disable-interactions="true"/>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, nextTick, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { getAuthorArticles, articleApi } from '@/api/article';
import { InfoFilled, Plus, ChatDotRound, Camera, UploadFilled, Edit, Location } from '@element-plus/icons-vue';
import { emitter } from '@/utils/eventBus.js';
import ArticleList from '@/components/ArticleList.vue';
// import defaultAvatar from '@/assets/default-avatar.jpg';
const defaultAvatar = '/logo.png';
import fm from '@/assets/cover_personal.png';
import { ElMessage } from 'element-plus'
import { getFileUrl } from '@/utils/filePath.js';
import uploadAxios from '@/utils/uploadAxios';
import axios from '@/utils/axios.js';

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
const authorId = computed(() => route.params.id);

// 处理返回逻辑：根据来源页面进行导航
const handleBack = () => {
  const from = route.query.from;
  const articleId = route.query.articleId;
  
  console.log('返回导航:', { from, articleId, query: route.query });
  
  if (from === 'article' && articleId) {
    // 从文章详情页进入，返回到文章详情页
    router.push(`/article/${articleId}`);
  } else if (from === 'community' || from === 'articleList') {
    // 从社区列表页或文章列表进入，返回到社区列表页
    router.push('/community');
  } else if (from === 'header' || from === 'personal') {
    // 从个人中心或头部进入，返回到社区列表页（默认）
    router.push('/community');
  } else if (from === 'directMessage') {
    // 从私信页面进入，返回到私信页面
    router.back();
  } else {
    // 没有来源信息，使用浏览器历史返回
    if (window.history.length > 1) {
      router.back();
    } else {
      // 没有历史记录，默认返回到社区页面
      router.push('/community');
    }
  }
};

const authorData = ref({
  avatar: '',
  nickname: '',
  bio: '',
  cover: '',
  ipAddress: '未知'
});
const authorArticles = ref([]);
const showAvatarModal = ref(false);
const isFollowing = ref(false);
const followLoading = ref(false);

// 封面相关
const showCoverUploadDialog = ref(false);
const coverFile = ref(null);
const coverPreview = ref('');
const coverUploading = ref(false);
const isContentLoaded = ref(false); // 控制背景亮度

// 当前用户信息
const currentUser = ref(null);

// 优质博主列表
const topBloggers = ref([]);

// 简介编辑相关
const isEditingBio = ref(false);
const editingBio = ref('');
const bioSaving = ref(false);

// 判断是否是优质博主
const isTopBlogger = computed(() => {
  if (!authorId.value || topBloggers.value.length === 0) return false;
  return topBloggers.value.some(blogger => blogger.id === parseInt(authorId.value));
});

// 获取优质博主列表
const fetchTopBloggers = async () => {
  try {
    const response = await axios.get('/api/user/top-bloggers');
    if (response && (response.code === '200' || response.success === true)) {
      topBloggers.value = response.data || [];
    } else {
      topBloggers.value = [];
    }
  } catch (error) {
    // 静默失败，不显示错误提示
    if (process.env.NODE_ENV === 'development') {
      console.warn('获取优质博主失败（已静默处理）:', error);
    }
    topBloggers.value = [];
  }
};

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
  return currentUser.value && currentUser.value.id === parseInt(authorId.value);
});

// 是否展示简介区域：有简介或当前用户可编辑
const shouldShowBio = computed(() => {
  const bio = (authorData.value.bio || '').trim();
  return bio.length > 0 || isCurrentUser.value;
});

// 官方作者标识（仅用户ID为1）
const isOfficialAuthor = computed(() => Number(authorId.value) === 1);

// 加载作者数据
const loadAuthorData = async () => {
  try {
    loading.value = true;
    // 获取当前用户信息
    const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
    currentUser.value = userInfo;
    
    const response = await getAuthorArticles(authorId.value, Date.now());
    
    // 处理响应格式：可能是 Result 格式或直接数组
    let res = [];
    if (Array.isArray(response)) {
      res = response;
    } else if (response && response.data && Array.isArray(response.data)) {
      res = response.data;
    } else if (response && (response.code === '200' || response.success === true) && Array.isArray(response.data)) {
      res = response.data;
    } else {
      console.warn('获取作者文章响应格式异常:', response);
      res = [];
    }
    
    if (res.length) {
      const first = res[0];
      authorData.value = {
        avatar: first.author?.avatar ? getFileUrl(first.author.avatar) : defaultAvatar,
        nickname: first.author?.nickname || '匿名作者',
        bio: first.author?.bio || '',
        cover: first.author?.cover || null,
        ipAddress: first.author?.ipAddress || '未知'
      };
      // 初始化是否已关注（来自后端）
      isFollowing.value = !!first.isFollowed;
    } else {
      // 如果没有文章，尝试直接获取用户信息
      try {
        const userResponse = await axios.get(`/api/user/${authorId.value}`);
        if (userResponse && (userResponse.code === '200' || userResponse.success === true)) {
          const userInfo = userResponse.data || userResponse.data?.data;
          authorData.value = {
            avatar: userInfo.avatar ? getFileUrl(userInfo.avatar) : defaultAvatar,
            nickname: userInfo.nickname || '匿名作者',
            bio: userInfo.bio || '',
            cover: userInfo.cover || null,
            ipAddress: userInfo.ipAddress || '未知'
          };
        }
      } catch (error) {
        console.warn('获取用户信息失败:', error);
      }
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
        avatar: article.author.avatar ? getFileUrl(article.author.avatar) : defaultAvatar,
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
    
    // 重置加载状态
    isContentLoaded.value = false;
    
    // 等待所有动画完成后恢复背景亮度（1.2秒后，所有动画都完成了）
    setTimeout(async () => {
      isContentLoaded.value = true;
      console.log('背景遮罩已移除，isContentLoaded:', isContentLoaded.value);
      // 强制触发DOM更新
      await nextTick();
      // 再次确认遮罩已移除
      const coverElement = document.querySelector('.author-cover');
      if (coverElement && coverElement.classList.contains('cover-bright')) {
        console.log('遮罩类已正确应用');
      } else {
        console.warn('遮罩类未正确应用，强制添加');
        if (coverElement) {
          coverElement.classList.add('cover-bright');
        }
      }
    }, 2200);
  } catch (error) {
    console.error('加载作者数据失败:', error);
    ElMessage.error('加载作者信息失败，请重试');
    // 即使加载失败，也要在延迟后移除遮罩
    setTimeout(() => {
      isContentLoaded.value = true;
    }, 2200);
  } finally {
    loading.value = false;
    // 移除原有的setTimeout滚动逻辑
  }
};

// 组件挂载时加载数据
onMounted(() => {
  loadAuthorData();
  fetchTopBloggers(); // 加载优质博主列表
});

// 监听路由参数变化，当作者ID变化时重新加载数据
watch(() => route.params.id, async (newId, oldId) => {
  if (newId && newId !== oldId) {
    console.log('作者ID变化，重新加载数据. 新ID:', newId, '旧ID:', oldId);
    // 重置加载状态
    isContentLoaded.value = false;
    await loadAuthorData();
    await fetchTopBloggers(); // 重新获取优质博主列表
  }
});

// 简化登录检查方法 - 只提示，不跳转
const checkLogin = () => {
  if (!sessionStorage.getItem('token')) {
    ElMessage.warning('请先登录后再进行操作')
    return false
  }
  return true
}

// 跳转到私信页面
const goToDirectMessage = () => {
  if (!checkLogin()) {
    return;
  }
  router.push(`/directMessage?id=${authorId.value}`);
};

// 关注作者功能
const followAuthor = async () => {
  if (!checkLogin()) return;
  
  try {
    followLoading.value = true;
    const response = await articleApi.followAuthor(authorId.value);
    
    // 修复：检查响应格式，可能是 Result 格式或直接对象
    const isSuccess = (response && (response.success === true || response.code === '200')) ||
                     (response && response.data && (response.data.success === true || response.data.code === '200'));
    
    if (isSuccess) {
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
      emitter.emit('follow-changed', { authorId: Number(authorId.value), isFollowing: expected, delta });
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
// options.soft = true 表示"软刷新"：仅校准 isFollowing，不替换文章列表，避免粉丝数被旧值覆盖
const refreshAuthorData = async (options = { soft: false, expected: undefined }) => {
  const response = await getAuthorArticles(authorId.value, Date.now());
  
  // 处理响应格式
  let res = [];
  if (Array.isArray(response)) {
    res = response;
  } else if (response && response.data && Array.isArray(response.data)) {
    res = response.data;
  } else if (response && (response.code === '200' || response.success === true) && Array.isArray(response.data)) {
    res = response.data;
  } else {
    console.warn('刷新作者数据响应格式异常:', response);
    res = [];
  }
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
        avatar: article.author.avatar ? getFileUrl(article.author.avatar) : defaultAvatar,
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

// 处理封面文件选择
const handleCoverFileChange = (file) => {
  // 验证文件类型
  const validTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp', 'image/bmp'];
  if (!validTypes.includes(file.raw.type)) {
    ElMessage.error('只支持 jpg/png/gif/webp/bmp 格式的图片');
    return;
  }
  
  // 验证文件大小（10MB）
  if (file.raw.size > 10 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 10MB');
    return;
  }
  
  coverFile.value = file.raw;
  // 创建预览
  const reader = new FileReader();
  reader.onload = (e) => {
    coverPreview.value = e.target.result;
  };
  reader.readAsDataURL(file.raw);
}

// 上传封面
const uploadCover = async () => {
  if (!coverFile.value) {
    ElMessage.warning('请选择要上传的图片');
    return;
  }
  
  // 验证文件类型
  const validTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp', 'image/bmp'];
  if (!validTypes.includes(coverFile.value.type)) {
    ElMessage.error('只支持 jpg/png/gif/webp/bmp 格式的图片');
    return;
  }
  
  // 验证文件大小（10MB）
  if (coverFile.value.size > 10 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 10MB');
    return;
  }
  
  try {
    coverUploading.value = true;
    const formData = new FormData();
    formData.append('file', coverFile.value);
    
    // 不要手动设置Content-Type，让浏览器自动设置（包含boundary）
    const response = await uploadAxios.post('/api/user/cover', formData);
    
    // uploadAxios的响应拦截器已经返回了response.data
    if (response && (response.code === '200' || response.success === true)) {
      const coverUrl = response.data?.cover || response.data?.data?.cover;
      if (coverUrl) {
        authorData.value.cover = coverUrl;
        ElMessage.success('封面上传成功');
        showCoverUploadDialog.value = false;
        coverFile.value = null;
        coverPreview.value = '';
        // 强制更新isContentLoaded以确保遮罩被移除
        isContentLoaded.value = true;
        const coverElement = document.querySelector('.author-cover');
        if (coverElement) {
          coverElement.classList.add('cover-bright');
        }
      } else {
        ElMessage.error('上传成功但未返回封面URL');
      }
    } else {
      ElMessage.error(response.message || '封面上传失败');
    }
  } catch (error) {
    console.error('上传封面失败:', error);
    ElMessage.error(error.response?.data?.message || error.message || '封面上传失败，请稍后重试');
  } finally {
    coverUploading.value = false;
  }
}

// 简介编辑功能
const startEditBio = () => {
  editingBio.value = authorData.value.bio || '';
  isEditingBio.value = true;
}

const cancelEditBio = () => {
  isEditingBio.value = false;
  editingBio.value = '';
}

const saveBio = async () => {
  try {
    bioSaving.value = true;
    const response = await axios.put('/api/user/profile', {
      bio: editingBio.value
    });
    
    if (response && (response.code === '200' || response.success === true)) {
      authorData.value.bio = editingBio.value;
      isEditingBio.value = false;
      ElMessage.success('简介更新成功');
      // 重新加载作者数据以同步更新
      await loadAuthorData();
    } else {
      ElMessage.error(response.message || '更新简介失败');
    }
  } catch (error) {
    console.error('更新简介失败:', error);
    ElMessage.error(error.response?.data?.message || '更新简介失败，请稍后重试');
  } finally {
    bioSaving.value = false;
  }
}


</script>

<style scoped>
/* 保持原有布局结构 */
.author-profile {
  width: 100%;
  max-width: 1180px;
  margin: 0 auto;
  padding: 0 12px;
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
  animation: card-enter 0.8s 0.2s cubic-bezier(0.22, 0.61, 0.36, 1) both;
  min-height: 500px;
}
@keyframes card-enter {
  from {
    opacity: 0;
    transform: translateY(40px) scale(0.98);
  }
}

/* 封面优化 - 覆盖整个author-card */
.author-cover {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  z-index: 0;
  transition: opacity 0.5s ease;
}

/* 遮罩层 - 初始显示 */
.author-cover:not(.cover-bright)::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(0, 0, 0, 0.4) 0%, rgba(0, 0, 0, 0.6) 100%);
  transition: opacity 0.5s ease;
  opacity: 1;
  pointer-events: none;
  z-index: 1;
}

/* 内容加载完成后，完全移除遮罩 */
.author-cover.cover-bright::after {
  content: none !important;
  display: none !important;
  opacity: 0 !important;
  visibility: hidden !important;
  pointer-events: none !important;
}

/* 内容覆盖层 */
.author-content-overlay {
  position: relative;
  z-index: 1;
  padding: 40px 24px 24px;
  min-height: 560px;
  display: flex;
  flex-direction: column;
  align-items: flex-start; /* 左对齐 */
  justify-content: flex-end; /* 内容靠下对齐 */
  gap: 16px; /* 元素间距 */
  box-sizing: border-box; /* 确保宽度计算包含padding */
}

/* 第一行：头像 */
.author-avatar-row {
  display: flex;
  justify-content: flex-start;
  width: 100%;
  z-index: 2;
  margin-bottom: 16px;
}

/* 第二行：昵称和统计信息 */
.author-main-row {
  display: flex;
  align-items: center;
  gap:14px;
  width: 100%;
  z-index: 2;
  box-sizing: border-box; /* 确保宽度计算 */
}

/* 返回按钮样式 */
.back-btn {
  position: absolute;
  top: 20px;
  left: 20px;
  z-index: 10;
  backdrop-filter: blur(4px);
  background: rgba(255, 255, 255, 0.9);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  width: 60px;
  height: 40px;
  font-size: 18px;
}

.back-btn:hover {
  transform: scale(1.05) rotate(-5deg);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.3);
}

/* 更换封面按钮 - 使用和作者信息一样的样式 */
.change-cover-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  z-index: 10;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.8);
  color: #333;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  font-weight: 500;
}

.change-cover-btn:hover {
  background: rgba(255, 255, 255, 1);
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
}

/* 左侧区域：头像和昵称 */
.author-left-section {

  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 16px;
  flex-shrink: 0;
}

/* 头像区域改造 */
.author-avatar-container {
  position: relative;
  width: 120px;
  height: 120px;
  margin: 0;
  z-index: 2;
  flex-shrink: 0;  /* 确保头像不缩小 */
  aspect-ratio: 1 / 1;  /* 确保头像比例正确 */
}

.author-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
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

.official-crown {
  position: absolute;
  top: -34px;
  left: 50%;
  transform: translateX(-50%);
  width: 36px;
  height: 36px;
  pointer-events: none;
  filter: drop-shadow(0 2px 6px rgba(0, 0, 0, 0.15));
}
.official-crown svg {
  width: 100%;
  height: 100%;
}

/* 右侧区域：统计信息和操作按钮 */
.author-right-section {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 42px;
  flex: 1;
}

.author-name {
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 0.5px;
  margin: 0;
  transition: all 0.3s ease;
  text-align: left;
}

/* 昵称背景框 */
.name-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 20px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  color: #333;
  border: 2px solid rgba(255, 255, 255, 0.8);
  transition: all 0.3s ease;
}

.top-blogger-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.top-blogger-icon svg {
  width: 20px;
  height: 20px;
  vertical-align: middle;
}

.name-badge:hover {
  background: rgba(255, 255, 255, 1);
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
}

/* 统计信息和操作按钮合并容器 */
.stats-actions-merged {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: flex-start;
  gap: 30px; /* 稍微留点呼吸但更紧凑 */
  width: auto;

  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 16px 24px;
  margin: 0;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.stats-actions-merged:hover {
  background: rgba(255, 255, 255, 1);
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

/* 统计信息部分 */
.stats-section {
  display: inline-grid;
  grid-template-columns: repeat(5, auto);
  align-items: center;
  gap: 34px;
  padding: 0;
  margin: 0;
  width: auto;
  justify-content: flex-start;
  flex: 0 1 auto;
}

/* 操作按钮部分 */
.actions-section {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  gap: 8px;
  padding: 0;
  margin: 0;
  width: auto;
  border-top: none;
  border-left: 1px solid rgba(0, 0, 0, 0.08);
  padding-left: 6px; /* 轻微分隔 */
}

.actions-section .el-button {
  margin: 0;
  flex: 0 0 auto;
  padding: 8px 16px; /* 减小按钮内边距 */
  font-size: 13px; /* 稍微减小字体 */
  min-width: auto; /* 允许按钮根据内容自适应 */
}

/* 保留原有的stats-grid样式（如果其他地方使用） */
.stats-grid {
  display: inline-grid;
  grid-template-columns: repeat(5, auto);
  align-items: center;
  gap: 24px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  padding: 16px 42px;
  margin: 0;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.stats-grid:hover {
  background: rgba(255, 255, 255, 1);
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

/* 保留原有的action-buttons-inline样式（如果其他地方使用） */
.action-buttons-inline {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  padding: 12px 24px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.8);
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
  min-height: 48px;
}

.action-buttons-inline .el-button {
  margin: 0;
  flex: 0 0 auto;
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
  margin: 0;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.8);
  width: 100%;
  box-sizing: border-box; /* 确保宽度计算包含padding */
}

.bio-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  gap: 12px;
}

.bio-content p {
  margin: 0;
  color: #666;
  line-height: 1.6;
  flex: 1;
}

.edit-bio-btn {
  flex-shrink: 0;
  color: #409eff;
  padding: 4px 8px;
}

.edit-bio-btn:hover {
  color: #337ecc;
}

.bio-edit {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.bio-edit-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.author-bio:hover {
  background: rgba(255, 255, 255, 1);
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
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

/* IP地址显示样式 */
.author-ip {
  display: flex;
  align-items: center;
  gap: 2px;
  margin: 0;
  padding: 2px 4px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.8);
  width: auto;
  box-sizing: border-box;
  font-size: 13px;
  color: #666;
}

.author-ip .el-icon {
  color: #409eff;
  font-size: 16px;
}

.author-ip:hover {
  background: rgba(255, 255, 255, 1);
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

.author-ip:hover .el-icon {
  color: #337ecc;
}

/* 保留原有的action-buttons样式（如果其他地方使用） */
.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin: 0;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  padding: 12px 24px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.follow-btn {
  padding: 8px 16px;
  border-radius: 8px;
  background: linear-gradient(135deg, #409eff, #337ecc);
  transition: all 0.3s ease;
  font-size: 13px;
}

.follow-btn:hover {
  background: linear-gradient(135deg, #337ecc, #409eff);
  transform: translateY(-2px);
}

/* 取消关注按钮：与关注按钮形成明显区分（灰边+文字色） */
.unfollow-btn {
  padding: 8px 16px;
  border-radius: 8px;
  background: #ffffff;
  color: #606266;
  border: 1px solid #dcdfe6;
  transition: all 0.3s ease;
  font-size: 13px;
}

.unfollow-btn:hover {
  color: #f56c6c;
  border-color: #f56c6c;
  background: #fff5f5;
  transform: translateY(-2px);
}

.message-btn {
  padding: 8px 16px;
  border-radius: 8px;
  border-color: #dcdfe6;
  color: #606266;
  transition: all 0.3s ease;
  font-size: 13px;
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

/* 响应式设计 - 平板 */
@media (max-width: 1024px) {
  .author-profile {
    width: 90%;
    max-width: 740px;
  }

  .author-card {
    min-height: 450px;
  }

  .author-content-overlay {
    padding: 36px 20px 20px;
    min-height: 450px;
  }

  .author-main-row {
    flex-direction: column;
    gap: 16px;
  }

  .author-left-section {
    width: 100%;
    align-items: center;
  }

  .author-right-section {
    width: 100%;
  }

  .stats-actions-merged {
    padding: 14px 20px;
    width: 100%;
  }

  .stats-section {
    gap: 20px;
  }

  .actions-section {
    padding: 10px 0 0 0;
  }
}

/* 响应式设计 - 移动端 iOS 风格 */
@media (max-width: 768px) {
  .author-profile {
    width: 100%;
    padding: 0 max(16px, env(safe-area-inset-left));
    padding-right: max(16px, env(safe-area-inset-right));
    padding-bottom: max(24px, env(safe-area-inset-bottom));
  }

  .back-btn {
    top: max(12px, env(safe-area-inset-top));
    left: max(16px, env(safe-area-inset-left));
    width: 44px;
    height: 44px;
    font-size: 16px;
  }

  .author-card {
    min-height: 400px;
    border-radius: 24px;
    overflow: hidden;
  }

  .author-content-overlay {
    padding: 30px max(16px, env(safe-area-inset-left)) max(20px, env(safe-area-inset-right));
    min-height: 400px;
  }

  .author-avatar-row {
    justify-content: center;
    margin-bottom: 16px;
  }

  .author-main-row {
    flex-direction: column;
    gap: 20px;
    align-items: stretch;
  }

  .author-left-section {
    width: 100%;
    justify-content: center;
  }

  .author-right-section {
    width: 100%;
  }

  .author-avatar-container {
    width: 80px;
    height: 80px;
    margin: 0;
  }
  
  .change-cover-btn {
    top: max(12px, env(safe-area-inset-top));
    right: max(16px, env(safe-area-inset-right));
    padding: 8px 14px;
    font-size: 12px;
  }

  .author-avatar {
    border: 3px solid white;
  }

  .author-name {
    font-size: 17px;
  }

  /* 关注区域：毛玻璃、圆角、去分割线、层级区分 */
  .stats-actions-merged {
    padding: 20px 20px;
    flex-direction: column;
    align-items: stretch;
    gap: 20px;
    border-radius: 24px;
    border: none;
    background: rgba(255, 255, 255, 0.85);
    backdrop-filter: blur(12px);
    -webkit-backdrop-filter: blur(12px);
    box-shadow: 0 8px 24px -4px rgba(16, 185, 129, 0.12), inset 0 1px 0 0 rgba(255, 255, 255, 0.5);
    transition: transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  }

  .stats-section {
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
    padding: 0;
  }

  .stats-section .stat-item {
    padding: 12px;
    border-radius: 16px;
    background: rgba(240, 253, 244, 0.6);
    box-shadow: 0 1px 4px rgba(16, 185, 129, 0.06);
    transition: transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  }

  .stats-section .stat-item:active {
    transform: scale(0.98);
  }

  .actions-section {
    padding: 0;
    flex-direction: row;
    justify-content: center;
    gap: 12px;
    border-left: none;
    border-top: none;
  }

  .actions-section .el-button {
    flex: 1;
    max-width: none;
    min-height: 48px;
    border-radius: 20px;
    transition: transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  }

  .actions-section .el-button:active {
    transform: scale(0.96);
  }

  .stat-item {
    gap: 4px;
  }

  .stat-number {
    font-size: 15px;
  }

  .stat-label {
    font-size: 11px;
  }

  .stat-divider {
    display: none;
  }

  .author-bio {
    max-width: 100%;
    margin: 0 auto 24px;
    padding: 16px 18px;
    font-size: 14px;
    border-radius: 20px;
    border: none;
    background: rgba(255, 255, 255, 0.8);
    box-shadow: 0 4px 16px -2px rgba(16, 185, 129, 0.1), inset 0 1px 0 0 rgba(255, 255, 255, 0.5);
  }

  .author-bio p {
    font-size: 14px;
    line-height: 1.55;
  }

  .action-buttons {
    flex-direction: column;
    gap: 12px;
    margin-bottom: 12px;
  }

  .follow-btn,
  .unfollow-btn,
  .message-btn {
    width: 100%;
    max-width: 280px;
    padding: 12px 24px;
    font-size: 14px;
  }

  .article-list {
    margin-top: 24px;
  }

  .article-list h3 {
    font-size: 20px;
    margin-bottom: 16px;
  }
}

/* 响应式设计 - 小屏移动端 */
@media (max-width: 480px) {
  .author-profile {
    padding: 0 8px;
  }

  .back-btn {
    top: 10px;
    left: 10px;
    width: 45px;
    height: 32px;
    font-size: 14px;
  }

  .author-card {
    min-height: 350px;
  }

  .author-content-overlay {
    padding: 24px 12px 12px;
    min-height: 350px;
  }

  .author-avatar-row {
    justify-content: center;
    margin-bottom: 10px;
  }

  .author-main-row {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .author-left-section {
    width: 100%;
    justify-content: center;
  }

  .author-right-section {
    width: 100%;
  }

  .author-avatar-container {
    width: 70px;
    height: 70px;
    margin: 0;
  }
  
  .change-cover-btn {
    top: 10px;
    right: 10px;
    padding: 6px 10px;
    font-size: 11px;
  }
  
  .name-badge {
    padding: 6px 16px;
    font-size: 18px;
  }
  
  .stats-grid {
    padding: 12px 24px;
    gap: 16px;
  }
  
  .author-bio {
    padding: 10px 12px;
    font-size: 13px;
  }
  
  .action-buttons {
    padding: 10px 16px;
    gap: 12px;
  }

  .author-avatar {
    border: 2px solid white;
  }

  .author-name {
    font-size: 15px;
  }

  .stats-actions-merged {
    padding: 10px 12px;
  }

  .stats-section {
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
  }

  .actions-section {
    padding: 8px 0 0 0;
    flex-direction: column;
    gap: 10px;
  }

  .actions-section .el-button {
    width: 100%;
    max-width: 100%;
    padding: 11px 20px;
    font-size: 13px;
  }

  .stat-number {
    font-size: 13px;
  }

  .stat-label {
    font-size: 10px;
  }

  .author-bio {
    padding: 6px 10px;
    margin-bottom: 20px;
  }

  .author-bio p {
    font-size: 12px;
  }

  .action-buttons {
    gap: 10px;
    margin-bottom: 10px;
  }

  .follow-btn,
  .unfollow-btn,
  .message-btn {
    max-width: 100%;
    padding: 11px 20px;
    font-size: 13px;
  }

  .article-list {
    margin-top: 20px;
  }

  .article-list h3 {
    font-size: 18px;
    margin-bottom: 12px;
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

/* 渐入动画 */
.fade-in-up {
  opacity: 0;
  transform: translateY(30px);
  animation: fadeInUp 0.6s ease forwards;
}

@keyframes fadeInUp {
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 封面上传对话框样式 */
.cover-upload-container {
  width: 100%;
}

.cover-upload {
  width: 100%;
}

.cover-upload :deep(.el-upload) {
  width: 200px;
  height: 100px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  background: #fafafa;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto;
}

.cover-upload :deep(.el-upload:hover) {
  border-color: #10b981;
  background: #f0fdf4;
}

.cover-preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 6px;
}

.cover-upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  height: 100%;
}

.cover-upload-icon {
  font-size: 32px;
  color: #8c939d;
}

.cover-upload-text {
  font-size: 14px;
  color: #606266;
  text-align: center;
}

.cover-upload-text .upload-link {
  color: #10b981;
  cursor: pointer;
  text-decoration: none;
}

.cover-upload-text .upload-link:hover {
  text-decoration: underline;
}

.cover-upload-tip {
  margin-top: 12px;
  text-align: center;
  font-size: 12px;
  color: #909399;
}
</style>