<template>
  <div class="modal-overlay" @click="closeModal">
    <div class="modal-content article-modal" @click.stop>
      <!-- 头部 -->
      <div class="modal-header">
        <h3>
          <i class="fas fa-file-alt"></i>
          帮助文档
        </h3>
        <button class="close-btn" @click="closeModal">
          <i class="fas fa-times"></i>
        </button>
      </div>

      <!-- 内容 -->
      <div class="modal-body">
        <div v-if="loading" class="loading-state">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="article" class="article-content">
          <!-- 文章头部信息 -->
          <div class="article-header">
            <h1 class="article-title">{{ article.title }}</h1>
            <div class="article-meta">
              <span class="meta-item">
                <i class="fas fa-folder"></i>
                {{ article.categoryName }}
              </span>
              <span class="meta-item">
                <i class="fas fa-eye"></i>
                {{ article.viewCount }} 次浏览
              </span>
              <span class="meta-item">
                <i class="fas fa-thumbs-up"></i>
                {{ article.helpfulCount }} 人觉得有用
              </span>
              <span class="meta-item">
                <i class="fas fa-clock"></i>
                {{ formatDate(article.createdAt) }}
              </span>
            </div>
          </div>

          <!-- 文章内容 -->
          <div class="article-body">
            <div v-html="formatContent(article.content)" class="content-html"></div>
          </div>

          <!-- 文章底部操作 -->
          <div class="article-footer">
            <div class="helpful-section">
              <p class="helpful-question">这篇文章对您有帮助吗？</p>
              <div class="helpful-actions">
                <button 
                  class="helpful-btn helpful-yes"
                  @click="markHelpful"
                  :disabled="hasMarkedHelpful"
                >
                  <i class="fas fa-thumbs-up"></i>
                  {{ hasMarkedHelpful ? '已标记有用' : '有用' }}
                </button>
                <button class="helpful-btn helpful-no" @click="showFeedbackForm">
                  <i class="fas fa-comment"></i>
                  反馈问题
                </button>
              </div>
            </div>

            <!-- 相关文章推荐 -->
            <div v-if="relatedArticles.length > 0" class="related-section">
              <h3 class="related-title">
                <i class="fas fa-lightbulb"></i>
                相关文章
              </h3>
              <div class="related-articles">
                <div 
                  v-for="related in relatedArticles" 
                  :key="related.id"
                  class="related-item"
                  @click="viewRelatedArticle(related.id)"
                >
                  <h4 class="related-item-title">{{ related.title }}</h4>
                  <p class="related-item-summary">{{ related.summary }}</p>
                  <div class="related-item-meta">
                    <span class="view-count">
                      <i class="fas fa-eye"></i>
                      {{ related.viewCount }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-else class="error-state">
          <div class="error-icon">
            <i class="fas fa-exclamation-triangle"></i>
          </div>
          <p>文章加载失败</p>
          <button class="retry-btn" @click="loadArticle">重试</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { helpCenterApi } from '@/api/helpCenter.js'

// 定义props和事件
const props = defineProps({
  articleId: {
    type: Number,
    required: true
  }
})

const emit = defineEmits(['close'])

// 响应式数据
const article = ref(null)
const relatedArticles = ref([])
const loading = ref(false)
const hasMarkedHelpful = ref(false)

// 监听articleId变化
watch(() => props.articleId, (newId) => {
  if (newId) {
    loadArticle()
  }
}, { immediate: true })

// 页面加载时获取文章
onMounted(() => {
  if (props.articleId) {
    loadArticle()
  }
})

// 加载文章详情
const loadArticle = async () => {
  if (!props.articleId) return
  
  loading.value = true
  
  try {
    const response = await helpCenterApi.getArticleById(props.articleId)
    
    if (response.success) {
      article.value = response.data
      // 加载相关文章
      await loadRelatedArticles()
    }
  } catch (error) {
    console.error('加载文章失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载相关文章
const loadRelatedArticles = async () => {
  if (!article.value) return
  
  try {
    const response = await helpCenterApi.getArticles({
      categoryId: article.value.categoryId,
      page: 1,
      size: 3
    })
    
    if (response.success) {
      // 排除当前文章
      relatedArticles.value = response.data.records.filter(
        item => item.id !== article.value.id
      ).slice(0, 3)
    }
  } catch (error) {
    console.error('加载相关文章失败:', error)
  }
}

// 标记文章有用
const markHelpful = async () => {
  if (hasMarkedHelpful.value) return
  
  try {
    const response = await helpCenterApi.markArticleHelpful(props.articleId)
    
    if (response.success) {
      hasMarkedHelpful.value = true
      article.value.helpfulCount++
      // 可以显示感谢提示
      showToast('感谢您的反馈！')
    }
  } catch (error) {
    console.error('标记有用失败:', error)
  }
}

// 显示反馈表单
const showFeedbackForm = () => {
  // 这里可以打开反馈弹窗或跳转到反馈页面
  emit('close')
  // 触发父组件显示反馈弹窗
  setTimeout(() => {
    const event = new CustomEvent('showFeedback')
    window.dispatchEvent(event)
  }, 300)
}

// 查看相关文章
const viewRelatedArticle = (articleId) => {
  // 更新当前文章ID，触发重新加载
  emit('close')
  setTimeout(() => {
    const event = new CustomEvent('viewArticle', { detail: { articleId } })
    window.dispatchEvent(event)
  }, 300)
}

// 格式化内容
const formatContent = (content) => {
  if (!content) return ''
  
  // 简单的Markdown转HTML（可以使用更完整的Markdown解析器）
  return content
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.*?)\*/g, '<em>$1</em>')
    .replace(/`(.*?)`/g, '<code>$1</code>')
}

// 格式化日期
const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

// 显示提示
const showToast = (message) => {
  // 简单的提示实现
  const toast = document.createElement('div')
  toast.textContent = message
  toast.style.cssText = `
    position: fixed;
    top: 20px;
    right: 20px;
    background: #48bb78;
    color: white;
    padding: 12px 20px;
    border-radius: 8px;
    z-index: 10000;
    animation: slideIn 0.3s ease;
  `
  document.body.appendChild(toast)
  
  setTimeout(() => {
    toast.remove()
  }, 3000)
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
  max-width: 800px;
  width: 100%;
  max-height: 90vh;
  overflow: hidden;
  animation: modal-appear 0.3s ease;
}

.article-modal {
  max-width: 900px;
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
  max-height: calc(90vh - 120px);
  overflow-y: auto;
}

/* 加载状态 */
.loading-state {
  padding: 60px;
  text-align: center;
  color: #718096;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid #e2e8f0;
  border-top: 3px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 错误状态 */
.error-state {
  padding: 60px;
  text-align: center;
  color: #718096;
}

.error-icon {
  font-size: 3rem;
  color: #f56565;
  margin-bottom: 20px;
}

.retry-btn {
  background: #667eea;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 10px 20px;
  cursor: pointer;
  margin-top: 15px;
}

/* 文章内容 */
.article-content {
  padding: 30px;
}

.article-header {
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid #e2e8f0;
}

.article-title {
  font-size: 1.8rem;
  font-weight: 700;
  color: #2d3748;
  margin-bottom: 15px;
  line-height: 1.3;
}

.article-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 0.9rem;
  color: #718096;
}

.meta-item i {
  color: #667eea;
}

.article-body {
  margin-bottom: 40px;
  line-height: 1.7;
  color: #4a5568;
}

.content-html {
  font-size: 1rem;
}

.content-html :deep(strong) {
  font-weight: 600;
  color: #2d3748;
}

.content-html :deep(code) {
  background: #f7fafc;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'Courier New', monospace;
  font-size: 0.9em;
}

/* 文章底部 */
.article-footer {
  border-top: 2px solid #e2e8f0;
  padding-top: 30px;
}

.helpful-section {
  margin-bottom: 40px;
  text-align: center;
}

.helpful-question {
  font-size: 1.1rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 20px;
}

.helpful-actions {
  display: flex;
  gap: 15px;
  justify-content: center;
}

.helpful-btn {
  padding: 12px 24px;
  border-radius: 10px;
  border: 2px solid;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 8px;
}

.helpful-yes {
  background: #48bb78;
  color: white;
  border-color: #48bb78;
}

.helpful-yes:hover:not(:disabled) {
  background: #38a169;
  border-color: #38a169;
}

.helpful-yes:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.helpful-no {
  background: white;
  color: #4a5568;
  border-color: #e2e8f0;
}

.helpful-no:hover {
  background: #f7fafc;
  border-color: #cbd5e0;
}

/* 相关文章 */
.related-section {
  margin-top: 30px;
}

.related-title {
  font-size: 1.2rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.related-title i {
  color: #667eea;
}

.related-articles {
  display: grid;
  gap: 15px;
}

.related-item {
  padding: 20px;
  background: #f7fafc;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
  border: 2px solid transparent;
}

.related-item:hover {
  background: white;
  border-color: #667eea;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.related-item-title {
  font-size: 1rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 8px;
}

.related-item-summary {
  color: #718096;
  font-size: 0.9rem;
  margin-bottom: 10px;
  line-height: 1.4;
}

.related-item-meta {
  display: flex;
  justify-content: flex-end;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 0.8rem;
  color: #a0aec0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .modal-content {
    margin: 10px;
    max-width: none;
  }
  
  .article-title {
    font-size: 1.5rem;
  }
  
  .article-meta {
    flex-direction: column;
    gap: 10px;
  }
  
  .helpful-actions {
    flex-direction: column;
    align-items: center;
  }
}
</style>
