<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h1 class="title">智慧健康社区管理系统</h1>
        <p class="subtitle">管理员登录</p>
      </div>

      <el-form
          :model="form"
          label-width="80px"
          class="login-form"
          @submit.prevent="handleLogin"
      >
        <el-form-item>
          <div class="input-group">
            <el-icon class="input-icon"><User /></el-icon>
            <el-input
                v-model="form.username"
                placeholder="请输入管理员账号"
                class="input-field"
                :class="{ 'focused': isUsernameFocused }"
                @focus="isUsernameFocused = true"
                @blur="isUsernameFocused = false"
            />
          </div>
        </el-form-item>

        <el-form-item>
          <div class="input-group">
            <el-icon class="input-icon"><Lock /></el-icon>
            <el-input
                v-model="form.password"
                placeholder="请输入密码"
                type="password"
                class="input-field"
                :class="{ 'focused': isPasswordFocused }"
                @focus="isPasswordFocused = true"
                @blur="isPasswordFocused = false"
            />
          </div>
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              class="login-button"
              @click="handleLogin"
              :class="{ 'hover': isButtonHover }"
              @mouseenter="isButtonHover = true"
              @mouseleave="isButtonHover = false"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-footer">
        <span>还没有账号？</span>
        <router-link to="/admin/register" class="register-link">立即注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { User, Lock } from '@element-plus/icons-vue';
import gsap from 'gsap';
import bj from '@/assets/picture/admin/adminLogin_Bj.png'
import {ElMessage} from "element-plus";

const router = useRouter();
const route = useRoute();
const form = ref({
  username: '',
  password: ''
});
const isUsernameFocused = ref(false);
const isPasswordFocused = ref(false);
const isButtonHover = ref(false);

const handleLogin = () => {
  // 模拟登录验证
  if (form.value.username && form.value.password) {
    // 登录成功
    sessionStorage.setItem('adminToken', 'valid-token');
    sessionStorage.setItem('adminUsername', form.value.username);

    const redirect =  '/admin/home';
    router.push(redirect);
    ElMessage.success("登录成功")
  } else {
    // 显示错误提示
    alert('请输入账号和密码');
  }
};

// 页面加载动画
onMounted(() => {
  const loginCard = document.querySelector('.login-card');
  loginCard.style.opacity = '0';
  loginCard.style.transform = 'translateY(20px)';

  setTimeout(() => {
    gsap.to(loginCard, {
      duration: 0.6,
      opacity: 1,
      transform: 'translateY(0)',
      ease: 'power2.out'
    });
  }, 100);
});
</script>

<style scoped lang="scss">
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap');

.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: url('@/assets/picture/admin/adminLogin_Bj.png') no-repeat center center;
  padding: 20px;
  position: relative;
  overflow: hidden;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;

  background-size: cover;
  opacity: 0.05;
  z-index: 0;
}

.login-card {
  width: 100%;
  max-width: 420px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  padding: 40px;
  position: relative;
  z-index: 1;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
  animation: fadeInUp 0.8s ease forwards;
}

.title {
  font-size: 28px;
  font-weight: 700;
  color: #1a73e8;
  margin-bottom: 10px;
  position: relative;
  display: inline-block;
}

.title::after {
  content: '';
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 40px;
  height: 3px;
  background: #1a73e8;
  border-radius: 3px;
}

.subtitle {
  font-size: 16px;
  color: #666;
  font-weight: 400;
}

.login-form {
  animation: fadeInUp 0.8s ease 0.2s forwards;
  opacity: 0;
  transform: translateY(20px);
}

.input-group {
  position: relative;
  margin-bottom: 25px;
}

.input-icon {
  position: absolute;
  left: 15px;
  top: 50%;
  transform: translateY(-50%);
  color: #909399;
  font-size: 20px;
  z-index: 1;
  transition: color 0.3s;
}

.input-field {
  width: 100%;
  padding: 16px 16px 16px 45px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  font-size: 16px;
  color: #333;
  background: transparent;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.input-field:focus {
  outline: none;
  border-color: #1a73e8;
  box-shadow: 0 0 0 3px rgba(26, 115, 232, 0.2);
}

.input-field.focused {
  border-color: #1a73e8;
  box-shadow: 0 0 0 3px rgba(26, 115, 232, 0.2);
}

.login-button {
  width: 100%;
  height: 50px;
  border-radius: 8px;
  background: #1a73e8;
  color: white;
  font-size: 18px;
  font-weight: 500;
  border: none;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 12px rgba(26, 115, 232, 0.3);
}

.login-button.hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(26, 115, 232, 0.4);
}

.login-button:active {
  transform: translateY(1px);
  box-shadow: 0 2px 8px rgba(26, 115, 232, 0.2);
}

.login-footer {
  text-align: center;
  margin-top: 30px;
  animation: fadeInUp 0.8s ease 0.4s forwards;
  opacity: 0;
  transform: translateY(20px);
}

.register-link {
  color: #1a73e8;
  font-weight: 500;
  text-decoration: none;
  transition: color 0.3s;
}

.register-link:hover {
  color: #0d47a1;
  text-decoration: underline;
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
</style>