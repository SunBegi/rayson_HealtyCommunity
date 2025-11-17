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
            <p class="subtitle">ADMIN REGISTER</p>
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

      <!-- 紧凑注册表单 -->
      <div class="register-form-container">
        <div class="register-form">
          <!-- 管理员账号 -->
          <div class="tech-input-group">
            <div class="input-border"></div>
            <el-icon class="input-icon"><User /></el-icon>
            <input
                v-model="form.username"
                placeholder="管理员账号"
                class="tech-input"
                @focus="handleInputFocus"
                @blur="handleInputBlur"
            />
            <div class="input-glow"></div>
          </div>
          <div class="tech-input-group">
            <div class="input-border"></div>
            <el-icon class="input-icon"><EditPen /></el-icon>
            <input
                v-model="form.nickname"
                placeholder="昵称"
                class="tech-input"
                @focus="handleInputFocus"
                @blur="handleInputBlur"
            />
            <div class="input-glow"></div>
          </div>
          <!-- 登录密码 -->
          <div class="tech-input-group">
            <div class="input-border"></div>
            <el-icon class="input-icon"><Lock /></el-icon>
            <input
                v-model="form.password"
                placeholder="登录密码"
                type="password"
                class="tech-input"
                @focus="handleInputFocus"
                @blur="handleInputBlur"
            />
            <div class="input-glow"></div>
          </div>

          <!-- 确认密码 -->
          <div class="tech-input-group">
            <div class="input-border"></div>
            <el-icon class="input-icon"><Aim /></el-icon>
            <input
                v-model="form.confirmPassword"
                placeholder="确认密码"
                type="password"
                class="tech-input"
                @focus="handleInputFocus"
                @blur="handleInputBlur"
            />
            <div class="input-glow"></div>
          </div>

          <!-- 注册按钮 -->
          <button class="tech-login-btn" @click="handleRegister" :disabled="isLoading">
            <div class="btn-bg"></div>
            <div class="btn-content">
              <i v-if="!isLoading" class="fas fa-user-plus"></i>
              <i v-else class="fas fa-spinner fa-spin"></i>
              <span>{{ isLoading ? '创建中...' : '创建账户' }}</span>
            </div>
            <div class="btn-glow"></div>
          </button>
        </div>
      </div>

      <!-- 底部链接 -->
      <div class="login-footer">
        <div class="footer-links">
          <router-link to="/admin/login" class="tech-link">
            <i class="fas fa-sign-in-alt"></i>
            <span>立即登录</span>
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import {Aim, EditPen, Lock, User} from "@element-plus/icons-vue";
import { adminApi } from '@/utils/adminAxios';
import { getApiBaseURL } from '@/utils/apiBase';

const router = useRouter();

// 表单数据
const form = ref({
  username: '',
  nickname:'',
  password: '',
  confirmPassword: ''
});

// 状态
const isLoading = ref(false);

// 输入框焦点处理
const handleInputFocus = (event) => {
  const inputGroup = event.target.closest('.tech-input-group');
  if (inputGroup) {
    inputGroup.classList.add('focused');
  }
};

const handleInputBlur = (event) => {
  const inputGroup = event.target.closest('.tech-input-group');
  if (inputGroup) {
    inputGroup.classList.remove('focused');
  }
};

const handleRegister = async () => {
  // 表单验证
  if (!form.value.username || !form.value.password || !form.value.confirmPassword) {
    ElMessage.warning('请填写所有必填字段');
    return;
  }

  if (!form.value.nickname) {
    ElMessage.warning('请填写昵称');
    return;
  }

  if (form.value.password !== form.value.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致');
    return;
  }

  if (form.value.password.length < 6) {
    ElMessage.warning('密码长度不能少于6位');
    return;
  }

  // 用户名格式验证
  if (form.value.username.length < 3) {
    ElMessage.warning('用户名长度不能少于3位');
    return;
  }

  // 昵称长度验证
  if (form.value.nickname.length < 2) {
    ElMessage.warning('昵称长度不能少于2位');
    return;
  }

  isLoading.value = true;

  try {
    // 准备注册参数
    const registerParams = {
      phone: form.value.username.trim(),
      password: form.value.password,
      nickname: form.value.nickname.trim()
    };

    console.log('发送注册请求:', registerParams);
    console.log('注册接口URL:', `${getApiBaseURL()}/admin/operation/register`);

    // 调用管理员注册API
    const response = await adminApi.register(registerParams);

    console.log('注册响应:', response);

    // 检查响应状态 - 注册接口使用原始axios，响应结构为 response.data
    console.log('完整响应结构:', response);
    console.log('响应数据:', response.data);

    // 注册接口使用原始axios，所以响应在 response.data 中
    const responseData = response.data;

    if (responseData && responseData.code === '200') {
      ElMessage.success('注册成功！请登录');
      // 清空表单
      form.value = {
        username: '',
        nickname: '',
        password: '',
        confirmPassword: ''
      };
      // 跳转到登录页
      router.push('/admin/login');
    } else {
      // 处理业务错误
      const errorMsg = responseData?.message || '注册失败，请重试';
      ElMessage.error(errorMsg);
      console.log('注册失败，错误信息:', errorMsg);
    }
  } catch (error) {
    console.error('注册错误:', error);

    // 处理不同类型的错误
    if (error.response) {
      const { status, data } = error.response;

      if (status === 400) {
        // 参数错误或业务逻辑错误
        const errorMsg = data?.message || '注册信息有误，请检查后重试';
        ElMessage.error(errorMsg);
      } else if (status === 409) {
        // 用户名已存在
        ElMessage.error('用户名已存在，请更换其他用户名');
      } else {
        ElMessage.error('注册失败，请稍后重试');
      }
    } else if (error.request) {
      // 网络错误
      ElMessage.error('网络连接异常，请检查网络后重试');
    } else {
      // 其他错误
      ElMessage.error('注册失败，请重试');
    }
  } finally {
    isLoading.value = false;
  }
};

// 页面加载动画
onMounted(() => {
  // 初始化动画
  const card = document.querySelector('.login-card');
  const particles = document.querySelectorAll('.particle');
  const circuitLines = document.querySelectorAll('.circuit-line');

  if (card) {
    card.style.opacity = '0';
    card.style.transform = 'translateY(50px) scale(0.9)';
  }

  particles.forEach(particle => {
    particle.style.opacity = '0';
  });

  circuitLines.forEach(line => {
    line.style.transform = 'scaleY(0)';
  });

  // 登录卡片动画
  setTimeout(() => {
    if (card) {
      card.style.transition = 'all 1s ease-out';
      card.style.opacity = '1';
      card.style.transform = 'translateY(0) scale(1)';
    }
  }, 200);

  // 粒子动画
  setTimeout(() => {
    particles.forEach((particle, index) => {
      setTimeout(() => {
        particle.style.transition = 'opacity 0.5s ease';
        particle.style.opacity = '1';
      }, index * 20);
    });
  }, 500);

  // 电路线动画
  setTimeout(() => {
    circuitLines.forEach((line, index) => {
      setTimeout(() => {
        line.style.transition = 'transform 1s ease';
        line.style.transform = 'scaleY(1)';
      }, index * 100);
    });
  }, 800);
});
</script>

<style scoped lang="scss">
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&family=Orbitron:wght@400;500;600;700&display=swap');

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
  height: 420px;
  background: linear-gradient(135deg,
      rgba(255, 255, 255, 0.95),
      rgba(240, 248, 255, 0.95));
  border: 2px solid #16a34a;
  border-radius: 20px;
  box-shadow:
      0 0 30px rgba(22, 163, 74, 0.3),
      0 0 60px rgba(22, 163, 74, 0.2),
      inset 0 0 30px rgba(22, 163, 74, 0.1);
  padding: 25px;
  position: relative;
  z-index: 1;
  backdrop-filter: blur(15px);
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  animation: card-glow 3s ease-in-out infinite alternate;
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
  margin-bottom: 12px;
}

.logo-ring {
  position: relative;
  width: 60px;
  height: 60px;
  margin-bottom: 10px;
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
  font-size: 18px;
  font-weight: 700;
  color: #16a34a;
  margin: 0 0 6px 0;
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
  margin-top: 8px;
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

/* 紧凑注册表单样式 */
.register-form-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.register-form {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-width: 300px;
  margin: 0 auto;
}

/* 科技感输入框组 */
.tech-input-group {
  position: relative;
  margin-bottom: 0;
}

.input-border {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  border: 1px solid rgba(22, 163, 74, 0.3);
  border-radius: 12px;
  transition: all 0.3s ease;
  pointer-events: none;
}

.tech-input-group.focused .input-border {
  border-color: #16a34a;
  box-shadow: 0 0 15px rgba(22, 163, 74, 0.3);
}

.input-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #16a34a;
  font-size: 14px;
  z-index: 2;
  transition: all 0.3s;
}

.tech-input {
  width: 77%;
  background: rgba(255, 255, 255, 0.9);
  border: none;
  border-radius: 12px;
  padding: 12px 12px 12px 40px;
  color: #333333;
  font-size: 13px;
  font-family: 'Inter', sans-serif;
  transition: all 0.3s ease;
}

.tech-input:focus {
  outline: none;
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 0 10px rgba(22, 163, 74, 0.3);
}

.tech-input::placeholder {
  color: rgba(102, 102, 102, 0.7);
  font-size: 12px;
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

.tech-input-group.focused .input-icon {
  color: #22c55e;
  transform: translateY(-50%) scale(1.1);
}

/* 科技感注册按钮 */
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
  margin-top: 8px;
  box-shadow: 0 4px 12px rgba(22, 163, 74, 0.3);
}

.tech-login-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  background: linear-gradient(135deg, #9ca3af 0%, #d1d5db 100%) !important;
  border-color: #9ca3af !important;
  color: #6b7280 !important;
  box-shadow: none !important;
}

.btn-bg {
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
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
  background: rgba(22, 163, 74, 0.1);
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

.login-footer {
  text-align: center;
  margin-top: 8px;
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
  padding: 8px 12px;
  border-radius: 6px;
  border: 1px solid rgba(59, 130, 246, 0.2);
}

.tech-link:hover {
  color: #ffffff;
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
  border-color: #3b82f6;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.2);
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

/* 响应式设计 */
@media (max-width: 480px) {
  .login-card {
    width: 95%;
    height: auto;
    padding: 20px 15px;
  }

  .title {
    font-size: 16px;
  }

  .logo-ring {
    width: 50px;
    height: 50px;
  }

  .register-form {
    max-width: 100%;
  }

  .tech-input {
    padding: 10px 10px 10px 35px;
    font-size: 12px;
  }

  .input-icon {
    left: 10px;
    font-size: 12px;
  }

  .tech-login-btn {
    height: 38px;
    font-size: 11px;
  }
}


</style>