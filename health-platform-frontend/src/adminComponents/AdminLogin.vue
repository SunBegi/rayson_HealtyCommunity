<template>
  <div class="login-container">
    <!-- 科技感背景动画 -->
    <div class="tech-background">
      <div class="grid-lines"></div>
      <div class="floating-particles">
        <div v-for="n in 50" :key="n" class="particle"
             :style="{
               left: Math.random() * 100 + '%',
               top: Math.random() * 100 + '%',
               animationDelay: Math.random() * 3 + 's',
               animationDuration: (3 + Math.random() * 4) + 's'
             }">
        </div>
      </div>
      <div class="circuit-lines">
        <div v-for="n in 8" :key="n" class="circuit-line"
             :style="{
               left: Math.random() * 100 + '%',
               animationDelay: Math.random() * 2 + 's'
             }">
        </div>
      </div>
    </div>

    <div class="login-card">
      <!-- 科技感头部 -->
      <div class="login-header">
        <div class="tech-logo">
          <div class="logo-ring">
            <div class="inner-ring"></div>
            <div class="pulse-ring"></div>
          </div>
          <div class="logo-text">
            <h1 class="title">智慧健康管理系统</h1>
            <p class="subtitle">ADMIN CONTROL CENTER</p>
          </div>
        </div>
        <div class="status-bar">
          <div class="status-item">
            <div class="status-dot online"></div>
            <span>系统在线</span>
          </div>
          <div class="status-item">
            <div class="status-dot secure"></div>
            <span>安全连接</span>
          </div>
        </div>
      </div>

      <!-- 登录方式选择 -->
      <div class="login-methods">
        <div class="method-tabs">
          <button
            class="method-tab"
            :class="{ active: loginMethod === 'password' }"
            @click="switchLoginMethod('password')"
          >
            <i class="fas fa-key"></i>
            <span>密码登录</span>
          </button>
          <button
            class="method-tab"
            :class="{ active: loginMethod === 'face' }"
            @click="switchLoginMethod('face')"
          >
            <i class="fas fa-user-shield"></i>
            <span>人脸识别</span>
          </button>
        </div>
      </div>

      <!-- 密码登录表单 -->
      <div v-show="loginMethod === 'password'" class="password-login">
        <el-form :model="form" class="login-form" @submit.prevent="handleLogin">
          <el-form-item>
            <div class="tech-input-group">
              <div class="input-border"></div>
              <el-icon class="input-icon"><User /></el-icon>
              <el-input
                  v-model="form.username"
                  placeholder="管理员账号"
                  class="tech-input"
                  @focus="handleInputFocus('username')"
                  @blur="handleInputBlur('username')"
              />
              <div class="input-glow"></div>
            </div>
          </el-form-item>

          <el-form-item>
            <div class="tech-input-group">
              <div class="input-border"></div>
              <el-icon class="input-icon"><Lock /></el-icon>
              <el-input
                  v-model="form.password"
                  placeholder="登录密码"
                  type="password"
                  class="tech-input"
                  @focus="handleInputFocus('password')"
                  @blur="handleInputBlur('password')"
              />
              <div class="input-glow"></div>
            </div>
          </el-form-item>

          <el-form-item>
            <button class="tech-login-btn" type="submit" :disabled="isLoading">
              <div class="btn-bg"></div>
              <div class="btn-content">
                <i v-if="!isLoading" class="fas fa-sign-in-alt"></i>
                <i v-else class="fas fa-spinner fa-spin"></i>
                <span>{{ isLoading ? '验证中...' : '安全登录' }}</span>
              </div>
              <div class="btn-glow"></div>
            </button>

          </el-form-item>
          <div class="forgot-password-link-wrapper">
            <el-link @click="showForgotPasswordDialog" class="forgot-password-link">
              <i class="fas fa-key"></i>
              忘记密码？
            </el-link>
          </div>
        </el-form>
      </div>

      <!-- 人脸识别登录 -->
      <div v-show="loginMethod === 'face'" class="face-login">
        <div class="face-scanner">
          <div class="scanner-frame">
            <video ref="videoRef" class="face-video" autoplay muted></video>
            <canvas ref="canvasRef" class="face-canvas" style="display: none;"></canvas>

            <!-- 扫描框 -->
            <div class="scan-overlay">
              <div class="scan-corners">
                <div class="corner top-left"></div>
                <div class="corner top-right"></div>
                <div class="corner bottom-left"></div>
                <div class="corner bottom-right"></div>
              </div>
              <div class="scan-line" :class="{ scanning: isScanning }"></div>
            </div>

            <!-- 状态提示 -->
            <div class="scan-status">
              <div class="status-icon" :class="scanStatus">
                <i v-if="scanStatus === 'ready'" class="fas fa-user-check"></i>
                <i v-else-if="scanStatus === 'scanning'" class="fas fa-spinner fa-spin"></i>
                <i v-else-if="scanStatus === 'success'" class="fas fa-check-circle"></i>
                <i v-else-if="scanStatus === 'error'" class="fas fa-exclamation-triangle"></i>
              </div>
              <p class="status-text">{{ getStatusText() }}</p>
            </div>
          </div>

          <div class="face-controls">
            <button
              class="face-btn start-scan"
              @click="startFaceLogin"
              :disabled="!isCameraReady || isScanning"
            >
              <i class="fas fa-play"></i>
              <span>开始识别</span>
            </button>
            <button
              class="face-btn activate-camera"
              @click="activateCamera"
              v-if="!isCameraReady"
            >
              <i class="fas fa-camera"></i>
              <span>激活摄像头</span>
            </button>
          </div>
        </div>
      </div>

      <!-- 底部链接 - 只在密码登录时显示 -->
      <div class="login-footer" v-if="loginMethod === 'password'">
        <div class="footer-links">
          <router-link to="/admin/register" class="tech-link">
            <i class="fas fa-user-plus"></i>
            <span>注册账号</span>
          </router-link>
          <button class="tech-link" @click="showFaceRegisterDialog">
            <i class="fas fa-user-cog"></i>
            <span>人脸注册</span>
          </button>
        </div>
      </div>
    </div>

    <!-- 忘记密码对话框 -->
    <el-dialog
        v-model="forgotPasswordVisible"
        title="忘记密码"
        width="500px"
        :close-on-click-modal="false"
        class="forgot-password-dialog"
    >
      <div class="forgot-password-content">
        <div class="forgot-password-tips">
          <i class="fas fa-shield-alt"></i>
          <p>通过邮箱验证码重置密码</p>
        </div>
        <el-form :model="forgotPasswordForm" :rules="forgotPasswordRules" ref="forgotPasswordFormRef" label-width="100px">
          <el-form-item label="邮箱地址" prop="email">
            <el-input
              v-model="forgotPasswordForm.email"
              placeholder="请输入已绑定的邮箱地址"
            >
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="验证码" prop="code">
            <div style="display: flex; gap: 10px;">
              <el-input
                v-model="forgotPasswordForm.code"
                placeholder="请输入邮箱验证码"
                maxlength="6"
                style="flex: 1;"
              >
                <template #prefix>
                  <el-icon><Key /></el-icon>
                </template>
              </el-input>
              <el-button
                type="primary"
                @click="sendForgotPasswordCode"
                :disabled="forgotPasswordCodeCountdown > 0 || !forgotPasswordForm.email"
              >
                {{ forgotPasswordCodeCountdown > 0 ? `${forgotPasswordCodeCountdown}秒` : '获取验证码' }}
              </el-button>
            </div>
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input
              v-model="forgotPasswordForm.newPassword"
              type="password"
              placeholder="请输入新密码（至少6位）"
              show-password
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input
              v-model="forgotPasswordForm.confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
              show-password
              @keyup.enter="handleForgotPassword"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="closeForgotPasswordDialog">取消</el-button>
        <el-button type="primary" @click="handleForgotPassword" :loading="forgotPasswordLoading">重置密码</el-button>
      </template>
    </el-dialog>

    <!-- 人脸注册对话框 -->
    <el-dialog
        v-model="faceRegisterVisible"
        title="管理员人脸注册"
        width="500px"
        :close-on-click-modal="false"
        class="face-register-dialog"
    >
      <div class="face-register-content">
        <div class="register-tips">
          <i class="fas fa-shield-alt"></i>
          <p>请先使用账号密码登录，然后在个人设置中进行人脸注册</p>
        </div>
        <div class="register-steps">
          <div class="step">
            <div class="step-number">1</div>
            <span>账号密码登录</span>
          </div>
          <div class="step">
            <div class="step-number">2</div>
            <span>进入个人设置</span>
          </div>
          <div class="step">
            <div class="step-number">3</div>
            <span>完成人脸注册</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="faceRegisterVisible = false">知道了</el-button>
        <el-button type="primary" @click="switchToPasswordLogin">去登录</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import { User, Lock, Message, Key } from '@element-plus/icons-vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import gsap from 'gsap';
import axios from "@/utils/axios.js";
import {adminApi} from "@/utils/adminAxios.js";

// 增加登录计数函数
const incrementLoginCount = (adminId) => {
  try {
    // 获取当前日期（用于判断今日登录）
    const today = new Date().toISOString().split('T')[0]; // YYYY-MM-DD格式
    
    // 获取总登录次数
    const totalLoginKey = `admin_login_count_${adminId}`;
    const totalLoginCount = parseInt(localStorage.getItem(totalLoginKey) || '0', 10);
    localStorage.setItem(totalLoginKey, (totalLoginCount + 1).toString());
    
    // 获取今日登录次数
    const todayLoginKey = `admin_today_login_${adminId}_${today}`;
    const todayLoginCount = parseInt(localStorage.getItem(todayLoginKey) || '0', 10);
    localStorage.setItem(todayLoginKey, (todayLoginCount + 1).toString());
    
    console.log(`登录计数已更新 - 总登录: ${totalLoginCount + 1}, 今日登录: ${todayLoginCount + 1}`);
  } catch (error) {
    console.error('更新登录计数失败:', error);
  }
};


const router = useRouter();

// 表单数据
const form = ref({
  username: '',
  password: ''
});

// 登录状态
const isLoading = ref(false);
const loginMethod = ref('password'); // 'password' | 'face'

// 人脸识别相关
const videoRef = ref(null);
const canvasRef = ref(null);
const isCameraReady = ref(false);
const isScanning = ref(false);
const scanStatus = ref('ready'); // 'ready' | 'scanning' | 'success' | 'error'
const stream = ref(null);
const faceRegisterVisible = ref(false);

// 忘记密码相关
const forgotPasswordVisible = ref(false);
const forgotPasswordForm = ref({
  email: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
});
const forgotPasswordRules = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少为6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== forgotPasswordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ]
};
const forgotPasswordFormRef = ref(null);
const forgotPasswordCodeCountdown = ref(0);
const forgotPasswordCodeTimer = ref(null);
const forgotPasswordLoading = ref(false);

// 检查管理员是否已注册人脸
const checkAdminFaceRegistrationStatus = async (phone) => {
  try {
    if (!phone) {
      return false;
    }

    const response = await axios.get('/api/face/isFace', {
      params: { phone: phone }
    });

    console.log('管理员人脸注册状态查询结果：', response);
    return response.code === '200';
  } catch (error) {
    console.error('检查管理员人脸注册状态失败:', error);
    return false;
  }
};

// 切换登录方式
const switchLoginMethod = async (method) => {
  if (method === 'face') {
    // 检查是否输入了手机号（管理员登录的username字段实际上是手机号）
    if (!form.value.username) {
      ElMessage.warning('请先输入手机号');
      return;
    }

    // 检查该手机号是否已注册人脸
    const hasFace = await checkAdminFaceRegistrationStatus(form.value.username);
    if (!hasFace) {
      ElMessage.warning('该管理员账号尚未注册人脸，请先使用账号密码登录后进行人脸注册');
      return;
    }
  }

  loginMethod.value = method;
  if (method === 'face' && !isCameraReady.value) {
    activateCamera();
  }
};

// 输入框焦点处理
const handleInputFocus = (field) => {
  const inputGroup = document.querySelector(`.tech-input-group:has(input[placeholder*="${field === 'username' ? '账号' : '密码'}"])`);
  if (inputGroup) {
    inputGroup.classList.add('focused');
  }
};

const handleInputBlur = (field) => {
  const inputGroup = document.querySelector(`.tech-input-group:has(input[placeholder*="${field === 'username' ? '账号' : '密码'}"])`);
  if (inputGroup) {
    inputGroup.classList.remove('focused');
  }
};

// 密码登录
const handleLogin = async () => {
  if (isLoading.value) return;
  if (!form.value.username || !form.value.password) {
    ElMessage.warning('请输入账号和密码');
    return;
  }

  isLoading.value = true;

  try {
    const params = {
      phone: form.value.username,
      password: form.value.password,
    };


    // 使用管理端专用API
    const response = await adminApi.login(params);

    console.log('登录响应结构:', response);
    console.log('登录响应数据:', response.data);

    // 登录接口使用原始axios，响应在 response.data 中
    const res = response.data;

    if(res.code === '200'){
      // 根据后端返回结构，token和admin信息在 res.data 中
      sessionStorage.setItem('adminToken', res.data.token);
      sessionStorage.setItem('adminInfo', JSON.stringify(res.data.admin));

      // 记录登录时间（用于计算在线时长）
      sessionStorage.setItem('adminLoginTime', new Date().toISOString());

      // 增加登录计数
      const adminId = res.data.admin?.id || res.data.admin?.phone || 'default';
      incrementLoginCount(adminId);

      console.log("token:", res.data.token)
      console.log("adminInfo:", res.data.admin)
      console.log("token:", res.token)
      console.log("adminInfo:", res.token)

      ElMessage.success('登录成功');
      router.push('/admin/home');
    } else {
      ElMessage.error(res.message || '登录失败');
    }
  } catch (error) {
 /*   console.error('管理员登录错误:', error);*/
    if (error.response) {
      // 服务器返回了错误响应
      const errorData = error.response.data;
      const errorMessage = errorData?.message || '登录失败，请检查账号密码';
      ElMessage.error(errorMessage);
    } else if (error.request) {
      // 请求发送了但没有收到响应
      ElMessage.error('网络连接失败，请检查网络');
    } else {
      // 其他错误
      ElMessage.error('登录失败，请重试');
    }
  } finally {
    // 无论成功还是失败，都要重置加载状态
    isLoading.value = false;
  }
};

// 激活摄像头
const activateCamera = async () => {
  try {
    stream.value = await navigator.mediaDevices.getUserMedia({
      video: {
        width: 640,
        height: 480,
        facingMode: 'user'
      }
    });

    if (videoRef.value) {
      videoRef.value.srcObject = stream.value;
      await nextTick();
      await videoRef.value.play();
      isCameraReady.value = true;
      scanStatus.value = 'ready';
      ElMessage.success('摄像头已激活');
    }
  } catch (error) {
    console.error('摄像头激活失败:', error);
    ElMessage.error('无法访问摄像头，请检查权限设置');
    scanStatus.value = 'error';
  }
};

// 开始人脸识别
const startFaceLogin = async () => {
  if (!isCameraReady.value || isScanning.value) return;

  // 再次确认手机号已注册人脸（管理员登录的username字段实际上是手机号）
  if (!form.value.username) {
    ElMessage.warning('请先输入手机号');
    return;
  }

  const hasFace = await checkAdminFaceRegistrationStatus(form.value.username);
  if (!hasFace) {
    ElMessage.error('该管理员账号尚未注册人脸，无法使用人脸识别登录');
    return;
  }

  isScanning.value = true;
  scanStatus.value = 'scanning';

  try {
    // 等待扫描动画
    await new Promise(resolve => setTimeout(resolve, 2000));

    const canvas = canvasRef.value;
    const video = videoRef.value;
    const context = canvas.getContext('2d');

    // 设置canvas尺寸
    canvas.width = video.videoWidth;
    canvas.height = video.videoHeight;

    // 捕获当前帧
    context.drawImage(video, 0, 0, canvas.width, canvas.height);
    const imageData = canvas.toDataURL('image/jpeg');

    // 调用后端管理员人脸识别接口
    const response = await axios.post('/api/admin/auth/faceLogin', {
      image: imageData
    });

    // 检查响应结构
    if (response.data && response.code === '200') {
      scanStatus.value = 'success';
      const responseData = response.data.data || response.data;
      sessionStorage.setItem('adminToken', responseData.token);
      sessionStorage.setItem('adminInfo', JSON.stringify(responseData.admin || responseData));

      // 记录登录时间（用于计算在线时长）
      sessionStorage.setItem('adminLoginTime', new Date().toISOString());

      // 增加登录计数
      const adminId = responseData.admin?.id || responseData.admin?.phone || 'default';
      incrementLoginCount(adminId);

      ElMessage.success('人脸识别登录成功');

      // 延迟跳转，显示成功状态
      setTimeout(() => {
        router.push('/admin/home');
      }, 1000);
    } else {
      const errorMsg = response.data?.message || response.data?.error || '人脸识别失败';
      throw new Error(errorMsg);
    }
  } catch (error) {
    console.error('人脸识别失败:', error);
    scanStatus.value = 'error';
    
    // 显示更详细的错误信息
    let errorMessage = '人脸识别失败，请重试';
    if (error.response && error.response.data) {
      errorMessage = error.response.data.message || error.response.data.error || errorMessage;
    } else if (error.message) {
      errorMessage = error.message;
    }
    
    ElMessage.error(errorMessage);

    // 3秒后重置状态
    setTimeout(() => {
      scanStatus.value = 'ready';
    }, 3000);
  } finally {
    isScanning.value = false;
  }
};

// 获取状态文本
const getStatusText = () => {
  switch (scanStatus.value) {
    case 'ready':
      return '请将面部对准摄像头';
    case 'scanning':
      return '正在识别中...';
    case 'success':
      return '识别成功！';
    case 'error':
      return '识别失败，请重试';
    default:
      return '准备就绪';
  }
};

// 显示人脸注册对话框
const showFaceRegisterDialog = () => {
  faceRegisterVisible.value = true;
};

// 切换到密码登录
const switchToPasswordLogin = () => {
  faceRegisterVisible.value = false;
  loginMethod.value = 'password';
};

// 显示忘记密码对话框
const showForgotPasswordDialog = () => {
  forgotPasswordVisible.value = true;
  forgotPasswordForm.value = {
    email: '',
    code: '',
    newPassword: '',
    confirmPassword: ''
  };
};

// 关闭忘记密码对话框
const closeForgotPasswordDialog = () => {
  forgotPasswordVisible.value = false;
  forgotPasswordForm.value = {
    email: '',
    code: '',
    newPassword: '',
    confirmPassword: ''
  };
  if (forgotPasswordCodeTimer.value) {
    clearInterval(forgotPasswordCodeTimer.value);
    forgotPasswordCodeTimer.value = null;
  }
  forgotPasswordCodeCountdown.value = 0;
};

// 发送忘记密码验证码
const sendForgotPasswordCode = async () => {
  if (!forgotPasswordForm.value.email) {
    ElMessage.warning('请输入邮箱地址');
    return;
  }

  const emailRegex = /^[A-Za-z0-9+_.-]+@(.+)$/;
  if (!emailRegex.test(forgotPasswordForm.value.email)) {
    ElMessage.error('请输入正确的邮箱格式');
    return;
  }

  try {
    const response = await axios.post('/api/admin/auth/sendEmailCode', {
      email: forgotPasswordForm.value.email
    });

    if (response.code === '200' || (response.data && response.data.code === '200')) {
      ElMessage.success('验证码已发送到您的邮箱，请查收');
      // 开始倒计时
      forgotPasswordCodeCountdown.value = 120;
      forgotPasswordCodeTimer.value = setInterval(() => {
        forgotPasswordCodeCountdown.value--;
        if (forgotPasswordCodeCountdown.value <= 0) {
          clearInterval(forgotPasswordCodeTimer.value);
          forgotPasswordCodeTimer.value = null;
        }
      }, 1000);
    } else {
      ElMessage.error(response.message || response.data?.message || '发送验证码失败');
    }
  } catch (error) {
    console.error('发送邮箱验证码失败:', error);
    ElMessage.error(error.response?.data?.message || '发送验证码失败，请稍后重试');
  }
};

// 处理忘记密码（通过邮箱验证重置）
const handleForgotPassword = async () => {
  if (!forgotPasswordFormRef.value) return;

  try {
    await forgotPasswordFormRef.value.validate();
    forgotPasswordLoading.value = true;

    const response = await axios.post('/api/admin/auth/resetPasswordByEmail', {
      email: forgotPasswordForm.value.email,
      code: forgotPasswordForm.value.code,
      newPassword: forgotPasswordForm.value.newPassword
    }, {
      headers: { 'Content-Type': 'application/json' }
    });

    if (response.code === '200' || (response.data && response.data.code === '200')) {
      ElMessage.success(response.message || response.data?.message || '密码重置成功');
      closeForgotPasswordDialog();
      // 延迟一下，让用户看到成功提示
      setTimeout(() => {
        ElMessage.info('请使用新密码登录');
      }, 1000);
    } else {
      ElMessage.error(response.message || response.data?.message || '密码重置失败');
    }
  } catch (error) {
    console.error('通过邮箱重置密码失败:', error);
    ElMessage.error(error.response?.data?.message || '密码重置失败，请稍后重试');
  } finally {
    forgotPasswordLoading.value = false;
  }
};

// 页面加载动画
onMounted(() => {
  // 初始化动画
  gsap.set('.login-card', { opacity: 0, y: 50, scale: 0.9 });
  gsap.set('.particle', { opacity: 0 });
  gsap.set('.circuit-line', { scaleY: 0 });

  // 登录卡片动画
  gsap.to('.login-card', {
    duration: 1,
    opacity: 1,
    y: 0,
    scale: 1,
    ease: 'power3.out',
    delay: 0.2
  });

  // 粒子动画
  gsap.to('.particle', {
    duration: 0.5,
    opacity: 1,
    stagger: 0.02,
    delay: 0.5
  });

  // 电路线动画
  gsap.to('.circuit-line', {
    duration: 1,
    scaleY: 1,
    stagger: 0.1,
    delay: 0.8
  });
});

// 清理资源
onUnmounted(() => {
  if (stream.value) {
    stream.value.getTracks().forEach(track => track.stop());
  }
  if (forgotPasswordCodeTimer.value) {
    clearInterval(forgotPasswordCodeTimer.value);
  }
});
</script>

<style scoped lang="scss">
@import url('https://fonts.googleapis.com/css2?family=Orbitron:wght@400;500;700;900&family=Inter:wght@300;400;500;600;700&display=swap');

.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: url('@/assets/picture/admin/adminLogin_Bj.png') no-repeat center center;
  background-size: cover;
  padding: 20px;
  position: relative;
  overflow: hidden;
}

/* 超级科技感背景效果 */
.tech-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.grid-lines {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image:
    linear-gradient(rgba(0, 255, 255, 0.15) 1px, transparent 1px),
    linear-gradient(90deg, rgba(0, 255, 255, 0.15) 1px, transparent 1px);
  background-size: 30px 30px;
  animation: grid-matrix 20s linear infinite;
}

.floating-particles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.particle {
  position: absolute;
  width: 3px;
  height: 3px;
  background: #00ffff;
  border-radius: 50%;
  animation: particle-matrix linear infinite;
  box-shadow:
    0 0 10px #00ffff,
    0 0 20px #00ffff,
    0 0 30px #00ffff;
}

.circuit-lines {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.circuit-line {
  position: absolute;
  width: 2px;
  height: 100%;
  background: linear-gradient(to bottom,
    transparent,
    #00ffff,
    #00ff88,
    #00ffff,
    transparent);
  animation: circuit-pulse 3s ease-in-out infinite;
  transform-origin: top;
  box-shadow: 0 0 10px #00ffff;
}

.login-card {
  width: 400px;
  min-height: 420px;
  max-height: 550px;
  background: linear-gradient(135deg,
    rgba(255, 255, 255, 0.95),
    rgba(240, 248, 255, 0.95));
  border: 2px solid #00ffff;
  border-radius: 20px;
  box-shadow:
    0 0 30px rgba(0, 255, 255, 0.5),
    0 0 60px rgba(0, 255, 255, 0.3),
    inset 0 0 30px rgba(0, 255, 255, 0.1);
  padding: 30px;
  position: relative;
  z-index: 1;
  backdrop-filter: blur(15px);
  display: flex;
  flex-direction: column;
  justify-content: flex-start;
  animation: card-glow 3s ease-in-out infinite alternate;
  overflow: hidden;
}

/* 超炫科技头部设计 */
.login-header {
  text-align: center;
  margin-bottom: 15px;
}

.tech-logo {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 10px;
}

.logo-ring {
  position: relative;
  width: 70px;
  height: 70px;
  margin-bottom: 5px;
}

.inner-ring {
  width: 100%;
  height: 100%;
  border: 3px solid #16a34a;
  border-radius: 50%;
  position: relative;
  animation: ring-spin 4s linear infinite;
  box-shadow:
      0 0 20px rgba(22, 163, 74, 0.3),
      inset 0 0 20px rgba(22, 163, 74, 0.1);
}

.inner-ring::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 70%;
  height: 70%;
  border: 2px solid #22c55e;
  border-radius: 50%;
  animation: ring-spin 3s linear infinite reverse;
  box-shadow: 0 0 15px rgba(34, 197, 94, 0.3);
}

.inner-ring::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 40%;
  height: 40%;
  background: radial-gradient(circle, #16a34a, transparent);
  border-radius: 50%;
  animation: core-pulse 2s ease-in-out infinite;
}

.pulse-ring {
  position: absolute;
  top: -10px;
  left: -10px;
  width: calc(100% + 20px);
  height: calc(100% + 20px);
  border: 1px solid rgba(22, 163, 74, 0.3);
  border-radius: 50%;
  animation: pulse-wave 2s ease-in-out infinite;
}

.logo-text {
  text-align: center;
}

.title {
  font-family: 'Orbitron', monospace;
  font-size: 20px;
  font-weight: 700;
  color: #16a34a;
  margin: 0 0 8px 0;
  text-shadow: 0 0 5px rgba(22, 163, 74, 0.3);
  letter-spacing: 1px;
  animation: text-glow 2s ease-in-out infinite alternate;
}

.subtitle {
  font-family: 'Inter', sans-serif;
  font-size: 12px;
  color: #22c55e;
  font-weight: 500;
  letter-spacing: 3px;
  text-transform: uppercase;
  margin: 0;
  text-shadow: 0 0 10px rgba(34, 197, 94, 0.3);
  animation: subtitle-flicker 3s ease-in-out infinite;
}

.status-bar {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 15px;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 11px;
  color: #22c55e;
  text-shadow: 0 0 5px rgba(34, 197, 94, 0.3);
  animation: status-pulse 2s ease-in-out infinite;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  animation: status-pulse 1.5s ease-in-out infinite;
}

.status-dot.online {
  background: #00ff00;
  box-shadow:
    0 0 10px #00ff00,
    0 0 20px #00ff00;
}

.status-dot.secure {
  background: #00ffff;
  box-shadow:
    0 0 10px #00ffff,
    0 0 20px #00ffff;
}

/* 超炫登录方式选择 */
.login-methods {
  margin-bottom: 15px;
}

.method-tabs {
  display: flex;
  background: rgba(240, 248, 255, 0.8);
  border-radius: 12px;
  padding: 4px;
  border: 2px solid #0066cc;
  box-shadow: 0 0 10px rgba(0, 102, 204, 0.2);
}

.method-tab {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 10px 8px;
  background: transparent;
  border: none;
  border-radius: 8px;
  color: #666666;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 11px;
}

.method-tab i {
  font-size: 16px;
  margin-bottom: 2px;
}

.method-tab.active {
  background: linear-gradient(135deg, #0066cc, #0088ff);
  color: #ffffff;
  box-shadow: 0 0 10px rgba(0, 102, 204, 0.3);
}

.method-tab:hover:not(.active) {
  background: rgba(0, 102, 204, 0.1);
  color: #0066cc;
}

/* 超炫表单样式 - 居中对齐 */
.login-form {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.input-group {
  position: relative;

  width: 100%;
  max-width: 300px;
}

.input-icon {
  position: absolute;
  left: 15px;
  top: 50%;
  transform: translateY(-50%);
  color: #0066cc;
  font-size: 16px;
  z-index: 1;
  transition: all 0.3s;
}

.input-field {
  width: 100%;

  border: 2px solid #00ffff;
  border-radius: 10px;
  font-size: 14px;
  color: #ffffff;
  background: linear-gradient(135deg, rgba(0, 20, 40, 0.8), rgba(0, 30, 60, 0.8));
  transition: all 0.3s;
  backdrop-filter: blur(10px);
  box-shadow:
    0 0 15px rgba(0, 255, 255, 0.3),
    inset 0 0 15px rgba(0, 255, 255, 0.1);
  text-align: center;
}

.input-field::placeholder {
  color: rgba(0, 255, 255, 0.6);
  text-align: center;
}

.input-field:focus {
  outline: none;
  border-color: #00ff88;
  box-shadow:
    0 0 25px rgba(0, 255, 255, 0.6),
    0 0 35px rgba(0, 255, 136, 0.4),
    inset 0 0 20px rgba(0, 255, 255, 0.2);
  background: linear-gradient(135deg, rgba(0, 30, 60, 0.9), rgba(0, 40, 80, 0.9));
  animation: input-glow 0.3s ease-in-out;
}

.input-field:focus + .input-icon {
  color: #00ff88;
  text-shadow: 0 0 15px #00ff88;
  animation: icon-pulse 0.3s ease-in-out;
}

.login-button {
  width: 100%;
  max-width: 300px;
  height: 30px;
  border-radius: 12px;
  background: linear-gradient(135deg, #00ffff, #00ff88);
  color: #001122;
  font-size: 16px;
  font-weight: 700;
  border: none;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow:
    0 0 20px rgba(0, 255, 255, 0.5),
    0 5px 15px rgba(0, 255, 255, 0.3);

  text-transform: uppercase;
  letter-spacing: 1px;
}

.login-button:hover {
  transform: translateY(-3px);
  box-shadow:
    0 0 30px rgba(0, 255, 255, 0.7),
    0 8px 25px rgba(0, 255, 255, 0.4);
  background: linear-gradient(135deg, #00ff88, #00ffff);
  animation: button-pulse 0.3s ease-in-out;
}

.login-button:active {
  transform: translateY(-1px);
  box-shadow:
    0 0 25px rgba(0, 255, 255, 0.6),
    0 3px 15px rgba(0, 255, 255, 0.3);
}

.login-footer {
  text-align: center;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid rgba(0, 102, 204, 0.1);
}

.forgot-password-link-wrapper {
  text-align: right;
  margin-top: 10px;
}

.forgot-password-link {
  color: #3b82f6;
  text-decoration: none;
  font-size: 13px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  transition: all 0.3s ease;
}

.forgot-password-link:hover {
  color: #2563eb;
  text-decoration: underline;
}

.forgot-password-link i {
  font-size: 12px;
}

.footer-links {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 15px;
  flex-wrap: wrap;
}

.tech-link {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #00ffff;
  text-decoration: none;
  font-size: 12px;
  background: none;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
  padding: 8px 12px;
  border-radius: 6px;
  border: 1px solid rgba(0, 255, 255, 0.3);
  background: linear-gradient(135deg, rgba(0, 255, 255, 0.1), rgba(0, 255, 136, 0.05));
  text-shadow: 0 0 5px #00ffff;
}

.tech-link:hover {
  color: #00ff88;
  text-shadow: 0 0 10px #00ff88;
  border-color: rgba(0, 255, 136, 0.5);
  background: linear-gradient(135deg, rgba(0, 255, 136, 0.2), rgba(0, 255, 255, 0.1));
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(0, 255, 255, 0.3);
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 480px) {
  .login-card {
    padding: 30px 20px;
  }

  .title {
    font-size: 24px;
  }

  .input-field {
    padding: 14px 14px 14px 45px;
  }
}

/* 新增科技感样式 */
.tech-input-group {
  position: relative;

}

.input-border {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border: 1px solid rgba(0, 255, 255, 0.3);
  border-radius: 12px;
  transition: all 0.3s ease;
  pointer-events: none;
}

.tech-input-group.focused .input-border {
  border-color: #00ffff;
  box-shadow: 0 0 15px rgba(0, 255, 255, 0.3);
}

.tech-input {
  width: 100%;
  background: rgba(255, 255, 255, 0.9);
  border: none;
  border-radius: 12px;
  padding: 15px 15px 15px 45px;
  color: #333333;
  font-size: 14px;
  font-family: 'Inter', sans-serif;
  transition: all 0.3s ease;
}

.tech-input:focus {
  outline: none;
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 0 10px rgba(0, 255, 255, 0.3);
}

.tech-input::placeholder {
  color: rgba(102, 102, 102, 0.7);
  font-size: 13px;
}

.input-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border-radius: 12px;
  background: linear-gradient(45deg, transparent, rgba(0, 255, 255, 0.1), transparent);
  opacity: 0;
  transition: opacity 0.3s ease;
  pointer-events: none;
}

.tech-input-group.focused .input-glow {
  opacity: 1;
}

.tech-login-btn {
  position: relative;
  width: 100%;
  height: 45px;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  border: 1px solid #16a34a;
  border-radius: 12px;
  color: #ffffff;
  font-family: 'Inter', sans-serif;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.3s ease;
  text-transform: uppercase;
  letter-spacing: 1px;
  box-shadow: 0 4px 12px rgba(22, 163, 74, 0.3);
}

.tech-login-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-bg {
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.tech-login-btn:hover:not(:disabled) .btn-bg {
  left: 100%;
}

.btn-content {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  height: 100%;
}

.btn-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border-radius: 12px;
  background: rgba(0, 255, 255, 0.1);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.tech-login-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #15803d 0%, #16a34a 100%);
  box-shadow: 0 6px 20px rgba(22, 163, 74, 0.4);
  transform: translateY(-2px);
}

.tech-login-btn:hover:not(:disabled) .btn-glow {
  opacity: 1;
}

/* 人脸识别样式 */
.face-login {
  margin-bottom: 15px;
  width: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.face-scanner {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
  width: 100%;
  max-width: 320px;
}

.scanner-frame {
  position: relative;
  width: 100%;
  max-width: 280px;
  height: 210px;
  border: 2px solid rgba(59, 130, 246, 0.3);
  border-radius: 16px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.1);
}

.face-video {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.scan-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.scan-corners {
  position: absolute;
  top: 20px;
  left: 20px;
  right: 20px;
  bottom: 20px;
}

.corner {
  position: absolute;
  width: 20px;
  height: 20px;
  border: 2px solid #3b82f6;
}

.corner.top-left {
  top: 0;
  left: 0;
  border-right: none;
  border-bottom: none;
}

.corner.top-right {
  top: 0;
  right: 0;
  border-left: none;
  border-bottom: none;
}

.corner.bottom-left {
  bottom: 0;
  left: 0;
  border-right: none;
  border-top: none;
}

.corner.bottom-right {
  bottom: 0;
  right: 0;
  border-left: none;
  border-top: none;
}

.scan-line {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, #3b82f6, transparent);
  animation: scan-move 2s ease-in-out infinite;
}

.scan-line.scanning {
  animation-duration: 1s;
}

.scan-status {
  position: absolute;
  bottom: 8px;
  left: 50%;
  transform: translateX(-50%);
  text-align: center;
  background: rgba(0, 0, 0, 0.6);
  padding: 6px 12px;
  border-radius: 8px;
  backdrop-filter: blur(10px);
  z-index: 10;
}

.status-icon {
  font-size: 20px;
  margin-bottom: 4px;
}

.status-icon.ready {
  color: #60a5fa;
}

.status-icon.scanning {
  color: #fbbf24;
}

.status-icon.success {
  color: #34d399;
}

.status-icon.error {
  color: #f87171;
}

.status-text {
  font-size: 11px;
  margin: 0;
  font-family: 'Inter', sans-serif;
  color: #ffffff;
  font-weight: 500;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
  white-space: nowrap;
}

.face-controls {
  display: flex;
  justify-content: center;
  gap: 12px;
  width: 100%;
  max-width: 280px;
  flex-wrap: wrap;
}

.face-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 10px 18px;
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
  border: 1px solid #3b82f6;
  border-radius: 8px;
  color: #ffffff;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.2);
  min-width: 120px;
  white-space: nowrap;
}

.face-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.face-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
  transform: translateY(-1px);
}

.footer-links {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.tech-link {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #3b82f6;
  text-decoration: none;
  font-size: 12px;
  background: none;
  border: none;
  cursor: pointer;
  transition: all 0.3s ease;
  padding: 6px 12px;
  border-radius: 6px;
  border: 1px solid rgba(59, 130, 246, 0.2);
  white-space: nowrap;
}

.tech-link:hover {
  color: #ffffff;
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
  border-color: #3b82f6;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.2);
}

@keyframes scan-move {
  0% { top: 0; }
  50% { top: calc(100% - 2px); }
  100% { top: 0; }
}

/* 超炫科技动画效果 */
@keyframes card-glow {
  0%, 100% {
    box-shadow:
        0 0 30px rgba(22, 163, 74, 0.3),
        0 0 60px rgba(22, 163, 74, 0.2),
        inset 0 0 30px rgba(22, 163, 74, 0.1);
  }
  50% {
    box-shadow:
        0 0 40px rgba(34, 197, 94, 0.4),
        0 0 80px rgba(22, 163, 74, 0.3),
        inset 0 0 40px rgba(34, 197, 94, 0.15);
  }
}

@keyframes ring-spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

@keyframes core-pulse {
  0%, 100% {
    opacity: 0.8;
    transform: translate(-50%, -50%) scale(1);
  }
  50% {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1.2);
  }
}

@keyframes pulse-wave {
  0%, 100% {
    transform: scale(1);
    opacity: 0.3;
  }
  50% {
    transform: scale(1.2);
    opacity: 0.1;
  }
}

@keyframes text-glow {
  0%, 100% {
    text-shadow:
      0 0 10px rgba(22, 163, 74, 0.3),
      0 0 20px rgba(22, 163, 74, 0.2),
      0 0 30px rgba(22, 163, 74, 0.1);
  }
  50% {
    text-shadow:
      0 0 15px rgba(34, 197, 94, 0.4),
      0 0 30px rgba(22, 163, 74, 0.3),
      0 0 45px rgba(34, 197, 94, 0.2),
      0 0 60px rgba(22, 163, 74, 0.1);
  }
}

@keyframes subtitle-flicker {
  0%, 100% {
    opacity: 1;
    text-shadow: 0 0 10px rgba(34, 197, 94, 0.3);
  }
  50% {
    opacity: 0.8;
    text-shadow: 0 0 15px rgba(34, 197, 94, 0.4);
  }
}

@keyframes status-pulse {
  0%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  50% {
    opacity: 0.7;
    transform: scale(1.3);
  }
}

@keyframes grid-matrix {
  0% {
    transform: translate(0, 0);
  }
  100% {
    transform: translate(30px, 30px);
  }
}

@keyframes particle-matrix {
  0% {
    transform: translateY(100vh) translateX(0) rotate(0deg);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(-100px) translateX(100px) rotate(360deg);
    opacity: 0;
  }
}

@keyframes circuit-pulse {
  0%, 100% {
    opacity: 0.3;
    transform: scaleY(1);
    filter: hue-rotate(0deg);
  }
  50% {
    opacity: 1;
    transform: scaleY(1.5);
    filter: hue-rotate(90deg);
  }
}

@keyframes input-glow {
  0% {
    box-shadow:
      0 0 15px rgba(0, 255, 255, 0.3),
      inset 0 0 15px rgba(0, 255, 255, 0.1);
  }
  100% {
    box-shadow:
      0 0 25px rgba(0, 255, 255, 0.6),
      0 0 35px rgba(0, 255, 136, 0.4),
      inset 0 0 20px rgba(0, 255, 255, 0.2);
  }
}

@keyframes icon-pulse {
  0% {
    transform: translateY(-50%) scale(1);
  }
  100% {
    transform: translateY(-50%) scale(1.2);
  }
}

@keyframes button-pulse {
  0% {
    transform: translateY(-3px) scale(1);
  }
  50% {
    transform: translateY(-3px) scale(1.05);
  }
  100% {
    transform: translateY(-3px) scale(1);
  }
}
</style>