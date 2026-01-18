<template>
  <div class="admin-help-center">
    <!-- 头部欢迎区域 -->
    <div class="help-header">
      <div class="welcome-section">
        <h1 class="welcome-title">
          <i class="fas fa-hands-helping"></i>
          管理系统使用指南
        </h1>
        <p class="welcome-subtitle">快速了解健康社区管理系统的功能和操作流程</p>
      </div>
    </div>

    <!-- 主要内容 -->
    <div class="help-content">
      <!-- 快速开始 -->
      <div class="section quick-start">
        <h2 class="section-title">
          <i class="fas fa-rocket"></i>
          快速开始（高频入口）
        </h2>
        <div class="quick-cards">
          <div class="quick-card" @click="navigateTo('/admin/data-analytics')">
            <div class="card-icon analytics">
              <svg width="24" height="24" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
                <rect x="6" y="6" width="36" height="36" rx="3" ry="3" fill="none" stroke="currentColor" stroke-width="4" stroke-linejoin="round"/>
                <path d="M14 34L20 28L26 32L34 20" stroke="currentColor" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/>
                <circle cx="14" cy="34" r="2" fill="currentColor"/>
                <circle cx="20" cy="28" r="2" fill="currentColor"/>
                <circle cx="26" cy="32" r="2" fill="currentColor"/>
                <circle cx="34" cy="20" r="2" fill="currentColor"/>
              </svg>
            </div>
            <h3>数据概览</h3>
            <p>查看平台整体运营数据和关键指标</p>
            <span class="card-arrow">→</span>
          </div>

          <div class="quick-card" @click="navigateTo('/admin/user-management')">
            <div class="card-icon users">
              <i class="fas fa-users"></i>
            </div>
            <h3>用户管理</h3>
            <p>管理平台用户信息和权限设置</p>
            <span class="card-arrow">→</span>
          </div>

          <div class="quick-card" @click="navigateTo('/admin/health-science')">
            <div class="card-icon content">
              <i class="fas fa-seedling"></i>
            </div>
            <h3>健康科普管理</h3>
            <p>维护健康科普卡片与视频内容</p>
            <span class="card-arrow">→</span>
          </div>
        </div>
      </div>

      <!-- 功能模块介绍 -->
      <div class="section modules-guide">
        <h2 class="section-title">
          <i class="fas fa-th-large"></i>
          功能模块与职责
        </h2>
        <div class="modules-grid">
          <!-- 数据分析模块 -->
          <div class="module-card">
            <div class="module-header">
              <div class="module-icon analytics">
                <i class="fas fa-chart-line"></i>
              </div>
              <h3>数据分析中心</h3>
            </div>
            <div class="module-content">
              <p class="module-desc">实时监控平台指标，辅助运营决策</p>
              <ul class="feature-list">
                <li><i class="fas fa-check"></i> 核心业务指标监控</li>
                <li><i class="fas fa-check"></i> 用户活跃度分析</li>
                <li><i class="fas fa-check"></i> 内容质量统计</li>
                <li><i class="fas fa-check"></i> AI智能分析报告</li>
              </ul>
              <button class="module-btn" @click="navigateTo('/admin/data-analytics')">
                <i class="fas fa-external-link-alt"></i>
                进入模块
              </button>
            </div>
          </div>

          <!-- 用户管理模块 -->
          <div class="module-card">
            <div class="module-header">
              <div class="module-icon users">
                <i class="fas fa-user-cog"></i>
              </div>
              <h3>用户管理中心</h3>
            </div>
            <div class="module-content">
              <p class="module-desc">账户、资料、状态、权限一站式管理</p>
              <ul class="feature-list">
                <li><i class="fas fa-check"></i> 用户信息查看编辑</li>
                <li><i class="fas fa-check"></i> 用户状态管理</li>
                <li><i class="fas fa-check"></i> 权限分配设置</li>
                <li><i class="fas fa-check"></i> 用户行为分析</li>
              </ul>
              <button class="module-btn" @click="navigateTo('/admin/user-management')">
                <i class="fas fa-external-link-alt"></i>
                进入模块
              </button>
            </div>
          </div>

          <!-- 内容管理模块 -->
          <div class="module-card">
            <div class="module-header">
              <div class="module-icon content">
                <i class="fas fa-shield-alt"></i>
              </div>
              <h3>系统日志与审核</h3>
            </div>
            <div class="module-content">
              <p class="module-desc">平台安全与行为审计，问题定位与追踪</p>
              <ul class="feature-list">
                <li><i class="fas fa-check"></i> 管理员行为日志</li>
                <li><i class="fas fa-check"></i> 系统运行告警</li>
                <li><i class="fas fa-check"></i> 审核历史记录</li>
                <li><i class="fas fa-check"></i> 违规操作留痕</li>
              </ul>
              <button class="module-btn" @click="navigateTo('/admin/system-logs')">
                <i class="fas fa-external-link-alt"></i>
                进入模块
              </button>
            </div>
          </div>

          <!-- 系统管理模块 -->
          <div class="module-card">
            <div class="module-header">
              <div class="module-icon system">
                <i class="fas fa-cogs"></i>
              </div>
              <h3>系统管理中心</h3>
            </div>
            <div class="module-content">
              <p class="module-desc">管理系统设置和管理员权限配置</p>
              <ul class="feature-list">
                <li><i class="fas fa-check"></i> 管理员账户管理</li>
                <li><i class="fas fa-check"></i> 权限角色配置</li>
                <li><i class="fas fa-check"></i> 人脸识别设置</li>
                <li><i class="fas fa-check"></i> 系统安全配置</li>
              </ul>
              <button class="module-btn" @click="navigateTo('/admin/admin-management')">
                <i class="fas fa-external-link-alt"></i>
                进入模块
              </button>
            </div>
          </div>

          <!-- 消息管理模块 -->
          <div class="module-card">
            <div class="module-header">
              <div class="module-icon system">
                <i class="fas fa-bell"></i>
              </div>
              <h3>消息管理中心</h3>
            </div>
            <div class="module-content">
              <p class="module-desc">管理系统通知、消息清理和配置</p>
              <ul class="feature-list">
                <li><i class="fas fa-check"></i> 发送系统通知给用户</li>
                <li><i class="fas fa-check"></i> 消息清理配置与管理</li>
                <li><i class="fas fa-check"></i> 消息统计与监控</li>
                <li><i class="fas fa-check"></i> 用户消息管理</li>
              </ul>
              <button class="module-btn" @click="navigateTo('/admin/message-management')">
                <i class="fas fa-external-link-alt"></i>
                进入模块
              </button>
            </div>
          </div>

          <!-- AI 助手模块 -->
          <div class="module-card">
            <div class="module-header">
              <div class="module-icon system">
                <i class="fas fa-robot"></i>
              </div>
              <h3>AI 助手配置</h3>
            </div>
            <div class="module-content">
              <p class="module-desc">管理AI问答、模型参数与热点问答</p>
              <ul class="feature-list">
                <li><i class="fas fa-check"></i> 系统提示词与温度参数</li>
                <li><i class="fas fa-check"></i> 最大Tokens与模型选择</li>
                <li><i class="fas fa-check"></i> 热门问题维护与统计</li>
              </ul>
              <button class="module-btn" @click="navigateTo('/admin/ai')">
                <i class="fas fa-external-link-alt"></i>
                进入模块
              </button>
            </div>
          </div>

          <!-- 文章管理模块 -->
          <div class="module-card">
            <div class="module-header">
              <div class="module-icon content">
                <i class="fas fa-newspaper"></i>
              </div>
              <h3>文章管理中心</h3>
            </div>
            <div class="module-content">
              <p class="module-desc">审核文章与评论，管理分类与内容质量</p>
              <ul class="feature-list">
                <li><i class="fas fa-check"></i> 文章审核与下架</li>
                <li><i class="fas fa-check"></i> 评论监控与处理</li>
                <li><i class="fas fa-check"></i> 分类维护与归档</li>
              </ul>
              <button class="module-btn" @click="navigateTo('/admin/article-manage')">
                <i class="fas fa-external-link-alt"></i>
                进入模块
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- 常见操作流程 -->
      <div class="section workflows">
        <h2 class="section-title">
          <i class="fas fa-route"></i>
          常见操作流程
        </h2>
        <div class="workflow-cards">
          <div class="workflow-card">
            <div class="workflow-header">
              <i class="fas fa-user-plus"></i>
              <h3>新用户管理流程</h3>
            </div>
            <div class="workflow-steps">
              <div class="step">
                <span class="step-number">1</span>
                <span class="step-text">在用户管理中查看新注册用户</span>
              </div>
              <div class="step">
                <span class="step-number">2</span>
                <span class="step-text">审核用户信息和资料完整性</span>
              </div>
              <div class="step">
                <span class="step-number">3</span>
                <span class="step-text">设置用户权限和状态</span>
              </div>
              <div class="step">
                <span class="step-number">4</span>
                <span class="step-text">监控用户活跃度和行为</span>
              </div>
            </div>
          </div>

          <div class="workflow-card">
            <div class="workflow-header">
              <i class="fas fa-file-check"></i>
              <h3>内容审核流程</h3>
            </div>
            <div class="workflow-steps">
              <div class="step">
                <span class="step-number">1</span>
                <span class="step-text">查看待审核的文章和评论</span>
              </div>
              <div class="step">
                <span class="step-number">2</span>
                <span class="step-text">检查内容是否符合社区规范</span>
              </div>
              <div class="step">
                <span class="step-number">3</span>
                <span class="step-text">通过或拒绝内容发布</span>
              </div>
              <div class="step">
                <span class="step-number">4</span>
                <span class="step-text">对违规内容进行处理</span>
              </div>
            </div>
          </div>

          <div class="workflow-card">
            <div class="workflow-header">
              <i class="fas fa-chart-bar"></i>
              <h3>数据分析流程</h3>
            </div>
            <div class="workflow-steps">
              <div class="step">
                <span class="step-number">1</span>
                <span class="step-text">查看数据分析仪表板</span>
              </div>
              <div class="step">
                <span class="step-number">2</span>
                <span class="step-text">分析关键业务指标趋势</span>
              </div>
              <div class="step">
                <span class="step-number">3</span>
                <span class="step-text">生成智能分析报告</span>
              </div>
              <div class="step">
                <span class="step-number">4</span>
                <span class="step-text">制定运营优化策略</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 快捷操作 -->
      <div class="section shortcuts">
        <h2 class="section-title">
          <i class="fas fa-bolt"></i>
          快捷操作
        </h2>
        <div class="shortcuts-grid">
          <div class="shortcut-item" @click="navigateTo('/admin/data-analytics')">
            <i class="fas fa-tachometer-alt"></i>
            <span>查看今日数据</span>
          </div>
          <div class="shortcut-item" @click="navigateTo('/admin/user-management')">
            <i class="fas fa-user-check"></i>
            <span>审核新用户</span>
          </div>
          <div class="shortcut-item" @click="navigateTo('/admin/content-management')">
            <i class="fas fa-clipboard-check"></i>
            <span>审核待发布内容</span>
          </div>
          <div class="shortcut-item" @click="navigateTo('/admin/admin-management')">
            <i class="fas fa-user-shield"></i>
            <span>管理员设置</span>
          </div>
          <div class="shortcut-item" @click="navigateTo('/admin/ai')">
            <i class="fas fa-robot"></i>
            <span>AI助手</span>
          </div>
          <div class="shortcut-item" @click="navigateTo('/admin/article-manage')">
            <i class="fas fa-newspaper"></i>
            <span>文章管理</span>
          </div>
          <div class="shortcut-item" @click="showContactInfo">
            <i class="fas fa-headset"></i>
            <span>技术支持</span>
          </div>
          <div class="shortcut-item" @click="showSystemInfo">
            <i class="fas fa-info-circle"></i>
            <span>系统信息</span>
          </div>
        </div>
      </div>

      <!-- 系统信息 -->
      <div class="section system-info">
        <h2 class="section-title">
          <i class="fas fa-server"></i>
          系统信息
        </h2>
        <div class="info-grid">
          <div class="info-item">
            <div class="info-label">系统版本</div>
            <div class="info-value">v1.0.0</div>
          </div>
          <div class="info-item">
            <div class="info-label">最后更新</div>
            <div class="info-value">2025-08-19</div>
          </div>
          <div class="info-item">
            <div class="info-label">开发团队</div>
            <div class="info-value">健康社区开发组</div>
          </div>
          <div class="info-item">
            <div class="info-label">技术支持</div>
            <div class="info-value">support@health.com</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

// 定义emit事件
const emit = defineEmits(['close'])

// 导航到指定页面
const navigateTo = (path) => {
  // 在弹窗环境中，关闭弹窗并跳转
  emit('close')
  setTimeout(() => {
    router.push(path)
  }, 300) // 延迟跳转，让弹窗关闭动画完成
}

// 显示联系信息
const showContactInfo = () => {
  alert('技术支持联系方式：\n邮箱：support@health.com\n电话：400-123-4567')
}

// 显示系统信息
const showSystemInfo = () => {
  const info = `
系统名称：健康社区管理系统
版本号：v1.0.0
开发语言：Vue.js + Spring Boot
数据库：MySQL
部署环境：Docker
最后更新：2025-08-19
  `
  alert(info)
}
</script>

<style scoped>
.admin-help-center {
  height: 100%;
  background: linear-gradient(135deg, #f8fffe 0%, #ecf7ec 50%, #e6f4ec 100%);
  padding: 20px;
  overflow-y: auto;
}

/* 头部区域 */
.help-header {
  margin-bottom: 24px;
}

.welcome-section {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 16px;
  padding: 24px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  text-align: center;
  position: relative;
  overflow: hidden;
}

.welcome-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a34a 0%, #22c55e 50%, #4ade80 100%);
}

.welcome-title {
  font-size: 28px;
  font-weight: 800;
  background: linear-gradient(135deg, #14532d 0%, #166534 50%, #0d9488 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.welcome-title i {
  color: #16a34a;
  font-size: 24px;
}

.welcome-subtitle {
  font-size: 18px;
  color: #16a34a;
  margin: 0;
  font-weight: 500;
  font-style: italic;
}

/* 内容区域 */
.help-content {
  max-width: 1200px;
  margin: 0 auto;
}

.section {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06);
  position: relative;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a34a 0%, #22c55e 100%);
}

.section:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 35px rgba(0, 0, 0, 0.12);
  border-color: #cbd5e1;
}

.section-title {
  font-size: 24px;
  font-weight: 800;
  background: linear-gradient(135deg, #14532d 0%, #166534 50%, #0f766e 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  margin-bottom: 28px;
  display: flex;
  align-items: center;
  gap: 12px;
  border-bottom: 2px solid #e2e8f0;
  padding-bottom: 16px;
}

.section-title i {
  color: #16a34a;
  font-size: 22px;
}

/* 快速开始卡片 */
.quick-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 24px;
}

.quick-card {
  background: linear-gradient(135deg, #ffffff 0%, #fafafa 100%);
  border: 2px solid #e5e7eb;
  border-radius: 20px;
  padding: 28px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  position: relative;
  overflow: hidden;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.quick-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #3b82f6 0%, #6366f1 100%);
  transition: all 0.3s ease;
}

.quick-card:hover {
  transform: translateY(-8px);
  border-color: #cbd5e1;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.15);
}

.quick-card:hover::before {
  background: linear-gradient(90deg, #1d4ed8 0%, #3b82f6 100%);
}

.card-icon {
  width: 68px;
  height: 68px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  color: white;
  margin-bottom: 18px;
  transition: all 0.3s ease;
}

.card-icon.analytics { background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%); }

.card-icon.users { background: linear-gradient(135deg, #16a34a 0%, #059669 100%); }

.card-icon.content { background: linear-gradient(135deg, #0ea5a5 0%, #0d9488 100%); }

.quick-card:hover .card-icon {
  transform: scale(1.1) rotate(5deg);
}

.quick-card h3 {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 10px;
}

.quick-card p {
  color: #64748b;
  margin-bottom: 16px;
  line-height: 1.6;
  font-weight: 500;
}

.card-arrow {
  position: absolute;
  top: 24px;
  right: 24px;
  font-size: 20px;
  color: #94a3b8;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-weight: 700;
}

.quick-card:hover .card-arrow {
  color: #16a34a;
  transform: translateX(6px) scale(1.2);
}

/* 功能模块网格 */
.modules-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 28px;
}

.module-card {
  background: linear-gradient(135deg, #ffffff 0%, #fafafa 100%);
  border: 2px solid #e5e7eb;
  border-radius: 20px;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.module-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a34a 0%, #22c55e 100%);
}

.module-card:hover {
  transform: translateY(-8px);
  border-color: #cbd5e1;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.15);
}

.module-header {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  padding: 26px;
  display: flex;
  align-items: center;
  gap: 18px;
  border-bottom: 2px solid #e2e8f0;
}

.module-icon {
  width: 58px;
  height: 58px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: white;
  transition: all 0.3s ease;
}

.module-icon.analytics { background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%); }

.module-icon.users { background: linear-gradient(135deg, #16a34a 0%, #059669 100%); }

.module-icon.content { background: linear-gradient(135deg, #0ea5a5 0%, #0d9488 100%); }

.module-icon.system { background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%); }

.module-card:hover .module-icon {
  transform: scale(1.1) rotate(5deg);
}

.module-header h3 {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.module-content {
  padding: 26px;
}

.module-desc {
  color: #64748b;
  margin-bottom: 18px;
  line-height: 1.7;
  font-weight: 500;
}

.feature-list {
  list-style: none;
  padding: 0;
  margin-bottom: 22px;
}

.feature-list li {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 8px 0;
  color: #475569;
  font-size: 15px;
  font-weight: 500;
}

.feature-list i {
  color: white;
  font-size: 12px;
  width: 18px;
  height: 18px;
  background: rgba(16, 163, 74, 0.85);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.module-btn {
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: white;
  border: none;
  border-radius: 14px;
  padding: 14px 28px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  align-items: center;
  gap: 10px;
  position: relative;
  overflow: hidden;
}

.module-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.6s ease;
}

.module-btn:hover {
  transform: translateY(-2px) scale(1.05);
  box-shadow: 0 8px 25px rgba(16, 163, 74, 0.4);
  background: linear-gradient(135deg, #0f766e 0%, #16a34a 100%);
}

.module-btn:hover::before {
  left: 100%;
}

/* 工作流程卡片 */
.workflow-cards {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 28px;
}

.workflow-card {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border: 2px solid #e5e7eb;
  border-radius: 20px;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.workflow-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a34a 0%, #22c55e 100%);
}

.workflow-card:hover {
  transform: translateY(-8px);
  border-color: #cbd5e1;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.15);
}

.workflow-header {
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: white;
  padding: 26px;
  display: flex;
  align-items: center;
  gap: 14px;
}

.workflow-header i {
  font-size: 22px;
}

.workflow-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
}

.workflow-steps {
  padding: 26px;
}

.step {
  display: flex;
  align-items: center;
  gap: 18px;
  padding: 14px 0;
  border-bottom: 1px solid #e2e8f0;
}

.step:last-child {
  border-bottom: none;
}

.step-number {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #8b5cf6 0%, #a855f7 100%);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 16px;
}

.step-text {
  color: #475569;
  font-size: 15px;
  font-weight: 500;
  line-height: 1.5;
}

/* 快捷操作网格 */
.shortcuts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
}

.shortcut-item {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border: 2px solid #e5e7eb;
  border-radius: 18px;
  padding: 26px;
  text-align: center;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  position: relative;
  overflow: hidden;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.shortcut-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a34a 0%, #059669 100%);
}

.shortcut-item:hover {
  border-color: #cbd5e1;
  transform: translateY(-8px);
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.15);
}

.shortcut-item i {
  font-size: 26px;
  color: white;
  padding: 14px;
  background: linear-gradient(135deg, #16a34a 0%, #059669 100%);
  border-radius: 14px;
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.shortcut-item:hover i {
  transform: scale(1.1) rotate(5deg);
}

.shortcut-item span {
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
}

/* 系统信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 24px;
}

.info-item {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border: 2px solid #e5e7eb;
  border-radius: 18px;
  padding: 26px;
  text-align: center;
  transition: all 0.4s ease;
  position: relative;
  overflow: hidden;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.info-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #16a34a 0%, #22c55e 100%);
}

.info-item:hover {
  transform: translateY(-6px);
  border-color: #cbd5e1;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.12);
}

.info-label {
  font-size: 15px;
  color: #16a34a;
  margin-bottom: 10px;
  font-weight: 600;
}

.info-value {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
  font-family: 'Courier New', monospace;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-help-center {
    padding: 16px;
  }

  .welcome-section {
    padding: 24px;
  }

  .welcome-title {
    font-size: 28px;
    flex-direction: column;
    gap: 10px;
  }

  .welcome-title i {
    font-size: 24px;
  }

  .welcome-subtitle {
    font-size: 16px;
  }

  .section {
    padding: 24px;
    margin-bottom: 24px;
  }

  .section-title {
    font-size: 20px;
  }

  .quick-cards,
  .modules-grid,
  .workflow-cards {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .shortcuts-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }

  .info-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .card-icon {
    width: 60px;
    height: 60px;
    font-size: 22px;
  }

  .module-icon {
    width: 52px;
    height: 52px;
    font-size: 20px;
  }

  .shortcut-item {
    padding: 20px;
  }

  .shortcut-item i {
    width: 44px;
    height: 44px;
    font-size: 20px;
  }
}
</style>
