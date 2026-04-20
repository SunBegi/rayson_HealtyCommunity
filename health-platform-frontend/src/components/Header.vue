<template>
  <header
      class="app-header"
      :class="{
      'scrolled-header': scrolled,
      'hidden-header': isHeaderHidden,
      'mobile-hide': shouldHideHeaderOnMobile,
    }"
  >
    <div class="header-content">
      <!-- Logo和标题组合 -->
      <div class="brand-group">
        <router-link to="/" class="logo-link">
          <img :src="logoImg" alt="智慧健康社区" class="logo">
        </router-link>
        <h1 class="site-title" >
          {{ systemName }}
          <span class="site-title-en">{{ systemNameEn }}</span>
        </h1>
      </div>

      <!-- 导航菜单区域（移动端通过 CSS 隐藏） -->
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

          <el-dropdown trigger="hover" class="sub-menu-dropdown">
            <div class="dropdown-nav-item" :class="{ 'nav-active': isActive('/map') || isActive('/weather') }">
              智享生活
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="navigateTo('/map')" class="dropdown-item-custom">
                  <div class="dropdown-link">
                    <el-icon><MapLocation /></el-icon>
                    <span>键寻地图</span>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item @click="navigateTo('/weather')" class="dropdown-item-custom">
                  <div class="dropdown-link">
                    <el-icon><Sunny /></el-icon>
                    <span>天气预报</span>
                  </div>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          
          <el-dropdown trigger="hover" class="sub-menu-dropdown">
            <div class="dropdown-nav-item" :class="{ 'nav-active': isActive('/feedback') || isActive('/about') }">
              更多服务
              <el-icon class="dropdown-arrow"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="navigateTo('/feedback')" class="dropdown-item-custom">
                  <div class="dropdown-link">
                    <el-icon><EditPen /></el-icon>
                    <span>用户反馈</span>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item @click="navigateTo('/about')" class="dropdown-item-custom">
                  <div class="dropdown-link">
                    <el-icon><InfoFilled /></el-icon>
                    <span>关于我们</span>
                  </div>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>


        </nav>

        <nav class="mobile-nav" v-else>
          <el-drawer
            v-model="mobileMenuVisible"
            direction="rtl"
            size="280px"
            :with-header="true"
            :modal="true"
            :append-to-body="true"
            class="mobile-menu-drawer"
          >
            <template #header>
              <div class="mobile-drawer-header">
                <div class="drawer-header-brand">
                  <img :src="logoImg" alt="" class="drawer-logo" />
                  <div class="drawer-header-text">
                    <span class="drawer-title">智慧健康社区</span>
                    <span class="drawer-subtitle">菜单</span>
                  </div>
                </div>
              </div>
            </template>
            <div class="mobile-menu-content">
              <div v-if="isLoggedIn" class="mobile-menu-section">
                <div class="mobile-menu-section-title">我的</div>
                <div class="mobile-menu-item mobile-menu-sub-item" @click="mobileMenuVisible = false; handleUserCommand('profile')">
                  <el-icon><User /></el-icon>
                  <span>个人中心</span>
                </div>
                <div class="mobile-menu-item mobile-menu-sub-item" @click="mobileMenuVisible = false; viewCommunityProfile()">
                  <el-icon><UserFilled /></el-icon>
                  <span>社区主页</span>
                </div>
                <div class="mobile-menu-item mobile-menu-sub-item" @click="mobileMenuVisible = false; handleUserCommand('health')">
                  <el-icon><DataAnalysis /></el-icon>
                  <span>我的健康</span>
                </div>
                <router-link to="/directMessage" class="mobile-menu-item mobile-menu-sub-item" :class="{ 'mobile-menu-active': isActive('/directMessage') }" @click="mobileMenuVisible = false">
                  <el-icon><Message /></el-icon>
                  <span>消息中心</span>
                </router-link>
                <div class="mobile-menu-item mobile-menu-sub-item mobile-menu-logout" @click="mobileMenuVisible = false; handleUserCommand('logout')">
                  <el-icon><SwitchButton /></el-icon>
                  <span>退出登录</span>
                </div>
              </div>
              <router-link to="/" class="mobile-menu-item" :class="{ 'mobile-menu-active': isActive('/') }" @click="mobileMenuVisible = false">
                <el-icon><HomeFilled /></el-icon>
                <span>首页</span>
              </router-link>
              <router-link to="/healthKnowledge" class="mobile-menu-item" :class="{ 'mobile-menu-active': isActive('/healthKnowledge') }" @click="mobileMenuVisible = false">
                <el-icon><Reading /></el-icon>
                <span>健康科普</span>
              </router-link>
              <router-link to="/community" class="mobile-menu-item" :class="{ 'mobile-menu-active': isActive('/community') }" @click="mobileMenuVisible = false">
                <el-icon><ChatLineRound /></el-icon>
                <span>社区动态</span>
              </router-link>
              <router-link to="/mealPlanner" class="mobile-menu-item" :class="{ 'mobile-menu-active': isActive('/mealPlanner') }" @click="mobileMenuVisible = false">
                <el-icon><Food /></el-icon>
                <span>膳食计划</span>
              </router-link>
              <router-link to="/foodAnalyzer" class="mobile-menu-item" :class="{ 'mobile-menu-active': isActive('/foodAnalyzer') }" @click="mobileMenuVisible = false">
                <el-icon><DataAnalysis /></el-icon>
                <span>营养分析</span>
              </router-link>
              <router-link to="/healthChat" class="mobile-menu-item" :class="{ 'mobile-menu-active': isActive('/healthChat') }" @click="mobileMenuVisible = false">
                <el-icon><ChatDotRound /></el-icon>
                <span>在线问答</span>
              </router-link>
              <div class="mobile-menu-section">
                <div class="mobile-menu-section-title">智享生活</div>
                <router-link to="/map" class="mobile-menu-item mobile-menu-sub-item" :class="{ 'mobile-menu-active': isActive('/map') }" @click="mobileMenuVisible = false">
                  <el-icon><MapLocation /></el-icon>
                  <span>键寻地图</span>
                </router-link>
                <router-link to="/weather" class="mobile-menu-item mobile-menu-sub-item" :class="{ 'mobile-menu-active': isActive('/weather') }" @click="mobileMenuVisible = false">
                  <el-icon><Sunny /></el-icon>
                  <span>天气预报</span>
                </router-link>
              </div>
              <div class="mobile-menu-section">
                <div class="mobile-menu-section-title">更多服务</div>
                <router-link to="/feedback" class="mobile-menu-item mobile-menu-sub-item" :class="{ 'mobile-menu-active': isActive('/feedback') }" @click="mobileMenuVisible = false">
                  <el-icon><EditPen /></el-icon>
                  <span>用户反馈</span>
                </router-link>
                <router-link to="/about" class="mobile-menu-item mobile-menu-sub-item" :class="{ 'mobile-menu-active': isActive('/about') }" @click="mobileMenuVisible = false">
                  <el-icon><InfoFilled /></el-icon>
                  <span>关于我们</span>
                </router-link>
              </div>
            </div>
          </el-drawer>
          <div class="mobile-menu-btn" style="visibility:hidden;pointer-events:none"><el-icon><Menu /></el-icon></div>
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
          <!-- 移动端仅显示登录，隐藏注册 -->
          <el-button
              v-if="!isMobile"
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
              <img :src="userInfo?.avatar ? getFileUrl(userInfo.avatar) : user" alt="用户头像">
              <span class="ml-2 d-none d-md-inline">个人中心</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item command="community">
                  <el-icon><UserFilled /></el-icon>
                  社区主页
                </el-dropdown-item>
                <el-dropdown-item command="health">
                  <el-icon><DataAnalysis /></el-icon>
                  我的健康
                </el-dropdown-item>
                <el-dropdown-item command="messages">
                  <el-icon><Message /></el-icon>
                  消息中心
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

</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { 
  Message, Menu, ArrowDown, User, DataAnalysis, SwitchButton,
  HomeFilled, Reading, ChatLineRound, Food, ChatDotRound, EditPen, InfoFilled, UserFilled, Sunny, MapLocation
} from '@element-plus/icons-vue';
import user from '@/assets/userPanel.png';
import logoImg from '@/assets/picture/logo/logo.png';
import NotificationComponent from '../views/notification.vue';
import { useUserStore } from '@/stores/userStore';
import { getFileUrl } from '@/utils/filePath.js';
import { openLoginDialog } from '@/utils/authDialog';
import wsManager from '@/utils/websocket.js';
import request from '@/utils/axios.js';
import { emitter } from '@/utils/eventBus';

// pinia
const userStore = useUserStore();
const userInfo = computed(() => userStore.userInfo);
// 获取路由实例
const router = useRouter();
const route = useRoute();

// 数据状态
const scrolled = ref(false);
const isLoggedIn = computed(() => !!userStore.token);
const notificationCount = ref(0);
const isMobile = ref(false);
// 移动端完全隐藏顶部导航栏（无论是否登录，菜单并入底部导航）
const shouldHideHeaderOnMobile = computed(() => isMobile.value);
const isHeaderHidden = ref(false); // 社区页面导航隐藏状态
const mobileMenuVisible = ref(false); // 移动端菜单显示状态
const systemName = ref('智慧健康社区');
const systemNameEn = ref('Smart Health Community');


// 判断当前路由是否匹配
const isActive = (path) => {
  const currentPath = route.path;
  
  // 对于首页路径 '/'，需要精确匹配，不能匹配其他路径
  if (path === '/') {
    return currentPath === '/' || currentPath === '';
  }
  
  // 对于其他路径，使用精确匹配
  // 注意：不使用 startsWith，避免子路径误匹配
  return currentPath === path;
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
// 导航方法（已改为使用弹窗，保留方法避免其他地方调用报错）
const toLogin = () => showLoginDialog();
const toRegister = () => showRegisterDialog();

// 显示登录弹窗
const showLoginDialog = () => {
  openLoginDialog({ tab: 'login' });
};

// 显示注册弹窗
const showRegisterDialog = () => {
  openLoginDialog({ tab: 'register' });
};

// 处理移动端菜单点击
const handleMobileMenuClick = (command) => {
  router.push(command);
};

const handleOpenMobileDrawer = () => { mobileMenuVisible.value = true; };

// 处理用户下拉菜单命令
const handleUserCommand = async (command) => {
  switch (command) {
    case 'profile':
      viewAuthor();
      break;
    case 'community':
      viewCommunityProfile();
      break;
    case 'health':
      handleHealthManagementClick();
      break;
    case 'messages':
      router.push('/directMessage');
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

// 跳转到社区主页
const viewCommunityProfile = () => {
  // 检查登录状态
  const token = sessionStorage.getItem('token');
  if (token) {
    // 获取当前用户ID
    const userInfo = userStore.userInfo;
    if (userInfo && userInfo.id) {
      // 跳转到当前用户的社区主页
      router.push({
        path: `/community/author/${userInfo.id}`,
        query: { from: 'header' }
      });
    } else {
      // 如果userStore中没有用户信息，尝试从sessionStorage获取
      try {
        const storedUserInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
        if (storedUserInfo && storedUserInfo.id) {
          router.push({
            path: `/community/author/${storedUserInfo.id}`,
            query: { from: 'header' }
          });
        } else {
          ElMessage.warning('无法获取用户信息，请重新登录');
          toLogin();
        }
      } catch (error) {
        ElMessage.warning('无法获取用户信息，请重新登录');
        toLogin();
      }
    }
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
        '您还未登录，需要登录后才能使用健康管理功能。是否立即登录？',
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
      showLoginDialog();
    } catch {
      // 用户点击取消，不做任何操作
    }
  }
};

// 导航到指定路径
const navigateTo = (path) => {
  // 检查是否为健寻地图路径
  if (path === '/map') {
    // 检查登录状态
    const token = sessionStorage.getItem('token');
    if (!token) {
      // 未登录，显示提示
      ElMessage.warning('该功能需要登录后才能使用，请先登录');
      return;
    }
  }
  router.push(path);
};

// ========== 通知检测逻辑（全局） ==========
// 记录已处理过的警告和封禁通知ID，避免重复提示
const processedNotificationIds = ref(new Set())

// 从 sessionStorage 加载已处理的通知ID
const loadProcessedNotifications = () => {
  try {
    const saved = sessionStorage.getItem('processedNotificationIds')
    if (saved) {
      const ids = JSON.parse(saved)
      processedNotificationIds.value = new Set(ids)
    }
  } catch (error) {
    console.error('加载已处理通知记录失败:', error)
  }
}

// 保存已处理的通知ID到 sessionStorage
const saveProcessedNotifications = () => {
  try {
    sessionStorage.setItem('processedNotificationIds', JSON.stringify(Array.from(processedNotificationIds.value)))
  } catch (error) {
    console.error('保存已处理通知记录失败:', error)
  }
}

// 标记通知为已处理
const markNotificationAsProcessed = (notificationId, isBanNotification = false) => {
  if (notificationId) {
    const id = isBanNotification ? `ban_${notificationId}` : notificationId
    processedNotificationIds.value.add(id)
    saveProcessedNotifications()
  }
}

// 检查通知是否已处理
const isNotificationProcessed = (notificationId, isBanNotification = false) => {
  if (!notificationId) return false
  if (isBanNotification) {
    return processedNotificationIds.value.has(`ban_${notificationId}`) || 
           processedNotificationIds.value.has(notificationId)
  }
  return processedNotificationIds.value.has(notificationId)
}

// 清除封禁相关的处理记录（解封后调用）
const clearBanNotificationRecords = () => {
  const idsToRemove = []
  processedNotificationIds.value.forEach(id => {
    if (typeof id === 'string' && id.startsWith('ban_')) {
      idsToRemove.push(id)
    }
  })
  idsToRemove.forEach(id => processedNotificationIds.value.delete(id))
  saveProcessedNotifications()
}

// 检查用户当前的真实封禁状态
const checkUserBanStatus = async () => {
  try {
    const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}')
    if (!userInfo.id) {
      return false
    }
    
    const response = await request.get(`/api/user/${userInfo.id}`)
    if (response.code === '200' && response.data) {
      const isBanned = response.data.isBanned === true || response.data.isBanned === 'true'
      
      if (!isBanned) {
        clearBanNotificationRecords()
        const updatedUserInfo = { ...userInfo, isBanned: false, banUntil: null, banReason: null }
        sessionStorage.setItem('userInfo', JSON.stringify(updatedUserInfo))
      } else {
        const updatedUserInfo = { 
          ...userInfo, 
          isBanned: true,
          banUntil: response.data.banUntil || null,
          banReason: response.data.banReason || null
        }
        sessionStorage.setItem('userInfo', JSON.stringify(updatedUserInfo))
      }
      
      return isBanned
    }
    return false
  } catch (error) {
    console.error('检查用户封禁状态失败:', error)
    return false
  }
}

// 处理警告通知
const handleWarningNotification = (notification, notificationId) => {
  try {
    const eventData = notification.eventData || {}
    const title = eventData.title || notification.title || '违规行为警告'
    const message = eventData.message || eventData.content || notification.content || '检测到您的账号存在违规行为'
    
    ElMessageBox.alert(
      `${title}\n\n${message}\n\n请遵守社区规范，避免账号被封禁。`,
      '违规行为警告',
      {
        confirmButtonText: '我知道了',
        type: 'warning',
        center: true,
        dangerouslyUseHTMLString: false,
        closeOnClickModal: false,
        closeOnPressEscape: false,
        callback: () => {
          markNotificationAsProcessed(notificationId, false)
        }
      }
    )
  } catch (error) {
    console.error('处理警告通知失败:', error)
  }
}

// 处理封禁通知（带60秒倒计时）
const handleBanNotification = (notification, notificationId) => {
  try {
    const eventData = notification.eventData || {}
    const title = eventData.title || notification.title || '账号已被封禁'
    const message = eventData.message || eventData.content || notification.content || '您的账号因违规行为已被封禁'
    const banDays = eventData.banDays || 0
    const banReason = eventData.banReason || ''
    
    let countdown = 60
    let countdownTimer = null
    
    // 强制退出函数
    const forceLogout = () => {
      if (countdownTimer) {
        clearInterval(countdownTimer)
        countdownTimer = null
      }
      markNotificationAsProcessed(notificationId, true)
      sessionStorage.removeItem('token')
      sessionStorage.removeItem('userInfo')
      sessionStorage.removeItem('userId')
      sessionStorage.removeItem('processedNotificationIds')
      if (wsManager && wsManager.isConnected) {
        wsManager.close()
      }
      window.location.href = '/'
    }
    
    // 创建倒计时弹窗
    const messageContent = `${title}\n\n${message}${banReason ? '\n\n封禁理由：' + banReason : ''}\n\n<span id="ban-countdown" style="font-size: 18px; font-weight: bold; color: #dc2626;">${countdown}</span> 秒后自动退出登录\n\n如有疑问请联系客服：rayson_sun@foxmail.com`
    
    ElMessageBox.alert(
      messageContent,
      '账号已被封禁',
      {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '确认退出',
        type: 'error',
        center: true,
        closeOnClickModal: false,
        closeOnPressEscape: false,
        callback: () => {
          if (countdownTimer) {
            clearInterval(countdownTimer)
            countdownTimer = null
          }
          forceLogout()
        }
      }
    )
    
    // 等待DOM渲染后启动倒计时
    setTimeout(() => {
      // 启动倒计时
      countdownTimer = setInterval(() => {
        countdown--
        const countdownEl = document.getElementById('ban-countdown')
        if (countdownEl) {
          countdownEl.textContent = countdown
        }
        
        if (countdown <= 0) {
          clearInterval(countdownTimer)
          countdownTimer = null
          ElMessageBox.close()
          forceLogout()
        }
      }, 1000)
    }, 100)
    
    // 标记通知已处理
    markNotificationAsProcessed(notificationId, true)
  } catch (error) {
    console.error('处理封禁通知失败:', error)
    // 出错时也强制退出
    sessionStorage.removeItem('token')
    sessionStorage.removeItem('userInfo')
    sessionStorage.removeItem('userId')
    sessionStorage.removeItem('processedNotificationIds')
    if (wsManager && wsManager.isConnected) {
      wsManager.close()
    }
    window.location.href = '/'
  }
}

// 加载系统通知并检测警告/封禁通知
const loadAndCheckSystemNotifications = async () => {
  try {
    if (!isLoggedIn.value) {
      return
    }
    
    const response = await request.get('/api/notifications')
    if (response.code === '200') {
      const processed = response.data.map(notif => {
        notif.isRead = notif.read !== undefined ? notif.read : (notif.isRead ?? false)
        if (notif.eventData && typeof notif.eventData === 'string') {
          try { notif.eventData = JSON.parse(notif.eventData) } catch { notif.eventData = {} }
        }
        if (typeof notif.eventData !== 'object' || notif.eventData === null) notif.eventData = {}
        return notif
      })
      
      // 过滤系统通知
      const systemNotifications = processed.filter(n => {
        if (n.type === 'PASSWORD_RESET' || n.type === 'SYSTEM_NOTIFICATION') return true
        if (!n.senderId || n.senderId === null) return true
        if (n.type === 'LIKE' || n.type === 'COLLECT' || n.type === 'FOLLOW' || n.type === 'COMMENT' || n.type === 'DIRECT_MESSAGE') return false
        return false
      })
      
      // 先检查用户当前的真实封禁状态
      const isUserBanned = await checkUserBanStatus()
      
      if (!isUserBanned) {
        clearBanNotificationRecords()
      }
      
      // 检测封禁通知和警告通知
      systemNotifications.forEach(notif => {
        const notificationId = notif.id || notif.createdAt || `${notif.title}_${notif.createdAt}`
        
        const eventData = notif.eventData || {}
        const title = (eventData.title || notif.title || '').toString()
        const message = (eventData.message || eventData.content || notif.content || '').toString()
        
        const isBanNotification = (title.includes('已被封禁') || message.includes('已被封禁') ||
                                  title.includes('账号已被封禁') || message.includes('账号已被封禁') ||
                                  title.includes('永久封禁') || message.includes('永久封禁')) &&
                                  !title.includes('警告') && !message.includes('警告')
        
        // 处理封禁通知
        if (isBanNotification) {
          if (!isUserBanned) {
            markNotificationAsProcessed(notificationId, true)
            return
          }
          
          if (isNotificationProcessed(notificationId, true)) {
            return
          }
          
          handleBanNotification(notif, notificationId)
          return
        }
        
        // 处理警告通知
        const isWarningNotification = (title.includes('警告') || message.includes('警告') ||
                                      title.includes('提醒') || message.includes('提醒') ||
                                      title.includes('违规') || message.includes('违规')) &&
                                      !isBanNotification
        
        if (isWarningNotification) {
          if (isNotificationProcessed(notificationId, false)) {
            return
          }
          
          handleWarningNotification(notif, notificationId)
          return
        }
      })
    }
  } catch (error) {
    console.error('加载系统通知失败:', error)
  }
}

// WebSocket 收到系统通知的处理函数
const handleWsNotification = async (notif) => {
  try {
    if (!isLoggedIn.value) {
      return // 未登录时不处理通知
    }
    
    let n = { ...notif }
    if (typeof n.eventData === 'string') {
      try { n.eventData = JSON.parse(n.eventData) } catch { n.eventData = {} }
    }
    n.isRead = n.read !== undefined ? n.read : (n.isRead ?? false)

    const notificationId = n.id || n.createdAt || `${n.title}_${n.createdAt}`
    
    const eventData = n.eventData || {}
    const title = (eventData.title || n.title || '').toString()
    const message = (eventData.message || eventData.content || n.content || '').toString()
    
    const isBanNotification = (title.includes('已被封禁') || message.includes('已被封禁') ||
                              title.includes('账号已被封禁') || message.includes('账号已被封禁') ||
                              title.includes('永久封禁') || message.includes('永久封禁')) &&
                              !title.includes('警告') && !message.includes('警告')
    
    // 处理封禁通知
    if (isBanNotification) {
      const isUserBanned = await checkUserBanStatus()
      
      if (!isUserBanned) {
        markNotificationAsProcessed(notificationId, true)
        return
      }
      
      if (isNotificationProcessed(notificationId, true)) {
        return
      }
      
      handleBanNotification(n, notificationId)
      return
    }
    
    // 处理警告通知（由App.vue全局处理，这里直接跳过，避免重复显示）
    const isWarningNotification = (title.includes('警告') || message.includes('警告') ||
                                  title.includes('提醒') || message.includes('提醒') ||
                                  title.includes('违规') || message.includes('违规')) &&
                                  !isBanNotification
    
    if (isWarningNotification) {
      // 警告通知由App.vue全局处理，这里直接返回，不处理
      // 但继续添加到系统通知列表，让用户可以在通知中心查看
      // return 语句已移除，继续执行下面的逻辑
    }
    
    // 处理所有类型的通知 - 通过事件总线通知notification.vue
    // 包括：点赞、评论、收藏、关注、私信、系统通知、密码重置等
    const { emitter } = await import('@/utils/eventBus.js')
    emitter.emit('new-notification', n)
    // 增加通知计数（如果通知未读）
    if (!n.isRead && !n.read) {
      notificationCount.value++
    }
  } catch (error) {
    console.error('处理WebSocket通知失败:', error)
  }
}

// 处理通知计数更新
const handleNotificationCountUpdate = async (count) => {
  console.log('[Header] 收到通知计数更新:', count)
  let newCount = 0
  if (typeof count === 'number') {
    newCount = count
  } else if (count && typeof count === 'object' && typeof count.data === 'number') {
    newCount = count.data
  }
  notificationCount.value = newCount
  
  // 通过事件总线转发给notification.vue
  const { emitter } = await import('@/utils/eventBus.js')
  emitter.emit('notification-count-update', newCount)
}

// 获取通知计数
const fetchNotificationCount = async () => {
  try {
    if (!isLoggedIn.value) {
      return
    }
    
    const response = await request.get('/api/notifications')
    if (response.code === '200') {
      // 计算未读通知数量
      const unreadCount = (response.data || []).filter(n => {
        const isRead = n.read !== undefined ? n.read : (n.isRead ?? false)
        return !isRead
      }).length
      
      notificationCount.value = unreadCount
    }
  } catch (error) {
    console.error('获取通知计数失败:', error)
    // 静默失败，不影响其他功能
  }
}

// 加载系统配置
const loadSystemConfig = async () => {
  try {
    const response = await request.get('/api/system-config/system-name')
    if (response && (response.success || response.code === '200' || response.code === 200)) {
      if (response.data?.systemName) {
        systemName.value = response.data.systemName
      }
      if (response.data?.systemNameEn) {
        systemNameEn.value = response.data.systemNameEn
      }
    }
  } catch (error) {
    console.warn('加载系统配置失败:', error)
  }
}

// 生命周期钩子
onMounted(() => {
  emitter.on('open-mobile-drawer', handleOpenMobileDrawer);
  window.addEventListener('scroll', handleScroll);
  window.addEventListener('resize', handleResize);
  handleResize(); // 初始化调用
  handleScroll(); // 初始化滚动状态，确保页面加载时正确设置隐藏状态
  
  // 加载系统配置
  loadSystemConfig()
  
  // 加载已处理的通知记录
  loadProcessedNotifications()
  
  // 如果已登录，注册 WebSocket 通知监听器并加载系统通知
  if (isLoggedIn.value) {
    // 初始化 WebSocket 连接
    if (!wsManager.isConnected) {
      wsManager.init()
    }
    
    // 注册通知监听器
    wsManager.on('notification', handleWsNotification)
    
    // 注册通知计数更新监听器
    wsManager.on('countUpdate', handleNotificationCountUpdate)
    
    // 检查用户封禁状态（页面加载时检查一次）
    checkUserBanStatus()
    
    // 加载系统通知并检测警告/封禁通知（延迟一下，确保 WebSocket 连接建立）
    setTimeout(() => {
      loadAndCheckSystemNotifications()
      // 获取初始通知计数
      fetchNotificationCount()
    }, 1000)
  }
});

onUnmounted(() => {
  emitter.off('open-mobile-drawer', handleOpenMobileDrawer);
  window.removeEventListener('scroll', handleScroll);
  window.removeEventListener('resize', handleResize);
  
  // 移除 WebSocket 通知监听器
  if (isLoggedIn.value) {
    wsManager.off('notification', handleWsNotification)
    wsManager.off('countUpdate', handleNotificationCountUpdate)
  }
});

// 监听路由变化
watch(() => route.path, () => {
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
  padding: 2px 0;
  position: sticky; // 使用sticky定位，滚动时固定在顶部
  top: 0;
  z-index: 1000; // 设置为1000，确保覆盖页面内容但低于ElMessage（3000）和其他弹窗
  transition: all 0.3s ease;
  width: 100vw;
  max-width: 100vw;
  margin: 0;
  box-sizing: border-box;
  flex-shrink: 0;


  // 背景使用半透明，便于与页面背景融合
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  box-shadow: 0 2px 10px rgba(16, 185, 129, 0.08);
  // 底部渐变缓冲，与页面背景融合
  border-bottom: none;
  
  // 移动端：移除底部间距，只在边缘添加一点点虚化
  @media (max-width: 768px) {
    padding: 8px 0 0 0; // 移除底部padding，确保贴合页面内容
    margin-bottom: 0; // 移除底部margin
    background: rgba(255, 255, 255, 0.72);
    backdrop-filter: blur(12px);
    -webkit-backdrop-filter: blur(12px);
    
    // 只在左右边缘添加一点点虚化效果
    &::before {
      content: '';
      position: absolute;
      top: 0;
      bottom: 0;
      left: 0;
      right: 0;
      width: 100%;
      background: linear-gradient(to right,
        transparent 0%,
        rgba(255, 255, 255, 0.3) 2%,
        rgba(255, 255, 255, 0.95) 4%,
        rgba(255, 255, 255, 0.95) 96%,
        rgba(255, 255, 255, 0.3) 98%,
        transparent 100%
      );
      pointer-events: none;
      z-index: -1;
    }
    
    // 移除底部渐变遮罩，确保没有间距
    &::after {
      display: none;
    }
  }
  
  // PC端：移除底部渐变遮罩，确保与页面内容无间距
  @media (min-width: 769px) {
    // 移除底部渐变遮罩，去掉与页面内容的间距
    &::after {
      display: none;
    }
    
    // 左右边缘渐变缓冲（保留，但不影响底部间距）
    &::before {
      content: '';
      position: absolute;
      top: 0;
      bottom: 0;
      left: 0;
      right: 0;
      width: 100%;
      background: linear-gradient(to right,
        rgba(255, 255, 255, 0.98) 0%,
        rgba(255, 255, 255, 0.95) 2%,
        transparent 5%,
        transparent 95%,
        rgba(255, 255, 255, 0.95) 98%,
        rgba(255, 255, 255, 0.98) 100%
      );
      pointer-events: none;
      z-index: -1;
    }
  }

/*  &.scrolled-header {
    padding: 8px 0;
    background: linear-gradient(135deg, rgba(255, 255, 255, 0.98) 0%, rgba(236, 253, 245, 0.98) 100%);
    backdrop-filter: blur(15px);
    -webkit-backdrop-filter: blur(15px);
    box-shadow: 0 4px 16px rgba(16, 185, 129, 0.12);

    // 移动端：滚动时也移除底部间距
    @media (max-width: 768px) {
      padding: 8px 0 0 0;
      &::after {
        display: none;
      }
    }
    
    // PC端：滚动时也移除底部渐变遮罩
    @media (min-width: 769px) {
      &::after {
        display: none; // 移除底部渐变遮罩
      }
      
      &::before {
        background: linear-gradient(to right,
          rgba(255, 255, 255, 0.99) 0%,
          rgba(255, 255, 255, 0.97) 2%,
          transparent 5%,
          transparent 95%,
          rgba(255, 255, 255, 0.97) 98%,
          rgba(255, 255, 255, 0.99) 100%
        );
      }
    }
  }*/

  &.transparent-header {
    background-color: transparent;
    box-shadow: none;
    backdrop-filter: none;
    -webkit-backdrop-filter: none;
    
    &::after {
      display: none;
    }
  }

  // 社区页面隐藏效果
  &.hidden-header {
    transform: translateY(-100%);
    opacity: 0;
    pointer-events: none;
    transition: transform 0.3s ease, opacity 0.3s ease;
  }

  // 移动端完全隐藏顶部导航，菜单并入底部导航
  &.mobile-hide {
    @media (max-width: 768px) {
      height: 0 !important;
      min-height: 0 !important;
      padding: 0 !important;
      margin: 0 !important;
      overflow: hidden !important;
      border: none !important;
      box-shadow: none !important;
      background: transparent !important;
      pointer-events: none;
      &::before,
      &::after {
        display: none !important;
      }
    }
  }
}

.header-content {
  display: flex;
  align-items: center;
  max-width: 100%;
  margin: 0;
  padding: 0 24px; // 恢复左右padding，让内容有适当间距
  width: 100%;
  position: relative;
  box-sizing: border-box;
  
  // 移动端：宽度100%贴合，保留最小内边距
  @media (max-width: 768px) {
    max-width: 100%;
    width: 100%;
    padding: 0 16px; // 移动端保留最小内边距
    margin: 0;
    z-index: 1000; // 设置为1000，确保覆盖页面内容但低于ElMessage（3000）和其他弹窗
  }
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

// 二级菜单样式
.sub-menu-dropdown {
  display: inline-flex;
  align-items: center;
  border: none;
  outline: none;
  
  .dropdown-nav-item {
    display: flex;
    align-items: center;
    gap: 4px;
    cursor: pointer;
    position: relative;
    padding: 8px 0;
    font-weight: 500;
    font-size: 16px;
    color: #64748b;
    transition: all 0.2s ease;
    border: none;
    outline: none;
    background: none;
    
    &:focus {
      border: none;
      outline: none;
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
    
    &:hover {
      color: $primary-color;
      
      &::after {
        transform: scaleX(1);
      }
    }
    
    .dropdown-arrow {
      font-size: 12px;
      transition: transform 0.3s ease;
      color: inherit;
    }
    
    &:hover .dropdown-arrow {
      transform: rotate(180deg);
      color: $primary-color;
    }
    
    &.nav-active {
      color: $primary-color;
      
      &::after {
        transform: scaleX(1);
      }
      
      .dropdown-arrow {
        color: $primary-color;
      }
    }
  }
  
  :deep(.el-dropdown-menu) {
    margin-top: 12px;
    border-radius: 8px;
    box-shadow: 0 4px 16px rgba(16, 185, 129, 0.12);
    border: 1px solid rgba(16, 185, 129, 0.1);
    padding: 8px 0;
    min-width: 180px;
    background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
    backdrop-filter: blur(10px);
    -webkit-backdrop-filter: blur(10px);
  }
  
  :deep(.el-dropdown-menu__item) {
    border-radius: 8px;
    padding: 8px 20px;
    margin: 4px 8px;
    font-size: 16px;
    font-weight: 500;
    color: #64748b;
    transition: all 0.2s ease;
    border: none;
    outline: none;
    background: transparent;
    
    &:hover {
      background-color: rgba(16, 185, 129, 0.05);
      color: $primary-color;
      border: none;
      outline: none;
    }
    
    &:focus {
      background-color: rgba(16, 185, 129, 0.05);
      color: $primary-color;
      border: none;
      outline: none;
    }
  }
  
  .dropdown-link {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 10px 16px;
    color: #64748b !important;
    text-decoration: none !important;
    width: 100%;
    font-size: 16px;
    font-weight: 500;
    transition: all 0.2s ease;
    border: none !important;
    outline: none !important;
    background: none !important;
    
    &:link, &:visited, &:hover, &:active {
      color: #64748b !important;
      text-decoration: none !important;
      border: none !important;
      outline: none !important;
      background: none !important;
      font-size: 16px;
      font-weight: 500;
    }
    
    &:hover {
      color: $primary-color !important;
    }
    
    .el-icon {
      font-size: 16px;
      color: #94a3b8 !important;
      transition: color 0.2s ease;
    }
    
    &:hover .el-icon {
      color: $primary-color !important;
    }
  }
  
  // 重置所有链接样式
  a {
    &:link, &:visited, &:hover, &:active {
      color: #64748b !important;
      text-decoration: none !important;
      border: none !important;
      outline: none !important;
      background: none !important;
    }
  }
  
  // 重置router-link样式
  router-link {
    &:link, &:visited, &:hover, &:active {
      color: #64748b !important;
      text-decoration: none !important;
      border: none !important;
      outline: none !important;
      background: none !important;
    }
  }
  
  // 确保下拉菜单项没有默认样式
  :deep(.el-dropdown-menu__item) {
    &:link, &:visited, &:hover, &:active {
      color: #64748b !important;
      text-decoration: none !important;
      border: none !important;
      outline: none !important;
      background: none !important;
    }
  }
  
  // 自定义下拉菜单项样式
  .dropdown-item-custom {
    padding: 0 !important;
    margin: 4px 8px !important;
    border-radius: 8px !important;
    overflow: hidden !important;
    
    &:hover {
      background-color: rgba(16, 185, 129, 0.05) !important;
    }
    
    &:focus {
      background-color: rgba(16, 185, 129, 0.05) !important;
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
  position: relative;
  z-index: 1000; // 与导航栏保持一致，下拉菜单会通过Element Plus自动设置更高的z-index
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
    display: none !important; /* 移动端隐藏顶部导航，仅显示 logo + 登录/用户 */
    justify-content: flex-end;
    gap: 0;
  }

  .main-nav {
    display: none; // 移动端隐藏导航
  }

  .mobile-nav {
    display: flex; // 移动端显示菜单按钮
  }
}

// 移动端菜单样式 - 使用最大z-index确保在最顶层
.mobile-menu-drawer {
  // 使用最大z-index值（2147483647），确保drawer在所有页面内容之上
  // 这是CSS中允许的最大整数z-index值
  :deep(.el-drawer) {
    z-index: 2147483647 !important; // 使用最大z-index值，确保不被任何内容覆盖
    width: 280px !important; // 确保drawer宽度正确
    max-width: 85vw !important; // 移动端最大宽度不超过视口的85%
    position: fixed !important; // 使用fixed定位，确保不受父元素影响
  }
  
  :deep(.el-drawer__header) {
    margin-bottom: 0;
    padding: 0;
    border: none;
    position: sticky;
    top: 0;
    z-index: 1;
    flex-shrink: 0;
  }
  
  :deep(.el-drawer__header .mobile-drawer-header) {
    width: 100%;
  }
  
  .mobile-drawer-header {
    padding: 20px;
    background: linear-gradient(135deg, #0f172a 0%, #1e3a2f 50%, #0d2818 100%);
    color: #fff;
    border-radius: 0 0 16px 0;
  }
  
  .drawer-header-brand {
    display: flex;
    align-items: center;
    gap: 14px;
  }
  
  .drawer-logo {
    width: 44px;
    height: 44px;
    border-radius: 12px;
    border: 2px solid rgba(16, 185, 129, 0.4);
    object-fit: cover;
  }
  
  .drawer-header-text {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }
  
  .drawer-title {
    font-size: 18px;
    font-weight: 700;
    color: #fff;
    letter-spacing: 0.5px;
  }
  
  .drawer-subtitle {
    font-size: 13px;
    color: rgba(255, 255, 255, 0.7);
  }
  
  // 确保drawer遮罩层也有足够高的z-index
  :deep(.el-overlay) {
    z-index: 2147483646 !important; // 遮罩层略低于drawer本身，但仍然是最大值-1
    position: fixed !important;
    top: 0 !important;
    left: 0 !important;
    right: 0 !important;
    bottom: 0 !important;
  }
  
  // 确保drawer容器也在最顶层
  :deep(.el-drawer__wrapper) {
    z-index: 2147483647 !important;
    position: fixed !important;
  }
  
  // 确保drawer的所有子元素都在最顶层
  :deep(.el-drawer__body) {
    z-index: 2147483647 !important; // 使用最大z-index，确保body内容也在最顶层
    position: relative !important;
    padding: 0 !important; // 移除默认padding，使用自定义padding
    overflow-y: auto !important; // 允许内容滚动
    overflow-x: visible !important; // 确保横向不被裁剪
    -webkit-overflow-scrolling: touch; // iOS平滑滚动
    height: 100% !important; // 确保body占满高度
    min-height: 100% !important; // 确保最小高度
    display: block !important; // 确保显示
    visibility: visible !important; // 确保可见
    opacity: 1 !important; // 确保不透明
  }
  
  // 确保菜单内容区域正确显示
  :deep(.mobile-menu-content) {
    width: 100% !important;
    padding: 16px 0 !important;
    box-sizing: border-box !important;
    display: block !important; // 确保显示
    visibility: visible !important; // 确保可见
    opacity: 1 !important; // 确保不透明
    position: relative !important;
    z-index: 2147483647 !important; // 确保内容区域也在最顶层
    overflow: visible !important; // 确保不被裁剪
  }
  
  // 确保菜单项正确显示
  :deep(.mobile-menu-item) {
    width: 100% !important;
    box-sizing: border-box !important;
    display: flex !important; // 强制显示
    align-items: center !important;
    white-space: nowrap !important; // 防止文字换行
    visibility: visible !important; // 确保可见
    opacity: 1 !important; // 确保不透明
    position: relative !important;
    z-index: 2147483647 !important; // 确保菜单项也在最顶层
  }
  
  // 确保drawer内部所有元素都不被裁剪
  :deep(.el-drawer__body *) {
    position: relative !important;
    z-index: 2147483647 !important;
    visibility: visible !important;
    opacity: 1 !important;
  }
  
  // 确保drawer本身不被任何父元素裁剪
  :deep(.el-drawer) {
    overflow: visible !important;
  }
  
  :deep(.el-drawer__wrapper) {
    overflow: visible !important;
  }
}

.mobile-menu-content {
  padding: 12px 0 24px;
  background: linear-gradient(180deg, #f8fffe 0%, #ffffff 100%);
}

.mobile-menu-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 20px;
  margin: 0 12px 4px;
  color: #475569;
  text-decoration: none;
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 12px;
  border: none;
  
  .el-icon {
    font-size: 22px;
    width: 36px;
    height: 36px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 10px;
    background: rgba(16, 185, 129, 0.08);
    color: #10b981;
    transition: all 0.25s ease;
  }
  
  span {
    font-size: 15px;
    font-weight: 500;
  }
  
  &:hover {
    background: rgba(16, 185, 129, 0.08);
    color: #0f766e;
    transform: translateX(4px);
    
    .el-icon {
      background: rgba(16, 185, 129, 0.15);
    }
  }
  
  &.mobile-menu-active {
    background: linear-gradient(90deg, rgba(16, 185, 129, 0.12) 0%, rgba(16, 185, 129, 0.05) 100%);
    color: #059669;
    font-weight: 600;
    
    .el-icon {
      background: rgba(16, 185, 129, 0.2);
    }
  }
}

// 移动端菜单分组样式
.mobile-menu-section {
  margin: 16px 0 8px;
  
  .mobile-menu-section-title {
    padding: 8px 20px 10px 32px;
    font-size: 12px;
    font-weight: 600;
    color: #64748b;
    text-transform: uppercase;
    letter-spacing: 1px;
  }
  
  .mobile-menu-sub-item {
    padding-left: 46px;
    margin: 0 12px 4px;
    border-radius: 12px;
    
    .el-icon {
      background: rgba(100, 116, 139, 0.1);
      color: #64748b;
    }
    
    &:hover {
      background: rgba(16, 185, 129, 0.06);
      
      .el-icon {
        background: rgba(16, 185, 129, 0.12);
        color: #10b981;
      }
    }
    
    &.mobile-menu-active .el-icon {
      background: rgba(16, 185, 129, 0.15);
      color: #10b981;
    }
  }
  
  .mobile-menu-logout {
    color: #dc2626;
    margin-top: 12px;
    padding-top: 14px;
    border-top: 1px solid rgba(0, 0, 0, 0.06);
    
    .el-icon {
      background: rgba(220, 38, 38, 0.1);
      color: #dc2626;
    }
    
    &:hover {
      background: rgba(220, 38, 38, 0.06);
      
      .el-icon {
        background: rgba(220, 38, 38, 0.18);
      }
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

// 移动端下拉菜单样式优化 - 确保不被页面内容覆盖
@media (max-width: 768px) {
  // 移动端导航栏z-index设置为1000，确保覆盖页面内容但低于ElMessage（3000）和其他弹窗
  .app-header {
    z-index: 1000 !important; // 降低z-index，确保ElMessage能正常显示
    position: sticky !important;
    top: 0 !important;
  }
  
  .header-content {
    z-index: 1000 !important; // 与导航栏保持一致
    position: relative;
  }
  
  .header-right {
    z-index: 1000 !important; // 与导航栏保持一致，下拉菜单会通过Element Plus自动设置更高的z-index
    position: relative;
  }
  
  // 下拉菜单样式 - Element Plus会自动设置合适的z-index（通常为2000+），不需要手动设置
  :deep(.el-dropdown-menu) {
    // 移除手动设置的z-index，让Element Plus自动管理
    position: fixed !important; // 使用fixed定位，避免被页面内容覆盖
    margin-top: 8px !important; // 增加与触发按钮的间距
  }
  
  // 确保下拉菜单的定位容器 - Element Plus会自动设置合适的z-index
  // Element Plus会自动管理z-index（默认z-index通常是2000+），无需手动设置
  
  // 确保popper的遮罩 - Element Plus会自动设置合适的z-index
  // Element Plus会自动管理z-index，无需手动设置
  
  // 移动端用户下拉菜单特殊处理
  .user-panel {
    position: relative;
    z-index: 1000 !important; // 降低z-index，确保ElMessage能正常显示
    
    :deep(.el-dropdown) {
      position: relative;
      z-index: 1000 !important; // 降低z-index，下拉菜单会通过Element Plus自动设置更高的z-index
    }
  }
  
  // 移动端菜单按钮
  .mobile-menu-btn {
    position: relative;
    z-index: 1000 !important; // 降低z-index
  }
  
  // 确保导航包装器
  .nav-wrapper {
    position: relative;
    z-index: 1000 !important; // 降低z-index
  }
  
  .mobile-nav {
    position: relative;
    z-index: 1000 !important; // 降低z-index
  }
  
}
</style>