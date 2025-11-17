<template>
  <div class="admin-center-modal">
    <!-- 管理员信息卡片 -->
    <div class="admin-info-section">
      <div class="info-card">
        <div class="card-content">
          <div class="admin-profile">
            <!-- 头像和基本信息区域 -->
            <div class="profile-header">
              <div class="avatar-section">
                <div class="avatar-container">
                  <img :src="adminInfo.avatar || defaultAvatar" :alt="adminInfo.nickname" class="admin-avatar" />
                  <div class="avatar-overlay" @click="showAvatarModal">
                    <i class="fas fa-camera"></i>
                    <span>更换头像</span>
                  </div>
                </div>
              </div>
              <div class="basic-info">
                <div class="admin-name-section">
                  <h3 class="admin-name">{{ adminInfo.nickname }}</h3>
                  <div class="admin-id">
                    <span>ID: {{ adminInfo.id }}</span>
                    <i v-if="adminInfo.id === 1" class="fas fa-crown super-admin-crown" title="超级管理员"></i>
                  </div>
                </div>
                <div class="permission-section">
                  <div class="permission-badge" :class="adminInfo.permission === 1 ? 'full-access' : 'read-only'">
                    <i :class="adminInfo.permission === 1 ? 'fas fa-key' : 'fas fa-eye'"></i>
                    {{ adminInfo.permission === 1 ? '完全权限' : '只读权限' }}
                  </div>
                </div>
              </div>
            </div>
            
            <!-- 快速操作按钮 -->
            <div class="quick-actions">
              <button class="action-btn primary" @click="showPasswordModal">
                <i class="fas fa-key"></i>
                <span>修改密码</span>
              </button>
              <button class="action-btn secondary" @click="showFaceRegisterModal" v-if="!adminInfo.faceRegistered">
                <i class="fas fa-user-circle"></i>
                <span>注册人脸</span>
              </button>
              <button class="action-btn secondary" @click="showFaceUpdateModal" v-else>
                <i class="fas fa-sync"></i>
                <span>更新人脸</span>
              </button>
            </div>

            <!-- 基本信息展示 -->
            <div class="info-summary">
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
                <div class="info-value">
                  <span>{{ adminInfo.email || '未设置' }}</span>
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
            </div>

            <!-- 查看完整信息按钮 -->
            <div class="view-full-btn">
              <button class="full-info-btn" @click="goToFullPage">
                <i class="fas fa-external-link-alt"></i>
                <span>查看完整信息</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 头像修改弹窗 -->
    <div v-if="showAvatarDialog" class="modal-overlay" @click="closeAvatarModal">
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
          <button class="btn btn-primary" @click="uploadAvatar" :disabled="!previewImage">
            <i class="fas fa-save"></i>
            保存头像
          </button>
          <button class="btn btn-secondary" @click="closeAvatarModal">取消</button>
        </div>
      </div>
    </div>

    <!-- 密码修改弹窗 -->
    <div v-if="showPasswordDialog" class="modal-overlay" @click="closePasswordModal">
      <div class="modal-content password-modal" @click.stop>
        <div class="modal-header">
          <h3><i class="fas fa-lock"></i> 修改密码</h3>
          <button class="close-btn" @click="closePasswordModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="changePassword">
            <div class="form-group">
              <label>当前密码 <span class="required">*</span></label>
              <div class="password-input">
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
              <div class="password-input">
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
              <div class="password-input">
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
        </div>
        <div class="modal-footer">
          <button class="btn btn-primary" @click="changePassword" :disabled="!isPasswordFormValid">
            <i class="fas fa-save"></i>
            修改密码
          </button>
          <button class="btn btn-secondary" @click="closePasswordModal">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import adminAxios from '@/utils/adminAxios.js';

export default {
  name: 'AdminCenterModal',
  data() {
    return {
      adminInfo: {
        id: null,
        nickname: '',
        phone: '',
        email: '',
        avatar: '',
        permission: 0,
        faceRegistered: false,
        createdAt: null,
        lastLoginAt: null,
        passwordChangedAt: null
      },
      
      // 弹窗状态
      showAvatarDialog: false,
      showPasswordDialog: false,
      
      // 头像相关
      previewImage: null,
      selectedFile: null,
      
      // 密码相关
      passwordForm: {
        currentPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      showCurrentPassword: false,
      showNewPassword: false,
      showConfirmPassword: false,
      
      defaultAvatar: '/default-avatar.png'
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
    }
  },
  mounted() {
    this.loadAdminInfo();
  },
  methods: {
    loadAdminInfo() {
      try {
        // 从sessionStorage获取管理员信息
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
            faceRegistered: storedAdminInfo.faceRegistered || false,
            createdAt: storedAdminInfo.createdAt,
            lastLoginAt: storedAdminInfo.lastLoginAt || new Date().toISOString(),
            passwordChangedAt: storedAdminInfo.passwordChangedAt
          };
        }
      } catch (error) {
        console.error('解析管理员信息失败:', error);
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
    
    // 跳转到完整页面
    goToFullPage() {
      this.$router.push('/admin/admin-center');
      this.$emit('close'); // 关闭弹窗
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
        alert('文件大小不能超过5MB');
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
      
      try {
        const formData = new FormData();
        formData.append('avatar', this.selectedFile);
        
        const response = await adminAxios.post('/api/admin/auth/uploadAvatar', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });
        
        if (response.success) {
          this.adminInfo.avatar = response.data.avatarUrl;
          // 更新sessionStorage
          const adminInfoStr = sessionStorage.getItem('adminInfo');
          if (adminInfoStr) {
            const adminInfo = JSON.parse(adminInfoStr);
            adminInfo.avatar = response.data.avatarUrl;
            sessionStorage.setItem('adminInfo', JSON.stringify(adminInfo));
          }
          this.closeAvatarModal();
          alert('头像更新成功');
          this.$emit('avatar-updated', response.data.avatarUrl); // 通知父组件更新头像
        } else {
          alert(response.message || '头像上传失败');
        }
      } catch (error) {
        console.error('上传头像失败:', error);
        alert('头像上传失败，请重试');
      }
    },
    
    // 密码相关方法
    showPasswordModal() {
      this.showPasswordDialog = true;
      this.passwordForm = {
        currentPassword: '',
        newPassword: '',
        confirmPassword: ''
      };
      this.showCurrentPassword = false;
      this.showNewPassword = false;
      this.showConfirmPassword = false;
    },
    
    closePasswordModal() {
      this.showPasswordDialog = false;
      this.passwordForm = {
        currentPassword: '',
        newPassword: '',
        confirmPassword: ''
      };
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
          alert('密码修改成功');
          this.adminInfo.passwordChangedAt = new Date().toISOString();
        } else {
          alert(response.message || '密码修改失败');
        }
      } catch (error) {
        console.error('修改密码失败:', error);
        alert('密码修改失败，请重试');
      }
    },
    
    // 人脸识别相关方法
    showFaceRegisterModal() {
      alert('人脸注册功能开发中...');
    },
    
    showFaceUpdateModal() {
      alert('人脸更新功能开发中...');
    },
    
    // 编辑信息方法
    editPhone() {
      const newPhone = prompt('请输入新手机号:', this.adminInfo.phone);
      if (newPhone && newPhone !== this.adminInfo.phone) {
        if (!/^1[3-9]\d{9}$/.test(newPhone)) {
          alert('请输入正确的手机号格式');
          return;
        }
        this.updateAdminInfo({ phone: newPhone });
      }
    },
    
    async updateAdminInfo(updateData) {
      try {
        const response = await adminAxios.put('/api/admin/auth/updateProfile', updateData);
        if (response.success) {
          Object.assign(this.adminInfo, updateData);
          // 更新sessionStorage
          const adminInfoStr = sessionStorage.getItem('adminInfo');
          if (adminInfoStr) {
            const adminInfo = JSON.parse(adminInfoStr);
            Object.assign(adminInfo, updateData);
            sessionStorage.setItem('adminInfo', JSON.stringify(adminInfo));
          }
          alert('信息更新成功');
        } else {
          alert(response.message || '更新失败');
        }
      } catch (error) {
        console.error('更新信息失败:', error);
        alert('更新失败，请重试');
      }
    }
  }
};
</script>

<style scoped lang="scss">
/* 弹窗版本的管理员中心样式 */
.admin-center-modal {
  width: 100%;
  max-width: 500px;
}

/* 管理员信息卡片 */
.admin-info-section {
  margin-bottom: 0;
}

.info-card {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 16px;
  border: 1px solid #e2e8f0;
  overflow: hidden;
}

.card-content {
  padding: 24px;
}

.admin-profile {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 头像和基本信息区域 */
.profile-header {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
  border: 1px solid #e2e8f0;
}

.avatar-section {
  flex-shrink: 0;
}

.avatar-container {
  position: relative;
  width: 80px;
  height: 80px;
  border-radius: 16px;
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
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  color: white;
  font-size: 11px;
  font-weight: 600;
}

.avatar-container:hover .avatar-overlay {
  opacity: 1;
}

.avatar-overlay i {
  font-size: 16px;
  margin-bottom: 4px;
}

.basic-info {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-name-section {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.admin-name {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
}

.admin-id {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #6b7280;
  font-weight: 500;
}

.super-admin-crown {
  color: #f59e0b;
  font-size: 16px;
}

.permission-section {
  display: flex;
  align-items: center;
}

.permission-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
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

/* 快速操作按钮 */
.quick-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  flex: 1;
  padding: 12px 16px;
  border: none;
  border-radius: 10px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 14px;
}

.action-btn.primary {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  color: white;
}

.action-btn.primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(139, 92, 246, 0.4);
}

.action-btn.secondary {
  background: linear-gradient(135deg, #16a34a 0%, #059669 100%);
  color: white;
}

.action-btn.secondary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(22, 163, 74, 0.4);
}

/* 基本信息展示 */
.info-summary {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 10px;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
}

.info-row:hover {
  border-color: #16a34a;
  transform: translateY(-1px);
  box-shadow: 0 2px 10px rgba(22, 163, 74, 0.1);
}

.info-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 600;
  color: #6b7280;
}

.info-label i {
  color: #16a34a;
  width: 16px;
}

.info-value {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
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

/* 查看完整信息按钮 */
.view-full-btn {
  margin-top: 8px;
}

.full-info-btn {
  width: 100%;
  padding: 12px 20px;
  border: 2px solid #16a34a;
  border-radius: 10px;
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  color: #16a34a;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 14px;
}

.full-info-btn:hover {
  background: linear-gradient(135deg, #16a34a 0%, #059669 100%);
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(22, 163, 74, 0.3);
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  backdrop-filter: blur(4px);
}

.modal-content {
  background: white;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  max-width: 450px;
  width: 90%;
  max-height: 90vh;
  overflow-y: auto;
  animation: modal-appear 0.3s ease-out;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #e5e7eb;
}

.modal-header h3 {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.modal-header h3 i {
  color: #16a34a;
}

.close-btn {
  width: 28px;
  height: 28px;
  border: none;
  background: #f3f4f6;
  border-radius: 6px;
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
  padding: 24px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid #e5e7eb;
  background: #f9fafb;
}

/* 头像上传样式 */
.avatar-upload {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.upload-area {
  border: 2px dashed #d1d5db;
  border-radius: 12px;
  padding: 32px 16px;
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
  font-size: 40px;
  color: #9ca3af;
  margin-bottom: 12px;
}

.upload-placeholder p {
  font-size: 15px;
  font-weight: 600;
  color: #374151;
  margin: 0 0 6px 0;
}

.upload-placeholder small {
  color: #6b7280;
  font-size: 13px;
}

.image-preview {
  position: relative;
  width: 160px;
  height: 160px;
  margin: 0 auto;
  border-radius: 12px;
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
  padding: 6px 12px;
  background: #16a34a;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 密码表单样式 */
.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 6px;
}

.required {
  color: #ef4444;
}

.password-input {
  position: relative;
}

.form-control {
  width: 100%;
  padding: 10px 14px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-size: 14px;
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
  right: 10px;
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
  margin-top: 6px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.strength-bar {
  flex: 1;
  height: 3px;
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
  font-size: 11px;
  font-weight: 600;
  min-width: 24px;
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
  margin-top: 6px;
  color: #ef4444;
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
}

/* 按钮样式 */
.btn {
  padding: 10px 20px;
  border: 2px solid transparent;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  min-width: 100px;
  justify-content: center;
}

.btn.btn-primary {
  background: linear-gradient(135deg, #16a34a 0%, #059669 100%);
  color: white;
  border-color: #16a34a;
}

.btn.btn-primary:hover:not(:disabled) {
  transform: translateY(-1px) scale(1.02);
  box-shadow: 0 6px 20px rgba(22, 163, 74, 0.4);
}

.btn.btn-secondary {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #374151;
  border-color: #d1d5db;
}

.btn.btn-secondary:hover {
  background: linear-gradient(135deg, #e5e7eb 0%, #d1d5db 100%);
  transform: translateY(-1px) scale(1.02);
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
@media (max-width: 768px) {
  .profile-header {
    flex-direction: column;
    text-align: center;
    gap: 16px;
  }

  .basic-info {
    flex-direction: column;
    gap: 12px;
  }

  .quick-actions {
    flex-direction: column;
  }

  .modal-content {
    width: 95%;
    max-height: 90vh;
  }

  .modal-body {
    padding: 20px;
  }

  .modal-footer {
    padding: 12px 20px;
    flex-direction: column;
  }

  .btn {
    width: 100%;
  }
}
</style>
