<template>
  <div class="user-management-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-left">
          <h1 class="page-title">
            <i class="fas fa-users"></i>
            用户管理
          </h1>
          <p class="page-subtitle">User Management</p>
        </div>
        <div class="header-actions">
          <button class="refresh-btn" :class="{ 'refreshing': isRefreshing }" @click="refreshData" :disabled="isRefreshing">
            <i class="fas fa-sync-alt" :class="{ 'fa-spin': isRefreshing }"></i>
            {{ isRefreshing ? '刷新中...' : '刷新数据' }}
          </button>
          <button class="add-user-btn" @click="showAddUserModal">
            <i class="fas fa-plus"></i>
            新增用户
          </button>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon">
          <i class="fas fa-users"></i>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ totalUsers }}</div>
          <div class="stat-label">总用户数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon active-users">
          <i class="fas fa-user-check"></i>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ activeUsers }}</div>
          <div class="stat-label">活跃用户</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon new-users">
          <i class="fas fa-user-plus"></i>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ newUsersToday }}</div>
          <div class="stat-label">今日新增</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon total-articles">
          <i class="fas fa-file-alt"></i>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ totalArticles }}</div>
          <div class="stat-label">总文章数</div>
        </div>
      </div>
    </div>

    <!-- 搜索和筛选 -->
    <div class="search-section">
      <div class="search-content">
        <div class="search-left">
          <div class="search-group">
            <div class="search-input-wrapper">
              <input 
                v-model="searchForm.keyword" 
                type="text" 
                class="search-input" 
                placeholder="搜索昵称或手机号..."
                @keyup.enter="searchUsers"
                @input="handleSearchInput"
              >
              <div v-if="hasSearchKeyword" class="search-status">
                <i class="fas fa-search"></i>
                <span>{{ isSearching ? '搜索中...' : '已搜索' }}</span>
              </div>
            </div>
            <button class="search-btn" @click="searchUsers">
              <i class="fas fa-search"></i>
              搜索
            </button>
            <button v-if="hasSearchKeyword" class="clear-search-btn" @click="clearSearch">
              <i class="fas fa-times"></i>
              清除
            </button>
          </div>
        </div>
        <div class="search-right">
          <select v-model="searchForm.sortField" class="sort-select" @change="handleSortChange">
            <option value="id">按ID排序</option>
            <option value="createdAt">按注册时间</option>
            <option value="followerCount">按粉丝数</option>
            <option value="followingCount">按关注数</option>
          </select>
          <select v-model="searchForm.sortDirection" class="sort-select" @change="handleSortChange">
            <option value="desc">降序</option>
            <option value="asc">升序</option>
          </select>
          <button class="reset-btn" @click="resetSearch">
            <i class="fas fa-undo"></i>
            重置
          </button>
        </div>
      </div>
      
      <!-- 搜索结果显示 -->
      <div v-if="hasSearchKeyword" class="search-results-info">
        <div class="search-info">
          <i class="fas fa-search"></i>
          <span>{{ searchStatusText }}</span>
          <span class="search-time" v-if="!isSearching">搜索完成</span>
        </div>
        <div class="search-actions">
          <span class="result-count">共 {{ pagination.total }} 条结果</span>
          <button class="clear-all-btn" @click="resetSearch">
            <i class="fas fa-times"></i>
            清除搜索
          </button>
        </div>
      </div>
    </div>

    <!-- 用户列表 -->
    <div class="users-table-section">
      <div class="table-header">
        <div class="table-header-left">
          <h3>
            <i class="fas fa-list"></i>
            用户列表
          </h3>
          <div v-if="hasSearchKeyword" class="search-status-badge">
            <i class="fas fa-search"></i>
            {{ searchStatusText }}
          </div>
        </div>
        <div class="table-info">
          <span>共 {{ pagination.total }} 条记录</span>
          <span>第 {{ pagination.current }}/{{ Math.ceil(pagination.total / pagination.pageSize) }} 页</span>
        </div>
      </div>

      <div class="table-container">
        <!-- 加载状态 -->
        <div v-if="isRefreshing" class="loading-state">
          <div class="loading-spinner"></div>
          <p>正在加载用户数据...</p>
        </div>
        
        <!-- 空状态 -->
        <div v-else-if="users.length === 0" class="empty-state">
          <div class="empty-icon">
            <i class="fas fa-users"></i>
          </div>
          <h4>{{ hasSearchKeyword ? '没有找到匹配的用户' : '暂无用户数据' }}</h4>
          <p v-if="hasSearchKeyword">
            没有找到昵称包含"{{ searchForm.keyword }}"的用户，请尝试其他关键词
          </p>
          <p v-else>当前还没有用户注册，请等待用户注册或手动添加用户</p>
          <div class="empty-actions">
            <button v-if="hasSearchKeyword" class="btn btn-secondary" @click="resetSearch">
              <i class="fas fa-undo"></i>
              清除搜索
            </button>
            <button v-else class="btn btn-primary" @click="showAddUserModal">
              <i class="fas fa-plus"></i>
              添加第一个用户
            </button>
          </div>
        </div>
        
        <!-- 用户表格 -->
        <table v-else class="users-table">
          <thead>
            <tr>
              <th style="width: 80px;">头像</th>
              <th style="width: 70px;">ID</th>
              <th style="width: 120px;">昵称</th>
              <th style="width: 140px;">手机号</th>
<!--              <th style="width: 80px;">性别</th>
              <th style="width: 80px;">年龄</th>
              <th style="width: 100px;">BMI状态</th>-->
              <th style="width: 80px;">文章数</th>
              <th style="width: 80px;">粉丝数</th>
              <th style="width: 80px;">关注数</th>
              <th style="width: 120px;">注册时间</th>
              <th style="width: 160px;">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id" class="user-row">
              <td class="avatar-cell">
                <div class="user-avatar">
                  <img :src="user.avatar || defaultAvatar" :alt="user.nickname" />
                </div>
              </td>
              <td class="id-cell">
                <span class="user-id">{{ user.id }}</span>
              </td>
              <td class="name-cell">
                <div class="user-name">{{ user.nickname }}</div>
              </td>
              <td class="phone-cell">
                <span class="phone-number">{{ maskPhone(user.phone) }}</span>
              </td>
<!--              <td class="gender-cell">
                <span class="gender-badge" :class="getGenderClass(user.gender)">
                  <i :class="getGenderIcon(user.gender)"></i>
                  {{ getGenderText(user.gender) }}
                </span>
              </td>-->
<!--              <td class="age-cell">
                <span class="age-text">{{ user.age || '-' }}</span>
              </td>-->
<!--              <td class="bmi-cell">
                <span class="bmi-badge" :class="getBmiClass(user.bmiStatus)">
                  {{ getBmiText(user.bmiStatus) }}
                </span>
              </td>-->
              <td class="article-cell">
                <span class="count-badge">{{ user.articleCount || 0 }}</span>
              </td>
              <td class="follower-cell">
                <span class="count-badge">{{ user.followerCount || 0 }}</span>
              </td>
              <td class="following-cell">
                <span class="count-badge">{{ user.followingCount || 0 }}</span>
              </td>
              <td class="time-cell">
                <span class="create-time">{{ formatDateTime(user.createdAt) }}</span>
              </td>
              <td class="action-cell">
                <div class="action-buttons">
                  <button class="action-btn detail" @click="viewUserDetail(user)" title="查看详情">
                    <i class="fas fa-eye"></i>
                  </button>
                  <button class="action-btn edit" @click="editUser(user)" title="编辑用户">
                    <i class="fas fa-edit"></i>
                  </button>
                  <button class="action-btn reset" @click="resetPassword(user)" title="重置密码">
                    <i class="fas fa-key"></i>
                  </button>
                  <button class="action-btn delete" @click="deleteUser(user)" title="删除用户">
                    <i class="fas fa-trash"></i>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 分页 -->
      <div class="pagination-container">
        <div class="pagination-info">
          显示第 {{ (pagination.current - 1) * pagination.pageSize + 1 }} - 
          {{ Math.min(pagination.current * pagination.pageSize, pagination.total) }} 条，
          共 {{ pagination.total }} 条记录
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
          <span class="page-info">{{ pagination.current }} / {{ Math.ceil(pagination.total / pagination.pageSize) }}</span>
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
    </div>

    <!-- 用户详情弹窗 -->
    <div v-if="showDetailModal" class="modal-overlay" @click="closeDetailModal">
      <div class="modal-content detail-modal" @click.stop>
        <div class="modal-header">
          <h3>
            <i class="fas fa-user"></i>
            用户详情 - {{ selectedUser?.nickname }}
          </h3>
          <button class="close-btn" @click="closeDetailModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="user-detail-content">
            <div class="detail-section">
              <h4>基本信息</h4>
              <div class="detail-grid">
                <div class="detail-item">
                  <label>头像</label>
                  <div class="detail-avatar">
                    <img :src="selectedUser?.avatar || defaultAvatar" :alt="selectedUser?.nickname" />
                  </div>
                </div>
                <div class="detail-item">
                  <label>昵称</label>
                  <span>{{ selectedUser?.nickname }}</span>
                </div>
                <div class="detail-item">
                  <label>手机号</label>
                  <span>{{ selectedUser?.phone }}</span>
                </div>
                <div class="detail-item">
                  <label>性别</label>
                  <span>{{ getGenderText(selectedUser?.gender) }}</span>
                </div>
                <div class="detail-item">
                  <label>年龄</label>
                  <span>{{ selectedUser?.age || '未设置' }}</span>
                </div>
                <div class="detail-item">
                  <label>身高</label>
                  <span>{{ selectedUser?.height ? selectedUser.height + 'cm' : '未设置' }}</span>
                </div>
                <div class="detail-item">
                  <label>体重</label>
                  <span>{{ selectedUser?.weight ? selectedUser.weight + 'kg' : '未设置' }}</span>
                </div>
                <div class="detail-item">
                  <label>BMI</label>
                  <span>{{ selectedUser?.bmi || '未计算' }}</span>
                </div>
              </div>
            </div>
            
            <div class="detail-section">
              <h4>统计信息</h4>
              <div class="stats-detail-grid">
                <div class="stats-item">
                  <div class="stats-value">{{ selectedUser?.articleCount || 0 }}</div>
                  <div class="stats-label">发布文章</div>
                </div>
                <div class="stats-item">
                  <div class="stats-value">{{ selectedUser?.followerCount || 0 }}</div>
                  <div class="stats-label">粉丝数量</div>
                </div>
                <div class="stats-item">
                  <div class="stats-value">{{ selectedUser?.followingCount || 0 }}</div>
                  <div class="stats-label">关注数量</div>
                </div>
                <div class="stats-item">
                  <div class="stats-value">{{ selectedUser?.totalLikes || 0 }}</div>
                  <div class="stats-label">获得点赞</div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-primary" @click="editUser(selectedUser)">
            <i class="fas fa-edit"></i>
            编辑用户
          </button>
          <button class="btn btn-secondary" @click="closeDetailModal">关闭</button>
        </div>
      </div>
    </div>

    <!-- 编辑用户弹窗 -->
    <div v-if="showEditModal" class="modal-overlay" @click="closeEditModal">
      <div class="modal-content edit-modal" @click.stop>
        <div class="modal-header">
          <h3>
            <i class="fas fa-edit"></i>
            {{ isEditing ? '编辑用户' : '新增用户' }}
          </h3>
          <button class="close-btn" @click="closeEditModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveUser">
            <div class="form-group">
              <label>昵称 <span class="required">*</span></label>
              <input v-model="userForm.nickname" type="text" class="form-control" placeholder="请输入用户昵称" required>
            </div>
            <div class="form-group">
              <label>手机号 <span class="required">*</span></label>
              <input
                v-model="userForm.phone"
                type="tel"
                class="form-control"
                placeholder="请输入手机号"
                required
                maxlength="11"
                :disabled="isEditing"
                :title="isEditing ? '已禁止在编辑模式下修改手机号' : ''"
              >
            </div>
            <div class="form-group" v-if="!isEditing">
              <label>密码 <span class="required">*</span></label>
              <input v-model="userForm.password" type="password" class="form-control" placeholder="请输入密码" required>
            </div>
            <div class="form-group">
              <label>头像URL</label>
              <input v-model="userForm.avatar" type="url" class="form-control" placeholder="请输入头像URL（可选）">
            </div>
            <div class="form-group">
              <label>上传头像（图片）</label>
              <div style="display: flex; gap: 12px; align-items: center;">
                <input ref="avatarFileInput" type="file" accept="image/*" @change="handleAvatarSelect" style="display: none;">
                <button type="button" class="btn btn-secondary" @click="$refs.avatarFileInput.click()">选择图片</button>
                <button type="button" class="btn btn-primary" @click="uploadAvatar" :disabled="!isEditing || !selectedAvatarFile">上传并更新</button>
              </div>
              <div v-if="avatarPreview" style="margin-top: 10px; display:flex; align-items:center; gap:10px;">
                <img :src="avatarPreview" alt="预览" style="width:48px; height:48px; border-radius:50%; object-fit:cover; border:2px solid #e2e8f0;"/>
                <span style="color:#6b7280; font-size:12px;">预览</span>
              </div>
              <p v-if="!isEditing" style="margin-top:8px; color:#6b7280; font-size:12px;">提示：需要先创建用户后，方可通过文件上传方式更新头像</p>
            </div>
          </form>
        </div>
        <div class="modal-footer">
          <button class="btn btn-primary" @click="saveUser" :disabled="!userForm.nickname || !userForm.phone">
            <i class="fas fa-save"></i>
            {{ isEditing ? '保存修改' : '添加用户' }}
          </button>
          <button class="btn btn-secondary" @click="closeEditModal">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import adminAxios from '@/utils/adminAxios'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'UserManagement',
  data() {
    return {
      // 用户列表
      users: [],
      
      // 统计数据
      totalUsers: 0,
      activeUsers: 0,
      newUsersToday: 0,
      totalArticles: 0,
      
      // 搜索表单
      searchForm: {
        keyword: '',
        sortField: 'id',
        sortDirection: 'desc'
      },
      
      // 分页信息
      pagination: {
        current: 1,
        pageSize: 20,
        total: 0
      },
      
      // 弹窗控制
      showDetailModal: false,
      showEditModal: false,
      
      // 表单数据
      userForm: {
        id: null,
        nickname: '',
        phone: '',
        password: '',
        avatar: ''
      },
      selectedAvatarFile: null,
      avatarPreview: '',
      
      // 编辑状态
      isEditing: false,
      selectedUser: null,
      
      // 页面状态
      isRefreshing: false,
      
      // 默认头像
      defaultAvatar: 'https://picsum.photos/id/237/200/200',
      
      // 搜索防抖定时器
      searchDebounceTimer: null,
      
      // 搜索状态
      isSearching: false
    }
  },
  
  computed: {
    // 搜索状态文本
    searchStatusText() {
      if (!this.searchForm.keyword) return ''
      return `搜索关键词："${this.searchForm.keyword}"，找到 ${this.pagination.total} 条结果`
    },
    
    // 是否有搜索关键词
    hasSearchKeyword() {
      return this.searchForm.keyword && this.searchForm.keyword.trim()
    }
  },
  
  mounted() {
    this.loadUsers()
    this.loadStatistics()
  },
  
  methods: {
    // 加载用户列表
    async loadUsers() {
      let response; // 声明response变量在try块外部，确保catch块可以访问
      try {
        const params = {
          page: this.pagination.current,
          size: this.pagination.pageSize,
          sortField: this.searchForm.sortField,
          sortDirection: this.searchForm.sortDirection
        }

        // 如果有搜索关键词，使用搜索接口
        if (this.searchForm.keyword && this.searchForm.keyword.trim()) {
          response = await adminAxios.get('/api/admin/users/search', {
            params: {
              nickname: this.searchForm.keyword.trim(),
              page: this.pagination.current,
              size: this.pagination.pageSize
            }
          })
          
          // 检查响应结构并正确映射数据
          if (response && response.data && response.success) {
            const data = response.data
            this.users = data.list || data.content || []
            this.pagination.total = data.totalElements || data.total || 0
          } else if (response && response.data) {
            // 直接检查 response.data
            const data = response.data
            this.users = data.list || data.content || []
            this.pagination.total = data.totalElements || data.total || 0
          }
        } else {
          // 没有搜索关键词，使用普通列表接口
          response = await adminAxios.get('/api/admin/users', { params })
          
          // 检查响应结构并正确映射数据
          if (response && response.data && response.success) {
            const data = response.data
            this.users = data.list || data.content || []
            this.pagination.total = data.totalElements || data.total || 0
          } else if (response && response.data) {
            // 直接检查 response.data
            const data = response.data
            this.users = data.list || data.content || []
            this.pagination.total = data.totalElements || data.total || 0
          }
        }
        
        console.log('加载用户数据:', {
          users: this.users,
          total: this.pagination.total,
          response: response
        })
      } catch (error) {
        console.error('加载用户列表失败:', error)
        this.$message?.error('加载用户列表失败') || alert('加载用户列表失败')
        // 设置默认值
        this.users = []
        this.pagination.total = 0
      }
    },

    // 加载统计数据
    async loadStatistics() {
      try {
        const response = await adminAxios.get('/api/admin/users/statistics')
        if (response && response.success) {
          // 根据接口文档更新字段映射
          this.totalUsers = response.data.totalUsers || 0
          this.activeUsers = response.data.activeUsers || 0  // 有发布文章的用户
          this.newUsersToday = response.data.newUsersToday || 0
          this.totalArticles = response.data.totalArticles || 0
        }
      } catch (error) {
        console.error('加载统计数据失败:', error)
        // 如果接口失败，设置默认值
        this.totalUsers = 0
        this.activeUsers = 0
        this.newUsersToday = 0
        this.totalArticles = 0
      }
    },

    // 搜索用户
    async searchUsers() {
      if (!this.searchForm.keyword || !this.searchForm.keyword.trim()) {
        // 如果搜索关键词为空，重置为普通列表
        this.pagination.current = 1
        this.isSearching = false
        await this.loadUsers()
        return
      }
      
      this.isSearching = true
      this.pagination.current = 1
      await this.loadUsers()
      this.isSearching = false
    },

    // 防抖搜索处理
    handleSearchInput() {
      // 清除之前的定时器
      if (this.searchDebounceTimer) {
        clearTimeout(this.searchDebounceTimer)
      }
      
      // 设置新的定时器，500ms后执行搜索
      this.searchDebounceTimer = setTimeout(() => {
        this.searchUsers()
      }, 500)
    },

    // 重置搜索
    async resetSearch() {
      this.searchForm = {
        keyword: '',
        sortField: 'id',
        sortDirection: 'desc'
      }
      this.pagination.current = 1
      this.isSearching = false
      await this.loadUsers()
    },

    // 清除搜索
    clearSearch() {
      this.searchForm.keyword = ''
      this.pagination.current = 1
      this.isSearching = false
      this.loadUsers()
    },

    // 刷新数据
    async refreshData() {
      this.isRefreshing = true
      try {
        await Promise.all([this.loadUsers(), this.loadStatistics()])
        this.$message?.success('数据刷新成功') || alert('数据刷新成功')
      } catch (error) {
        console.error('刷新数据失败:', error)
        this.$message?.error('刷新数据失败') || alert('刷新数据失败')
      } finally {
        this.isRefreshing = false
      }
    },

    // 分页切换
    async changePage(page) {
      this.pagination.current = page
      await this.loadUsers()
    },

    // 排序字段变化处理
    async handleSortChange() {
      this.pagination.current = 1
      await this.loadUsers()
    },



    // 查看用户详情
    async viewUserDetail(user) {
      try {
        const response = await adminAxios.get(`/api/admin/users/${user.id}`)
        if (response && response.success) {
          this.selectedUser = response.data
          this.showDetailModal = true
          document.body.style.overflow = 'hidden'

          // 将弹窗移动到body顶层
          this.$nextTick(() => {
            const modal = document.querySelector('.modal-overlay')
            if (modal && modal.parentNode !== document.body) {
              document.body.appendChild(modal)
            }
          })
        }
      } catch (error) {
        console.error('获取用户详情失败:', error)
        this.$message?.error('获取用户详情失败') || alert('获取用户详情失败')
      }
    },

    // 编辑用户
    editUser(user) {
      this.isEditing = true
      this.userForm = {
        id: user.id,
        nickname: user.nickname,
        phone: user.phone,
        password: '',
        avatar: user.avatar || ''
      }
      this.showEditModal = true
      document.body.style.overflow = 'hidden'

      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay')
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal)
        }
      })
    },

    // 显示添加用户弹窗
    showAddUserModal() {
      this.isEditing = false
      this.userForm = {
        id: null,
        nickname: '',
        phone: '',
        password: '',
        avatar: ''
      }
      this.showEditModal = true
      document.body.style.overflow = 'hidden'

      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay')
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal)
        }
      })
    },

    // 保存用户
    async saveUser() {
      try {
        if (this.isEditing) {
          // 更新用户
          const params = new URLSearchParams({
            nickname: this.userForm.nickname,
            phone: this.userForm.phone
          })
          if (this.userForm.avatar) {
            params.append('avatar', this.userForm.avatar)
          }

          const response = await adminAxios.put(`/api/admin/users/${this.userForm.id}?${params.toString()}`)
          if (response && response.success) {
            this.$message?.success('用户信息更新成功') || alert('用户信息更新成功')
            this.closeEditModal()
            await this.loadUsers()
          }
        } else {
          // 添加用户
          const params = new URLSearchParams({
            nickname: this.userForm.nickname,
            phone: this.userForm.phone,
            password: this.userForm.password
          })
          if (this.userForm.avatar) {
            params.append('avatar', this.userForm.avatar)
          }

          const response = await adminAxios.post(`/api/admin/users?${params.toString()}`)
          if (response && response.success) {
            this.$message?.success('用户添加成功') || alert('用户添加成功')
            this.closeEditModal()
            await this.loadUsers()
            await this.loadStatistics()
          }
        }
      } catch (error) {
        console.error('保存用户失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '操作失败'
        this.$message?.error('保存失败：' + errorMessage) || alert('保存失败：' + errorMessage)
      }
    },

    // 选择头像文件
    handleAvatarSelect(e) {
      const file = e.target.files && e.target.files[0]
      if (!file) return
      if (!file.type.startsWith('image/')) {
        this.$message?.error('请选择图片文件') || alert('请选择图片文件')
        return
      }
      if (file.size > 5 * 1024 * 1024) {
        this.$message?.error('图片大小不能超过5MB') || alert('图片大小不能超过5MB')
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
        this.$message?.warning('请先创建用户后再上传头像') || alert('请先创建用户后再上传头像')
        return
      }
      if (!this.userForm.id) {
        this.$message?.error('缺少用户ID，无法上传头像') || alert('缺少用户ID，无法上传头像')
        return
      }
      if (!this.selectedAvatarFile) {
        this.$message?.warning('请先选择图片文件') || alert('请先选择图片文件')
        return
      }
      try {
        const fd = new FormData()
        fd.append('avatar', this.selectedAvatarFile)
        const res = await adminAxios.post(`/api/admin/users/${this.userForm.id}/avatar`, fd, {
          headers: { 'Content-Type': 'multipart/form-data' }
        })
        if (res && (res.success || res.data?.success)) {
          const avatarUrl = res.data?.data || res.data || ''
          this.userForm.avatar = avatarUrl
          this.$message?.success('头像上传成功') || alert('头像上传成功')
        } else {
          const msg = res?.message || res?.data?.message || '上传失败'
          this.$message?.error(msg) || alert(msg)
        }
      } catch (error) {
        console.error('上传头像失败:', error)
        this.$message?.error('上传头像失败：' + (error.response?.data?.message || error.message)) || alert('上传头像失败')
      }
    },

    // 重置密码
    async resetPassword(user) {
      try {
        await ElMessageBox.confirm(
          `确定要重置用户"${user.nickname}"的密码吗？\n\n将为用户生成新的随机密码，请及时通知用户。`,
          '确认重置密码',
          {
            confirmButtonText: '确定重置',
            cancelButtonText: '取消',
            type: 'warning',
            center: true
          }
        )

        const response = await adminAxios.put(`/api/admin/users/${user.id}/reset-password`)
        if (response && response.success) {
          ElMessage.success({
            message: `用户"${user.nickname}"密码重置成功，新密码：${response.data.newPassword}`,
            duration: 5000,
            showClose: true
          })
        }
      } catch (error) {
        if (error === 'cancel') {
          ElMessage.info('已取消重置密码')
          return
        }
        console.error('重置密码失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '重置密码失败'
        ElMessage.error('重置密码失败：' + errorMessage)
      }
    },

    // 删除用户
    async deleteUser(user) {
      try {
        await ElMessageBox.confirm(
          `确定要删除用户"${user.nickname}"吗？\n\n⚠️ 警告：删除后用户的所有数据将被清除，此操作不可恢复！\n\n用户信息：\n- ID: ${user.id}\n- 昵称: ${user.nickname}\n- 手机号: ${user.phone}`,
          '确认删除用户',
          {
            confirmButtonText: '确定删除',
            cancelButtonText: '取消',
            type: 'error',
            center: true,
            dangerouslyUseHTMLString: false
          }
        )

        const response = await adminAxios.delete(`/api/admin/users/${user.id}`)
        if (response && response.success) {
          ElMessage.success(`用户"${user.nickname}"删除成功`)
          await this.loadUsers()
          await this.loadStatistics()
        }
      } catch (error) {
        if (error === 'cancel') {
          ElMessage.info('已取消删除')
          return
        }
        console.error('删除用户失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '删除失败'
        ElMessage.error('删除失败：' + errorMessage)
      }
    },

    // 关闭详情弹窗
    closeDetailModal() {
      this.showDetailModal = false
      document.body.style.overflow = ''
    },

    // 关闭编辑弹窗
    closeEditModal() {
      this.showEditModal = false
      document.body.style.overflow = ''
    },

    // 手机号脱敏
    maskPhone(phone) {
      if (!phone) return ''
      return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
    },

    // 获取性别样式类
    getGenderClass(gender) {
      switch (gender) {
        case 'MALE': return 'gender-male'
        case 'FEMALE': return 'gender-female'
        default: return 'gender-unknown'
      }
    },

    // 获取性别图标
    getGenderIcon(gender) {
      switch (gender) {
        case 'MALE': return 'fas fa-mars'
        case 'FEMALE': return 'fas fa-venus'
        default: return 'fas fa-question'
      }
    },

    // 获取性别文本
    getGenderText(gender) {
      switch (gender) {
        case 'MALE': return '男'
        case 'FEMALE': return '女'
        default: return '未知'
      }
    },

    // 获取BMI状态样式类
    getBmiClass(bmiStatus) {
      switch (bmiStatus) {
        case 'UNDERWEIGHT': return 'bmi-underweight'
        case 'NORMAL': return 'bmi-normal'
        case 'OVERWEIGHT': return 'bmi-overweight'
        case 'OBESE': return 'bmi-obese'
        default: return 'bmi-unknown'
      }
    },

    // 获取BMI状态文本
    getBmiText(bmiStatus) {
      switch (bmiStatus) {
        case 'UNDERWEIGHT': return '偏瘦'
        case 'NORMAL': return '正常'
        case 'OVERWEIGHT': return '超重'
        case 'OBESE': return '肥胖'
        default: return '未知'
      }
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
    }
  }
}
</script>

<style scoped>
/* 主容器 */
.user-management-container {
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

.refresh-btn:hover:not(:disabled) {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 12px 30px rgba(59, 130, 246, 0.5);
  border-color: #60a5fa;
}

.refresh-btn:hover::before {
  left: 100%;
}

.refresh-btn.refreshing {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  cursor: not-allowed;
}

.refresh-btn .fa-spin {
  animation: spin 1s linear infinite;
}

.add-user-btn {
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

.add-user-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(22, 163, 74, 0.3);
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 32px;
}

.stat-card {
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 16px;
  padding: 24px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
}

.stat-icon.active-users {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
}

.stat-icon.new-users {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.stat-icon.total-articles {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
}

.stat-value {
  font-size: 32px;
  font-weight: 800;
  color: #1f2937;
  margin-bottom: 4px;
}

.stat-label {
  color: #6b7280;
  font-size: 14px;
  font-weight: 500;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 搜索区域 */
.search-section {
  background: white;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.search-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 20px;
}

.search-group {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-input-wrapper {
  position: relative;
  width: 300px;
  transition: all 0.3s ease;
}

.search-input {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s ease;
  box-sizing: border-box;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
}

.search-input:focus {
  outline: none;
  border-color: #16a34a;
  box-shadow: 0 0 0 3px rgba(22, 163, 74, 0.1);
}

.search-status {
  position: absolute;
  top: 50%;
  right: 10px;
  transform: translateY(-50%);
  background: #e0f2fe;
  color: #1d4ed8;
  padding: 4px 8px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 600;
  border: 1px solid #cce5ff;
}

.search-btn {
  padding: 12px 20px;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.search-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(22, 163, 74, 0.3);
}

.clear-search-btn {
  padding: 12px 20px;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.clear-search-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

.search-right {
  display: flex;
  gap: 12px;
  align-items: center;
}

.sort-select {
  padding: 10px 12px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-size: 14px;
  background: white;
  cursor: pointer;
}

.reset-btn {
  padding: 10px 16px;
  background: linear-gradient(135deg, #6b7280 0%, #4b5563 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 6px;
}

.reset-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(107, 114, 128, 0.3);
}

/* 搜索结果显示 */
.search-results-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 2px solid #f1f5f9;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  border-radius: 12px;
  padding: 12px 16px;
  font-size: 14px;
  color: #374151;
  font-weight: 500;
  animation: slideDown 0.3s ease;
}

.search-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.search-info i {
  color: #16a34a;
}

.search-time {
  color: #10b981;
  font-weight: 600;
  font-size: 12px;
  background: #d1fae5;
  padding: 2px 8px;
  border-radius: 8px;
  border: 1px solid #a7f3d0;
}

.search-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.result-count {
  color: #16a34a;
  font-weight: 600;
  font-size: 13px;
}

.clear-all-btn {
  padding: 8px 16px;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 6px;
}

.clear-all-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

/* 用户表格区域 */
.users-table-section {
  background: white;
  border-radius: 16px;
  padding: 24px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f1f5f9;
}

.table-header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.table-header h3 {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.search-status-badge {
  background: linear-gradient(135deg, #e0f2fe 0%, #cce5ff 100%);
  color: #1d4ed8;
  padding: 6px 12px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 6px;
  border: 1px solid #cce5ff;
}

.table-info {
  display: flex;
  gap: 16px;
  color: #6b7280;
  font-size: 14px;
}

.table-container {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid #e2e8f0;
}

.users-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.users-table thead {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
}

.users-table th {
  padding: 16px 12px;
  text-align: left;
  font-weight: 600;
  color: #374151;
  font-size: 14px;
  border-bottom: 2px solid #e2e8f0;
  white-space: nowrap;
}

.users-table tbody tr {
  transition: all 0.3s ease;
  border-bottom: 1px solid #f3f4f6;
}

.users-table tbody tr:hover {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
}

.users-table td {
  padding: 12px;
  vertical-align: middle;
}

/* 表格单元格样式 */
.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid #e2e8f0;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-id {
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-weight: 600;
  color: #6366f1;
  font-size: 13px;
}

.user-name {
  font-weight: 600;
  color: #1f2937;
  font-size: 14px;
}

.phone-number {
  font-family: 'Courier New', monospace;
  color: #6b7280;
  font-size: 13px;
}

.gender-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
}

.gender-badge.gender-male {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #1e40af;
}

.gender-badge.gender-female {
  background: linear-gradient(135deg, #fce7f3 0%, #fbcfe8 100%);
  color: #be185d;
}

.gender-badge.gender-unknown {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #6b7280;
}

.age-text {
  color: #374151;
  font-weight: 500;
}

.bmi-badge {
  display: inline-flex;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
}

.bmi-badge.bmi-underweight {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #d97706;
}

.bmi-badge.bmi-normal {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  color: #16a34a;
}

.bmi-badge.bmi-overweight {
  background: linear-gradient(135deg, #fed7aa 0%, #fdba74 100%);
  color: #ea580c;
}

.bmi-badge.bmi-obese {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #dc2626;
}

.bmi-badge.bmi-unknown {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #6b7280;
}

.count-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 24px;
  height: 24px;
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  color: #16a34a;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  padding: 0 8px;
}

.create-time {
  color: #6b7280;
  font-size: 12px;
}

/* 操作按钮 */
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

.action-btn.detail {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  color: white;
}

.action-btn.edit {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
}

.action-btn.reset {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
}

.action-btn.delete {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
}

.action-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

/* 分页 */
.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 24px;
  padding-top: 20px;
  border-top: 2px solid #f1f5f9;
}

.pagination-info {
  color: #6b7280;
  font-size: 14px;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 16px;
}

.page-btn {
  padding: 8px 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  color: #374151;
  border: 2px solid #e2e8f0;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
}

.page-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: white;
  border-color: #16a34a;
  transform: translateY(-1px);
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  color: #374151;
  font-weight: 600;
  font-size: 14px;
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
  isolation: isolate;
  contain: layout style paint;
}

.modal-content {
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  max-width: 600px;
  width: 90%;
  max-height: 80vh;
  overflow: hidden;
  animation: modal-appear 0.3s ease;
  position: relative !important;
  z-index: 10000000 !important;
  margin: auto;
  display: flex;
  flex-direction: column;
  isolation: isolate;
  contain: layout style paint;
  transform: translateZ(0);
}

.detail-modal {
  max-width: 800px;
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

/* 用户详情样式 */
.user-detail-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.detail-section h4 {
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 16px 0;
  padding-bottom: 8px;
  border-bottom: 2px solid #e2e8f0;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.detail-item label {
  font-weight: 600;
  color: #6b7280;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.detail-item span {
  color: #1f2937;
  font-weight: 500;
}

.detail-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid #e2e8f0;
}

.detail-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.stats-detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 16px;
}

.stats-item {
  text-align: center;
  padding: 16px;
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  border-radius: 12px;
  border: 1px solid #bbf7d0;
}

.stats-value {
  font-size: 24px;
  font-weight: 800;
  color: #16a34a;
  margin-bottom: 4px;
}

.stats-label {
  color: #059669;
  font-size: 12px;
  font-weight: 600;
}

/* 表单样式 */
.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-weight: 600;
  color: #374151;
  margin-bottom: 8px;
  font-size: 14px;
  padding-left: 4px;
}

.required {
  color: #ef4444;
  font-weight: 700;
  margin-left: 4px;
}

.form-control {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s ease;
  box-sizing: border-box;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
}

.form-control:focus {
  outline: none;
  border-color: #16a34a;
  box-shadow: 0 0 0 3px rgba(22, 163, 74, 0.1);
  background: #ffffff;
  transform: translateY(-1px);
}

/* 按钮样式 */
.btn {
  padding: 12px 20px;
  border: 2px solid transparent;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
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

/* 响应式设计 */
@media (max-width: 1024px) {
  .user-management-container {
    padding: 16px;
  }

  .stats-grid {
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  }

  .search-content {
    flex-direction: column;
    gap: 16px;
  }

  .search-input-wrapper {
    width: 100%;
  }

  .search-input {
    width: 100%;
  }

  .search-status {
    right: 5px;
  }

  .modal-content {
    width: 95%;
    max-height: 90vh;
  }
}

@media (max-width: 768px) {
  .header-content {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .table-container {
    overflow-x: auto;
  }

  .action-buttons {
    flex-direction: column;
    gap: 2px;
  }

  .action-btn {
    width: 100%;
    height: 24px;
    font-size: 10px;
  }
}

/* 加载状态 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
  color: #6b7280;
  font-size: 18px;
  font-weight: 500;
}

.loading-spinner {
  border: 4px solid #f3f3f3;
  border-top: 4px solid #3498db;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  animation: spin 1s linear infinite;
  margin-bottom: 15px;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 0;
  color: #6b7280;
  text-align: center;
}

.empty-icon {
  font-size: 60px;
  color: #e0e7ff;
  margin-bottom: 15px;
  animation: pulse 2s infinite;
}

.empty-state h4 {
  color: #374151;
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 10px 0;
}

.empty-state p {
  color: #6b7280;
  font-size: 14px;
  margin: 0 0 20px 0;
  max-width: 400px;
  line-height: 1.5;
}

.empty-actions {
  display: flex;
  gap: 10px;
}

/* 搜索输入框动画 */
.search-input-wrapper:focus-within {
  transform: translateY(-2px);
}

.search-input:focus {
  outline: none;
  border-color: #16a34a;
  box-shadow: 0 0 0 3px rgba(22, 163, 74, 0.1);
  background: #ffffff;
  transform: translateY(-1px);
}

.search-status {
  position: absolute;
  top: 50%;
  right: 10px;
  transform: translateY(-50%);
  background: #e0f2fe;
  color: #1d4ed8;
  padding: 4px 8px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  font-weight: 600;
  border: 1px solid #cce5ff;
  animation: fadeIn 0.3s ease;
}

/* 动画定义 */
@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-50%) scale(0.9); }
  to { opacity: 1; transform: translateY(-50%) scale(1); }
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 表格行悬停效果增强 */
.user-row {
  transition: all 0.3s ease;
}

.user-row:hover {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

/* 搜索结果显示动画 */
.search-results-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 2px solid #f1f5f9;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  border-radius: 12px;
  padding: 12px 16px;
  font-size: 14px;
  color: #374151;
  font-weight: 500;
  animation: slideDown 0.3s ease;
}

@keyframes slideDown {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Element Plus MessageBox 自定义样式 - 与弹窗样式保持一致 */
:deep(.el-message-box) {
  border-radius: 20px !important;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3) !important;
  border: none !important;
  overflow: hidden !important;
  background: white !important;
  max-width: 500px !important;
  width: 90% !important;
  animation: modal-appear 0.3s ease !important;
  position: relative !important;
}

:deep(.el-message-box::before) {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a34a 0%, #22c55e 50%, #4ade80 100%);
  border-radius: 20px 20px 0 0;
  z-index: 1;
}

:deep(.el-message-box__header) {
  padding: 28px 28px 20px 28px !important;
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%) !important;
  border-bottom: 1px solid #e2e8f0 !important;
  position: relative;
}

:deep(.el-message-box__title) {
  font-size: 22px !important;
  font-weight: 700 !important;
  background: linear-gradient(135deg, #1f2937 0%, #16a34a 100%) !important;
  -webkit-background-clip: text !important;
  background-clip: text !important;
  -webkit-text-fill-color: transparent !important;
  display: flex;
  align-items: center;
  gap: 12px;
}

:deep(.el-message-box__headerbtn) {
  width: 36px !important;
  height: 36px !important;
  border: 2px solid #e5e7eb !important;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%) !important;
  border-radius: 12px !important;
  top: 24px !important;
  right: 24px !important;
  transition: all 0.3s ease !important;
}

:deep(.el-message-box__headerbtn:hover) {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%) !important;
  border-color: #ef4444 !important;
  transform: scale(1.1) rotate(90deg) !important;
}

:deep(.el-message-box__headerbtn .el-message-box__close) {
  color: #6b7280 !important;
  font-size: 14px !important;
}

:deep(.el-message-box__headerbtn:hover .el-message-box__close) {
  color: white !important;
}

:deep(.el-message-box__content) {
  padding: 28px !important;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%) !important;
  color: #374151 !important;
  font-size: 15px !important;
  line-height: 1.6 !important;
}

:deep(.el-message-box__message) {
  color: #374151 !important;
  font-size: 15px !important;
  line-height: 1.8 !important;
  white-space: pre-line !important;
}

:deep(.el-message-box__message p) {
  margin: 0 0 8px 0 !important;
}

:deep(.el-message-box__btns) {
  padding: 20px 28px 28px 28px !important;
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%) !important;
  border-top: 1px solid #e2e8f0 !important;
  display: flex !important;
  gap: 12px !important;
  justify-content: flex-end !important;
}

:deep(.el-message-box__btns .el-button) {
  padding: 12px 24px !important;
  border-radius: 8px !important;
  font-weight: 600 !important;
  font-size: 14px !important;
  transition: all 0.3s ease !important;
  border: 2px solid transparent !important;
  min-width: 100px !important;
}

:deep(.el-message-box__btns .el-button--primary) {
  background: linear-gradient(135deg, #16a34a 0%, #059669 100%) !important;
  border-color: #16a34a !important;
  color: white !important;
}

:deep(.el-message-box__btns .el-button--primary:hover) {
  transform: translateY(-2px) scale(1.02) !important;
  box-shadow: 0 8px 25px rgba(22, 163, 74, 0.4) !important;
}

:deep(.el-message-box__btns .el-button--default) {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%) !important;
  border-color: #d1d5db !important;
  color: #374151 !important;
}

:deep(.el-message-box__btns .el-button--default:hover) {
  background: linear-gradient(135deg, #e5e7eb 0%, #d1d5db 100%) !important;
  transform: translateY(-2px) scale(1.02) !important;
}

/* 删除操作的特殊样式 */
:deep(.el-message-box--error .el-message-box__header::before) {
  background: linear-gradient(90deg, #ef4444 0%, #dc2626 50%, #f87171 100%) !important;
}

:deep(.el-message-box--error .el-message-box__btns .el-button--primary) {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%) !important;
  border-color: #ef4444 !important;
}

:deep(.el-message-box--error .el-message-box__btns .el-button--primary:hover) {
  box-shadow: 0 8px 25px rgba(239, 68, 68, 0.4) !important;
}

/* 警告类型的特殊样式 */
:deep(.el-message-box--warning .el-message-box__header::before) {
  background: linear-gradient(90deg, #f59e0b 0%, #d97706 50%, #fbbf24 100%) !important;
}

:deep(.el-message-box--warning .el-message-box__btns .el-button--primary) {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%) !important;
  border-color: #f59e0b !important;
}

:deep(.el-message-box--warning .el-message-box__btns .el-button--primary:hover) {
  box-shadow: 0 8px 25px rgba(245, 158, 11, 0.4) !important;
}
</style>
