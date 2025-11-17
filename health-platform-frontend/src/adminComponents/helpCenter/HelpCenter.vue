<template>
  <div class="help-center">
    <!-- 头部搜索区域 -->
    <div class="help-header">
      <div class="container">
        <h1 class="help-title">
          <i class="fas fa-question-circle"></i>
          帮助中心
        </h1>
        <p class="help-subtitle">我们随时为您提供帮助</p>
        
        <!-- 搜索框 -->
        <div class="search-section">
          <div class="search-box">
            <i class="fas fa-search search-icon"></i>
            <input 
              type="text" 
              v-model="searchKeyword" 
              placeholder="搜索帮助文档..." 
              @keyup.enter="searchArticles"
              class="search-input"
            >
            <button @click="searchArticles" class="search-btn">搜索</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="help-content">
      <div class="container">
        <!-- 置顶文章 -->
        <div v-if="pinnedArticles.length > 0" class="pinned-section">
          <h2 class="section-title">
            <i class="fas fa-thumbtack"></i>
            重要公告
          </h2>
          <div class="pinned-articles">
            <div 
              v-for="article in pinnedArticles" 
              :key="article.id"
              class="pinned-article"
              @click="viewArticle(article.id)"
            >
              <div class="pinned-content">
                <h3 class="pinned-title">{{ article.title }}</h3>
                <p class="pinned-summary">{{ article.summary }}</p>
                <div class="pinned-meta">
                  <span class="meta-item">
                    <i class="fas fa-eye"></i>
                    {{ article.viewCount }} 次浏览
                  </span>
                  <span class="meta-item">
                    <i class="fas fa-clock"></i>
                    {{ formatDate(article.createdAt) }}
                  </span>
                </div>
              </div>
              <div class="pinned-icon">
                <i class="fas fa-chevron-right"></i>
              </div>
            </div>
          </div>
        </div>

        <!-- 分类导航 -->
        <div class="categories-section">
          <h2 class="section-title">
            <i class="fas fa-th-large"></i>
            帮助分类
          </h2>
          <div class="categories-grid">
            <div 
              v-for="category in categories" 
              :key="category.id"
              class="category-card"
              @click="selectCategory(category.id)"
            >
              <div class="category-icon">
                <i :class="getCategoryIcon(category.name)"></i>
              </div>
              <div class="category-info">
                <h3 class="category-name">{{ category.name }}</h3>
                <p class="category-desc">{{ category.description }}</p>
                <span class="article-count">{{ category.articleCount }} 篇文章</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 热门文章 -->
        <div class="popular-section">
          <h2 class="section-title">
            <i class="fas fa-fire"></i>
            热门文章
          </h2>
          <div class="popular-articles">
            <div 
              v-for="article in popularArticles" 
              :key="article.id"
              class="popular-article"
              @click="viewArticle(article.id)"
            >
              <div class="popular-content">
                <h3 class="popular-title">{{ article.title }}</h3>
                <p class="popular-summary">{{ article.summary }}</p>
                <div class="popular-meta">
                  <span class="category-tag">{{ article.categoryName }}</span>
                  <span class="view-count">
                    <i class="fas fa-eye"></i>
                    {{ article.viewCount }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 快速操作 -->
        <div class="quick-actions">
          <h2 class="section-title">
            <i class="fas fa-bolt"></i>
            快速操作
          </h2>
          <div class="actions-grid">
            <div class="action-card" @click="showFeedbackModal">
              <div class="action-icon feedback">
                <i class="fas fa-comment-dots"></i>
              </div>
              <h3 class="action-title">意见反馈</h3>
              <p class="action-desc">遇到问题或有建议？告诉我们</p>
            </div>
            
            <div class="action-card" @click="contactSupport">
              <div class="action-icon support">
                <i class="fas fa-headset"></i>
              </div>
              <h3 class="action-title">联系客服</h3>
              <p class="action-desc">在线客服为您解答疑问</p>
            </div>
            
            <div class="action-card" @click="viewAllArticles">
              <div class="action-icon articles">
                <i class="fas fa-list"></i>
              </div>
              <h3 class="action-title">浏览全部</h3>
              <p class="action-desc">查看所有帮助文档</p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 反馈弹窗 -->
    <FeedbackModal 
      v-if="showFeedback" 
      @close="showFeedback = false"
      @submit="handleFeedbackSubmit"
    />

    <!-- 文章详情弹窗 -->
    <ArticleModal 
      v-if="showArticleModal" 
      :article-id="selectedArticleId"
      @close="showArticleModal = false"
    />

    <!-- 文章列表弹窗 -->
    <ArticleListModal 
      v-if="showArticleList" 
      :category-id="selectedCategoryId"
      :search-keyword="currentSearchKeyword"
      @close="showArticleList = false"
      @view-article="viewArticle"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { helpCenterApi } from '@/api/helpCenter.js'
import FeedbackModal from './FeedbackModal.vue'
import ArticleModal from './ArticleModal.vue'
import ArticleListModal from './ArticleListModal.vue'

// 响应式数据
const searchKeyword = ref('')
const currentSearchKeyword = ref('')
const categories = ref([])
const pinnedArticles = ref([])
const popularArticles = ref([])
const showFeedback = ref(false)
const showArticleModal = ref(false)
const showArticleList = ref(false)
const selectedArticleId = ref(null)
const selectedCategoryId = ref(null)

// 页面加载时获取数据
onMounted(async () => {
  await loadData()
})

// 加载页面数据
const loadData = async () => {
  try {
    // 并行加载数据
    const [categoriesRes, pinnedRes, popularRes] = await Promise.all([
      helpCenterApi.getCategories(),
      helpCenterApi.getPinnedArticles(),
      helpCenterApi.getPopularArticles(6)
    ])

    if (categoriesRes.success) {
      categories.value = categoriesRes.data
    }
    
    if (pinnedRes.success) {
      pinnedArticles.value = pinnedRes.data
    }
    
    if (popularRes.success) {
      popularArticles.value = popularRes.data
    }
  } catch (error) {
    console.error('加载帮助中心数据失败:', error)
  }
}

// 搜索文章
const searchArticles = () => {
  if (searchKeyword.value.trim()) {
    currentSearchKeyword.value = searchKeyword.value.trim()
    selectedCategoryId.value = null
    showArticleList.value = true
  }
}

// 选择分类
const selectCategory = (categoryId) => {
  selectedCategoryId.value = categoryId
  currentSearchKeyword.value = ''
  showArticleList.value = true
}

// 查看文章详情
const viewArticle = (articleId) => {
  selectedArticleId.value = articleId
  showArticleModal.value = true
}

// 查看所有文章
const viewAllArticles = () => {
  selectedCategoryId.value = null
  currentSearchKeyword.value = ''
  showArticleList.value = true
}

// 显示反馈弹窗
const showFeedbackModal = () => {
  showFeedback.value = true
}

// 联系客服
const contactSupport = () => {
  // 这里可以集成在线客服系统
  alert('客服功能开发中，请通过意见反馈联系我们')
}

// 处理反馈提交
const handleFeedbackSubmit = (feedback) => {
  console.log('反馈提交:', feedback)
  showFeedback.value = false
  // 可以显示成功提示
}

// 获取分类图标
const getCategoryIcon = (categoryName) => {
  const iconMap = {
    '账户问题': 'fas fa-user-circle',
    '功能使用': 'fas fa-cogs',
    '支付问题': 'fas fa-credit-card',
    '技术支持': 'fas fa-tools',
    '内容问题': 'fas fa-file-alt',
    '其他问题': 'fas fa-question'
  }
  return iconMap[categoryName] || 'fas fa-folder'
}

// 格式化日期
const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.help-center {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

/* 头部区域 */
.help-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 60px 0;
  text-align: center;
}

.help-title {
  font-size: 2.5rem;
  font-weight: 700;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 15px;
}

.help-subtitle {
  font-size: 1.2rem;
  opacity: 0.9;
  margin-bottom: 40px;
}

.search-section {
  max-width: 600px;
  margin: 0 auto;
}

.search-box {
  display: flex;
  background: white;
  border-radius: 50px;
  padding: 5px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.search-icon {
  color: #666;
  padding: 15px 20px;
  font-size: 18px;
}

.search-input {
  flex: 1;
  border: none;
  outline: none;
  padding: 15px 10px;
  font-size: 16px;
  background: transparent;
}

.search-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 45px;
  padding: 12px 30px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.search-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

/* 内容区域 */
.help-content {
  padding: 60px 0;
}

.section-title {
  font-size: 1.8rem;
  font-weight: 700;
  color: #2d3748;
  margin-bottom: 30px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-title i {
  color: #667eea;
}

/* 置顶文章 */
.pinned-section {
  margin-bottom: 60px;
}

.pinned-articles {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.pinned-article {
  background: linear-gradient(135deg, #ffeaa7 0%, #fab1a0 100%);
  border-radius: 15px;
  padding: 25px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.pinned-article:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
}

.pinned-content {
  flex: 1;
}

.pinned-title {
  font-size: 1.3rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 8px;
}

.pinned-summary {
  color: #4a5568;
  margin-bottom: 12px;
  line-height: 1.5;
}

.pinned-meta {
  display: flex;
  gap: 20px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 0.9rem;
  color: #718096;
}

.pinned-icon {
  color: #2d3748;
  font-size: 1.2rem;
}

/* 分类网格 */
.categories-section {
  margin-bottom: 60px;
}

.categories-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 25px;
}

.category-card {
  background: white;
  border-radius: 15px;
  padding: 30px;
  display: flex;
  align-items: center;
  gap: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
  border: 2px solid transparent;
}

.category-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.15);
  border-color: #667eea;
}

.category-icon {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 1.5rem;
}

.category-info {
  flex: 1;
}

.category-name {
  font-size: 1.2rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 8px;
}

.category-desc {
  color: #718096;
  margin-bottom: 8px;
  line-height: 1.4;
}

.article-count {
  background: #e2e8f0;
  color: #4a5568;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 500;
}

/* 热门文章 */
.popular-section {
  margin-bottom: 60px;
}

.popular-articles {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 20px;
}

.popular-article {
  background: white;
  border-radius: 12px;
  padding: 25px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 3px 10px rgba(0, 0, 0, 0.08);
  border-left: 4px solid #667eea;
}

.popular-article:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.popular-title {
  font-size: 1.1rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 10px;
  line-height: 1.4;
}

.popular-summary {
  color: #718096;
  margin-bottom: 15px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.popular-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.category-tag {
  background: #e2e8f0;
  color: #4a5568;
  padding: 4px 10px;
  border-radius: 15px;
  font-size: 0.8rem;
}

.view-count {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #718096;
  font-size: 0.9rem;
}

/* 快速操作 */
.quick-actions {
  margin-bottom: 40px;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 25px;
}

.action-card {
  background: white;
  border-radius: 15px;
  padding: 30px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
}

.action-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.15);
}

.action-icon {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  font-size: 1.8rem;
  color: white;
}

.action-icon.feedback {
  background: linear-gradient(135deg, #ff7675 0%, #fd79a8 100%);
}

.action-icon.support {
  background: linear-gradient(135deg, #00b894 0%, #00cec9 100%);
}

.action-icon.articles {
  background: linear-gradient(135deg, #6c5ce7 0%, #a29bfe 100%);
}

.action-title {
  font-size: 1.2rem;
  font-weight: 600;
  color: #2d3748;
  margin-bottom: 10px;
}

.action-desc {
  color: #718096;
  line-height: 1.4;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .help-title {
    font-size: 2rem;
  }

  .categories-grid {
    grid-template-columns: 1fr;
  }

  .popular-articles {
    grid-template-columns: 1fr;
  }

  .actions-grid {
    grid-template-columns: 1fr;
  }

  .pinned-article {
    flex-direction: column;
    text-align: center;
    gap: 15px;
  }

  .category-card {
    flex-direction: column;
    text-align: center;
  }
}
</style>
