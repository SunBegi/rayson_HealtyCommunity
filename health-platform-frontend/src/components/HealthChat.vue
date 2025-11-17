<template>
  <div class="health-chat-container" :class="{'dark-mode': isDarkMode}">

    <!-- 聊天内容区域 -->
    <div class="chat-content">
      <!-- 左侧边栏（热门问题+历史对话） -->
      <div class="sidebar">
        <!-- 热门问题 -->
        <div class="sidebar-section">
          <h3 class="section-title">热门健康问题</h3>
          <div class="hot-questions">
            <div
                v-for="(question, index) in hotQuestions.slice(0, 6)"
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

        <!-- 历史对话 -->
        <div class="sidebar-section history-conversation">
          <h3 class="section-title">历史对话</h3>
          <div class="conversation-list" ref="historyContainerRef">
            <div
                v-for="(msg, index) in historyMessages.slice(-10)"
                :key="index"
                class="conversation-item"
                @click="fillQuestion(msg.content)"
            >
              <span class="msg-preview">{{ msg.content }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧聊天窗口 -->
      <div class="chat-main">
        <!-- 消息列表 -->
        <div class="chat-messages" ref="messagesContainerRef">
          <!-- 欢迎消息 -->
          <div class="welcome-message">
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
<!--                <p class="intro-text">
                  随时可以向我提问，我会尽力为你提供帮助！
                </p>-->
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
              <img :src="userInfo?.avatar || '/logo.png'" alt="用户头像" />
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
                <div v-html="markedWithSanitize(msg.content)" v-if="!msg.isLoading && !msg.isError"></div>
                <div class="typing-indicator" v-else-if="msg.isLoading">
                  <span></span>
                  <span></span>
                  <span></span>
                </div>
                <div class="error-message" v-else-if="msg.isError">
                  <i class="fa fa-exclamation-circle"></i>
                  <span>{{ msg.content || '抱歉，出现了一些问题' }}</span>
                </div>
              </div>
              <div class="message-meta">
                <span class="sender" v-if="msg.isUser">你</span>
                <span class="sender" v-else>健康小精灵</span>
                <span class="timestamp">{{ formatDate(msg.timestamp) }}</span>
              </div>
            </div>
          </div>
        </div>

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
          
          <!-- 工具按钮栏与输入框一行 -->
          <div class="input-tools-wrapper">
            <!-- 用户信息显示 -->
            <div class="user-info-display" v-if="isLoggedIn">
              <img :src="userInfo.avatar || '/logo.png'" alt="用户头像" class="user-avatar" />
              <span class="user-name">{{ userInfo.nickname || '用户' }}</span>
            </div>
            
            <!-- 图片上传 -->
            <el-tooltip content="上传图片" placement="top">
              <el-upload
                  action="/api/upload"
                  :data="{ type: 'image' }"
                  :show-file-list="false"
                  :on-change="handleImageUpload"
                  accept="image/*"
                  :auto-upload="false"
              >
                <el-button text circle class="tool-btn">
                  <el-icon :size="22"><Picture /></el-icon>
                </el-button>
              </el-upload>
            </el-tooltip>
            <!-- 深度思考切换 -->
            <el-tooltip :content="deepMode ? '关闭深度思考' : '开启深度思考'" placement="top">
              <button class="tool-btn deep-think-btn" :class="{ 'active': deepMode }" @click="toggleDeepMode">
                <el-icon><Lightning /></el-icon>
              </button>
            </el-tooltip>

            <div class="input-wrapper">
              <button class="emoji-btn">
                <i class="fa fa-smile-o"></i>
              </button>
              <textarea
                  v-model="inputValue"
                  placeholder="请输入你的健康问题..."
                  @keyup.enter="sendMessage"
                  ref="textareaRef"
              ></textarea>
              <el-tooltip content="点击开始语音输入" placement="top">
                <button 
                    class="voice-btn" 
                    :class="{ 'recording': isRecording }"
                    @click="toggleVoiceInput"
                >
                  <i class="fa fa-microphone"></i>
                </button>
              </el-tooltip>
            </div>
            <div class="send-controls">
              <button class="send-btn" @click="sendMessage" :disabled="isLoading || !inputValue.trim()">
                <span v-if="!isLoading">发送</span>
                <span v-else><i class="fa fa-spinner fa-spin"></i> 思考中...</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue';
import { marked } from 'marked';
import DOMPurify from 'dompurify';
import { useUserStore } from '@/stores/userStore';
import { getHotQuestions, chatWithAI } from '@/api/chat.js';
import { format } from 'date-fns';
import { ElMessage } from 'element-plus';
import sun from '@/assets/picture/icon/sun.png'
import moon from '@/assets/picture/icon/moon.png'
import think from '@/assets/picture/gif/思考中.gif'
import thinkSuccess from '@/assets/picture/gif/思考完成.gif'
import sleep from '@/assets/picture/gif/睡眠.gif'
import error from '@/assets/picture/gif/error.gif'
import {Lightning, Microphone, Picture, Close} from "@element-plus/icons-vue";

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
const messages = ref([
  {
    isUser: false,
    content: "可以问我关于健康、饮食、运动等方面的问题",
    timestamp: new Date()
  }
]);
const inputValue = ref('');
const isLoading = ref(false);
const isError = ref(false);
const messagesContainerRef = ref(null);
const textareaRef = ref(null);
const isDarkMode = ref(false);
const historyContainerRef = ref(null);
const deepMode = ref(false);
const isRecording = ref(false);
const recognition = ref(null);

// 历史对话
const historyMessages = ref([
  { content: "如何降低血糖？" },
  { content: "减脂期间如何安排蛋白质摄入？" },
  { content: "失眠的常见原因有哪些？" },
  { content: "高血压患者的饮食禁忌" },
  { content: "运动后肌肉酸痛如何缓解？" },
  { content: "维生素C的作用及食物来源" },
  { content: "如何改善便秘？" },
  { content: "糖尿病患者的运动建议" },
  { content: "心理健康的自我调节方法" },
  { content: "孕妇营养补充指南" }
]);


// 安全渲染Markdown
const markedWithSanitize = (text) => {
  const html = marked(text);
  return DOMPurify.sanitize(html, {
    allowedTags: ['h1', 'h2', 'h3', 'h4', 'h5', 'h6', 'p', 'ul', 'ol', 'li', 'strong', 'em', 'code', 'img'],
    allowedAttributes: {
      img: ['src', 'alt', 'style', 'width', 'height']
    }
  });
};

// 获取热门问题
const fetchHotQuestions = async () => {
  try {
    const res = await getHotQuestions(6);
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

// 发送消息
const sendMessage = async () => {
  const msg = inputValue.value.trim();
  if (!msg || isLoading.value) return;

  // 重置错误状态
  isError.value = false;

  // 添加用户消息
  messages.value.push({ isUser: true, content: msg, timestamp: new Date() });
  inputValue.value = '';
  scrollToBottom();

  // 添加加载状态
  const loadingMsgIndex = messages.value.push({ isUser: false, content: '', isLoading: true, timestamp: new Date() }) - 1;
  isLoading.value = true;

  try {
    const { success, data, message } = await chatWithAI(msg, deepMode.value);
    messages.value.splice(loadingMsgIndex, 1);
    isLoading.value = false;

    if (success) {
      const aiContent = data || 'AI回复内容解析失败';
      messages.value.push({
        isUser: false,
        content: aiContent,
        timestamp: new Date()
      });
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

// 新增方法：图片上传（模拟）
const handleImageUpload = (e) => {
  const file = e.target.files[0];
  if (file) {
    inputValue.value += `\n![上传图片](${URL.createObjectURL(file)})`;
    e.target.value = '';
  }
};

// 新增方法：切换深度思考
const toggleDeepMode = () => {
  deepMode.value = !deepMode.value;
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
  nextTick(() => textareaRef.value.focus());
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

// 初始化操作
onMounted(() => {
  fetchHotQuestions();
  nextTick(() => {
    if (historyContainerRef.value) {
      historyContainerRef.value.style.maxHeight = '300px';
      historyContainerRef.value.style.overflowY = 'auto';
    }
  });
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