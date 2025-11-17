<template>
  <div class="app-container">
    <!-- 管理端布局：通过 meta.layout === 'admin' 区分 -->
    <template v-if="isAdminLayout">
      <router-view v-slot="{ Component }">
        <component :is="Component" />
      </router-view>
    </template>

    <!-- 用户端布局：meta.layout === 'user' -->
    <template v-else>
      <!-- 统一渲染Header组件（排除登录/注册等页面） -->
      <Header v-if="!isAuthPage" />
      <!-- 轮播图区域 - 仅在社区动态页面显示 -->
<!--      <div v-if="isCommunityPage" class="carousel-container">
        <el-carousel :interval="4000" height="650px">
          <el-carousel-item v-for="(item, index) in bannerImages" :key="index">
            <img :src="item.url" :alt="item.title" class="carousel-image">
            <h3 class="carousel-title">{{ item.title }}</h3>
          </el-carousel-item>
        </el-carousel>
      </div>-->
      <!-- 视频背景 - 已注释 -->
      <!-- <div v-if="isCommunityPage" class="video-container">
        <video 
          :src="communityVideo" 
          autoplay 
          loop 
          muted 
          playsinline
          class="background-video"
        ></video>
        <div class="video-overlay"></div>
      </div> -->

      <!-- 主内容区 -->
      <main class="main-content" :class="{ 'dm-page': isDirectMessagePage }">
        <router-view v-slot="{ Component }">
          <component :is="Component" />
        </router-view>
      </main>
    </template>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import Header from "@/components/Header.vue";
import index_lun1 from '@/assets/picture/home/index_lun1.png';
import index_lun2 from '@/assets/picture/home/index_lun2.png';
import index_lun3 from '@/assets/picture/home/index_lun3.png';
// import communityVideo from '@/assets/video/community_background.mp4';

const router = useRouter();

// 计算属性：判断是否为管理端布局
const isAdminLayout = computed(() => {
  const currentPath = router.currentRoute.value.path;
  const currentLayout = router.currentRoute.value.meta.layout;

  // 优先通过路径判断，避免刷新时meta信息丢失的问题
  if (currentPath.startsWith('/admin')) {
    return true;
  }

  // 其次通过meta.layout判断
  return currentLayout === 'admin';
});

// 计算属性：判断是否为用户端认证页面（登录/注册等）
const isAuthPage = computed(() => {
  const authPaths = ['/login', '/register', '/faceRegister','/admin/login'];
  return authPaths.includes(router.currentRoute.value.path);
});

// 计算属性：判断是否为社区页面
const isCommunityPage = computed(() => {
  return router.currentRoute.value.path === '/community';
});

// 计算属性：判断是否为私信页面
const isDirectMessagePage = computed(() => {
  const currentPath = router.currentRoute.value.path;
  return currentPath.startsWith('/dm/');
});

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
</script>

<style lang="scss" scoped>
.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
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
  margin-top: -80px;
  position: relative;
  z-index: 1;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  padding-top: 10px;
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

@media (max-width: 768px) {
  .carousel-title {
    font-size: 16px;
    width: 90%;
    bottom: 10px;
  }
}

/* 视频容器样式 - 已注释 */
/* .video-container {
  width: 100%;
  max-width: 1500px;
  height: 750px;
  margin: 1rem auto 2rem;
  margin-top: -80px;
  position: relative;
  z-index: 1;
  border-radius: 8px;
  overflow: hidden;
  background: #000;
}

.background-video {
  width: 100%;
  height: calc(100% + 140px);
  object-fit: cover;
  object-position: center;
  display: block;
  position: relative;
  top: -160px;
  filter: brightness(1.3);
}

.video-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
}

@media (max-width: 768px) {
  .video-container {
    height: 300px;
    margin: 0.5rem auto 1rem;
  }
} */

.main-content {
  flex-grow: 1;
  padding-top: 1px; /* 留出导航栏的空间 */
  width: 100%;
}

/* 私信页面特殊样式 */
.main-content.dm-page {
  max-width: none !important;
  width: 100% !important;
  padding: 0 !important;
  margin: 0 !important;
  height: calc(100vh - 80px) !important; /* 减去顶部导航栏高度 */
  min-height: calc(100vh - 80px) !important;
  max-height: calc(100vh - 80px) !important;
  overflow: hidden;
}

</style>