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
          <el-icon class="close-btn" @click="showList = false"><Close /></el-icon>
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
              v-if="notification.senderAvatar"
              class="avatar"
              :src="notification.senderAvatar"
              alt="头像"
              @click.stop="goToUserProfile(notification.senderId)"
              :title="'点击进入' + notification.senderNickname + '的主页'"
            />
            <div class="content-wrapper">
              <div class="notification-content">
                <span class="nickname" @click.stop="goToUserProfile(notification.senderId)">{{ notification.senderNickname || '有人' }}</span>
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
import { Message, Close } from '@element-plus/icons-vue'
import request from "@/utils/request.js";
import message from "@/assets/picture/icon/message.png";

const router = useRouter()
const notifications = ref([])
const notificationCount = ref(0)
const isAuthenticated = ref(false)
const token = ref(sessionStorage.getItem('token'))
const socket = ref(null)
const isConnected = ref(false)
const connecting = ref(false)
const showList = ref(false)
const toastMessages = ref([])

const MAX_NOTIFICATIONS = 8

function log(...args) {
  // 统一日志前缀
  console.log('[通知中心]', ...args)
}

const toggleList = () => {
  showList.value = !showList.value
  log('通知弹窗', showList.value ? '打开' : '关闭')
}

onMounted(() => {
  log('组件挂载，准备连接WebSocket')
  if (token.value) {
    connectWebSocket()
    // 获取通知列表
    fetchNotifications()
  } else {
    isAuthenticated.value = false
  }
})

onUnmounted(() => {
  log('组件卸载，断开WebSocket')
  disconnectWebSocket()
})

const connectWebSocket = () => {
  if (!token.value) {
    log('没有token，无法连接WebSocket')
    return
  }
  connecting.value = true
  const wsUrl = `ws://localhost:8080/ws/notification?token=${token.value}`
  log('尝试连接WebSocket:', wsUrl)
  try {
    socket.value = new WebSocket(wsUrl)
  } catch (error) {
    log('WebSocket连接异常:', error)
    handleConnectionError()
    return
  }
  socket.value.onopen = () => {
    log('WebSocket已连接，发送认证消息')
    const authMessage = JSON.stringify({ type: 'auth', token: token.value })
    socket.value.send(authMessage)
  }
  socket.value.onmessage = (event) => {
    log('收到WebSocket消息:', event.data)
    try {
      const data = JSON.parse(event.data)
      log('解析后的消息数据:', data)
      if (data.type === 'auth_response') {
        if (data.success) {
          isAuthenticated.value = true
          isConnected.value = true
          connecting.value = false
          log('WebSocket认证成功')
        } else {
          log('WebSocket认证失败:', data.message)
          handleConnectionError()
        }
      } else if (data.type === 'notificationCount') {
        notificationCount.value = data.data
        log('未读通知数量:', data.data)
      } else if (data.type === 'notification') {
        log('收到新通知数据:', data.data)
        handleNewNotification(data.data);
      } else {
        log('未知消息类型:', data.type)
      }
    } catch (error) {
      log('解析WebSocket消息失败:', error)
    }
  }
  socket.value.onerror = (error) => {
    log('WebSocket错误:', error)
    handleConnectionError()
  }
  socket.value.onclose = (event) => {
    log('WebSocket连接关闭:', event.code, event.reason)
    isConnected.value = false
    connecting.value = false
  }
}

const disconnectWebSocket = () => {
  if (socket.value) {
    socket.value.close()
    socket.value = null
    log('WebSocket已断开')
  }
  isConnected.value = false
  connecting.value = false
}

const handleConnectionError = () => {
  isAuthenticated.value = false
  isConnected.value = false
  connecting.value = false
  ElMessage.error('通知服务连接失败，请刷新页面或稍后重试')
  log('WebSocket连接失败')
}

// 处理新通知
const handleNewNotification = (notificationData) => {
  if (!notificationData || typeof notificationData !== 'object') {
    log('收到无效通知数据:', notificationData);
    return;
  }

  // WebSocket 推送的数据结构与 REST API 获取的结构一致
  // 如果 eventData 是字符串，则解析它
  if (notificationData.eventData && typeof notificationData.eventData === 'string') {
        try {
            notificationData.eventData = JSON.parse(notificationData.eventData);
        } catch (e) {
            log('解析新通知的eventData失败 (websocket):', e, notificationData);
            notificationData.eventData = {}; // 解析失败则置为空对象
        }
    }
    // 确保eventData是一个对象
     if (typeof notificationData.eventData !== 'object' || notificationData.eventData === null) {
         notificationData.eventData = {};
     }

  log('处理新通知对象:', notificationData);

  // 检查是否已经存在该通知，避免重复添加 (通过ID判断，ID应由后端在创建时生成)
  const existingIndex = notifications.value.findIndex(n => n.id === notificationData.id);
  if (existingIndex === -1) {
       // 新通知添加到列表开头，确保最新在顶部
      notifications.value.unshift(notificationData);
      if (notifications.value.length > MAX_NOTIFICATIONS) notifications.value.pop();

      // 收到新通知时，未读计数通常会由后端推送，但前端可以先乐观更新
      // 如果后端推送的计数稍后到达，以前端收到的推送为准
      // 只有当收到的通知是未读时才增加计数
      if (!notificationData.read) {
          notificationCount.value++; // 乐观更新未读计数
      }

  } else {
      log('通知已存在，更新列表中的通知:', notificationData.id);
       // 如果通知已存在（例如，可能是标记已读后后端推送了更新的状态），更新列表中的对应项
       // 注意：这里的更新逻辑需要更健壮，以处理各种可能的字段更新
       // 简单起见，先直接替换，这可能会导致列表滚动位置变化等问题
       // 更好的做法是逐字段更新或使用Vue的forceUpdate (不推荐)
       notifications.value.splice(existingIndex, 1, notificationData);
       // 更新计数（如果已读状态改变）
       // 这里依赖后端推送 notificationCount 更可靠
  }

  // 弹出 Toast 消息
  addToast(notificationData);
  fetchNotifications()
};

// 修改 addToast 方法，确保使用正确的通知对象，并移除多余的 fetchNotifications() 调用
const addToast = (notification) => {
  // 确保 notification 对象有 senderAvatar 和 senderNickname
  const avatar = notification.senderAvatar;
  const nickname = notification.senderNickname || '';
  // 使用 generateNotificationMessage 生成 Toast 消息文本
  const message = generateNotificationMessage(notification);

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
      default:
        // 如果 eventData 中有 message 字段，可能是旧数据格式或系统通知
        return eventData.message || notification.message || '系统通知';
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

// 格式化时间
const formatTime = (timestamp) => {
  if (!timestamp) return ''
  const date = new Date(timestamp)
  return date.toLocaleString()
}

// 点击通知
const handleNotificationClick = async (notification) => {
  // 仅当通知未读且有ID时发送请求
  if (!notification.read && notification.id) {
    try {
      const response = await fetch(`http://localhost:8080/api/notifications/${notification.id}/read`, {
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

  // 评论通知跳转
  // 确保 notification.eventData 是一个对象
  const eventData = notification.eventData || {};
  if (notification.type === 'COMMENT' && eventData.articleId && eventData.commentId) { // 使用大写的 COMMENT
    log('跳转到文章评论区:', eventData.articleId, eventData.commentId);
    router.push({
      name: 'ArticleDetail',
      params: { id: eventData.articleId },
      query: { commentId: eventData.commentId }
    });
  }
  // 其他类型可后续补充，例如点击文章类通知跳转到文章详情页
  if (['LIKE', 'COLLECT', 'ARTICLE_PUBLISH'].includes(notification.type) && eventData.articleId) {
       log('跳转到文章详情页:', eventData.articleId);
       router.push({ name: 'ArticleDetail', params: { id: eventData.articleId } });
   }
};

// 获取通知列表
const fetchNotifications = async () => {
  try {
    const response = await request('api/notifications', {
      headers: {
        'Authorization': `Bearer ${token.value}`
      }
    });
    if (response.code ==="200") {
        // 后端返回的已经是包含 eventData JSON字符串的 Notification 列表
        response.data.forEach(notif => {
             // 为了在列表中显示，需要先处理 eventData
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
        notifications.value = response.data;

        // 强制按创建时间倒序排序，确保最新通知在顶部
        notifications.value.sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());

        notificationCount.value = notifications.value.filter(n => !n.read).length;
        log('获取通知列表成功:', notifications.value);
    } else {
      log('获取通知列表失败:', response.statusText);
    }
  } catch (error) {
    log('获取通知列表失败:', error);
  }
};

const goToUserProfile = (userId) => {
  if (userId) {
     router.push(`/user/${userId}`);
  } else {
     log('用户ID缺失，无法跳转到用户主页');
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
@media (max-width: 768px) {
  .notification-badge {
    /* 移除固定定位，让其在父容器中 */
    /* right: 8px; */
  }
  .notification-list {
    /* 移除固定定位 */
    /* right: 8px; */
    width: 98vw;
    max-width: 98vw;
    right: 0; /* 移动端右对齐 */
  }
  .toast-message {
    right: 8px; /* 移动端右对齐 */
    top: 60px; /* 移动端调整位置 */
  }
}
</style>