<template>
  <!-- 移动端：抖音式全屏滑动流（仅社区首页） -->
  <CommunityMobileFeed
    v-if="isMobileFeed"
    :articles="articles"
    :has-more="pagination.hasMore"
    :is-loading-more="isLoadingMore"
    :is-loading="isLoading"
    @load-more="loadMore"
  />
  <!-- 桌面端 / 非社区首页：正常布局 -->
  <div v-else class="Article-main-content" :class="{ 'author-page-layout': isAuthorPage }">
  <!-- 左侧侧边栏 -->
  <aside class="left-sidebar">
    <!-- 作者主页：显示优质博主 -->
    <section v-if="isAuthorPage" class="sidebar-block desktop-only blogger-block">
      <h3 class="sidebar-title"><el-icon><svg t="1764694981409" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="3869" width="200" height="200"><path d="M0 0m512 0l0 0q512 0 512 512l0 0q0 512-512 512l0 0q-512 0-512-512l0 0q0-512 512-512Z" fill="#3afa46" p-id="3870" data-spm-anchor-id="a313x.search_index.0.i2.420d3a81j4XbAh" class="selected"></path><path d="M220.5696 312.9344H479.232v21.8112c-15.5648 2.0992-26.4192 5.4272-32.3072 10.1888-6.0416 4.6592-9.0624 12.032-9.0624 22.0672 0 14.2848 9.984 44.544 30.0544 90.8288 20.0704 46.2336 48.1792 104.1408 84.48 173.7216 37.9392-84.1216 64-144.7936 78.0288-181.9648 14.0288-37.3248 20.992-62.8736 20.992-76.8 0-11.6224-3.584-20.48-10.752-26.2144-7.168-5.888-19.1488-9.728-35.9424-11.52v-22.1184h199.5776v22.1184c-19.5584 1.4848-35.84 7.5776-48.9984 18.2272-13.056 10.8032-28.16 32.4608-45.056 65.28a4548.8128 4548.8128 0 0 0-75.9296 158.208 6932.5824 6932.5824 0 0 0-85.3504 194.4576c-13.568 24.832-56.5248 25.6512-68.4032 0-15.6672-32.1536-37.1712-76.3904-64.3584-132.9664-97.28-202.0864-161.3824-303.2064-192.0512-303.2064h-3.5328v-22.1184z" fill="#FFFFFF" p-id="3871" data-spm-anchor-id="a313x.search_index.0.i1.420d3a81j4XbAh" class=""></path></svg></el-icon> &nbsp;优质博主</h3>
      <ul class="blogger-list">
        <li v-for="(blogger, index) in topBloggers" :key="blogger.id" 
            class="blogger-item"
            @click="goToAuthorProfile(blogger.id)">
          <img :src="blogger.avatar ? getFileUrl(blogger.avatar) : defaultAvatar" 
               class="blogger-avatar" 
               :alt="blogger.nickname">
          <div class="blogger-info">
            <el-tooltip 
              :content="blogger.nickname" 
              placement="top"
              :disabled="!isNicknameTruncated(blogger.nickname)">
              <div class="blogger-name">{{ blogger.nickname }}</div>
            </el-tooltip>
          </div>
        </li>
      </ul>
    </section>
    <!-- 非作者主页：显示健康分类 -->
    <section v-else class="sidebar-block desktop-only category-block">
      <h3 class="sidebar-title"><el-icon><Expand /></el-icon> &nbsp;文章分类</h3>
      <ul class="category-list">
        <li v-for="category in categories" :key="category.id"
            class="category-item"
            :class="{ active: activeCategory === category.id }"
            @click="switchCategory(category.id)">
          <span>{{ category.name }}</span>
        </li>
      </ul>
    </section>
    
    <section class="sidebar-block health-tips-block">
      <h3 class="sidebar-title"> <el-icon><Opportunity /></el-icon> &nbsp; 健康小贴士</h3>
      <div class="health-tips">
        <p v-for="tip in healthTips" :key="tip">{{ tip }}</p>
      </div>
    </section>
  </aside>

  <!-- 中间主内容 -->
  <div class="content-primary">
    <!-- 移动端：折叠按钮和内容（放在文章内容上方） -->
    <div class="mobile-toggle-buttons">
      <button class="mobile-toggle-btn" @click="showCategoryMobile = !showCategoryMobile">
        <el-icon><Expand /></el-icon>
        <span>健康分类</span>
        <el-icon class="toggle-icon" :class="{ 'rotated': showCategoryMobile }"><ArrowDown /></el-icon>
      </button>
      <button class="mobile-toggle-btn" @click="showHotArticlesMobile = !showHotArticlesMobile">
        <el-icon><Memo /></el-icon>
        <span>热门文章</span>
        <el-icon class="toggle-icon" :class="{ 'rotated': showHotArticlesMobile }"><ArrowDown /></el-icon>
      </button>
    </div>
    <!-- 移动端：健康分类内容 -->
    <section class="mobile-content-block" :class="{ 'mobile-collapsed': !showCategoryMobile }">
      <ul class="category-list">
        <li v-for="category in categories" :key="category.id"
            class="category-item"
            :class="{ active: activeCategory === category.id }"
            @click="switchCategory(category.id)">
          <span>{{ category.name }}</span>
        </li>
      </ul>
    </section>
    <!-- 移动端：热门文章内容 -->
    <section class="mobile-content-block hot-articles-block" :class="{ 'mobile-collapsed': !showHotArticlesMobile }">
      <ul class="hot-articles">
        <li v-for="(article, index) in hotArticles" :key="article.id" class="article-item" @click="goToArticleDetail(article.id)">
          <div v-if="index < 3" class="rank-badge rank-top">TOP{{ index + 1 }}</div>
          <div v-else class="rank-badge rank-normal">{{ index + 1 }}</div>
          <div class="article-info">
            <span class="article-title">{{ article.title || '' }}</span>
          </div>
        </li>
      </ul>
    </section>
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
  <aside class="content-sidebar" v-if="!isAuthorPage">
    <!-- 右侧热门文章（仅社区文章列表页展示） -->
    <section v-if="!isAuthorPage && !isArticleDetailPage" class="sidebar-block hot-articles-block">
      <h3 class="sidebar-title"><el-icon><Memo /></el-icon> &nbsp; 热门文章</h3>
      <ul class="hot-articles">
        <li
          v-for="(article, index) in hotArticles"
          :key="article.id"
          class="article-item"
          @click="goToArticleDetail(article.id)"
        >
          <div v-if="index < 3" class="rank-badge rank-top">TOP{{ index + 1 }}</div>
          <div v-else class="rank-badge rank-normal">{{ index + 1 }}</div>
          <div class="article-info">
            <span class="article-title">{{ article.title || '' }}</span>
          </div>
        </li>
      </ul>
    </section>
    <!-- 健康数据统计 -->
<!--    <section class="sidebar-block health-stats">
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
    </section>-->
  </aside>
  </div>
</template>

<script setup>
import { ref, onMounted, watchEffect, nextTick, onUnmounted, onActivated, computed, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';

import hot from '@/assets/hot.png';
import expert from '@/assets/expert.png';
import { getArticles } from '@/api/article';
import { ElMessage } from "element-plus";
import { emitter } from "@/utils/eventBus.js";
import { DataAnalysis, DocumentRemove, ArrowDown, UserFilled } from '@element-plus/icons-vue';
import CommunityMobileFeed from './CommunityMobileFeed.vue';
import axios from '@/utils/axios.js';
import { getFileUrl } from '@/utils/filePath.js';
import { getAllCategories } from '@/api/categories.js';
// import defaultAvatar from '@/assets/default-avatar.jpg';
const defaultAvatar = '/logo.png';

// 移动端折叠状态
const showCategoryMobile = ref(false);
const showHotArticlesMobile = ref(false);



const router = useRouter();
const route = useRoute();

// 判断是否为作者主页
const isAuthorPage = computed(() => {
  return route.name === 'Author' || route.path.startsWith('/community/author/');
});

// 移动端检测（768px 以下）
const isMobile = ref(window.innerWidth <= 768);
const updateMobile = () => {
  isMobile.value = window.innerWidth <= 768;
};

// 是否为社区首页（显示抖音式 Feed）- 即文章列表页
const isCommunityHome = computed(() => {
  return route.name === 'CommunityArticleList' || (route.path === '/community' || route.path === '/community/');
});

const isMobileFeed = computed(() => {
  return isMobile.value && isCommunityHome.value && !isAuthorPage.value && !isArticleDetailPage.value;
});

// 判断是否为文章详情页
const isArticleDetailPage = computed(() => {
  return route.name === 'ArticleDetail' || route.path.startsWith('/community/article/');
});

// 优质博主数据
const topBloggers = ref([]);

// 判断昵称是否被截断（用于tooltip显示）
const isNicknameTruncated = (nickname) => {
  if (!nickname) return false;
  // 假设显示区域最多显示6个字符，超过则显示tooltip
  return nickname.length > 6;
};

// 获取优质博主
const fetchTopBloggers = async () => {
  try {
    const response = await axios.get('/api/user/top-bloggers');
    // axios拦截器已经返回了response.data，所以直接检查response
    // 后端返回格式：{success: true, code: "200", message: "...", data: [...]}
    if (response && (response.code === '200' || response.success === true)) {
      topBloggers.value = (response.data || []).slice(0, 6);
    } else {
      console.warn('获取优质博主响应格式异常:', response);
      topBloggers.value = [];
    }
  } catch (error) {
    // 静默失败，不显示错误提示（因为这不是关键功能）
    // 只在开发环境打印日志
    if (process.env.NODE_ENV === 'development') {
      console.warn('获取优质博主失败（已静默处理）:', error);
    }
    topBloggers.value = [];
  }
};

// 跳转到作者主页
const goToAuthorProfile = (authorId) => {
  // 如果已经在作者主页，直接跳转（会触发watch重新加载数据）
  if (isAuthorPage.value && route.params.id === String(authorId)) {
    // 已经在同一个作者主页，不需要跳转
    return;
  }
  
  // 保存当前滚动位置（使用特定的 key 标识从社区页进入作者页）
  const currentScrollPosition = window.pageYOffset || document.documentElement.scrollTop;
  console.log('跳转到作者主页前保存滚动位置:', currentScrollPosition);
  console.log('当前页面高度:', document.documentElement.scrollHeight);
  console.log('当前窗口高度:', window.innerHeight);
  sessionStorage.setItem('communityScrollPositionFromAuthor', currentScrollPosition.toString());
  console.log('已保存到 sessionStorage，键: communityScrollPositionFromAuthor，值:', currentScrollPosition);
  
  // 记录来源页面，用于返回时导航
  router.push({
    path: `/community/author/${authorId}`,
    query: { from: 'community' }
  });
};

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
  { id: 'all', name: '全部', tagName: null }  // 保留"全部"选项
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
      // 添加"全部"选项到分类列表开头
      const allCategory = { id: 'all', name: '全部', tagName: null }
      
      // 将后端分类转换为前端格式
      const backendCategories = categoriesData.map(cat => ({
        id: cat.id,
        name: cat.name,
        tagName: cat.name
      }))
      
      categories.value = [allCategory, ...backendCategories]
      console.log('分类加载成功:', categories.value)
    }
  } catch (error) {
    console.error('加载分类失败:', error)
    // 使用备用分类
    categories.value = [
      { id: 'all', name: '全部', tagName: null },
      { id: 1, name: '健康知识', tagName: '健康知识' },
      { id: 2, name: '日常生活', tagName: '日常生活' },
      { id: 3, name: '健身锻炼', tagName: '健身锻炼' },
      { id: 4, name: '其他', tagName: '其他' }
    ]
  }
}

// 获取文章数据
const fetchArticles = async (isLoadMore = false) => {
  try {
    if (isLoadMore) {
      isLoadingMore.value = true;
    } else {
      isLoading.value = true;
      pagination.value.page = 1;
      pagination.value.size = 10; // 增加初始加载数量，确保能看到新文章
      // 不清空现有文章，保留乐观更新的文章，在后续逻辑中处理
      // articles.value = [];
    }

    const currentCategory = categories.value.find(cat => cat.id === activeCategory.value);
    console.log('当前分类:', currentCategory);
    console.log('所有分类:', categories.value);
    
    const params = {
      page: pagination.value.page,
      size: pagination.value.size,
      tagName: currentCategory?.tagName,
      sort: 'newest',
      // 添加时间戳避免缓存，确保获取最新数据
      _t: Date.now()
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
      // 加载更多时，检查重复
      const existingIds = new Set(articles.value.map(a => a.id || a.articleId))
      const uniqueNewArticles = newArticles.filter(article => {
        const articleId = article.id || article.articleId
        return !existingIds.has(articleId)
      })
      articles.value.push(...uniqueNewArticles)
    } else {
      // 重新加载时，移除所有乐观更新的文章，避免重复
      const existingOptimisticIds = new Set(
        articles.value
          .filter(a => a._isOptimistic)
          .map(a => a.id || a.articleId)
      )
      
      // 保存乐观更新的文章，稍后处理
      const optimisticArticles = articles.value.filter(a => a._isOptimistic)
      
      // 过滤掉乐观更新的文章，保留真实数据
      articles.value = articles.value.filter(a => !a._isOptimistic)
      
      // 添加新文章，确保不重复，新文章放在最前面
      const existingIds = new Set(articles.value.map(a => a.id || a.articleId))
      const uniqueNewArticles = newArticles.filter(article => {
        const articleId = article.id || article.articleId
        return !existingIds.has(articleId) && !existingOptimisticIds.has(articleId)
      })
      
      // 按创建时间排序，最新的在前面
      uniqueNewArticles.sort((a, b) => {
        const timeA = new Date(a.createdAt || a.createTime || 0).getTime()
        const timeB = new Date(b.createdAt || b.createTime || 0).getTime()
        return timeB - timeA // 降序，最新的在前
      })
      
      // 先添加真实文章
      articles.value = uniqueNewArticles
      
      // 将乐观更新的文章添加到顶部（如果还没有被真实数据替换）
      optimisticArticles.forEach(optArticle => {
        const optId = optArticle.id || optArticle.articleId
        const exists = articles.value.some(a => {
          const articleId = a.id || a.articleId
          return articleId === optId && !a._isOptimistic
        })
        if (!exists) {
          articles.value.unshift(optArticle)
        }
      })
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

  // 保存当前滚动位置（用于计算偏移）
  const currentScrollTop = window.pageYOffset || document.documentElement.scrollTop;
  
  // 获取文章容器的位置
  const articlesContainer = document.querySelector('.articles-container');
  let targetScrollTop = 0;
  
  if (articlesContainer) {
    const containerRect = articlesContainer.getBoundingClientRect();
    const containerTop = containerRect.top + currentScrollTop;
    // 考虑固定头部的高度（通常是80px左右）
    const headerOffset = 80;
    targetScrollTop = containerTop - headerOffset - 20; // 额外20px的间距
  }

  // 重新加载文章
  await fetchArticles(false);

  // 等待DOM更新和数据加载完成
  await nextTick();
  
  // 等待文章列表渲染完成
  await new Promise(resolve => setTimeout(resolve, 300));

  // 精确滚动到目标位置
  if (articlesContainer) {
    // 重新计算位置（因为DOM可能已经更新）
    const newContainerRect = articlesContainer.getBoundingClientRect();
    const newContainerTop = newContainerRect.top + (window.pageYOffset || document.documentElement.scrollTop);
    const headerOffset = 80;
    const finalScrollTop = Math.max(0, newContainerTop - headerOffset - 20);
    
    window.scrollTo({
      top: finalScrollTop,
      behavior: 'smooth'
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
      size: 6,
      sort: 'likeCount' // 按点赞数排序
    };

    console.log('获取热门文章参数:', params);
    const response = await getArticles(params);
    console.log('热门文章响应:', response);

    hotArticles.value = (response.content || []).slice(0, 6).map(article => ({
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

// 监听路由变化，当进入作者主页时加载优质博主
watchEffect(async () => {
  if (isAuthorPage.value) {
    await fetchTopBloggers();
  }
});

// 初始化加载
onMounted(async () => {
  // 加载分类数据
  await loadCategories();
  
  // 只在社区主页加载文章列表，作者主页和文章详情页不加载
  if (!isAuthorPage.value && !isArticleDetailPage.value) {
    await fetchArticles();
    await fetchHotArticles();
  }
  // 如果是作者主页，加载优质博主
  if (isAuthorPage.value) {
    await fetchTopBloggers();
  }

  // 恢复滚动位置（从作者页返回时由 watch 处理，这里只处理其他情况）
  // 注意：从作者页返回时，query 参数可能不存在，所以通过 watch 检测路由变化来处理

  // 记录页面加载时的滚动位置
  const currentScrollPosition = window.pageYOffset || document.documentElement.scrollTop;
  console.log('Community页面加载时滚动位置:', currentScrollPosition);

  // 添加页面滚动监听
  window.addEventListener('scroll', handleScroll, { passive: true });
  // 移动端尺寸监听
  window.addEventListener('resize', updateMobile);
});

// 路由变化时，返回社区主页重新拉取热门文章和列表
watch(
  () => route.fullPath,
  async (newPath, oldPath) => {
    console.log('路由变化:', { from: oldPath, to: newPath, isAuthorPage: isAuthorPage.value, isArticleDetailPage: isArticleDetailPage.value });
    
    // 等待 nextTick 确保 computed 值已更新
    await nextTick();
    
    // 当从作者页或文章详情页返回到社区主页时，重新加载数据
    const wasAuthorPage = oldPath && oldPath.startsWith('/community/author/');
    const wasArticlePage = oldPath && oldPath.startsWith('/community/article/');
    const isNowCommunityHome = (newPath === '/community' || newPath === '/community/') && 
                               !isAuthorPage.value && !isArticleDetailPage.value;
    
    // 如果从子页面返回到社区主页，重新加载数据
    if ((wasAuthorPage || wasArticlePage) && isNowCommunityHome) {
      console.log('从子页面返回社区主页，重新加载数据');
      // 清空现有数据，确保重新加载
      articles.value = [];
      pagination.value.page = 1;
      pagination.value.hasMore = true;
      
      // 先加载数据
      await fetchArticles(false);
      await fetchHotArticles();
      
      // 等待 DOM 更新
      await nextTick();
      
      // 恢复滚动位置（等待数据加载完成）
      await restoreScrollPosition();
      return;
    }
    
    // 其他情况：只在社区主页时加载数据
    if (isNowCommunityHome) {
      // 如果当前没有数据，重新加载
      if (articles.value.length === 0) {
        console.log('社区主页无数据，重新加载');
        await fetchArticles(false);
        await fetchHotArticles();
      }
      
      // 如果不是从作者页返回，也尝试恢复滚动位置（可能是从其他页面返回）
      if (!wasAuthorPage) {
        await restoreScrollPosition();
      }
    }
  },
  { immediate: false }
);

// 恢复滚动位置的函数（从作者页返回时使用）
const restoreScrollPosition = async () => {
  // 优先检查从作者页返回的滚动位置
  let savedScrollPosition = sessionStorage.getItem('communityScrollPositionFromAuthor');
  let storageKey = 'communityScrollPositionFromAuthor';
  
  console.log('尝试恢复滚动位置，检查 sessionStorage:');
  console.log('communityScrollPositionFromAuthor:', sessionStorage.getItem('communityScrollPositionFromAuthor'));
  console.log('communityScrollPosition:', sessionStorage.getItem('communityScrollPosition'));
  
  // 如果没有，检查从文章详情页返回的滚动位置
  if (!savedScrollPosition) {
    savedScrollPosition = sessionStorage.getItem('communityScrollPosition');
    storageKey = 'communityScrollPosition';
  }
  
  if (!savedScrollPosition) {
    console.log('没有保存的滚动位置，所有 sessionStorage 键:', Object.keys(sessionStorage));
    return;
  }
  
  const targetPosition = parseInt(savedScrollPosition);
  console.log('准备恢复滚动位置到:', targetPosition, '来源:', storageKey);
  
  // 等待 DOM 更新完成
  await nextTick();
  
  // 等待页面渲染完成，使用 Promise 确保等待完成
  return new Promise((resolve) => {
    // 增加延迟时间，确保文章列表完全渲染
    setTimeout(() => {
      // 尝试多次恢复，确保滚动位置正确
      let attempts = 0;
      const maxAttempts = 10; // 增加最大尝试次数
      
      const tryScroll = () => {
        attempts++;
        const documentHeight = document.documentElement.scrollHeight;
        const windowHeight = window.innerHeight;
        
        // 如果目标位置超出文档高度，等待内容加载
        if (targetPosition > documentHeight - windowHeight && attempts < maxAttempts) {
          console.log(`文档高度不足 (${documentHeight}px)，等待内容加载 (${attempts}/${maxAttempts})...`);
          setTimeout(tryScroll, 300); // 增加等待时间
          return;
        }
        
        // 执行平滑滚动（添加缓冲效果）
        const currentScroll = window.pageYOffset || document.documentElement.scrollTop;
        const distance = Math.abs(targetPosition - currentScroll);
        const duration = Math.min(800, Math.max(300, distance * 0.5)); // 根据距离计算滚动时间，最多800ms，最少300ms
        const startTime = performance.now();
        
        console.log('开始平滑滚动:', {
          起始位置: currentScroll,
          目标位置: targetPosition,
          距离: distance,
          持续时间: duration + 'ms'
        });
        
        const smoothScroll = (currentTime) => {
          const elapsed = currentTime - startTime;
          const progress = Math.min(elapsed / duration, 1);
          
          // 使用缓动函数（ease-out）使滚动更自然
          const easeOut = 1 - Math.pow(1 - progress, 3);
          const currentPosition = currentScroll + (targetPosition - currentScroll) * easeOut;
          
          window.scrollTo({
            top: currentPosition,
            behavior: 'auto'
          });
          
          if (progress < 1) {
            requestAnimationFrame(smoothScroll);
          } else {
            // 确保最终位置准确
            window.scrollTo({
              top: targetPosition,
              behavior: 'auto'
            });
            
            // 验证滚动是否成功
            setTimeout(() => {
              const finalScroll = window.pageYOffset || document.documentElement.scrollTop;
              console.log('滚动位置恢复完成:', {
                目标: targetPosition,
                实际: finalScroll,
                差异: Math.abs(finalScroll - targetPosition)
              });
              
              // 清理存储的位置
              sessionStorage.removeItem(storageKey);
              if (storageKey === 'communityScrollPositionFromAuthor') {
                // 同时清理旧的滚动位置（如果存在）
                sessionStorage.removeItem('communityScrollPosition');
              }
              resolve();
            }, 50);
          }
        };
        
        requestAnimationFrame(smoothScroll);
      };
      
      tryScroll();
    }, 500); // 增加初始延迟到 500ms，确保数据加载完成
  });
};

// 组件被激活时（keep-alive 场景），检查是否需要重新加载数据
onActivated(async () => {
  console.log('Community组件被激活，当前路由:', route.fullPath);
  
  // 如果是在社区主页且没有数据，重新加载
  if (!isAuthorPage.value && !isArticleDetailPage.value) {
    if (articles.value.length === 0) {
      console.log('组件激活时发现无数据，重新加载');
      await fetchArticles(false);
      await fetchHotArticles();
      await nextTick();
    }
    
    // 恢复滚动位置
    await restoreScrollPosition();
  }
});

// 清理监听器
onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
  window.removeEventListener('resize', updateMobile);
  if (scrollTimer.value) {
    clearTimeout(scrollTimer.value);
  }
});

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
    // 检查文章数据是否存在
    if (!event.article) {
      console.error('文章数据不存在，无法刷新:', event)
      ElMessage.warning('文章发布成功，但数据获取失败，请刷新页面查看')
      // 直接刷新文章列表
      await fetchArticles(false)
      return
    }

    // 显示成功提示
    ElMessage.success({
      message: '文章发布成功，正在同步...',
      duration: 2000,
      customClass: 'success-message',
      offset: 60
    })

    // 确保新文章有完整的 author 信息
    const newArticle = event.article
    if (!newArticle.author || !newArticle.author.nickname) {
      // 如果 author 信息不完整，从当前用户信息中获取
      try {
        const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}')
        if (userInfo.id && userInfo.nickname) {
          newArticle.author = {
            id: userInfo.id,
            nickname: userInfo.nickname,
            avatar: userInfo.avatar || null
          }
        }
      } catch (error) {
        console.error('获取用户信息失败:', error)
      }
    }

    // 乐观更新：立即显示新文章（带加载状态）
    const optimisticArticle = {
      ...newArticle,
      isLiked: false,
      likeCount: 0,
      commentCount: 0,
      collection: 0,
      _isOptimistic: true, // 标记为乐观更新
      _isLoading: true, // 标记为加载状态
      _bufferProgress: 0 // 缓冲进度
    }

    // 检查是否已存在相同ID的文章，避免重复
    const existingIndex = articles.value.findIndex(a => 
      (a.id === optimisticArticle.id || a.articleId === optimisticArticle.id || a.articleId === optimisticArticle.articleId) && 
      !a._isOptimistic
    )
    
    if (existingIndex === -1) {
      // 不存在重复，添加到列表顶部
      articles.value.unshift(optimisticArticle)
    } else {
      // 已存在，更新现有文章
      articles.value[existingIndex] = {
        ...articles.value[existingIndex],
        ...optimisticArticle,
        _isOptimistic: true,
        _isLoading: true,
        _bufferProgress: 0
      }
    }

    // 滚动到顶部，显示新文章
    window.scrollTo({ top: 0, behavior: 'smooth' })

    // 缓冲效果：模拟进度条，2秒后刷新数据（给后端足够时间保存文章）
    const bufferDuration = 2000 // 缓冲时间2秒
    const progressInterval = 50 // 每50ms更新一次进度
    const progressStep = (progressInterval / bufferDuration) * 100

    const progressTimer = setInterval(() => {
      const articleIndex = articles.value.findIndex(a => {
        const articleId = a.id || a.articleId
        const optimisticId = optimisticArticle.id || optimisticArticle.articleId
        return articleId === optimisticId && a._isOptimistic
      })

      if (articleIndex !== -1) {
        articles.value[articleIndex]._bufferProgress = Math.min(
          (articles.value[articleIndex]._bufferProgress || 0) + progressStep,
          100
        )
      }
    }, progressInterval)

    // 缓冲结束后刷新数据
    setTimeout(async () => {
      clearInterval(progressTimer)
      
      try {
        // 更新文章状态为同步中
        const articleIndex = articles.value.findIndex(a => {
          const articleId = a.id || a.articleId
          const optimisticId = optimisticArticle.id || optimisticArticle.articleId
          return articleId === optimisticId && a._isOptimistic
        })
        
        if (articleIndex !== -1) {
          articles.value[articleIndex]._bufferProgress = 100
          articles.value[articleIndex]._isLoading = true
        }

        // 保存乐观更新的文章ID，用于后续查找
        const optimisticArticleId = optimisticArticle.id || optimisticArticle.articleId

        console.log('缓冲结束，开始同步文章，文章ID:', optimisticArticleId)
        console.log('当前文章列表数量（包含乐观更新）:', articles.value.length)
        
        // 等待一小段时间，确保后端已经保存好文章（数据库事务提交）
        await new Promise(resolve => setTimeout(resolve, 800))
        
        console.log('开始同步文章，期望找到文章ID:', optimisticArticleId)
        
        // 只获取第一页的文章，用于查找新发布的文章（不重置整个列表）
        try {
          const currentCategory = categories.value.find(cat => cat.id === activeCategory.value);
          const params = {
            page: 1,
            size: 20, // 获取前20篇文章，确保能找到新文章
            tagName: currentCategory?.tagName,
            sort: 'newest',
            _t: Date.now()
          };

          const response = await getArticles(params);
          
          // 处理不同格式的API响应
          let articlesData = [];
          if (response.content) {
            articlesData = response.content;
          } else if (response.data && response.data.list) {
            articlesData = response.data.list;
          } else if (Array.isArray(response)) {
            articlesData = response;
          } else if (response.data && Array.isArray(response.data)) {
            articlesData = response.data;
          } else if (response.records) {
            articlesData = response.records;
          }
          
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
          
          // 查找新文章在获取的数据中的位置
          const foundNewArticle = newArticles.find(a => {
            const articleId = a.id || a.articleId
            return articleId === optimisticArticleId
          })
          
          // 查找当前列表中乐观更新的文章位置
          const optimisticIndex = articles.value.findIndex(a => {
            const articleId = a.id || a.articleId
            return articleId === optimisticArticleId && a._isOptimistic
          })
          
          if (foundNewArticle && optimisticIndex !== -1) {
            console.log('找到新文章，更新本地列表')
            // 找到新文章，用真实数据替换乐观更新的文章
            articles.value[optimisticIndex] = {
              ...foundNewArticle,
              _isOptimistic: false,
              _isLoading: false,
              _bufferProgress: undefined
            }
            // 确保新文章在顶部
            if (optimisticIndex > 0) {
              const article = articles.value.splice(optimisticIndex, 1)[0]
              articles.value.unshift(article)
            }
          } else if (foundNewArticle && optimisticIndex === -1) {
            // 新文章在服务器上存在，但本地列表中没有乐观更新标记（可能是其他情况）
            // 检查是否已存在（非乐观更新）
            const existingIndex = articles.value.findIndex(a => {
              const articleId = a.id || a.articleId
              return articleId === optimisticArticleId && !a._isOptimistic
            })
            
            if (existingIndex === -1) {
              // 不存在，添加到顶部
              articles.value.unshift({
                ...foundNewArticle,
                _isOptimistic: false,
                _isLoading: false,
                _bufferProgress: undefined
              })
            } else {
              // 已存在，更新数据
              articles.value[existingIndex] = {
                ...foundNewArticle,
                _isOptimistic: false,
                _isLoading: false,
                _bufferProgress: undefined
              }
              // 确保在顶部
              if (existingIndex > 0) {
                const article = articles.value.splice(existingIndex, 1)[0]
                articles.value.unshift(article)
              }
            }
          } else if (optimisticIndex !== -1) {
            console.warn('新文章未在服务器上找到，保留乐观更新文章')
            // 未找到，保留乐观更新文章，但移除加载状态
            articles.value[optimisticIndex] = {
              ...articles.value[optimisticIndex],
              _isLoading: false,
              _bufferProgress: 100,
              _syncError: true
            }
            
            // 延迟重试一次（静默刷新，不显示错误）
            setTimeout(async () => {
              try {
                const retryParams = {
                  page: 1,
                  size: 20,
                  tagName: currentCategory?.tagName,
                  sort: 'newest',
                  _t: Date.now()
                }
                const retryResponse = await getArticles(retryParams)
                
                let retryArticlesData = [];
                if (retryResponse.content) {
                  retryArticlesData = retryResponse.content;
                } else if (retryResponse.data && retryResponse.data.list) {
                  retryArticlesData = retryResponse.data.list;
                } else if (Array.isArray(retryResponse)) {
                  retryArticlesData = retryResponse;
                } else if (retryResponse.data && Array.isArray(retryResponse.data)) {
                  retryArticlesData = retryResponse.data;
                }
                
                const retryFound = retryArticlesData.find(a => {
                  const articleId = a.id || a.articleId
                  return articleId === optimisticArticleId
                })
                
                if (retryFound) {
                  const retryOptimisticIndex = articles.value.findIndex(a => {
                    const articleId = a.id || a.articleId
                    return articleId === optimisticArticleId && a._isOptimistic
                  })
                  
                  if (retryOptimisticIndex !== -1) {
                    const processedArticle = {
                      ...retryFound,
                      id: retryFound.id || retryFound.articleId,
                      articleId: retryFound.id || retryFound.articleId,
                      isLiked: retryFound.isLiked || false,
                      likeCount: retryFound.likeCount || 0,
                      commentCount: retryFound.commentCount || 0,
                      collection: retryFound.collection || 0,
                      viewCount: retryFound.viewCount || 0,
                      _isOptimistic: false,
                      _isLoading: false,
                      _bufferProgress: undefined
                    }
                    
                    // 替换乐观更新文章
                    articles.value[retryOptimisticIndex] = processedArticle
                    
                    // 确保在顶部
                    if (retryOptimisticIndex > 0) {
                      const article = articles.value.splice(retryOptimisticIndex, 1)[0]
                      articles.value.unshift(article)
                    }
                  }
                }
              } catch (err) {
                console.warn('重试同步失败，保留乐观更新文章:', err)
              }
            }, 3000) // 3秒后重试
          }
          
          console.log('文章同步完成，当前文章数量:', articles.value.length)
        } catch (syncError) {
          console.error('同步文章失败:', syncError)
          // 保留乐观更新文章，但标记同步错误
          const optimisticIndex = articles.value.findIndex(a => {
            const articleId = a.id || a.articleId
            return articleId === optimisticArticleId && a._isOptimistic
          })
          
          if (optimisticIndex !== -1) {
            articles.value[optimisticIndex] = {
              ...articles.value[optimisticIndex],
              _isLoading: false,
              _bufferProgress: 100,
              _syncError: true
            }
          }
          
          throw syncError // 重新抛出错误，让外层catch处理
        }

        // 等待DOM更新
        await nextTick()
        await new Promise(resolve => setTimeout(resolve, 300))

        // 刷新成功后，滚动到新文章位置
        nextTick(() => {
          if (optimisticArticleId) {
            // 尝试多种选择器查找新文章
            setTimeout(() => {
              let articleElement = document.querySelector(`.article-item[data-id="${optimisticArticleId}"]`)
              
              // 如果找不到，尝试通过文章标题查找
              if (!articleElement && optimisticArticle.title) {
                const allItems = document.querySelectorAll('.article-item')
                for (const item of allItems) {
                  const titleEl = item.querySelector('.article-title')
                  if (titleEl && titleEl.textContent.trim() === optimisticArticle.title.trim()) {
                    articleElement = item
                    break
                  }
                }
              }
              
              if (articleElement) {
                articleElement.scrollIntoView({ behavior: 'smooth', block: 'start' })
                // 添加高亮效果
                articleElement.style.transition = 'all 0.3s ease'
                articleElement.style.boxShadow = '0 4px 16px rgba(135, 208, 104, 0.4)'
                setTimeout(() => {
                  articleElement.style.boxShadow = ''
                }, 2000)
              } else {
                // 如果找不到，滚动到顶部（新文章应该在顶部）
                window.scrollTo({ top: 0, behavior: 'smooth' })
              }
            }, 300)
          } else {
            // 没有ID，直接滚动到顶部
            window.scrollTo({ top: 0, behavior: 'smooth' })
          }
        })

        ElMessage.success({
          message: '文章已同步',
          duration: 1500,
          offset: 60
        })

      } catch (err) {
        console.error('同步失败:', err)
        // 保持乐观更新状态，但移除加载状态
        articles.value = articles.value.map(article => {
          if (article._isOptimistic) {
            const articleId = article.id || article.articleId
            const optimisticId = optimisticArticle.id || optimisticArticle.articleId
            if (articleId === optimisticId) {
              return {
                ...article,
                _isLoading: false,
                _syncError: true
              }
            }
          }
          return article
        })
        
        ElMessage.warning({
          message: '同步失败，请刷新页面查看',
          duration: 2000,
          offset: 60
        })
      }
    }, bufferDuration)
  }
}

// 监听删除文章事件
const handleDeleteArticle = (articleId) => {
  fetchArticles();
}

// 处理WebSocket文章状态更新
const handleArticleStateUpdate = (updateData) => {
  console.log('[Community] 收到文章状态更新:', updateData);
  const { articleId, count, eventType, isActive } = updateData;

  // 查找并更新文章
  const articleIndex = articles.value.findIndex(article => {
    const currentId = article.id || article.articleId;
    return currentId === articleId;
  });

  if (articleIndex !== -1) {
    const article = articles.value[articleIndex];
    if (eventType === 'LIKE') {
      article.likeCount = count;
      article.isLiked = isActive;
    } else if (eventType === 'COMMENT') {
      article.commentCount = count;
    } else if (eventType === 'COLLECT') {
      article.collection = count;
      article.isCollected = isActive;
    }
    // 触发响应式更新
    articles.value = [...articles.value];
    console.log('[Community] 文章状态已更新:', article);
  } else {
    console.warn('[Community] 未找到要更新的文章:', articleId);
  }
};

onMounted(() => {
  /*监听删除*/
  emitter.on('delete-article', handleDeleteArticle);
  /*监听新增*/
  emitter.on('refresh-articles', handleRefresh);
  /*监听WebSocket文章状态更新*/
  emitter.on('article-state-update', handleArticleStateUpdate);
});

onUnmounted(() => {
  emitter.off('refresh-articles', handleRefresh);
  emitter.off('article-state-update', handleArticleStateUpdate);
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
  padding: 14px 18px;
  margin: 6px 0;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid transparent;
  font-size: 14px;
  position: relative;
  overflow: hidden;
}

.category-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s;
}

.category-item:hover::before {
  left: 100%;
}

.category-item:hover {
  background: rgba(135, 208, 104, 0.15);
  border-color: rgba(135, 208, 104, 0.3);
  transform: translateX(4px);
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.15);
}

.category-item.active {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
  font-weight: 600;
  box-shadow: 0 4px 16px rgba(16, 185, 129, 0.4);
  border-color: rgba(16, 185, 129, 0.5);
}

.category-item span {
  display: block;
  font-size: 14px;
}

/* 优质博主列表样式 */
.blogger-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.blogger-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  margin: 8px 0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid rgba(16, 185, 129, 0.1);
}

.blogger-item:hover {
  background: linear-gradient(135deg, rgba(240, 253, 244, 0.8) 0%, rgba(236, 253, 245, 0.8) 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.15);
  border-color: rgba(16, 185, 129, 0.3);
}

.blogger-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  flex-shrink: 0;
  border: 2px solid rgba(16, 185, 129, 0.2);
}

.blogger-info {
  flex: 1;
  min-width: 0;
}

.blogger-name {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  cursor: pointer;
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
  padding: 16px 20px;
  margin: 12px 0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid rgba(16, 185, 129, 0.1);
  background: #ffffff;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

.article-item:hover {
  background: linear-gradient(135deg, rgba(240, 253, 244, 0.6) 0%, rgba(236, 253, 245, 0.6) 100%);
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(16, 185, 129, 0.2);
  border-color: rgba(16, 185, 129, 0.3);
}

/* 热门文章专用样式 */
.hot-articles .article-item {
  padding: 14px 16px;
  margin: 10px 0;
  border-radius: 10px;
  background: #ffffff;
}

.hot-articles .article-item:hover {
  background: linear-gradient(135deg, rgba(240, 253, 244, 0.8) 0%, rgba(236, 253, 245, 0.8) 100%);
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.2);
  transform: translateX(4px);
  border-color: rgba(16, 185, 129, 0.3);
}

.article-item img {
  width: 20px;
  height: 20px;
  flex-shrink: 0;
}
.rank-badge {
  min-width: 36px;
  padding: 6px 10px;
  border-radius: 10px;
  color: #fff;
  font-weight: 800;
  font-size: 11px;
  text-align: center;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.rank-badge.rank-top {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(5, 150, 105, 0.35);
}
.rank-badge.rank-top:nth-child(1) {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
  box-shadow: 0 4px 16px rgba(5, 150, 105, 0.4);
}
.rank-badge.rank-normal {
  background: linear-gradient(135deg, #34d399 0%, #10b981 100%);
  color: #fff;
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.25);
}

.article-info {
  flex: 1;
  min-width: 0;
}

.article-title {
  display: block;
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1.5;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  transition: color 0.2s ease;
}

.hot-articles .article-title {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
  line-height: 1.6;
  margin-bottom: 0;
  -webkit-line-clamp: 2;
  line-clamp: 2;
}

.hot-articles .article-item:hover .article-title {
  color: #10b981;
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
  padding: 80px 20px;
  color: #6b7280;
  text-align: center;
  background: linear-gradient(135deg, rgba(240, 253, 244, 0.3) 0%, rgba(236, 253, 245, 0.3) 100%);
  border-radius: 16px;
  border: 2px dashed rgba(16, 185, 129, 0.2);
  margin: 20px 0;
}

.empty-state .el-icon {
  color: #10b981;
  margin-bottom: 20px;
  opacity: 0.6;
}

.empty-state p {
  margin: 8px 0;
  font-size: 18px;
  font-weight: 600;
  color: #374151;
}

.empty-tip {
  font-size: 14px !important;
  font-weight: 400 !important;
  color: #6b7280 !important;
  margin-top: 8px;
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

/* 移动端折叠按钮样式 - 默认隐藏，只在移动端显示 */
.mobile-toggle-buttons {
  display: none; /* 默认隐藏，只在移动端显示 */
}

.mobile-toggle-btn {
  display: none; /* 默认隐藏，只在移动端显示 */
}

/* 移动端内容块 - 默认隐藏，只在移动端显示 */
.mobile-content-block {
  display: none !important; /* 默认隐藏，只在移动端显示 */
}

/* 响应式设计 */
@media (max-width: 768px) {
  /* 移动端折叠按钮容器显示 */
  .mobile-toggle-buttons {
    display: flex;
    gap: 0.5rem;
    margin-bottom: 1rem;
    width: 100%;
  }

  /* 移动端折叠按钮显示 */
  .mobile-toggle-btn {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 0.375rem;
    flex: 1;
    padding: 0.5rem 0.75rem;
    background: linear-gradient(135deg, #87d068 0%, #52c41a 100%);
    color: white;
    border: none;
    border-radius: 0.5rem;
    font-size: 0.75rem;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s ease;
    box-shadow: 0 2px 8px rgba(16, 185, 129, 0.25);
  }

  .mobile-toggle-btn:hover {
    transform: translateY(-1px);
    box-shadow: 0 4px 12px rgba(16, 185, 129, 0.35);
  }

  .mobile-toggle-btn .el-icon {
    font-size: 0.875rem;
  }

  .mobile-toggle-btn .toggle-icon {
    transition: transform 0.3s ease;
    font-size: 0.75rem;
    margin-left: auto;
  }

  .mobile-toggle-btn .toggle-icon.rotated {
    transform: rotate(180deg);
  }

  .mobile-toggle-btn span {
    font-size: 0.75rem;
    white-space: nowrap;
  }

  /* 移动端：桌面端侧边栏块隐藏 */
  .sidebar-block.desktop-only {
    display: none !important;
  }

  /* 移动端内容块样式 */
  .mobile-content-block {
    display: block !important; /* 确保在移动端显示 */
    background: white;
    border-radius: 0.5rem;
    padding: 0.75rem;
    margin-bottom: 0.75rem;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
    max-height: 1000px;
    overflow: visible;
    transition: all 0.3s ease;
  }

  .mobile-content-block.mobile-collapsed {
    display: none !important;
    max-height: 0 !important;
    padding: 0 !important;
    margin-bottom: 0 !important;
    overflow: hidden !important;
    opacity: 0;
  }

  @keyframes slideDown {
    from {
      opacity: 0;
      max-height: 0;
      overflow: hidden;
    }
    to {
      opacity: 1;
      max-height: 1000px;
      overflow: visible;
    }
  }

  /* 移动端：缩小健康分类和热门文章内容 */
  .sidebar-block .category-item {
    padding: 0.5rem 0.75rem !important;
    font-size: 0.75rem !important;
    margin-bottom: 0.375rem !important;
  }

  .sidebar-block .category-item span {
    font-size: 0.75rem !important;
  }

  .sidebar-block .sidebar-title {
    font-size: 0.875rem !important;
    margin-bottom: 0.75rem !important;
    padding-bottom: 0.5rem !important;
  }

  .sidebar-block .sidebar-title .el-icon {
    font-size: 0.875rem !important;
  }

.hot-articles .article-item {
  padding: 0.75rem !important;
  margin-bottom: 0.75rem !important;
  gap: 0.75rem !important;
}

.hot-articles .article-item img {
  width: 40px !important;
  height: 40px !important;
  flex-shrink: 0;
}

.hot-articles .article-title {
  font-size: 0.875rem !important;
  margin-bottom: 0 !important;
  line-height: 1.4 !important;
}

.hot-articles .article-stats {
  display: none !important;
}

  .sidebar-block {
    padding: 0.75rem !important;
    margin-bottom: 0.75rem !important;
  }

  /* 隐藏今日热门话题和健康数据（仅移动端） */
  .hot-topics,
  .health-stats {
    display: none !important;
  }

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
  flex: 1.2;
  min-width: 280px;
  max-width: 320px;
  position: sticky;
  top: 80px;
  height: fit-content;
}
.Article-main-content.author-page-layout .content-primary {
  flex: 5;
  min-width: 0;
}
.Article-main-content.author-page-layout .left-sidebar {
  max-width: 260px;
}

/* 侧边栏模块 */
.sidebar-block {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  margin-bottom: 24px;
  transition: all 0.3s ease;
  border: 1px solid rgba(0, 0, 0, 0.04);
}

.sidebar-block:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}
.sidebar-block.blogger-block,
.sidebar-block.health-tips-block,
.sidebar-block.hot-articles-block,
.sidebar-block.category-block {
  background: linear-gradient(135deg, rgba(240, 253, 244, 0.25) 0%, rgba(236, 253, 245, 0.25) 100%);
  transition: background 0.3s ease;
}

.sidebar-block.blogger-block:hover,
.sidebar-block.health-tips-block:hover,
.sidebar-block.hot-articles-block:hover,
.sidebar-block.category-block:hover {
  background: linear-gradient(135deg, rgba(240, 253, 244, 0.55) 0%, rgba(236, 253, 245, 0.55) 100%);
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
  background: transparent;
  border-radius: 4px;
  transition: background 0.3s ease;
  cursor: default;
}

.sidebar-block .health-tips p:hover {
  background: linear-gradient(135deg, rgba(240, 253, 244, 0.8) 0%, rgba(236, 253, 245, 0.8) 100%);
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

/* 响应式设计 - 平板 */
@media (max-width: 1024px) {
  .Article-main-content {
    flex-direction: column;
    gap: 1.5rem;
    padding: 1rem 1.5rem;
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

  .sidebar-block {
    padding: 20px;
  }

  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 1rem;
  }
}

/* 响应式设计 - 移动端（768px以下） */
@media (max-width: 768px) {
  /* 隐藏今日热门话题和健康数据（仅移动端） */
  .hot-topics,
  .health-stats {
    display: none !important;
  }

  .Article-main-content {
    margin-top: 15px;
    padding: 0.75rem;
    gap: 1.25rem;
    flex-direction: column;
  }

  .left-sidebar {
    display: none !important; /* 移动端用 mobile-toggle 替代，避免重复 */
  }

  .content-sidebar {
    display: none !important; /* 移动端热门文章已在上方折叠块中，避免重复显示 */
    position: static;
    min-width: auto;
    width: 100%;
    order: 2;
  }
  
  .content-primary {
    order: 1;
    width: 100%;
    min-width: 0;
    padding-bottom: 20px;
  }
  
  .sidebar-block {
    padding: 18px 14px;
    margin-bottom: 18px;
    border-radius: 10px;
  }
  
  .sidebar-block .sidebar-title {
    font-size: 16px;
    margin-bottom: 14px;
    padding-bottom: 10px;
    display: flex;
    align-items: center;
    gap: 6px;
  }

  .sidebar-block .sidebar-title .el-icon {
    font-size: 18px;
  }
  
  .category-item {
    padding: 12px 14px;
    font-size: 14px;
    margin-bottom: 8px;
    border-radius: 8px;
  }
  
  .article-item {
    padding: 14px;
    flex-direction: column;
    gap: 10px;
    margin-bottom: 14px;
    border-radius: 10px;
  }
  
  .article-item img {
    width: 100%;
    max-width: 100%;
    height: auto;
    max-height: 220px;
    object-fit: cover;
    border-radius: 8px;
  }
  
  .article-info {
    width: 100%;
  }
  
  .article-info .article-title {
    font-size: 16px;
    margin-bottom: 8px;
    line-height: 1.4;
  }
  
  .article-info .article-summary {
    font-size: 14px;
    line-height: 1.6;
  }

  .article-stats {
    font-size: 12px;
    margin-top: 8px;
    gap: 12px;
  }
  
  .stat-item {
    padding: 14px 10px;
    border-radius: 8px;
  }
  
  .stat-number {
    font-size: 22px;
  }
  
  .stat-label {
    font-size: 13px;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 0.875rem;
  }
  
  .topic-item {
    padding: 12px 0;
    font-size: 14px;
    line-height: 1.5;
  }

  .topic-item .rank {
    min-width: 22px;
    font-size: 14px;
  }

  .topic-item .hot-tag {
    font-size: 11px;
    padding: 2px 6px;
  }

  .health-tips p {
    font-size: 13px;
    padding: 10px;
    margin-bottom: 8px;
    line-height: 1.5;
  }

.hot-articles .article-item {
  padding: 14px;
  gap: 12px;
}

.hot-articles .article-item img {
  width: 80px;
  height: 60px;
  flex-shrink: 0;
}

.hot-articles .article-info {
  flex: 1;
}

.hot-articles .article-title {
  font-size: 14px;
  margin-bottom: 0;
  line-height: 1.5;
}

.hot-articles .article-stats {
  display: none;
}
  
  .carousel-container {
    margin: 0.75rem auto 1.5rem;
    border-radius: 10px;
  }

  .carousel-container .el-carousel__item h3 {
    font-size: 15px;
  }
  
  .carousel-title {
    font-size: 15px;
    width: 85%;
    padding: 8px 14px;
    bottom: 10px;
  }

  .app-header {
    padding: 0 0.75rem;
  }

  .app-header .main-nav {
    display: none;
  }

  .loading,
  .loading-more,
  .no-more,
  .empty-state {
    padding: 1.5rem;
  }

  .empty-state .el-icon {
    font-size: 48px;
  }

  .empty-state p {
    font-size: 14px;
  }

  .empty-tip {
    font-size: 12px;
  }
}

/* 响应式设计 - 小屏移动端（480px以下） */
@media (max-width: 480px) {
  .Article-main-content {
    padding: 0.5rem;
    gap: 1rem;
    margin-top: 10px;
  }
  
  .sidebar-block {
    padding: 14px 12px;
    margin-bottom: 14px;
    border-radius: 8px;
  }
  
  .sidebar-block .sidebar-title {
    font-size: 15px;
    margin-bottom: 12px;
    padding-bottom: 8px;
  }

  .sidebar-block .sidebar-title .el-icon {
    font-size: 16px;
  }

  .sidebar-block .sidebar-title img {
    width: 18px;
    height: 18px;
  }
  
  .category-item {
    padding: 11px 12px;
    font-size: 13px;
    margin-bottom: 6px;
    border-radius: 6px;
  }
  
  .article-item {
    padding: 12px;
    gap: 8px;
    margin-bottom: 12px;
    border-radius: 8px;
  }

  .article-item img {
    width: 100%;
    height: auto;
    max-height: 180px;
    object-fit: cover;
    border-radius: 6px;
  }
  
  .article-info .article-title {
    font-size: 15px;
    margin-bottom: 6px;
    line-height: 1.4;
  }

  .article-info .article-summary {
    font-size: 13px;
    line-height: 1.5;
  }

  .article-stats {
    font-size: 12px;
    margin-top: 6px;
    gap: 10px;
  }
  
  .stat-item {
    padding: 12px 8px;
    border-radius: 6px;
  }
  
  .stat-number {
    font-size: 20px;
  }
  
  .stat-label {
    font-size: 12px;
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 0.75rem;
  }
  
  .topic-item {
    padding: 10px 0;
    font-size: 13px;
    line-height: 1.4;
  }

  .topic-item .rank {
    min-width: 20px;
    font-size: 13px;
  }

  .topic-item .hot-tag {
    font-size: 10px;
    padding: 1px 5px;
  }

  .health-tips p {
    font-size: 12px;
    padding: 8px;
    margin-bottom: 6px;
    line-height: 1.4;
  }

  .hot-articles .article-item {
    padding: 10px;
    gap: 8px;
  }

  .hot-articles .article-item img {
    width: 70px;
    height: 50px;
  }

  .hot-articles .article-title {
    font-size: 12px;
    margin-bottom: 4px;
  }

  .hot-articles .article-stats {
    font-size: 10px;
  }
  
  .carousel-container {
    margin: 0.5rem auto 1.25rem;
    border-radius: 8px;
  }

  .carousel-title {
    font-size: 14px;
    padding: 6px 12px;
    width: 90%;
    bottom: 8px;
  }

  .loading,
  .loading-more,
  .no-more,
  .empty-state {
    padding: 1.25rem;
  }

  .empty-state .el-icon {
    font-size: 40px;
  }

  .empty-state p {
    font-size: 13px;
  }

  .empty-tip {
    font-size: 11px;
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
    gap: 0.75rem;
    width: 100%;
  }

  .search-box .custom-input {
    width: 100%;
  }

  .search-box .custom-input .el-input__wrapper {
    border-radius: 24px;
    padding: 0 16px;
    height: 44px;
  }

  .search-box .custom-input input {
    font-size: 14px;
  }

  .search-box .search-btn {
    width: 100%;
    padding: 12px;
    border-radius: 24px;
    height: 44px;
    font-size: 14px;
  }
}

@media (max-width: 480px) {
  .search-box {
    gap: 0.625rem;
  }

  .search-box .custom-input .el-input__wrapper {
    padding: 0 14px;
    height: 40px;
  }

  .search-box .custom-input input {
    font-size: 13px;
  }

  .search-box .search-btn {
    padding: 10px;
    border-radius: 20px;
    height: 40px;
    font-size: 13px;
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

/* ========== 移动端 iOS 风格重构（2026 规范） ========== */
@media (max-width: 768px) {
  .Article-main-content {
    padding: max(12px, var(--mobile-safe-top)) max(16px, var(--mobile-safe-right)) max(24px, var(--mobile-safe-bottom)) max(16px, var(--mobile-safe-left)) !important;
    gap: 20px !important;
    margin-top: 0 !important;
  }

  .content-primary {
    padding-bottom: max(20px, var(--mobile-safe-bottom)) !important;
  }

  /* 折叠按钮：毛玻璃 + 圆角，无分割线 */
  .mobile-toggle-buttons {
    display: flex !important;
    gap: 12px !important;
    margin-bottom: 16px !important;
    padding: 0 !important;
    border: none !important;
    background: transparent !important;
  }

  .mobile-toggle-btn {
    display: flex !important;
    align-items: center !important;
    justify-content: center !important;
    gap: 8px !important;
    flex: 1 !important;
    min-height: 48px !important;
    padding: 12px 16px !important;
    background: var(--mobile-glass-bg) !important;
    backdrop-filter: blur(12px) !important;
    -webkit-backdrop-filter: blur(12px) !important;
    color: #1e293b !important;
    border: none !important;
    border-radius: 24px !important;
    font-size: 15px !important;
    font-weight: 600 !important;
    cursor: pointer !important;
    box-shadow: var(--mobile-shadow-sm), var(--mobile-inner-glow) !important;
    transition: transform 0.4s var(--mobile-spring), box-shadow 0.3s ease !important;
  }

  .mobile-toggle-btn:active {
    transform: scale(0.96) !important;
  }

  .mobile-toggle-btn:hover {
    box-shadow: var(--mobile-shadow-md), var(--mobile-inner-glow) !important;
  }

  .mobile-content-block {
    display: block !important;
    background: var(--mobile-glass-bg) !important;
    backdrop-filter: blur(12px) !important;
    -webkit-backdrop-filter: blur(12px) !important;
    border-radius: 24px !important;
    padding: 16px !important;
    margin-bottom: 16px !important;
    border: none !important;
    box-shadow: var(--mobile-shadow-sm), var(--mobile-inner-glow) !important;
    transition: all 0.4s var(--mobile-spring) !important;
  }

  .mobile-content-block.mobile-collapsed {
    display: none !important;
    max-height: 0 !important;
    padding: 0 !important;
    margin-bottom: 0 !important;
    overflow: hidden !important;
    opacity: 0 !important;
  }

  .mobile-content-block .category-item,
  .mobile-content-block .category-list .category-item {
    padding: 14px 18px !important;
    margin-bottom: 8px !important;
    border-radius: 16px !important;
    border: none !important;
    font-size: 15px !important;
    transition: transform 0.4s var(--mobile-spring), box-shadow 0.3s ease !important;
  }

  .mobile-content-block .category-item:last-child,
  .mobile-content-block .category-list .category-item:last-child {
    margin-bottom: 0 !important;
  }

  .mobile-content-block .category-item.active {
    box-shadow: var(--mobile-shadow-sm), var(--mobile-inner-glow) !important;
  }

  .hot-articles-block .article-item,
  .mobile-content-block.hot-articles-block .article-item {
    padding: 14px 16px !important;
    margin-bottom: 10px !important;
    border-radius: 20px !important;
    border: none !important;
    box-shadow: var(--mobile-shadow-sm), var(--mobile-inner-glow) !important;
    transition: transform 0.4s var(--mobile-spring), box-shadow 0.3s ease !important;
  }

  .hot-articles-block .article-item:last-child,
  .mobile-content-block.hot-articles-block .article-item:last-child {
    margin-bottom: 0 !important;
  }

  .hot-articles-block .article-item:active,
  .mobile-content-block.hot-articles-block .article-item:active {
    transform: scale(0.98) !important;
  }

  /* 空状态 / 加载 / 没有更多：层级区分，无硬分割线 */
  .empty-state {
    border-radius: 24px !important;
    border: none !important;
    box-shadow: var(--mobile-shadow-sm), var(--mobile-inner-glow) !important;
    margin: 24px 0 !important;
    padding: 48px 24px !important;
  }

  .no-more {
    border-top: none !important;
    margin-top: 24px !important;
    padding: 16px !important;
    color: #64748b !important;
    font-size: 14px !important;
  }

  .loading, .loading-more {
    padding: 32px 20px !important;
  }
}

</style>