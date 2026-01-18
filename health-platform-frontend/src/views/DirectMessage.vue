<template>
  <div class="message-center" :style="{ backgroundImage: `url(${bgImageUrl})` }">
    <!-- 左侧导航栏 -->
    <div class="left-sidebar fade-in">
      <div class="sidebar-header">
        <h2 class="center-title">
          <el-icon><ChatDotRound /></el-icon>
          消息中心
        </h2>
      </div>
      
      <div class="sidebar-menu">
        <div class="menu-item" :class="{ active: activeTab === 'replies' }" @click="switchTab('replies')">
          <div class="menu-content">
            <span class="menu-dot"></span>
            回复我的
          </div>
          <span v-if="unreadReplies > 0" class="unread-badge">{{ unreadReplies }}</span>
        </div>
        <div class="menu-item" :class="{ active: activeTab === 'likes' }" @click="switchTab('likes')">
          <div class="menu-content">
            <span class="menu-dot"></span>
            三互动集
          </div>
          <span v-if="unreadLikes > 0" class="unread-badge">{{ unreadLikes }}</span>
        </div>
        <div class="menu-item" :class="{ active: activeTab === 'notifications' }" @click="switchTab('notifications')">
          <div class="menu-content">
            <span class="menu-dot"></span>
            系统通知
          </div>
          <span v-if="unreadSystemNotifications > 0" class="unread-badge">{{ unreadSystemNotifications }}</span>
        </div>
        <div class="menu-item" :class="{ active: activeTab === 'messages' }" @click="switchTab('messages')">
          <div class="menu-content">
            <span class="menu-dot"></span>
            我的消息
          </div>
          <span v-if="unreadMessages > 0" class="unread-badge">{{ unreadMessages }}</span>
        </div>
        <div class="menu-item" :class="{ active: activeTab === 'settings' }" @click="switchTab('settings')">
          <div class="menu-content">
            <span class="menu-dot"></span>
            消息设置
          </div>
        </div>
      </div>
    </div>

    <!-- 右侧主内容区 -->
    <div class="main-content">
      <!-- 消息列表和聊天区域 -->
      <div class="content-area">
        <!-- 消息列表区域 - 占全宽或部分宽度 -->
        <div class="message-list" :class="{ 'full-width': activeTab !== 'messages' }">
          <div class="list-header fade-in">
            <h4>{{ getListTitle() }}</h4>
            <div class="list-actions">
              <el-button v-if="activeTab === 'replies'" size="small" type="success" plain @click="markAllRepliesAsRead">全部已读</el-button>
              <el-button v-if="activeTab === 'replies'" size="small" type="danger" plain @click="clearAllReplies">清空通知</el-button>
              <el-button v-if="activeTab === 'likes'" size="small" type="success" plain @click="markAllLikesAsRead">全部已读</el-button>
              <el-button v-if="activeTab === 'likes'" size="small" type="danger" plain @click="clearAllLikes">清空通知</el-button>
              <el-button v-if="activeTab === 'notifications'" size="small" type="success" plain @click="markAllNotificationsAsRead">全部已读</el-button>
              <el-button v-if="activeTab === 'notifications'" size="small" type="danger" plain @click="clearAllNotifications">清空通知</el-button>
              <el-button v-if="activeTab === 'messages'" size="small" type="danger" plain @click="clearAllMessages">清空消息</el-button>
            </div>
          </div>
          
          <div class="threads-list">
            <!-- 回复我的 -->
            <div v-if="activeTab === 'replies'" class="notification-list">
              <div v-if="loading" class="loading-state">
                <el-icon class="loading-icon"><Loading /></el-icon>
                <span>加载中...</span>
              </div>
              <div v-else-if="replyNotifications.length === 0" class="empty-state">
                <el-icon><ChatDotRound /></el-icon>
                <p>暂无回复消息</p>
              </div>
              <div v-else class="notification-items">
                <div 
                  v-for="notification in replyNotifications" 
                  :key="notification.id"
                  class="notification-card fade-in"
                  :class="{ 'read': notification.isRead }"
                  @click="handleNotificationClick(notification)"
                >
                  <img 
                    v-if="notification.senderAvatar" 
                    class="avatar" 
                    :src="notification.senderAvatar" 
                    alt="头像"
                  />
                  <div class="content-wrapper">
                    <div class="notification-content">
                      <span class="nickname">{{ notification.senderNickname || '有人' }}</span>
                      <span v-html="getNotificationMessage(notification)"></span>
                      <!-- 评论内容预览 -->
                      <span v-if="notification.type === 'COMMENT' && notification.eventData?.content" class="comment-preview" @click.stop="showCommentDetail(notification)">
                        <span class="comment-text">{{ getCommentPreview(notification.eventData.content) }}</span>
                        <span v-if="notification.eventData.content.length > 50" class="comment-more">点击查看全部</span>
                      </span>
                    </div>
                    <div class="notification-time">{{ formatTime(notification.createdAt) }}</div>
                  </div>
                  <div v-if="!notification.isRead" class="unread-dot"></div>
                </div>
              </div>
            </div>

            <!-- 互动集 -->
            <div v-else-if="activeTab === 'likes'" class="notification-list">
              <div v-if="loading" class="loading-state">
                <el-icon class="loading-icon"><Loading /></el-icon>
                <span>加载中...</span>
              </div>
              <div v-else-if="likeNotifications.length === 0" class="empty-state">
                <el-icon><Star /></el-icon>
                <p>暂无互动消息</p>
              </div>
              <div v-else class="notification-items">
                <div 
                  v-for="notification in likeNotifications" 
                  :key="notification.id"
                  class="notification-card fade-in"
                  :class="{ 'read': notification.isRead }"
                  @click="handleNotificationClick(notification)"
                >
                  <img 
                    v-if="notification.senderAvatar" 
                    class="avatar" 
                    :src="notification.senderAvatar" 
                    alt="头像"
                  />
                  <div class="content-wrapper">
                    <div class="notification-content">
                      <span class="nickname">{{ notification.senderNickname || '有人' }}</span>
                      <span v-html="getNotificationMessage(notification)"></span>
                    </div>
                    <div class="notification-time">{{ formatTime(notification.createdAt) }}</div>
                  </div>
                  <div v-if="!notification.isRead" class="unread-dot"></div>
                </div>
              </div>
            </div>

            <!-- 系统通知 -->
            <div v-else-if="activeTab === 'notifications'" class="notification-list">
              <div v-if="loading" class="loading-state">
                <el-icon class="loading-icon"><Loading /></el-icon>
                <span>加载中...</span>
              </div>
              <div v-else-if="systemNotifications.length === 0" class="empty-state">
                <el-icon><Bell /></el-icon>
                <p>暂无系统通知</p>
              </div>
              <div v-else class="notification-items">
                <div
                  v-for="notification in systemNotifications"
                  :key="notification.id || notification.createdAt"
                  class="notification-card fade-in"
                  :class="{ 'read': notification.isRead }"
                  @click="handleNotificationClick(notification)"
                >
                  <img 
                    class="avatar" 
                    :src="getSystemNotificationAvatar(notification)" 
                    alt="头像"
                  />
                    <div class="content-wrapper">
                    <div class="notification-content">
                      <span class="nickname">{{ '智慧健康社区：' }}</span>
                      <span v-html="getNotificationMessage(notification)"></span>
                    </div>
                    <div class="notification-time">{{ formatTime(notification.createdAt) }}</div>
                  </div>
                  <div v-if="!notification.isRead" class="unread-dot"></div>
                </div>
              </div>
            </div>

            <!-- 我的消息（私信） -->
            <div v-else-if="activeTab === 'messages'" class="threads-list">
              <div v-if="loading" class="loading-state">
                <el-icon class="loading-icon"><Loading /></el-icon>
                <span>加载中...</span>
              </div>
              <div v-else-if="messageThreads.length === 0" class="empty-state">
                <el-icon><ChatDotRound /></el-icon>
                <p>暂无私信消息</p>
              </div>
              <div 
                v-else
                v-for="thread in messageThreads"
                :key="thread.id"
                class="thread-item"
                :class="{ active: selectedThreadId === thread.id, 'is-blocked': blockedUserIds.includes(thread.peerId) }"
                @click="thread.id ? selectThread(thread.id) : createOrSelectThread(thread.peerId)"
                @contextmenu.prevent="handleThreadRightClick($event, thread)"
              >
                <div class="thread-avatar">
                  <el-tooltip content="进入主页" placement="top" effect="dark">
                    <el-avatar 
                      :src="thread.avatar" 
                      :size="40"
                      style="cursor: pointer;"
                      @click.stop="handleAvatarClick(thread.peerId)"
                    >
                    <el-icon><User /></el-icon>
                  </el-avatar>
                  </el-tooltip>
                </div>
                <div class="thread-info">
                  <div class="thread-name" :class="{ 'official-account': thread.peerId === 1 }">
                    {{ thread.name }}
                    <el-tag v-if="blockedUserIds.includes(thread.peerId)" type="info" size="small" effect="plain" style="margin-left:8px;">已拉黑</el-tag>
                  </div>
                  <div class="thread-preview">{{ thread.lastMessage }}</div>
                </div>
                <div class="thread-actions">
                <div v-if="thread.unreadCount > 0" class="unread-count">{{ thread.unreadCount }}</div>
                  <!-- 官方账号显示认证图标，其他用户显示删除按钮 -->
                  <div v-if="thread.peerId === 1" class="official-badge" title="官方认证账号">
                    <svg t="1764880652127" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="9540" width="20" height="20">
                      <path d="M975.858788 367.428692c-52.374488-31.779107-96.124906-108.371873-97.148768-170.276155-1.023862-61.825523-51.153729-104.433942-111.44346-94.786009-60.407868 9.687311-142.395601-20.595381-182.444363-67.22049-40.088142-46.664487-105.615321-46.664487-145.703463 0-40.048763 46.703867-122.075874 76.94718-182.444363 67.338628-60.250351-9.76607-110.537735 32.842348-111.600977 94.667871C144.049532 259.056819 100.377872 335.649586 48.042763 367.428692c-52.374488 31.818486-63.676351 97.148768-25.202761 145.230912 38.434211 48.042763 53.555867 135.149807 33.708693 193.628088-19.965312 58.438902 12.877036 115.893322 72.772973 127.667737 59.974696 11.813794 126.840771 68.677524 148.814429 126.407599 21.81614 57.690695 83.444767 80.333801 136.764359 50.405522 53.477109-30.007038 140.781049-30.007038 194.218778 0 53.319592 29.928279 114.987598 7.285173 136.803738-50.405522 21.855519-57.730075 88.800354-114.593805 148.775049-126.407599 59.935316-11.774415 92.698906-69.228835 72.851732-127.667737-19.965312-58.478282-4.804276-145.585325 33.669314-193.628088 38.276694-48.042763 26.856692-113.412425-25.360279-145.230912zM474.914531 783.589286L248.562232 557.355125l90.493664-90.493664 135.819255 135.819255 226.31292-226.312919 90.493664 90.493664-316.806584 316.767204z" fill="#3afa46" p-id="9541"></path>
                    </svg>
                  </div>
                  <el-button 
                    v-else-if="selectedThreadId === thread.id"
                    :icon="Delete" 
                    circle 
                    size="small" 
                    class="delete-btn"
                    @click.stop="closeThread(thread.id)"
                    title="从消息列表中移除"
                  />
                </div>
              </div>
            </div>

            <!-- 消息设置 -->
            <div v-else-if="activeTab === 'settings'" class="settings-list">
              <div class="setting-item">
                <div class="setting-title">私信保存期限</div>
                <div class="setting-desc">私信消息将保存7天，过期后自动清理。系统每天凌晨3点执行清理任务。</div>
              </div>
              <div class="setting-item">
                <div class="setting-title">私信发送限制</div>
                <div class="setting-desc">未关注用户：对方未回复前最多发送3条消息，回复后可继续正常发送。已关注用户无限制。</div>
              </div>
              <div class="setting-item">
                <div class="setting-title">清空私信说明</div>
                <div class="setting-desc">清空私信只会删除您这边的会话和聊天记录，对方那边的记录不会被删除，对方仍可以看到。发送限制不会重置，仍然基于对方接收到的消息数。删除后无法恢复，请谨慎操作。</div>
              </div>
              <div class="setting-item">
                <div class="setting-title">三互动集</div>
                <div class="setting-desc">"三互动集"是消息中心的一个功能模块，用于集中展示您收到的点赞、收藏、关注等互动消息。当其他用户对您的内容进行点赞、收藏，或关注您时，这些互动消息会显示在"三互动集"中，方便您统一查看和管理。</div>
              </div>
              <div class="setting-item">
                <div class="setting-title">消息撤回</div>
                <div class="setting-desc">撤回消息不会删除记录，仅将内容替换为"撤回了一条消息"。图片/音频消息撤回时会删除物理文件。</div>
              </div>
              <div class="setting-item">
                <div class="setting-title">系统通知</div>
                <div class="setting-desc">系统通知由管理端发送，如密码重置等。通知与通知中心数据同步，已读状态实时更新。</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧聊天区域 - 只在我的消息时显示 -->
        <div class="chat-area" v-if="activeTab === 'messages'">
          <div v-if="!selectedThread" class="empty-chat">
            <div class="empty-icon">
              <el-icon><ChatDotRound /></el-icon>
            </div>
            <h3>开始你们的对话吧</h3>
            <p>发送第一条消息开始聊天</p>
          </div>
          
          <div v-else class="chat-container">
            <!-- 聊天头部 -->
            <div class="chat-header">
              <h4>{{ selectedThread.name }}</h4>
              <el-button 
                type="danger" 
                plain 
                size="small" 
                @click="toggleBlock()"
              >
                {{ isPeerBlocked ? '取消拉黑' : '拉黑' }}
              </el-button>
              <!-- 调试信息 -->
              <div v-if="false" style="font-size:12px;color:#666;margin-top:4px;">
                我拉黑对方: {{ isPeerBlocked }}<br/>
                对方拉黑我: {{ isBlockedByPeer }}
              </div>
            </div>
            
            <!-- 消息区域 -->
            <div class="messages-container" ref="messagesContainer">
              <div v-if="loadingMessages" class="loading-container">
                <el-icon class="loading-icon"><Loading /></el-icon>
                <span>加载消息中...</span>
              </div>
              
              <div v-else-if="messages.length === 0" class="empty-messages">
                <div class="empty-icon">
                  <el-icon><ChatDotRound /></el-icon>
                </div>
                <h3>开始你们的对话吧</h3>
                <p>发送第一条消息开始聊天</p>
              </div>
              
              <div v-else class="messages-list">
                <div 
                  v-for="message in messages" 
                  :key="message.id || message.clientMsgId"
                  :class="['message-wrapper', { 'is-own': message.senderId === currentUserId }]"
                  @contextmenu.prevent="(e) => { if (message.contentType !== 'AUDIO') handleRightClick(e, message) }"
                >
                  <div class="message-bubble">
                    <!-- 悬浮撤回按钮（仅自己消息且未撤回） -->
                    <button
                      v-if="message.senderId === currentUserId && !isMessageRecalled(message)"
                      class="recall-btn"
                      @click.stop="recallMessageById(message.id || message.clientMsgId)"
                      title="撤回"
                    >
                      撤回
                    </button>
                    <!-- 失败标记（在头像左边） -->
                    <div v-if="message.senderId === currentUserId && (message.failedReason === 'BLOCKED' || message.failedReason === 'BLOCKED_BY_ME')" class="message-failed-mark">
                      <el-tooltip 
                        :content="message.failedReason === 'BLOCKED' ? '你已被对方拉黑' : '你已拉黑对方'" 
                        placement="top"
                      >
                        <el-icon class="failed-icon" style="color:#ef4444;font-size:20px;">
                          <WarningFilled />
                        </el-icon>
                      </el-tooltip>
                    </div>
                    
                    <!-- 用户头像 -->
                    <div class="message-avatar">
                      <el-avatar :src="getMessageAvatar(message)" :size="32">
                        <el-icon><User /></el-icon>
                      </el-avatar>
                    </div>
                    <div class="message-content">
                      <div v-if="isMessageRecalled(message)" class="recalled-content">
                        {{ message.content || '[撤回了一条消息]' }}
                      </div>
                      <div v-else-if="message.contentType === 'TEXT'" class="text-content">
                        {{ message.content }}
                      </div>
                      <div v-else-if="message.contentType === 'IMAGE'" class="image-content">
                        <!-- 解析图片URL和文字说明 -->
                        <div v-if="isImageWithCaption(message.content)" class="image-with-caption">
                          <el-image 
                            :src="getImageUrl(getImageUrlFromContent(message.content))" 
                            :preview-src-list="[getImageUrl(getImageUrlFromContent(message.content))]"
                            fit="cover"
                            class="message-image"
                            :style="{ width: '120px', height: '120px' }"
                            :z-index="3000"
                            :preview-teleported="true"
                            :lazy="false"
                          >
                            <template #error>
                              <div class="image-error">
                                <el-icon><Picture /></el-icon>
                                <span>加载失败</span>
                              </div>
                            </template>
                          </el-image>
                          <div v-if="getCaptionFromContent(message.content)" class="image-caption">
                            {{ getCaptionFromContent(message.content) }}
                          </div>
                        </div>
                        <el-image 
                          v-else
                          :src="getImageUrl(message.content)" 
                          :preview-src-list="[getImageUrl(message.content)]"
                          fit="cover"
                          class="message-image"
                          :style="{ width: '120px', height: '120px' }"
                          :z-index="3000"
                          :preview-teleported="true"
                          :lazy="false"
                        >
                          <template #error>
                            <div class="image-error">
                              <el-icon><Picture /></el-icon>
                              <span>加载失败</span>
                            </div>
                          </template>
                        </el-image>
                      </div>
                      <div 
                        v-else-if="message.contentType === 'AUDIO'" 
                        class="audio-content"
                      >
                        <!-- 检查是否包含文字（格式：audioUrl|textContent） -->
                        <div v-if="isAudioWithText(message.content)" class="audio-with-text">
                        <audio 
                            controls 
                            class="message-audio"
                            :src="getAudioUrl(getAudioUrlFromContent(message.content))"
                          >
                            您的浏览器不支持音频播放
                          </audio>
                          <div v-if="getTextFromAudioContent(message.content)" class="audio-text">
                            {{ getTextFromAudioContent(message.content) }}
                          </div>
                        </div>
                        <audio 
                          v-else
                          controls 
                          class="message-audio"
                          :src="getAudioUrl(message.content)"
                        >
                          您的浏览器不支持音频播放
                        </audio>
                      </div>
                      
                      <div v-else-if="message.contentType === 'EMOJI'" class="emoji-content">
                        {{ message.content }}
                      </div>
                    </div>
                    <div class="message-meta">
                      <span class="message-datetime">{{ formatDateTime(message.createdAt) }}</span>
                      <span v-if="message.senderId === currentUserId && !message.failedReason" class="message-status">
                        <el-icon v-if="message.isRead"><Check /></el-icon>
                        <el-icon v-else><Clock /></el-icon>
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 右键菜单 -->
            <div 
              v-if="showContextMenu" 
              class="context-menu"
              :style="{ left: contextMenuPosition.x + 'px', top: contextMenuPosition.y + 'px' }"
              @click.stop
            >
              <div 
                v-if="contextMessageId"
                class="context-menu-item"
                @click="recallMessage"
              >
                撤回
              </div>
            </div>
            
            
            <!-- 消息限制提示 -->
            <!-- 限制提示：未关注且对方未回复 -->
            <div v-if="!isFollowing && remainingMessages >= 0 && remainingMessages <= 3" class="message-limit-banner">
              <el-icon><Warning /></el-icon>
              <span>对方未回复之前最多只能发送3条消息，剩余{{ remainingMessages }}条</span>
            </div>
            <!-- 无限制提示：已关注对方 -->
            <div v-if="isFollowing && remainingMessages === -1" class="message-unlimit-banner">
              <el-icon><Check /></el-icon>
              <span>已关注对方，可以无限发送消息</span>
            </div>
            <!-- 无限制提示：对方已回复 -->
            <div v-if="!isFollowing && remainingMessages === -1" class="message-unlimit-banner">
              <el-icon><Check /></el-icon>
              <span>对方已回复，可以无限发送消息</span>
            </div>
            
            <!-- 输入区域 -->
            <div class="input-area">
              <!-- 表情选择器 - 左侧抽屉 -->
              <transition name="slide-left">
                <div v-if="showEmojiPicker" class="emoji-picker-drawer">
                  <div class="emoji-picker-header">
                    <span>选择表情</span>
                    <el-button 
                      size="small" 
                      type="link" 
                      @click="showEmojiPicker = false"
                      class="close-emoji-btn"
                    >
                      ✕
                    </el-button>
                  </div>
                  <div class="emoji-picker-content">
                    <EmojiPicker @select="insertEmoji" />
                  </div>
                </div>
              </transition>
              
              <div class="input-toolbar">
                <el-tooltip content="表情包" placement="top">
                <el-button 
                  @click="showEmojiPicker = !showEmojiPicker"
                  circle
                  size="small"
                  class="tool-btn emoji-btn"
                  :type="showEmojiPicker ? 'primary' : 'default'"
                >
                  😊
                </el-button>
                </el-tooltip>
                <el-tooltip content="上传图片" placement="top">
                <el-upload
                  :action="uploadUrl"
                  :headers="uploadHeaders"
                  :show-file-list="false"
                  :on-success="handleImageUpload"
                  :on-error="handleImageUploadError"
                  :before-upload="beforeUpload"
                  accept="image/*"
                  :disabled="!canSendMessage"
                >
                  <el-button :icon="Picture" circle size="small" class="tool-btn" :disabled="!canSendMessage" />
                </el-upload>
                </el-tooltip>

                <!-- 视频功能已下线 -->

                <el-tooltip content="截图" placement="top">
                <el-button
                  :icon="Camera"
                  circle
                  size="small"
                  class="tool-btn"
                  @click="ElMessage.info('截图功能开发中')"
                />
                </el-tooltip>

                <el-tooltip content="附件" placement="top">
                <el-button 
                  :icon="Paperclip"
                  circle
                  size="small"
                  class="tool-btn"
                  @click="ElMessage.info('附件发送功能开发中，当前为占位按钮')"
                />
                </el-tooltip>
              </div>
              
              <!-- 语音输入录音状态提示 -->
              <div v-if="isVoiceRecording" class="recording-indicator">
                <div class="recording-animation">
                  <div class="recording-dot"></div>
                </div>
                <span class="recording-text">正在录音中，请说话... ({{ voiceInputRecordingDuration }}秒)</span>
                <el-button 
                  text 
                  size="small"
                  class="cancel-recording-btn" 
                  @click="cancelRecording"
                >
                  <el-icon><Close /></el-icon>
                  取消
                </el-button>
                <el-button 
                  text 
                  size="small" 
                  class="stop-recording-btn" 
                  @click="stopVoiceInput"
                >
                  <el-icon><Check /></el-icon>
                  完成
                </el-button>
              </div>

              <!-- 图片预览 -->
              <div v-if="selectedImage" class="image-preview">
                <div class="preview-wrapper">
                  <el-image 
                    :src="getImageUrl(selectedImage)" 
                    fit="cover"
                    class="preview-image"
                    :style="{ width: '80px', height: '80px' }"
                  >
                    <template #error>
                      <div class="image-error">
                        <el-icon><Picture /></el-icon>
                        <span>加载失败</span>
                      </div>
                    </template>
                  </el-image>
                  <el-button
                    :icon="Close"
                    circle
                    size="small"
                    class="remove-preview-btn"
                    @click="selectedImage = null"
                  />
                </div>
              </div>
              
              <div class="input-container">
                <div class="input-wrapper">
                <el-input
                  v-model="newMessage"
                  placeholder="输入消息..."
                  @keyup.enter="sendMessage"
                  :disabled="!canSendMessage"
                  class="message-input"
                  type="textarea"
                  :rows="1"
                  :autosize="{ minRows: 1, maxRows: 3 }"
                />
                  <el-tooltip content="点击开始语音输入" placement="top">
                    <button 
                      class="voice-btn" 
                      :class="{ 'recording': isVoiceRecording }"
                      @click="toggleVoiceInput"
                      :disabled="!canSendMessage"
                    >
                      <el-icon><Microphone /></el-icon>
                    </button>
                  </el-tooltip>
                </div>
                <button 
                  class="send-btn" 
                  @click="sendMessage"
                  :disabled="!canSendMessage || (!newMessage.trim() && !selectedImage)"
                >
                  发送
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- 拉黑确认对话框 -->
  <el-dialog
    v-model="showBlockDialog"
    title="拉黑用户"
    width="400px"
    :show-close="true"
  >
    <div style="margin-bottom: 20px;">
      <p>确定要拉黑该用户吗？</p>
      <p style="color: #999; font-size: 14px; margin-top: 10px;">
        拉黑后，对方将无法再向你发送消息，同时你将无法向对方发送消息。
      </p>
    </div>
    <template #footer>
      <el-button @click="showBlockDialog = false">取消</el-button>
      <el-button type="danger" @click="blockUser">确定拉黑</el-button>
    </template>
  </el-dialog>

  <!-- 评论详情弹窗 -->
  <el-dialog
    v-model="showCommentDialog"
    title="评论详情"
    width="500px"
    :show-close="true"
  >
    <div v-if="selectedComment" style="padding: 10px 0;">
      <div style="margin-bottom: 15px;">
        <span style="font-weight: 600; color: #333;">{{ selectedComment.senderNickname || '有人' }}</span>
        <span style="color: #666; margin-left: 10px;">评论了你的文章《{{ selectedComment.eventData?.articleTitle || '未知文章' }}》</span>
      </div>
      <div style="background: #f5f5f5; padding: 15px; border-radius: 8px; line-height: 1.6; color: #333;">
        {{ selectedComment.eventData?.content || '暂无内容' }}
      </div>
    </div>
    <template #footer>
      <el-button @click="showCommentDialog = false">关闭</el-button>
      <el-button type="primary" @click="goToArticleFromComment">查看文章</el-button>
    </template>
  </el-dialog>

  <!-- 线程右键菜单 -->
  <div
    v-if="threadContextMenuVisible && contextThread"
    class="thread-context-menu"
    :style="{ left: threadContextMenuPosition.x + 'px', top: threadContextMenuPosition.y + 'px' }"
    @click.stop
  >
    <div class="context-menu-item" @click="removeThreadFromList(contextThread.id)">
      <el-icon><Delete /></el-icon>
      <span>从消息列表中移除</span>
    </div>
  </div>

  <!-- 语音发送选择对话框 - 抽屉式弹窗 -->
  <transition name="slide-left">
    <div v-if="showVoiceSendDialog" class="voice-send-drawer">
      <div class="voice-send-header">
        <span>选择发送方式</span>
        <el-button 
          size="small" 
          type="link" 
          @click="cancelVoiceSend"
          class="close-voice-btn"
        >
          ✕
        </el-button>
      </div>
      <div class="voice-send-content">
        <div class="voice-preview">
          <div v-if="recordedAudioBlob" class="audio-preview">
            <div class="audio-info">
              <el-icon><Microphone /></el-icon>
              <span>{{ voiceInputRecordingDuration }}秒</span>
            </div>
            <audio 
              controls 
              class="preview-audio"
              :src="recordedAudioUrl"
            >
              您的浏览器不支持音频播放
            </audio>
          </div>
          <div v-if="recordedText.trim()" class="text-preview">
            <p class="text-label">识别文字：</p>
            <p class="text-content">{{ recordedText }}</p>
          </div>
          <div v-if="!recordedAudioBlob && !recordedText.trim()" class="empty-preview">
            未录制到有效内容
          </div>
        </div>
        
        <div class="send-options">
          <button 
            class="voice-send-btn"
            :disabled="!recordedAudioBlob"
            @click="sendVoiceOnly"
          >
            发送语音
          </button>
          <button 
            class="voice-send-btn"
            :disabled="!recordedText.trim()"
            @click="sendTextOnly"
          >
            发送文字
          </button>
          <button 
            class="voice-send-btn success"
            :disabled="!recordedAudioBlob || !recordedText.trim()"
            @click="sendVoiceAndText"
          >
            同时发送
          </button>
        </div>
      </div>
    </div>
  </transition>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  ChatDotRound,
  Bell,
  More,
  User,
  Close,
  Loading,
  Warning,
  Picture,
  Right,
  Check,
  Clock,
  Star,
  StarFilled,
  ChatLineRound,
  CircleClose,
  WarningFilled,
  Camera,
  Paperclip,
  Microphone,
  Delete,
  Download
} from '@element-plus/icons-vue'
import request from '@/utils/request'
import wsManager from '@/utils/websocket'
import { emitter } from '@/utils/eventBus.js'
import EmojiPicker from '@/components/EmojiPicker.vue'
import feedbackBackground from '@/assets/picture/food/feedback.png'
import uploadAxios from '@/utils/uploadAxios'
import { getFileUrl, getImageUrl as getFileImageUrl } from '@/utils/filePath'
import systemLogo from '@/assets/picture/logo/logo.png'

// 路由和参数
const route = useRoute()
const router = useRouter()

// 响应式数据
const activeTab = ref('messages')
const selectedThreadId = ref(null)
const loading = ref(false)
const loadingMessages = ref(false)
const messages = ref([])
const newMessage = ref('')
const selectedImage = ref(null)  // 选中的图片URL
const selectedAudio = ref(null)  // 选中的音频URL
const isVoiceRecording = ref(false)  // 是否正在录制（语音识别状态）
const recordedAudioBlob = ref(null)  // 录制完成的音频Blob
const recordedAudioUrl = ref('')  // 录制音频的预览URL（用于播放）
const recordedText = ref('')  // 录制时识别的文字
const showVoiceSendDialog = ref(false)  // 显示语音发送选择对话框
const showContextMenu = ref(false)
const contextMenuPosition = ref({ x: 0, y: 0 })
const contextMessageId = ref(null)
const messageThreads = ref([])
const replyNotifications = ref([])
const likeNotifications = ref([])
const systemNotifications = ref([])
const currentUserInfo = ref(null)
const isFollowing = ref(false)
const followLoading = ref(false)
const remainingMessages = ref(3)
const showEmojiPicker = ref(false)
const messagesContainer = ref(null)
const showBlockDialog = ref(false)
const isBlocking = ref(false)
const showCommentDialog = ref(false)
const selectedComment = ref(null)
const blockedUserIds = ref([])  // 我拉黑了哪些人
const blockedByUserIds = ref([])  // 我被哪些人拉黑了


const isPeerBlocked = computed(() => {
  const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
  if (!currentThread) return false
  // 检查我是否拉黑了对方（用于显示按钮状态）
  return blockedUserIds.value.includes(currentThread.peerId)
})

// 我被对方拉黑（对方拉黑了我）的标识，用于显示失败的消息和红色叹号
const isBlockedByPeer = computed(() => {
  const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
  if (!currentThread) return false
  return blockedByUserIds.value.includes(currentThread.peerId)
})

const toggleBlock = async () => {
  const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
  if (!currentThread) return
  const peerId = currentThread.peerId
  try {
    if (blockedUserIds.value.includes(peerId)) {
      await request.delete(`/api/users/${peerId}/block`)
      blockedUserIds.value = blockedUserIds.value.filter(id => id !== peerId)
      ElMessage.success('已取消拉黑')
    } else {
      await request.post(`/api/users/${peerId}/block`)
      blockedUserIds.value.push(peerId)
      ElMessage.success('已拉黑该用户')
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

// 背景图片
const bgImageUrl = ref(feedbackBackground)

// 当前用户信息
const currentUserId = ref(null)

// 未读消息计数
const unreadReplies = ref(0)
const unreadLikes = ref(0)
const unreadSystemNotifications = ref(0)
const unreadMessages = ref(0)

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
    // 如果是封禁通知，使用特殊标识
    const id = isBanNotification ? `ban_${notificationId}` : notificationId
    processedNotificationIds.value.add(id)
    saveProcessedNotifications()
  }
}

// 检查通知是否已处理
const isNotificationProcessed = (notificationId, isBanNotification = false) => {
  if (!notificationId) return false
  // 如果是封禁通知，检查两种格式（带ban_前缀和原始ID）
  if (isBanNotification) {
    return processedNotificationIds.value.has(`ban_${notificationId}`) || 
           processedNotificationIds.value.has(notificationId)
  }
  return processedNotificationIds.value.has(notificationId)
}

// 清除封禁相关的处理记录（解封后调用）
const clearBanNotificationRecords = () => {
  // 清除所有以 ban_ 开头的处理记录
  const idsToRemove = []
  processedNotificationIds.value.forEach(id => {
    if (typeof id === 'string' && id.startsWith('ban_')) {
      idsToRemove.push(id)
    }
  })
  idsToRemove.forEach(id => processedNotificationIds.value.delete(id))
  saveProcessedNotifications()
  console.log('已清除封禁通知处理记录，清除数量:', idsToRemove.length)
}

// 计算属性
const selectedThread = computed(() => {
  if (!selectedThreadId.value) return null
  return messageThreads.value.find(t => t.id === selectedThreadId.value) || null
})

const canSendMessage = computed(() => {
  const canSend = isFollowing.value || remainingMessages.value === -1 || remainingMessages.value > 0
  console.log('[canSendMessage] 检查发送权限:', {
    isFollowing: isFollowing.value,
    remainingMessages: remainingMessages.value,
    canSend: canSend
  })
  return canSend
})

const uploadUrl = computed(() => '/api/dm/image')
const uploadHeaders = computed(() => {
  const token = sessionStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

// 方法
const getTabTitle = () => {
  const titles = {
    replies: '回复我的',
    likes: '收到的赞',
    notifications: '系统通知',
    messages: '我的消息',
    settings: '消息设置'
  }
  return titles[activeTab.value] || '我的消息'
}

const getListTitle = () => {
  const titles = {
    replies: '回复我的',
    likes: '互动集',
    notifications: '系统通知',
    messages: '近期消息',
    settings: '设置选项'
  }
  return titles[activeTab.value] || '近期消息'
}

const getEmptyTitle = () => {
  const titles = {
    replies: '暂无回复消息',
    likes: '暂无互动消息',
    notifications: '系统通知功能开发中',
    settings: '消息设置'
  }
  return titles[activeTab.value] || '暂无消息'
}

const getEmptyDesc = () => {
  const descs = {
    replies: '当有人回复你的评论时会显示在这里',
    likes: '当有点赞、收藏或关注时会显示在这里',
    notifications: '系统通知功能正在开发中',
    settings: '管理你的消息设置'
  }
  return descs[activeTab.value] || '暂无消息'
}

const switchTab = async (tab) => {
  activeTab.value = tab
  selectedThreadId.value = null
  
  if (tab === 'messages') {
    await loadMessageThreads()
  } else if (tab === 'replies') {
    await loadReplyNotifications()
  } else if (tab === 'likes') {
    await loadLikeNotifications()
  } else if (tab === 'notifications') {
    await loadSystemNotifications()
  }
}

// 检查用户当前的真实封禁状态
const checkUserBanStatus = async () => {
  try {
    const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}')
    if (!userInfo.id) {
      return false // 没有用户ID，返回未封禁
    }
    
    // 调用后端API获取最新的用户信息（包括封禁状态）
    const response = await request.get(`/api/user/${userInfo.id}`)
    if (response.code === '200' && response.data) {
      const isBanned = response.data.isBanned === true || response.data.isBanned === 'true'
      
      // 如果用户已解封，清除封禁相关的处理记录
      if (!isBanned) {
        clearBanNotificationRecords()
        // 更新 sessionStorage 中的用户信息
        const updatedUserInfo = { ...userInfo, isBanned: false, banUntil: null, banReason: null }
        sessionStorage.setItem('userInfo', JSON.stringify(updatedUserInfo))
        currentUserInfo.value = updatedUserInfo
      } else {
        // 如果用户被封禁，更新 sessionStorage 中的用户信息
        const updatedUserInfo = { 
          ...userInfo, 
          isBanned: true,
          banUntil: response.data.banUntil || null,
          banReason: response.data.banReason || null
        }
        sessionStorage.setItem('userInfo', JSON.stringify(updatedUserInfo))
        currentUserInfo.value = updatedUserInfo
      }
      
      return isBanned
    }
    return false
  } catch (error) {
    console.error('检查用户封禁状态失败:', error)
    // 如果检查失败，假设用户未封禁（避免误判）
    return false
  }
}

const loadCurrentUserInfo = async () => {
  try {
    const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}')
    currentUserId.value = userInfo.id
    currentUserInfo.value = userInfo
    console.log('当前用户信息:', userInfo)
    
    // 检查用户当前的真实封禁状态
    await checkUserBanStatus()
  } catch (error) {
    console.error('加载当前用户信息失败:', error)
  }
}

const loadReplyNotifications = async () => {
  try {
    loading.value = true
    const response = await request.get('/api/notifications')
    if (response.code === '200') {
      // 处理每个通知的 eventData
      const processedNotifications = response.data.map(notif => {
        // 统一字段名：后端返回可能是 read 或 isRead
        notif.isRead = notif.read !== undefined ? notif.read : notif.isRead
        notif.isRead = notif.isRead !== undefined ? notif.isRead : false
        
        // 解析 eventData
        if (notif.eventData && typeof notif.eventData === 'string') {
          try {
            notif.eventData = JSON.parse(notif.eventData)
          } catch (e) {
            console.error('解析 eventData 失败:', e)
            notif.eventData = {}
          }
        }
        
        // 确保 eventData 是对象
        if (typeof notif.eventData !== 'object' || notif.eventData === null) {
          notif.eventData = {}
        }
        
        return notif
      })
      
      // 过滤出评论类型的通知（所有 COMMENT 类型的都是回复或评论）
      replyNotifications.value = processedNotifications.filter(notif => 
        notif.type === 'COMMENT'
      )
      
      // 计算未读数量
      unreadReplies.value = replyNotifications.value.filter(n => !n.isRead).length
      
      console.log('加载的回复通知数量:', replyNotifications.value.length)
    }
  } catch (error) {
    console.error('加载回复通知失败:', error)
    ElMessage.error('加载回复通知失败')
  } finally {
    loading.value = false
  }
}

const loadLikeNotifications = async () => {
  try {
    loading.value = true
    const response = await request.get('/api/notifications')
    if (response.code === '200') {
      // 处理每个通知的 eventData
      const processedNotifications = response.data.map(notif => {
        // 统一字段名：后端返回可能是 read 或 isRead
        notif.isRead = notif.read !== undefined ? notif.read : notif.isRead
        notif.isRead = notif.isRead !== undefined ? notif.isRead : false
        
        // 解析 eventData
        if (notif.eventData && typeof notif.eventData === 'string') {
          try {
            notif.eventData = JSON.parse(notif.eventData)
          } catch (e) {
            console.error('解析 eventData 失败:', e)
            notif.eventData = {}
          }
        }
        
        // 确保 eventData 是对象
        if (typeof notif.eventData !== 'object' || notif.eventData === null) {
          notif.eventData = {}
        }
        
        return notif
      })
      
      // 过滤出互动类型的通知：点赞、收藏、关注
      likeNotifications.value = processedNotifications
        .filter(notif => 
          notif.type === 'LIKE' || notif.type === 'COLLECT' || notif.type === 'FOLLOW'
        )
        .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt)) // 按时间倒序，最新的在前面
      
      // 计算未读数量
      unreadLikes.value = likeNotifications.value.filter(n => !n.isRead).length
      
      console.log('加载的互动通知数量:', likeNotifications.value.length)
    }
  } catch (error) {
    console.error('加载点赞通知失败:', error)
    ElMessage.error('加载点赞通知失败')
  } finally {
    loading.value = false
  }
}

// 密码重置通知自动删除定时器
// 注：通知定时删除由后端处理

// 加载系统通知（包含管理员系统通知，如密码重置）
const loadSystemNotifications = async () => {
  try {
    loading.value = true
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
      // 系统通知：只显示系统发送的通知（senderId为null或type为PASSWORD_RESET或SYSTEM_NOTIFICATION）
      // 系统通知的判断标准：
      // 1. type === 'PASSWORD_RESET'（密码重置通知）
      // 2. type === 'SYSTEM_NOTIFICATION'（管理员发送的系统通知）
      // 3. senderId === null 或 senderId === undefined（系统发送的通知）
      // 4. senderNickname 是系统名称（可选，作为额外判断）
      systemNotifications.value = processed.filter(n => {
        // 明确是系统通知类型（如密码重置、系统通知）
        if (n.type === 'PASSWORD_RESET' || n.type === 'SYSTEM_NOTIFICATION') return true
        // 系统发送的通知（senderId为null）
        if (!n.senderId || n.senderId === null) return true
        // 排除所有用户互动通知（点赞、收藏、关注、评论等）
        if (n.type === 'LIKE' || n.type === 'COLLECT' || n.type === 'FOLLOW' || n.type === 'COMMENT' || n.type === 'DIRECT_MESSAGE') return false
        // 其他有senderId的通知都是用户发送的，不应该显示在系统通知中
        return false
      }).sort((a,b) => new Date(b.createdAt) - new Date(a.createdAt))

      unreadSystemNotifications.value = systemNotifications.value.filter(n => !n.isRead).length
      
      // 先检查用户当前的真实封禁状态
      const isUserBanned = await checkUserBanStatus()
      
      // 如果用户已解封，清除封禁相关的处理记录，并跳过所有封禁通知的处理
      if (!isUserBanned) {
        clearBanNotificationRecords()
      }
      
      // 检测封禁通知和警告通知（只处理未处理过的新通知）
      systemNotifications.value.forEach(notif => {
        const notificationId = notif.id || notif.createdAt || `${notif.title}_${notif.createdAt}`
        
        const eventData = notif.eventData || {}
        const title = (eventData.title || notif.title || '').toString()
        const message = (eventData.message || eventData.content || notif.content || '').toString()
        
        // 只有明确说明"已被封禁"、"账号已被封禁"、"永久封禁"等才认为是封禁通知
        const isBanNotification = (title.includes('已被封禁') || message.includes('已被封禁') ||
                                  title.includes('账号已被封禁') || message.includes('账号已被封禁') ||
                                  title.includes('永久封禁') || message.includes('永久封禁')) &&
                                  !title.includes('警告') && !message.includes('警告')
        
        // 警告通知（包含"警告"、"提醒"等，但不包含"已被封禁"）
        const isWarningNotification = (title.includes('警告') || message.includes('警告') ||
                                      title.includes('提醒') || message.includes('提醒') ||
                                      title.includes('违规') || message.includes('违规')) &&
                                      !isBanNotification
        
        // 处理封禁通知
        if (isBanNotification) {
          // 如果用户已解封，跳过所有封禁通知的处理（即使通知未处理过）
          if (!isUserBanned) {
            // 用户已解封，标记封禁通知为已处理，避免再次弹窗
            markNotificationAsProcessed(notificationId, true)
            return
          }
          
          // 如果通知已处理过，跳过弹窗
          if (isNotificationProcessed(notificationId, true)) {
            return
          }
          
          // 用户确实被封禁，且通知未处理过，弹窗提示
          handleBanNotification(notif, notificationId)
          return
        }
        
        // 处理警告通知
        if (isWarningNotification) {
          // 如果通知已处理过，跳过弹窗
          if (isNotificationProcessed(notificationId, false)) {
            return
          }
          
          // 警告通知，只显示提示，不强制退出
          handleWarningNotification(notif, notificationId)
          return
        }
      })
      
      // 注：通知的定时删除由后端处理
    }
  } catch (e) {
    console.error('加载系统通知失败:', e)
  } finally {
    loading.value = false
  }
}

// 注：通知的定时删除由后端定时任务处理，前端不主动删除

// 预加载回复未读数量（不加载详细列表）
const loadReplyNotificationsCount = async () => {
  try {
    const response = await request.get('/api/notifications')
    if (response.code === '200') {
      const processedNotifications = response.data.map(notif => {
        notif.isRead = notif.read !== undefined ? notif.read : notif.isRead
        notif.isRead = notif.isRead !== undefined ? notif.isRead : false
        if (notif.eventData && typeof notif.eventData === 'string') {
          try {
            notif.eventData = JSON.parse(notif.eventData)
          } catch (e) {
            notif.eventData = {}
          }
        }
        if (typeof notif.eventData !== 'object' || notif.eventData === null) {
          notif.eventData = {}
        }
        return notif
      })
      const commentNotifications = processedNotifications.filter(notif => notif.type === 'COMMENT')
      unreadReplies.value = commentNotifications.filter(n => !n.isRead).length
    }
  } catch (error) {
    console.error('加载回复未读数量失败:', error)
  }
}

// 预加载点赞未读数量（不加载详细列表）
const loadLikesNotificationsCount = async () => {
  try {
    const response = await request.get('/api/notifications')
    if (response.code === '200') {
      const processedNotifications = response.data.map(notif => {
        notif.isRead = notif.read !== undefined ? notif.read : notif.isRead
        notif.isRead = notif.isRead !== undefined ? notif.isRead : false
        if (notif.eventData && typeof notif.eventData === 'string') {
          try {
            notif.eventData = JSON.parse(notif.eventData)
          } catch (e) {
            notif.eventData = {}
          }
        }
        if (typeof notif.eventData !== 'object' || notif.eventData === null) {
          notif.eventData = {}
        }
        return notif
      })
      const likeNotifications = processedNotifications.filter(notif => 
        notif.type === 'LIKE' || notif.type === 'COLLECT' || notif.type === 'FOLLOW'
      )
      unreadLikes.value = likeNotifications.filter(n => !n.isRead).length
    }
  } catch (error) {
    console.error('加载点赞未读数量失败:', error)
  }
}

const loadMessageThreads = async () => {
  try {
    loading.value = true
    // 确保 currentUserId 已初始化（如果还没有，从 sessionStorage 读取）
    if (!currentUserId.value) {
      const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}')
      currentUserId.value = userInfo.id
    }

    // 调用真实的API获取私信会话列表
    const response = await request.get('/api/dm/threads')
    if (response && response.data) {
      // 使用Map按peerId去重，保留每个peerId最新的会话
      const threadMap = new Map()
      response.data.forEach(thread => {
        const peerId = thread.peer.id
        if (!threadMap.has(peerId) || thread.threadId > threadMap.get(peerId).threadId) {
          threadMap.set(peerId, thread)
        }
      })
      const threads = Array.from(threadMap.values()).map(thread => ({
        id: thread.threadId, // 使用threadId作为会话ID
        peerId: thread.peer.id, // 对等用户的ID（用于选择会话）
        name: thread.peer.nickname,
        avatar: thread.peer.avatar || '/default-avatar.jpg',
        lastMessage: thread.lastMessagePreview || '暂无消息',
        unreadCount: thread.unreadCount || 0
      }))
      
      // 如果当前登录用户是官方账号（ID为1），则不显示官方账号
      const isCurrentUserOfficial = currentUserId.value === 1 || Number(currentUserId.value) === 1

      if (isCurrentUserOfficial) {
        // 当前用户是官方账号，过滤掉所有peerId为1的会话
        messageThreads.value = threads.filter(t => t.peerId !== 1)
      } else {
        // 将官方账号（ID为1）排到最前面
        const officialThread = threads.find(t => t.peerId === 1)
        const otherThreads = threads.filter(t => t.peerId !== 1)
        messageThreads.value = officialThread ? [officialThread, ...otherThreads] : threads

        // 如果没有官方账号的会话，添加默认的官方账号会话
        if (!officialThread) {
          try {
            // 获取官方账号信息
            const officialUserResponse = await request.get('/api/user/1')
            if (officialUserResponse && (officialUserResponse.code === '200' || officialUserResponse.success)) {
              const officialUser = officialUserResponse.data || officialUserResponse
              const defaultOfficialThread = {
                id: null, // 没有真实会话ID，使用null
                peerId: 1, // 官方账号ID
                name: officialUser.nickname || '官方账号',
                avatar: officialUser.avatar || '/default-avatar.jpg',
                lastMessage: '暂无消息',
                unreadCount: 0
              }
              // 将官方账号插入到最前面
              messageThreads.value = [defaultOfficialThread, ...messageThreads.value]
            }
          } catch (error) {
            console.warn('获取官方账号信息失败，使用默认信息:', error)
            // 如果获取失败，使用默认信息
            const defaultOfficialThread = {
              id: null,
              peerId: 1,
              name: '官方账号',
              avatar: '/default-avatar.jpg',
              lastMessage: '暂无消息',
              unreadCount: 0
            }
            messageThreads.value = [defaultOfficialThread, ...messageThreads.value]
          }
        }
      }
      
      // 计算未读消息总数
      unreadMessages.value = messageThreads.value.reduce((sum, thread) => sum + (thread.unreadCount || 0), 0)
      
      // 不自动选择任何会话，只有在通过私信按钮进入时（createOrSelectThread）才会选择
    } else {
      // 确保 currentUserId 已初始化（如果还没有，从 sessionStorage 读取）
      if (!currentUserId.value) {
        const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}')
        currentUserId.value = userInfo.id
      }

      // 如果没有数据，也要显示官方账号（除非当前用户是官方账号）
      const isCurrentUserOfficial = currentUserId.value === 1 || Number(currentUserId.value) === 1

      if (!isCurrentUserOfficial) {
        try {
          // 获取官方账号信息
          const officialUserResponse = await request.get('/api/user/1')
          if (officialUserResponse && (officialUserResponse.code === '200' || officialUserResponse.success)) {
            const officialUser = officialUserResponse.data || officialUserResponse
            messageThreads.value = [{
              id: null,
              peerId: 1,
              name: officialUser.nickname || '官方账号',
              avatar: officialUser.avatar || '/default-avatar.jpg',
              lastMessage: '暂无消息',
              unreadCount: 0
            }]
          } else {
            // 如果获取失败，使用默认信息
            messageThreads.value = [{
              id: null,
              peerId: 1,
              name: '官方账号',
              avatar: '/default-avatar.jpg',
              lastMessage: '暂无消息',
              unreadCount: 0
            }]
          }
        } catch (error) {
          console.warn('获取官方账号信息失败，使用默认信息:', error)
          // 如果获取失败，使用默认信息
          messageThreads.value = [{
            id: null,
            peerId: 1,
            name: '官方账号',
            avatar: '/default-avatar.jpg',
            lastMessage: '暂无消息',
            unreadCount: 0
          }]
        }
      } else {
        // 当前用户是官方账号，不显示官方账号会话
        messageThreads.value = []
      }
    }
  } catch (error) {
    console.error('加载消息线程失败:', error)
    ElMessage.error('加载消息线程失败')

    // 确保 currentUserId 已初始化（如果还没有，从 sessionStorage 读取）
    if (!currentUserId.value) {
      const userInfo = JSON.parse(sessionStorage.getItem('userInfo') || '{}')
      currentUserId.value = userInfo.id
    }

    // 即使出错，也尝试显示官方账号（除非当前用户是官方账号）
    const isCurrentUserOfficial = currentUserId.value === 1 || Number(currentUserId.value) === 1

    if (!isCurrentUserOfficial) {
      try {
        const officialUserResponse = await request.get('/api/user/1')
        if (officialUserResponse && (officialUserResponse.code === '200' || officialUserResponse.success)) {
          const officialUser = officialUserResponse.data || officialUserResponse
          messageThreads.value = [{
            id: null,
            peerId: 1,
            name: officialUser.nickname || '官方账号',
            avatar: officialUser.avatar || '/default-avatar.jpg',
            lastMessage: '暂无消息',
            unreadCount: 0
          }]
        } else {
          messageThreads.value = [{
            id: null,
            peerId: 1,
            name: '官方账号',
            avatar: '/default-avatar.jpg',
            lastMessage: '暂无消息',
            unreadCount: 0
          }]
        }
      } catch (fallbackError) {
        console.warn('获取官方账号信息失败:', fallbackError)
        messageThreads.value = [{
          id: null,
          peerId: 1,
          name: '官方账号',
          avatar: '/default-avatar.jpg',
          lastMessage: '暂无消息',
          unreadCount: 0
        }]
      }
    } else {
      // 当前用户是官方账号，不显示官方账号会话
      messageThreads.value = []
    }
  } finally {
    loading.value = false
  }
}

const createOrSelectThread = async (authorId) => {
  console.log('[createOrSelectThread] ========== 创建或选择会话 ==========')
  console.log('[createOrSelectThread] authorId:', authorId)
  console.log('[createOrSelectThread] 当前会话列表:', messageThreads.value.map(t => ({ id: t.id, peerId: t.peerId, name: t.name })))
  
  try {
    // 转换为数字进行比较
    const authorIdNum = Number(authorId)
    console.log('[createOrSelectThread] authorId (字符串):', authorId, '转换为数字:', authorIdNum)
    
    // 检查是否已存在与该作者的会话（使用 peerId 匹配，支持字符串和数字比较）
    const existingThread = messageThreads.value.find(t => 
      Number(t.peerId) === authorIdNum || String(t.peerId) === String(authorId)
    )
    console.log('[createOrSelectThread] 找到的已有会话:', existingThread)
    
    if (existingThread && existingThread.id !== null) {
      console.log('[createOrSelectThread] 使用已有会话:', existingThread.id)
      selectedThreadId.value = existingThread.id  // 使用真实的 threadId
      await loadMessages()
      // 创建会话后立即更新剩余消息数
      await updateRemainingMessages()
      return
    }
    
    // 如果已有会话但id为null（默认官方账号），需要创建临时会话
    if (existingThread && existingThread.id === null) {
      console.log('[createOrSelectThread] 已有会话id为null，创建临时会话')
      // 移除默认的官方账号项
      const officialIndex = messageThreads.value.findIndex(t => t.peerId === authorId && t.id === null)
      if (officialIndex !== -1) {
        messageThreads.value.splice(officialIndex, 1)
      }
    }
    
    // 如果没有现有会话，创建一个临时会话项
    console.log('[createOrSelectThread] 创建新临时会话')
    let authorInfo = null
    try {
      const authorResponse = await request.get(`/api/user/${authorId}`)
      // 处理不同的响应格式
      if (authorResponse && (authorResponse.code === '200' || authorResponse.success)) {
        authorInfo = authorResponse.data || authorResponse
      } else if (authorResponse && !authorResponse.code && !authorResponse.success) {
        authorInfo = authorResponse
      }
    } catch (error) {
      console.warn('[createOrSelectThread] 获取用户信息失败，使用默认信息:', error)
    }
    
    // 使用获取到的用户信息或默认值
    const newThread = {
      id: `temp-${Date.now()}`,  // 临时ID
      peerId: authorId,           // 对等用户ID
      name: authorInfo?.nickname || '官方账号',
      avatar: authorInfo?.avatar || '/default-avatar.jpg',
      lastMessage: '开始你们的对话吧',
      unreadCount: 0
    }
    
    // 再次检查是否已存在（防止重复）
    const finalCheck = messageThreads.value.find(t => t.peerId === authorId && t.id !== null)
    if (finalCheck) {
      console.log('[createOrSelectThread] 再次检查发现已有会话，使用已有会话')
      selectedThreadId.value = finalCheck.id
      await loadMessages()
      await updateRemainingMessages()
    } else {
      console.log('[createOrSelectThread] 添加新临时会话到列表:', newThread)
      // 如果已有官方账号的默认项（id为null），先移除它
      const officialIndex = messageThreads.value.findIndex(t => t.peerId === authorId && t.id === null)
      if (officialIndex !== -1) {
        messageThreads.value.splice(officialIndex, 1)
      }
      messageThreads.value.unshift(newThread)
      selectedThreadId.value = newThread.id
      console.log('[createOrSelectThread] 临时会话已创建，selectedThreadId:', selectedThreadId.value)
      console.log('[createOrSelectThread] selectedThread:', selectedThread.value)
      
      // 等待DOM更新
      await nextTick()
      
      // 加载消息（即使没有消息，也会显示空状态）
      await loadMessages()
      
      // 检查关注状态（通过获取文章列表检查，因为后端在getAllArticles中会返回isFollowed）
      try {
        const articleResponse = await request.get(`/api/article/getAllArticles?authorId=${authorId}&page=1&size=1`)
        if (articleResponse?.content && articleResponse.content.length > 0) {
          isFollowing.value = articleResponse.content[0].isFollowed === true
          console.log('[createOrSelectThread] 关注状态:', isFollowing.value)
        }
      } catch (error) {
        console.warn('[createOrSelectThread] 检查关注状态失败:', error)
      }
      
      // 临时会话创建后，立即检查限制
      await updateRemainingMessages()
    }
    console.log('[createOrSelectThread] ========== 创建或选择会话完成 ==========')
  } catch (error) {
    console.error('[createOrSelectThread] ❌ 创建会话失败:', error)
    ElMessage.error('创建会话失败')
  }
}

const selectThread = async (threadId) => {
  selectedThreadId.value = threadId
  await loadMessages()
}

// 线程右键菜单处理
const threadContextMenuVisible = ref(false)
const threadContextMenuPosition = ref({ x: 0, y: 0 })
const contextThread = ref(null)

const handleThreadRightClick = (event, thread) => {
  threadContextMenuPosition.value = { x: event.clientX, y: event.clientY }
  contextThread.value = thread
  threadContextMenuVisible.value = true
  // 点击其他地方关闭菜单
  const closeMenu = (e) => {
    if (!e.target.closest('.thread-context-menu') && !e.target.closest('.thread-item')) {
      threadContextMenuVisible.value = false
      document.removeEventListener('click', closeMenu)
    }
  }
  setTimeout(() => {
    document.addEventListener('click', closeMenu)
  }, 0)
}

const removeThreadFromList = async (threadId) => {
  await closeThread(threadId)
  threadContextMenuVisible.value = false
}

const closeThread = async (threadId) => {
  try {
    // 检查是否是临时会话
    const threadIdStr = String(threadId)
    const isTempThread = threadId && threadIdStr.startsWith('temp-')
    
    if (!isTempThread) {
      await ElMessageBox.confirm(
        '删除此会话将会清空您这边的聊天记录，且无法恢复。注意：对方那边的聊天记录不会被删除，对方仍可以看到。发送限制不会重置，仍然基于对方接收到的消息数。确定要删除吗？',
        '确认删除',
        {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'warning',
          dangerouslyUseHTMLString: false
        }
      )
      
      // 调用后端API删除会话
      await request.delete(`/api/dm/thread/${threadId}`)
    }
    
    // 从列表中移除
    const index = messageThreads.value.findIndex(t => t.id === threadId)
    if (index > -1) {
      messageThreads.value.splice(index, 1)
      if (selectedThreadId.value === threadId) {
        // 删除后不自动选择其他会话，清空选中状态
        selectedThreadId.value = null
        messages.value = []
      }
    }
    
    ElMessage.success('会话已删除')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除会话失败:', error)
      ElMessage.error('删除会话失败')
    }
  }
}

// 判断消息是否已撤回
const isMessageRecalled = (message) => {
  if (!message) return false
  // 检查 isRecalled 标记或内容是否为撤回提示
  return message.isRecalled === true || 
         message.content === '[撤回了一条消息]'
}

// 规范化消息对象，确保撤回状态正确
const normalizeMessage = (message) => {
  if (!message) return message
  // 如果内容是被撤回的提示，自动设置 isRecalled
  if (message.content === '[撤回了一条消息]') {
    return { ...message, isRecalled: true }
  }
  return message
}

const loadMessages = async () => {
  if (!selectedThreadId.value) return
  
  try {
    loadingMessages.value = true
    
    // 查找当前线程对象获取peerId
    const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
    console.log('[loadMessages] 当前会话:', currentThread)
    
    if (!currentThread) {
      console.warn('[loadMessages] 找不到当前会话，清空消息列表')
      messages.value = []
      return
    }
    
    // 如果是临时会话（新会话），没有历史消息
    const threadIdStr = String(selectedThreadId.value)
    console.log('[loadMessages] 检查是否为临时会话:', { threadIdStr, isTemp: threadIdStr.startsWith('temp-'), hasPeerId: !!currentThread.peerId })
    
    if (threadIdStr.startsWith('temp-') || !currentThread.peerId) {
      console.log('[loadMessages] 临时会话或无peerId，清空消息列表')
      messages.value = []
      return
    }
    
    // 调用真实的API获取消息历史（需要使用peerId）
    console.log('[loadMessages] 请求消息历史, peerId:', currentThread.peerId)
    const response = await request.get(`/api/dm/history/${currentThread.peerId}`)
    console.log('[loadMessages] 收到消息历史:', response.data)
    
    if (response.data) {
      // 规范化每条消息，确保撤回状态正确
      messages.value = [...response.data].map(normalizeMessage).reverse()
      console.log('[loadMessages] 已加载消息数量:', messages.value.length)
    }
    
    // 标记为已读
    await markMessageThreadAsRead()
    
    // 检查关注状态（通过获取文章列表检查，因为后端在getAllArticles中会返回isFollowed）
    try {
      const articleResponse = await request.get(`/api/article/getAllArticles?authorId=${currentThread.peerId}&page=1&size=1`)
      if (articleResponse?.content && articleResponse.content.length > 0) {
        isFollowing.value = articleResponse.content[0].isFollowed === true
        console.log('[loadMessages] 关注状态:', isFollowing.value)
      }
    } catch (error) {
      console.warn('[loadMessages] 检查关注状态失败:', error)
      // 如果检查失败，保持当前状态
    }
    
    // 获取剩余消息数
    await updateRemainingMessages()
    
    // 等待DOM更新后滚动到底部
    await nextTick()
    setTimeout(() => {
      scrollToBottom()
    }, 100)
    
    console.log('[loadMessages] ========== 加载消息完成 ==========')
  } catch (error) {
    console.error('[loadMessages] ❌ 加载消息失败:', error)
    ElMessage.error('加载消息失败')
  } finally {
    loadingMessages.value = false
  }
}

// 标记会话为已读
const markMessageThreadAsRead = async () => {
  if (!selectedThreadId.value) return
  
  try {
    // 查找当前线程对象获取peerId
    const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
    const threadIdStr = String(selectedThreadId.value)
    if (!currentThread || !currentThread.peerId || threadIdStr.startsWith('temp-')) {
      return // 临时会话不需要标记已读
    }
    
    await request.post(`/api/dm/read/${currentThread.peerId}`)
    
    // 更新本地未读数
    const thread = messageThreads.value.find(t => t.id === selectedThreadId.value)
    if (thread) {
      thread.unreadCount = 0
    }
    
    // 更新总未读数
    unreadMessages.value = messageThreads.value.reduce((sum, t) => sum + (t.unreadCount || 0), 0)
  } catch (error) {
    console.error('标记已读失败:', error)
  }
}

// 更新剩余消息数
const updateRemainingMessages = async () => {
  console.log('[updateRemainingMessages] 开始更新剩余消息数, selectedThreadId:', selectedThreadId.value)
  if (!selectedThreadId.value) {
    console.log('[updateRemainingMessages] selectedThreadId为空，返回')
    return
  }
  
  try {
    // 查找当前线程对象获取peerId
    const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
    const threadIdStr = String(selectedThreadId.value)
    console.log('[updateRemainingMessages] 当前会话:', currentThread, 'threadIdStr:', threadIdStr)
    
    if (!currentThread || !currentThread.peerId) {
      console.warn('[updateRemainingMessages] 找不到当前会话或peerId为空')
      remainingMessages.value = 0 // 找不到会话时，设置为0，禁止发送
      return
    }
    
    // 即使是临时会话，也要检查限制（通过peerId）
    if (threadIdStr.startsWith('temp-')) {
      console.log('[updateRemainingMessages] 临时会话，通过peerId检查限制:', currentThread.peerId)
      // 临时会话也需要检查限制，不能默认无限制
    }
    
    // 确保peerId是数字类型
    const peerId = Number(currentThread.peerId)
    console.log('[updateRemainingMessages] 请求剩余消息数, peerId:', peerId, '原始值:', currentThread.peerId)
    const response = await request.get(`/api/dm/remaining/${peerId}`)
    console.log('[updateRemainingMessages] 后端返回:', response.data)
    
    if (response.data !== undefined) {
      let remaining = response.data
      // 前端兜底：如果已存在对方的任何一条消息（双方已对答），直接解除限制
      const peerId = currentThread.peerId
      const hasPeerReply = messages.value.some(m => {
        const senderId = m.sender?.id ?? m.senderId
        return senderId === peerId
      })
      console.log('[updateRemainingMessages] 对方是否已回复:', hasPeerReply, '后端返回剩余数:', remaining)
      remainingMessages.value = hasPeerReply ? -1 : remaining
      console.log('[updateRemainingMessages] 最终剩余消息数:', remainingMessages.value)
    } else {
      console.warn('[updateRemainingMessages] 后端返回数据为空')
      remainingMessages.value = 0 // 如果后端没有返回，默认禁止发送
    }
  } catch (error) {
    console.error('[updateRemainingMessages] 获取剩余消息数失败:', error)
    remainingMessages.value = 0 // 出错时禁止发送
  }
}

const getMessageAvatar = (message) => {
  if (message.senderId === currentUserId.value) {
    return currentUserInfo.value?.avatar || '/default-avatar.jpg'
  } else {
    // 从消息的sender信息获取头像
    return message.sender?.avatar || selectedThread.value?.avatar || '/default-avatar.jpg'
  }
}

// 获取图片完整URL（使用统一的文件路径处理函数）
const getImageUrl = (imagePath) => {
  if (!imagePath) {
    console.log('图片路径为空')
    return ''
  }
  
  console.log('原始图片路径:', imagePath)
  
  // 使用统一的文件路径处理函数，自动处理 /files/ 到 /media/ 的转换
  const fileUrl = getFileImageUrl(imagePath)
  
  console.log('处理后的文件URL:', fileUrl)
  return fileUrl
}

// 获取音频完整URL（使用统一的文件路径处理函数）
const getAudioUrl = (audioPath) => {
  // 使用统一的文件路径处理函数
  return getFileUrl(audioPath)
}


const markNotificationAsRead = async (notificationId) => {
  console.log('开始标记通知为已读, notificationId:', notificationId)
  try {
    const response = await request.post(`/api/notifications/${notificationId}/read`)
    console.log('标记已读API响应:', response)
    
    // 更新本地状态
    const replyIndex = replyNotifications.value.findIndex(n => n.id === notificationId)
    if (replyIndex > -1) {
      console.log('更新回复通知的本地状态')
      replyNotifications.value[replyIndex].isRead = true
      replyNotifications.value[replyIndex].read = true  // 同步更新 read 字段
      // 更新未读计数
      unreadReplies.value = replyNotifications.value.filter(n => !n.isRead).length
      console.log('新的未读回复数:', unreadReplies.value)
    }
    
    const likeIndex = likeNotifications.value.findIndex(n => n.id === notificationId)
    if (likeIndex > -1) {
      console.log('更新点赞通知的本地状态')
      likeNotifications.value[likeIndex].isRead = true
      likeNotifications.value[likeIndex].read = true  // 同步更新 read 字段
      // 更新未读计数
      unreadLikes.value = likeNotifications.value.filter(n => !n.isRead).length
      console.log('新的未读点赞数:', unreadLikes.value)
    }

    // 检查是否是系统通知
    const systemIndex = systemNotifications.value.findIndex(n => n.id === notificationId)
    if (systemIndex > -1) {
      console.log('更新系统通知的本地状态')
      systemNotifications.value[systemIndex].isRead = true
      systemNotifications.value[systemIndex].read = true
      unreadSystemNotifications.value = systemNotifications.value.filter(n => !n.isRead).length
      // 通过事件总线通知通知中心同步已读状态
      const { emitter } = await import('@/utils/eventBus.js')
      emitter.emit('notification-marked-read', { source: 'message-center', notificationId })
    }
  } catch (error) {
    console.error('标记通知为已读失败:', error)
    ElMessage.error('标记通知为已读失败: ' + (error.message || '未知错误'))
  }
}

// 标记所有回复为已读
const markAllRepliesAsRead = async () => {
  try {
    await request.post('/api/notifications/markAllRead')
    replyNotifications.value.forEach(n => n.isRead = true)
    unreadReplies.value = 0
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    console.error('标记全部回复为已读失败:', error)
    ElMessage.error('操作失败')
  }
}

// 清空所有回复
const clearAllReplies = async () => {
  try {
    await request.delete('/api/notifications/clear')
    replyNotifications.value = []
    unreadReplies.value = 0
    ElMessage.success('已清空回复通知')
  } catch (error) {
    console.error('清空回复通知失败:', error)
    ElMessage.error('操作失败')
  }
}

// 标记所有点赞为已读
const markAllLikesAsRead = async () => {
  try {
    await request.post('/api/notifications/markAllRead')
    likeNotifications.value.forEach(n => n.isRead = true)
    unreadLikes.value = 0
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    console.error('标记全部点赞为已读失败:', error)
    ElMessage.error('操作失败')
  }
}

// 清空所有点赞
const clearAllLikes = async () => {
  try {
    await request.delete('/api/notifications/clear')
    likeNotifications.value = []
    unreadLikes.value = 0
    ElMessage.success('已清空点赞通知')
  } catch (error) {
    console.error('清空点赞通知失败:', error)
    ElMessage.error('操作失败')
  }
}

// 标记所有系统通知为已读
const markAllNotificationsAsRead = async () => {
  try {
    await request.post('/api/notifications/markAllRead')
    systemNotifications.value.forEach(n => {
      n.isRead = true
      n.read = true
    })
    unreadSystemNotifications.value = 0
    ElMessage.success('已全部标记为已读')
    // 通过事件总线通知通知中心同步已读状态
    const { emitter } = await import('@/utils/eventBus.js')
    emitter.emit('notifications-marked-read', { source: 'message-center' })
  } catch (error) {
    console.error('标记全部系统通知为已读失败:', error)
    ElMessage.error('操作失败')
  }
}

// 清空所有系统通知
const clearAllNotifications = async () => {
  try {
    await request.delete('/api/notifications/clear')
    systemNotifications.value = []
    unreadSystemNotifications.value = 0
    ElMessage.success('已清空系统通知')
    // 通过事件总线通知通知中心同步清空状态
    const { emitter } = await import('@/utils/eventBus.js')
    emitter.emit('notifications-cleared', { source: 'message-center' })
  } catch (error) {
    console.error('清空系统通知失败:', error)
    ElMessage.error('操作失败')
  }
}

// 清空所有私信
const clearAllMessages = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要清空所有私信吗？此操作将删除您这边的所有会话和聊天记录，且无法恢复。',
      '确认清空',
      {
        confirmButtonText: '确定清空',
        cancelButtonText: '取消',
        type: 'warning',
        dangerouslyUseHTMLString: false
      }
    )
    
    // 调用后端API清空所有私信
    const response = await request.delete('/api/dm/threads/all')
    console.log('[clearAllMessages] 后端返回:', response)
    
    // 清空前端数据
    messageThreads.value = []
    messages.value = []
    selectedThreadId.value = null
    unreadMessages.value = 0
    
    // 获取清空的会话数，处理可能的响应格式
    const clearedCount = response?.data?.data ?? response?.data ?? 0
    console.log('[clearAllMessages] 清空的会话数:', clearedCount)
    ElMessage.success(`已清空 ${clearedCount} 个会话`)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('清空消息失败:', error)
      ElMessage.error('清空消息失败')
    }
  }
}

const getNotificationPreview = (notification) => {
  if (notification.eventData && notification.eventData.content) {
    return notification.eventData.content.length > 50 
      ? notification.eventData.content.substring(0, 50) + '...'
      : notification.eventData.content
  }
  return '查看详情'
}

const getNotificationTarget = (notification) => {
  if (notification.eventData && notification.eventData.articleId) {
    return '文章'
  }
  return '内容'
}

// 获取系统通知头像（系统消息使用系统logo）
const getSystemNotificationAvatar = (notification) => {
  // 如果是系统通知（PASSWORD_RESET类型或senderId为null），使用系统logo
  if (notification.type === 'PASSWORD_RESET' || !notification.senderId) {
    return systemLogo
  }
  // 否则使用发送者头像，如果没有则使用默认头像
  return notification.senderAvatar || '/default-avatar.jpg'
}

// 生成通知消息
const getNotificationMessage = (notification) => {
  const eventData = notification.eventData || {}
  const notificationType = notification.type
  
  switch (notificationType) {
    case 'PASSWORD_RESET':
      // 密码重置通知
      // 获取新密码（兼容多种字段名）
      const newPassword = eventData.newPassword || eventData.originalPassword || ''
      const resetTime = eventData.resetTime ? new Date(eventData.resetTime).toLocaleString('zh-CN') : ''
      
      // 判断重置方式：管理员重置、人脸识别找回、邮箱验证重置
      if (eventData.adminAction) {
        // 管理员重置密码
        if (newPassword) {
          return `您的账户密码已被管理员重置。新密码：<strong style="color: #10b981; font-weight: 600;">${newPassword}</strong>。请妥善保管密码，建议您尽快登录后自行修改密码。${resetTime ? `（重置时间：${resetTime}）` : ''}`
        }
        return '您的账户密码已被管理员重置，请查看通知详情'
      } else if (eventData.faceRecovery) {
        // 人脸识别找回密码
        if (newPassword) {
          return `您的账户密码已通过人脸识别找回。新密码：<strong style="color: #10b981; font-weight: 600;">${newPassword}</strong>。请谨慎保管。${resetTime ? `（找回时间：${resetTime}）` : ''}`
        }
        return '您的账户密码已通过人脸识别找回，请查看通知详情'
      } else if (eventData.emailRecovery) {
        // 邮箱验证重置密码
        if (newPassword) {
          return `您的账户密码已通过邮箱验证重置。新密码：<strong style="color: #10b981; font-weight: 600;">${newPassword}</strong>。请谨慎保管。${resetTime ? `（重置时间：${resetTime}）` : ''}`
        }
        return '您的账户密码已通过邮箱验证重置，请查看通知详情'
      } else if (eventData.phoneRecovery) {
        // 手机号验证重置密码
        if (newPassword) {
          return `您的账户密码已通过手机号验证重置。新密码：<strong style="color: #10b981; font-weight: 600;">${newPassword}</strong>。请谨慎保管。${resetTime ? `（重置时间：${resetTime}）` : ''}`
        }
        return '您的账户密码已通过手机号验证重置，请查看通知详情'
      } else {
        // 默认情况（兼容旧数据）
        if (newPassword) {
          return `您的账户密码已被系统重置。新密码：<strong style="color: #10b981; font-weight: 600;">${newPassword}</strong>。请谨慎保管。${resetTime ? `（重置时间：${resetTime}）` : ''}`
        }
        return '您的账户密码已被系统重置，请查看通知详情'
      }
    case 'SYSTEM_NOTIFICATION':
      // 系统通知：显示标题和内容
      const title = eventData.title || '系统通知'
      const message = eventData.message || eventData.content || ''
      if (message) {
        return `<strong style="color: #1f2937; font-weight: 700; font-size: 15px;">${title}</strong>  ${message}`
      }
      return `<strong style="color: #1f2937; font-weight: 700; font-size: 15px;">${title}</strong>`
    case 'LIKE':
      return `点赞了你的文章《${eventData.articleTitle || '未知文章'}》`
    case 'COMMENT':
      return `评论了你的文章《${eventData.articleTitle || '未知文章'}》：`
    case 'COLLECT':
      return `收藏了你的文章《${eventData.articleTitle || '未知文章'}》`
    case 'FOLLOW':
      return `关注了你`
    default:
      return '系统通知'
  }
}

// 获取评论预览（限制50个字符）
const getCommentPreview = (content) => {
  if (!content) return ''
  if (content.length <= 50) return content
  return content.substring(0, 50) + '...'
}

// 显示评论详情
const showCommentDetail = (notification) => {
  selectedComment.value = notification
  showCommentDialog.value = true
}

// 从评论弹窗跳转到文章
const goToArticleFromComment = () => {
  if (selectedComment.value?.eventData?.articleId) {
    router.push({
      path: `/article/${selectedComment.value.eventData.articleId}`,
      query: { from: router.currentRoute.value.path }
    })
    showCommentDialog.value = false
  }
}

// 处理头像点击
const handleAvatarClick = async (userId) => {
  if (!userId) return
  try {
    await ElMessageBox.confirm(
      '是否进入该用户的主页？',
      '确认跳转',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }
    )
    router.push({
      path: `/community/author/${userId}`,
      query: { from: 'directMessage' }
    })
  } catch {
    // 用户取消
  }
}

// 处理通知点击
const handleNotificationClick = async (notification) => {
  console.log('点击通知:', notification)
  
  // 如果未读，先标记为已读
  if (!notification.isRead && notification.id) {
    await markNotificationAsRead(notification.id)
  }
  
  // 获取跳转信息
  const eventData = notification.eventData || {}
  const notificationType = notification.type
  
  // 系统通知（包括PASSWORD_RESET）：跳转到系统通知标签页
  if (notificationType === 'SYSTEM_NOTIFICATION' || notificationType === 'PASSWORD_RESET' || (!notification.senderId && notificationType !== 'PASSWORD_RESET')) {
    // 如果当前不在 /directMessage 页面，则跳转过去
    if (router.currentRoute.value.path !== '/directMessage') {
      router.push({
        path: '/directMessage',
        query: { tab: 'notifications' }
      })
    } else {
      // 如果已经在 /directMessage 页面，切换到系统通知标签页
      activeTab.value = 'notifications'
    }
    return
  }
  
  // 文章相关通知：跳转到文章详情页
  const articleId = eventData.articleId
  if (articleId) {
    // 显示确认弹窗
    try {
      await ElMessageBox.confirm(
        `是否跳转到文章《${eventData.articleTitle || '未知文章'}》？`,
        '确认跳转',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        }
      )
      // 用户点击确定，跳转
      router.push({
        path: `/article/${articleId}`,
        query: { from: router.currentRoute.value.path }
      })
    } catch {
      // 用户取消，不跳转
      console.log('用户取消跳转')
    }
  }
}

// WebSocket 收到系统通知
const handleWsNotification = async (notif) => {
  try {
    let n = { ...notif }
    if (typeof n.eventData === 'string') {
      try { n.eventData = JSON.parse(n.eventData) } catch { n.eventData = {} }
    }
    n.isRead = n.read !== undefined ? n.read : (n.isRead ?? false)

    // 检测封禁通知（只有明确说明"已被封禁"、"账号已被封禁"等才认为是封禁通知）
    const notificationId = n.id || n.createdAt || `${n.title}_${n.createdAt}`
    
    const eventData = n.eventData || {}
    const title = (eventData.title || n.title || '').toString()
    const message = (eventData.message || eventData.content || n.content || '').toString()
    // 只有明确说明"已被封禁"、"账号已被封禁"、"永久封禁"等才认为是封禁通知
    // 警告通知（包含"警告"、"提醒"但不包含"已被封禁"）不算封禁通知
    const isBanNotification = (title.includes('已被封禁') || message.includes('已被封禁') ||
                              title.includes('账号已被封禁') || message.includes('账号已被封禁') ||
                              title.includes('永久封禁') || message.includes('永久封禁')) &&
                              !title.includes('警告') && !message.includes('警告')
    
    // 处理封禁通知
    if (isBanNotification) {
      // 先检查用户当前的真实封禁状态
      const isUserBanned = await checkUserBanStatus()
      
      // 如果用户已解封，跳过封禁通知的处理，并标记为已处理
      if (!isUserBanned) {
        markNotificationAsProcessed(notificationId, true)
        // 继续处理，添加到系统通知列表，但不弹窗
      } else {
        // 用户确实被封禁，检查通知是否已处理过
        if (isNotificationProcessed(notificationId, true)) {
          // 继续处理，添加到系统通知列表，但不弹窗
        } else {
          // 封禁通知，强制退出登录
          handleBanNotification(n, notificationId)
          return
        }
      }
    } else {
      // 非封禁通知，检查是否是警告通知
      const isWarningNotification = (title.includes('警告') || message.includes('警告') ||
                                    title.includes('提醒') || message.includes('提醒') ||
                                    title.includes('违规') || message.includes('违规')) &&
                                    !isBanNotification
      
      if (isWarningNotification) {
        // 警告通知，检查是否已处理过
        if (isNotificationProcessed(notificationId, false)) {
          // 继续处理，添加到系统通知列表，但不弹窗
        } else {
          // 显示警告提示，等待用户点击确认，不强制退出
          handleWarningNotification(n, notificationId)
          return
        }
      }
    }

    // 系统通知：只显示系统发送的通知（senderId为null或type为PASSWORD_RESET或SYSTEM_NOTIFICATION）
    const isSystemNotification = (n.type === 'PASSWORD_RESET') || 
                                 (n.type === 'SYSTEM_NOTIFICATION') ||
                                 (!n.senderId || n.senderId === null)
    
    if (isSystemNotification) {
      // 检查是否已存在（避免重复添加）
      const existingIndex = systemNotifications.value.findIndex(existing => 
        existing.id === n.id || 
        (existing.id === undefined && existing.createdAt === n.createdAt)
      )
      
      if (existingIndex === -1) {
        systemNotifications.value.unshift(n)
        if (!n.isRead) unreadSystemNotifications.value += 1
      } else {
        // 如果已存在，更新通知（可能状态有变化）
        systemNotifications.value[existingIndex] = n
      }
      
      // 注：通知的定时删除由后端处理
    }
  } catch (e) {
    console.error('处理WebSocket系统通知失败:', e)
  }
}

// 处理警告通知，只显示提示，不强制退出
const handleWarningNotification = (notification, notificationId) => {
  try {
    const eventData = notification.eventData || {}
    const title = eventData.title || notification.title || '违规行为警告'
    const message = eventData.message || eventData.content || notification.content || '检测到您的账号存在违规行为'
    
    // 显示警告提示，等待用户点击确认，不强制退出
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
          // 标记为已处理（警告通知）
          markNotificationAsProcessed(notificationId, false)
        }
      }
    )
  } catch (error) {
    console.error('处理警告通知失败:', error)
  }
}

// 处理封禁通知，强制退出登录
const handleBanNotification = (notification, notificationId) => {
  try {
    const eventData = notification.eventData || {}
    const title = eventData.title || notification.title || '账号已被封禁'
    const message = eventData.message || eventData.content || notification.content || '您的账号因违规行为已被封禁'
    
    // 显示封禁提示，等待用户点击确认或5秒后自动退出
    ElMessageBox.alert(
      `${title}\n\n${message}\n\n您的账号已被强制退出登录，如有疑问请联系客服：rayson_sun@foxmail.com`,
      '账号异常',
      {
        confirmButtonText: '我知道了',
        type: 'error',
        center: true,
        dangerouslyUseHTMLString: false,
        closeOnClickModal: false,
        closeOnPressEscape: false,
        callback: () => {
          // 标记为已处理（封禁通知）
          markNotificationAsProcessed(notificationId, true)
          
          // 清除登录信息
          sessionStorage.removeItem('token')
          sessionStorage.removeItem('userInfo')
          sessionStorage.removeItem('userId')
          sessionStorage.removeItem('processedNotificationIds') // 清除处理记录
          
          // 关闭WebSocket连接
          if (wsManager && wsManager.isConnected) {
            wsManager.close()
          }
          
          // 跳转到首页并强制刷新
          window.location.href = '/'
        }
      }
    )
    
    // 如果用户没有点击确认，5秒后强制退出
    setTimeout(() => {
      // 标记为已处理（封禁通知）
      markNotificationAsProcessed(notificationId, true)
      
      sessionStorage.removeItem('token')
      sessionStorage.removeItem('userInfo')
      sessionStorage.removeItem('userId')
      sessionStorage.removeItem('processedNotificationIds') // 清除处理记录
      if (wsManager && wsManager.isConnected) {
        wsManager.close()
      }
      window.location.href = '/'
    }, 5000)
  } catch (error) {
    console.error('处理封禁通知失败:', error)
    // 即使出错也强制退出
    sessionStorage.removeItem('token')
    sessionStorage.removeItem('userInfo')
    sessionStorage.removeItem('userId')
    sessionStorage.removeItem('processedNotificationIds')
    window.location.href = '/'
  }
}

const sendMessage = async () => {
  console.log('[sendMessage] ========== 开始发送消息 ==========')
  console.log('[sendMessage] selectedThreadId:', selectedThreadId.value)
  console.log('[sendMessage] canSendMessage:', canSendMessage.value)
  console.log('[sendMessage] remainingMessages:', remainingMessages.value)
  console.log('[sendMessage] isFollowing:', isFollowing.value)
  
  // 检查是否有内容可发送（文字、图片或音频）
  if (!newMessage.value.trim() && !selectedImage.value) {
    console.log('[sendMessage] 没有内容可发送，返回')
    return
  }
  
  if (!canSendMessage.value) {
    console.warn('[sendMessage] 发送权限检查失败，禁止发送')
    ElMessage.warning('对方未回复之前，最多只能发送3条消息')
    return
  }

  // 查找当前会话获取 peerId（对应用户ID）
  const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
  console.log('[sendMessage] 当前会话:', currentThread)
  
  if (!currentThread || !currentThread.peerId) {
    console.error('[sendMessage] 会话信息错误:', { currentThread, selectedThreadId: selectedThreadId.value })
    ElMessage.error('无法发送消息：会话信息错误')
    return
  }
  
  console.log('[sendMessage] 准备发送消息到 peerId:', currentThread.peerId)

  // 判断发送的是图片还是音频
  let contentType = 'TEXT'
  let content = newMessage.value.trim()
  
  // 如果有图片，优先发送图片（文字作为附加说明）
  // 注意：AUDIO类型只在uploadAudioAndSend中处理，这里不处理
  if (selectedImage.value) {
    // 检查是否为音频（通过URL判断，兼容旧数据中的 /media/ 路径）
    if (selectedImage.value.includes('/media/dm_audio_') || selectedImage.value.includes('/files/dm_audio_') || selectedImage.value.includes('.webm')) {
      console.warn('检测到音频URL，但sendMessage不应该处理AUDIO类型')
      // 不处理AUDIO类型，只处理IMAGE和TEXT
    } else {
      // 图片消息，如果有文字则拼接到图片URL后面作为caption
      contentType = 'IMAGE'
      if (content) {
        content = selectedImage.value + '|' + content  // 使用|分隔图片URL和文字
      } else {
        content = selectedImage.value
      }
    }
  }

  // 确保receiverId是数字类型
  const receiverId = Number(currentThread.peerId)
  console.log('[sendMessage] receiverId类型转换:', { original: currentThread.peerId, converted: receiverId })

  const messageData = {
    receiverId: receiverId,  // 确保是数字类型
    contentType: contentType,
    content: content,
    clientMsgId: Date.now().toString()
  }

  // 创建一个临时消息（乐观更新）
  // 注意：时间会在收到服务器确认后更新为服务器时间
  const tempMessage = {
    clientMsgId: messageData.clientMsgId,
    senderId: currentUserId.value,
    receiverId: currentThread.peerId,
    contentType: messageData.contentType,
    content: messageData.content,
    createdAt: new Date().toISOString(), // 临时时间，会被服务器时间替换
    isRead: false,
    sender: {
      id: currentUserId.value,
      nickname: currentUserInfo.value?.nickname || '我',
      avatar: currentUserInfo.value?.avatar || '/default-avatar.jpg'
    }
  }
  
  // 立即添加到消息列表（乐观更新）
  console.log('[sendMessage] 添加临时消息到列表:', tempMessage)
  messages.value.push(tempMessage)
  
  // 保存待发送的内容（用于失败时恢复）
  const sendContent = contentType === 'TEXT' ? content : newMessage.value.trim()
  const sendImage = contentType === 'IMAGE' ? selectedImage.value : null
  
  console.log('[sendMessage] 发送消息数据:', messageData)
  console.log('[sendMessage] 当前selectedThreadId:', selectedThreadId.value, '是否为临时会话:', String(selectedThreadId.value).startsWith('temp-'))
  
  // 清空输入
  newMessage.value = ''  // 清空文字
  if (contentType !== 'AUDIO') {
    selectedImage.value = null  // 只清空图片（如果发送的不是AUDIO）
  }
  
  nextTick(() => {
    scrollToBottom()
  })

  try {
    // 使用WebSocket发送消息
    console.log('[sendMessage] 尝试通过WebSocket发送')
    const success = wsManager.sendDirectMessage(messageData)
    console.log('[sendMessage] WebSocket发送结果:', success)
    
    if (!success) {
      // WebSocket发送失败，回退到HTTP
      console.warn('[sendMessage] WebSocket发送失败，使用HTTP回退')
      const response = await request.post('/api/dm/send', messageData)
      console.log('[sendMessage] HTTP发送响应:', response)
      if (response.data) {
        // 更新消息（将临时消息替换为真实消息，使用服务器返回的时间）
        const index = messages.value.findIndex(m => m.clientMsgId === messageData.clientMsgId)
        if (index !== -1) {
          const serverMessage = response.data
          messages.value[index] = {
            ...serverMessage,
            senderId: currentUserId.value,
            sender: {
              id: currentUserId.value,
              nickname: currentUserInfo.value?.nickname || '我',
              avatar: currentUserInfo.value?.avatar || '/default-avatar.jpg'
            }
          }
          
          // 如果当前会话是临时会话，更新为真实会话ID
          const threadIdStr = String(selectedThreadId.value)
          console.log('[sendMessage] 检查是否需要更新临时会话ID:', { threadIdStr, isTemp: threadIdStr.startsWith('temp-'), serverThreadId: serverMessage.threadId })
          
          if (threadIdStr.startsWith('temp-') && serverMessage.threadId) {
            console.log('[sendMessage] 开始更新临时会话ID为真实ID')
            // 先尝试通过当前selectedThreadId查找
            let currentThreadIndex = messageThreads.value.findIndex(t => t.id === selectedThreadId.value)
            console.log('[sendMessage] 通过selectedThreadId查找会话索引:', currentThreadIndex)
            
            // 如果找不到，尝试通过peerId查找（可能selectedThreadId已经变化）
            if (currentThreadIndex === -1 && currentThread) {
              console.log('[sendMessage] 通过peerId查找临时会话')
              currentThreadIndex = messageThreads.value.findIndex(t => 
                t.peerId === currentThread.peerId && String(t.id).startsWith('temp-')
              )
              console.log('[sendMessage] 通过peerId找到的会话索引:', currentThreadIndex)
            }
            
            if (currentThreadIndex !== -1) {
              const threadToUpdate = messageThreads.value[currentThreadIndex]
              // 保存peerId，确保更新后仍能匹配
              const savedPeerId = threadToUpdate.peerId
              const oldThreadId = threadToUpdate.id
              console.log('[sendMessage] 准备更新会话:', { oldThreadId, newThreadId: serverMessage.threadId, savedPeerId })
              
              // 先更新会话列表中的ID，确保 selectedThread 计算属性能正确找到会话
              threadToUpdate.id = serverMessage.threadId
              console.log('[sendMessage] 已更新会话列表中的ID')
              
              // 使用 nextTick 确保响应式更新完成后再更新 selectedThreadId
              await nextTick()
              console.log('[sendMessage] nextTick完成，检查更新后的会话')
              
              // 再次验证会话是否存在，确保不会导致闪退
              const updatedThread = messageThreads.value.find(t => t.id === serverMessage.threadId)
              console.log('[sendMessage] 更新后的会话:', updatedThread)
              
              if (updatedThread && updatedThread.peerId === savedPeerId) {
                // 确保更新selectedThreadId时，selectedThread计算属性能找到会话
                const oldSelectedThreadId = selectedThreadId.value
                selectedThreadId.value = serverMessage.threadId
                console.log('[sendMessage] ✅ 临时会话已更新为真实会话ID:', { oldSelectedThreadId, newSelectedThreadId: serverMessage.threadId, peerId: savedPeerId })
                
                // 验证selectedThread计算属性是否能找到会话
                const verifyThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
                console.log('[sendMessage] 验证selectedThread:', verifyThread)
                if (!verifyThread) {
                  console.error('[sendMessage] ❌ 严重错误：更新后selectedThread找不到会话！')
                }
              } else {
                console.error('[sendMessage] ❌ 更新会话ID失败：找不到更新后的会话或peerId不匹配', { updatedThread, savedPeerId })
                // 如果更新失败，保持临时ID，避免闪退
              }
            } else {
              console.warn('[sendMessage] ⚠️ 找不到临时会话，无法更新为真实会话ID')
            }
          }
        }
      }
    }
    
    // 发送成功后，重新获取剩余消息数（如果对方已有回复会自动解除限制）
    console.log('[sendMessage] 发送成功，更新剩余消息数')
    await updateRemainingMessages()
    console.log('[sendMessage] ========== 发送消息完成 ==========')
  } catch (error) {
    console.error('[sendMessage] ❌ 发送消息失败:', error)
    const errorMsg = error?.message || error?.response?.data?.message || ''
    console.log('[sendMessage] 错误信息:', errorMsg)
    
    // 如果是限制错误，显示提示并移除临时消息
    if (errorMsg.includes('最多只能发送3条消息')) {
      console.log('[sendMessage] 检测到限制错误，移除临时消息')
      const idx = messages.value.findIndex(m => m.clientMsgId === messageData.clientMsgId)
      if (idx !== -1) {
        messages.value.splice(idx, 1)
        console.log('[sendMessage] 已移除临时消息，索引:', idx)
      }
      ElMessage.error(errorMsg)
      // 更新剩余消息数
      await updateRemainingMessages()
      return
    }
    
    const idx = messages.value.findIndex(m => m.clientMsgId === messageData.clientMsgId)
    
    // 恢复输入内容（如果是发送失败）
    if (sendContent && contentType === 'TEXT') newMessage.value = sendContent
    if (sendImage && contentType === 'IMAGE') selectedImage.value = sendImage
    
    // 判断是否被拉黑，区分两种拉黑情况
    const isBlocked = errorMsg.includes('拉黑')
    const isBlockedByPeer = errorMsg.includes('对方已将你拉黑')  // 对方拉黑了我
    const isBlockingPeer = errorMsg.includes('你已拉黑对方')     // 我拉黑了对方
    
    if (idx !== -1) {
      if (isBlockedByPeer) {
        // 对方拉黑了我：保留消息并标记为失败，添加到 blockedByUserIds
        messages.value[idx] = {
          ...messages.value[idx],
          failedReason: 'BLOCKED'
        }
        if (!blockedByUserIds.value.includes(currentThread.peerId)) {
          blockedByUserIds.value.push(currentThread.peerId)
        }
      } else if (isBlockingPeer) {
        // 我拉黑了对方：只显示失败标记，不添加到 blockedByUserIds
        messages.value[idx] = {
          ...messages.value[idx],
          failedReason: 'BLOCKED_BY_ME'
        }
      } else {
        // 其他错误
        messages.value[idx] = {
          ...messages.value[idx],
          failedReason: 'FAILED'
        }
      }
    }
  }
}

const handleImageUpload = (response) => {
  console.log('图片上传返回:', response)
  
  // 检查返回格式：后端返回 Result.success(data) -> { success: true, data: "..." }
  const imageUrl = response.success ? response.data : response
  console.log('解析后的 imageUrl:', imageUrl)
  
  if (imageUrl && typeof imageUrl === 'string') {
    // 只保存图片URL，不立即发送
    selectedImage.value = imageUrl
    console.log('图片已上传，等待发送:', imageUrl)
    ElMessage.success('图片已上传，点击发送按钮发送')
  } else {
    console.error('图片上传返回格式错误:', response)
    ElMessage.error('图片上传失败')
  }
}

const handleImageUploadError = (error, file) => {
  console.error('图片上传失败:', error)
  ElMessage.error('图片上传失败，请重试')
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB')
    return false
  }
  
  // 检查是否被拉黑
  const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
  if (currentThread && currentThread.peerId) {
    // 检查我是否拉黑了对方
    if (blockedUserIds.value.includes(currentThread.peerId)) {
      ElMessage.warning('你已拉黑对方，无法发送消息')
      return false
    }
    // 检查对方是否拉黑了我
    if (blockedByUserIds.value.includes(currentThread.peerId)) {
      ElMessage.warning('对方已将你拉黑，无法发送消息')
      return false
    }
  }
  
  return true
}

// 直接上传二进制图片（用于截图）
const uploadImageBlob = async (blob) => {
  const form = new FormData()
  form.append('file', blob, `screenshot_${Date.now()}.png`)
  try {
    // 不要设置 Content-Type，让浏览器自动设置
    const res = await request.post('/api/dm/image', form)
    const url = res.data
    if (typeof url === 'string') {
      selectedImage.value = url
      ElMessage.success('截图已上传，点击发送按钮发送')
    } else {
      ElMessage.error('截图上传失败')
    }
  } catch (e) {
    console.error('截图上传失败:', e)
    ElMessage.error('截图上传失败')
  }
}


// 语音输入功能（同时进行语音识别和音频录制）
const recognition = ref(null)
const voiceInputMediaRecorder = ref(null)  // 语音输入时的MediaRecorder
const voiceInputAudioChunks = ref([])  // 语音输入时的音频片段
const voiceInputRecordingDuration = ref(0)  // 录音时长
const voiceInputTimer = ref(null)  // 录音计时器

// 初始化语音识别
const initSpeechRecognition = () => {
  if (!('webkitSpeechRecognition' in window) && !('SpeechRecognition' in window)) {
    return null;
  }
  
  const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
  const recognitionInstance = new SpeechRecognition();
  
  recognitionInstance.lang = 'zh-CN';
  recognitionInstance.continuous = true;  // 改为连续识别
  recognitionInstance.interimResults = false;
  
  recognitionInstance.onstart = () => {
    console.log('语音识别开始');
  };
  
  recognitionInstance.onresult = (event) => {
    const transcript = Array.from(event.results)
      .map(result => result[0].transcript)
      .join('');
    
    recordedText.value = transcript;
    console.log('语音识别结果:', transcript);
  };
  
  recognitionInstance.onerror = (event) => {
    console.error('语音识别错误:', event.error);
    
    let errorMessage = '语音识别失败';
    if (event.error === 'not-allowed') {
      errorMessage = '请允许麦克风权限';
    } else if (event.error === 'no-speech') {
      // 未检测到语音不提示，静默处理
      return;
    } else if (event.error === 'audio-capture') {
      errorMessage = '无法访问麦克风';
    }
    
    ElMessage({
      message: errorMessage,
      type: 'error',
      duration: 2000
    });
  };
  
  recognitionInstance.onend = () => {
    console.log('语音识别结束');
  };
  
  return recognitionInstance;
};

// 开始同时录制语音和识别文字
const startVoiceInput = async () => {
  if (isVoiceRecording.value) {
    stopVoiceInput();
    return;
  }

  try {
    // 初始化语音识别
    if (!recognition.value) {
      recognition.value = initSpeechRecognition();
      if (!recognition.value) {
        ElMessage({
          message: '您的浏览器不支持语音识别功能',
          type: 'warning',
          duration: 2500
        });
        return;
      }
    }

    // 获取麦克风权限并开始录制
    const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
    const chunks = [];
    voiceInputAudioChunks.value = chunks;

    const recorder = new MediaRecorder(stream, {
      mimeType: 'audio/webm'
    });

    voiceInputMediaRecorder.value = recorder;

    recorder.ondataavailable = (event) => {
      if (event.data.size > 0) {
        chunks.push(event.data);
      }
    };

    recorder.onstop = () => {
      const blob = new Blob(chunks, { type: 'audio/webm' });
      recordedAudioBlob.value = blob;
      
      // 创建预览URL用于播放
      if (recordedAudioUrl.value) {
        URL.revokeObjectURL(recordedAudioUrl.value);
      }
      recordedAudioUrl.value = URL.createObjectURL(blob);
      
      // 清理
      stream.getTracks().forEach(track => track.stop());
      
      // 显示选择对话框
      if (blob.size > 0 || recordedText.value.trim()) {
        showVoiceSendDialog.value = true;
      } else {
        ElMessage.warning('未录制到有效内容');
      }
    };

    // 重置状态（不要在开始录制时清理，只在取消时清理）

    // 开始录音和识别
    recorder.start();
    recognition.value.start();
    isVoiceRecording.value = true;

    // 开始计时
    voiceInputTimer.value = setInterval(() => {
      voiceInputRecordingDuration.value++;
    }, 1000);

    ElMessage({
      message: '🎤 正在录音中，请说话...',
      type: 'info',
      duration: 2000
    });
      } catch (error) {
    console.error('开始录音失败:', error);
    ElMessage.error('无法访问麦克风，请检查权限设置');
    isVoiceRecording.value = false;
  }
};

// 停止语音输入
const stopVoiceInput = () => {
  if (voiceInputMediaRecorder.value && isVoiceRecording.value) {
    voiceInputMediaRecorder.value.stop();
  }
  if (recognition.value && isVoiceRecording.value) {
    recognition.value.stop();
  }
  if (voiceInputTimer.value) {
    clearInterval(voiceInputTimer.value);
    voiceInputTimer.value = null;
  }
  isVoiceRecording.value = false;
};

// 取消录音 - 完全清理所有资源
const cancelRecording = () => {
  stopVoiceInput();
  
  // 清理预览URL
  if (recordedAudioUrl.value) {
    URL.revokeObjectURL(recordedAudioUrl.value);
    recordedAudioUrl.value = '';
  }
  
  // 清理所有相关数据
  recordedText.value = '';
  recordedAudioBlob.value = null;
  voiceInputRecordingDuration.value = 0;
  
  // 确保弹窗关闭
  showVoiceSendDialog.value = false;
  
  ElMessage({
    message: '已取消录音',
    type: 'warning',
    duration: 1500
  });
};

// 旧的toggleVoiceInput函数，改为调用新的startVoiceInput
const toggleVoiceInput = () => {
  startVoiceInput();
};

// 发送只语音
const sendVoiceOnly = async () => {
  if (!recordedAudioBlob.value) return;
  try {
    await uploadAudioAndSend(recordedAudioBlob.value);
    showVoiceSendDialog.value = false;
    if (recordedAudioUrl.value) {
      URL.revokeObjectURL(recordedAudioUrl.value);
      recordedAudioUrl.value = '';
    }
    recordedAudioBlob.value = null;
    recordedText.value = '';
    voiceInputRecordingDuration.value = 0;
    ElMessage.success('语音已发送');
  } catch (error) {
    console.error('发送语音失败:', error);
    ElMessage.error('发送语音失败');
  }
};

// 发送只文字
const sendTextOnly = async () => {
  if (!recordedText.value.trim()) return;
  newMessage.value = recordedText.value;
  showVoiceSendDialog.value = false;
  if (recordedAudioUrl.value) {
    URL.revokeObjectURL(recordedAudioUrl.value);
    recordedAudioUrl.value = '';
  }
  recordedAudioBlob.value = null;
  recordedText.value = '';
  voiceInputRecordingDuration.value = 0;
  // 自动发送文字消息
  await sendMessage();
};

// 同时发送语音和文字
const sendVoiceAndText = async () => {
  if (!recordedAudioBlob.value || !recordedText.value.trim()) return;
  try {
    // 先上传音频
    const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value);
    if (!currentThread || !currentThread.peerId) {
      ElMessage.error('无法发送消息：会话信息错误');
      return;
    }

    const form = new FormData();
    form.append('file', recordedAudioBlob.value, `audio_${Date.now()}.webm`);
    
    const uploadRes = await request.post('/api/dm/audio', form);
    let audioUrl = null;
    if (uploadRes && uploadRes.data) {
      const result = uploadRes.data;
      if (result.data) {
        audioUrl = result.data;
      } else if (typeof result === 'string') {
        audioUrl = result;
      }
    }

    if (!audioUrl || typeof audioUrl !== 'string') {
      throw new Error('语音上传失败');
    }

    // 发送语音+文字消息（使用特殊格式：AUDIO类型，content格式为 "audioUrl|textContent"）
    const messageData = {
      receiverId: currentThread.peerId,
      contentType: 'AUDIO',
      content: audioUrl + '|' + recordedText.value.trim(),  // 使用|分隔音频URL和文字
      clientMsgId: Date.now().toString()
    };

    // 创建临时消息（乐观更新）
    const tempMessage = {
      clientMsgId: messageData.clientMsgId,
      senderId: currentUserId.value,
      receiverId: currentThread.peerId,
      contentType: messageData.contentType,
      content: messageData.content,
      createdAt: new Date().toISOString(),
      isRead: false,
      sender: {
        id: currentUserId.value,
        nickname: currentUserInfo.value?.nickname || '我',
        avatar: currentUserInfo.value?.avatar || '/default-avatar.jpg'
      }
    };

    messages.value.push(tempMessage);

    nextTick(() => {
      scrollToBottom();
    });

    // 通过WebSocket发送
    try {
      wsManager.send('dm', messageData);
    } catch (error) {
      console.error('WebSocket发送失败:', error);
      ElMessage.error('发送失败，请重试');
    }

    showVoiceSendDialog.value = false;
    if (recordedAudioUrl.value) {
      URL.revokeObjectURL(recordedAudioUrl.value);
      recordedAudioUrl.value = '';
    }
    recordedAudioBlob.value = null;
    recordedText.value = '';
    voiceInputRecordingDuration.value = 0;
    ElMessage.success('语音和文字已发送');
  } catch (error) {
    console.error('发送失败:', error);
    ElMessage.error('发送失败: ' + (error?.message || '未知错误'));
  }
};

// 取消语音发送 - 完全清理所有资源
const cancelVoiceSend = () => {
  // 清理预览URL
  if (recordedAudioUrl.value) {
    URL.revokeObjectURL(recordedAudioUrl.value);
    recordedAudioUrl.value = '';
  }
  
  // 清理音频Blob
  recordedAudioBlob.value = null;
  
  // 清理识别的文字
  recordedText.value = '';
  
  // 重置录音时长
  voiceInputRecordingDuration.value = 0;
  
  // 关闭弹窗
  showVoiceSendDialog.value = false;
  
  // 确保没有遗留的音频文件
  console.log('语音发送已取消，所有资源已清理');
};


// 上传音频文件并直接发送
const uploadAudioAndSend = async (blob) => {
  const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
  if (!currentThread || !currentThread.peerId) {
    throw new Error('无法发送消息：会话信息错误')
  }

  console.log('开始上传音频文件，接收者ID:', currentThread.peerId)

  // 上传音频文件
  const form = new FormData()
  form.append('file', blob, `audio_${Date.now()}.webm`)
  
  const uploadRes = await request.post('/api/dm/audio', form)
  console.log('音频上传响应原始数据:', uploadRes)
  
  // 后端返回格式: Result<String>
  // axios响应结构: { data: Result<String> }
  // Result结构: { success: true, data: "/files/xxx.webm", code: "200", message: "操作成功", timestamp: LocalDateTime }
  
  let audioUrl = null
  if (uploadRes && uploadRes.data) {
    const result = uploadRes.data
    console.log('Result对象:', result)
    
    // 如果result有data字段，那就是URL
    if (result.data) {
      audioUrl = result.data
    } else if (typeof result === 'string') {
      audioUrl = result
    }
  }
  
  console.log('提取的音频URL:', audioUrl)
  
  if (!audioUrl || typeof audioUrl !== 'string') {
    throw new Error('语音上传失败，返回格式错误')
  }

  // 创建消息数据并直接发送
  const messageData = {
    receiverId: currentThread.peerId,
    contentType: 'AUDIO',
    content: audioUrl,
    clientMsgId: Date.now().toString()
  }

  console.log('准备发送消息:', messageData)

  // 创建临时消息
  const tempMessage = {
    clientMsgId: messageData.clientMsgId,
    senderId: currentUserId.value,
    receiverId: currentThread.peerId,
    contentType: messageData.contentType,
    content: messageData.content,
    createdAt: new Date().toISOString(),
    isRead: false,
    sender: {
      id: currentUserId.value,
      nickname: currentUserInfo.value?.nickname || '我',
      avatar: currentUserInfo.value?.avatar || '/default-avatar.jpg'
    }
  }
  
  // 立即添加到消息列表
  messages.value.push(tempMessage)
  console.log('临时消息已添加到列表')
  
  nextTick(() => {
    scrollToBottom()
  })

  // 优先通过WebSocket实时发送；若未连接，则HTTP发送并由后端广播
  try {
    const wsOk = wsManager.sendDirectMessage(messageData)
    console.log('WebSocket发送调用结果:', wsOk)
    if (!wsOk) {
      console.warn('WebSocket未就绪，改用HTTP发送并由后端广播')
      const response = await request.post('/api/dm/send', messageData)
      const savedMessage = response?.data?.data || response?.data
      if (savedMessage && savedMessage.id) {
        const index = messages.value.findIndex(m => m.clientMsgId === messageData.clientMsgId)
        if (index !== -1) {
          messages.value[index] = {
            ...savedMessage,
            senderId: currentUserId.value,
            sender: {
              id: currentUserId.value,
              nickname: currentUserInfo.value?.nickname || '我',
              avatar: currentUserInfo.value?.avatar || '/default-avatar.jpg'
            }
          }
        }
      }
    }
    await updateRemainingMessages()
  } catch (error) {
    console.error('发送语音消息失败:', error)
    console.error('错误详情:', error.response || error)
    // 标记临时消息失败，避免刷新后找不到
    const idx = messages.value.findIndex(m => m.clientMsgId === messageData.clientMsgId)
    if (idx !== -1) {
      messages.value[idx] = {
        ...messages.value[idx],
        failedReason: 'FAILED'
      }
    }
    ElMessage.error('发送语音消息失败: ' + (error?.response?.data?.message || error?.message || '未知错误'))
    throw error
  }
}

const insertEmoji = (emoji) => {
  newMessage.value += emoji
  showEmojiPicker.value = false
}

const scrollToBottom = () => {
  if (messagesContainer.value) {
    // 使用 requestAnimationFrame 确保 DOM 更新后再滚动
    requestAnimationFrame(() => {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    })
  }
}

const formatTime = (dateString) => {
  if (!dateString) return ''
  
  let date
  try {
    if (typeof dateString === 'string') {
      // 检查是否包含时区信息
      const hasTimezone = dateString.includes('Z') || dateString.includes('+') || dateString.match(/[+-]\d{2}:\d{2}$/)
      
      // 匹配不带时区的ISO格式（可能包含毫秒）
      // 格式类似 "2025-12-03T15:37:00" 或 "2025-12-03T15:37:00.123"
      if (!hasTimezone && dateString.match(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d{3})?$/)) {
        // 格式类似 "2025-12-03T15:37:00"，不带时区
        // 后端返回的是服务器时区（Asia/Shanghai，UTC+8）的时间
        // 手动添加UTC+8时区信息，让浏览器正确解析
        date = new Date(dateString + '+08:00')
        
        // 如果解析失败，尝试直接解析
        if (isNaN(date.getTime())) {
          date = new Date(dateString)
        }
      } else {
        // 包含时区信息，直接解析
        date = new Date(dateString)
      }
    } else {
      date = new Date(dateString)
    }
  } catch (e) {
    console.error('日期解析异常:', dateString, e)
    date = new Date(dateString)
  }
  
  // 检查日期是否有效
  if (isNaN(date.getTime())) {
    console.error('无效的日期:', dateString)
    // 最后尝试：如果是标准格式但没有时区，添加UTC+8时区
    if (typeof dateString === 'string' && dateString.match(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d{3})?$/)) {
      try {
        date = new Date(dateString + '+08:00')
        if (isNaN(date.getTime())) {
          return dateString // 仍然失败，返回原始字符串
        }
      } catch (e) {
        return dateString
      }
    } else {
      return dateString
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

const formatDateTime = (dateString) => {
  if (!dateString) return ''
  
  // 后端返回的格式是 "2025-12-03T15:37:00"（不带时区，但后端已指定为Asia/Shanghai时区，UTC+8）
  // 关键问题：当浏览器解析不带时区的ISO字符串时，会将其作为本地时间解析
  // 如果服务器时区是UTC+8，而用户时区也是UTC+8，则解析正确
  // 如果服务器时区是UTC+8，而用户时区是UTC+0，则解析会错误（相差8小时）
  
  let date
  try {
    if (typeof dateString === 'string') {
      // 检查是否包含时区信息
      const hasTimezone = dateString.includes('Z') || dateString.includes('+') || dateString.match(/[+-]\d{2}:\d{2}$/)
      
      // 匹配不带时区的ISO格式（可能包含毫秒）
      // 格式类似 "2025-12-03T15:37:00" 或 "2025-12-03T15:37:00.123"
      if (!hasTimezone && dateString.match(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d{3})?$/)) {
        // 格式类似 "2025-12-03T15:37:00"，不带时区
        // 后端返回的是服务器时区（Asia/Shanghai，UTC+8）的时间
        // 需要手动添加时区信息，然后让浏览器正确解析
        
        // 方案：手动添加UTC+8时区信息
        // 这样浏览器会正确解析为UTC+8时区的时间，然后自动转换为用户本地时间显示
        date = new Date(dateString + '+08:00')
        
        // 如果解析失败，尝试直接解析（假设用户和服务器在同一时区）
        if (isNaN(date.getTime())) {
          date = new Date(dateString)
        }
      } else {
        // 包含时区信息，直接解析
        date = new Date(dateString)
      }
    } else {
      date = new Date(dateString)
    }
  } catch (e) {
    console.error('日期解析异常:', dateString, e)
    // 尝试直接解析
    date = new Date(dateString)
  }
  
  // 检查日期是否有效
  if (isNaN(date.getTime())) {
    console.error('无效的日期:', dateString)
    // 最后尝试：如果是标准格式但没有时区，添加UTC+8时区（可能包含毫秒）
    if (typeof dateString === 'string' && dateString.match(/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d{3})?$/)) {
      try {
        date = new Date(dateString + '+08:00')
        if (isNaN(date.getTime())) {
          return dateString // 仍然失败，返回原始字符串
        }
      } catch (e) {
        return dateString
      }
    } else {
      return dateString
    }
  }
  
  // 使用本地时区显示时间（date对象已经转换为用户本地时间）
  const now = new Date()
  const today = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  const messageDate = new Date(date.getFullYear(), date.getMonth(), date.getDate())
  
  const diff = now.getTime() - date.getTime()
  
  // 如果是今天，只显示时间（使用本地时区）
  if (today.getTime() === messageDate.getTime()) {
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    return `${hours}:${minutes}`
  }
  
  // 如果是昨天
  const yesterday = new Date(today)
  yesterday.setDate(yesterday.getDate() - 1)
  if (messageDate.getTime() === yesterday.getTime()) {
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    return `昨天 ${hours}:${minutes}`
  }
  
  // 如果是本周（7天内）
  if (diff < 604800000 && diff > 0) {
    const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    return `${weekdays[date.getDay()]} ${hours}:${minutes}`
  }
  
  // 其他情况，显示完整日期时间
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  
  // 如果是今年，不显示年份
  if (year === now.getFullYear()) {
    return `${month}-${day} ${hours}:${minutes}`
  } else {
    return `${year}-${month}-${day} ${hours}:${minutes}`
  }
}

const formatDuration = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

// 检查是否为带文字说明的图片
const isImageWithCaption = (content) => {
  return content && content.includes('|') && content.split('|').length === 2
}

// 从content中提取图片URL
const getImageUrlFromContent = (content) => {
  if (!content) return ''
  const parts = content.split('|')
  return parts[0] || content
}

// 从content中提取文字说明
const getCaptionFromContent = (content) => {
  if (!content) return ''
  const parts = content.split('|')
  return parts.length === 2 ? parts[1] : ''
}

// 检查音频消息是否包含文字
const isAudioWithText = (content) => {
  if (!content || typeof content !== 'string') return false;
  return content.includes('|') && content.split('|').length > 1;
}

// 从音频消息内容中提取音频URL
const getAudioUrlFromContent = (content) => {
  if (!content || typeof content !== 'string') return content;
  const parts = content.split('|');
  return parts[0] || content;
}

// 从音频消息内容中提取文字
const getTextFromAudioContent = (content) => {
  if (!content || typeof content !== 'string') return '';
  const parts = content.split('|');
  return parts.length > 1 ? parts.slice(1).join('|') : '';
}

// 统一上传认证头，避免服务端渲染时报 sessionStorage 未定义
const authHeaders = computed(() => {
  try {
    const token = typeof window !== 'undefined' && window.sessionStorage && window.sessionStorage.getItem
      ? window.sessionStorage.getItem('token')
      : ''
    return token ? { Authorization: `Bearer ${token}` } : {}
  } catch (e) {
    return {}
  }
})

// 视频功能已下线

// 右键菜单处理
const handleRightClick = (event, message) => {
  // 只有自己发送的消息才能撤回
  if (message.senderId !== currentUserId.value) return
  
  // 已经撤回的消息不能再撤回
  if (isMessageRecalled(message)) return
  
  contextMenuPosition.value = { x: event.clientX, y: event.clientY }
  contextMessageId.value = message.id || message.clientMsgId
  showContextMenu.value = true
  
  // 点击其他地方关闭菜单
  const closeMenu = () => {
    showContextMenu.value = false
    document.removeEventListener('click', closeMenu)
  }
  
  setTimeout(() => {
    document.addEventListener('click', closeMenu)
  }, 0)
}


// 撤回消息
const recallMessage = async () => {
  if (!contextMessageId.value) return
  
  try {
    // 调用后端API撤回消息
    await request.delete(`/api/dm/message/${contextMessageId.value}`)
    
    // 更新本地消息
    const messageIndex = messages.value.findIndex(m => 
      (m.id || m.clientMsgId) === contextMessageId.value
    )
    
    if (messageIndex !== -1) {
      // 只修改当前会话的消息
      if (messages.value[messageIndex].senderId === currentUserId.value) {
        messages.value[messageIndex] = {
          ...messages.value[messageIndex],
          isRecalled: true,
          content: '[撤回了一条消息]',
          contentType: 'TEXT'
        }
      }
    }
    
    ElMessage.success('消息已撤回')
    showContextMenu.value = false
  } catch (error) {
    console.error('撤回消息失败:', error)
    ElMessage.error('撤回消息失败')
    showContextMenu.value = false
  }
}

// 通过按钮直接撤回指定ID消息
const recallMessageById = async (id) => {
  if (!id) return
  contextMessageId.value = id
  await recallMessage()
}

// WebSocket事件处理
const handleDirectMessage = async (data) => {
  console.log('[handleDirectMessage] ========== 收到WebSocket私信消息 ==========')
  console.log('[handleDirectMessage] 完整数据:', data)
  
  // WebSocket返回的数据结构: { type: 'dm', data: {...} }
  // 但是经过websocket.js处理，回调函数收到的是 data.data
  let message = null
  
  if (data.data) {
    // 如果data.data存在，说明是从websocket.js转发过来的
    message = data.data
  } else if (data.type === 'dm' && data.data) {
    // 如果data.type === 'dm'，那么消息在data.data中
    message = data.data
  } else {
    // 否则，data本身就是消息
    message = data
  }
  
  console.log('[handleDirectMessage] 解析后的消息:', message)
  console.log('[handleDirectMessage] 当前用户ID:', currentUserId.value, '当前会话ID:', selectedThreadId.value)
  console.log('[handleDirectMessage] 消息发送者:', message.senderId, '消息接收者:', message.receiverId)
  
  // 获取当前会话的peerId
  let currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
  let currentPeerId = currentThread?.peerId
  
  console.log('[handleDirectMessage] 初始查找会话:', { currentThread, currentPeerId, selectedThreadId: selectedThreadId.value })
  
  // 如果是临时会话，可能还没有真实ID，需要通过peerId匹配
  if (!currentThread && selectedThreadId.value) {
    const threadIdStr = String(selectedThreadId.value)
    console.log('[handleDirectMessage] 未找到会话，检查是否为临时会话:', threadIdStr)
    
    if (threadIdStr.startsWith('temp-')) {
      console.log('[handleDirectMessage] 是临时会话，尝试通过peerId匹配')
      // 临时会话：通过消息的receiverId或senderId来匹配
      if (message.senderId === currentUserId.value) {
        // 我发送的消息，通过receiverId匹配
        console.log('[handleDirectMessage] 我发送的消息，通过receiverId匹配:', message.receiverId)
        currentThread = messageThreads.value.find(t => t.peerId === message.receiverId)
      } else if (message.receiverId === currentUserId.value) {
        // 我接收的消息，通过senderId匹配
        console.log('[handleDirectMessage] 我接收的消息，通过senderId匹配:', message.senderId)
        currentThread = messageThreads.value.find(t => t.peerId === message.senderId)
      }
      currentPeerId = currentThread?.peerId
      console.log('[handleDirectMessage] 通过peerId匹配后的会话:', { currentThread, currentPeerId })
    }
  }
  
  // 检查是否属于当前会话
  // 情况1: 我是接收者，对方是发送者（对方给我发消息）
  // 注意：需要处理类型转换，因为peerId可能是字符串，而message.senderId可能是数字
  const isIncomingMessage = message.receiverId === currentUserId.value && 
                            (Number(message.senderId) === Number(currentPeerId) || 
                             (currentThread && Number(currentThread.peerId) === Number(message.senderId)))
  
  // 情况2: 我是发送者，对方是接收者（我刚刚发的消息被确认返回）
  // 注意：需要处理类型转换，因为peerId可能是字符串，而message.receiverId可能是数字
  const isMyOutgoingMessage = message.senderId === currentUserId.value &&
                              (Number(message.receiverId) === Number(currentPeerId) ||
                               (currentThread && Number(currentThread.peerId) === Number(message.receiverId)))
  
  console.log('[handleDirectMessage] 会话匹配结果:', {
    currentPeerId,
    currentThread,
    messageSenderId: message.senderId,
    messageReceiverId: message.receiverId,
    isIncomingMessage,
    isMyOutgoingMessage,
    belongsToCurrentThread: isIncomingMessage || isMyOutgoingMessage
  })
  
  if (isIncomingMessage || isMyOutgoingMessage) {
    // 规范化消息，确保撤回状态正确
    message = normalizeMessage(message)
    
    // 检查消息是否已存在（防止重复）
    const exists = messages.value.some(m => {
      if (m.id && message.id) {
        return m.id === message.id
      }
      if (m.clientMsgId && message.clientMsgId) {
        return m.clientMsgId === message.clientMsgId
      }
      return false
    })
    
    if (!exists) {
      console.log('[handleDirectMessage] 添加到当前会话消息列表')
      messages.value.push(message)
      nextTick(() => {
        scrollToBottom()
      })
      
    // 如果是对方发来的消息，视为已对答，解除限制
    const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
    if (currentThread) {
      const peerId = currentThread.peerId
      const senderId = message.sender?.id || message.senderId
        console.log('[handleDirectMessage] 检查对方是否回复:', { senderId, peerId, match: Number(senderId) === Number(peerId) })
        if (Number(senderId) === Number(peerId)) {
          console.log('[handleDirectMessage] 对方已回复，解除限制')
        remainingMessages.value = -1
      }
    }
      
      // 如果是我发送的消息被确认返回，且当前会话是临时会话，更新为真实会话ID
      if (isMyOutgoingMessage && message.threadId) {
        const threadIdStr = String(selectedThreadId.value)
        console.log('[handleDirectMessage] 检查是否需要更新临时会话ID:', { threadIdStr, isTemp: threadIdStr.startsWith('temp-'), messageThreadId: message.threadId })
        
        if (threadIdStr.startsWith('temp-')) {
          console.log('[handleDirectMessage] 开始更新临时会话ID为真实ID')
          // 先尝试通过当前selectedThreadId查找
          let currentThreadIndex = messageThreads.value.findIndex(t => t.id === selectedThreadId.value)
          console.log('[handleDirectMessage] 通过selectedThreadId查找会话索引:', currentThreadIndex)
          
          // 如果找不到，尝试通过peerId查找（可能selectedThreadId已经变化）
          if (currentThreadIndex === -1 && currentThread) {
            console.log('[handleDirectMessage] 通过peerId查找临时会话:', currentThread.peerId)
            currentThreadIndex = messageThreads.value.findIndex(t => 
              t.peerId === currentThread.peerId && String(t.id).startsWith('temp-')
            )
            console.log('[handleDirectMessage] 通过peerId找到的会话索引:', currentThreadIndex)
          }
          
          if (currentThreadIndex !== -1) {
            const threadToUpdate = messageThreads.value[currentThreadIndex]
            // 保存peerId，确保更新后仍能匹配
            const savedPeerId = threadToUpdate.peerId
            const oldThreadId = threadToUpdate.id
            console.log('[handleDirectMessage] 准备更新会话:', { oldThreadId, newThreadId: message.threadId, savedPeerId })
            
            // 先更新会话列表中的ID，确保 selectedThread 计算属性能正确找到会话
            threadToUpdate.id = message.threadId
            console.log('[handleDirectMessage] 已更新会话列表中的ID')
            
            // 使用 nextTick 确保响应式更新完成后再更新 selectedThreadId
            await nextTick()
            console.log('[handleDirectMessage] nextTick完成，检查更新后的会话')
            
            // 再次验证会话是否存在，确保不会导致闪退
            const updatedThread = messageThreads.value.find(t => t.id === message.threadId)
            console.log('[handleDirectMessage] 更新后的会话:', updatedThread)
            
            if (updatedThread && updatedThread.peerId === savedPeerId) {
              // 确保更新selectedThreadId时，selectedThread计算属性能找到会话
              const oldSelectedThreadId = selectedThreadId.value
              selectedThreadId.value = message.threadId
              console.log('[handleDirectMessage] ✅ 临时会话已更新为真实会话ID:', { oldSelectedThreadId, newSelectedThreadId: message.threadId, peerId: savedPeerId })
              
              // 验证selectedThread计算属性是否能找到会话
              const verifyThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
              console.log('[handleDirectMessage] 验证selectedThread:', verifyThread)
              if (!verifyThread) {
                console.error('[handleDirectMessage] ❌ 严重错误：更新后selectedThread找不到会话！')
                // 如果验证失败，恢复临时ID
                selectedThreadId.value = oldSelectedThreadId
                console.error('[handleDirectMessage] 已恢复临时ID，避免闪退')
    } else {
                console.log('[handleDirectMessage] ✅ 验证通过，会话更新成功')
              }
            } else {
              console.error('[handleDirectMessage] ❌ 更新会话ID失败：找不到更新后的会话或peerId不匹配', { updatedThread, savedPeerId })
              // 如果更新失败，保持临时ID，避免闪退
            }
          } else {
            console.warn('[handleDirectMessage] ⚠️ 找不到临时会话，无法更新为真实会话ID')
          }
        }
      }
    } else {
      console.log('[handleDirectMessage] 消息已存在，更新消息（使用服务器时间）')
      // 如果消息已存在（临时消息），更新为服务器返回的真实消息（使用服务器时间）
      const index = messages.value.findIndex(m => {
        if (m.id && message.id) {
          return m.id === message.id
        }
        if (m.clientMsgId && message.clientMsgId) {
          return m.clientMsgId === message.clientMsgId
        }
        return false
      })
      if (index !== -1) {
        // 保留临时消息的显示，但更新为服务器返回的真实数据（包括正确的时间）
        messages.value[index] = {
          ...message,
          sender: message.sender || messages.value[index].sender
        }
        console.log('[handleDirectMessage] 已更新消息，索引:', index)
      }
      
      // 即使消息已存在，如果是第一次发送（临时会话），也需要更新临时会话ID
      if (isMyOutgoingMessage && message.threadId) {
        const threadIdStr = String(selectedThreadId.value)
        console.log('[handleDirectMessage] 消息已存在，但检查是否需要更新临时会话ID:', { threadIdStr, isTemp: threadIdStr.startsWith('temp-'), messageThreadId: message.threadId })
        
        if (threadIdStr.startsWith('temp-')) {
          console.log('[handleDirectMessage] 开始更新临时会话ID为真实ID（消息已存在的情况）')
          // 先尝试通过当前selectedThreadId查找
          let currentThreadIndex = messageThreads.value.findIndex(t => t.id === selectedThreadId.value)
          console.log('[handleDirectMessage] 通过selectedThreadId查找会话索引:', currentThreadIndex)
          
          // 如果找不到，尝试通过peerId查找（可能selectedThreadId已经变化）
          if (currentThreadIndex === -1 && currentThread) {
            console.log('[handleDirectMessage] 通过peerId查找临时会话:', currentThread.peerId)
            currentThreadIndex = messageThreads.value.findIndex(t => 
              t.peerId === currentThread.peerId && String(t.id).startsWith('temp-')
            )
            console.log('[handleDirectMessage] 通过peerId找到的会话索引:', currentThreadIndex)
          }
          
          if (currentThreadIndex !== -1) {
            const threadToUpdate = messageThreads.value[currentThreadIndex]
            // 保存peerId，确保更新后仍能匹配
            const savedPeerId = threadToUpdate.peerId
            const oldThreadId = threadToUpdate.id
            console.log('[handleDirectMessage] 准备更新会话:', { oldThreadId, newThreadId: message.threadId, savedPeerId })
            
            // 先更新会话列表中的ID，确保 selectedThread 计算属性能正确找到会话
            threadToUpdate.id = message.threadId
            console.log('[handleDirectMessage] 已更新会话列表中的ID')
            
            // 使用 nextTick 确保响应式更新完成后再更新 selectedThreadId
            await nextTick()
            console.log('[handleDirectMessage] nextTick完成，检查更新后的会话')
            
            // 再次验证会话是否存在，确保不会导致闪退
            const updatedThread = messageThreads.value.find(t => t.id === message.threadId)
            console.log('[handleDirectMessage] 更新后的会话:', updatedThread)
            
            if (updatedThread && updatedThread.peerId === savedPeerId) {
              // 确保更新selectedThreadId时，selectedThread计算属性能找到会话
              const oldSelectedThreadId = selectedThreadId.value
              selectedThreadId.value = message.threadId
              console.log('[handleDirectMessage] ✅ 临时会话已更新为真实会话ID（消息已存在）:', { oldSelectedThreadId, newSelectedThreadId: message.threadId, peerId: savedPeerId })
              
              // 验证selectedThread计算属性是否能找到会话
              const verifyThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
              console.log('[handleDirectMessage] 验证selectedThread:', verifyThread)
              if (!verifyThread) {
                console.error('[handleDirectMessage] ❌ 严重错误：更新后selectedThread找不到会话！')
                // 如果验证失败，恢复临时ID
                selectedThreadId.value = oldSelectedThreadId
                console.error('[handleDirectMessage] 已恢复临时ID，避免闪退')
              } else {
                console.log('[handleDirectMessage] ✅ 验证通过，会话更新成功')
              }
            } else {
              console.error('[handleDirectMessage] ❌ 更新会话ID失败：找不到更新后的会话或peerId不匹配', { updatedThread, savedPeerId })
              // 如果更新失败，保持临时ID，避免闪退
            }
          } else {
            console.warn('[handleDirectMessage] ⚠️ 找不到临时会话，无法更新为真实会话ID')
          }
        }
      }
    }
  } else {
    console.log('不属于当前会话，更新/创建会话项')
    const senderId = message.sender?.id || message.senderId
    const receiverId = message.receiverId
    const peerIdForMe = message.receiverId === currentUserId.value ? senderId : receiverId
    
    // 尝试按 peerId 找到会话
    let thread = messageThreads.value.find(t => t.peerId === peerIdForMe)
    
    if (!thread) {
      // 如果不存在则创建一个新的会话项
      const peerName = message.sender?.nickname || '用户'
      const peerAvatar = message.sender?.avatar || '/default-avatar.jpg'
      thread = {
        id: message.threadId || `temp-${Date.now()}`,
        peerId: peerIdForMe,
        name: peerName,
        avatar: peerAvatar,
        lastMessage: (message.contentType === 'AUDIO') ? '[语音]'
                     : (message.contentType === 'IMAGE') ? '[图片]'
                     : (message.contentType === 'TEXT') ? (message.content || '发送了一条消息')
                     : '发送了一条消息',
        unreadCount: message.receiverId === currentUserId.value ? 1 : 0
      }
      messageThreads.value.unshift(thread)
    } else {
      // 已存在则更新预览与未读
      thread.lastMessage = (message.contentType === 'AUDIO') ? '[语音]'
                       : (message.contentType === 'IMAGE') ? '[图片]'
                       : (message.contentType === 'TEXT') ? (message.content || '发送了一条消息')
                       : '发送了一条消息'
      if (message.receiverId === currentUserId.value) {
        // 如果当前就在该会话，不增加未读，保持实时已读
        const active = selectedThreadId.value && currentThread?.peerId === thread.peerId
        thread.unreadCount = active ? 0 : (thread.unreadCount || 0) + 1
      }
    }
    
    // 重新汇总未读
    unreadMessages.value = messageThreads.value.reduce((sum, t) => sum + (t.unreadCount || 0), 0)
  }
  
  // 更新未读消息计数
  updateUnreadMessageCount()
}

const handleDirectMessageCount = (counts) => {
  console.log('收到未读计数更新:', counts)
  
  // counts 可能是 { type: 'dmCount', data: {...} } 或直接的计数对象
  let countData = null
  if (counts.data) {
    countData = counts.data
  } else {
    countData = counts
  }
  
  console.log('解析后的计数数据:', countData)
  
  // 更新未读消息计数
  if (typeof countData === 'object' && countData !== null) {
    // 如果是 Map<Long, Integer> 格式
    // 若当前正在查看某个会话，将该会话的未读清零（实时已读）
    const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
    if (currentThread && currentThread.peerId != null && Object.prototype.hasOwnProperty.call(countData, currentThread.peerId)) {
      countData[currentThread.peerId] = 0
    }
    let total = 0
    for (const key in countData) {
      total += countData[key] || 0
    }
    unreadMessages.value = total
    console.log('更新后的未读消息数:', total)
  } else if (typeof countData === 'number') {
    unreadMessages.value = countData
    console.log('更新后的未读消息数:', countData)
  }
}

const handleDirectMessageError = (error) => {
  // error 可能来自 wsManager，结构：{ type: 'dmError', error: '...' }
  const messageText = error?.error || error?.message || ''
  console.error('私信错误:', error)
  
  // 找到最近一条未确认的自己发送的临时消息，打上失败标记
  const lastOwnIdx = [...messages.value].reverse().findIndex(m => m.senderId === currentUserId.value && !m.id)
  if (lastOwnIdx !== -1) {
    const realIdx = messages.value.length - 1 - lastOwnIdx
    const isBlockedByPeer = messageText.includes('对方已将你拉黑')
    const isBlockingPeer = messageText.includes('你已拉黑对方')
    
    if (isBlockedByPeer) {
      messages.value[realIdx] = {
        ...messages.value[realIdx],
        failedReason: 'BLOCKED'
      }
      const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
      if (currentThread && !blockedByUserIds.value.includes(currentThread.peerId)) {
        blockedByUserIds.value.push(currentThread.peerId)
      }
    } else if (isBlockingPeer) {
      messages.value[realIdx] = {
        ...messages.value[realIdx],
        failedReason: 'BLOCKED_BY_ME'
      }
    } else {
      messages.value[realIdx] = {
        ...messages.value[realIdx],
        failedReason: 'FAILED'
      }
    }
  }
}

// 拉黑用户
const blockUser = async () => {
  try {
    const currentThread = messageThreads.value.find(t => t.id === selectedThreadId.value)
    if (!currentThread || !currentThread.peerId) {
      ElMessage.error('无法拉黑：用户信息错误')
      return
    }
    
    // 调用后端API拉黑用户
    await request.post(`/api/users/${currentThread.peerId}/block`)
    
    isBlocking.value = true
    ElMessage.success('已拉黑该用户，对方将无法再向你发送消息')
    
    // 可以关闭对话框并返回
    showBlockDialog.value = false
  } catch (error) {
    console.error('拉黑失败:', error)
    ElMessage.error('拉黑失败')
  }
}

// 更新未读消息计数
const updateUnreadMessageCount = async () => {
  try {
    const response = await request.get('/api/dm/threads')
    if (response.data) {
      // 使用Map按peerId去重，保留每个peerId最新的会话
      const threadMap = new Map()
      response.data.forEach(thread => {
        const peerId = thread.peer.id
        if (!threadMap.has(peerId) || thread.threadId > threadMap.get(peerId).threadId) {
          threadMap.set(peerId, thread)
        }
      })
      messageThreads.value = Array.from(threadMap.values()).map(thread => ({
        id: thread.threadId, // 使用threadId作为会话ID
        peerId: thread.peer.id, // 对等用户的ID
        name: thread.peer.nickname,
        avatar: thread.peer.avatar || '/default-avatar.jpg',
        lastMessage: thread.lastMessagePreview || '暂无消息',
        unreadCount: thread.unreadCount || 0
      }))
      unreadMessages.value = messageThreads.value.reduce((sum, thread) => sum + (thread.unreadCount || 0), 0)
    }
  } catch (error) {
    console.error('更新未读消息计数失败:', error)
  }
}

// 生命周期
onMounted(async () => {
  console.log('DirectMessage组件挂载')
  
  // 加载已处理的通知记录
  loadProcessedNotifications()
  
  // 初始化WebSocket连接
  if (!wsManager.isConnected) {
    console.log('WebSocket未连接，正在初始化...')
    wsManager.init()
  } else {
    console.log('WebSocket已连接')
  }
  
  await loadCurrentUserInfo()
  
  // 预加载我拉黑的用户ID列表，用于灰显线程
  try {
    const res = await request.get('/api/users/blocked/list')
    if (Array.isArray(res.data)) {
      blockedUserIds.value = res.data
    }
  } catch (e) {
    console.warn('加载拉黑列表失败', e)
  }

  // 加载我被哪些人拉黑了（对方拉黑了我）
  try {
    const res2 = await request.get('/api/users/blocked/me')
    if (Array.isArray(res2.data)) {
      blockedByUserIds.value = res2.data
    }
  } catch (e) {
    console.warn('加载被拉黑列表失败', e)
  }
  
  // 检查是否从作者主页或文章详情页跳转过来
  const authorId = route.params.id || route.query.id
  
  // 先加载所有已存在的会话
  await loadMessageThreads()
  
  // 预加载回复和点赞的未读数量（不加载详细列表，只加载数量）
  await loadReplyNotificationsCount()
  await loadLikesNotificationsCount()
  
  // 预加载系统通知（确保未读数量正确显示）
  await loadSystemNotifications()
  
  // 检查路由参数，决定显示哪个标签页
  const tabParam = route.query.tab
  if (tabParam && ['replies', 'likes', 'notifications', 'messages', 'settings'].includes(tabParam)) {
    activeTab.value = tabParam
  }
  
  // 如果有authorId，创建或选择会话（必须在loadMessageThreads之后）
  if (authorId) {
    // 切换到"我的消息"标签页
    activeTab.value = 'messages'
    // 如果是从作者主页或文章详情页跳转，创建或选择与该作者的会话
    await createOrSelectThread(authorId)
  }
  
  // 注册WebSocket事件监听
  console.log('注册WebSocket事件监听器')
  wsManager.on('dm', handleDirectMessage)
  wsManager.on('notification', handleWsNotification)
  wsManager.on('dmCount', handleDirectMessageCount)
  wsManager.on('dmError', handleDirectMessageError)
  
  // 监听通知中心的已读和清空操作，实现同步
  const { emitter } = await import('@/utils/eventBus.js')
  emitter.on('notifications-marked-read', handleNotificationsMarkedReadFromCenter)
  emitter.on('notifications-cleared', handleNotificationsClearedFromCenter)

  console.log('DirectMessage组件初始化完成')
})

// 处理通知中心的已读同步
const handleNotificationsMarkedReadFromCenter = (data) => {
  if (data.source === 'notification-center') {
    console.log('收到通知中心的已读同步事件')
    systemNotifications.value.forEach(n => {
      n.isRead = true
      n.read = true
    })
    unreadSystemNotifications.value = 0
  }
}

// 处理通知中心的清空同步
const handleNotificationsClearedFromCenter = (data) => {
  if (data.source === 'notification-center') {
    console.log('收到通知中心的清空同步事件')
    systemNotifications.value = []
    unreadSystemNotifications.value = 0
  }
}

onUnmounted(async () => {
  wsManager.off('dm', handleDirectMessage)
  wsManager.off('notification')
  wsManager.off('dmCount', handleDirectMessageCount)
  wsManager.off('dmError', handleDirectMessageError)
  
  // 移除事件总线监听
  const { emitter } = await import('@/utils/eventBus.js')
  emitter.off('notifications-marked-read', handleNotificationsMarkedReadFromCenter)
  emitter.off('notifications-cleared', handleNotificationsClearedFromCenter)

  // 清理语音识别
  if (recognition.value && isVoiceRecording.value) {
    recognition.value.stop()
  }
  
  // 清理语音输入相关资源
  if (voiceInputMediaRecorder.value && isVoiceRecording.value) {
    voiceInputMediaRecorder.value.stop()
  }
  if (voiceInputTimer.value) {
    clearInterval(voiceInputTimer.value)
    voiceInputTimer.value = null
  }
  // 清理预览URL
  if (recordedAudioUrl.value) {
    URL.revokeObjectURL(recordedAudioUrl.value)
    recordedAudioUrl.value = ''
  }
  // 清理录制的音频Blob
  recordedAudioBlob.value = null
  recordedText.value = ''
})
</script>

<style scoped lang="scss">
.message-center {
  display: flex;
  min-height: calc(100vh - 80px);
  background-size: cover;
  background-position: center;
  background-attachment: fixed;
  margin: 0;
  border-radius: 0;
  overflow: hidden;
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: inherit;
    filter: brightness(0.9) contrast(1.1);
    opacity: 0.6;
    z-index: 0;
  }
  
  > * {
    position: relative;
    z-index: 1;
  }
}

.fade-in {
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.left-sidebar {
  width: 280px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
  border-right: 2px solid rgba(16, 185, 129, 0.2);
  box-shadow: 0 4px 16px rgba(0,0,0,0.1);
  border-radius: 0 1rem 1rem 0;
  display: flex;
  flex-direction: column;
  
  .sidebar-header {
    padding: 24px 20px;
    border-bottom: 2px solid rgba(16, 185, 129, 0.2);
    background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
    
    .center-title {
      margin: 0;
      font-size: 20px;
      font-weight: 600;
      background: linear-gradient(135deg, #10b981 0%, #059669 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
      display: flex;
      align-items: center;
      gap: 8px;
      
      .el-icon {
        color: #10b981;
        font-size: 24px;
      }
    }
  }
  
  .sidebar-menu {
    flex: 1;
    padding: 16px 0;
    
    .menu-item {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 12px 20px;
      cursor: pointer;
      transition: all 0.2s ease;
      position: relative;
      
      .menu-content {
        display: flex;
        align-items: center;
      }
      
      &:hover {
        background: rgba(16, 185, 129, 0.1);
        transform: translateX(4px);
      }
      
      &.active {
        background: linear-gradient(135deg, rgba(16, 185, 129, 0.15) 0%, rgba(5, 150, 105, 0.15) 100%);
        color: #10b981;
        font-weight: 600;
        border-left: 3px solid #10b981;
        
        .menu-dot {
          background: #10b981;
        }
      }
      
      .menu-dot {
        width: 8px;
        height: 8px;
        border-radius: 50%;
        background: #d1d5db;
        margin-right: 12px;
        transition: all 0.2s ease;
      }
      
      .unread-badge {
        background: #ff4d4f;
        color: white;
        font-size: 11px;
        font-weight: 600;
        padding: 2px 6px;
        border-radius: 10px;
        min-width: 18px;
        text-align: center;
        line-height: 1.4;
      }
    }
  }
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: transparent;
  
  .content-area {
    flex: 1;
    display: flex;
    min-height: 0;
    
    .message-list {
      width: 320px;
      display: flex;
      flex-direction: column;
      transition: all 0.3s ease;
      background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
      backdrop-filter: blur(10px);
      border-radius: 1rem 0 0 1rem;
      border: 2px solid rgba(16, 185, 129, 0.2);
      border-right: none;
      box-shadow: 0 4px 16px rgba(0,0,0,0.1);
      margin: 16px 0 16px 16px;
      
      &.full-width {
        width: 100%;
        border-right: none;
      }
      
      .list-header {
        padding: 20px 24px 16px;
        border-bottom: none;
        background: transparent;
        backdrop-filter: none;
        border-radius: 0;
        border: none;
        box-shadow: none;
        margin: 0;
        display: flex;
        justify-content: space-between;
        align-items: center;
        
        h4 {
          margin: 0;
          font-size: 18px;
          font-weight: 700;
          background: linear-gradient(135deg, #10b981 0%, #059669 100%);
          -webkit-background-clip: text;
          -webkit-text-fill-color: transparent;
          background-clip: text;
        }
        
        .list-actions {
          display: flex;
          gap: 8px;
          align-items: center;
        }
      }
      
      .threads-list, .notification-list, .settings-list {
        flex: 1;
        overflow-y: auto;
        overflow-x: hidden;
        padding: 8px;
        height: calc(100vh - 230px);
        
        .loading-state {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          height: 200px;
          color: #10b981;
          background: rgba(255, 255, 255, 0.9);
          backdrop-filter: blur(10px);
          border-radius: 1rem;
          border: 2px solid rgba(16, 185, 129, 0.2);
          margin: 20px;
          
          .loading-icon {
            font-size: 32px;
            margin-bottom: 16px;
            animation: spin 1s linear infinite;
            color: #10b981;
          }
          
          span {
            color: #1e293b;
            font-weight: 500;
          }
        }
        
        .empty-state {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          height: 200px;
          color: #1e293b;
          background: rgba(255, 255, 255, 0.9);
          backdrop-filter: blur(10px);
          border-radius: 1rem;
          border: 2px solid rgba(16, 185, 129, 0.2);
          margin: 20px;
          box-shadow: 0 4px 16px rgba(0,0,0,0.1);
          padding: 24px;
          
          .el-icon {
            font-size: 48px;
            margin-bottom: 16px;
            color: #10b981;
          }
          
          p {
            margin: 0;
            font-size: 16px;
            font-weight: 500;
            color: #1e293b;
          }
        }
        
        .notification-items {
          display: grid;
          gap: 1rem;
          padding: 1rem;
          
          .notification-card {
            display: flex;
            align-items: center;
            padding: 1rem 1.5rem;
            cursor: pointer;
            transition: all 0.3s ease;
            background: linear-gradient(135deg, rgba(250, 238, 238, 0.95) 0%, rgba(228, 255, 231, 0.9) 50%);
            border-radius: 1rem;
            box-shadow: 0 4px 16px rgba(0,0,0,0.1);
            
            &:hover {
              transform: translateY(-5px);
              box-shadow: 0 6px 20px rgba(0,0,0,0.15);
            }
            
            &.read {
              background: linear-gradient(135deg, rgba(253, 238, 238, 0.95) 0%, rgba(228, 255, 231, 0.9) 90%);
              
              .unread-dot {
                display: none;
              }
            }
            
            .avatar {
              width: 44px;
              height: 44px;
              border-radius: 50%;
              margin-right: 16px;
              object-fit: cover;
              background: #eee;
              flex-shrink: 0;
              border: 3px solid white;
              box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            }
            
            .content-wrapper {
              flex: 1;
              min-width: 0;
              
              .notification-content {
                display: flex;
                align-items: center;
                gap: 4px;
                font-size: 15px;
                color: #333;
                margin-bottom: 6px;
                line-height: 1.5;
                
                .nickname {
                  color: #10b981;
                  font-weight: 600;
                  cursor: pointer;
                  
                  &:hover {
                    text-decoration: underline;
                  }
                }
              }
              
              .notification-time {
                font-size: 12px;
                color: #888;
              }
            }
            
            .unread-dot {
              width: 10px;
              height: 10px;
              background: #ff4d4f;
              border-radius: 50%;
              margin-left: auto;
              box-shadow: 0 0 8px rgba(255, 77, 79, 0.5);
            }
          }
        }

        
        .thread-item {
          display: flex;
          align-items: center;
          padding: 16px 24px;
          cursor: pointer;
          transition: all 0.3s ease;
          position: relative;
          background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
          backdrop-filter: blur(10px);
          border-radius: 1rem;
          border: 2px solid rgba(16, 185, 129, 0.2);
          box-shadow: 0 4px 16px rgba(0,0,0,0.1);
          margin: 12px;
          
          &:hover {
            transform: translateY(-3px);
            box-shadow: 0 8px 24px rgba(16, 185, 129, 0.2);
            border-color: rgba(16, 185, 129, 0.4);
          }
          
          &.active {
            background: linear-gradient(135deg, rgba(16, 185, 129, 0.15) 0%, rgba(16, 185, 129, 0.25) 100%);
            border-color: #10b981;
            border-width: 3px;
            box-shadow: 0 8px 24px rgba(16, 185, 129, 0.3);
            transform: translateY(-2px);
            
            .thread-name {
              color: #059669;
              font-weight: 700;
            }
            
            .thread-preview {
              color: #047857;
            }
          }
          
          // 未选中状态
          &:not(.active) {
            background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
            border-color: rgba(16, 185, 129, 0.2);
            
            .thread-name {
              color: #1e293b;
              font-weight: 600;
            }
            
            .thread-preview {
              color: #64748b;
            }
          }

          &.is-blocked {
            filter: grayscale(0.3);
            opacity: 0.8;
          }
          
          .thread-avatar {
            position: relative;
            margin-right: 12px;
          }
          
          .thread-actions {
            display: flex;
            align-items: center;
            gap: 8px;
            margin-left: auto;
            
            .delete-btn {
              width: 24px;
              height: 24px;
              padding: 0;
              background: rgba(239, 68, 68, 0.1);
              border: 1px solid rgba(239, 68, 68, 0.3);
              color: #ef4444;
              
              &:hover {
                background: rgba(239, 68, 68, 0.2);
                border-color: #ef4444;
                transform: scale(1.1);
              }
            }
            
            .official-badge {
              display: flex;
              align-items: center;
              justify-content: center;
              width: 24px;
              height: 24px;
              cursor: default;
              
              .icon {
                width: 20px;
                height: 20px;
              }
            }
          }
          
          .thread-info {
            flex: 1;
            min-width: 0;
            
            .thread-name {
              font-weight: 600;
              margin-bottom: 4px;
              white-space: nowrap;
              overflow: hidden;
              text-overflow: ellipsis;
              transition: color 0.3s ease;
              
              &.official-account {
                color: #10b981;
              }
            }
            
            .thread-preview {
              font-size: 14px;
              white-space: nowrap;
              overflow: hidden;
              text-overflow: ellipsis;
              transition: color 0.3s ease;
            }
          }
          
          .unread-count {
            background: #ff4d4f;
            color: white;
            font-size: 12px;
            padding: 2px 6px;
            border-radius: 10px;
            min-width: 18px;
            text-align: center;
            font-weight: 600;
          }
        }
        
        .setting-item {
          padding: 20px 24px;
          border-bottom: 1px solid rgba(16, 185, 129, 0.2);
          background: rgba(255, 255, 255, 0.9);
          backdrop-filter: blur(10px);
          border-radius: 1rem;
          border: 2px solid rgba(16, 185, 129, 0.2);
          margin: 12px;
          box-shadow: 0 4px 16px rgba(0,0,0,0.1);
          
          .setting-title {
            font-weight: 600;
            color: #1e293b;
            margin-bottom: 8px;
            font-size: 16px;
          }
          
          .setting-desc {
            color: #64748b;
            font-size: 14px;
            line-height: 1.6;
          }
        }
      }
    }
    
    .chat-area {
      flex: 1;
      display: flex;
      flex-direction: column;
      
      .empty-chat {
        flex: 1;
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
        backdrop-filter: blur(10px);
        border-radius: 1rem;
        border: 2px solid rgba(16, 185, 129, 0.2);
        box-shadow: 0 4px 16px rgba(0,0,0,0.1);
        margin: 16px;
        
        .empty-icon {
          width: 100px;
          height: 100px;
          border-radius: 50%;
          background: linear-gradient(135deg, #10b981 0%, #059669 100%);
          display: flex;
          align-items: center;
          justify-content: center;
          margin-bottom: 24px;
          box-shadow: 0 8px 25px rgba(16, 185, 129, 0.3);
          
          .el-icon {
            font-size: 48px;
            color: white;
          }
        }
        
        h3 {
          margin: 0 0 12px 0;
          font-size: 22px;
          font-weight: 700;
          background: linear-gradient(135deg, #10b981 0%, #059669 100%);
          -webkit-background-clip: text;
          -webkit-text-fill-color: transparent;
          background-clip: text;
        }
        
        p {
          margin: 0;
          font-size: 15px;
          color: #64748b;
          font-weight: 500;
        }
      }
      
      .chat-container {
        flex: 1;
        display: flex;
        flex-direction: column;
        height: calc(100vh - 230px);
        background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
        backdrop-filter: blur(10px);
        border-radius: 0 1rem 1rem 0;
        border: 2px solid rgba(16, 185, 129, 0.2);
        border-left: none;
        box-shadow: 0 4px 16px rgba(0,0,0,0.1);
        margin: 16px 16px 16px 0;
        overflow: hidden;
        
        .chat-header {
          padding: 20px 24px;
          border-bottom: 2px solid rgba(16, 185, 129, 0.1);
          background: transparent;
          display: flex;
          justify-content: space-between;
          align-items: center;
          
          h4 {
            margin: 0;
            font-size: 18px;
            font-weight: 700;
            background: linear-gradient(135deg, #10b981 0%, #059669 100%);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            background-clip: text;
          }
        }
        
        .messages-container {
          /* 固定在聊天容器内部，内容超出自身滚动，而不是顶起输入框 */
          flex: 1 1 0;
          overflow-y: auto;
          overflow-x: hidden;
          padding: 20px;
          background: transparent;
          min-height: 0; /* 关键：允许在flex容器内被压缩为不小于0，从而不推挤输入框 */
          
        .loading-container {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          height: 200px;
          color: #10b981;
            
            .loading-icon {
              font-size: 24px;
              margin-bottom: 12px;
              animation: spin 1s linear infinite;
            }
          }
          
          .empty-messages {
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            height: 300px;
            color: #1e293b;
            background: transparent;
            
            .empty-icon {
              width: 100px;
              height: 100px;
              border-radius: 50%;
              background: linear-gradient(135deg, #10b981 0%, #059669 100%);
              display: flex;
              align-items: center;
              justify-content: center;
              margin-bottom: 24px;
              box-shadow: 0 8px 25px rgba(16, 185, 129, 0.3);
              
              .el-icon {
                font-size: 48px;
                color: white;
              }
            }
            
            h3 {
              margin: 0 0 12px 0;
              font-size: 22px;
              font-weight: 700;
              background: linear-gradient(135deg, #10b981 0%, #059669 100%);
              -webkit-background-clip: text;
              -webkit-text-fill-color: transparent;
              background-clip: text;
            }
            
            p {
              margin: 0;
              font-size: 15px;
              color: #64748b;
              font-weight: 500;
            }
          }
          
          .messages-list {
            .message-wrapper {
              margin-bottom: 20px;
              display: flex;
              flex-direction: column;
              
              &.is-own {
                align-items: flex-end;
                
                .message-bubble {
                  background: linear-gradient(135deg, #a8e6cf 0%, #7fcdcd 100%);
                  color: white;
                  border-radius: 20px 20px 5px 20px;
                  box-shadow: 0 4px 15px rgba(168, 230, 207, 0.3);
                  
                  .message-meta {
                    color: rgba(255, 255, 255, 0.8);
                  }
                }
              }
              
              &:not(.is-own) {
                align-items: flex-start;
                
                .message-bubble {
                  background: white;
                  color: #2c3e50;
                  border-radius: 20px 20px 20px 5px;
                  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
                }
              }
              
              .message-bubble {
                max-width: 70%;
                padding: 16px 20px;
                position: relative;
                display: flex;
                align-items: flex-start;
                gap: 12px;
                
                .recall-btn {
                  position: absolute;
                  right: 8px;
                  bottom: 6px;
                  background: rgba(0,0,0,0.25);
                  color: #fff;
                  border: none;
                  border-radius: 12px;
                  padding: 2px 8px;
                  font-size: 12px;
                  line-height: 1.4;
                  cursor: pointer;
                  opacity: 0;
                  transition: opacity 0.15s ease, transform 0.15s ease;
                }
                
                &:hover .recall-btn {
                  opacity: 1;
                }
                
                .recall-btn:hover {
                  transform: translateY(-1px);
                }
                
                .message-failed-mark {
                  flex-shrink: 0;
                  display: flex;
                  align-items: center;
                  margin-right: 4px;
                  
                  .failed-icon {
                    animation: pulse-border 2s infinite;
                  }
                }
                
                .message-avatar {
                  flex-shrink: 0;
                }
                
                .message-content {
                  flex: 1;
                  
                  .text-content {
                    line-height: 1.5;
                    word-wrap: break-word;
                  }
                  
                  .recalled-content {
                    line-height: 1.5;
                    word-wrap: break-word;
                    color: #999;
                    font-style: italic;
                    opacity: 0.7;
                  }
                  
                  .image-content {
                    display: flex;
                    flex-direction: column;
                    gap: 8px;
                    
                    .message-image {
                      width: 120px;
                      height: 120px;
                      border-radius: 12px;
                      cursor: pointer;
                      transition: transform 0.2s;
                      
                      &:hover {
                        transform: scale(1.05);
                      }
                    }
                    
                    .image-caption {
                      font-size: 13px;
                      color: inherit;
                      line-height: 1.5;
                      max-width: 300px;
                      word-wrap: break-word;
                    }
                    
                    .image-error {
                      width: 120px;
                      height: 120px;
                      display: flex;
                      flex-direction: column;
                      align-items: center;
                      justify-content: center;
                      background: #f3f4f6;
                      border-radius: 12px;
                      color: #9ca3af;
                      
                      .el-icon {
                        font-size: 32px;
                        margin-bottom: 8px;
                      }
                      
                      span {
                        font-size: 12px;
                      }
                    }
                  }
                  
                  .audio-content {
                    .audio-with-text {
                      display: flex;
                      flex-direction: column;
                      gap: 8px;
                      
                      .message-audio {
                        width: 250px;
                        max-width: 100%;
                        height: 40px;
                        border-radius: 20px;
                        outline: none;
                        
                        &::-webkit-media-controls-panel {
                          background: white;
                          border-radius: 20px;
                        }
                      }
                      
                      .audio-text {
                        margin-top: 4px;
                        padding: 8px 12px;
                        background: rgba(255, 255, 255, 0.9);
                        border-radius: 8px;
                        color: #1e293b;
                        line-height: 1.5;
                        word-break: break-word;
                        white-space: pre-wrap;
                      }
                    }
                    
                    .message-audio {
                      width: 250px;
                      max-width: 100%;
                      height: 40px;
                      border-radius: 20px;
                      outline: none;
                      
                      &::-webkit-media-controls-panel {
                        background: white;
                        border-radius: 20px;
                      }
                    }
                  }
                  
                  .emoji-content {
                    font-size: 24px;
                    line-height: 1.2;
                  }
                }
                
                
                
        .message-meta {
                  display: flex;
                  align-items: center;
                  justify-content: space-between;
                  margin-top: 8px;
                  font-size: 11px;
                  
                  .message-datetime {
                    opacity: 1;
                   
                    color: #1e293b;
                  }
                  
                  .message-time {
                    opacity: 0.7;
                  }
                  
          .message-status {
                    margin-left: 8px;
                    
                    .el-icon {
                      font-size: 10px;
                    }

            .failed-icon {
              color: #ef4444;
              font-size: 18px;
              animation: pulse 1s infinite;
            }

            @keyframes pulse {
              0%, 100% {
                opacity: 1;
              }
              50% {
                opacity: 0.5;
              }
            }
                  }
                }
              }
            }
          }
        }
        
        .message-limit-banner {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 12px 24px;
          background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
          color: #d46b08;
          font-size: 13px;
          font-weight: 500;
          border-top: 1px solid #ffeaa7;
          
          .el-icon {
            font-size: 16px;
          }
        }
        
        .message-unlimit-banner {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 12px 24px;
          background: linear-gradient(135deg, #d4edda 0%, #c3e6cb 100%);
          color: #155724;
          font-size: 13px;
          font-weight: 500;
          border-top: 1px solid #c3e6cb;
          
          .el-icon {
            font-size: 16px;
            color: #28a745;
          }
        }
        
        .input-area {
          background: transparent;
          border-top: none;
          padding: 16px 24px;
          position: relative;
          flex: 0 0 auto; /* 关键：固定输入区域高度，不被消息内容挤压 */
          
          .input-toolbar {
            display: flex;
            gap: 8px;
            margin-bottom: 12px;
            
            .tool-btn {
              background: rgba(255, 255, 255, 0.9);
              border: 2px solid rgba(16, 185, 129, 0.2);
              color: #10b981;
              backdrop-filter: blur(5px);
              font-size: 18px;
              width: 32px;
              height: 32px;
              
              &:hover {
                background: rgba(16, 185, 129, 0.1);
                border-color: rgba(16, 185, 129, 0.4);
                transform: translateY(-1px);
              }
              
              &.el-button--primary {
                background: linear-gradient(135deg, #10b981 0%, #059669 100%);
                border-color: #10b981;
              }
              
              &.emoji-btn {
                font-size: 20px;
                line-height: 1;
                padding: 0;
                display: flex;
                align-items: center;
                justify-content: center;
              }

              &.voice-send-active {
                background: linear-gradient(135deg, #10b981 0%, #059669 100%);
                border-color: #10b981;
                color: white;
              }
            }
          }

          
          .image-preview {
            margin-bottom: 12px;
            
            .preview-wrapper {
              position: relative;
              display: inline-block;
              border-radius: 8px;
              border: 2px solid rgba(16, 185, 129, 0.3);
              padding: 4px;
              background: white;
              
              .preview-image {
                border-radius: 8px;
                display: block;
                
                .image-error {
                  width: 80px;
                  height: 80px;
                  display: flex;
                  flex-direction: column;
                  align-items: center;
                  justify-content: center;
                  background: #f3f4f6;
                  border-radius: 8px;
                  color: #9ca3af;
                  
                  .el-icon {
                    font-size: 24px;
                    margin-bottom: 4px;
                  }
                  
                  span {
                    font-size: 10px;
                  }
                }
              }
              
              .remove-preview-btn {
                position: absolute;
                top: 4px;
                right: 4px;
                width: 28px;
                height: 28px;
                background: #ef4444;
                border: none;
                color: white;
                font-size: 16px;
                box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
                z-index: 10;
                
                &:hover {
                  background: #dc2626;
                  transform: scale(1.05);
                  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
                }
              }
            }
          }
          
          .input-container {
            display: flex;
            align-items: center;
            gap: 12px;
            
            .input-wrapper {
              display: flex;
              align-items: center;
              gap: 12px;
              background-color: #f7fafc;
              border-radius: 9999px;
              padding: 8px 16px;
              transition: background-color 0.3s ease;
              flex: 1;
              
              .message-input {
                flex: 1;
                border: none;
                background: transparent;
                
                :deep(.el-textarea__inner) {
                  border: none;
                  background: transparent;
                  box-shadow: none;
                  padding: 0;
                  resize: none;
                }
              }
              
              .voice-btn {
                background: none;
                border: none;
                cursor: pointer;
                font-size: 18px;
                color: #718096;
                transition: color 0.3s ease;
                padding: 4px;
                display: flex;
                align-items: center;
                justify-content: center;
                
                &:hover:not(:disabled) {
                  color: #38b2ac;
                }
                
                &:disabled {
                  cursor: not-allowed;
                  opacity: 0.5;
                }
                
                &.recording {
                  background-color: #ff4444;
                  color: white;
                  border-radius: 50%;
                  animation: pulse-red 1.5s ease-in-out infinite;
                }
                
                .el-icon {
                  font-size: 18px;
                }
              }

            }
            
            @keyframes pulse-red {
              0%, 100% {
                opacity: 1;
                transform: scale(1);
              }
              50% {
                opacity: 0.7;
                transform: scale(1.1);
              }
            }
            
            .send-btn {
              background-color: #38b2ac;
              color: #fff;
              border: none;
              border-radius: 9999px;
              padding: 10px 24px;
              font-size: 15px;
              font-weight: 500;
              cursor: pointer;
              transition: background-color 0.3s ease, box-shadow 0.3s ease, transform 0.3s ease;
              display: flex;
              align-items: center;
              justify-content: center;
              gap: 8px;
              flex-shrink: 0;
              
              &:hover:not(:disabled) {
                background-color: #2c7a7b;
                transform: translateY(-2px);
                box-shadow: 0 4px 12px rgba(56, 178, 172, 0.2);
              }
              
              &:disabled {
                background-color: #e2e8f0;
                color: #a0aec0;
                cursor: not-allowed;
                transform: none;
                box-shadow: none;
              }
            }
          }
          
          .recording-indicator {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 12px 16px;
            background: linear-gradient(135deg, rgba(255, 68, 68, 0.1) 0%, rgba(255, 100, 100, 0.05) 100%);
            border-radius: 8px;
            margin-bottom: 12px;
            border: 1px solid rgba(255, 68, 68, 0.2);
            animation: slideIn 0.3s ease;
            
            .recording-animation {
              width: 20px;
              height: 20px;
              display: flex;
              align-items: center;
              justify-content: center;
            }
            
            .recording-dot {
              width: 12px;
              height: 12px;
              background-color: #ff4444;
              border-radius: 50%;
              animation: pulse 1.5s ease-in-out infinite;
            }
            
            @keyframes pulse {
              0% {
                box-shadow: 0 0 0 0 rgba(255, 68, 68, 0.7);
              }
              70% {
                box-shadow: 0 0 0 10px rgba(255, 68, 68, 0);
              }
              100% {
                box-shadow: 0 0 0 0 rgba(255, 68, 68, 0);
              }
            }
            
            .recording-text {
              font-size: 14px;
              color: #ff4444;
              font-weight: 600;
            }
            
            .cancel-recording-btn {
              margin-left: auto;
              color: #666;
              font-weight: 500;
              
              &:hover {
                color: #ff4444;
              }
            }
          }
          
          @keyframes slideIn {
            from {
              opacity: 0;
              transform: translateY(-10px);
            }
            to {
              opacity: 1;
              transform: translateY(0);
            }
          }
          
          .input-container-old {
            display: flex;
            gap: 12px;
            align-items: flex-end;
            
            .message-input {
              flex: 1;
              
              :deep(.el-textarea__inner) {
                border-radius: 20px;
                border: 2px solid #e9ecef;
                background: #f8f9fa;
                padding: 12px 16px;
                font-size: 14px;
                line-height: 1.5;
                resize: none;
                
                &:hover {
                  border-color: #a8e6cf;
                }
                
                &:focus {
                  border-color: #a8e6cf;
                  background: white;
                  box-shadow: 0 0 0 3px rgba(168, 230, 207, 0.1);
                }
              }
            }
            
            .send-button {
              border-radius: 20px;
              padding: 12px 20px;
              background: linear-gradient(135deg, #a8e6cf 0%, #7fcdcd 100%);
              border: none;
              font-weight: 500;
              
              &:hover:not(:disabled) {
                transform: translateY(-2px);
                box-shadow: 0 8px 25px rgba(168, 230, 207, 0.4);
              }
              
              &:disabled {
                background: #bdc3c7;
                color: #7f8c8d;
                transform: none;
                box-shadow: none;
              }
            }
          }
        }
      }
    }
  }
}

// 表情选择器从右侧弹出动画
.slide-left-enter-active,
.slide-left-leave-active {
  transition: all 0.3s ease;
}

.slide-left-enter-from {
  transform: translateX(100%);
  opacity: 0;
}

.slide-left-enter-to {
  transform: translateX(0);
  opacity: 1;
}

.slide-left-leave-from {
  transform: translateX(0);
  opacity: 1;
}

.slide-left-leave-to {
  transform: translateX(100%);
  opacity: 0;
}

.emoji-picker-drawer {
  position: absolute;
  right: 0;
  bottom: 60px;
  width: 360px;
  height: 380px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
  backdrop-filter: blur(10px);
  border-radius: 1rem;
  border: 2px solid rgba(16, 185, 129, 0.2);
  box-shadow: 0 4px 16px rgba(0,0,0,0.15);
  display: flex;
  flex-direction: column;
  z-index: 100;
  overflow: hidden;
  
  .emoji-picker-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px 16px;
    background: rgba(16, 185, 129, 0.1);
    border-bottom: 2px solid rgba(16, 185, 129, 0.2);
    flex-shrink: 0;
    
    span {
      font-size: 14px;
      font-weight: 600;
      color: #1e293b;
    }
    
    .close-emoji-btn {
      color: #64748b;
      font-size: 16px;
      padding: 4px;
      
      &:hover {
        color: #10b981;
      }
    }
  }
  
  .emoji-picker-content {
    flex: 1;
    overflow: hidden;
    display: flex;
    
    :deep(.emoji-picker-container) {
      height: 100%;
      width: 100%;
      background: transparent;
      border: none;
      box-shadow: none;
      display: flex;
      flex-direction: column;
    }
    
    :deep(.emoji-tabs) {
      flex-shrink: 0;
    }
    
    :deep(.emoji-grid) {
      flex: 1;
      overflow-y: auto;
    }
  }
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

// 响应式设计
@media (max-width: 1200px) {
  .message-center {
    margin: 0;
  }
  
  .left-sidebar {
    width: 240px;
  }
  
  .main-content .content-area .message-list {
    width: 280px;
  }
}

/* 响应式设计 - 移动端（768px以下） */
@media (max-width: 768px) {
  .message-center {
    flex-direction: column;
    height: calc(100vh - 80px);
    margin: 0;
    border-radius: 0;
    padding: 0;
    background-attachment: scroll;
  }
  
  .left-sidebar {
    width: 100%;
    height: auto;
    flex-direction: row;
    overflow-x: auto;
    padding: 0.75rem 1rem;
    border-bottom: 1px solid rgba(0, 0, 0, 0.1);
    flex-shrink: 0;
    -webkit-overflow-scrolling: touch;
    
    .sidebar-header {
      display: none;
    }
    
    .sidebar-menu {
      display: flex;
      padding: 0;
      gap: 0.5rem;
      width: 100%;
      
      .menu-item {
        white-space: nowrap;
        flex-shrink: 0;
        padding: 0.625rem 1rem;
        font-size: 0.8125rem;
        min-width: 90px;
        text-align: center;
        border-radius: 0.5rem;
      }
      
      .menu-content {
        flex-direction: column;
        gap: 0.25rem;
        align-items: center;
      }
      
      .menu-dot {
        display: none;
      }

      .unread-badge {
        font-size: 0.7rem;
        padding: 0.125rem 0.375rem;
        min-width: 18px;
        height: 18px;
      }
    }
  }
  
  .main-content {
    flex: 1;
    min-height: 0;
    overflow: hidden;
  }
  
  .main-content .content-area {
    flex-direction: column;
    height: 100%;
    
    .message-list {
      width: 100%;
      height: 220px;
      min-height: 220px;
      max-height: 220px;
      border-right: none;
      border-bottom: 1px solid #e5e7eb;
      flex-shrink: 0;
      overflow-y: auto;
    }
    
    .chat-container {
      flex: 1;
      min-height: 0;
      display: flex;
      flex-direction: column;
    }
  }
  
  .list-header {
    padding: 0.75rem 1rem;
    flex-wrap: wrap;
    gap: 0.5rem;
    border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  }
  
  .list-header h4 {
    font-size: 0.9375rem;
    width: 100%;
    margin: 0;
  }
  
  .list-actions {
    width: 100%;
    display: flex;
    gap: 0.5rem;
  }
  
  .list-actions .el-button {
    flex: 1;
    font-size: 0.75rem;
    padding: 0.5rem 0.75rem;
    border-radius: 0.5rem;
  }
  
  .threads-list,
  .notification-list {
    padding: 0.5rem;
    overflow-y: auto;
    max-height: calc(220px - 60px);
  }

  .notification-card {
    padding: 0.75rem;
    margin-bottom: 0.5rem;
    border-radius: 0.5rem;
    gap: 0.75rem;
  }
  
  .notification-card .avatar {
    width: 36px;
    height: 36px;
    flex-shrink: 0;
  }
  
  .content-wrapper {
    flex: 1;
    min-width: 0;
  }

  .notification-content {
    font-size: 0.8125rem;
    line-height: 1.4;
    margin-bottom: 0.25rem;
  }

  .nickname {
    font-size: 0.8125rem;
    font-weight: 600;
  }
  
  .notification-time {
    font-size: 0.7rem;
    color: #9ca3af;
  }

  .unread-dot {
    width: 8px;
    height: 8px;
    flex-shrink: 0;
  }
  
  .thread-item {
    padding: 0.75rem;
    margin-bottom: 0.5rem;
    border-radius: 0.5rem;
    gap: 0.75rem;
  }
  
  .thread-avatar {
    width: 40px;
    height: 40px;
    flex-shrink: 0;
  }
  
  .thread-info {
    min-width: 0;
    flex: 1;
  }
  
  .thread-name {
    font-size: 0.875rem;
    margin-bottom: 0.25rem;
  }
  
  .thread-preview {
    font-size: 0.75rem;
    line-height: 1.3;
    margin-bottom: 0.25rem;
  }
  
  .thread-time {
    font-size: 0.7rem;
  }

  .empty-state {
    padding: 2rem 1rem;
    text-align: center;
  }

  .empty-state .el-icon {
    font-size: 2rem;
    margin-bottom: 0.75rem;
  }

  .empty-state p {
    font-size: 0.875rem;
    color: #9ca3af;
  }

  .loading-state {
    padding: 2rem 1rem;
    text-align: center;
    gap: 0.75rem;
  }

  .loading-icon {
    font-size: 1.5rem;
  }

  .loading-state span {
    font-size: 0.875rem;
  }
  
  .chat-header {
    padding: 0.75rem 1rem;
    border-bottom: 1px solid rgba(0, 0, 0, 0.05);
    flex-shrink: 0;
  }
  
  .chat-header .user-info {
    gap: 0.625rem;
  }
  
  .chat-header .avatar {
    width: 36px;
    height: 36px;
    flex-shrink: 0;
  }
  
  .chat-header .user-name {
    font-size: 0.9375rem;
  }

  .chat-header .user-status {
    font-size: 0.7rem;
  }
  
  .chat-messages {
    padding: 0.75rem;
    flex: 1;
    overflow-y: auto;
    min-height: 0;
  }
  
  .message-item {
    margin-bottom: 0.75rem;
    gap: 0.625rem;
  }
  
  .message-avatar {
    width: 32px;
    height: 32px;
    flex-shrink: 0;
  }
  
  .message-bubble {
    padding: 0.625rem 0.875rem;
    font-size: 0.875rem;
    max-width: 85%;
    line-height: 1.4;
    border-radius: 0.75rem;
  }
  
  .message-time {
    font-size: 0.7rem;
    margin-top: 0.25rem;
  }
  
  .chat-input-area {
    padding: 0.75rem;
    border-top: 1px solid rgba(0, 0, 0, 0.05);
    flex-shrink: 0;
  }
  
  .input-tools {
    gap: 0.5rem;
    margin-bottom: 0.5rem;
    flex-wrap: wrap;
  }
  
  .input-tool-btn {
    width: 32px;
    height: 32px;
    font-size: 0.875rem;
    border-radius: 0.5rem;
  }
  
  .message-input {
    min-height: 40px;
    font-size: 0.875rem;
    padding: 0.625rem 0.75rem;
    border-radius: 0.5rem;
    line-height: 1.4;
  }
  
  .send-btn {
    width: 40px;
    height: 40px;
    font-size: 1rem;
    border-radius: 0.5rem;
  }

  .settings-content {
    padding: 1rem 0.75rem;
  }

  .settings-section {
    margin-bottom: 1.25rem;
  }

  .settings-section h3 {
    font-size: 0.9375rem;
    margin-bottom: 0.75rem;
  }

  .settings-item {
    padding: 0.75rem;
    margin-bottom: 0.5rem;
    border-radius: 0.5rem;
  }

  .settings-item-label {
    font-size: 0.875rem;
    margin-bottom: 0.5rem;
  }

  .settings-item-desc {
    font-size: 0.75rem;
    margin-bottom: 0.5rem;
  }
}

/* 响应式设计 - 小屏移动端（480px以下） */
@media (max-width: 480px) {
  .message-center {
    height: calc(100vh - 60px);
  }

  .left-sidebar {
    padding: 0.625rem 0.75rem;
  }
  
  .left-sidebar .sidebar-menu {
    gap: 0.4rem;
  }
  
  .left-sidebar .sidebar-menu .menu-item {
    padding: 0.5rem 0.75rem;
    font-size: 0.75rem;
    min-width: 70px;
    border-radius: 0.4rem;
  }

  .left-sidebar .sidebar-menu .unread-badge {
    font-size: 0.65rem;
    padding: 0.1rem 0.3rem;
    min-width: 16px;
    height: 16px;
  }
  
  .main-content .content-area .message-list {
    height: 180px;
    min-height: 180px;
    max-height: 180px;
  }
  
  .list-header {
    padding: 0.625rem 0.75rem;
    gap: 0.4rem;
  }
  
  .list-header h4 {
    font-size: 0.875rem;
  }
  
  .list-actions .el-button {
    font-size: 0.7rem;
    padding: 0.4rem 0.625rem;
    border-radius: 0.4rem;
  }
  
  .threads-list,
  .notification-list {
    padding: 0.4rem;
    max-height: calc(180px - 50px);
  }

  .notification-card {
    padding: 0.625rem;
    margin-bottom: 0.4rem;
    border-radius: 0.4rem;
    gap: 0.625rem;
  }
  
  .notification-card .avatar {
    width: 32px;
    height: 32px;
  }
  
  .notification-content {
    font-size: 0.75rem;
    line-height: 1.3;
  }

  .nickname {
    font-size: 0.75rem;
  }
  
  .notification-time {
    font-size: 0.65rem;
  }

  .unread-dot {
    width: 6px;
    height: 6px;
  }
  
  .thread-item {
    padding: 0.625rem;
    margin-bottom: 0.4rem;
    border-radius: 0.4rem;
    gap: 0.625rem;
  }
  
  .thread-avatar {
    width: 36px;
    height: 36px;
  }
  
  .thread-name {
    font-size: 0.8125rem;
    margin-bottom: 0.2rem;
  }
  
  .thread-preview {
    font-size: 0.7rem;
    line-height: 1.2;
    margin-bottom: 0.2rem;
  }
  
  .thread-time {
    font-size: 0.65rem;
  }

  .empty-state {
    padding: 1.5rem 0.75rem;
  }

  .empty-state .el-icon {
    font-size: 1.75rem;
    margin-bottom: 0.625rem;
  }

  .empty-state p {
    font-size: 0.8125rem;
  }

  .loading-state {
    padding: 1.5rem 0.75rem;
    gap: 0.625rem;
  }

  .loading-icon {
    font-size: 1.25rem;
  }

  .loading-state span {
    font-size: 0.8125rem;
  }
  
  .chat-header {
    padding: 0.625rem 0.75rem;
  }
  
  .chat-header .avatar {
    width: 32px;
    height: 32px;
  }
  
  .chat-header .user-name {
    font-size: 0.875rem;
  }

  .chat-header .user-status {
    font-size: 0.65rem;
  }
  
  .chat-messages {
    padding: 0.625rem;
  }
  
  .message-item {
    margin-bottom: 0.625rem;
    gap: 0.5rem;
  }
  
  .message-avatar {
    width: 28px;
    height: 28px;
  }
  
  .message-bubble {
    padding: 0.5rem 0.75rem;
    font-size: 0.8125rem;
    max-width: 90%;
    line-height: 1.3;
    border-radius: 0.625rem;
  }
  
  .message-time {
    font-size: 0.65rem;
    margin-top: 0.2rem;
  }
  
  .chat-input-area {
    padding: 0.625rem;
  }
  
  .input-tools {
    gap: 0.4rem;
    margin-bottom: 0.4rem;
  }
  
  .input-tool-btn {
    width: 28px;
    height: 28px;
    font-size: 0.8125rem;
    border-radius: 0.4rem;
  }
  
  .message-input {
    min-height: 36px;
    font-size: 0.8125rem;
    padding: 0.5rem 0.625rem;
    border-radius: 0.4rem;
    line-height: 1.3;
  }
  
  .send-btn {
    width: 36px;
    height: 36px;
    font-size: 0.875rem;
    border-radius: 0.4rem;
  }

  .settings-content {
    padding: 0.875rem 0.625rem;
  }

  .settings-section {
    margin-bottom: 1rem;
  }

  .settings-section h3 {
    font-size: 0.875rem;
    margin-bottom: 0.625rem;
  }

  .settings-item {
    padding: 0.625rem;
    margin-bottom: 0.4rem;
    border-radius: 0.4rem;
  }

  .settings-item-label {
    font-size: 0.8125rem;
    margin-bottom: 0.4rem;
  }

  .settings-item-desc {
    font-size: 0.7rem;
    margin-bottom: 0.4rem;
  }
}

// 滚动条样式
.threads-list::-webkit-scrollbar,
.notification-list::-webkit-scrollbar,
.messages-container::-webkit-scrollbar {
  width: 6px;
}

.threads-list::-webkit-scrollbar-track,
.notification-list::-webkit-scrollbar-track,
.messages-container::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.1);
  border-radius: 3px;
}

.threads-list::-webkit-scrollbar-thumb,
.notification-list::-webkit-scrollbar-thumb,
.messages-container::-webkit-scrollbar-thumb {
  background: rgba(168, 230, 207, 0.3);
  border-radius: 3px;
  
  &:hover {
    background: rgba(168, 230, 207, 0.5);
  }
}

// 右键菜单样式
.thread-context-menu {
  position: fixed;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  padding: 4px 0;
  min-width: 180px;
  z-index: 9999;
  
  .context-menu-item {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 10px 16px;
    cursor: pointer;
    font-size: 14px;
    color: #333;
    transition: background-color 0.2s ease;
    
    &:hover {
      background-color: #f5f5f5;
      color: #ef4444;
    }
    
    .el-icon {
      font-size: 16px;
    }
  }
}

.context-menu {
  position: fixed;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  z-index: 10000;
  min-width: 100px;
  padding: 4px 0;
  
  .context-menu-item {
    padding: 8px 16px;
    cursor: pointer;
    font-size: 14px;
    color: #333;
    
    &:hover {
      background: #f0f0f0;
    }
  }
}

.voice-send-drawer {
  position: absolute;
  right: 0;
  bottom: 60px;
  width: 280px;
  max-height: 280px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(240, 253, 244, 0.95) 100%);
  backdrop-filter: blur(10px);
  border-radius: 1rem;
  border: 2px solid rgba(16, 185, 129, 0.2);
  box-shadow: 0 4px 16px rgba(0,0,0,0.15);
  display: flex;
  flex-direction: column;
  z-index: 100;
  overflow: hidden;
  
  .voice-send-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 14px;
    background: rgba(16, 185, 129, 0.1);
    border-bottom: 2px solid rgba(16, 185, 129, 0.2);
    flex-shrink: 0;
    
    span {
      font-size: 13px;
      font-weight: 600;
      color: #1e293b;
    }
    
    .close-voice-btn {
      color: #64748b;
      font-size: 16px;
      padding: 4px;
      
      &:hover {
        color: #10b981;
      }
    }
  }
  
  .voice-send-content {
    flex: 1;
    overflow-y: auto;
    padding: 12px;
    display: flex;
    flex-direction: column;
    gap: 12px;
    
    .voice-preview {
      flex: 1;
      min-height: 0;
      
      .audio-preview {
        padding: 8px 10px;
        background: #f7fafc;
        border-radius: 6px;
        margin-bottom: 8px;
        
        .audio-info {
          display: flex;
          align-items: center;
          gap: 8px;
          margin-bottom: 8px;
          
          .el-icon {
            font-size: 18px;
            color: #10b981;
          }
          
          span {
            color: #64748b;
            font-size: 13px;
          }
        }
        
        .preview-audio {
          width: 100%;
          height: 36px;
          border-radius: 18px;
          outline: none;
          
          &::-webkit-media-controls-panel {
            background: white;
            border-radius: 18px;
          }
        }
      }
      
      .text-preview {
        padding: 8px 10px;
        background: #f7fafc;
        border-radius: 6px;
        max-height: 100px;
        overflow-y: auto;
        
        .text-label {
          margin: 0 0 6px 0;
          color: #64748b;
          font-size: 12px;
          font-weight: 500;
        }
        
        .text-content {
          margin: 0;
          color: #1e293b;
          font-size: 13px;
          line-height: 1.5;
          white-space: pre-wrap;
          word-break: break-word;
        }
      }
      
      .empty-preview {
        padding: 8px;
        text-align: center;
        color: #94a3b8;
        font-size: 12px;
      }
    }
    
    .send-options {
      display: flex;
      gap: 8px;
      flex-shrink: 0;
      
      .voice-send-btn {
        background-color: #38b2ac;
        color: #fff;
        border: none;
        border-radius: 20px;
        padding: 8px 16px;
        font-size: 13px;
        font-weight: 500;
        cursor: pointer;
        transition: all 0.3s ease;
        flex: 1;
        white-space: nowrap;
        
        &:hover:not(:disabled) {
          background-color: #2c7a7b;
          transform: translateY(-2px);
          box-shadow: 0 4px 12px rgba(56, 178, 172, 0.3);
        }
        
        &.success {
          background-color: #10b981;
          
          &:hover:not(:disabled) {
            background-color: #059669;
          }
        }
        
        &:disabled {
          background-color: #e2e8f0;
          color: #a0aec0;
          cursor: not-allowed;
          transform: none;
          box-shadow: none;
        }
      }
    }
  }
}


.preview-audio {
  width: 100%;
  height: 36px;
  margin-top: 8px;
  border-radius: 18px;
  outline: none;
}

/* 评论预览样式 */
.comment-preview {
  display: block;
  margin-top: 8px;
  padding: 8px 12px;
  background: #f5f5f5;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  
  &:hover {
    background: #e8e8e8;
  }
  
  .comment-text {
    color: #333;
    font-size: 14px;
    line-height: 1.5;
    display: block;
  }
  
  .comment-more {
    color: #10b981;
    font-size: 12px;
    margin-top: 4px;
    display: block;
    font-weight: 500;
  }
}
</style>