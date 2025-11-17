<template>
  <div class="modal-overlay" @click="closeModal">
    <div class="modal-content feedback-modal" @click.stop>
      <!-- 头部 -->
      <div class="modal-header">
        <h3>
          <i class="fas fa-comment-dots"></i>
          意见反馈
        </h3>
        <button class="close-btn" @click="closeModal">
          <i class="fas fa-times"></i>
        </button>
      </div>

      <!-- 内容 -->
      <div class="modal-body">
        <form @submit.prevent="submitFeedback" class="feedback-form">
          <!-- 反馈类型 -->
          <div class="form-group">
            <label class="form-label">
              <i class="fas fa-tag"></i>
              反馈类型
            </label>
            <select v-model="feedback.type" class="form-select" required>
              <option value="">请选择反馈类型</option>
              <option 
                v-for="type in feedbackTypes" 
                :key="type.name" 
                :value="type.name"
              >
                {{ type.description }}
              </option>
            </select>
          </div>

          <!-- 联系信息 -->
          <div class="contact-info">
            <div class="form-group">
              <label class="form-label">
                <i class="fas fa-user"></i>
                您的姓名
              </label>
              <input 
                type="text" 
                v-model="feedback.userName" 
                class="form-input"
                placeholder="请输入您的姓名"
                required
              >
            </div>

            <div class="form-group">
              <label class="form-label">
                <i class="fas fa-envelope"></i>
                邮箱地址
              </label>
              <input 
                type="email" 
                v-model="feedback.userEmail" 
                class="form-input"
                placeholder="请输入您的邮箱"
                required
              >
            </div>
          </div>

          <!-- 反馈标题 -->
          <div class="form-group">
            <label class="form-label">
              <i class="fas fa-heading"></i>
              反馈标题
            </label>
            <input 
              type="text" 
              v-model="feedback.title" 
              class="form-input"
              placeholder="请简要描述您的问题或建议"
              required
              maxlength="100"
            >
            <div class="char-count">{{ feedback.title.length }}/100</div>
          </div>

          <!-- 详细描述 -->
          <div class="form-group">
            <label class="form-label">
              <i class="fas fa-align-left"></i>
              详细描述
            </label>
            <textarea 
              v-model="feedback.content" 
              class="form-textarea"
              placeholder="请详细描述您遇到的问题或建议，我们会认真对待每一条反馈"
              required
              rows="6"
              maxlength="1000"
            ></textarea>
            <div class="char-count">{{ feedback.content.length }}/1000</div>
          </div>

          <!-- 附件上传 -->
          <div class="form-group">
            <label class="form-label">
              <i class="fas fa-paperclip"></i>
              附件（可选）
            </label>
            <div class="upload-area" @click="triggerFileInput">
              <input 
                type="file" 
                ref="fileInput" 
                @change="handleFileUpload"
                multiple
                accept="image/*,.pdf,.doc,.docx"
                style="display: none"
              >
              <div class="upload-content">
                <i class="fas fa-cloud-upload-alt"></i>
                <p>点击上传文件或拖拽文件到此处</p>
                <p class="upload-hint">支持图片、PDF、Word文档，最大5MB</p>
              </div>
            </div>
            
            <!-- 已上传文件列表 -->
            <div v-if="uploadedFiles.length > 0" class="uploaded-files">
              <div 
                v-for="(file, index) in uploadedFiles" 
                :key="index"
                class="file-item"
              >
                <i class="fas fa-file"></i>
                <span class="file-name">{{ file.name }}</span>
                <button 
                  type="button" 
                  class="remove-file"
                  @click="removeFile(index)"
                >
                  <i class="fas fa-times"></i>
                </button>
              </div>
            </div>
          </div>

          <!-- 提交按钮 -->
          <div class="form-actions">
            <button type="button" class="btn btn-secondary" @click="closeModal">
              取消
            </button>
            <button type="submit" class="btn btn-primary" :disabled="isSubmitting">
              <i class="fas fa-paper-plane"></i>
              {{ isSubmitting ? '提交中...' : '提交反馈' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { helpCenterApi } from '@/api/helpCenter.js'

// 定义事件
const emit = defineEmits(['close', 'submit'])

// 响应式数据
const feedback = reactive({
  type: '',
  userName: '',
  userEmail: '',
  title: '',
  content: '',
  userId: null // 如果用户已登录，可以设置用户ID
})

const feedbackTypes = ref([])
const uploadedFiles = ref([])
const isSubmitting = ref(false)
const fileInput = ref(null)

// 页面加载时获取反馈类型
onMounted(async () => {
  await loadFeedbackTypes()
  // 如果用户已登录，可以预填用户信息
  loadUserInfo()
})

// 加载反馈类型
const loadFeedbackTypes = async () => {
  try {
    const response = await helpCenterApi.getFeedbackTypes()
    if (response.success) {
      feedbackTypes.value = response.data.map(type => ({
        name: type,
        description: getTypeDescription(type)
      }))
    }
  } catch (error) {
    console.error('加载反馈类型失败:', error)
  }
}

// 获取类型描述
const getTypeDescription = (type) => {
  const descriptions = {
    'BUG_REPORT': '问题反馈',
    'FEATURE_REQUEST': '功能建议',
    'CONTENT_ISSUE': '内容问题',
    'ACCOUNT_ISSUE': '账户问题',
    'PAYMENT_ISSUE': '支付问题',
    'PERFORMANCE_ISSUE': '性能问题',
    'OTHER': '其他'
  }
  return descriptions[type] || type
}

// 加载用户信息
const loadUserInfo = () => {
  // 从localStorage或其他地方获取用户信息
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
  if (userInfo.id) {
    feedback.userId = userInfo.id
    feedback.userName = userInfo.nickname || ''
    feedback.userEmail = userInfo.email || ''
  }
}

// 触发文件选择
const triggerFileInput = () => {
  fileInput.value.click()
}

// 处理文件上传
const handleFileUpload = (event) => {
  const files = Array.from(event.target.files)
  files.forEach(file => {
    if (file.size <= 5 * 1024 * 1024) { // 5MB限制
      uploadedFiles.value.push(file)
    } else {
      alert(`文件 ${file.name} 超过5MB限制`)
    }
  })
  // 清空input
  event.target.value = ''
}

// 移除文件
const removeFile = (index) => {
  uploadedFiles.value.splice(index, 1)
}

// 提交反馈
const submitFeedback = async () => {
  if (isSubmitting.value) return
  
  isSubmitting.value = true
  
  try {
    // 构建提交数据
    const submitData = {
      ...feedback,
      attachmentUrls: uploadedFiles.value.length > 0 ? 
        JSON.stringify(uploadedFiles.value.map(f => f.name)) : null
    }
    
    const response = await helpCenterApi.submitFeedback(submitData)
    
    if (response.success) {
      emit('submit', submitData)
      alert('反馈提交成功，我们会尽快处理！')
      closeModal()
    } else {
      alert('提交失败：' + (response.message || '未知错误'))
    }
  } catch (error) {
    console.error('提交反馈失败:', error)
    alert('提交失败，请稍后重试')
  } finally {
    isSubmitting.value = false
  }
}

// 关闭弹窗
const closeModal = () => {
  emit('close')
}
</script>

<style scoped>
/* 弹窗基础样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  padding: 20px;
}

.modal-content {
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  max-width: 600px;
  width: 100%;
  max-height: 90vh;
  overflow: hidden;
  animation: modal-appear 0.3s ease;
}

@keyframes modal-appear {
  from {
    opacity: 0;
    transform: scale(0.9) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

.modal-header {
  padding: 25px 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.3rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
}

.close-btn {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  border-radius: 8px;
  width: 35px;
  height: 35px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: white;
  transition: background 0.2s;
}

.close-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.modal-body {
  padding: 30px;
  max-height: calc(90vh - 120px);
  overflow-y: auto;
}

/* 表单样式 */
.feedback-form {
  display: flex;
  flex-direction: column;
  gap: 25px;

}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-label {
  font-weight: 600;
  color: #2d3748;
  display: flex;
  align-items: center;
  gap: 8px;
}

.form-label i {
  color: #667eea;
  width: 16px;
}

.form-input,
.form-select,
.form-textarea {
  padding: 12px 16px;
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  font-size: 14px;
  transition: border-color 0.2s;
}

.form-input:focus,
.form-select:focus,
.form-textarea:focus {
  outline: none;
  border-color: #667eea;
}

.form-textarea {
  resize: vertical;
  min-height: 120px;
  font-family: inherit;
}

.contact-info {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.char-count {
  text-align: right;
  font-size: 12px;
  color: #718096;
}

/* 文件上传 */
.upload-area {
  border: 2px dashed #cbd5e0;
  border-radius: 10px;
  padding: 30px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
}

.upload-area:hover {
  border-color: #667eea;
  background: #f7fafc;
}

.upload-content i {
  font-size: 2rem;
  color: #667eea;
  margin-bottom: 10px;
}

.upload-content p {
  margin: 5px 0;
  color: #4a5568;
}

.upload-hint {
  font-size: 12px;
  color: #718096;
}

.uploaded-files {
  margin-top: 15px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.file-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  background: #f7fafc;
  border-radius: 8px;
}

.file-name {
  flex: 1;
  font-size: 14px;
  color: #4a5568;
}

.remove-file {
  background: #fed7d7;
  color: #e53e3e;
  border: none;
  border-radius: 4px;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 12px;
}

/* 按钮样式 */
.form-actions {
  display: flex;
  gap: 15px;
  justify-content: flex-end;
  margin-top: 10px;
}

.btn {
  padding: 12px 24px;
  border-radius: 10px;
  border: none;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 8px;
}

.btn-secondary {
  background: #e2e8f0;
  color: #4a5568;
}

.btn-secondary:hover {
  background: #cbd5e0;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .modal-content {
    margin: 10px;
    max-width: none;
  }
  
  .contact-info {
    grid-template-columns: 1fr;
  }
  
  .form-actions {
    flex-direction: column;
  }
}
</style>
