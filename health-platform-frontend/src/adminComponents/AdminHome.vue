<template>
  <div class="admin-dashboard">
    <!-- 核心数据概览 -->
    <section class="core-metrics" ref="coreMetrics">
      <div class="section-header">
        <h2 class="section-title">核心运营指标</h2>
        <div class="metric-period">
          <button
              v-for="(period, idx) in timePeriods"
              :key="idx"
              class="period-btn"
              :class="{ 'period-active': currentPeriod === period.value }"
              @click="changePeriod(period.value)"
          >
            {{ period.label }}
          </button>
        </div>
      </div>
      <div class="metrics-grid">
        <!-- 统计卡片 -->
        <div
            v-for="(metric, index) in filteredMetrics"
            :key="index"
            class="metric-card"
            @mouseenter="handleMetricHover(index)"
            @mouseleave="handleMetricLeave(index)"
            :class="{ 'metric-enter': index < 6 }"
        >
          <div class="metric-header">
            <div class="metric-icon" :style="{ background: metric.bgColor }">
              <i :class="metric.icon"></i>
            </div>
            <div class="metric-trend" :class="metric.trendClass">
              <i :class="metric.trendIcon"></i>
              <span>{{ metric.trendValue }}</span>
            </div>
          </div>
          <div class="metric-value" ref="metricValueRefs[index]">{{ metric.value }}</div>
          <div class="metric-label">{{ metric.label }}</div>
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
    <!-- 数据可视化区域 -->
    <section class="data-visualization" ref="dataVisualization">
      <div class="chart-group">
        <!-- 用户增长与活跃度 -->
        <div class="chart-container">
          <div class="chart-header">
            <h3 class="chart-title">用户行为分析</h3>
            <div class="chart-range">
              <button
                  v-for="(range, idx) in timeRanges"
                  :key="idx"
                  class="range-btn"
                  :class="{ 'active-range': currentRange === range.value }"
                  @click="changeChartRange(range.value)"
              >
                {{ range.label }}
              </button>
            </div>
          </div>
          <div id="user-chart" class="chart-content"></div>
        </div>

        <!-- 健康数据分布 -->
        <div class="chart-container">
          <div class="chart-header">
            <h3 class="chart-title">健康数据统计</h3>
            <div class="chart-filters">
              <select v-model="healthDataFilter" @change="updateHealthDataChart">
                <option value="all">全部数据</option>
                <option value="heart">心率数据</option>
                <option value="bp">血压数据</option>
                <option value="sleep">睡眠数据</option>
              </select>
            </div>
          </div>
          <div id="health-chart" class="chart-content"></div>
        </div>
      </div>

      <!-- 关键指标看板 -->
      <div class="key-indicators">
        <h3 class="chart-title">关键业务指标</h3>
        <div class="indicators-grid">
          <div class="indicator-card" :class="{'indicator-enter': true}">
            <div class="indicator-value">{{ businessMetrics.userSatisfaction }}%</div>
            <div class="indicator-label">用户满意度</div>
            <div class="indicator-trend trend-up">
              <i class="fas fa-arrow-up"></i> +2.3%
            </div>
          </div>
          <div class="indicator-card" :class="{'indicator-enter': true}">
            <div class="indicator-value">{{ businessMetrics.articleViews | numberFormat }}</div>
            <div class="indicator-label">文章日均浏览</div>
            <div class="indicator-trend trend-up">
              <i class="fas fa-arrow-up"></i> +8.7%
            </div>
          </div>
          <div class="indicator-card" :class="{'indicator-enter': true}">
            <div class="indicator-value">{{ businessMetrics.aiResponseRate }}%</div>
            <div class="indicator-label">AI响应率</div>
            <div class="indicator-trend trend-down">
              <i class="fas fa-arrow-down"></i> -1.5%
            </div>
          </div>
          <div class="indicator-card" :class="{'indicator-enter': true}">
            <div class="indicator-value">{{ businessMetrics.newUserGrowth }}%</div>
            <div class="indicator-label">新用户增长率</div>
            <div class="indicator-trend trend-up">
              <i class="fas fa-arrow-up"></i> +12.5%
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
import { ref, onMounted, onBeforeUnmount, computed, reactive, watch } from 'vue';
import gsap from 'gsap';
import { ScrollTrigger } from 'gsap/dist/ScrollTrigger';
import * as echarts from 'echarts/core';
import { LineChart, BarChart, PieChart } from 'echarts/charts';
import { TooltipComponent, GridComponent, LegendComponent, TitleComponent, ToolboxComponent } from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';
import 'element-plus/dist/index.css';
import Chart from 'chart.js/auto';
// 注册ECharts组件
echarts.use([LineChart, BarChart, PieChart, TooltipComponent, GridComponent, LegendComponent, TitleComponent, ToolboxComponent, CanvasRenderer]);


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

// 导航栏滚动效果
const handleHeaderScroll = () => {
  const header = ref('header').value;
  if (window.scrollY > 50) {
    header.classList.add('scrolled');
  } else {
    header.classList.remove('scrolled');
  }
};

onMounted(() => {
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
  padding: 25px;
  box-sizing: border-box;
  background-color: #f1f5f9;
  position: relative;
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
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 16px;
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

/* 数据可视化区域样式 */
.data-visualization {
  display: flex;
  gap: 24px;
  margin-bottom: 40px;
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