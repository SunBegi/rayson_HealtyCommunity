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
        </div>
        <div class="header-actions">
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
              <label>系统名称</label>
              <span class="setting-desc">显示在页面标题和登录页面的系统名称</span>
            </div>
            <div class="setting-control">
              <input v-model="settings.basic.systemName" type="text" class="form-control" placeholder="智慧健康社区">
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>系统描述</label>
              <span class="setting-desc">系统的简短描述信息</span>
            </div>
            <div class="setting-control">
              <textarea v-model="settings.basic.systemDesc" class="form-control" rows="3" placeholder="一个专注于健康管理的社区平台"></textarea>
            </div>
          </div>
          
          <div class="setting-item">
            <div class="setting-label">
              <label>系统Logo URL</label>
              <span class="setting-desc">系统Logo图片地址</span>
            </div>
            <div class="setting-control">
              <input v-model="settings.basic.logoUrl" type="url" class="form-control" placeholder="https://example.com/logo.png">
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
  </div>
</template>

<script>

import adminAxios from "@/utils/adminAxios.js";
export default {
  name: 'SystemSettings',
  data() {
    return {
      // 设置数据
      settings: {
        basic: {
          systemName: '智慧健康社区',
          systemDesc: '一个专注于健康管理的社区平台',
          logoUrl: '',
          maintenanceMode: false
        },
        security: {
          minPasswordLength: 8,
          maxLoginAttempts: 5,
          lockoutDuration: 30,
          forceHttps: false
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
    }
  },
  
  mounted() {
    this.loadSettings()
  },
  
  methods: {
    // 加载设置
    async loadSettings() {
      try {
        // 这里应该从后端加载设置
        // const response = await adminAxios.get('/api/admin/settings')
        // if (response.data && response.data.success) {
        //   this.settings = response.data.data
        // }

        // 保存原始设置
        this.originalSettings = JSON.parse(JSON.stringify(this.settings))
      } catch (error) {
        console.error('加载设置失败:', error)
        this.$message?.error('加载设置失败') || alert('加载设置失败')
      }
    },

    // 保存所有设置
    async saveAllSettings() {
      try {
        // const response = await adminAxios.post('/api/admin/settings', this.settings)
        // if (response.data && response.data.success) {
        //   this.$message?.success('设置保存成功') || alert('设置保存成功')
        //   this.originalSettings = JSON.parse(JSON.stringify(this.settings))
        // }

        // 临时模拟保存成功
        this.$message?.success('设置保存成功') || alert('设置保存成功')
        this.originalSettings = JSON.parse(JSON.stringify(this.settings))
      } catch (error) {
        console.error('保存设置失败:', error)
        this.$message?.error('保存设置失败：' + error.message) || alert('保存设置失败：' + error.message)
      }
    },

    // 系统健康检查
    async checkSystemHealth() {
      try {
        this.$message?.info('正在进行系统健康检查...') || alert('正在进行系统健康检查...')

        // 模拟检查过程
        setTimeout(() => {
          this.$message?.success('系统健康检查完成，所有服务运行正常') || alert('系统健康检查完成，所有服务运行正常')
        }, 2000)
      } catch (error) {
        console.error('系统健康检查失败:', error)
        this.$message?.error('系统健康检查失败') || alert('系统健康检查失败')
      }
    },

    // 清理系统缓存
    async clearSystemCache() {
      const confirmed = confirm('确定要清理系统缓存吗？\n\n清理后可能会暂时影响系统性能。')
      if (!confirmed) return

      try {
        this.$message?.info('正在清理系统缓存...') || alert('正在清理系统缓存...')

        // 模拟清理过程
        setTimeout(() => {
          this.$message?.success('系统缓存清理完成') || alert('系统缓存清理完成')
        }, 1500)
      } catch (error) {
        console.error('清理缓存失败:', error)
        this.$message?.error('清理缓存失败') || alert('清理缓存失败')
      }
    },

    // 导出系统日志
    async exportSystemLogs() {
      try {
        this.$message?.info('正在准备系统日志...') || alert('正在准备系统日志...')

        // 模拟导出过程
        setTimeout(() => {
          // 创建一个虚拟的下载链接
          const link = document.createElement('a')
          link.href = 'data:text/plain;charset=utf-8,' + encodeURIComponent('系统日志内容...')
          link.download = `system-logs-${new Date().toISOString().split('T')[0]}.txt`
          link.click()

          this.$message?.success('系统日志导出完成') || alert('系统日志导出完成')
        }, 1000)
      } catch (error) {
        console.error('导出日志失败:', error)
        this.$message?.error('导出日志失败') || alert('导出日志失败')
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
</style>
