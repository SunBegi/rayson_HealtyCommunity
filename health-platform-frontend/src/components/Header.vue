<template>
  <header
      class="app-header"
      :class="{
      'scrolled-header': scrolled,
    }"
  >
    <div class="header-content">
      <!-- Logo和标题组合 -->
      <div class="brand-group">
        <router-link to="/" class="logo-link">
          <img :src="logoImg" alt="健康科普社区" class="logo">
        </router-link>
        <h1 class="site-title" >健康科普社区</h1>
      </div>

      <!-- 导航菜单区域 - 用包装元素包裹 -->
      <div class="nav-wrapper">
        <nav class="main-nav" v-if="!isMobile">
          <router-link
              to="/"
              class="nav-item"
              :class="{
              'nav-active': isActive('/'),

            }"
          >
            首页
          </router-link>

          <router-link
              to="/healthKnowledge"
              class="nav-item"
              :class="{
              'nav-active': isActive('/healthKnowledge'),

            }"
          >
            健康科普
          </router-link>
          <router-link
              to="/community"
              class="nav-item"
              :class="{
              'nav-active': isActive('/community'),

            }"
          >
            社区动态
          </router-link>
          <router-link
              to="/healthChat"
              class="nav-item"
              :class="{
              'nav-active': isActive('/healthChat'),

            }"
          >
            在线问答
          </router-link>

          <router-link
              to="/mealPlanner"
              class="nav-item"
              :class="{
              'nav-active': isActive('/mealPlanner'),

            }"
          >
            膳食计划
          </router-link>
        </nav>

        <nav class="mobile-nav" v-else>
          <el-dropdown trigger="click">
            <div class="mobile-menu-btn">
              <el-icon><Menu /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item :command="'/nutrition'">营养健康</el-dropdown-item>
                <el-dropdown-item :command="'/disease'">疾病预防</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </nav>
      </div>

      <!-- 右侧功能区 -->
      <div class="header-right">
        <!-- 搜索组合 -->
        <div class="search-group">
          <el-input
              v-model="searchKeyword"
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
        <div v-if="!isLoggedIn" class="auth-group">
          <el-button
              class="login-btn"
              @click="toLogin"

          >
            登录
          </el-button>
          <el-button
              type="primary"
              class="register-btn"
              @click="toRegister"

          >
            注册
          </el-button>
        </div>

        <!-- 已登录状态 -->
        <div v-else class="user-panel">
          <el-button
              class="profile-btn"
              @click="viewAuthor"

          >
            <img :src="userInfo?.avatar || user" alt="用户头像">
            <span class="ml-2 d-none d-md-inline">个人中心</span>
          </el-button>
          <notification-component>
            <template #default>
              <div class="notification-badge">
                <el-icon><Message /></el-icon>
                <span class="badge-count">{{ notificationCount }}</span>
              </div>
            </template>
          </notification-component>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Search, Message, Menu } from '@element-plus/icons-vue';
import user from '@/assets/userPanel.png';
import logoImg from '@/assets/picture/logo/logo.png';
import NotificationComponent from '../views/notification.vue';
import { useUserStore } from '@/stores/userStore';

// pinia
const userStore = useUserStore();
const userInfo = computed(() => userStore.userInfo);
// 获取路由实例
const router = useRouter();
const route = useRoute();

// 数据状态
const searchKeyword = ref('');
const scrolled = ref(false);
const isLoggedIn = ref(false);
const notificationCount = ref(0);
const isMobile = ref(false);


// 判断当前路由是否匹配
const isActive = (path) => {
  return route.path === path;
};

// 监听窗口大小变化
const handleResize = () => {
  isMobile.value = window.innerWidth < 768;
};

// 监听滚动事件
const handleScroll = () => {
  if (window.scrollY > 30) {
    scrolled.value = true;
  } else {
    scrolled.value = false;
  }
};

// 检查登录状态
const checkLoginStatus = () => {
  const token = sessionStorage.getItem('token');
  isLoggedIn.value = token ? true : false;
};

// 导航方法
const toLogin = () => router.push('/login');
const toRegister = () => router.push('/register');

// 处理移动端菜单点击
const handleMobileMenuClick = (command) => {
  router.push(command);
};

// 跳转到用户主页
const viewAuthor = () => {
  // 直接从Pinia获取userId
  const authorId = userInfo.value?.id || sessionStorage.getItem('userId');
  if (authorId) {
    // 使用完整路径确保跳转正确
    router.push({
      path: `/community/user/${authorId}`
    });
  } else {
    ElMessage.warning('请先登录');
    toLogin();
  }
};

// 搜索处理
const handleSearch = () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词');
    return;
  }

  router.push({
    name: 'Search',
    query: { keyword: searchKeyword.value }
  });

  searchKeyword.value = '';
};

// 生命周期钩子
onMounted(() => {
  checkLoginStatus();
  window.addEventListener('scroll', handleScroll);
  window.addEventListener('resize', handleResize);
  handleResize(); // 初始化调用
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
  window.removeEventListener('resize', handleResize);
});

// 监听路由变化
watch(() => route.path, () => {
  checkLoginStatus();
});
</script>

<style lang="scss" scoped>
// 导入全局样式
@import "@/assets/scss/home.css";

// 颜色变量
$primary-color: #3b82f6; // 现代蓝色主色调
$primary-light: #93c5fd;
$secondary-color: #10b981;
$dark-text: #1e293b;
$light-text: #ffffff;
$bg-color: #ffffff;
$scrolled-bg: #f8fafc;

// 导航栏样式
.app-header {
  padding: 9px 0;
  position: sticky;
  top: 0;
  z-index: 100;
  transition: all 0.3s ease;
  background-color: $bg-color;
  box-shadow: 0 1px 10px rgba(0, 0, 0, 0.05);

  &.scrolled-header {
    padding: 8px 0;
    background-color: $scrolled-bg;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  }

  &.transparent-header {
    background-color: transparent;
    box-shadow: none;
  }
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  max-width: 1440px;
  margin: 0 auto;
  padding: 0 24px;
}

.brand-group {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0; // 防止被压缩
}

.logo {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
  }
}

.site-title {
  font-size: 22px;
  font-weight: 700;
  color: $dark-text;
  margin: 0;
  white-space: nowrap; // 防止换行
  transition: color 0.3s ease;

  &.white-text {
    color: $light-text;
  }
}

.nav-wrapper {
  flex-grow: 1; // 占据中间空间
  display: flex;
  justify-content: center; // 居中显示
  gap: 16px;
}

.main-nav {
  display: flex;
  gap: 28px;
  margin: 0;
}

.nav-item {
  color: #64748b;
  text-decoration: none;
  padding: 8px 0;
  font-weight: 500;
  transition: all 0.2s ease;
  position: relative;
  font-size: 16px;

  &:hover {
    color: $primary-color;

    &::after {
      transform: scaleX(1);
    }
  }

  &::after {
    content: '';
    position: absolute;
    bottom: -4px;
    left: 0;
    width: 100%;
    height: 2px;
    background-color: $primary-color;
    transform: scaleX(0);
    transform-origin: left;
    transition: transform 0.25s ease;
  }

  &.nav-active {
    color: $primary-color;

    &::after {
      transform: scaleX(1);
    }
  }

  &.white-text {
    color: $light-text;

    &:hover {
      color: $primary-light;
    }

    &::after {
      background-color: $light-text;
    }
  }
}

.mobile-nav {
  display: flex;
  align-items: center;
}

.mobile-menu-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: rgba(0, 0, 0, 0.05);
  color: #64748b;
  transition: all 0.3s ease;

  &:hover {
    background-color: rgba(59, 130, 246, 0.1);
    color: $primary-color;
  }
}





.custom-input {
  width: 240px;
  border-radius: 50px;
  transition: all 0.3s ease;
  background-color: $bg-color;

  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.05);

  &.white-bg {
    background-color: rgba(255, 255, 255, 0.2);
    backdrop-filter: blur(8px);
    border-color: rgba(255, 255, 255, 0.5);
  }


}

.auth-group {
  display: flex;
  gap: 8px;
}


.user-panel {
  display: flex;
  align-items: center;
  gap: 16px;
}

.profile-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  background-color: transparent;
  color: #64748b;
 border-radius: 20px;
  padding: 0;
  transition: all 0.3s ease;

  &:hover {
    color: $primary-color;
  }

  &.white-text {
    color: $light-text;

    &:hover {
      color: $primary-light;
    }
  }

  img {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    transition: all 0.3s ease;
    object-fit: cover;

    &:hover {
      transform: scale(1.1);
    }
  }
}

.notification-badge {
  position: relative;
  cursor: pointer;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s ease;

  &:hover {
    background-color: rgba(59, 130, 246, 0.1);
  }

  .el-icon {
    color: #64748b;
    font-size: 20px;
  }

  .badge-count {
    position: absolute;
    top: -4px;
    right: -4px;
    background-color: #f56c6c;
    color: #fff;
    width: 18px;
    height: 18px;
    border-radius: 50%;
    font-size: 10px;
    display: flex;
    justify-content: center;
    align-items: center;
    animation: pulse 2s infinite;
  }
}

@keyframes pulse {
  0% {
    transform: scale(1);
    box-shadow: 0 0 0 0 rgba(245, 108, 108, 0.4);
  }
  70% {
    transform: scale(1);
    box-shadow: 0 0 0 6px rgba(245, 108, 108, 0);
  }
  100% {
    transform: scale(1);
    box-shadow: 0 0 0 0 rgba(245, 108, 108, 0);
  }
}

// 响应式设计
@media (max-width: 1024px) {
  .main-nav {
    gap: 16px;
  }

  .nav-item {
    font-size: 14px;
  }

  .custom-input {
    width: 200px;

    &:focus-within {
      width: 260px;
    }
  }
}

@media (max-width: 768px) {
  .nav-wrapper {
    justify-content: flex-end; // 小屏幕下导航靠右侧
    gap: 0;
  }

  .main-nav {
    display: none; // 移动端隐藏导航
  }

  .mobile-nav {
    display: flex; // 移动端显示菜单按钮
  }

  .header-right {
    gap: 12px;
  }

  .search-group {
    flex: 1;
  }

  .custom-input {
    width: 100%;

    &:focus-within {
      width: 100%;
    }
  }
}

@media (max-width: 576px) {
  .header-content {
    padding: 0 16px;
  }

  .brand-group {
    gap: 8px;
  }

  .logo {
    width: 40px;
    height: 40px;
  }

  .site-title {
    font-size: 18px;
  }

  .search-btn {
    padding: 0 12px;
    font-size: 12px;
  }

  .login-btn, .register-btn {
    padding: 0 12px;
    font-size: 12px;
  }

  .profile-btn img {
    width: 28px;
    height: 28px;
  }

  .notification-badge {
    width: 36px;
    height: 36px;
  }
}

// 工具类
.d-none {
  display: none;
}

.d-md-inline {
  display: inline;
}
</style>