<template>
  <Teleport to="body">
    <transition name="dialog-fade">
      <div v-if="visible" class="dialog-overlay" @click.self="handleClose">
        <div class="dialog-container" @click.stop>
          <!-- 关闭按钮（放在容器内，但显示在容器外） -->
          <button class="close-btn" @click="handleClose">
            <el-icon><Close /></el-icon>
          </button>
          <!-- 动态标题 -->
          <div class="dynamic-title">
            <el-icon v-if="loginType !== 'phone' && activeTab === 'login'" class="back-icon" @click="loginType = 'phone'">
              <ArrowLeft />
            </el-icon>
            <img :src="systemLogo" alt="logo" class="title-logo" />
            <span>{{ getTitleText() }}</span>
          </div>

          <!-- 登录表单 -->
          <div v-if="activeTab === 'login'" class="form-container">

            <!-- 密码登录表单 -->
            <el-form v-if="loginType === 'phone'" ref="loginFormRef" :rules="loginRules" :model="loginForm" label-width="0">
              <!-- 手机号 -->
              <el-form-item prop="phone">
                <el-input
                  v-model="loginForm.phone"
                  size="large"
                  placeholder="请输入手机号"
                  class="custom-input"
                >
                  <template #prefix>
                    <el-icon class="input-icon"><User /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <!-- 密码 -->
              <el-form-item prop="password">
                <el-input
                  v-model="loginForm.password"
                  size="large"
                  type="password"
                  show-password
                  placeholder="请输入密码"
                  class="custom-input"
                  @keyup.enter="handleLogin"
                >
                  <template #prefix>
                    <el-icon class="input-icon"><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <!-- 验证码 -->
              <el-form-item prop="code">
                <div class="captcha-wrapper">
                  <el-input
                    v-model="loginForm.code"
                    size="large"
                    placeholder="请输入验证码"
                    class="captcha-input"
                    @keyup.enter="handleLogin"
                  >
                    <template #prefix>
                      <el-icon class="input-icon"><Picture /></el-icon>
                    </template>
                  </el-input>
                  <img
                    :src="loginCaptchaUrl"
                    class="captcha-img"
                    @click="refreshLoginCaptcha"
                    alt="验证码"
                  />
                </div>
              </el-form-item>

              <!-- 登录按钮 -->
              <el-form-item>
                <el-button
                  size="large"
                  @click="handleLogin"
                  class="submit-btn"
                  :loading="loginLoading"
                >
                  立即登录
                </el-button>
              </el-form-item>

              <!-- 忘记密码链接（放在登录按钮下方最右侧） -->
              <div class="forgot-password-wrapper">
                <el-link @click="showForgotPasswordDialog" class="forgot-password-link">
                  忘记密码？
                </el-link>
              </div>

              <!-- 快捷登录图标 -->
              <div class="quick-login-icons">
                <div class="icon-item" @click="loginType = 'sms'" title="手机登录">
                  <svg t="1762478635418" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" width="32" height="32">
                    <path d="M0 511.148087a511.148087 511.148087 0 1 0 511.148087-511.148087 511.148087 511.148087 0 0 0-511.148087 511.148087z m0 0" fill="#47A9F3"></path>
                    <path d="M626.326789 187.76173H395.287854A92.688186 92.688186 0 0 0 302.599667 280.109151v462.418636a92.688186 92.688186 0 0 0 92.347421 92.347421h231.379701a92.688186 92.688186 0 0 0 92.347421-92.347421V280.109151a92.688186 92.688186 0 0 0-92.347421-92.347421z m-57.930117 589.524127h-115.519467v-34.076539h115.519467z m92.688187-92.347421h-300.555075V268.523128h300.555075z m0 0" fill="#FFFFFF"></path>
                  </svg>
                  <span>手机登录</span>
                </div>
                <div class="icon-item" @click="showFaceLoginDialog" title="人脸登录">
                  <svg t="1762478601135" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" width="32" height="32">
                    <path d="M704.3 854H226.6C139 854 67.3 782.3 67.3 694.8V229.1c0-87.6 71.7-159.2 159.2-159.2h477.7c87.6 0 159.2 71.7 159.2 159.2v465.6c0.1 87.6-71.5 159.3-159.1 159.3z" fill="#D6F3FA"></path>
                    <path d="M700.2 419.2c0 86.7-70.3 156.9-156.9 156.9s-156.9-70.3-156.9-156.9 70.3-156.9 156.9-156.9 156.9 70.3 156.9 156.9zM806 803.1c-9.3-115.4-123.4-206.6-262.7-206.6s-253.4 91.2-262.7 206.6m172.5 131.3c0-12.9-10.5-23.4-23.4-23.4H272.1c-54.3 0-98.2-44-98.2-98.2V652.5c0-12.9-10.5-23.4-23.4-23.4-12.9 0-23.4 10.5-23.4 23.4v160.3c0 80.1 64.9 145 145 145h157.6c12.9-0.1 23.4-10.5 23.4-23.4z m506.2-121.7V652.5c0-12.9-10.5-23.4-23.4-23.4-12.9 0-23.4 10.5-23.4 23.4v160.3c0 54.3-44 98.3-98.3 98.3H655c-12.9 0-23.4 10.5-23.4 23.4 0 12.9 10.5 23.4 23.4 23.4h159.4c80-0.2 144.9-65.1 144.9-145.2z m0-385.5V270.5c0-80.1-64.9-145-145-145H655c-12.9 0-23.4 10.5-23.4 23.4 0 12.9 10.5 23.4 23.4 23.4h159.4c54.3 0 98.2 44 98.2 98.2v156.7c0 12.9 10.5 23.4 23.4 23.4 12.9 0 23.3-10.5 23.3-23.4z m-785.4 0V270.5c0-54.3 44-98.3 98.3-98.3h157.6c12.9 0 23.4-10.5 23.4-23.4 0-12.9-10.5-23.4-23.4-23.4H272.1c-80.1 0-145 64.9-145 145v156.7c0 12.9 10.5 23.4 23.4 23.4 12.9 0.1 23.4-10.4 23.4-23.3z" fill="#18BAE5"></path>
                  </svg>
                  <span>人脸登录</span>
                </div>
                <div class="icon-item" @click="loginType = 'email'" title="邮箱登录">
                  <svg t="1762478676511" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" width="32" height="32">
                    <path d="M714.643 355.676H317.194a4.392 4.392 0 0 0-4.411 4.411c0 1.348 0.615 2.634 1.717 3.492l193.331 150.39a13.157 13.157 0 0 0 16.235 0l193.271-150.39a4.406 4.406 0 0 0 0.795-6.188 4.399 4.399 0 0 0-3.489-1.715z" fill="#3982C5"></path>
                    <path d="M512 64.5c-247.407 0-448 200.576-448 448 0 247.404 200.593 448 448 448s448-200.596 448-448c0-247.424-200.593-448-448-448z m274.438 644.026c0 10.844-8.76 19.604-19.603 19.604H257.162c-10.844 0-19.603-8.76-19.603-19.604V316.47c0-10.843 8.759-19.603 19.603-19.603h509.674c10.843 0 19.603 8.76 19.603 19.603v392.056z" fill="#3982C5"></path>
                  </svg>
                  <span>邮箱登录</span>
                </div>
                <div class="icon-item" @click="activeTab = 'register'" title="注册账号">
                  <svg t="1762482469554" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" width="32" height="32">
                    <path d="M64 512a448 447.84 90 1 0 895.68 0 448 447.84 90 1 0-895.68 0Z" fill="#E6F5D7"></path>
                    <path d="M383.84 352a128 128 0 1 0 256 0 128 128 0 1 0-256 0Z" fill="#A8DB42"></path>
                    <path d="M734.08 737.44v-0.8c1.6-128.64-94.4-192.64-222.24-192.64s-223.84 64-222.4 193.12c0.16 17.12 14.08 30.88 31.2 30.88H703.36c16.96 0 30.72-13.6 30.72-30.56z" fill="#68AD23"></path>
                  </svg>
                  <span>注册账号</span>
                </div>
              </div>






            </el-form>

            <!-- 手机号验证码登录表单 -->
            <el-form v-if="loginType === 'sms'" ref="smsLoginFormRef" :rules="smsLoginRules" :model="smsLoginForm" label-width="0">
              <!-- 手机号 -->
              <el-form-item prop="phone">
                <el-input
                  v-model="smsLoginForm.phone"
                  size="large"
                  placeholder="请输入手机号"
                  class="custom-input"
                >
                  <template #prefix>
                    <el-icon class="input-icon"><Phone /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <!-- 验证码 -->
              <el-form-item prop="code">
                <div class="captcha-wrapper">
                  <el-input
                    v-model="smsLoginForm.code"
                    size="large"
                    placeholder="请输入短信验证码"
                    class="captcha-input"
                    maxlength="6"
                    @keyup.enter="handleSmsLogin"
                  >
                    <template #prefix>
                      <el-icon class="input-icon"><Key /></el-icon>
                    </template>
                  </el-input>
                  <el-button
                    type="primary"
                    size="large"
                    @click="sendSmsLoginCode"
                    :disabled="smsCodeCountdown > 0 || !smsLoginForm.phone"
                    class="code-btn"
                  >
                    {{ smsCodeCountdown > 0 ? `${smsCodeCountdown}秒` : '获取验证码' }}
                  </el-button>
                </div>
              </el-form-item>

              <!-- 登录按钮 -->
              <el-form-item>
                <el-button
                  size="large"
                  @click="handleSmsLogin"
                  class="submit-btn"
                  :loading="loginLoading"
                >
                  立即登录
                </el-button>
              </el-form-item>

            </el-form>

            <!-- 邮箱登录表单 -->
            <el-form v-if="loginType === 'email'" ref="emailLoginFormRef" :rules="emailLoginRules" :model="emailLoginForm" label-width="0">
              <!-- 邮箱 -->
              <el-form-item prop="email">
                <el-input
                  v-model="emailLoginForm.email"
                  size="large"
                  placeholder="请输入邮箱地址"
                  class="custom-input"
                >
                  <template #prefix>
                    <el-icon class="input-icon"><Message /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <!-- 验证码 -->
              <el-form-item prop="code">
                <div class="captcha-wrapper">
                  <el-input
                    v-model="emailLoginForm.code"
                    size="large"
                    placeholder="请输入邮箱验证码"
                    class="captcha-input"
                    maxlength="6"
                    @keyup.enter="handleEmailLogin"
                  >
                    <template #prefix>
                      <el-icon class="input-icon"><Key /></el-icon>
                    </template>
                  </el-input>
                  <el-button
                    type="primary"
                    size="large"
                    @click="sendEmailLoginCode"
                    :disabled="emailCodeCountdown > 0 || !emailLoginForm.email"
                    class="code-btn"
                  >
                    {{ emailCodeCountdown > 0 ? `${emailCodeCountdown}秒` : '获取验证码' }}
                  </el-button>
                </div>
              </el-form-item>

              <!-- 登录按钮 -->
              <el-form-item>
                <el-button
                  size="large"
                  @click="handleEmailLogin"
                  class="submit-btn"
                  :loading="loginLoading"
                >
                  立即登录
                </el-button>
              </el-form-item>

              <!-- 注册链接 -->
              <div class="auth-link">
                还没有账号？
                <el-link type="primary" @click="activeTab = 'register'" class="link-text">
                  立即注册
                </el-link>
              </div>
            </el-form>
          </div>

          <!-- 注册表单 -->
          <div v-if="activeTab === 'register'" class="form-container">

            <el-form ref="registerFormRef" :rules="registerRules" :model="registerForm" label-width="0">
              <!-- 手机号 -->
              <el-form-item prop="phone">
                <el-input
                  v-model="registerForm.phone"
                  size="large"
                  placeholder="请输入手机号"
                  class="custom-input"
                >
                  <template #prefix>
                    <el-icon class="input-icon"><Phone /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <!-- 密码 -->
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

              <!-- 确认密码 -->
              <el-form-item prop="confirmPassword">
                <el-input
                  v-model="registerForm.confirmPassword"
                  size="large"
                  type="password"
                  show-password
                  placeholder="确认密码"
                  class="custom-input"
                  @keyup.enter="handleRegister"
                >
                  <template #prefix>
                    <el-icon class="input-icon"><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <!-- 短信验证码 -->
              <el-form-item prop="code">
                <div class="code-wrapper">
                  <el-input
                    v-model="registerForm.code"
                    size="large"
                    placeholder="短信验证码"
                    class="custom-input"
                    @keyup.enter="handleRegister"
                  >
                    <template #prefix>
                      <el-icon class="input-icon"><Key /></el-icon>
                    </template>
                  </el-input>
                  <el-button
                    size="large"
                    :disabled="registerCodeDisabled"
                    @click="sendRegisterCode"
                    class="code-btn"
                  >
                    {{ registerCodeButtonText }}
                  </el-button>
                </div>
                <div v-if="sentPhone" class="code-tip">
                  验证码已发送至 {{ sentPhone }}
                </div>
              </el-form-item>

              <!-- 注册按钮 -->
              <el-button
                type="primary"
                size="large"
                @click="handleRegister"
                class="submit-btn"
                :loading="registerLoading"
              >
                立即注册
              </el-button>

              <!-- 登录链接 -->
              <div class="auth-link">
                已有账号？
                <el-link type="primary" @click="activeTab = 'login'" class="link-text">
                  去登录
                </el-link>
              </div>
            </el-form>
          </div>
        </div>
      </div>
    </transition>
  </Teleport>

  <!-- 人脸识别登录对话框 -->
    <Teleport to="body">
      <transition name="dialog-fade">
        <div v-if="faceLoginVisible" class="dialog-overlay" @click.self="closeFaceLogin">
          <div class="dialog-container" @click.stop>
            <!-- 关闭按钮（放在容器内，但显示在容器外） -->
            <button class="close-btn" @click="closeFaceLogin">
              <el-icon><Close /></el-icon>
            </button>
            <!-- 标题 -->
            <div class="dynamic-title">
              <img :src="systemLogo" alt="logo" class="title-logo" />
              <span>人脸识别登录</span>
            </div>
            
            <div class="face-login-container">
              <video ref="videoRef" class="face-video" autoplay></video>
              <canvas ref="canvasRef" class="face-canvas" style="display: none;"></canvas>
              <div class="face-tips">请将脸部置于框内，保持光线充足</div>
              
              <div class="face-login-buttons">
                <el-button @click="closeFaceLogin" size="large" class="cancel-btn">取消</el-button>
                <el-button type="primary" @click="startFaceLogin" :loading="isRecognizing" size="large" class="submit-btn">
                  开始识别
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </transition>
    </Teleport>

    <!-- 忘记密码对话框 -->
    <Teleport to="body">
      <transition name="dialog-fade">
        <div v-if="forgotPasswordVisible" class="dialog-overlay" @click.self="forgotPasswordVisible = false">
          <div class="dialog-container" @click.stop>
            <!-- 关闭按钮（放在容器内，但显示在容器外） -->
            <button class="close-btn" @click="forgotPasswordVisible = false">
              <el-icon><Close /></el-icon>
            </button>
            <!-- 标题 -->
            <div class="dynamic-title">
              <img :src="systemLogo" alt="logo" class="title-logo" />
              <span>忘记密码</span>
            </div>
            
            <div class="forgot-password-container">
        <!-- 找回方式选择 -->
        <div class="recovery-type-switch">
          <button
            :class="['recovery-type-btn', { active: recoveryType === 'phone' }]"
            @click="recoveryType = 'phone'"
          >
            手机号找回
          </button>
          <button
            :class="['recovery-type-btn', { active: recoveryType === 'email' }]"
            @click="recoveryType = 'email'"
          >
            邮箱找回
          </button>
        </div>

        <!-- 手机号找回表单 -->
        <el-form v-if="recoveryType === 'phone'" ref="phoneRecoveryFormRef" :rules="phoneRecoveryRules" :model="phoneRecoveryForm" label-width="0">
          <el-form-item prop="phone">
            <el-input
              v-model="phoneRecoveryForm.phone"
              size="large"
              placeholder="请输入手机号"
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><Phone /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="code">
            <div class="captcha-wrapper">
              <el-input
                v-model="phoneRecoveryForm.code"
                size="large"
                placeholder="请输入短信验证码"
                class="captcha-input"
                maxlength="6"
              >
                <template #prefix>
                  <el-icon class="input-icon"><Key /></el-icon>
                </template>
              </el-input>
              <el-button
                type="primary"
                size="large"
                @click="sendPhoneRecoveryCode"
                :disabled="phoneRecoveryCountdown > 0 || !phoneRecoveryForm.phone"
                class="code-btn"
              >
                {{ phoneRecoveryCountdown > 0 ? `${phoneRecoveryCountdown}秒` : '获取验证码' }}
              </el-button>
            </div>
          </el-form-item>

          <el-form-item prop="newPassword">
            <el-input
              v-model="phoneRecoveryForm.newPassword"
              size="large"
              type="password"
              show-password
              placeholder="请输入新密码"
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input
              v-model="phoneRecoveryForm.confirmPassword"
              size="large"
              type="password"
              show-password
              placeholder="请确认新密码"
              class="custom-input"
              @keyup.enter="handlePhoneRecovery"
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              @click="handlePhoneRecovery"
              class="submit-btn"
              :loading="recoveryLoading"
              style="width: 100%"
            >
              重置密码
            </el-button>
          </el-form-item>
        </el-form>

        <!-- 邮箱找回表单 -->
        <el-form v-if="recoveryType === 'email'" ref="emailRecoveryFormRef" :rules="emailRecoveryRules" :model="emailRecoveryForm" label-width="0">
          <el-form-item prop="email">
            <el-input
              v-model="emailRecoveryForm.email"
              size="large"
              placeholder="请输入邮箱地址"
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="code">
            <div class="captcha-wrapper">
              <el-input
                v-model="emailRecoveryForm.code"
                size="large"
                placeholder="请输入邮箱验证码"
                class="captcha-input"
                maxlength="6"
              >
                <template #prefix>
                  <el-icon class="input-icon"><Key /></el-icon>
                </template>
              </el-input>
              <el-button
                type="primary"
                size="large"
                @click="sendEmailRecoveryCode"
                :disabled="emailRecoveryCountdown > 0 || !emailRecoveryForm.email"
                class="code-btn"
              >
                {{ emailRecoveryCountdown > 0 ? `${emailRecoveryCountdown}秒` : '获取验证码' }}
              </el-button>
            </div>
          </el-form-item>

          <el-form-item prop="newPassword">
            <el-input
              v-model="emailRecoveryForm.newPassword"
              size="large"
              type="password"
              show-password
              placeholder="请输入新密码"
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input
              v-model="emailRecoveryForm.confirmPassword"
              size="large"
              type="password"
              show-password
              placeholder="请确认新密码"
              class="custom-input"
              @keyup.enter="handleEmailRecovery"
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              @click="handleEmailRecovery"
              class="submit-btn"
              :loading="recoveryLoading"
              style="width: 100%"
            >
              重置密码
            </el-button>
          </el-form-item>
        </el-form>
            </div>
          </div>
        </div>
      </transition>
    </Teleport>
</template>

<script setup>
import { ref, reactive, watch, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Lock, Picture, Phone, Key, Close, Message, ArrowLeft } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import axios from '@/utils/axios.js'
import systemLogo from '@/assets/picture/logo/logo.png'
import { useUserStore } from '@/stores/userStore'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  initialTab: {
    type: String,
    default: 'login',
    validator: (value) => ['login', 'register'].includes(value)
  }
})

const emit = defineEmits(['update:visible', 'close'])

const router = useRouter()
const userStore = useUserStore()

// 切换标签
const activeTab = ref(props.initialTab || 'login')
const loginType = ref('phone') // 'phone'、'sms' 或 'email'

// 获取标题文本
const getTitleText = () => {
  if (activeTab.value === 'register') {
    return '欢迎注册'
  }
  if (loginType.value === 'phone') {
    return '密码登录'
  } else if (loginType.value === 'email') {
    return '邮箱登录'
  } else if (loginType.value === 'sms') {
    return '手机登录'
  }
  return '密码登录'
}

// 登录相关
const loginFormRef = ref()
const emailLoginFormRef = ref()
const smsLoginFormRef = ref()
const loginForm = reactive({
  phone: '',
  password: '',
  code: '',
  role: 'USER'
})
const smsLoginForm = reactive({
  phone: '',
  code: ''
})
const emailLoginForm = reactive({
  email: '',
  code: ''
})
const loginCaptchaKey = ref('')
const loginCaptchaUrl = ref('')
const loginLoading = ref(false)
const emailCodeCountdown = ref(0)
const smsCodeCountdown = ref(0)
let emailCodeTimer = null
let smsCodeTimer = null
let lastLoginRefreshTime = 0

// 注册相关
const registerFormRef = ref()
const registerForm = reactive({
  phone: '',
  password: '',
  confirmPassword: '',
  code: ''
})
const registerCodeButtonText = ref('获取验证码')
const registerCodeDisabled = ref(false)
const registerCountdown = ref(120)
const sentPhone = ref('')
const registerLoading = ref(false)

// 人脸识别相关
const faceLoginVisible = ref(false)
const videoRef = ref(null)
const canvasRef = ref(null)
const isRecognizing = ref(false)
const faceStream = ref(null)

// 忘记密码相关
const forgotPasswordVisible = ref(false)
const recoveryType = ref('phone') // 'phone' 或 'email'
const phoneRecoveryFormRef = ref()
const emailRecoveryFormRef = ref()
const phoneRecoveryForm = reactive({
  phone: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})
const emailRecoveryForm = reactive({
  email: '',
  code: '',
  newPassword: '',
  confirmPassword: ''
})
const phoneRecoveryCountdown = ref(0)
const emailRecoveryCountdown = ref(0)
const recoveryLoading = ref(false)
let phoneRecoveryTimer = null
let emailRecoveryTimer = null

// 验证规则
const loginRules = {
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

const smsLoginRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

const emailLoginRules = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ]
}

const registerRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 3, message: '密码长度不能小于3位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ]
}

// 忘记密码验证规则
const phoneRecoveryRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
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
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== phoneRecoveryForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const emailRecoveryRules = {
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
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== emailRecoveryForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 刷新登录验证码
const refreshLoginCaptcha = () => {
  const now = Date.now()
  if (now - lastLoginRefreshTime < 1000) {
    ElMessage.warning('操作过于频繁，请稍后再试')
    return
  }
  lastLoginRefreshTime = now
  loginCaptchaKey.value = now + Math.random().toString(36).slice(2, 8)
  loginCaptchaUrl.value = `/api/auth/captcha?key=${loginCaptchaKey.value}&t=${now}`
}

// 发送注册验证码
const sendRegisterCode = () => {
  registerFormRef.value.validateField('phone', (valid) => {
    if (valid) {
      axios.post('/api/auth/sendCode', { phone: registerForm.phone })
        .then((res) => {
          if (res.code === '200') {
            ElMessage.success(`验证码已发送至 ${registerForm.phone}，验证码为：${res.codeValue}`)
            sentPhone.value = registerForm.phone
            startRegisterCountdown()
          }
        })
        .catch(error => {
          ElMessage.error(error.response?.data?.message || '验证码发送失败')
        })
    } else {
      ElMessage.warning('请先输入正确的手机号')
    }
  })
}

// 注册验证码倒计时
const startRegisterCountdown = () => {
  registerCodeDisabled.value = true
  const timer = setInterval(() => {
    registerCountdown.value--
    registerCodeButtonText.value = `${registerCountdown.value}秒后重发`
    if (registerCountdown.value <= 0) {
      clearInterval(timer)
      registerCodeButtonText.value = '获取验证码'
      registerCountdown.value = 120
      registerCodeDisabled.value = false
    }
  }, 1000)
}

// 登录
const handleLogin = () => {
  loginFormRef.value.validate((valid) => {
    if (valid) {
      loginLoading.value = true
      const params = {
        phone: loginForm.phone,
        password: loginForm.password,
        role: loginForm.role,
        code: loginForm.code,
        captchaKey: loginCaptchaKey.value
      }

      axios.post('/api/auth/login', params, {
        headers: { 'Content-Type': 'application/json' }
      }).then((res) => {
        refreshLoginCaptcha()
        if (res.code === '200') {
          sessionStorage.setItem('token', res.data.token)
          sessionStorage.setItem('userInfo', JSON.stringify(res.data.user))
          sessionStorage.setItem('userId', res.data.user.id)
          userStore.loginSuccess(res.data.token, res.data.user)
          ElMessage.success(res.message)
          handleClose()
          router.push('/healthKnowledge')
        } else {
          ElMessage.error(res.message)
          refreshLoginCaptcha()
        }
      }).catch((error) => {
        refreshLoginCaptcha()
        // axios拦截器已经处理了错误显示，这里只记录日志
        console.error('登录失败:', error)
      }).finally(() => {
        loginLoading.value = false
      })
    } else {
      refreshLoginCaptcha()
    }
  })
}

// 发送手机号验证码（用于登录）
const sendSmsLoginCode = () => {
  if (!smsLoginForm.phone) {
    ElMessage.warning('请输入手机号')
    return
  }

  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(smsLoginForm.phone)) {
    ElMessage.error('请输入正确的手机号格式')
    return
  }

  axios.post('/api/auth/sendCode', {
    phone: smsLoginForm.phone
  }).then((res) => {
    if (res.code === '200') {
      ElMessage.success(`验证码已发送至 ${smsLoginForm.phone}，验证码为：${res.codeValue}`)
      // 开始倒计时
      smsCodeCountdown.value = 120
      smsCodeTimer = setInterval(() => {
        smsCodeCountdown.value--
        if (smsCodeCountdown.value <= 0) {
          clearInterval(smsCodeTimer)
          smsCodeTimer = null
        }
      }, 1000)
    } else {
      ElMessage.error(res.message || '发送验证码失败')
    }
  }).catch((error) => {
    console.error('发送短信验证码失败:', error)
    // axios拦截器已处理错误提示
  })
}

// 手机号验证码登录
const handleSmsLogin = () => {
  smsLoginFormRef.value.validate((valid) => {
    if (valid) {
      loginLoading.value = true
      axios.post('/api/auth/login-by-sms', {
        phone: smsLoginForm.phone,
        code: smsLoginForm.code
      }, {
        headers: { 'Content-Type': 'application/json' }
      }).then((res) => {
        if (res.code === '200') {
          // 处理不同的返回结构
          const token = res.data?.token || res.token
          const user = res.data?.user || res.data?.data?.user || res.user
          
          if (token && user) {
            sessionStorage.setItem('token', token)
            sessionStorage.setItem('userInfo', JSON.stringify(user))
            sessionStorage.setItem('userId', user.id)
            userStore.loginSuccess(token, user)
            ElMessage.success(res.message || '登录成功')
            handleClose()
            router.push('/healthKnowledge')
          } else {
            ElMessage.error('登录失败：无法获取用户信息')
          }
        } else {
          ElMessage.error(res.message || '登录失败')
        }
      }).catch((error) => {
        // axios拦截器已经处理了400错误并显示了ElMessage，这里不需要重复显示
        console.error('手机号验证码登录失败:', error)
      }).finally(() => {
        loginLoading.value = false
      })
    }
  })
}

// 发送邮箱登录验证码
const sendEmailLoginCode = () => {
  if (!emailLoginForm.email) {
    ElMessage.warning('请输入邮箱地址')
    return
  }

  const emailRegex = /^[A-Za-z0-9+_.-]+@(.+)$/
  if (!emailRegex.test(emailLoginForm.email)) {
    ElMessage.error('请输入正确的邮箱格式')
    return
  }

  axios.post('/api/auth/sendEmailCode', {
    email: emailLoginForm.email
  }).then((res) => {
    if (res.code === '200') {
      ElMessage.success('验证码已发送到您的邮箱，请查收')
      // 开始倒计时
      emailCodeCountdown.value = 120
      emailCodeTimer = setInterval(() => {
        emailCodeCountdown.value--
        if (emailCodeCountdown.value <= 0) {
          clearInterval(emailCodeTimer)
          emailCodeTimer = null
        }
      }, 1000)
    } else {
      ElMessage.error(res.message || '发送验证码失败')
    }
  }).catch((error) => {
    console.error('发送邮箱验证码失败:', error)
    ElMessage.error(error.response?.data?.message || '发送验证码失败，请稍后重试')
  })
}

// 邮箱登录
const handleEmailLogin = () => {
  emailLoginFormRef.value.validate((valid) => {
    if (valid) {
      loginLoading.value = true
      axios.post('/api/auth/login-by-email', {
        email: emailLoginForm.email,
        code: emailLoginForm.code
      }, {
        headers: { 'Content-Type': 'application/json' }
      }).then((res) => {
        if (res.code === '200') {
          // 处理不同的返回结构
          const token = res.data?.token || res.token
          const user = res.data?.user || res.user
          
          if (token && user) {
            sessionStorage.setItem('token', token)
            sessionStorage.setItem('userInfo', JSON.stringify(user))
            sessionStorage.setItem('userId', user.id)
            userStore.loginSuccess(token, user)
            ElMessage.success(res.message || '登录成功')
            handleClose()
            router.push('/healthKnowledge')
          } else {
            ElMessage.error('登录失败：无法获取用户信息')
          }
        } else {
          // 业务逻辑错误（如验证码错误、邮箱未绑定等）
          ElMessage.error(res.message || '登录失败')
        }
      }).catch((error) => {
        // axios拦截器已经处理了400错误并显示了ElMessage，这里不需要重复显示
        // 只记录错误日志，不显示提示（避免重复）
        console.error('邮箱登录失败:', error)
      }).finally(() => {
        loginLoading.value = false
      })
    }
  })
}

// 注册
const handleRegister = () => {
  registerFormRef.value.validate((valid) => {
    if (valid) {
      registerLoading.value = true
      const registerData = {
        phone: registerForm.phone,
        password: registerForm.password,
        code: registerForm.code
      }
      axios.post('/api/auth/register', registerData, {
        headers: { 'Content-Type': 'application/json' }
      }).then((res) => {
        if (res.code === '200') {
          localStorage.setItem('token', res.token)
          ElMessage.success(res.message)
          handleClose()
          activeTab.value = 'login'
          // 清空注册表单
          registerForm.phone = ''
          registerForm.password = ''
          registerForm.confirmPassword = ''
          registerForm.code = ''
          sentPhone.value = ''
        } else {
          ElMessage.error(res.message)
        }
      }).catch((error) => {
        if (error.response?.data?.errors) {
          for (const field in error.response.data.errors) {
            ElMessage.error(`${field}: ${error.response.data.errors[field]}`)
          }
        }
      }).finally(() => {
        registerLoading.value = false
      })
    }
  })
}

// 显示忘记密码对话框
const showForgotPasswordDialog = () => {
  forgotPasswordVisible.value = true
  recoveryType.value = 'phone'
  // 重置表单
  phoneRecoveryForm.phone = ''
  phoneRecoveryForm.code = ''
  phoneRecoveryForm.newPassword = ''
  phoneRecoveryForm.confirmPassword = ''
  emailRecoveryForm.email = ''
  emailRecoveryForm.code = ''
  emailRecoveryForm.newPassword = ''
  emailRecoveryForm.confirmPassword = ''
}

// 发送手机号找回验证码
const sendPhoneRecoveryCode = () => {
  if (!phoneRecoveryForm.phone) {
    ElMessage.warning('请输入手机号')
    return
  }

  const phoneRegex = /^1[3-9]\d{9}$/
  if (!phoneRegex.test(phoneRecoveryForm.phone)) {
    ElMessage.error('请输入正确的手机号格式')
    return
  }

  axios.post('/api/auth/sendCode', {
    phone: phoneRecoveryForm.phone
  }).then((res) => {
    if (res.code === '200') {
      ElMessage.success(`验证码已发送至 ${phoneRecoveryForm.phone}，验证码为：${res.codeValue}`)
      // 开始倒计时
      phoneRecoveryCountdown.value = 120
      phoneRecoveryTimer = setInterval(() => {
        phoneRecoveryCountdown.value--
        if (phoneRecoveryCountdown.value <= 0) {
          clearInterval(phoneRecoveryTimer)
          phoneRecoveryTimer = null
        }
      }, 1000)
    } else {
      ElMessage.error(res.message || '发送验证码失败')
    }
  }).catch((error) => {
    console.error('发送短信验证码失败:', error)
    ElMessage.error(error.response?.data?.message || '发送验证码失败，请稍后重试')
  })
}

// 发送邮箱找回验证码
const sendEmailRecoveryCode = () => {
  if (!emailRecoveryForm.email) {
    ElMessage.warning('请输入邮箱地址')
    return
  }

  const emailRegex = /^[A-Za-z0-9+_.-]+@(.+)$/
  if (!emailRegex.test(emailRecoveryForm.email)) {
    ElMessage.error('请输入正确的邮箱格式')
    return
  }

  axios.post('/api/auth/sendEmailCode', {
    email: emailRecoveryForm.email
  }).then((res) => {
    if (res.code === '200') {
      ElMessage.success('验证码已发送到您的邮箱，请查收')
      // 开始倒计时
      emailRecoveryCountdown.value = 120
      emailRecoveryTimer = setInterval(() => {
        emailRecoveryCountdown.value--
        if (emailRecoveryCountdown.value <= 0) {
          clearInterval(emailRecoveryTimer)
          emailRecoveryTimer = null
        }
      }, 1000)
    } else {
      ElMessage.error(res.message || '发送验证码失败')
    }
  }).catch((error) => {
    console.error('发送邮箱验证码失败:', error)
    ElMessage.error(error.response?.data?.message || '发送验证码失败，请稍后重试')
  })
}

// 手机号找回密码
const handlePhoneRecovery = () => {
  phoneRecoveryFormRef.value.validate((valid) => {
    if (valid) {
      recoveryLoading.value = true
      axios.post('/api/auth/resetPasswordByPhone', {
        phone: phoneRecoveryForm.phone,
        code: phoneRecoveryForm.code,
        newPassword: phoneRecoveryForm.newPassword
      }, {
        headers: { 'Content-Type': 'application/json' }
      }).then((res) => {
        if (res.code === '200') {
          ElMessage.success(res.message || '密码重置成功')
          forgotPasswordVisible.value = false
          // 清空表单
          phoneRecoveryForm.phone = ''
          phoneRecoveryForm.code = ''
          phoneRecoveryForm.newPassword = ''
          phoneRecoveryForm.confirmPassword = ''
        } else {
          ElMessage.error(res.message || '密码重置失败')
        }
      }).catch((error) => {
        console.error('手机号找回密码失败:', error)
        ElMessage.error(error.response?.data?.message || '密码重置失败，请稍后重试')
      }).finally(() => {
        recoveryLoading.value = false
      })
    }
  })
}

// 邮箱找回密码
const handleEmailRecovery = () => {
  emailRecoveryFormRef.value.validate((valid) => {
    if (valid) {
      recoveryLoading.value = true
      axios.post('/api/auth/resetPasswordByEmail', {
        email: emailRecoveryForm.email,
        code: emailRecoveryForm.code,
        newPassword: emailRecoveryForm.newPassword
      }, {
        headers: { 'Content-Type': 'application/json' }
      }).then((res) => {
        if (res.code === '200') {
          ElMessage.success(res.message || '密码重置成功')
          forgotPasswordVisible.value = false
          // 清空表单
          emailRecoveryForm.email = ''
          emailRecoveryForm.code = ''
          emailRecoveryForm.newPassword = ''
          emailRecoveryForm.confirmPassword = ''
        } else {
          ElMessage.error(res.message || '密码重置失败')
        }
      }).catch((error) => {
        console.error('邮箱找回密码失败:', error)
        ElMessage.error(error.response?.data?.message || '密码重置失败，请稍后重试')
      }).finally(() => {
        recoveryLoading.value = false
      })
    }
  })
}

// 检查人脸注册状态
const checkFaceRegistrationStatus = async (phone) => {
  try {
    if (!phone) return false
    const response = await axios.get('/api/face/isFace', { params: { phone } })
    return response.code === '200'
  } catch (error) {
    console.error('检查人脸注册状态失败:', error)
    return false
  }
}

// 显示人脸识别登录对话框
const showFaceLoginDialog = async () => {
  if (loginForm.phone) {
    const hasFace = await checkFaceRegistrationStatus(loginForm.phone)
    if (!hasFace) {
      ElMessage.warning('该手机号尚未注册人脸，请先进行人脸注册')
      return
    }
  } else {
    ElMessage.warning('请先输入手机号')
    return
  }

  faceLoginVisible.value = true
  try {
    faceStream.value = await navigator.mediaDevices.getUserMedia({ video: true })
    if (videoRef.value) {
      videoRef.value.srcObject = faceStream.value
    }
  } catch (error) {
    ElMessage.error('无法访问摄像头，请确保已授予权限')
    faceLoginVisible.value = false
  }
}

// 关闭人脸登录
const closeFaceLogin = () => {
  faceLoginVisible.value = false
  if (faceStream.value) {
    faceStream.value.getTracks().forEach(track => track.stop())
    faceStream.value = null
  }
}

// 开始人脸识别
const startFaceLogin = async () => {
  if (isRecognizing.value) return
  isRecognizing.value = true

  try {
    const canvas = canvasRef.value
    const video = videoRef.value
    const context = canvas.getContext('2d')

    canvas.width = video.videoWidth
    canvas.height = video.videoHeight
    context.drawImage(video, 0, 0, canvas.width, canvas.height)
    const imageData = canvas.toDataURL('image/jpeg')

    const response = await axios.post('/api/face/login', { image: imageData })

    if (response.code === '200') {
      // 处理不同的返回结构
      const token = response.data?.token || response.token
      const user = response.data?.user || response.user
      
      if (token && user) {
        sessionStorage.setItem('token', token)
        sessionStorage.setItem('userInfo', JSON.stringify(user))
        sessionStorage.setItem('userId', user.id)
        userStore.loginSuccess(token, user)
        ElMessage.success('人脸识别登录成功')
        closeFaceLogin()
        handleClose()
        router.push('/healthKnowledge')
      } else {
        ElMessage.error('登录失败：无法获取用户信息')
      }
    } else {
      ElMessage.error(response.message || '人脸识别失败')
    }
  } catch (error) {
    ElMessage.error('人脸识别过程出错')
  } finally {
    isRecognizing.value = false
  }
}

// 关闭弹窗
const handleClose = () => {
  emit('update:visible', false)
  emit('close')
  // 清理资源
  if (faceStream.value) {
    faceStream.value.getTracks().forEach(track => track.stop())
    faceStream.value = null
  }
}

// 监听visible变化，初始化验证码
watch(() => props.visible, (newVal) => {
  if (newVal) {
    // 根据initialTab设置当前标签页
    activeTab.value = props.initialTab || 'login'
    refreshLoginCaptcha()
    // 切换标签时重置表单
    if (activeTab.value === 'register') {
      registerForm.phone = ''
      registerForm.password = ''
      registerForm.confirmPassword = ''
      registerForm.code = ''
      sentPhone.value = ''
    }
  }
})

// 组件卸载时清理
onUnmounted(() => {
  if (faceStream.value) {
    faceStream.value.getTracks().forEach(track => track.stop())
  }
  // 清理邮箱验证码倒计时
  if (emailCodeTimer) {
    clearInterval(emailCodeTimer)
    emailCodeTimer = null
  }
  // 清理短信验证码倒计时
  if (smsCodeTimer) {
    clearInterval(smsCodeTimer)
    smsCodeTimer = null
  }
  // 清理忘记密码倒计时
  if (phoneRecoveryTimer) {
    clearInterval(phoneRecoveryTimer)
    phoneRecoveryTimer = null
  }
  if (emailRecoveryTimer) {
    clearInterval(emailRecoveryTimer)
    emailRecoveryTimer = null
  }
})
</script>

<style scoped lang="scss">
// 用户端主题色
$primary-color: #10b981;
$primary-light: #34d399;
$primary-dark: #059669;
$secondary-color: #38b2ac;
$text-dark: #1e293b;
$text-light: #64748b;
$bg-light: #f0fdf4;
$border-color: #d1fae5;

// 遮罩层
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(4px);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 2000;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

.dialog-fade-enter-active,
.dialog-fade-leave-active {
  transition: opacity 0.3s ease;
}

.dialog-fade-enter-from,
.dialog-fade-leave-to {
  opacity: 0;
}

// 弹窗容器
.dialog-container {
  position: relative;
  width: 350px;
  max-height: 90vh;
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(16, 185, 129, 0.2);
  padding: 30px;
  overflow-y: auto;
  animation: slideUp 0.3s ease;
  margin: 0 auto; // 确保居中

  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-thumb {
    background: $primary-color;
    border-radius: 3px;
  }
}

@keyframes slideUp {
  from {
    transform: translateY(30px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}

// 关闭按钮（在容器内侧）
.close-btn {
  position: absolute;
  top: 16px; // 容器内侧顶部
  right: 16px; // 容器内侧右侧
  width: 32px;
  height: 32px;
  border: none;
  background: rgba(16, 185, 129, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  color: $primary-color;
  z-index: 10;

  &:hover {
    background: rgba(16, 185, 129, 0.2);
    transform: rotate(90deg);
  }

  .el-icon {
    font-size: 18px;
  }
}

// 动态标题
.dynamic-title {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid $border-color;

  .back-icon {
    cursor: pointer;
    font-size: 20px;
    color: $text-light;
    transition: all 0.3s ease;

    &:hover {
      color: $primary-color;
      transform: translateX(-2px);
    }
  }

  .title-logo {
    width: 28px;
    height: 28px;
  }

  span {
    flex: 1;
    color: $primary-color;
    font-size: 20px;
    font-weight: 600;
    letter-spacing: 1px;
  }

}

// 标签切换
.tab-switch {
  display: flex;
  gap: 8px;
  margin-bottom: 8px;
  border-bottom: 2px solid $border-color;
}

.tab-btn {
  flex: 1;
  padding: 10px 0;
  background: none;
  border: none;
  font-size: 15px;
  font-weight: 500;
  color: $text-light;
  cursor: pointer;
  position: relative;
  transition: all 0.3s ease;

  &::after {
    content: '';
    position: absolute;
    bottom: -2px;
    left: 0;
    right: 0;
    height: 2px;
    background: $primary-color;
    transform: scaleX(0);
    transition: transform 0.3s ease;
  }

  &.active {
    color: $primary-color;
    font-weight: 600;

    &::after {
      transform: scaleX(1);
    }
  }

  &:hover {
    color: $primary-color;
  }
}


// 表单容器
.form-container {
  margin-top: 0;
}

// 输入框样式
:deep(.el-form-item) {
  margin-bottom: 14.5px; // 增加6.5px间距（从8px改为14.5px）
}

// 忘记密码链接（放在登录按钮下方最右侧）
.forgot-password-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 8px;
  margin-bottom: 16px;
}

.forgot-password-link {
  font-size: 13px;
  color: $text-light; // 保持原始颜色，不改变
  
  &:hover {
    color: $primary-color;
  }
}

.custom-input {
  margin-bottom: 0;

  :deep(.el-input__wrapper) {
    background: #ffffff;
    border: 2px solid $border-color;
    border-radius: 10px;
    box-shadow: 0 2px 8px rgba(16, 185, 129, 0.05);
    padding: 10px 14px;
    transition: all 0.3s ease;

    &:hover {
      border-color: $primary-light;
    }

    &.is-focus {
      border-color: $primary-color;
      box-shadow: 0 0 0 4px rgba(16, 185, 129, 0.1);
    }
  }

  .input-icon {
    color: $primary-color;
    font-size: 18px;
    margin-right: 8px;
  }
}

// 验证码区域
.captcha-wrapper {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.captcha-input {
  flex: 1;
}

.captcha-img {
  height: 38px;
  width: 100px;
  cursor: pointer;
  border-radius: 8px;
  border: 2px solid $border-color;
  transition: all 0.3s ease;
  flex-shrink: 0;

  &:hover {
    border-color: $primary-color;
    transform: scale(1.05);
  }
}

// 短信验证码区域
.code-wrapper {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.code-btn {
  flex-shrink: 0;
  background: linear-gradient(135deg, $primary-color 0%, $primary-dark 100%);
  color: white !important;
  border: none;
  border-radius: 10px;
  padding: 0 18px;
  transition: all 0.3s ease;
  white-space: nowrap;
  font-size: 14px;

  &:hover:not(:disabled) {
    opacity: 0.9;
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
  }

  &:disabled {
    background: #e2e8f0 !important;
    color: #cbd5e0 !important;
    cursor: not-allowed;
  }
}

.code-tip {
  font-size: 12px;
  color: $text-light;
  margin-top: 4px;
  padding-left: 8px;
}

// 提交按钮 - 统一基础样式确保对齐
.submit-btn,
.face-login-btn {
  width: 100% !important;
  margin: 0 !important;
  padding: 0 !important;
  height: 44px !important;
  font-size: 15px !important;
  font-weight: 600 !important;
  letter-spacing: 1px !important;
  border: none !important;
  border-radius: 10px !important;
  transition: all 0.3s ease;
  box-sizing: border-box !important;
  display: block !important;
  position: relative;

  // 确保按钮内部内容居中
  :deep(.el-button__inner) {
    width: 100% !important;
    text-align: center !important;
    display: flex !important;
    align-items: center !important;
    justify-content: center !important;
    padding: 0 !important;
  }

  // 移除Element Plus默认样式
  :deep(.el-button) {
    padding: 0 !important;
  }

  &:hover:not(:disabled) {
    opacity: 0.9;
    transform: translateY(-2px);
  }
}

.submit-btn {
  background: linear-gradient(135deg, $primary-color 0%, $primary-dark 100%) !important;
  color: white !important;

  &:hover:not(:disabled) {
    box-shadow: 0 8px 20px rgba(16, 185, 129, 0.3);
  }
}

.face-login-btn {
  background: linear-gradient(135deg, #38b2ac 0%, #2c7a7b 100%) !important;
  color: white !important;

  &:hover {
    box-shadow: 0 8px 20px rgba(56, 178, 172, 0.3);
  }
}

// 快捷登录图标
.quick-login-icons {
  display: flex;
  justify-content: space-around;
  align-items: center;
  margin: 16px 0;
  padding: 12px 0;
  border-top: 1px solid $border-color;
  // 移除底部边框
}

.icon-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  padding: 8px;
  border-radius: 8px;
  transition: all 0.3s ease;
  flex: 1;

  &:hover {
    background: rgba(16, 185, 129, 0.05);
    transform: translateY(-2px);
  }

  .icon {
    width: 32px;
    height: 32px;
    transition: transform 0.3s ease;
  }

  &:hover .icon {
    transform: scale(1.1);
  }

  span {
    font-size: 12px;
    color: $text-light;
    font-weight: 500;
    transition: color 0.3s ease;
  }

  &:hover span {
    color: $primary-color;
  }
}

// 切换链接
.auth-link {
  text-align: center;
  margin-top: 8px;
  color: $text-light;
  font-size: 13px;

  .link-text {
    margin-left: 0;
    font-weight: 600;
    color: $primary-color;
  }
}


// 忘记密码相关样式
.forgot-password-container {
  padding: 0;
  
  :deep(.el-form-item) {
    margin-bottom: 14.5px; // 增加6.5px间距（从8px改为14.5px）
  }
}

.recovery-type-switch {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid $border-color;
}

.recovery-type-btn {
  flex: 1;
  padding: 10px 0;
  background: none;
  border: none;
  font-size: 14px;
  font-weight: 500;
  color: $text-light;
  cursor: pointer;
  position: relative;
  transition: all 0.3s ease;
  border-radius: 6px;

  &:hover {
    background: rgba(16, 185, 129, 0.05);
    color: $primary-color;
  }

  &.active {
    color: $primary-color;
    font-weight: 600;
    background: rgba(16, 185, 129, 0.1);
  }
}

// 人脸识别相关
.face-login-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}

.face-video {
  width: 100%;
  max-width: 320px;
  border-radius: 12px;
  background: #000;
  border: 2px solid $border-color;
}

.face-tips {
  color: $text-light;
  font-size: 14px;
  text-align: center;
  margin-bottom: 10px;
}

.face-login-buttons {
  display: flex;
  gap: 12px;
  width: 100%;
  margin-top: 10px;
  
  .cancel-btn {
    flex: 1;
    height: 44px;
    font-size: 15px;
    font-weight: 600;
    border-radius: 10px;
    border: 2px solid $border-color;
    background: #ffffff;
    color: $text-dark;
    
    &:hover {
      border-color: $primary-color;
      color: $primary-color;
    }
  }
  
  .submit-btn {
    flex: 1;
    height: 44px;
    font-size: 15px;
    font-weight: 600;
    border-radius: 10px;
    background: linear-gradient(135deg, $primary-color 0%, $primary-dark 100%);
    color: white;
    border: none;
    
    &:hover:not(:disabled) {
      box-shadow: 0 8px 20px rgba(16, 185, 129, 0.3);
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .dialog-container {
    width: 90%;
    max-width: 400px;
    padding: 24px 20px;
  }

  .form-container .form-title {
    font-size: 18px;
    margin-bottom: 20px;
  }

  .tab-btn {
    font-size: 14px;
    padding: 8px 0;
  }

  .submit-btn,
  .face-login-btn {
    height: 40px;
    font-size: 14px;
  }
}
</style>

