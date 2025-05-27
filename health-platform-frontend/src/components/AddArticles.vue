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
          <div class="upload-overlay" v-if="item.uploadProgress < 100">
            <el-progress
                class="upload-progress"
                :percentage="item.uploadProgress"
                :status="item.uploadError ? 'exception' : ''"
                :stroke-width="16"
                text-inside
            />
            <div class="upload-status">
              <el-icon v-if="item.uploadError" class="error-icon"><Close /></el-icon>
              <span v-else>{{ item.uploadProgress }}%</span>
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
import { Close, Promotion, Picture, PriceTag, VideoCamera, Collection } from '@element-plus/icons-vue'
import EmojiPicker from './EmojiPicker.vue'
import { ElMessage } from "element-plus";
import axios from "axios";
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
        localFile.uploadProgress = progress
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
          localFile.uploadProgress = 100
          resolve({
            ...localFile,
            serverUrl: response.url
          })
        } catch (err) {
          console.error('文件上传失败:', err)
          localFile.uploadError = true
          localFile.uploadProgress = 100
          reject(err)
        }
      }
    }

    // 错误处理
    xhr.onerror = () => {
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

  if (!form.value.title.trim()) {
    showTitleError.value = true
    ElMessage.warning('请输入文章标题')
    return
  }

  if (!form.value.content.trim() && localFiles.value.length === 0) {
    ElMessage.warning('请输入内容或添加媒体文件')
    return
  }

  loading.value = true

  try {
    // 文件上传处理（允许上传失败时继续提交）
    let successfulUploads = []
    if (localFiles.value.length > 0) {
      const uploadResults = await Promise.allSettled(
          localFiles.value.map(file => uploadFile(file))
      )

      successfulUploads = uploadResults
          .filter(result => result.status === 'fulfilled')
          .map(result => result.value)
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
  if (localFiles.value.length >= 9) {
    ElMessage.warning('最多只能上传9个文件')
    return false
  }

  // 生成预览URL
  const preview = URL.createObjectURL(file.raw)
  localFiles.value.push({
    id: Math.random().toString(36).substr(2, 9),
    file: file.raw,
    preview,
    type: 'image',
    uploadProgress: 0,
    uploadError: false
  })
}

const handleVideoSelect = (file) => {
  if (localFiles.value.length >= 9) {
    ElMessage.warning('最多只能上传9个文件')
    return false
  }

  // 生成预览URL
  const preview = URL.createObjectURL(file.raw)
  localFiles.value.push({
    id: Math.random().toString(36).substr(2, 9),
    file: file.raw,
    preview,
    type: 'video',
    uploadProgress: 0,
    uploadError: false
  })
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
    width: calc(33.333% - 6px);
    aspect-ratio: 1;
    border-radius: 8px;
    overflow: hidden;
    transition: all 0.3s ease;
    opacity: 0;
    animation: fadeIn 0.3s forwards;
    animation-delay: calc(var(--index) * 0.1s);

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);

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
    }

    .upload-overlay {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: rgba(0, 0, 0, 0.5);
      display: flex;
      flex-direction: column;
      justify-content: center;
      align-items: center;
      border-radius: 8px;

      .upload-progress {
        width: 80%;
        margin-bottom: 8px;
      }

      .upload-status {
        color: white;
        font-size: 14px;

        .error-icon {
          color: var(--el-color-error);
          font-size: 20px;
        }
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
    padding: 4px;
    cursor: pointer;
    opacity: 0;
    transition: opacity 0.2s ease;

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
</style>

<style>
.success-message {
  background: var(--el-color-success-light-9);
  border-color: var(--el-color-success-light-8);
  color: var(--el-color-success);
  font-weight: 500;
}

.error-message {
  background: var(--el-color-error-light-9);
  border-color: var(--el-color-error-light-8);
  color: var(--el-color-error);
  font-weight: 500;
}

.visibility-select .el-select-dropdown__item {
  padding: 0 16px;
  height: 36px;
  line-height: 36px;
  font-size: 14px;
}
</style>