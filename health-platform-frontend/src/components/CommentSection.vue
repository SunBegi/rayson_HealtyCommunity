<template>
  <div class="comment-section relative">
    <!-- 表情选择器 - 使用外部组件 -->
    <transition name="fade-slide">
      <EmojiPicker
          v-show="showEmojiPicker"
          @select="insertEmoji"
          @close="showEmojiPicker = false"
          ref="emojiPickerRef"
      />
    </transition>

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
        <!-- 回复提示 -->
        <div v-if="replyToComment.id" class="reply-hint">
          回复 <span class="reply-nickname">{{ replyToComment.nickname }}</span>:
          <button @click="cancelReply" class="cancel-reply">取消</button>
        </div>
      </div>
      <div class="input-actions">
        <button class="emoji-btn" @click="toggleEmojiPicker">
          <el-icon :size="18"><Picture /></el-icon>
        </button>
        <div class="upload-container">


          <input type="file" id="imageUpload" accept="image/*" multiple @change="handleImageUpload" style="display: none;">
          <div class="preview-container" v-if="uploadFiles.length">
            <div v-for="(file, index) in uploadFiles" :key="index" class="preview-item">
              <img :src="file.preview" alt="预览图" />
              <span class="remove-btn" @click="removeUpload(index)">×</span>
            </div>
          </div>
        </div>
        <el-checkbox v-model="forward" class="forward-check">
          <span style="color: #87d068;">同时转发</span>
        </el-checkbox>
        <button
            class="submit-btn"
            :disabled="!getCommentContent().trim()"
            @click="submitComment"
        >
          {{ replyToComment.id ? '回复' : '评论' }}
        </button>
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
              <div class="comment-content" v-html="comment.content"></div>
            </div>
          </div>
        </div>

        <!-- 时间和地点与操作按钮同一行 -->
        <div class="comment-footer">
          <div class="comment-time-location">
            {{ formatTime(comment.createdAt) }} 来自 {{ comment.location || '未知' }}
          </div>
          <div class="comment-actions">
            <button class="action-btn reply-btn" @click="startReply(comment)">
              <el-icon class="icon-style"><EditPen /></el-icon>
              <span v-if="comment.replies && comment.replies.length">{{ comment.replies.length }}</span>
            </button>
            <button class="action-btn forward-btn" @click="forwardComment(comment)">
              <el-icon class="icon-style"><ArrowRight /></el-icon>
            </button>
            <button class="action-btn like-btn" @click="likeComment(comment)" :class="{ active: comment.isLiked }">
              <svg xmlns="http://www.w3.org/2000/svg" class="icon-style" width="16" height="16" viewBox="0 0 24 24" fill="none" :stroke="comment.isLiked ? '#ff4d4f' : '#87d068'" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/></svg>
              <span>{{ comment.commentLikeCount || 0 }}</span>
            </button>
          </div>
        </div>

        <!-- 回复列表 -->
        <div v-if="comment.replies && comment.replies.length" class="reply-list">
          <div v-for="(reply, replyIdx) in comment.replies" :key="reply.id" class="reply-item">
            <div class="reply-header">
              <span class="reply-author">{{ reply.user?.nickname || '用户' }}</span>
              <span class="reply-to">回复</span>
              <span class="reply-target">{{ getReplyTarget(reply, comment) }}</span>
            </div>
            <div class="reply-content" v-html="reply.content"></div>
            <div class="reply-time">{{ formatTime(reply.createdAt) }}</div>
          </div>
        </div>
      </div>

      <div v-if="comments.length > 5" class="view-more">
        <button @click="viewMoreComments">查看更多评论</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, onUnmounted, watch } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import axios from 'axios';
import { articleApi } from "@/api/article.js";
import {EditPen, ArrowRight, Picture, Promotion} from '@element-plus/icons-vue';
import EmojiPicker from './EmojiPicker.vue'; // 导入表情选择器组件

const props = defineProps({
  articleId: {
    type: Number,
    required: true
  }
});

const userInfo = JSON.parse(sessionStorage.getItem('userInfo')) || {};
const user = ref({
  id: userInfo.id || 1,
  nickname: userInfo.nickname || '用户',
  avatar: userInfo.avatar || 'https://via.placeholder.com/40'
});

const commentInput = ref(null);
const newComment = ref('');
const comments = ref([]);
const uploadFiles = ref([]);
const showEmojiPicker = ref(false);
const forward = ref(false);
const replyToComment = ref({ id: null, nickname: '' });
const placeholder = ref('说点什么吧...');
const emojiPickerRef = ref(null); // 表情选择器组件引用

// 关闭表情选择器
const handleEmojiClose = () => {
  showEmojiPicker.value = false;
};

// 点击外部关闭表情选择器的事件处理（优化版）
const handleClickOutside = (e) => {
  if (showEmojiPicker.value) {
    // 确保组件已挂载
    if (!emojiPickerRef.value) return;

    const isClickInsideInput = commentInput.value && commentInput.value.contains(e.target);
    const isClickInsidePicker = emojiPickerRef.value.$el.contains(e.target);

    // 点击表情选择器内部不关闭
    if (!isClickInsideInput && !isClickInsidePicker) {
      showEmojiPicker.value = false;
    }
  }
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

// 处理图片上传
const handleImageUpload = async (event) => {
  const files = Array.from(event.target.files);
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
};

// 移除上传的文件
const removeUpload = (index) => {
  uploadFiles.value.splice(index, 1);
};

// 获取评论内容
const getCommentContent = () => {
  return newComment.value.replace(/<img[^>]+>/g, '').trim();
};

// 插入表情
const insertEmoji = (emoji) => {
  if (commentInput.value) {
    const selection = window.getSelection();
    if (selection.rangeCount > 0) {
      const range = selection.getRangeAt(0);
      const emojiNode = document.createTextNode(emoji);
      range.insertNode(emojiNode);
      range.setStartAfter(emojiNode);
      range.setEndAfter(emojiNode);
      selection.removeAllRanges();
      selection.addRange(range);
      commentInput.value.focus();

      // 手动触发输入事件
      const inputEvent = new Event('input', { bubbles: true });
      commentInput.value.dispatchEvent(inputEvent);
    }
    showEmojiPicker.value = false;
  }
};

// 切换表情选择器（优化定位）
const toggleEmojiPicker = () => {
  showEmojiPicker.value = !showEmojiPicker.value;

  nextTick(() => {
    if (showEmojiPicker.value && commentInput.value) {
      // 确保组件已挂载
      if (!emojiPickerRef.value) return;

      // 获取输入框位置
      const inputRect = commentInput.value.getBoundingClientRect();
      const picker = emojiPickerRef.value.$el;

      // 计算表情选择器位置（显示在输入框下方）
      let top = inputRect.bottom + window.scrollY + 10;
      const left = inputRect.left + window.scrollX;

      // 获取表情选择器尺寸
      const pickerRect = picker.getBoundingClientRect();

      // 确保选择器完全在视口内
      if (top + pickerRect.height > window.innerHeight) {
        top = inputRect.top - pickerRect.height - 10;
      }

      // 防止选择器显示在页面顶部之外
      if (top < 0) {
        top = inputRect.bottom + window.scrollY + 10;
      }

      // 应用定位样式
      picker.style.top = `${top}px`;
      picker.style.left = `${left}px`;
      picker.style.zIndex = '1000'; // 确保选择器显示在最上层
    }
  });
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
  forward.value = false;
  replyToComment.value = { id: null, nickname: '' };
  placeholder.value = '说点什么吧...';
};

// 提交评论/回复
const submitComment = async () => {
  if (!userInfo.id) {
    ElMessageBox.confirm('请先登录以发表评论', '提示', {
      confirmButtonText: '登录',
      cancelButtonText: '取消',
      type: 'info'
    }).then(() => {
      window.location.href = '/login';
    }).catch(() => {
      // 取消操作
    });
    return;
  }

  const content = getCommentContent();
  if (content.length > 200) {
    ElMessage.warning('评论字数不能超过200字');
    return;
  }

  if (!content.trim()) {
    ElMessage.warning('请输入评论内容');
    return;
  }

  try {
    const requestData = {
      content,
      replyId: replyToComment.value.id,
      forward: forward.value,
      images: uploadFiles.value.map(file => file.file)
    };

    await articleApi.commentArticles(props.articleId, requestData);
    await new Promise(resolve => setTimeout(resolve, 500));

    resetForm();
    await fetchComments();

    ElMessage.success(replyToComment.value.id ? '回复成功' : '评论发布成功');
  } catch (error) {
    console.error('提交评论失败', error);
    ElMessage.error(replyToComment.value.id ? '回复失败' : '发布评论失败');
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

// 点赞评论
const likeComment = (comment) => {
  if (!userInfo.id) {
    ElMessageBox.confirm('请先登录以点赞', '提示', {
      confirmButtonText: '登录',
      cancelButtonText: '取消',
      type: 'info'
    }).then(() => {
      window.location.href = '/login';
    }).catch(() => {
      // 取消操作
    });
    return;
  }

  comment.isLiked = !comment.isLiked;
  comment.commentLikeCount = comment.isLiked
      ? (comment.commentLikeCount || 0) + 1
      : (comment.commentLikeCount || 0) - 1;

  axios[comment.isLiked ? 'post' : 'delete'](`/api/comments/${comment.id}/like`)
      .catch(error => {
        console.error('点赞操作失败', error);
        ElMessage.error('操作失败');
        comment.isLiked = !comment.isLiked;
        comment.commentLikeCount = comment.isLiked
            ? (comment.commentLikeCount || 0) + 1
            : (comment.commentLikeCount || 0) - 1;
      });
};

// 转发评论
const forwardComment = (comment) => {
  if (!userInfo.id) {
    ElMessageBox.confirm('请先登录以转发', '提示', {
      confirmButtonText: '登录',
      cancelButtonText: '取消',
      type: 'info'
    }).then(() => {
      window.location.href = '/login';
    }).catch(() => {
      // 取消操作
    });
    return;
  }

  axios.post(`/api/comments/${comment.id}/forward`).then(() => {
    ElMessage.success('转发成功');
  }).catch(error => {
    console.error('转发失败', error);
    ElMessage.error('转发失败');
  });
};

// 查看更多评论
const viewMoreComments = () => {
  window.location.href = `/article/${props.articleId}/comments`;
};

// 获取评论
const fetchComments = async () => {
  try {
    const res = await articleApi.getCommentsByArticleId(props.articleId);
    comments.value = res.data;

    comments.value.forEach(comment => {
      comment.isLiked = false;
      if (comment.user && comment.user.avatar && !comment.user.avatar.startsWith('http')) {
        comment.user.avatar = 'http://localhost:8080' + comment.user.avatar;
      }
      if (comment.replies && comment.replies.length) {
        comment.replies.forEach(reply => {
          reply.isLiked = false;
          if (reply.user && reply.user.avatar && !reply.user.avatar.startsWith('http')) {
            reply.user.avatar = 'http://localhost:8080' + reply.user.avatar;
          }
        });
      }
    });
  } catch (error) {
    console.error('获取评论失败', error);
    ElMessage.error('获取评论失败');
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

const displayedComments = computed(() => {
  return comments.value.slice(0, 5);
});

onMounted(() => {
  fetchComments();
  commentInput.value.innerHTML = placeholder.value;
  document.addEventListener('click', handleClickOutside);
});

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside);
});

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
  margin-bottom: 24px;
}

.input-wrapper {
  position: relative;
  margin-bottom: 16px;
}

.comment-input {
  width: 95%;
  min-height: 30px;
  padding: 16px 20px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 16px;
  line-height: 1.5;
  background: #f9fafb;
  transition: all 0.2s ease;
  box-shadow: inset 0 2px 5px rgba(0, 0, 0, 0.05);
  resize: none;
  z-index: 20; /* 确保输入框z-index足够 */
}

.comment-input:focus {
  outline: none;
  border-color: #87d068;
  background: white;
  box-shadow: inset 0 2px 5px rgba(0, 0, 0, 0.05), 0 0 0 2px rgba(135, 208, 104, 0.2);
}

.comment-input[data-placeholder]:empty:before {
  content: attr(data-placeholder);
  color: #9ca3af;
  display: block;
  pointer-events: none;
}

.reply-hint {
  position: absolute;
  top: -28px;
  left: 0;
  font-size: 14px;
  color: #6b7280;
  background: white;
  padding: 4px 12px;
  border-radius: 6px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  z-index: 30;
}

.reply-hint .reply-nickname {
  font-weight: 600;
  color: #1f2937;
}

.reply-hint .cancel-reply {
  color: #87d068;
  margin-left: 8px;
  cursor: pointer;
  padding: 2px 6px;
  border-radius: 4px;
  transition: all 0.2s ease;
}

.reply-hint .cancel-reply:hover {
  background-color: rgba(135, 208, 104, 0.1);
}

.input-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
}

.emoji-btn, .image-btn, .submit-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 8px 16px;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s ease;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
}

.emoji-btn, .image-btn {
  background: #f3f4f6;
  color: #6b7280;
  min-width: 40px;
}

.emoji-btn:hover, .image-btn:hover {
  background: #e5e7eb;
  color: #1f2937;
}

.submit-btn {
  background: linear-gradient(135deg, #87d068 0%, #66b347 100%);
  color: white;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(135, 208, 104, 0.3);
  min-width: 80px;
}

.submit-btn:disabled {
  background: #d1d5db;
  color: #9ca3af;
  cursor: not-allowed;
  box-shadow: none;
}

.submit-btn:not(:disabled):hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(135, 208, 104, 0.4);
}

.submit-btn:active {
  transform: translateY(1px);
  box-shadow: 0 2px 6px rgba(135, 208, 104, 0.2);
}

.forward-check {
  margin-right: 10px;
  flex-shrink: 0;
}

.forward-check .el-checkbox__label {
  color: #87d068;
  font-size: 14px;
  font-weight: 500;
}

.forward-check .el-checkbox__inner {
  border-color: #d1fae5;
  background-color: #d1fae5;
  transition: all 0.2s ease;
}

.forward-check .el-checkbox__inner:hover {
  border-color: #a7f3d0;
}

.forward-check .el-checkbox__inner.is-checked {
  background-color: #87d068;
  border-color: #87d068;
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

.comment-item .action-btn.like-btn.active {
  color: #ff4d4f;
}

.comment-item .action-btn.like-btn.active .icon-style {
  transform: scale(1.1);
}

.comment-item .action-btn.like-btn.active svg {
  fill: #ff4d4f;
  stroke: #ff4d4f;
}

.comment-item .reply-list {
  margin-top: 15px;
  padding-left: 24px;
  border-left: 2px solid #f3f4f6;
}

.comment-item .reply-list .reply-item {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.comment-item .reply-list .reply-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.comment-item .reply-list .reply-item .reply-header {
  font-size: 12px;
  color: #6b7280;
  margin-bottom: 5px;
}

.comment-item .reply-list .reply-item .reply-header .reply-author {
  font-weight: 600;
  color: #1f2937;
  margin-right: 4px;
}

.comment-item .reply-list .reply-item .reply-header .reply-to {
  margin-right: 4px;
  color: #9ca3af;
}

.comment-item .reply-list .reply-item .reply-header .reply-target {
  font-weight: 600;
  color: #1f2937;
}

.comment-item .reply-list .reply-item .reply-content {
  margin: 5px 0;
  font-size: 14px;
  line-height: 1.6;
  color: #374151;
}

.comment-item .reply-list .reply-item .reply-time {
  font-size: 11px;
  color: #9ca3af;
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
  margin-top: 20px;
}

.view-more button {
  padding: 12px 32px;
  border: 2px solid #87d068;
  color: #87d068;
  background: none;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.2s ease;
  font-weight: 600;
  font-size: 15px;
}

.view-more button:hover {
  background: #87d068;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(135, 208, 104, 0.2);
}

.view-more button:active {
  transform: translateY(1px);
}
</style>