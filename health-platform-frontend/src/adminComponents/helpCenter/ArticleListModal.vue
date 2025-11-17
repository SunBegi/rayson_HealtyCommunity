<template>
  <div class="modal-overlay" @click="closeModal">
    <div class="modal-content list-modal" @click.stop>
      <!-- 头部 -->
      <div class="modal-header">
        <h3>
          <i class="fas fa-list"></i>
          {{ getModalTitle() }}
        </h3>
        <button class="close-btn" @click="closeModal">
          <i class="fas fa-times"></i>
        </button>
      </div>

      <!-- 内容 -->
      <div class="modal-body">
        <!-- 搜索和筛选 -->
        <div class="filter-section">
          <div class="search-box">
            <i class="fas fa-search"></i>
            <input 
              type="text" 
              v-model="localSearchKeyword" 
              placeholder="搜索文章..."
              @keyup.enter="searchArticles"
            >
            <button @click="searchArticles" class="search-btn">搜索</button>
          </div>
        </div>

        <!-- 文章列表 -->
        <div v-if="loading" class="loading-state">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>

        <div v-else-if="articles.length > 0" class="articles-list">
          <div 
            v-for="article in articles" 
            :key="article.id"
            class="article-item"
            @click="viewArticle(article.id)"
          >
            <div class="article-content">
              <div class="article-header">
                <h3 class="article-title">{{ article.title }}</h3>
                <div class="article-badges">
                  <span v-if="article.pinned" class="badge pinned">
                    <i class="fas fa-thumbtack"></i>
                    置顶
                  </span>
                  <span class="badge category">{{ article.categoryName }}</span>
                </div>
              </div>
              
              <p class="article-summary">{{ article.summary }}</p>
              
              <div class="article-meta">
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
            
            <div class="article-arrow">
              <i class="fas fa-chevron-right"></i>
            </div>
          </div>
        </div>

        <div v-else class="empty-state">
          <div class="empty-icon">
            <i class="fas fa-search"></i>
          </div>
          <p>{{ getEmptyMessage() }}</p>
          <button v-if="searchKeyword" @click="clearSearch" class="clear-btn">
            清除搜索条件
          </button>
        </div>

        <!-- 分页 -->
        <div v-if="pagination.total > 0" class="pagination">
          <button 
            class="page-btn"
            :disabled="pagination.current <= 1"
            @click="changePage(pagination.current - 1)"
          >
            <i class="fas fa-chevron-left"></i>
            上一页
          </button>
          
          <div class="page-info">
            第 {{ pagination.current }} 页，共 {{ pagination.pages }} 页
          </div>
          
          <button 
            class="page-btn"
            :disabled="pagination.current >= pagination.pages"
            @click="changePage(pagination.current + 1)"
          >
            下一页
            <i class="fas fa-chevron-right"></i>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { helpCenterApi } from '@/api/helpCenter.js'

// 定义props和事件
const props = defineProps({
  categoryId: {
    type: Number,
    default: null
  },
  searchKeyword: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['close', 'view-article'])

// 响应式数据
const articles = ref([])
const loading = ref(false)
const localSearchKeyword = ref(props.searchKeyword)
const currentCategoryId = ref(props.categoryId)

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0,
  pages: 0
})

// 监听props变化
watch(() => props.categoryId, (newId) => {
  currentCategoryId.value = newId
  pagination.current = 1
  loadArticles()
})

watch(() => props.searchKeyword, (newKeyword) => {
  localSearchKeyword.value = newKeyword
  pagination.current = 1
  loadArticles()
})

// 页面加载时获取文章
onMounted(() => {
  loadArticles()
})

// 加载文章列表
const loadArticles = async () => {
  loading.value = true
  
  try {
    let response
    
    if (localSearchKeyword.value.trim()) {
      // 搜索文章
      response = await helpCenterApi.searchArticles({
        keyword: localSearchKeyword.value.trim(),
        page: pagination.current,
        size: pagination.size
      })
    } else {
      // 按分类获取文章
      response = await helpCenterApi.getArticles({
        categoryId: currentCategoryId.value,
        page: pagination.current,
        size: pagination.size
      })
    }
    
    if (response.success) {
      articles.value = response.data.records || []
      pagination.total = response.data.total || 0
      pagination.pages = Math.ceil(pagination.total / pagination.size)
    }
  } catch (error) {
    console.error('加载文章列表失败:', error)
    articles.value = []
  } finally {
    loading.value = false
  }
}

// 搜索文章
const searchArticles = () => {
  currentCategoryId.value = null
  pagination.current = 1
  loadArticles()
}

// 清除搜索
const clearSearch = () => {
  localSearchKeyword.value = ''
  currentCategoryId.value = props.categoryId
  pagination.current = 1
  loadArticles()
}

// 切换页码
const changePage = (page) => {
  if (page >= 1 && page <= pagination.pages) {
    pagination.current = page
    loadArticles()
  }
}

// 查看文章
const viewArticle = (articleId) => {
  emit('view-article', articleId)
}

// 获取弹窗标题
const getModalTitle = () => {
  if (localSearchKeyword.value.trim()) {
    return `搜索结果："${localSearchKeyword.value}"`
  }
  if (currentCategoryId.value) {
    return '分类文章'
  }
  return '所有文章'
}

// 获取空状态消息
const getEmptyMessage = () => {
  if (localSearchKeyword.value.trim()) {
    return `没有找到包含"${localSearchKeyword.value}"的文章`
  }
  return '暂无文章'
}

// 格式化日期
const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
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

.list-modal {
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
  padding: 30px;
}

/* 筛选区域 */
.filter-section {
  margin-bottom: 25px;
}

.search-box {
  display: flex;
  background: #f7fafc;
  border-radius: 12px;
  padding: 5px;
  border: 2px solid #e2e8f0;
  transition: border-color 0.2s;
}

.search-box:focus-within {
  border-color: #667eea;
}

.search-box i {
  color: #718096;
  padding: 12px 15px;
  font-size: 16px;
}

.search-box input {
  flex: 1;
  border: none;
  outline: none;
  padding: 12px 10px;
  font-size: 14px;
  background: transparent;
}

.search-btn {
  background: #667eea;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 10px 20px;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s;
}

.search-btn:hover {
  background: #5a67d8;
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

/* 文章列表 */
.articles-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.article-item {
  background: white;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  padding: 25px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  transition: all 0.2s;
}

.article-item:hover {
  border-color: #667eea;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.article-content {
  flex: 1;
}

.article-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.article-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: #2d3748;
  margin: 0;
  line-height: 1.4;
}

.article-badges {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
  margin-left: 15px;
}

.badge {
  padding: 4px 10px;
  border-radius: 15px;
  font-size: 0.75rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 4px;
}

.badge.pinned {
  background: #fed7d7;
  color: #c53030;
}

.badge.category {
  background: #e2e8f0;
  color: #4a5568;
}

.article-summary {
  color: #718096;
  margin-bottom: 15px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-meta {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 0.85rem;
  color: #a0aec0;
}

.meta-item i {
  color: #667eea;
}

.article-arrow {
  color: #cbd5e0;
  font-size: 1.2rem;
  margin-left: 20px;
}

/* 空状态 */
.empty-state {
  padding: 60px;
  text-align: center;
  color: #718096;
}

.empty-icon {
  font-size: 3rem;
  color: #cbd5e0;
  margin-bottom: 20px;
}

.clear-btn {
  background: #667eea;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 10px 20px;
  cursor: pointer;
  margin-top: 15px;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 2px solid #e2e8f0;
}

.page-btn {
  background: #667eea;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 10px 16px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-btn:hover:not(:disabled) {
  background: #5a67d8;
}

.page-btn:disabled {
  background: #e2e8f0;
  color: #a0aec0;
  cursor: not-allowed;
}

.page-info {
  color: #718096;
  font-size: 0.9rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .modal-content {
    margin: 10px;
    max-width: none;
  }
  
  .article-header {
    flex-direction: column;
    gap: 10px;
  }
  
  .article-badges {
    margin-left: 0;
  }
  
  .article-meta {
    flex-direction: column;
    gap: 8px;
  }
  
  .pagination {
    flex-direction: column;
    gap: 15px;
  }
}
</style>
