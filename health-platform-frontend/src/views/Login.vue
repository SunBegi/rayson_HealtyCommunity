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

          <div class="register-link">
            还没有账号？
            <el-link type="primary" @click="toRegister" class="link-text">立即注册</el-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from "vue";
import { User, Lock, Picture } from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";
import { useRouter } from 'vue-router';
import axios from "@/utils/axios.js";
import login_logo from "@/assets/picture/logo/login_logo.png";

const router = useRouter();
const formRef = ref();

// 验证码防刷控制
let lastRefreshTime = 0;

const data = reactive({
  form: {
    phone: '',
    password: '',
    role: 'USER',
    code: '' // 验证码输入
  },
  captchaKey: '',
  captchaUrl: '',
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

const login = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      // 构建完整参数
      const params = {
        phone: data.form.phone,
        password: data.form.password,
        role: data.form.role,
        code: data.form.code,
        captchaKey: data.captchaKey // 关键：添加验证码标识
      };

      axios.post('/api/auth/login', params, {
        headers: {
          'Content-Type': 'application/json'
        }
      }).then((res) => {
        refreshCaptcha();
        if (res.code === '200') {
          sessionStorage.setItem('token', res.data.token);
          sessionStorage.setItem('userId', res.data.user.id);
          ElMessage.success(res.message);
          router.push('/');
        } else {
          ElMessage.error(res.message);
          refreshCaptcha();
        }
      }).catch((error) => {
        refreshCaptcha();
       /* ElMessage.error('登录失败：' + (error.response?.data?.message || '未知错误'));*/
      });
    } else {
     /* ElMessage.error('表单验证失败');*/
      refreshCaptcha();
    }
  });
};
// 跳转到注册页面
const toRegister = () => {
  router.push('/register');
}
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
  .login-box {
    width: 90%;
    padding: 0 15px;
  }

  .form-wrapper {
    padding: 20px 10px;
  }

  .form-title {
    font-size: 20px;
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
</style>


