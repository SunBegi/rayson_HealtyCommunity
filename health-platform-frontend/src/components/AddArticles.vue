<template>
  <div class="post-creator">
    <!-- 内容输入区 -->
    <div class="post-input-wrapper">
      <el-input
          ref="title"
          type="text"
          v-model="form.title"
          placeholder="输入标题..."
          resize="none"
          class="title-input"
          :class="{ 'input-error': showTitleError }"
          @focus="showTitleError = false"
      />
      <el-input
          ref="textareaRef"
          v-model="form.content"
          type="textarea"
          :rows="3"
          placeholder="分享你的想法..."
          resize="none"
          class="post-input"
          :autosize="{ minRows: 3, maxRows: 6 }"
      />
    </div>

    <!-- 类别标签 -->
    <div class="category-tags" v-if="selectedCategory">
      <el-tag
          type="info"
          closable
          @close="selectedCategory = null"
          class="category-tag"
      >
        {{ selectedCategory.name }}
      </el-tag>
    </div>

    <!-- 媒体预览 -->
    <transition-group
        name="staggered-fade"
        tag="div"
        class="media-preview"
        v-if="localFiles.length"
    >
      <div
          v-for="(item, i) in localFiles"
          :key="item.id"
          class="media-item"
          :style="`--index: ${i}`"
      >
        <div class="preview-wrapper">
          <img
              v-if="item.type === 'image'"
              :src="item.preview"
              class="media-preview"
          >
          <video
              v-else
              :src="item.preview"
              controls
              playsinline
              class="media-preview"
          ></video>
          <div class="upload-overlay" v-if="!item.serverUrl">
            <!-- 上传进度条（仅在上传时显示） -->
            <el-progress
                v-if="item.uploadProgress > 0 && item.uploadProgress < 100 && !item.uploadError"
                class="upload-progress"
                :percentage="item.uploadProgress"
                :stroke-width="8"
                text-inside
            />
            
            <!-- 状态图标和文字 -->
            <div class="upload-status">
              <el-icon v-if="item.uploadError" class="error-icon"><Close /></el-icon>
              <el-icon v-else-if="item.uploadProgress > 0 && item.uploadProgress < 100" class="loading-icon"><Loading /></el-icon>
              <el-icon v-else class="waiting-icon"><Clock /></el-icon>
            </div>
            <div class="upload-text">
              {{ item.uploadError ? '上传失败' : 
                 item.uploadProgress > 0 && item.uploadProgress < 100 ? '上传中...' : '等待上传...' }}
            </div>
          </div>
        </div>
        <el-icon class="remove-btn" @click="removeMedia(i)">
          <Close />
        </el-icon>
      </div>
    </transition-group>

    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="left-tools">
        <!-- 类别选择 -->
        <el-tooltip content="文章类别" placement="top">
          <el-dropdown trigger="click" @command="handleCategorySelect">
            <el-button text circle :class="{ 'active-tool': selectedCategory }">
              <el-icon :size="18"><Collection /></el-icon>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item
                    v-for="category in categories"
                    :key="category.id"
                    :command="category"
                    :class="{ active: selectedCategory?.id === category.id }"
                >
                  {{ category.name}}
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </el-tooltip>

        <el-tooltip content="表情" placement="top">
          <el-button text circle @click="toggleEmoji">
            <el-icon :size="18"><Promotion /></el-icon>
          </el-button>
        </el-tooltip>

        <el-tooltip content="图片" placement="top">
          <el-upload
              action="/api/upload"
              :data="{ type: 'image' }"
              :show-file-list="false"
              :on-change="handleImageSelect"
              accept="image/*"
              :auto-upload="false"
              :disabled="localFiles.length >= 9"
          >
            <el-button text circle :disabled="localFiles.length >= 9">
              <el-icon :size="18"><Picture /></el-icon>
            </el-button>
          </el-upload>
        </el-tooltip>

        <el-tooltip content="视频" placement="top">
          <el-upload
              action="/api/upload"
              :data="{ type: 'video' }"
              :show-file-list="false"
              :on-change="handleVideoSelect"
              accept="video/*"
              :auto-upload="false"
              :disabled="localFiles.length >= 9"
          >
            <el-button text circle :disabled="localFiles.length >= 9">
              <el-icon :size="18"><VideoCamera /></el-icon>
            </el-button>
          </el-upload>
        </el-tooltip>

        <el-tooltip content="添加话题" placement="top">
          <el-button text circle @click="insertTopic">
            <el-icon :size="18"><PriceTag /></el-icon>
          </el-button>
        </el-tooltip>
      </div>

      <div class="right-tools">
        <el-select
            v-model="form.visibility"
            size="small"
            style="width: 110px"
            popper-class="visibility-select"
        >
          <el-option label="公开" value="public" />
          <el-option label="仅粉丝" value="followers" />
          <el-option label="仅自己" value="private" />
        </el-select>

        <el-button
            type="primary"
            size="small"
            @click="submit"
            :loading="loading"
            class="submit-btn"
            :class="{ 'pulse-animation': shouldPulse }"
        >
          <template #loading>
            <span class="loading-text">发布中</span>
          </template>
          <span v-if="!loading">发布</span>
        </el-button>
      </div>
    </div>

    <!-- 表情选择器 -->
    <transition name="fade-slide">
      <EmojiPicker
          v-show="showEmoji"
          @select="addEmoji"
          @close="showEmoji = false"
      />
    </transition>
  </div>
</template>

<script setup>
import { ref, nextTick, computed, watch } from 'vue'
import { Close, Promotion, Picture, PriceTag, VideoCamera, Collection, Loading, Clock } from '@element-plus/icons-vue'
import EmojiPicker from './EmojiPicker.vue'
import { ElMessage } from "element-plus";
import axios from '@/utils/axios.js';
import { emitter } from "@/utils/eventBus.js";

const form = ref({
  title: '',
  content: '',
  tags: [],
  media: [],
  visibility: 'public',
})

const categories = ref([
  { id: 1, name: '健康知识' },
  { id: 2, name: '日常生活' },
  { id: 3, name: '健身锻炼' },
  { id: 4, name: '其他' }
])

const selectedCategory = ref(null)
const loading = ref(false)
const showEmoji = ref(false)
const textareaRef = ref(null)
const showTitleError = ref(false)
const lastSubmitTime = ref(0)

const localFiles = ref([])

// 计算属性：是否需要按钮脉冲动画
const shouldPulse = computed(() => {
  return form.value.title.trim() && form.value.content.trim() && selectedCategory.value
})

// 分类选择处理
const handleCategorySelect = (category) => {
  selectedCategory.value = category
  form.value.tags = [category.name]
}

const toggleEmoji = () => {
  showEmoji.value = !showEmoji.value
  if (showEmoji.value) {
    nextTick(() => {
      const emojiPicker = document.querySelector('.emoji-picker')
      if (emojiPicker) {
        emojiPicker.scrollTop = 0
      }
    })
  }
}

const addEmoji = (emoji) => {
  insertAtCursor(emoji)
  showEmoji.value = false
}

const insertTopic = () => {
  insertAtCursor('#话题#')
}

const removeMedia = (index) => {
  // 释放预览URL
  URL.revokeObjectURL(localFiles.value[index].preview)
  localFiles.value.splice(index, 1)
}

const insertAtCursor = (text) => {
  const textarea = textareaRef.value?.textarea
  if (!textarea) return

  const start = textarea.selectionStart
  const end = textarea.selectionEnd
  const before = form.value.content.substring(0, start)
  const after = form.value.content.substring(end)

  form.value.content = before + text + after

  // 移动光标到插入位置之后
  nextTick(() => {
    textarea.selectionStart = textarea.selectionEnd = start + text.length
    textarea.focus()
  })
}

// 上传单个文件
const uploadFile = async (localFile) => {
  return new Promise((resolve, reject) => {
    const formData = new FormData()
    formData.append('file', localFile.file)
    formData.append('type', localFile.type)

    const xhr = new XMLHttpRequest()
    xhr.open('POST', '/api/upload')
    xhr.setRequestHeader('Authorization', `Bearer ${sessionStorage.getItem('token')}`)

    // 进度处理
    xhr.upload.addEventListener('progress', (e) => {
      if (e.lengthComputable) {
        const progress = Math.round((e.loaded / e.total) * 100)
        // 找到对应的文件并更新进度
        const fileIndex = localFiles.value.findIndex(f => f.id === localFile.id)
        if (fileIndex !== -1) {
          localFiles.value[fileIndex].uploadProgress = progress
        }
      }
    })

    // 响应处理
    xhr.onreadystatechange = () => {
      if (xhr.readyState === 4) {
        try {
          // HTTP状态码验证
          if (xhr.status < 200 || xhr.status >= 300) {
            throw new Error(`HTTP ${xhr.status} - ${xhr.statusText}`)
          }

          // 响应数据解析
          const response = JSON.parse(xhr.responseText)
          console.log('上传响应:', response)

          if (!response.url) {
            throw new Error('服务器未返回有效URL')
          }

          // 标记上传完成
          const fileIndex = localFiles.value.findIndex(f => f.id === localFile.id)
          if (fileIndex !== -1) {
            localFiles.value[fileIndex].uploadProgress = 100
          }
          
          resolve({
            ...localFile,
            serverUrl: response.url
          })
        } catch (err) {
          console.error('文件上传失败:', err)
          const fileIndex = localFiles.value.findIndex(f => f.id === localFile.id)
          if (fileIndex !== -1) {
            localFiles.value[fileIndex].uploadError = true
            localFiles.value[fileIndex].uploadProgress = 100
          }
          reject(err)
        }
      }
    }

    // 错误处理
    xhr.onerror = () => {
      const fileIndex = localFiles.value.findIndex(f => f.id === localFile.id)
      if (fileIndex !== -1) {
        localFiles.value[fileIndex].uploadError = true
        localFiles.value[fileIndex].uploadProgress = 100
      }
      reject(new Error('网络错误，请检查连接'))
    }

    xhr.send(formData)
  })
}

// 监听localFiles中每个文件的uploadProgress变化
watch(() => localFiles.value.map(file => file.uploadProgress), (newProgresses) => {
  // 这里可以添加更新UI的逻辑，如果需要的话
}, { deep: true })

// 提交文章
const submit = async () => {
  // 防止重复提交
  const now = Date.now()
  if (now - lastSubmitTime.value < 2000) return
  lastSubmitTime.value = now

  // 验证表单
  if (!selectedCategory.value?.id) {
    ElMessage.warning('请选择文章主分类')
    return
  }

  // 标题验证
  const title = form.value.title.trim()
  if (!title) {
    showTitleError.value = true
    ElMessage.warning('请输入文章标题')
    return
  }
  if (title.length < 5) {
    showTitleError.value = true
    ElMessage.warning('标题至少需要5个字符')
    return
  }
  if (title.length > 100) {
    showTitleError.value = true
    ElMessage.warning('标题不能超过100个字符')
    return
  }

  // 内容验证
  const content = form.value.content.trim()
  if (!content && localFiles.value.length === 0) {
    ElMessage.warning('请输入内容或添加媒体文件')
    return
  }
  if (content && content.length < 10) {
    ElMessage.warning('内容至少需要10个字符')
    return
  }
  if (content && content.length > 5000) {
    ElMessage.warning('内容不能超过5000个字符')
    return
  }

  // 检查是否包含敏感词或垃圾内容
  const sensitiveWords = ['垃圾', '广告', '刷单', '代购', '微商'];
  const hasSensitiveContent = sensitiveWords.some(word =>
    title.includes(word) || content.includes(word)
  );
  if (hasSensitiveContent) {
    ElMessage.warning('内容包含不当信息，请修改后重试')
    return
  }

  // 检查是否为纯数字或特殊字符
  if (/^[\d\s\W]+$/.test(title) || /^[\d\s\W]+$/.test(content)) {
    ElMessage.warning('请输入有意义的内容')
    return
  }

  loading.value = true

  try {
    // 文件上传处理（在提交时才开始上传）
    let successfulUploads = []
    if (localFiles.value.length > 0) {
      ElMessage.info('开始上传文件...')
      
      // 显示上传进度
      const uploadPromises = localFiles.value.map(async (file) => {
        // 标记为正在上传
        const fileIndex = localFiles.value.findIndex(f => f.id === file.id)
        if (fileIndex !== -1) {
          localFiles.value[fileIndex].uploadProgress = 1 // 开始上传
        }
        
        try {
          const result = await uploadFile(file)
          return result
        } catch (error) {
          // 标记上传失败
          if (fileIndex !== -1) {
            localFiles.value[fileIndex].uploadError = true
          }
          throw error
        }
      })
      
      const uploadResults = await Promise.allSettled(uploadPromises)

      successfulUploads = uploadResults
          .filter(result => result.status === 'fulfilled')
          .map(result => result.value)
          
      const failedCount = uploadResults.length - successfulUploads.length
      if (failedCount > 0) {
        ElMessage.warning(`${failedCount} 个文件上传失败，将使用成功上传的文件`)
      }
    }

    // 创建文章逻辑
    const postData = {
      mainTag: selectedCategory.value.name,
      title: form.value.title.trim(),
      content: form.value.content.trim(),
      media: successfulUploads.map(file => ({
        type: file.type.toUpperCase(),
        url: file.serverUrl
      })),
      tags: form.value.tags,
      visibility: form.value.visibility
    }

    console.log('准备提交文章数据:', JSON.stringify(postData, null, 2))

    const response = await axios.post('/api/article/createArticle', postData, {
      headers: {
        'Authorization': `Bearer ${sessionStorage.getItem('token')}`,
        'Content-Type': 'application/json'
      }
    })

    console.log('文章创建响应:', response)
    if (response.data.code !== '200') {
      throw new Error(response.message || '未知错误')
    }

    // 触发全局刷新事件
    emitter.emit('refresh-articles', {
      type: 'add',
      article: response.data.data
    })

    /*// 成功动画
    ElMessage.success({
      message: '发布成功',
      duration: 2000,
      customClass: 'success-message'
    })*/

    // 重置表单
    resetForm()

  } catch (err) {
    console.error('文章创建失败详情:', {
      error: err,
      response: err.response?.data
    })

    let errorMessage = '发布失败: '
    if (err.response?.data?.message) {
      errorMessage += err.response.data.message
    } else if (err.message) {
      errorMessage += err.message
    } else {
      errorMessage += '服务器未响应'
    }

    ElMessage.error({
      message: errorMessage,
      duration: 3000,
      customClass: 'error-message'
    })
  } finally {
    loading.value = false
  }
}

// 重置表单
const resetForm = () => {
  form.value = {
    title: '',
    content: '',
    tags: [],
    media: [],
    visibility: 'public'
  }
  selectedCategory.value = null
  localFiles.value = []
  showEmoji.value = false
}

const handleImageSelect = (file) => {
  if (!file.raw) {
    ElMessage.error('文件选择失败')
    return false
  }

  // 检查文件数量限制
  if (localFiles.value.length >= 9) {
    ElMessage.warning('最多只能上传9张图片')
    return false
  }

  // 文件大小检查 (5MB限制)
  if (file.raw.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过5MB')
    return false
  }

  // 文件类型检查
  const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp'];
  if (!allowedTypes.includes(file.raw.type)) {
    ElMessage.error('只支持 JPG、PNG、GIF、WebP 格式的图片')
    return false
  }

  // 检查图片尺寸
  const img = new Image()
  img.onload = function() {
    if (this.width > 4000 || this.height > 4000) {
      ElMessage.warning('图片尺寸过大，建议使用4000x4000以下的图片')
    }
  }
  img.src = URL.createObjectURL(file.raw)

  // 生成预览URL
  const preview = URL.createObjectURL(file.raw)
  const fileId = Math.random().toString(36).substr(2, 9)
  
  const newFile = {
    id: fileId,
    file: file.raw,
    preview,
    type: 'image',
    uploadProgress: 0,
    uploadError: false,
    name: file.raw.name,
    size: file.raw.size,
    serverUrl: null // 初始时没有服务器URL
  }
  
  localFiles.value.push(newFile)

  ElMessage.success('图片添加成功，点击发布时开始上传')
  return true
}

const handleVideoSelect = (file) => {
  if (!file.raw) {
    ElMessage.error('文件选择失败')
    return false
  }

  // 检查文件数量限制
  if (localFiles.value.length >= 9) {
    ElMessage.warning('最多只能上传9个视频')
    return false
  }

  // 文件大小检查 (50MB限制)
  if (file.raw.size > 50 * 1024 * 1024) {
    ElMessage.error('视频大小不能超过50MB')
    return false
  }

  // 文件类型检查
  const allowedTypes = ['video/mp4', 'video/avi', 'video/mov', 'video/wmv', 'video/webm'];
  if (!allowedTypes.includes(file.raw.type)) {
    ElMessage.error('只支持 MP4、AVI、MOV、WMV、WebM 格式的视频')
    return false
  }

  // 生成预览URL
  const preview = URL.createObjectURL(file.raw)
  const fileId = Math.random().toString(36).substr(2, 9)
  
  const newFile = {
    id: fileId,
    file: file.raw,
    preview,
    type: 'video',
    uploadProgress: 0,
    uploadError: false,
    name: file.raw.name,
    size: file.raw.size,
    serverUrl: null // 初始时没有服务器URL
  }
  
  localFiles.value.push(newFile)

  ElMessage.success('视频添加成功，点击发布时开始上传')
  return true
}
</script>

<style scoped lang="scss">
.post-creator {
  position: relative;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;

  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }
}

.post-input-wrapper {
  margin-bottom: 12px;
}

.title-input {
  margin-bottom: 12px;

  :deep(.el-input__wrapper) {
    box-shadow: none;
    border-radius: 8px;
    padding: 12px 16px;
    font-size: 18px;
    font-weight: 500;
    background: #f7f8fa;

    &:hover {
      background: #f0f2f5;
    }

    &:focus-within {
      background: #fff;
      box-shadow: 0 0 0 2px var(--el-color-primary) inset !important;
    }
  }

  &.input-error {
    :deep(.el-input__wrapper) {
      box-shadow: 0 0 0 2px var(--el-color-error) inset !important;
    }
  }
}

.post-input {
  :deep(.el-textarea__inner) {
    box-shadow: none;
    border-radius: 8px;
    padding: 12px 16px;
    font-size: 15px;
    line-height: 1.5;
    background: #f7f8fa;
    resize: none;

    &:hover {
      background: #f0f2f5;
    }

    &:focus {
      background: #fff;
      box-shadow: 0 0 0 2px var(--el-color-primary) inset !important;
    }
  }
}

.category-tags {
  margin-bottom: 12px;

  .category-tag {
    transition: all 0.3s ease;
    font-size: 14px;
    padding: 0 10px;
    height: 28px;
    line-height: 28px;

    &:hover {
      transform: translateY(-1px);
      box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
    }
  }
}

.media-preview {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;

  .media-item {
    position: relative;
    width: 120px;
    height: 120px;
    border-radius: 8px;
    overflow: hidden;
    transition: all 0.3s ease;
    opacity: 0;
    animation: fadeIn 0.3s forwards;
    animation-delay: calc(var(--index) * 0.1s);

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(30, 28, 28, 0.1);

      .remove-btn {
        opacity: 1;
      }
    }
  }

  .preview-wrapper {
    position: relative;
    width: 100%;
    height: 100%;

    .media-preview {
      width: 100%;
      height: 100%;
      object-fit: cover;
      border-radius: 8px;
      image-rendering: -webkit-optimize-contrast;
      image-rendering: crisp-edges;
      image-rendering: optimize-contrast;
      -ms-interpolation-mode: nearest-neighbor;
    }

    .upload-overlay {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: rgba(0, 0, 0, 0.5);
      backdrop-filter: blur(3px);
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      border-radius: 8px;
      transition: all 0.3s ease;
      padding: 12px;

      .upload-progress {
        width: 85%;
        margin-bottom: 10px;
        
        :deep(.el-progress-bar__outer) {
          background-color: rgba(255, 255, 255, 0.25);
          border-radius: 8px;
          height: 8px;
        }
        
        :deep(.el-progress-bar__inner) {
          background: linear-gradient(135deg, #87d068 0%, #52c41a 100%);
          border-radius: 8px;
        }
        
        :deep(.el-progress__text) {
          color: white;
          font-weight: 600;
          font-size: 11px;
        }
      }

      .upload-status {
        color: white;
        font-size: 14px;
        font-weight: 500;
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 6px;

        .error-icon {
          color: var(--el-color-error);
          font-size: 20px;
        }
        
        .loading-icon {
          color: #87d068;
          font-size: 18px;
          animation: spin 1s linear infinite;
        }
        
        .waiting-icon {
          color: #87d068;
          font-size: 18px;
        }
      }
      
      .upload-text {
        color: rgba(255, 255, 255, 0.95);
        font-size: 11px;
        text-align: center;
        font-weight: 500;
      }
    }
  }

  .remove-btn {
    position: absolute;
    top: 6px;
    right: 6px;
    background: rgba(0, 0, 0, 0.6);
    color: white;
    border-radius: 50%;
    padding: 6px;
    cursor: pointer;
    opacity: 0;
    transition: opacity 0.2s ease;
    font-size: 14px;

    &:hover {
      background: var(--el-color-error);
    }
  }
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 8px;
  border-top: 1px solid #f0f2f5;

  .left-tools {
    display: flex;
    gap: 4px;

    .el-button {
      transition: all 0.2s ease;

      &:hover {
        background: #f0f2f5;
        transform: scale(1.1);
      }

      &.active-tool {
        color: var(--el-color-primary);
        background: rgba(var(--el-color-primary-rgb), 0.1);
      }
    }
  }

  .right-tools {
    display: flex;
    align-items: center;
    gap: 12px;
  }

  .submit-btn {
    transition: all 0.3s ease;
    min-width: 80px;

    &.pulse-animation {
      animation: pulse 2s infinite;
    }

    &:hover {
      transform: translateY(-1px);
      box-shadow: 0 2px 8px rgba(var(--el-color-primary-rgb), 0.4);
    }

    &:active {
      transform: translateY(0);
    }
  }
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from,
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(10px);
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(var(--el-color-primary-rgb), 0.7);
  }
  70% {
    box-shadow: 0 0 0 10px rgba(var(--el-color-primary-rgb), 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(var(--el-color-primary-rgb), 0);
  }
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>
