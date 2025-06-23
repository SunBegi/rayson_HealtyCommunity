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
                <p class="intro-text">
                  随时可以向我提问，我会尽力为你提供帮助！
                </p>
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
          <!-- 工具按钮栏与输入框一行 -->
          <div class="input-tools-wrapper">
            <div class="header-right">
              <button class="theme-toggle" @click="toggleDarkMode">
                <i class="fa" :class="isDarkMode ? 'fa-sun-o' : 'fa-moon-o'">
                  <img :src="showEyeModel()"
                       width="50"
                       height="50"
                       @click="toggleLight"/>
                </i>
              </button>
              <div class="user-profile" v-if="userInfo">
                <img :src="userInfo.avatar || '/logo.png'" alt="用户头像" class="user-avatar" />
                <span class="user-name">{{ userInfo.nickname || '用户' }}</span>
                <button class="logout-btn" @click="logout">
                  <i class="fa fa-sign-out"></i>
                </button>
              </div>
            </div>
            <!-- 图片上传 -->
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
            <!-- 深度思考切换 -->
            <button class="tool-btn" @click="toggleDeepMode">
              <el-icon><Lightning /></el-icon>
            </button>
            <!-- 语音输入 -->
            <button class="tool-btn" @click="startVoiceInput">
              <el-icon><Microphone /></el-icon>
            </button>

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
              <button class="voice-btn">
                <i class="fa fa-microphone"></i>
              </button>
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
import { ref, onMounted, nextTick, computed } from 'vue';
import { marked } from 'marked';
import DOMPurify from 'dompurify';
import { useUserStore } from '@/stores/userStore';
import { getHotQuestions, chatWithAI } from '@/api/chat.js';
import { format } from 'date-fns';
import sun from '@/assets/picture/icon/sun.png'
import moon from '@/assets/picture/icon/moon.png'
import think from '@/assets/picture/gif/思考中.gif'
import thinkSuccess from '@/assets/picture/gif/思考完成.gif'
import sleep from '@/assets/picture/gif/睡眠.gif'
import error from '@/assets/picture/gif/error.gif'
import {Lightning, Microphone, Picture} from "@element-plus/icons-vue";

// 状态管理
const isLightOn = ref(false);
const userStore = useUserStore();
const userInfo = computed(() => userStore.userInfo);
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

/*护眼模式装换*/
const toggleLight = () => {
  isLightOn.value = !isLightOn.value;
};

// 返回当前要显示的图片路径
const showEyeModel = () => {
  return isLightOn.value
      ? sun
      : moon;
};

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

// 新增方法：语音输入（模拟）
const startVoiceInput = () => {
  alert('语音输入功能暂未实现，敬请期待～');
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

// 切换暗色模式
const toggleDarkMode = () => {
  isDarkMode.value = !isDarkMode.value;
  document.documentElement.classList.add('theme-transition');
  nextTick(() => {
    document.documentElement.classList.toggle('dark', isDarkMode.value);
    setTimeout(() => {
      document.documentElement.classList.remove('theme-transition');
    }, 500);
  });
};

// 登出
const logout = () => {
  userStore.logout();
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