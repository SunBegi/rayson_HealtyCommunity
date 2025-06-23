<template>
  <div class="register-container">
    <div class="register-card">
      <div class="register-header">
        <h1 class="title">智慧健康社区管理系统</h1>
        <p class="subtitle">管理员注册</p>
      </div>

      <el-form
          :model="form"
          label-width="80px"
          class="register-form"
          @submit.prevent="handleRegister"
      >
        <el-form-item>
          <div class="input-group">
            <el-icon class="input-icon"><User /></el-icon>
            <el-input
                v-model="form.username"
                placeholder="请设置管理员账号"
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
                placeholder="请设置密码"
                type="password"
                class="input-field"
                :class="{ 'focused': isPasswordFocused }"
              @focus="isPasswordFocused = true"
                @blur="isPasswordFocused = false"
            />
          </div>
        </el-form-item>

        <el-form-item>
          <div class="input-group">
            <el-icon class="input-icon"><Lock /></el-icon>
            <el-input
                v-model="form.confirmPassword"
                placeholder="请确认密码"
                type="password"
                class="input-field"
                :class="{ 'focused': isConfirmPasswordFocused }"
              @focus="isConfirmPasswordFocused = true"
                @blur="isConfirmPasswordFocused = false"
            />
          </div>
        </el-form-item>

        <el-form-item>
          <div class="input-group">
            <el-icon class="input-icon"><Phone /></el-icon>
            <el-input
                v-model="form.phone"
                placeholder="请输入联系电话"
                class="input-field"
                :class="{ 'focused': isPhoneFocused }"
              @focus="isPhoneFocused = true"
                @blur="isPhoneFocused = false"
            />
          </div>
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              class="register-button"
              @click="handleRegister"
              :class="{ 'hover': isButtonHover }"
            @mouseenter="isButtonHover = true"
              @mouseleave="isButtonHover = false"
          >
            注 册
          </el-button>
        </el-form-item>
      </el-form>

      <div class="register-footer">
        <span>已有账号？</span>
        <router-link to="/admin/login" class="login-link">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import { useRouter } from 'vue-router';
import { User, Lock, Phone } from '@element-plus/icons-vue';
import gsap from 'gsap';

const router = useRouter();
const form = ref({
  username: '',
  password: '',
  confirmPassword: '',
  phone: ''
});
const isUsernameFocused = ref(false);
const isPasswordFocused = ref(false);
const isConfirmPasswordFocused = ref(false);
const isPhoneFocused = ref(false);
const isButtonHover = ref(false);

const handleRegister = () => {
  // 简单验证
  if (!form.value.username || !form.value.password || !form.value.confirmPassword || !form.value.phone) {
    alert('请填写所有字段');
    return;
  }

  if (form.value.password !== form.value.confirmPassword) {
    alert('两次输入的密码不一致');
    return;
  }

  // 模拟注册成功
  alert('注册成功！');
  router.push('/admin/login');
};

// 页面加载动画
onMounted(() => {
  const registerCard = document.querySelector('.register-card');
  registerCard.style.opacity = '0';
  registerCard.style.transform = 'translateY(20px)';

  setTimeout(() => {
    gsap.to(registerCard, {
      duration: 0.6,
      opacity: 1,
      transform: 'translateY(0)',
      ease: 'power2.out'
    });
  }, 100);
});

// 密码确认同步验证
watch(() => form.value.password, (newVal) => {
  if (form.value.confirmPassword && form.value.confirmPassword !== newVal) {
    form.value.confirmPassword = '';
  }
});
</script>

<style scoped lang="scss">
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap');

.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #f0f2f5;
  padding: 20px;
  position: relative;
  overflow: hidden;
}

.register-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: url('https://picsum.photos/id/1039/1920/1080') no-repeat center center;
  background-size: cover;
  opacity: 0.05;
  z-index: 0;
}

.register-card {
  width: 100%;
  max-width: 420px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  padding: 40px;
  position: relative;
  z-index: 1;
}

.register-header {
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

.register-form {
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

.register-button {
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

.register-button.hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(26, 115, 232, 0.4);
}

.register-button:active {
  transform: translateY(1px);
  box-shadow: 0 2px 8px rgba(26, 115, 232, 0.2);
}

.register-footer {
  text-align: center;
  margin-top: 30px;
  animation: fadeInUp 0.8s ease 0.4s forwards;
  opacity: 0;
  transform: translateY(20px);
}

.login-link {
  color: #1a73e8;
  font-weight: 500;
  text-decoration: none;
  transition: color 0.3s;
}

.login-link:hover {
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
  .register-card {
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