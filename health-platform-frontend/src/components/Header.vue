<template>
  <header
      class="app-header"
      :class="{
      'scrolled-header': scrolled,
      'hidden-header': isHeaderHidden,
    }"
  >
    <div class="header-content">
      <!-- Logo和标题组合 -->
      <div class="brand-group">
        <router-link to="/" class="logo-link">
          <img :src="logoImg" alt="智慧健康社区" class="logo">
        </router-link>
        <h1 class="site-title" >
          智慧健康社区
          <span class="site-title-en">Smart Health Community</span>
        </h1>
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
            to="/mealPlanner"
            class="nav-item"
            :class="{
              'nav-active': isActive('/mealPlanner'),

            }"
          >
            膳食计划
          </router-link>

          <router-link
            to="/foodAnalyzer"
            class="nav-item"
            :class="{
              'nav-active': isActive('/foodAnalyzer'),

            }"
          >
            营养分析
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
              v-if="isLoggedIn"
              to="/directMessage"
              class="nav-item"
              :class="{
              'nav-active': isActive('/directMessage'),

            }"
          >
            消息中心
          </router-link>


          <router-link
              to="/feedback"
              class="nav-item"
              :class="{
              'nav-active': isActive('/feedback'),

            }"
          >
            用户反馈
          </router-link>

          <router-link
              to="/about"
              class="nav-item"
              :class="{
              'nav-active': isActive('/about'),

            }"
          >
            关于我们
          </router-link>


        </nav>

        <nav class="mobile-nav" v-else>
          <el-drawer
            v-model="mobileMenuVisible"
            title="菜单"
            direction="rtl"
            size="280px"
            :with-header="true"
            class="mobile-menu-drawer"
          >
            <div class="mobile-menu-content">
              <router-link
                to="/"
                class="mobile-menu-item"
                :class="{ 'mobile-menu-active': isActive('/') }"
                @click="mobileMenuVisible = false"
              >
                <el-icon><HomeFilled /></el-icon>
                <span>首页</span>
              </router-link>
              
              <router-link
                to="/healthKnowledge"
                class="mobile-menu-item"
                :class="{ 'mobile-menu-active': isActive('/healthKnowledge') }"
                @click="mobileMenuVisible = false"
              >
                <el-icon><Reading /></el-icon>
                <span>健康科普</span>
              </router-link>
              
              <router-link
                to="/community"
                class="mobile-menu-item"
                :class="{ 'mobile-menu-active': isActive('/community') }"
                @click="mobileMenuVisible = false"
              >
                <el-icon><ChatLineRound /></el-icon>
                <span>社区动态</span>
              </router-link>
              
              <router-link
                to="/mealPlanner"
                class="mobile-menu-item"
                :class="{ 'mobile-menu-active': isActive('/mealPlanner') }"
                @click="mobileMenuVisible = false"
              >
                <el-icon><Food /></el-icon>
                <span>膳食计划</span>
              </router-link>
              
              <router-link
                to="/foodAnalyzer"
                class="mobile-menu-item"
                :class="{ 'mobile-menu-active': isActive('/foodAnalyzer') }"
                @click="mobileMenuVisible = false"
              >
                <el-icon><DataAnalysis /></el-icon>
                <span>营养分析</span>
              </router-link>
              
              <router-link
                to="/healthChat"
                class="mobile-menu-item"
                :class="{ 'mobile-menu-active': isActive('/healthChat') }"
                @click="mobileMenuVisible = false"
              >
                <el-icon><ChatDotRound /></el-icon>
                <span>在线问答</span>
              </router-link>
              
              <router-link
                v-if="isLoggedIn"
                to="/directMessage"
                class="mobile-menu-item"
                :class="{ 'mobile-menu-active': isActive('/directMessage') }"
                @click="mobileMenuVisible = false"
              >
                <el-icon><Message /></el-icon>
                <span>消息中心</span>
              </router-link>
              
              <router-link
                to="/feedback"
                class="mobile-menu-item"
                :class="{ 'mobile-menu-active': isActive('/feedback') }"
                @click="mobileMenuVisible = false"
              >
                <el-icon><EditPen /></el-icon>
                <span>用户反馈</span>
              </router-link>
              
              <router-link
                to="/about"
                class="mobile-menu-item"
                :class="{ 'mobile-menu-active': isActive('/about') }"
                @click="mobileMenuVisible = false"
              >
                <el-icon><InfoFilled /></el-icon>
                <span>关于我们</span>
              </router-link>
            </div>
          </el-drawer>
          
          <div class="mobile-menu-btn" @click="mobileMenuVisible = true">
            <el-icon><Menu /></el-icon>
          </div>
        </nav>
      </div>

      <!-- 右侧功能区 -->
      <div class="header-right">

        <!-- 登录注册按钮组 -->
        <div v-if="!isLoggedIn" class="auth-group">
          <el-button
              class="login-btn"
              @click="showLoginDialog"
          >
            登录
          </el-button>
          <el-button
              type="primary"
              class="register-btn"
              @click="showRegisterDialog"
          >
            注册
          </el-button>
        </div>

        <!-- 已登录状态 -->
        <div v-else class="user-panel">
          <el-dropdown trigger="hover" @command="handleUserCommand">
            <div class="profile-btn">
              <img :src="userInfo?.avatar || user" alt="用户头像">
              <span class="ml-2 d-none d-md-inline">个人中心</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item command="health">
                  <el-icon><DataAnalysis /></el-icon>
                  我的健康
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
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

  <!-- 登录注册弹窗 -->
  <LoginRegisterDialog v-model:visible="testLoginDialogVisible" :initial-tab="loginDialogTab" @close="handleTestLoginClose" />
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { 
  Message, Menu, ArrowDown, User, DataAnalysis, SwitchButton,
  HomeFilled, Reading, ChatLineRound, Food, ChatDotRound, EditPen, InfoFilled
} from '@element-plus/icons-vue';
import user from '@/assets/userPanel.png';
import logoImg from '@/assets/picture/logo/logo.png';
import NotificationComponent from '../views/notification.vue';
import LoginRegisterDialog from './LoginRegisterDialog.vue';
import { useUserStore } from '@/stores/userStore';

// pinia
const userStore = useUserStore();
const userInfo = computed(() => userStore.userInfo);
// 获取路由实例
const router = useRouter();
const route = useRoute();

// 数据状态
const scrolled = ref(false);
const isLoggedIn = ref(false);
const notificationCount = ref(0);
const isMobile = ref(false);
const isHeaderHidden = ref(false); // 社区页面导航隐藏状态
const testLoginDialogVisible = ref(false);
const loginDialogTab = ref('login'); // 'login' 或 'register'
const mobileMenuVisible = ref(false); // 移动端菜单显示状态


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
  const scrollY = window.scrollY;
  
  // 所有页面都始终显示导航栏
  isHeaderHidden.value = false;
  
  // 滚动超过30px时添加滚动样式
  if (scrollY > 30) {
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

// 导航方法（已改为使用弹窗，保留方法避免其他地方调用报错）
const toLogin = () => showLoginDialog();
const toRegister = () => showRegisterDialog();

// 显示登录弹窗
const showLoginDialog = () => {
  loginDialogTab.value = 'login';
  testLoginDialogVisible.value = true;
};

// 显示注册弹窗
const showRegisterDialog = () => {
  loginDialogTab.value = 'register';
  testLoginDialogVisible.value = true;
};

// 关闭测试登录弹窗后的处理
const handleTestLoginClose = () => {
  // 检查登录状态，如果已登录则更新
  checkLoginStatus();
};

// 处理移动端菜单点击
const handleMobileMenuClick = (command) => {
  router.push(command);
};

// 处理用户下拉菜单命令
const handleUserCommand = async (command) => {
  switch (command) {
    case 'profile':
      viewAuthor();
      break;
    case 'health':
      handleHealthManagementClick();
      break;
    case 'logout':
      await handleLogout();
      break;
  }
};

// 处理退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要退出登录吗？',
      '确认退出',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        showClose: false,
        closeOnClickModal: false,
        closeOnPressEscape: false
      }
    );
    
    // 清除登录状态
    sessionStorage.removeItem('token');
    localStorage.removeItem('user');
    userStore.clearUserInfo();
    
    // 更新登录状态
    isLoggedIn.value = false;
    
    ElMessage.success('已退出登录');
    
    // 跳转到首页
    router.push('/');
  } catch {
    // 用户取消退出
  }
};

// 跳转到个人中心
const viewAuthor = () => {
  // 检查登录状态
  const token = sessionStorage.getItem('token');
  if (token) {
    // 跳转到新的个人中心页面
    router.push('/user-center');
  } else {
    ElMessage.warning('请先登录');
    toLogin();
  }
};

// 处理健康管理点击
const handleHealthManagementClick = async () => {
  // 检查登录状态
  const token = sessionStorage.getItem('token');
  if (token) {
    // 已登录，直接跳转
    router.push('/health-management');
  } else {
    // 未登录，显示确认对话框
    try {
      await ElMessageBox.confirm(
        '您还未登录，需要登录后才能使用健康管理功能。是否前往登录页面？',
        '需要登录',
        {
          confirmButtonText: '去登录',
          cancelButtonText: '取消',
          type: 'warning',
          showClose: false,
          closeOnClickModal: false,
          closeOnPressEscape: false
        }
      );
      // 用户点击确认，跳转到登录页面
      router.push('/login');
    } catch {
      // 用户点击取消，不做任何操作
    }
  }
};

// 生命周期钩子
onMounted(() => {
  checkLoginStatus();
  window.addEventListener('scroll', handleScroll);
  window.addEventListener('resize', handleResize);
  handleResize(); // 初始化调用
  handleScroll(); // 初始化滚动状态，确保页面加载时正确设置隐藏状态
});

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll);
  window.removeEventListener('resize', handleResize);
});

// 监听路由变化
watch(() => route.path, () => {
  checkLoginStatus();
  // 路由变化时立即检查滚动状态
  handleScroll();
});
</script>

<style lang="scss" scoped>
// 导入全局样式
// 颜色变量
$primary-color: #10b981; // 绿色主题色
$primary-light: #34d399;
$secondary-color: #10b981;
$dark-text: #1e293b;
$light-text: #ffffff;
$bg-color: #ffffff;
$scrolled-bg: #f0fdf4;

// 导航栏样式
.app-header {
  padding: 8px 0;
  position: sticky;
  top: 0;
  z-index: 100;
  transition: all 0.3s ease;
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  box-shadow: 0 2px 10px rgba(16, 185, 129, 0.08);
  border-bottom: 1px solid rgba(16, 185, 129, 0.1);

  &.scrolled-header {
    padding: 8px 0;
    background: linear-gradient(135deg, #ffffff 0%, #ecfdf5 100%);
    box-shadow: 0 4px 16px rgba(16, 185, 129, 0.12);
  }

  &.transparent-header {
    background-color: transparent;
    box-shadow: none;
  }

  // 社区页面隐藏效果
  &.hidden-header {
    transform: translateY(-100%);
    opacity: 0;
    pointer-events: none;
  }
}

.header-content {
  display: flex;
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
  display: flex;
  flex-direction: column;
  line-height: 1.2;

  &.white-text {
    color: $light-text;
  }

  .site-title-en {
    font-size: 11px;
    font-weight: 400;
    color: #64748b;
    margin-top: 2px;
    letter-spacing: 0.5px;
    opacity: 0.8;
  }
}

.nav-wrapper {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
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

  .nav-en {
    font-size: 10px;
    font-weight: 400;
    opacity: 0.6;
    margin-left: 4px;
    letter-spacing: 0.3px;
  }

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






.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto; // 推到最后
}

.auth-group {
  display: flex;
  gap: 12px;
  
  .login-btn {
    padding: 10px 24px;
    border-radius: 20px;
    font-weight: 600;
    font-size: 14px;
    background: transparent;
    border: 2px solid $primary-color;
    color: $primary-color;
    transition: all 0.3s ease;
    
    &:hover {
      background: rgba(16, 185, 129, 0.1);
      border-color: $primary-light;
      transform: translateY(-2px);
      box-shadow: 0 4px 12px rgba(16, 185, 129, 0.2);
    }
  }
  
  .register-btn {
    padding: 10px 24px;
    border-radius: 20px;
    font-weight: 600;
    font-size: 14px;
    background: linear-gradient(135deg, $primary-color 0%, #059669 100%);
    border: none;
    color: white;
    transition: all 0.3s ease;
    box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 6px 20px rgba(16, 185, 129, 0.4);
      background: linear-gradient(135deg, $primary-light 0%, $primary-color 100%);
    }
  }
}

.test-login-btn {
  padding: 10px 24px;
  border-radius: 20px;
  font-weight: 600;
  font-size: 14px;
  background: linear-gradient(135deg, $secondary-color 0%, #2c7a7b 100%);
  border: none;
  color: white;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(56, 178, 172, 0.3);
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(56, 178, 172, 0.4);
    background: linear-gradient(135deg, #48bb78 0%, $secondary-color 100%);
  }
}

.user-panel {
  display: flex;
  align-items: center;
  gap: 16px;
}

.profile-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  background-color: transparent;
  color: #64748b;
  border-radius: 20px;
  padding: 6px 12px;
  transition: all 0.3s ease;
  cursor: pointer;
  border: none !important;
  font-size: 13px;

  &:hover {
    color: $primary-color;
    background-color: rgba(59, 130, 246, 0.05);
    border: none !important;
  }

  &.white-text {
    color: $light-text;

    &:hover {
      color: $primary-light;
      background-color: rgba(255, 255, 255, 0.1);
      border: none !important;
    }
  }

  img {
    width: 28px;
    height: 28px;
    border-radius: 50%;
    transition: all 0.3s ease;
    object-fit: cover;

    &:hover {
      transform: scale(1.05);
    }
  }

  .dropdown-icon {
    font-size: 10px;
    transition: transform 0.3s ease;
  }

  &:hover .dropdown-icon {
    transform: rotate(180deg);
  }

  span {
    white-space: nowrap;
    font-size: 13px;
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
}

// 移动端菜单样式
.mobile-menu-drawer {
  :deep(.el-drawer__header) {
    margin-bottom: 0;
    padding: 20px;
    border-bottom: 1px solid rgba(16, 185, 129, 0.1);
  }
  
  :deep(.el-drawer__title) {
    font-size: 20px;
    font-weight: 600;
    color: $primary-color;
  }
}

.mobile-menu-content {
  padding: 16px 0;
}

.mobile-menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  color: #64748b;
  text-decoration: none;
  transition: all 0.3s ease;
  border-left: 3px solid transparent;
  
  .el-icon {
    font-size: 20px;
    color: #94a3b8;
  }
  
  span {
    font-size: 16px;
    font-weight: 500;
  }
  
  &:hover {
    background-color: rgba(16, 185, 129, 0.05);
    color: $primary-color;
    border-left-color: $primary-color;
    
    .el-icon {
      color: $primary-color;
    }
  }
  
  &.mobile-menu-active {
    background-color: rgba(16, 185, 129, 0.1);
    color: $primary-color;
    border-left-color: $primary-color;
    font-weight: 600;
    
    .el-icon {
      color: $primary-color;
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
  
  .auth-group {
    gap: 8px;
    
    .login-btn,
    .register-btn {
      padding: 8px 16px;
      font-size: 13px;
    }
  }
  
  .profile-btn {
    padding: 4px 8px;
    
    span {
      display: none; // 移动端隐藏文字
    }
    
    img {
      width: 32px;
      height: 32px;
    }
  }
  
  .notification-badge {
    width: 36px;
    height: 36px;
    
    .el-icon {
      font-size: 18px;
    }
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

// 覆盖Element Plus下拉菜单样式
:deep(.el-dropdown) {
  border: none !important;
}

:deep(.el-dropdown .el-dropdown__caret-button) {
  border: none !important;
}

:deep(.el-dropdown .el-button) {
  border: none !important;
}

:deep(.el-dropdown .el-button:hover) {
  border: none !important;
}
</style>