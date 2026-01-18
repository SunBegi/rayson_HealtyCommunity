<template>
  <div class="user-center-layout">
    <!-- 左侧安全提示栏 -->
    <div class="security-sidebar">
      <el-card class="security-tips-card">
        <template #header>
          <div class="tips-header">
            <el-icon class="info-icon"><InfoFilled /></el-icon>
            <span>安全提示</span>
          </div>
        </template>
        <ul class="tips-list">
          <li>
            <el-icon class="check-icon"><Check /></el-icon>
            确保环境光线充足，避免阴影遮挡面部
          </li>
          <li>
            <el-icon class="check-icon"><Check /></el-icon>
            请勿佩戴口罩、眼镜或其他遮挡物
          </li>
          <li>
            <el-icon class="check-icon"><Check /></el-icon>
            人脸注册信息仅用于身份验证，不会泄露
          </li>
          <li>
            <el-icon class="check-icon"><Check /></el-icon>
            建议定期更新人脸信息以确保识别准确性
          </li>
        </ul>
      </el-card>
    </div>

    <!-- 右侧主内容区 -->
    <div class="main-content">
      <!-- 隐私保护提示条 -->
      <div class="privacy-notice">
        <el-icon class="lock-icon"><Lock /></el-icon>
        <span>当前处于安全模式</span>
      </div>

      <!-- 人脸注册部分 -->
      <el-card class="face-register-card">
        <template #header>
          <div class="card-header">
            <span>人脸识别设置</span>
          </div>
        </template>

        <div class="face-register-container">
          <div v-if="!hasRegisteredFace" class="face-register-box">
            <!-- 隐私保护遮罩 -->
            <div class="privacy-mask" v-show="!isCameraActive">
              <div class="mask-content">
                <el-icon class="camera-icon"><Camera /></el-icon>
                <p>点击下方按钮激活摄像头</p>
                <el-button
                    type="primary"
                    @click="activateCamera"
                    class="activate-btn"
                >
                  激活摄像头
                </el-button>
              </div>
            </div>

            <div class="camera-container" :class="{ 'active': isCameraActive }">
              <video ref="videoRef" class="face-video" autoplay></video>
              <canvas ref="canvasRef" class="face-canvas" style="display: none;"></canvas>

              <!-- 摄像头状态指示器 -->
              <div class="camera-indicator">
                <span class="indicator-dot" :class="{ 'active': isCameraActive }"></span>
                <span class="indicator-text">摄像头状态: {{ isCameraActive ? '开启' : '关闭' }}</span>
              </div>

              <!-- 人脸检测提示框 -->
              <div class="face-detection-box" v-show="isFaceDetectionInProgress"></div>

              <!-- 隐私水印 -->
              <div class="privacy-watermark" v-show="isCameraActive">
                <span>仅供人脸注册使用</span>
              </div>
            </div>

            <div class="face-tips">
              <p>请将脸部置于框内，保持光线充足</p>
              <p class="privacy-reminder">
                <img :src="ShieldCheck" alt="" style="width: 20px; height: 20px;">
                您的人脸数据将被加密存储，仅用于身份验证
              </p>
            </div>

            <el-button
                type="primary"
                @click="startFaceRegister"
                :loading="isRegistering"
                :disabled="!isCameraActive"
                class="register-btn"
            >
              注册人脸
            </el-button>
          </div>

          <div v-else class="face-registered">
            <div class="success-animation">
              <el-icon class="success-icon"><CircleCheckFilled /></el-icon>
            </div>
            <span>已注册人脸识别</span>
            <el-button
                type="danger"
                @click="showDeleteConfirm"
                class="delete-btn"
            >
              删除人脸信息
            </el-button>
            <el-button
                type="primary"
                @click="goBackToLogin"
                class="back-btn"
            >
              返回登录
            </el-button>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  CircleCheckFilled,
  Lock,
  Camera,
  InfoFilled,
  Check,
} from '@element-plus/icons-vue';
import axios from "@/utils/axios.js";
import { useRoute, useRouter } from 'vue-router';
import ShieldCheck from '@/assets/picture/icon/shield-check.png';
import { useUserStore } from '@/stores/userStore';
import { openLoginDialog } from '@/utils/authDialog';

const videoRef = ref(null);
const canvasRef = ref(null);
const hasRegisteredFace = ref(false);
const isRegistering = ref(false);
const isCameraActive = ref(false);
let isFaceDetectionInProgress = ref(false);
const stream = ref(null);
const registerTime = ref('');
const userStore = useUserStore();
const router = useRouter();
const route = useRoute();
const phone = computed(() => route.query.phone || '');
const password = computed(() => route.query.password || '');
const showDeleteDialog = ref(false); // 删除确认对话框状态

// 初始化摄像头
const initCamera = async () => {
  try {
    stream.value = await navigator.mediaDevices.getUserMedia({
      video: {
        width: { ideal: 640 },
        height: { ideal: 480 },
        facingMode: 'user'
      }
    });

    if (videoRef.value) {
      videoRef.value.srcObject = stream.value;
    }
  } catch (error) {
    console.error('无法访问摄像头:', error);
    ElMessage.error('无法访问摄像头，请确保已授予权限');
  }
};

// 激活摄像头
const activateCamera = async () => {
  if (!isCameraActive.value) {
    try {
      await initCamera();
      isCameraActive.value = true;

      videoRef.value.classList.add('camera-activation');
      setTimeout(() => {
        videoRef.value.classList.remove('camera-activation');
      }, 500);

      ElMessage.success('摄像头已激活');
    } catch (error) {
      ElMessage.error('摄像头激活失败');
    }
  }
};

// 开始人脸注册
const startFaceRegister = async () => {
  if (isRegistering.value || !isCameraActive.value) return;
  isRegistering.value = true;
  isFaceDetectionInProgress.value = true;

  try {
    const canvas = canvasRef.value;
    const video = videoRef.value;
    const context = canvas.getContext('2d');

    canvas.width = video.videoWidth;
    canvas.height = video.videoHeight;

    context.drawImage(video, 0, 0, canvas.width, canvas.height);
    const imageData = canvas.toDataURL('image/jpeg');

    const userInfo = userStore.userInfo;
    if (!userInfo) {
      ElMessage.error('用户信息不存在，请重新登录');
      return;
    }

    const response = await axios.post('/api/face/register', {
      phone: phone.value,
      password: password.value,
      image: imageData
    });

    console.info("传输的信息：", phone.value, password.value, imageData);
    if (response.code === '200') {
      ElMessage.success('人脸注册成功');
      hasRegisteredFace.value = true;
      registerTime.value = new Date().toLocaleString();

      // 注册成功后重新检查状态，确保数据同步
      await checkFaceRegistrationStatus();

      // 注册成功后返回登录界面
      setTimeout(() => {
        goBackToLogin();
      }, 1500);
    } else {
      ElMessage.error(response.message || '人脸注册失败');
    }
  } catch (error) {
    console.error('人脸注册过程出错:', error);
    ElMessage.error('人脸注册过程出错');
  } finally {
    isRegistering.value = false;
    isFaceDetectionInProgress.value = false;
  }
};

// 显示删除确认对话框
const showDeleteConfirm = () => {
  ElMessageBox.confirm(
      '删除人脸信息后，您将无法使用人脸识别登录，此操作不可恢复，是否继续？',
      '谨慎操作',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
      }
  ).then(() => {
    // 用户确认删除，执行删除操作
    deleteFaceRegister();
  }).catch(() => {
    // 用户取消删除
    ElMessage.info('已取消删除操作');
  });
};

// 删除人脸注册信息
const deleteFaceRegister = async () => {
  try {
    if (!phone.value) {
      ElMessage.error('手机号信息不存在，请重新登录');
      return;
    }

    const response = await axios.delete(`/api/face/register/${phone.value}`);

    if (response.code === '200') {
      ElMessage.success('人脸信息删除成功');
      hasRegisteredFace.value = false;
      registerTime.value = '';

      // 删除成功后重新检查状态，确保数据同步
      await checkFaceRegistrationStatus();
    } else {
      ElMessage.error(response.message || '删除失败');
    }
  } catch (error) {
    console.error('删除人脸信息失败:', error);
    ElMessage.error('删除人脸信息失败');
  }
};

// 检查人脸注册状态
const checkFaceRegistrationStatus = async () => {
  try {
    const phoneNumber = phone.value;

    if (!phoneNumber || typeof phoneNumber !== 'string') {
      console.warn('手机号为空或格式错误，无法检查人脸注册状态', phoneNumber);
      return;
    }

    console.log('正在检查人脸注册状态，手机号：', phoneNumber);

    const response = await axios.get('/api/face/isFace', {
      params: { phone: phoneNumber }
    });

    console.log('人脸注册状态查询结果：', response);

    if (response.code === '200') {
      // 用户已注册人脸
      hasRegisteredFace.value = true;
      registerTime.value = new Date().toLocaleString();
      ElMessage.success('检测到您已注册人脸');
    } else {
      // 用户未注册人脸
      hasRegisteredFace.value = false;
      registerTime.value = '';
      console.log('用户未注册人脸，可以进行注册');
    }
  } catch (error) {
    console.error('检查人脸注册状态失败:', error);
    // 发生错误时，默认为未注册状态，允许用户尝试注册
    hasRegisteredFace.value = false;
    registerTime.value = '';

    if (error.response && error.response.status === 500) {
      ElMessage.warning('无法确认人脸注册状态，请稍后重试');
    } else {
      ElMessage.error('检查人脸注册状态失败');
    }
  }
};

// 返回登录界面
const goBackToLogin = () => {
  openLoginDialog();
};

onMounted(async () => {
  // 添加调试信息
  console.log('FaceRegister页面加载，路由参数：', route.query);
  console.log('phone computed值：', phone.value);
  console.log('phone类型：', typeof phone.value);

  // 调用后端接口检查是否已注册人脸
  await checkFaceRegistrationStatus();
});

onUnmounted(() => {
  if (stream.value) {
    stream.value.getTracks().forEach(track => track.stop());
  }
});
</script>

<style scoped>
.user-center-layout {
  display: flex;
  min-height: calc(100vh - 64px);
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  gap: 20px;
}

/* 左侧安全提示栏 */
.security-sidebar {
  width: 300px;
}

.security-tips-card {
  border-radius: 16px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  background-color: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(5px);
}

.tips-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #303133;
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
}

.info-icon {
  color: #409EFF;
}

.tips-list {
  list-style-type: none;
  padding: 0;
  margin: 0;
}

.tips-list li {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 20px;
  border-bottom: 1px solid #f0f0f0;
  transition: background-color 0.2s;
}

.tips-list li:hover {
  background-color: rgba(245, 247, 250, 0.5);
}

.check-icon {
  color: #67C23A;
  font-size: 18px;
  flex-shrink: 0;
}

/* 右侧主内容区 */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 隐私保护提示条 */
.privacy-notice {
  background-color: rgba(50, 50, 50, 0.9);
  color: white;
  padding: 12px 20px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(5px);
}

.lock-icon {
  color: #67C23A;
  font-size: 20px;
}

/* 人脸注册卡片 */
.face-register-card {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s, box-shadow 0.3s;
}

.face-register-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.12);
}

.card-header {
  display: flex;
  align-items: center;
  font-weight: 600;
  color: #303133;
  padding: 15px 20px;
  border-bottom: 1px solid #f0f0f0;
}

/* 摄像头容器 */
.camera-container {
  position: relative;
  width: 100%;
  max-width: 320px;
  margin: 0 auto;
  border-radius: 12px;
  overflow: hidden;
  background-color: #000;
  box-shadow: 0 0 0 4px rgba(103, 194, 58, 0);
  transition: all 0.3s;
}

.camera-container.active {
  box-shadow: 0 0 0 4px rgba(103, 194, 58, 0.2);
}

.face-video {
  width: 100%;
  height: auto;
  display: block;
  transition: opacity 0.5s;
}

.camera-activation {
  animation: cameraActivate 0.5s ease-out;
}

@keyframes cameraActivate {
  0% {
    opacity: 0.3;
    transform: scale(0.95);
  }
  100% {
    opacity: 1;
    transform: scale(1);
  }
}

/* 人脸检测框 */
.face-detection-box {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 70%;
  height: 70%;
  border: 3px solid rgba(103, 194, 58, 0.8);
  border-radius: 50%;
  transition: all 0.3s;
  pointer-events: none;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(103, 194, 58, 0.4);
  }
  70% {
    box-shadow: 0 0 0 15px rgba(103, 194, 58, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(103, 194, 58, 0);
  }
}

/* 摄像头状态指示器 */
.camera-indicator {
  position: absolute;
  bottom: 10px;
  left: 10px;
  background-color: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 6px 12px;
  border-radius: 4px;
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.indicator-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #67C23A;
  animation: blink 2s infinite;
}

.indicator-dot.active {
  background-color: #67C23A;
  animation: none;
}

@keyframes blink {
  0% { opacity: 0.5; }
  50% { opacity: 1; }
  100% { opacity: 0.5; }
}

/* 隐私水印 */
.privacy-watermark {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%) rotate(-30deg);
  color: rgba(255, 255, 255, 0.2);
  font-size: 18px;
  font-weight: bold;
  pointer-events: none;
  white-space: nowrap;
  opacity: 0.6;
}

/* 隐私遮罩 */
.privacy-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.7);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 10;
  transition: opacity 0.3s;
}

.mask-content {
  text-align: center;
  padding: 20px;
  color: white;
}

.camera-icon {
  font-size: 64px;
  color: #409EFF;
  margin-bottom: 15px;
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0% { transform: translateY(0px); }
  50% { transform: translateY(-10px); }
  100% { transform: translateY(0px); }
}

.activate-btn {
  margin-top: 20px;
  background-color: #409EFF;
  border: none;
  transition: all 0.3s;
}

.activate-btn:hover {
  background-color: #337EE7;
  transform: translateY(-2px);
}

/* 人脸提示 */
.face-tips {
  margin-top: 20px;
  text-align: center;
  padding: 10px 20px;
  background-color: rgba(245, 247, 250, 0.8);
  border-radius: 8px;
  backdrop-filter: blur(5px);
}

.privacy-reminder {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 5px;
  margin-top: 8px;
  color: #67C23A;
  font-size: 13px;
}

/* 注册按钮 */
.register-btn {
  margin-top: 20px;
  width: 100%;
  max-width: 320px;
  height: 48px;
  font-size: 16px;
  background: linear-gradient(135deg, #409EFF, #337EE7);
  border: none;
  transition: all 0.3s;
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

/* 已注册状态 */
.face-registered {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  text-align: center;
}

.success-animation {
  margin-bottom: 20px;
}

.success-icon {
  font-size: 64px;
  color: #67C23A;
  animation: successScale 0.5s ease-out;
}

@keyframes successScale {
  0% { transform: scale(0.5); opacity: 0; }
  70% { transform: scale(1.2); }
  100% { transform: scale(1); opacity: 1; }
}

.register-info {
  color: #606266;
  font-size: 14px;
  margin-top: 5px;
}

.delete-btn {
  margin: 20px 10px 10px;
  background-color: #F56C6C;
  border: none;
  transition: all 0.3s;
  padding: 10px 20px;
}

.delete-btn:hover {
  background-color: #E55C5C;
  transform: translateY(-2px);
}

.back-btn {
  margin: 10px;
  background-color: #409EFF;
  border: none;
  transition: all 0.3s;
  padding: 10px 20px;
}

.back-btn:hover {
  background-color: #337EE7;
  transform: translateY(-2px);
}

/* 安全提示卡片 */
.security-tips-card {
  margin-top: 30px;
  border-radius: 16px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.05);
  background-color: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(5px);
}

.tips-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #303133;
}

.info-icon {
  color: #409EFF;
}

.tips-list {
  list-style-type: none;
  padding: 0;
  margin: 0;
}

.tips-list li {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 15px;
  border-bottom: 1px solid #f0f0f0;
  transition: background-color 0.2s;
}

.tips-list li:last-child {
  border-bottom: none;
}

.tips-list li:hover {
  background-color: rgba(245, 247, 250, 0.5);
}

.check-icon {
  color: #67C23A;
  font-size: 16px;
  flex-shrink: 0;
}

/* 动画效果 */
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.face-register-container > div {
  animation: fadeIn 0.5s ease-out forwards;
}
</style>