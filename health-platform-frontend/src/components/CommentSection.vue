<template>
  <div class="comment-section relative">
    <!-- 评论输入区 -->
    <div class="comment-input-container">
      <div class="input-wrapper">
        <div
            contenteditable="true"
            ref="commentInput"
            class="comment-input"
            :data-placeholder="placeholder"
            @focus="onInputFocus"
            @blur="onInputBlur"
            @input="handleInput"
            @keydown.enter.prevent="submitComment"
        ></div>
        <!-- 回复提示 - 移到输入框内部 -->
        <div v-if="replyToComment.id" class="reply-hint-inline">
          <span class="reply-label">回复</span>
          <span class="reply-nickname">{{ replyToComment.nickname }}</span>
          <button @click="cancelReply" class="cancel-reply">×</button>
        </div>
      </div>
      <div class="input-actions">
        <div class="input-actions-row">
          <div class="input-actions-left">
            <button class="emoji-btn" @click.stop="toggleEmojiPicker">
              <el-icon :size="20"><svg t="1766129340352" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="3206" width="200" height="200"><path d="M286.72 723.30752a398.1568 398.1568 0 0 0 26.17856 141.28128 401.74592 401.74592 0 0 0 236.42112 50.00192 401.44384 401.44384 0 0 0 222.27456-94.65344 399.9744 399.9744 0 0 0 127.39072-204.928 399.27296 399.27296 0 0 0-13.7728-240.75264 401.98144 401.98144 0 0 0-200.25856-51.6864 401.93536 401.93536 0 0 0-199.4496 54.7072 400.82432 400.82432 0 0 0-145.64352 146.56A399.7184 399.7184 0 0 0 286.72 723.30752z" fill="#3FE699" p-id="3207"></path><path d="M509.44 962.56a448.0256 448.0256 0 0 1-413.9008-276.5568A448 448 0 1 1 509.44 962.56z m0-806.4a358.4 358.4 0 1 0 0 716.8 358.4 358.4 0 0 0 0-716.8z" fill="#2D515E" p-id="3208"></path><path d="M376.32 363.52c29.01504 0 43.52 14.93504 43.52 44.8v89.6c0 29.86496-14.50496 44.8-43.52 44.8s-43.52-14.93504-43.52-44.8v-89.6c0-29.86496 14.50496-44.8 43.52-44.8zM642.56 363.52c29.01504 0 43.52 14.93504 43.52 44.8v89.6c0 29.86496-14.50496 44.8-43.52 44.8s-43.52-14.93504-43.52-44.8v-89.6c0-29.86496 14.50496-44.8 43.52-44.8z" fill="#2D515E" p-id="3209"></path></svg></el-icon>
            </button>
            <button class="image-btn" @click.stop="triggerImageUpload">
              <el-icon :size="18"><Picture /></el-icon>
            </button>
            <input 
              type="file" 
              id="imageUpload" 
              ref="imageUploadInput"
              accept="image/*" 
              multiple 
              @change="handleImageUpload" 
              style="display: none;"
            >
            <div class="upload-container" v-if="uploadFiles.length">
              <div class="preview-container">
                <div v-for="(file, index) in uploadFiles" :key="index" class="preview-item">
                  <img :src="file.preview" alt="预览图" />
                  <span class="remove-btn" @click.stop="removeUpload(index)">×</span>
                </div>
              </div>
            </div>
          </div>
          <div class="input-actions-right">
          <button
              class="submit-btn"
              :disabled="(!getCommentContent().trim() && uploadFiles.length === 0) || isSubmitting"
              @click="submitComment"
              :class="{ 'submitting': isSubmitting }"
          >
            <el-icon v-if="isSubmitting" class="is-loading"><Loading /></el-icon>
            <span v-if="isSubmitting">{{ replyToComment.id ? '回复中...' : '发送中...' }}</span>
            <span v-else>{{ replyToComment.id ? '回复' : '评论' }}</span>
          </button>
          </div>
        </div>
        <!-- 表情选择器 - 在 input-actions 容器内另起一行展开 -->
        <transition name="fade-slide">
          <div v-show="showEmojiPicker" class="emoji-picker-wrapper">
            <EmojiPicker
                @select="insertEmoji"
                @close="showEmojiPicker = false"
                ref="emojiPickerRef"
            />
          </div>
        </transition>
      </div>
    </div>

    <!-- 评论列表 -->
    <div class="comment-list">
      <div v-if="comments.length === 0" class="no-comments">
        <p>暂无评论 😢</p>
      </div>

      <div
          v-for="(comment, idx) in displayedComments"
          :key="comment.id"
          class="comment-item"
      >
        <div class="comment-header">
          <img :src="comment.user?.avatar || user.avatar" class="comment-avatar" alt="评论者头像" />
          <div class="comment-meta">
            <div class="author-info">
              <span class="author-name">{{ comment.user?.nickname + ' :' || '用户' + ' :'}} </span>
              <div class="comment-content" v-html="sanitizeHtml(comment.content)"></div>
              <!-- 显示评论图片 -->
              <div v-if="getCommentImages(comment).length > 0" class="comment-images">
                <img 
                  v-for="(imgUrl, imgIdx) in getCommentImages(comment)" 
                  :key="imgIdx"
                  :src="comment._isOptimistic && typeof imgUrl === 'string' && imgUrl.startsWith('data:') ? imgUrl : getFileUrl(imgUrl)" 
                  alt="评论图片"
                  class="comment-image"
                  @click="previewImage(comment._isOptimistic && typeof imgUrl === 'string' && imgUrl.startsWith('data:') ? imgUrl : getFileUrl(imgUrl))"
                />
              </div>
            </div>
          </div>
        </div>

        <!-- 时间和地点与操作按钮同一行 -->
        <div class="comment-footer">
          <div class="comment-time-location">
            {{ formatTime(comment.createdAt) }} 来自 
            <span v-if="comment._isUpdatingLocation" class="location-loading">
              <el-icon class="is-loading"><Loading /></el-icon>
              {{ comment.location || '获取中...' }}
            </span>
            <span v-else>{{ comment.location || '未知地区' }}</span>
          </div>
          <div class="comment-actions">
            <button class="action-btn reply-btn" @click="startReply(comment)">
              <el-icon class="icon-style"><ChatDotRound /></el-icon>
              <span v-if="comment.replies && comment.replies.length">{{ comment.replies.length }}</span>
            </button>
            <!-- 删除按钮 - 只对当前用户自己的评论显示 -->
            <button 
              v-if="isCurrentUserComment(comment.user)" 
              class="action-btn delete-btn" 
              @click="deleteComment(comment.id, false)"
              title="删除评论"
            >
              <el-icon class="icon-style"><Delete /></el-icon>
            </button>
          </div>
        </div>

        <!-- 回复列表 -->
        <div v-if="comment.replies && comment.replies.length" class="reply-list">
          <!-- 显示第一条回复 -->
          <div v-if="comment.replies.length > 0" class="reply-item compact">
            <div class="reply-content-single-line">
              <img :src="comment.replies[0].user?.avatar || user.avatar" class="reply-avatar" alt="回复者头像" />
              <span class="reply-text">
                <span class="reply-author-name">{{ comment.replies[0].user?.nickname || '用户' }}</span>
                <span class="reply-target">回复 {{ comment.user?.nickname || '用户' }} ：</span>
                <span class="reply-content-text" v-html="sanitizeHtml(comment.replies[0].content)"></span>
              </span>
            </div>
            <div class="reply-time-location">
              {{ formatTime(comment.replies[0].createdAt) }} 来自 
              <span v-if="comment.replies[0]._isUpdatingLocation" class="location-loading">
                <el-icon class="is-loading"><Loading /></el-icon>
                {{ comment.replies[0].location || '获取中...' }}
              </span>
              <span v-else>{{ comment.replies[0].location || '未知地区' }}</span>
              <!-- 删除按钮 - 只对当前用户自己的回复显示 -->
              <button 
                v-if="isCurrentUserComment(comment.replies[0].user)" 
                class="reply-delete-btn" 
                @click="deleteComment(comment.replies[0].id, true, comment.id)"
                title="删除回复"
              >
                <el-icon><Delete /></el-icon>
              </button>
            </div>
          </div>
          
          <!-- 展开/收起按钮 -->
          <div v-if="comment.replies.length > 1" class="reply-expand">
            <button @click="toggleReplies(comment)" class="expand-btn">
              <span v-if="!comment.showAllReplies">
                展开 {{ comment.replies.length - 1 }} 条回复
                <el-icon><ArrowDown /></el-icon>
              </span>
              <span v-else>
                收起回复
                <el-icon><ArrowUp /></el-icon>
              </span>
            </button>
          </div>
          
          <!-- 其他回复（展开时显示） -->
          <div v-if="comment.showAllReplies && comment.replies.length > 1" class="additional-replies">
            <div v-for="(reply, replyIdx) in comment.replies.slice(1)" :key="reply.id" class="reply-item compact">
              <div class="reply-content-single-line">
                <img :src="reply.user?.avatar || user.avatar" class="reply-avatar" alt="回复者头像" />
                <span class="reply-text">
                  <span class="reply-author-name">{{ reply.user?.nickname || '用户' }}</span>
                  <span class="reply-target">回复 {{ comment.user?.nickname || '用户' }} ：</span>
                  <span class="reply-content-text" v-html="sanitizeHtml(reply.content)"></span>
                <!-- 显示回复图片 -->
                <div v-if="getCommentImages(reply).length > 0" class="reply-images">
                  <img 
                    v-for="(imgUrl, imgIdx) in getCommentImages(reply)" 
                    :key="imgIdx"
                    :src="reply._isOptimistic && typeof imgUrl === 'string' && imgUrl.startsWith('data:') ? imgUrl : getFileUrl(imgUrl)" 
                    alt="回复图片"
                    class="reply-image"
                    @click="previewImage(reply._isOptimistic && typeof imgUrl === 'string' && imgUrl.startsWith('data:') ? imgUrl : getFileUrl(imgUrl))"
                  />
                </div>
                </span>
              </div>
              <div class="reply-time-location">
                {{ formatTime(reply.createdAt) }} 来自 
                <span v-if="reply._isUpdatingLocation" class="location-loading">
                  <el-icon class="is-loading"><Loading /></el-icon>
                  {{ reply.location || '获取中...' }}
                </span>
                <span v-else>{{ reply.location || '未知地区' }}</span>
                <!-- 删除按钮 - 只对当前用户自己的回复显示 -->
                <button 
                  v-if="isCurrentUserComment(reply.user)" 
                  class="reply-delete-btn" 
                  @click="deleteComment(reply.id, true, comment.id)"
                  title="删除回复"
                >
                  <el-icon><Delete /></el-icon>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div v-if="!isDetailMode && comments.length > 3" class="view-more">
        <button @click="goToArticleDetail" class="view-more-btn">查看更多评论</button>
      </div>
      
      <!-- 详情模式加载状态 -->
      <div v-if="isDetailMode && loadingMore" class="loading-more">
        <el-icon class="is-loading"><Loading /></el-icon>
        <span>加载更多评论...</span>
      </div>
      
      <div v-if="isDetailMode && !hasMore && comments.length > 0" class="no-more">
        没有更多评论了
      </div>
    </div>
    
    <!-- 图片预览模态框 -->
    <el-dialog
      v-model="showImagePreview"
      :show-close="true"
      :close-on-click-modal="true"
      :close-on-press-escape="true"
      width="80%"
      max-width="800px"
      class="image-preview-dialog"
      @close="closeImagePreview"
    >
      <div class="image-preview-container">
        <img :src="previewImageUrl" alt="预览图片" class="preview-image" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, onUnmounted, watch } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import axios from '@/utils/axios.js';
import { useRouter } from 'vue-router';
import { articleApi } from "@/api/article.js";
import {Picture, Promotion, ChatDotRound, ArrowDown, ArrowUp, Loading, Delete} from '@element-plus/icons-vue';
import EmojiPicker from './EmojiPicker.vue'; // 导入表情选择器组件
import { getLocationText } from '@/utils/location';
import { getFileUrl } from '@/utils/filePath';
import { openLoginDialog } from '@/utils/authDialog';
import wsManager from '@/utils/websocket.js'; // 导入WebSocket管理器
import { sanitizeHtml } from '@/utils/xssSanitize'; // 导入XSS防护函数

const props = defineProps({
  articleId: { type: Number, required: true },
  detailMode: { type: Boolean, default: false }
});

const emit = defineEmits(['comment-added']);
const router = useRouter();
const userInfo = JSON.parse(sessionStorage.getItem('userInfo')) || {};
const user = ref({
  id: userInfo.id || null, // 修复：未登录时应该是null，而不是1
  nickname: userInfo.nickname || '用户',
  avatar: userInfo.avatar || 'https://via.placeholder.com/40'
});

// 用户位置信息（只在提交评论时获取，不提前获取）
const userLocation = ref('');

const commentInput = ref(null);
const newComment = ref('');
const comments = ref([]);
const uploadFiles = ref([]);
const showEmojiPicker = ref(false);
const replyToComment = ref({ id: null, nickname: '' });
const placeholder = ref('说点什么吧...');
const emojiPickerRef = ref(null); // 表情选择器组件引用
const imageUploadInput = ref(null); // 图片上传输入框引用
const isSubmitting = ref(false); // 评论提交状态，防止重复点击

// 关闭表情选择器
const handleEmojiClose = () => {
  showEmojiPicker.value = false;
};

// 点击外部关闭表情选择器的事件处理（优化版）
const handleClickOutside = (e) => {
  if (showEmojiPicker.value) {
    // 检查点击是否在表情按钮上
    const emojiBtn = e.target.closest('.emoji-btn');
    if (emojiBtn) {
      // 点击表情按钮时不关闭，让 toggleEmojiPicker 处理
      return;
    }

    // 检查点击是否在 input-actions 容器内
    const inputActions = e.target.closest('.input-actions');
    if (inputActions) {
      // 点击在容器内不关闭（包括表情选择器）
      return;
    }

    // 检查点击是否在输入框内
    const isClickInsideInput = commentInput.value && commentInput.value.contains(e.target);
    
    // 点击输入框外部且不在容器内时关闭
    if (!isClickInsideInput) {
      showEmojiPicker.value = false;
    }
  }
};

// 跳转到文章详细页面
const goToArticleDetail = () => {
  router.push(`/article/${props.articleId}`);
};

// 切换回复展开/收起
const toggleReplies = (comment) => {
  comment.showAllReplies = !comment.showAllReplies;
};

// 获取回复目标昵称
const getReplyTarget = (reply, parentComment) => {
  if (reply.parentId) {
    const commentMap = new Map();
    comments.value.forEach(comment => {
      commentMap.set(comment.id, comment);
      comment.replies.forEach(reply => {
        commentMap.set(reply.id, reply);
      });
    });

    const targetComment = commentMap.get(reply.parentId);
    return targetComment?.user?.nickname || '未知用户';
  }
  return parentComment.user?.nickname || '用户';
};

// 文件预览
const generatePreview = (file) => {
  return new Promise((resolve) => {
    const reader = new FileReader();
    reader.onload = (e) => {
      resolve(e.target.result);
    };
    reader.readAsDataURL(file);
  });
};

// 触发图片上传
const triggerImageUpload = () => {
  if (imageUploadInput.value) {
    imageUploadInput.value.click();
  }
};

// 处理图片上传
const handleImageUpload = async (event) => {
  const files = Array.from(event.target.files || []);
  if (files.length === 0) return;
  
  for (const file of files) {
    if (!file.type.startsWith('image/')) {
      ElMessage.error('请上传图片文件');
      continue;
    }

    if (file.size / 1024 / 1024 > 1) {
      ElMessage.error('图片大小不能超过1MB');
      continue;
    }

    const preview = await generatePreview(file);
    uploadFiles.value.push({
      file,
      preview
    });
  }
  
  // 清空input，允许重复选择同一文件
  if (imageUploadInput.value) {
    imageUploadInput.value.value = '';
  }
};

// 移除上传的文件
const removeUpload = (index) => {
  uploadFiles.value.splice(index, 1);
};

// 获取评论内容
const getCommentContent = () => {
  return newComment.value.replace(/<img[^>]+>/g, '').trim();
};

// 获取评论图片列表
const getCommentImages = (comment) => {
  if (!comment) return [];
  if (!comment.images) return [];
  try {
    if (typeof comment.images === 'string') {
      // 如果是乐观更新的评论，图片可能是base64格式的数组
      if (comment._isOptimistic) {
        try {
          const parsed = JSON.parse(comment.images);
          return Array.isArray(parsed) ? parsed : [];
        } catch (e) {
          // 如果不是JSON，可能是单个base64字符串
          return [comment.images];
        }
      }
      return JSON.parse(comment.images);
    }
    return Array.isArray(comment.images) ? comment.images : [];
  } catch (e) {
    console.warn('解析评论图片失败', e);
    return [];
  }
};

// 图片预览相关
const showImagePreview = ref(false);
const previewImageUrl = ref('');

// 预览图片（在本页放大显示）
const previewImage = (imageUrl) => {
  previewImageUrl.value = imageUrl;
  showImagePreview.value = true;
};

// 关闭图片预览
const closeImagePreview = () => {
  showImagePreview.value = false;
  previewImageUrl.value = '';
};

// 插入表情
const insertEmoji = (emoji) => {
  if (commentInput.value) {
    // 确保输入框获得焦点
    commentInput.value.focus();
    
    // 等待焦点设置完成
    nextTick(() => {
      const selection = window.getSelection();
      let range;
      
      // 检查是否有有效的选中范围，且选中范围在输入框内
      if (selection.rangeCount > 0) {
        range = selection.getRangeAt(0);
        // 检查选中范围是否在输入框内
        if (!commentInput.value.contains(range.commonAncestorContainer)) {
          // 如果不在输入框内，创建新的范围
          range = document.createRange();
          range.selectNodeContents(commentInput.value);
          range.collapse(false); // 移动到末尾
        }
      } else {
        // 没有选中范围，创建新的范围并移动到输入框末尾
        range = document.createRange();
        range.selectNodeContents(commentInput.value);
        range.collapse(false); // 移动到末尾
      }
      
      // 插入表情
      const emojiNode = document.createTextNode(emoji);
      range.insertNode(emojiNode);
      
      // 移动光标到表情后面
      range.setStartAfter(emojiNode);
      range.setEndAfter(emojiNode);
      selection.removeAllRanges();
      selection.addRange(range);
      
      // 手动触发输入事件，更新newComment
      const inputEvent = new Event('input', { bubbles: true });
      commentInput.value.dispatchEvent(inputEvent);
      
      // 关闭表情选择器
      showEmojiPicker.value = false;
    });
  }
};

// 切换表情选择器（在容器内展开，不需要定位）
const toggleEmojiPicker = (event) => {
  // 阻止事件冒泡，避免触发 handleClickOutside
  if (event) {
    event.stopPropagation();
  }
  
  showEmojiPicker.value = !showEmojiPicker.value;
};

// 开始回复评论
const startReply = (comment) => {
  replyToComment.value = {
    id: comment.id,
    nickname: comment.user?.nickname || '用户'
  };
  commentInput.value.focus();
};

// 取消回复
const cancelReply = () => {
  replyToComment.value = { id: null, nickname: '' };
};

// 重置表单
const resetForm = () => {
  commentInput.value.innerHTML = '';
  newComment.value = '';
  uploadFiles.value = [];
  replyToComment.value = { id: null, nickname: '' };
  placeholder.value = '说点什么吧...';
};

// 提交评论/回复（优化版：乐观显示 + 异步更新地理位置）
const submitComment = async () => {
  // 每次提交时都重新检查登录状态，确保获取最新的 token 和 userInfo
  const token = sessionStorage.getItem('token');
  const currentUserInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
  
  if (!token || !currentUserInfo.id) {
    ElMessageBox.confirm('请先登录以发表评论', '提示', {
      confirmButtonText: '登录',
      cancelButtonText: '取消',
      type: 'info'
    }).then(() => {
      openLoginDialog();
    }).catch(() => {
      // 取消操作
    });
    return;
  }
  
  // 更新本地 userInfo 和 user 引用
  Object.assign(userInfo, currentUserInfo);
  user.value.id = currentUserInfo.id;
  user.value.nickname = currentUserInfo.nickname || '用户';
  user.value.avatar = currentUserInfo.avatar || 'https://via.placeholder.com/40';

  const content = getCommentContent();
  if (content.length > 200) {
    ElMessage.warning('评论字数不能超过200字');
    return;
  }

  // 允许只发送图片，不需要文字内容
  if (!content.trim() && uploadFiles.value.length === 0) {
    ElMessage.warning('请输入评论内容或上传图片');
    return;
  }

  // 防止重复提交
  if (isSubmitting.value) {
    console.log('评论正在提交中，忽略重复点击');
    return;
  }

  // 立即设置提交状态，防止重复点击
  isSubmitting.value = true;
  
    // 保存评论内容，用于乐观显示
    const commentContent = content;
    const commentImages = uploadFiles.value.map(f => f.preview); // 保存图片预览（base64格式）
    const isReply = !!replyToComment.value.id;
    const parentCommentId = replyToComment.value.id;
    const parentNickname = replyToComment.value.nickname;
    
    // 保存图片文件，用于后续提交
    const imageFiles = [...uploadFiles.value];

  try {
    // 1. 立即乐观显示评论（不等待地理位置）
    const optimisticComment = {
      id: `temp-${Date.now()}`, // 临时ID
      content: commentContent,
      images: commentImages.length > 0 ? JSON.stringify(commentImages) : null, // 保存为JSON字符串格式
      user: {
        id: currentUserInfo.id,
        nickname: currentUserInfo.nickname || '用户',
        avatar: currentUserInfo.avatar || 'https://via.placeholder.com/40'
      },
      createdAt: new Date().toISOString(),
      location: '获取中...', // 临时位置，稍后更新
      _isOptimistic: true, // 标记为乐观更新
      _isUpdatingLocation: true, // 标记正在更新地理位置
      replies: [] // 如果是根评论，初始化回复数组
    };

    // 如果是回复，添加到对应评论的回复列表
    if (isReply) {
      const parentComment = comments.value.find(c => c.id === parentCommentId);
      if (parentComment) {
        if (!parentComment.replies) {
          parentComment.replies = [];
        }
        optimisticComment.parentId = parentCommentId;
        optimisticComment.replyTarget = parentNickname;
        parentComment.replies.push(optimisticComment);
        parentComment.showAllReplies = true; // 自动展开回复
      }
    } else {
      // 根评论，添加到列表顶部
      comments.value.unshift(optimisticComment);
    }

    // 立即显示成功提示
    ElMessage.success({
      message: isReply ? '回复发送成功' : '评论发布成功',
      duration: 2000,
      showClose: false
    });

    // 立即重置表单（用户可以看到评论已显示）
    resetForm();

    // 2. 异步获取地理位置（不阻塞提交）
    const locationPromise = getLocationText().catch(error => {
      console.warn('获取位置失败:', error);
      return '未知地区';
    });

    // 3. 准备FormData（先使用临时位置，稍后更新）
    const formData = new FormData();
    formData.append('content', commentContent || '');
    if (parentCommentId) {
      formData.append('parentId', parentCommentId.toString());
    }
    formData.append('location', '获取中...'); // 临时位置，稍后会在后端更新
    
    // 添加图片文件
    imageFiles.forEach((fileObj) => {
      formData.append('images', fileObj.file);
    });

    // 4. 提交评论（不等待地理位置，使用临时位置）
    const submitPromise = articleApi.commentArticles(props.articleId, formData);

    // 5. 等待提交完成（不等待地理位置，让它在后台继续获取）
    await submitPromise;

    // 6. 异步更新地理位置（不阻塞主流程，带超时处理）
    locationPromise.then(locationText => {
      // 确保在5秒内完成，如果超时会在location.js中返回默认值
      if (locationText && locationText !== '未知地区' && locationText !== '获取中...') {
        // 更新乐观显示的评论位置
        if (isReply) {
          const parentComment = comments.value.find(c => c.id === parentCommentId);
          if (parentComment && parentComment.replies) {
            const optimisticReply = parentComment.replies.find(r => r._isOptimistic);
            if (optimisticReply) {
              optimisticReply.location = locationText;
              optimisticReply._isUpdatingLocation = false;
            }
          }
        } else {
          const optimisticComment = comments.value.find(c => c._isOptimistic);
          if (optimisticComment) {
            optimisticComment.location = locationText;
            optimisticComment._isUpdatingLocation = false;
          }
        }
      } else {
        // 如果返回的是默认值，也要更新状态
        const finalLocation = locationText || '未知地区';
        if (isReply) {
          const parentComment = comments.value.find(c => c.id === parentCommentId);
          if (parentComment && parentComment.replies) {
            const optimisticReply = parentComment.replies.find(r => r._isOptimistic);
            if (optimisticReply) {
              optimisticReply.location = finalLocation;
              optimisticReply._isUpdatingLocation = false;
            }
          }
        } else {
          const optimisticComment = comments.value.find(c => c._isOptimistic);
          if (optimisticComment) {
            optimisticComment.location = finalLocation;
            optimisticComment._isUpdatingLocation = false;
          }
        }
      }
    }).catch(error => {
      console.warn('地理位置获取失败，使用默认值:', error);
      // 更新为未知地区
      const finalLocation = '未知地区';
      if (isReply) {
        const parentComment = comments.value.find(c => c.id === parentCommentId);
        if (parentComment && parentComment.replies) {
          const optimisticReply = parentComment.replies.find(r => r._isOptimistic);
          if (optimisticReply) {
            optimisticReply.location = finalLocation;
            optimisticReply._isUpdatingLocation = false;
          }
        }
      } else {
        const optimisticComment = comments.value.find(c => c._isOptimistic);
        if (optimisticComment) {
          optimisticComment.location = finalLocation;
          optimisticComment._isUpdatingLocation = false;
        }
      }
    });
    
    // 添加超时保护：5秒后强制更新为"未知地区"（防止一直显示"获取中"）
    setTimeout(() => {
      if (isReply) {
        const parentComment = comments.value.find(c => c.id === parentCommentId);
        if (parentComment && parentComment.replies) {
          const optimisticReply = parentComment.replies.find(r => r._isOptimistic && r._isUpdatingLocation);
          if (optimisticReply) {
            optimisticReply.location = '未知地区';
            optimisticReply._isUpdatingLocation = false;
          }
        }
      } else {
        const optimisticComment = comments.value.find(c => c._isOptimistic && c._isUpdatingLocation);
        if (optimisticComment) {
          optimisticComment.location = '未知地区';
          optimisticComment._isUpdatingLocation = false;
        }
      }
    }, 5000); // 5秒超时保护

    // 7. 重新获取评论列表（获取真实ID和完整数据）
    // 延迟一小段时间，确保后端已保存评论
    await new Promise(resolve => setTimeout(resolve, 300));
    await fetchComments();

    // 8. 通知父组件评论已添加，更新评论数
    emit('comment-added');

    // 9. 移除乐观更新的标记（真实数据已加载）
    // 延迟移除，确保真实数据已加载
    await nextTick();
    setTimeout(() => {
      if (isReply) {
        const parentComment = comments.value.find(c => c.id === parentCommentId);
        if (parentComment && parentComment.replies) {
          parentComment.replies = parentComment.replies.filter(r => !r._isOptimistic);
        }
      } else {
        comments.value = comments.value.filter(c => !c._isOptimistic);
      }
    }, 500);

  } catch (error) {
    console.error('提交评论失败', error);
    
    // 移除乐观显示的评论
    if (isReply) {
      const parentComment = comments.value.find(c => c.id === parentCommentId);
      if (parentComment && parentComment.replies) {
        parentComment.replies = parentComment.replies.filter(r => !r._isOptimistic);
      }
    } else {
      comments.value = comments.value.filter(c => !c._isOptimistic);
    }
    
    ElMessage.error({
      message: isReply ? '回复失败，请重试' : '发布评论失败，请重试',
      duration: 3000
    });
  } finally {
    isSubmitting.value = false; // 重置提交状态
  }
};

// 删除评论
const deleteComment = async (commentId, isReply = false, parentCommentId = null) => {
  try {
    await ElMessageBox.confirm(
      isReply ? '确定要删除这条回复吗？' : '确定要删除这条评论吗？',
      '确认删除',
      {
        type: 'warning',
        confirmButtonText: '删除',
        cancelButtonText: '取消'
      }
    );

    // 调用删除API
    await articleApi.deleteComment(commentId);
    
    ElMessage.success(isReply ? '回复已删除' : '评论已删除');
    
    // 从列表中移除
    if (isReply && parentCommentId) {
      // 删除回复
      const parentComment = comments.value.find(c => c.id === parentCommentId);
      if (parentComment && parentComment.replies) {
        parentComment.replies = parentComment.replies.filter(r => r.id !== commentId);
        // 如果回复列表为空，清空replies数组
        if (parentComment.replies.length === 0) {
          parentComment.replies = [];
        }
      }
    } else {
      // 删除主评论
      comments.value = comments.value.filter(c => c.id !== commentId);
    }
    
    // 通知父组件评论已删除，更新评论数
    emit('comment-added');
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评论失败:', error);
      ElMessage.error('删除失败，请重试');
    }
  }
};

// 格式化时间
const formatTime = (time) => {
  const date = new Date(time);
  const now = new Date();
  const diff = now - date;

  if (diff < 60 * 1000) return '刚刚';
  if (diff < 60 * 60 * 1000) return Math.floor(diff / (60 * 1000)) + '分钟前';
  if (diff < 24 * 60 * 60 * 1000) return Math.floor(diff / (60 * 60 * 1000)) + '小时前';
  return date.toLocaleDateString() + ' ' + date.toLocaleTimeString();
};



// 查看更多评论
const viewMoreComments = () => {
  window.location.href = `/article/${props.articleId}/comments`;
};

// 获取评论（支持详情页分页累加）
const isDetailMode = computed(() => props.detailMode);
const page = ref(1);
const pageSize = ref(10);
const lastCommentCount = ref(0); // 记录上次加载的评论数量，用于判断是否还有更多

const fetchComments = async () => {
  try {
    // 每次获取评论时，更新当前用户信息
    const currentUserInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
    if (currentUserInfo.id) {
      user.value.id = currentUserInfo.id;
      user.value.nickname = currentUserInfo.nickname || '用户';
      user.value.avatar = currentUserInfo.avatar || 'https://via.placeholder.com/40';
      Object.assign(userInfo, currentUserInfo);
    }
    
    const res = await articleApi.getCommentsByArticleId(props.articleId);
    const list = res?.data || [];
    
    if (isDetailMode.value) {
      // 详情模式：由于API不支持分页，直接替换而不是累加
      // 如果列表长度没有变化，说明没有更多数据了
      if (list.length === lastCommentCount.value && comments.value.length > 0) {
        // 评论数量没有变化，说明没有新数据
        hasMore.value = false;
        return;
      }
      
      // 第一次加载或评论数量有变化
      if (page.value === 1) {
        comments.value = list;
      } else {
        // 如果不是第一页，说明是加载更多，但由于API不支持分页，直接返回
        // 设置 hasMore 为 false，避免无限循环
        hasMore.value = false;
        return;
      }
      
      lastCommentCount.value = list.length;
      // 由于API不支持分页，无法判断是否还有更多，设置为false避免无限加载
      hasMore.value = false;
    } else {
      // 普通模式：直接替换
      comments.value = list;
    }
    
    // 处理头像URL和图片
    comments.value.forEach(comment => {
      comment.isLiked = false;
      // 确保comment.user.id是数字类型，便于比较
      if (comment.user && comment.user.id) {
        comment.user.id = Number(comment.user.id);
      }
      if (comment.user && comment.user.avatar && !comment.user.avatar.startsWith('http')) {
        comment.user.avatar = getFileUrl(comment.user.avatar);
      }
      // 解析图片JSON字符串
      if (comment.images && typeof comment.images === 'string') {
        try {
          comment.images = JSON.parse(comment.images);
        } catch (e) {
          console.warn('解析评论图片失败', e);
          comment.images = [];
        }
      }
      if (comment.replies && comment.replies.length) {
        comment.replies.forEach(reply => {
          reply.isLiked = false;
          // 确保reply.user.id是数字类型，便于比较
          if (reply.user && reply.user.id) {
            reply.user.id = Number(reply.user.id);
          }
          if (reply.user && reply.user.avatar && !reply.user.avatar.startsWith('http')) {
            reply.user.avatar = getFileUrl(reply.user.avatar);
          }
          // 解析回复图片JSON字符串
          if (reply.images && typeof reply.images === 'string') {
            try {
              reply.images = JSON.parse(reply.images);
            } catch (e) {
              console.warn('解析回复图片失败', e);
              reply.images = [];
            }
          }
        });
      }
    });
  } catch (error) {
    console.error('获取评论失败', error);
    ElMessage.error('获取评论失败');
    hasMore.value = false;
  }
};

// 处理输入事件
const handleInput = () => {
  newComment.value = commentInput.value.innerHTML;
};

// 输入框聚焦事件
const onInputFocus = () => {
  if (commentInput.value.innerHTML === placeholder.value) {
    commentInput.value.innerHTML = '';
  }
};

// 输入框失焦事件
const onInputBlur = () => {
  if (!commentInput.value.innerHTML.trim()) {
    commentInput.value.innerHTML = placeholder.value;
  }
};

// 获取当前用户ID（统一类型转换）
// 修复：只有在真正登录时（有token和userInfo.id）才返回用户ID
const currentUserId = computed(() => {
  // 首先检查是否有token，没有token说明未登录
  const token = sessionStorage.getItem('token');
  if (!token) {
    return null;
  }
  
  // 检查是否有用户信息
  const currentUserInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
  const userId = currentUserInfo.id || user.value.id;
  
  // 如果userId不存在或者是默认值，说明未登录
  if (!userId || userId === 1) {
    return null;
  }
  
  // 统一转换为数字类型进行比较
  return Number(userId);
});

// 检查是否是当前用户的评论（统一比较逻辑）
const isCurrentUserComment = (commentUser) => {
  // 首先检查是否登录
  const token = sessionStorage.getItem('token');
  if (!token) {
    return false; // 未登录，不显示删除按钮
  }
  
  // 获取当前用户ID（每次都重新获取，确保最新）
  const currentUserInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
  const currentId = currentUserInfo.id;
  
  if (!currentId) {
    return false; // 没有当前用户ID，不显示删除按钮
  }
  
  if (!commentUser || !commentUser.id) {
    return false;
  }
  
  // 统一转换为数字比较，并添加调试日志
  const commentUserId = Number(commentUser.id);
  const currentUserIdNum = Number(currentId);
  const isMatch = commentUserId === currentUserIdNum;
  
  if (process.env.NODE_ENV === 'development') {
    console.log('[删除按钮判断]', {
      commentUserId,
      currentUserIdNum,
      isMatch,
      commentUser,
      currentUserInfo
    });
  }
  
  return isMatch;
};

const displayedComments = computed(() => {
  return isDetailMode.value ? comments.value : comments.value.slice(0, 3);
});

// 监听sessionStorage中用户信息的变化
watch(() => {
  try {
    const token = sessionStorage.getItem('token');
    if (!token) return null; // 没有token说明未登录
    
    const currentUserInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
    return currentUserInfo.id || null;
  } catch {
    return null;
  }
}, (newId) => {
  // 用户信息变化时，更新本地user对象
  const token = sessionStorage.getItem('token');
  if (newId && token) {
    const currentUserInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
    user.value.id = Number(currentUserInfo.id);
    user.value.nickname = currentUserInfo.nickname || '用户';
    user.value.avatar = currentUserInfo.avatar || 'https://via.placeholder.com/40';
    Object.assign(userInfo, currentUserInfo);
  } else {
    // 用户未登录，清空user信息
    user.value.id = null;
    user.value.nickname = '用户';
    user.value.avatar = 'https://via.placeholder.com/40';
    // 清空userInfo对象
    Object.keys(userInfo).forEach(key => delete userInfo[key]);
  }
}, { immediate: true });

// 处理WebSocket文章状态更新（实时更新评论数）
const handleArticleStateUpdate = (updateData) => {
  console.log('[CommentSection] 收到文章状态更新:', updateData);
  if (!updateData) return;
  
  const { articleId, eventType, count } = updateData;
  const currentArticleId = props.articleId;
  
  // 只处理当前文章的评论更新
  if (articleId !== currentArticleId) return;
  
  if (eventType === 'COMMENT') {
    // 评论数更新，重新获取评论列表以显示新评论
    // 延迟一小段时间，确保后端已保存评论
    setTimeout(() => {
      fetchComments();
    }, 300);
    console.log('[CommentSection] 评论数已更新:', count);
  }
};

onMounted(() => {
  // 确保用户信息是最新的，只有在登录时才设置
  const token = sessionStorage.getItem('token');
  if (token) {
    const currentUserInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
    if (currentUserInfo.id) {
      user.value.id = Number(currentUserInfo.id); // 确保是数字类型
      user.value.nickname = currentUserInfo.nickname || '用户';
      user.value.avatar = currentUserInfo.avatar || 'https://via.placeholder.com/40';
      Object.assign(userInfo, currentUserInfo);
    }
  } else {
    // 未登录，确保user.id为null
    user.value.id = null;
  }
  
  fetchComments();
  // 不再在页面加载时获取位置，只在提交评论时获取
  commentInput.value.innerHTML = placeholder.value;
  document.addEventListener('click', handleClickOutside);
  if (isDetailMode.value) {
    window.addEventListener('scroll', onScrollLoadMore);
  }
  
  // 初始化WebSocket连接并注册文章状态更新监听
  if (!wsManager.isConnected) {
    wsManager.init();
  }
  wsManager.on('articleStateUpdate', handleArticleStateUpdate);
});

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside);
  if (isDetailMode.value) {
    window.removeEventListener('scroll', onScrollLoadMore);
  }
  
  // 移除WebSocket监听
  wsManager.off('articleStateUpdate', handleArticleStateUpdate);
});

// 触底加载
let ticking = false;
const hasMore = ref(false); // 由于API不支持分页，默认设置为false，避免无限加载
const loadingMore = ref(false);

const onScrollLoadMore = () => {
  // 由于API不支持分页，禁用触底加载功能，避免无限循环
  // 如果将来API支持分页，可以恢复此功能
  return;
  
  // 以下代码保留，供将来API支持分页时使用
  /*
  if (ticking || loadingMore.value || !hasMore.value) return;
  ticking = true;
  requestAnimationFrame(async () => {
    const nearBottom = window.innerHeight + window.scrollY >= document.body.offsetHeight - 200;
    if (nearBottom) {
      page.value += 1;
      loadingMore.value = true;
      await fetchComments();
      loadingMore.value = false;
    }
    ticking = false;
  });
  */
};

watch(comments, (newComments) => {
  newComments.forEach(comment => {
    if (comment.isLiked !== undefined) {
      const likeBtn = document.querySelector(`.like-btn[comment-id="${comment.id}"]`);
      if (likeBtn) {
        likeBtn.classList.toggle('active', comment.isLiked);
      }
    }
  }, { deep: true });
});
</script>

<style scoped>
.comment-section {
  position: relative;
  width: 95%;
  max-width: 800px;
  margin: 10px auto;
  padding: 14px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
  z-index: 10; /* 确保评论区有足够的z-index */
}



.comment-input-container {
  width: 100%;
  margin-bottom: 12px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 12px;
  padding: 10px;
  box-shadow: 0 1px 8px rgba(0, 0, 0, 0.03);
  border: 1px solid #e5e7eb;
  position: relative;
  overflow: hidden;
}

.comment-input-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(135deg, #87d068 0%, #66b347 100%);
  border-radius: 12px 12px 0 0;
}

.input-wrapper {
  position: relative;
  margin-bottom: 8px;
}

.comment-input {
  width: 95%;
  min-height: 36px;
  padding: 10px 14px;
  border: 2px solid #e5e7eb;
  border-radius: 10px;
  font-size: 14px;
  line-height: 1.4;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  transition: all 0.2s ease;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.02);
  resize: none;
  z-index: 20;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.comment-input:focus {
  outline: none;
  border-color: #87d068;
  background: #ffffff;
  box-shadow: 0 4px 20px rgba(135, 208, 104, 0.15), 0 0 0 3px rgba(135, 208, 104, 0.1);
  transform: translateY(-1px);
}

.comment-input[data-placeholder]:empty:before {
  content: attr(data-placeholder);
  color: #9ca3af;
  display: block;
  pointer-events: none;
}

.reply-hint-inline {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
  padding: 6px 10px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border: 1px solid #bae6fd;
  border-radius: 8px;
  font-size: 12px;
}

.reply-hint-inline .reply-label {
  color: #0369a1;
  font-weight: 500;
}

.reply-hint-inline .reply-nickname {
  color: #0c4a6e;
  font-weight: 600;
}

.reply-hint-inline .cancel-reply {
  color: #dc2626;
  cursor: pointer;
  padding: 2px 6px;
  border-radius: 4px;
  transition: all 0.2s ease;
  font-size: 14px;
  font-weight: bold;
  background: rgba(220, 38, 38, 0.1);
  border: none;
  margin-left: auto;
}

.reply-hint-inline .cancel-reply:hover {
  background: rgba(220, 38, 38, 0.2);
  transform: scale(1.1);
}

.input-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 6px;
  padding-top: 6px;
  border-top: 1px solid #e5e7eb;
  position: relative;
}

.input-actions-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
  width: 100%;
}

.input-actions-left {
  display: flex;
  align-items: center;
  gap: 4px;
}

.input-actions-right {
  display: flex;
  align-items: center;
  gap: 4px;
}

.emoji-btn, .image-btn, .submit-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 4px 8px;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  font-size: 11px;
  font-weight: 500;
  transition: all 0.2s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.03);
  position: relative;
  overflow: hidden;
}

.emoji-btn, .image-btn {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  color: #64748b;
  min-width: 28px;
  border: 1px solid #e2e8f0;
}

.emoji-btn:hover, .image-btn:hover {
  background: linear-gradient(135deg, #e2e8f0 0%, #cbd5e1 100%);
  color: #475569;
  transform: translateY(-1px);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.06);
}

.submit-btn {
  background: linear-gradient(135deg, #87d068 0%, #66b347 100%);
  color: white;
  font-weight: 600;
  box-shadow: 0 1px 6px rgba(135, 208, 104, 0.15);
  min-width: 50px;
  border: 1px solid #66b347;
  position: relative;
  overflow: hidden;
}

.submit-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.6s ease;
}

.submit-btn:hover::before {
  left: 100%;
}

.submit-btn:disabled,
.submit-btn.submitting {
  background: linear-gradient(135deg, #87d068 0%, #66b347 100%);
  color: white;
  cursor: not-allowed;
  box-shadow: 0 2px 8px rgba(135, 208, 104, 0.3);
  opacity: 0.9;
  position: relative;
}

.submit-btn.submitting {
  animation: submitting-pulse 1.5s ease-in-out infinite;
}

@keyframes submitting-pulse {
  0%, 100% {
    box-shadow: 0 2px 8px rgba(135, 208, 104, 0.3);
    transform: scale(1);
  }
  50% {
    box-shadow: 0 4px 16px rgba(135, 208, 104, 0.5);
    transform: scale(1.02);
  }
}

.submit-btn .is-loading {
  animation: rotating 1s linear infinite;
  margin-right: 4px;
}

@keyframes rotating {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.submit-btn:not(:disabled):hover {
  transform: translateY(-1px);
  box-shadow: 0 3px 8px rgba(135, 208, 104, 0.25);
  background: linear-gradient(135deg, #66b347 0%, #4a8c2a 100%);
}

.submit-btn:not(:disabled):active {
  transform: translateY(0px);
  box-shadow: 0 1px 4px rgba(135, 208, 104, 0.15);
}


/* 图片上传相关样式 */
.upload-container {
  display: flex;
  align-items: center;
  gap: 8px;
}

.image-btn {
  padding: 8px;
}

.preview-container {
  display: flex;
  gap: 8px;
}

.preview-item {
  position: relative;
  width: 56px;
  height: 56px;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.2s ease;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
}

.preview-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-item .remove-btn {
  position: absolute;
  top: -8px;
  right: -8px;
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 77, 79, 0.9);
  color: white;
  border-radius: 50%;
  cursor: pointer;
  font-size: 14px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.2s ease;
}

.preview-item .remove-btn:hover {
  background: #ff4d4f;
  transform: scale(1.1);
}

.comment-list {
  width: 100%;
}

.comment-item {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f3f4f6;
}

.comment-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.comment-item .comment-header {
  display: flex;
  align-items: flex-start;
  margin-bottom: 10px;
}

.comment-item .comment-avatar {
  width: 35px;
  height: 35px;
  border-radius: 50%;
  margin-right: 10px;
  object-fit: cover;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.comment-item .comment-meta {
  flex: 1;
}

.comment-item .author-info {
  display: flex;
  align-items: flex-start;
}

.comment-item .author-name {
  font-weight: 600;
  color: #1f2937;
  margin-right: 8px;
  font-size: 15px;
}

.comment-item .comment-content {
  margin-left: 0;
  line-height: 1.6;
  color: #374151;
  font-size: 15px;
}

.comment-item .comment-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #6b7280;
  margin-top: 10px;
}

.comment-item .comment-time-location {
  flex: 1;
}

.comment-item .comment-actions {
  display: flex;
  gap: 15px;
}

.comment-item .action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  background: none;
  border: none;
  color: #6b7280;
  cursor: pointer;
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.2s ease;
}

.comment-item .action-btn:hover {
  color: #87d068;
  background-color: rgba(135, 208, 104, 0.1);
}

.comment-item .action-btn .icon-style {
  font-size: 14px;
  transition: all 0.2s ease;
}

.comment-item .action-btn span {
  margin-left: 2px;
  font-size: 12px;
}

.comment-item .action-btn.delete-btn {
  color: #ef4444;
}

.comment-item .action-btn.delete-btn:hover {
  color: #dc2626;
  background-color: rgba(239, 68, 68, 0.1);
}

.reply-delete-btn {
  background: none;
  border: none;
  color: #ef4444;
  font-size: 10px;
  cursor: pointer;
  padding: 2px 4px;
  margin-left: 6px;
  border-radius: 3px;
  transition: all 0.2s ease;
  display: inline-flex;
  align-items: center;
}

.reply-delete-btn:hover {
  background-color: rgba(239, 68, 68, 0.1);
  color: #dc2626;
}

.reply-delete-btn .el-icon {
  font-size: 12px;
}


.comment-item .reply-list {
  margin-top: 8px;
  padding-left: 12px;
  border-left: 2px solid #e5e7eb;
  background: #fafafa;
  border-radius: 0 6px 6px 0;
  padding: 8px 12px;
  position: relative;
}

.comment-item .reply-list::before {
  content: '';
  position: absolute;
  left: -2px;
  top: 0;
  bottom: 0;
  width: 2px;
  background: linear-gradient(135deg, #87d068 0%, #66b347 100%);
  border-radius: 1px;
}

.comment-item .reply-list .reply-item.compact {
  margin-bottom: 6px;
  padding: 6px 8px;
  background: white;
  border-radius: 4px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  border: 1px solid #f0f0f0;
  transition: all 0.2s ease;
  position: relative;
}

.comment-item .reply-list .reply-item.compact:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
  border-color: #87d068;
}

.comment-item .reply-list .reply-item.compact:last-child {
  margin-bottom: 0;
}

/* 紧凑回复样式 - 单行格式 */
.reply-content-single-line {
  display: flex;
  align-items: center;
  margin-bottom: 3px;
}

.reply-avatar {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  margin-right: 4px;
  border: 1px solid #e5e7eb;
  object-fit: cover;
  flex-shrink: 0;
}

.reply-text {
  display: flex;
  align-items: center;
  flex: 1;
  font-size: 12px;
  line-height: 1.3;
}

.reply-author-name {
  font-weight: 600;
  color: #1f2937;
  margin-right: 2px;
}

.reply-target {
  color: #87d068;
  font-weight: 500;
  margin-right: 2px;
}

.reply-content-text {
  color: #374151;
  flex: 1;
}

.reply-time-location {
  font-size: 9px;
  color: #9ca3af;
  margin-left: 20px;
}

/* 地理位置加载中样式 */
.location-loading {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: #87d068;
  font-style: italic;
}

.location-loading .el-icon {
  font-size: 10px;
}

/* 评论图片样式 */
.comment-images, .reply-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}

.comment-image, .reply-image {
  width: 95px;
  height: 60px;
  border-radius: 8px;
  cursor: pointer;
  object-fit: cover;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.comment-image:hover, .reply-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 图片预览模态框样式 */
.image-preview-dialog {
  .el-dialog__body {
    padding: 20px;
    display: flex;
    justify-content: center;
    align-items: center;
    min-height: 400px;
  }
}

.image-preview-container {
  width: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}

.preview-image {
  max-width: 100%;
  max-height: 70vh;
  object-fit: contain;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
}

/* 展开/收起按钮 */
.reply-expand {
  margin-top: 4px;
  text-align: center;
}

.expand-btn {
  background: none;
  border: none;
  color: #87d068;
  font-size: 11px;
  cursor: pointer;
  padding: 2px 6px;
  border-radius: 3px;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 2px;
  margin: 0 auto;
}

.expand-btn:hover {
  background: rgba(135, 208, 104, 0.1);
  color: #66b347;
}

.expand-btn .el-icon {
  font-size: 10px;
}

/* 其他回复容器 */
.additional-replies {
  margin-top: 4px;
}

.no-comments {
  text-align: center;
  padding: 40px 20px;
  color: #9ca3af;
  background-color: #f9fafb;
  border-radius: 12px;
  margin-bottom: 20px;
}

.no-comments p {
  margin: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 16px;
  margin-bottom: 16px;
}

.no-comments button {
  padding: 10px 24px;
  background-color: #87d068;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s ease;
  font-weight: 500;
}

.no-comments button:hover {
  background-color: #66b347;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(135, 208, 104, 0.3);
}

.view-more {
  text-align: center;
  margin-top: 12px;
}

.view-more-btn {
  background: linear-gradient(135deg, #87d068 0%, #66b347 100%);
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 12px;
  cursor: pointer;
  font-size: 11px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 1px 4px rgba(135, 208, 104, 0.3);
}

.view-more-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(135, 208, 104, 0.4);
}

.view-more button:active {
  transform: translateY(1px);
}

.loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px;
  color: #666;
  font-size: 14px;
}

.no-more {
  text-align: center;
  padding: 16px;
  color: #999;
  font-size: 14px;
  font-style: italic;
}

/* 表情选择器包装器样式 */
.emoji-picker-wrapper {
  width: 100%;
  margin-top: 8px;
  padding: 0;
  display: flex;
  justify-content: center;
  align-items: flex-start;
}

/* 确保表情选择器在容器内正确显示 */
.emoji-picker-wrapper :deep(.emoji-picker-container) {
  width: 100%;
  max-width: 100%;
  height: auto;
  min-height: 280px;
  max-height: 350px;
}

/* 过渡动画 */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(-10px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* ========== 移动端 iOS 风格（2026 规范） ========== */
@media (max-width: 768px) {
  .comment-section {
    width: 100%;
    max-width: none;
    margin: 0;
    padding: max(12px, env(safe-area-inset-top)) max(16px, env(safe-area-inset-right)) max(20px, env(safe-area-inset-bottom)) max(16px, env(safe-area-inset-left));
    background: rgba(255, 255, 255, 0.72);
    backdrop-filter: blur(12px);
    -webkit-backdrop-filter: blur(12px);
    border-radius: 24px;
    border: none;
    box-shadow: 0 8px 24px -4px rgba(16, 185, 129, 0.15), 0 4px 12px -2px rgba(0, 0, 0, 0.06), inset 0 1px 0 0 rgba(255, 255, 255, 0.5);
    transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  }

  .comment-input-container {
    width: 100%;
    box-sizing: border-box;
    margin-bottom: 16px;
    padding: 14px;
    background: rgba(255, 255, 255, 0.9);
    backdrop-filter: blur(8px);
    -webkit-backdrop-filter: blur(8px);
    border-radius: 24px;
    border: none;
    box-shadow: 0 4px 16px -2px rgba(16, 185, 129, 0.12), inset 0 1px 0 0 rgba(255, 255, 255, 0.6);
  }

  .input-wrapper {
    width: 100%;
  }

  .comment-input-container::before {
    border-radius: 24px 24px 0 0;
  }

  .comment-input {
    width: 100% !important;
    max-width: 100%;
    box-sizing: border-box;
    border-radius: 16px;
    min-height: 44px;
    padding: 12px 16px;
    font-size: 15px;
    transition: all 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  }

  .comment-input:focus {
    box-shadow: 0 4px 20px rgba(16, 185, 129, 0.15), 0 0 0 3px rgba(16, 185, 129, 0.1);
  }

  .input-actions {
    border-top: none;
    padding-top: 10px;
    margin-top: 10px;
    gap: 10px;
  }

  .emoji-btn,
  .image-btn,
  .submit-btn {
    border-radius: 16px;
    padding: 8px 12px;
    transition: transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1), box-shadow 0.3s ease;
  }

  .emoji-btn:active,
  .image-btn:active {
    transform: scale(0.95);
  }

  .submit-btn:not(:disabled):active {
    transform: scale(0.96);
  }

  .comment-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .comment-item {
    margin-bottom: 0;
    padding: 14px 16px;
    padding-bottom: 14px;
    border-bottom: none;
    border-radius: 20px;
    background: rgba(255, 255, 255, 0.85);
    box-shadow: 0 2px 12px -2px rgba(16, 185, 129, 0.08), inset 0 1px 0 0 rgba(255, 255, 255, 0.5);
    transition: transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1), box-shadow 0.3s ease;
  }

  .comment-item:last-child {
    margin-bottom: 0;
    padding-bottom: 14px;
  }

  .comment-item .comment-avatar {
    width: 40px;
    height: 40px;
    border-radius: 50%;
  }

  .comment-item .reply-list {
    border-left: none;
    border-radius: 16px;
    padding: 10px 12px;
    margin-top: 10px;
    background: rgba(240, 253, 244, 0.6);
    box-shadow: inset 0 1px 0 0 rgba(255, 255, 255, 0.4);
  }

  .comment-item .reply-list::before {
    display: none;
  }

  .comment-item .reply-list .reply-item.compact {
    border-radius: 12px;
    border: none;
    box-shadow: 0 1px 4px rgba(16, 185, 129, 0.06);
  }

  .action-btn {
    transition: transform 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  }

  .action-btn:active {
    transform: scale(0.95);
  }
}
</style>