<template>
  <div class="article-list">
    <div v-if="!disableAvatarClick && isLoggedIn" style="padding-bottom: 20px">
      <AddArticles />
    </div>
    <div v-for="(article, articleIndex) in safeArticles" :key="article.id" class="article-item" :data-id="article.id">
      <!-- 作者信息区域 -->
      <div class="article-meta"
           @click="!disableAvatarClick && viewAuthor(article.author.id)"
           @mouseenter="hoverAuthor = true"
           @mouseleave="hoverAuthor = false"
           :class="{ 'author-hover': hoverAuthor }">
        <img :src="article.author.avatar"
             class="author-avatar"
             :class="{ 'avatar-hover': hoverAuthor }">
        <div class="author-info">
          <div class="author-name" :class="{ 'name-hover': hoverAuthor }">
            {{ article.author.nickname }}
          </div>
          <div class="post-time">{{ article.createdAt }}</div>
        </div>

        <!-- 文章操作按钮（仅作者可见） -->
        <div v-if="showActions" class="article-actions">
          <el-button class="custom-edit-btn" size="small" @click.stop="handleEdit(article,article.author)">
            <el-icon size="18"><Edit /></el-icon>
          </el-button>
          <el-button class="custom-delete-btn" size="small" @click.stop="handleDelete(article,article.author)">
            <el-icon size="18"><Delete /></el-icon>
          </el-button>
        </div>
      </div>

      <!-- 文章标题 -->
      <h3 class="article-title">{{ article.title }}</h3>

      <!-- 文章内容 -->
      <div class="article-content">
        <div
            ref="contentEl"
            class="content-preview"
            :class="{ truncated: isTruncated }"
        >
          {{ article.content }}
        </div>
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
              'hidden': expandedArticleIndex === articleIndex && expandedIndex!== -1 && expandedIndex!== index
            }"
            @click="item.type === 'IMAGE' && toggleExpand(articleIndex, index)"
        >
          <img
              v-if="item.type === 'IMAGE'"
              :src="item.url"
              :alt="`文章图片-${index + 1}`"
              loading="lazy"
          />

          <!-- 视频展示 -->
          <video
              v-else-if="item.type === 'VIDEO'"
              controls
              :poster="item.poster"
          >
            <source :src="item.url" type="video/mp4">
          </video>
        </div>
      </div>

      <!-- 放大图片容器 -->
      <div v-if="expandedArticleIndex === articleIndex && expandedIndex!== -1" class="expanded-image-container">
<!--        &lt;!&ndash; 放大的图片 &ndash;&gt;
        <div class="expanded-image-wrapper">
          <img
              class="expanded-image"
              :src="article.media[expandedIndex].url"
              alt="放大的图片"
              @click="toggleExpand(articleIndex, expandedIndex)"
          />
        </div>-->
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
                  :src="item.url"
                  alt="缩略图"
                  :class="{ 'active': expandedIndex === (currentPage * thumbnailsPerPage + index) }"
              />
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
          <span class="like-btn"
                :class="{ 'isLiked': article.isLiked, 'heartbeat': !article.isLiked && isLikeHover }"
                @mouseenter="handleLikeHover(article)"
                @mouseleave="handleLikeLeave(article)"
                @click="handleLike(article)">
            <img :src="article.isLiked ? like_filled : like_empty"
                 alt="点赞"
                 class="like-icon">
            <span class="like-count">{{ article.likeCount }}</span>
          </span>
          <span><el-icon><Comment /></el-icon> {{ article.commentCount }}</span>
          <span>  <el-icon><Star /></el-icon>{{ article.collection }}</span>
        </div>
      </div>
    </div>

    <!-- 全局错误提示 -->
    <div v-if="errorMessage" class="error-message">
      {{ errorMessage }}
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onBeforeUnmount, watch } from 'vue'
import { formatDate } from '@/utils/date' // 日期格式化工具
import {Close, ArrowLeft, ArrowRight, View, Comment, Edit, Delete, Star} from '@element-plus/icons-vue'
import { useRouter, useRoute } from 'vue-router'
import AddArticles from "@/components/AddArticles.vue";
import { ElMessage, ElMessageBox } from "element-plus";

import { articleApi } from '@/api/article'
import { emitter } from "@/utils/eventBus.js";
import like_filled from '@/assets/picture/icon/like-filled.png'
import like_empty from '@/assets/picture/icon/like-empty.png'
// 路由相关
const router = useRouter()
const route = useRoute()

// 默认配置常量
const DEFAULT_AVATAR = 'http://localhost:8080/upload/Sun_Hrs.jpg'
const DEFAULT_NICKNAME = '匿名用户'

// 组件props
const props = defineProps({
  articles: {
    type: Array,
    default: () => []
  },
  disableAvatarClick: {
    type: Boolean,
    default: false
  }
})

// 状态管理
const hoverAuthor = ref(false) // 作者信息悬停状态
const isLoggedIn = ref(false) // 用户登录状态
const showActions = computed(() => isLoggedIn.value && route.name === 'User') // 是否显示操作按钮
const loading = ref(false) // 加载状态
const isTruncated = ref(false) // 内容是否截断
const errorMessage = ref('') // 错误信息

// 图片放大相关状态
const expandedIndex = ref(-1) // 当前放大的图片索引
const expandedArticleIndex = ref(null) // 当前放大图片所在的文章索引
const currentPage = ref(0) // 缩略图当前页码
const thumbnailsPerPage = 8 // 每页显示的缩略图数量

// 处理作者信息
const viewAuthor = (authorId) => {
  console.log("传过来的authorId:"+authorId)
  router.push({
    name: 'Author',
    params: { id: authorId }
  })
}

// 验证URL有效性
const isValidUrl = (url) => {
  try {
    new URL(url)
    return true
  } catch (e) {
    return false
  }
}

// 格式化文章数据（处理默认值和数据清洗）
const safeArticles = computed(() => {
  return props.articles.map(article => {
    // 处理作者信息，设置默认值
    const author = article.author ? {
      id: article.author.id,
      nickname: article.author.nickname || DEFAULT_NICKNAME,
      avatar: article.author.avatar || DEFAULT_AVATAR
    } : {
      nickname: '未知作者',
      avatar: DEFAULT_AVATAR
    }

    // 验证头像URL有效性
    if (!author.avatar?.trim() || !isValidUrl(author.avatar)) {
      author.avatar = DEFAULT_AVATAR
    }

    // 处理标签（兼容字符串数组和对象数组）
    const tags = (article.tags || []).map(tag =>
        typeof tag === 'string' ? tag : tag.name
    )

    // 处理媒体资源（去重）
    const mediaUrls = new Set()
    const uniqueMedia = [...new Map(
        (article.media || []).map(item => [item.url, item])
    ).values()]

    const media = []

    // 添加封面图（如果有且不重复）
    if (article.coverImage && !mediaUrls.has(article.coverImage)) {
      media.push({ type: 'IMAGE', url: article.coverImage })
      mediaUrls.add(article.coverImage)
    }

    // 添加媒体资源（去重）
    if (article.media) {
      article.media.forEach(item => {
        if (!mediaUrls.has(item.url)) {
          media.push({
            type: item.type || (item.url.match(/\.(mp4|webm)$/i) ? 'VIDEO' : 'IMAGE'),
            url: item.url,
            poster: item.poster || article.coverImage
          })
          mediaUrls.add(item.url)
        }
      })
    }

    return {
      id: article.id,
      title: article.title || '无标题',
      content: article.content || '无内容',
      collection: article.collection || 0,
      likeCount: article.likeCount || 0,
      commentCount: article.commentCount || 0,
      createdAt: article.createdAt ? formatDate(article.createdAt) : '未知时间',
      updatedAt: article.updatedAt ? formatDate(article.updatedAt) : '',
      authorId: article.author.id,
      author,
      tags,
      media: uniqueMedia.slice(0, 9), // 限制最多显示9张图片
      coverImage: article.coverImage || '',
      mainTag: article.mainTag || '',
      isLike: article.isLiked ,

    }
  })
})

// 计算总页数
const totalPages = (mediaLen) => {
  return Math.ceil(mediaLen / thumbnailsPerPage)
}

// 计算可见的缩略图（基于当前页码）
const visibleThumbnails = (media) => {
  const start = currentPage.value * thumbnailsPerPage
  return media.slice(start, start + thumbnailsPerPage)
}

// 键盘事件处理
const handleKeyDown = (e) => {
  if (expandedIndex.value !== -1) {
    if (e.key === 'Escape') {
      // ESC键关闭放大
      expandedIndex.value = -1
      expandedArticleIndex.value = null
      currentPage.value = 0
    } else if (e.key === 'ArrowLeft') {
      // 左箭头切换到上一张
      navigateToImage(expandedArticleIndex.value, expandedIndex.value - 1)
    } else if (e.key === 'ArrowRight') {
      // 右箭头切换到下一张
      navigateToImage(expandedArticleIndex.value, expandedIndex.value + 1)
    }
  }
}

// 图片导航（处理边界情况）
const navigateToImage = (articleIndex, targetIndex) => {
  if (articleIndex === null || articleIndex >= safeArticles.value.length) return

  const mediaLength = safeArticles.value[articleIndex].media.length
  if (targetIndex < 0) targetIndex = mediaLength - 1
  if (targetIndex >= mediaLength) targetIndex = 0

  expandedIndex.value = targetIndex
  currentPage.value = Math.floor(targetIndex / thumbnailsPerPage)
}

// 检查登录状态
const checkLoginStatus = () => {
  const token = sessionStorage.getItem('token')
  isLoggedIn.value = token ? true : false
}

// 处理文章编辑
const handleEdit = (article, author) => {
  console.log('编辑文章', article)
  console.log('作者信息', author)
  // 实际项目中这里会跳转到编辑页面
}

// 处理文章删除
const handleDelete = async (article, author) => {
  try {
    // 确认删除对话框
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

    // 调用删除API
    await articleApi.deleteArticle(author.id, article.id)

    // 触发父组件更新
    emitter.emit('delete-article', article.id)

    // 显示成功提示
    ElMessage.success({
      message: '文章已删除',
      duration: 3000,
      showClose: true
    })

    // 从本地数据中移除文章（带动画效果）
    const index = props.articles.findIndex(item => item.id === article.id)
    if (index !== -1) {
      const articleItem = document.querySelector(`.article-item[data-id="${article.id}"]`)
      if (articleItem) {
        articleItem.style.opacity = '0'
        articleItem.style.transition = 'opacity 0.5s ease'
      }

      // 延迟移除DOM元素
      setTimeout(() => {
        props.articles.splice(index, 1)
      }, 500)
    }
  } catch (error) {
    // 取消删除不报错
    if (error!== 'cancel') {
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
    // 关闭放大
    expandedIndex.value = -1
    expandedArticleIndex.value = null
    currentPage.value = 0
  } else {
    // 打开放大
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

  // 可以添加默认错误图片
  if (safeArticles.value[articleIndex]?.media[imageIndex]) {
    safeArticles.value[articleIndex].media[imageIndex].url = 'https://picsum.photos/200/200?error=image'
  }
}

// 状态管理
const isLikeHover = ref(false); // 鼠标悬停状态

// 鼠标移入点赞区域
const handleLikeHover = (article) => {
  if (!article.isLike) {
    isLikeHover.value = true;
  }
};

// 鼠标移出点赞区域
const handleLikeLeave = (article) => {
  isLikeHover.value = false;
};

// 点赞操作
const handleLike = async (article) => {
  if (!isLoggedIn.value) { // 登录状态判断
    ElMessage.info('请先登录再进行点赞');
    return;
  }
  //log("原信息"+article)
  try {
    // 调用后端点赞接口
   const response = await articleApi.likeArticle(article.id);
    // 更新本地状态
    Object.assign(article, response.data.data);
    //log("拼接后："+article)
    console.log("ssss")
    //log("点赞传输信息1"+response.data)
   // log("点赞传输信息2"+response.data.data)
    console.log(article)
    ElMessage.success(article.isLiked ? '点赞成功' : '取消点赞');
  } catch (error) {
    ElMessage.error('操作失败，请重试');
  }
};

// 生命周期钩子
onMounted(() => {
  window.addEventListener('keydown', handleKeyDown)
  checkLoginStatus()

  // 监听文章数据变化，重置放大状态
  watch(() => props.articles, () => {
    expandedIndex.value = -1
    expandedArticleIndex.value = null
    currentPage.value = 0
  })
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', handleKeyDown)
})
</script>

<style lang="scss" scoped>
@import "@/assets/scss/ArticleList.scss";

.article-item {
  transition: opacity 0.5s ease;
  margin-bottom: 2rem;

  &.deleting {
    opacity: 0;
  }
}

/* 基础样式重置 */
* {
  box-sizing: border-box;
}

/* 作者信息区域样式 */
.article-meta {
  display: flex;
  align-items: center;
  margin-bottom: 1rem;

  .author-avatar {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    margin-right: 1rem;
    transition: transform 0.3s ease;

    &.avatar-hover {
      transform: scale(1.1);
    }
  }

  .author-info {
    flex-grow: 1;

    .author-name {
      font-weight: 600;
      transition: color 0.3s ease;

      &.name-hover {
        color: #409eff;
      }
    }

    .post-time {
      font-size: 0.875rem;
      color: #909399;
    }
  }

  .article-actions {
    display: flex;
    gap: 0.5rem;
  }
}

/* 文章标题样式 */
.article-title {
  margin-bottom: 1rem;
  font-size: 1.5rem;
  font-weight: 600;
  color: #303133;
}

/* 文章内容样式 */
.article-content {
  margin-bottom: 1.5rem;
  line-height: 1.7;
  color: #606266;

  .content-preview {
    max-height: 100px;
    overflow: hidden;
    text-overflow: ellipsis;

    &.truncated::after {
      content: '...';
    }
  }
}

/* 媒体展示区域 */
.media-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 1rem 0;
  margin-left: 50px; // 保持与内容缩进一致

  .media-item {
    position: relative;
    overflow: hidden;
    cursor: zoom-in;
    transition: all 0.3s ease;
    border-radius: 4px;

    // 默认状态样式
    &:not(.is-expanded) {
      width: 132.68px !important;
      height: 132.68px !important;
      aspect-ratio: 1;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
        transition: transform 0.3s ease;
      }

      &:hover img {
        transform: scale(1.05);
      }
    }

    // 放大状态样式
    &.is-expanded {
      position: sticky;
      top: 0;
      width: 540px !important;
      height: 460px !important; // 固定容器尺寸
      z-index: 100;
      margin: 0 auto;
      display: flex;
      justify-content: center;
      align-items: center;
    /*  background-color: #000; // 背景色填充空白区域*/

      img {
        max-width: 100%;
        max-height: 100%;
        object-fit: cover; // 保持比例，不裁剪
        cursor: zoom-out;
      }
    }

    // 视频样式
    &.is-video {
      width: 100% !important;
      height: 360px !important;
      cursor: pointer;
      img { display: none; }
    }

    // 隐藏样式
    &.hidden {
      display: none;
    }
  }
}

/* 放大容器样式 */
.expanded-image-container {
  position: relative;
  width: 100%;
  margin-bottom: 1rem;
  background-color: #f5f7fa;
  border-radius: 4px;
  padding: 1rem;

  .expanded-image-wrapper {
    display: flex;
    justify-content: center;
    margin-bottom: 1rem;
  }

  .expanded-image {
    max-width: 100%;
    max-height: 500px;
    object-fit: contain; // 改为contain保持完整
    border-radius: 4px;
    transition: transform 0.3s ease;

    &:hover {
      transform: scale(1.01);
    }
  }
}

/* 缩略图导航样式 */
.thumbnail-nav {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1rem 0;
  overflow-x: auto;

  .thumbnail-scroll {
    flex-grow: 1;
    display: flex;
    gap: 8px;
    max-height: 60px;

    .thumbnail-item {
      width: 52px !important;
      height: 52px !important;
      border-radius: 4px;
      overflow: hidden;
      transition: transform 0.2s ease;

      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
        border: 2px solid transparent;

        &.active {
          border-color: #409eff;
        }
      }

      &:hover {
        transform: scale(1.05);
      }
    }
  }

  button {
    background: #f5f5f5;
    border: none;
    padding: 4px;
    border-radius: 4px;
    cursor: pointer;
    transition: all 0.2s ease;

    &:disabled {
      opacity: 0.5;
      cursor: not-allowed;
    }

    &:not(:disabled):hover {
      background: #e4e6eb;
    }
  }
}

/* 错误消息样式 */
.error-message {
  position: fixed;
  top: 20px;
  right: 20px;
  background-color: #f56c6c;
  color: white;
  padding: 10px 15px;
  border-radius: 4px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 点赞按钮鼠标移入动画 */
.article-footer .like-btn:not(.liked):hover .icon {
  animation: heartbeat 1.5s infinite; /* 呼吸动画 */
  fill: #FF4D4F; /* 悬停时变红 */
}

@keyframes heartbeat {
  0% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.1); opacity: 0.8; }
  100% { transform: scale(1); opacity: 1; }
}

/* 评论按钮鼠标移入效果（浅蓝色高亮） */
.article-footer .comment-btn:hover {
  color: #409eff; /* 文字和图标变蓝 */
}

/* 收藏按钮鼠标移入效果（浅橙色高亮） */
.article-footer .collect-btn:hover {
  color: #f5972d; /* 文字和图标变深橙色 */
}
/* 点赞按钮容器 */
.like-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
}

/* 点赞图标 */
.like-icon {
  width: 24px; /* 增大图标尺寸 */
  height: 24px;
  transition: transform 0.3s ease;
}

/* 未点赞时的呼吸动画 */
.heartbeat {
  animation: heartbeat 1.5s infinite; /* 应用呼吸动画 */
}

/* 鼠标移入效果（未点赞状态） */
.like-btn:not(.liked):hover .like-icon {
  transform: scale(1.1); /* 鼠标移入时放大 */
}

/* 已点赞状态（红色实心） */
.liked .like-icon {
  filter: none; /* 如需调整颜色饱和度可添加滤镜 */
}

/* 呼吸动画关键帧 */
@keyframes heartbeat {
  0% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.08); opacity: 0.9; }
  100% { transform: scale(1); opacity: 1; }
}

/* 点赞计数文字 */
.like-count {
  font-size: 14px;
  color: #454749;
}
</style>