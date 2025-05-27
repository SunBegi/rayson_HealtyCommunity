<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <header class="app-header">
      <div class="header-content">
        <!-- Logo和标题组合 -->
        <div class="brand-group">
          <router-link to="/" class="logo-link">
            <img :src="logoImg" alt="健康科普社区" class="logo">
          </router-link>
          <h1 class="site-title">健康科普社区</h1>
        </div>
        <!-- 导航菜单 -->
        <nav class="main-nav">
          <router-link to="/" class="nav-item active" >首页</router-link>
          <router-link to="/science" class="nav-item">健康科普</router-link>
          <router-link to="/community" class="nav-item">社区动态</router-link>
          <router-link to="/ask" class="nav-item">在线问答</router-link>
          <router-link to="/nutrition" class="nav-item">营养健康</router-link>
          <router-link to="/disease" class="nav-item">疾病预防</router-link>
<!--          <router-link to="/exercise" class="nav-item">运动健身</router-link>-->

        </nav>
        <!-- 右侧功能区 -->
        <div class="header-right">
          <!-- 搜索组合 -->
          <div class="search-group">
            <el-input
                v-model="data.searchKeyword"
                placeholder="搜索健康知识..."
                class="custom-input"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
            <el-button
                type="primary"
                class="search-btn"
                @click="handleSearch"
            >
              搜索
            </el-button>

          </div>
          <!-- 登录注册按钮组 -->

            <!-- 未登录状态 -->
            <div  class="auth-group" v-if="!isLoggedIn">
              <el-button class="login-btn" @click="toLogin">登录</el-button>
              <el-button type="primary" class="register-btn" @click="toRegister">注册</el-button>
            </div>
            <!-- 已登录状态 -->
          <div v-else style="display: flex; align-items: center; gap: 12px;">
            <el-button class="profile-btn" @click="viewAuthor()">
              <img :src="user" style="width: 20px; height: 24px;">&nbsp;个人中心
            </el-button>
            <notification-component style="margin-top: 4px;">
              <template #default>
                <div class="notification-badge" style="padding: 8px 10px; border-radius: 20px; height: 34px; align-items: center;">
                  <el-icon><Message style="font-size: 16px; color: #666;"/></el-icon>
                  <span class="badge-count" style="min-width: 15px; height: 18px; font-size: 10px; line-height: 18px;">
                  {{ notificationCount }}
                </span>
                </div>
              </template>
            </notification-component>
          </div>
          </div>
      </div>
    </header>
    <!-- 轮播图区域 -->
    <div class="carousel-container">
      <el-carousel :interval="4000" height="450px">
        <el-carousel-item v-for="(item, index) in bannerImages" :key="index">
          <img :src="item.url" :alt="item.title" class="carousel-image">
          <h3 class="carousel-title">{{ item.title }}</h3>
        </el-carousel-item>
      </el-carousel>
    </div>
    <!-- 主体内容区 -->
    <main class="main-content">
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
<!--         分类导航-->
<!--        <nav class="category-nav">
          <button
              v-for="category in categories"
              :key="category.id"
              class="category-tab"
              :class="{ active: activeCategory === category.id }"
              @click="handleCategoryChange(category.id)"
          >
            {{ category.name }}
          </button>
        </nav>-->
        <!-- 加载状态 -->
        <div v-if="isLoading" class="loading">
<!--          <el-icon class="is-loading"><Loading /></el-icon>-->
          <el-skeleton :rows="5" animated />
          加载中...
        </div>

        <!-- 文章列表 -->

        <div class="content-primary">
            <router-view :articles="articles"></router-view>
        </div>

        <!-- 分页组件 -->
<!--        <el-pagination
            v-model:current-page="pagination.page"
            :page-size="pagination.size"
            :total="pagination.total"
            layout="prev, pager, next"
            @current-change="handlePageChange"
        />-->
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
    </main>

    <!-- 页脚 -->
<!--    <footer class="app-footer">
      <div class="footer-content">
        <div class="footer-section about">
          <h4>关于我们</h4>
          <p>致力于传播权威健康知识，构建专业医患交流平台</p>
        </div>
        <div class="footer-section links">
          <h4>快速链接</h4>
          <router-link to="/about">关于我们</router-link>
          <router-link to="/contact">联系我们</router-link>
          <router-link to="/privacy">隐私政策</router-link>
        </div>
      </div>
      <div class="copyright">
        © 2025 健康科普社区 保留所有权利
      </div>
    </footer>-->
  </div>
</template>

<script setup>
import { ref , onMounted, watchEffect,onUnmounted} from 'vue'
import user from '@/assets/userPanel.png';
import ExpertCard from '@/components/ExpertCard.vue'
import logoImg from '@/assets/picture/logo/logo.png'
import banner1 from '@/assets/index_lun2.jpg'
import banner2 from '@/assets/index_lun1.jpg'
import banner3 from '@/assets/index_lun3.jpg'
import hot from '@/assets/hot.png'
import hot_total from '@/assets/hot_total.png'
import expert from '@/assets/expert.png'
import {Delete, Edit, Search} from "@element-plus/icons-vue";
import { useRouter } from 'vue-router'  // 正确导入方式
import { getArticles } from '@/api/article'
import { emitter } from '@/utils/eventBus';
import {ElMessage} from "element-plus";
import NotificationComponent from './websocket.vue'; // 引入通知组件
// 文章数据
const articles = ref([])
// 分类数据
const categories = ref([
  { id: 1, name: '最新动态', link: '/latest' },
  { id: 2, name: '疾病预防', link: '/disease' },
  { id: 3, name: '营养健康', link: '/nutrition' },
  { id: 4, name: '运动健身', link: '/exercise' }
])
// 当前选中分类
const activeCategory = ref('all')
// 分页参数
const pagination = ref({
  page: 1,
  size: 10,
  total: 0
})
// 加载状态
const isLoading = ref(false)
// 获取文章数据
const fetchArticles = async () => {
  try {
    isLoading.value = true
    const params = {
      page: pagination.value.page,
      size: pagination.value.size,
      tag: activeCategory.value !== 'all' ? activeCategory.value : undefined,
      sort: 'newest'
    }

    const response = await getArticles(params)
    articles.value = response.content
    pagination.value.total = response.totalElements
  } catch (error) {
    console.error('加载失败:', error)
  } finally {
    isLoading.value = false
  }
}

// 监听参数变化自动加载
watchEffect(() => {
  fetchArticles()
})

// 初始化加载
onMounted(fetchArticles)

// 分页改变处理
const handlePageChange = (newPage) => {
  pagination.value.page = newPage
}

// 分类切换处理
const handleCategoryChange = (categoryId) => {
  activeCategory.value = categoryId
  pagination.value.page = 1 // 切换分类时回到第一页
}


const data = reactive({
  searchKeyword:'',
})
// 获取路由实例
const router = useRouter()
// 判断用户是否登录
const isLoggedIn = ref(false);
// 检查登录状态
const checkLoginStatus = () => {
  const token = sessionStorage.getItem('token');
  isLoggedIn.value = token ? true : false;
};

// 初始化检查登录状态
onMounted(checkLoginStatus);
// 登录跳转方法
const toLogin = () => {router.push('/login')}
// 登录跳转方法
const toRegister = () => {router.push('/register')}

// 模拟数据
const bannerImages = ref([
  { id: 1, url: banner1, title: '健康生活从科普开始' },
  { id: 2, url: banner2, title: '专家在线答疑' },
  { id: 3, url: banner3, title: '健康中国' },
])

const hotTopics = ref([
  { id: 1, title: '新冠疫苗加强针接种注意事项' },
  { id: 2, title: '如何预防季节性流感' },
  { id: 3, title: '心血管疾病早期症状识别' },
  { id: 4, title: '夏季防暑降温小技巧' },
  { id: 5, title: '儿童营养膳食搭配指南' }
])



const hotArticles = ref([
  { id: 1, title: '营养健康', link: '/article/1' },
  { id: 2, title: '心血管疾病预防指南', link: '/article/2' },
])

const healthTips = ref([
  '保持充足的睡眠对健康至关重要。',
  '每天至少喝8杯水，保持身体水分平衡。',
  '定期进行体育锻炼，增强体质。',
  '保持均衡饮食，多吃蔬菜水果。',
  '减少压力，保持良好的心态。'
])

const experts = ref([
  {
    id: 1,
    name: '王健康教授',
    title: '心血管疾病专家',
    answers: 428,
    followers: 2563,
    avatar: 'https://via.placeholder.com/150'
  },
])
// 跳转到user主页
const viewAuthor = () => {
 const authorId = sessionStorage.getItem('userId');
 console.log('用户id：'+authorId)
  // 使用命名路由跳转
  router.push({
    name: 'User',
    params: { id: authorId }
  })
}

// 添加文章后显示
// 在主页组件中添加以下代码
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

<style lang="scss" scoped>
@import "@/assets/scss/home.scss";

/* 响应式设计 */
@media (max-width: 992px) {
  .fixed-sidebar {
    position: static;
    width: auto;
    height: auto;
  }
}


.profile-btn:hover {
  box-shadow: 0 4px 12px rgba(20, 128, 239, 0.8);
}
.profile-btn {
  border-radius: 20px;
  padding: 8px 16px;
  border: none !important; /* 去掉边框 */
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 8px;
  background: transparent; /* 透明背景，避免视觉冲突 */
}

.profile-btn img {
  width: 24px; /* 统一图片尺寸 */
  height: 24px;
}

</style>