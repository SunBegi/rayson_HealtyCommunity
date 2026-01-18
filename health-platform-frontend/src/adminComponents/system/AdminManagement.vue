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
          <button 
            class="batch-delete-btn" 
            :disabled="!selectedAdminIds.length || !canManageAdmins"
            @click="openBatchDeleteModal"
            :title="!canManageAdmins ? '权限不足：仅超级管理员可批量删除' : '批量删除选中的管理员'"
          >
            <i class="fas fa-trash"></i>
            批量删除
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
        <transition name="fade" mode="out-in">
          <div v-if="isRefreshing" key="loading" class="loading-state">
            <div class="loading-spinner"></div>
            <p>正在加载管理员数据...</p>
          </div>

          <div v-else-if="admins.length === 0" key="empty" class="empty-state">
            <div class="empty-icon">
              <i class="fas fa-users-cog"></i>
            </div>
            <h4>暂无管理员数据</h4>
            <p>系统中还没有管理员</p>
          </div>

          <div v-else key="content" class="table-content">
            <table class="admin-table">
              <thead>
                <tr>
                  <th style="width: 30px;" class="select-col">
                    <input
                      type="checkbox"
                      :checked="isAllSelected"
                      @change="toggleSelectAll($event)"
                      :disabled="!canManageAdmins"
                      :title="!canManageAdmins ? '权限不足：仅超级管理员可选择' : '全选/取消全选'"
                    >
                  </th>
                  <th style="width: 30px;">ID</th>
                  <th style="width: 60px;">头像</th>
                  <th style="width: 100px;">昵称</th>
                  <th style="width: 120px;">手机号</th>
                  <th style="width: 120px;">权限等级</th>
                  <th style="width: 100px;">人脸注册</th>
                  <th style="width: 140px;">创建时间</th>
                  <th style="width: 160px;">操作</th>
                </tr>
              </thead>
              <transition-group name="table-row" tag="tbody">
                <tr v-for="(admin, index) in admins" :key="admin.id" class="admin-row"
                    :style="{ 'animation-delay': `${index * 50}ms` }">
                  <td class="select-cell">
                    <input
                      type="checkbox"
                      :value="admin.id"
                      :checked="selectedAdminIds.includes(admin.id)"
                      @change="toggleSelectAdmin(admin.id, $event)"
                      :disabled="!canManageAdmins || admin.id === 1"
                      :title="admin.id === 1 ? '超级管理员不可删除' : (!canManageAdmins ? '权限不足' : '选择此管理员')"
                    >
                  </td>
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
              </transition-group>
            </table>
          </div>
        </transition>
      </div>

      <!-- 分页组件（完全照搬健康科普样式与动效） -->
      <transition name="slide-up">
        <div class="pagination-container" v-if="!isRefreshing && admins.length > 0">
          <div class="pagination-info">
            共 {{ pagination.total }} 条记录，第 {{ pagination.current }} / {{ Math.ceil(pagination.total / pagination.pageSize) }} 页
            <span class="page-size-wrapper">
              每页
              <select
                class="page-size-select"
                :value="pagination.pageSize"
                @change="handlePageSizeChange($event)"
              >
                <option :value="5">5</option>
                <option :value="10">10</option>
                <option :value="20">20</option>
                <option :value="50">50</option>
              </select>
              条
            </span>
          </div>
          <div class="pagination-controls">
            <button
              class="page-btn"
              :disabled="pagination.current <= 1"
              @click="changePage(pagination.current - 1)"
            >
              <i class="fas fa-chevron-left"></i>
              上一页
            </button>

            <div class="page-numbers">
              <transition-group name="page-number" tag="div" class="page-numbers-group">
                <template v-for="(page, index) in getPageNumbers()" :key="`page-${index}-${page}`">
                  <button
                    v-if="page !== '...'"
                    class="page-number"
                    :class="{ active: page === pagination.current }"
                    @click="changePage(page)"
                  >
                    {{ page }}
                  </button>
                  <span v-else class="page-ellipsis">...</span>
                </template>
              </transition-group>
            </div>

            <button
              class="page-btn"
              :disabled="pagination.current >= Math.ceil(pagination.total / pagination.pageSize)"
              @click="changePage(pagination.current + 1)"
            >
              下一页
              <i class="fas fa-chevron-right"></i>
            </button>
          </div>
        </div>
      </transition>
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
            <div class="form-group" v-if="isEditing">
              <label>修改头像</label>
              <div style="display: flex; gap: 12px; align-items: center;">
                <div v-if="adminForm.avatar" style="display:flex; align-items:center; gap:10px;">
                  <img :src="adminForm.avatar" alt="当前头像" style="width:48px; height:48px; border-radius:50%; object-fit:cover; border:2px solid #e2e8f0;"/>
                  <span style="color:#6b7280; font-size:12px;">当前头像</span>
                </div>
                <input ref="avatarFileInput" type="file" accept="image/*" @change="handleAvatarSelect" style="display: none;">
                <button type="button" class="btn btn-secondary" @click="$refs.avatarFileInput.click()">选择新图片</button>
                <button type="button" class="btn btn-primary" @click="uploadAvatar" :disabled="!selectedAvatarFile">上传并更新</button>
              </div>
              <div v-if="avatarPreview" style="margin-top: 10px; display:flex; align-items:center; gap:10px;">
                <img :src="avatarPreview" alt="预览" style="width:48px; height:48px; border-radius:50%; object-fit:cover; border:2px solid #e2e8f0;"/>
                <span style="color:#6b7280; font-size:12px;">新头像预览</span>
              </div>
            </div>
            <div class="form-group" v-else>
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
                <p class="register-hint">请上传管理员的人脸照片进行注册</p>
                <div class="auth-form">
                  <div class="form-group">
                    <label>人脸照片 <span class="required">*</span></label>
                    <div class="face-capture">
                      <input type="file" ref="faceImageInput" @change="handleImageSelect" accept="image/*" style="display: none;">
                      <button type="button" class="capture-btn" @click="$refs.faceImageInput.click()">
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

    <!-- 批量删除确认弹窗 -->
    <div v-if="showBatchDeleteModal" class="modal-overlay" @click="closeBatchDeleteModal">
      <div class="modal-content delete-modal" @click.stop>
        <div class="modal-header danger">
          <h3>
            <i class="fas fa-exclamation-triangle"></i>
            批量删除管理员
          </h3>
          <button class="close-btn" @click="closeBatchDeleteModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="delete-warning">
            <p class="warning-text">
              <i class="fas fa-exclamation-circle"></i>
              确定要删除选中的 <strong>{{ selectedAdminIds.filter(id => id !== 1 && id !== currentAdmin.id).length }}</strong> 个管理员吗？
            </p>
            <p class="warning-detail">⚠️ 警告：删除后无法恢复！</p>
            <div class="selected-admins-list" v-if="selectedAdmins.length > 0">
              <p class="list-title">将要删除的管理员：</p>
              <ul>
                <li v-for="admin in selectedAdmins.filter(a => a.id !== 1 && a.id !== currentAdmin.id)" :key="admin.id">
                  <span class="admin-info">ID: {{ admin.id }} | {{ admin.nickname }} | {{ admin.phone }}</span>
                </li>
              </ul>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-danger" @click="batchDeleteAdmins" :disabled="isDeleting">
            <i class="fas fa-trash"></i>
            {{ isDeleting ? '删除中...' : '确认删除' }}
          </button>
          <button class="btn btn-secondary" @click="closeBatchDeleteModal" :disabled="isDeleting">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>

import adminAxios from "@/utils/adminAxios.js";
import { ElMessage } from 'element-plus';

// 创建高优先级的 ElMessage 包装函数，确保 z-index 最高
// 使用最大 z-index 值 2147483647，确保在所有弹窗之上
const showMessage = {
  success: (message) => ElMessage.success({ message, zIndex: 2147483647 }),
  error: (message) => ElMessage.error({ message, zIndex: 2147483647 }),
  warning: (message) => ElMessage.warning({ message, zIndex: 2147483647 }),
  info: (message) => ElMessage.info({ message, zIndex: 2147483647 })
};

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
        image: null,
        imagePreview: ''
      },
      selectedAvatarFile: null,
      avatarPreview: '',
      
      // 编辑状态
      isEditing: false,
      selectedAdmin: null,

      // 批量删除相关
      selectedAdminIds: [],
      showBatchDeleteModal: false,
      isDeleting: false,

      // 页面状态
      isRefreshing: false,

      // 分页信息
      pagination: {
        current: 1,
        pageSize: 5,
        total: 0
      },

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
      return this.faceForm.image !== null
    },

    // 全选状态
    isAllSelected() {
      const selectableAdmins = this.admins.filter(admin => admin.id !== 1 && this.canManageAdmins)
      return selectableAdmins.length > 0 && 
             selectableAdmins.every(admin => this.selectedAdminIds.includes(admin.id))
    },

    // 选中的管理员列表
    selectedAdmins() {
      return this.admins.filter(admin => this.selectedAdminIds.includes(admin.id))
    }
  },
  
  mounted() {
    this.loadCurrentAdmin()
    this.loadAdmins()
  },
  
  methods: {
    // 加载当前管理员信息
    loadCurrentAdmin() {
      try {
        const adminInfo = JSON.parse(sessionStorage.getItem('adminInfo') || '{}')
        this.currentAdmin = {
          id: adminInfo.id || null,
          permission: adminInfo.permission || 0,
          phone: adminInfo.phone || '',
          nickname: adminInfo.nickname || ''
        }

        // 如果没有管理员信息，尝试从token中获取
        if (!this.currentAdmin.id) {
          const token = sessionStorage.getItem('adminToken') || localStorage.getItem('adminToken')
          if (token) {
            // 这里可以调用接口获取当前管理员信息
            // 或者从token中解析用户信息
            console.log('需要从token获取管理员信息')
          }
        }
        
        console.log('当前管理员信息:', this.currentAdmin)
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
      this.isRefreshing = true
      try {
        const params = {
          page: this.pagination.current,
          size: this.pagination.pageSize
        }
        const response = await adminAxios.get('/api/admin/list', { params })
        
        // 后端返回 Result<PageResult>，adminAxios 拦截器返回 response.data，所以这里拿到的是 Result 对象
        if (response && (response.success || response.code === '200' || response.code === 200)) {
          const pageData = response.data // PageResult 对象
          if (pageData && pageData.list) {
            this.admins = pageData.list.map(admin => ({
              ...admin,
              // 使用后端返回的真实 faceRegistered 字段，如果没有则默认为 false
              faceRegistered: admin.faceRegistered !== undefined ? admin.faceRegistered : false,
              createdAt: admin.createdAt || new Date().toISOString(),
              permission: admin.permission !== undefined ? admin.permission : 0 // 确保有权限字段
            }))
            this.pagination.total = pageData.total || 0
            this.pagination.current = pageData.pageNum || 1
            console.log('✅ 管理员列表加载成功，人脸注册状态:', this.admins.map(a => ({ id: a.id, nickname: a.nickname, faceRegistered: a.faceRegistered })))
          } else {
            this.admins = []
            this.pagination.total = 0
          }
        } else {
          this.admins = []
          this.pagination.total = 0
        }
        // 过滤掉已删除的管理员ID（保留仍在列表中的选中项）
        this.selectedAdminIds = this.selectedAdminIds.filter(id => 
          this.admins.some(admin => admin.id === id)
        )
      } catch (error) {
        console.error('加载管理员列表失败:', error)
        showMessage.error('加载管理员列表失败') || alert('加载管理员列表失败')
        this.admins = []
        this.pagination.total = 0
      } finally {
        this.isRefreshing = false
      }
    },

    // 显示添加管理员弹窗
    showAddAdminModal() {
      // 检查权限
      if (!this.canManageAdmins) {
        showMessage.warning('权限不足：仅超级管理员可以添加管理员')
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
        showMessage.warning('权限不足：仅超级管理员可以编辑管理员')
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
          if (response.data && response.success) {
            showMessage.success('管理员信息更新成功')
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
          if (response.data && response.success) {
            showMessage.success('管理员添加成功')
            this.closeAdminModal()
            await this.loadAdmins()
          }
        }
      } catch (error) {
        console.error('保存管理员失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '操作失败'
        showMessage.error('保存失败：' + errorMessage)
      }
    },

    // 删除管理员
    async deleteAdmin(admin) {
      // 检查权限
      if (!this.canManageAdmins) {
        showMessage.warning('权限不足：仅超级管理员可以删除管理员') || alert('权限不足：仅超级管理员可以删除管理员')
        return
      }

      // 检查是否为超级管理员
      if (admin.id === 1) {
        showMessage.warning('超级管理员不能被删除') || alert('超级管理员不能被删除')
        return
      }

      // 不能删除自己
      if (admin.id === this.currentAdmin.id) {
        showMessage.warning('不能删除自己的账户') || alert('不能删除自己的账户')
        return
      }

      const confirmed = confirm(`确定要删除管理员"${admin.nickname}"吗？\n\n⚠️ 警告：删除后无法恢复！\n\n管理员信息：\n- ID: ${admin.id}\n- 昵称: ${admin.nickname}\n- 手机号: ${admin.phone}`)
      if (!confirmed) return

      try {
        const response = await adminAxios.delete(`/api/admin/delete/${admin.id}`)
        if (response.data && response.success) {
          showMessage.success(`管理员"${admin.nickname}"删除成功`) || alert(`管理员"${admin.nickname}"删除成功`)
          // 从选中列表中移除
          this.selectedAdminIds = this.selectedAdminIds.filter(id => id !== admin.id)
          await this.loadAdmins()
        }
      } catch (error) {
        console.error('删除管理员失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '删除失败'
        showMessage.error('删除失败：' + errorMessage) || alert('删除失败：' + errorMessage)
      }
    },

    // 切换选择单个管理员
    toggleSelectAdmin(adminId, event) {
      if (event.target.checked) {
        if (!this.selectedAdminIds.includes(adminId)) {
          this.selectedAdminIds.push(adminId)
        }
      } else {
        this.selectedAdminIds = this.selectedAdminIds.filter(id => id !== adminId)
      }
    },

    // 全选/取消全选
    toggleSelectAll(event) {
      if (event.target.checked) {
        // 全选（排除超级管理员和自己）
        this.selectedAdminIds = this.admins
          .filter(admin => admin.id !== 1 && admin.id !== this.currentAdmin.id)
          .map(admin => admin.id)
      } else {
        // 取消全选
        this.selectedAdminIds = []
      }
    },

    // 打开批量删除确认弹窗
    openBatchDeleteModal() {
      if (!this.canManageAdmins) {
        showMessage.warning('权限不足：仅超级管理员可以批量删除管理员') || alert('权限不足：仅超级管理员可以批量删除管理员')
        return
      }

      if (this.selectedAdminIds.length === 0) {
        showMessage.warning('请先选择要删除的管理员') || alert('请先选择要删除的管理员')
        return
      }

      // 过滤掉超级管理员和自己
      const validIds = this.selectedAdminIds.filter(id => id !== 1 && id !== this.currentAdmin.id)
      if (validIds.length === 0) {
        showMessage.warning('选中的管理员中包含不可删除的项（超级管理员或自己）') || alert('选中的管理员中包含不可删除的项（超级管理员或自己）')
        return
      }

      this.showBatchDeleteModal = true
      document.body.style.overflow = 'hidden'
    },

    // 关闭批量删除弹窗
    closeBatchDeleteModal() {
      this.showBatchDeleteModal = false
      document.body.style.overflow = ''
    },

    // 批量删除管理员
    async batchDeleteAdmins() {
      if (this.isDeleting) return

      // 过滤掉超级管理员和自己
      const validIds = this.selectedAdminIds.filter(id => id !== 1 && id !== this.currentAdmin.id)
      
      if (validIds.length === 0) {
        showMessage.warning('没有可删除的管理员') || alert('没有可删除的管理员')
        this.closeBatchDeleteModal()
        return
      }

      this.isDeleting = true

      try {
        const response = await adminAxios.delete('/api/admin/batch', {
          data: validIds
        })

        if (response && (response.success || response.code === '200' || response.code === 200)) {
          const message = response.message || `已成功删除 ${validIds.length} 个管理员`
          showMessage.success(message) || alert(message)
          
          // 清空选中列表
          this.selectedAdminIds = []
          // 刷新列表
          await this.loadAdmins()
          this.closeBatchDeleteModal()
        } else {
          const errorMessage = response?.message || '批量删除失败'
          showMessage.error(errorMessage) || alert(errorMessage)
        }
      } catch (error) {
        console.error('批量删除管理员失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '批量删除失败'
        showMessage.error('批量删除失败：' + errorMessage) || alert('批量删除失败：' + errorMessage)
      } finally {
        this.isDeleting = false
      }
    },

    // 关闭管理员弹窗
    closeAdminModal() {
      this.showAdminDialog = false
      this.selectedAvatarFile = null
      this.avatarPreview = ''
      document.body.style.overflow = ''
    },

    // 权限管理
    managePermission(admin) {
      // 检查权限
      if (!this.canSetPermissions) {
        showMessage.warning('权限不足：仅超级管理员可以设置权限') || alert('权限不足：仅超级管理员可以设置权限')
        return
      }

      // 不能修改超级管理员的权限
      if (admin.id === 1) {
        showMessage.warning('超级管理员权限不可修改') || alert('超级管理员权限不可修改')
        return
      }

      // 不能修改自己的权限
      if (admin.id === this.currentAdmin.id) {
        showMessage.warning('不能修改自己的权限') || alert('不能修改自己的权限')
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
      if (!this.selectedAdmin) {
        showMessage.error('未选择管理员') || alert('未选择管理员')
        return
      }

      // 不能修改超级管理员的权限
      if (this.selectedAdmin.id === 1) {
        showMessage.warning('超级管理员权限不可修改') || alert('超级管理员权限不可修改')
        return
      }

      // 检查权限值是否改变
      if (this.permissionForm.permission === this.selectedAdmin.permission) {
        showMessage.info('权限未发生变化') || alert('权限未发生变化')
        return
      }

      try {
        const response = await adminAxios.put(`/api/admin/permission/${this.selectedAdmin.id}`, null, {
          params: {
            permission: this.permissionForm.permission
          }
        })

        if (response && (response.success || response.data?.success)) {
          const permissionText = this.permissionForm.permission === 1 ? '完全权限' : '只读权限'
          showMessage.success(`权限更新成功，已设置为${permissionText}`) || alert(`权限更新成功，已设置为${permissionText}`)
          this.closePermissionModal()
          await this.loadAdmins() // 重新加载列表确保数据同步
        } else {
          const errorMessage = response?.message || response?.data?.message || '更新权限失败'
          showMessage.error('更新权限失败：' + errorMessage) || alert('更新权限失败：' + errorMessage)
        }
      } catch (error) {
        console.error('更新权限失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '更新权限失败'
        showMessage.error('更新权限失败：' + errorMessage) || alert('更新权限失败：' + errorMessage)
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
        showMessage.warning('权限不足：仅超级管理员或本人可管理人脸') || alert('权限不足：仅超级管理员或本人可管理人脸')
        return
      }

      this.selectedAdmin = admin
      this.faceForm = {
        image: null,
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

    // 处理图片选择（人脸）
    handleImageSelect(event) {
      const file = event.target.files[0]
      if (file) {
        // 验证文件类型
        if (!file.type.startsWith('image/')) {
          showMessage.error('请选择图片文件') || alert('请选择图片文件')
          return
        }

        // 验证文件大小（限制为5MB）
        if (file.size > 5 * 1024 * 1024) {
          showMessage.error('图片大小不能超过5MB') || alert('图片大小不能超过5MB')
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

    // 处理头像选择（编辑管理员）
    handleAvatarSelect(event) {
      const file = event.target.files && event.target.files[0]
      if (!file) return
      if (!file.type.startsWith('image/')) {
        showMessage.error('请选择图片文件') || alert('请选择图片文件')
        return
      }
      if (file.size > 5 * 1024 * 1024) {
        showMessage.error('图片大小不能超过5MB') || alert('图片大小不能超过5MB')
        return
      }
      this.selectedAvatarFile = file
      const reader = new FileReader()
      reader.onload = (ev) => {
        this.avatarPreview = ev.target?.result
      }
      reader.readAsDataURL(file)
    },

    // 上传头像（仅编辑模式可用）
    async uploadAvatar() {
      if (!this.isEditing) {
        showMessage.warning('请先创建管理员后再上传头像') || alert('请先创建管理员后再上传头像')
        return
      }
      if (!this.adminForm.id) {
        showMessage.error('缺少管理员ID，无法上传头像') || alert('缺少管理员ID，无法上传头像')
        return
      }
      if (!this.selectedAvatarFile) {
        showMessage.warning('请先选择图片文件') || alert('请先选择图片文件')
        return
      }
      try {
        const fd = new FormData()
        fd.append('file', this.selectedAvatarFile)
        fd.append('type', 'image')
        const res = await adminAxios.post('/api/admin/upload', fd, {
          headers: { 'Content-Type': 'multipart/form-data' }
        })
        if (res && (res.success || res.data?.success)) {
          // 从响应中提取头像URL
          const avatarUrl = res.data?.data?.url || res.data?.url || ''
          if (avatarUrl) {
            this.adminForm.avatar = avatarUrl
            showMessage.success('头像上传成功，请点击"保存修改"保存更改') || alert('头像上传成功，请点击"保存修改"保存更改')
            this.selectedAvatarFile = null
            this.avatarPreview = ''
          } else {
            showMessage.error('上传成功但未返回头像URL') || alert('上传成功但未返回头像URL')
          }
        } else {
          const msg = res?.message || res?.data?.message || '上传失败'
          showMessage.error(msg) || alert(msg)
        }
      } catch (error) {
        console.error('上传头像失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '上传头像失败'
        showMessage.error('上传头像失败：' + errorMessage) || alert('上传头像失败：' + errorMessage)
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

    // 注册人脸 - 使用管理员专用接口（简化版，直接上传图片）
    async registerFace() {
      if (!this.faceForm.image) {
        showMessage.warning('请先选择人脸图片') || alert('请先选择人脸图片')
        return
      }

      try {
        const formData = new FormData()
        // 直接添加文件对象
        formData.append('faceImage', this.faceForm.image)

        // 调用管理员人脸注册接口
        const registerResponse = await adminAxios.post('/api/admin/auth/registerFace', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })

        if (registerResponse.success) {
          showMessage.success('人脸注册成功') || alert('人脸注册成功')
          this.selectedAdmin.faceRegistered = true
          // 更新列表中对应该管理员的状态
          const adminIndex = this.admins.findIndex(a => a.id === this.selectedAdmin.id)
          if (adminIndex !== -1) {
            this.admins[adminIndex].faceRegistered = true
          }
          this.closeFaceModal()
          await this.loadAdmins() // 重新加载列表确保数据同步
        } else {
          showMessage.error('人脸注册失败：' + (registerResponse.message || '未知错误')) || alert('人脸注册失败')
        }
      } catch (error) {
        console.error('人脸注册失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '人脸注册失败'
        showMessage.error('人脸注册失败：' + errorMessage) || alert('人脸注册失败：' + errorMessage)
      }
    },

    // 删除人脸
    async deleteFace() {
      const confirmed = confirm('确定要删除该管理员的人脸信息吗？\n\n删除后将无法使用人脸识别登录。')
      if (!confirmed) return

      try {
        // 使用管理员删除人脸接口（适用于删除任意管理员的人脸）
        // 优先使用管理员ID，如果phone不存在则使用phone
        const params = {}
        if (this.selectedAdmin.id) {
          params.adminId = this.selectedAdmin.id
        }
        if (this.selectedAdmin.phone) {
          params.phone = this.selectedAdmin.phone
        }
        
        const response = await adminAxios.delete('/api/admin/auth/deleteFaceByPhone', {
          params: params
        })
        
        if (response && (response.success || response.code === '200' || response.code === 200)) {
          showMessage.success('人脸信息删除成功') || alert('人脸信息删除成功')
          this.selectedAdmin.faceRegistered = false
          // 更新列表中对应该管理员的状态
          const adminIndex = this.admins.findIndex(a => a.id === this.selectedAdmin.id)
          if (adminIndex !== -1) {
            this.admins[adminIndex].faceRegistered = false
          }
          await this.loadAdmins() // 重新加载列表确保数据同步
        } else {
          const errorMessage = response?.message || response?.data?.message || '删除失败'
          showMessage.error('删除失败：' + errorMessage) || alert('删除失败：' + errorMessage)
        }
      } catch (error) {
        console.error('删除人脸信息失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '删除失败'
        showMessage.error('删除失败：' + errorMessage) || alert('删除失败：' + errorMessage)
      } finally {
        // 无论成功或失败，都关闭弹窗
        this.closeFaceModal()
      }
    },

    // 关闭人脸弹窗
    closeFaceModal() {
      this.showFaceDialog = false
      this.faceForm = {
        image: null,
        imagePreview: ''
      }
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
        showMessage.success('数据刷新成功') || alert('数据刷新成功')
      } catch (error) {
        console.error('刷新数据失败:', error)
        showMessage.error('刷新数据失败') || alert('刷新数据失败')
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
    },

    // 分页相关（完全照搬健康科普缓冲效果）
    async changePage(page) {
      const maxPage = Math.max(1, Math.ceil(this.pagination.total / this.pagination.pageSize) || 1);
      if (page < 1 || page > maxPage || page === this.pagination.current) {
        return;
      }

      this.pagination.current = page;

      setTimeout(async () => {
        await this.loadAdmins();
      }, 150);
    },

    handlePageSizeChange(event) {
      const newSize = Number(event.target.value);
      if (!newSize || newSize === this.pagination.pageSize) return;

      this.pagination.pageSize = newSize;
      this.pagination.current = 1;

      setTimeout(async () => {
        await this.loadAdmins();
      }, 150);
    },

    getPageNumbers() {
      const current = this.pagination.current;
      const totalPages = Math.max(1, Math.ceil(this.pagination.total / this.pagination.pageSize) || 1);
      const pages = [];

      if (totalPages <= 5) {
        for (let i = 1; i <= totalPages; i++) {
          pages.push(i);
        }
      } else {
        if (current <= 3) {
          for (let i = 1; i <= 4; i++) {
            pages.push(i);
          }
          pages.push('...');
          pages.push(totalPages);
        } else if (current >= totalPages - 2) {
          pages.push(1);
          pages.push('...');
          for (let i = totalPages - 3; i <= totalPages; i++) {
            pages.push(i);
          }
        } else {
          pages.push(1);
          pages.push('...');
          for (let i = current - 1; i <= current + 1; i++) {
            pages.push(i);
          }
          pages.push('...');
          pages.push(totalPages);
        }
      }
      return pages;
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

.batch-delete-btn {
  padding: 12px 24px;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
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

.batch-delete-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(239, 68, 68, 0.3);
}

.batch-delete-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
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

.select-col {
  text-align: center;
}

.select-cell {
  text-align: center;
  padding: 8px 6px;
}

.select-cell input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: #16a34a;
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

.delete-modal {
  max-width: 520px;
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

.modal-header.danger {
  background: linear-gradient(135deg, #ffffff 0%, #fff7f7 100%);
  border-bottom: 1px solid #fca5a5;
}

.modal-header.danger::before {
  background: linear-gradient(90deg, #ef4444 0%, #dc2626 50%, #b91c1c 100%);
}

.modal-header.danger h3 {
  background: linear-gradient(135deg, #dc2626 0%, #ef4444 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.delete-warning {
  padding: 20px;
}

.warning-text {
  font-size: 16px;
  color: #1f2937;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.warning-text i {
  color: #ef4444;
  font-size: 20px;
}

.warning-text strong {
  color: #ef4444;
  font-size: 18px;
}

.warning-detail {
  color: #dc2626;
  font-weight: 600;
  margin-bottom: 20px;
  padding: 12px;
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  border-radius: 8px;
  border-left: 4px solid #ef4444;
}

.selected-admins-list {
  margin-top: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  max-height: 200px;
  overflow-y: auto;
}

.list-title {
  font-weight: 600;
  color: #374151;
  margin-bottom: 12px;
  font-size: 14px;
}

.selected-admins-list ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.selected-admins-list li {
  padding: 8px 0;
  border-bottom: 1px solid #e5e7eb;
  font-size: 14px;
  color: #6b7280;
}

.selected-admins-list li:last-child {
  border-bottom: none;
}

.admin-info {
  display: block;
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

/* 加载和空状态样式 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  text-align: center;
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 4px solid #e5e7eb;
  border-top-color: #3b82f6;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-state p {
  color: #6b7280;
  font-size: 14px;
  margin: 0;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  text-align: center;
}

.empty-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
  font-size: 36px;
  color: #9ca3af;
}

.empty-state h4 {
  font-size: 18px;
  font-weight: 600;
  color: #374151;
  margin: 0 0 8px 0;
}

.empty-state p {
  color: #6b7280;
  font-size: 14px;
  margin: 0;
}

/* 过渡动画样式（完全照搬健康科普页面） */
.fade-enter-active, .fade-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-enter-from {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}

.fade-leave-to {
  opacity: 0;
  transform: translateY(-20px) scale(0.95);
}

.table-row-enter-active {
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  animation: slideInUp 0.5s ease-out forwards;
}

.table-row-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: absolute;
  width: 100%;
}

.table-row-enter-from {
  opacity: 0;
  transform: translateY(30px) scale(0.95);
}

.table-row-leave-to {
  opacity: 0;
  transform: translateY(-30px) scale(0.95);
}

.table-row-move {
  transition: transform 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes slideInUp {
  0% {
    opacity: 0;
    transform: translateY(30px) scale(0.95);
  }
  50% {
    opacity: 0.7;
    transform: translateY(10px) scale(0.98);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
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

/* 分页组件样式（完全照搬健康科普页面） */
.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-top: 1px solid #e2e8f0;
  margin-top: 20px;
}

.pagination-info {
  font-size: 14px;
  color: #6b7280;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-btn {
  padding: 8px 16px;
  border: 1px solid #e2e8f0;
  background: white;
  color: #374151;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.page-btn:hover:not(:disabled) {
  background: #16a34a;
  color: white;
  border-color: #16a34a;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-numbers {
  display: flex;
  gap: 4px;
}

.page-number {
  width: 36px;
  height: 36px;
  border: 2px solid #e5e7eb;
  background: white;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: #374151;
}

.page-number:hover {
  border-color: #3b82f6;
  color: #3b82f6;
  transform: translateY(-1px);
}

.page-number.active {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  border-color: #3b82f6;
  color: white;
}

.page-ellipsis {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6b7280;
  font-weight: 600;
}

.page-size-wrapper {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-left: 16px;
  font-size: 14px;
  color: #4b5563;
}

.page-size-select {
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 6px 10px;
  background: white;
  color: #374151;
  font-size: 14px;
  cursor: pointer;
  outline: none;
  transition: all 0.2s ease;
}

.page-size-select:hover {
  border-color: #16a34a;
  box-shadow: 0 0 0 2px rgba(22, 163, 74, 0.15);
}

.page-numbers-group {
  display: flex;
  gap: 4px;
}

.slide-up-enter-active, .slide-up-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.slide-up-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.slide-up-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}

.page-number-enter-active, .page-number-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-number-enter-from {
  opacity: 0;
  transform: scale(0.8);
}

.page-number-leave-to {
  opacity: 0;
  transform: scale(0.8);
}
</style>
