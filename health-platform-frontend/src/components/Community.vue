<template>


  <div class="Article-main-content"> <!-- 必须包含 .Article-main-content -->
  <!-- 左侧侧边栏 -->
  <aside class="left-sidebar">
    <section class="sidebar-block">
      <h3 class="sidebar-title"><el-icon><Expand /></el-icon> &nbsp;健康分类</h3>
      <ul class="category-list">
        <li v-for="category in categories" :key="category.id"
            class="category-item"
            :class="{ active: activeCategory === category.id }"
            @click="switchCategory(category.id)">
          <span>{{ category.name }}</span>
        </li>
      </ul>
    </section>
    <section class="sidebar-block">
      <h3 class="sidebar-title"><el-icon><Memo /></el-icon> &nbsp; 热门文章</h3>
      <ul class="hot-articles">
        <li v-for="article in hotArticles" :key="article.id" class="article-item" @click="goToArticleDetail(article.id)">
          <img :src="hot">
          <div class="article-info">
            <span class="article-title">{{ article.title }}</span>
            <div class="article-stats">
              <span class="like-count">👍 {{ article.likeCount || 0 }}</span>
              <span class="comment-count">💬 {{ article.commentCount || 0 }}</span>
            </div>
          </div>
        </li>
      </ul>
    </section>
    <section class="sidebar-block">
      <h3 class="sidebar-title"> <el-icon><Opportunity /></el-icon> &nbsp; 健康小贴士</h3>
      <div class="health-tips">
        <p v-for="tip in healthTips" :key="tip">{{ tip }}</p>
      </div>
    </section>
  </aside>

  <!-- 中间主内容 -->
  <div class="content-primary">
    <!-- 初始加载状态 -->
    <div v-if="isLoading && articles.length === 0" class="loading">
      <el-skeleton :rows="3" animated />
      <p>加载中...</p>
    </div>

    <!-- 文章列表 -->
    <div class="articles-container" v-else>
      <router-view :articles="articles"></router-view>

      <!-- 加载更多状态 -->
      <div v-if="isLoadingMore" class="loading-more">
        <el-skeleton :rows="1" animated />
        <p>加载更多...</p>
      </div>

      <!-- 没有更多数据 -->
      <div v-if="!pagination.hasMore && articles.length > 0" class="no-more">
        <p>已加载全部内容</p>
      </div>

      <!-- 空状态 -->
      <div v-if="!isLoading && articles.length === 0" class="empty-state">
        <el-icon size="64"><DocumentRemove /></el-icon>
        <p>暂无文章</p>
        <p class="empty-tip">换个分类试试吧</p>
      </div>
    </div>
  </div>

  <!-- 右侧边栏 -->
  <aside class="content-sidebar">
    <!-- 热门话题 -->
    <section class="sidebar-block hot-topics">
      <h3 class="sidebar-title">
        <img :src="hot_total"> 今日热门话题&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
        <a onclick=""><el-icon><Refresh /></el-icon>刷新</a>
      </h3>
      <ul class="topic-list">
        <li
            v-for="(topic, index) in hotTopics"
            :key="topic.id"
            class="topic-item"
            :class="{ 'top3': index < 3 }"
        >
          <span class="rank">{{ index + 1 }}.</span>
          {{ topic.title }}
          <span class="hot-tag" v-if="index < 3">HOT</span>
        </li>

      </ul>
    </section>
    <!-- 健康数据统计 -->
    <section class="sidebar-block health-stats">
      <h3 class="sidebar-title">
        <el-icon><DataAnalysis /></el-icon> 健康数据
      </h3>
      <div class="stats-grid">
        <div class="stat-item">
          <div class="stat-number">{{ totalArticles }}</div>
          <div class="stat-label">健康文章</div>
        </div>
        <div class="stat-item">
          <div class="stat-number">{{ totalUsers }}</div>
          <div class="stat-label">活跃用户</div>
        </div>
        <div class="stat-item">
          <div class="stat-number">{{ todayReads }}</div>
          <div class="stat-label">今日阅读</div>
        </div>
      </div>
    </section>
  </aside>
  </div>
</template>

<script setup>
import { ref, onMounted, watchEffect, nextTick, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';

import hot from '@/assets/hot.png';
import hot_total from '@/assets/hot_total.png';
import expert from '@/assets/expert.png';
import { getArticles } from '@/api/article';
import { ElMessage } from "element-plus";
import { emitter } from "@/utils/eventBus.js";
import { DataAnalysis, DocumentRemove } from '@element-plus/icons-vue';



const router = useRouter();
// 文章数据
const articles = ref([]);
// 热门文章数据
const hotArticles = ref([]);
// 统计数据
const totalArticles = ref(1234);
const totalUsers = ref(5678);
const todayReads = ref(890);
// 分类数据 - 从后端获取
const categories = ref([
  { id: 'all', name: '全部', tagName: null },
  { id: 'health', name: '健康知识', tagName: '健康知识' },
  { id: 'life', name: '日常生活', tagName: '日常生活' },
  { id: 'exercise', name: '健身锻炼', tagName: '健身锻炼' },
  { id: 'nutrition', name: '营养健康', tagName: '营养健康' },
  { id: 'prevention', name: '疾病预防', tagName: '疾病预防' }
]);
// 当前选中分类
const activeCategory = ref('all');
// 无限滚动参数
const pagination = ref({
  page: 1,
  size: 4, // 初始加载4篇文章
  total: 0,
  hasMore: true
});
// 加载状态
const isLoading = ref(false);
const isLoadingMore = ref(false);
// 防抖控制
const scrollTimer = ref(null);

// 获取文章数据
const fetchArticles = async (isLoadMore = false) => {
  try {
    if (isLoadMore) {
      isLoadingMore.value = true;
    } else {
      isLoading.value = true;
      pagination.value.page = 1;
      pagination.value.size = 4; // 重置为初始加载数量
      articles.value = [];
    }

    const currentCategory = categories.value.find(cat => cat.id === activeCategory.value);
    console.log('当前分类:', currentCategory);
    console.log('所有分类:', categories.value);
    
    const params = {
      page: pagination.value.page,
      size: pagination.value.size,
      tagName: currentCategory?.tagName,
      sort: 'newest'
    };

    console.log('API调用参数:', params);
    const response = await getArticles(params);
    console.log('API响应:', response);

    // 处理不同格式的API响应
    let articlesData = [];
    if (response.content) {
      // 分页格式
      articlesData = response.content;
    } else if (response.data && response.data.list) {
      // 后端实际返回格式：{data: {list: [], total: 0, ...}}
      articlesData = response.data.list;
    } else if (Array.isArray(response)) {
      // 直接数组格式
      articlesData = response;
    } else if (response.data && Array.isArray(response.data)) {
      // 包装格式
      articlesData = response.data;
    } else if (response.records) {
      // 另一种分页格式
      articlesData = response.records;
    }

    console.log('解析后的文章数据:', articlesData);

    // 处理文章数据
    const newArticles = articlesData.map(article => {
      const articleId = article.id || article.articleId;
      return {
        ...article,
        id: articleId,
        articleId: articleId,
        isLiked: article.isLiked || false,
        likeCount: article.likeCount || 0,
        commentCount: article.commentCount || 0,
        collection: article.collection || 0,
        viewCount: article.viewCount || 0
      };
    });

    if (isLoadMore) {
      articles.value.push(...newArticles);
    } else {
      articles.value = newArticles;
    }

    // 处理分页信息
    if (response.data && response.data.total !== undefined) {
      // 后端实际返回格式
      pagination.value.total = response.data.total || 0;
    } else {
      pagination.value.total = response.totalElements || 0;
    }
    pagination.value.hasMore = newArticles.length === pagination.value.size;

    console.log('[Community] 文章加载完成:', {
      category: activeCategory.value,
      page: pagination.value.page,
      total: articles.value.length,
      hasMore: pagination.value.hasMore
    });
  } catch (error) {
    console.error('加载失败:', error);
    ElMessage.error('加载文章失败，请重试');
  } finally {
    isLoading.value = false;
    isLoadingMore.value = false;
  }
};

// 切换分类
const switchCategory = async (categoryId) => {
  if (activeCategory.value === categoryId) return;

  console.log('切换分类:', categoryId);
  activeCategory.value = categoryId;

  // 重新加载文章
  await fetchArticles(false);

  // 等待DOM更新后滚动到文章列表区域
  await nextTick();
  const articlesContainer = document.querySelector('.articles-container');
  if (articlesContainer) {
    articlesContainer.scrollIntoView({ 
      behavior: 'smooth', 
      block: 'start' 
    });
  } else {
    // 如果找不到文章容器，滚动到页面顶部
    window.scrollTo({
      top: 0,
      behavior: 'smooth'
    });
  }
};

// 加载更多
const loadMore = () => {
  if (isLoadingMore.value || !pagination.value.hasMore) return;

  pagination.value.page++;
  pagination.value.size = 3; // 后续每次加载3篇文章
  fetchArticles(true);
};

// 无限滚动监听 - 监听整个页面滚动
const handleScroll = () => {
  // 防抖处理
  if (scrollTimer.value) {
    clearTimeout(scrollTimer.value);
  }

  scrollTimer.value = setTimeout(() => {
    // 获取页面滚动信息
    const scrollTop = window.pageYOffset || document.documentElement.scrollTop;
    const windowHeight = window.innerHeight;
    const documentHeight = document.documentElement.scrollHeight;

    // 距离底部的距离
    const distanceToBottom = documentHeight - (scrollTop + windowHeight);
    const threshold = 300; // 距离底部300px时开始加载

    // 当滚动到接近底部且不在加载状态时，触发加载更多
    if (distanceToBottom < threshold && !isLoadingMore.value && pagination.value.hasMore) {
      loadMore();
    }
  }, 100); // 100ms防抖
};

// 获取热门文章
const fetchHotArticles = async () => {
  try {
    const params = {
      page: 1,
      size: 5,
      sort: 'likeCount' // 按点赞数排序
    };

    console.log('获取热门文章参数:', params);
    const response = await getArticles(params);
    console.log('热门文章响应:', response);

    hotArticles.value = (response.content || []).slice(0, 3).map(article => ({
      ...article,
      id: article.id || article.articleId
    }));

    console.log('热门文章数据:', hotArticles.value);
  } catch (error) {
    console.error('获取热门文章失败:', error);
    // 设置默认的热门文章数据
    hotArticles.value = [];
  }
};

// 跳转到文章详情
const goToArticleDetail = (articleId) => {
  console.log('跳转到文章详情:', articleId);
  if (!articleId) {
    ElMessage.error('文章ID无效');
    return;
  }

  try {
    // 强制保存当前滚动位置
    const currentScrollPosition = window.pageYOffset || document.documentElement.scrollTop;
    console.log('跳转前滚动位置:', currentScrollPosition);
    sessionStorage.setItem('communityScrollPosition', currentScrollPosition.toString());
    
    // 跳转到文章详情页面
    router.push(`/article/${articleId}`);
  } catch (error) {
    console.error('跳转失败:', error);
    ElMessage.error('跳转失败，请重试');
  }
};

// 初始化加载
onMounted(async () => {
  await fetchArticles();
  await fetchHotArticles();

  // 强制恢复滚动位置
  const savedScrollPosition = sessionStorage.getItem('communityScrollPosition');
  if (savedScrollPosition) {
    const targetPosition = parseInt(savedScrollPosition);
    console.log('恢复滚动位置到:', targetPosition);
    
    // 立即设置滚动位置
    window.scrollTo(0, targetPosition);
    
    // 清理存储的位置
    sessionStorage.removeItem('communityScrollPosition');
  }

  // 记录页面加载时的滚动位置
  const currentScrollPosition = window.pageYOffset || document.documentElement.scrollTop;
  console.log('Community页面加载时滚动位置:', currentScrollPosition);

  // 添加页面滚动监听
  window.addEventListener('scroll', handleScroll, { passive: true });
});

// 清理监听器
onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
  if (scrollTimer.value) {
    clearTimeout(scrollTimer.value);
  }
});

// 模拟数据
const hotTopics = ref([
  { id: 1, title: '新冠疫苗加强针接种注意事项' },
  { id: 2, title: '如何预防季节性流感' },
  { id: 3, title: '心血管疾病早期症状识别' },
  { id: 4, title: '夏季防暑降温小技巧' },
  { id: 5, title: '儿童营养膳食搭配指南' }
]);



const healthTips = ref([
  '保持充足的睡眠对健康至关重要。',
  '每天至少喝8杯水，保持身体水分平衡。',
  '定期进行体育锻炼，增强体质。',
  '保持均衡饮食，多吃蔬菜水果。',
  '减少压力，保持良好的心态。'
]);



// 添加文章后显示
const handleRefresh = async (event) => {
  if (event.type === 'add') {
    // 显示带有动画的成功提示
    const message = ElMessage.success({
      message: '文章发布成功',
      duration: 2000,
      customClass: 'success-message',
      offset: 60
    })

    // 乐观更新：立即显示新文章（带骨架屏效果）
    const optimisticArticle = {
      ...event.article,
      isLiked: false,
      likeCount: 0,
      commentCount: 0,
      collection: 0,
      _isOptimistic: true, // 标记为乐观更新
      _skeleton: true // 标记为骨架屏状态
    }

    articles.value.unshift(optimisticArticle)

    // 3秒后静默同步真实数据
    setTimeout(async () => {
      try {
        await fetchArticles()

        // 移除骨架屏状态
        articles.value = articles.value.map(article => {
          if (article._isOptimistic) {
            return {
              ...article,
              _skeleton: false
            }
          }
          return article
        })

        // 5秒后完全移除乐观更新标记
        setTimeout(() => {
          articles.value = articles.value.filter(article => !article._isOptimistic)
        }, 2000)

      } catch (err) {
        console.error('同步失败:', err)
        // 保持乐观更新状态，但移除骨架屏
        articles.value = articles.value.map(article => {
          if (article._isOptimistic) {
            return {
              ...article,
              _skeleton: false,
              _syncError: true
            }
          }
          return article
        })
      }
    }, 3000)
  }
}

// 监听删除文章事件
const handleDeleteArticle = (articleId) => {
  fetchArticles();
}
onMounted(() => {
  /*监听删除*/
  emitter.on('delete-article', handleDeleteArticle);
  /*监听新增*/
  emitter.on('refresh-articles', handleRefresh);
});

onUnmounted(() => {
  emitter.off('refresh-articles', handleRefresh);
});


</script>

<style scoped>
@import "@/assets/scss/home.css";
/* 分类列表样式 */
.category-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.category-item {
  padding: 12px 16px;
  margin: 4px 0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.category-item:hover {
  background: rgba(135, 208, 104, 0.1);
  border-color: rgba(135, 208, 104, 0.2);
}

.category-item.active {
  background: linear-gradient(135deg, #87d068 0%, #52c41a 100%);
  color: white;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
}

.category-item span {
  display: block;
  font-size: 14px;
}

/* 热门文章样式 */
.hot-articles {
  list-style: none;
  padding: 0;
  margin: 0;
}

.article-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  margin: 8px 0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid rgba(16, 185, 129, 0.1);
}

.article-item:hover {
  background: rgba(16, 185, 129, 0.05);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.15);
}

.article-item img {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
}

.article-info {
  flex: 1;
  min-width: 0;
}

.article-title {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  line-height: 1.4;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.article-stats {
  display: flex;
  gap: 12px;
  font-size: 11px;
  color: #6b7280;
}

.like-count, .comment-count {
  display: flex;
  align-items: center;
  gap: 2px;
}

/* 健康数据统计样式 */
.health-stats .stats-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: 12px;
}

.stat-item {
  text-align: center;
  padding: 16px 12px;
  background: linear-gradient(135deg, rgba(240, 253, 244, 0.8) 0%, rgba(236, 253, 245, 0.8) 100%);
  border-radius: 12px;
  border: 1px solid rgba(16, 185, 129, 0.1);
  transition: all 0.3s ease;
}

.stat-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.15);
}

.stat-number {
  font-size: 24px;
  font-weight: 800;
  color: #10b981;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: #047857;
  font-weight: 600;
}

/* 内容区域样式 */
.content-primary {
  min-height: calc(100vh - 200px);
  padding-bottom: 40px;
}

.articles-container {
  width: 100%;
}

/* 加载状态样式 */
.loading, .loading-more {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #6b7280;
}

.loading-more {
  padding: 20px;
}

.loading p, .loading-more p {
  margin: 12px 0 0 0;
  font-size: 14px;
}

/* 空状态样式 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #6b7280;
  text-align: center;
}

.empty-state .el-icon {
  color: #d1d5db;
  margin-bottom: 16px;
}

.empty-state p {
  margin: 8px 0;
  font-size: 16px;
  font-weight: 600;
}

.empty-tip {
  font-size: 14px !important;
  font-weight: 400 !important;
  color: #9ca3af !important;
}

/* 没有更多数据样式 */
.no-more {
  text-align: center;
  padding: 20px;
  color: #9ca3af;
  font-size: 14px;
  border-top: 1px solid #f3f4f6;
  margin-top: 20px;
}

.no-more p {
  margin: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .content-primary {
    min-height: auto; /* 移除固定高度 */
    padding-bottom: 30px; /* 增大底部间距 */
  }

  .category-item {
    padding: 14px 16px; /* 增大内边距 */
    font-size: 15px; /* 增大字体 */
  }

  .article-item {
    padding: 16px 12px; /* 增大内边距 */
    margin-bottom: 16px; /* 增大间距 */
  }
  
  .article-item .article-title {
    font-size: 17px; /* 增大字体 */
    margin-bottom: 12px;
  }
  
  .article-item .article-summary {
    font-size: 15px; /* 增大字体 */
    line-height: 1.7;
  }

  .stat-item {
    padding: 16px 12px; /* 增大内边距 */
  }

  .stat-number {
    font-size: 24px; /* 增大字体 */
  }
  
  .stat-label {
    font-size: 14px; /* 增大字体 */
  }
}

.profile-btn img {
  width: 24px; /* 统一图片尺寸 */
  height: 24px;
}

.custom-input .el-input__wrapper {
  background: transparent;
  box-shadow: none !important;
  border-radius: 24px 0 0 24px;
}

.custom-input .el-input__wrapper .el-icon {
  color: var(--text-secondary);
  font-size: 18px;
}

/* 主内容区域 */
.Article-main-content {
  max-width: 1280px;
  margin: 0 auto;
  flex: 1;
  display: flex;
  gap: 2rem;
  padding: 1rem 1rem;
  position: relative;
  z-index: 10;

}

.Article-main-content .left-sidebar {
  flex: 1;
  min-width: 150px;
  max-width: 250px;
  position: sticky;
  top: 80px;
  height: fit-content;
}

.Article-main-content .content-primary {
  flex: 4;
  min-width: 0;
}

.Article-main-content .content-sidebar {
  flex: 1;
  min-width: 240px;
  position: sticky;
  top: 80px;
  height: fit-content;
}

/* 侧边栏模块 */
.sidebar-block {
  background: white;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 24px;
}

.sidebar-block .sidebar-title {
  font-size: 16px;
  color: #333;
  margin-bottom: 16px;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.sidebar-block .category-list,
.sidebar-block .hot-articles {
  list-style: none;
  padding: 0;
  margin: 0;
}

.sidebar-block .category-list .category-item,
.sidebar-block .hot-articles .article-item {
  margin-bottom: 10px;
}

.sidebar-block .category-list .category-item a,
.sidebar-block .hot-articles .article-item a {
  color: #666;
  text-decoration: none;
}

.sidebar-block .category-list .category-item a:hover,
.sidebar-block .hot-articles .article-item a:hover {
  color: #409eff;
}

.sidebar-block .health-tips p {
  margin-bottom: 8px;
  color: #666;
  padding: 8px;
  background: #f9f9f9;
  border-radius: 4px;
}

/* 话题列表 */
.topic-list .topic-item {
  padding: 12px 0;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: all 0.3s;
}

.topic-list .topic-item:last-child {
  border-bottom: none;
}

.topic-list .topic-item .rank {
  color: #999;
  min-width: 20px;
}

.topic-list .topic-item.top3 {
  font-weight: 500;
  color: #333;
}

.topic-list .topic-item.top3 .hot-tag {
  background: #ff4757;
  color: white;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  margin-left: auto;
}

.topic-list .topic-item:hover {
  transform: translateX(8px);
  color: #409eff;
}

/* 应用页脚 */
.app-footer {
  background: #2c3e50;
  color: white;
  margin-top: 3rem;
}

.app-footer .footer-content {
  max-width: 1280px;
  margin: 0 auto;
  padding: 2rem 1rem;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 2rem;
}

.app-footer .footer-section h4 {
  margin-bottom: 1rem;
  color: #ddd;
}

.app-footer .footer-section a {
  display: block;
  color: #ccc;
  margin: 0.5rem 0;
  transition: color 0.3s;
}

.app-footer .footer-section a:hover {
  color: #409eff;
}

.app-footer .copyright {
  text-align: center;
  padding: 1rem;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  color: #ddd;
}

@media (max-width: 1024px) {
  .Article-main-content {
    flex-direction: column;
    gap: 1.5rem;
  }
  
  .left-sidebar,
  .content-sidebar {
    position: static;
    max-width: 100%;
    width: 100%;
  }
  
  .content-primary {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .Article-main-content {
    margin-top: 20px;
    padding: 1rem;
    gap: 1.5rem; /* 增大间距 */
    flex-direction: column;
  }

  .left-sidebar,
  .content-sidebar {
    position: static;
    min-width: auto;
    width: 100%;
    order: 2; /* 侧边栏放在内容后面 */
  }
  
  .content-primary {
    order: 1; /* 主内容在前面 */
    width: 100%;
    min-width: 0;
    padding-bottom: 30px; /* 确保底部有足够空间 */
  }
  
  .sidebar-block {
    padding: 20px 16px; /* 增大内边距 */
    margin-bottom: 20px; /* 增大间距 */
  }
  
  .sidebar-block .sidebar-title {
    font-size: 18px; /* 增大字体 */
    margin-bottom: 16px;
    padding-bottom: 12px;
  }
  
  .category-item {
    padding: 14px 16px; /* 增大内边距 */
    font-size: 15px; /* 增大字体 */
    margin-bottom: 10px;
  }
  
  .article-item {
    padding: 16px; /* 增大内边距 */
    flex-direction: column;
    gap: 12px; /* 增大间距 */
    margin-bottom: 16px;
  }
  
  .article-item img {
    width: 100%;
    max-width: 100%;
    height: auto;
  }
  
  .article-info {
    width: 100%;
  }
  
  .article-info .article-title {
    font-size: 17px; /* 增大字体 */
    margin-bottom: 10px;
    line-height: 1.5;
  }
  
  .article-info .article-summary {
    font-size: 15px; /* 增大字体 */
    line-height: 1.7;
  }
  
  .stat-item {
    padding: 16px 12px; /* 增大内边距 */
  }
  
  .stat-number {
    font-size: 24px; /* 增大字体 */
  }
  
  .stat-label {
    font-size: 14px; /* 增大字体 */
  }
  
  .topic-item {
    padding: 14px 0; /* 增大内边距 */
    font-size: 15px; /* 增大字体 */
  }
  
  .carousel-container .el-carousel__item h3 {
    font-size: 16px; /* 增大字体 */
  }
  
  .carousel-title {
    font-size: 16px;
    width: 90%;
    padding: 8px 16px;
    bottom: 10px;
  }

  .app-header {
    padding: 0 1rem;
  }

  .app-header .main-nav {
    display: none;
  }
}

@media (max-width: 480px) {
  .Article-main-content {
    padding: 12px 10px;
    gap: 16px;
  }
  
  .sidebar-block {
    padding: 16px 14px;
    margin-bottom: 16px;
    border-radius: 10px;
  }
  
  .sidebar-block .sidebar-title {
    font-size: 16px;
    margin-bottom: 14px;
    padding-bottom: 10px;
  }
  
  .category-item {
    padding: 12px 14px;
    font-size: 14px;
    margin-bottom: 8px;
  }
  
  .article-item {
    padding: 14px 12px;
    gap: 10px;
  }

  .article-item img {
    width: 100%;
    height: auto;
    max-height: 200px;
    object-fit: cover;
  }
  
  .article-info .article-title {
    font-size: 16px;
    margin-bottom: 8px;
    line-height: 1.5;
  }

  .article-info .article-summary {
    font-size: 14px;
    line-height: 1.6;
  }

  .article-stats {
    font-size: 13px;
    margin-top: 8px;
  }
  
  .stat-item {
    padding: 14px 10px;
  }
  
  .stat-number {
    font-size: 22px;
  }
  
  .stat-label {
    font-size: 13px;
  }
  
  .topic-item {
    padding: 12px 0;
    font-size: 14px;
  }

  .topic-item .rank {
    min-width: 24px;
    font-size: 14px;
  }

  .health-tips p {
    font-size: 13px;
    padding: 10px;
    margin-bottom: 10px;
  }
  
  .carousel-title {
    font-size: 15px;
    padding: 8px 14px;
    width: 85%;
  }

  .carousel-container {
    margin: 0.75rem auto 1.5rem;
    border-radius: 10px;
  }
}

/* 轮播图样式 */
.el-carousel__item h3 {
  color: #475669;
  opacity: 0.75;
  line-height: 200px;
  margin: 0;
  text-align: center;
}

.el-carousel__item:nth-child(2n) {
  background-color: #99a9bf;
}

.el-carousel__item:nth-child(2n + 1) {
  background-color: #d3dce6;
}

/* 轮播图容器 */
.carousel-container {
  width: 100%;
  max-width: 1500px;
  margin: 1rem auto 2rem;
  position: relative;
  z-index: 20;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.carousel-container .el-carousel__item h3 {
  line-height: 1.5;
  padding: 16px;
}

.carousel-image {
  width: 100%;
  height: 100%;
  transition: transform 0.3s;
}

.carousel-image:hover {
  transform: scale(1.02);
}

/* 自定义标题样式 */
.carousel-title {
  position: absolute !important;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  color: white !important;
  font-size: 24px;
  text-shadow: 1px 1px 4px rgba(0, 0, 0, 0.5);
  z-index: 10;
  width: 30%;
  padding: 12px 24px;
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
}



/* 顶部导航链接样式 */
.main-nav .nav-item {
  text-decoration: none !important;
}





.search-box .custom-input .el-input__wrapper:hover {
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.2);
}

.search-box .custom-input input {
  font-size: 14px;
  color: #333;
}

.search-box .custom-input input::placeholder {
  color: #999;
}



/* 移动端搜索栏适配 */
@media (max-width: 768px) {
  .search-box {
    flex-direction: column;
  }

  .search-box .custom-input .el-input__wrapper {
    border-radius: 20px;
    padding: 0 16px;
  }

  .search-box .search-btn {
    width: 100%;
    padding: 12px;
    border-radius: 20px;
  }
}

/* 待同步文章视觉提示 */
.article-item[data-pending] {
  position: relative;
  opacity: 0.9;
}

.article-item[data-pending]::after {
  content: "同步中...";
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(245, 159, 7, 0.2);
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { opacity: 0.6; }
  50% { opacity: 1; }
  100% { opacity: 0.6; }
}

</style>