<template>
  <div class="article-list">
    <div v-if="!disableAvatarClick && isLoggedIn" style="padding-bottom: 20px">
      <AddArticles />
    </div>
    <div v-for="(article, articleIndex) in safeArticles" :key="article.articleId" class="article-item" :data-id="article.articleId" :class="{ 'is-loading': article._isLoading }">
      <!-- 缓冲进度条 -->
      <div v-if="article._isLoading" class="buffer-progress-bar">
        <div class="progress-fill" :style="{ width: (article._bufferProgress || 0) + '%' }"></div>
        <div class="progress-text">正在同步文章数据... {{ Math.round(article._bufferProgress || 0) }}%</div>
      </div>
      
      <!-- 作者信息区域 -->
      <div class="article-meta"
           @click="!disableAvatarClick && viewAuthor(article.author.id)"
           @mouseenter="hoverAuthor = true"
           @mouseleave="hoverAuthor = false"
           :class="{ 'author-hover': hoverAuthor }"
           :title="!disableAvatarClick ? '点击进入主页' : ''">
        <img :src="article.author?.avatar || DEFAULT_AVATAR"
             class="author-avatar"
             :class="{ 'avatar-hover': hoverAuthor }">
        <div class="author-info">
          <div class="author-name" :class="{ 'name-hover': hoverAuthor }">
            {{ article.author.nickname }}
          </div>
          <div class="post-time">{{ article.createdAt }}</div>
        </div>

        <!-- 文章操作按钮（仅作者可见，且不在社区页面） -->
        <div v-if="isArticleAuthor(article) && !isCommunityPage" class="article-actions">
          <el-button class="custom-edit-btn" size="small" @click.stop="handleEdit(article)">
            <el-icon size="18"><Edit /></el-icon>
          </el-button>
          <el-button class="custom-delete-btn" size="small" @click.stop="handleDelete(article, article.author)">
            <el-icon size="18"><Delete /></el-icon>
          </el-button>
        </div>
      </div>

      <!-- 文章标题 -->
      <h3 class="article-title" 
          @click="goToArticleDetail(article.articleId)"
          @mouseenter="hoverTitle = true"
          @mouseleave="hoverTitle = false"
          :class="{ 'title-hover': hoverTitle }"
          :title="'点击查看文章详情'">
        {{ article.title }}
      </h3>

      <!-- 文章内容 -->
      <div class="article-content" v-if="article.content">
        <div
            ref="contentEl"
            class="content-preview"
            :class="{ truncated: isTruncated }"
            v-html="sanitizeHtml(article.content)"
        ></div>
      </div>

      <!-- 媒体展示区域 -->
      <div v-if="article.media?.length" class="media-grid">
        <div
            v-for="(item, index) in article.media"
            :key="index"
            class="media-item"
            :class="{
              'is-expanded': expandedArticleIndex === articleIndex && expandedIndex === index,
              'is-image': item.type === 'IMAGE',
              'is-video': item.type === 'VIDEO',
              'hidden': expandedArticleIndex === articleIndex && expandedIndex!== -1 && expandedIndex!== index,
              'single-item': article.media.length === 1,
              'double-item': article.media.length === 2,
              'triple-item': article.media.length >= 3
            }"
            @click="item.type === 'IMAGE' && toggleExpand(articleIndex, index)"
        >
          <img
              v-if="item.type === 'IMAGE'"
              :src="getFileUrl(item.url)"
              :alt="`文章图片-${index + 1}`"
              loading="lazy"
              @error="handleImageError($event, articleIndex, index)"
          />

          <!-- 视频：内联播放，与健康科普同源 /files/**，后端支持 Range -->
          <video
              v-else-if="item.type === 'VIDEO' && item.url"
              :src="getFileUrl(item.url)"
              controls
              playsinline
              preload="metadata"
              :poster="item.poster ? getFileUrl(item.poster) : undefined"
              class="article-inline-video"
          />
        </div>
      </div>

      <!-- 放大图片容器 -->
      <div v-if="expandedArticleIndex === articleIndex && expandedIndex!== -1" class="expanded-image-container">
        <!-- 缩略图导航 -->
        <div class="thumbnail-nav">
          <button @click="prevThumbnail(articleIndex)" :disabled="currentPage === 0">
            <el-icon><ArrowLeft /></el-icon>
          </button>
          <div class="thumbnail-scroll">
            <div
                class="thumbnail-item"
                v-for="(item, index) in visibleThumbnails(article.media)"
                :key="index"
                @click="selectThumbnail(articleIndex, index)"
            >
              <img
                  v-if="item.type === 'IMAGE'"
                  :src="getFileUrl(item.url)"
                  alt="缩略图"
                  :class="{ 'active': expandedIndex === (currentPage * thumbnailsPerPage + index) }"
              />
              <div v-else-if="item.type === 'VIDEO'" class="thumbnail-video-placeholder">
                <el-icon><VideoPlay /></el-icon>
              </div>
            </div>
          </div>
          <button @click="nextThumbnail(articleIndex)" :disabled="currentPage >= totalPages(article.media.length) - 1">
            <el-icon><ArrowRight /></el-icon>
          </button>
        </div>
      </div>

      <!-- 文章页脚 -->
      <div class="article-footer">
        <div class="tags">
          <span v-for="tag in article.tags" :key="tag" class="tag">{{ tag }}</span>
        </div>
        <div class="stats">
          <!-- 点赞按钮 -->
          <span class="like-btn btn-tap"
                :class="{ 
                  'liked': article.isLiked, 
                  'heartbeat': !article.isLiked && isLikeHover,
                  'disabled': props.disableInteractions
                }"
                @mouseenter="!props.disableInteractions && handleLikeHover(article)"
                @mouseleave="!props.disableInteractions && handleLikeLeave(article)"
                @click="!props.disableInteractions && handleLike(article)">
            <img :src="article.isLiked ? like_filled : like_empty"
                 alt="点赞"
                 class="like-icon">
            <span class="like-count">{{ article.likeCount }}</span>
          </span>
          
          <!-- 阅读量显示 -->
          <span class="view-count inline-flex items-center">
            <el-icon><View /></el-icon>
            <span class="view-count-text">{{ article.viewCount || 0 }}</span>
          </span>
          
          <!-- 评论按钮 -->
          <span
              class="comment-btn inline-flex items-center cursor-pointer btn-tap"
              @click="handleCommentToggle(article)"
          >
            <img
                :src="getCommentIcon(article.articleId)"
                alt="评论"
                class="comment-icon transition-all duration-200"
                :class="{ 'scale-110': isCommentClicked[article.articleId] }"
            >
            <span class="comment-count ml-1">{{ article.commentCount || 0 }}</span>
          </span>
          <!-- 收藏按钮 -->
          <span class="collect-btn btn-tap" 
                :class="{ 'disabled': props.disableInteractions }"
                @click="!props.disableInteractions && handleCollect(article)">
            <img :src="article.isCollected ? star_filled : star_empty"
                 alt="收藏"
                 class="collect-icon">
            <span class="collect-count">{{ article.collection }}</span>
          </span>
        </div>
      </div>

      <!-- 评论区 ( conditionally rendered ) -->
      <CommentSection
          v-if="showCommentsForArticleId === article.articleId"
          :article-id="article.articleId"
          :new-comment="newComments[article.articleId]"
          @clear-new-comment="clearNewComment(article.articleId)"
      />

    </div>

    <!-- 编辑文章弹窗 -->
    <Teleport to="body">
      <el-dialog
          v-model="editDialogVisible"
          title="编辑文章"
          :close-on-click-modal="false"
          width="800px"
          append-to-body
          @close="handleDialogClose"
          class="top-layer-dialog"
      >
      <el-form
          ref="editForm"
          :model="editFormData"
          :rules="editRules"
          label-width="80px"
      >
        <!-- 标题 -->
        <el-form-item label="标题" prop="title">
          <el-input
              v-model="editFormData.title"
              placeholder="请输入文章标题"
              auto-complete="off"
              maxlength="100"
          />
        </el-form-item>


        <!-- 内容 -->
        <el-form-item label="内容" prop="content">
          <el-input
              type="textarea"
              v-model="editFormData.content"
              :rows="10"
              placeholder="请输入文章内容"
              auto-complete="off"
              maxlength="5000"
          />
        </el-form-item>

        <!-- 标签 - 修改为下拉选择框 -->
        <el-form-item label="标签" prop="tags">
          <el-select
              v-model="editFormData.tags"
              placeholder="请选择标签"
              multiple
              collapse-tags
              style="width: 100%"
              :rules="[{ required: false, trigger: 'change' }]"
          >
            <el-option
                v-for="tag in availableTags"
                :key="tag"
                :label="tag"
                :value="tag"
            />
          </el-select>
          <div class="tag-preview" v-if="editFormData.tags.length">
            <el-tag
                v-for="tag in editFormData.tags"
                :key="tag"
                closable
                @close="handleTagRemove(tag)"
            >
              {{ tag }}
            </el-tag>
          </div>
        </el-form-item>

        <!-- 媒体文件区域 - 禁止修改 -->
        <el-form-item label="媒体文件">
          <el-upload
              v-model="editFormData.mediaList"
              :action="uploadUrl"
              :multiple="true"
              :file-list="editFormData.mediaFileList"
              :on-preview="handleMediaPreview"
              :disabled="true"
              style="opacity: 0.7; cursor: not-allowed;"
          >
            <div class="media-preview" >
              <div v-for="(file, index) in editFormData.mediaFileList" :key="index" class="preview-item">
                <img v-if="file.type === 'IMAGE'" :src="getFileUrl(file.url)" alt="预览图" class="preview-image" style="background-color: #1a1c23">
                <video v-else-if="file.type === 'VIDEO'" :src="getFileUrl(file.url)" controls style="width: 100px" />
              </div>
            </div>
            <i class="el-icon-plus" style="opacity: 0.5; pointer-events: none;"></i>
          </el-upload>
          <div class="note">提示：媒体文件仅支持查看，不允许修改</div>
        </el-form-item>


      </el-form>

      <template #footer>
        <el-button @click="handleDialogClose">取消</el-button>
        <el-button type="primary" @click="handleFormSubmit">保存修改</el-button>
      </template>
      </el-dialog>
    </Teleport>

    <!-- 全局错误提示 -->
<!--    <div v-if="errorMessage" class="error-message">
      {{ errorMessage }}
    </div>-->
  </div>
</template>

<script setup>
import { computed, ref, reactive, onMounted, onBeforeUnmount, watch, Teleport } from 'vue'
import { formatDate } from '@/utils/date'
import { ArrowLeft, ArrowRight, View, Comment, Edit, Delete, Star, VideoPlay } from '@element-plus/icons-vue'
import { useRouter, useRoute } from 'vue-router'
import AddArticles from "@/components/AddArticles.vue";
import { ElMessage, ElMessageBox } from "element-plus";

import { articleApi } from '@/api/article'

import { emitter } from "@/utils/eventBus.js";
import like_filled from '@/assets/picture/icon/like-filled.png'
import like_empty from '@/assets/picture/icon/like-empty.png'
import star_filled from '@/assets/picture/icon/star_filled.png'
import star_empty from '@/assets/picture/icon/star_empty.png'
import comment_filled from '@/assets/picture/icon/comment_filled1.png'
import comment_empty from '@/assets/picture/icon/comment_empty.png'

import wsManager from '@/utils/websocket.js';
import CommentSection from '@/components/CommentSection.vue'
import { getUploadUrl, getFileUrl } from '@/utils/filePath';
import { useUserStore } from '@/stores/userStore';
import { sanitizeHtml } from '@/utils/xssSanitize'; // 导入XSS防护函数

// 路由相关
const router = useRouter()
const route = useRoute()

// 判断是否在社区页面
const isCommunityPage = computed(() => {
  return route.path === '/community' || route.path === '/community/'
})

// 状态管理
const articleList = ref([]);
const hoverAuthor = ref(false)
const hoverTitle = ref(false)
const userStore = useUserStore();
const isLoggedIn = computed(() => !!userStore.token);
const currentUserInfo = computed(() => userStore.userInfo || {});
// 判断当前用户是否是文章作者
const isArticleAuthor = (article) => {
  if (!isLoggedIn.value) return false;

  const currentUserId = currentUserInfo.value?.id;
  return currentUserId && article.author && currentUserId === article.author.id;
}
const loading = ref(false)
const isTruncated = ref(false)
const errorMessage = ref('')
const showCommentsForArticleId = ref(null);

// 图片放大相关状态
const expandedIndex = ref(-1)
const expandedArticleIndex = ref(null)
const currentPage = ref(0)
const thumbnailsPerPage = 8

// 默认配置常量
const DEFAULT_AVATAR = '/default-avatar.jpg';
const DEFAULT_NICKNAME = '匿名用户'

// 预设可用标签
const availableTags = ref([
  '营养健康',
  '饮食指南',
  '运动健身',
  '健康知识'
]);

// 组件props
const props = defineProps({
  articles: {
    type: Array,
    default: () => []
  },
  disableAvatarClick: {
    type: Boolean,
    default: false
  },
  disableInteractions: {
    type: Boolean,
    default: false
  }
})

// 编辑弹窗状态
const editDialogVisible = ref(false)
const editForm = ref(null)
const editFormData = reactive({
  articleId: null,
  title: '',
  mainTag: '',
  coverImage: '',
  content: '',
  tags: [], // 修改为数组类型存储选择的标签
  mediaFileList: [],
  mediaList: []
})

// 表单验证规则
const editRules = reactive({
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }],
  tags: [
    { type: 'array', required: true, message: '请选择至少一个标签', trigger: 'change' },
    { validator: (rule, value, callback) => {
        if (value.length === 0) {
          callback(new Error('请选择至少一个标签'));
        } else {
          callback();
        }
      }, trigger: 'change' }
  ]
})

// 处理作者信息
const viewAuthor = (authorId) => {
  console.log("传过来的authorId:" + authorId)
  
  // 保存当前滚动位置（从社区页面进入作者页）
  const currentScrollPosition = window.pageYOffset || document.documentElement.scrollTop;
  console.log('从文章列表跳转到作者主页前保存滚动位置:', currentScrollPosition);
  console.log('当前页面高度:', document.documentElement.scrollHeight);
  console.log('当前窗口高度:', window.innerHeight);
  sessionStorage.setItem('communityScrollPositionFromAuthor', currentScrollPosition.toString());
  console.log('已保存到 sessionStorage，键: communityScrollPositionFromAuthor，值:', currentScrollPosition);
  
  router.push({
    name: 'Author',
    query: { from: 'articleList' },
    params: { id: authorId }
  })
}

// 跳转到文章详细页面
const goToArticleDetail = (articleId) => {
  // 强制保存当前滚动位置
  const currentScrollPosition = window.pageYOffset || document.documentElement.scrollTop;
  console.log('文章标题跳转前滚动位置:', currentScrollPosition);
  sessionStorage.setItem('communityScrollPosition', currentScrollPosition.toString());
  
  // 跳转到文章详情页面
  router.push(`/article/${articleId}`);
}

// 验证URL有效性（支持完整URL和相对路径）
const isValidUrl = (url) => {
  if (!url || !url.trim()) return false;
  
  // 如果是完整URL（http://或https://开头），使用URL构造函数验证
  if (url.startsWith('http://') || url.startsWith('https://')) {
    try {
      new URL(url);
      return true;
    } catch (e) {
      return false;
    }
  }
  
  // 如果是相对路径（以/开头），认为是有效的
  if (url.startsWith('/')) {
    return true;
  }
  
  // 其他情况认为无效
  return false;
}
const hashCode = (str) => {
  let hash = 0;
  if (str.length === 0) return hash;
  for (let i = 0; i < str.length; i++) {
    const char = str.charCodeAt(i);
    hash = ((hash << 5) - hash) + char;
    hash |= 0;
  }
  return hash;
};

// 格式化文章数据
const safeArticles = computed(() => {
  return props.articles.map(article => {
    const articleId = article.id || article.articleId;
    // 移除频繁的日志输出，减少性能影响
    // 只在开发环境且文章数量少时输出
    if (process.env.NODE_ENV === 'development' && props.articles.length <= 3) {
      console.log('[ArticleList] 处理文章:', {
        id: article.id,
        articleId: article.articleId,
        unifiedId: articleId
      });
    }

    // 处理作者信息，确保始终有有效的作者信息
    let author = {
      id: null,
      nickname: DEFAULT_NICKNAME,
      avatar: DEFAULT_AVATAR
    }
    
    if (article.author) {
      // 如果 article.author 存在，使用它
      author = {
        id: article.author.id || null,
        nickname: article.author.nickname || DEFAULT_NICKNAME,
        avatar: article.author.avatar ? getFileUrl(article.author.avatar) : DEFAULT_AVATAR
      }
    } else {
      // 如果 article.author 不存在，尝试从当前用户信息中获取（仅当是当前用户发布的文章时）
      try {
        const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}')
        if (userInfo.id && userInfo.nickname) {
          author = {
            id: userInfo.id,
            nickname: userInfo.nickname,
            avatar: userInfo.avatar ? getFileUrl(userInfo.avatar) : DEFAULT_AVATAR
          }
        }
      } catch (error) {
        console.error('获取用户信息失败:', error)
      }
    }

    if (!author.avatar?.trim() || !isValidUrl(author.avatar)) {
      author.avatar = DEFAULT_AVATAR
    }

    const tags = (article.tags || []).map(tag =>
        typeof tag === 'string' ? tag : tag.name
    )

    const mediaUrls = new Set()
    const media = []

    // 处理封面图片URL
    if (article.coverImage) {
      const coverImageUrl = getFileUrl(article.coverImage)
      if (!mediaUrls.has(coverImageUrl)) {
        media.push({ type: 'IMAGE', url: coverImageUrl })
        mediaUrls.add(coverImageUrl)
      }
    }

    // 处理媒体文件URL（type 统一为大写，兼容后端返回 video/VIDEO 等）
    if (article.media) {
      article.media.forEach(item => {
        const processedUrl = getFileUrl(item.url)
        if (!mediaUrls.has(processedUrl)) {
          const type = (item.type && String(item.type).toUpperCase()) || (item.url && /\.(mp4|webm|avi|mov|wmv)$/i.test(item.url) ? 'VIDEO' : 'IMAGE')
          media.push({
            type,
            url: processedUrl,
            poster: item.poster ? getFileUrl(item.poster) : (article.coverImage ? getFileUrl(article.coverImage) : '')
          })
          mediaUrls.add(processedUrl)
        }
      })
    }

    return {
      articleId,
      id: articleId,
      title: article.title || '无标题',
      content: article.content || '',
      createdAt: article.createdAt ? formatDate(article.createdAt) : '未知时间',
      updatedAt: article.updatedAt ? formatDate(article.updatedAt) : '',
      authorId: author.id || null, // 修复：使用 author.id，如果 author 不存在则为 null
      author,
      tags,
      media: media.slice(0, 9),
      coverImage: article.coverImage ? getFileUrl(article.coverImage) : '',
      mainTag: article.mainTag || '',
      isLiked: article.isLiked || false,
      likeCount: article.likeCount || 0,
      commentCount: article.commentCount || 0,
      collection: article.collection || 0,
      viewCount: article.viewCount || 0,
      isCollected: article.isCollected || false
    }
  })
})

// 计算总页数
const totalPages = (mediaLen) => {
  return Math.ceil(mediaLen / thumbnailsPerPage)
}

// 计算可见的缩略图
const visibleThumbnails = (media) => {
  const start = currentPage.value * thumbnailsPerPage
  return media.slice(start, start + thumbnailsPerPage)
}

// 键盘事件处理
const handleKeyDown = (e) => {
  if (expandedIndex.value !== -1) {
    if (e.key === 'Escape') {
      expandedIndex.value = -1
      expandedArticleIndex.value = null
      currentPage.value = 0
    } else if (e.key === 'ArrowLeft') {
      navigateToImage(expandedArticleIndex.value, expandedIndex.value - 1)
    } else if (e.key === 'ArrowRight') {
      navigateToImage(expandedArticleIndex.value, expandedIndex.value + 1)
    }
  }
}

// 图片导航
const navigateToImage = (articleIndex, targetIndex) => {
  if (articleIndex === null || articleIndex >= safeArticles.value.length) return

  const mediaLength = safeArticles.value[articleIndex].media.length
  if (targetIndex < 0) targetIndex = mediaLength - 1
  if (targetIndex >= mediaLength) targetIndex = 0

  expandedIndex.value = targetIndex
  currentPage.value = Math.floor(targetIndex / thumbnailsPerPage)
}

// 处理文章编辑
const handleEdit = (article) => {
  console.log('编辑文章', article)

  editFormData.articleId = article.articleId
  editFormData.title = article.title
  editFormData.content = article.content
  editFormData.mainTag = article.mainTag
  editFormData.coverImage = article.coverImage
  // 加载已有标签到下拉选择框
  editFormData.tags = article.tags || []
  editFormData.mediaFileList = article.media.map(item => ({
    name: item.url.split('/').pop() || `media_${item.type}`,
    url: item.url,
    type: item.type,
    uid: `existing_${hashCode(item.url)}`
  }))

  editDialogVisible.value = true
}

// 处理文章删除
const handleDelete = async (article, author) => {
  try {
    await ElMessageBox.confirm(
        '确定要永久删除该文章吗？此操作不可撤销！',
        '警告',
        {
          type: 'warning',
          confirmButtonClass: 'el-button--danger',
          cancelButtonClass: 'el-button--text'
        }
    )

    loading.value = true

    await articleApi.deleteArticle(author.id, article.articleId)

    emitter.emit('delete-article', article.articleId)

    ElMessage.success({
      message: '文章已删除',
      duration: 3000,
      showClose: true
    })

    const index = props.articles.findIndex(item => item.id === article.articleId)
    if (index !== -1) {
      const articleItem = document.querySelector(`.article-item[data-id="${article.articleId}"]`)
      if (articleItem) {
        articleItem.style.opacity = '0'
        articleItem.style.transition = 'opacity 0.5s ease'
      }

      setTimeout(() => {
        props.articles.splice(index, 1)
      }, 500)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error({
        message: `删除失败：${error.response?.data?.error || '服务器异常'}`,
        duration: 3000,
        showClose: true
      })
    }
  } finally {
    loading.value = false
  }
}

// 切换图片放大状态
function toggleExpand(articleIdx, imgIdx) {
  if (expandedArticleIndex.value === articleIdx && expandedIndex.value === imgIdx) {
    expandedIndex.value = -1
    expandedArticleIndex.value = null
    currentPage.value = 0
  } else {
    expandedArticleIndex.value = articleIdx
    expandedIndex.value = imgIdx
    currentPage.value = Math.floor(imgIdx / thumbnailsPerPage)
  }
}

// 选择缩略图
function selectThumbnail(articleIdx, thumbnailIdx) {
  const actualIdx = currentPage.value * thumbnailsPerPage + thumbnailIdx
  expandedArticleIndex.value = articleIdx
  expandedIndex.value = actualIdx
}

// 上一页缩略图
function prevThumbnail(articleIndex) {
  if (currentPage.value > 0) {
    currentPage.value--
  }
}

// 下一页缩略图
function nextThumbnail(articleIndex) {
  const media = safeArticles.value[articleIndex]?.media || []
  if (currentPage.value < totalPages(media.length) - 1) {
    currentPage.value++
  }
}

// 图片加载错误处理
const handleImageError = (e, articleIndex, imageIndex) => {
  console.error('图片加载失败:', e.target.src)
  errorMessage.value = `图片 ${imageIndex + 1} 加载失败`

  if (safeArticles.value[articleIndex]?.media[imageIndex]) {
    safeArticles.value[articleIndex].media[imageIndex].url = 'https://picsum.photos/200/200?error=image'
  }
}

// 状态管理
const isLikeHover = ref(false);

// 鼠标移入点赞区域
const handleLikeHover = (article) => {
  if (!article.isLiked) {
    isLikeHover.value = true;
  }
};

// 鼠标移出点赞区域
const handleLikeLeave = (article) => {
  isLikeHover.value = false;
};

// 存储每篇文章的新评论
const newComments = ref({});
// 处理文章状态更新
const handleArticleStateUpdate = (data) => {
  console.log('[ArticleList] 收到文章状态更新:', data);
  const { articleId, count, eventType, isActive } = data;

  // 通过emitter通知父组件更新文章状态，而不是直接修改props
  emitter.emit('article-state-update', {
    articleId,
    count,
    eventType,
    isActive,
    data
  });

  // 如果是评论，显示新评论提示
  if (eventType === 'COMMENT' && data.comment) {
    newComments.value[articleId] = data.comment;
  }
};

// 清除已显示的新评论
const clearNewComment = (articleId) => {
  delete newComments.value[articleId];
};

// 标签处理
const handleTagRemove = (tag) => {
  editFormData.tags = editFormData.tags.filter(t => t !== tag);
};

// 封面图片上传
const handleCoverUpload = () => {
  ElMessage.info('暂不支持图片上传，可直接输入URL')
}

// 媒体文件处理
const uploadUrl = getUploadUrl()
const handleBeforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isVideo = file.type.startsWith('video/')
  if (!isImage && !isVideo) {
    ElMessage.error('仅支持图片或视频文件')
    return false
  }
  return true
}

const handleMediaPreview = (file) => {
  console.log('预览媒体文件:', file)
}

const handleMediaRemove = (file) => {
  console.log('移除媒体文件:', file)
  editFormData.mediaFileList = editFormData.mediaFileList.filter(
      item => item.uid !== file.uid
  )
}

// 提交编辑表单
const handleFormSubmit = async () => {
  try {
    await editForm.value.validate()
  } catch (error) {
    console.error('表单验证失败:', error)
    return
  }

  const formData = {
    title: editFormData.title,
    content: editFormData.content,
    mainTag: editFormData.mainTag,
    tags: editFormData.tags
  }

  try {
    await articleApi.updateArticle(editFormData.articleId, formData)
    ElMessage.success('修改成功')
    editDialogVisible.value = false

    const article = safeArticles.value.find(a => a.articleId === editFormData.articleId)
    if (article) {
      emitter.emit('refresh-author-articles', article.author.id)
    }

    emitter.emit('refresh-article-list')

    // 定位到编辑的文章位置
    const articleElement = document.querySelector(`.article-item[data-id="${editFormData.articleId}"]`);
    if (articleElement) {
      articleElement.scrollIntoView({ behavior: 'smooth' });
    }
  } catch (error) {
    console.error('更新文章失败:', error)
    ElMessage.error(`修改失败：${error.response?.data?.error || '服务器异常'}`)
  }
}

// 关闭弹窗时重置表单
const handleDialogClose = () => {
  editDialogVisible.value = false

  Object.assign(editFormData, {
    articleId: null,
    title: '',
    mainTag: '',
    coverImage: '',
    content: '',
    tags: [],
    mediaFileList: []
  })

  if (editForm.value) {
    editForm.value.resetFields()
  }
}

// 监听登录态变化，确保交互及时更新
let stopTokenWatcher = null;

onMounted(() => {
  console.log('[ArticleList] 组件挂载');
  console.log('[ArticleList] 初始文章数据:', props.articles);

  wsManager.init();

  wsManager.on('articleStateUpdate', handleArticleStateUpdate);

  window.addEventListener('keydown', handleKeyDown);
  if (userStore.token && wsManager) {
    wsManager.token = userStore.token;
  }

  stopTokenWatcher = watch(
    () => userStore.token,
    (token) => {
      if (wsManager) {
        wsManager.token = token || null;
      }
    }
  );
});

// 监听文章数据变化（添加防抖，避免频繁触发）
let watchTimer = null
watch(() => props.articles, (newArticles) => {
  // 清除之前的定时器
  if (watchTimer) {
    clearTimeout(watchTimer)
  }
  
  // 防抖：只在数据稳定后处理
  watchTimer = setTimeout(() => {
    console.log('[ArticleList] 文章数据变化（防抖后）:', newArticles.length, '篇文章');
    expandedIndex.value = -1;
    expandedArticleIndex.value = null;
    currentPage.value = 0;
  }, 100); // 100ms防抖
}, { deep: true });

onBeforeUnmount(() => {
  console.log('[ArticleList] 组件卸载，移除事件监听');
  window.removeEventListener('keydown', handleKeyDown);
  wsManager.off('articleStateUpdate');
  if (stopTokenWatcher) {
    stopTokenWatcher();
    stopTokenWatcher = null;
  }
})

// 点赞操作
const handleLike = async (article) => {
  console.log('[ArticleList] 处理点赞操作:', {
    articleId: article.articleId,
    id: article.id,
    currentState: {
      isLiked: article.isLiked,
      count: article.likeCount
    }
  });

  const token = userStore.token || sessionStorage.getItem('token')
  if (!token) {
    console.log('[ArticleList] 用户未登录，无法点赞');
    ElMessage.warning('请先登录');
    return;
  }
  
  // 确保 wsManager 的 token 是最新的
  if (wsManager) {
    wsManager.token = token
  }
  
  try {
    await articleApi.likeArticle(article.articleId);
    console.log('[ArticleList] 点赞请求成功');
  } catch (error) {
    console.error('[ArticleList] 点赞操作失败:', error);
    if (error.response?.status === 401 || error.response?.data?.code === '401') {
      ElMessage.warning('登录已过期，请重新登录');
      userStore.clearUserInfo();
    } else {
      ElMessage.error('操作失败，请重试');
    }
  }
};

// 收藏操作
const handleCollect = async (article) => {
  console.log('[ArticleList] 处理收藏操作:', {
    articleId: article.articleId,
    id: article.id,
    currentState: {
      isCollected: article.isCollected,
      count: article.collection
    }
  });

  const token = userStore.token || sessionStorage.getItem('token')
  if (!token) {
    console.log('[ArticleList] 用户未登录，无法收藏');
    ElMessage.warning('请先登录');
    return;
  }
  
  // 确保 wsManager 的 token 是最新的
  if (wsManager) {
    wsManager.token = token
  }

  try {
    await articleApi.collectArticle(article.articleId);
    console.log('[ArticleList] 收藏请求成功');
  } catch (error) {
    console.error('[ArticleList] 收藏操作失败:', error);
    if (error.response?.status === 401 || error.response?.data?.code === '401') {
      ElMessage.warning('登录已过期，请重新登录');
      userStore.clearUserInfo();
    } else {
      ElMessage.error('操作失败，请重试');
    }
  }
};

// 评论区相关处理
const isCommentClicked = ref({});

// 计算图标状态
const getCommentIcon = (articleId) => {
  return isCommentClicked.value[articleId] ? comment_filled : comment_empty;
};

// 点击切换评论区显示 & 图标状态
const handleCommentToggle = (article) => {
  isCommentClicked.value[article.articleId] = !isCommentClicked.value[article.articleId];
  showCommentsForArticleId.value = showCommentsForArticleId.value === article.articleId ? null : article.articleId;
};
</script>

<style scoped>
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

<style scoped>
@import "@/assets/scss/ArticleList.css";

/* 文章标题样式 */
.article-title {
  cursor: pointer;
  transition: all 0.3s ease;
  color: #1f2937;
  font-weight: 600;
  margin: 12px 0;
  padding: 8px 0;
  border-radius: 4px;
}

.article-title:hover,
.article-title.title-hover {
  color: #87d068;
  background: rgba(135, 208, 104, 0.05);
  padding: 8px 12px;
  transform: translateX(4px);
}

/* 可选：如果需要点击缩放效果保留以下样式，否则删除 */
.scale-110 {
  transform: scale(1.1);
  transition: transform 0.2s ease;
}

/* 禁用状态的样式 */
.like-btn.disabled,
.collect-btn.disabled {
  opacity: 0.5;
  cursor: not-allowed;
  pointer-events: none;
}

.like-btn.disabled:hover,
.collect-btn.disabled:hover {
  transform: none;
}
/* 编辑弹窗样式 */
.el-dialog .el-form {
  padding: 20px;
}

.el-dialog .el-form .el-form-item {
  margin-bottom: 15px;
}

.el-dialog .tag-preview {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.el-dialog .el-upload .el-upload-list--picture-card {
  justify-content: flex-start;
}
</style>