<template>
  <div class="admin-dashboard">
    <!-- 系统状态和欢迎区域 -->
    <section class="welcome-section">
      <!-- 系统运行状态 -->
      <div class="system-status-card">
        <div class="status-header">
          <div class="status-indicator">
            <div class="pulse-dot"></div>
            <span class="status-text">系统运行中</span>
            <span class="status-text-en">System Running</span>
          </div>
          <div class="uptime-info">
            <span class="uptime-label">运行时长</span>
            <span class="uptime-value">{{ systemUptime }}</span>
          </div>
        </div>

        <!-- 流式数据效果 -->
        <div class="data-stream">
          <div class="stream-line" v-for="n in 6" :key="n" :style="{ animationDelay: n * 0.3 + 's' }">
            <div class="stream-dot"></div>
          </div>
        </div>

        <!-- 系统性能指标 -->
        <div class="performance-metrics">
          <div class="perf-item">
            <div class="perf-icon">💾</div>
            <div class="perf-info">
              <span class="perf-label">内存使用</span>
              <div class="perf-bar">
                <div class="perf-fill" :style="{ width: memoryUsage + '%' }"></div>
              </div>
              <span class="perf-value">{{ memoryUsage }}%</span>
            </div>
          </div>

          <div class="perf-item">
            <div class="perf-icon">⚡</div>
            <div class="perf-info">
              <span class="perf-label">CPU使用</span>
              <div class="perf-bar">
                <div class="perf-fill cpu" :style="{ width: cpuUsage + '%' }"></div>
              </div>
              <span class="perf-value">{{ cpuUsage }}%</span>
            </div>
          </div>

          <div class="perf-item">
            <div class="perf-icon">🌐</div>
            <div class="perf-info">
              <span class="perf-label">网络状态</span>
              <div class="network-status">
                <div class="network-dot active"></div>
                <span class="network-text">正常</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 欢迎信息卡片 -->
      <div class="welcome-card">
        <div class="welcome-content">
          <div class="welcome-avatar">
            <img :src="adminInfo.avatar" :alt="adminInfo.nickname + '头像'" />
            <div class="avatar-glow"></div>
          </div>

          <div class="welcome-text">
            <h1 class="welcome-title">
              <span class="title-main">欢迎回来，{{ adminInfo.nickname }}</span>
              <span class="title-sub">Welcome Back, {{ adminInfo.nickname }}</span>
            </h1>
            <p class="welcome-subtitle">
              <span class="subtitle-zh">健康科普平台管理中心</span>
              <span class="subtitle-en">Health Education Platform Admin Center</span>
            </p>
            <div class="welcome-stats">
              <div class="stat-item">
                <span class="stat-number">{{ todayVisits }}</span>
                <span class="stat-label">今日访问</span>
              </div>
              <div class="stat-item">
                <span class="stat-number">{{ onlineUsers }}</span>
                <span class="stat-label">在线用户</span>
              </div>
              <div class="stat-item">
                <span class="stat-number">{{ newMessages }}</span>
                <span class="stat-label">新消息</span>
              </div>
            </div>
          </div>

          <!-- 动态粒子背景 -->
          <div class="particles-bg">
            <div class="particle" v-for="n in 20" :key="n"
                 :style="{
                   left: Math.random() * 100 + '%',
                   animationDelay: Math.random() * 3 + 's',
                   animationDuration: (3 + Math.random() * 2) + 's'
                 }">
            </div>
          </div>
        </div>

        <!-- 管理员菜单小按钮 - 一行6个 -->
        <div class="admin-menu-compact">
          <!-- 分类标题 -->
          <div class="menu-titles-row">
            <div class="menu-title-group">
              <h4 class="menu-section-title">账户管理</h4>
            </div>
            <div class="menu-title-group">
              <h4 class="menu-section-title">系统功能</h4>
            </div>
          </div>

          <!-- 按钮行 -->
          <div class="menu-buttons-row">
            <!-- 账户管理按钮 -->
            <button class="menu-btn-small profile-compact" @click="viewProfile" title="个人资料">
              <i class="fas fa-user"></i>
              <span>个人资料</span>
            </button>
            <button class="menu-btn-small settings-compact" @click="accountSettings" title="账户设置">
              <i class="fas fa-cog"></i>
              <span>账户设置</span>
            </button>
            <button class="menu-btn-small security-compact" @click="securitySettings" title="安全设置">
              <i class="fas fa-shield-alt"></i>
              <span>安全设置</span>
            </button>

            <!-- 系统功能按钮 -->
            <button class="menu-btn-small preferences-compact" @click="systemPreferences" title="偏好设置">
              <i class="fas fa-sliders-h"></i>
              <span>偏好设置</span>
            </button>
            <button class="menu-btn-small help-compact" @click="helpCenter" title="帮助中心">
              <i class="fas fa-question-circle"></i>
              <span>帮助中心</span>
            </button>
            <button class="menu-btn-small logout-compact" @click="logout" title="退出登录">
              <i class="fas fa-sign-out-alt"></i>
              <span>退出登录</span>
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- 核心收益展示区域 -->
    <section class="revenue-showcase">
      <div class="revenue-header">
        <div class="revenue-title">
          <h2>💰 核心收益指标</h2>
          <p>Core Revenue Metrics</p>
        </div>
        <div class="revenue-period">
          <select v-model="revenuePeriod" class="period-select">
            <option value="today">今日</option>
            <option value="week">本周</option>
            <option value="month">本月</option>
            <option value="year">本年</option>
          </select>
        </div>
      </div>

      <div class="revenue-grid">
        <!-- 总收入 -->
        <div class="revenue-card primary">
          <div class="revenue-icon">
            <div class="icon-wrapper">
              💎
            </div>
          </div>
          <div class="revenue-content">
            <div class="revenue-amount">
              <span class="currency">¥</span>
              <span class="amount" ref="totalRevenueRef">{{ formatNumber(totalRevenue) }}</span>
            </div>
            <div class="revenue-label">总收入</div>
            <div class="revenue-trend positive">
              <i class="fas fa-arrow-up"></i>
              <span>+{{ revenueGrowth }}%</span>
              <span class="trend-text">较上期</span>
            </div>
          </div>
          <div class="revenue-chart">
            <div class="mini-chart">
              <div class="chart-bar" v-for="n in 12" :key="n"
                   :style="{ height: Math.random() * 100 + '%', animationDelay: n * 0.1 + 's' }">
              </div>
            </div>
          </div>
        </div>

        <!-- 月度目标 -->
        <div class="revenue-card secondary">
          <div class="revenue-icon">
            <div class="icon-wrapper">
              🎯
            </div>
          </div>
          <div class="revenue-content">
            <div class="revenue-amount">
              <span class="currency">¥</span>
              <span class="amount">{{ formatNumber(monthlyTarget) }}</span>
            </div>
            <div class="revenue-label">月度目标</div>
            <div class="progress-info">
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: targetProgress + '%' }"></div>
              </div>
              <span class="progress-text">{{ targetProgress }}% 完成</span>
            </div>
          </div>
          <div class="target-ring">
            <svg class="ring-svg" viewBox="0 0 100 100">
              <circle cx="50" cy="50" r="45" class="ring-bg"></circle>
              <circle cx="50" cy="50" r="45" class="ring-progress"
                      :style="{ strokeDashoffset: 283 - (283 * targetProgress / 100) }"></circle>
            </svg>
            <div class="ring-text">{{ targetProgress }}%</div>
          </div>
        </div>

        <!-- 平均客单价 -->
        <div class="revenue-card accent">
          <div class="revenue-icon">
            <div class="icon-wrapper">
              🛒
            </div>
          </div>
          <div class="revenue-content">
            <div class="revenue-amount">
              <span class="currency">¥</span>
              <span class="amount">{{ formatNumber(avgOrderValue) }}</span>
            </div>
            <div class="revenue-label">平均客单价</div>
            <div class="revenue-trend positive">
              <i class="fas fa-arrow-up"></i>
              <span>+{{ aovGrowth }}%</span>
              <span class="trend-text">较昨日</span>
            </div>
          </div>
          <div class="pulse-effect">
            <div class="pulse-ring"></div>
            <div class="pulse-ring"></div>
            <div class="pulse-ring"></div>
          </div>
        </div>

        <!-- 付费用户 -->
        <div class="revenue-card success">
          <div class="revenue-icon">
            <div class="icon-wrapper">
              👥
            </div>
          </div>
          <div class="revenue-content">
            <div class="revenue-amount">
              <span class="amount">{{ formatNumber(paidUsers) }}</span>
              <span class="unit">人</span>
            </div>
            <div class="revenue-label">付费用户</div>
            <div class="conversion-rate">
              <span class="rate">转化率 {{ conversionRate }}%</span>
              <div class="rate-bar">
                <div class="rate-fill" :style="{ width: conversionRate + '%' }"></div>
              </div>
            </div>
          </div>
          <div class="user-flow">
            <div class="flow-dot" v-for="n in 8" :key="n"
                 :style="{ animationDelay: n * 0.2 + 's' }"></div>
          </div>
        </div>
      </div>

      <!-- 收益趋势快览 -->
      <div class="revenue-summary">
        <div class="summary-item">
          <span class="summary-label">今日新增收入</span>
          <span class="summary-value positive">+¥{{ formatNumber(todayRevenue) }}</span>
        </div>
        <div class="summary-item">
          <span class="summary-label">本月累计</span>
          <span class="summary-value">¥{{ formatNumber(monthlyRevenue) }}</span>
        </div>
        <div class="summary-item">
          <span class="summary-label">预计月底</span>
          <span class="summary-value forecast">¥{{ formatNumber(forecastRevenue) }}</span>
        </div>
      </div>
    </section>

    <!-- 核心运营指标 - 全新高级设计 -->
    <section class="core-metrics-enhanced" ref="coreMetrics">
      <div class="section-header-enhanced">
        <div class="header-content">
          <div class="title-group">
            <div class="title-icon">
              <div class="icon-wrapper">
                📊
              </div>
            </div>
            <div class="title-text">
              <h2 class="section-title-enhanced">核心运营指标</h2>
              <p class="section-subtitle">Core Operating Metrics</p>
            </div>
          </div>
          <div class="metric-period-enhanced">
            <button
                v-for="(period, idx) in timePeriods"
                :key="idx"
                class="period-btn-enhanced"
                :class="{ 'period-active-enhanced': currentPeriod === period.value }"
                @click="changePeriod(period.value)"
            >
              <span class="period-text">{{ period.label }}</span>
              <div class="period-glow"></div>
            </button>
          </div>
        </div>
        <div class="header-decoration">
          <div class="decoration-line"></div>
          <div class="decoration-dots">
            <div class="dot" v-for="n in 5" :key="n" :style="{ animationDelay: n * 0.2 + 's' }"></div>
          </div>
        </div>
      </div>

      <div class="metrics-row-compact">
        <!-- 精简统计卡片 -->
        <div
            v-for="(metric, index) in enhancedMetrics"
            :key="index"
            class="metric-card-compact"
            @mouseenter="handleMetricHover(index)"
            @mouseleave="handleMetricLeave(index)"
            :style="{ animationDelay: index * 0.1 + 's' }"
        >
          <!-- 图标 -->
          <div class="metric-icon-compact">{{ metric.emoji }}</div>

          <!-- 数值 -->
          <div class="metric-value-compact">{{ metric.value }}</div>

          <!-- 标签 -->
          <div class="metric-label-compact">{{ metric.label }}</div>

          <!-- 趋势 -->
          <div class="metric-trend-compact" :class="metric.trendClass">
            {{ metric.trendValue }}
          </div>
        </div>
      </div>
    </section>
    <!-- 动态快捷操作栏 -->
    <div class="quick-actions workflow-guide" ref="quickActions">

      <!-- 主图表区域 -->
      <div class="main-chart">
        <div class="chart-tabs">
          <button class="chart-tab" :class="{'active': activeTab === 'visits'}" @click="setActiveTab('visits')">
            访问趋势
          </button>
          <button class="chart-tab" :class="{'active': activeTab === 'users'}" @click="setActiveTab('users')">
            用户增长
          </button>
          <button class="chart-tab" :class="{'active': activeTab === 'score'}" @click="setActiveTab('score')">
            健康评分
          </button>
        </div>

        <div class="chart-container">
          <canvas ref="mainChart" width="400" height="120"></canvas>
        </div>
      </div>
    </div>
    <!-- 数据可视化区域 - 紧凑布局 -->
    <section class="data-visualization-compact" ref="dataVisualization">
      <!-- 图表并排布局 -->
      <div class="charts-row-compact">
        <!-- 用户行为分析 - 紧凑版 -->
        <div class="chart-container-compact">
          <div class="chart-header-compact">
            <div class="chart-title-group-compact">
              <span class="chart-icon-compact">👥</span>
              <h3 class="chart-title-compact">用户行为分析</h3>
            </div>
            <div class="chart-range-compact">
              <button
                  v-for="(range, idx) in timeRanges"
                  :key="idx"
                  class="range-btn-compact"
                  :class="{ 'active-range-compact': currentRange === range.value }"
                  @click="changeChartRange(range.value)"
              >
                {{ range.label }}
              </button>
            </div>
          </div>
          <div class="chart-content-compact">
            <div id="user-chart" class="chart-area-compact"></div>
          </div>
        </div>

        <!-- 健康数据统计 - 紧凑版 -->
        <div class="chart-container-compact">
          <div class="chart-header-compact">
            <div class="chart-title-group-compact">
              <span class="chart-icon-compact">💚</span>
              <h3 class="chart-title-compact">健康数据统计</h3>
            </div>
            <div class="chart-filters-compact">
              <select v-model="healthDataFilter" @change="updateHealthDataChart" class="filter-select-compact">
                <option value="all">全部数据</option>
                <option value="heart">心率数据</option>
                <option value="bp">血压数据</option>
                <option value="sleep">睡眠数据</option>
              </select>
            </div>
          </div>
          <div class="chart-content-compact">
            <div id="health-chart" class="chart-area-compact"></div>
            <div class="chart-stats-compact">
              <div class="stat-item-compact" v-for="stat in healthStats" :key="stat.label">
                <span class="stat-icon-compact">{{ stat.icon }}</span>
                <span class="stat-value-compact">{{ stat.value }}</span>
                <span class="stat-label-compact">{{ stat.label }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

    </section>

    <!-- AI分析和关键指标并排区域 -->
    <section class="ai-and-metrics-row">
      <!-- AI智能分析建议 - 紧凑版 -->
      <div class="ai-insights-section-compact">
        <div class="ai-header-compact">
          <div class="ai-title-group-compact">
            <span class="ai-icon-compact">🧠</span>
            <h3 class="ai-title-compact">AI智能分析建议</h3>
          </div>
          <div class="ai-status-compact">
            <div class="status-indicator-compact">
              <div class="status-dot-compact"></div>
              <span class="status-text-compact">实时分析中</span>
            </div>
          </div>
        </div>

        <div class="ai-insights-row">
          <!-- 用户行为洞察 - 紧凑版 -->
          <div class="insight-card-compact user-insight">
            <div class="insight-header-compact">
              <span class="insight-icon-compact">👤</span>
              <div class="insight-title-compact">
                <h4>用户行为洞察</h4>
                <span class="insight-score-compact">85%</span>
              </div>
            </div>
            <div class="insight-content-enhanced">
              <div class="insight-points-enhanced">
                <div class="point-item-enhanced positive">
                  <span class="point-icon-enhanced">📈</span>
                  <div class="point-text-enhanced">
                    <strong>用户活跃度提升12.5%</strong>
                    <p>主要集中在健康科普内容阅读，晚间8-10点为活跃高峰</p>
                  </div>
                </div>
                <div class="point-item-enhanced warning">
                  <span class="point-icon-enhanced">⚠️</span>
                  <div class="point-text-enhanced">
                    <strong>用户留存待优化</strong>
                    <p>新用户7日留存率为68%，建议加强新手引导流程</p>
                  </div>
                </div>
                <div class="point-item-enhanced info">
                  <span class="point-icon-enhanced">🎯</span>
                  <div class="point-text-enhanced">
                    <strong>用户参与度分析</strong>
                    <p>评论互动率提升35%，用户对专业内容需求增长</p>
                  </div>
                </div>
              </div>
              <div class="insight-recommendation-enhanced">
                <span class="rec-icon-enhanced">💡</span>
                <p>建议推送个性化健康评估，优化移动端体验，提升用户参与度和留存率</p>
              </div>
            </div>
          </div>

          <!-- 健康数据洞察 - 紧凑版 -->
          <div class="insight-card-compact health-insight">
            <div class="insight-header-compact">
              <span class="insight-icon-compact">💚</span>
              <div class="insight-title-compact">
                <h4>健康数据洞察</h4>
                <span class="insight-score-compact">92%</span>
              </div>
            </div>
            <div class="insight-content-enhanced">
              <div class="insight-points-enhanced">
                <div class="point-item-enhanced positive">
                  <span class="point-icon-enhanced">💪</span>
                  <div class="point-text-enhanced">
                    <strong>数据质量优秀92%</strong>
                    <p>数据准确性和及时性表现良好，用户主动上传率达85%</p>
                  </div>
                </div>
                <div class="point-item-enhanced info">
                  <span class="point-icon-enhanced">📊</span>
                  <div class="point-text-enhanced">
                    <strong>心率监测使用率78%</strong>
                    <p>睡眠质量关注度上升23%，血压监测需求增长15%</p>
                  </div>
                </div>
                <div class="point-item-enhanced warning">
                  <span class="point-icon-enhanced">⚡</span>
                  <div class="point-text-enhanced">
                    <strong>数据同步优化空间</strong>
                    <p>设备数据同步延迟平均2.3秒，建议优化同步机制</p>
                  </div>
                </div>
              </div>
              <div class="insight-recommendation-enhanced">
                <span class="rec-icon-enhanced">💡</span>
                <p>建议推出睡眠健康专题内容，优化数据同步速度，增加运动激励机制</p>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 关键业务指标 - 紧凑版 -->
      <div class="key-metrics-section-compact">
        <div class="key-header-compact">
          <span class="key-icon-compact">📊</span>
          <h3 class="key-title-compact">关键业务指标</h3>
        </div>
        <div class="indicators-grid-compact">
          <div class="indicator-card-compact">
            <div class="indicator-icon-compact">😊</div>
            <div class="indicator-info-compact">
              <div class="indicator-value-compact">{{ businessMetrics.userSatisfaction }}%</div>
              <div class="indicator-label-compact">用户满意度</div>
              <div class="indicator-trend-compact trend-up">+2.3%</div>
            </div>
          </div>
          <div class="indicator-card-compact">
            <div class="indicator-icon-compact">📖</div>
            <div class="indicator-info-compact">
              <div class="indicator-value-compact">{{ businessMetrics.articleViews | numberFormat }}</div>
              <div class="indicator-label-compact">文章日均浏览</div>
              <div class="indicator-trend-compact trend-up">+8.7%</div>
            </div>
          </div>
          <div class="indicator-card-compact">
            <div class="indicator-icon-compact">🤖</div>
            <div class="indicator-info-compact">
              <div class="indicator-value-compact">{{ businessMetrics.aiResponseRate }}%</div>
              <div class="indicator-label-compact">AI响应率</div>
              <div class="indicator-trend-compact trend-down">-1.5%</div>
            </div>
          </div>
          <div class="indicator-card-compact">
            <div class="indicator-icon-compact">📈</div>
            <div class="indicator-info-compact">
              <div class="indicator-value-compact">{{ businessMetrics.newUserGrowth }}%</div>
              <div class="indicator-label-compact">新用户增长率</div>
              <div class="indicator-trend-compact trend-up">+12.5%</div>
            </div>
          </div>
        </div>
        <div class="performance-card">
          <h4 class="performance-title">系统性能</h4>
          <div class="performance-metrics">
            <div class="performance-item">
              <div class="metric-name">服务器负载</div>
              <div class="metric-value">{{ serverLoad }}%</div>
              <div class="metric-progress">
                <div class="progress-bar" :style="{ width: serverLoad + '%' }"></div>
              </div>
            </div>
            <div class="performance-item">
              <div class="metric-name">API响应</div>
              <div class="metric-value">{{ apiResponse }}ms</div>
              <div class="metric-progress">
                <div class="progress-bar" :style="{ width: responseProgress + '%' }"></div>
              </div>
            </div>
            <div class="performance-item">
              <div class="metric-name">数据库连接</div>
              <div class="metric-value">{{ dbConnections }}/500</div>
              <div class="metric-progress">
                <div class="progress-bar" :style="{ width: dbProgress + '%' }"></div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 系统动态与告警 -->
    <div class="system-status" ref="systemStatus">
      <div class="system-activities" ref="systemActivities">
        <div class="section-header">
          <h3 class="section-title">系统动态</h3>
          <button class="view-more" @click="toggleShowAllActivities">
            {{ showAllActivities ? '收起' : '查看全部' }}
            <i class="fas fa-chevron-down"></i>
          </button>
        </div>
        <div class="activity-list">
          <div
              v-for="(activity, index) in recentActivities"
              :key="index"
              class="activity-item"
              :class="{ 'activity-visible': index < 4 || showAllActivities, 'activity-enter': index < 4 }"
          >
            <div class="activity-icon" :style="{ background: activity.bgColor }">
              <i :class="activity.icon"></i>
            </div>
            <div class="activity-content">
              <div class="activity-title">{{ activity.title }}</div>
              <div class="activity-desc">{{ activity.description }}</div>
              <div class="activity-time">{{ activity.time }}</div>
            </div>
          </div>
        </div>
      </div>

      <div class="system-alerts" ref="systemAlerts">
        <div class="section-header">
          <h3 class="section-title">告警中心</h3>
          <div class="alert-stats">
            <span class="alert-count">{{ warningAlerts.length }} 条警告</span>
            <span class="alert-count error">{{ errorAlerts.length }} 条错误</span>
          </div>
        </div>
        <div class="alert-list">
          <div
              v-for="(alert, index) in warningAlerts"
              :key="index"
              class="alert-item alert-warning"
              @click="handleAlertAction(index, 'warning')"
          >
            <div class="alert-icon">
              <i :class="alert.icon"></i>
            </div>
            <div class="alert-content">
              <div class="alert-title">{{ alert.title }}</div>
              <div class="alert-desc">{{ alert.description }}</div>
              <div class="alert-time">{{ alert.time }}</div>
            </div>
            <button class="alert-action">处理</button>
          </div>
          <div
              v-for="(alert, index) in errorAlerts"
              :key="index"
              class="alert-item alert-error"
              @click="handleAlertAction(index, 'error')"
          >
            <div class="alert-icon">
              <i :class="alert.icon"></i>
            </div>
            <div class="alert-content">
              <div class="alert-title">{{ alert.title }}</div>
              <div class="alert-desc">{{ alert.description }}</div>
              <div class="alert-time">{{ alert.time }}</div>
            </div>
            <button class="alert-action">处理</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 浮动通知按钮 -->
    <div class="notification-badge" @click="openNotifications">
      <i class="fas fa-bell"></i>
      <span class="badge-count">{{ notificationCount }}</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed, reactive, watch, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import gsap from 'gsap';
import { ScrollTrigger } from 'gsap/dist/ScrollTrigger';
import * as echarts from 'echarts/core';
import { LineChart, BarChart, PieChart } from 'echarts/charts';
import { TooltipComponent, GridComponent, LegendComponent, TitleComponent, ToolboxComponent } from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';
import 'element-plus/dist/index.css';
import Chart from 'chart.js/auto';
import {ElMessage, ElMessageBox} from "element-plus";
// 注册ECharts组件
echarts.use([LineChart, BarChart, PieChart, TooltipComponent, GridComponent, LegendComponent, TitleComponent, ToolboxComponent, CanvasRenderer]);

// 初始化 router
const router = useRouter();

// 管理员信息
const adminInfo = ref({
  nickname: '管理员',
  phone: '',
  avatar: 'https://picsum.photos/id/237/200/200'
});

// 系统状态数据
const systemUptime = ref('');
const memoryUsage = ref(0);
const cpuUsage = ref(0);
const todayVisits = ref(0);
const onlineUsers = ref(0);
const newMessages = ref(0);

// 收益相关数据
const revenuePeriod = ref('today');
const totalRevenue = ref(0);
const revenueGrowth = ref(0);
const monthlyTarget = ref(500000);
const targetProgress = ref(0);
const avgOrderValue = ref(0);
const aovGrowth = ref(0);
const paidUsers = ref(0);
const conversionRate = ref(0);
const todayRevenue = ref(0);
const monthlyRevenue = ref(0);
const forecastRevenue = ref(0);
const totalRevenueRef = ref(null);

// 精简的指标数据 - 5个小指标
const enhancedMetrics = ref([
  {
    emoji: '👥',
    label: '总用户数',
    value: '12,847',
    trendValue: '+12.5%',
    trendClass: 'trend-positive'
  },
  {
    emoji: '📈',
    label: '日活跃用户',
    value: '3,256',
    trendValue: '+8.3%',
    trendClass: 'trend-positive'
  },
  {
    emoji: '📚',
    label: '内容阅读量',
    value: '89,432',
    trendValue: '+15.7%',
    trendClass: 'trend-positive'
  },
  {
    emoji: '⭐',
    label: '用户满意度',
    value: '4.8',
    trendValue: '+0.2',
    trendClass: 'trend-positive'
  },
  {
    emoji: '⚡',
    label: '页面速度',
    value: '1.2s',
    trendValue: '-0.3s',
    trendClass: 'trend-positive'
  }
]);

// 健康数据统计
const healthStats = ref([
  { icon: '❤️', value: '72', label: '平均心率' },
  { icon: '🩸', value: '118/78', label: '平均血压' },
  { icon: '😴', value: '7.2h', label: '平均睡眠' },
  { icon: '🚶', value: '8,547', label: '平均步数' }
]);

// 数据状态
const state = reactive({
  currentStep: 2, // 当前流程步骤
  dailyVisits: 128, // 今日访问量
  newUsers: 24, // 新增用户数
  healthScore: 78, // 健康评分
  trend1: 12.5, // 访问量趋势
  trend2: -3.1, // 新增用户趋势
  trend3: 5.8, // 健康评分趋势
  activeTab: 'visits' // 当前激活的图表标签
});
// 引用
const quickActions = ref(null);
const mainChart = ref(null);

// 图表实例
let chartInstance = null;

// 方法
const setCurrentStep = (step) => {
  state.currentStep = step;
  console.log(`当前步骤: ${step}`);
};

const setActiveTab = (tab) => {
  state.activeTab = tab;
  updateChart();
};

// 更新图表数据
const updateChart = () => {
  if (chartInstance) {
    chartInstance.destroy();
  }

  let chartData, chartConfig;

  switch(state.activeTab) {
    case 'visits':
      chartData = {
        labels: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
        datasets: [{
          label: '访问量',
          data: [95, 108, 112, 105, 118, 122, 128],
          borderColor: '#3b82f6',
          backgroundColor: 'rgba(59, 130, 246, 0.1)',
          tension: 0.4,
          fill: true
        }]
      };
      break;

    case 'users':
      chartData = {
        labels: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
        datasets: [{
          label: '新增用户',
          data: [18, 25, 22, 19, 28, 21, 24],
          backgroundColor: '#10b981',
          borderRadius: 3
        }]
      };
      break;

    case 'score':
      chartData = {
        labels: ['第1周', '第2周', '第3周', '第4周', '第5周', '第6周', '第7周'],
        datasets: [{
          label: '健康评分',
          data: [65, 68, 72, 70, 74, 76, 78],
          borderColor: '#f59e0b',
          backgroundColor: 'rgba(245, 158, 11, 0.1)',
          tension: 0.4,
          fill: true
        }]
      };
      break;
  }

  chartConfig = {
    type: state.activeTab === 'users' ? 'bar' : 'line',
    data: chartData,
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: { display: false },
        tooltip: {
          mode: 'index',
          intersect: false,
          backgroundColor: 'rgba(255, 255, 255, 0.9)',
          titleColor: '#1e293b',
          bodyColor: '#64748b',
          borderColor: '#e2e8f0',
          borderWidth: 1,
          padding: 10,
          boxPadding: 5,
          usePointStyle: true,
          callbacks: {
            label: function(context) {
              return `${context.dataset.label}: ${context.raw}`;
            }
          }
        }
      },
      scales: {
        x: {
          grid: { display: false },
          ticks: { color: '#94a3b8', font: { size: 11 } }
        },
        y: {
          grid: { color: 'rgba(0, 0, 0, 0.05)' },
          ticks: { color: '#94a3b8', font: { size: 11 } }
        }
      },
      animation: {
        duration: 1500,
        easing: 'easeOutQuart'
      }
    }
  };

  chartInstance = new Chart(mainChart.value, chartConfig);
};



// 核心指标数据
const coreMetricsData = ref([
  {
    value: '12,894',
    label: '总注册用户',
    icon: 'fas fa-users',
    bgColor: 'rgba(59, 130, 246, 0.1)',
    trendClass: 'trend-up',
    trendIcon: 'fas fa-arrow-up',
    trendValue: '+18.2%'
  },
  {
    value: '2,458',
    label: '健康文章',
    icon: 'fas fa-file-medical',
    bgColor: 'rgba(34, 197, 94, 0.1)',
    trendClass: 'trend-up',
    trendIcon: 'fas fa-arrow-up',
    trendValue: '+12.5%'
  },
  {
    value: '18,742',
    label: 'AI问答',
    icon: 'fas fa-comments',
    bgColor: 'rgba(234, 179, 8, 0.1)',
    trendClass: 'trend-up',
    trendIcon: 'fas fa-arrow-up',
    trendValue: '+5.3%'
  },
  {
    value: '32.8%',
    label: '日活跃度',
    icon: 'fas fa-chart-line',
    bgColor: 'rgba(168, 85, 247, 0.1)',
    trendClass: 'trend-up',
    trendIcon: 'fas fa-arrow-up',
    trendValue: '+4.1%'
  },
  {
    value: '89.5%',
    label: '用户留存率',
    icon: 'fas fa-user-check',
    bgColor: 'rgba(107, 114, 128, 0.1)',
    trendClass: 'trend-up',
    trendIcon: 'fas fa-arrow-up',
    trendValue: '+2.3%'
  },
  {
    value: '428',
    label: '今日新增',
    icon: 'fas fa-user-plus',
    bgColor: 'rgba(239, 68, 68, 0.1)',
    trendClass: 'trend-down',
    trendIcon: 'fas fa-arrow-down',
    trendValue: '-5.7%'
  },
  {
    value: '1,245',
    label: '在线用户',
    icon: 'fas fa-user-check',
    bgColor: 'rgba(34, 197, 94, 0.1)',
    trendClass: 'trend-up',
    trendIcon: 'fas fa-arrow-up',
    trendValue: '+10.2%'
  },
  {
    value: '98.6%',
    label: '系统可用性',
    icon: 'fas fa-shield-alt',
    bgColor: 'rgba(59, 130, 246, 0.1)',
    trendClass: 'trend-up',
    trendIcon: 'fas fa-arrow-up',
    trendValue: '+0.3%'
  }
]);

// 过滤后的指标数据（根据时间段）
const currentPeriod = ref('today');
const timePeriods = ref([
  { label: '今日', value: 'today' },
  { label: '本周', value: 'week' },
  { label: '本月', value: 'month' }
]);

const filteredMetrics = computed(() => {
  if (currentPeriod.value === 'today') {
    return coreMetricsData.value.slice(0, 6);
  } else if (currentPeriod.value === 'week') {
    return coreMetricsData.value.slice(0, 8);
  } else {
    return coreMetricsData.value;
  }
});

// 业务关键指标
const businessMetrics = ref({
  userSatisfaction: 92.5,
  articleViews: 12458,
  aiResponseRate: 98.2,
  newUserGrowth: 15.8
});

// 系统性能指标
const serverLoad = ref(35);
const apiResponse = ref(245);
const dbConnections = ref(189);

const responseProgress = computed(() => {
  if (apiResponse.value < 200) return 30;
  if (apiResponse.value < 300) return 60;
  return 80;
});

const dbProgress = computed(() => {
  return (dbConnections.value / 500) * 100;
});

// 最近活动数据
const recentActivities = ref([
  {
    title: '新用户注册',
    description: '用户"李健康"完成注册并提交体检报告',
    time: '10分钟前',
    icon: 'fas fa-user-plus',
    bgColor: 'rgba(59, 130, 246, 0.1)'
  },
  {
    title: '高危数据预警',
    description: '用户#6542血压测量值180/110，已触发高危预警',
    time: '35分钟前',
    icon: 'fas fa-exclamation-triangle',
    bgColor: 'rgba(245, 158, 11, 0.1)'
  },
  {
    title: '文章发布',
    description: '张医生发布《高血压夏季护理指南》，阅读量已达1.2万',
    time: '2小时前',
    icon: 'fas fa-file-alt',
    bgColor: 'rgba(34, 197, 94, 0.1)'
  },
  {
    title: '系统更新',
    description: 'AI问诊模块更新至v2.3.0版本，优化慢性病咨询流程',
    time: '今天 09:15',
    icon: 'fas fa-download',
    bgColor: 'rgba(168, 85, 247, 0.1)'
  },
  {
    title: '设备异常',
    description: '杭州地区血压测量设备#A1234连接超时，需立即排查',
    time: '今天 08:40',
    icon: 'fas fa-bolt',
    bgColor: 'rgba(239, 68, 68, 0.1)'
  },
  {
    title: '数据同步',
    description: '与第三医疗机构完成1.2万条体检数据同步',
    time: '昨天 16:30',
    icon: 'fas fa-sync-alt',
    bgColor: 'rgba(107, 114, 128, 0.1)'
  }
]);

// 系统告警数据
const systemAlertsData = ref([
  {
    title: '设备连接异常',
    description: '上海地区3台健康监测设备离线超过30分钟',
    time: '30分钟前',
    icon: 'fas fa-wifi',
    level: 'warning'
  },
  {
    title: '数据异常波动',
    description: '今日AI问答量较昨日下降15.3%，需分析原因',
    time: '2小时前',
    icon: 'fas fa-chart-exclamation',
    level: 'warning'
  },
  {
    title: '高危用户预警',
    description: '发现12名用户连续3天血压测量值超过160/95',
    time: '5小时前',
    icon: 'fas fa-heartbeat',
    level: 'error'
  },
  {
    title: '服务器负载过高',
    description: 'API服务器CPU使用率达到85%，建议扩容',
    time: '昨天 22:45',
    icon: 'fas fa-server',
    level: 'warning'
  },
  {
    title: '数据库连接异常',
    description: '主数据库连接数已达上限，建议增加连接池大小',
    time: '前天 14:20',
    icon: 'fas fa-database',
    level: 'error'
  }
]);

const warningAlerts = computed(() =>
    systemAlertsData.value.filter(alert => alert.level === 'warning')
);

const errorAlerts = computed(() =>
    systemAlertsData.value.filter(alert => alert.level === 'error')
);

// 时间范围设置
const timeRanges = ref([
  { label: '7天', value: 'week' },
  { label: '30天', value: 'month' },
  { label: '90天', value: 'quarter' },
  { label: '1年', value: 'year' }
]);

const currentRange = ref('month');
const healthDataFilter = ref('all');
const showAllActivities = ref(false);
const activeAction = ref('user');
const notificationCount = ref(3);

// 日期显示
const currentDate = computed(() => {
  const now = new Date();
  const options = { year: 'numeric', month: 'long', day: 'numeric' };
  return now.toLocaleDateString('zh-CN', options);
});

const currentDateShort = computed(() => {
  const now = new Date();
  const options = { month: 'long', day: 'numeric', weekday: 'long' };
  return now.toLocaleDateString('zh-CN', options);
});

// 图表实例
const userChart = ref(null);
const healthChart = ref(null);

// 指标卡片DOM引用
const metricValueRefs = ref([]);

// 数字格式化过滤器
const numberFormat = (value) => {
  if (value >= 10000) {
    return (value / 10000).toFixed(1) + '万';
  }
  return value.toLocaleString();
};

// 初始化用户增长与活跃度图表
const initUserChart = () => {
  userChart.value = echarts.init(document.getElementById('user-chart'), null, { renderer: 'canvas' });

  const option = {
    animation: true,
    animationDuration: 1000,
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['新增用户', '活跃用户', '留存用户']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '8%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: getChartLabels(currentRange.value),
      axisLine: {
        lineStyle: {
          color: '#94a3b8'
        }
      },
      axisLabel: {
        color: '#475569'
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '用户数',
        axisLine: {
          lineStyle: {
            color: '#3b82f6'
          }
        },
        axisLabel: {
          color: '#3b82f6'
        },
        splitLine: {
          lineStyle: {
            color: '#e2e8f0'
          }
        }
      },
      {
        type: 'value',
        name: '留存率(%)',
        axisLine: {
          lineStyle: {
            color: '#10b981'
          }
        },
        axisLabel: {
          color: '#10b981'
        },
        splitLine: {
          show: false
        }
      }
    ],
    series: [
      {
        name: '新增用户',
        type: 'bar',
        yAxisIndex: 0,
        barWidth: '30%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(
              0, 0, 0, 1,
              [
                { offset: 0, color: '#3b82f6' },
                { offset: 1, color: '#2563eb' }
              ]
          )
        },
        data: getNewUserData(currentRange.value)
      },
      {
        name: '活跃用户',
        type: 'line',
        yAxisIndex: 0,
        smooth: true,
        symbolSize: 6,
        itemStyle: {
          color: '#f59e0b'
        },
        lineStyle: {
          color: new echarts.graphic.LinearGradient(
              0, 0, 0, 1,
              [
                { offset: 0, color: '#f59e0b' },
                { offset: 1, color: '#d97706' }
              ]
          ),
          width: 2
        },
        data: getActiveUserData(currentRange.value)
      },
      {
        name: '留存用户',
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        symbolSize: 6,
        itemStyle: {
          color: '#10b981'
        },
        lineStyle: {
          color: new echarts.graphic.LinearGradient(
              0, 0, 0, 1,
              [
                { offset: 0, color: '#10b981' },
                { offset: 1, color: '#059669' }
              ]
          ),
          width: 2
        },
        data: getRetentionUserData(currentRange.value)
      }
    ]
  };

  userChart.value.setOption(option);
};

// 初始化健康数据分布图表
const initHealthChart = () => {
  healthChart.value = echarts.init(document.getElementById('health-chart'), null, { renderer: 'canvas' });

  const option = {
    animation: true,
    animationDuration: 1000,
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      left: 'left',
      data: getHealthLegendData(healthDataFilter.value)
    },
    toolbox: {
      show: true,
      feature: {
        saveAsImage: {}
      }
    },
    series: [
      {
        name: '健康数据分布',
        type: 'pie',
        radius: ['30%', '75%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '30',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: getHealthDataDistribution(healthDataFilter.value)
      }
    ]
  };

  healthChart.value.setOption(option);
};

// 根据时间范围获取图表标签
const getChartLabels = (range) => {
  switch(range) {
    case 'week':
      return ['周一', '周二', '周三', '周四', '周五', '周六', '周日'];
    case 'month':
      return ['1日', '5日', '10日', '15日', '20日', '25日', '30日'];
    case 'quarter':
      return ['1月', '2月', '3月', '4月', '5月', '6月', '7月'];
    case 'year':
      return ['1月', '3月', '5月', '7月', '9月', '11月', '12月'];
    default:
      return ['周一', '周二', '周三', '周四', '周五', '周六', '周日'];
  }
};

// 获取新增用户数据
const getNewUserData = (range) => {
  switch(range) {
    case 'week':
      return [120, 180, 150, 200, 170, 250, 220];
    case 'month':
      return [1200, 1500, 1800, 1600, 1900, 2200, 2100];
    case 'quarter':
      return [5000, 6000, 7000, 6500, 7500, 8000, 8500];
    case 'year':
      return [12000, 15000, 18000, 20000, 22000, 25000, 28000];
    default:
      return [120, 180, 150, 200, 170, 250, 220];
  }
};

// 获取活跃用户数据
const getActiveUserData = (range) => {
  switch(range) {
    case 'week':
      return [800, 950, 1000, 850, 900, 1200, 1100];
    case 'month':
      return [7000, 7500, 8000, 7800, 8200, 8500, 8800];
    case 'quarter':
      return [30000, 32000, 35000, 33000, 36000, 38000, 40000];
    case 'year':
      return [100000, 110000, 120000, 115000, 125000, 130000, 135000];
    default:
      return [800, 950, 1000, 850, 900, 1200, 1100];
  }
};

// 获取留存用户数据
const getRetentionUserData = (range) => {
  switch(range) {
    case 'week':
      return [82, 85, 88, 83, 86, 89, 92];
    case 'month':
      return [78, 80, 82, 81, 83, 85, 87];
    case 'quarter':
      return [72, 74, 76, 75, 77, 79, 81];
    case 'year':
      return [65, 68, 70, 69, 71, 73, 75];
    default:
      return [82, 85, 88, 83, 86, 89, 92];
  }
};

// 获取健康数据图例
const getHealthLegendData = (filter) => {
  if (filter === 'all') {
    return ['心率数据', '血压数据', '睡眠数据', '体重数据', '血氧数据'];
  } else if (filter === 'heart') {
    return ['正常心率', '心动过速', '心动过缓'];
  } else if (filter === 'bp') {
    return ['正常血压', '高血压', '低血压'];
  } else {
    return ['深度睡眠', '浅度睡眠', '快速眼动', '清醒时间'];
  }
};

// 获取健康数据分布
const getHealthDataDistribution = (filter) => {
  if (filter === 'all') {
    return [
      { value: 3200, name: '心率数据' },
      { value: 2800, name: '血压数据' },
      { value: 2500, name: '睡眠数据' },
      { value: 1800, name: '体重数据' },
      { value: 1200, name: '血氧数据' }
    ];
  } else if (filter === 'heart') {
    return [
      { value: 2800, name: '正常心率', itemStyle: { color: '#10b981' } },
      { value: 350, name: '心动过速', itemStyle: { color: '#ef4444' } },
      { value: 150, name: '心动过缓', itemStyle: { color: '#f59e0b' } }
    ];
  } else if (filter === 'bp') {
    return [
      { value: 2200, name: '正常血压', itemStyle: { color: '#10b981' } },
      { value: 500, name: '高血压', itemStyle: { color: '#ef4444' } },
      { value: 100, name: '低血压', itemStyle: { color: '#f59e0b' } }
    ];
  } else {
    return [
      { value: 1200, name: '深度睡眠', itemStyle: { color: '#3b82f6' } },
      { value: 2000, name: '浅度睡眠', itemStyle: { color: '#10b981' } },
      { value: 800, name: '快速眼动', itemStyle: { color: '#f59e0b' } },
      { value: 500, name: '清醒时间', itemStyle: { color: '#ef4444' } }
    ];
  }
};

// 切换图表时间范围
const changeChartRange = (range) => {
  currentRange.value = range;

  userChart.value.dispatchAction({
    type: 'showLoading'
  });

  setTimeout(() => {
    userChart.value.setOption({
      xAxis: {
        data: getChartLabels(range)
      },
      series: [
        { data: getNewUserData(range) },
        { data: getActiveUserData(range) },
        { data: getRetentionUserData(range) }
      ]
    });

    userChart.value.dispatchAction({
      type: 'hideLoading'
    });
  }, 500);
};

// 更新健康数据图表
const updateHealthDataChart = () => {
  healthChart.value.dispatchAction({
    type: 'showLoading'
  });

  setTimeout(() => {
    healthChart.value.setOption({
      legend: {
        data: getHealthLegendData(healthDataFilter.value)
      },
      series: [
        {
          data: getHealthDataDistribution(healthDataFilter.value)
        }
      ]
    });

    healthChart.value.dispatchAction({
      type: 'hideLoading'
    });
  }, 500);
};

// 指标卡片悬停效果
const handleMetricHover = (index) => {
  gsap.to(metricValueRefs.value[index], {
    duration: 0.3,
    scale: 1.1,
    color: filteredMetrics.value[index].trendClass === 'trend-up' ? '#10b981' : '#ef4444'
  });

  gsap.to(document.querySelectorAll('.metric-card')[index], {
    duration: 0.3,
    y: -5,
    boxShadow: '0 10px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04)'
  });
};

const handleMetricLeave = (index) => {
  gsap.to(metricValueRefs.value[index], {
    duration: 0.3,
    scale: 1,
    color: '#1e293b'
  });

  gsap.to(document.querySelectorAll('.metric-card')[index], {
    duration: 0.3,
    y: 0,
    boxShadow: '0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06)'
  });
};

// 处理告警操作
const handleAlertAction = (index, level) => {
  console.log(`处理${level === 'error' ? '错误' : '警告'}: ${level === 'error' ? errorAlerts.value[index].title : warningAlerts.value[index].title}`);
  if (level === 'error') {
    errorAlerts.value.splice(index, 1);
  } else {
    warningAlerts.value.splice(index, 1);
  }
};

// 切换活动显示状态
const toggleShowAllActivities = () => {
  showAllActivities.value = !showAllActivities.value;
};

// 打开用户管理
const openUserManagement = () => {
  activeAction.value = 'user';
  console.log('打开用户管理模块');
};

// 打开内容管理
const openContentManagement = () => {
  activeAction.value = 'content';
  console.log('打开内容管理模块');
};

// 打开健康数据
const openHealthData = () => {
  activeAction.value = 'health';
  console.log('打开健康数据分析模块');
};

// 生成报告
const generateReport = () => {
  activeAction.value = 'report';
  console.log('生成系统运营报告');
};

// 打开设置
const openSettings = () => {
  console.log('打开系统设置');
};

// 打开通知
const openNotifications = () => {
  console.log('打开通知中心');
  notificationCount.value = 0;
};

// 滚动动画设置
const setupScrollAnimations = () => {
  gsap.registerPlugin(ScrollTrigger);

  // 快捷操作栏动画
  gsap.fromTo(
      ref('quickActions').value,
      {
        opacity: 0,
        y: 20
      },
      {
        opacity: 1,
        y: 0,
        duration: 0.6,
        ease: 'power2.out',
        delay: 0.2,
        scrollTrigger: {
          trigger: ref('quickActions').value,
          start: 'top 80%',
          end: 'top 20%',
          toggleActions: 'play none none reverse'
        }
      }
  );

  // 核心指标动画
  gsap.fromTo(
      ref('coreMetrics').value,
      {
        opacity: 0,
        y: 30
      },
      {
        opacity: 1,
        y: 0,
        duration: 0.8,
        ease: 'power2.out',
        scrollTrigger: {
          trigger: ref('coreMetrics').value,
          start: 'top 80%',
          end: 'top 20%',
          toggleActions: 'play none none reverse'
        }
      }
  );

  // 数据可视化动画
  gsap.fromTo(
      ref('dataVisualization').value,
      {
        opacity: 0,
        y: 30
      },
      {
        opacity: 1,
        y: 0,
        duration: 0.8,
        ease: 'power2.out',
        delay: 0.2,
        scrollTrigger: {
          trigger: ref('dataVisualization').value,
          start: 'top 80%',
          end: 'top 20%',
          toggleActions: 'play none none reverse'
        }
      }
  );

  // 系统状态动画
  gsap.fromTo(
      ref('systemStatus').value,
      {
        opacity: 0,
        y: 30
      },
      {
        opacity: 1,
        y: 0,
        duration: 0.8,
        ease: 'power2.out',
        delay: 0.4,
        scrollTrigger: {
          trigger: ref('systemStatus').value,
          start: 'top 80%',
          end: 'top 20%',
          toggleActions: 'play none none reverse'
        }
      }
  );

  // 指标卡片渐入动画
  const metricCards = document.querySelectorAll('.metric-card');
  metricCards.forEach((card, index) => {
    gsap.fromTo(
        card,
        {
          opacity: 0,
          y: 20,
          scale: 0.9
        },
        {
          opacity: 1,
          y: 0,
          scale: 1,
          duration: 0.6,
          ease: 'power2.out',
          delay: index * 0.1,
          scrollTrigger: {
            trigger: card,
            start: 'top 80%',
            end: 'top 20%',
            toggleActions: 'play none none reverse'
          }
        }
    );
  });

  // 活动项渐入动画
  const activityItems = document.querySelectorAll('.activity-item');
  activityItems.forEach((item, index) => {
    gsap.fromTo(
        item,
        {
          opacity: 0,
          y: 10
        },
        {
          opacity: 1,
          y: 0,
          duration: 0.5,
          ease: 'power2.out',
          delay: index * 0.1,
          scrollTrigger: {
            trigger: item,
            start: 'top 80%',
            end: 'top 20%',
            toggleActions: 'play none none reverse'
          }
        }
    );
  });
};

// 数字增长动画
const animateNumbers = () => {
  metricValueRefs.value.forEach((el, index) => {
    let targetValue = filteredMetrics.value[index].value;
    // 处理带百分号的值
    if (targetValue.includes('%')) {
      targetValue = parseFloat(targetValue.replace('%', ''));
    } else {
      targetValue = parseFloat(targetValue.replace(/,/g, ''));
    }

    const duration = 1.5; // 动画持续时间(秒)
    const frame = 60; // 每秒帧数
    const totalFrames = duration * frame;
    const increment = targetValue / totalFrames;

    let current = 0;
    const interval = setInterval(() => {
      current += increment;
      if (current >= targetValue) {
        current = targetValue;
        clearInterval(interval);
      }

      if (filteredMetrics.value[index].value.includes('%')) {
        el.textContent = current.toFixed(1) + '%';
      } else {
        el.textContent = current.toLocaleString();
      }
    }, 1000 / frame);
  });
};

// 导航栏滚动效果 - 暂时禁用，因为模板中没有对应的元素
const handleHeaderScroll = () => {
  // 功能已禁用，避免DOM查询错误
  // 如果需要滚动效果，请确保模板中有对应的 .dashboard-header 元素
};

// 系统状态更新
const updateSystemStatus = () => {
  // 模拟系统运行时长
  const startTime = new Date('2024-01-01');
  const now = new Date();
  const diff = now - startTime;
  const days = Math.floor(diff / (1000 * 60 * 60 * 24));
  const hours = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
  systemUptime.value = `${days}天 ${hours}小时`;

  // 模拟性能数据
  memoryUsage.value = Math.floor(Math.random() * 30) + 45; // 45-75%
  cpuUsage.value = Math.floor(Math.random() * 20) + 15; // 15-35%

  // 模拟统计数据
  todayVisits.value = Math.floor(Math.random() * 500) + 1200;
  onlineUsers.value = Math.floor(Math.random() * 50) + 80;
  newMessages.value = Math.floor(Math.random() * 10) + 5;
};

// 收益数据更新
const updateRevenueData = () => {
  // 模拟收益数据
  totalRevenue.value = Math.floor(Math.random() * 100000) + 350000; // 35-45万
  revenueGrowth.value = Math.floor(Math.random() * 20) + 15; // 15-35%
  targetProgress.value = Math.floor((totalRevenue.value / monthlyTarget.value) * 100);
  avgOrderValue.value = Math.floor(Math.random() * 200) + 280; // 280-480元
  aovGrowth.value = Math.floor(Math.random() * 15) + 5; // 5-20%
  paidUsers.value = Math.floor(Math.random() * 500) + 1200; // 1200-1700人
  conversionRate.value = Math.floor(Math.random() * 10) + 15; // 15-25%
  todayRevenue.value = Math.floor(Math.random() * 20000) + 15000; // 1.5-3.5万
  monthlyRevenue.value = totalRevenue.value;
  forecastRevenue.value = Math.floor(totalRevenue.value * 1.2); // 预测增长20%
};

// 数字格式化
const formatNumber = (num) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万';
  }
  return num.toLocaleString();
};

// 管理员菜单相关方法
const viewProfile = () => {
  router.push('/admin/profile');
  console.log('跳转到个人资料');
};

const accountSettings = () => {
  router.push('/admin/account-settings');
  console.log('跳转到账户设置');
};

const securitySettings = () => {
  router.push('/admin/security-settings');
  console.log('跳转到安全设置');
};

const systemPreferences = () => {
  router.push('/admin/preferences');
  console.log('跳转到偏好设置');
};

const helpCenter = () => {
  router.push('/admin/help');
  console.log('跳转到帮助中心');
};

const logout = () => {
  ElMessageBox.confirm(
    '确定要退出登录吗？',
    '退出确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
      center: true
    }
  ).then(async () => {
    console.log('🚪 AdminHome - 开始执行退出登录流程');

    try {
      // 调用后端退出登录接口（如果需要的话）
      // await adminApi.logout();
      console.log('✅ AdminHome - 后端退出登录接口调用成功（暂时跳过）');
    } catch (error) {
      console.warn('⚠️ AdminHome - 后端退出登录接口调用失败:', error);
    }

    console.log('🧹 AdminHome - 开始清除本地存储数据');

    // 清除所有管理员相关的存储数据
    sessionStorage.removeItem('adminToken');
    sessionStorage.removeItem('adminUsername');
    sessionStorage.removeItem('adminInfo');
    sessionStorage.removeItem('adminUser');

    // 清除可能的缓存数据
    localStorage.removeItem('adminToken');
    localStorage.removeItem('adminUsername');
    localStorage.removeItem('adminInfo');
    localStorage.removeItem('adminUser');

    console.log('✅ AdminHome - 本地存储数据清除完成');
    console.log('🔄 AdminHome - 准备跳转到登录页');

    ElMessage.success('已安全退出登录');

    // 强制跳转到登录页，使用 replace 而不是 push
    router.replace('/admin/login').then(() => {
      console.log('✅ AdminHome - 成功跳转到登录页');
    }).catch((error) => {
      console.error('❌ AdminHome - 跳转到登录页失败:', error);
      // 如果路由跳转失败，强制刷新页面
      window.location.href = '/admin/login';
    });
  }).catch(() => {
    // 用户取消退出
    ElMessage.info('已取消退出');
  });
};

// 快捷操作方法
const goToAnalytics = () => {
  console.log('跳转到数据分析');
};

const goToUsers = () => {
  console.log('跳转到用户管理');
};

const goToContent = () => {
  console.log('跳转到内容管理');
};

// 加载管理员信息
const loadAdminInfo = () => {
  const adminInfoStr = sessionStorage.getItem('adminInfo');

  if (adminInfoStr) {
    try {
      const parsedAdminInfo = JSON.parse(adminInfoStr);
      console.log('📋 AdminHome - 解析的管理员信息:', parsedAdminInfo);

      adminInfo.value = {
        nickname: parsedAdminInfo.nickname || '管理员',
        phone: parsedAdminInfo.phone || '',
        avatar: parsedAdminInfo.avatar || 'https://picsum.photos/id/237/200/200'
      };

      console.log('✅ AdminHome - 管理员信息加载成功:', adminInfo.value);
    } catch (error) {
      console.error('❌ AdminHome - 解析管理员信息失败:', error);
    }
  }
};

onMounted(() => {
  console.log("🏠 管理端首页开始加载");
  console.log("当前adminToken:", sessionStorage.getItem("adminToken"));
  console.log("当前adminInfo:", sessionStorage.getItem("adminInfo"));

  // 加载管理员信息
  loadAdminInfo();

  // 初始化系统状态
  updateSystemStatus();
  updateRevenueData();

  // 定时更新系统状态
  setInterval(updateSystemStatus, 5000);
  setInterval(updateRevenueData, 10000); // 每10秒更新收益数据
  // 初始化图表
  updateChart();

  // 监听窗口大小变化，更新图表
  window.addEventListener('resize', () => {
    if (chartInstance) {
      chartInstance.resize();
    }
  });

  // 初始化图表
  initUserChart();
  initHealthChart();

  // 初始化滚动动画
  setupScrollAnimations();

  // 执行数字增长动画
  animateNumbers();

  // 导航栏滚动事件
  window.addEventListener('scroll', handleHeaderScroll);

  // 初始化时触发一次滚动处理，确保导航栏样式正确
  handleHeaderScroll();
});

onBeforeUnmount(() => {
  // 销毁图表实例
  if (userChart.value) {
    userChart.value.dispose();
  }
  if (healthChart.value) {
    healthChart.value.dispose();
  }
  if (chartInstance) {
    chartInstance.destroy();
  }
  window.removeEventListener('resize', () => {});
  // 移除滚动事件监听
  window.removeEventListener('scroll', handleHeaderScroll);
});
</script>

<style scoped lang="scss">
/* 基础布局样式 */
.admin-dashboard {
  width: 100%;
  max-width: 100%;
  padding: 5px 16px 16px;
  box-sizing: border-box;
  background: linear-gradient(135deg, #f8fffe 0%, #ecf7ec 100%);
  position: relative;
  overflow-x: hidden;
  min-height: 100vh;
}

/* 欢迎区域样式 */
.welcome-section {
  display: grid;
  grid-template-columns: 1fr 1.5fr;
  gap: 20px;
  margin-bottom: 24px;
  animation: fadeInUp 0.8s ease-out;
}

/* 收益展示区域 */
.revenue-showcase {
  margin-bottom: 28px;
  animation: fadeInUp 1s ease-out 0.2s both;
}

.revenue-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
}

.revenue-title h2 {
  font-size: 28px;
  font-weight: 800;
  background: linear-gradient(135deg, #ff6b35 0%, #f7931e 50%, #ffd700 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 8px 0;
  animation: revenue-glow 3s ease-in-out infinite;
}

.revenue-title p {
  font-size: 14px;
  color: #81c784;
  margin: 0;
  font-style: italic;
}

.period-select {
  padding: 8px 16px;
  border: 2px solid #e8f5e8;
  border-radius: 12px;
  background: linear-gradient(135deg, #ffffff 0%, #f9fffe 100%);
  color: #2e7d32;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.period-select:hover {
  border-color: #4caf50;
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.2);
}

.revenue-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 14px;
  margin-bottom: 32px;
}

.revenue-card {
  background: linear-gradient(135deg, #ffffff 0%, #fafafa 100%);
  border-radius: 20px;
  padding: 14px;
  position: relative;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  border: 2px solid #e5e7eb;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
}

.revenue-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #4caf50 0%, #66bb6a 100%);
  transition: all 0.3s ease;
}

.revenue-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.15);
  border-color: #d1d5db;
}

.revenue-card.primary::before {
  background: linear-gradient(90deg, #ff6b35 0%, #f7931e 100%);
}

.revenue-card.secondary::before {
  background: linear-gradient(90deg, #2196f3 0%, #42a5f5 100%);
}

.revenue-card.accent::before {
  background: linear-gradient(90deg, #9c27b0 0%, #ba68c8 100%);
}

.revenue-card.success::before {
  background: linear-gradient(90deg, #4caf50 0%, #66bb6a 100%);
}

.revenue-icon {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(76, 175, 80, 0.1);
  border-radius: 16px;
  transition: all 0.3s ease;
}

.revenue-card:hover .revenue-icon {
  transform: scale(1.1) rotate(5deg);
  background: rgba(76, 175, 80, 0.2);
}

.icon-wrapper {
  font-size: 28px;
  animation: icon-bounce 2s ease-in-out infinite;
}

.revenue-content {
  position: relative;
  z-index: 2;
}

.revenue-amount {
  display: flex;
  align-items: baseline;
  margin-bottom: 12px;
}

.currency {
  font-size: 20px;
  color: #4caf50;
  font-weight: 600;
  margin-right: 4px;
}

.amount {
  font-size: 36px;
  font-weight: 800;
  color: #2e7d32;
  font-family: 'Courier New', monospace;
  animation: amount-pulse 3s ease-in-out infinite;
}

.unit {
  font-size: 16px;
  color: #66bb6a;
  margin-left: 8px;
  font-weight: 600;
}

.revenue-label {
  font-size: 14px;
  color: #4caf50;
  font-weight: 600;
  margin-bottom: 16px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.revenue-trend {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
}

.revenue-trend.positive {
  color: #4caf50;
}

.revenue-trend i {
  animation: trend-bounce 1.5s ease-in-out infinite;
}

.trend-text {
  color: #81c784;
  font-size: 12px;
}

/* 迷你图表 */
.revenue-chart {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 40px;
  opacity: 0.3;
}

.mini-chart {
  display: flex;
  align-items: end;
  height: 100%;
  gap: 2px;
  padding: 0 20px;
}

.chart-bar {
  flex: 1;
  background: linear-gradient(to top, #4caf50, #66bb6a);
  border-radius: 2px 2px 0 0;
  animation: bar-grow 1.5s ease-out infinite;
  min-height: 4px;
}

/* 目标进度环 */
.target-ring {
  position: absolute;
  bottom: 20px;
  right: 20px;
  width: 55px;
  height: 55px;
}

.ring-svg {
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
}

.ring-bg {
  fill: none;
  stroke: #e8f5e8;
  stroke-width: 6;
}

.ring-progress {
  fill: none;
  stroke: #2196f3;
  stroke-width: 6;
  stroke-linecap: round;
  stroke-dasharray: 283;
  stroke-dashoffset: 283;
  animation: ring-progress 2s ease-out;
}

.ring-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 14px;
  font-weight: 800;
  color: #2196f3;
}

/* 脉冲效果 */
.pulse-effect {
  position: absolute;
  bottom: 20px;
  right: 20px;
  width: 60px;
  height: 60px;
}

.pulse-ring {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 20px;
  height: 20px;
  border: 2px solid #9c27b0;
  border-radius: 50%;
  transform: translate(-50%, -50%);
  animation: pulse-expand 2s ease-out infinite;
}

.pulse-ring:nth-child(2) {
  animation-delay: 0.5s;
}

.pulse-ring:nth-child(3) {
  animation-delay: 1s;
}

/* 用户流动效果 */
.user-flow {
  position: absolute;
  bottom: 20px;
  right: 20px;
  width: 80px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
}

.flow-dot {
  width: 6px;
  height: 6px;
  background: #4caf50;
  border-radius: 50%;
  animation: flow-move 3s ease-in-out infinite;
}

/* 进度条样式 */
.progress-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.progress-bar {
  width: 100%;
  height: 8px;
  background: #e3f2fd;
  border-radius: 4px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #2196f3 0%, #42a5f5 100%);
  border-radius: 4px;
  transition: width 1s ease;
  animation: progress-glow 2s ease-in-out infinite alternate;
}

.progress-text {
  font-size: 12px;
  color: #2196f3;
  font-weight: 600;
}

.conversion-rate {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.rate {
  font-size: 12px;
  color: #4caf50;
  font-weight: 600;
}

.rate-bar {
  width: 100%;
  height: 4px;
  background: #e8f5e8;
  border-radius: 2px;
  overflow: hidden;
}

.rate-fill {
  height: 100%;
  background: linear-gradient(90deg, #4caf50 0%, #66bb6a 100%);
  border-radius: 2px;
  transition: width 1s ease;
}

/* 收益总结 */
.revenue-summary {
  display: flex;
  justify-content: space-around;
  padding: 20px;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  border-radius: 16px;
  border: 2px solid #cbd5e1;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
}

.summary-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.summary-label {
  font-size: 14px;
  color: #66bb6a;
  font-weight: 600;
}

.summary-value {
  font-size: 20px;
  font-weight: 800;
  color: #2e7d32;
  font-family: 'Courier New', monospace;
}

.summary-value.positive {
  color: #4caf50;
  animation: positive-glow 2s ease-in-out infinite;
}

.summary-value.forecast {
  color: #ff9800;
  position: relative;
}

.summary-value.forecast::after {
  content: '预测';
  position: absolute;
  top: -20px;
  left: 50%;
  transform: translateX(-50%);
  font-size: 10px;
  color: #ff9800;
  background: rgba(255, 152, 0, 0.1);
  padding: 2px 8px;
  border-radius: 8px;
  font-weight: 500;
}

/* 系统状态卡片 - 深度融入浅绿主题 */
.system-status-card {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 50%, #ecfdf5 100%);
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 12px 40px rgba(34, 197, 94, 0.08), 0 4px 16px rgba(22, 163, 74, 0.06);
  border: 2px solid #dcfce7;
  position: relative;
  overflow: hidden;
}

.status-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.status-indicator {
  display: flex;
  align-items: center;
  gap: 12px;
}

.pulse-dot {
  width: 16px;
  height: 16px;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  border-radius: 50%;
  position: relative;
  animation: pulse-glow 2s infinite;
}

.pulse-dot::before {
  content: '';
  position: absolute;
  top: -4px;
  left: -4px;
  right: -4px;
  bottom: -4px;
  background: inherit;
  border-radius: 50%;
  opacity: 0.3;
  animation: pulse-ring 2s infinite;
}

.status-text {
  font-size: 16px;
  font-weight: 700;
  color: #15803d;
  margin-right: 8px;
}

.status-text-en {
  font-size: 12px;
  color: #22c55e;
  font-weight: 500;
  font-style: italic;
}

.uptime-info {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.uptime-label {
  font-size: 12px;
  color: #86efac;
  margin-bottom: 4px;
}

.uptime-value {
  font-size: 18px;
  font-weight: 800;
  color: #15803d;
  font-family: 'Courier New', monospace;
}

/* 流式数据效果 - 高级绿色主题 */
.data-stream {
  position: relative;
  height: 60px;
  margin: 20px 0;
  overflow: hidden;
  background: linear-gradient(90deg,
    transparent 0%,
    rgba(34, 197, 94, 0.08) 50%,
    transparent 100%
  );
  border-radius: 12px;
}

.stream-line {
  position: absolute;
  top: 50%;
  left: -20px;
  width: 100%;
  height: 2px;
  background: linear-gradient(90deg,
    transparent 0%,
    #16a34a 20%,
    #22c55e 50%,
    #16a34a 80%,
    transparent 100%
  );
  animation: stream-flow 3s linear infinite;
}

.stream-dot {
  position: absolute;
  top: -3px;
  left: 50%;
  width: 8px;
  height: 8px;
  background: #16a34a;
  border-radius: 50%;
  box-shadow: 0 0 12px #16a34a;
  animation: dot-glow 1s ease-in-out infinite alternate;
}

/* 性能指标 */
.performance-metrics {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.perf-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 16px;
  background: rgba(34, 197, 94, 0.05);
  border-radius: 12px;
  transition: all 0.3s ease;
}

.perf-item:hover {
  background: rgba(34, 197, 94, 0.1);
  transform: translateX(4px);
}

.perf-icon {
  font-size: 24px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  border-radius: 10px;
}

.perf-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.perf-label {
  font-size: 13px;
  color: #16a34a;
  font-weight: 600;
}

.perf-bar {
  width: 100%;
  height: 6px;
  background: #dcfce7;
  border-radius: 3px;
  overflow: hidden;
}

.perf-fill {
  height: 100%;
  background: linear-gradient(90deg, #16a34a 0%, #22c55e 100%);
  border-radius: 3px;
  transition: width 0.8s ease;
  animation: bar-glow 2s ease-in-out infinite alternate;
}

.perf-fill.cpu {
  background: linear-gradient(90deg, #ea580c 0%, #f97316 100%);
}

.perf-value {
  font-size: 14px;
  font-weight: 700;
  color: #15803d;
  font-family: 'Courier New', monospace;
}

.network-status {
  display: flex;
  align-items: center;
  gap: 8px;
}

.network-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #10b981;
  animation: pulse-glow 1.5s infinite;
}

.network-text {
  font-size: 14px;
  color: #059669;
  font-weight: 600;
}

/* 欢迎卡片样式 - 高级浅绿主题 */
.welcome-card {
  background: linear-gradient(135deg, #ffffff 0%, #f7fee7 50%, #f0fdf4 100%);
  border-radius: 24px;
  padding: 28px;
  box-shadow: 0 12px 40px rgba(34, 197, 94, 0.06), 0 4px 16px rgba(22, 163, 74, 0.04);
  border: 2px solid #d9f99d;
  position: relative;
  overflow: hidden;
}

.welcome-content {
  display: flex;
  align-items: center;
  gap: 32px;
  position: relative;
  z-index: 2;
}

.welcome-avatar {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  border: 4px solid #bbf7d0;
  box-shadow: 0 8px 24px rgba(34, 197, 94, 0.15);
}

.welcome-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.welcome-avatar:hover img {
  transform: scale(1.1);
}

.avatar-glow {
  position: absolute;
  inset: -8px;
  border-radius: 50%;
  background: linear-gradient(45deg, #16a34a, #22c55e, #4ade80, #16a34a);
  background-size: 400% 400%;
  animation: avatar-glow 3s ease-in-out infinite;
  z-index: -1;
  opacity: 0.3;
}

.welcome-text {
  flex: 1;
}

.welcome-title {
  margin: 0 0 16px 0;
}

.title-main {
  display: block;
  font-size: 36px;
  font-weight: 800;
  background: linear-gradient(135deg, #14532d 0%, #15803d 50%, #16a34a 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 8px;
  animation: title-glow 3s ease-in-out infinite;
}

.title-sub {
  display: block;
  font-size: 18px;
  color: #4ade80;
  font-weight: 500;
  font-style: italic;
  opacity: 0.8;
}

.welcome-subtitle {
  margin: 0 0 24px 0;
  line-height: 1.6;
}

.subtitle-zh {
  display: block;
  font-size: 16px;
  color: #15803d;
  font-weight: 600;
  margin-bottom: 4px;
}

.subtitle-en {
  display: block;
  font-size: 14px;
  color: #22c55e;
  font-weight: 400;
  font-style: italic;
}

.welcome-stats {
  display: flex;
  gap: 32px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 16px 20px;
  background: rgba(34, 197, 94, 0.06);
  border-radius: 16px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.stat-item:hover {
  background: rgba(34, 197, 94, 0.12);
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(34, 197, 94, 0.2);
}

.stat-number {
  font-size: 28px;
  font-weight: 800;
  color: #14532d;
  font-family: 'Courier New', monospace;
  margin-bottom: 4px;
  animation: number-pulse 2s ease-in-out infinite;
}

.stat-label {
  font-size: 12px;
  color: #16a34a;
  font-weight: 600;
  text-align: center;
}

/* 动态粒子背景 */
.particles-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
}

.particle {
  position: absolute;
  width: 4px;
  height: 4px;
  background: linear-gradient(45deg, #16a34a, #22c55e);
  border-radius: 50%;
  animation: particle-float 4s linear infinite;
  opacity: 0.3;
}

/* 快捷操作按钮 */
.quick-actions-welcome {
  display: flex;
  gap: 16px;
  margin-top: 24px;
  justify-content: center;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  border: none;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.action-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s ease;
}

.action-btn:hover::before {
  left: 100%;
}

.action-btn.primary {
  background: linear-gradient(135deg, #4caf50 0%, #66bb6a 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(76, 175, 80, 0.3);
}

.action-btn.primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(76, 175, 80, 0.4);
}

.action-btn.secondary {
  background: linear-gradient(135deg, #2196f3 0%, #42a5f5 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(33, 150, 243, 0.3);
}

.action-btn.secondary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(33, 150, 243, 0.4);
}

.action-btn.accent {
  background: linear-gradient(135deg, #ff9800 0%, #ffb74d 100%);
  color: white;
  box-shadow: 0 4px 16px rgba(255, 152, 0, 0.3);
}

.action-btn.accent:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(255, 152, 0, 0.4);
}

/* 管理员菜单紧凑版 - 一行6个按钮 */
.admin-menu-compact {
  margin-top: 20px;
}

.menu-titles-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  margin-bottom: 8px;
}

.menu-title-group {
  display: flex;
  justify-content: center;
}

.menu-section-title {
  font-size: 11px;
  font-weight: 700;
  color: #64748b;
  margin: 0;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  text-align: center;
}

.menu-buttons-row {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 8px;
}

.menu-btn-small {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 8px 6px;
  border: none;
  border-radius: 8px;
  font-size: 10px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  width: 100%;
  justify-content: center;
  min-height: 50px;
}

.menu-btn-small::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(45deg, transparent 30%, rgba(255, 255, 255, 0.2) 50%, transparent 70%);
  transform: translateX(-100%);
  transition: transform 0.4s ease;
}

.menu-btn-small:hover::before {
  transform: translateX(100%);
}

.menu-btn-small i {
  font-size: 14px;
}

.menu-btn-small span {
  font-size: 10px;
  text-align: center;
  line-height: 1.2;
}

/* 账户管理和系统功能按钮样式 */

.menu-btn-small.profile-compact {
  background: linear-gradient(135deg, #06b6d4 0%, #67e8f9 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(6, 182, 212, 0.2);
}

.menu-btn-small.profile-compact:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(6, 182, 212, 0.3);
}

.menu-btn-small.settings-compact {
  background: linear-gradient(135deg, #64748b 0%, #94a3b8 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(100, 116, 139, 0.2);
}

.menu-btn-small.settings-compact:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.3);
}

.menu-btn-small.security-compact {
  background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(245, 158, 11, 0.2);
}

.menu-btn-small.security-compact:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.3);
}

.menu-btn-small.preferences-compact {
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.2);
}

.menu-btn-small.preferences-compact:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
}

.menu-btn-small.help-compact {
  background: linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(139, 92, 246, 0.2);
}

.menu-btn-small.help-compact:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(139, 92, 246, 0.3);
}

.menu-btn-small.logout-compact {
  background: linear-gradient(135deg, #ef4444 0%, #f87171 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.2);
}

.menu-btn-small.logout-compact:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

/* 动画关键帧 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes pulse-glow {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 0 8px rgba(22, 163, 74, 0.6);
  }
  50% {
    transform: scale(1.1);
    box-shadow: 0 0 16px rgba(22, 163, 74, 0.8);
  }
}

@keyframes pulse-ring {
  0% {
    transform: scale(1);
    opacity: 0.3;
  }
  100% {
    transform: scale(2);
    opacity: 0;
  }
}

@keyframes stream-flow {
  0% {
    transform: translateX(-100%);
  }
  100% {
    transform: translateX(100%);
  }
}

@keyframes dot-glow {
  0% {
    box-shadow: 0 0 8px #16a34a;
    transform: scale(1);
  }
  100% {
    box-shadow: 0 0 16px #16a34a, 0 0 24px #16a34a;
    transform: scale(1.2);
  }
}

@keyframes bar-glow {
  0% {
    box-shadow: 0 0 4px rgba(22, 163, 74, 0.3);
  }
  100% {
    box-shadow: 0 0 8px rgba(22, 163, 74, 0.6);
  }
}

@keyframes avatar-glow {
  0%, 100% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
}

@keyframes title-glow {
  0%, 100% {
    text-shadow: 0 0 10px rgba(22, 163, 74, 0.3);
  }
  50% {
    text-shadow: 0 0 20px rgba(22, 163, 74, 0.6);
  }
}

@keyframes number-pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

@keyframes particle-float {
  0% {
    transform: translateY(100vh) rotate(0deg);
    opacity: 0;
  }
  10% {
    opacity: 0.6;
  }
  90% {
    opacity: 0.6;
  }
  100% {
    transform: translateY(-100px) rotate(360deg);
    opacity: 0;
  }
}

/* 收益相关动画 */
@keyframes revenue-glow {
  0%, 100% {
    text-shadow: 0 0 20px rgba(255, 107, 53, 0.3);
  }
  50% {
    text-shadow: 0 0 30px rgba(255, 107, 53, 0.6), 0 0 40px rgba(247, 147, 30, 0.4);
  }
}

@keyframes icon-bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-4px);
  }
}

@keyframes amount-pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.02);
  }
}

@keyframes trend-bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-2px);
  }
}

@keyframes bar-grow {
  0% {
    transform: scaleY(0.3);
  }
  50% {
    transform: scaleY(1);
  }
  100% {
    transform: scaleY(0.7);
  }
}

@keyframes ring-progress {
  from {
    stroke-dashoffset: 283;
  }
  to {
    stroke-dashoffset: calc(283 - 283 * var(--progress, 0) / 100);
  }
}

@keyframes pulse-expand {
  0% {
    transform: translate(-50%, -50%) scale(1);
    opacity: 1;
  }
  100% {
    transform: translate(-50%, -50%) scale(3);
    opacity: 0;
  }
}

@keyframes flow-move {
  0%, 100% {
    transform: translateX(0) scale(1);
    opacity: 0.6;
  }
  50% {
    transform: translateX(10px) scale(1.2);
    opacity: 1;
  }
}

@keyframes progress-glow {
  0% {
    box-shadow: 0 0 5px rgba(33, 150, 243, 0.3);
  }
  100% {
    box-shadow: 0 0 15px rgba(33, 150, 243, 0.6);
  }
}

@keyframes positive-glow {
  0%, 100% {
    text-shadow: 0 0 10px rgba(76, 175, 80, 0.3);
  }
  50% {
    text-shadow: 0 0 20px rgba(76, 175, 80, 0.6);
  }
}

/* 增强的核心指标样式 */
.core-metrics-enhanced {
  margin-bottom: 40px;
  animation: fadeInUp 1.2s ease-out 0.4s both;
}

.section-header-enhanced {
  margin-bottom: 32px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.title-group {
  display: flex;
  align-items: center;
  gap: 20px;
}

.title-icon {
  position: relative;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-wrapper {
  font-size: 32px;
  animation: icon-float 3s ease-in-out infinite;
}

.title-text h2.section-title-enhanced {
  font-size: 32px;
  font-weight: 800;
  background: linear-gradient(135deg, #14532d 0%, #16a34a 50%, #22c55e 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 8px 0;
  animation: title-shimmer 3s ease-in-out infinite;
}

.section-subtitle {
  font-size: 16px;
  color: #22c55e;
  margin: 0;
  font-style: italic;
  opacity: 0.8;
}

.metric-period-enhanced {
  display: flex;
  gap: 8px;
  background: rgba(34, 197, 94, 0.05);
  padding: 8px;
  border-radius: 16px;
  border: 2px solid rgba(34, 197, 94, 0.1);
}

.period-btn-enhanced {
  position: relative;
  padding: 12px 24px;
  border: none;
  border-radius: 12px;
  background: transparent;
  color: #16a34a;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.period-btn-enhanced:hover {
  color: #ffffff;
  transform: translateY(-2px);
}

.period-btn-enhanced.period-active-enhanced {
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: #ffffff;
  box-shadow: 0 4px 16px rgba(22, 163, 74, 0.3);
}

.period-glow {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
  border-radius: 12px;
  z-index: -1;
}

.period-btn-enhanced:hover .period-glow {
  opacity: 1;
}

.header-decoration {
  display: flex;
  align-items: center;
  gap: 16px;
}

.decoration-line {
  width: 200px;
  height: 2px;
  background: linear-gradient(90deg, transparent 0%, #22c55e 50%, transparent 100%);
  animation: line-glow 2s ease-in-out infinite;
}

.decoration-dots {
  display: flex;
  gap: 8px;
}

.decoration-dots .dot {
  width: 8px;
  height: 8px;
  background: #22c55e;
  border-radius: 50%;
  animation: dot-pulse 1.5s ease-in-out infinite;
}

/* 精简的一行5个指标布局 */
.metrics-row-compact {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.metric-card-compact {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 12px;
  padding: 16px;
  border: 2px solid #dcfce7;
  text-align: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  animation: card-enter 0.6s ease-out both;
}

.metric-card-compact:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(34, 197, 94, 0.15);
  border-color: #bbf7d0;
}

.metric-icon-compact {
  font-size: 24px;
  margin-bottom: 8px;
  animation: icon-bounce 2s ease-in-out infinite;
}

.metric-value-compact {
  font-size: 20px;
  font-weight: 800;
  color: #14532d;
  font-family: 'Courier New', monospace;
  margin-bottom: 4px;
  animation: value-glow 3s ease-in-out infinite;
}

.metric-label-compact {
  font-size: 12px;
  font-weight: 600;
  color: #15803d;
  margin-bottom: 4px;
}

.metric-trend-compact {
  font-size: 11px;
  font-weight: 700;
  padding: 2px 6px;
  border-radius: 6px;
  background: rgba(34, 197, 94, 0.1);
}

.metric-trend-compact.trend-positive {
  color: #16a34a;
}

.metric-card-enhanced {
  position: relative;
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 20px;
  padding: 28px;
  border: 2px solid #dcfce7;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  overflow: hidden;
  animation: card-enter 0.6s ease-out both;
}

.metric-card-enhanced:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(34, 197, 94, 0.15);
  border-color: #bbf7d0;
}

.card-bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.bg-pattern {
  position: absolute;
  top: -50%;
  right: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(34, 197, 94, 0.03) 0%, transparent 70%);
  animation: pattern-rotate 20s linear infinite;
}

.bg-glow {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(34, 197, 94, 0.05) 0%, transparent 50%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.metric-card-enhanced:hover .bg-glow {
  opacity: 1;
}

.metric-header-enhanced {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.metric-icon-enhanced {
  position: relative;
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 16px;
  overflow: hidden;
}

.metric-icon-enhanced.icon-users .icon-bg {
  background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
}

.metric-icon-enhanced.icon-active .icon-bg {
  background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
}

.metric-icon-enhanced.icon-content .icon-bg {
  background: linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%);
}

.metric-icon-enhanced.icon-rating .icon-bg {
  background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);
}

.metric-icon-enhanced.icon-conversion .icon-bg {
  background: linear-gradient(135deg, #ef4444 0%, #f87171 100%);
}

.metric-icon-enhanced.icon-speed .icon-bg {
  background: linear-gradient(135deg, #06b6d4 0%, #67e8f9 100%);
}

.icon-bg {
  position: absolute;
  inset: 0;
  border-radius: 16px;
  opacity: 0.1;
}

.icon-content {
  font-size: 28px;
  position: relative;
  z-index: 2;
  animation: icon-bounce 2s ease-in-out infinite;
}

.icon-pulse {
  position: absolute;
  inset: -4px;
  border-radius: 20px;
  border: 2px solid rgba(34, 197, 94, 0.3);
  animation: icon-pulse-anim 2s ease-in-out infinite;
}

.metric-trend-enhanced {
  position: relative;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 700;
  overflow: hidden;
}

.metric-trend-enhanced.trend-positive {
  color: #16a34a;
  background: rgba(34, 197, 94, 0.1);
}

.trend-icon {
  animation: trend-bounce 1.5s ease-in-out infinite;
}

.trend-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(34, 197, 94, 0.1) 0%, rgba(34, 197, 94, 0.05) 100%);
  border-radius: 12px;
}

.metric-value-enhanced {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 16px;
}

.value-number {
  font-size: 42px;
  font-weight: 800;
  color: #14532d;
  font-family: 'Courier New', monospace;
  animation: value-glow 3s ease-in-out infinite;
}

.value-unit {
  font-size: 18px;
  color: #16a34a;
  font-weight: 600;
}

.metric-info-enhanced {
  margin-bottom: 20px;
}

.metric-label-enhanced {
  font-size: 16px;
  font-weight: 700;
  color: #15803d;
  margin-bottom: 4px;
}

.metric-description {
  font-size: 13px;
  color: #22c55e;
  opacity: 0.8;
}

.metric-mini-chart {
  height: 40px;
  margin-bottom: 16px;
  position: relative;
  overflow: hidden;
  border-radius: 8px;
  background: rgba(34, 197, 94, 0.05);
}

.chart-bars {
  display: flex;
  align-items: end;
  height: 100%;
  gap: 2px;
  padding: 8px;
}

.chart-bar {
  flex: 1;
  background: linear-gradient(to top, #16a34a, #22c55e);
  border-radius: 2px 2px 0 0;
  animation: bar-dance 2s ease-in-out infinite;
  min-height: 4px;
}

.hover-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(34, 197, 94, 0.9) 0%, rgba(22, 163, 74, 0.9) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all 0.3s ease;
  border-radius: 20px;
}

.metric-card-enhanced:hover .hover-overlay {
  opacity: 1;
}

.hover-content {
  display: flex;
  align-items: center;
  gap: 12px;
  color: white;
  font-weight: 700;
  font-size: 16px;
}

.hover-arrow {
  transition: transform 0.3s ease;
}

.metric-card-enhanced:hover .hover-arrow {
  transform: translateX(4px);
}

/* 增强的图表容器样式 */
.chart-container-enhanced {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 24px;
  padding: 32px;
  border: 2px solid #dcfce7;
  box-shadow: 0 12px 40px rgba(34, 197, 94, 0.08);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.chart-container-enhanced:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 50px rgba(34, 197, 94, 0.12);
}

.chart-header-enhanced {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 28px;
}

.chart-title-group {
  display: flex;
  align-items: center;
  gap: 16px;
}

.chart-icon {
  position: relative;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-icon .icon-bg {
  font-size: 24px;
  animation: chart-icon-float 3s ease-in-out infinite;
}

.chart-icon .icon-pulse {
  position: absolute;
  inset: -4px;
  border: 2px solid rgba(34, 197, 94, 0.3);
  border-radius: 50%;
  animation: icon-pulse-anim 2s ease-in-out infinite;
}

.chart-title-content h3.chart-title-enhanced {
  font-size: 24px;
  font-weight: 800;
  color: #14532d;
  margin: 0 0 4px 0;
}

.chart-subtitle {
  font-size: 14px;
  color: #22c55e;
  margin: 0;
  font-style: italic;
}

.chart-range-enhanced {
  display: flex;
  gap: 8px;
  background: rgba(34, 197, 94, 0.05);
  padding: 6px;
  border-radius: 12px;
}

.range-btn-enhanced {
  position: relative;
  padding: 8px 16px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: #16a34a;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  overflow: hidden;
}

.range-btn-enhanced.active-range-enhanced {
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(22, 163, 74, 0.3);
}

.btn-glow {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
  border-radius: 8px;
  z-index: -1;
}

.range-btn-enhanced:hover .btn-glow {
  opacity: 1;
}

.range-btn-enhanced:hover {
  color: white;
}

.chart-content-enhanced {
  position: relative;
  min-height: 300px;
}

.chart-area {
  width: 100%;
  height: 300px;
  border-radius: 12px;
  background: rgba(34, 197, 94, 0.02);
}

.chart-overlay {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.data-points {
  position: relative;
  width: 100%;
  height: 100%;
}

.data-point {
  position: absolute;
  width: 8px;
  height: 8px;
  background: #22c55e;
  border-radius: 50%;
  animation: data-point-pulse 2s ease-in-out infinite;
  box-shadow: 0 0 12px rgba(34, 197, 94, 0.6);
}

.chart-stats {
  display: flex;
  justify-content: space-around;
  margin-top: 20px;
  padding: 16px;
  background: rgba(34, 197, 94, 0.05);
  border-radius: 12px;
}

.chart-stats .stat-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chart-stats .stat-icon {
  font-size: 20px;
  animation: stat-bounce 2s ease-in-out infinite;
}

.chart-stats .stat-info {
  display: flex;
  flex-direction: column;
}

.chart-stats .stat-value {
  font-size: 18px;
  font-weight: 800;
  color: #14532d;
  font-family: 'Courier New', monospace;
}

.chart-stats .stat-label {
  font-size: 12px;
  color: #16a34a;
  font-weight: 600;
}

.filter-select-enhanced {
  padding: 8px 16px;
  border: 2px solid #dcfce7;
  border-radius: 8px;
  background: white;
  color: #16a34a;
  font-weight: 600;
  cursor: pointer;
  appearance: none;
  position: relative;
}

.chart-filters-enhanced {
  position: relative;
  display: flex;
  align-items: center;
}

.select-arrow {
  position: absolute;
  right: 12px;
  pointer-events: none;
  color: #16a34a;
}

/* AI智能分析区域样式 */
.ai-insights-section {
  margin-top: 40px;
  padding: 32px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 24px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 12px 40px rgba(100, 116, 139, 0.08);
  position: relative;
  overflow: hidden;
}

.ai-insights-section::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #3b82f6 0%, #8b5cf6 50%, #06b6d4 100%);
}

.ai-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.ai-title-group {
  display: flex;
  align-items: center;
  gap: 20px;
}

.ai-icon {
  position: relative;
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.ai-brain {
  font-size: 36px;
  animation: brain-pulse 2s ease-in-out infinite;
}

.ai-sparkles {
  position: absolute;
  inset: -20px;
}

.sparkle {
  position: absolute;
  font-size: 12px;
  animation: sparkle-twinkle 3s ease-in-out infinite;
}

.sparkle:nth-child(1) { top: 0; left: 50%; }
.sparkle:nth-child(2) { top: 20%; right: 0; }
.sparkle:nth-child(3) { top: 50%; right: -10px; }
.sparkle:nth-child(4) { bottom: 20%; right: 0; }
.sparkle:nth-child(5) { bottom: 0; left: 50%; }
.sparkle:nth-child(6) { bottom: 20%; left: 0; }
.sparkle:nth-child(7) { top: 50%; left: -10px; }
.sparkle:nth-child(8) { top: 20%; left: 0; }

.ai-title-content h3.ai-title {
  font-size: 28px;
  font-weight: 800;
  background: linear-gradient(135deg, #3b82f6 0%, #8b5cf6 50%, #06b6d4 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 8px 0;
  animation: ai-title-glow 3s ease-in-out infinite;
}

.ai-subtitle {
  font-size: 16px;
  color: #64748b;
  margin: 0;
  font-style: italic;
}

.ai-status {
  display: flex;
  flex-direction: column;
  gap: 12px;
  align-items: flex-end;
}

.status-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-dot {
  width: 12px;
  height: 12px;
  background: #10b981;
  border-radius: 50%;
  animation: status-pulse 1.5s ease-in-out infinite;
}

.status-text {
  font-size: 14px;
  color: #10b981;
  font-weight: 600;
}

.analysis-progress {
  display: flex;
  flex-direction: column;
  gap: 4px;
  align-items: flex-end;
}

.progress-bar {
  width: 200px;
  height: 6px;
  background: #e2e8f0;
  border-radius: 3px;
  overflow: hidden;
}

.progress-fill {
  width: 98%;
  height: 100%;
  background: linear-gradient(90deg, #3b82f6 0%, #8b5cf6 100%);
  border-radius: 3px;
  animation: progress-glow 2s ease-in-out infinite;
}

.progress-text {
  font-size: 12px;
  color: #64748b;
  font-weight: 600;
}

.ai-insights-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 24px;
  margin-bottom: 32px;
}

.insight-card {
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 20px;
  padding: 28px;
  border: 2px solid #e2e8f0;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.insight-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 40px rgba(100, 116, 139, 0.15);
}

.insight-card.user-insight {
  border-left: 4px solid #3b82f6;
}

.insight-card.health-insight {
  border-left: 4px solid #10b981;
}

.insight-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.insight-icon {
  position: relative;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  background: rgba(59, 130, 246, 0.1);
}

.insight-icon .icon-wrapper {
  font-size: 24px;
  animation: insight-icon-bounce 2s ease-in-out infinite;
}

.insight-icon .icon-glow {
  position: absolute;
  inset: -4px;
  border: 2px solid rgba(59, 130, 246, 0.3);
  border-radius: 16px;
  animation: icon-pulse-anim 2s ease-in-out infinite;
}

.insight-title h4 {
  font-size: 18px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 4px 0;
}

.insight-category {
  font-size: 12px;
  color: #64748b;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.insight-score {
  margin-left: auto;
}

.score-circle {
  position: relative;
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: conic-gradient(from 0deg, #3b82f6 0deg 306deg, #e2e8f0 306deg 360deg);
  animation: score-rotate 3s ease-in-out infinite;
}

.score-text {
  position: absolute;
  font-size: 16px;
  font-weight: 800;
  color: #1e293b;
}

.insight-content {
  margin-bottom: 20px;
}

.insight-points {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 20px;
}

.point-item {
  display: flex;
  gap: 12px;
  padding: 16px;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.point-item.positive {
  background: rgba(16, 185, 129, 0.05);
  border-left: 3px solid #10b981;
}

.point-item.warning {
  background: rgba(245, 158, 11, 0.05);
  border-left: 3px solid #f59e0b;
}

.point-item.info {
  background: rgba(59, 130, 246, 0.05);
  border-left: 3px solid #3b82f6;
}

.point-item:hover {
  transform: translateX(4px);
}

.point-icon {
  font-size: 20px;
  animation: point-bounce 2s ease-in-out infinite;
}

.point-text strong {
  display: block;
  font-size: 14px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 4px;
}

.point-text p {
  font-size: 13px;
  color: #64748b;
  margin: 0;
  line-height: 1.5;
}

.insight-recommendation {
  padding: 16px;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.05) 0%, rgba(139, 92, 246, 0.05) 100%);
  border-radius: 12px;
  border: 1px solid rgba(59, 130, 246, 0.1);
}

.rec-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.rec-header i {
  color: #3b82f6;
  animation: lightbulb-glow 2s ease-in-out infinite;
}

.rec-header span {
  font-size: 14px;
  font-weight: 700;
  color: #3b82f6;
}

.insight-recommendation p {
  font-size: 13px;
  color: #475569;
  margin: 0;
  line-height: 1.6;
}

/* AI总结区域 */
.ai-summary {
  background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
  border-radius: 16px;
  padding: 24px;
  border: 2px solid #cbd5e1;
}

.summary-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.summary-icon {
  position: relative;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-brain {
  font-size: 28px;
  animation: brain-think 3s ease-in-out infinite;
}

.thinking-dots {
  position: absolute;
  top: -8px;
  right: -8px;
  display: flex;
  gap: 2px;
}

.thinking-dots .dot {
  width: 4px;
  height: 4px;
  background: #64748b;
  border-radius: 50%;
  animation: thinking-pulse 1.5s ease-in-out infinite;
}

.thinking-dots .dot:nth-child(2) {
  animation-delay: 0.2s;
}

.thinking-dots .dot:nth-child(3) {
  animation-delay: 0.4s;
}

.summary-title {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.summary-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.summary-stats {
  display: flex;
  justify-content: space-around;
  padding: 20px;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 12px;
}

.summary-stats .stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.summary-stats .stat-number {
  font-size: 24px;
  font-weight: 800;
  color: #1e293b;
  font-family: 'Courier New', monospace;
  animation: summary-number-pulse 2s ease-in-out infinite;
}

.summary-stats .stat-label {
  font-size: 12px;
  color: #64748b;
  font-weight: 600;
  text-align: center;
}

.summary-text p {
  font-size: 14px;
  color: #475569;
  line-height: 1.6;
  margin: 0;
  text-align: justify;
}

/* 新增动画关键帧 */
@keyframes icon-float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-8px);
  }
}

@keyframes title-shimmer {
  0%, 100% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
}

@keyframes line-glow {
  0%, 100% {
    opacity: 0.5;
  }
  50% {
    opacity: 1;
  }
}

@keyframes dot-pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.7;
  }
  50% {
    transform: scale(1.2);
    opacity: 1;
  }
}

@keyframes card-enter {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes pattern-rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

@keyframes icon-bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-4px);
  }
}

@keyframes icon-pulse-anim {
  0%, 100% {
    transform: scale(1);
    opacity: 0.7;
  }
  50% {
    transform: scale(1.1);
    opacity: 1;
  }
}

@keyframes trend-bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-2px);
  }
}

@keyframes value-glow {
  0%, 100% {
    text-shadow: 0 0 10px rgba(20, 83, 45, 0.3);
  }
  50% {
    text-shadow: 0 0 20px rgba(20, 83, 45, 0.6);
  }
}

@keyframes bar-dance {
  0%, 100% {
    transform: scaleY(0.8);
  }
  50% {
    transform: scaleY(1);
  }
}

@keyframes chart-icon-float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-6px) rotate(5deg);
  }
}

@keyframes data-point-pulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.8;
  }
  50% {
    transform: scale(1.3);
    opacity: 1;
  }
}

@keyframes stat-bounce {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

@keyframes brain-pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

@keyframes sparkle-twinkle {
  0%, 100% {
    opacity: 0.3;
    transform: scale(0.8);
  }
  50% {
    opacity: 1;
    transform: scale(1.2);
  }
}

@keyframes ai-title-glow {
  0%, 100% {
    background-position: 0% 50%;
  }
  50% {
    background-position: 100% 50%;
  }
}

@keyframes status-pulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 0 8px rgba(16, 185, 129, 0.6);
  }
  50% {
    transform: scale(1.1);
    box-shadow: 0 0 16px rgba(16, 185, 129, 0.8);
  }
}

@keyframes progress-glow {
  0%, 100% {
    box-shadow: 0 0 5px rgba(59, 130, 246, 0.3);
  }
  50% {
    box-shadow: 0 0 15px rgba(59, 130, 246, 0.6);
  }
}

@keyframes insight-icon-bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-3px);
  }
}

@keyframes score-rotate {
  0%, 100% {
    transform: rotate(0deg);
  }
  50% {
    transform: rotate(5deg);
  }
}

@keyframes point-bounce {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

@keyframes lightbulb-glow {
  0%, 100% {
    color: #3b82f6;
  }
  50% {
    color: #fbbf24;
    text-shadow: 0 0 8px rgba(251, 191, 36, 0.6);
  }
}

@keyframes brain-think {
  0%, 100% {
    transform: scale(1) rotate(0deg);
  }
  50% {
    transform: scale(1.05) rotate(2deg);
  }
}

@keyframes thinking-pulse {
  0%, 100% {
    opacity: 0.3;
    transform: scale(0.8);
  }
  50% {
    opacity: 1;
    transform: scale(1.2);
  }
}

@keyframes summary-number-pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

/* 紧凑布局样式 */
.data-visualization-compact {
  margin-bottom: 24px;
}

.charts-row-compact {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.chart-container-compact {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 16px;
  padding: 20px;
  border: 2px solid #dcfce7;
  box-shadow: 0 8px 24px rgba(34, 197, 94, 0.08);
  transition: all 0.3s ease;
}

.chart-container-compact:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 32px rgba(34, 197, 94, 0.12);
}

.chart-header-compact {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.chart-title-group-compact {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chart-icon-compact {
  font-size: 20px;
  animation: icon-bounce 2s ease-in-out infinite;
}

.chart-title-compact {
  font-size: 16px;
  font-weight: 700;
  color: #14532d;
  margin: 0;
}

.chart-range-compact {
  display: flex;
  gap: 4px;
}

.range-btn-compact {
  padding: 4px 12px;
  border: none;
  border-radius: 6px;
  background: rgba(34, 197, 94, 0.1);
  color: #16a34a;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
}

.range-btn-compact.active-range-compact {
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: white;
}

.chart-filters-compact {
  position: relative;
}

.filter-select-compact {
  padding: 4px 12px;
  border: 1px solid #dcfce7;
  border-radius: 6px;
  background: white;
  color: #16a34a;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
}

.chart-content-compact {
  position: relative;
}

.chart-area-compact {
  width: 100%;
  height: 200px;
  border-radius: 8px;
  background: rgba(34, 197, 94, 0.02);
}

.chart-stats-compact {
  display: flex;
  justify-content: space-around;
  margin-top: 12px;
  padding: 8px;
  background: rgba(34, 197, 94, 0.05);
  border-radius: 8px;
}

.stat-item-compact {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.stat-icon-compact {
  font-size: 14px;
}

.stat-value-compact {
  font-size: 14px;
  font-weight: 700;
  color: #14532d;
  font-family: 'Courier New', monospace;
}

.stat-label-compact {
  font-size: 10px;
  color: #16a34a;
  font-weight: 600;
}

/* AI分析和关键指标并排布局 */
.ai-and-metrics-row {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 24px;
  margin-bottom: 24px;
}

.ai-insights-section-compact {
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 16px;
  padding: 20px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 8px 24px rgba(100, 116, 139, 0.08);
}

.ai-header-compact {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.ai-title-group-compact {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ai-icon-compact {
  font-size: 24px;
  animation: brain-pulse 2s ease-in-out infinite;
}

.ai-title-compact {
  font-size: 18px;
  font-weight: 700;
  background: linear-gradient(135deg, #3b82f6 0%, #8b5cf6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0;
}

.ai-status-compact {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-indicator-compact {
  display: flex;
  align-items: center;
  gap: 6px;
}

.status-dot-compact {
  width: 8px;
  height: 8px;
  background: #10b981;
  border-radius: 50%;
  animation: status-pulse 1.5s ease-in-out infinite;
}

.status-text-compact {
  font-size: 12px;
  color: #10b981;
  font-weight: 600;
}

.ai-insights-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.insight-card-compact {
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 12px;
  padding: 16px;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
}

.insight-card-compact:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(100, 116, 139, 0.15);
}

.insight-card-compact.user-insight {
  border-left: 3px solid #3b82f6;
}

.insight-card-compact.health-insight {
  border-left: 3px solid #10b981;
}

.insight-header-compact {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.insight-icon-compact {
  font-size: 20px;
  animation: insight-icon-bounce 2s ease-in-out infinite;
}

.insight-title-compact h4 {
  font-size: 14px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.insight-score-compact {
  font-size: 16px;
  font-weight: 800;
  color: #3b82f6;
  font-family: 'Courier New', monospace;
}

/* 增强的AI分析内容样式 */
.insight-content-enhanced {
  margin-bottom: 16px;
}

.insight-points-enhanced {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;
}

.point-item-enhanced {
  display: flex;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.point-item-enhanced.positive {
  background: rgba(16, 185, 129, 0.08);
  border-left: 3px solid #10b981;
}

.point-item-enhanced.warning {
  background: rgba(245, 158, 11, 0.08);
  border-left: 3px solid #f59e0b;
}

.point-item-enhanced.info {
  background: rgba(59, 130, 246, 0.08);
  border-left: 3px solid #3b82f6;
}

.point-item-enhanced:hover {
  transform: translateX(4px);
}

.point-icon-enhanced {
  font-size: 16px;
  animation: point-bounce 2s ease-in-out infinite;
  margin-top: 2px;
}

.point-text-enhanced strong {
  display: block;
  font-size: 14px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 4px;
}

.point-text-enhanced p {
  font-size: 13px;
  color: #64748b;
  margin: 0;
  line-height: 1.5;
}

.insight-recommendation-enhanced {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.08) 0%, rgba(139, 92, 246, 0.08) 100%);
  border-radius: 8px;
  border: 1px solid rgba(59, 130, 246, 0.15);
  align-items: flex-start;
}

.rec-icon-enhanced {
  font-size: 16px;
  color: #3b82f6;
  margin-top: 2px;
  animation: lightbulb-glow 2s ease-in-out infinite;
}

.insight-recommendation-enhanced p {
  font-size: 13px;
  color: #475569;
  margin: 0;
  line-height: 1.6;
  font-weight: 500;
}

/* 关键业务指标紧凑版 */
.key-metrics-section-compact {
  background: linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%);
  border-radius: 16px;
  padding: 20px;
  border: 2px solid #dcfce7;
  box-shadow: 0 8px 24px rgba(34, 197, 94, 0.08);
}

.key-header-compact {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.key-icon-compact {
  font-size: 20px;
  animation: icon-bounce 2s ease-in-out infinite;
}

.key-title-compact {
  font-size: 16px;
  font-weight: 700;
  color: #14532d;
  margin: 0;
}

.indicators-grid-compact {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.indicator-card-compact {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(34, 197, 94, 0.05);
  border-radius: 8px;
  transition: all 0.3s ease;
}

.indicator-card-compact:hover {
  background: rgba(34, 197, 94, 0.1);
  transform: translateX(2px);
}

.indicator-icon-compact {
  font-size: 20px;
  animation: icon-bounce 2s ease-in-out infinite;
}

.indicator-info-compact {
  flex: 1;
}

.indicator-value-compact {
  font-size: 18px;
  font-weight: 800;
  color: #14532d;
  font-family: 'Courier New', monospace;
  margin-bottom: 2px;
}

.indicator-label-compact {
  font-size: 11px;
  color: #16a34a;
  font-weight: 600;
  margin-bottom: 2px;
}

.indicator-trend-compact {
  font-size: 10px;
  font-weight: 600;
}

.indicator-trend-compact.trend-up {
  color: #16a34a;
}

.indicator-trend-compact.trend-down {
  color: #dc2626;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .charts-row-compact {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .ai-and-metrics-row {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .ai-insights-row {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .indicators-grid-compact {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .metrics-row-compact {
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
  }
}

@media (max-width: 768px) {
  .chart-area-compact {
    height: 150px;
  }

  .chart-stats-compact {
    flex-direction: column;
    gap: 8px;
  }

  .stat-item-compact {
    flex-direction: row;
    justify-content: space-between;
  }

  .metrics-row-compact {
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }

  .metric-card-compact {
    padding: 12px;
  }

  .metric-icon-compact {
    font-size: 20px;
    margin-bottom: 6px;
  }

  .metric-value-compact {
    font-size: 16px;
  }

  .metric-label-compact {
    font-size: 11px;
  }
}

@media (max-width: 480px) {
  .metrics-row-compact {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .metric-card-compact {
    padding: 10px;
  }
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .welcome-section {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .welcome-content {
    flex-direction: column;
    text-align: center;
    gap: 24px;
  }

  .welcome-stats {
    justify-content: center;
    gap: 20px;
  }

  .menu-buttons-row {
    grid-template-columns: repeat(3, 1fr);
    gap: 6px;
  }

  .menu-titles-row {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .menu-btn-small {
    padding: 6px 4px;
    min-height: 45px;
  }

  .menu-btn-small i {
    font-size: 12px;
  }

  .menu-btn-small span {
    font-size: 9px;
  }

  .revenue-grid {
    grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
    gap: 20px;
  }

  .revenue-summary {
    flex-direction: column;
    gap: 16px;
  }
}

@media (max-width: 768px) {
  .welcome-avatar {
    width: 80px;
    height: 80px;
  }

  .title-main {
    font-size: 28px;
  }

  .welcome-stats {
    flex-direction: column;
    gap: 16px;
  }

  .performance-metrics {
    gap: 12px;
  }

  .perf-item {
    padding: 10px 12px;
  }

  .menu-buttons-row {
    grid-template-columns: repeat(2, 1fr);
    gap: 4px;
  }

  .menu-btn-small {
    padding: 5px 3px;
    min-height: 40px;
  }

  .menu-btn-small i {
    font-size: 11px;
  }

  .menu-btn-small span {
    font-size: 8px;
  }
}

@media (max-width: 480px) {
  .menu-buttons-row {
    grid-template-columns: 1fr;
    gap: 6px;
  }

  .menu-btn-small {
    padding: 8px 12px;
    min-height: 35px;
    flex-direction: row;
    gap: 8px;
  }

  .menu-btn-small i {
    font-size: 12px;
  }

  .menu-btn-small span {
    font-size: 10px;
  }
}

/* 顶部导航栏样式 */
.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e2e8f0;
  position: relative;
  z-index: 10;
  transition: all 0.3s ease;
}

.dashboard-header.scrolled {
  background: white;
  padding-top: 15px;
  padding-bottom: 15px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.dashboard-title {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.dashboard-subtitle {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #e2e8f0;
  transition: all 0.3s ease;
}

.user-avatar:hover {
  transform: scale(1.05);
}

.user-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.user-name {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.user-status {
  font-size: 12px;
  color: #10b981;
  display: flex;
  align-items: center;
  gap: 4px;
  margin: 0;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
}

.online {
  background-color: #10b981;
}

.offline {
  background-color: #64748b;
}

.system-status-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-text {
  font-size: 14px;
  color: #334155;
}

/* 快捷操作栏样式 */
.quick-actions {
  display: flex;
  gap: 16px;
  margin-bottom: 30px;
}

.action-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100px;
  height: 80px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
  z-index: 1;
}

.action-btn::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  transform: scaleX(0);
  transform-origin: left;
  transition: transform 0.3s ease;
  z-index: -1;
}

.action-btn:nth-child(1)::after {
  background: linear-gradient(90deg, #3b82f6, #2563eb);
}
.action-btn:nth-child(2)::after {
  background: linear-gradient(90deg, #10b981, #059669);
}
.action-btn:nth-child(3)::after {
  background: linear-gradient(90deg, #f59e0b, #d97706);
}
.action-btn:nth-child(4)::after {
  background: linear-gradient(90deg, #8b5cf6, #7c3aed);
}
.action-btn:nth-child(5)::after {
  background: linear-gradient(90deg, #6b7280, #4b5563);
}

.action-btn:hover::after, .btn-active::after {
  transform: scaleX(1);
}

.action-btn:hover, .btn-active {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
}

.action-icon {
  font-size: 24px;
  color: #334155;
  margin-bottom: 6px;
  transition: all 0.3s ease;
}

.btn-active .action-icon {
  color: #3b82f6;
}

.action-text {
  font-size: 12px;
  color: #64748b;
  transition: all 0.3s ease;
}

.btn-active .action-text {
  color: #3b82f6;
  font-weight: 500;
}

/* 核心指标区域样式 */
.core-metrics {
  margin-bottom: 40px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.section-title {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
  position: relative;
  display: inline-block;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 0;
  width: 40px;
  height: 3px;
  background: linear-gradient(90deg, #3b82f6, #10b981);
  border-radius: 3px;
}

.metric-period {
  display: flex;
  gap: 8px;
}

.period-btn {
  padding: 4px 12px;
  font-size: 12px;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
  background-color: white;
  color: #64748b;
  cursor: pointer;
  transition: all 0.3s ease;
}

.period-btn:hover, .period-active {
  border-color: #3b82f6;
  color: #3b82f6;
}

.period-active {
  background-color: rgba(59, 130, 246, 0.1);
  border-color: #3b82f6;
}

.metrics-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  width: 100%;
  max-width: 100%;
}

.metric-card {
  background: white;
  border-radius: 10px;
  padding: 16px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  height: 140px;
  position: relative;
  overflow: hidden;
}

.metric-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 3px;
}

.metric-card:nth-child(1)::before {
  background: linear-gradient(90deg, #3b82f6, #2563eb);
}
.metric-card:nth-child(2)::before {
  background: linear-gradient(90deg, #10b981, #059669);
}
.metric-card:nth-child(3)::before {
  background: linear-gradient(90deg, #f59e0b, #d97706);
}
.metric-card:nth-child(4)::before {
  background: linear-gradient(90deg, #8b5cf6, #7c3aed);
}
.metric-card:nth-child(5)::before {
  background: linear-gradient(90deg, #6b7280, #4b5563);
}
.metric-card:nth-child(6)::before {
  background: linear-gradient(90deg, #ef4444, #dc2626);
}
.metric-card:nth-child(7)::before {
  background: linear-gradient(90deg, #10b981, #059669);
}
.metric-card:nth-child(8)::before {
  background: linear-gradient(90deg, #3b82f6, #2563eb);
}

.metric-header {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.metric-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: #334155;
}

.metric-trend {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 4px;
}

.metric-trend.trend-up {
  color: #10b981;
  background-color: rgba(16, 185, 129, 0.1);
}

.metric-trend.trend-down {
  color: #ef4444;
  background-color: rgba(239, 68, 68, 0.1);
}

.metric-value {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 4px;
  transition: all 0.3s ease;
}

.metric-label {
  font-size: 12px;
  color: #64748b;
  margin: 0;
}

/* 主图表区域样式 */
.main-chart {
  width: 100%;
  max-width: 100%;
  margin-top: 20px;
  overflow-x: hidden;
}

/* 数据可视化区域样式 */
.data-visualization {
  display: flex;
  gap: 24px;
  margin-bottom: 40px;
  width: 100%;
  max-width: 100%;
}

@media (max-width: 1024px) {
  .data-visualization {
    flex-direction: column;
  }
}

.chart-group {
  flex: 2;
  display: flex;
  gap: 24px;
}

@media (max-width: 1024px) {
  .chart-group {
    flex-direction: column;
  }
}

.chart-container {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  flex: 1;
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chart-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.chart-range, .chart-filters {
  display: flex;
  gap: 8px;
}

.range-btn {
  padding: 4px 10px;
  font-size: 12px;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
  background-color: white;
  color: #64748b;
  cursor: pointer;
  transition: all 0.3s ease;
}

.range-btn:hover, .active-range {
  border-color: #3b82f6;
  color: #3b82f6;
}

.active-range {
  background-color: rgba(59, 130, 246, 0.1);
  border-color: #3b82f6;
}

.chart-filters select {
  padding: 4px 10px;
  font-size: 12px;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
  background-color: white;
  color: #64748b;
  cursor: pointer;
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 12 12'%3E%3Cpath fill='%2364748b' d='M6 8.5L2.5 5l3.5-3.5L9.5 5z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 8px center;
  background-size: 12px 12px;
}

.chart-content {
  height: 280px;
  position: relative;
}

.key-indicators {
  flex: 1;
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.indicators-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.indicator-card {
  background: #f8fafc;
  border-radius: 10px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.indicator-value {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 6px;
}

.indicator-label {
  font-size: 13px;
  color: #64748b;
  margin-bottom: 8px;
}

.indicator-trend {
  font-size: 12px;
  padding: 2px 6px;
  border-radius: 4px;
}

.indicator-trend.trend-up {
  color: #10b981;
  background-color: rgba(16, 185, 129, 0.1);
}

.indicator-trend.trend-down {
  color: #ef4444;
  background-color: rgba(239, 68, 68, 0.1);
}

.performance-card {
  background: #f8fafc;
  border-radius: 10px;
  padding: 16px;
}

.performance-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 16px 0;
}

.performance-metrics {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.performance-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.metric-name {
  font-size: 13px;
  color: #64748b;
}

.metric-value {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.metric-progress {
  height: 6px;
  background-color: #e2e8f0;
  border-radius: 3px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  border-radius: 3px;
}

.progress-bar.warning {
  background-color: #f59e0b;
}

.progress-bar.error {
  background-color: #ef4444;
}

.progress-bar.normal {
  background-color: #10b981;
}

/* 系统状态区域样式 */
.system-status {
  display: flex;
  gap: 24px;
}

@media (max-width: 768px) {
  .system-status {
    flex-direction: column;
  }
}

.system-activities, .system-alerts {
  flex: 1;
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

.alert-stats {
  display: flex;
  gap: 12px;
  font-size: 14px;
}

.alert-count {
  display: flex;
  align-items: center;
  gap: 4px;
}

.alert-count.error {
  color: #ef4444;
}

.activity-list, .alert-list {
  margin-top: 20px;
}

.activity-item, .alert-item {
  display: flex;
  gap: 16px;
  padding: 16px 0;
  border-bottom: 1px solid #f1f5f9;
  transition: all 0.3s ease;
}

.activity-item:last-child, .alert-item:last-child {
  border-bottom: none;
}

.activity-icon, .alert-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  flex-shrink: 0;
}

.activity-icon {
  background-color: #f1f5f9;
}

.alert-icon {
  background-color: #fef3c7;
}

.alert-item.alert-warning .alert-icon {
  background-color: #fef3c7;
  color: #d97706;
}

.alert-item.alert-error .alert-icon {
  background-color: #fee2e2;
  color: #ef4444;
}

.activity-content, .alert-content {
  flex: 1;
}

.activity-title, .alert-title {
  font-weight: 600;
  color: #1e293b;
  font-size: 14px;
  margin: 0 0 6px 0;
}

.activity-desc, .alert-desc {
  font-size: 13px;
  color: #64748b;
  margin: 0 0 8px 0;
  line-height: 1.5;
}

.activity-time, .alert-time {
  font-size: 12px;
  color: #94a3b8;
}

.alert-action {
  background: none;
  border: none;
  color: #3b82f6;
  font-size: 12px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.alert-action:hover {
  background-color: rgba(59, 130, 246, 0.1);
}

.view-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  background: none;
  border: none;
  color: #3b82f6;
  font-size: 13px;
  cursor: pointer;
  padding: 10px 0;
  width: fit-content;
  transition: all 0.3s ease;
}

.view-more:hover {
  text-decoration: underline;
}

.view-more i {
  font-size: 10px;
  transition: transform 0.3s ease;
}

.view-more:hover i {
  transform: translateY(-2px);
}

/* 浮动通知按钮 */
.notification-badge {
  position: fixed;
  bottom: 30px;
  right: 30px;
  width: 50px;
  height: 50px;
  background: #3b82f6;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.3);
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 100;
}

.notification-badge:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.4);
}

.badge-count {
  position: absolute;
  top: -8px;
  right: -8px;
  width: 20px;
  height: 20px;
  background: #ef4444;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .admin-dashboard {
    padding: 15px;
  }

  .dashboard-title {
    font-size: 20px;
  }

  .quick-actions {
    gap: 12px;
  }

  .action-btn {
    width: 80px;
    height: 60px;
  }

  .action-icon {
    font-size: 18px;
    margin-bottom: 4px;
  }

  .action-text {
    font-size: 10px;
  }

  .metrics-grid {
    grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
    gap: 12px;
  }

  .metric-card {
    height: 120px;
    padding: 12px;
  }

  .metric-value {
    font-size: 18px;
  }

  .chart-content {
    height: 240px;
  }

  .indicators-grid {
    grid-template-columns: 1fr;
  }
}
/* 快捷操作栏 - 流程引导样式 */
.workflow-guide {
  display: flex;
  flex-direction: column;
  gap: 24px;
  margin-bottom: 30px;
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);





  .main-chart {
    margin-top: 12px;

    .chart-tabs {
      display: flex;
      margin-bottom: 16px;

      .chart-tab {
        padding: 8px 16px;
        font-size: 14px;
        background: none;
        border: none;
        color: #64748b;
        cursor: pointer;
        border-bottom: 2px solid transparent;
        transition: all 0.3s ease;

        &:hover {
          color: #3b82f6;
        }

        &.active {
          color: #3b82f6;
          border-bottom-color: #3b82f6;
          font-weight: 500;
        }
      }
    }

    .chart-container {
      height: 120px;
    }
  }
}
</style>