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
        <!-- 回复提示 - 移到输入框内部 -->
        <div v-if="replyToComment.id" class="reply-hint-inline">
          <span class="reply-label">回复</span>
          <span class="reply-nickname">{{ replyToComment.nickname }}</span>
          <button @click="cancelReply" class="cancel-reply">×</button>
        </div>
      </div>
      <div class="input-actions">
        <div class="input-actions-left">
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
        </div>
        <div class="input-actions-right">
          <button
              class="submit-btn"
              :disabled="!getCommentContent().trim()"
              @click="submitComment"
          >
            {{ replyToComment.id ? '回复' : '评论' }}
          </button>
        </div>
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
            {{ formatTime(comment.createdAt) }} 来自 {{ comment.location || userLocation }}
          </div>
          <div class="comment-actions">
            <button class="action-btn reply-btn" @click="startReply(comment)">
              <el-icon class="icon-style"><ChatDotRound /></el-icon>
              <span v-if="comment.replies && comment.replies.length">{{ comment.replies.length }}</span>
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
                <span class="reply-content-text" v-html="comment.replies[0].content"></span>
              </span>
            </div>
            <div class="reply-time-location">
              {{ formatTime(comment.replies[0].createdAt) }} 来自 {{ comment.replies[0].location || userLocation }}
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
                  <span class="reply-content-text" v-html="reply.content"></span>
                </span>
              </div>
              <div class="reply-time-location">
                {{ formatTime(reply.createdAt) }} 来自 {{ reply.location || userLocation }}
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, onUnmounted, watch } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import axios from '@/utils/axios.js';
import { useRouter } from 'vue-router';
import { articleApi } from "@/api/article.js";
import {Picture, Promotion, ChatDotRound, ArrowDown, ArrowUp, Loading} from '@element-plus/icons-vue';
import EmojiPicker from './EmojiPicker.vue'; // 导入表情选择器组件
import { getUserLocation, getLocationText } from '@/utils/location';
import { getFileUrl } from '@/utils/filePath';

const props = defineProps({
  articleId: { type: Number, required: true },
  detailMode: { type: Boolean, default: false }
});

const emit = defineEmits(['comment-added']);
const router = useRouter();
const userInfo = JSON.parse(sessionStorage.getItem('userInfo')) || {};
const user = ref({
  id: userInfo.id || 1,
  nickname: userInfo.nickname || '用户',
  avatar: userInfo.avatar || 'https://via.placeholder.com/40'
});

// 用户位置信息
const userLocation = ref('获取中...');

// 获取用户位置信息
const loadUserLocation = async () => {
  try {
    const location = await getLocationText();
    userLocation.value = location;
  } catch (error) {
    console.warn('获取位置失败:', error);
    userLocation.value = '未知地区';
  }
};

const commentInput = ref(null);
const newComment = ref('');
const comments = ref([]);
const uploadFiles = ref([]);
const showEmojiPicker = ref(false);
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
  replyToComment.value = { id: null, nickname: '' };
  placeholder.value = '说点什么吧...';
};

// 提交评论/回复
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
      router.push('/login');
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

  if (!content.trim()) {
    ElMessage.warning('请输入评论内容');
    return;
  }

  try {
    const requestData = {
      content,
      parentId: replyToComment.value.id, // 修复：使用parentId而不是replyId
      images: uploadFiles.value.map(file => file.file),
      location: userLocation.value // 添加位置信息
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



// 查看更多评论
const viewMoreComments = () => {
  window.location.href = `/article/${props.articleId}/comments`;
};

// 获取评论（支持详情页分页累加）
const isDetailMode = computed(() => props.detailMode);
const page = ref(1);
const pageSize = ref(10);

const fetchComments = async () => {
  try {
    const res = await articleApi.getCommentsByArticleId(props.articleId);
    const list = res?.data || [];
    
    if (isDetailMode.value) {
      // 详情模式：分页累加
      if (page.value === 1) {
        comments.value = [];
      }
      comments.value = comments.value.concat(list);
      
      // 判断是否还有更多数据
      hasMore.value = list.length >= pageSize.value;
    } else {
      // 普通模式：直接替换
      comments.value = list;
    }
    
    // 处理头像URL
    comments.value.forEach(comment => {
      comment.isLiked = false;
      if (comment.user && comment.user.avatar && !comment.user.avatar.startsWith('http')) {
        comment.user.avatar = getFileUrl(comment.user.avatar);
      }
      if (comment.replies && comment.replies.length) {
        comment.replies.forEach(reply => {
          reply.isLiked = false;
          if (reply.user && reply.user.avatar && !reply.user.avatar.startsWith('http')) {
            reply.user.avatar = getFileUrl(reply.user.avatar);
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

const displayedComments = computed(() => {
  return isDetailMode.value ? comments.value : comments.value.slice(0, 3);
});

onMounted(() => {
  fetchComments();
  loadUserLocation();
  commentInput.value.innerHTML = placeholder.value;
  document.addEventListener('click', handleClickOutside);
  if (isDetailMode.value) {
    window.addEventListener('scroll', onScrollLoadMore);
  }
});

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside);
  if (isDetailMode.value) {
    window.removeEventListener('scroll', onScrollLoadMore);
  }
});

// 触底加载
let ticking = false;
const hasMore = ref(true);
const loadingMore = ref(false);

const onScrollLoadMore = () => {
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
  align-items: center;
  justify-content: space-between;
  gap: 6px;
  margin-top: 6px;
  padding-top: 6px;
  border-top: 1px solid #e5e7eb;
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
}

.submit-btn:disabled {
  background: linear-gradient(135deg, #d1d5db 0%, #9ca3af 100%);
  color: #6b7280;
  cursor: not-allowed;
  box-shadow: none;
  transform: none;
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
</style>