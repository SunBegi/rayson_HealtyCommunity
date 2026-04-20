<template>
  <div class="health-chat-container" :class="{'dark-mode': isDarkMode}" >

    <!-- 聊天内容区域 -->
    <div class="chat-content">
      <!-- 左侧边栏（热门问题+历史对话） -->
      <div class="sidebar">
        <!-- 统一板块容器：热门问题 + 历史对话 -->
        <div class="sidebar-unified-section">
          <!-- 热门问题 -->
          <div class="sidebar-section">
            <h3 class="section-title">热门健康问题</h3>
            <div class="hot-questions">
              <div
                  v-for="(question, index) in displayedHotQuestions"
                  :key="index"
                  class="hot-question-item"
                  :class="{ 'top-1': index === 0, 'top-2': index === 1, 'top-3': index === 2 }"
                  @click="fillQuestion(question)"
              >
                <i class="fa fa-fire"></i>
                <span>{{ question }}</span>
                <!-- 仅前3个问题显示TOP标识 -->
                <div v-if="index < 3" class="top-badge-container">
                  <span v-if="index === 0" class="top-badge top-1-badge">
                    <img src="@/assets/hot.png" alt="TOP1" class="top-icon" />TOP1
                  </span>
                  <span v-else-if="index === 1" class="top-badge top-2-badge">TOP2</span>
                  <span v-else-if="index === 2" class="top-badge top-3-badge">TOP3</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 历史对话（未登录用户也显示，但提示登录） -->
          <div class="sidebar-section history-conversation">
            <h3 class="section-title">历史对话</h3>
            <div class="conversation-list" ref="historyContainerRef">
              <div v-if="!isLoggedIn" class="empty-history">
                <span>请先登录</span>
              </div>
              <div v-else-if="historySessions.length === 0" class="empty-history">
                <span>暂无历史记录</span>
              </div>
              <div
                  v-else
                  v-for="(session, index) in historySessions"
                  :key="session.sessionId || index"
                  class="conversation-item"
                  :class="{ 'active': selectedSessionId === session.sessionId }"
                  @click="loadSession(session.sessionId)"
              >
                <span class="msg-preview">{{ formatSessionTitle(session) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧聊天窗口 -->
      <div class="chat-main">
        <!-- 消息列表 -->
        <div class="chat-messages" ref="messagesContainerRef">
          <!-- PC 端欢迎提示（仅桌面显示，移动端隐藏） -->
          <div class="welcome-message" v-if="messages.length === 0">
            <div class="message-content">
              <div class="message-bubble">
                <p class="intro-title">欢迎使用健康小精灵</p>
                <p class="intro-text">
                  我是基于阿里云千问 plus 模型的健康小助手，可以为你提供专业的健康咨询和个性化的膳食规划。
                </p>
                <p class="intro-text">
                  我可以：
                </p>
                <ul class="feature-list">
                  <li class="feature-item">根据你的身体状况提供健康建议</li>
                  <li class="feature-item">为你制定科学的膳食计划</li>
                  <li class="feature-item">推荐合适的运动方案</li>
                  <li class="feature-item">解答你关于健康、饮食和运动的各种问题</li>
                </ul>
              </div>
            </div>
          </div>
          <!-- 聊天消息 -->
          <div
              v-for="(msg, idx) in messages"
              :key="idx"
              :class="['message-item', { user: msg.isUser, ai: !msg.isUser }]"
          >
            <div class="avatar" v-if="msg.isUser">
              <img :src="userInfo?.avatar ? getFileUrl(userInfo.avatar) : '/logo.png'" alt="用户头像" />
            </div>
            <div class="avatar" v-else>
              <img
                  :src="getAiAvatar(msg.isLoading, msg.isError)"
                  alt="健康小精灵"
                  width="50"
                  height="50"
              />
            </div>
            <div class="message-content">
              <div class="message-bubble" :class="{'loading': msg.isLoading, 'error': msg.isError}">
                <div class="typing-indicator" v-if="msg.isLoading">
                  <span></span>
                  <span></span>
                  <span></span>
                </div>
                <div class="error-message" v-else-if="msg.isError">
                  <i class="fa fa-exclamation-circle"></i>
                  <span>   {{ msg.content && msg.content.includes('exhausted')
                      ? '系统额度已用尽，请稍后再试或联系管理员'
                      : (msg.content || '抱歉，出现了一些问题') }}</span>
                </div>
                <template v-else-if="msg.type === 'mode-guide' && msg.guideMode === 'image'">
                  <p class="intro-title">图像生成（健康小精灵）</p>
                  <p class="intro-text">
                    现在是<strong>图像生成模式</strong>：你发送一句“健康相关”的描述，我会生成示意图/信息图。你也可以直接发送下面任意提示词（点击即可填充）。
                  </p>
                  <div class="prompt-suggestions">
                    <button
                      v-for="(p, i) in IMAGE_PROMPT_SUGGESTIONS"
                      :key="i"
                      class="prompt-chip"
                      @click="fillQuestion(p)"
                      type="button"
                    >
                      {{ p }}
                    </button>
                  </div>
                </template>
                <template v-else-if="msg.type === 'mode-guide' && msg.guideMode === 'video'">
                  <p class="intro-title">视频生成（wan2.6-i2v）</p>
                  <p class="intro-text">
                    现在是<strong>视频生成模式</strong>：请先上传首帧图片，然后输入视频画面描述即可开始生成。
                  </p>
                  <p class="intro-text" style="color: #ef4444; font-weight: 600;">
                    ⚠️ 注意：必须上传首帧图片才能生成视频！
                  </p>
                  <p class="intro-text">
                    视频规格：10秒，720P分辨率，预计生成时间约5分钟
                  </p>
                  <p class="intro-text">
                    如需指定背景音频，可以在输入框追加音频链接（可选）：
                  </p>
              
                  <div class="prompt-suggestions">
                    <button
                      v-for="(p, i) in VIDEO_PROMPT_SUGGESTIONS"
                      :key="i"
                      class="prompt-chip"
                      @click="fillQuestion(p)"
                      type="button"
                    >
                      {{ p }}
                    </button>
                  </div>
                </template>
                <template v-else-if="msg.type === 'image'">
                  <div class="image-result-header">
                    <span class="image-result-title">已生成结果图</span>
                    <span class="image-result-sub" v-if="msg.prompt">提示词：{{ msg.prompt }}</span>
                  </div>
                  <div class="generated-images" v-if="msg.images && msg.images.length">
                    <img
                      v-for="(src, i) in msg.images"
                      :key="i"
                      class="generated-img"
                      :src="src"
                      alt="generated"
                      loading="lazy"
                      @click="openImage(src)"
                    />
                  </div>
                  <div v-else class="intro-text">未获取到图片结果，请稍后重试。</div>
                </template>
                <template v-else-if="msg.type === 'video'">
                  <div class="image-result-header">
                    <span class="image-result-title">视频生成</span>
                    <span class="image-result-sub" v-if="msg.prompt">提示词：{{ msg.prompt }}</span>
                    <span class="image-result-sub" v-if="msg.taskStatus">
                      状态：{{ formatVideoStatus(msg.taskStatus) }}
                    </span>
                    <span class="image-result-sub" v-if="!msg.videoUrl && msg.taskStatus" style="margin-top: 4px; color: #666;">
                      视频规格：10秒，720P分辨率，预计生成时间约5分钟
                    </span>
                  </div>
                  <div v-if="msg.videoUrl" class="generated-video-wrap">
                    <video class="generated-video" :src="msg.videoUrl" controls preload="metadata"></video>
                    <div class="video-actions">
                      <a class="video-download" :href="msg.videoUrl" target="_blank" rel="noopener">打开/下载视频</a>
                    </div>
                  </div>
                  <div v-else class="intro-text">
                    <div class="typing-indicator" style="margin: 6px 0 10px;">
                      <span></span><span></span><span></span>
                    </div>
                    <div style="margin-bottom: 8px;">
                      <strong>视频生成中…</strong>（会自动刷新状态）
                    </div>
                    <div class="image-result-sub" style="margin-bottom: 10px; color: #666;">
                      视频规格：10秒，720P分辨率<br/>
                      预计生成时间：约5分钟
                    </div>
                    <div class="video-actions" style="justify-content: flex-start; margin-top: 10px;">
                      <button class="prompt-chip" type="button" @click="() => { msg.__polling = false; pollVideoTask(msg); }">手动刷新状态</button>
                    </div>
                    <div class="image-result-sub" v-if="String(msg.taskStatus || '').toUpperCase() === 'FAILED' && msg.taskId" style="margin-top: 10px; color: #ef4444;">
                      任务失败。如需排查可提供任务ID：{{ msg.taskId }}
                    </div>
                  </div>
                </template>
                <div v-else v-html="markedWithSanitize(msg.content)"></div>
              </div>
              <div class="message-meta">
                <span class="sender" v-if="msg.isUser">你</span>
                <span class="sender" v-else>健康小精灵</span>
                <span class="timestamp">{{ formatDate(msg.timestamp) }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 移动端：底部上拉条（点击展开热门话题面板） -->
        <button
            class="mobile-hot-bottom-trigger"
            @click="showHotQuestionsMobile = !showHotQuestionsMobile"
            type="button"
        >
          <span class="trigger-handle"></span>
          <i class="fa fa-fire"></i>
          <span>热门话题</span>
          <el-icon class="trigger-arrow" :class="{ rotated: showHotQuestionsMobile }"><ArrowUp /></el-icon>
        </button>

        <!-- 输入区域 -->
        <div class="chat-input">
          <!-- 录音状态提示 -->
          <div v-if="isRecording" class="recording-indicator">
            <div class="recording-animation">
              <div class="recording-dot"></div>
            </div>
            <span class="recording-text">正在录音中，请说话...</span>
            <el-button 
                text 
                size="small" 
                class="cancel-recording-btn" 
                @click="cancelRecording"
            >
              <el-icon><Close /></el-icon>
              取消
            </el-button>
          </div>
          
          <!-- 工具按钮栏与输入框（移动端：工具在上、输入在下） -->
          <div class="input-tools-wrapper">
            <!-- 工具行：模式切换、新建对话等（移动端独立一行） -->
            <div class="input-tools-row">
            <!-- 模式切换：文本/图像/视频 -->
            <el-tooltip content="文本对话（默认）" placement="top">
              <button
                class="tool-btn mode-btn"
                :class="{ 'active': mode === 'text' }"
                @click="setMode('text')"
                type="button"
              >
                <el-icon :size="22"><ChatLineRound /></el-icon>
              </button>
            </el-tooltip>

            <el-tooltip content="图像生成" placement="top">
              <button
                class="tool-btn mode-btn"
                :class="{ 'active': mode === 'image' }"
                @click="setMode('image')"
                type="button"
              >
                <el-icon :size="22"><Picture /></el-icon>
              </button>
            </el-tooltip>

            <el-tooltip content="视频生成（wan2.6-i2v）" placement="top">
              <button
                class="tool-btn mode-btn"
                :class="{ 'active': mode === 'video' }"
                @click="setMode('video')"
                type="button"
              >
                <el-icon :size="22"><VideoCamera /></el-icon>
              </button>
            </el-tooltip>

            <!-- 视频模式下：图片上传按钮（必选） -->
            <el-tooltip content="上传首帧图片（必选）" placement="top" v-if="mode === 'video'">
              <button
                class="tool-btn"
                type="button"
                @click="triggerVideoImageUpload"
                :title="videoUploadedImage ? '已上传图片，点击更换' : '上传首帧图片（必选）'"
              >
                <el-icon :size="22"><svg t="1766718279792" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="5740" width="200" height="200"><path d="M477.78 452.91h48v426.33h-48z" p-id="5741"></path><path d="M688.84 649.1L501.78 462.04 314.71 649.1l-33.94-33.94 221.01-221 221 221-33.94 33.94z" p-id="5742"></path><path d="M771.88 752.32h-76v-48H770c108.31 0 196.42-88.11 196.42-196.42S878.32 311.48 770 311.48a198.72 198.72 0 0 0-34.31 3l-17.43 3.07-8.08-15.74a240.11 240.11 0 0 0-441.53 33.84l-5.8 17.49-18.39-1.14c-3.71-0.21-7.18-0.32-10.59-0.32-97.21 0-176.3 79.09-176.3 176.3a175.78 175.78 0 0 0 157.7 175.34 180 180 0 0 0 18.6 1h75.88v48h-76a228.48 228.48 0 0 1-23.43-1.22 224.31 224.31 0 0 1 18.95-447.33 288.09 288.09 0 0 1 515.34-39 245.58 245.58 0 0 1 25.39-1.29 244.42 244.42 0 0 1 1.87 488.84z" p-id="5743"></path></svg></el-icon>
                <span v-if="videoUploadedImage" class="upload-indicator">✓</span>
              </button>
            </el-tooltip>
            <!-- 隐藏的文件输入框（视频模式图片上传） -->
            <input
                v-if="mode === 'video'"
                type="file"
                ref="videoImageUploadInput"
                accept="image/jpeg,image/jpg,image/png,image/bmp,image/webp"
                style="display: none"
                @change="handleVideoImageUpload"
            />

            <!-- 新建对话 -->
            <el-tooltip content="新建对话" placement="top">
              <button class="tool-btn" type="button" @click="newChat">
                <el-icon><Plus /></el-icon>
              </button>
            </el-tooltip>
            </div>

            <!-- 输入行：输入框 + 语音 + 发送 -->
            <div class="input-row">
            <div class="input-wrapper">
              <button class="emoji-btn">
                <i class="fa fa-smile-o"></i>
              </button>
              <textarea
                  v-model="inputValue"
                  :placeholder="inputPlaceholder"
                  @input="autoResizeTextarea"
                  @keydown.enter.exact.prevent="sendMessage"
                  ref="textareaRef"
              ></textarea>
              <el-tooltip content="点击开始语音输入" placement="top">
                <button 
                    class="voice-btn" 
                    :class="{ 'recording': isRecording }"
                    @click="toggleVoiceInput"
                    :disabled="mode !== 'text'"
                    :title="mode !== 'text' ? '当前模式下暂不支持语音输入' : ''"
                >
                  <i class="fa fa-microphone"></i>
                </button>
              </el-tooltip>
            </div>
            <div class="send-controls">
              <button 
                class="send-btn" 
                @click="sendMessage" 
                :disabled="isLoading || !inputValue.trim() || (mode === 'video' && !videoUploadedImage)"
                :title="mode === 'video' && !videoUploadedImage ? '请先上传首帧图片（必选）' : (mode === 'video' ? '视频规格：10秒，720P，预计5分钟生成' : '')"
              >
                <span v-if="!isLoading">{{ mode === 'text' ? '发送' : (mode === 'image' ? '生成图片' : '生成视频') }}</span>
                <span v-else><i class="fa fa-spinner fa-spin"></i> 思考中...</span>
              </button>
            </div>
            </div>
          </div>
          
          <!-- 视频模式：已上传图片预览 -->
          <div v-if="mode === 'video' && videoUploadedImage" class="video-image-preview">
            <div class="video-image-preview-item">
              <img :src="videoUploadedImagePreview" alt="已上传图片" @click="openImage(videoUploadedImagePreview)" />
              <button class="remove-image-btn" @click="removeVideoImage" title="移除图片">×</button>
<!--              <div class="image-info">
                <span class="image-name">{{ videoUploadedImageName }}</span>
                <span class="image-size">{{ videoUploadedImageSize }}</span>
              </div>-->
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>

  <!-- 移动端：热门话题底部上拉面板 -->
  <Teleport to="body">
    <Transition name="hot-sheet">
      <div
          v-if="showHotQuestionsMobile"
          class="mobile-hot-sheet-overlay"
          @click.self="showHotQuestionsMobile = false"
      >
        <div class="mobile-hot-sheet">
          <div class="sheet-handle" @click="showHotQuestionsMobile = false"></div>
          <h3 class="sheet-title">热门健康问题</h3>
          <div class="sheet-questions">
            <div
                v-for="(question, index) in displayedHotQuestions"
                :key="index"
                class="sheet-question-item"
                :class="{ 'top-1': index === 0, 'top-2': index === 1, 'top-3': index === 2 }"
                @click="fillQuestion(question); showHotQuestionsMobile = false"
            >
              <i class="fa fa-fire"></i>
              <span class="sheet-question-text">{{ question }}</span>
              <span v-if="index < 3" class="sheet-top-badge">TOP{{ index + 1 }}</span>
            </div>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>

  <!-- 图片放大预览 -->
  <Teleport to="body">
    <div v-if="imageViewerUrl" class="img-viewer-overlay" @click.self="closeImage">
      <button class="img-viewer-close" @click="closeImage" aria-label="close">×</button>
      <img class="img-viewer-img" :src="imageViewerUrl" alt="preview" />
    </div>
  </Teleport>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, computed, watch } from 'vue';
import { marked } from 'marked';
import DOMPurify from 'dompurify';
import { useUserStore } from '@/stores/userStore';
import { getHotQuestions, chatWithAI, getChatSessions, getSessionMessages } from '@/api/chat.js';
import { format } from 'date-fns';
import { ElMessage } from 'element-plus';
import axios from 'axios';
import { getApiBaseURL } from '@/utils/apiBase'
import sun from '@/assets/picture/icon/sun.png'
import moon from '@/assets/picture/icon/moon.png'
import think from '@/assets/picture/gif/思考中.gif'
import thinkSuccess from '@/assets/picture/gif/思考完成.gif'
import sleep from '@/assets/picture/gif/睡眠.gif'
import error from '@/assets/picture/gif/error.gif'
import { Picture, Close, ChatLineRound, VideoCamera, Plus, ArrowDown, ArrowUp } from "@element-plus/icons-vue";
import { getFileUrl } from '@/utils/filePath.js';

// 状态管理
const isLightOn = ref(false);
const userStore = useUserStore();
const userInfo = computed(() => userStore.userInfo);
// 检查是否已登录
const isLoggedIn = computed(() => {
  const token = sessionStorage.getItem('token');
  return !!(token && userInfo.value && userInfo.value.id);
});
const hotQuestions = ref([]);
// 移动端：热门话题默认折叠，点击触发展示
const showHotQuestionsMobile = ref(false);
// 计算属性：默认显示4个，最多显示8个
const displayedHotQuestions = computed(() => {
  const maxDisplay = 8; // 最多显示8个
  return hotQuestions.value.slice(0, maxDisplay);
});

const messages = ref([]);
const inputValue = ref('');
const isLoading = ref(false);

// 视频模式：图片上传相关
const videoImageUploadInput = ref(null);
const videoUploadedImage = ref(null); // 存储图片URL或Base64
const videoUploadedImagePreview = ref(null); // 用于预览的URL
const videoUploadedImageName = ref('');
const videoUploadedImageSize = ref('');
const isError = ref(false);
const messagesContainerRef = ref(null);
const textareaRef = ref(null);
const isDarkMode = ref(false);
const historyContainerRef = ref(null);
const isRecording = ref(false);
const recognition = ref(null);

// 模式：文本 / 图像 / 视频
const mode = ref('text'); // 'text' | 'image' | 'video'
const inputPlaceholder = computed(() => {
  if (mode.value === 'image') return '请输入图像生成提示词（健康相关），例如：生成一张“科学减脂一日三餐”信息图';
  if (mode.value === 'video') return '请输入视频画面描述（可选：追加“图片链接：...”/“音频链接：...”），例如：健康主题城市夜跑短片';
  return '请输入你的健康问题...';
});

const IMAGE_PROMPT_SUGGESTIONS = [
  '生成一张健康饮食金字塔信息图，扁平化风格，清爽配色，白底，中文标注“主食/蔬果/蛋白/乳制品/油脂”',
  '生成一张“科学减脂一日三餐”示意图，包含早餐/午餐/晚餐示例与热量区间，简洁图标，白底',
  '生成一张“高血压日常管理”信息图：低盐饮食、规律运动、作息、监测血压，简洁医疗风格',
  '生成一张“糖尿病控糖餐盘”示意图：蔬菜占一半、优质蛋白、全谷物，清晰分区，白底',
  '生成一张“久坐人群拉伸5分钟”动作海报，含3-5个动作小人示意，简洁线稿风格',
];

const VIDEO_PROMPT_SUGGESTIONS = [
  '都市健康主题短片：夜跑人群在城市桥下奔跑，霓虹灯光，电影感，高能量，细节丰富，画面角落点缀信息图元素',
  '健康饮食主题厨房短片：新鲜蔬果在案板上摆放，清爽自然光，极简风，慢镜头质感，画面叠加简洁营养标签',
  '办公室久坐健康主题短片：白领做肩颈拉伸，简洁背景，动作清晰，配合科普信息条幅点缀，干净清晰画面',
  '科学睡眠主题短片：夜晚卧室宁静氛围，柔和灯光，呼吸节奏可视化信息元素，电影感构图，舒缓节奏',
];

// 图片预览（点击放大）
const imageViewerUrl = ref('');
const openImage = (src) => {
  if (!src) return;
  imageViewerUrl.value = String(src);
};
const closeImage = () => {
  imageViewerUrl.value = '';
};
const onKeydown = (e) => {
  if (e?.key === 'Escape') closeImage();
};

let _destroyed = false;

// 统一走 /api（开发环境由Vite代理；生产环境由Nginx转发）
const apiBaseURL = getApiBaseURL(); // '/api'

const buildAuthHeaders = () => {
  const token = sessionStorage.getItem('token');
  const headers = {};
  if (token) headers['Authorization'] = `Bearer ${token}`;
  return headers;
};

const findLastModeGuideIndex = () => {
  for (let i = messages.value.length - 1; i >= 0; i--) {
    const m = messages.value[i];
    if (m && m.type === 'mode-guide') return i;
  }
  return -1;
};

const removeAllModeGuides = () => {
  if (!messages.value.length) return;
  messages.value = messages.value.filter((m) => !(m && m.type === 'mode-guide'));
};

const upsertModeGuide = (guideMode) => {
  // 保证只存在一个 guide bubble：若已存在则覆盖/更新；若不存在则追加
  const idx = findLastModeGuideIndex();
  if (idx >= 0) {
    messages.value[idx] = {
      ...messages.value[idx],
      isUser: false,
      type: 'mode-guide',
      guideMode,
      timestamp: new Date(),
    };
    // 清理其他历史残留（防止之前已经push过多个）
    for (let i = messages.value.length - 1; i >= 0; i--) {
      if (i !== idx && messages.value[i] && messages.value[i].type === 'mode-guide') {
        messages.value.splice(i, 1);
      }
    }
  } else {
    messages.value.push({
      isUser: false,
      type: 'mode-guide',
      guideMode,
      content: '',
      timestamp: new Date(),
    });
  }
};

// 会话管理
const currentSessionId = ref(null); // 当前会话ID
const currentMessageOrder = ref(0); // 当前消息在会话中的顺序
const historySessions = ref([]); // 历史会话列表（每个会话显示第一条消息）
const selectedSessionId = ref(null); // 选中的会话ID
const isLoadingHistory = ref(false);

// 生成会话ID（根据模式加前缀，区分文本/图像/视频）
const generateSessionId = (modeType = 'text') => {
  const prefix = modeType === 'image' ? 'image_' : (modeType === 'video' ? 'video_' : 'text_');
  return prefix + 'session_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9);
};

// 从 sessionId 识别模式类型
const detectModeFromSessionId = (sessionId) => {
  if (!sessionId) return 'text';
  if (sessionId.startsWith('image_')) return 'image';
  if (sessionId.startsWith('video_')) return 'video';
  return 'text';
};

// 格式化历史会话标题（加上模式标识）
const formatSessionTitle = (session) => {
  if (!session || !session.sessionId) return '新对话';
  const question = session.question || '';
  const mode = detectModeFromSessionId(session.sessionId);
  if (mode === 'image') {
    return `图像生成：${truncateText(question, 25)}`;
  } else if (mode === 'video') {
    return `视频生成：${truncateText(question, 25)}`;
  }
  return truncateText(question, 30);
};


// 安全渲染Markdown
const markedWithSanitize = (text) => {
  if (!text) {
    console.warn('markedWithSanitize: 接收到空文本');
    return '';
  }
  try {
    const html = marked(text);
    const sanitized = DOMPurify.sanitize(html, {
      allowedTags: ['h1', 'h2', 'h3', 'h4', 'h5', 'h6', 'p', 'ul', 'ol', 'li', 'strong', 'em', 'code', 'img', 'br', 'div', 'span'],
      allowedAttributes: {
        img: ['src', 'alt', 'style', 'width', 'height'],
        '*': ['class', 'style']
      }
    });
    // 添加调试日志
    if (text.length > 500) {
      console.log('Markdown渲染 - 原始文本长度:', text.length);
      console.log('Markdown渲染 - 渲染后HTML长度:', sanitized.length);
    }
    return sanitized;
  } catch (error) {
    console.error('Markdown渲染失败:', error);
    return text; // 如果渲染失败，返回原始文本
  }
};

// 获取热门问题
const fetchHotQuestions = async () => {
  try {
    const res = await getHotQuestions(8); // 获取最多8个
    console.info("热门数据：", res)
    if (res) {
      hotQuestions.value = res;
    } else {
      hotQuestions.value = [];
      console.error('热门问题数据格式错误:', res ? res.data : '未返回数据');
    }
  } catch (err) {
    hotQuestions.value = [];
    console.error('获取热门问题失败:', err);
  }
};

// 验证输入内容是否有意义
const validateInput = (text) => {
  if (!text || text.trim().length === 0) {
    return { valid: false, message: '请输入问题内容' };
  }
  
  const trimmed = text.trim();
  
  // 检查是否为纯数字
  if (/^\d+$/.test(trimmed)) {
    return { valid: false, message: '请不要输入无意义的问题，请输入具体的健康问题' };
  }
  
  // 检查是否为纯字母（单个字母或重复字母）
  if (/^[a-zA-Z]+$/.test(trimmed) && trimmed.length <= 3) {
    return { valid: false, message: '请不要输入无意义的问题，请输入具体的健康问题' };
  }
  
  // 检查是否为重复字符（如"aaa"、"111"、"测试测试"等）
  if (trimmed.length <= 3 && /^(.)\1+$/.test(trimmed)) {
    return { valid: false, message: '请不要输入无意义的问题，请输入具体的健康问题' };
  }
  
  // 检查是否为常见无意义词汇
  const meaninglessWords = ['测试', 'test', '111', 'aaa', '123', 'abc', '试试', '试一下'];
  if (meaninglessWords.includes(trimmed.toLowerCase())) {
    return { valid: false, message: '请不要输入无意义的问题，请输入具体的健康问题' };
  }
  
  // 检查长度是否过短（少于2个字符）
  if (trimmed.length < 2) {
    return { valid: false, message: '问题内容太短，请输入具体的健康问题' };
  }
  
  // 检查是否只包含标点符号或空格
  if (/^[\s\p{P}]+$/u.test(trimmed)) {
    return { valid: false, message: '请不要输入无意义的问题，请输入具体的健康问题' };
  }
  
  return { valid: true };
};

// 发送消息
const sendMessage = async () => {
  const msg = inputValue.value.trim();
  if (!msg || isLoading.value) return;

  // 验证输入内容
  const validation = validateInput(msg);
  if (!validation.valid) {
    ElMessage.warning(validation.message);
    return;
  }

  // 确保有会话ID：根据当前模式生成（如果切换模式会在 setMode 里处理）
  if (!currentSessionId.value) {
    currentSessionId.value = selectedSessionId.value || generateSessionId(mode.value);
  }
  
  // 如果当前 sessionId 的模式与当前 mode 不匹配，生成新的（防止手动改 mode 但 sessionId 还是旧的）
  const detectedMode = detectModeFromSessionId(currentSessionId.value);
  if (detectedMode !== mode.value) {
    currentSessionId.value = generateSessionId(mode.value);
    currentMessageOrder.value = 0;
    messages.value = [];
    removeAllModeGuides();
  }

  // 重置错误状态
  isError.value = false;

  // 非文本模式：一旦开始对话，就移除模式提示气泡（保持历史干净）
  if (mode.value !== 'text') {
    removeAllModeGuides();
  }

  // 添加用户消息
  messages.value.push({ isUser: true, content: msg, timestamp: new Date() });
  inputValue.value = '';
  nextTick(() => autoResizeTextarea());
  scrollToBottom();

  // 添加加载状态
  const loadingMsgIndex = messages.value.push({ isUser: false, content: '', isLoading: true, timestamp: new Date() }) - 1;
  isLoading.value = true;

  try {
    // 图像生成模式
    if (mode.value === 'image') {
      const imgs = await generateHealthImage(msg);
      messages.value.splice(loadingMsgIndex, 1);
      isLoading.value = false;

      messages.value.push({
        isUser: false,
        type: 'image',
        prompt: msg,
        images: imgs,
        timestamp: new Date()
      });

      currentMessageOrder.value++;
      scrollToBottom();
      return;
    }

    // 视频生成模式（异步任务）
    if (mode.value === 'video') {
      // 检查是否上传了图片
      if (!videoUploadedImage.value) {
        messages.value.splice(loadingMsgIndex, 1);
        isLoading.value = false;
        ElMessage.warning('请先上传首帧图片后再生成视频');
        return;
      }
      
      const { prompt, imgUrl, audioUrl } = extractVideoInput(msg);
      const taskId = await submitVideoTask(prompt, imgUrl, audioUrl);
      messages.value.splice(loadingMsgIndex, 1);
      isLoading.value = false;

      const taskMsg = {
        isUser: false,
        type: 'video',
        prompt,
        imgUrl,
        audioUrl,
        taskId,
        taskStatus: 'PENDING',
        videoUrl: '',
        sessionId: currentSessionId.value, // 保存用于轮询时更新历史
        messageOrder: currentMessageOrder.value, // 保存用于轮询时更新历史
        timestamp: new Date()
      };
      messages.value.push(taskMsg);
      scrollToBottom();

      // 异步轮询任务状态
      pollVideoTask(taskMsg);
      currentMessageOrder.value++;
      return;
    }

    // 传递sessionId和messageOrder
    const { success, data, message } = await chatWithAI(
      msg, 
      'simple',
      currentSessionId.value, 
      currentMessageOrder.value
    );
    messages.value.splice(loadingMsgIndex, 1);
    isLoading.value = false;

    if (success) {
      const aiContent = data || 'AI回复内容解析失败';
      // 添加调试日志，帮助诊断内容是否完整
      console.log('AI返回内容长度:', aiContent.length);
      if (aiContent.length > 500) {
        console.log('AI返回内容预览（前500字符）:', aiContent.substring(0, 500));
        console.log('AI返回内容预览（后200字符）:', aiContent.substring(Math.max(0, aiContent.length - 200)));
      } else {
        console.log('AI返回完整内容:', aiContent);
      }
      messages.value.push({
        isUser: false,
        content: aiContent,
        timestamp: new Date()
      });
      
      // 消息顺序递增（为下次消息准备）
      currentMessageOrder.value++;
      
      // 发送成功后刷新会话列表
      if (isLoggedIn.value) {
        await fetchChatSessions();
      }
    } else {
      handleError(message || '抱歉，未能获取到您需要的信息');
    }
  } catch (error) {
    messages.value.splice(loadingMsgIndex, 1);
    isLoading.value = false;
    const errorMessage = getFriendlyErrorMessage(error);
    handleError(errorMessage);
    console.error('AI聊天请求失败:', error);
  } finally {
    scrollToBottom();
  }
};

// 设置模式：文本/图像/视频（切换模式时创建新会话，独立对话）
const setMode = (nextMode) => {
  const m = String(nextMode || 'text');
  const newMode = (m === 'image' || m === 'video' || m === 'text') ? m : 'text';
  
  // 如果切换了模式，创建新会话（清空当前对话）
  if (mode.value !== newMode) {
    // 结束历史会话高亮
    selectedSessionId.value = null;
    // 为新模式生成独立的 sessionId
    currentSessionId.value = generateSessionId(newMode);
    currentMessageOrder.value = 0;
    // 清空聊天内容（独立对话）
    messages.value = [];
    // 切换模式时清除已上传的图片
    if (newMode !== 'video') {
      removeVideoImage();
    }
  }
  
  mode.value = newMode;

  if (mode.value === 'image') {
    upsertModeGuide('image');
    nextTick(() => scrollToBottom());
  } else if (mode.value === 'video') {
    upsertModeGuide('video');
    nextTick(() => scrollToBottom());
  } else {
    // 文本模式：移除提示气泡，避免一直占位
    removeAllModeGuides();
  }
  
  nextTick(() => {
    textareaRef.value?.focus?.();
    autoResizeTextarea();
  });
};

// 调用后端图像生成（qwen-image-plus）
const generateHealthImage = async (prompt) => {
  const payload = {
    prompt: String(prompt || '').trim(),
    // DashScope 允许尺寸：1664*928,1472*1140,1328*1328,1140*1472,928*1664
    size: '1328*1328',
    negative_prompt: '',
    watermark: false,
    prompt_extend: true,
    sessionId: currentSessionId.value,
    messageOrder: currentMessageOrder.value,
  };
  const resp = await axios.post('ai/image/generate', payload, { baseURL: apiBaseURL, headers: buildAuthHeaders() });
  if (resp?.data?.success) {
    const imgs = resp.data?.data?.images || resp.data?.data?.data?.images || [];
    if (Array.isArray(imgs)) return imgs;
    return [];
  }
  throw new Error(resp?.data?.message || '图像生成失败');
};

// 从输入中解析视频生成参数（支持 prompt/img_url/audio_url 写法）
const extractVideoInput = (rawText) => {
  const text = String(rawText || '').trim();
  let imgUrl = '';
  let audioUrl = '';

  const imgMatch = text.match(/(?:img_url|imgUrl|image_url|图片|image)\s*[:=]\s*(\S+)/i);
  if (imgMatch?.[1]) imgUrl = imgMatch[1].trim();

  const audioMatch = text.match(/(?:audio_url|audioUrl|音频|audio)\s*[:=]\s*(\S+)/i);
  if (audioMatch?.[1]) audioUrl = audioMatch[1].trim();

  // prompt 支持 prompt=xxx，否则默认就是去掉参数行后的剩余文本
  const promptMatch = text.match(/(?:^|\n)\s*prompt\s*[:=]\s*(.+)$/im);
  let prompt = (promptMatch?.[1] || '').trim();
  if (!prompt) {
    prompt = text
      .replace(/(?:img_url|imgUrl|image_url|图片|image)\s*[:=]\s*\S+/ig, '')
      .replace(/(?:audio_url|audioUrl|音频|audio)\s*[:=]\s*\S+/ig, '')
      .replace(/(?:^|\n)\s*prompt\s*[:=]\s*/ig, '')
      .trim();
  }
  return { prompt, imgUrl, audioUrl };
};

// 触发视频图片上传
const triggerVideoImageUpload = () => {
  if (videoImageUploadInput.value) {
    videoImageUploadInput.value.click();
  }
};

// 处理视频图片上传
const handleVideoImageUpload = async (event) => {
  const file = event.target.files?.[0];
  if (!file) return;

  // 验证文件类型
  const validTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/bmp', 'image/webp'];
  if (!validTypes.includes(file.type)) {
    ElMessage.error('仅支持 JPEG、JPG、PNG、BMP、WEBP 格式的图片');
    if (videoImageUploadInput.value) videoImageUploadInput.value.value = '';
    return;
  }

  // 验证文件大小（10MB）
  const maxSize = 10 * 1024 * 1024; // 10MB
  if (file.size > maxSize) {
    ElMessage.error('图片大小不能超过 10MB');
    if (videoImageUploadInput.value) videoImageUploadInput.value.value = '';
    return;
  }

  // 验证图片尺寸（360-2000像素）
  const img = new Image();
  const reader = new FileReader();
  
  reader.onload = (e) => {
    img.onload = () => {
      const width = img.width;
      const height = img.height;
      
      if (width < 360 || width > 2000 || height < 360 || height > 2000) {
        ElMessage.error('图片分辨率必须在 360x360 到 2000x2000 像素之间');
        if (videoImageUploadInput.value) videoImageUploadInput.value.value = '';
        return;
      }

      // 保存Base64编码（用于预览和提交）
      videoUploadedImage.value = e.target.result; // data:image/png;base64,...
      videoUploadedImagePreview.value = e.target.result;
      videoUploadedImageName.value = file.name;
      videoUploadedImageSize.value = (file.size / 1024).toFixed(2) + ' KB';
      
      ElMessage.success('图片上传成功');
    };
    img.onerror = () => {
      ElMessage.error('图片加载失败，请重试');
      if (videoImageUploadInput.value) videoImageUploadInput.value.value = '';
    };
    img.src = e.target.result;
  };
  
  reader.onerror = () => {
    ElMessage.error('图片读取失败，请重试');
    if (videoImageUploadInput.value) videoImageUploadInput.value.value = '';
  };
  
  reader.readAsDataURL(file);
};

// 移除视频图片
const removeVideoImage = () => {
  videoUploadedImage.value = null;
  videoUploadedImagePreview.value = null;
  videoUploadedImageName.value = '';
  videoUploadedImageSize.value = '';
  if (videoImageUploadInput.value) {
    videoImageUploadInput.value.value = '';
  }
};

// 提交视频生成任务（wan2.6-i2v，异步）
const submitVideoTask = async (prompt, imgUrl, audioUrl) => {
  // 优先使用上传的图片，如果没有则使用解析的imgUrl
  const finalImgUrl = videoUploadedImage.value || (imgUrl ? String(imgUrl).trim() : '');
  
  const payload = {
    prompt: String(prompt || '').trim(),
    img_url: finalImgUrl,
    audio_url: audioUrl ? String(audioUrl).trim() : '',
    resolution: '720P',
    prompt_extend: true,
    duration: 10,
    audio: true,
    shot_type: 'multi',
    sessionId: currentSessionId.value,
    messageOrder: currentMessageOrder.value,
  };
  const resp = await axios.post('ai/video/generate', payload, { baseURL: apiBaseURL, headers: buildAuthHeaders() });
  if (resp?.data?.success) {
    const taskId = resp?.data?.data?.taskId || resp?.data?.data?.task_id || resp?.data?.data?.output?.task_id;
    if (taskId) {
      // 提交成功后，不清除图片（用户可以继续使用）
      return String(taskId);
    }
    throw new Error('未解析到taskId');
  }
  throw new Error(resp?.data?.message || '视频生成任务提交失败');
};

// 轮询任务状态，成功后填充 videoUrl（并更新后端历史记录）
const pollVideoTask = async (taskMsg) => {
  const taskId = taskMsg?.taskId;
  if (!taskId) return;
  if (taskMsg.__polling === true) return;
  taskMsg.__polling = true;

  const sessionId = taskMsg.sessionId || currentSessionId.value;
  const messageOrder = taskMsg.messageOrder != null ? taskMsg.messageOrder : currentMessageOrder.value;

  const maxTries = 60; // 约2分钟（2s一次）
  for (let i = 0; i < maxTries; i++) {
    if (_destroyed) return;
    try {
      await new Promise((r) => setTimeout(r, 2000));
      // 轮询时传递 sessionId 和 messageOrder，后端会在成功时自动更新历史记录
      const params = new URLSearchParams();
      if (sessionId) params.append('sessionId', sessionId);
      if (messageOrder != null) params.append('messageOrder', String(messageOrder));
      const url = `ai/video/task/${encodeURIComponent(taskId)}${params.toString() ? '?' + params.toString() : ''}`;
      const resp = await axios.get(url, { baseURL: apiBaseURL, headers: buildAuthHeaders() });
      if (!resp?.data?.success) {
        // 使用响应式更新
        const msgIndex = messages.value.findIndex(m => m === taskMsg);
        if (msgIndex >= 0) {
          messages.value[msgIndex].taskStatus = 'FAILED';
        }
        taskMsg.__polling = false;
        return;
      }
      const d = resp.data?.data || {};
      const status = d.taskStatus || d.task_status || d.status || '';
      const videoUrl = d.videoUrl || d.video_url || '';
      
      console.log('📹 轮询结果:', { status, videoUrl, hasVideoUrl: !!videoUrl, data: d });
      
      // 找到消息在数组中的索引，确保响应式更新
      const msgIndex = messages.value.findIndex(m => m === taskMsg);
      if (msgIndex >= 0) {
        // 使用 Vue 3 的响应式更新方式
        if (status) {
          messages.value[msgIndex].taskStatus = status;
        }
        if (videoUrl) {
          messages.value[msgIndex].videoUrl = videoUrl;
          console.log('✅ 视频URL已更新到消息数组，索引:', msgIndex, 'URL:', videoUrl);
        }
        // 强制触发响应式更新
        messages.value = [...messages.value];
      }
      
      // 同时更新原对象（保持一致性）
      if (status) taskMsg.taskStatus = status;
      if (videoUrl) {
        taskMsg.videoUrl = videoUrl;
        console.log('✅ 视频URL已更新到taskMsg对象:', videoUrl);
      }
      
      if (String(status).toUpperCase() === 'SUCCEEDED' && videoUrl) {
        console.log('✅ 视频生成成功，状态:', status, 'URL:', videoUrl);
        // 再次确保更新到数组
        if (msgIndex >= 0) {
          messages.value[msgIndex].videoUrl = videoUrl;
          messages.value[msgIndex].taskStatus = status;
          messages.value = [...messages.value]; // 触发响应式更新
        }
        nextTick(() => scrollToBottom());
        taskMsg.__polling = false;
        // 刷新会话列表（视频URL已更新到历史记录）
        if (isLoggedIn.value) {
          await fetchChatSessions();
        }
        return;
      }
      if (String(status).toUpperCase() === 'FAILED') {
        taskMsg.__polling = false;
        return;
      }
    } catch (e) {
      console.error('轮询视频任务状态失败:', e);
      // 网络抖动时继续轮询
    }
  }
  taskMsg.__polling = false;
};

const formatVideoStatus = (s) => {
  const v = String(s || '').toUpperCase();
  if (!v) return '未知';
  if (v === 'SUCCEEDED') return '已完成';
  if (v === 'FAILED') return '失败';
  if (v === 'RUNNING') return '生成中';
  if (v === 'PENDING') return '排队中';
  if (v === 'QUEUED') return '排队中';
  if (v === 'SUBMITTED') return '已提交';
  return v;
};

// 输入框自动增高：最多 4 行，超出后内部滚动
const MAX_INPUT_LINES = 4;
const autoResizeTextarea = () => {
  const el = textareaRef.value;
  if (!el) return;
  try {
    // 重置为auto，才能正确获取scrollHeight（包含自动换行）
    el.style.height = 'auto';

    const styles = window.getComputedStyle(el);
    const lineHeight = Number.parseFloat(styles.lineHeight) || 22;
    const paddingTop = Number.parseFloat(styles.paddingTop) || 0;
    const paddingBottom = Number.parseFloat(styles.paddingBottom) || 0;
    const borderTop = Number.parseFloat(styles.borderTopWidth) || 0;
    const borderBottom = Number.parseFloat(styles.borderBottomWidth) || 0;

    const maxHeight = lineHeight * MAX_INPUT_LINES + paddingTop + paddingBottom + borderTop + borderBottom;
    const nextHeight = Math.min(el.scrollHeight, maxHeight);
    el.style.height = `${nextHeight}px`;
    el.style.overflowY = el.scrollHeight > maxHeight ? 'auto' : 'hidden';
  } catch (e) {
    // 忽略：在某些环境下 getComputedStyle 可能不可用
  }
};

// 处理错误情况
const handleError = (message) => {
  messages.value.push({
    isUser: false,
    content: message,
    isError: true,
    timestamp: new Date()
  });
};

// 获取友好的错误提示信息
const getFriendlyErrorMessage = (error) => {
  if (error.response && error.response.data && error.response.data.message) {
    return error.response.data.message;
  } else if (error.message.includes('Network Error')) {
    return '网络连接异常，请检查您的网络设置';
  } else if (error.message.includes('timeout')) {
    return '请求超时，请稍后再试';
  } else {
    return '抱歉，服务暂时不可用，请稍后再试';
  }
};

// 新建对话：显式清空当前聊天并创建新会话（保持当前模式）
const newChat = () => {
  // 结束历史会话高亮
  selectedSessionId.value = null;
  // 新会话ID（根据当前模式生成）
  currentSessionId.value = generateSessionId(mode.value);
  currentMessageOrder.value = 0;
  // 保持当前模式，不清空模式
  // 清空聊天内容
  messages.value = [];
  // 清理模式提示
  removeAllModeGuides();
  nextTick(() => {
    textareaRef.value?.focus?.();
    autoResizeTextarea();
    scrollToBottom();
  });
};

// 语音输入功能
const initSpeechRecognition = () => {
  if (!('webkitSpeechRecognition' in window) && !('SpeechRecognition' in window)) {
    return null;
  }
  
  const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
  const recognitionInstance = new SpeechRecognition();
  
  recognitionInstance.lang = 'zh-CN';
  recognitionInstance.continuous = false;
  recognitionInstance.interimResults = false;
  
  recognitionInstance.onstart = () => {
    isRecording.value = true;
    console.log('语音识别开始');
    ElMessage({
      message: '🎤 正在录音中，请说话...',
      type: 'info',
      duration: 2000,
      showClose: true
    });
  };
  
  recognitionInstance.onresult = (event) => {
    const transcript = Array.from(event.results)
      .map(result => result[0].transcript)
      .join('');
    
    inputValue.value += transcript;
    console.log('语音识别结果:', transcript);
    // 移除识别成功的message提示，因为文字已经显示出来了
  };
  
  recognitionInstance.onerror = (event) => {
    console.error('语音识别错误:', event.error);
    isRecording.value = false;
    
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
    isRecording.value = false;
    console.log('语音识别结束');
  };
  
  return recognitionInstance;
};

const toggleVoiceInput = () => {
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
  
  if (isRecording.value) {
    recognition.value.stop();
  } else {
    try {
      recognition.value.start();
    } catch (error) {
      console.error('启动语音识别失败:', error);
      ElMessage({
        message: '启动语音识别失败，请重试',
        type: 'error',
        duration: 2000
      });
    }
  }
};

// 取消录音
const cancelRecording = () => {
  if (recognition.value && isRecording.value) {
    recognition.value.stop();
    isRecording.value = false;
    
    ElMessage({
      message: '已取消录音',
      type: 'warning',
      duration: 1500
    });
  }
};

// 填充问题
const fillQuestion = (question) => {
  inputValue.value = question;
  nextTick(() => {
    textareaRef.value?.focus?.();
    autoResizeTextarea();
  });
};

// 截取文本（用于历史记录显示）
const truncateText = (text, maxLength = 30) => {
  if (!text) return '';
  if (text.length <= maxLength) return text;
  return text.substring(0, maxLength) + '...';
};

// 获取会话列表
const fetchChatSessions = async () => {
  // 未登录用户不获取历史对话，但历史对话区域会显示"请先登录"
  if (!isLoggedIn.value) {
    historySessions.value = [];
    return;
  }
  
  try {
    isLoadingHistory.value = true;
    const sessions = await getChatSessions();
    
    // 前端去重（按sessionId），防止重复显示
    const seenSessionIds = new Set();
    const uniqueSessions = sessions.filter(session => {
      if (!session || !session.sessionId) return false;
      if (seenSessionIds.has(session.sessionId)) {
        return false; // 已存在，跳过
      }
      seenSessionIds.add(session.sessionId);
      return true;
    });
    
    // 按时间倒序排列，最新的在前
    historySessions.value = uniqueSessions.sort((a, b) => {
      const dateA = new Date(a.createdAt);
      const dateB = new Date(b.createdAt);
      return dateB - dateA;
    });
    console.log('获取会话列表成功，数量:', historySessions.value.length);
  } catch (error) {
    console.error('获取会话列表失败:', error);
    historySessions.value = [];
  } finally {
    isLoadingHistory.value = false;
  }
};

// 加载会话到聊天框（根据 sessionId 前缀自动识别模式）
const loadSession = async (sessionId) => {
  if (!sessionId) return;
  
  // 如果用户未登录，提示登录
  if (!isLoggedIn.value) {
    ElMessage.warning('请先登录后查看历史对话');
    return;
  }
  
  try {
    selectedSessionId.value = sessionId;
    currentSessionId.value = sessionId;
    
    // 根据 sessionId 前缀识别模式并切换
    const detectedMode = detectModeFromSessionId(sessionId);
    if (mode.value !== detectedMode) {
      mode.value = detectedMode;
    }
    
    // 获取会话中的所有消息
    const sessionMessages = await getSessionMessages(sessionId);
    
    // 清空当前消息列表
    messages.value = [];
    
    // 加载会话中的所有消息（需要解析图像/视频类型的消息）
    sessionMessages.forEach((msg) => {
      messages.value.push({
        isUser: true,
        content: msg.question,
        timestamp: new Date(msg.createdAt)
      });
      
      // 尝试解析 answer 是否为图像/视频类型（通过 markdown 图片链接或视频标识）
      const answer = msg.answer || '';
      if (answer.includes('已生成结果图') || answer.includes('![](')) {
        // 图像类型：提取图片URL
        const imgMatches = answer.matchAll(/!\[.*?\]\((https?:\/\/[^\s\)]+)\)/g);
        const images = Array.from(imgMatches, m => m[1]);
        if (images.length > 0) {
          messages.value.push({
            isUser: false,
            type: 'image',
            prompt: msg.question,
            images,
            timestamp: new Date(msg.createdAt)
          });
        } else {
          messages.value.push({
            isUser: false,
            content: answer,
            timestamp: new Date(msg.createdAt)
          });
        }
      } else if (answer.includes('视频任务已提交') || answer.includes('task_id:')) {
        // 视频类型：提取 task_id（但 videoUrl 可能不在历史里，需要重新查询）
        const taskIdMatch = answer.match(/task_id:\s*([a-f0-9\-]+)/i);
        const taskId = taskIdMatch ? taskIdMatch[1] : null;
        messages.value.push({
          isUser: false,
          type: 'video',
          prompt: msg.question,
          taskId,
          taskStatus: 'UNKNOWN', // 历史记录里可能没有最新状态
          videoUrl: '',
          timestamp: new Date(msg.createdAt)
        });
        // 如果有 taskId，尝试重新查询一次状态
        if (taskId) {
          const lastMsg = messages.value[messages.value.length - 1];
          pollVideoTask(lastMsg);
        }
      } else {
        messages.value.push({
          isUser: false,
          content: answer,
          timestamp: new Date(msg.createdAt)
        });
      }
    });

    // 恢复 messageOrder（取历史中最大order + 1）
    try {
      const maxOrder = Math.max(...(sessionMessages || []).map(m => Number(m?.messageOrder ?? -1)));
      currentMessageOrder.value = Number.isFinite(maxOrder) && maxOrder >= 0 ? (maxOrder + 1) : (sessionMessages?.length || 0);
    } catch (e) {
      currentMessageOrder.value = sessionMessages?.length || 0;
    }

    // 加载历史后，移除模式提示（避免覆盖历史内容）
    removeAllModeGuides();
    
    // 滚动到第一条用户消息的位置
    nextTick(() => {
      scrollToFirstUserMessage();
    });
  } catch (error) {
    console.error('加载会话失败:', error);
    ElMessage.error('加载会话失败');
  }
};

// 滚动到第一条用户消息
const scrollToFirstUserMessage = () => {
  nextTick(() => {
    const container = messagesContainerRef.value;
    if (container) {
      // 查找第一条用户消息
      const firstUserMessage = container.querySelector('.message-item.user');
      if (firstUserMessage) {
        firstUserMessage.scrollIntoView({ behavior: 'smooth', block: 'start' });
      } else {
        // 如果没有找到，滚动到顶部
        container.scrollTop = 0;
      }
    }
  });
};

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    const container = messagesContainerRef.value;
    if (container) container.scrollTop = container.scrollHeight;
  });
};

// 格式化日期
const formatDate = (date) => {
  return format(date, 'yyyy-MM-dd HH:mm');
};

// 根据AI状态返回不同的头像
const getAiAvatar = (isLoading, isError) => {
  if (isError) {
    return error;
  } else if (isLoading) {
    return think;
  }
  return thinkSuccess;
};

// 监听登录状态变化
watch(isLoggedIn, (newVal) => {
  if (newVal) {
    fetchChatSessions();
    // 初始化新会话（根据当前模式）
    if (!currentSessionId.value) {
      currentSessionId.value = generateSessionId(mode.value);
      currentMessageOrder.value = 0;
    }
  } else {
    historySessions.value = [];
    selectedSessionId.value = null;
    currentSessionId.value = null;
    currentMessageOrder.value = 0;
  }
}, { immediate: true });

// 初始化操作
onMounted(() => {
  fetchHotQuestions();
  if (isLoggedIn.value) {
    fetchChatSessions();
    // 初始化新会话（根据当前模式）
    if (!currentSessionId.value) {
      currentSessionId.value = generateSessionId(mode.value);
      currentMessageOrder.value = 0;
    }
  }
  nextTick(() => {
    if (historyContainerRef.value) {
      historyContainerRef.value.style.maxHeight = '300px';
      historyContainerRef.value.style.overflowY = 'auto';
    }
    autoResizeTextarea();
  });
  window.addEventListener('keydown', onKeydown);
});

watch(inputValue, () => {
  nextTick(() => autoResizeTextarea());
});

onUnmounted(() => {
  _destroyed = true;
  window.removeEventListener('keydown', onKeydown);
});

</script>

<style scoped>
@import "@/assets/css/healthChat.css";

.message-bubble.error {
  background-color: #f8d7da;
  border-color: #f5c6cb;
  color: #721c24;
}

.error-message {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px;
}

.error-message i {
  font-size: 18px;
}
</style>