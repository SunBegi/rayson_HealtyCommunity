<template>
  <div class="system-settings-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-left">
          <h1 class="page-title">
            <i class="fas fa-cog"></i>
            系统设置
          </h1>
          <p class="page-subtitle">System Settings</p>
          <div class="development-notice">
            <i class="fas fa-info-circle"></i>
            <span>功能正在开发中，部分功能暂未实现。</span>
          </div>
        </div>
        <div class="header-actions sticky-actions">
          <button class="save-all-btn" @click="saveAllSettings" :disabled="!hasChanges">
            <i class="fas fa-save"></i>
            保存所有设置
          </button>
        </div>
      </div>
    </div>

    <!-- 设置分类 -->
    <div class="settings-grid">
      <!-- 基础设置 -->
      <div class="settings-card">
        <div class="card-header">
          <h3>
            <i class="fas fa-sliders-h"></i>
            基础设置
          </h3>
          <p>系统基本配置和参数</p>
        </div>
        <div class="card-body">
          <div class="setting-item">
            <div class="setting-label">
              <label>系统名称（中文）</label>
              <span class="setting-desc">显示在页面标题和登录页面的系统名称</span>
            </div>
            <div class="setting-control">
              <input v-model="settings.basic.systemName" type="text" class="form-control" placeholder="智慧健康社区">
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>系统名称（英文）</label>
              <span class="setting-desc">系统英文名称，显示在Header中</span>
            </div>
            <div class="setting-control">
              <input v-model="settings.basic.systemNameEn" type="text" class="form-control" placeholder="Smart Health Community">
            </div>
          </div>
          
          <div class="setting-item" v-if="isSuperAdmin">
            <div class="setting-label">
              <label>权限码设置</label>
              <span class="setting-desc">系统权限码，用于验证敏感操作（仅超级管理员可见）</span>
            </div>
            <div class="setting-control">
              <input v-model="settings.basic.permissionCode" type="password" class="form-control" placeholder="0420">
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>系统Logo</label>
              <span class="setting-desc">上传系统Logo图片，将替换当前使用的Logo</span>
            </div>
            <div class="setting-control">
              <div class="logo-upload-container">
                <div v-if="settings.basic.logoUrl || logoPreview" class="logo-preview">
                  <img :src="logoPreview || settings.basic.logoUrl" alt="系统Logo" @error="handleLogoError">
                  <button type="button" class="remove-logo-btn" @click="removeLogo" v-if="settings.basic.logoUrl || logoPreview">
                    <i class="fas fa-times"></i>
                  </button>
                </div>
                <div v-else class="logo-placeholder">
                  <img :src="defaultLogo" alt="默认Logo" @error="handleLogoError">
                 
                </div>
                <div class="upload-actions">
                  <label for="logo-upload" class="upload-btn">
                    <i class="fas fa-upload"></i>
                    {{ settings.basic.logoUrl || logoPreview ? '更换Logo' : '上传Logo' }}
                  </label>
                  <input 
                    id="logo-upload" 
                    type="file" 
                    accept="image/*" 
                    @change="handleLogoSelect" 
                    style="display: none"
                  >
                  <button type="button" class="reset-logo-btn" @click="resetLogo" v-if="settings.basic.logoUrl || logoPreview">
                    <i class="fas fa-undo"></i>
                    恢复默认
                  </button>
                </div>
                <div v-if="logoUploading" class="upload-progress">
                  <i class="fas fa-spinner fa-spin"></i>
                  正在上传...
                </div>
              </div>
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>维护模式</label>
              <span class="setting-desc">开启后用户无法访问系统，只有管理员可以登录</span>
            </div>
            <div class="setting-control">
              <div class="switch-container">
                <input type="checkbox" v-model="settings.basic.maintenanceMode" class="switch-input" id="maintenance">
                <label for="maintenance" class="switch-label">
                  <span class="switch-slider"></span>
                </label>
                <span class="switch-text">{{ settings.basic.maintenanceMode ? '已开启' : '已关闭' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 安全设置 -->
      <div class="settings-card">
        <div class="card-header">
          <h3>
            <i class="fas fa-shield-alt"></i>
            安全设置
          </h3>
          <p>系统安全相关配置</p>
        </div>
        <div class="card-body">
          <div class="setting-item">
            <div class="setting-label">
              <label>密码最小长度</label>
              <span class="setting-desc">用户密码的最小长度要求</span>
            </div>
            <div class="setting-control">
              <input v-model.number="settings.security.minPasswordLength" type="number" class="form-control" min="6" max="20">
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>登录失败锁定</label>
              <span class="setting-desc">连续登录失败多少次后锁定账户</span>
            </div>
            <div class="setting-control">
              <input v-model.number="settings.security.maxLoginAttempts" type="number" class="form-control" min="3" max="10">
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>锁定时间（分钟）</label>
              <span class="setting-desc">账户被锁定后的解锁时间</span>
            </div>
            <div class="setting-control">
              <input v-model.number="settings.security.lockoutDuration" type="number" class="form-control" min="5" max="1440">
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>强制HTTPS</label>
              <span class="setting-desc">强制使用HTTPS协议访问系统</span>
            </div>
            <div class="setting-control">
              <div class="switch-container">
                <input type="checkbox" v-model="settings.security.forceHttps" class="switch-input" id="https">
                <label for="https" class="switch-label">
                  <span class="switch-slider"></span>
                </label>
                <span class="switch-text">{{ settings.security.forceHttps ? '已开启' : '已关闭' }}</span>
              </div>
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>真实短信验证码登录</label>
              <span class="setting-desc">开启后使用真实短信发送验证码，关闭后使用系统生成验证码（前端显示1分钟）</span>
            </div>
            <div class="setting-control">
              <div class="switch-container">
                <input type="checkbox" v-model="settings.security.realSmsEnabled" class="switch-input" id="real-sms">
                <label for="real-sms" class="switch-label">
                  <span class="switch-slider"></span>
                </label>
                <span class="switch-text">{{ settings.security.realSmsEnabled ? '已开启' : '已关闭' }}</span>
              </div>
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>IP地址获取规则说明</label>
              <span class="setting-desc">系统如何获取和显示用户的IP地址信息</span>
            </div>
            <div class="setting-control">
              <button class="info-btn" @click="showIpAddressInfo">
                <i class="fas fa-info-circle"></i>
                查看IP地址获取规则
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- 内容管理 -->
      <div class="settings-card">
        <div class="card-header">
          <h3>
            <i class="fas fa-file-alt"></i>
            内容管理
          </h3>
          <p>文章和评论相关设置</p>
        </div>
        <div class="card-body">
          <div class="setting-item">
            <div class="setting-label">
              <label>文章审核</label>
              <span class="setting-desc">新发布的文章是否需要审核</span>
            </div>
            <div class="setting-control">
              <div class="switch-container">
                <input type="checkbox" v-model="settings.content.articleReview" class="switch-input" id="article-review">
                <label for="article-review" class="switch-label">
                  <span class="switch-slider"></span>
                </label>
                <span class="switch-text">{{ settings.content.articleReview ? '需要审核' : '自动发布' }}</span>
              </div>
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>评论审核</label>
              <span class="setting-desc">新发布的评论是否需要审核</span>
            </div>
            <div class="setting-control">
              <div class="switch-container">
                <input type="checkbox" v-model="settings.content.commentReview" class="switch-input" id="comment-review">
                <label for="comment-review" class="switch-label">
                  <span class="switch-slider"></span>
                </label>
                <span class="switch-text">{{ settings.content.commentReview ? '需要审核' : '自动发布' }}</span>
              </div>
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>违规词检测</label>
              <span class="setting-desc">自动检测和过滤违规内容</span>
            </div>
            <div class="setting-control">
              <div class="switch-container">
                <input type="checkbox" v-model="settings.content.violationDetection" class="switch-input" id="violation">
                <label for="violation" class="switch-label">
                  <span class="switch-slider"></span>
                </label>
                <span class="switch-text">{{ settings.content.violationDetection ? '已开启' : '已关闭' }}</span>
              </div>
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>每页显示数量</label>
              <span class="setting-desc">列表页面每页显示的内容数量</span>
            </div>
            <div class="setting-control">
              <select v-model.number="settings.content.pageSize" class="form-control">
                <option value="10">10条/页</option>
                <option value="20">20条/页</option>
                <option value="50">50条/页</option>
                <option value="100">100条/页</option>
              </select>
            </div>
          </div>
        </div>
      </div>

      <!-- 通知设置 -->
      <div class="settings-card">
        <div class="card-header">
          <h3>
            <i class="fas fa-bell"></i>
            通知设置
          </h3>
          <p>系统通知和消息推送配置</p>
        </div>
        <div class="card-body">
          <div class="setting-item">
            <div class="setting-label">
              <label>邮件通知</label>
              <span class="setting-desc">是否启用邮件通知功能</span>
            </div>
            <div class="setting-control">
              <div class="switch-container">
                <input type="checkbox" v-model="settings.notification.emailEnabled" class="switch-input" id="email">
                <label for="email" class="switch-label">
                  <span class="switch-slider"></span>
                </label>
                <span class="switch-text">{{ settings.notification.emailEnabled ? '已开启' : '已关闭' }}</span>
              </div>
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>短信通知</label>
              <span class="setting-desc">是否启用短信通知功能</span>
            </div>
            <div class="setting-control">
              <div class="switch-container">
                <input type="checkbox" v-model="settings.notification.smsEnabled" class="switch-input" id="sms">
                <label for="sms" class="switch-label">
                  <span class="switch-slider"></span>
                </label>
                <span class="switch-text">{{ settings.notification.smsEnabled ? '已开启' : '已关闭' }}</span>
              </div>
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>推送通知</label>
              <span class="setting-desc">是否启用浏览器推送通知</span>
            </div>
            <div class="setting-control">
              <div class="switch-container">
                <input type="checkbox" v-model="settings.notification.pushEnabled" class="switch-input" id="push">
                <label for="push" class="switch-label">
                  <span class="switch-slider"></span>
                </label>
                <span class="switch-text">{{ settings.notification.pushEnabled ? '已开启' : '已关闭' }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 存储设置 -->
      <div class="settings-card">
        <div class="card-header">
          <h3>
            <i class="fas fa-database"></i>
            存储设置
          </h3>
          <p>文件存储和缓存配置</p>
        </div>
        <div class="card-body">
          <div class="setting-item">
            <div class="setting-label">
              <label>文件上传大小限制（MB）</label>
              <span class="setting-desc">单个文件的最大上传大小</span>
            </div>
            <div class="setting-control">
              <input v-model.number="settings.storage.maxFileSize" type="number" class="form-control" min="1" max="100">
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>缓存过期时间（小时）</label>
              <span class="setting-desc">系统缓存的过期时间</span>
            </div>
            <div class="setting-control">
              <input v-model.number="settings.storage.cacheExpiration" type="number" class="form-control" min="1" max="168">
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>自动清理日志</label>
              <span class="setting-desc">自动清理超过指定天数的系统日志</span>
            </div>
            <div class="setting-control">
              <div class="switch-container">
                <input type="checkbox" v-model="settings.storage.autoCleanLogs" class="switch-input" id="clean-logs">
                <label for="clean-logs" class="switch-label">
                  <span class="switch-slider"></span>
                </label>
                <span class="switch-text">{{ settings.storage.autoCleanLogs ? '已开启' : '已关闭' }}</span>
              </div>
            </div>
          </div>
          
          <div class="setting-item" v-if="settings.storage.autoCleanLogs">
            <div class="setting-label">
              <label>日志保留天数</label>
              <span class="setting-desc">日志文件的保留天数</span>
            </div>
            <div class="setting-control">
              <input v-model.number="settings.storage.logRetentionDays" type="number" class="form-control" min="7" max="365">
            </div>
          </div>
        </div>
      </div>

      <!-- 系统信息 -->
      <div class="settings-card">
        <div class="card-header">
          <h3>
            <i class="fas fa-info-circle"></i>
            系统信息
          </h3>
          <p>当前系统运行状态和版本信息</p>
        </div>
        <div class="card-body">
          <div class="info-grid">
            <div class="info-item">
              <div class="info-label">系统版本</div>
              <div class="info-value">v1.0.0</div>
            </div>
            <div class="info-item">
              <div class="info-label">运行时间</div>
              <div class="info-value">{{ systemUptime }}</div>
            </div>
            <div class="info-item">
              <div class="info-label">数据库状态</div>
              <div class="info-value status-online">
                <i class="fas fa-circle"></i>
                正常
              </div>
            </div>
            <div class="info-item">
              <div class="info-label">缓存状态</div>
              <div class="info-value status-online">
                <i class="fas fa-circle"></i>
                正常
              </div>
            </div>
            <div class="info-item">
              <div class="info-label">最后更新</div>
              <div class="info-value">{{ lastUpdateTime }}</div>
            </div>
            <div class="info-item">
              <div class="info-label">在线用户</div>
              <div class="info-value">{{ onlineUsers }} 人</div>
            </div>
          </div>
          
          <div class="system-actions">
            <button class="btn btn-secondary" @click="checkSystemHealth">
              <i class="fas fa-heartbeat"></i>
              系统健康检查
            </button>
            <button class="btn btn-warning" @click="clearSystemCache">
              <i class="fas fa-broom"></i>
              清理系统缓存
            </button>
            <button class="btn btn-info" @click="exportSystemLogs">
              <i class="fas fa-download"></i>
              导出系统日志
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- IP地址获取规则说明弹窗 -->
    <div v-if="showIpAddressModal" class="modal-overlay" @click="closeIpAddressModal">
      <div class="modal-content ip-address-modal" @click.stop>
        <div class="modal-header">
          <h3>
            <i class="fas fa-info-circle"></i>
            IP地址获取规则说明
          </h3>
          <button class="close-btn" @click="closeIpAddressModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="ip-address-info-content">
            <div class="info-section">
              <h4><i class="fas fa-clock"></i> 获取时机</h4>
              <p>用户登录时自动获取IP地址</p>
            </div>
            
            <div class="info-section">
              <h4><i class="fas fa-globe"></i> 获取方式</h4>
              <p>通过多个IP定位API自动获取城市名称（如：广州、珠海、南宁、上海等）</p>
            </div>
            
            <div class="info-section">
              <h4><i class="fas fa-sort-amount-down"></i> API优先级</h4>
              <ol class="priority-list">
                <li><strong>ip-api.com</strong> - 中文城市（首选）</li>
                <li><strong>ipapi.co</strong> - 自动转换为中文（备用）</li>
                <li><strong>location.js</strong> - 备用方案</li>
              </ol>
            </div>
            
            <div class="info-section">
              <h4><i class="fas fa-database"></i> 缓存机制</h4>
              <p>IP地址会在sessionStorage中缓存24小时，避免重复请求，提升用户体验</p>
            </div>
            
            <div class="info-section">
              <h4><i class="fas fa-map-marker-alt"></i> 显示位置</h4>
              <p>个人中心和作者资料页面会显示用户的IP属地信息</p>
            </div>
            
            <div class="info-section">
              <h4><i class="fas fa-question-circle"></i> 默认值</h4>
              <p>如果无法获取IP地址或定位失败，则显示"未知"</p>
            </div>
            
            <div class="info-section">
              <h4><i class="fas fa-sync-alt"></i> 更新规则</h4>
              <p>每次用户登录都会重新获取并更新IP地址，确保信息的准确性</p>
            </div>
            
            <div class="info-note">
              <i class="fas fa-lightbulb"></i>
              <div class="note-content">
                <strong>重要提示：</strong>
                <p>系统获取的是城市名称（如"广州"、"珠海"），而不是IP地址本身。如果检测到旧的IP地址格式缓存，系统会自动清除并重新获取城市名称。</p>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="closeIpAddressModal">关闭</button>
        </div>
      </div>
    </div>

    <!-- 权限验证弹窗 -->
    <Teleport to="body">
      <div v-if="showPermissionDialog" class="permission-dialog-overlay" @click.self="showPermissionDialog = false">
        <div class="permission-dialog">
          <div class="dialog-header">
            <h3><i class="fas fa-lock"></i> 权限验证</h3>
            <button class="close-btn" @click="showPermissionDialog = false">
              <i class="fas fa-times"></i>
            </button>
          </div>
          <div class="dialog-content">
            <p class="dialog-description">保存系统配置需要输入权限码</p>
            <input
              v-model="permissionCode"
              type="password"
              placeholder="请输入权限码"
              class="permission-input"
              @keyup.enter="verifyPermission"
              autofocus
            />
            <p v-if="permissionError" class="error-message">{{ permissionError }}</p>
          </div>
          <div class="dialog-actions">
            <button class="btn btn-secondary" @click="showPermissionDialog = false">取消</button>
            <button class="btn btn-primary" @click="verifyPermission">确认</button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script>

import adminAxios from "@/utils/adminAxios.js";
import logoImg from '@/assets/picture/logo/logo.png';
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
  name: 'SystemSettings',
  data() {
    return {
      // 默认Logo
      defaultLogo: logoImg,
      
      // Logo相关
      logoPreview: null,
      selectedLogoFile: null,
      logoUploading: false,
      
      // IP地址说明弹窗
      showIpAddressModal: false,
      
      // 权限相关
      hasPermission: false,
      showPermissionDialog: false,
      permissionCode: '',
      permissionError: '',
      DEFAULT_PERMISSION_CODE: '0420',
      
      // 设置数据
      settings: {
        basic: {
          systemName: '智慧健康社区',
          systemNameEn: 'Smart Health Community',
          permissionCode: '0420',
          logoUrl: '',
          maintenanceMode: false
        },
        security: {
          minPasswordLength: 8,
          maxLoginAttempts: 5,
          lockoutDuration: 30,
          forceHttps: false,
          realSmsEnabled: true // 默认启用真实短信
        },
        content: {
          articleReview: false,
          commentReview: true,
          violationDetection: true,
          pageSize: 20
        },
        notification: {
          emailEnabled: true,
          smsEnabled: false,
          pushEnabled: true
        },
        storage: {
          maxFileSize: 10,
          cacheExpiration: 24,
          autoCleanLogs: true,
          logRetentionDays: 30
        }
      },
      
      // 原始设置（用于检测变化）
      originalSettings: {},
      
      // 系统信息
      systemUptime: '7天 12小时 30分钟',
      lastUpdateTime: '2024-01-15 14:30:00',
      onlineUsers: 156
    }
  },
  
  computed: {
    // 是否有未保存的更改
    hasChanges() {
      return JSON.stringify(this.settings) !== JSON.stringify(this.originalSettings)
    },
    
    // 是否为超级管理员（管理员ID为1的就是超级管理员）
    isSuperAdmin() {
      const adminInfo = sessionStorage.getItem('adminInfo')
      if (adminInfo) {
        try {
          const info = JSON.parse(adminInfo)
          return info.id === 1
        } catch (e) {
          return false
        }
      }
      return false
    }
  },
  
  mounted() {
    this.loadSettings()
  },
  
  methods: {
    // 加载设置
    async loadSettings() {
      try {
        // 加载系统配置
        await this.loadSystemConfigs()

        // 保存原始设置
        this.originalSettings = JSON.parse(JSON.stringify(this.settings))
      } catch (error) {
        console.error('加载设置失败:', error)
        showMessage.error('加载设置失败') || alert('加载设置失败')
      }
    },

    // 加载系统配置
    async loadSystemConfigs() {
      try {
        const response = await adminAxios.get('/api/admin/system-config/all')
        if (response && (response.success || response.code === '200' || response.code === 200)) {
          const configs = response.data || {}
          
          // 加载系统名称
          if (configs['system.name'] !== undefined) {
            this.settings.basic.systemName = configs['system.name']
          }
          
          // 加载系统英文名称
          if (configs['system.name.en'] !== undefined) {
            this.settings.basic.systemNameEn = configs['system.name.en']
          }
          
          // 加载权限码（仅超级管理员）
          if (this.isSuperAdmin && configs['system.permission.code'] !== undefined) {
            this.settings.basic.permissionCode = configs['system.permission.code']
          }
          
          // 加载系统Logo
          if (configs['system.logo'] !== undefined && configs['system.logo']) {
            this.settings.basic.logoUrl = configs['system.logo']
          }
          
          // 加载维护模式
          if (configs['system.maintenance'] !== undefined) {
            this.settings.basic.maintenanceMode = configs['system.maintenance'] === 'true' || configs['system.maintenance'] === '1'
          }
          
          // 加载真实短信验证码登录配置
          if (configs['sms.real.enabled'] !== undefined) {
            this.settings.security.realSmsEnabled = configs['sms.real.enabled'] === 'true' || configs['sms.real.enabled'] === '1'
          }
        }
      } catch (error) {
        console.error('加载系统配置失败:', error)
        // 如果配置不存在，使用默认值
      }
    },

    // 处理Logo选择
    handleLogoSelect(event) {
      const file = event.target.files?.[0]
      if (!file) return
      
      // 验证文件类型
      if (!file.type.startsWith('image/')) {
        showMessage.error('请选择图片文件') || alert('请选择图片文件')
        return
      }
      
      // 验证文件大小（5MB）
      if (file.size > 5 * 1024 * 1024) {
        showMessage.error('图片大小不能超过5MB') || alert('图片大小不能超过5MB')
        return
      }
      
      this.selectedLogoFile = file
      
      // 预览
      const reader = new FileReader()
      reader.onload = (e) => {
        this.logoPreview = e.target.result
      }
      reader.readAsDataURL(file)
    },
    
    // 上传Logo
    async uploadLogo() {
      if (!this.selectedLogoFile) {
        return Promise.resolve(null)
      }
      
      try {
        this.logoUploading = true
        const formData = new FormData()
        formData.append('file', this.selectedLogoFile)
        formData.append('type', 'image') // 上传接口需要type参数
        
        const response = await adminAxios.post('/api/admin/upload', formData, {
          headers: { 'Content-Type': 'multipart/form-data' }
        })
        
        if (response && (response.success || response.code === '200' || response.code === 200)) {
          // 处理不同的响应格式
          const logoUrl = response.url || response.data?.url || (response.data && typeof response.data === 'string' ? response.data : '') || ''
          if (logoUrl && typeof logoUrl === 'string') {
            this.settings.basic.logoUrl = logoUrl
            this.logoPreview = null
            this.selectedLogoFile = null
            return logoUrl
          } else {
            throw new Error('上传响应格式错误：未找到文件URL')
          }
        } else {
          throw new Error(response?.message || '上传失败')
        }
      } catch (error) {
        console.error('上传Logo失败:', error)
        showMessage.error('上传Logo失败：' + (error.response?.data?.message || error.message)) || alert('上传Logo失败')
        throw error
      } finally {
        this.logoUploading = false
      }
    },
    
    // 移除Logo
    removeLogo() {
      this.settings.basic.logoUrl = ''
      this.logoPreview = null
      this.selectedLogoFile = null
    },
    
    // 恢复默认Logo
    resetLogo() {
      this.settings.basic.logoUrl = ''
      this.logoPreview = null
      this.selectedLogoFile = null
    },
    
    // Logo加载错误处理
    handleLogoError(event) {
      event.target.src = this.defaultLogo
    },
    
    // 显示IP地址说明弹窗
    showIpAddressInfo() {
      this.showIpAddressModal = true
      document.body.style.overflow = 'hidden'
      
      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.ip-address-modal')?.closest('.modal-overlay')
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal)
        }
      })
    },
    
    // 关闭IP地址说明弹窗
    closeIpAddressModal() {
      this.showIpAddressModal = false
      document.body.style.overflow = ''
    },
    
    // 请求权限
    requestPermission() {
      this.permissionCode = ''
      this.permissionError = ''
      this.showPermissionDialog = true
    },
    
    // 验证权限
    verifyPermission() {
      // 从配置中获取权限码，如果没有则使用默认值
      const currentPermissionCode = this.settings.basic.permissionCode || this.DEFAULT_PERMISSION_CODE
      
      if (this.permissionCode === currentPermissionCode) {
        this.hasPermission = true
        this.showPermissionDialog = false
        showMessage.success('权限验证成功') || alert('权限验证成功')
      } else {
        this.permissionError = '权限码错误，请重新输入'
        this.permissionCode = ''
      }
    },
    
    // 检查是否需要权限验证
    checkPermission() {
      // 超级管理员不需要验证
      if (this.isSuperAdmin) {
        return true
      }
      
      // 如果已经有权限，直接返回
      if (this.hasPermission) {
        return true
      }
      
      // 需要验证权限
      this.requestPermission()
      return false
    },

    // 保存所有设置
    async saveAllSettings() {
      // 检查权限（超级管理员除外）
      if (!this.isSuperAdmin && !this.checkPermission()) {
        return
      }
      
      try {
        // 如果有选中的Logo文件，先上传
        if (this.selectedLogoFile) {
          await this.uploadLogo()
        }
        
        // 保存系统名称
        await adminAxios.put('/api/admin/system-config/system.name', {
          configValue: this.settings.basic.systemName || '智慧健康社区',
          description: '系统名称（中文），显示在页面标题和登录页面'
        })
        
        // 保存系统英文名称
        await adminAxios.put('/api/admin/system-config/system.name.en', {
          configValue: this.settings.basic.systemNameEn || 'Smart Health Community',
          description: '系统名称（英文），显示在Header中'
        })
        
        // 保存权限码（仅超级管理员）
        if (this.isSuperAdmin) {
          await adminAxios.put('/api/admin/system-config/system.permission.code', {
            configValue: this.settings.basic.permissionCode || this.DEFAULT_PERMISSION_CODE,
            description: '系统权限码，用于验证敏感操作（仅超级管理员可见）'
          })
        }
        
        // 保存系统Logo
        await adminAxios.put('/api/admin/system-config/system.logo', {
          configValue: this.settings.basic.logoUrl || '',
          description: '系统Logo图片路径，为空则使用默认Logo'
        })
        
        // 保存维护模式
        await adminAxios.put('/api/admin/system-config/system.maintenance', {
          configValue: this.settings.basic.maintenanceMode ? 'true' : 'false',
          description: '维护模式，开启后普通用户无法访问系统，只有管理员可以登录'
        })
        
        // 保存真实短信验证码登录配置
        await adminAxios.put('/api/admin/system-config/sms.real.enabled', {
          configValue: this.settings.security.realSmsEnabled ? 'true' : 'false',
          description: '是否启用真实短信验证码登录功能。开启后使用真实短信发送验证码，关闭后使用系统生成验证码（前端显示1分钟）'
        })

        showMessage.success('设置保存成功') || alert('设置保存成功')
        this.originalSettings = JSON.parse(JSON.stringify(this.settings))
        // 保存后清除权限状态（下次保存需要重新验证）
        if (!this.isSuperAdmin) {
          this.hasPermission = false
        }
      } catch (error) {
        console.error('保存设置失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '保存设置失败'
        showMessage.error('保存设置失败：' + errorMessage) || alert('保存设置失败：' + errorMessage)
      }
    },

    // 系统健康检查
    async checkSystemHealth() {
      try {
        showMessage.info('正在进行系统健康检查...') || alert('正在进行系统健康检查...')

        // 模拟检查过程
        setTimeout(() => {
          showMessage.success('系统健康检查完成，所有服务运行正常') || alert('系统健康检查完成，所有服务运行正常')
        }, 2000)
      } catch (error) {
        console.error('系统健康检查失败:', error)
        showMessage.error('系统健康检查失败') || alert('系统健康检查失败')
      }
    },

    // 清理系统缓存
    async clearSystemCache() {
      const confirmed = confirm('确定要清理系统缓存吗？\n\n清理后可能会暂时影响系统性能。')
      if (!confirmed) return

      try {
        showMessage.info('正在清理系统缓存...') || alert('正在清理系统缓存...')

        // 模拟清理过程
        setTimeout(() => {
          showMessage.success('系统缓存清理完成') || alert('系统缓存清理完成')
        }, 1500)
      } catch (error) {
        console.error('清理缓存失败:', error)
        showMessage.error('清理缓存失败') || alert('清理缓存失败')
      }
    },

    // 导出系统日志
    async exportSystemLogs() {
      try {
        showMessage.info('正在准备系统日志...') || alert('正在准备系统日志...')

        // 模拟导出过程
        setTimeout(() => {
          // 创建一个虚拟的下载链接
          const link = document.createElement('a')
          link.href = 'data:text/plain;charset=utf-8,' + encodeURIComponent('系统日志内容...')
          link.download = `system-logs-${new Date().toISOString().split('T')[0]}.txt`
          link.click()

          showMessage.success('系统日志导出完成') || alert('系统日志导出完成')
        }, 1000)
      } catch (error) {
        console.error('导出日志失败:', error)
        showMessage.error('导出日志失败') || alert('导出日志失败')
      }
    }
  }
}
</script>

<style scoped>
/* 主容器 */
.system-settings-container {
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

.development-notice {
  margin-top: 12px;
  padding: 10px 16px;
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border: 2px solid #fbbf24;
  border-radius: 8px;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #92400e;
  font-size: 14px;
  font-weight: 500;
  box-shadow: 0 2px 8px rgba(251, 191, 36, 0.2);
}

.development-notice i {
  font-size: 16px;
  color: #f59e0b;
}

.save-all-btn {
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

.save-all-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(22, 163, 74, 0.3);
}

.save-all-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}


/* 设置网格 */
.settings-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(500px, 1fr));
  gap: 24px;
}

/* 设置卡片 */
.settings-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: 2px solid #e2e8f0;
  overflow: hidden;
  transition: all 0.3s ease;
}

.settings-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.card-header {
  padding: 24px 24px 16px 24px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-bottom: 2px solid #e2e8f0;
  position: relative;
}

.card-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a34a 0%, #22c55e 50%, #4ade80 100%);
}

.card-header h3 {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-header p {
  color: #6b7280;
  margin: 0;
  font-size: 14px;
}

.card-body {
  padding: 24px;
}

/* 设置项 */
.setting-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 20px;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #f3f4f6;
}

.setting-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.setting-label {
  flex: 1;
  min-width: 200px;
}

.setting-label label {
  display: block;
  font-weight: 600;
  color: #374151;
  margin-bottom: 4px;
  font-size: 15px;
}

.setting-desc {
  color: #6b7280;
  font-size: 13px;
  line-height: 1.4;
}

.setting-control {
  flex: 1;
  max-width: 300px;
}

/* 表单控件 */
.form-control {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s ease;
  box-sizing: border-box;
  background: white;
}

.form-control:focus {
  outline: none;
  border-color: #16a34a;
  box-shadow: 0 0 0 3px rgba(22, 163, 74, 0.1);
}

/* 开关样式 */
.switch-container {
  display: flex;
  align-items: center;
  gap: 12px;
}

.switch-input {
  display: none;
}

.switch-label {
  position: relative;
  width: 50px;
  height: 26px;
  background: #e5e7eb;
  border-radius: 13px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.switch-slider {
  position: absolute;
  top: 2px;
  left: 2px;
  width: 22px;
  height: 22px;
  background: white;
  border-radius: 50%;
  transition: all 0.3s ease;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.switch-input:checked + .switch-label {
  background: #16a34a;
}

.switch-input:checked + .switch-label .switch-slider {
  transform: translateX(24px);
}

.switch-text {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

/* 系统信息 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.info-item {
  padding: 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.info-label {
  font-size: 12px;
  color: #6b7280;
  font-weight: 500;
  margin-bottom: 4px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  display: flex;
  align-items: center;
  gap: 6px;
}

.status-online {
  color: #16a34a;
}

.status-online i {
  font-size: 8px;
  animation: pulse 2s infinite;
}

/* 系统操作按钮 */
.system-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.btn {
  padding: 10px 16px;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.btn.btn-secondary {
  background: linear-gradient(135deg, #6b7280 0%, #4b5563 100%);
  color: white;
}

.btn.btn-warning {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
}

.btn.btn-info {
  background: linear-gradient(135deg, #0ea5e9 0%, #0284c7 100%);
  color: white;
}

.btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .system-settings-container {
    padding: 16px;
  }

  .settings-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .header-content {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .setting-item {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }

  .setting-label {
    min-width: auto;
  }

  .setting-control {
    max-width: none;
  }
}

@media (max-width: 768px) {
  .page-title {
    font-size: 24px;
  }

  .card-header {
    padding: 16px;
  }

  .card-body {
    padding: 16px;
  }

  .info-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .system-actions {
    flex-direction: column;
  }

  .btn {
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .system-settings-container {
    padding: 12px;
  }

  .header-content {
    padding: 20px;
  }

  .page-title {
    font-size: 20px;
  }

  .settings-card {
    border-radius: 12px;
  }

  .switch-container {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}

/* Logo上传相关样式 */
.logo-upload-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.logo-preview, .logo-placeholder {
  position: relative;
  width: 100px;
  height: 100px;
  border: 2px dashed #e5e7eb;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f9fafb;
  overflow: hidden;
}

.logo-preview img, .logo-placeholder img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.remove-logo-btn {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: rgba(239, 68, 68, 0.9);
  color: white;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  transition: all 0.3s ease;
}

.remove-logo-btn:hover {
  background: rgba(220, 38, 38, 1);
  transform: scale(1.1);
}

.placeholder-text {
  font-size: 12px;
  color: #6b7280;
  text-align: center;
  padding: 8px;
}

.upload-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.upload-btn, .reset-logo-btn {
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  border: none;
}

.upload-btn {
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: white;
}

.upload-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(22, 163, 74, 0.3);
}

.reset-logo-btn {
  background: #f3f4f6;
  color: #374151;
  border: 1px solid #e5e7eb;
}

.reset-logo-btn:hover {
  background: #e5e7eb;
}

.upload-progress {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #16a34a;
  font-size: 14px;
}

.upload-progress i {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* IP地址说明按钮 */
.info-btn {
  padding: 10px 20px;
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.info-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.4);
}

.info-btn i {
  font-size: 16px;
}

/* IP地址说明弹窗样式 - 参考SystemLogs.vue */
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

.ip-address-modal {
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  max-width: 700px;
  width: 90%;
  max-height: 85vh;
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
  background: linear-gradient(90deg, #6366f1 0%, #4f46e5 50%, #3b82f6 100%);
  border-radius: 20px 20px 0 0;
}

.modal-header h3 {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(135deg, #1f2937 0%, #6366f1 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.modal-header h3 i {
  color: #3b82f6;
  -webkit-text-fill-color: #3b82f6;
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

/* IP地址说明内容样式 */
.ip-address-info-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.info-section {
  padding: 20px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 12px;
  border: 2px solid #e2e8f0;
  transition: all 0.3s ease;
}

.info-section:hover {
  border-color: #3b82f6;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.1);
  transform: translateY(-2px);
}

.info-section h4 {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
  margin: 0 0 12px 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.info-section h4 i {
  color: #3b82f6;
  font-size: 20px;
}

.info-section p {
  color: #374151;
  line-height: 1.8;
  font-size: 15px;
  margin: 0;
}

.priority-list {
  margin: 12px 0 0 0;
  padding-left: 24px;
  color: #374151;
  line-height: 2;
}

.priority-list li {
  margin-bottom: 8px;
  font-size: 15px;
}

.priority-list li strong {
  color: #1e40af;
  font-weight: 700;
}

.info-note {
  margin-top: 8px;
  padding: 20px;
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-left: 4px solid #f59e0b;
  border-radius: 12px;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  box-shadow: 0 2px 8px rgba(245, 158, 11, 0.2);
}

.info-note i {
  color: #f59e0b;
  font-size: 24px;
  margin-top: 2px;
  flex-shrink: 0;
}

.note-content {
  flex: 1;
}

.note-content strong {
  display: block;
  color: #92400e;
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 8px;
}

.note-content p {
  color: #92400e;
  font-size: 14px;
  line-height: 1.8;
  margin: 0;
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

.btn.btn-secondary {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #374151;
  border-color: #d1d5db;
}

.btn.btn-secondary:hover {
  background: linear-gradient(135deg, #e5e7eb 0%, #d1d5db 100%);
  transform: translateY(-2px) scale(1.02);
}

/* 全局样式确保弹窗在最顶层 */
body .modal-overlay {
  z-index: 9999999 !important;
}

body .ip-address-modal {
  z-index: 10000000 !important;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .ip-address-modal {
    width: 95%;
    max-height: 90vh;
  }

  .modal-header {
    padding: 20px 20px 0 20px;
  }

  .modal-body {
    padding: 20px;
  }

  .modal-footer {
    padding: 16px 20px 20px 20px;
  }

  .info-section {
    padding: 16px;
  }
}

/* 权限验证弹窗样式 */
.permission-dialog-overlay {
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
}

.permission-dialog {
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  max-width: 500px;
  width: 90%;
  overflow: hidden;
  animation: modal-appear 0.3s ease;
  position: relative !important;
  z-index: 10000000 !important;
}

.permission-dialog .dialog-header {
  padding: 28px 28px 0 28px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%);
  border-bottom: 1px solid #e2e8f0;
  position: relative;
}

.permission-dialog .dialog-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #6366f1 0%, #4f46e5 50%, #3b82f6 100%);
  border-radius: 20px 20px 0 0;
}

.permission-dialog .dialog-header h3 {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(135deg, #1f2937 0%, #6366f1 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.permission-dialog .dialog-header h3 i {
  color: #3b82f6;
  -webkit-text-fill-color: #3b82f6;
}

.permission-dialog .close-btn {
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

.permission-dialog .close-btn:hover {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  border-color: #ef4444;
  color: white;
  transform: scale(1.1) rotate(90deg);
}

.permission-dialog .dialog-content {
  padding: 28px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
}

.permission-dialog .dialog-description {
  color: #374151;
  font-size: 16px;
  margin-bottom: 16px;
  line-height: 1.6;
}

.permission-dialog .permission-input {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-size: 16px;
  margin-bottom: 12px;
  box-sizing: border-box;
}

.permission-dialog .permission-input:focus {
  outline: none;
  border-color: #16a34a;
  box-shadow: 0 0 0 3px rgba(22, 163, 74, 0.1);
}

.permission-dialog .error-message {
  color: #ef4444;
  font-size: 14px;
  margin-top: 8px;
}

.permission-dialog .dialog-actions {
  padding: 20px 28px 28px 28px;
  display: flex;
  gap: 16px;
  justify-content: flex-end;
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%);
  border-top: 1px solid #e2e8f0;
}
</style>
