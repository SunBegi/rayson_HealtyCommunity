<template>
  <div class="app-container">
    <!-- 管理端布局：通过 meta.layout === 'admin' 区分 -->
    <template v-if="isAdminLayout">
      <router-view v-slot="{ Component }">
        <component :is="Component" />
      </router-view>
    </template>

    <!-- 用户端布局：meta.layout === 'user' -->
    <template v-else-if="!isEmptyLayout">
      <LoginRegisterDialog
        v-model:visible="loginDialogVisible"
        :initial-tab="loginDialogTab"
      />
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
      <main class="main-content main-content-mobile-padding" :class="{ 'dm-page': isDirectMessagePage, 'home-page': isHomePage }">
        <router-view v-slot="{ Component }">
          <component :is="Component" />
        </router-view>
      </main>
      <!-- 底部版权 -->
      <FooterBottom />
      <!-- 移动端底部导航（毛玻璃、固定底部） -->
      <MobileBottomNav v-if="!isAuthPage" />
    </template>
    
    <!-- Empty布局：不显示Header和Footer（如维护页面） -->
    <template v-else>
      <router-view v-slot="{ Component }">
        <component :is="Component" />
      </router-view>
    </template>

    <!-- 封禁弹窗（参考UserPermissionManagement.vue样式） -->
    <Teleport to="body">
      <div v-if="showBanModal" class="ban-modal-overlay" @click.self="handleBanConfirm">
        <div class="ban-modal-content" @click.stop>
          <div class="ban-modal-header">
            <h3>
              <i class="fas fa-ban"></i>
              账号已被封禁
            </h3>
          </div>
          <div class="ban-modal-body">
            <div class="ban-content-wrapper">
              <div class="ban-title">{{ banModalData.title }}</div>
              <div class="ban-message">{{ banModalData.message }}</div>
              <div v-if="banModalData.banReason" class="ban-reason">
                <div class="ban-reason-label">封禁理由：</div>
                <div class="ban-reason-text">{{ banModalData.banReason }}</div>
              </div>
              <div class="ban-countdown-wrapper">
                <div class="ban-countdown-label">倒计时</div>
                <div class="ban-countdown-number" id="ban-countdown-app">{{ banModalData.countdown }}</div>
                <div class="ban-countdown-unit">秒后自动退出登录</div>
              </div>
              <div class="ban-contact">
                <i class="fas fa-envelope"></i>
                如有疑问请联系客服：rayson_sun@foxmail.com
              </div>
            </div>
          </div>
          <div class="ban-modal-footer">
            <button class="ban-btn ban-btn-primary" @click="handleBanConfirm">
              <i class="fas fa-sign-out-alt"></i>
              确认退出
            </button>
          </div>
        </div>
      </div>
    </Teleport>

    <!-- 警告弹窗（全局，只显示一次） -->
    <Teleport to="body">
      <div v-if="showWarningModal" class="ban-modal-overlay" @click.self="handleWarningConfirm">
        <div class="ban-modal-content" @click.stop>
          <div class="ban-modal-header" style="background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);">
            <h3 style="background: linear-gradient(135deg, #d97706 0%, #b45309 100%); -webkit-background-clip: text; background-clip: text; -webkit-text-fill-color: transparent;">
              <i class="fas fa-exclamation-triangle" style="color: #d97706; -webkit-text-fill-color: #d97706;"></i>
              违规行为警告
            </h3>
          </div>
          <div class="ban-modal-body" style="background: linear-gradient(135deg, #ffffff 0%, #fffbeb 100%);">
            <div class="ban-content-wrapper">
              <div class="ban-title" style="color: #d97706;">{{ warningModalData.title }}</div>
              <div class="ban-message">{{ warningModalData.message }}</div>
              <div class="ban-contact" style="background: #fef3c7; border: 1px solid #fde68a;">
                <i class="fas fa-info-circle" style="color: #d97706;"></i>
                请遵守社区规范，避免账号被封禁
              </div>
            </div>
          </div>
          <div class="ban-modal-footer" style="background: linear-gradient(135deg, #fef3c7 0%, #ffffff 100%);">
            <button class="ban-btn ban-btn-primary" style="background: linear-gradient(135deg, #d97706 0%, #b45309 100%); border-color: #d97706;" @click="handleWarningConfirm">
              <i class="fas fa-check"></i>
              我知道了
            </button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { Teleport } from 'vue';
import { useRouter } from 'vue-router';
import Header from "@/components/Header.vue";
import LoginRegisterDialog from "@/components/LoginRegisterDialog.vue";
import { initUserLocation } from '@/utils/location';
import index_lun1 from '@/assets/picture/home/index_lun1.png';
import index_lun2 from '@/assets/picture/home/index_lun2.png';
import index_lun3 from '@/assets/picture/home/index_lun3.png';
import { emitter } from '@/utils/eventBus';
import FooterBottom from "@/components/FooterBottom.vue";
import MobileBottomNav from "@/components/MobileBottomNav.vue";
import wsManager from '@/utils/websocket';
import request from '@/utils/request.js';
// import communityVideo from '@/assets/video/community_background.mp4';

const router = useRouter();
const loginDialogVisible = ref(false);
const loginDialogTab = ref('login');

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
  const authPaths = ['/faceRegister', '/admin/login' , '/unauthorized' , '/audioTest' , '/maintenance'];
  return authPaths.includes(router.currentRoute.value.path);
});

// 计算属性：判断是否为empty布局（不显示Header和Footer）
const isEmptyLayout = computed(() => {
  const currentLayout = router.currentRoute.value.meta.layout;
  return currentLayout === 'empty';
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

// 计算属性：判断是否为首页
const isHomePage = computed(() => {
  return router.currentRoute.value.path === '/';
});
const isUnAuthPage = computed(() => {
  return router.currentRoute.value.path === '/unauthorized';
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

const handleLoginDialogEvent = (payload = {}) => {
  loginDialogTab.value = payload.tab || 'login';
  loginDialogVisible.value = true;
};

// 检查用户封禁状态并显示弹窗
let banCheckInterval = null; // 定期检测定时器
let banModalShown = false; // 标记是否已显示封禁弹窗
let warningModalShown = false; // 标记是否已显示警告弹窗

// 封禁弹窗相关
const showBanModal = ref(false);
const banModalData = ref({
  title: '',
  message: '',
  banReason: '',
  countdown: 60
});
let banCountdownTimer = null;

// 警告弹窗相关（全局处理，避免重复显示）
const showWarningModal = ref(false);
const warningModalData = ref({
  title: '',
  message: ''
});

// 已处理的警告通知ID（全局共享，避免重复显示）
const processedWarningNotificationIds = ref(new Set());

// 加载已处理的警告通知ID
const loadProcessedWarningNotifications = () => {
  try {
    const saved = sessionStorage.getItem('processedWarningNotificationIds');
    if (saved) {
      const ids = JSON.parse(saved);
      processedWarningNotificationIds.value = new Set(ids);
    }
  } catch (error) {
    console.error('[App] 加载已处理的警告通知ID失败:', error);
  }
};

// 标记警告通知为已处理
const markWarningNotificationAsProcessed = (notificationId) => {
  try {
    processedWarningNotificationIds.value.add(notificationId);
    sessionStorage.setItem('processedWarningNotificationIds', JSON.stringify(Array.from(processedWarningNotificationIds.value)));
  } catch (error) {
    console.error('[App] 标记警告通知为已处理失败:', error);
  }
};

// 检查警告通知是否已处理
const isWarningNotificationProcessed = (notificationId) => {
  return processedWarningNotificationIds.value.has(notificationId);
};

// 处理警告通知（全局，只显示一次）
const handleWarningNotification = (notification) => {
  try {
    if (warningModalShown) {
      return; // 如果已经显示过警告弹窗，不再重复显示
    }
    
    const eventData = notification.eventData || {};
    const title = eventData.title || notification.title || '违规行为警告';
    const message = eventData.message || eventData.content || notification.content || '检测到您的账号存在违规行为';
    
    const notificationId = notification.id || notification.createdAt || `${title}_${Date.now()}`;
    
    // 检查是否已处理过
    if (isWarningNotificationProcessed(notificationId)) {
      return; // 已处理过，不再显示
    }
    
    // 标记为已显示
    warningModalShown = true;
    markWarningNotificationAsProcessed(notificationId);
    
    // 设置弹窗数据
    warningModalData.value = {
      title,
      message
    };
    
    // 显示弹窗
    showWarningModal.value = true;
    document.body.style.overflow = 'hidden';
  } catch (error) {
    console.error('[App] 处理警告通知失败:', error);
  }
};

// 确认警告弹窗
const handleWarningConfirm = () => {
  warningModalShown = false;
  showWarningModal.value = false;
  document.body.style.overflow = '';
};

const checkAndHandleBanStatus = async () => {
  try {
    const token = sessionStorage.getItem('token');
    if (!token) {
      return; // 未登录，不检查
    }
    
    const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}');
    if (!userInfo.id) {
      return; // 没有用户ID，不检查
    }
    
    // 如果已经显示过封禁弹窗，不再重复检查
    if (banModalShown) {
      return;
    }
    
    // 使用profile接口获取用户信息（包含封禁状态）
    const response = await request.get('/api/user/profile');
    if (response.code === '200' && response.data) {
      // 检查is_banned是否为1（封禁状态）
      // 优先检查is_banned字段（数字1/0），然后检查isBanned（Boolean）
      const isBanned = response.data.is_banned === 1 || 
                       response.data.is_banned === '1' ||
                       (response.data.is_banned !== undefined && response.data.is_banned !== null && response.data.is_banned !== 0 && response.data.is_banned !== false) ||
                       response.data.isBanned === true || 
                       response.data.isBanned === 'true' || 
                       response.data.isBanned === 1;
      
      if (isBanned) {
        // 标记已显示弹窗，避免重复弹出
        banModalShown = true;
        
        // 停止定期检测
        if (banCheckInterval) {
          clearInterval(banCheckInterval);
          banCheckInterval = null;
        }
        
        // 获取封禁信息
        const banReason = response.data.banReason || '';
        const banUntil = response.data.banUntil || null;
        
        // 计算封禁天数
        let banDays = 0;
        if (banUntil) {
          const banUntilDate = new Date(banUntil);
          const now = new Date();
          const diffTime = banUntilDate - now;
          banDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
          if (banDays < 0) banDays = 0;
        }
        
        const title = banDays === 0 && !banUntil ? '账号已被永久封禁' : (banDays > 0 ? `账号已被封禁${banDays}天` : '账号已被封禁');
        const message = banDays === 0 && !banUntil
          ? '您的账号因违规行为已被永久封禁，如有疑问请联系客服。'
          : (banDays > 0 ? `您的账号因违规行为已被封禁${banDays}天，封禁期间将无法使用系统功能。` : '您的账号因违规行为已被封禁，封禁期间将无法使用系统功能。');
        
        // 设置弹窗数据
        banModalData.value = {
          title,
          message,
          banReason,
          countdown: 60
        };
        
        // 显示弹窗
        showBanModal.value = true;
        document.body.style.overflow = 'hidden';
        
        // 等待DOM渲染后启动倒计时
        setTimeout(() => {
          banCountdownTimer = setInterval(() => {
            banModalData.value.countdown--;
            const countdownEl = document.getElementById('ban-countdown-app');
            if (countdownEl) {
              countdownEl.textContent = banModalData.value.countdown;
            }
            
            if (banModalData.value.countdown <= 0) {
              clearInterval(banCountdownTimer);
              banCountdownTimer = null;
              showBanModal.value = false;
              document.body.style.overflow = '';
              forceLogout();
            }
          }, 1000);
        }, 100);
      }
    }
  } catch (error) {
    console.error('[App] 检查用户封禁状态失败:', error);
  }
};

// 强制退出函数
const forceLogout = () => {
  if (banCountdownTimer) {
    clearInterval(banCountdownTimer);
    banCountdownTimer = null;
  }
  sessionStorage.removeItem('token');
  sessionStorage.removeItem('userInfo');
  sessionStorage.removeItem('userId');
  sessionStorage.removeItem('processedNotificationIds');
  banModalShown = false;
  showBanModal.value = false;
  document.body.style.overflow = '';
  if (wsManager && wsManager.isConnected) {
    wsManager.close();
  }
  window.location.href = '/';
};

// 确认退出
const handleBanConfirm = () => {
  forceLogout();
};

onMounted(() => {
  emitter.on('open-login-dialog', handleLoginDialogEvent);
  
  // 加载已处理的警告通知ID
  loadProcessedWarningNotifications();
  
  // 如果用户已经登录
  const token = sessionStorage.getItem('token');
  if (token) {
    // 立即初始化 WebSocket 连接（关键：确保应用启动时就建立连接）
    if (!wsManager.isConnected && !wsManager.connecting) {
      console.log('[App] 应用启动，初始化 WebSocket 连接');
      wsManager.init();
    }
    
    // 注册全局WebSocket警告通知监听器（只在这里注册一次，避免重复）
    wsManager.on('notification', (notif) => {
      try {
        let n = { ...notif };
        if (typeof n.eventData === 'string') {
          try { n.eventData = JSON.parse(n.eventData); } catch { n.eventData = {}; }
        }
        
        const eventData = n.eventData || {};
        const title = (eventData.title || n.title || '').toString();
        const message = (eventData.message || eventData.content || n.content || '').toString();
        
        // 检测警告通知（不包含封禁）
        const isWarningNotification = (title.includes('警告') || message.includes('警告') ||
                                      title.includes('提醒') || message.includes('提醒') ||
                                      title.includes('违规') || message.includes('违规')) &&
                                      !title.includes('已被封禁') && !message.includes('已被封禁') &&
                                      !title.includes('账号已被封禁') && !message.includes('账号已被封禁') &&
                                      !title.includes('永久封禁') && !message.includes('永久封禁');
        
        if (isWarningNotification) {
          handleWarningNotification(n);
        }
      } catch (error) {
        console.error('[App] 处理WebSocket警告通知失败:', error);
      }
    });
    
    // 立即开始获取位置信息（异步，不阻塞）
    initUserLocation().catch(error => {
      console.warn('应用启动时初始化位置获取失败:', error);
    });
    
    // 立即检查用户封禁状态（延迟一下，确保WebSocket连接建立）
    setTimeout(() => {
      checkAndHandleBanStatus();
    }, 1000);
    
    // 启动定期检测（每30秒检测一次）
    banCheckInterval = setInterval(() => {
      if (!banModalShown) {
        checkAndHandleBanStatus();
      }
    }, 30000); // 30秒检测一次
  }
  
  // 监听登录成功事件，登录后也检查封禁状态并启动定期检测
  emitter.on('user-login-success', () => {
    banModalShown = false; // 重置标记
    warningModalShown = false; // 重置警告标记
    loadProcessedWarningNotifications(); // 重新加载已处理的警告通知
    
    setTimeout(() => {
      checkAndHandleBanStatus();
    }, 1000);
    
    // 启动定期检测
    if (banCheckInterval) {
      clearInterval(banCheckInterval);
    }
    banCheckInterval = setInterval(() => {
      if (!banModalShown) {
        checkAndHandleBanStatus();
      }
    }, 30000); // 30秒检测一次
  });
});

onUnmounted(() => {
  emitter.off('open-login-dialog', handleLoginDialogEvent);
  emitter.off('user-login-success', checkAndHandleBanStatus);
  
  // 清理定时器
  if (banCheckInterval) {
    clearInterval(banCheckInterval);
    banCheckInterval = null;
  }
});
</script>

<style lang="scss" scoped>
.app-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  width: 100%;
  
  /* 移动端：确保不裁剪菜单 */
  @media (max-width: 768px) {
    overflow-x: visible !important; // 确保不裁剪菜单
    position: relative;
    z-index: 1 !important; // 确保容器z-index很低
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


.main-content {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);

  flex-grow: 1;
  padding-top: 0 !important; /* 移除PC端和移动端的padding-top，确保与导航栏无间距 */
  margin-top: 0 !important; /* 移除margin-top */
  margin-bottom: 0 !important; /* 移除底部margin，确保与FooterBottom无缝连接 */
  padding-bottom: 0 !important; /* 移除底部padding */
  width: 100%;
}

/* 移动端：为固定底部导航留出空间 */
@media (max-width: 768px) {
  .main-content.main-content-mobile-padding {
    padding-bottom: calc(56px + env(safe-area-inset-bottom, 0px) + 8px) !important;
  }
}

/* 首页特殊样式 - 无padding，背景从最顶部开始 */
.main-content.home-page {
  padding-top: 0 !important;
  margin-top: 0 !important;
}

.main-content.unAuth-page {
  padding-top: 0px !important; /* 为固定导航栏留出空间，避免内容被遮挡 */
  margin-top: 0 !important;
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

/* 移动端全局样式：确保菜单drawer始终在最顶层 */
@media (max-width: 768px) {
  /* 确保移动端菜单drawer使用最大z-index */
  :deep(.mobile-menu-drawer .el-drawer),
  :deep(.mobile-menu-drawer .el-drawer__wrapper) {
    z-index: 2147483647 !important;
    position: fixed !important;
    overflow: visible !important; // 确保不被裁剪
  }
  
  :deep(.mobile-menu-drawer .el-overlay) {
    z-index: 2147483646 !important;
    position: fixed !important;
  }
  
  /* 确保drawer body和所有内容都在最顶层 */
  :deep(.mobile-menu-drawer .el-drawer__body) {
    z-index: 2147483647 !important;
    position: relative !important;
    overflow-y: auto !important;
    overflow-x: visible !important;
  }
  
  :deep(.mobile-menu-drawer .mobile-menu-content) {
    z-index: 2147483647 !important;
    position: relative !important;
    overflow: visible !important;
  }
  
  :deep(.mobile-menu-drawer .mobile-menu-item) {
    z-index: 2147483647 !important;
    position: relative !important;
  }
  
  /* 降低其他可能覆盖菜单的元素z-index（仅在移动端） */
  /* 注意：只针对非菜单元素 */
  :deep(.el-dialog:not(.mobile-menu-drawer .el-dialog)),
  :deep(.el-dialog__wrapper:not(.mobile-menu-drawer .el-dialog__wrapper)),
  :deep(.top-layer-dialog:not(.mobile-menu-drawer .top-layer-dialog)) {
    z-index: 999999 !important; /* 降低到999999，低于菜单的2147483647 */
  }
  
  /* 确保ArticleList等组件的高z-index元素在移动端降低 */
  :deep(.top-layer-dialog) {
    z-index: 999999 !important;
  }
  
  :deep(.top-layer-dialog .el-dialog__wrapper) {
    z-index: 999999 !important;
  }
  
  :deep(.top-layer-dialog .el-overlay) {
    z-index: 999998 !important;
  }
  
  /* 确保所有页面内容的z-index都低于菜单 */
  .main-content,
  .app-container {
    position: relative;
    z-index: 1 !important; // 确保页面内容z-index很低
    overflow-x: visible !important; // 确保不裁剪菜单
  }
  
  /* 确保所有页面组件都不覆盖菜单 */
  :deep(.meal-planner-container),
  :deep(.health-chat-container),
  :deep(.community-container),
  :deep(.article-list-container),
  :deep(.food-analyzer-container) {
    z-index: 1 !important;
    position: relative !important;
    overflow-x: visible !important;
  }
}

/* 确保 ElMessage 的 z-index 高于导航栏，确保消息提示能正常显示 */
:deep(.el-message) {
  z-index: 10000 !important; // 设置为10000，高于导航栏（1000）和其他页面内容
}

:deep(.el-message-box) {
  z-index: 10000 !important; // MessageBox 也需要高于导航栏
}

:deep(.el-notification) {
  z-index: 10000 !important; // Notification 也需要高于导航栏
}

/* 确保 Header 填满整个宽度，无左右间隙 */
:deep(.app-header) {
  width: 100vw !important;
  max-width: 100vw !important;
  position: sticky !important;
  margin-top: 0 !important;
  margin-bottom: 0 !important;
  margin-left: calc(50% - 50vw) !important;
  margin-right: calc(50% - 50vw) !important;
}

/* 确保 FooterBottom 填满整个宽度，无左右间隙 */
:deep(.home-footer-bottom) {
  width: 100vw !important;
  max-width: 100vw !important;
  position: relative !important;
  left: 50% !important;
  right: 50% !important;
  margin-left: -50vw !important;
  margin-right: -50vw !important;
}

/* 封禁弹窗样式（参考UserPermissionManagement.vue） */
.ban-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2147483647;
  backdrop-filter: blur(6px);
}

.ban-modal-content {
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  max-width: 500px;
  width: 90%;
  max-height: 85vh;
  overflow: hidden;
  animation: modal-appear 0.3s ease;
  display: flex;
  flex-direction: column;
}

.ban-modal-header {
  padding: 28px 28px 0 28px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  border-bottom: 1px solid #e2e8f0;
}

.ban-modal-header h3 {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(135deg, #dc2626 0%, #991b1b 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.ban-modal-header h3 i {
  color: #dc2626;
  -webkit-text-fill-color: #dc2626;
}

.ban-modal-body {
  padding: 28px;
  background: linear-gradient(135deg, #ffffff 0%, #fef2f2 100%);
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  min-height: 0;
}

.ban-content-wrapper {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.ban-title {
  font-size: 20px;
  font-weight: 700;
  color: #dc2626;
  text-align: center;
  margin-bottom: 8px;
}

.ban-message {
  font-size: 15px;
  color: #374151;
  line-height: 1.6;
  text-align: center;
}

.ban-reason {
  padding: 16px;
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
  border-radius: 12px;
  border: 1px solid #fecaca;
}

.ban-reason-label {
  font-size: 14px;
  font-weight: 600;
  color: #991b1b;
  margin-bottom: 8px;
}

.ban-reason-text {
  font-size: 14px;
  color: #7f1d1d;
  line-height: 1.6;
}

.ban-countdown-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px;
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  border-radius: 12px;
  border: 2px solid #dc2626;
}

.ban-countdown-label {
  font-size: 14px;
  font-weight: 600;
  color: #991b1b;
}

.ban-countdown-number {
  font-size: 48px;
  font-weight: 800;
  color: #dc2626;
  line-height: 1;
  text-shadow: 0 2px 8px rgba(220, 38, 38, 0.3);
}

.ban-countdown-unit {
  font-size: 14px;
  color: #7f1d1d;
  font-weight: 500;
}

.ban-contact {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 13px;
  color: #64748b;
  padding: 12px;
  background: #f8fafc;
  border-radius: 8px;
}

.ban-contact i {
  color: #10b981;
}

.ban-modal-footer {
  padding: 20px 28px 28px 28px;
  display: flex;
  gap: 16px;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #fee2e2 0%, #ffffff 100%);
  border-top: 1px solid #e2e8f0;
  flex-shrink: 0;
}

.ban-btn {
  padding: 12px 32px;
  border: 2px solid transparent;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  min-width: 140px;
  justify-content: center;
}

.ban-btn-primary {
  background: linear-gradient(135deg, #dc2626 0%, #991b1b 100%);
  color: white;
  border-color: #dc2626;
}

.ban-btn-primary:hover {
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 8px 25px rgba(220, 38, 38, 0.4);
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
}

@keyframes modal-appear {
  from {
    opacity: 0;
    transform: scale(0.9) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

</style>