<template>
  <div class="login-container">
    <div class="background-overlay"></div>
    <div class="login-box">
      <div class="form-wrapper">
        <el-form ref="formRef" :rules="data.rules" :model="data.form">
          <h2 class="form-title"><img :src="login_logo" > &nbsp;欢迎登录</h2>

          <!-- 账号输入 -->
          <el-form-item prop="phone">
            <el-input
                v-model="data.form.phone"
                size="large"
                placeholder="请输入手机号"
                class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <!-- 密码输入 -->
          <el-form-item prop="password">
            <el-input
                v-model="data.form.password"
                size="large"
                type="password"
                show-password
                placeholder="请输入密码"
                class="custom-input"
                @keyup.enter="login"
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <!-- 角色选择 -->
          <!--          <el-form-item prop="role">
                      <el-select
                          v-model="data.form.role"
                          class="role-select"
                          size="large"
                          placeholder="选择身份"
                      >
                        <el-option value="USER" label="用 户" />
                        <el-option value="ADMIN" label="管理员" />
                      </el-select>
                    </el-form-item>-->
          <!--验证码生成-->
          <el-form-item prop="code">
            <div class="captcha-wrapper">
              <el-input
                  v-model="data.form.code"
                  size="large"
                  placeholder="请输入验证码"
                  class="captcha-input"
                  @keyup.enter="login"
              >
                <template #prefix>
                  <el-icon class="input-icon"><Picture /></el-icon>
                </template>
              </el-input>
              <img
                  :src="data.captchaUrl"
                  class="captcha-img"
                  @click="refreshCaptcha"
                  alt="验证码"
              >
            </div>
          </el-form-item>

          <!-- 登录按钮 -->
          <el-button
              type="primary"
              size="large"
              @click="login"
              class="submit-btn"
          >
            立即登录
          </el-button>
          <el-button
              @click="showFaceLoginDialog"
              size="large"
              class="face-login-btn"
          >
            人脸识别登录
          </el-button>

<!--          &lt;!&ndash; 新增：人脸注册按钮 &ndash;&gt;
          <el-button
              @click="showFaceRegisterDialog"
              size="large"
              class="face-register-btn"
          >
            人脸注册
          </el-button>-->

          <div class="register-link">
            还没有账号？
            <el-link type="primary" @click="toRegister" class="link-text">立即注册 </el-link>
          </div>
        </el-form>
      </div>
    </div>
    <!-- 人脸识别对话框 -->
    <el-dialog
        v-model="data.faceLoginVisible"
        title="人脸识别登录"
        width="400px"
        :close-on-click-modal="false"
    >
      <div class="face-login-container">
        <video ref="videoRef" class="face-video" autoplay></video>
        <canvas ref="canvasRef" class="face-canvas" style="display: none;"></canvas>
        <div class="face-tips">请将脸部置于框内，保持光线充足</div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.faceLoginVisible = false">取消</el-button>
          <el-button type="primary" @click="startFaceLogin">开始识别</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 新增：人脸注册验证对话框 -->
    <el-dialog
        v-model="data.faceRegisterVisible"
        title="人脸注册-身份验证"
        width="400px"
        :close-on-click-modal="false"
    >
      <el-form ref="registerFormRef" :rules="registerRules" :model="registerForm">
        <el-form-item prop="phone">
          <el-input
              v-model="registerForm.phone"
              size="large"
              placeholder="请输入手机号"
              class="custom-input"
          >
            <template #prefix>
              <el-icon class="input-icon"><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="password">
          <el-input
              v-model="registerForm.password"
              size="large"
              type="password"
              show-password
              placeholder="请输入密码"
              class="custom-input"
          >
            <template #prefix>
              <el-icon class="input-icon"><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <el-form-item prop="code">
          <div class="captcha-wrapper">
            <el-input
                v-model="registerForm.code"
                size="large"
                placeholder="请输入验证码"
                class="captcha-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><Picture /></el-icon>
              </template>
            </el-input>
            <img
                :src="registerCaptchaUrl"
                class="captcha-img"
                @click="refreshRegisterCaptcha"
                alt="验证码"
            >
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.faceRegisterVisible = false">取消</el-button>
          <el-button type="primary" @click="verifyForRegister">验证身份</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from "vue";
import { User, Lock, Picture } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import { useRouter } from 'vue-router';
import axios from "@/utils/axios.js";
import login_logo from "@/assets/picture/logo/login_logo.png";
import { useUserStore } from '@/stores/userStore';
const router = useRouter();
const formRef = ref();
const registerFormRef = ref();

// 验证码防刷控制
let lastRefreshTime = 0;
let lastRegisterRefreshTime = 0;
const userStore = useUserStore();


// 注册表单数据
const registerForm = reactive({
  phone: '',
  password: '',
  code: ''
});

// 注册表单验证码
const registerCaptchaKey = ref('');
const registerCaptchaUrl = ref('');

// 表单验证规则
const data = reactive({
  form: {
    phone: '',
    password: '',
    role: 'USER',
    code: ''
  },
  captchaKey: '',
  captchaUrl: '',
  faceLoginVisible: false,
  faceRegisterVisible: false,
  isRecognizing: false,
  stream: null,
  rules: {
    phone: [
      { required: true, message: '请输入手机号', trigger: 'blur' },
      { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
    ],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' },
      { min: 6, message: '密码长度至少为6位', trigger: 'blur' }
    ],
    code: [
      { required: true, message: '请输入验证码', trigger: 'blur' },
      { min: 4, max: 4, message: '验证码长度为4位', trigger: 'blur' }
    ]
  }
});

// 注册表单验证规则
const registerRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少为6位', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { min: 4, max: 4, message: '验证码长度为4位', trigger: 'blur' }
  ]
};

// 验证码处理
const refreshCaptcha = () => {
  const now = Date.now();
  if (now - lastRefreshTime < 1000) {
    ElMessage.warning('操作过于频繁，请稍后再试');
    return;
  }
  lastRefreshTime = now;
  data.captchaKey = now + Math.random().toString(36).slice(2, 8);
  data.captchaUrl = `/api/auth/captcha?key=${data.captchaKey}&t=${now}`;
};

// 注册弹窗验证码处理
const refreshRegisterCaptcha = () => {
  const now = Date.now();
  if (now - lastRegisterRefreshTime < 1000) {
    ElMessage.warning('操作过于频繁，请稍后再试');
    return;
  }
  lastRegisterRefreshTime = now;
  registerCaptchaKey.value = now + Math.random().toString(36).slice(2, 8);
  registerCaptchaUrl.value = `/api/auth/captcha?key=${registerCaptchaKey.value}&t=${now}`;
};

// 普通登录
const login = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      const params = {
        phone: data.form.phone,
        password: data.form.password,
        role: data.form.role,
        code: data.form.code,
        captchaKey: data.captchaKey
      };

      axios.post('/api/auth/login', params, {
        headers: {
          'Content-Type': 'application/json'
        }
      }).then((res) => {
        refreshCaptcha();
        if (res.code === '200') {
          sessionStorage.setItem('token', res.data.token);
          sessionStorage.setItem('userInfo', JSON.stringify(res.data.user));
          sessionStorage.setItem('userId', res.data.user.id);
          userStore.loginSuccess(res.data.token, res.data.user);
          ElMessage.success(res.message);
          router.push('/healthKnowledge');
        } else {
          ElMessage.error(res.message);
          refreshCaptcha();
        }
      }).catch((error) => {
        refreshCaptcha();
      });
    } else {
      refreshCaptcha();
    }
  });
};

// 验证身份用于注册
const verifyForRegister = () => {
  registerFormRef.value.validate((valid) => {
    if (valid) {
      const params = {
        phone: registerForm.phone,
        password: registerForm.password,
        code: registerForm.code,
        captchaKey: registerCaptchaKey.value
      };

      axios.post('/api/auth/login', params, {
        headers: {
          'Content-Type': 'application/json'
        }
      }).then((res) => {
        refreshRegisterCaptcha();
        if (res.code === '200') {
          // 验证成功，跳转到UserCenter并传递手机号
          toUserCenter(registerForm.phone ,registerForm.password);
          userStore.loginSuccess(res.data.token, res.data.user);
          data.faceRegisterVisible = false;
          ElMessage.success('身份验证成功，正在跳转至人脸注册页面');
        } else {
          ElMessage.error(res.message);
          refreshRegisterCaptcha();
        }
      }).catch((error) => {
        refreshRegisterCaptcha();
      });
    } else {
      refreshRegisterCaptcha();
    }
  });
};

// 跳转到注册页面
const toRegister = () => {
  router.push('/register');
}

// 跳转到百度云人脸识别仓库
const toUserCenter = (phone ,password) => {
  // 使用query参数传递手机号
  router.push({
    path: '/faceRegister',
    query: { phone: phone , password:password}
  });
};

const videoRef = ref(null);
const canvasRef = ref(null);

// 检查用户是否已注册人脸
const checkFaceRegistrationStatus = async (phone) => {
  try {
    if (!phone) {
      return false;
    }

    const response = await axios.get('/api/face/isFace', {
      params: { phone: phone }
    });

    console.log('人脸注册状态查询结果：', response);
    return response.code === '200';
  } catch (error) {
    console.error('检查人脸注册状态失败:', error);
    return false;
  }
};

// 显示人脸识别登录对话框
const showFaceLoginDialog = async () => {
  // 首先检查当前输入的手机号是否已注册人脸
  if (data.form.phone) {
    const hasFace = await checkFaceRegistrationStatus(data.form.phone);
    if (!hasFace) {
      ElMessage.warning('该手机号尚未注册人脸，请先进行人脸注册');
      return;
    }
  } else {
    ElMessage.warning('请先输入手机号');
    return;
  }

  data.faceLoginVisible = true;
  try {
    data.stream = await navigator.mediaDevices.getUserMedia({ video: true });
    if (videoRef.value) {
      videoRef.value.srcObject = data.stream;
    }
  } catch (error) {
    ElMessage.error('无法访问摄像头，请确保已授予权限');
    data.faceLoginVisible = false;
  }
};

// 显示人脸注册验证对话框
const showFaceRegisterDialog = async () => {
  // 如果已经输入了手机号，先检查是否已注册人脸
  if (data.form.phone) {
    const hasFace = await checkFaceRegistrationStatus(data.form.phone);
    if (hasFace) {
      ElMessage.info('该手机号已注册人脸，可以直接使用人脸识别登录');
      return;
    }
    // 如果未注册，预填手机号
    registerForm.phone = data.form.phone;
  } else {
    // 重置表单数据
    registerForm.phone = '';
  }

  registerForm.password = '';
  registerForm.code = '';
  refreshRegisterCaptcha();
  data.faceRegisterVisible = true;
};

// 开始人脸识别
const startFaceLogin = async () => {
  if (data.isRecognizing) return;
  data.isRecognizing = true;

  try {
    const canvas = canvasRef.value;
    const video = videoRef.value;
    const context = canvas.getContext('2d');

    // 设置canvas尺寸
    canvas.width = video.videoWidth;
    canvas.height = video.videoHeight;

    // 捕获当前帧
    context.drawImage(video, 0, 0, canvas.width, canvas.height);
    const imageData = canvas.toDataURL('image/jpeg');

    // 调用后端人脸识别接口
    const response = await axios.post('/api/face/login', {
      image: imageData
    });

    if (response.code === '200') {
      sessionStorage.setItem('token', response.data.token);
      sessionStorage.setItem('userInfo', JSON.stringify(response.data.user));
      userStore.loginSuccess(response.data.token, response.data.user);
      sessionStorage.setItem('userId', response.data.user.id);
      ElMessage.success('人脸识别登录成功');
      data.faceLoginVisible = false;
      router.push('/healthKnowledge');
    } else {
      ElMessage.error(response.message || '人脸识别失败');
    }
  } catch (error) {
    ElMessage.error('人脸识别过程出错');
  } finally {
    data.isRecognizing = false;
  }
};

// 组件卸载时清理摄像头资源
onUnmounted(() => {
  if (data.stream) {
    data.stream.getTracks().forEach(track => track.stop());
  }
});

onMounted(refreshCaptcha);
</script>

<style scoped>
.login-container {
  height: 100vh;
  width: 100vw; /* 确保宽度占满整个视口 */
  display: flex;
  justify-content: center;
  align-items: center;
  background-image: url('@/assets/login_bj.png');
  background-size: cover; /* 确保背景图片覆盖整个容器 */
  background-position: center; /* 确保背景图片居中 */
  position: relative;
  overflow: hidden;
}

.background-overlay {
  position: absolute;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.2);
}

.login-box {
  width: 100%;
  max-width: 320px;
  padding: 0 10px;
  z-index: 1;
  animation: slideIn 1.5s ease forwards; /* 添加动画效果 */
  opacity: 0; /* 初始时透明 */
  transform: translateX(100%); /* 初始位置在屏幕外 */
}
/* 定义动画关键帧 */
@keyframes slideIn {
  0% {
    opacity: 0;
    transform: translateY(-100%); /* 从上侧滑入 */
  }
  100% {
    opacity: 1;
    transform: translateX(0); /* 最终位置在屏幕中央 */
  }
}

.form-wrapper {
  background: rgba(255, 255, 255, 0.55);
  padding: 5px 10px;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);

}

.form-title {
  text-align: center;
  color: #4895e3;
  font-size: 24px;
  margin-bottom: 30px;
  font-weight: 600;
  letter-spacing: 1px;
}

.custom-input {
  margin-bottom: 20px;
  transition: all 0.3s ease;

  :deep(.el-input__wrapper) {
    background: #f8f9fa;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
    padding: 12px 16px;

    &.is-focus {
      box-shadow: 0 0 0 2px rgba(66, 153, 225, 0.2) !important;
    }
  }

  .input-icon {
    color: #a0aec0;
    font-size: 18px;
    margin-right: 8px;
  }
}

.role-select {
  width: 100%;

  :deep(.el-input__wrapper) {
    background: #f8f9fa;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
  }
}

.submit-btn {
  width: 100%;
  margin-top: 20px;
  height: 48px;
  font-size: 16px;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #c4ec98 0%, #6ff342 100%);
  border: none;
  border-radius: 8px;
  transition: all 0.3s ease;

  &:hover {
    opacity: 0.9;
    transform: translateY(-1px);
  }
}

.register-link {
  text-align: center;
  margin-top: 20px;
  color: #718096;
  font-size: 14px;

  .link-text {
    margin-left: 6px;
    font-weight: 500;
  }
}

@media (max-width: 768px) {
  .login-container {
    padding: 20px 16px;
    min-height: calc(100vh - 80px);
  }
  
  .login-box {
    width: 100%;
    max-width: 100%;
    padding: 0;
    margin: 0;
  }

  .form-wrapper {
    padding: 24px 16px;
  }

  .form-title {
    font-size: 22px;
    margin-bottom: 24px;
  }
  
  .custom-input {
    :deep(.el-input__wrapper) {
      padding: 12px 14px;
    }
  }
  
  .submit-btn {
    width: 100%;
    padding: 14px;
    font-size: 16px;
  }
  
  .captcha-wrapper {
    flex-direction: column;
    gap: 12px;
  }
  
  .captcha-img {
    width: 100%;
    height: 44px;
    object-fit: cover;
  }
}

@media (max-width: 480px) {
  .login-container {
    padding: 16px 12px;
  }
  
  .form-wrapper {
    padding: 20px 12px;
  }
  
  .form-title {
    font-size: 20px;
    margin-bottom: 20px;
  }
  
  .custom-input {
    :deep(.el-input__wrapper) {
      padding: 10px 12px;
      font-size: 14px;
    }
  }
  
  .submit-btn {
    padding: 12px;
    font-size: 15px;
  }
}
/*验证码样式*/
.captcha-wrapper {
  display: flex;
  gap: 10px;
}

.captcha-input {
  flex: 1;
}

.captcha-img {
  height: 40px;
  cursor: pointer;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
}
/* 人脸识别相关样式 */
.face-login-btn {
  width: 100%;
  margin: 10px 0px 0px;
  border-radius: 12px;
  background: linear-gradient(45deg, #89f7fe, #66a6ff);
  border: none;
  font-weight: bold;
  transition: transform 0.2s;
}

.face-login-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(10, 163, 227, 0.4);
}

.face-login-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}

.face-video {
  width: 100%;
  max-width: 320px;
  border-radius: 8px;
  background: #000;
}

.face-tips {
  color: #666;
  font-size: 14px;
  text-align: center;
}
.face-register-btn {
  width: 100%;
  margin: 10px 0px 0px;
  border-radius: 12px;
  background: linear-gradient(45deg, #ff9a9e, #fad0c4);
  border: none;
  font-weight: bold;
  transition: transform 0.2s;
}

.face-register-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(255, 154, 158, 0.4);
}
</style>


