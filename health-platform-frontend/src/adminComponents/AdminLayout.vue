<template>
  <div id="app">
    <!-- 侧边栏 -->
    <div :class="['sidebar', {'sidebar-collapsed': sidebarCollapsed}]" ref="sidebarRef">
      <div class="sidebar-overlay" v-if="sidebarCollapsed && isMobile" @click="toggleSidebar"></div>

      <div class="sidebar-content">
        <!-- 优化的侧边栏头部 -->
        <div class="sidebar-header">
          <div class="logo-container" @click="handleLogoClick">
            <div class="logo-icon">
              <img src="@/assets/picture/logo/logo.png" class="logo" alt="系统Logo" />
              <div class="logo-glow"></div>
            </div>
            <transition name="logo-text">
              <span v-show="!sidebarCollapsed" class="logo-text">健康管理系统</span>
            </transition>
          </div>
          <div class="sidebar-toggle" @click="toggleSidebar" v-show="!sidebarCollapsed">
            <i class="fas fa-angle-left"></i>
          </div>
        </div>

        <!-- 优化的菜单 -->
        <el-menu
            router
            :default-active="currentPath"
            :collapse="sidebarCollapsed"
            :unique-opened="true"
            class="sidebar-menu"
            background-color="transparent"
            text-color="#64748b"
            active-text-color="#ffffff"
            @select="handleMenuSelect"
        >
          <!-- 系统首页 -->
          <el-menu-item index="/admin/home" class="menu-item-enhanced">
            <div class="menu-item-content">
              <el-icon class="menu-icon"><House /></el-icon>
              <span class="menu-text">系统首页</span>
              <div class="menu-indicator"></div>
            </div>
          </el-menu-item>

          <!-- 文章管理 -->
          <el-sub-menu index="article" class="sub-menu-enhanced">
            <template #title>
              <div class="menu-item-content">
                <el-icon class="menu-icon"><Document /></el-icon>
                <span class="menu-text">文章管理</span>
                <div class="menu-indicator"></div>
              </div>
            </template>
            <el-menu-item index="/admin/article/category" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><List /></el-icon>
                <span>文章分类</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/article/hot" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Fire /></el-icon>
                <span>热门文章</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/article/review" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Check /></el-icon>
                <span>文章审核</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/comment-audit" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><ChatLineSquare /></el-icon>
                <span>评论审核</span>
              </div>
            </el-menu-item>
          </el-sub-menu>

          <!-- 健康管理 -->
          <el-sub-menu index="health" class="sub-menu-enhanced">
            <template #title>
              <div class="menu-item-content">
                <el-icon class="menu-icon"><Health /></el-icon>
                <span class="menu-text">健康管理</span>
                <div class="menu-indicator"></div>
              </div>
            </template>
            <el-menu-item index="/admin/health/data" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><DataAnalysis /></el-icon>
                <span>健康数据</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/health/records" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Notebook /></el-icon>
                <span>健康记录</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/health/reports" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Document /></el-icon>
                <span>健康报告</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/health/reminders" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><AlarmClock /></el-icon>
                <span>健康提醒</span>
              </div>
            </el-menu-item>
          </el-sub-menu>

          <!-- 用户管理 -->
          <el-sub-menu index="user" class="sub-menu-enhanced">
            <template #title>
              <div class="menu-item-content">
                <el-icon class="menu-icon"><User /></el-icon>
                <span class="menu-text">用户管理</span>
                <div class="menu-indicator"></div>
              </div>
            </template>
            <el-menu-item index="/admin/user/info" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><UserFilled /></el-icon>
                <span>用户基本信息</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/user/healthData" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><BarChart /></el-icon>
                <span>用户健康数据</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/user/comments" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><ChatLineSquare /></el-icon>
                <span>用户评论</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/user/feedback" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Feedback /></el-icon>
                <span>用户反馈</span>
              </div>
            </el-menu-item>
          </el-sub-menu>

          <!-- 系统管理 -->
          <el-sub-menu index="system" class="sub-menu-enhanced">
            <template #title>
              <div class="menu-item-content">
                <el-icon class="menu-icon"><Setting /></el-icon>
                <span class="menu-text">系统管理</span>
                <div class="menu-indicator"></div>
              </div>
            </template>
            <el-menu-item index="/admin/system/settings" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Setting /></el-icon>
                <span>系统设置</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/system/users" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><User /></el-icon>
                <span>管理员管理</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/system/roles" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Key /></el-icon>
                <span>角色权限</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/system/logs" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Document /></el-icon>
                <span>操作日志</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/system/updates" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Refresh /></el-icon>
                <span>系统更新</span>
              </div>
            </el-menu-item>
          </el-sub-menu>

          <!-- AI助手 -->
          <el-sub-menu index="ai" class="sub-menu-enhanced">
            <template #title>
              <div class="menu-item-content">
                <el-icon class="menu-icon"><Robot /></el-icon>
                <span class="menu-text">AI 助手</span>
                <div class="menu-indicator"></div>
              </div>
            </template>
            <el-menu-item index="/admin/ai/questions" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Question /></el-icon>
                <span>常见问题</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/ai/hotTopics" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Hot /></el-icon>
                <span>热门话题</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/ai/keywords" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><Tickets /></el-icon>
                <span>关键词管理</span>
              </div>
            </el-menu-item>
            <el-menu-item index="/admin/ai/responses" class="sub-menu-item">
              <div class="sub-menu-content">
                <el-icon><ChatLineRound /></el-icon>
                <span>回复模板</span>
              </div>
            </el-menu-item>
          </el-sub-menu>

          <!-- 数据分析 -->
          <el-menu-item index="/admin/analytics" class="menu-item-enhanced">
            <div class="menu-item-content">
              <el-icon class="menu-icon"><DataAnalysis /></el-icon>
              <span class="menu-text">数据分析</span>
              <div class="menu-indicator"></div>
            </div>
          </el-menu-item>

          <!-- 帮助中心 -->
          <el-menu-item index="/admin/help" class="menu-item-enhanced">
            <div class="menu-item-content">
              <el-icon class="menu-icon"><HelpCircle /></el-icon>
              <span class="menu-text">帮助中心</span>
              <div class="menu-indicator"></div>
            </div>
          </el-menu-item>
        </el-menu>
      </div>
    </div>

    <!-- 主内容区域 -->
    <div class="main-content" :class="{'sidebar-collapsed': sidebarCollapsed}">
      <!-- 优化的顶部导航 (主页时隐藏) -->
      <div class="header" v-show="!isHomePage">
        <div class="header-left">
          <div class="sidebar-toggle-mobile" @click="toggleSidebar">
            <i class="fas fa-bars"></i>
          </div>
          <div class="header-title">
            <h1>健康管理系统</h1>
            <span class="subtitle">管理后台</span>
          </div>
        </div>

        <!-- 优化的搜索栏 -->
        <div class="header-search">
          <div class="search-container">
            <i class="fas fa-search search-icon"></i>
            <input
              type="text"
              placeholder="搜索功能、用户、文章..."
              v-model="searchQuery"
              @focus="showSearchResults = true"
              @blur="hideSearchResults"
              class="search-input"
            />
            <div v-show="showSearchResults && searchQuery" class="search-results">
              <div class="search-category">
                <h4>功能菜单</h4>
                <div class="search-item" v-for="item in filteredMenus" :key="item.path" @click="navigateTo(item.path)">
                  <i :class="item.icon"></i>
                  <span>{{ item.name }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="header-right">
          <!-- 快捷操作 -->
          <div class="quick-actions">
            <el-tooltip content="数据统计" placement="bottom">
              <div class="header-action" @click="goToAnalytics">
                <i class="fas fa-chart-bar"></i>
              </div>
            </el-tooltip>

            <el-tooltip content="系统设置" placement="bottom">
              <div class="header-action" @click="goToSettings">
                <i class="fas fa-cog"></i>
              </div>
            </el-tooltip>

            <el-tooltip content="全屏显示" placement="bottom">
              <div class="header-action" @click="toggleFullscreen">
                <i class="fas fa-expand"></i>
              </div>
            </el-tooltip>
          </div>

          <!-- 通知中心 -->
          <div class="header-action notification-action" @click="toggleNotifications">
            <i class="fas fa-bell"></i>
            <div class="badge" v-if="notificationCount > 0">{{ notificationCount }}</div>
            <transition name="dropdown">
              <div v-show="showNotifications" class="notification-dropdown">
                <div class="dropdown-header">
                  <h3>通知中心</h3>
                  <span @click.stop="markAllAsRead">全部标为已读</span>
                </div>
                <div class="dropdown-content">
                  <div v-for="(n, i) in notifications" :key="i" class="notification-item" :class="{'unread': !n.read}">
                    <div class="item-icon" :class="n.type">
                      <i :class="getNotificationIcon(n.type)"></i>
                    </div>
                    <div class="item-content">
                      <p>{{ n.message }}</p>
                      <span class="time">{{ n.time }}</span>
                    </div>
                  </div>
                </div>
                <div class="dropdown-footer" v-if="notifications.length > 0">
                  <a href="#" @click.prevent="viewAllNotifications">查看全部通知</a>
                </div>
              </div>
            </transition>
          </div>

          <!-- 优化的用户信息 -->
          <div class="user-info" @click="toggleUserMenu">
            <div class="avatar">
              <img src="https://picsum.photos/id/237/200/200" alt="管理员头像" />
              <div class="status-dot"></div>
            </div>
            <div class="user-details">
              <div class="user-name">管理员</div>
              <div class="user-role">系统管理员</div>
            </div>
            <i :class="['fas', 'fa-chevron-down', 'dropdown-arrow', {'rotated': showUserMenu}]"></i>

            <transition name="dropdown">
              <div v-show="showUserMenu" class="user-dropdown">
                <div class="user-profile">
                  <div class="avatar-large">
                    <img src="https://picsum.photos/id/237/200/200" alt="管理员头像" />
                    <div class="status-indicator">
                      <span class="status-text">在线</span>
                    </div>
                  </div>
                  <div class="user-info-dropdown">
                    <h3>管理员</h3>
                    <p class="role">系统管理员</p>
                    <p class="email">admin@healthsystem.com</p>
                    <p class="last-login">上次登录: {{ lastLoginTime }}</p>
                  </div>
                </div>

                <div class="dropdown-divider"></div>

                <div class="dropdown-section">
                  <h4>账户管理</h4>
                  <a href="#" class="dropdown-item" @click.prevent="viewProfile">
                    <i class="fas fa-user"></i>
                    <span>个人资料</span>
                    <i class="fas fa-chevron-right"></i>
                  </a>
                  <a href="#" class="dropdown-item" @click.prevent="accountSettings">
                    <i class="fas fa-cog"></i>
                    <span>账户设置</span>
                    <i class="fas fa-chevron-right"></i>
                  </a>
                  <a href="#" class="dropdown-item" @click.prevent="securitySettings">
                    <i class="fas fa-shield-alt"></i>
                    <span>安全设置</span>
                    <i class="fas fa-chevron-right"></i>
                  </a>
                </div>

                <div class="dropdown-divider"></div>

                <div class="dropdown-section">
                  <h4>系统</h4>
                  <a href="#" class="dropdown-item" @click.prevent="systemPreferences">
                    <i class="fas fa-sliders-h"></i>
                    <span>偏好设置</span>
                    <i class="fas fa-chevron-right"></i>
                  </a>
                  <a href="#" class="dropdown-item" @click.prevent="helpCenter">
                    <i class="fas fa-question-circle"></i>
                    <span>帮助中心</span>
                    <i class="fas fa-chevron-right"></i>
                  </a>
                </div>

                <div class="dropdown-divider"></div>

                <a href="#" class="dropdown-item logout" @click.prevent="logout">
                  <i class="fas fa-sign-out-alt"></i>
                  <span>退出登录</span>
                </a>
              </div>
            </transition>
          </div>
        </div>
      </div>

      <!-- 路由视图 - 显示子页面内容 -->
      <div class="content">
        <router-view v-slot="{ Component, route }">
          <transition name="page" mode="out-in">
            <component :is="Component" :key="route.path" />
          </transition>
        </router-view>
      </div>

      <!-- 页脚 -->
      <div class="footer">
        <div class="footer-content">
          <div class="footer-left">
            © {{ currentYear }} 个性化健康管理平台 | 基于SpringBoot + Vue3开发
          </div>
          <div class="footer-right">
            <a href="#">使用帮助</a>
            <a href="#">隐私政策</a>
            <a href="#">联系我们</a>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { gsap } from 'gsap';
import { ElMessage, ElMessageBox } from 'element-plus';
import adminAxios, { adminApi } from '@/utils/adminAxios.js';
import {
  House,
  User,
  List,
  Check,
  Document,
  DataAnalysis,
  Notebook,
  AlarmClock,
  UserFilled,
  ChatLineSquare,
  Setting,
  Tickets,
  ChatLineRound,
  Key,
  Refresh,
 
} from '@element-plus/icons-vue';

const router = useRouter();
const route = useRoute();
const sidebarRef = ref(null);

// 判断是否为主页
const isHomePage = computed(() => {
  return route.path === '/admin/home';
});
const sidebarCollapsed = ref(false);
const currentYear = new Date().getFullYear();
const showNotifications = ref(false);
const showUserMenu = ref(false);
const showSearchResults = ref(false);
const notificationCount = ref(5);
const searchQuery = ref('');
const isMobile = ref(window.innerWidth <= 768);
const lastLoginTime = ref('2024-01-22 09:30');

// 模拟通知数据
const notifications = ref([
  { id: 1, message: '有5条新评论需要审核', time: '10分钟前', type: 'comment', read: false },
  { id: 2, message: '3个新用户注册', time: '1小时前', type: 'user', read: true },
  { id: 3, message: '系统生成2份健康报告', time: '3小时前', type: 'report', read: true },
  { id: 4, message: '系统安全扫描完成', time: '5小时前', type: 'security', read: true },
  { id: 5, message: '数据备份已完成', time: '1天前', type: 'system', read: true }
]);

// 搜索菜单数据
const menuItems = ref([
  { name: '系统首页', path: '/admin/home', icon: 'fas fa-home' },
  { name: '文章管理', path: '/admin/article', icon: 'fas fa-file-alt' },
  { name: '评论审核', path: '/admin/comment-audit', icon: 'fas fa-shield-alt' },
  { name: '健康管理', path: '/admin/health', icon: 'fas fa-heartbeat' },
  { name: '用户管理', path: '/admin/user', icon: 'fas fa-users' },
  { name: '系统管理', path: '/admin/system', icon: 'fas fa-cogs' },
  { name: 'AI助手', path: '/admin/ai', icon: 'fas fa-robot' },
  { name: '数据分析', path: '/admin/analytics', icon: 'fas fa-chart-bar' },
  { name: '帮助中心', path: '/admin/help', icon: 'fas fa-question-circle' }
]);

// 获取当前路由路径
const currentPath = computed(() => {
  return router.currentRoute.value.path;
});

// 过滤搜索结果
const filteredMenus = computed(() => {
  if (!searchQuery.value) return [];
  return menuItems.value.filter(item =>
    item.name.toLowerCase().includes(searchQuery.value.toLowerCase())
  );
});

// 切换侧边栏展开/收起
const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value;

  // 添加动画效果
  if (sidebarRef.value) {
    gsap.to(sidebarRef.value, {
      duration: 0.3,
      ease: "power2.out"
    });
  }
};

// Logo点击处理（收起状态下点击展开）
const handleLogoClick = () => {
  if (sidebarCollapsed.value) {
    sidebarCollapsed.value = false;
  }
};

// 菜单选择处理
const handleMenuSelect = (index) => {
  // 添加菜单选择动画
  const menuItem = document.querySelector(`[index="${index}"]`);
  if (menuItem) {
    gsap.fromTo(menuItem,
      { scale: 0.95 },
      { scale: 1, duration: 0.2, ease: "back.out(1.7)" }
    );
  }
};

// 通知相关方法
const toggleNotifications = () => {
  showNotifications.value = !showNotifications.value;
  if (showUserMenu.value) showUserMenu.value = false;
};

const markAllAsRead = () => {
  notifications.value.forEach(notification => {
    notification.read = true;
  });
  notificationCount.value = 0;
};

const getNotificationIcon = (type) => {
  const icons = {
    comment: 'fas fa-comment',
    user: 'fas fa-user-plus',
    report: 'fas fa-file-medical',
    security: 'fas fa-shield-alt',
    system: 'fas fa-server'
  };
  return icons[type] || 'fas fa-bell';
};

const viewAllNotifications = () => {
  router.push('/admin/notifications');
  showNotifications.value = false;
};

// 用户菜单相关方法
const toggleUserMenu = () => {
  showUserMenu.value = !showUserMenu.value;
  if (showNotifications.value) showNotifications.value = false;
};

const viewProfile = () => {
  router.push('/admin/profile');
  showUserMenu.value = false;
};

const accountSettings = () => {
  router.push('/admin/account-settings');
  showUserMenu.value = false;
};

const securitySettings = () => {
  router.push('/admin/security-settings');
  showUserMenu.value = false;
};

const systemPreferences = () => {
  router.push('/admin/preferences');
  showUserMenu.value = false;
};

const helpCenter = () => {
  router.push('/admin/help');
  showUserMenu.value = false;
};

// 搜索相关方法
const navigateTo = (path) => {
  router.push(path);
  searchQuery.value = '';
  showSearchResults.value = false;
};

const hideSearchResults = () => {
  setTimeout(() => {
    showSearchResults.value = false;
  }, 200);
};

// 快捷操作函数
const goToAnalytics = () => {
  router.push('/admin/analytics');
};

const goToSettings = () => {
  router.push('/admin/system/settings');
};

// 全屏切换
const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen();
  } else {
    document.exitFullscreen();
  }
};

// 退出登录
const logout = () => {
  ElMessageBox.confirm(
    '确定要退出登录吗？',
    '退出确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      center: true
    }
  ).then(async () => {
    try {
      // 调用后端退出登录接口
      await adminApi.logout();
    } catch (error) {
      console.warn('后端退出登录接口调用失败:', error);
      // 即使后端调用失败，也要继续前端退出流程
    }

    // 清除所有管理员相关的存储数据
    sessionStorage.removeItem('adminToken');
    sessionStorage.removeItem('adminUsername');
    sessionStorage.removeItem('adminInfo');
    sessionStorage.removeItem('adminUser');

    // 清除可能的缓存数据
    localStorage.removeItem('adminToken');
    localStorage.removeItem('adminUsername');
    localStorage.removeItem('adminInfo');
    localStorage.removeItem('adminUser');

    ElMessage.success('已安全退出登录');

    // 使用 nextTick 确保状态清除后再跳转
    nextTick(() => {
      router.push('/admin/login');
    });
  }).catch(() => {
    // 用户取消退出
    ElMessage.info('已取消退出');
  });
};

// 点击页面其他区域关闭下拉菜单
const closeDropdowns = (e) => {
  const isClickOnNotification = e.target.closest('.notification-action') || e.target.closest('.notification-dropdown');
  const isClickOnUserInfo = e.target.closest('.user-info') || e.target.closest('.user-dropdown');
  const isClickOnSearch = e.target.closest('.search-container');

  if (!isClickOnNotification && !isClickOnUserInfo && !isClickOnSearch) {
    showNotifications.value = false;
    showUserMenu.value = false;
    showSearchResults.value = false;
  }
};

// 响应式处理
const handleResize = () => {
  isMobile.value = window.innerWidth <= 768;
  if (isMobile.value && !sidebarCollapsed.value) {
    sidebarCollapsed.value = true;
  }
};

// 初始化动画
const initAnimations = () => {
  // 侧边栏入场动画
  gsap.fromTo('.sidebar',
    { x: -280, opacity: 0 },
    { x: 0, opacity: 1, duration: 0.6, ease: "power3.out" }
  );

  // 主内容区域入场动画
  gsap.fromTo('.main-content',
    { opacity: 0, y: 20 },
    { opacity: 1, y: 0, duration: 0.8, delay: 0.2, ease: "power3.out" }
  );

  // 菜单项依次入场
  gsap.fromTo('.menu-item-enhanced, .sub-menu-enhanced',
    { x: -20, opacity: 0 },
    {
      x: 0,
      opacity: 1,
      duration: 0.4,
      stagger: 0.1,
      delay: 0.4,
      ease: "power2.out"
    }
  );
};

// 初始化管理员信息
const initAdminInfo = async () => {
  const adminToken = sessionStorage.getItem('adminToken');
  const adminInfo = sessionStorage.getItem('adminInfo');

  console.log('🔍 初始化管理员信息');
  console.log('adminToken:', adminToken ? '存在' : '不存在');
  console.log('adminInfo:', adminInfo ? '存在' : '不存在');

  if (adminToken && adminInfo) {
    console.log('✅ 管理员已登录，跳过token验证（后端暂无验证接口）');
    // 后端暂无token验证接口，直接跳过验证
    // 如果需要验证，可以在后端实现 /api/admin/operation/verify 接口后启用
  } else {
    console.log('❌ 管理员未登录，跳转到登录页');
    ElMessage.warning('请先登录');
    router.push('/admin/login');
  }
};

// 添加点击事件监听
onMounted(() => {
  document.addEventListener('click', closeDropdowns);
  window.addEventListener('resize', handleResize);

  // 初始化管理员信息
  initAdminInfo();

  // 初始化动画
  nextTick(() => {
    initAnimations();
  });
});

// 组件销毁时移除事件监听
onBeforeUnmount(() => {
  document.removeEventListener('click', closeDropdowns);
  window.removeEventListener('resize', handleResize);
});
</script>

<style scoped lang="scss">
// 导入字体
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap');

// 健康科普平台专用色彩系统 - 深化版
:root {
  // 主色调 - 深化的医疗绿色系
  --primary-color: #389e0d;
  --primary-light: #52c41a;
  --primary-dark: #237804;

  // 辅助色 - 深化的蓝色系
  --secondary-color: #096dd9;
  --secondary-light: #1890ff;
  --secondary-dark: #0050b3;

  // 强调色 - 深化的橙色
  --accent-color: #d48806;
  --accent-light: #fa8c16;

  // 功能色
  --success-color: #389e0d;
  --warning-color: #d48806;
  --error-color: #cf1322;
  --info-color: #096dd9;

  // 文字色彩 - 更深的层次
  --text-primary: #1f1f1f;
  --text-secondary: #434343;
  --text-light: #737373;
  --text-disabled: #a6a6a6;

  // 背景色彩
  --bg-primary: #b62929;
  --bg-secondary: #f8f9fa;
  --bg-tertiary: #f1f3f4;
  --bg-light: #e8f5e8;

  // 边框色彩
  --border-color: #d0d7de;
  --border-light: #e8eaed;

  // 阴影
  --shadow-sm: 0 2px 8px rgba(0, 0, 0, 0.06);
  --shadow-md: 0 4px 12px rgba(0, 0, 0, 0.08);
  --shadow-lg: 0 8px 24px rgba(0, 0, 0, 0.12);
  --shadow-xl: 0 12px 32px rgba(0, 0, 0, 0.16);

  // 圆角
  --radius-sm: 4px;
  --radius-md: 6px;
  --radius-lg: 8px;
  --radius-xl: 12px;
}

// 暗色主题
.dark-mode {
  --primary-color: #73d13d;
  --text-primary: #ffffff;
  --text-secondary: #d9d9d9;
  --text-light: #8c8c8c;
  --bg-primary: #141414;
  --bg-secondary: #1f1f1f;
  --bg-tertiary: #262626;
  --border-color: #434343;
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Inter', 'Microsoft YaHei', sans-serif;
}

body {
  background: var(--bg-secondary);
  color: var(--text-primary);
  overflow-x: hidden;
  transition: all 0.3s ease;
}

#app {
  display: flex;
  min-height: 100vh;
  position: relative;
  background: linear-gradient(135deg, #f0fff4 0%, #e8f5e8 30%, #f6ffed 70%, #f0fff4 100%);
}

/* 舒适绿色主题侧边栏 */
.sidebar {
  position: fixed;
  top: 0;
  left: 0;
  height: 100vh;
  width: 220px;
  background: linear-gradient(180deg, #f9fffe 0%, #f0fff4 50%, #e8f5e8 100%);
  border-right: 3px solid #c8e6c9;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 1000;
  box-shadow: 6px 0 24px rgba(76, 175, 80, 0.15);

  &-collapsed {
    width: 72px;

    .sidebar-menu {
      padding: 8px 4px;

      .el-menu-item,
      .el-sub-menu__title {
        justify-content: center;

        .menu-item-content {
          justify-content: center;

          .menu-icon {
            margin: 0;
            width: 32px;
            height: 32px;
          }

          .menu-text {
            display: none;
          }

          .menu-indicator {
            display: none;
          }
        }
      }

      .el-sub-menu .el-menu {
        display: none;
      }
    }
  }

  &-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100vh;
    background: rgba(0, 0, 0, 0.5);
    z-index: 999;
    opacity: 0;
    visibility: hidden;
    transition: all 0.3s ease;

    &.show {
      opacity: 1;
      visibility: visible;
    }
  }
}

.sidebar-content {
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 0;
}

/* 舒适绿色主题侧边栏头部 */
.sidebar-header {
  padding: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 2px solid #e0f2e1;
  background: linear-gradient(135deg, #f1f8e9 0%, #e8f5e8 100%);

  .logo-container {
    display: flex;
    align-items: center;
    gap: 12px;
    flex: 1;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      transform: translateX(2px);
    }
  }

  .logo-icon {
    position: relative;
    width: 48px;
    height: 48px;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.3s ease;

    .logo {
      width: 40px;
      height: 40px;
      object-fit: contain;
      transition: all 0.3s ease;
    }
  }

  .logo-text {
    font-size: 16px;
    font-weight: 600;
    letter-spacing: -0.3px;
  }

  .sidebar-toggle {
    width: 36px;
    height: 36px;
    border-radius: var(--radius-md);
    background: var(--bg-primary);
    border: 1px solid var(--border-color);
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.3s ease;
    color: var(--text-secondary);

    &:hover {
      background: var(--primary-color);

      transform: scale(1.05);
      box-shadow: var(--shadow-md);
    }

    i {
      font-size: 14px;
      transition: transform 0.3s ease;
    }
  }
}



/* 健康科普平台菜单样式 */
.sidebar-menu {
  border-right: none !important;
  flex: 1;
  overflow-y: auto;
  padding: 8px 12px;
  background: transparent !important;

  /* 隐藏滚动条但保持功能 */
  &::-webkit-scrollbar {
    width: 3px;
  }

  &::-webkit-scrollbar-track {
    background: transparent;
  }

  &::-webkit-scrollbar-thumb {
    background: var(--border-color);
    border-radius: 2px;
  }

  .el-menu-item,
  .el-sub-menu__title {
    height: 48px !important;
    line-height: 48px !important;
    padding: 0 !important;
    margin: 2px 0;
    border-radius: var(--radius-md) !important;
    font-size: 14px;
    color: var(--text-primary) !important;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1) !important;
    position: relative;
    overflow: hidden;

    &:hover {
      background: linear-gradient(135deg,
        rgba(82, 196, 26, 0.08) 0%,
        rgba(24, 144, 255, 0.08) 100%
      ) !important;
      transform: translateX(2px);

      .menu-indicator {
        width: 3px;
        opacity: 1;
      }
    }

    &.is-active {
      background: linear-gradient(135deg,
        rgba(82, 196, 26, 0.15) 0%,
        rgba(24, 144, 255, 0.15) 100%
      ) !important;
      color: var(--primary-color) !important;
      font-weight: 600;

      .menu-indicator {
        width: 3px;
        opacity: 1;
        background: var(--primary-color);
      }

      .el-icon {
        color: var(--primary-color) !important;
      }
    }
  }

  .menu-item-content {
    display: flex;
    align-items: center;
    width: 100%;
    position: relative;

    .menu-icon {
      font-size: 18px;
      width: 40px;
      height: 40px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: var(--text-secondary);
      transition: all 0.3s ease;
      flex-shrink: 0;
    }

    .menu-text {
      flex: 1;
      font-weight: 500;
      transition: all 0.3s ease;
      margin-left: 8px;
    }

    .menu-indicator {
      position: absolute;
      left: 0;
      top: 50%;
      transform: translateY(-50%);
      width: 0;
      height: 20px;
      background: var(--primary-color);
      border-radius: 0 2px 2px 0;
      opacity: 0;
      transition: all 0.3s ease;
    }
  }

  /* 子菜单样式 */
  .el-sub-menu {
    .el-sub-menu__title {
      .menu-item-content {
        .menu-text::after {
          content: '';
          position: absolute;
          right: 20px;
          top: 50%;
          transform: translateY(-50%) rotate(0deg);
          width: 0;
          height: 0;
          border-left: 6px solid var(--text-secondary);
          border-top: 4px solid transparent;
          border-bottom: 4px solid transparent;
          transition: transform 0.3s ease;
        }
      }

      &.is-opened {
        .menu-item-content .menu-text::after {
          transform: translateY(-50%) rotate(90deg);
        }
      }
    }
  }

  .el-menu {
    background: transparent !important;
  }

  .sub-menu-item {
    margin-left: 20px;
    height: 44px !important;
    line-height: 44px !important;

    .sub-menu-content {
      display: flex;
      align-items: center;
      padding: 0 20px;

      .el-icon {
        font-size: 16px;
        margin-right: 12px;
        color: var(--text-light);
      }

      span {
        font-size: 13px;
        color: var(--text-secondary);
      }
    }

    &:hover {
      .sub-menu-content {
        .el-icon, span {
          color: var(--primary-color);
        }
      }
    }

    &.is-active {
      .sub-menu-content {
        .el-icon, span {
          color: var(--primary-color) !important;
          font-weight: 600;
        }
      }
    }
  }
}

/* 精确适配的主内容区域 */
.main-content {
  flex: 1;
  margin-left: 220px;
  width: calc(100vw - 260px);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  overflow-x: hidden;

  &.sidebar-collapsed {
    margin-left: 72px;
    width: calc(100vw - 72px);
  }
}

/* 舒适绿色主题顶部导航 */
.header {
  height: 68px;
  background: linear-gradient(135deg, #f9fffe 0%, #f0fff4 100%);
  border-bottom: 2px solid #c8e6c9;
  display: flex;
  align-items: center;
  padding: 0 32px;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 4px 16px rgba(76, 175, 80, 0.12);

  .header-left {
    display: flex;
    align-items: center;
    gap: 32px;
    flex: 1;

    .sidebar-toggle-mobile {
      width: 44px;
      height: 44px;
      border-radius: var(--radius-md);
      background: rgba(102, 126, 234, 0.1);
      display: none;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      color: var(--primary-color);
      transition: all 0.3s ease;

      &:hover {
        background: rgba(102, 126, 234, 0.2);
        transform: scale(1.05);
      }

      i {
        font-size: 18px;
      }
    }

    .header-title {
      h1 {
        font-size: 24px;
        font-weight: 700;
        color: var(--text-primary);
        margin: 0;
        letter-spacing: -0.5px;
      }

      .subtitle {
        font-size: 14px;
        color: var(--text-secondary);
        font-weight: 400;
        margin-top: 2px;
      }
    }
  }

  /* 优化的搜索栏样式 */
  .header-search {
    flex: 1;
    max-width: 420px;
    margin: 0 24px;

    .search-container {
      position: relative;

      .search-icon {
        position: absolute;
        left: 16px;
        top: 50%;
        transform: translateY(-50%);
        color: var(--text-secondary);
        font-size: 16px;
        z-index: 2;
      }

      .search-input {
        width: 100%;
        height: 44px;
        padding: 0 16px 0 48px;
        border: 2px solid var(--border-color);
        border-radius: var(--radius-lg);
        background: var(--bg-primary);
        color: var(--text-primary);
        font-size: 14px;
        font-weight: 500;
        transition: all 0.3s ease;
        box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);

        &::placeholder {
          color: var(--text-light);
          font-weight: 400;
        }

        &:focus {
          outline: none;
          border-color: var(--primary-color);
          background: var(--bg-primary);
          box-shadow: 0 0 0 3px rgba(56, 158, 13, 0.1), 0 4px 12px rgba(0, 0, 0, 0.1);
        }

        &:hover {
          border-color: var(--primary-light);
          box-shadow: 0 4px 8px rgba(0, 0, 0, 0.08);
        }
      }

      .search-results {
        position: absolute;
        top: 100%;
        left: 0;
        right: 0;
        background: var(--bg-primary);
        border-radius: var(--radius-lg);
        box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
        border: 1px solid var(--border-light);
        margin-top: 8px;
        max-height: 320px;
        overflow-y: auto;
        z-index: 1000;

        .search-category {
          padding: 20px;

          h4 {
            font-size: 12px;
            font-weight: 700;
            color: var(--text-secondary);
            text-transform: uppercase;
            letter-spacing: 0.8px;
            margin-bottom: 16px;
            padding-bottom: 8px;
            border-bottom: 1px solid var(--border-light);
          }

          .search-item {
            display: flex;
            align-items: center;
            gap: 16px;
            padding: 14px 16px;
            border-radius: var(--radius-md);
            cursor: pointer;
            transition: all 0.3s ease;
            margin-bottom: 4px;

            &:hover {
              background: linear-gradient(135deg,
                rgba(56, 158, 13, 0.08) 0%,
                rgba(9, 109, 217, 0.08) 100%
              );
              transform: translateX(4px);
            }

            i {
              color: var(--primary-color);
              width: 20px;
              font-size: 16px;
            }

            span {
              color: var(--text-primary);
              font-size: 14px;
              font-weight: 500;
            }
          }
        }
      }
    }
  }

  .header-right {
    display: flex;
    align-items: center;
    gap: 16px;

    .quick-actions {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-right: 20px;
    }

    .header-action {
      position: relative;
      cursor: pointer;
      color: var(--text-secondary);
      font-size: 16px;
      transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
      width: 44px;
      height: 44px;
      border-radius: var(--radius-lg);
      display: flex;
      align-items: center;
      justify-content: center;
      background: var(--bg-primary);
      border: 2px solid var(--border-light);
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

      &:hover {
        background: linear-gradient(135deg, var(--primary-color), var(--primary-light));
        color: white;
        transform: translateY(-2px) scale(1.05);
        box-shadow: 0 8px 20px rgba(56, 158, 13, 0.3);
        border-color: var(--primary-color);
      }

      &:active {
        transform: translateY(-1px) scale(1.02);
      }

      .badge {
        position: absolute;
        top: -6px;
        right: -6px;
        background: linear-gradient(135deg, var(--error-color), #ff8a80);
        color: white;
        font-size: 10px;
        min-width: 20px;
        height: 20px;
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-weight: 600;
        padding: 0 6px;
        box-shadow: 0 2px 8px rgba(255, 107, 107, 0.3);
        animation: pulse 2s infinite;
      }
    }

    .notification-action {
      &.has-notifications {
        .badge {
          animation: bounce 1s infinite;
        }
      }
    }

    /* 更紧凑的通知下拉菜单 */
    .notification-dropdown {
      position: absolute;
      top: calc(100% + 18px);
      right: 0;
      width: 340px;
      background: #ffffff;
      border-radius: 14px;
      box-shadow:
        0 25px 50px rgba(76, 175, 80, 0.15),
        0 10px 30px rgba(0, 0, 0, 0.1),
        0 0 0 1px rgba(76, 175, 80, 0.1);
      z-index: 1000;
      overflow: hidden;
      border: 3px solid #c8e6c9;

      &::before {
        content: '';
        position: absolute;
        top: -10px;
        right: 18px;
        width: 20px;
        height: 20px;
        background: #ffffff;
        border: 3px solid #c8e6c9;
        border-bottom: none;
        border-right: none;
        transform: rotate(45deg);
        z-index: -1;
      }

      .dropdown-header {
        padding: 18px 20px 14px;
        border-bottom: 2px solid #e0f2e1;
        display: flex;
        align-items: center;
        justify-content: space-between;
        background: linear-gradient(135deg, #f1f8e9 0%, #e8f5e8 100%);
        position: relative;

        h3 {
          font-size: 18px;
          font-weight: 800;
          color: #1f2937;
          margin: 0;
          display: flex;
          align-items: center;
          gap: 10px;

          &::before {
            content: '🔔';
            font-size: 20px;
            filter: drop-shadow(0 2px 4px rgba(56, 158, 13, 0.3));
          }
        }

        span {
          font-size: 13px;
          color: #ffffff;
          cursor: pointer;
          font-weight: 700;
          padding: 8px 16px;
          border-radius: 10px;
          transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
          background: linear-gradient(135deg, #389e0d 0%, #52c41a 100%);
          border: none;
          box-shadow: 0 4px 12px rgba(56, 158, 13, 0.3);

          &:hover {
            background: linear-gradient(135deg, #237804 0%, #389e0d 100%);
            transform: translateY(-2px);
            box-shadow: 0 8px 20px rgba(56, 158, 13, 0.4);
          }

          &:active {
            transform: translateY(-1px);
          }
        }
      }

      .dropdown-content {
        max-height: 400px;
        overflow-y: auto;

        /* 自定义滚动条 */
        &::-webkit-scrollbar {
          width: 6px;
        }

        &::-webkit-scrollbar-track {
          background: var(--bg-secondary);
        }

        &::-webkit-scrollbar-thumb {
          background: var(--border-color);
          border-radius: 3px;
        }

        .notification-item {
          padding: 14px 18px;
          display: flex;
          gap: 14px;
          border-bottom: 1px solid #f1f8e9;
          transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
          cursor: pointer;
          position: relative;
          background: #ffffff;

          &:hover {
            background: linear-gradient(135deg, #f6ffed 0%, #f0f9f4 100%);
            transform: translateX(8px);
            box-shadow: 0 4px 12px rgba(56, 158, 13, 0.1);

            .item-icon {
              transform: scale(1.15) rotate(5deg);
              box-shadow: 0 8px 20px rgba(56, 158, 13, 0.25);
            }
          }

          &.unread {
            background: linear-gradient(135deg, #f6ffed 0%, #e8f5e8 100%);
            border-left: 5px solid #389e0d;

            &::before {
              content: '';
              position: absolute;
              top: 50%;
              right: 24px;
              transform: translateY(-50%);
              width: 12px;
              height: 12px;
              background: linear-gradient(135deg, #389e0d 0%, #52c41a 100%);
              border-radius: 50%;
              box-shadow:
                0 0 0 4px rgba(56, 158, 13, 0.2),
                0 2px 8px rgba(56, 158, 13, 0.3);
              animation: pulse 2s infinite;
            }

            .item-content p {
              font-weight: 700;
              color: #1f2937;
            }
          }

          &:last-child {
            border-bottom: none;
          }

          .item-icon {
            width: 40px;
            height: 40px;
            border-radius: 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            flex-shrink: 0;
            font-size: 18px;
            position: relative;
            transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
            box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);

            &.comment {
              background: linear-gradient(135deg, #1890ff 0%, #40a9ff 100%);
              color: white;
              box-shadow: 0 6px 16px rgba(24, 144, 255, 0.3);
            }

            &.user {
              background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
              color: white;
              box-shadow: 0 6px 16px rgba(82, 196, 26, 0.3);
            }

            &.report {
              background: linear-gradient(135deg, #fa8c16 0%, #ffa940 100%);
              color: white;
              box-shadow: 0 6px 16px rgba(250, 140, 22, 0.3);
            }

            &.security {
              background: linear-gradient(135deg, #ff4d4f 0%, #ff7875 100%);
              color: white;
              box-shadow: 0 6px 16px rgba(255, 77, 79, 0.3);
            }

            &.system {
              background: linear-gradient(135deg, #722ed1 0%, #9254de 100%);
              color: white;
              box-shadow: 0 6px 16px rgba(114, 46, 209, 0.3);
            }
          }

          .item-content {
            flex: 1;
            min-width: 0;

            p {
              font-size: 14px;
              color: #374151;
              margin-bottom: 8px;
              line-height: 1.5;
              overflow: hidden;
              text-overflow: ellipsis;
              display: -webkit-box;
              -webkit-line-clamp: 2;
              -webkit-box-orient: vertical;
              font-weight: 500;
            }

            .time {
              font-size: 12px;
              color: #6b7280;
              font-weight: 600;
              background: #f3f4f6;
              padding: 3px 10px;
              border-radius: 6px;
              display: inline-block;
            }
          }
        }
      }

      .dropdown-footer {
        padding: 14px 18px;
        border-top: 2px solid #e0f2e1;
        text-align: center;
        background: linear-gradient(135deg, #f1f8e9 0%, #e8f5e8 100%);

        a {
          color: #ffffff;
          text-decoration: none;
          font-size: 14px;
          font-weight: 700;
          padding: 10px 24px;
          border-radius: 10px;
          display: inline-block;
          transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
          background: linear-gradient(135deg, #389e0d 0%, #52c41a 100%);
          box-shadow: 0 4px 12px rgba(56, 158, 13, 0.3);

          &:hover {
            background: linear-gradient(135deg, #237804 0%, #389e0d 100%);
            transform: translateY(-3px);
            box-shadow: 0 8px 20px rgba(56, 158, 13, 0.4);
          }

          &:active {
            transform: translateY(-1px);
          }
        }
      }
    }

    /* 用户信息样式 */
    .user-info {
      display: flex;
      align-items: center;
      gap: 12px;
      cursor: pointer;
      position: relative;
      padding: 8px 16px;
      border-radius: var(--radius-lg);
      background: var(--bg-primary);
      border: 1px solid var(--border-color);
      transition: all 0.3s ease;

      &:hover {
        background: var(--bg-secondary);
        transform: translateY(-1px);
        box-shadow: var(--shadow-md);
        border-color: var(--primary-color);
      }

      .avatar {
        position: relative;
        width: 36px;
        height: 36px;
        border-radius: 50%;
        overflow: hidden;
        border: 2px solid var(--border-color);
        background: linear-gradient(135deg, var(--primary-color), var(--primary-light));

        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }

        .status-dot {
          position: absolute;
          bottom: 0;
          right: 0;
          width: 10px;
          height: 10px;
          background: var(--success-color);
          border-radius: 50%;
          border: 2px solid white;
          box-shadow: 0 0 0 1px rgba(82, 196, 26, 0.3);
        }
      }

      .user-details {
        display: flex;
        flex-direction: column;
        min-width: 0;

        .user-name {
          font-weight: 600;
          color: var(--text-primary);
          font-size: 15px;
          margin-bottom: 2px;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .user-role {
          font-size: 12px;
          color: var(--text-secondary);
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }
      }

      .dropdown-arrow {
        color: var(--text-secondary);
        font-size: 12px;
        transition: transform 0.3s ease;

        &.rotated {
          transform: rotate(180deg);
        }
      }

      /* 舒适绿色主题用户下拉菜单 */
      .user-dropdown {
        position: absolute;
        top: calc(100% + 18px);
        right: 0;
        width: 320px;
        background: #ffffff;
        border-radius: 16px;
        box-shadow:
          0 25px 50px rgba(76, 175, 80, 0.15),
          0 10px 30px rgba(0, 0, 0, 0.1),
          0 0 0 1px rgba(76, 175, 80, 0.1);
        z-index: 1000;
        overflow: hidden;
        border: 3px solid #c8e6c9;

        &::before {
          content: '';
          position: absolute;
          top: -10px;
          right: 20px;
          width: 20px;
          height: 20px;
          background: #ffffff;
          border: 3px solid #c8e6c9;
          border-bottom: none;
          border-right: none;
          transform: rotate(45deg);
          z-index: -1;
        }

        .user-profile {
          padding: 24px;
          display: flex;
          gap: 20px;
          border-bottom: 2px solid #e0f2e1;
          background: linear-gradient(135deg, #f1f8e9 0%, #e8f5e8 100%);
          position: relative;

          &::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            height: 4px;
            background: linear-gradient(90deg, #389e0d 0%, #52c41a 50%, #73d13d 100%);
          }

          .avatar-large {
            position: relative;
            width: 64px;
            height: 64px;
            border-radius: 50%;
            overflow: hidden;
            border: 3px solid #d4edda;
            background: linear-gradient(135deg, #389e0d, #52c41a);
            box-shadow: 0 8px 20px rgba(56, 158, 13, 0.3);

            img {
              width: 100%;
              height: 100%;
              object-fit: cover;
            }

            .status-indicator {
              position: absolute;
              bottom: 4px;
              right: 4px;
              background: linear-gradient(135deg, #52c41a 0%, #73d13d 100%);
              color: white;
              font-size: 10px;
              padding: 3px 8px;
              border-radius: 10px;
              font-weight: 700;
              box-shadow: 0 2px 8px rgba(82, 196, 26, 0.4);
              border: 2px solid white;

              .status-text {
                font-size: 10px;
              }
            }
          }

          .user-info-dropdown {
            flex: 1;
            display: flex;
            flex-direction: column;
            justify-content: center;
            gap: 6px;

            h3 {
              font-size: 18px;
              font-weight: 800;
              color: #1f2937;
              margin: 0;
              background: linear-gradient(135deg, #389e0d 0%, #52c41a 100%);
              -webkit-background-clip: text;
              -webkit-text-fill-color: transparent;
              background-clip: text;
            }

            .role {
              font-size: 13px;
              color: #ffffff;
              font-weight: 700;
              background: linear-gradient(135deg, #389e0d 0%, #52c41a 100%);
              padding: 4px 12px;
              border-radius: 10px;
              display: inline-block;
              width: fit-content;
              box-shadow: 0 2px 8px rgba(56, 158, 13, 0.3);
            }

            .email {
              font-size: 12px;
              color: #6b7280;
              font-weight: 600;
              background: #f3f4f6;
              padding: 3px 10px;
              border-radius: 6px;
              display: inline-block;
              width: fit-content;
            }

            .last-login {
              font-size: 11px;
              color: #9ca3af;
              margin-top: 4px;
              font-weight: 500;
            }
          }
        }

        .dropdown-divider {
          height: 1px;
          background: var(--border-color);
          margin: 0;
        }

        .dropdown-section {
          padding: 16px 0;

          h4 {
            font-size: 12px;
            font-weight: 800;
            color: #6b7280;
            text-transform: uppercase;
            letter-spacing: 1px;
            margin: 0 20px 12px;
            position: relative;

            &::after {
              content: '';
              position: absolute;
              bottom: -6px;
              left: 0;
              width: 30px;
              height: 2px;
              background: linear-gradient(90deg, #389e0d 0%, #52c41a 100%);
              border-radius: 1px;
            }
          }
        }

        .dropdown-item {
          padding: 12px 20px;
          display: flex;
          align-items: center;
          gap: 16px;
          color: #374151;
          text-decoration: none;
          font-size: 14px;
          transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
          position: relative;
          margin: 0 6px;
          border-radius: 10px;

          &:hover {
            background: linear-gradient(135deg, #f6ffed 0%, #e8f5e8 100%);
            transform: translateX(8px);
            box-shadow: 0 4px 12px rgba(56, 158, 13, 0.15);

            i:first-child {
              color: #389e0d;
              transform: scale(1.2) rotate(10deg);
            }
          }

          i:first-child {
            width: 20px;
            height: 20px;
            display: flex;
            align-items: center;
            justify-content: center;
            color: #6b7280;
            font-size: 16px;
            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
            background: #f3f4f6;
            border-radius: 6px;
          }

          span {
            flex: 1;
            font-weight: 600;
          }

          i:last-child {
            color: #9ca3af;
            font-size: 14px;
            opacity: 0;
            transform: translateX(-12px);
            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
          }

          &:hover i:last-child {
            opacity: 1;
            transform: translateX(0);
            color: #389e0d;
          }
        }

        .logout {
          color: #dc2626 !important;
          border-top: 2px solid #fee2e2;
          margin: 16px 8px 8px;
          background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);

          &:hover {
            background: linear-gradient(135deg, #fecaca 0%, #fca5a5 100%) !important;
            transform: translateX(8px);
            box-shadow: 0 4px 12px rgba(220, 38, 38, 0.2);

            i:first-child {
              color: #dc2626 !important;
              background: #fee2e2 !important;
              transform: scale(1.2) rotate(-10deg) !important;
            }
          }

          i:first-child {
            background: #fee2e2 !important;
            color: #dc2626 !important;
          }

          span {
            font-weight: 700 !important;
          }
        }
      }
    }
  }
}

/* 精美动画定义 */
@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 0 0 4px rgba(56, 158, 13, 0.2);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 0 0 8px rgba(56, 158, 13, 0.1);
  }
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-4px);
  }
  60% {
    transform: translateY(-2px);
  }
}

@keyframes slideInRight {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

@keyframes slideInLeft {
  from {
    transform: translateX(-100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

@keyframes fadeInUp {
  from {
    transform: translateY(20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

/* Vue过渡动画 */
.logo-text-enter-active,
.logo-text-leave-active {
  transition: all 0.3s ease;
}

.logo-text-enter-from,
.logo-text-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

.dropdown-enter-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.dropdown-leave-active {
  transition: all 0.2s ease-in;
}

.dropdown-enter-from {
  opacity: 0;
  transform: translateY(-10px) scale(0.95);
}

.dropdown-leave-to {
  opacity: 0;
  transform: translateY(-5px) scale(0.98);
}

.page-enter-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.6, 1);
}

.page-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.page-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

/* 舒适绿色主题内容区域 */
.content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  overflow-x: hidden;
  background: linear-gradient(135deg, #fafffe 0%, #f0fff4 100%);
  position: relative;
  width: 100%;
  box-sizing: border-box;

  /* 自定义滚动条 */
  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-track {
    background: transparent;
  }

  &::-webkit-scrollbar-thumb {
    background: rgba(82, 196, 26, 0.2);
    border-radius: 3px;

    &:hover {
      background: rgba(82, 196, 26, 0.3);
    }
  }
}

/* 页脚样式 */
.footer {
  padding: 24px 32px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-top: 1px solid var(--border-color);
  color: var(--text-secondary);
  font-size: 14px;

  .footer-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    max-width: 1200px;
    margin: 0 auto;

    .footer-left {
      flex: 1;
      text-align: left;
      font-weight: 500;
    }

    .footer-right {
      display: flex;
      gap: 32px;

      a {
        color: var(--text-secondary);
        text-decoration: none;
        font-weight: 500;
        padding: 8px 16px;
        border-radius: var(--radius-md);
        transition: all 0.3s ease;

        &:hover {
          color: var(--primary-color);
          background: rgba(102, 126, 234, 0.1);
          transform: translateY(-2px);
        }
      }
    }
  }
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .header-search {
    max-width: 360px;
  }

  .notification-dropdown,
  .user-dropdown {
    width: 340px;
  }
}

@media (max-width: 1024px) {
  .sidebar {
    transform: translateX(-280px);
    box-shadow: 0 0 50px rgba(0, 0, 0, 0.3);

    &-collapsed {
      transform: translateX(0);
    }
  }

  .sidebar-overlay {
    opacity: 1;
    visibility: visible;
  }

  .main-content {
    margin-left: 0;
  }

  .header {
    .sidebar-toggle-mobile {
      display: flex;
    }

    .header-title h1 {
      font-size: 20px;
    }

    .header-search {
      max-width: 280px;
      margin: 0 16px;
    }
  }

  .notification-dropdown,
  .user-dropdown {
    right: -40px;
    width: 320px;
  }
}

@media (max-width: 768px) {
  .header {
    padding: 0 20px;
    height: 70px;

    .header-left {
      gap: 16px;

      .header-title {
        .subtitle {
          display: none;
        }
      }
    }

    .header-search {
      display: none;
    }

    .header-right {
      gap: 12px;

      .quick-actions {
        display: none;
      }
    }
  }

  .content {
    padding: 20px;
  }

  .footer {
    padding: 20px;

    .footer-content {
      flex-direction: column;
      gap: 16px;
      text-align: center;

      .footer-left,
      .footer-right {
        text-align: center;
      }

      .footer-right {
        gap: 20px;
      }
    }
  }

  .notification-dropdown,
  .user-dropdown {
    width: calc(100vw - 40px);
    right: -20px;
    left: 20px;
  }

  .user-card {
    margin: 16px;
    padding: 16px;
  }

  .sidebar-menu {
    padding: 0 12px;
  }
}

@media (max-width: 480px) {
  .header {
    padding: 0 16px;

    .header-title h1 {
      font-size: 18px;
    }
  }

  .content {
    padding: 16px;
  }

  .sidebar {
    width: 100%;
    transform: translateX(-100%);

    &-collapsed {
      transform: translateX(0);
    }
  }

  .notification-dropdown,
  .user-dropdown {
    width: calc(100vw - 32px);
    right: -16px;
    left: 16px;
  }
}

/* 暗色主题响应式调整 */
.dark-mode {
  .sidebar {
    background: linear-gradient(180deg,
      rgba(26, 32, 44, 0.95) 0%,
      rgba(45, 55, 72, 0.9) 100%
    );
  }

  .header {
    background: rgba(26, 32, 44, 0.95);
  }

  .footer {
    background: rgba(26, 32, 44, 0.95);
  }
}
</style>