<template>
  <div class="admin-center-container">
    <!-- 页面标题区域 -->
    <div class="center-header">
      <div class="header-content">
        <div class="title-section">
          <h1 class="center-title">
            <i class="fas fa-user-cog"></i>
            管理员中心
          </h1>
          <p class="center-subtitle">个人信息管理 · 安全设置 · 人脸识别</p>
        </div>
        <div class="header-actions">
          <button class="refresh-btn" :class="{ 'refreshing': isRefreshing }" @click="refreshData" :disabled="isRefreshing">
            <i class="fas fa-sync-alt" :class="{ 'fa-spin': isRefreshing }"></i>
            {{ isRefreshing ? '刷新中...' : '刷新数据' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 管理员信息卡片 -->
    <div class="admin-info-section">
      <div class="info-card">
        <div class="card-header">
          <h2 class="card-title">
            <i class="fas fa-id-card"></i>
            基本信息
          </h2>
        </div>
        <div class="card-content">
          <div class="admin-profile">
            <!-- 紧凑的头像和基本信息区域 -->
            <div class="profile-compact">
              <div class="avatar-section">
                <div class="avatar-container">
                  <img :src="adminInfo.avatar || defaultAvatar" :alt="adminInfo.nickname" class="admin-avatar" />
                  <div class="avatar-overlay" @click="showAvatarModal">
                    <i class="fas fa-camera"></i>
                  </div>
                </div>
              </div>
              <div class="basic-info">
                <div class="admin-name-section">
                  <h3 class="admin-name">{{ adminInfo.nickname }}</h3>
                  <div class="admin-meta">
                    <span class="admin-id">ID: {{ adminInfo.id }}</span>
                    <i v-if="adminInfo.id === 1" class="fas fa-crown super-admin-crown" title="超级管理员"></i>
                    <div class="permission-badge" :class="adminInfo.permission === 1 ? 'full-access' : 'read-only'">
                      <i :class="adminInfo.permission === 1 ? 'fas fa-key' : 'fas fa-eye'"></i>
                      {{ adminInfo.permission === 1 ? '完全权限' : '只读权限' }}
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 紧凑的信息列表 -->
            <div class="info-compact">
              <div class="info-row">
                <div class="info-label">
                  <i class="fas fa-user"></i>
                  <span>昵称</span>
                </div>
                <div class="info-value editable" @click="editNickname">
                  <span>{{ adminInfo.nickname }}</span>
                  <i class="fas fa-edit edit-icon"></i>
                </div>
              </div>
              <div class="info-row">
                <div class="info-label">
                  <i class="fas fa-phone"></i>
                  <span>手机号</span>
                </div>
                <div class="info-value editable" @click="editPhone">
                  <span>{{ adminInfo.phone || '未设置' }}</span>
                  <i class="fas fa-edit edit-icon"></i>
                </div>
              </div>
              <div class="info-row">
                <div class="info-label">
                  <i class="fas fa-envelope"></i>
                  <span>邮箱</span>
                </div>
                <div class="info-value editable" @click="editEmail">
                  <span>{{ adminInfo.email || '未设置' }}</span>
                  <i class="fas fa-edit edit-icon"></i>
                </div>
              </div>
              <div class="info-row">
                <div class="info-label">
                  <i class="fas fa-calendar-plus"></i>
                  <span>创建时间</span>
                </div>
                <div class="info-value">
                  <span>{{ formatDateTime(adminInfo.createdAt) }}</span>
                </div>
              </div>
              <div class="info-row">
                <div class="info-label">
                  <i class="fas fa-clock"></i>
                  <span>最后登录</span>
                </div>
                <div class="info-value">
                  <span>{{ formatDateTime(adminInfo.lastLoginAt) }}</span>
                </div>
              </div>
              <div class="info-row">
                <div class="info-label">
                  <i class="fas fa-shield-alt"></i>
                  <span>账户状态</span>
                </div>
                <div class="info-value">
                  <div class="status-badge active">
                    <i class="fas fa-check-circle"></i>
                    正常
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 安全设置区域 -->
    <div class="security-section">
      <div class="security-grid">
        <!-- 密码修改卡片 -->
        <div class="security-card">
          <div class="card-header">
            <h3 class="card-title">
              <i class="fas fa-lock"></i>
              密码管理
            </h3>
          </div>
          <div class="card-content">
            <div class="security-info">
              <p>定期更换密码可以提高账户安全性</p>
              <div class="last-change">
                <i class="fas fa-clock"></i>
                <span>上次修改：{{ formatDateTime(adminInfo.passwordChangedAt) || '从未修改' }}</span>
              </div>
            </div>
            <button class="security-btn password-btn" @click="showPasswordModal">
              <i class="fas fa-key"></i>
              修改密码
            </button>
          </div>
        </div>

        <!-- 人脸识别卡片 -->
        <div class="security-card">
          <div class="card-header">
            <h3 class="card-title">
              <i class="fas fa-user-circle"></i>
              人脸识别
            </h3>
          </div>
          <div class="card-content">
            <div class="face-status">
              <div class="status-indicator" :class="adminInfo.faceRegistered ? 'registered' : 'not-registered'">
                <i :class="adminInfo.faceRegistered ? 'fas fa-check-circle' : 'fas fa-times-circle'"></i>
                <span>{{ adminInfo.faceRegistered ? '已注册' : '未注册' }}</span>
              </div>
              <p>{{ adminInfo.faceRegistered ? '人脸识别已启用，可用于快速登录' : '注册人脸信息后可使用人脸登录' }}</p>
            </div>
            <div class="face-actions">
              <button v-if="!adminInfo.faceRegistered" class="security-btn face-register-btn" @click="showFaceRegisterModal">
                <i class="fas fa-plus"></i>
                注册人脸
              </button>
              <div v-else class="face-buttons">
                <button class="security-btn face-update-btn" @click="showFaceUpdateModal">
                  <i class="fas fa-sync"></i>
                  更新人脸
                </button>
                <button class="security-btn face-delete-btn" @click="deleteFaceData">
                  <i class="fas fa-trash"></i>
                  删除人脸
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 活动统计区域 -->
    <div class="activity-section">
      <div class="activity-card">
        <div class="card-header">
          <h3 class="card-title">
            <i class="fas fa-chart-line"></i>
            活动统计
          </h3>
        </div>
        <div class="card-content">
          <div class="stats-grid">
            <div class="stat-item">
              <div class="stat-icon">
                <i class="fas fa-sign-in-alt"></i>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ activityStats.loginCount }}</div>
                <div class="stat-label">总登录次数</div>
              </div>
            </div>
            <div class="stat-item">
              <div class="stat-icon">
                <i class="fas fa-calendar-day"></i>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ activityStats.todayLogin }}</div>
                <div class="stat-label">今日登录</div>
              </div>
            </div>
            <div class="stat-item">
              <div class="stat-icon">
                <i class="fas fa-tasks"></i>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ activityStats.operationCount }}</div>
                <div class="stat-label">操作次数</div>
              </div>
            </div>
            <div class="stat-item">
              <div class="stat-icon">
                <i class="fas fa-clock"></i>
              </div>
              <div class="stat-content">
                <div class="stat-value">{{ formatOnlineTime(activityStats.onlineTime) }}</div>
                <div class="stat-label">在线时长</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 头像修改弹窗 -->
    <Teleport to="body">
      <div v-if="showAvatarDialog" class="modal-overlay avatar-modal-overlay" @click="closeAvatarModal">
      <div class="modal-content avatar-modal" @click.stop>
        <div class="modal-header">
          <h3><i class="fas fa-camera"></i> 更换头像</h3>
          <button class="close-btn" @click="closeAvatarModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="avatar-upload">
            <div class="upload-area" @click="triggerFileInput" @dragover.prevent @drop="handleFileDrop">
              <input ref="fileInput" type="file" accept="image/*" @change="handleFileSelect" style="display: none;">
              <div v-if="!previewImage" class="upload-placeholder">
                <i class="fas fa-cloud-upload-alt"></i>
                <p>点击或拖拽上传头像</p>
                <small>支持 JPG、PNG 格式，建议尺寸 200x200</small>
              </div>
              <div v-else class="image-preview">
                <img :src="previewImage" alt="预览">
                <div class="preview-overlay">
                  <button class="change-btn" @click="triggerFileInput">
                    <i class="fas fa-sync"></i>
                    重新选择
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
            <button class="btn btn-primary" @click="uploadAvatar" :disabled="!previewImage || uploadingAvatar">
            <i class="fas fa-save"></i>
              {{ uploadingAvatar ? '上传中...' : '保存头像' }}
          </button>
          <button class="btn btn-secondary" @click="closeAvatarModal">取消</button>
        </div>
      </div>
    </div>
    </Teleport>

    <!-- 密码修改弹窗 -->
    <Teleport to="body">
      <div v-if="showPasswordDialog" class="modal-overlay password-modal-overlay" @click="closePasswordModal">
        <div class="modal-content password-modal" @click.stop>
        <div class="modal-header">
          <h3><i class="fas fa-lock"></i> 修改密码</h3>
          <button class="close-btn" @click="closePasswordModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <!-- 切换方式 -->
          <div class="password-method-switch">
            <button 
              class="method-switch-btn" 
              :class="{ active: passwordChangeMethod === 'current' }"
              @click="passwordChangeMethod = 'current'"
            >
              <i class="fas fa-key"></i>
              使用当前密码
            </button>
            <button 
              class="method-switch-btn" 
              :class="{ active: passwordChangeMethod === 'email' }"
              @click="passwordChangeMethod = 'email'"
            >
              <i class="fas fa-envelope"></i>
              通过邮箱验证
            </button>
          </div>

          <!-- 使用当前密码修改 -->
          <form v-if="passwordChangeMethod === 'current'" @submit.prevent="changePassword">
            <div class="form-group">
              <label>当前密码 <span class="required">*</span></label>
              <div class="password-input"  style="width: 400px">
                <input 
                  v-model="passwordForm.currentPassword" 
                  :type="showCurrentPassword ? 'text' : 'password'" 
                  class="form-control" 
                  placeholder="请输入当前密码" 
                  required
                >
                <button type="button" class="password-toggle" @click="showCurrentPassword = !showCurrentPassword">
                  <i :class="showCurrentPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
                </button>
              </div>
            </div>
            <div class="form-group">
              <label>新密码 <span class="required">*</span></label>
              <div class="password-input"  style="width: 400px">
                <input 
                  v-model="passwordForm.newPassword" 
                  :type="showNewPassword ? 'text' : 'password'" 
                  class="form-control" 
                  placeholder="请输入新密码" 
                  required
                >
                <button type="button" class="password-toggle" @click="showNewPassword = !showNewPassword">
                  <i :class="showNewPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
                </button>
              </div>
              <div class="password-strength">
                <div class="strength-bar">
                  <div class="strength-fill" :class="passwordStrength.class" :style="{ width: passwordStrength.width }"></div>
                </div>
                <span class="strength-text" :class="passwordStrength.class">{{ passwordStrength.text }}</span>
              </div>
            </div>
            <div class="form-group">
              <label>确认新密码 <span class="required">*</span></label>
              <div class="password-input"  style="width: 400px">
                <input 
                  v-model="passwordForm.confirmPassword" 
                  :type="showConfirmPassword ? 'text' : 'password'" 
                  class="form-control" 
                  placeholder="请再次输入新密码" 
                  required
                >
                <button type="button" class="password-toggle" @click="showConfirmPassword = !showConfirmPassword">
                  <i :class="showConfirmPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
                </button>
              </div>
              <div v-if="passwordForm.newPassword && passwordForm.confirmPassword && passwordForm.newPassword !== passwordForm.confirmPassword" class="password-mismatch">
                <i class="fas fa-exclamation-triangle"></i>
                两次输入的密码不一致
              </div>
            </div>
          </form>

          <!-- 通过邮箱验证重置密码 -->
          <div v-else class="forgot-password-form">
            <div class="forgot-password-tips">
              <i class="fas fa-shield-alt"></i>
              <p>通过邮箱验证码重置密码</p>
            </div>
            <form @submit.prevent="handleForgotPassword">
              <div class="form-group">
                <label>邮箱地址 <span class="required">*</span></label>
                <div class="email-input-wrapper">
                  <input 
                    v-model="forgotPasswordForm.email"
                    type="email"
                    class="email-input" 
                    placeholder="请输入已绑定的邮箱地址"
                    :disabled="!!adminInfo.email"
                    required
                  >
                </div>
                <div v-if="!adminInfo.email" class="form-tip" style="margin-top: 8px; color: #f56c6c;">
                  您尚未绑定邮箱，请先绑定邮箱
                </div>
                <div v-else class="form-tip" style="margin-top: 8px; color: #16a34a;">
                  将发送验证码到：{{ adminInfo.email }}
                </div>
              </div>
              <div class="form-group">
                <label>验证码 <span class="required">*</span></label>
                <div class="code-input-wrapper">
                  <input 
                    v-model="forgotPasswordForm.code"
                    type="text"
                    class="code-input" 
                    placeholder="请输入邮箱验证码"
                    maxlength="6"
                    required
                  >
                  <button 
                    type="button"
                    class="btn btn-secondary get-code-btn"
                    @click="sendForgotPasswordCode"
                    :disabled="forgotPasswordCodeCountdown > 0 || !adminInfo.email"
                  >
                    {{ forgotPasswordCodeCountdown > 0 ? `${forgotPasswordCodeCountdown}秒` : '获取验证码' }}
                  </button>
                </div>
              </div>
<!--              <div class="form-group">
                <label>新密码 <span class="required">*</span></label>
                <div class="password-input" style="width: 400px">
                  <input 
                    v-model="forgotPasswordForm.newPassword" 
                    :type="showForgotNewPassword ? 'text' : 'password'" 
                    class="form-control" 
                    placeholder="请输入新密码（至少6位）" 
                    required
                  >
                  <button type="button" class="password-toggle" @click="showForgotNewPassword = !showForgotNewPassword">
                    <i :class="showForgotNewPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
                  </button>
                </div>
              </div>
              <div class="form-group">
                <label>确认新密码 <span class="required">*</span></label>
                <div class="password-input" style="width: 400px">
                  <input 
                    v-model="forgotPasswordForm.confirmPassword" 
                    :type="showForgotConfirmPassword ? 'text' : 'password'" 
                    class="form-control" 
                    placeholder="请再次输入新密码" 
                    required
                  >
                  <button type="button" class="password-toggle" @click="showForgotConfirmPassword = !showForgotConfirmPassword">
                    <i :class="showForgotConfirmPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
                  </button>
                </div>
                <div v-if="forgotPasswordForm.newPassword && forgotPasswordForm.confirmPassword && forgotPasswordForm.newPassword !== forgotPasswordForm.confirmPassword" class="password-mismatch">
                  <i class="fas fa-exclamation-triangle"></i>
                  两次输入的密码不一致
                </div>
              </div>-->
            </form>
          </div>
        </div>
        <div class="modal-footer">
          <button 
            v-if="passwordChangeMethod === 'current'"
            class="btn btn-primary" 
            @click="changePassword" 
            :disabled="!isPasswordFormValid"
          >
            <i class="fas fa-save"></i>
            修改密码
          </button>
          <button 
            v-else
            class="btn btn-primary" 
            @click="handleForgotPassword" 
            :disabled="!isForgotPasswordFormValid || forgotPasswordLoading"
            :loading="forgotPasswordLoading"
          >
            <i class="fas fa-save"></i>
            {{ forgotPasswordLoading ? '重置中...' : '重置密码' }}
          </button>
          <button class="btn btn-secondary" @click="closePasswordModal">取消</button>
        </div>
      </div>
      </div>
    </Teleport>

    <!-- 编辑信息弹窗 -->
    <Teleport to="body">
      <div v-if="showEditInfoDialog" class="modal-overlay edit-info-modal-overlay" @click="closeEditInfoModal">
        <div class="modal-content edit-info-modal" @click.stop>
          <div class="modal-header">
            <h3><i class="fas fa-edit"></i> 编辑个人信息</h3>
            <button class="close-btn" @click="closeEditInfoModal">
              <i class="fas fa-times"></i>
            </button>
          </div>
          <div class="modal-body">
            <form @submit.prevent="saveEditInfo">
              <div class="form-group">
                <label>昵称 <span class="required">*</span></label>
                <input 
                  v-model="editInfoForm.nickname" 
                  type="text" 
                  class="form-control" 
                  placeholder="请输入昵称" 
                  required
                  maxlength="20"
                >
              </div>
              <div class="form-group">
                <label>手机号 <span class="required">*</span></label>
                <input 
                  v-model="editInfoForm.phone" 
                  type="tel" 
                  class="form-control" 
                  placeholder="请输入手机号" 
                  required
                  pattern="^1[3-9]\d{9}$"
                >
                <div class="form-tip" style="margin-top: 8px; color: #6b7280;">
                  请输入11位手机号
                </div>
              </div>
              <div class="form-group">
                <label>邮箱</label>
                <input 
                  v-model="editInfoForm.email" 
                  type="email" 
                  class="form-control" 
                  placeholder="请输入邮箱地址（可选）"
                >
                <div class="form-tip" style="margin-top: 8px; color: #6b7280;">
                  邮箱用于接收系统通知和找回密码
                </div>
              </div>
            </form>
          </div>
          <div class="modal-footer">
            <button class="btn btn-primary" @click="saveEditInfo" :disabled="!isEditInfoFormValid || savingEditInfo">
              <i class="fas fa-save"></i>
              {{ savingEditInfo ? '保存中...' : '保存' }}
            </button>
            <button class="btn btn-secondary" @click="closeEditInfoModal">取消</button>
        </div>
      </div>
      </div>
    </Teleport>

    <!-- 人脸注册弹窗 -->
    <Teleport to="body">
      <div v-if="showFaceRegisterDialog" class="modal-overlay face-modal-overlay" @click="closeFaceRegisterModal">
        <div class="modal-content face-modal" @click.stop>
        <div class="modal-header">
          <h3><i class="fas fa-user-circle"></i> {{ isUpdateMode ? '更新人脸' : '人脸注册' }}</h3>
          <button class="close-btn" @click="closeFaceRegisterModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="face-register-content">
            <div class="register-steps">
              <div class="step" :class="{ active: currentStep >= 1, completed: currentStep > 1 }">
                <div class="step-number">1</div>
                <div class="step-text">身份验证</div>
              </div>
              <div class="step-line" :class="{ active: currentStep > 1 }"></div>
              <div class="step" :class="{ active: currentStep >= 2, completed: currentStep > 2 }">
                <div class="step-number">2</div>
                <div class="step-text">人脸采集</div>
              </div>
              <div class="step-line" :class="{ active: currentStep > 2 }"></div>
              <div class="step" :class="{ active: currentStep >= 3, completed: currentStep > 3 }">
                <div class="step-number">3</div>
                <div class="step-text">{{ isUpdateMode ? '更新完成' : '注册完成' }}</div>
              </div>
            </div>

            <!-- 步骤1：身份验证 -->
            <div v-if="currentStep === 1" class="step-content">
              <div class="auth-section">
                <h4>身份验证</h4>
                <p>为了确保安全，请先验证您的身份</p>
                <form @submit.prevent="verifyIdentity">
                  <div class="form-group">
                    <label>当前密码 <span class="required">*</span></label>
                    <div class="password-input" style="width: 400px">
                      <input
                        v-model="faceRegisterForm.password"
                        :type="showVerifyPassword ? 'text' : 'password'"
                        class="form-control"
                        placeholder="请输入当前密码"
                        required
                      >
                      <button type="button" class="password-toggle" @click="showVerifyPassword = !showVerifyPassword">
                        <i :class="showVerifyPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
                      </button>
                    </div>
                  </div>
                </form>
              </div>
            </div>

            <!-- 步骤2：人脸采集 -->
            <div v-if="currentStep === 2" class="step-content">
              <div class="face-capture-section">
                <h4>人脸采集</h4>
                <p>请正对摄像头，保持面部清晰可见</p>
                <div class="camera-container">
                  <video ref="video" class="camera-video" autoplay muted></video>
                  <canvas ref="canvas" class="capture-canvas" style="display: none;"></canvas>
                  <div class="face-guide">
                    <div class="guide-circle"></div>
                    <div class="guide-text">请将面部对准圆圈</div>
                  </div>
                </div>
                <div class="capture-controls">
                  <button class="btn btn-secondary" @click="startCamera" v-if="!cameraStarted">
                    <i class="fas fa-video"></i>
                    启动摄像头
                  </button>
                  <button class="btn btn-primary" @click="captureFace" v-if="cameraStarted">
                    <i class="fas fa-camera"></i>
                    拍摄人脸
                  </button>
                </div>
                <div v-if="capturedImage" class="captured-preview">
                  <h5>采集预览</h5>
                  <img :src="capturedImage" alt="人脸预览" class="face-preview">
                  <div class="preview-actions">
                    <button class="btn btn-secondary" @click="recapture">
                      <i class="fas fa-redo"></i>
                      重新拍摄
                    </button>
                  </div>
                </div>
              </div>
            </div>

            <!-- 步骤3：注册完成 -->
            <div v-if="currentStep === 3" class="step-content">
              <div class="success-section">
                <div class="success-icon">
                  <i class="fas fa-check-circle"></i>
                </div>
                <h4>{{ isUpdateMode ? '人脸更新成功！' : '人脸注册成功！' }}</h4>
                <p>{{ isUpdateMode ? '您的人脸信息已更新，可以使用新的人脸信息登录系统' : '您现在可以使用人脸识别功能快速登录系统' }}</p>
                <div class="success-tips">
                  <h5>使用提示：</h5>
                  <ul>
                    <li>确保光线充足，面部清晰可见</li>
                    <li>正对摄像头，避免侧脸或遮挡</li>
                    <li>如需更新人脸信息，可在安全设置中操作</li>
                  </ul>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button v-if="currentStep === 1" class="btn btn-primary" @click="verifyIdentity" :disabled="!faceRegisterForm.password">
            <i class="fas fa-arrow-right"></i>
            下一步
          </button>
          <button v-if="currentStep === 2" class="btn btn-primary" @click="registerFace" :disabled="!capturedImage">
            <i class="fas fa-save"></i>
            {{ isUpdateMode ? '更新人脸' : '注册人脸' }}
          </button>
          <button v-if="currentStep === 3" class="btn btn-primary" @click="closeFaceRegisterModal">
            <i class="fas fa-check"></i>
            完成
          </button>
          <button class="btn btn-secondary" @click="closeFaceRegisterModal">
            {{ currentStep === 3 ? '关闭' : '取消' }}
          </button>
        </div>
      </div>
      </div>
    </Teleport>
  </div>
</template>

<script>
import adminAxios from '@/utils/adminAxios.js';
import { ElMessage, ElMessageBox } from 'element-plus';

// 创建高优先级的 ElMessage 包装函数，确保 z-index 最高
// 使用最大 z-index 值 2147483647，确保在所有弹窗之上
const showMessage = {
  success: (message) => ElMessage.success({ message, zIndex: 2147483647 }),
  error: (message) => ElMessage.error({ message, zIndex: 2147483647 }),
  warning: (message) => ElMessage.warning({ message, zIndex: 2147483647 }),
  info: (message) => ElMessage.info({ message, zIndex: 2147483647 })
};

export default {
  name: 'AdminCenter',
  data() {
    return {
      adminInfo: {
        id: null,
        nickname: '',
        phone: '',
        avatar: '',
        permission: 0,
        faceRegistered: false,
        createdAt: null,
        lastLoginAt: null,
        passwordChangedAt: null
      },
      activityStats: {
        loginCount: 0,
        todayLogin: 0,
        operationCount: 0,
        onlineTime: 0
      },
      isRefreshing: false,
      onlineTimeInterval: null, // 在线时长更新定时器
      
      // 弹窗状态
      showAvatarDialog: false,
      showPasswordDialog: false,
      showFaceRegisterDialog: false,
      showEditInfoDialog: false,
      
      // 头像相关
      previewImage: null,
      selectedFile: null,
      uploadingAvatar: false,
      
      // 密码相关
      passwordChangeMethod: 'current', // 'current' | 'email'
      passwordForm: {
        currentPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      showCurrentPassword: false,
      showNewPassword: false,
      showConfirmPassword: false,
      
      // 忘记密码相关
      forgotPasswordForm: {
        email: '',
        code: '',
        newPassword: '',
        confirmPassword: ''
      },
      showForgotNewPassword: false,
      showForgotConfirmPassword: false,
      forgotPasswordCodeCountdown: 0,
      forgotPasswordCodeTimer: null,
      forgotPasswordLoading: false,

      // 人脸注册相关
      faceRegisterForm: {
        password: ''
      },
      showVerifyPassword: false,
      currentStep: 1,
      cameraStarted: false,
      capturedImage: null,
      isUpdateMode: false, // 标识是注册还是更新模式

      defaultAvatar: '/default-avatar.png',
      
      // 编辑信息相关
      editInfoForm: {
        nickname: '',
        phone: '',
        email: ''
      },
      savingEditInfo: false
    };
  },
  computed: {
    passwordStrength() {
      const password = this.passwordForm.newPassword;
      if (!password) return { class: '', width: '0%', text: '' };
      
      let score = 0;
      let text = '';
      let className = '';
      
      // 长度检查
      if (password.length >= 8) score += 1;
      if (password.length >= 12) score += 1;
      
      // 复杂度检查
      if (/[a-z]/.test(password)) score += 1;
      if (/[A-Z]/.test(password)) score += 1;
      if (/[0-9]/.test(password)) score += 1;
      if (/[^A-Za-z0-9]/.test(password)) score += 1;
      
      if (score <= 2) {
        text = '弱';
        className = 'weak';
      } else if (score <= 4) {
        text = '中等';
        className = 'medium';
      } else {
        text = '强';
        className = 'strong';
      }
      
      return {
        class: className,
        width: `${(score / 6) * 100}%`,
        text: text
      };
    },
    isPasswordFormValid() {
      return this.passwordForm.currentPassword && 
             this.passwordForm.newPassword && 
             this.passwordForm.confirmPassword &&
             this.passwordForm.newPassword === this.passwordForm.confirmPassword &&
             this.passwordForm.newPassword.length >= 6;
    },
    isForgotPasswordFormValid() {
      return this.forgotPasswordForm.email && 
             this.forgotPasswordForm.code && 
             this.forgotPasswordForm.newPassword && 
             this.forgotPasswordForm.confirmPassword &&
             this.forgotPasswordForm.newPassword === this.forgotPasswordForm.confirmPassword &&
             this.forgotPasswordForm.newPassword.length >= 6 &&
             this.adminInfo.email; // 必须已绑定邮箱
    },
    isEditInfoFormValid() {
      return this.editInfoForm.nickname && 
             this.editInfoForm.nickname.trim() &&
             this.editInfoForm.phone && 
             /^1[3-9]\d{9}$/.test(this.editInfoForm.phone) &&
             (!this.editInfoForm.email || /^[A-Za-z0-9+_.-]+@(.+)$/.test(this.editInfoForm.email));
    }
  },
  mounted() {
    this.loadAdminInfo();
    this.loadActivityStats();
    
    // 定时更新在线时长（每分钟更新一次）
    this.onlineTimeInterval = setInterval(() => {
      this.updateOnlineTime();
    }, 60000); // 60秒更新一次
  },
  methods: {
    async loadAdminInfo() {
      try {
        // 先从sessionStorage获取管理员信息（快速显示）
        const adminInfoStr = sessionStorage.getItem('adminInfo');
        if (adminInfoStr) {
          const storedAdminInfo = JSON.parse(adminInfoStr);
          this.adminInfo = {
            id: storedAdminInfo.id,
            nickname: storedAdminInfo.nickname || '管理员',
            phone: storedAdminInfo.phone || '',
            email: storedAdminInfo.email || (storedAdminInfo.phone ? `${storedAdminInfo.phone}@healthsystem.com` : 'admin@healthsystem.com'),
            avatar: storedAdminInfo.avatar || this.defaultAvatar,
            permission: storedAdminInfo.permission || 0,
            faceRegistered: storedAdminInfo.faceRegistered !== undefined ? storedAdminInfo.faceRegistered : false,
            createdAt: storedAdminInfo.createdAt,
            lastLoginAt: storedAdminInfo.lastLoginAt || new Date().toISOString(),
            passwordChangedAt: storedAdminInfo.passwordChangedAt
          };
          console.log('✅ 管理员信息加载成功:', this.adminInfo);
        }
        
        // 然后从后端API获取最新信息（确保数据同步，特别是faceRegistered状态）
        await this.fetchAdminInfoFromAPI();
      } catch (error) {
        console.error('❌ 加载管理员信息失败:', error);
        // 如果都失败了，尝试从API获取
        await this.fetchAdminInfoFromAPI();
      }
    },

    async fetchAdminInfoFromAPI() {
      try {
        // 从后端API获取最新的管理员信息
        const response = await adminAxios.get('/api/admin/auth/profile');
        if (response && response.success && response.data) {
          const apiAdminInfo = response.data;
          // 更新组件状态
          this.adminInfo = {
            id: apiAdminInfo.id,
            nickname: apiAdminInfo.nickname || this.adminInfo.nickname || '管理员',
            phone: apiAdminInfo.phone || this.adminInfo.phone || '',
            email: apiAdminInfo.email || (apiAdminInfo.phone ? `${apiAdminInfo.phone}@healthsystem.com` : this.adminInfo.email || 'admin@healthsystem.com'),
            avatar: apiAdminInfo.avatar || this.adminInfo.avatar || this.defaultAvatar,
            permission: apiAdminInfo.permission !== undefined ? apiAdminInfo.permission : this.adminInfo.permission,
            faceRegistered: apiAdminInfo.faceRegistered !== undefined ? apiAdminInfo.faceRegistered : false,
            createdAt: apiAdminInfo.createdAt || this.adminInfo.createdAt,
            lastLoginAt: apiAdminInfo.lastLoginAt || this.adminInfo.lastLoginAt,
            passwordChangedAt: apiAdminInfo.passwordChangedAt || this.adminInfo.passwordChangedAt
          };
          
          // 同步更新 sessionStorage
          const adminInfoStr = sessionStorage.getItem('adminInfo');
          if (adminInfoStr) {
            const storedAdminInfo = JSON.parse(adminInfoStr);
            // 合并最新的数据
            Object.assign(storedAdminInfo, {
              faceRegistered: apiAdminInfo.faceRegistered !== undefined ? apiAdminInfo.faceRegistered : storedAdminInfo.faceRegistered,
              nickname: apiAdminInfo.nickname || storedAdminInfo.nickname,
              phone: apiAdminInfo.phone || storedAdminInfo.phone,
              avatar: apiAdminInfo.avatar || storedAdminInfo.avatar,
              permission: apiAdminInfo.permission !== undefined ? apiAdminInfo.permission : storedAdminInfo.permission
            });
            sessionStorage.setItem('adminInfo', JSON.stringify(storedAdminInfo));
          }
          
          console.log('✅ 从API获取管理员信息成功:', this.adminInfo);
        }
      } catch (error) {
        console.error('从API加载管理员信息失败:', error);
        // 如果API调用失败，至少尝试从sessionStorage获取
        const adminInfoStr = sessionStorage.getItem('adminInfo');
        if (adminInfoStr) {
          try {
            const storedAdminInfo = JSON.parse(adminInfoStr);
            this.adminInfo = { ...this.adminInfo, ...storedAdminInfo };
          } catch (e) {
            console.error('解析sessionStorage失败:', e);
          }
        }
      }
    },
    
    async loadActivityStats() {
      try {
        const adminId = this.adminInfo.id;
        if (!adminId) {
          console.warn('管理员ID为空，无法加载统计数据');
          return;
        }

        // 从localStorage读取登录次数（前端存储）
        const today = new Date().toISOString().split('T')[0]; // YYYY-MM-DD格式
        const totalLoginKey = `admin_login_count_${adminId}`;
        const todayLoginKey = `admin_today_login_${adminId}_${today}`;
        
        const loginCount = parseInt(localStorage.getItem(totalLoginKey) || '0', 10);
        const todayLogin = parseInt(localStorage.getItem(todayLoginKey) || '0', 10);

        // 获取真实的操作次数（从后端API）
        let operationCount = 0;
        try {
          const operationCountRes = await adminAxios.get(`/api/admin/system-logs/admin/${adminId}/count`);
          if (operationCountRes && operationCountRes.success) {
            operationCount = operationCountRes.data || 0;
        }
        } catch (error) {
          console.error('获取操作次数失败:', error);
        }

        // 计算在线时长（基于登录时间）
        let onlineTime = 0;
        try {
          const loginTimeStr = sessionStorage.getItem('adminLoginTime');
          if (loginTimeStr) {
            const loginTime = new Date(loginTimeStr);
            const now = new Date();
            const diffMs = now - loginTime;
            const diffHours = diffMs / (1000 * 60 * 60); // 转换为小时
            onlineTime = Math.max(0, Math.floor(diffHours * 10) / 10); // 保留一位小数，最小为0
          }
        } catch (error) {
          console.error('计算在线时长失败:', error);
        }

        this.activityStats = {
          loginCount: loginCount,
          todayLogin: todayLogin,
          operationCount: operationCount,
          onlineTime: onlineTime
        };
      } catch (error) {
        console.error('加载活动统计失败:', error);
        // 发生错误时使用默认值
        this.activityStats = {
          loginCount: 0,
          todayLogin: 0,
          operationCount: 0,
          onlineTime: 0
        };
      }
    },
    
    // 更新在线时长（不重新加载所有数据，只更新在线时长）
    updateOnlineTime() {
      try {
        const loginTimeStr = sessionStorage.getItem('adminLoginTime');
        if (loginTimeStr) {
          const loginTime = new Date(loginTimeStr);
          const now = new Date();
          const diffMs = now - loginTime;
          const diffHours = diffMs / (1000 * 60 * 60); // 转换为小时
          const onlineTime = Math.max(0, Math.floor(diffHours * 10) / 10); // 保留一位小数，最小为0
          this.activityStats.onlineTime = onlineTime;
        }
      } catch (error) {
        console.error('更新在线时长失败:', error);
      }
    },
    
    async refreshData() {
      this.isRefreshing = true;
      try {
        await Promise.all([
          this.loadAdminInfo(),
          this.loadActivityStats()
        ]);
      } finally {
        setTimeout(() => {
          this.isRefreshing = false;
        }, 800);
      }
    },
    
    formatDateTime(dateTime) {
      if (!dateTime) return '暂无记录';
      const date = new Date(dateTime);
      const year = date.getFullYear();
      const month = (date.getMonth() + 1).toString().padStart(2, '0');
      const day = date.getDate().toString().padStart(2, '0');
      const hours = date.getHours().toString().padStart(2, '0');
      const minutes = date.getMinutes().toString().padStart(2, '0');
      return `${year}-${month}-${day} ${hours}:${minutes}`;
    },
    
    formatOnlineTime(hours) {
      if (!hours || hours === 0) return '0h';
      if (hours < 1) {
        const minutes = Math.floor(hours * 60);
        return minutes > 0 ? `${minutes}分钟` : '0h';
      }
      // 如果小时数有小数，保留一位小数
      if (hours % 1 !== 0) {
        return `${hours.toFixed(1)}h`;
      }
      return `${Math.floor(hours)}h`;
    },
    
    // 头像相关方法
    showAvatarModal() {
      this.showAvatarDialog = true;
      this.previewImage = null;
      this.selectedFile = null;
    },
    
    closeAvatarModal() {
      this.showAvatarDialog = false;
      this.previewImage = null;
      this.selectedFile = null;
      this.uploadingAvatar = false;
    },
    
    triggerFileInput() {
      this.$refs.fileInput.click();
    },
    
    handleFileSelect(event) {
      const file = event.target.files[0];
      if (file) {
        this.processFile(file);
      }
    },
    
    handleFileDrop(event) {
      event.preventDefault();
      const file = event.dataTransfer.files[0];
      if (file && file.type.startsWith('image/')) {
        this.processFile(file);
      }
    },
    
    processFile(file) {
      if (file.size > 5 * 1024 * 1024) {
        showMessage.error('文件大小不能超过5MB');
        return;
      }
      
      this.selectedFile = file;
      const reader = new FileReader();
      reader.onload = (e) => {
        this.previewImage = e.target.result;
      };
      reader.readAsDataURL(file);
    },
    
    async uploadAvatar() {
      if (!this.selectedFile) return;
      
      this.uploadingAvatar = true;
      try {
        // 第一步：上传文件到服务器
        const uploadFormData = new FormData();
        uploadFormData.append('file', this.selectedFile);
        uploadFormData.append('type', 'image');
        
        const uploadResponse = await adminAxios.post('/api/admin/upload', uploadFormData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });
        
        if (!uploadResponse.success && !uploadResponse.data?.success) {
          throw new Error(uploadResponse.message || uploadResponse.data?.message || '文件上传失败');
        }
        
        // 获取上传后的文件URL
        const fileUrl = uploadResponse.data?.data?.url || uploadResponse.data?.url;
        if (!fileUrl) {
          throw new Error('未获取到文件URL');
        }
        
        // 第二步：更新管理员头像
        const updateResponse = await adminAxios.put('/api/admin/auth/updateProfile', {
          avatar: fileUrl
        });
        
        if (updateResponse.success || updateResponse.data?.success) {
          const updatedAdmin = updateResponse.data || updateResponse.data?.data;
          const avatarUrl = updatedAdmin?.avatar || fileUrl;
          this.adminInfo.avatar = avatarUrl;
          
          // 同步更新 sessionStorage
          const adminInfoStr = sessionStorage.getItem('adminInfo');
          if (adminInfoStr) {
            const storedAdminInfo = JSON.parse(adminInfoStr);
            storedAdminInfo.avatar = avatarUrl;
            sessionStorage.setItem('adminInfo', JSON.stringify(storedAdminInfo));
            
            // 触发自定义事件，通知其他组件更新
            window.dispatchEvent(new CustomEvent('adminInfoUpdated'));
          }
          
          this.closeAvatarModal();
          showMessage.success('头像更新成功');
        } else {
          throw new Error(updateResponse.message || updateResponse.data?.message || '头像更新失败');
        }
      } catch (error) {
        console.error('上传头像失败:', error);
        const errorMsg = error.response?.data?.message || error.message || '头像上传失败，请重试';
        showMessage.error(errorMsg);
      } finally {
        this.uploadingAvatar = false;
      }
    },
    
    // 密码相关方法
    showPasswordModal() {
      this.showPasswordDialog = true;
      this.passwordChangeMethod = 'current';
      this.passwordForm = {
        currentPassword: '',
        newPassword: '',
        confirmPassword: ''
      };
      this.showCurrentPassword = false;
      this.showNewPassword = false;
      this.showConfirmPassword = false;
      
      // 重置忘记密码表单
      this.forgotPasswordForm = {
        email: this.adminInfo.email || '',
        code: '',
        newPassword: '',
        confirmPassword: ''
      };
      this.showForgotNewPassword = false;
      this.showForgotConfirmPassword = false;
      this.forgotPasswordCodeCountdown = 0;
      if (this.forgotPasswordCodeTimer) {
        clearInterval(this.forgotPasswordCodeTimer);
        this.forgotPasswordCodeTimer = null;
      }
    },
    
    closePasswordModal() {
      this.showPasswordDialog = false;
      this.passwordChangeMethod = 'current';
      this.passwordForm = {
        currentPassword: '',
        newPassword: '',
        confirmPassword: ''
      };
      this.forgotPasswordForm = {
        email: '',
        code: '',
        newPassword: '',
        confirmPassword: ''
      };
      if (this.forgotPasswordCodeTimer) {
        clearInterval(this.forgotPasswordCodeTimer);
        this.forgotPasswordCodeTimer = null;
      }
      this.forgotPasswordCodeCountdown = 0;
    },
    
    async changePassword() {
      if (!this.isPasswordFormValid) return;
      
      try {
        const response = await adminAxios.post('/api/admin/auth/changePassword', {
          currentPassword: this.passwordForm.currentPassword,
          newPassword: this.passwordForm.newPassword
        });
        
        if (response.success) {
          this.closePasswordModal();
          showMessage.success('密码修改成功');
          this.adminInfo.passwordChangedAt = new Date().toISOString();
        } else {
          showMessage.error(response.message || '密码修改失败');
        }
      } catch (error) {
        console.error('修改密码失败:', error);
        showMessage.error('密码修改失败，请重试');
      }
    },
    
    // 人脸识别相关方法
    showFaceRegisterModal() {
      this.isUpdateMode = false; // 注册模式
      this.showFaceRegisterDialog = true;
      this.currentStep = 1;
      this.faceRegisterForm.password = '';
      this.showVerifyPassword = false;
      this.cameraStarted = false;
      this.capturedImage = null;
    },
    
    showFaceUpdateModal() {
      this.isUpdateMode = true; // 更新模式
      this.showFaceRegisterDialog = true;
      this.currentStep = 1;
      this.faceRegisterForm.password = '';
      this.showVerifyPassword = false;
      this.cameraStarted = false;
      this.capturedImage = null;
    },

    closeFaceRegisterModal() {
      this.showFaceRegisterDialog = false;
      this.currentStep = 1;
      this.faceRegisterForm.password = '';
      this.isUpdateMode = false;
      this.stopCamera();
    },

    async verifyIdentity() {
      if (!this.faceRegisterForm.password) return;

      try {
        const response = await adminAxios.post('/api/admin/auth/verifyPassword', {
          password: this.faceRegisterForm.password
        });

        if (response.success) {
          this.currentStep = 2;
        } else {
          showMessage.error(response.message || '密码验证失败');
        }
      } catch (error) {
        console.error('密码验证失败:', error);
        showMessage.error('密码验证失败，请重试');
      }
    },

    async startCamera() {
      try {
        const stream = await navigator.mediaDevices.getUserMedia({
          video: {
            width: 640,
            height: 480,
            facingMode: 'user'
          }
        });

        this.$refs.video.srcObject = stream;
        this.cameraStarted = true;
      } catch (error) {
        console.error('启动摄像头失败:', error);
        showMessage.error('无法访问摄像头，请检查权限设置');
      }
    },

    stopCamera() {
      if (this.$refs.video && this.$refs.video.srcObject) {
        const tracks = this.$refs.video.srcObject.getTracks();
        tracks.forEach(track => track.stop());
        this.$refs.video.srcObject = null;
      }
      this.cameraStarted = false;
    },

    captureFace() {
      if (!this.cameraStarted) return;

      const video = this.$refs.video;
      const canvas = this.$refs.canvas;
      const ctx = canvas.getContext('2d');

      canvas.width = video.videoWidth;
      canvas.height = video.videoHeight;

      ctx.drawImage(video, 0, 0);
      this.capturedImage = canvas.toDataURL('image/jpeg', 0.8);
    },

    recapture() {
      this.capturedImage = null;
    },

    async registerFace() {
      if (!this.capturedImage) return;

      try {
        // 将base64图片转换为blob
        const response = await fetch(this.capturedImage);
        const blob = await response.blob();

        const formData = new FormData();
        formData.append('faceImage', blob, 'face.jpg');

        const apiResponse = await adminAxios.post('/api/admin/auth/registerFace', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });

        if (apiResponse.success) {
          this.currentStep = 3;
          this.adminInfo.faceRegistered = true;
          // 同步更新 sessionStorage
          const adminInfoStr = sessionStorage.getItem('adminInfo');
          if (adminInfoStr) {
            const storedAdminInfo = JSON.parse(adminInfoStr);
            storedAdminInfo.faceRegistered = true;
            sessionStorage.setItem('adminInfo', JSON.stringify(storedAdminInfo));
          }
          this.stopCamera();
        } else {
          showMessage.error(apiResponse.message || (this.isUpdateMode ? '人脸更新失败' : '人脸注册失败'));
        }
      } catch (error) {
        console.error('人脸操作失败:', error);
        showMessage.error(this.isUpdateMode ? '人脸更新失败，请重试' : '人脸注册失败，请重试');
      }
    },
    
    async deleteFaceData() {
      try {
        await ElMessageBox.confirm(
          '确定要删除人脸数据吗？删除后将无法使用人脸登录。',
          '确认删除',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning',
          }
        );
      
        const response = await adminAxios.delete('/api/admin/auth/deleteFace');
        if (response.success) {
          this.adminInfo.faceRegistered = false;
          // 同步更新 sessionStorage
          const adminInfoStr = sessionStorage.getItem('adminInfo');
          if (adminInfoStr) {
            const storedAdminInfo = JSON.parse(adminInfoStr);
            storedAdminInfo.faceRegistered = false;
            sessionStorage.setItem('adminInfo', JSON.stringify(storedAdminInfo));
          }
          showMessage.success('人脸数据删除成功');
        } else {
          showMessage.error(response.message || '删除失败');
        }
      } catch (error) {
        if (error !== 'cancel') {
        console.error('删除人脸数据失败:', error);
          showMessage.error('删除失败，请重试');
        }
      }
    },
    
    // 编辑信息方法
    editNickname() {
      this.editInfoForm = {
        nickname: this.adminInfo.nickname || '',
        phone: this.adminInfo.phone || '',
        email: this.adminInfo.email || ''
      };
      this.showEditInfoDialog = true;
    },
    
    editPhone() {
      this.editInfoForm = {
        nickname: this.adminInfo.nickname || '',
        phone: this.adminInfo.phone || '',
        email: this.adminInfo.email || ''
      };
      this.showEditInfoDialog = true;
    },
    
    editEmail() {
      this.editInfoForm = {
        nickname: this.adminInfo.nickname || '',
        phone: this.adminInfo.phone || '',
        email: this.adminInfo.email || ''
      };
      this.showEditInfoDialog = true;
    },
    
    closeEditInfoModal() {
      this.showEditInfoDialog = false;
      this.editInfoForm = {
        nickname: '',
        phone: '',
        email: ''
      };
      this.savingEditInfo = false;
    },
    
    async saveEditInfo() {
      if (!this.isEditInfoFormValid) {
        if (!this.editInfoForm.nickname || !this.editInfoForm.nickname.trim()) {
          showMessage.warning('请输入昵称');
          return;
        }
        if (!this.editInfoForm.phone) {
          showMessage.warning('请输入手机号');
          return;
        }
        if (!/^1[3-9]\d{9}$/.test(this.editInfoForm.phone)) {
          showMessage.warning('请输入正确的手机号格式');
          return;
        }
        if (this.editInfoForm.email && !/^[A-Za-z0-9+_.-]+@(.+)$/.test(this.editInfoForm.email)) {
          showMessage.warning('请输入正确的邮箱格式');
          return;
        }
        return;
      }
      
      this.savingEditInfo = true;
      try {
        const updateData = {
          nickname: this.editInfoForm.nickname.trim(),
          phone: this.editInfoForm.phone.trim()
        };
        
        // 如果邮箱有值，则添加邮箱字段
        if (this.editInfoForm.email && this.editInfoForm.email.trim()) {
          updateData.email = this.editInfoForm.email.trim();
        }
        
        const response = await adminAxios.put('/api/admin/auth/updateProfile', updateData);
        
        if (response.success || response.data?.success) {
          const updatedAdmin = response.data || response.data?.data;
          
          // 更新本地数据
          this.adminInfo.nickname = updateData.nickname;
          this.adminInfo.phone = updateData.phone;
          if (updateData.email) {
            this.adminInfo.email = updateData.email;
          }
          
          // 同步更新 sessionStorage
          const adminInfoStr = sessionStorage.getItem('adminInfo');
          if (adminInfoStr) {
            const storedAdminInfo = JSON.parse(adminInfoStr);
            storedAdminInfo.nickname = updateData.nickname;
            storedAdminInfo.phone = updateData.phone;
            if (updateData.email) {
              storedAdminInfo.email = updateData.email;
            }
            sessionStorage.setItem('adminInfo', JSON.stringify(storedAdminInfo));
            
            // 触发自定义事件，通知其他组件更新
            window.dispatchEvent(new CustomEvent('adminInfoUpdated'));
          }
          
          this.closeEditInfoModal();
          showMessage.success('信息更新成功');
        } else {
          throw new Error(response.message || response.data?.message || '更新失败');
        }
      } catch (error) {
        console.error('更新信息失败:', error);
        const errorMsg = error.response?.data?.message || error.message || '更新失败，请重试';
        showMessage.error(errorMsg);
      } finally {
        this.savingEditInfo = false;
      }
    },

    // 发送忘记密码验证码
    async sendForgotPasswordCode() {
      if (!this.adminInfo.email) {
        showMessage.warning('您尚未绑定邮箱，请先绑定邮箱');
        return;
      }

      const email = this.forgotPasswordForm.email || this.adminInfo.email;
      const emailRegex = /^[A-Za-z0-9+_.-]+@(.+)$/;
      if (!emailRegex.test(email)) {
        showMessage.warning('请输入正确的邮箱格式');
        return;
      }

      try {
        const response = await adminAxios.post('/api/admin/auth/sendEmailCode', {
          email: email
        });

        // adminAxios返回的响应结构是 response.data
        const result = response.data || response;
        if (result.success || result.code === '200') {
          showMessage.success('验证码已发送到您的邮箱，请查收');
          // 开始倒计时
          this.forgotPasswordCodeCountdown = 120;
          this.forgotPasswordCodeTimer = setInterval(() => {
            this.forgotPasswordCodeCountdown--;
            if (this.forgotPasswordCodeCountdown <= 0) {
              clearInterval(this.forgotPasswordCodeTimer);
              this.forgotPasswordCodeTimer = null;
            }
          }, 1000);
        } else {
          showMessage.error(result.message || '发送验证码失败');
        }
      } catch (error) {
        console.error('发送邮箱验证码失败:', error);
        const errorMsg = error.response?.data?.message || error.message || '发送验证码失败，请稍后重试';
        showMessage.error(errorMsg);
      }
    },

    // 处理忘记密码（通过邮箱验证重置）
    async handleForgotPassword() {
      if (!this.isForgotPasswordFormValid) {
        showMessage.warning('请填写完整信息');
        return;
      }

      if (!this.adminInfo.email) {
        showMessage.warning('您尚未绑定邮箱，无法使用此功能');
        return;
      }

      const email = this.forgotPasswordForm.email || this.adminInfo.email;

      try {
        this.forgotPasswordLoading = true;

        const response = await adminAxios.post('/api/admin/auth/resetPasswordByEmail', {
          email: email,
          code: this.forgotPasswordForm.code,
          newPassword: this.forgotPasswordForm.newPassword
        }, {
          headers: { 'Content-Type': 'application/json' }
        });

        // adminAxios返回的响应结构是 response.data
        const result = response.data || response;
        if (result.success || result.code === '200') {
          showMessage.success(result.message || '密码重置成功');
          this.closePasswordModal();
          // 更新密码修改时间
          this.adminInfo.passwordChangedAt = new Date().toISOString();
        } else {
          showMessage.error(result.message || '密码重置失败');
        }
      } catch (error) {
        console.error('通过邮箱重置密码失败:', error);
        const errorMsg = error.response?.data?.message || error.message || '密码重置失败，请稍后重试';
        showMessage.error(errorMsg);
      } finally {
        this.forgotPasswordLoading = false;
      }
    }
  },
  beforeUnmount() {
    // 清理定时器
    if (this.forgotPasswordCodeTimer) {
      clearInterval(this.forgotPasswordCodeTimer);
    }
    if (this.onlineTimeInterval) {
      clearInterval(this.onlineTimeInterval);
    }
  }
};
</script>

<style scoped lang="scss">
/* 主容器 */
.admin-center-container {
  padding: 24px;
  background: linear-gradient(135deg, #f8fffe 0%, #ecf7ec 100%);
  min-height: 100vh;
}

/* 页面标题区域 */
.center-header {
  margin-bottom: 32px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 20px;
  padding: 28px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 8px 32px rgba(34, 197, 94, 0.1);
}

.title-section {
  flex: 1;
}

.center-title {
  font-size: 32px;
  font-weight: 800;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 50%, #4ade80 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.center-title i {
  color: #16a34a;
  font-size: 28px;
}

.center-subtitle {
  font-size: 16px;
  color: #16a34a;
  margin: 0;
  font-style: italic;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.refresh-btn {
  padding: 12px 24px;
  border: none;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  align-items: center;
  gap: 8px;
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  color: white;
  border: 2px solid transparent;
}

.refresh-btn:hover {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 12px 30px rgba(59, 130, 246, 0.5);
  border-color: #60a5fa;
}

.refresh-btn.refreshing {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  cursor: not-allowed;
}

/* 管理员信息卡片 */
.admin-info-section {
  margin-bottom: 32px;
}

.info-card {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 20px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 8px 32px rgba(34, 197, 94, 0.1);
  overflow: hidden;
}

.card-header {
  padding: 24px 28px 0;
  border-bottom: 1px solid #e5e7eb;
}

.card-title {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  margin: 0 0 16px 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-title i {
  color: #16a34a;
  font-size: 18px;
}

.card-content {
  padding: 28px;
}

.admin-profile {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 紧凑的头像和基本信息区域 */
.profile-compact {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
  border: 1px solid #e2e8f0;
}

.avatar-section {
  flex-shrink: 0;
}

.avatar-container {
  position: relative;
  width: 60px;
  height: 60px;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid #e2e8f0;
  cursor: pointer;
  transition: all 0.3s ease;
}

.avatar-container:hover {
  border-color: #16a34a;
  transform: scale(1.05);
}

.admin-avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  color: white;
}

.avatar-container:hover .avatar-overlay {
  opacity: 1;
}

.avatar-overlay i {
  font-size: 16px;
}

.basic-info {
  flex: 1;
}

.admin-name-section {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.admin-name {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
}

.admin-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.admin-id {
  font-size: 13px;
  color: #6b7280;
  font-weight: 500;
}

/* 紧凑的信息列表 */
.info-compact {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 12px;
}

.info-row {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 14px 16px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
  min-height: auto;
}

.info-row:hover {
  border-color: #16a34a;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(22, 163, 74, 0.1);
}

.info-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  font-weight: 600;
  color: #6b7280;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-label i {
  color: #16a34a;
  width: 14px;
  font-size: 13px;
}

.info-value {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  flex: 1;
  justify-content: flex-start;
  margin-top: 2px;
}

.info-value.editable {
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: all 0.3s ease;
}

.info-value.editable:hover {
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
}

.edit-icon {
  color: #16a34a;
  font-size: 12px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.info-value.editable:hover .edit-icon {
  opacity: 1;
}

.status-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 3px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  width: fit-content;
}

.status-badge.active {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  color: #16a34a;
  border: 1px solid #16a34a;
}

.super-admin-crown {
  color: #f59e0b;
  font-size: 18px;
}

.permission-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
  width: fit-content;
}

.permission-badge.full-access {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #1e40af;
  border: 1px solid #3b82f6;
}

.permission-badge.read-only {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #92400e;
  border: 1px solid #f59e0b;
}

/* 安全设置区域 */
.security-section {
  margin-bottom: 32px;
}

.security-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 24px;
}

.security-card {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 20px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 8px 32px rgba(34, 197, 94, 0.1);
  overflow: hidden;
  transition: all 0.3s ease;
}

.security-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 40px rgba(34, 197, 94, 0.15);
  border-color: #16a34a;
}

.security-info {
  margin-bottom: 20px;
}

.security-info p {
  color: #6b7280;
  margin: 0 0 12px 0;
  font-size: 14px;
}

.last-change {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #9ca3af;
  font-size: 13px;
}

.last-change i {
  color: #16a34a;
}

.security-btn {
  width: 100%;
  padding: 14px 20px;
  border: none;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 15px;
}

.password-btn {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  color: white;
}

.password-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(139, 92, 246, 0.4);
}

.face-status {
  margin-bottom: 20px;
}

.status-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  font-weight: 600;
}

.status-indicator.registered {
  color: #16a34a;
}

.status-indicator.not-registered {
  color: #ef4444;
}

.status-indicator i {
  font-size: 18px;
}

.face-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.face-buttons {
  display: flex;
  gap: 12px;
}

.face-register-btn {
  background: linear-gradient(135deg, #16a34a 0%, #059669 100%);
  color: white;
}

.face-register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(22, 163, 74, 0.4);
}

.face-update-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  color: white;
  flex: 1;
}

.face-update-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(59, 130, 246, 0.4);
}

.face-delete-btn {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  flex: 1;
}

.face-delete-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(239, 68, 68, 0.4);
}

/* 活动统计区域 */
.activity-section {
  margin-bottom: 32px;
}

.activity-card {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 20px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 8px 32px rgba(34, 197, 94, 0.1);
  overflow: hidden;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 16px;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
}

.stat-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(34, 197, 94, 0.1);
  border-color: #16a34a;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
}

.stat-item:nth-child(1) .stat-icon {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
}

.stat-item:nth-child(2) .stat-icon {
  background: linear-gradient(135deg, #16a34a 0%, #059669 100%);
}

.stat-item:nth-child(3) .stat-icon {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.stat-item:nth-child(4) .stat-icon {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: 800;
  color: #1f2937;
  font-family: 'Courier New', monospace;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 14px;
  color: #6b7280;
  font-weight: 600;
}

/* 弹窗样式 - 确保最最最顶层显示，覆盖所有元素包括菜单栏 */
.modal-overlay {
  position: fixed !important;
  top: 0 !important;
  left: 0 !important;
  right: 0 !important;
  bottom: 0 !important;
  width: 100vw !important;
  height: 100vh !important;
  background: rgba(0, 0, 0, 0.6) !important;
  display: flex !important;
  align-items: center !important;
  justify-content: center !important;
  z-index: 2147483646 !important; /* 比 ElMessage 低一级，确保 ElMessage 在最上层 */
  backdrop-filter: blur(6px) !important;
  -webkit-backdrop-filter: blur(6px) !important;
  overflow: auto !important;
  padding: 20px !important;
  margin: 0 !important;
  isolation: isolate !important;
  contain: layout style paint !important;
  pointer-events: auto !important;
}

.modal-content {
  background: white !important;
  border-radius: 20px !important;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3) !important;
  max-width: 500px !important;
  width: 90% !important;
  max-height: 80vh !important;
  overflow: hidden !important;
  animation: modal-appear 0.3s ease !important;
  position: relative !important;
  z-index: 2147483646 !important; /* 比 ElMessage 低一级，确保 ElMessage 在最上层 */
  margin: auto !important;
  display: flex !important;
  flex-direction: column !important;
  isolation: isolate !important;
  contain: layout style paint !important;
  transform: translateZ(0) !important;
  pointer-events: auto !important;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 28px;
  border-bottom: 1px solid #e5e7eb;
}

.modal-header h3 {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.modal-header h3 i {
  color: #16a34a;
}

.close-btn {
  width: 32px;
  height: 32px;
  border: none;
  background: #f3f4f6;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6b7280;
  transition: all 0.3s ease;
}

.close-btn:hover {
  background: #ef4444;
  color: white;
  transform: scale(1.1);
}

.modal-body {
  padding: 28px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  flex: 1;
  overflow-y: auto;
}

.modal-footer {
  padding: 20px 28px 28px 28px;
  display: flex;
  gap: 16px;
  justify-content: flex-end;
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%);
  border-top: 1px solid #e2e8f0;
}

/* 头像上传样式 */
.avatar-upload {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.upload-area {
  border: 2px dashed #d1d5db;
  border-radius: 16px;
  padding: 40px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: linear-gradient(135deg, #f9fafb 0%, #f3f4f6 100%);
}

.upload-area:hover {
  border-color: #16a34a;
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
}

.upload-placeholder i {
  font-size: 48px;
  color: #9ca3af;
  margin-bottom: 16px;
}

.upload-placeholder p {
  font-size: 16px;
  font-weight: 600;
  color: #374151;
  margin: 0 0 8px 0;
}

.upload-placeholder small {
  color: #6b7280;
  font-size: 14px;
}

.image-preview {
  position: relative;
  width: 200px;
  height: 200px;
  margin: 0 auto;
  border-radius: 16px;
  overflow: hidden;
  border: 2px solid #e2e8f0;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.image-preview:hover .preview-overlay {
  opacity: 1;
}

.change-btn {
  padding: 8px 16px;
  background: #16a34a;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 密码表单样式 */
.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 8px;
}

.required {
  color: #ef4444;
}

.password-input {
  position: relative;
}

.form-control {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 16px;
  transition: all 0.3s ease;
  background: white;
}

.form-control:focus {
  outline: none;
  border-color: #16a34a;
  box-shadow: 0 0 0 3px rgba(22, 163, 74, 0.1);
}

.password-toggle {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: #6b7280;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: color 0.3s ease;
}

.password-toggle:hover {
  color: #16a34a;
}

.password-strength {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.strength-bar {
  flex: 1;
  height: 4px;
  background: #e5e7eb;
  border-radius: 2px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  transition: all 0.3s ease;
  border-radius: 2px;
}

.strength-fill.weak {
  background: #ef4444;
}

.strength-fill.medium {
  background: #f59e0b;
}

.strength-fill.strong {
  background: #16a34a;
}

.strength-text {
  font-size: 12px;
  font-weight: 600;
  min-width: 30px;
}

.strength-text.weak {
  color: #ef4444;
}

.strength-text.medium {
  color: #f59e0b;
}

.strength-text.strong {
  color: #16a34a;
}

.password-mismatch {
  margin-top: 8px;
  color: #ef4444;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 密码修改方式切换 */
.password-method-switch {
  display: flex;
  gap: 12px;
  margin-bottom: 24px;
  padding: 4px;
  background: #f3f4f6;
  border-radius: 12px;
}

.method-switch-btn {
  flex: 1;
  padding: 10px 16px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: #6b7280;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.method-switch-btn:hover {
  background: rgba(22, 163, 74, 0.1);
  color: #16a34a;
}

.method-switch-btn.active {
  background: linear-gradient(135deg, #16a34a 0%, #059669 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(22, 163, 74, 0.3);
}

.method-switch-btn i {
  font-size: 14px;
}

/* 忘记密码表单样式 */
.forgot-password-form {
  margin-top: 20px;
}

.forgot-password-tips {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: #f0f9ff;
  border-radius: 8px;
  border-left: 4px solid #1890ff;
  margin-bottom: 20px;
}

.forgot-password-tips i {
  color: #1890ff;
  font-size: 16px;
}

.forgot-password-tips p {
  color: #1890ff;
  font-size: 14px;
  margin: 0;
}

.form-tip {
  font-size: 12px;
  margin-top: 4px;
}

/* 验证码输入框样式 */
.code-input-wrapper {
  display: flex;
  gap: 10px;
  width: 100%;
  max-width: 400px;
  align-items: stretch;
}

.code-input {
  flex: 1;
  padding: 12px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 16px;
  transition: all 0.3s ease;
  background: white;
  min-width: 0;
}

.code-input:focus {
  outline: none;
  border-color: #16a34a;
  box-shadow: 0 0 0 3px rgba(22, 163, 74, 0.1);
}

.code-input::placeholder {
  color: #9ca3af;
}

.get-code-btn {
  flex-shrink: 0;
  min-width: 120px;
  white-space: nowrap;
}

/* 邮箱输入框样式 */
.email-input-wrapper {
  width: 100%;
  max-width: 400px;
}

.email-input {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 16px;
  transition: all 0.3s ease;
  background: white;
}

.email-input:focus {
  outline: none;
  border-color: #16a34a;
  box-shadow: 0 0 0 3px rgba(22, 163, 74, 0.1);
}

.email-input:disabled {
  background: #f3f4f6;
  color: #6b7280;
  cursor: not-allowed;
}

.email-input::placeholder {
  color: #9ca3af;
}

/* 按钮样式 */
.btn {
  padding: 12px 24px;
  border: 2px solid transparent;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  min-width: 120px;
  justify-content: center;
}

.btn.btn-primary {
  background: linear-gradient(135deg, #16a34a 0%, #059669 100%);
  color: white;
  border-color: #16a34a;
}

.btn.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 8px 25px rgba(22, 163, 74, 0.4);
}

.btn.btn-secondary {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #374151;
  border-color: #d1d5db;
}

.btn.btn-secondary:hover {
  background: linear-gradient(135deg, #e5e7eb 0%, #d1d5db 100%);
  transform: translateY(-2px) scale(1.02);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none !important;
}

/* 动画 */
@keyframes modal-appear {
  from {
    opacity: 0;
    transform: scale(0.9) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .admin-center-container {
    padding: 16px;
  }

  .header-content {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .profile-compact {
    flex-direction: column;
    text-align: center;
    gap: 16px;
    padding: 16px;
  }

  .admin-meta {
    justify-content: center;
  }

  .info-compact {
    grid-template-columns: 1fr;
    gap: 10px;
  }

  .security-grid {
    grid-template-columns: 1fr;
  }

  .stats-grid {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  }

  .modal-content {
    width: 95%;
    max-height: 90vh;
  }
}

@media (max-width: 768px) {
  .center-title {
    font-size: 24px;
  }

  .profile-compact {
    padding: 14px;
  }

  .avatar-container {
    width: 50px;
    height: 50px;
  }

  .admin-name {
    font-size: 16px;
  }

  .info-row {
    padding: 12px 14px;
    min-height: auto;
  }

  .info-label {
    font-size: 11px;
  }

  .info-value {
    font-size: 14px;
  }

  .security-grid {
    gap: 16px;
  }

  .stats-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .stat-item {
    padding: 16px;
  }

  .stat-icon {
    width: 40px;
    height: 40px;
    font-size: 18px;
  }

  .stat-value {
    font-size: 20px;
  }

  .face-buttons {
    flex-direction: column;
  }

  .modal-body {
    padding: 20px;
  }

  .modal-footer {
    padding: 16px 20px;
    flex-direction: column;
  }

  .btn {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .admin-center-container {
    padding: 12px;
  }

  .header-content {
    padding: 20px;
  }

  .card-content {
    padding: 20px;
  }

  .center-title {
    font-size: 20px;
  }

  .center-subtitle {
    font-size: 14px;
  }

  .avatar-container {
    width: 80px;
    height: 80px;
  }

  .info-row {
    padding: 10px 12px;
  }

  .info-value {
    font-size: 13px;
  }

  .stat-value {
    font-size: 18px;
  }

  .modal-content {
    width: 98%;
    margin: 10px;
  }
}

/* 全局样式确保弹窗在最最最顶层 - 覆盖所有元素 */
body .modal-overlay,
html body .modal-overlay,
#app .modal-overlay,
div.modal-overlay {
  position: fixed !important;
  z-index: 2147483647 !important; /* 最大整数 z-index 值 */
  top: 0 !important;
  left: 0 !important;
  right: 0 !important;
  bottom: 0 !important;
  width: 100vw !important;
  height: 100vh !important;
  isolation: isolate;
  contain: layout style paint;
}

body .modal-content,
html body .modal-content,
#app .modal-content,
div.modal-content {
  position: relative !important;
  z-index: 2147483647 !important; /* 最大整数 z-index 值 */
}

/* 确保所有弹窗覆盖菜单栏，但比 ElMessage 低一级 */
.password-modal-overlay,
.face-modal-overlay,
.avatar-modal-overlay,
.edit-info-modal-overlay {
  z-index: 2147483646 !important; /* 比 ElMessage 低一级 */
}

.password-modal,
.face-modal,
.avatar-modal,
.edit-info-modal {
  z-index: 2147483646 !important; /* 比 ElMessage 低一级 */
}

/* 人脸注册弹窗样式 */
.face-modal {
  max-width: 600px;
}

/* 头像弹窗样式 */
.avatar-modal {
  max-width: 500px;
}

.face-register-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.register-steps {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 32px;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  position: relative;
}

.step-number {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #e5e7eb;
  color: #6b7280;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 16px;
  transition: all 0.3s ease;
}

.step.active .step-number {
  background: #16a34a;
  color: white;
}

.step.completed .step-number {
  background: #16a34a;
  color: white;
}

.step.completed .step-number::after {
  content: '✓';
  font-size: 14px;
}

.step-text {
  font-size: 14px;
  font-weight: 600;
  color: #6b7280;
  transition: color 0.3s ease;
}

.step.active .step-text {
  color: #16a34a;
}

.step-line {
  width: 60px;
  height: 2px;
  background: #e5e7eb;
  margin: 0 16px;
  transition: background 0.3s ease;
}

.step-line.active {
  background: #16a34a;
}

.step-content {
  min-height: 300px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.auth-section h4,
.face-capture-section h4,
.success-section h4 {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 8px 0;
  text-align: center;
}

.auth-section p,
.face-capture-section p {
  color: #6b7280;
  text-align: center;
  margin-bottom: 24px;
}

.camera-container {
  position: relative;
  width: 320px;
  height: 240px;
  margin: 0 auto 20px;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid #e2e8f0;
  background: #f3f4f6;
}

.camera-video {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.face-guide {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  pointer-events: none;
}

.guide-circle {
  width: 150px;
  height: 150px;
  border: 3px solid #16a34a;
  border-radius: 50%;
  opacity: 0.8;
}

.guide-text {
  margin-top: 16px;
  color: white;
  font-size: 14px;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.5);
}

.capture-controls {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-bottom: 20px;
}

.captured-preview {
  text-align: center;
}

.captured-preview h5 {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 12px 0;
}

.face-preview {
  width: 150px;
  height: 150px;
  border-radius: 12px;
  object-fit: cover;
  border: 2px solid #e2e8f0;
  margin-bottom: 16px;
}

.preview-actions {
  display: flex;
  justify-content: center;
}

.success-section {
  text-align: center;
}

.success-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.success-icon i {
  font-size: 40px;
  color: #16a34a;
}

.success-section p {
  color: #6b7280;
  margin-bottom: 24px;
}

.success-tips {
  text-align: left;
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  padding: 20px;
  border-radius: 12px;
  border: 1px solid #bbf7d0;
}

.success-tips h5 {
  font-size: 16px;
  font-weight: 600;
  color: #16a34a;
  margin: 0 0 12px 0;
}

.success-tips ul {
  margin: 0;
  padding-left: 20px;
}

.success-tips li {
  color: #374151;
  font-size: 14px;
  margin-bottom: 8px;
  line-height: 1.5;
}

.success-tips li:last-child {
  margin-bottom: 0;
}
</style>
