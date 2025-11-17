<template>
  <div class="login-container">
    <div class="background-overlay"></div>
    <div class="login-box">
      <div class="form-wrapper">
        <el-form ref="formRef" :rules="data.rules" :model="data.form">

          <h2 class="form-title"><img :src="regi_logo"> &nbsp;欢迎注册</h2>

          <!-- 手机号输入 -->
          <el-form-item prop="phone">
            <el-input
                v-model="data.form.phone"
                size="large"
                placeholder="请输入手机号"

                class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><Phone /></el-icon>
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

          <!-- 确认密码 -->
          <el-form-item prop="confirmPassword">
            <el-input
                v-model="data.form.confirmPassword"
                size="large"
                type="password"
                show-password
                placeholder="确认密码"

                class="custom-input"
                @keyup.enter="register"
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <!-- 验证码区域 -->
          <el-form-item prop="code">
            <div class="code-wrapper">
              <el-input
                  v-model="data.form.code"
                  size="large"
                  placeholder="短信验证码"
                  :prefix-icon="Key"
                  class="custom-input"
                  @keyup.enter="register"
              >
                <template #prefix>
                  <el-icon class="input-icon"><Key /></el-icon>
                </template>
              </el-input>
              <el-button
                  size="large"
                  :disabled="data.codeDisabled"
                  @click="sendCode"
                  class="code-btn"
              >
                {{ data.codeButtonText }}
              </el-button>
            </div>
            <div v-if="data.sentPhone" class="code-tip">
              验证码已发送至 {{ data.sentPhone }}
            </div>
          </el-form-item>

          <!-- 注册按钮 -->
          <el-button
              type="primary"
              size="large"
              @click="register"
              class="submit-btn"
          >
            立即注册
          </el-button>

          <div class="login-link">
            已有账号？
            <el-link type="primary" @click="toLogin" class="link-text">去登录</el-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { User, Lock, Phone } from '@element-plus/icons-vue'; // 引入图标
import { ElMessage } from "element-plus";
import { useRouter } from 'vue-router';
import axios from "@/utils/axios.js";
import regi_logo from "@/assets/picture/logo/regi_logo.png"
const router = useRouter();
const data = reactive({
  form: {
    phone: "",
    password: "",
    confirmPassword: "",
    code: "" // 新增验证码字段
  },
  rules: {
    phone: [{
      pattern: /^1[3-9]\d{9}$/,
      required: true,
      message: '请输入电话号码',
      trigger: 'blur'
    }],
    password: [{
      required: true,
      message: '请输入密码',
      trigger: 'blur'
    }, {
      min: 3,
      message: '密码长度不能小于3位',
      trigger: 'blur'
    }],
    code: [{
      required: true,
      message: '请输入验证码',
      trigger: 'blur'
    }],
    confirmPassword: [{
      required: true,
      message: '请再次输入密码',
      trigger: 'blur'
    }, {
      validator: (rule, value, callback) => {
        if (value !== data.form.password) {
          callback(new Error('两次输入的密码不一致'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }]
  },
  codeButtonText: "获取验证码",
  codeDisabled: false, // 按钮禁用
  trigger: 'blur',
  countdown: 120,
});

const formRef = ref();

// 发送验证码方法
const sendCode = () => {
  // 先验证手机号格式是否合法
  formRef.value.validateField('phone', (valid) => {
    if (valid) {
      // 调用发送验证码接口
      axios.post('/api/auth/sendCode', { phone: data.form.phone })
          .then((res) => {
            console.log(res.code)
            console.log(res.codeValue)

            // 假设后端返回生成的验证码（仅测试用）
            if (res.code === "200") {
              ElMessage.success(`验证码已发送至 ${data.form.phone}，验证码为：${res.codeValue}`);
              startCountdown(); // 开始倒计时
            }
          })
          .catch(error => {
            ElMessage.error(error.response?.data?.message || '验证码发送失败');
          });
    } else {
      ElMessage.warning('请先输入正确的手机号');
    }
  });
};

// 倒计时逻辑
const startCountdown = () => {
  data.codeDisabled = true;
  const timer = setInterval(() => {
    data.countdown--;
    data.codeButtonText = `${data.countdown}秒后重发`;
    if (data.countdown <= 0) {
      clearInterval(timer);
      data.codeButtonText = "获取验证码";
      data.countdown = 120;
      data.codeDisabled = false;
    }
  }, 1000);
};

// 注册方法修改（添加验证码字段）
const register = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      const registerData = {
        phone: data.form.phone,
        password: data.form.password,
        code: data.form.code // 添加验证码字段
      };
      axios.post('/api/auth/register', registerData, {
        headers: {
          'Content-Type': 'application/json'
        }
      }).then((res) => {
        if (res.code === "200") { // 根据后端返回的 code 判断
          localStorage.setItem('token', res.token);
          ElMessage.success(res.message);
          router.push('/login');
        } else {
          ElMessage.error(res.message);
        }
      }).catch((error) => {
        if (error.response?.data?.errors) {
          // 处理业务逻辑错误（如手机号已注册,如验证码错误）
          for (const field in error.response.errors) {
            ElMessage.error(`${field}: ${error.response.errors[field]}`);
          }
        } /*else {
          // 处理其他错误（如网络问题）
          ElMessage.error('注册失败：' + (error.response?.message || '未知错误'));
        }*/
      });
    } else {
      ElMessage.error('表单验证失败');
    }
  });
}

/*去到登录页面*/
const toLogin = () => {
  router.push('/login');
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  width: 100vw; /* 确保宽度占满整个视口 */
  display: flex;
  justify-content: center;
  align-items: center;
  background-image: url("@/assets/login_bj.png");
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
  margin-bottom: 2px;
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

.code-wrapper {
  display: flex;
  gap: 12px;
}

.code-btn {
  flex-shrink: 0;
  background: linear-gradient(135deg, #adec9f 0%, #49f143 100%);
  color: white !important;
  border: none;
  border-radius: 8px;
  transition: all 0.3s ease;

  &:hover {
    opacity: 0.9;
    transform: translateY(-1px);
  }

  &.is-disabled {
    background: #e2e8f0 !important;
    color: #cbd5e0 !important;
  }
}

.code-tip {
  font-size: 12px;
  color: #718096;
  margin-top: 8px;
  padding-left: 8px;
}

.submit-btn {
  width: 100%;
  margin-top: 20px;
  height: 48px;
  font-size: 16px;
  letter-spacing: 2px;
  background: linear-gradient(135deg, #c4f5a7 0%, #47fd2c 100%);
  border: none;
  border-radius: 8px;
  transition: all 0.3s ease;

  &:hover {
    opacity: 0.9;
    transform: translateY(-1px);
  }
}

.login-link {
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

@media (max-width: 700px) {
  .login-box {
    width: 90%;
    padding: 0 15px;
  }

  .form-wrapper {
    padding: 30px 20px;
  }

  .form-title {
    font-size: 20px;
  }
}
</style>
