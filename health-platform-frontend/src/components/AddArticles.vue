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
      <!-- 富文本编辑器 -->
      <div class="rich-text-editor-wrapper" ref="editorWrapperRef">
        <!-- 工具栏 -->
        <Toolbar
          style="border-bottom: 1px solid #e4e7ed"
          :editor="editorRef"
          :defaultConfig="toolbarConfig"
          :mode="'default'"
        />
        <!-- 编辑器 -->
        <Editor
          v-model="form.content"
          :defaultConfig="editorConfig"
          style="height: 200px; overflow-y: hidden;"
          :mode="'default'"
          @onCreated="handleEditorCreated"
        />
      </div>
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

<!--        <el-tooltip content="表情" placement="top">
          <el-button text circle @click="toggleEmoji">
            <el-icon :size="18"><Promotion /></el-icon>
          </el-button>
        </el-tooltip>-->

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

<!--        <el-tooltip content="添加话题" placement="top">
          <el-button text circle @click="insertTopic">
            <el-icon :size="18"><PriceTag /></el-icon>
          </el-button>
        </el-tooltip>-->
      </div>

      <div class="right-tools">
        <!-- BGM 背景音乐（可上传自己的音乐，仅移动端 Feed 播放） -->
        <div class="bgm-tool">
          <el-tooltip content="上传或选择背景音乐（移动端播放）" placement="top">
            <el-dropdown trigger="click" @command="handleBgmCommand">
              <el-button text size="small" :class="{ 'has-bgm': form.bgmUrl }">
                <el-icon><Headset /></el-icon>
                <span class="bgm-label">{{ form.bgmUrl ? '已选音乐' : '背景音乐' }}</span>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="clear">
                    <el-icon><CircleClose /></el-icon> 无音乐
                  </el-dropdown-item>
                  <el-dropdown-item command="upload" divided>
                    <el-icon><Upload /></el-icon> 上传我的音乐
                  </el-dropdown-item>
                  <el-dropdown-item v-for="p in BGM_PRESETS" :key="p.value || 'none'" :command="'preset:' + p.value">
                    {{ p.label }}
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </el-tooltip>
          <input
            ref="bgmUploadInput"
            type="file"
            accept="audio/*"
            style="display: none"
            @change="handleBgmFileSelect"
          />
        </div>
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
import { ref, nextTick, computed, watch, onBeforeUnmount, shallowRef, onMounted } from 'vue'
import { Close, Promotion, Picture, PriceTag, VideoCamera, Collection, Loading, Clock, Headset, CircleClose, Upload } from '@element-plus/icons-vue'
import EmojiPicker from './EmojiPicker.vue'
import { ElMessage } from "element-plus";
import axios from '@/utils/axios.js';
import { emitter } from "@/utils/eventBus.js";
import '@wangeditor/editor/dist/css/style.css'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'
import { getAllCategories, getDefaultCategory } from '@/api/categories.js'

const form = ref({
  title: '',
  content: '',
  tags: [],
  media: [],
  visibility: 'public',
  bgmUrl: '', // 背景音乐（仅移动端展示和播放）
})


const BGM_PRESETS = [
  { label: '轻快节奏', value: 'https://assets.mixkit.co/music/preview/mixkit-game-level-music-689.mp3' },
  { label: '清新氛围', value: 'https://assets.mixkit.co/music/preview/mixkit-a-very-happy-christmas-897.mp3' },
  { label: '柔和钢琴', value: 'https://assets.mixkit.co/music/preview/mixkit-piano-descent-895.mp3' },
  { label: '活力电子', value: 'https://assets.mixkit.co/music/preview/mixkit-tech-house-vibes-130.mp3' },
]

const bgmUploadInput = ref(null)
const bgmUploading = ref(false)

// 分类数据 - 从后端获取
const categories = ref([])
const selectedCategory = ref(null)
const defaultCategory = ref(null)
const loading = ref(false)
const showEmoji = ref(false)
const textareaRef = ref(null)
const showTitleError = ref(false)
const lastSubmitTime = ref(0)

const localFiles = ref([])

// 富文本编辑器相关
const editorRef = shallowRef(null)
const editorWrapperRef = ref(null)

// 工具栏配置
const toolbarConfig = {
  // 工具栏配置 - 确保显示所有常用功能
  toolbarKeys: [
    'headerSelect',
    'bold',
    'italic',
    'underline',
    'through',
    'code',
    'sup',
    'sub',
    'clearStyle',
    '|',
    'color',
    'bgColor',
    '|',
    'fontSize',
    'fontFamily',
    'lineHeight',
    '|',
    'bulletedList',
    'numberedList',
    'todo',
    {
      key: 'group-justify',
      title: '对齐',
      iconSvg: '<svg viewBox="0 0 1024 1024"><path d="M768 793.6v102.4H51.2v-102.4h716.8z m204.8-230.4v102.4H51.2v-102.4h921.6z m-204.8-230.4v102.4H51.2v-102.4h716.8z m204.8-230.4v102.4H51.2v-102.4h921.6z"></path></svg>',
      menuKeys: ['justifyLeft', 'justifyRight', 'justifyCenter', 'justifyJustify']
    },
    '|',
    'emotion',
    'insertLink',
    {
      key: 'group-image',
      title: '图片',
      iconSvg: '<svg viewBox="0 0 1024 1024"><path d="M959.877 128l0.123 0.123v767.775l-0.123 0.122H64.102l-0.122-0.122V128.123l0.122-0.123h895.775zM960 64H64C28.795 64 0 92.795 0 128v768c0 35.205 28.795 64 64 64h896c35.205 0 64-28.795 64-64V128c0-35.205-28.795-64-64-64zM832 288.01c0 53.023-42.988 96.01-96.01 96.01s-96.01-42.988-96.01-96.01S682.967 192 735.99 192 832 234.988 832 288.01zM896 832H128V704l224.512-298.496L460.8 556.8l192-256L896 640v192z"></path></svg>',
      menuKeys: ['insertImage', 'uploadImage']
    },
    'insertTable',
    'codeBlock',
    'blockquote',
    'divider',
    '|',
    'undo',
    'redo'
    // 移除全屏功能
  ]
}

// 编辑器配置
const editorConfig = {
  placeholder: '分享你的想法...',
  readOnly: false,
  autoFocus: false,
  MENU_CONF: {
    // 配置上传图片
    uploadImage: {
      server: '/api/upload',
      fieldName: 'file',
      headers: {
        Authorization: `Bearer ${sessionStorage.getItem('token')}`
      },
      // 自定义上传
      async customUpload(file, insertFn) {
        const formData = new FormData()
        formData.append('file', file)
        formData.append('type', 'image')
        
        try {
          const response = await axios.post('/api/upload', formData, {
            headers: {
              'Content-Type': 'multipart/form-data'
            }
          })
          
          if (response.url) {
            insertFn(response.url, file.name, response.url)
          } else {
            ElMessage.error('图片上传失败')
          }
        } catch (error) {
          console.error('图片上传失败:', error)
          ElMessage.error('图片上传失败，请重试')
        }
      }
    },
    // 配置上传视频
    uploadVideo: {
      server: '/api/upload',
      fieldName: 'file',
      headers: {
        Authorization: `Bearer ${sessionStorage.getItem('token')}`
      },
      // 自定义上传
      async customUpload(file, insertFn) {
        const formData = new FormData()
        formData.append('file', file)
        formData.append('type', 'video')
        
        try {
          const response = await axios.post('/api/upload', formData, {
            headers: {
              'Content-Type': 'multipart/form-data'
            }
          })
          
          if (response.url) {
            insertFn(response.url, file.name, response.url)
          } else {
            ElMessage.error('视频上传失败')
          }
        } catch (error) {
          console.error('视频上传失败:', error)
          ElMessage.error('视频上传失败，请重试')
        }
      }
    }
  }
}

// 编辑器创建完成
const handleEditorCreated = (editor) => {
  editorRef.value = Object.seal(editor) // 使用 Object.seal 确保编辑器实例正确绑定
  console.log('编辑器已创建:', editor)
  
  // 监听内容变化，同步到 form.content
  editor.onChange(() => {
    const html = editor.getHtml()
    if (html) {
      form.value.content = html
    }
  })
}

// 计算属性：是否需要按钮脉冲动画
const shouldPulse = computed(() => {
  return form.value.title.trim() && (selectedCategory.value || defaultCategory.value)
})

// 加载分类数据
const loadCategories = async () => {
  try {
    const response = await getAllCategories()
    console.log('分类API响应:', response)
    // 处理后端返回的响应格式：{code: "200", data: [...], ...}
    let categoriesData = []
    if (response && Array.isArray(response)) {
      // 直接数组格式
      categoriesData = response
    } else if (response && response.data && Array.isArray(response.data)) {
      // 包含在data字段中的数组格式
      categoriesData = response.data
    }
    
    if (categoriesData.length > 0) {
      categories.value = categoriesData
      // 设置默认分类为"其他"
      defaultCategory.value = getDefaultCategory(categories.value)
      console.log('分类加载成功:', categories.value)
      console.log('默认分类:', defaultCategory.value)
    }
  } catch (error) {
    console.error('加载分类失败:', error)
    // 使用备用分类
    categories.value = [
      { id: 1, name: '健康知识' },
      { id: 2, name: '日常生活' },
      { id: 3, name: '健身锻炼' },
      { id: 4, name: '其他' }
    ]
    defaultCategory.value = categories.value[3] // 其他
  }
}

// 组件挂载时加载分类
onMounted(async () => {
  await loadCategories()
})

// 审核函数：检查标题和内容
const auditContent = (title, content) => {
  // 违规词库
  const violationWords = [
    // 政治敏感词
    '政治', '政府', '官员', '腐败', '抗议', '示威',
    // 暴力词汇
    '暴力', '杀害', '伤害', '攻击', '打击', '破坏',
    // 不当医疗建议
    '包治百病', '神药', '特效药', '立即见效', '根治', '永不复发',
    // 虚假宣传
    '100%有效', '绝对安全', '无副作用', '立竿见影', '奇迹',
    // 其他违规内容
    '欺骗', '诈骗', '虚假', '谣言', '传销', '赌博', '垃圾', '广告', '刷单', '代购', '微商'
  ]

  // 检查违规词
  const checkText = (title + ' ' + (content || '')).toLowerCase()
  for (const word of violationWords) {
    if (checkText.includes(word.toLowerCase())) {
      return {
        passed: false,
        message: `内容包含违规词汇"${word}"，请修改后重试`
      }
    }
  }

  // 检查手机号（11位数字，可能包含空格、横线等）
  const phoneRegex = /1[3-9]\d[\s-]?\d{4}[\s-]?\d{4}|1[3-9]\d{9}/
  if (phoneRegex.test(checkText)) {
    return {
      passed: false,
      message: '内容不能包含手机号，请删除后重试'
    }
  }

  // 检查QQ号（5-11位数字，可能包含空格）
  const qqRegex = /[1-9]\d{4,10}/
  if (qqRegex.test(checkText)) {
    return {
      passed: false,
      message: '内容不能包含QQ号，请删除后重试'
    }
  }

  // 检查邮箱
  const emailRegex = /[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}/
  if (emailRegex.test(checkText)) {
    return {
      passed: false,
      message: '内容不能包含邮箱地址，请删除后重试'
    }
  }

  return { passed: true }
}

// BGM 背景音乐处理
const handleBgmCommand = (command) => {
  if (command === 'clear') {
    form.value.bgmUrl = ''
    return
  }
  if (command === 'upload') {
    bgmUploadInput.value?.click()
    return
  }
  if (command.startsWith('preset:')) {
    form.value.bgmUrl = command.slice(7)
  }
}

const handleBgmFileSelect = async (e) => {
  const file = e.target.files?.[0]
  if (!file) return
  if (!file.type.startsWith('audio/')) {
    ElMessage.warning('请选择音频文件（mp3、wav、m4a 等）')
    e.target.value = ''
    return
  }
  if (file.size > 10 * 1024 * 1024) {
    ElMessage.warning('音乐文件不能超过 10MB')
    e.target.value = ''
    return
  }
  bgmUploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('type', 'audio')
    const res = await axios.post('/api/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
      timeout: 60000
    })
    const url = res.data?.url || res.url
    if (url) {
      form.value.bgmUrl = url.startsWith('/') ? url : '/' + url.replace(/^\/+/, '')
      ElMessage.success('音乐上传成功')
    } else {
      throw new Error('上传响应格式异常')
    }
  } catch (err) {
    console.error('BGM 上传失败:', err)
    ElMessage.error(err.response?.data?.message || err.message || '音乐上传失败')
  } finally {
    bgmUploading.value = false
    e.target.value = ''
  }
}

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
  // 如果使用富文本编辑器，直接插入文本
  if (editorRef.value) {
    editorRef.value.insertText(text)
    return
  }
  
  // 备用方案（如果编辑器未初始化）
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

  // 如果用户没有选择分类，使用默认分类（其他）
  const finalCategory = selectedCategory.value || defaultCategory.value
  
  // 验证表单
  if (!finalCategory?.id) {
    ElMessage.warning('分类数据加载中，请稍后重试')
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

  // 内容验证 - 内容可选，不做字数要求
  // 如果是 HTML 内容，需要提取纯文本进行验证
  let contentText = ''
  let contentHtml = form.value.content
  
  // 优先从编辑器获取 HTML
  if (editorRef.value) {
    const editorHtml = editorRef.value.getHtml()
    if (editorHtml) {
      contentHtml = editorHtml
    }
  }
  
  if (contentHtml) {
    // 如果是 HTML，提取纯文本
    if (contentHtml.includes('<')) {
      const tempDiv = document.createElement('div')
      tempDiv.innerHTML = contentHtml
      contentText = tempDiv.textContent || tempDiv.innerText || ''
    } else {
      contentText = contentHtml.trim()
    }
  }
  
  if (contentText && contentText.length > 5000) {
    ElMessage.warning('内容不能超过5000个字符')
    return
  }

  // 审核功能：检查标题和内容（使用纯文本）
  const auditResult = auditContent(title, contentText)
  if (!auditResult.passed) {
    ElMessage.warning(auditResult.message)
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
    // 获取富文本编辑器的 HTML 内容
    let contentHtml = form.value.content
    if (editorRef.value) {
      const editorHtml = editorRef.value.getHtml()
      if (editorHtml) {
        contentHtml = editorHtml
      }
    }
    
    // 如果内容为空，使用空字符串
    if (!contentHtml || contentHtml.trim() === '' || contentHtml === '<p><br></p>') {
      contentHtml = ''
    }
    
    // 清理HTML内容：移除不必要的内联样式，保留基本格式
    if (contentHtml) {
      // 创建一个临时DOM元素来清理HTML
      const tempDiv = document.createElement('div')
      tempDiv.innerHTML = contentHtml
      
      // 移除所有内联样式（保留class）
      const allElements = tempDiv.querySelectorAll('*')
      allElements.forEach(el => {
        el.removeAttribute('style')
        // 移除data-*属性
        Array.from(el.attributes).forEach(attr => {
          if (attr.name.startsWith('data-')) {
            el.removeAttribute(attr.name)
          }
        })
      })
      
      // 清理后的HTML
      contentHtml = tempDiv.innerHTML
      
      // 如果清理后内容为空，使用空字符串
      if (!contentHtml || contentHtml.trim() === '' || contentHtml === '<p><br></p>') {
        contentHtml = ''
      }
    }
    
    // 检查内容长度（HTML字符数）
    if (contentHtml && contentHtml.length > 50000) {
      ElMessage.warning('文章内容过长，请减少内容后重试')
      return
    }
    
    const postData = {
      mainTag: finalCategory.name,
      title: form.value.title.trim(),
      content: contentHtml,
      media: successfulUploads.map(file => ({
        type: file.type.toUpperCase(),
        url: file.serverUrl
      })),
      tags: [finalCategory.name],
      visibility: form.value.visibility,
      bgmUrl: form.value.bgmUrl || null
    }

    console.log('准备提交文章数据:', JSON.stringify(postData, null, 2))

    const response = await axios.post('/api/article/createArticle', postData, {
      headers: {
        'Authorization': `Bearer ${sessionStorage.getItem('token')}`,
        'Content-Type': 'application/json'
      }
    })

    console.log('文章创建响应:', response)
    if (response.code !== '200') {
      throw new Error(response.message || '未知错误')
    }

    // 提取文章数据（处理不同的响应格式）
    let articleData = null
    if (response.data) {
      // 可能是 {data: {data: {...}}} 格式
      articleData = response.data.data || response.data
    } else if (response.article) {
      // 可能是 {article: {...}} 格式
      articleData = response.article
    } else {
      // 直接是文章对象
      articleData = response
    }

    // 检查文章数据是否存在
    if (!articleData) {
      console.error('无法从响应中提取文章数据:', response)
      ElMessage.warning('文章发布成功，但数据格式异常，请刷新页面查看')
      // 触发刷新事件，但不传递文章数据
      emitter.emit('refresh-articles', {
        type: 'add',
        article: null
      })
      return
    }

    console.log('提取的文章数据:', articleData)

    // 触发全局刷新事件
    emitter.emit('refresh-articles', {
      type: 'add',
      article: articleData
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
    if (err.response?.status === 400) {
      // 400错误，可能是验证失败
      const errorData = err.response?.data
      if (errorData?.message) {
        errorMessage = errorData.message
      } else if (errorData?.error) {
        errorMessage = errorData.error
      } else if (Array.isArray(errorData)) {
        // 可能是验证错误数组
        errorMessage = errorData.map(e => e.message || e).join('; ')
      } else {
        errorMessage = '内容验证失败，请检查：\n1. 标题长度不超过100字符\n2. 内容长度不超过5000字符（HTML标签也会计算在内）\n3. 内容不能包含违规词汇'
      }
    } else if (err.response?.data?.message) {
      errorMessage += err.response.data.message
    } else if (err.message) {
      errorMessage += err.message
    } else {
      errorMessage += '服务器未响应'
    }

    ElMessage.error({
      message: errorMessage,
      duration: 4000,
      customClass: 'error-message',
      dangerouslyUseHTMLString: false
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
  // 清空编辑器内容
  if (editorRef.value) {
    editorRef.value.clear()
  }
}

// 组件卸载时销毁编辑器
onBeforeUnmount(() => {
  if (editorRef.value) {
    editorRef.value.destroy()
  }
})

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

.rich-text-editor-wrapper {
  margin-bottom: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  background: #fff;
  transition: all 0.3s ease;

  &:hover {
    border-color: #c0c4cc;
  }

  &:focus-within {
    border-color: var(--el-color-primary);
    box-shadow: 0 0 0 2px rgba(var(--el-color-primary-rgb), 0.1);
  }

  /* 工具栏样式 */
  :deep(.w-e-toolbar) {
    background: #fff;
    border-bottom: 1px solid #e4e7ed;
    padding: 8px;
    flex-wrap: wrap;
    border-radius: 8px 8px 0 0;
  }

  :deep(.w-e-toolbar .w-e-bar-item) {
    margin: 2px;
  }

  /* 编辑器容器样式 */
  :deep(.w-e-text-container) {
    background: #f7f8fa;
    min-height: 120px;
    max-height: 200px;
    overflow-y: auto;
    border-radius: 0 0 8px 8px;
  }

  :deep(.w-e-text-placeholder) {
    color: #c0c4cc;
    padding: 12px 16px;
  }

  :deep(.w-e-text-container .w-e-text) {
    padding: 12px 16px;
    min-height: 120px;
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
    gap: 8px;
    gap: 12px;
  }

  .bgm-tool .has-bgm {
    color: var(--el-color-primary);
  }
  .bgm-tool .bgm-label {
    margin-left: 4px;
    font-size: 12px;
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

/* 移动端适配 */
@media (max-width: 768px) {
  .post-creator {
    padding: 0.75rem;
    border-radius: 0.5rem;
  }

  .post-input-wrapper {
    margin-bottom: 0.75rem;
  }

  .title-input {
    margin-bottom: 0.75rem;

    :deep(.el-input__wrapper) {
      padding: 0.625rem 0.875rem;
      font-size: 0.9rem;
    }
  }

  .post-input {
    :deep(.el-textarea__inner) {
      padding: 0.625rem 0.875rem;
      font-size: 0.85rem;
      min-height: 60px;
    }
  }

  .category-tags {
    margin-bottom: 0.75rem;

    .category-tag {
      font-size: 0.75rem;
      padding: 0 0.5rem;
      height: 24px;
      line-height: 24px;
    }
  }

  .media-preview {
    gap: 0.5rem;
    margin-bottom: 0.75rem;

    .media-item {
      width: 80px;
      height: 80px;
    }

    .remove-btn {
      top: 4px;
      right: 4px;
      padding: 4px;
      font-size: 12px;
    }
  }

  .toolbar {
    padding-top: 0.5rem;
    flex-wrap: wrap;
    gap: 0.5rem;

    .left-tools {
      gap: 0.25rem;
      flex-wrap: wrap;

      .el-button {
        padding: 0.375rem;
        width: 32px;
        height: 32px;

        .el-icon {
          font-size: 16px;
        }
      }
    }

    .right-tools {
      flex: 1;
      justify-content: flex-end;
      gap: 0.5rem;

      .el-select {
        width: 80px !important;

        :deep(.el-input__wrapper) {
          padding: 0.375rem 0.5rem;
        }
      }

      .submit-btn {
        min-width: 60px;
        padding: 0.5rem 0.75rem;
        font-size: 0.8rem;
      }
    }
  }
}

@media (max-width: 480px) {
  .post-creator {
    padding: 0.625rem;
    border-radius: 0.375rem;
  }

  .title-input {
    :deep(.el-input__wrapper) {
      padding: 0.5rem 0.75rem;
      font-size: 0.85rem;
    }
  }

  .post-input {
    :deep(.el-textarea__inner) {
      padding: 0.5rem 0.75rem;
      font-size: 0.8rem;
      min-height: 50px;
    }
  }

  .category-tags {
    .category-tag {
      font-size: 0.7rem;
      padding: 0 0.4rem;
      height: 22px;
      line-height: 22px;
    }
  }

  .media-preview {
    gap: 0.375rem;

    .media-item {
      width: 70px;
      height: 70px;
    }
  }

  .toolbar {
    .left-tools {
      .el-button {
        padding: 0.3rem;
        width: 28px;
        height: 28px;

        .el-icon {
          font-size: 14px;
        }
      }
    }

    .right-tools {
      .el-select {
        width: 70px !important;
      }

      .submit-btn {
        min-width: 50px;
        padding: 0.4rem 0.6rem;
        font-size: 0.75rem;
      }
    }
  }
}
</style>
