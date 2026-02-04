<template>
  <Teleport to="body">
    <transition name="dialog-fade">
      <div v-if="visible" class="dialog-overlay">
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
            <!-- 登录提示图标（放在文字旁边） -->
            <el-icon v-if="activeTab === 'login'" class="info-icon" @click="showLoginInfoDialog = true" title="点击查看登录说明">
              <InfoFilled />
            </el-icon>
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
                <div class="icon-item" @click="loginType = 'email'" title="邮箱验证码登录">
                  <svg t="1762478676511" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" width="32" height="32">
                    <path d="M714.643 355.676H317.194a4.392 4.392 0 0 0-4.411 4.411c0 1.348 0.615 2.634 1.717 3.492l193.331 150.39a13.157 13.157 0 0 0 16.235 0l193.271-150.39a4.406 4.406 0 0 0 0.795-6.188 4.399 4.399 0 0 0-3.489-1.715z" fill="#3982C5"></path>
                    <path d="M512 64.5c-247.407 0-448 200.576-448 448 0 247.404 200.593 448 448 448s448-200.596 448-448c0-247.424-200.593-448-448-448z m274.438 644.026c0 10.844-8.76 19.604-19.603 19.604H257.162c-10.844 0-19.603-8.76-19.603-19.604V316.47c0-10.843 8.759-19.603 19.603-19.603h509.674c10.843 0 19.603 8.76 19.603 19.603v392.056z" fill="#3982C5"></path>
                  </svg>
                  <span>邮箱登录</span>
                </div>

                <div class="icon-item" :class="{ 'loading': qqLoginLoading, 'disabled': qqLoginLoading }" @click="!qqLoginLoading && handleQQLogin()" :title="qqLoginLoading ? '正在处理...' : 'QQ登录'">
                  <!-- QQ图标留空，用户自己准备 -->
                    <svg t="1769482901348" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="2556" width="200" height="200"><path d="M512 0c282.784 0 512 229.216 512 512s-229.216 512-512 512S0 794.784 0 512 229.216 0 512 0z m0 224c-119.712 0-169.984 104.16-166.784 228.416-18.912 48.128-31.104 77.312-41.76 112.384-22.624 74.464-15.296 105.28-9.696 105.92 11.968 1.504 46.656-56 46.656-56 0 33.28 16.768 76.768 53.12 108.096-17.6 5.504-57.056 20.352-47.68 36.576 7.616 13.12 130.624 8.384 166.112 4.288 35.488 4.096 158.528 8.864 166.08-4.288 9.408-16.16-30.144-31.04-47.648-36.576 36.352-31.392 53.12-74.88 53.12-108.096 0 0 34.688 57.504 46.688 56 5.664-0.736 12.96-31.52-9.664-105.92-10.656-34.944-22.912-64.32-41.728-112.384C681.728 326.144 630.336 224 511.968 224z" fill="#80A6FF" p-id="2557"></path></svg>
                  <span>{{ qqLoginLoading ? '处理中...' : 'QQ登录' }}</span>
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
                    :disabled="smsCodeCountdown > 0 || !smsLoginForm.phone || smsCodeSending"
                    class="code-btn"
                    :loading="smsCodeSending"
                  >
                    {{ smsCodeCountdown > 0 ? `${smsCodeCountdown}秒后重发` : '获取验证码' }}
                  </el-button>
                </div>
                <div v-if="sentSmsPhone" class="code-tip">
                  验证码已发送至 {{ sentSmsPhone }}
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

            <!-- 邮箱验证码登录表单 -->
            <el-form v-if="loginType === 'email'" ref="emailLoginFormRef" :rules="emailLoginRules" :model="emailLoginForm" label-width="0">
              <!-- 邮箱 -->
              <el-form-item prop="email">
                <el-autocomplete
                  v-model="emailLoginForm.email"
                  :fetch-suggestions="queryEmailSuggestions"
                  :trigger-on-focus="false"
                  placeholder="请输入邮箱地址"
                  size="large"
                  class="custom-input email-autocomplete"
                  @select="handleEmailSelect"
                >
                  <template #prefix>
                    <el-icon class="input-icon"><Message /></el-icon>
                  </template>
                </el-autocomplete>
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
                    :disabled="emailCodeCountdown > 0 || emailCodeLoading || !emailLoginForm.email"
                    :loading="emailCodeLoading"
                    class="code-btn"
                  >
                    {{ emailCodeCountdown > 0 ? `${emailCodeCountdown}秒后重发` : '获取验证码' }}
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

              <!-- 切换登录方式 -->
              <div class="auth-link">
                使用密码登录？
                <el-link type="primary" @click="loginType = 'email-password'" class="link-text">
                  邮箱密码登录
                </el-link>
              </div>

<!--              &lt;!&ndash; 注册链接 &ndash;&gt;
              <div class="auth-link">
                还没有账号？
                <el-link type="primary" @click="activeTab = 'register'" class="link-text">
                  立即注册
                </el-link>
              </div>-->
            </el-form>

            <!-- 邮箱密码登录表单 -->
            <el-form v-if="loginType === 'email-password'" ref="emailPasswordLoginFormRef" :rules="emailPasswordLoginRules" :model="emailPasswordLoginForm" label-width="0">
              <!-- 邮箱 -->
              <el-form-item prop="email">
                <el-autocomplete
                  v-model="emailPasswordLoginForm.email"
                  :fetch-suggestions="queryEmailSuggestions"
                  :trigger-on-focus="false"
                  placeholder="请输入邮箱地址"
                  size="large"
                  class="custom-input email-autocomplete"
                  @select="handleEmailSelect"
                >
                  <template #prefix>
                    <el-icon class="input-icon"><Message /></el-icon>
                  </template>
                </el-autocomplete>
              </el-form-item>

              <!-- 密码 -->
              <el-form-item prop="password">
                <el-input
                  v-model="emailPasswordLoginForm.password"
                  size="large"
                  type="password"
                  show-password
                  placeholder="请输入密码"
                  class="custom-input"
                  @keyup.enter="handleEmailPasswordLogin"
                >
                  <template #prefix>
                    <el-icon class="input-icon"><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <!-- 登录按钮 -->
              <el-form-item>
                <el-button
                  size="large"
                  @click="handleEmailPasswordLogin"
                  class="submit-btn"
                  :loading="loginLoading"
                >
                  立即登录
                </el-button>
              </el-form-item>

              <!-- 切换登录方式 -->
              <div class="auth-link">
                使用验证码登录？
                <el-link type="primary" @click="loginType = 'email'" class="link-text">
                  邮箱验证码登录
                </el-link>
              </div>

<!--              &lt;!&ndash; 注册链接 &ndash;&gt;
              <div class="auth-link">
                还没有账号？
                <el-link type="primary" @click="activeTab = 'register'" class="link-text">
                  立即注册
                </el-link>
              </div>-->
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

    <!-- 登录说明对话框 -->
    <Teleport to="body">
      <transition name="dialog-fade">
        <div v-if="showLoginInfoDialog" class="dialog-overlay" @click.self="showLoginInfoDialog = false">
          <div class="dialog-container info-dialog" @click.stop>
            <!-- 关闭按钮 -->
            <button class="close-btn" @click="showLoginInfoDialog = false">
              <el-icon><Close /></el-icon>
            </button>
            <!-- 标题 -->
            <div class="dynamic-title">
              <el-icon class="info-title-icon"><InfoFilled /></el-icon>
              <span>登录说明</span>
            </div>
            
            <div class="info-content">
              <div class="info-section">
                <h3 class="info-section-title">
                  <el-icon><User /></el-icon>
                  登录方式
                </h3>
                <p class="info-text">
                  <strong>手机号密码登录：</strong>使用手机号和您设置的密码登录（需图形验证码）。
                </p>
                <p class="info-text">
                  <strong>手机号验证码登录：</strong>使用手机号和短信验证码登录，系统会自动创建密码。
                </p>
                <p class="info-text">
                  <strong>邮箱验证码登录：</strong>使用邮箱和邮箱验证码登录，系统会自动生成账号和密码。
                </p>
                <p class="info-text">
                  <strong>邮箱密码登录：</strong>使用邮箱和密码登录，与账号密码登录不同，仅适用于通过邮箱验证码登录创建的账号。
                </p>
                <p class="info-text">
                  <strong>人脸识别登录：</strong>使用已注册的人脸信息进行登录，需先在个人中心完成人脸注册。
                </p>
                <p class="info-text">
                  <strong>QQ登录：</strong>使用QQ账号快速登录，首次登录需要绑定邮箱账号。
                </p>
                <p class="info-text">
                  <strong>注册账号：</strong>使用手机号注册，密码由您自己设置。
                </p>
              </div>

              <div class="info-section">
                <h3 class="info-section-title">
                  <el-icon><InfoFilled /></el-icon>
                  账号说明
                </h3>
                <p class="info-text">
                  系统以<strong>手机号作为唯一标识</strong>。邮箱登录时，如未绑定手机号，系统会自动生成账号标识（不符合常规手机号格式）。在个人中心可查看账号类型。
                </p>
              </div>
            </div>

            <div class="info-dialog-footer">
              <el-button type="primary" @click="showLoginInfoDialog = false" size="large" class="submit-btn">
                我知道了
              </el-button>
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

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              @click="handlePhoneRecovery"
              class="submit-btn"
              :loading="recoveryLoading"
              style="width: 100%"
            >
              找回密码
            </el-button>
          </el-form-item>
        </el-form>

        <!-- 邮箱找回表单 -->
        <el-form v-if="recoveryType === 'email'" ref="emailRecoveryFormRef" :rules="emailRecoveryRules" :model="emailRecoveryForm" label-width="0">
          <el-form-item prop="email">
            <el-autocomplete
              v-model="emailRecoveryForm.email"
              :fetch-suggestions="queryEmailSuggestions"
              :trigger-on-focus="false"
              placeholder="请输入邮箱地址"
              size="large"
              class="custom-input email-autocomplete"
              @select="handleEmailSelect"
            >
              <template #prefix>
                <el-icon class="input-icon"><Message /></el-icon>
              </template>
            </el-autocomplete>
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
                :disabled="emailRecoveryCountdown > 0 || emailRecoveryLoading || !emailRecoveryForm.email"
                :loading="emailRecoveryLoading"
                class="code-btn"
              >
                {{ emailRecoveryCountdown > 0 ? `${emailRecoveryCountdown}秒后重发` : '获取验证码' }}
              </el-button>
            </div>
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
              找回密码
            </el-button>
          </el-form-item>
        </el-form>
            </div>
          </div>
        </div>
      </transition>

    <!-- 密码显示弹窗 -->
    <Teleport to="body">
      <transition name="dialog-fade">
        <div v-if="showPasswordDialog" class="dialog-overlay" @click.self="showPasswordDialog = false">
          <div class="dialog-container password-dialog" @click.stop>
            <!-- 关闭按钮 -->
            <button class="close-btn" @click="showPasswordDialog = false">
              <el-icon><Close /></el-icon>
            </button>
            <!-- 标题 -->
            <div class="dynamic-title">
              <img :src="systemLogo" alt="logo" class="title-logo" />
              <span>密码重置成功</span>
            </div>

            <div class="password-display-container">
              <div class="password-warning">
                <el-icon class="warning-icon"><WarningFilled /></el-icon>
                <p>请谨慎保管您的新密码，关闭此窗口后将无法再次查看</p>
              </div>
              <div class="password-display">
                <label>您的新密码：</label>
                <div class="password-value">
                  <span class="password-text">{{ recoveredPassword }}</span>
                  <el-button
                    text
                    @click="copyPassword"
                    class="copy-btn"
                  >
                    <el-icon><DocumentCopy /></el-icon>
                    复制
                  </el-button>
                </div>
              </div>
              <div class="password-tips">
                <p>• 请立即使用新密码登录</p>
                <p>• 登录后建议立即修改密码</p>
                <p>• 请妥善保管密码，避免泄露</p>
              </div>
            </div>

            <div class="dialog-footer">
              <el-button
                type="primary"
                size="large"
                @click="showPasswordDialog = false"
                class="submit-btn"
                style="width: 100%"
              >
                我知道了
              </el-button>
            </div>
          </div>
        </div>
      </transition>
    </Teleport>

    <!-- 封禁提示弹窗 -->
    <Teleport to="body">
      <el-dialog
        v-model="showBanDialog"
        title="账号已被封禁"
        width="500px"
        :close-on-click-modal="false"
        :close-on-press-escape="false"
        :show-close="false"
        center
        class="ban-dialog"
      >
        <div class="ban-dialog-content">
          <div class="ban-icon">
            <i class="fas fa-ban"></i>
          </div>
          <div class="ban-message">
            <p class="ban-title">您的账号已被封禁</p>
            <p v-if="banInfo.reason" class="ban-reason">
              <strong>封禁理由：</strong>{{ banInfo.reason }}
            </p>
            <p v-if="banInfo.until" class="ban-time">
              <strong>封禁至：</strong>{{ formatBanTime(banInfo.until) }}
            </p>
            <p v-else-if="banInfo.reason" class="ban-time">
              <strong>封禁类型：</strong>永久封禁
            </p>
            <div class="ban-appeal">
              <p>如需申诉，请联系官方：</p>
              <p class="contact-email">
                <i class="fas fa-envelope"></i>
                <a href="mailto:rayson_sun@foxmail.com">rayson_sun@foxmail.com</a>
              </p>
            </div>
          </div>
        </div>
        <template #footer>
          <el-button type="primary" @click="closeBanDialog">我知道了</el-button>
        </template>
      </el-dialog>
    </Teleport>

    <!-- QQ绑定对话框 -->
    <Teleport to="body">
      <transition name="dialog-fade">
        <div v-if="showQQBindDialog" class="dialog-overlay" @click.self="showQQBindDialog = false">
          <div class="dialog-container" @click.stop>
            <!-- 关闭按钮 -->
            <button class="close-btn" @click="showQQBindDialog = false">
              <el-icon><Close /></el-icon>
            </button>
            <!-- 标题 -->
            <div class="dynamic-title">
              <img :src="systemLogo" alt="logo" class="title-logo" />
              <span>绑定QQ账号</span>
            </div>
            
            <div class="qq-bind-container">
              <div v-if="qqBindInfo.qqNickname" class="qq-info">
                <img v-if="qqBindInfo.qqAvatar" :src="qqBindInfo.qqAvatar" alt="QQ头像" class="qq-avatar" />
                <p class="qq-nickname">QQ昵称：{{ qqBindInfo.qqNickname }}</p>
              </div>
              
              <div class="bind-tips">
                <el-icon class="tips-icon"><InfoFilled /></el-icon>
                <p class="tips-text">请输入邮箱地址进行绑定：</p>
                <ul class="tips-list">
                  <li>如果邮箱已注册，将绑定到已有账号</li>
                  <li>如果邮箱未注册，将自动创建新账号并绑定</li>
                </ul>
              </div>
              
              <el-form ref="qqBindFormRef" :rules="qqBindRules" :model="qqBindForm" label-width="0">
                <el-form-item prop="email">
                  <el-autocomplete
                    v-model="qqBindForm.email"
                    :fetch-suggestions="queryEmailSuggestions"
                    :trigger-on-focus="false"
                    placeholder="请输入邮箱地址"
                    size="large"
                    class="custom-input email-autocomplete"
                    @select="handleEmailSelect"
                  >
                    <template #prefix>
                      <el-icon class="input-icon"><Message /></el-icon>
                    </template>
                  </el-autocomplete>
                </el-form-item>

                <el-form-item prop="code">
                  <div class="captcha-wrapper">
                    <el-input
                      v-model="qqBindForm.code"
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
                      @click="sendQQBindCode"
                      :disabled="qqBindCodeCountdown > 0 || qqBindCodeLoading || !qqBindForm.email"
                      :loading="qqBindCodeLoading"
                      class="code-btn"
                    >
                      {{ qqBindCodeCountdown > 0 ? `${qqBindCodeCountdown}秒后重发` : '获取验证码' }}
                    </el-button>
                  </div>
                </el-form-item>

                <el-form-item>
                  <el-button
                    type="primary"
                    size="large"
                    @click="handleQQBind"
                    class="submit-btn"
                    :loading="qqBindLoading"
                    style="width: 100%"
                  >
                    确认绑定
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
          </div>
        </div>
      </transition>
    </Teleport>
  </Teleport>
</template>

<script setup>
import { ref, reactive, watch, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { User, Lock, Picture, Phone, Key, Close, Message, ArrowLeft, InfoFilled, DocumentCopy, View, WarningFilled, Loading } from '@element-plus/icons-vue'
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
const loginType = ref('phone') // 'phone'、'sms'、'email' 或 'email-password'

// 获取标题文本
const getTitleText = () => {
  if (activeTab.value === 'register') {
    return '欢迎注册'
  }
  if (loginType.value === 'phone') {
    return '密码登录'
  } else if (loginType.value === 'email') {
    return '邮箱验证码登录'
  } else if (loginType.value === 'email-password') {
    return '邮箱密码登录'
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
const emailPasswordLoginForm = reactive({
  email: '',
  password: ''
})
const emailPasswordLoginFormRef = ref()
const loginCaptchaKey = ref('')
const loginCaptchaUrl = ref('')
const loginLoading = ref(false)
const emailCodeCountdown = ref(0)
const emailCodeLoading = ref(false)
const smsCodeCountdown = ref(0)
const sentSmsPhone = ref('')
const smsCodeSending = ref(false)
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
const registerCountdown = ref(240)
const sentPhone = ref('')
const registerLoading = ref(false)

// 人脸识别相关
const faceLoginVisible = ref(false)
const videoRef = ref(null)
const canvasRef = ref(null)
const isRecognizing = ref(false)
const faceStream = ref(null)

// 登录说明对话框
const showLoginInfoDialog = ref(false)

// 忘记密码相关
const forgotPasswordVisible = ref(false)
const recoveryType = ref('phone') // 'phone' 或 'email'
const phoneRecoveryFormRef = ref()
const emailRecoveryFormRef = ref()
const phoneRecoveryForm = reactive({
  phone: '',
  code: ''
})
const emailRecoveryForm = reactive({
  email: '',
  code: ''
})
const phoneRecoveryCountdown = ref(0)
const emailRecoveryCountdown = ref(0)
const emailRecoveryLoading = ref(false)
const recoveryLoading = ref(false)
let phoneRecoveryTimer = null
let emailRecoveryTimer = null

// 密码显示弹窗
const showPasswordDialog = ref(false)
const recoveredPassword = ref('')

// 封禁提示相关
const showBanDialog = ref(false)
const banInfo = reactive({
  reason: '',
  until: null
})

// QQ登录相关
const qqLoginLoading = ref(false)
const showQQBindDialog = ref(false)
const qqBindInfo = reactive({
  openid: '',
  qqNickname: '',
  qqAvatar: ''
})
const qqBindFormRef = ref()
const qqBindForm = reactive({
  email: '',
  code: ''
})
const qqBindCodeCountdown = ref(0)
const qqBindCodeLoading = ref(false)
const qqBindLoading = ref(false)
let qqBindCodeTimer = null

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

const emailPasswordLoginRules = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少为6位', trigger: 'blur' }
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
  ]
}

const qqBindRules = {
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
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
      // 立即禁用按钮并开始倒计时（防止重复点击）
      registerCodeDisabled.value = true
      registerCountdown.value = 240
      
      axios.post('/api/auth/sendCode', { phone: registerForm.phone })
        .then((res) => {
          if (res.code === '200') {
            // 检查是否使用了真实短信
            const realSms = res.realSms !== false // 如果realSms为undefined或true，表示使用了真实短信
            
            if (realSms) {
              // 使用真实短信
              ElMessage.success(`验证码已发送至 ${registerForm.phone}`)
            } else {
              // 使用系统生成验证码，显示验证码1分钟
              const codeValue = res.codeValue
              if (codeValue) {
                // 显示验证码消息，持续1分钟
                const codeMessage = ElMessage({
                  message: `验证码：${codeValue}（1分钟内有效）`,
                  type: 'info',
                  duration: 60000, // 60秒 = 1分钟
                  showClose: true,
                  dangerouslyUseHTMLString: false
                })
                
                // 1分钟后自动关闭
                setTimeout(() => {
                  codeMessage.close()
                }, 60000)
              }
              ElMessage.success('验证码已生成')
            }
            sentPhone.value = registerForm.phone
            startRegisterCountdown()
          } else {
            // 发送失败，重置状态
            registerCodeDisabled.value = false
            registerCountdown.value = 240
            ElMessage.error(res.message || '验证码发送失败')
          }
        })
        .catch(error => {
          // 发送失败，重置状态
          registerCodeDisabled.value = false
          registerCountdown.value = 240
          ElMessage.error(error.response?.data?.message || '验证码发送失败')
        })
    } else {
      ElMessage.warning('请先输入正确的手机号')
    }
  })
}

// 注册验证码倒计时
const startRegisterCountdown = () => {
  const timer = setInterval(() => {
    registerCountdown.value--
    registerCodeButtonText.value = `${registerCountdown.value}秒后重发`
    if (registerCountdown.value <= 0) {
      clearInterval(timer)
      registerCodeButtonText.value = '获取验证码'
      registerCountdown.value = 240
      registerCodeDisabled.value = false
    }
  }, 1000)
}

// 登录
const handleLogin = () => {
  loginFormRef.value.validate((valid) => {
    if (valid) {
      // 检查验证码key是否存在
      if (!loginCaptchaKey.value) {
        ElMessage.warning('验证码未初始化，请刷新页面重试')
        refreshLoginCaptcha()
        return
      }
      // 检查验证码是否输入
      if (!loginForm.code || loginForm.code.trim() === '') {
        ElMessage.warning('请输入验证码')
        return
      }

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
          // 登录成功后立即开始获取位置信息（已在userStore.loginSuccess中调用）
          ElMessage.success(res.message)
          handleClose()
          router.push('/healthKnowledge')
        } else {
          ElMessage.error(res.message)
          refreshLoginCaptcha()
        }
      }).catch((error) => {
        refreshLoginCaptcha()
        // 检查是否是封禁错误
        const isBanError = handleBanError(error)
        // 如果不是封禁错误，且错误消息还没有被显示（axios拦截器可能已经显示了），则不再重复显示
        // axios拦截器会自动显示错误消息，这里只需要处理封禁错误
        if (!isBanError && error.response?.data?.message) {
          // 错误消息应该已经被axios拦截器显示了，这里不需要再次显示
          console.error('登录失败:', error)
        }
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

  // 防止重复点击
  if (smsCodeCountdown.value > 0 || smsCodeSending.value) {
    return
  }

  // 立即禁用按钮并开始倒计时（防止重复点击）
  smsCodeSending.value = true
  smsCodeCountdown.value = 240
  smsCodeTimer = setInterval(() => {
    smsCodeCountdown.value--
    if (smsCodeCountdown.value <= 0) {
      clearInterval(smsCodeTimer)
      smsCodeTimer = null
    }
  }, 1000)

  // 发送请求
  axios.post('/api/auth/sendCode', {
    phone: smsLoginForm.phone
  }).then((res) => {
    smsCodeSending.value = false
    if (res.code === '200') {
      // 检查是否使用了真实短信
      const realSms = res.realSms !== false // 如果realSms为undefined或true，表示使用了真实短信
      
      if (realSms) {
        // 使用真实短信
        ElMessage.success('验证码已发送到手机')
      } else {
        // 使用系统生成验证码，显示验证码1分钟
        const codeValue = res.codeValue
        if (codeValue) {
          // 显示验证码消息，持续1分钟
          const codeMessage = ElMessage({
            message: `验证码：${codeValue}（1分钟内有效）`,
            type: 'info',
            duration: 60000, // 60秒 = 1分钟
            showClose: true,
            dangerouslyUseHTMLString: false
          })
          
          // 1分钟后自动关闭
          setTimeout(() => {
            codeMessage.close()
          }, 60000)
        }
        ElMessage.success('验证码已生成')
      }
      sentSmsPhone.value = smsLoginForm.phone
    } else {
      // 发送失败，重置倒计时
      clearInterval(smsCodeTimer)
      smsCodeTimer = null
      smsCodeCountdown.value = 0
      ElMessage.error(res.message || '发送验证码失败')
    }
  }).catch((error) => {
    smsCodeSending.value = false
    // 发送失败，重置倒计时
    clearInterval(smsCodeTimer)
    smsCodeTimer = null
    smsCodeCountdown.value = 0
    console.error('发送短信验证码失败:', error)
    ElMessage.error(error.response?.data?.message || '发送验证码失败，请稍后重试')
  })
}

// 手机号验证码登录
const handleSmsLogin = () => {
  smsLoginFormRef.value.validate((valid) => {
    if (valid) {
      loginLoading.value = true
      axios.post('/api/auth/login-by-phone', {
        phone: smsLoginForm.phone,
        code: smsLoginForm.code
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
          // 业务逻辑错误（如验证码错误等）
          ElMessage.error(res.message || '登录失败')
        }
      }).catch((error) => {
        // 检查是否是封禁错误
        handleBanError(error)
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

  // 防止重复点击
  if (emailCodeLoading.value || emailCodeCountdown.value > 0) {
    return
  }

  // 立即开始倒计时和禁用按钮（乐观更新）
  emailCodeLoading.value = true
  emailCodeCountdown.value = 120
  emailCodeTimer = setInterval(() => {
    emailCodeCountdown.value--
    if (emailCodeCountdown.value <= 0) {
      clearInterval(emailCodeTimer)
      emailCodeTimer = null
    }
  }, 1000)

  // 发送请求
  axios.post('/api/auth/sendEmailCode', {
    email: emailLoginForm.email
  }, {
    timeout: 30000 // 增加超时时间到30秒，因为发送邮件可能需要更长时间
  }).then((res) => {
    if (res.code === '200') {
      ElMessage.success('验证码已发送到您的邮箱，请查收')
    } else {
      // 发送失败，重置倒计时
      clearInterval(emailCodeTimer)
      emailCodeTimer = null
      emailCodeCountdown.value = 0
      ElMessage.error(res.message || '发送验证码失败')
    }
  }).catch((error) => {
    // 发送失败，重置倒计时
    clearInterval(emailCodeTimer)
    emailCodeTimer = null
    emailCodeCountdown.value = 0
    console.error('发送邮箱验证码失败:', error)
    ElMessage.error(error.response?.data?.message || '发送验证码失败，请稍后重试')
  }).finally(() => {
    emailCodeLoading.value = false
  })
}

// 邮箱验证码登录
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
        // 检查是否是封禁错误
        handleBanError(error)
      }).finally(() => {
        loginLoading.value = false
      })
    }
  })
}

// 邮箱密码登录
const handleEmailPasswordLogin = () => {
  emailPasswordLoginFormRef.value.validate((valid) => {
    if (valid) {
      loginLoading.value = true
      axios.post('/api/auth/login-by-email-password', {
        email: emailPasswordLoginForm.email,
        password: emailPasswordLoginForm.password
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
          // 业务逻辑错误（如密码错误等）
          ElMessage.error(res.message || '登录失败')
        }
      }).catch((error) => {
        // 检查是否是封禁错误
        handleBanError(error)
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
  emailRecoveryForm.email = ''
  emailRecoveryForm.code = ''
  // 清理倒计时
  if (phoneRecoveryTimer) {
    clearInterval(phoneRecoveryTimer)
    phoneRecoveryTimer = null
  }
  if (emailRecoveryTimer) {
    clearInterval(emailRecoveryTimer)
    emailRecoveryTimer = null
  }
  phoneRecoveryCountdown.value = 0
  emailRecoveryCountdown.value = 0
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

  // 防止重复点击
  if (phoneRecoveryCountdown.value > 0) {
    return
  }

  // 开始倒计时
  phoneRecoveryCountdown.value = 240
  phoneRecoveryTimer = setInterval(() => {
    phoneRecoveryCountdown.value--
    if (phoneRecoveryCountdown.value <= 0) {
      clearInterval(phoneRecoveryTimer)
      phoneRecoveryTimer = null
    }
  }, 1000)

  axios.post('/api/auth/sendCode', {
    phone: phoneRecoveryForm.phone
  }).then((res) => {
    if (res.code === '200') {
      // 检查是否使用了真实短信
      const realSms = res.realSms !== false // 如果realSms为undefined或true，表示使用了真实短信
      
      if (realSms) {
        // 使用真实短信
        ElMessage.success(`验证码已发送至 ${phoneRecoveryForm.phone}`)
      } else {
        // 使用系统生成验证码，显示验证码1分钟
        const codeValue = res.codeValue
        if (codeValue) {
          // 显示验证码消息，持续1分钟
          const codeMessage = ElMessage({
            message: `验证码：${codeValue}（1分钟内有效）`,
            type: 'info',
            duration: 60000, // 60秒 = 1分钟
            showClose: true,
            dangerouslyUseHTMLString: false
          })
          
          // 1分钟后自动关闭
          setTimeout(() => {
            codeMessage.close()
          }, 60000)
        }
        ElMessage.success('验证码已生成')
      }
    } else {
      // 发送失败，重置倒计时
      clearInterval(phoneRecoveryTimer)
      phoneRecoveryTimer = null
      phoneRecoveryCountdown.value = 0
      ElMessage.error(res.message || '发送验证码失败')
    }
  }).catch((error) => {
    // 发送失败，重置倒计时
    clearInterval(phoneRecoveryTimer)
    phoneRecoveryTimer = null
    phoneRecoveryCountdown.value = 0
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

  // 防止重复点击
  if (emailRecoveryLoading.value || emailRecoveryCountdown.value > 0) {
    return
  }

  // 立即开始倒计时和禁用按钮（乐观更新）
  emailRecoveryLoading.value = true
  emailRecoveryCountdown.value = 120
  emailRecoveryTimer = setInterval(() => {
    emailRecoveryCountdown.value--
    if (emailRecoveryCountdown.value <= 0) {
      clearInterval(emailRecoveryTimer)
      emailRecoveryTimer = null
    }
  }, 1000)

  // 发送请求
  axios.post('/api/auth/sendEmailCode', {
    email: emailRecoveryForm.email
  }, {
    timeout: 30000 // 增加超时时间到30秒，因为发送邮件可能需要更长时间
  }).then((res) => {
    if (res.code === '200') {
      ElMessage.success('验证码已发送到您的邮箱，请查收')
    } else {
      // 发送失败，重置倒计时
      clearInterval(emailRecoveryTimer)
      emailRecoveryTimer = null
      emailRecoveryCountdown.value = 0
      ElMessage.error(res.message || '发送验证码失败')
    }
  }).catch((error) => {
    // 发送失败，重置倒计时
    clearInterval(emailRecoveryTimer)
    emailRecoveryTimer = null
    emailRecoveryCountdown.value = 0
    console.error('发送邮箱验证码失败:', error)
    ElMessage.error(error.response?.data?.message || '发送验证码失败，请稍后重试')
  }).finally(() => {
    emailRecoveryLoading.value = false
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
        source: 'login' // 标识为登录页面调用
      }, {
        headers: { 'Content-Type': 'application/json' }
      }).then((res) => {
        if (res.code === '200' && res.password) {
          // 显示密码弹窗
          recoveredPassword.value = res.password
          forgotPasswordVisible.value = false
          showPasswordDialog.value = true
          // 清空表单
          phoneRecoveryForm.phone = ''
          phoneRecoveryForm.code = ''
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
        source: 'login' // 标识为登录页面调用
      }, {
        headers: { 'Content-Type': 'application/json' }
      }).then((res) => {
        if (res.code === '200' && res.password) {
          // 显示密码弹窗
          recoveredPassword.value = res.password
          forgotPasswordVisible.value = false
          showPasswordDialog.value = true
          // 清空表单
          emailRecoveryForm.email = ''
          emailRecoveryForm.code = ''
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

// 复制密码
const copyPassword = () => {
  navigator.clipboard.writeText(recoveredPassword.value).then(() => {
    ElMessage.success('密码已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败，请手动复制')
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
  // 直接打开人脸识别对话框，不检查手机号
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
      // 识别失败，提示用户未注册人脸
      ElMessage.warning('你没有注册人脸，也就是没有你的人脸信息')
    }
  } catch (error) {
    // 识别失败，提示用户未注册人脸
    const errorMessage = error.response?.data?.message || error.message || ''
    if (errorMessage.includes('未注册人脸') || errorMessage.includes('未找到匹配')) {
      ElMessage.warning('你没有注册人脸，也就是没有你的人脸信息')
    } else {
      ElMessage.error('人脸识别过程出错')
    }
  } finally {
    isRecognizing.value = false
  }
}

// 邮箱自动补全相关
const commonEmailSuffixes = [
  '@qq.com',
  '@163.com',
  '@126.com',
  '@gmail.com',
  '@sina.com',
  '@sina.cn',
  '@sohu.com',
  '@yahoo.com',
  '@outlook.com',
  '@hotmail.com',
  '@foxmail.com',
  '@139.com',
  '@yeah.net',
  '@vip.qq.com',
  '@vip.163.com'
]

// 邮箱自动补全查询函数
const queryEmailSuggestions = (queryString, cb) => {
  if (!queryString || queryString.includes('@')) {
    // 如果已经包含@，或者输入为空，不显示建议
    cb([])
    return
  }
  
  // 生成建议列表
  const suggestions = commonEmailSuffixes.map(suffix => ({
    value: queryString + suffix
  }))
  
  cb(suggestions)
}

// 处理邮箱选择
const handleEmailSelect = (item) => {
  // 选择后自动聚焦到下一个输入框或按钮
  // 这里可以添加额外的逻辑，比如自动聚焦到验证码输入框
}

// QQ登录相关方法
const handleQQLogin = async () => {
  try {
    qqLoginLoading.value = true
    
    // 1. 获取QQ授权URL
    const response = await axios.get('/api/auth/qq/authorize')
    if (response.code !== '200') {
      ElMessage.error(response.message || '获取QQ授权URL失败')
      qqLoginLoading.value = false
      return
    }
    
    const authorizeUrl = response.authorizeUrl
    
    // 2. 打开QQ授权页面（新窗口）
    const width = 600
    const height = 700
    const left = (window.screen.width - width) / 2
    const top = (window.screen.height - height) / 2
    
    const qqWindow = window.open(
      authorizeUrl,
      'QQ登录',
      `width=${width},height=${height},left=${left},top=${top},toolbar=no,menubar=no,scrollbars=yes,resizable=yes,location=no,status=no`
    )
    
    if (!qqWindow) {
      ElMessage.error('无法打开QQ登录窗口，请检查浏览器弹窗设置')
      qqLoginLoading.value = false
      return
    }
    
    // 3. 监听message事件（用于接收QQ回调的code）
    // 注意：后端回调接口 /api/auth/callback/qq 返回HTML页面，通过postMessage发送code
    let checkClosed = null
    
    const messageHandler = (event) => {
      // 验证消息来源（生产环境应该验证origin）
      if (event.data && event.data.type === 'QQ_LOGIN_CALLBACK') {
        window.removeEventListener('message', messageHandler)
        if (checkClosed) {
          clearInterval(checkClosed)
        }
        if (qqWindow && !qqWindow.closed) {
          qqWindow.close()
        }
        
        if (event.data.error) {
          // 处理错误
          qqLoginLoading.value = false
          ElMessage.error(event.data.errorDescription || event.data.error || 'QQ登录失败')
          return
        }
        
        const code = event.data.code
        if (code) {
          processQQLogin(code)
        } else {
          qqLoginLoading.value = false
          ElMessage.error('获取授权码失败')
        }
      }
    }
    
    window.addEventListener('message', messageHandler)
    
    // 4. 监听窗口关闭（用户手动关闭）
    checkClosed = setInterval(() => {
      if (qqWindow.closed) {
        clearInterval(checkClosed)
        window.removeEventListener('message', messageHandler)
        qqLoginLoading.value = false
      }
    }, 500)
    
    // 5. 设置超时清理（5分钟）
    setTimeout(() => {
      if (qqWindow && !qqWindow.closed) {
        qqWindow.close()
      }
      if (checkClosed) {
        clearInterval(checkClosed)
      }
      window.removeEventListener('message', messageHandler)
      qqLoginLoading.value = false
    }, 300000)
    
  } catch (error) {
    console.error('QQ登录失败:', error)
    ElMessage.error(error.response?.data?.message || 'QQ登录失败，请稍后重试')
    qqLoginLoading.value = false
  }
}

// 处理QQ登录
const processQQLogin = async (code) => {
  try {
    qqLoginLoading.value = true
    
    const response = await axios.post('/api/auth/login-by-qq', {
      code: code
    })
    
    // 处理Result格式的响应
    if (response && (response.code === '200' || response.success === true)) {
      const data = response.data || response
      
      // 检查是否需要绑定
      if (data.needBind === true) {
        // 显示绑定对话框
        qqBindInfo.openid = data.openid || ''
        qqBindInfo.qqNickname = data.qqNickname || ''
        qqBindInfo.qqAvatar = data.qqAvatar || ''
        qqBindForm.email = ''
        qqBindForm.code = ''
        showQQBindDialog.value = true
        qqLoginLoading.value = false
        return
      }
      
      // 登录成功
      const token = data.token
      const user = data.user
      
      if (token && user) {
        sessionStorage.setItem('token', token)
        sessionStorage.setItem('userInfo', JSON.stringify(user))
        sessionStorage.setItem('userId', user.id)
        userStore.loginSuccess(token, user)
        ElMessage.success(response.message || 'QQ登录成功')
        handleClose()
        router.push('/healthKnowledge')
      } else {
        ElMessage.error('登录失败：无法获取用户信息')
      }
    } else {
      ElMessage.error(response.message || 'QQ登录失败')
    }
  } catch (error) {
    console.error('QQ登录处理失败:', error)
    const errorMessage = error.response?.data?.message || error.message || 'QQ登录失败'
    
    // 检查是否是封禁错误
    const isBanError = handleBanError(error)
    if (!isBanError) {
      ElMessage.error(errorMessage)
    }
  } finally {
    qqLoginLoading.value = false
  }
}

// 发送QQ绑定验证码
const sendQQBindCode = () => {
  if (!qqBindForm.email) {
    ElMessage.warning('请输入邮箱地址')
    return
  }

  const emailRegex = /^[A-Za-z0-9+_.-]+@(.+)$/
  if (!emailRegex.test(qqBindForm.email)) {
    ElMessage.error('请输入正确的邮箱格式')
    return
  }

  // 防止重复点击
  if (qqBindCodeLoading.value || qqBindCodeCountdown.value > 0) {
    return
  }

  // 立即开始倒计时和禁用按钮
  qqBindCodeLoading.value = true
  qqBindCodeCountdown.value = 120
  qqBindCodeTimer = setInterval(() => {
    qqBindCodeCountdown.value--
    if (qqBindCodeCountdown.value <= 0) {
      clearInterval(qqBindCodeTimer)
      qqBindCodeTimer = null
    }
  }, 1000)

  // 发送请求
  axios.post('/api/auth/sendEmailCode', {
    email: qqBindForm.email
  }, {
    timeout: 30000
  }).then((res) => {
    if (res.code === '200') {
      ElMessage.success('验证码已发送到您的邮箱，请查收')
    } else {
      // 发送失败，重置倒计时
      clearInterval(qqBindCodeTimer)
      qqBindCodeTimer = null
      qqBindCodeCountdown.value = 0
      ElMessage.error(res.message || '发送验证码失败')
    }
  }).catch((error) => {
    // 发送失败，重置倒计时
    clearInterval(qqBindCodeTimer)
    qqBindCodeTimer = null
    qqBindCodeCountdown.value = 0
    console.error('发送邮箱验证码失败:', error)
    ElMessage.error(error.response?.data?.message || '发送验证码失败，请稍后重试')
  }).finally(() => {
    qqBindCodeLoading.value = false
  })
}

// 处理QQ绑定
const handleQQBind = () => {
  qqBindFormRef.value.validate((valid) => {
    if (valid) {
      qqBindLoading.value = true
      axios.post('/api/auth/bind-qq', {
        openid: qqBindInfo.openid,
        email: qqBindForm.email,
        code: qqBindForm.code,
        qqNickname: qqBindInfo.qqNickname,
        qqAvatar: qqBindInfo.qqAvatar
      }, {
        headers: { 'Content-Type': 'application/json' }
      }).then((res) => {
        // 处理Result格式的响应
        if (res && (res.code === '200' || res.success === true)) {
          const data = res.data || res
          const token = data.token
          const user = data.user
          
          if (token && user) {
            sessionStorage.setItem('token', token)
            sessionStorage.setItem('userInfo', JSON.stringify(user))
            sessionStorage.setItem('userId', user.id)
            userStore.loginSuccess(token, user)
            ElMessage.success(res.message || 'QQ绑定成功')
            showQQBindDialog.value = false
            handleClose()
            router.push('/healthKnowledge')
          } else {
            ElMessage.error('绑定失败：无法获取用户信息')
          }
        } else {
          ElMessage.error(res.message || 'QQ绑定失败')
        }
      }).catch((error) => {
        console.error('QQ绑定失败:', error)
        const errorMessage = error.response?.data?.message || error.message || 'QQ绑定失败'
        ElMessage.error(errorMessage)
      }).finally(() => {
        qqBindLoading.value = false
      })
    }
  })
}

// 封禁相关函数
// 统一的封禁错误处理函数
const handleBanError = (error) => {
  const errorMessage = error?.response?.data?.message || error?.message || ''
  if (errorMessage.includes('封禁') || errorMessage.includes('被封禁')) {
    // 解析封禁信息
    banInfo.reason = extractBanReason(errorMessage)
    banInfo.until = extractBanUntil(errorMessage)
    showBanDialog.value = true
    // 阻止默认错误提示（因为我们已经显示了封禁对话框）
    return true
  } else {
    // 非封禁错误，让axios拦截器处理
    console.error('登录失败:', error)
    return false
  }
}

const extractBanReason = (message) => {
  const reasonMatch = message.match(/原因[：:]([^，,]+)/)
  return reasonMatch ? reasonMatch[1].trim() : ''
}

const extractBanUntil = (message) => {
  const untilMatch = message.match(/封禁至[：:]([^，,]+)/)
  return untilMatch ? untilMatch[1].trim() : null
}

const formatBanTime = (timeStr) => {
  if (!timeStr) return ''
  try {
    const date = new Date(timeStr)
    return date.toLocaleString('zh-CN', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    })
  } catch (e) {
    return timeStr
  }
}

const closeBanDialog = () => {
  showBanDialog.value = false
  banInfo.reason = ''
  banInfo.until = null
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
    } else {
      // 重置登录表单
      loginForm.phone = ''
      loginForm.password = ''
      loginForm.code = ''
      smsLoginForm.phone = ''
      smsLoginForm.code = ''
      sentSmsPhone.value = ''
      smsCodeSending.value = false
      emailLoginForm.email = ''
      emailLoginForm.code = ''
      emailPasswordLoginForm.email = ''
      emailPasswordLoginForm.password = ''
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
  // 清理QQ绑定验证码倒计时
  if (qqBindCodeTimer) {
    clearInterval(qqBindCodeTimer)
    qqBindCodeTimer = null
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
    flex-shrink: 0;

    &:hover {
      color: $primary-color;
      transform: translateX(-2px);
    }
  }

  .title-logo {
    width: 28px;
    height: 28px;
    flex-shrink: 0;
  }

  span {
    color: $primary-color;
    font-size: 20px;
    font-weight: 600;
    letter-spacing: 1px;
    flex-shrink: 0;
  }

  .info-icon {
    cursor: pointer;
    font-size: 18px;
    color: #f59e0b;
    transition: all 0.3s ease;
    flex-shrink: 0;
    margin-left: 4px; // 紧贴文字

    &:hover {
      color: #d97706;
      transform: scale(1.1);
    }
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

// 邮箱自动补全样式
.email-autocomplete {
  width: 100%;

  :deep(.el-autocomplete-suggestion) {
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(16, 185, 129, 0.15);
    border: 1px solid $border-color;
  }

  :deep(.el-autocomplete-suggestion__list) {
    padding: 4px 0;
  }

  :deep(.el-autocomplete-suggestion__list li) {
    padding: 8px 14px;
    color: $text-dark;
    font-size: 14px;
    transition: all 0.2s ease;

    &:hover {
      background: rgba(16, 185, 129, 0.1);
      color: $primary-color;
    }

    &.highlighted {
      background: rgba(16, 185, 129, 0.15);
      color: $primary-color;
      font-weight: 500;
    }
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

// 登录说明对话框样式
.info-dialog {
  max-width: 420px;
  width: 85%;
}

.info-content {
  max-height: 50vh;
  overflow-y: auto;
  padding-right: 8px;
  margin-bottom: 16px;

  &::-webkit-scrollbar {
    width: 6px;
  }

  &::-webkit-scrollbar-thumb {
    background: $primary-color;
    border-radius: 3px;
  }
}

.info-section {
  margin-bottom: 18px;

  &:last-child {
    margin-bottom: 0;
  }
}

.info-section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: $primary-color;
  margin: 0 0 10px 0;

  .el-icon {
    font-size: 16px;
  }
}

.info-text {
  font-size: 13px;
  line-height: 1.7;
  color: $text-dark;
  margin: 0;
  text-align: justify;

  strong {
    color: $primary-color;
    font-weight: 600;
  }
}

.info-title-icon {
  font-size: 24px;
  color: #f59e0b;
}

.info-dialog-footer {
  display: flex;
  justify-content: center;
  padding-top: 12px;
  border-top: 1px solid $border-color;

  .submit-btn {
    width: 100%;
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

  // 动态标题移动端适配
  .dynamic-title {
    gap: 8px;
    margin-bottom: 20px;
    padding-bottom: 12px;
  }

  .dynamic-title .back-icon {
    font-size: 18px;
  }

  .dynamic-title .title-logo {
    width: 24px;
    height: 24px;
  }

  .dynamic-title span {
    font-size: 18px;
  }

  .dynamic-title .info-icon {
    font-size: 16px;
    margin-left: 3px;
  }

  // 登录说明对话框移动端适配
  .info-dialog {
    width: 90%;
    max-width: 380px;
    padding: 20px 16px;
  }

  .info-content {
    max-height: 50vh;
    margin-bottom: 16px;
  }

  .info-section {
    margin-bottom: 16px;
  }

  .info-section-title {
    font-size: 14px;
    margin-bottom: 8px;
    gap: 6px;

    .el-icon {
      font-size: 15px;
    }
  }

  .info-text {
    font-size: 12px;
    line-height: 1.6;
  }

  .info-title-icon {
    font-size: 20px;
  }

  .info-dialog-footer {
    padding-top: 12px;

    .submit-btn {
      height: 40px;
      font-size: 14px;
    }
  }
}

@media (max-width: 480px) {
  .dialog-container {
    width: 92%;
    max-width: 92%;
    padding: 20px 16px;
  }

  // 动态标题小屏移动端适配
  .dynamic-title {
    gap: 6px;
    margin-bottom: 16px;
    padding-bottom: 10px;
  }

  .dynamic-title .back-icon {
    font-size: 16px;
  }

  .dynamic-title .title-logo {
    width: 22px;
    height: 22px;
  }

  .dynamic-title span {
    font-size: 16px;
  }

  .dynamic-title .info-icon {
    font-size: 15px;
    margin-left: 2px;
  }

  // 登录说明对话框小屏移动端适配
  .info-dialog {
    width: 92%;
    max-width: 92%;
    padding: 16px 12px;
  }

  .info-content {
    max-height: 45vh;
    margin-bottom: 12px;
  }

  .info-section {
    margin-bottom: 14px;
  }

  .info-section-title {
    font-size: 13px;
    margin-bottom: 6px;
    gap: 5px;

    .el-icon {
      font-size: 14px;
    }
  }

  .info-text {
    font-size: 11px;
    line-height: 1.5;
  }

  .info-title-icon {
    font-size: 18px;
  }

  .info-dialog-footer {
    padding-top: 10px;

    .submit-btn {
      height: 38px;
      font-size: 13px;
    }
  }
}

/* 封禁提示弹窗样式 */
:deep(.ban-dialog) {
  .el-dialog__header {
    background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
    padding: 20px 24px;
    border-bottom: 2px solid #fca5a5;
  }
  
  .el-dialog__title {
    color: #dc2626;
    font-weight: 700;
    font-size: 20px;
    display: flex;
    align-items: center;
    gap: 8px;
  }
  
  .el-dialog__body {
    padding: 24px;
  }
  
  .el-dialog__footer {
    padding: 16px 24px;
    border-top: 1px solid #f3f4f6;
  }
}

.ban-dialog-content {
  text-align: center;
}

.ban-icon {
  font-size: 64px;
  color: #dc2626;
  margin-bottom: 20px;
  animation: shake 0.5s ease-in-out;
}

.ban-message {
  text-align: left;
  color: #374151;
}

.ban-title {
  font-size: 18px;
  font-weight: 700;
  color: #dc2626;
  margin: 0 0 16px 0;
  text-align: center;
}

.ban-reason,
.ban-time {
  margin: 12px 0;
  padding: 12px;
  background: #fef2f2;
  border-left: 4px solid #dc2626;
  border-radius: 6px;
  font-size: 14px;
  line-height: 1.6;
}

.ban-reason strong,
.ban-time strong {
  color: #991b1b;
}

.ban-appeal {
  margin-top: 20px;
  padding: 16px;
  background: #f0fdf4;
  border-radius: 8px;
  border: 1px solid #bbf7d0;
}

.ban-appeal p {
  margin: 8px 0;
  font-size: 14px;
  color: #374151;
}

.contact-email {
  margin-top: 12px !important;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 16px !important;
  font-weight: 600;
}

.contact-email i {
  color: #16a34a;
}

.contact-email a {
  color: #16a34a;
  text-decoration: none;
  transition: all 0.3s ease;
}

.contact-email a:hover {
  color: #059669;
  text-decoration: underline;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-10px); }
  75% { transform: translateX(10px); }
}
// 密码显示弹窗样式
.password-dialog {
  width: 400px;
}

.password-display-container {
  padding: 20px 0;
}

.password-warning {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: #fff7e6;
  border-radius: 8px;
  border-left: 4px solid #faad14;
  margin-bottom: 20px;
  color: #faad14;
  font-size: 13px;
}

.warning-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.password-display {
  margin-bottom: 20px;
}

.password-display label {
  display: block;
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
  font-weight: 500;
}

.password-value {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 8px;
  border: 2px solid #e4e7ed;
}

.password-text {
  flex: 1;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  font-family: 'Courier New', monospace;
  letter-spacing: 2px;
  user-select: all;
}

.copy-btn {
  flex-shrink: 0;
  color: $primary-color;
  padding: 4px 8px;
}

.password-tips {
  padding: 12px;
  background: #f0f9ff;
  border-radius: 8px;
  border-left: 4px solid #409EFF;
}

.password-tips p {
  margin: 6px 0;
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}

// 人脸找回样式
.face-recovery-container {
  padding: 20px 0;
}

.face-recovery-tips {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: #f0f9ff;
  border-radius: 8px;
  border-left: 4px solid #409EFF;
  margin-bottom: 20px;
  color: #409EFF;
  font-size: 13px;
}

.face-recovery-video-container {
  position: relative;
  width: 100%;
  max-width: 320px;
  margin: 0 auto 20px;
  border-radius: 12px;
  overflow: hidden;
  background: #000;
  border: 2px solid #e4e7ed;
}

.face-recovery-video {
  width: 100%;
  height: auto;
  display: block;
}

.face-recovery-canvas {
  display: none;
}

// 找回方式切换按钮样式
.recovery-type-switch {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
  padding: 4px;
  background: #f5f7fa;
  border-radius: 8px;
}

.recovery-type-btn {
  flex: 1;
  padding: 10px 16px;
  border: none;
  background: transparent;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  cursor: pointer;
  transition: all 0.3s ease;
}

.recovery-type-btn:hover {
  background: rgba(16, 185, 129, 0.1);
  color: $primary-color;
}

.recovery-type-btn.active {
  background: linear-gradient(135deg, $primary-color 0%, $primary-dark 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.3);
}

// QQ登录相关样式
.qq-icon-placeholder {
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #12b7f5 0%, #0d8bd9 100%);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 18px;
}

.icon-item.loading {
  opacity: 0.7;
  cursor: wait;
  
  .loading-icon {
    width: 32px;
    height: 32px;
    color: $primary-color;
    animation: rotate 1s linear infinite;
  }
}

.icon-item.disabled {
  pointer-events: none;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

// QQ绑定对话框样式
.qq-bind-container {
  padding: 0;
  
  :deep(.el-form-item) {
    margin-bottom: 14.5px;
  }
}

.qq-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  padding: 16px;
  background: rgba(16, 185, 129, 0.05);
  border-radius: 12px;
  border: 1px solid $border-color;
}

.qq-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  border: 2px solid $primary-color;
}

.qq-nickname {
  font-size: 14px;
  color: $text-dark;
  font-weight: 500;
  margin: 0;
}

.bind-tips {
  margin-bottom: 20px;
  padding: 12px 16px;
  background: rgba(16, 185, 129, 0.05);
  border-radius: 8px;
  border-left: 3px solid $primary-color;
  
  .tips-icon {
    color: $primary-color;
    font-size: 16px;
    margin-right: 8px;
    vertical-align: middle;
  }
  
  .tips-text {
    font-size: 13px;
    color: $text-dark;
    font-weight: 500;
    margin: 0 0 8px 0;
    display: flex;
    align-items: center;
  }
  
  .tips-list {
    margin: 8px 0 0 24px;
    padding: 0;
    list-style: none;
    
    li {
      font-size: 12px;
      color: $text-light;
      line-height: 1.8;
      position: relative;
      padding-left: 16px;
      
      &::before {
        content: '•';
        position: absolute;
        left: 0;
        color: $primary-color;
        font-weight: bold;
      }
    }
  }
}
</style>

