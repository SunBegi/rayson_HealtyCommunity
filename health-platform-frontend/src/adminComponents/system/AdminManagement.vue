<template>
  <div class="admin-management-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-left">
          <h1 class="page-title">
            <i class="fas fa-users-cog"></i>
            管理员管理
          </h1>
          <p class="page-subtitle">Admin Management</p>
        </div>
        <div class="header-actions">
          <button class="refresh-btn" :class="{ 'refreshing': isRefreshing }" @click="refreshData" :disabled="isRefreshing" title="刷新数据">
            <i class="fas fa-sync-alt" :class="{ 'fa-spin': isRefreshing }"></i>
            {{ isRefreshing ? '刷新中...' : '刷新数据' }}
          </button>
          <button class="add-admin-btn" @click="showAddAdminModal" title="添加新管理员">
            <i class="fas fa-plus"></i>
            添加管理员
          </button>
        </div>
      </div>
    </div>

    <!-- 管理员列表 -->
    <div class="admin-list-section">
      <div class="section-header">
        <h2>管理员列表</h2>
        <div class="list-stats">
          <span class="stat-item">
            <i class="fas fa-users"></i>
            总计 {{ admins.length }} 人
          </span>
          <span class="stat-item">
            <i class="fas fa-crown"></i>
            超级管理员 {{ superAdminCount }} 人
          </span>
          <span class="stat-item" v-if="currentAdmin.id">
            <i class="fas fa-user"></i>
            当前用户: {{ currentAdmin.nickname || currentAdmin.id }} (权限: {{ currentAdmin.permission }})
          </span>
        </div>
      </div>

      <div class="admin-table-wrapper">
        <table class="admin-table">
          <thead>
            <tr>
              <th style="width: 60px;">ID</th>
              <th style="width: 60px;">头像</th>
              <th style="width: 100px;">昵称</th>
              <th style="width: 120px;">手机号</th>
              <th style="width: 120px;">权限等级</th>
              <th style="width: 100px;">人脸注册</th>
              <th style="width: 140px;">创建时间</th>
              <th style="width: 160px;">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="admin in admins" :key="admin.id" class="admin-row">
              <td class="id-cell">
                <div class="id-container">
                  <span class="admin-id">{{ admin.id }}</span>
                  <i v-if="admin.id === 1" class="fas fa-crown super-admin-crown" title="超级管理员"></i>
                </div>
              </td>
              <td class="avatar-cell">
                <div class="admin-avatar">
                  <img :src="admin.avatar || defaultAvatar" :alt="admin.nickname" />
                </div>
              </td>
              <td class="name-cell">
                <div class="admin-name">{{ admin.nickname }}</div>
              </td>
              <td class="phone-cell">
                <span class="phone-number">{{ admin.phone }}</span>
              </td>
              <td class="permission-cell">
                <div class="permission-badge" :class="admin.permission === 1 ? 'full-access' : 'read-only'">
                  <i :class="admin.permission === 1 ? 'fas fa-key' : 'fas fa-eye'"></i>
                  {{ admin.permission === 1 ? '完全权限' : '只读权限' }}
                </div>
              </td>
              <td class="face-cell">
                <div class="face-status" :class="admin.faceRegistered ? 'registered' : 'not-registered'">
                  <i :class="admin.faceRegistered ? 'fas fa-check-circle' : 'fas fa-times-circle'"></i>
                  {{ admin.faceRegistered ? '已注册' : '未注册' }}
                </div>
              </td>
              <td class="time-cell">
                <span class="create-time">{{ formatDateTime(admin.createdAt) }}</span>
              </td>
              <td class="action-cell">
                <div class="action-buttons">
                  <!-- 编辑按钮 -->
                  <button
                    class="action-btn edit"
                    @click="editAdmin(admin)"
                    :disabled="!canManageAdmins"
                    :title="canManageAdmins ? '编辑管理员信息' : '权限不足：仅超级管理员可编辑'"
                  >
                    <i class="fas fa-edit"></i>
                  </button>

                  <!-- 权限管理按钮 -->
                  <button
                    class="action-btn permission"
                    @click="managePermission(admin)"
                    :disabled="!canSetPermissions || admin.id === 1"
                    :title="getPermissionButtonTitle(admin)"
                  >
                    <i class="fas fa-shield-alt"></i>
                  </button>

                  <!-- 人脸管理按钮 -->
                  <button
                    class="action-btn face"
                    @click="manageFace(admin)"
                    :disabled="!canManageFace(admin)"
                    :title="getFaceButtonTitle(admin)"
                  >
                    <i class="fas fa-user-circle"></i>
                  </button>

                  <!-- 删除按钮 -->
                  <button
                    class="action-btn delete"
                    @click="deleteAdmin(admin)"
                    :disabled="!canManageAdmins || admin.id === 1"
                    :title="getDeleteButtonTitle(admin)"
                  >
                    <i class="fas fa-trash"></i>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- 添加/编辑管理员弹窗 -->
    <div v-if="showAdminDialog" class="modal-overlay" @click="closeAdminModal">
      <div class="modal-content admin-modal" @click.stop>
        <div class="modal-header">
          <h3>
            <i class="fas fa-user-plus"></i>
            {{ isEditing ? '编辑管理员' : '添加管理员' }}
          </h3>
          <button class="close-btn" @click="closeAdminModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveAdmin">
            <div class="form-group">
              <label>昵称 <span class="required">*</span></label>
              <input v-model="adminForm.nickname" type="text" class="form-control" placeholder="请输入管理员昵称" required>
            </div>
            <div class="form-group">
              <label>手机号 <span class="required">*</span></label>
              <input v-model="adminForm.phone" type="tel" class="form-control" placeholder="请输入手机号" required maxlength="11">
            </div>
            <div class="form-group" v-if="!isEditing">
              <label>密码 <span class="required">*</span></label>
              <input v-model="adminForm.password" type="password" class="form-control" placeholder="请输入密码" required>
            </div>
            <div class="form-group">
              <label>头像URL</label>
              <input v-model="adminForm.avatar" type="url" class="form-control" placeholder="请输入头像URL（可选）">
            </div>
          </form>
        </div>
        <div class="modal-footer">
          <button class="btn btn-primary" @click="saveAdmin" :disabled="!adminForm.nickname || !adminForm.phone">
            <i class="fas fa-save"></i>
            {{ isEditing ? '保存修改' : '添加管理员' }}
          </button>
          <button class="btn btn-secondary" @click="closeAdminModal">取消</button>
        </div>
      </div>
    </div>

    <!-- 权限管理弹窗 -->
    <div v-if="showPermissionDialog" class="modal-overlay" @click="closePermissionModal">
      <div class="modal-content permission-modal" @click.stop>
        <div class="modal-header">
          <h3>
            <i class="fas fa-shield-alt"></i>
            权限管理 - {{ selectedAdmin?.nickname }}
          </h3>
          <button class="close-btn" @click="closePermissionModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="permission-info">
            <div class="current-admin-info">
              <h4>当前管理员信息</h4>
              <p><strong>昵称：</strong>{{ selectedAdmin?.nickname }}</p>
              <p><strong>手机号：</strong>{{ selectedAdmin?.phone }}</p>
              <p><strong>当前权限：</strong>
                <span :class="selectedAdmin?.permission === 1 ? 'permission-full' : 'permission-readonly'">
                  {{ selectedAdmin?.permission === 1 ? '完全权限' : '只读权限' }}
                </span>
              </p>
            </div>
          </div>

          <div class="permission-options">
            <div class="permission-option" :class="{ 'selected': permissionForm.permission === 0 }" @click="permissionForm.permission = 0">
              <div class="option-icon">
                <i class="fas fa-eye"></i>
              </div>
              <div class="option-content">
                <h4>只读权限 (0)</h4>
                <p>只能浏览页面，无法进行增删改操作</p>
                <ul class="permission-details">
                  <li>✅ 查看管理员列表</li>
                  <li>✅ 查看系统设置</li>
                  <li>❌ 添加/编辑/删除管理员</li>
                  <li>❌ 修改权限设置</li>
                  <li>❌ 系统配置修改</li>
                </ul>
              </div>
              <div class="option-radio">
                <input type="radio" :checked="permissionForm.permission === 0" readonly>
              </div>
            </div>
            <div class="permission-option" :class="{ 'selected': permissionForm.permission === 1 }" @click="permissionForm.permission = 1">
              <div class="option-icon">
                <i class="fas fa-key"></i>
              </div>
              <div class="option-content">
                <h4>完全权限 (1)</h4>
                <p>可以使用系统的所有功能，包括增删改操作</p>
                <ul class="permission-details">
                  <li>✅ 查看管理员列表</li>
                  <li>✅ 添加/编辑/删除管理员</li>
                  <li>✅ 修改权限设置</li>
                  <li>✅ 系统配置修改</li>
                  <li>✅ 所有管理功能</li>
                </ul>
              </div>
              <div class="option-radio">
                <input type="radio" :checked="permissionForm.permission === 1" readonly>
              </div>
            </div>
          </div>

          <div class="permission-warning">
            <div class="warning-box">
              <i class="fas fa-exclamation-triangle"></i>
              <div>
                <strong>权限修改说明：</strong>
                <p>• 只有超级管理员（ID=1）可以修改其他管理员的权限</p>
                <p>• 超级管理员的权限不可修改</p>
                <p>• 权限修改后需要重新登录才能生效</p>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-primary" @click="updatePermission">
            <i class="fas fa-save"></i>
            保存权限
          </button>
          <button class="btn btn-secondary" @click="closePermissionModal">取消</button>
        </div>
      </div>
    </div>

    <!-- 人脸管理弹窗 -->
    <div v-if="showFaceDialog" class="modal-overlay" @click="closeFaceModal">
      <div class="modal-content face-modal" @click.stop>
        <div class="modal-header">
          <h3>
            <i class="fas fa-user-circle"></i>
            人脸管理 - {{ selectedAdmin?.nickname }}
          </h3>
          <button class="close-btn" @click="closeFaceModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="face-management">
            <div class="face-status-info">
              <div class="status-icon" :class="selectedAdmin?.faceRegistered ? 'registered' : 'not-registered'">
                <i :class="selectedAdmin?.faceRegistered ? 'fas fa-check-circle' : 'fas fa-times-circle'"></i>
              </div>
              <div class="status-text">
                <h4>{{ selectedAdmin?.faceRegistered ? '人脸已注册' : '人脸未注册' }}</h4>
                <p>{{ selectedAdmin?.faceRegistered ? '该管理员已完成人脸注册，可以使用人脸识别登录' : '该管理员尚未注册人脸信息' }}</p>
              </div>
            </div>
            
            <div class="face-actions">
              <div v-if="!selectedAdmin?.faceRegistered" class="register-section">
                <h4>注册人脸</h4>
                <p class="register-hint">请先验证管理员身份，然后进行人脸注册</p>
                <div class="auth-form">
                  <div class="form-group">
                    <label>手机号</label>
                    <input v-model="faceForm.phone" type="tel" class="form-control" placeholder="请输入手机号" maxlength="11">
                  </div>
                  <div class="form-group">
                    <label>密码</label>
                    <input v-model="faceForm.password" type="password" class="form-control" placeholder="请输入密码">
                  </div>
                  <div class="form-group">
                    <label>人脸照片</label>
                    <div class="face-capture">
                      <input type="file" ref="faceImageInput" @change="handleImageSelect" accept="image/*" style="display: none;">
                      <button class="capture-btn" @click="$refs.faceImageInput.click()">
                        <i class="fas fa-camera"></i>
                        选择照片
                      </button>
                      <div v-if="faceForm.imagePreview" class="image-preview">
                        <img :src="faceForm.imagePreview" alt="人脸预览">
                      </div>
                    </div>
                  </div>
                </div>
                <button class="btn btn-primary" @click="registerFace" :disabled="!canRegisterFace">
                  <i class="fas fa-user-plus"></i>
                  注册人脸
                </button>
              </div>
              
              <div v-else class="delete-section">
                <h4>删除人脸信息</h4>
                <p class="delete-hint">删除后该管理员将无法使用人脸识别登录</p>
                <button class="btn btn-danger" @click="deleteFace">
                  <i class="fas fa-trash"></i>
                  删除人脸信息
                </button>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="closeFaceModal">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>

import adminAxios from "@/utils/adminAxios.js";

export default {
  name: 'AdminManagement',
  data() {
    return {
      // 管理员列表
      admins: [],
      
      // 当前登录管理员信息
      currentAdmin: {
        id: null,
        permission: 0,
        phone: '',
        nickname: ''
      },
      
      // 弹窗控制
      showAdminDialog: false,
      showPermissionDialog: false,
      showFaceDialog: false,
      
      // 表单数据
      adminForm: {
        id: null,
        nickname: '',
        phone: '',
        password: '',
        avatar: ''
      },
      permissionForm: {
        permission: 0
      },
      faceForm: {
        phone: '',
        password: '',
        image: '',
        imagePreview: ''
      },
      
      // 编辑状态
      isEditing: false,
      selectedAdmin: null,

      // 页面状态
      isRefreshing: false,

      // 默认头像
      defaultAvatar: 'https://picsum.photos/id/237/200/200'
    }
  },
  
  computed: {
    // 超级管理员数量
    superAdminCount() {
      return this.admins.filter(admin => admin.permission === 1).length
    },
    
    // 是否可以管理管理员（增删改）
    canManageAdmins() {
      return this.currentAdmin.id === 1
    },
    
    // 是否可以设置权限
    canSetPermissions() {
      return this.currentAdmin.id === 1
    },
    
    // 是否可以注册人脸
    canRegisterFace() {
      return this.faceForm.phone && this.faceForm.password && this.faceForm.image
    },


  },
  
  mounted() {
    this.loadCurrentAdmin()
    this.loadAdmins()
  },
  
  methods: {
    // 加载当前管理员信息
    loadCurrentAdmin() {
      try {
        const adminInfo = JSON.parse(localStorage.getItem('adminInfo') || '{}')
        this.currentAdmin = {
          id: adminInfo.id || null,
          permission: adminInfo.permission || 0,
          phone: adminInfo.phone || '',
          nickname: adminInfo.nickname || ''
        }

        // 如果没有管理员信息，尝试从token中获取
        if (!this.currentAdmin.id) {
          const token = localStorage.getItem('adminToken')
          if (token) {
            // 这里可以调用接口获取当前管理员信息
            // 或者从token中解析用户信息
            console.log('需要从token获取管理员信息')
          }
        }
      } catch (error) {
        console.error('加载当前管理员信息失败:', error)
        this.currentAdmin = {
          id: null,
          permission: 0,
          phone: '',
          nickname: ''
        }
      }
    },
    
    // 加载管理员列表
    async loadAdmins() {
      try {
        const response = await adminAxios.get('/api/admin/list')
        if (response.data && response.success) {
          this.admins = response.data.map(admin => ({
            ...admin,
            // 使用后端返回的真实 faceRegistered 字段，如果没有则默认为 false
            faceRegistered: admin.faceRegistered !== undefined ? admin.faceRegistered : false,
            createdAt: admin.createdAt || new Date().toISOString(),
            permission: admin.permission !== undefined ? admin.permission : 0 // 确保有权限字段
          }))
          console.log('✅ 管理员列表加载成功，人脸注册状态:', this.admins.map(a => ({ id: a.id, nickname: a.nickname, faceRegistered: a.faceRegistered })))
        }
      } catch (error) {
        console.error('加载管理员列表失败:', error)
        this.$message?.error('加载管理员列表失败') || alert('加载管理员列表失败')
      }
    },

    // 显示添加管理员弹窗
    showAddAdminModal() {
      // 检查权限
      if (!this.canManageAdmins) {
        this.$message?.warning('权限不足：仅超级管理员可以添加管理员') || alert('权限不足：仅超级管理员可以添加管理员')
        return
      }

      this.isEditing = false
      this.adminForm = {
        id: null,
        nickname: '',
        phone: '',
        password: '',
        avatar: ''
      }
      this.showAdminDialog = true
      document.body.style.overflow = 'hidden'

      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay')
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal)
        }
      })
    },

    // 编辑管理员
    editAdmin(admin) {
      // 检查权限
      if (!this.canManageAdmins) {
        this.$message?.warning('权限不足：仅超级管理员可以编辑管理员') || alert('权限不足：仅超级管理员可以编辑管理员')
        return
      }

      this.isEditing = true
      this.adminForm = {
        id: admin.id,
        nickname: admin.nickname,
        phone: admin.phone,
        password: '', // 编辑时不显示密码
        avatar: admin.avatar || ''
      }
      this.showAdminDialog = true
      document.body.style.overflow = 'hidden'

      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay')
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal)
        }
      })
    },

    // 保存管理员
    async saveAdmin() {
      try {
        if (this.isEditing) {
          // 更新管理员 - 使用查询参数
          const params = new URLSearchParams({
            nickname: this.adminForm.nickname,
            phone: this.adminForm.phone
          })
          if (this.adminForm.avatar) {
            params.append('avatar', this.adminForm.avatar)
          }

          const response = await adminAxios.put(`/api/admin/update/${this.adminForm.id}?${params.toString()}`)
          if (response.data && response.data.success) {
            this.$message?.success('管理员信息更新成功') || alert('管理员信息更新成功')
            this.closeAdminModal()
            await this.loadAdmins()
          }
        } else {
          // 添加管理员 - 使用查询参数
          const params = new URLSearchParams({
            nickname: this.adminForm.nickname,
            phone: this.adminForm.phone
          })
          if (this.adminForm.avatar) {
            params.append('avatar', this.adminForm.avatar)
          }

          const response = await adminAxios.post(`/api/admin/add?${params.toString()}`)
          if (response.data && response.data.success) {
            this.$message?.success('管理员添加成功') || alert('管理员添加成功')
            this.closeAdminModal()
            await this.loadAdmins()
          }
        }
      } catch (error) {
        console.error('保存管理员失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '操作失败'
        this.$message?.error('保存失败：' + errorMessage) || alert('保存失败：' + errorMessage)
      }
    },

    // 删除管理员
    async deleteAdmin(admin) {
      // 检查权限
      if (!this.canManageAdmins) {
        this.$message?.warning('权限不足：仅超级管理员可以删除管理员') || alert('权限不足：仅超级管理员可以删除管理员')
        return
      }

      // 检查是否为超级管理员
      if (admin.id === 1) {
        this.$message?.warning('超级管理员不能被删除') || alert('超级管理员不能被删除')
        return
      }

      // 不能删除自己
      if (admin.id === this.currentAdmin.id) {
        this.$message?.warning('不能删除自己的账户') || alert('不能删除自己的账户')
        return
      }

      const confirmed = confirm(`确定要删除管理员"${admin.nickname}"吗？\n\n⚠️ 警告：删除后无法恢复！\n\n管理员信息：\n- ID: ${admin.id}\n- 昵称: ${admin.nickname}\n- 手机号: ${admin.phone}`)
      if (!confirmed) return

      try {
        const response = await adminAxios.delete(`/api/admin/delete/${admin.id}`)
        if (response.data && response.data.success) {
          this.$message?.success(`管理员"${admin.nickname}"删除成功`) || alert(`管理员"${admin.nickname}"删除成功`)
          await this.loadAdmins()
        }
      } catch (error) {
        console.error('删除管理员失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '删除失败'
        this.$message?.error('删除失败：' + errorMessage) || alert('删除失败：' + errorMessage)
      }
    },

    // 关闭管理员弹窗
    closeAdminModal() {
      this.showAdminDialog = false
      document.body.style.overflow = ''
    },

    // 权限管理
    managePermission(admin) {
      // 检查权限
      if (!this.canSetPermissions) {
        this.$message?.warning('权限不足：仅超级管理员可以设置权限') || alert('权限不足：仅超级管理员可以设置权限')
        return
      }

      // 不能修改超级管理员的权限
      if (admin.id === 1) {
        this.$message?.warning('超级管理员权限不可修改') || alert('超级管理员权限不可修改')
        return
      }

      // 不能修改自己的权限
      if (admin.id === this.currentAdmin.id) {
        this.$message?.warning('不能修改自己的权限') || alert('不能修改自己的权限')
        return
      }

      this.selectedAdmin = admin
      this.permissionForm.permission = admin.permission
      this.showPermissionDialog = true
      document.body.style.overflow = 'hidden'

      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay')
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal)
        }
      })
    },

    // 更新权限
    async updatePermission() {
      try {
        // 使用查询参数传递权限值
        const response = await adminAxios.put(`/api/admin/permission/${this.selectedAdmin.id}?permission=${this.permissionForm.permission}`)
        if (response.data && response.data.success) {
          this.$message?.success('权限更新成功') || alert('权限更新成功')
          this.closePermissionModal()
          await this.loadAdmins()
        }
      } catch (error) {
        console.error('更新权限失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '更新权限失败'
        this.$message?.error('更新权限失败：' + errorMessage) || alert('更新权限失败：' + errorMessage)
      }
    },

    // 关闭权限弹窗
    closePermissionModal() {
      this.showPermissionDialog = false
      document.body.style.overflow = ''
    },

    // 是否可以管理人脸（只有超级管理员或管理自己）
    canManageFace(admin) {
      return this.currentAdmin.id === 1 || this.currentAdmin.id === admin.id
    },

    // 人脸管理
    manageFace(admin) {
      // 检查权限
      if (!this.canManageFace(admin)) {
        this.$message?.warning('权限不足：仅超级管理员或本人可管理人脸') || alert('权限不足：仅超级管理员或本人可管理人脸')
        return
      }

      this.selectedAdmin = admin
      this.faceForm = {
        phone: admin.phone,
        password: '',
        image: '',
        imagePreview: ''
      }

      // 检查真实的人脸注册状态
      this.checkFaceRegistrationStatus(admin)

      this.showFaceDialog = true
      document.body.style.overflow = 'hidden'

      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay')
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal)
        }
      })
    },

    // 处理图片选择
    handleImageSelect(event) {
      const file = event.target.files[0]
      if (file) {
        // 验证文件类型
        if (!file.type.startsWith('image/')) {
          this.$message?.error('请选择图片文件') || alert('请选择图片文件')
          return
        }

        // 验证文件大小（限制为5MB）
        if (file.size > 5 * 1024 * 1024) {
          this.$message?.error('图片大小不能超过5MB') || alert('图片大小不能超过5MB')
          return
        }

        // 保存文件对象用于上传
        this.faceForm.image = file

        // 创建预览
        const reader = new FileReader()
        reader.onload = (e) => {
          this.faceForm.imagePreview = e.target.result
        }
        reader.readAsDataURL(file)
      }
    },

    // 检查真实的人脸注册状态
    async checkFaceRegistrationStatus(admin) {
      try {
        // 通过尝试人脸搜索来判断是否已注册
        // 这里可以调用一个专门的检查接口，或者通过其他方式
        // 暂时保持原有的 faceRegistered 字段
        console.log('检查人脸注册状态:', admin.phone, admin.faceRegistered)
      } catch (error) {
        console.error('检查人脸注册状态失败:', error)
      }
    },

    // 注册人脸 - 使用管理员专用接口
    async registerFace() {
      try {
        // 验证管理员身份
        const authResponse = await adminAxios.post('/api/admin/login', {
          phone: this.faceForm.phone,
          password: this.faceForm.password
        })

        if (!authResponse.success) {
          this.$message?.error('身份验证失败，请检查手机号和密码') || alert('身份验证失败')
          return
        }

        // 将base64图片转换为FormData
        const formData = new FormData()

        // 如果图片是base64格式，需要转换为blob
        if (this.faceForm.image.startsWith('data:image')) {
          const response = await fetch(this.faceForm.image)
          const blob = await response.blob()
          formData.append('faceImage', blob, 'face.jpg')
        } else {
          // 如果是文件对象，直接添加
          formData.append('faceImage', this.faceForm.image)
        }

        // 调用管理员人脸注册接口
        const registerResponse = await adminAxios.post('/api/admin/auth/registerFace', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })

        if (registerResponse.success) {
          this.$message?.success('人脸注册成功') || alert('人脸注册成功')
          this.selectedAdmin.faceRegistered = true
          // 更新列表中对应该管理员的状态
          const adminIndex = this.admins.findIndex(a => a.id === this.selectedAdmin.id)
          if (adminIndex !== -1) {
            this.admins[adminIndex].faceRegistered = true
          }
          this.closeFaceModal()
          await this.loadAdmins() // 重新加载列表确保数据同步
        } else {
          this.$message?.error('人脸注册失败：' + (registerResponse.message || '未知错误')) || alert('人脸注册失败')
        }
      } catch (error) {
        console.error('人脸注册失败:', error)
        this.$message?.error('人脸注册失败：' + error.message) || alert('人脸注册失败：' + error.message)
      }
    },

    // 删除人脸
    async deleteFace() {
      const confirmed = confirm('确定要删除该管理员的人脸信息吗？\n\n删除后将无法使用人脸识别登录。')
      if (!confirmed) return

      try {
        // 使用手机号删除接口（适用于删除任意管理员的人脸）
        const response = await adminAxios.delete(`/api/face/register/${this.selectedAdmin.phone}`)
        
        if (response.success || (response.code === '200') || (response.data && (response.data.success || response.data.code === '200'))) {
          this.$message?.success('人脸信息删除成功') || alert('人脸信息删除成功')
          this.selectedAdmin.faceRegistered = false
          // 更新列表中对应该管理员的状态
          const adminIndex = this.admins.findIndex(a => a.id === this.selectedAdmin.id)
          if (adminIndex !== -1) {
            this.admins[adminIndex].faceRegistered = false
          }
          this.closeFaceModal()
          await this.loadAdmins() // 重新加载列表确保数据同步
        } else {
          this.$message?.error('删除失败：' + (response.message || response.data?.message || '未知错误')) || alert('删除失败')
        }
      } catch (error) {
        console.error('删除人脸信息失败:', error)
        this.$message?.error('删除失败：' + error.message) || alert('删除失败：' + error.message)
      }
    },

    // 关闭人脸弹窗
    closeFaceModal() {
      this.showFaceDialog = false
      document.body.style.overflow = ''
    },

    // 格式化时间
    formatDateTime(dateTime) {
      if (!dateTime) return ''
      const date = new Date(dateTime)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },

    // 刷新数据
    async refreshData() {
      this.isRefreshing = true
      try {
        await this.loadAdmins()
        this.$message?.success('数据刷新成功') || alert('数据刷新成功')
      } catch (error) {
        console.error('刷新数据失败:', error)
        this.$message?.error('刷新数据失败') || alert('刷新数据失败')
      } finally {
        this.isRefreshing = false
      }
    },

    // 获取权限按钮提示文本
    getPermissionButtonTitle(admin) {
      if (admin.id === 1) {
        return '超级管理员权限不可修改'
      }
      if (!this.canSetPermissions) {
        return '权限不足：仅超级管理员可设置权限'
      }
      return '管理权限设置'
    },

    getFaceButtonTitle(admin) {
      if (!this.canManageFace(admin)) {
        return '权限不足：仅超级管理员或本人可管理人脸'
      }
      return admin.faceRegistered ? '管理人脸信息（已注册）' : '注册人脸信息'
    },

    // 获取删除按钮提示文本
    getDeleteButtonTitle(admin) {
      if (admin.id === 1) {
        return '超级管理员不可删除'
      }
      if (!this.canManageAdmins) {
        return '权限不足：仅超级管理员可删除管理员'
      }
      return '删除管理员'
    }
  }
}
</script>

<style scoped>
/* 主容器 */
.admin-management-container {
  padding: 24px;
  background: linear-gradient(135deg, #f8fffe 0%, #ecf7ec 100%);
  min-height: 100vh;
}

/* 页面标题 */
.page-header {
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

.page-title {
  font-size: 32px;
  font-weight: 800;
  background: linear-gradient(135deg, #14532d 0%, #16a34a 50%, #22c55e 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-subtitle {
  color: #64748b;
  font-size: 16px;
  margin: 0;
  font-style: italic;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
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
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  color: white;
  border: 2px solid transparent;
}

.refresh-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.6s ease;
}

.refresh-btn:hover {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 12px 30px rgba(59, 130, 246, 0.5);
  border-color: #60a5fa;
}

.refresh-btn:hover::before {
  left: 100%;
}

.refresh-btn:active {
  transform: translateY(-1px) scale(0.98);
  transition: all 0.1s ease;
}

.refresh-btn .fa-sync-alt {
  transition: transform 0.4s ease;
}

.refresh-btn:hover .fa-sync-alt:not(.fa-spin) {
  transform: rotate(360deg);
}

.refresh-btn.refreshing {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  cursor: not-allowed;
}

.refresh-btn.refreshing:hover {
  transform: none;
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.3);
}

.refresh-btn .fa-spin {
  animation: spin 1s linear infinite;
}

.add-admin-btn {
  padding: 12px 24px;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.add-admin-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(22, 163, 74, 0.3);
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 管理员列表区域 */
.admin-list-section {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 2px solid #e2e8f0;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f1f5f9;
}

.section-header h2 {
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
}

.list-stats {
  display: flex;
  gap: 16px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  border-radius: 20px;
  color: #16a34a;
  font-weight: 600;
  font-size: 14px;
}

/* 管理员表格 */
.admin-table-wrapper {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid #e2e8f0;
}

.admin-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.admin-table thead {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
}

.admin-table th {
  padding: 6px 12px;
  text-align: left;
  font-weight: 600;
  color: #374151;
  font-size: 14px;
  border-bottom: 2px solid #e2e8f0;
  white-space: nowrap;
}

.admin-table tbody tr {
  transition: all 0.3s ease;
  border-bottom: 1px solid #f3f4f6;
}

.admin-table tbody tr:hover {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
}

.admin-table td {
  padding: 8px 6px;
  vertical-align: middle;
}

/* 表格列样式 */

.id-container {
  display: flex;
  align-items: center;
  gap: 4px;
  justify-content: center;
}

.admin-id {
  font-family: 'Courier New', monospace;
  font-weight: 600;
  color: #6b7280;
  font-size: 14px;
}

.super-admin-crown {
  color: #f59e0b;
  font-size: 14px;
  animation: crownGlow 2s ease-in-out infinite alternate;
  text-shadow: 0 0 4px rgba(245, 158, 11, 0.5);
  cursor: pointer;
}

.super-admin-crown:hover {
  transform: scale(1.2);
  color: #fbbf24;
}

@keyframes crownGlow {
  0% {
    text-shadow: 0 0 4px rgba(245, 158, 11, 0.5);
  }
  100% {
    text-shadow: 0 0 8px rgba(245, 158, 11, 0.8);
  }
}



.admin-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid #e2e8f0;
}

.admin-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}


.admin-name {
  font-weight: 600;
  color: #1f2937;
  font-size: 14px;
}

.phone-cell {
  width: 140px;
}

.phone-number {
  font-family: 'Courier New', monospace;
  color: #6b7280;
  font-size: 14px;
}

.permission-cell {
  width: 120px;
}

.permission-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
}

.permission-badge.full-access {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  color: #16a34a;
}

.permission-badge.read-only {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #d97706;
}

.face-cell {
  width: 100px;
}

.face-status {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
}

.face-status.registered {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #1e40af;
}

.face-status.not-registered {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #dc2626;
}

.time-cell {
  width: 140px;
}

.create-time {
  color: #6b7280;
  font-size: 14px;
}

.action-cell {
  width: 180px;
}

.action-buttons {
  display: flex;
  gap: 4px;
  justify-content: center;
}

.action-btn {
  width: 28px;
  height: 28px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
}

.action-btn.edit {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  color: white;
}

.action-btn.permission {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
}

.action-btn.face {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  color: white;
}

.action-btn.delete {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
}

.action-btn:hover:not(:disabled) {
  transform: scale(1.1);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.action-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
  transform: none !important;
  box-shadow: none !important;
}

.action-btn:disabled:hover {
  transform: none;
  box-shadow: none;
}

/* 弹窗样式 - 参考审核历史页面，确保最顶层显示 */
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
  z-index: 9999999 !important;
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
  overflow: auto;
  padding: 20px;
  /* 确保在所有元素之上 */
  isolation: isolate;
  contain: layout style paint;
}

.modal-content {
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  max-width: 500px;
  width: 90%;
  max-height: 80vh;
  overflow: hidden;
  animation: modal-appear 0.3s ease;
  position: relative !important;
  z-index: 10000000 !important;
  margin: auto;
  display: flex;
  flex-direction: column;
  /* 确保弹窗内容在最顶层 */
  isolation: isolate;
  contain: layout style paint;
  transform: translateZ(0);
}

.admin-modal, .permission-modal {
  max-width: 600px;
}

.face-modal {
  max-width: 700px;
}

.modal-header {
  padding: 28px 28px 0 28px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%);
  border-bottom: 1px solid #e2e8f0;
  position: relative;
}

.modal-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a34a 0%, #22c55e 50%, #4ade80 100%);
  border-radius: 20px 20px 0 0;
}

.modal-header h3 {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(135deg, #1f2937 0%, #16a34a 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.close-btn {
  width: 36px;
  height: 36px;
  border: 2px solid #e5e7eb;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6b7280;
  font-size: 14px;
}

.close-btn:hover {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  border-color: #ef4444;
  color: white;
  transform: scale(1.1) rotate(90deg);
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

/* 表单样式 */
.form-group {
  margin-bottom: 24px;
}

.form-group label {
  display: block;
  font-weight: 600;
  color: #374151;
  margin-bottom: 10px;
  font-size: 15px;
  padding-left: 8px;
  position: relative;
}

.form-group label::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 16px;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  border-radius: 2px;
}

.required {
  color: #ef4444;
  font-weight: 700;
  margin-left: 4px;
}

.form-control {
  width: 100%;
  padding: 14px 18px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 15px;
  transition: all 0.3s ease;
  box-sizing: border-box;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
}

.form-control:focus {
  outline: none;
  border-color: #16a34a;
  box-shadow: 0 0 0 4px rgba(22, 163, 74, 0.1);
  background: #ffffff;
  transform: translateY(-1px);
}

/* 按钮样式 */
.btn {
  padding: 14px 24px;
  border: 2px solid transparent;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 10px;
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

.btn.btn-danger {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  border-color: #ef4444;
}

.btn.btn-danger:hover {
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 8px 25px rgba(239, 68, 68, 0.4);
}

.btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none !important;
}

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

/* 全局样式确保弹窗在最顶层 */
body .modal-overlay {
  z-index: 9999999 !important;
}

body .modal-content {
  z-index: 10000000 !important;
}

/* 权限管理样式 */
.permission-info {
  margin-bottom: 24px;
}

.current-admin-info {
  padding: 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.current-admin-info h4 {
  margin: 0 0 12px 0;
  color: #1f2937;
  font-size: 16px;
}

.current-admin-info p {
  margin: 4px 0;
  color: #6b7280;
  font-size: 14px;
}

.permission-full {
  color: #16a34a;
  font-weight: 600;
}

.permission-readonly {
  color: #f59e0b;
  font-weight: 600;
}

.permission-options {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 24px;
}

.permission-option {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.permission-option:hover {
  border-color: #16a34a;
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
}

.permission-option.selected {
  border-color: #16a34a;
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  box-shadow: 0 4px 15px rgba(22, 163, 74, 0.2);
}

.option-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: white;
}

.permission-option:nth-child(1) .option-icon {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.permission-option:nth-child(2) .option-icon {
  background: linear-gradient(135deg, #16a34a 0%, #059669 100%);
}

.option-content {
  flex: 1;
}

.option-content h4 {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 8px 0;
}

.option-content p {
  color: #6b7280;
  margin: 0;
  font-size: 14px;
}

.option-radio {
  width: 20px;
  height: 20px;
}

.option-radio input {
  width: 100%;
  height: 100%;
  accent-color: #16a34a;
}

.permission-details {
  margin: 12px 0 0 0;
  padding: 0;
  list-style: none;
}

.permission-details li {
  padding: 4px 0;
  font-size: 13px;
  color: #6b7280;
}

.permission-warning {
  margin-top: 20px;
}

.warning-box {
  display: flex;
  gap: 12px;
  padding: 16px;
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border: 1px solid #f59e0b;
  border-radius: 8px;
  color: #92400e;
}

.warning-box i {
  font-size: 18px;
  color: #f59e0b;
  margin-top: 2px;
}

.warning-box strong {
  color: #92400e;
  font-size: 14px;
}

.warning-box p {
  margin: 4px 0;
  font-size: 13px;
  line-height: 1.4;
}

/* 人脸管理样式 */
.face-management {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.face-status-info {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
  border: 2px solid #e2e8f0;
}

.status-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.status-icon.registered {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #1e40af;
}

.status-icon.not-registered {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #dc2626;
}

.status-text h4 {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 8px 0;
}

.status-text p {
  color: #6b7280;
  margin: 0;
  font-size: 14px;
}

.face-actions {
  padding: 20px;
  background: white;
  border-radius: 12px;
  border: 2px solid #e2e8f0;
}

.register-section h4,
.delete-section h4 {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 12px 0;
}

.register-hint,
.delete-hint {
  color: #6b7280;
  margin-bottom: 20px;
  font-size: 14px;
}

.auth-form {
  margin-bottom: 20px;
}

.face-capture {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.capture-btn {
  padding: 12px 20px;
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  align-self: flex-start;
}

.capture-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(139, 92, 246, 0.3);
}

.image-preview {
  width: 200px;
  height: 200px;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid #e2e8f0;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .admin-management-container {
    padding: 16px;
  }

  .header-content {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .admin-table-wrapper {
    overflow-x: auto;
  }

  .modal-content {
    width: 95%;
    max-height: 90vh;
  }

  .permission-options {
    gap: 12px;
  }

  .permission-option {
    padding: 16px;
  }
}

@media (max-width: 768px) {
  .list-stats {
    flex-direction: column;
    gap: 8px;
  }

  .action-buttons {
    flex-direction: column;
    gap: 4px;
  }

  .action-btn {
    width: 100%;
    height: 28px;
    font-size: 12px;
  }
}
</style>
