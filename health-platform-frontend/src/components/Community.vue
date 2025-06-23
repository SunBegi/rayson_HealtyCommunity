<template>


  <div class="Article-main-content"> <!-- 必须包含 .Article-main-content -->
  <!-- 左侧侧边栏 -->
  <aside class="left-sidebar">
    <section class="sidebar-block">
      <h3 class="sidebar-title"><el-icon><Expand /></el-icon> &nbsp;健康分类</h3>
      <ul class="category-list">
        <li v-for="category in categories" :key="category.id" class="category-item">
          <router-link :to="category.link">{{ category.name }}</router-link>
        </li>
      </ul>
    </section>
    <section class="sidebar-block">
      <h3 class="sidebar-title"><el-icon><Memo /></el-icon> &nbsp; 热门文章</h3>
      <ul class="hot-articles">
        <li v-for="article in hotArticles" :key="article.id" class="article-item">
          <img :src="hot">
          <router-link :to="article.link">{{ article.title }}</router-link><hr>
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
    <!-- 加载状态 -->
    <div v-if="isLoading" class="loading">
      <el-skeleton :rows="5" animated />
      加载中...
    </div>

    <!-- 文章列表 -->
    <div class="content-primary">
      <router-view :articles="articles"></router-view>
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
    <!-- 专家推荐 -->
    <section class="sidebar-block expert-recommend">
      <h3 class="sidebar-title">
        <img :src="expert"> 健康专家
      </h3>
      <ExpertCard
          v-for="expert in experts"
          :key="expert.id"
          :expert="expert"
          class="mb-16"
      />
    </section>
  </aside>
  </div>
</template>

<script setup>
import { ref, onMounted, watchEffect } from 'vue';
import ExpertCard from '@/components/ExpertCard.vue';
import hot from '@/assets/hot.png';
import hot_total from '@/assets/hot_total.png';
import expert from '@/assets/expert.png';
import { getArticles } from '@/api/article';
import {ElMessage} from "element-plus";
import {emitter} from "@/utils/eventBus.js";
import Header from "@/components/Header.vue";
import index_lun1 from '@/assets/index_lun1.jpg';
import index_lun2 from '@/assets/index_lun2.jpg';
import index_lun3 from '@/assets/index_lun3.jpg';
// 文章数据
const articles = ref([]);
// 分类数据
const categories = ref([
  { id: 1, name: '最新动态', link: '/latest' },
  { id: 2, name: '疾病预防', link: '/disease' },
  { id: 3, name: '营养健康', link: '/nutrition' },
  { id: 4, name: '运动健身', link: '/exercise' }
]);
// 当前选中分类
const activeCategory = ref('all');
// 分页参数
const pagination = ref({
  page: 1,
  size: 10,
  total: 0
});
// 加载状态
const isLoading = ref(false);

// 获取文章数据
const fetchArticles = async () => {
  try {
    isLoading.value = true;
    const params = {
      page: pagination.value.page,
      size: pagination.value.size,
      tag: activeCategory.value !== 'all' ? activeCategory.value : undefined,
      sort: 'newest'
    };

    const response = await getArticles(params);
    // 确保每个文章对象都有必要的属性，并统一ID字段
    articles.value = response.content.map(article => {
      const articleId = article.id || article.articleId;
      console.log('[Community] 处理文章:', {
        id: article.id,
        articleId: article.articleId,
        unifiedId: articleId
      });
      return {
        ...article,
        id: articleId, // 统一使用id字段
        articleId: articleId, // 同时设置articleId字段
        isLiked: article.isLiked || false,
        likeCount: article.likeCount || 0,
        commentCount: article.commentCount || 0,
        collection: article.collection || 0
      };
    });
    pagination.value.total = response.totalElements;
  } catch (error) {
    console.error('加载失败:', error);
  } finally {
    isLoading.value = false;
  }
};
// 模拟数据
const bannerImages = ref([
  {
    id: 1,
    url: index_lun1,
    title: '健康生活从科普开始',
    description: '探索最新健康知识，科学管理健康生活'
  },
  {
    id: 2,
    url: index_lun2,
    title: '专家在线答疑',
    description: '专业医生在线解答您的健康疑问'
  },
  {
    id: 3,
    url: index_lun3,
    title: '健康中国行动',
    description: '参与健康挑战，共同建设健康中国'
  }
]);
// 监听参数变化自动加载
watchEffect(() => {
  fetchArticles();
});

// 初始化加载
onMounted(fetchArticles);

// 模拟数据
const hotTopics = ref([
  { id: 1, title: '新冠疫苗加强针接种注意事项' },
  { id: 2, title: '如何预防季节性流感' },
  { id: 3, title: '心血管疾病早期症状识别' },
  { id: 4, title: '夏季防暑降温小技巧' },
  { id: 5, title: '儿童营养膳食搭配指南' }
]);

const hotArticles = ref([
  { id: 1, title: '营养健康', link: '/article/1' },
  { id: 2, title: '心血管疾病预防指南', link: '/article/2' },
]);

const healthTips = ref([
  '保持充足的睡眠对健康至关重要。',
  '每天至少喝8杯水，保持身体水分平衡。',
  '定期进行体育锻炼，增强体质。',
  '保持均衡饮食，多吃蔬菜水果。',
  '减少压力，保持良好的心态。'
]);

const experts = ref([
  {
    id: 1,
    name: '王健康教授',
    title: '心血管疾病专家',
    answers: 428,
    followers: 2563,
    avatar: 'https://via.placeholder.com/150'
  },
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

@media (max-width: 768px) {

  .carousel-container .el-carousel__item h3 {
    font-size: 14px;
  }


  .Article-main-content {
    margin-top: 40px;
    padding-top: 1rem;
  }

  .left-sidebar,
  .content-sidebar {
    position: static;
    min-width: auto;
    width: 100%;
  }

  .app-header {
    padding: 0 1rem;
  }

  .app-header .main-nav {
    display: none;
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