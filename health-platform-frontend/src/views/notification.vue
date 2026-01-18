<template>
  <div class="notification-component">
    <!-- 通知徽章 -->
    <div
      class="notification-badge"
      @click="toggleList"
      :class="{ 'pulse-animation': notificationCount > 0 && isConnected }"
    >
      <img :src="message" style="width: 24px; height: 25px;">
      <span class="badge-count" :class="{ 'glow': notificationCount > 0 }">{{ notificationCount }}</span>
    </div>

    <!-- 通知弹窗 -->
    <transition name="fade">
      <div v-if="showList" class="notification-list" @click.stop>
        <div class="list-header">
          <span>通知中心</span>
          <div class="header-actions">
            <el-button size="small" type="primary" plain @click.stop="refreshNotifications" :loading="isRefreshing">
              <el-icon v-if="!isRefreshing"><Refresh /></el-icon>
              {{ isRefreshing ? '' : '刷新' }}
            </el-button>
            <el-button size="small" type="success" plain @click.stop="markAllAsRead">全部已读</el-button>
            <el-button size="small" type="danger" plain @click.stop="clearAllNotifications">清空通知</el-button>
            <el-icon class="close-btn" @click="showList = false"><Close /></el-icon>
          </div>
        </div>
        <div v-if="notifications.length === 0" class="empty-tip">
          <i class="el-icon-bell"></i> 暂无新通知
        </div>
        <ul v-else class="notification-list-content">
          <li
            v-for="(notification, index) in notifications"
            :key="notification.id || index"
            :class="{ 'read': notification.read }"
            @click="handleNotificationClick(notification)"
          >
            <img
              class="avatar"
              :src="getNotificationAvatar(notification)"
              alt="头像"
              @click.stop="goToUserProfile(notification.senderId)"
              :title="isSystemNotification(notification) ? '系统通知' : ('点击进入' + notification.senderNickname + '的主页')"
            />
            <div class="content-wrapper">
              <div class="notification-content">
                <span class="nickname" @click.stop="goToUserProfile(notification.senderId)">{{ getNotificationNickname(notification) }}</span>
                <span v-html="generateNotificationMessage(notification)"></span>
              </div>
              <div class="notification-time">{{ formatTime(notification.createdAt) }}</div>
            </div>
            <div v-if="!notification.read" class="unread-dot"></div>
          </li>
        </ul>
      </div>
    </transition>

    <!-- 右上角弹出消息 -->
    <transition-group name="toast-fade">
      <div
        v-for="(msg, idx) in toastMessages"
        :key="msg.key"
        class="toast-message"
        :style="{ top: `${24 + idx * 64}px` }"
        @click="handleToastClick(msg)"
      >
        <img v-if="msg.avatar" :src="msg.avatar" class="toast-avatar" />
        <span class="toast-nickname">{{ msg.nickname }}</span>
        <span class="toast-text">{{ msg.message }}</span>
      </div>
    </transition-group>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { Message, Close, Refresh } from '@element-plus/icons-vue'
import request from "@/utils/request.js";
import { getApiBaseURL } from '@/utils/apiBase'
import message from "@/assets/picture/icon/message.png";
import { emitter } from '@/utils/eventBus.js';  // 导入事件总线
import wsManager from '@/utils/websocket';  // 直接导入WebSocket管理器

const router = useRouter()
const notifications = ref([])
const notificationCount = ref(0)
const isAuthenticated = ref(false)
const token = ref(sessionStorage.getItem('token'))
const isConnected = ref(false)
const showList = ref(false)
const toastMessages = ref([])
const isRefreshing = ref(false)

const MAX_NOTIFICATIONS = 8
const systemLogo = '/logo.png' // 系统logo

function log(...args) {
  console.log('[通知中心]', ...args)
}

// 判断是否为系统通知
const isSystemNotification = (notification) => {
  return notification.type === 'PASSWORD_RESET' || 
         notification.type === 'SYSTEM_NOTIFICATION' ||
         !notification.senderId
}

// 获取通知头像
const getNotificationAvatar = (notification) => {
  if (isSystemNotification(notification)) {
    return systemLogo
  }
  return notification.senderAvatar || '/default-avatar.png'
}

// 获取通知昵称
const getNotificationNickname = (notification) => {
  if (isSystemNotification(notification)) {
    return '智慧健康社区：'
  }
  return notification.senderNickname || '有人'
}

const toggleList = () => {
  showList.value = !showList.value
  log('通知弹窗', showList.value ? '打开' : '关闭')
}

// WebSocket 通知处理函数
const handleWsNotification = (notif) => {
  log('直接收到 WebSocket 通知:', notif);
  handleNewNotification(notif);
};

// WebSocket 计数更新处理函数
const handleWsCountUpdate = (count) => {
  log('直接收到 WebSocket 计数更新:', count);
  if (typeof count === 'number') {
    notificationCount.value = count;
  }
};

onMounted(() => {
  log('组件挂载')
  if (token.value) {
    // 确保 WebSocket 已连接
    if (!wsManager.isConnected && !wsManager.connecting) {
      log('WebSocket 未连接，尝试初始化');
      wsManager.init();
    }
    
    // 直接注册 WebSocket 监听器（确保能接收实时通知）
    wsManager.on('notification', handleWsNotification);
    wsManager.on('countUpdate', handleWsCountUpdate);
    
    // 同时监听事件总线（兼容 Header.vue 的转发）
    emitter.on('new-notification', handleNewNotification);
    emitter.on('notification-count-update', (count) => {
      log('收到事件总线通知计数更新:', count);
      if (typeof count === 'number') {
        notificationCount.value = count;
      }
    });

    // 获取通知列表
    fetchNotifications()
  } else {
    isAuthenticated.value = false
  }
})

onUnmounted(() => {
  log('组件卸载，移除事件监听')
  // 移除 WebSocket 监听
  wsManager.off('notification', handleWsNotification);
  wsManager.off('countUpdate', handleWsCountUpdate);
  // 移除事件总线监听
  emitter.off('new-notification', handleNewNotification);
  emitter.off('notification-count-update');
})

// 处理新通知
const handleNewNotification = (notificationData) => {
  if (!notificationData || typeof notificationData !== 'object') {
    log('收到无效通知数据:', notificationData);
    return;
  }

  // 过滤掉以 UN 开头的事件类型
  if (notificationData.type && notificationData.type.startsWith('UN')) {
    log('忽略负面通知:', notificationData.type);
    return;
  }

  // WebSocket 推送的数据结构与 REST API 获取的结构一致
  // 如果 eventData 是字符串，则解析它
  if (notificationData.eventData && typeof notificationData.eventData === 'string') {
    try {
      notificationData.eventData = JSON.parse(notificationData.eventData);
    } catch (e) {
      log('解析新通知的eventData失败:', e, notificationData);
      notificationData.eventData = {}; // 解析失败则置为空对象
    }
  }
  // 确保eventData是一个对象
  if (typeof notificationData.eventData !== 'object' || notificationData.eventData === null) {
    notificationData.eventData = {};
  }

  log('处理新通知对象:', notificationData);

  // 检查是否已经存在该通知，避免重复添加
  const existingIndex = notifications.value.findIndex(n => n.id === notificationData.id);
  if (existingIndex === -1) {
    // 新通知添加到列表开头
    notifications.value.unshift(notificationData);
    if (notifications.value.length > MAX_NOTIFICATIONS) notifications.value.pop();

    // 只有当收到的通知是未读时才增加计数
    if (!notificationData.read) {
      notificationCount.value++;
    }
  } else {
    log('通知已存在，更新列表中的通知:', notificationData.id);
    notifications.value.splice(existingIndex, 1, notificationData);
  }

  // 弹出 Toast 消息
  addToast(notificationData);
}

// 修改 addToast 方法，确保使用正确的通知对象，并移除多余的 fetchNotifications() 调用
const addToast = (notification) => {
  // 系统通知使用系统头像和名称
  const isSystemNotification = notification.type === 'PASSWORD_RESET' || 
                               notification.type === 'SYSTEM_NOTIFICATION' ||
                               !notification.senderId;
  const avatar = isSystemNotification ? '/logo.png' : notification.senderAvatar;
  const nickname = isSystemNotification ? '智慧健康社区' : (notification.senderNickname || '');
  // 使用 generateNotificationMessage 生成 Toast 消息文本
  const message = generateNotificationMessage(notification);
  if(message === null){
    return;
  }
  // 检查是否已经存在相同 key 的 toast，避免重复显示
  // 使用通知 ID 作为唯一 key，如果 ID 不存在（例如旧数据或系统通知），使用创建时间 + 类型作为 key
   const toastKey = notification.id || `${notification.createdAt}-${notification.type || 'system'}`; // 确保 key 唯一

  if (toastMessages.value.some(toast => toast.key === toastKey)) {
       log('Toast 已存在，不再重复显示:', toastKey);
       return;
  }

  toastMessages.value.unshift({
    avatar: avatar,
    nickname: nickname,
    message: message,
    // 使用通知 ID 或组合字段作为唯一 key
    key: toastKey,
    // 将完整的 notification 对象存储到 toast 中，方便点击时使用
    notification: notification
  });

  // 保持最多显示3条 Toast
  while (toastMessages.value.length > 3) {
    toastMessages.value.pop(); // 移除最旧的 Toast
  }

  // 3秒后自动移除 Toast
   setTimeout(() => {
       // 使用 Toast 的 key 来找到并移除对应的Toast
       const index = toastMessages.value.findIndex(toast => toast.key === toastKey);
       if (index !== -1) {
           toastMessages.value.splice(index, 1);
       }
   }, 3000);

  log('弹窗提示:', notification);
};

// 修改 generateNotificationMessage，添加评论内容截断逻辑
const generateNotificationMessage = (notification) => {
  try {
    // 确保 notification.eventData 是一个对象
    const eventData = notification.eventData || {};
    const notificationType = notification.type; // 从 notification 对象获取 type
    const maxCommentLength = 11; // 评论内容最大显示长度

    switch (notificationType) {
      case 'LIKE':
        return `点赞了你的文章《${eventData.articleTitle || '未知文章'}》`;
      case 'COMMENT':
        // 确保 content 存在并截断
        let commentContent = eventData.content || '';
        if (commentContent.length > maxCommentLength) {
             commentContent = commentContent.substring(0, maxCommentLength) + '...';
        }
        return `评论了你的文章《${eventData.articleTitle || '未知文章'}》: ${commentContent}`; // 显示文章标题和截断后的评论内容
      case 'FOLLOW':
        return `关注了你`; // 关注通知只显示关注者昵称
      case 'COLLECT':
        return `收藏了你的文章《${eventData.articleTitle || '未知文章'}》`;
      case 'ARTICLE_PUBLISH':
         return `发布了新文章《${eventData.title || '未知文章'}》`; // 显示文章标题
      case 'DIRECT_MESSAGE':
        // 私信消息，显示消息预览
        const content = eventData.contentPreview || eventData.content || '发送了一条消息'
        return `发送了一条消息: ${content}`
      case 'PASSWORD_RESET':
        // 密码重置通知：显示新密码
        const newPassword = eventData.newPassword || eventData.originalPassword || ''
        const resetTime = eventData.resetTime ? formatTime(eventData.resetTime) : ''
        if (newPassword) {
          return `您的账户密码已被管理员重置。新密码：${newPassword}。请谨慎保管。${resetTime ? `（重置时间：${resetTime}）` : ''}`
        }
        if (eventData.message) {
          const msg = eventData.message
          return msg.length > 50 ? msg.substring(0, 50) + '...' : msg
        }
        return '您的账户密码已被重置，点击查看详情'
      case 'SYSTEM_NOTIFICATION':
        // 系统通知
        const title = eventData.title || '系统通知'
        const message = eventData.message || eventData.content || ''
        if (message) {
          return message.length > 30 ? `${title}: ${message.substring(0, 30)}...` : `${title}: ${message}`
        }
        return title
      default:
        // 如果 eventData 中有 message 字段，可能是旧数据格式或系统通知
        return eventData.message || notification.message || '系统通知'
    }
  } catch (error) {
    log('生成通知消息错误或解析eventData失败:', error, notification);
    // 回退到显示原始 message 字段（如果存在）或默认消息
    return notification.message || '系统通知 (数据异常)';
  }
};

// 新增 Toast 点击处理方法
const handleToastClick = (toast) => {
    if (toast.notification) {
        handleNotificationClick(toast.notification);
    }
    // 点击后移除该 Toast
    const index = toastMessages.value.findIndex(msg => msg.key === toast.key);
    if (index !== -1) {
        toastMessages.value.splice(index, 1);
    }
};

// 格式化时间（统一处理时区问题）
const formatTime = (timestamp) => {
  if (!timestamp) return ''
  
  let date
  try {
    if (typeof timestamp === 'string') {
      // 检查是否包含时区信息
      const hasTimezone = timestamp.includes('Z') || timestamp.includes('+') || timestamp.match(/[+-]\d{2}:\d{2}$/)
      
      // 匹配不带时区的ISO格式（可能包含毫秒）
      // 格式类似 "2025-12-03T15:37:00" 或 "2025-12-03T15:37:00.123"
      if (!hasTimezone && timestamp.match(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d{3})?$/)) {
        // 格式类似 "2025-12-03T15:37:00"，不带时区
        // 后端返回的是服务器时区（Asia/Shanghai，UTC+8）的时间
        // 手动添加UTC+8时区信息，让浏览器正确解析
        date = new Date(timestamp + '+08:00')
        
        // 如果解析失败，尝试直接解析
        if (isNaN(date.getTime())) {
          date = new Date(timestamp)
        }
      } else {
        // 包含时区信息，直接解析
        date = new Date(timestamp)
      }
    } else {
      date = new Date(timestamp)
    }
  } catch (e) {
    console.error('日期解析异常:', timestamp, e)
    date = new Date(timestamp)
  }
  
  // 检查日期是否有效
  if (isNaN(date.getTime())) {
    console.error('无效的日期:', timestamp)
    // 最后尝试：如果是标准格式但没有时区，添加UTC+8时区
    if (typeof timestamp === 'string' && timestamp.match(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d{3})?$/)) {
      try {
        date = new Date(timestamp + '+08:00')
        if (isNaN(date.getTime())) {
          return timestamp // 仍然失败，返回原始字符串
        }
      } catch (e) {
        return timestamp
      }
    } else {
      return timestamp
    }
  }
  
  // 显示完整日期时间：年月日时分
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')

  return `${year}-${month}-${day} ${hours}:${minutes}`
}

// 点击通知
const handleNotificationClick = async (notification) => {
  // 仅当通知未读且有ID时发送请求
  if (!notification.read && notification.id) {
    try {
      const response = await fetch(`${getApiBaseURL()}/notifications/${notification.id}/read`, {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token.value}`
        }
      });
      if (response.ok) {
        log('标记通知为已读成功:', notification.id);
        // **立即更新前端通知状态**
        notification.read = true; // 直接修改响应式对象的属性

        // 乐观更新未读计数
        if (notificationCount.value > 0) {
            notificationCount.value--;
        }

        // 后端应该会推送最新的未读计数，以前端收到的推送为准

      } else {
        log('标记通知为已读失败:', response.statusText);
         // 如果标记失败，可以考虑给出提示或不改变前端状态
      }
    } catch (error) {
      log('标记通知为已读失败:', error);
       // 处理网络错误等
    }
  }

  // 确保 notification.eventData 是一个对象
  const eventData = notification.eventData || {};
  const notificationType = notification.type;

  // 系统通知（PASSWORD_RESET、SYSTEM_NOTIFICATION）：跳转到消息中心的系统通知标签页
  if (notificationType === 'PASSWORD_RESET' || notificationType === 'SYSTEM_NOTIFICATION' || (!notification.senderId && !['LIKE', 'COMMENT', 'COLLECT', 'FOLLOW', 'ARTICLE_PUBLISH', 'DIRECT_MESSAGE'].includes(notificationType))) {
    log('跳转到消息中心系统通知:', notification);
    showList.value = false; // 关闭通知弹窗
    router.push({
      path: '/directMessage',
      query: { tab: 'notifications' }
    });
    return;
  }

  // 评论通知跳转
  if (notificationType === 'COMMENT' && eventData.articleId && eventData.commentId) {
    log('跳转到文章评论区:', eventData.articleId, eventData.commentId);
    showList.value = false;
    router.push({
      name: 'ArticleDetailPage',
      params: { id: eventData.articleId },
      query: { commentId: eventData.commentId, from: router.currentRoute.value.path }
    });
    return;
  }

  // 其他类型可后续补充，例如点击文章类通知跳转到文章详情页
  if (['LIKE', 'COLLECT', 'ARTICLE_PUBLISH'].includes(notificationType) && eventData.articleId) {
    log('跳转到文章详情页:', eventData.articleId);
    showList.value = false;
    router.push({ 
      name: 'ArticleDetailPage', 
      params: { id: eventData.articleId },
      query: { from: router.currentRoute.value.path }
    });
    return;
  }

  // 关注通知：跳转到用户主页
  if (notificationType === 'FOLLOW' && notification.senderId) {
    log('跳转到用户主页:', notification.senderId);
    showList.value = false;
    router.push({
      path: `/community/author/${notification.senderId}`,
      query: { from: router.currentRoute.value.path }
    });
    return;
  }
};

// 获取通知列表
const fetchNotifications = async () => {
  try {
    const response = await request('/api/notifications', {
      headers: {
        'Authorization': `Bearer ${token.value}`
      }
    });
    if (response && response.code === "200") {
        // 过滤掉以 UN 开头的事件类型
        const filteredNotifications = (response.data || []).filter(notif => 
          !notif.type || !notif.type.startsWith('UN')
        );
        
        // 处理每个通知的 eventData
        filteredNotifications.forEach(notif => {
             if (notif.eventData && typeof notif.eventData === 'string') {
                try {
                    notif.eventData = JSON.parse(notif.eventData);
                } catch (e) {
                    log('解析单个通知的eventData失败 (fetch):', e, notif);
                    notif.eventData = {}; // 解析失败则置为空对象
                }
            }
             // 确保eventData是一个对象
            if (typeof notif.eventData !== 'object' || notif.eventData === null) {
                 notif.eventData = {};
             }
        });
        
        notifications.value = filteredNotifications;

        // 强制按创建时间倒序排序，确保最新通知在顶部
        notifications.value.sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());

        // 只计算非 UN 开头的未读通知数量
        notificationCount.value = notifications.value.filter(n => !n.read).length;
        log('获取通知列表成功:', notifications.value);
    } else {
      // 静默失败，不显示错误提示
      if (process.env.NODE_ENV === 'development') {
        log('获取通知列表失败（已静默处理）:', response);
      }
      notifications.value = [];
      notificationCount.value = 0;
    }
  } catch (error) {
    // 静默失败，不显示错误提示（通知功能不是关键功能）
    if (process.env.NODE_ENV === 'development') {
      log('获取通知列表失败（已静默处理）:', error);
    }
    notifications.value = [];
    notificationCount.value = 0;
  }
};

const goToUserProfile = (userId) => {
  if (userId) {
    router.push({
      path: `/community/author/${userId}`
    });
  } else {
     log('用户ID缺失，无法跳转到用户主页');
  }
};

// 全部已读
const markAllAsRead = async () => {
  try {
    const res = await request('/api/notifications/markAllRead', {
      method: 'POST',
      headers: { 'Authorization': `Bearer ${token.value}` }
    });
    if (res?.code === '200' || res?.success) {
      notifications.value = notifications.value.map(n => ({ ...n, read: true }));
      notificationCount.value = 0;
      ElMessage.success('已全部标记为已读');
    } else {
      ElMessage.error(res?.message || '操作失败');
    }
  } catch (e) {
    log('全部已读失败', e);
    ElMessage.error('网络错误，稍后重试');
  }
};

// 清空通知
const clearAllNotifications = async () => {
  try {
    const res = await request('/api/notifications/clear', {
      method: 'DELETE',
      headers: { 'Authorization': `Bearer ${token.value}` }
    });
    if (res?.code === '200' || res?.success) {
      notifications.value = [];
      notificationCount.value = 0;
      ElMessage.success('已清空通知');
    } else {
      ElMessage.error(res?.message || '操作失败');
    }
  } catch (e) {
    log('清空通知失败', e);
    ElMessage.error('网络错误，稍后重试');
  }
};

// 刷新通知列表
const refreshNotifications = async () => {
  if (isRefreshing.value) return;
  isRefreshing.value = true;
  try {
    await fetchNotifications();
    ElMessage.success('刷新成功');
  } catch (e) {
    log('刷新通知失败', e);
    ElMessage.error('刷新失败，请重试');
  } finally {
    isRefreshing.value = false;
  }
};
</script>

<style scoped>
.notification-component {
  position: relative;
}
.notification-badge {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 5px 5px;
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s;
  border: none;
}
.notification-badge:hover {
  box-shadow: 0 4px 12px rgba(20, 128, 239, 0.8);
}
.badge-count {
  min-width: 20px;
  height: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #ff4d4f;
  color: white;
  border-radius: 50%;
  font-size: 10px;
  box-shadow: 0 2px 6px rgba(255, 77, 79, 0.5);
}
.pulse-animation {
  animation: pulse 1.5s infinite;
}
@keyframes pulse {
  0% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.03); opacity: 0.9; }
  100% { transform: scale(1); opacity: 1; }
}
.glow {
    animation: glow-red 1.5s infinite alternate;
}
@keyframes glow-red {
  0% { box-shadow: 0 0 4px #ff4d4f; }
  100% { box-shadow: 0 0 12px #ff4d4f, 0 0 12px #ff4d4f inset; }
}
.notification-list {
  position: absolute;
  top: 40px;
  right: 0;
  width: 345px;
  max-height: 420px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
  overflow: hidden;
  z-index: 2200;
  display: flex;
  flex-direction: column;
  animation: fadeIn 0.2s;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px);}
  to { opacity: 1; transform: translateY(0);}
}
.list-header {
  padding: 14px 20px 10px 20px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 16px;
  color: #333;
  background: #f8fafd;
}
.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}
.close-btn {
  cursor: pointer;
  font-size: 18px;
  color: #aaa;
}
.notification-list-content {
  overflow-y: auto;
  max-height: 500px;
  padding: 0;
  margin: 0;
}
.notification-list-content li {
  display: flex;
  align-items: center;
  padding: 8px 16px;
  min-height: 56px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.2s;
  background: #fff;
}
.notification-list-content li:hover {
  background: #f5f7fa;
}
.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  margin-right: 12px;
  object-fit: cover;
  background: #eee;
}
.nickname {
  color: #409eff;
  font-weight: 500;
  margin-right: 4px;
}
.unread-dot {
  width: 8px;
  height: 8px;
  background: #ff4d4f;
  border-radius: 50%;
  margin-left: auto;
}
.notification-content {
  width: 242.23px;
  font-size: 14px;
  color: #333;
}
.notification-time {
  font-size: 12px;
  color: #aaa;
  margin-top: 2px;
}
.empty-tip {
  padding: 40px 20px;
  text-align: center;
  color: #909399;
  font-size: 15px;
}
.toast-message {
  position: fixed;
  top: 80px;
  right: 40px;
  z-index: 3000;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 8px 24px rgba(0,0,0,0.12);
  display: flex;
  align-items: center;
  padding: 10px 18px;
  min-width: 180px;
  min-height: 44px;
  font-size: 14px;
  color: #333;
  border-left: 4px solid #409eff;
  margin-bottom: 8px;
}
.toast-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  margin-right: 8px;
  object-fit: cover;
  background: #eee;
}
.toast-nickname {
  color: #409eff;
  font-weight: 500;
  margin-right: 4px;
}
.toast-fade-enter-active, .toast-fade-leave-active {
  transition: all 0.3s;
}
.toast-fade-enter-from, .toast-fade-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}
/* 响应式设计 - 移动端（768px以下） */
@media (max-width: 768px) {
  .notification-badge {
    right: auto;
    padding: 0.3rem 0.4rem;
    border-radius: 0.75rem;
  }

  .notification-badge img {
    width: 20px !important;
    height: 21px !important;
  }

  .badge-count {
    min-width: 18px;
    height: 18px;
    font-size: 0.65rem;
    border-radius: 50%;
  }

  .notification-list {
    position: fixed;
    top: 60px;
    left: 1vw;
    right: 1vw;
    width: 98vw;
    max-width: 98vw;
    max-height: calc(100vh - 80px);
    border-radius: 0.75rem;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  }

  .list-header {
    padding: 0.875rem 1rem;
    font-size: 0.9375rem;
    flex-wrap: wrap;
    gap: 0.5rem;
  }

  .list-header span {
    font-size: 0.9375rem;
    width: 100%;
    margin-bottom: 0.5rem;
  }

  .header-actions {
    width: 100%;
    display: flex;
    gap: 0.5rem;
    justify-content: flex-start;
  }

  .header-actions .el-button {
    flex: 1;
    font-size: 0.75rem;
    padding: 0.4rem 0.75rem;
    border-radius: 0.5rem;
  }

  .close-btn {
    font-size: 1rem;
    padding: 0.25rem;
    flex-shrink: 0;
  }

  .notification-list-content {
    max-height: calc(100vh - 180px);
    padding: 0;
  }

  .notification-list-content li {
    padding: 0.75rem 1rem;
    min-height: 64px;
    gap: 0.75rem;
    border-bottom: 1px solid #f0f0f0;
  }

  .notification-list-content li:last-child {
    border-bottom: none;
  }

  .avatar {
    width: 40px;
    height: 40px;
    margin-right: 0.75rem;
    flex-shrink: 0;
  }

  .content-wrapper {
    flex: 1;
    min-width: 0;
  }

  .notification-content {
    width: 100%;
    font-size: 0.8125rem;
    line-height: 1.4;
    margin-bottom: 0.25rem;
  }

  .nickname {
    font-size: 0.8125rem;
    margin-right: 0.25rem;
  }

  .notification-time {
    font-size: 0.7rem;
    margin-top: 0.25rem;
  }

  .unread-dot {
    width: 8px;
    height: 8px;
    flex-shrink: 0;
    margin-left: 0.5rem;
  }

  .empty-tip {
    padding: 2rem 1rem;
    font-size: 0.875rem;
  }

  .empty-tip i {
    font-size: 1.5rem;
    margin-bottom: 0.75rem;
    display: block;
  }

  .toast-message {
    right: 0.5rem;
    left: 0.5rem;
    top: 60px;
    min-width: auto;
    width: calc(100vw - 1rem);
    max-width: calc(100vw - 1rem);
    padding: 0.75rem 1rem;
    font-size: 0.8125rem;
    border-radius: 0.625rem;
    min-height: 48px;
  }

  .toast-avatar {
    width: 28px;
    height: 28px;
    margin-right: 0.625rem;
    flex-shrink: 0;
  }

  .toast-nickname {
    font-size: 0.8125rem;
    margin-right: 0.25rem;
  }

  .toast-text {
    font-size: 0.8125rem;
    flex: 1;
    min-width: 0;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

/* 响应式设计 - 小屏移动端（480px以下） */
@media (max-width: 480px) {
  .notification-badge {
    padding: 0.25rem 0.3rem;
    border-radius: 0.625rem;
  }

  .notification-badge img {
    width: 18px !important;
    height: 19px !important;
  }

  .badge-count {
    min-width: 16px;
    height: 16px;
    font-size: 0.6rem;
  }

  .notification-list {
    top: 50px;
    left: 0.5vw;
    right: 0.5vw;
    width: 99vw;
    max-width: 99vw;
    max-height: calc(100vh - 70px);
    border-radius: 0.625rem;
  }

  .list-header {
    padding: 0.75rem 0.875rem;
    font-size: 0.875rem;
    gap: 0.4rem;
  }

  .list-header span {
    font-size: 0.875rem;
    margin-bottom: 0.4rem;
  }

  .header-actions {
    gap: 0.4rem;
  }

  .header-actions .el-button {
    font-size: 0.7rem;
    padding: 0.35rem 0.625rem;
    border-radius: 0.4rem;
  }

  .close-btn {
    font-size: 0.9rem;
    padding: 0.2rem;
  }

  .notification-list-content {
    max-height: calc(100vh - 160px);
  }

  .notification-list-content li {
    padding: 0.625rem 0.875rem;
    min-height: 56px;
    gap: 0.625rem;
  }

  .avatar {
    width: 36px;
    height: 36px;
    margin-right: 0.625rem;
  }

  .notification-content {
    font-size: 0.75rem;
    line-height: 1.3;
    margin-bottom: 0.2rem;
  }

  .nickname {
    font-size: 0.75rem;
    margin-right: 0.2rem;
  }

  .notification-time {
    font-size: 0.65rem;
    margin-top: 0.2rem;
  }

  .unread-dot {
    width: 6px;
    height: 6px;
    margin-left: 0.4rem;
  }

  .empty-tip {
    padding: 1.5rem 0.875rem;
    font-size: 0.8125rem;
  }

  .empty-tip i {
    font-size: 1.25rem;
    margin-bottom: 0.625rem;
  }

  .toast-message {
    right: 0.4rem;
    left: 0.4rem;
    top: 50px;
    width: calc(100vw - 0.8rem);
    max-width: calc(100vw - 0.8rem);
    padding: 0.625rem 0.875rem;
    font-size: 0.75rem;
    border-radius: 0.5rem;
    min-height: 44px;
  }

  .toast-avatar {
    width: 24px;
    height: 24px;
    margin-right: 0.5rem;
  }

  .toast-nickname {
    font-size: 0.75rem;
    margin-right: 0.2rem;
  }

  .toast-text {
    font-size: 0.75rem;
  }
}
</style>