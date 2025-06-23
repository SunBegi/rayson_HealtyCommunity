<template>
  <div class="health-dashboard">
    <!-- 顶部状态栏 -->
    <header class="dashboard-header">
      <div class="user-info">
        <img src="https://picsum.photos/id/64/40/40" alt="用户头像" class="user-avatar">
        <div class="user-greeting">
          <p class="user-name">陈先生</p>
          <p class="greeting-text">今日健康状况良好</p>
        </div>
      </div>
      <div class="status-indicators">
        <div class="notification-badge">
          <i class="fas fa-bell"></i>
          <span class="badge-count">3</span>
        </div>
        <div class="date-display">
          <i class="fas fa-calendar-day"></i>
          <span>{{ currentDate }}</span>
        </div>
      </div>
    </header>

    <!-- 健康概览区域 -->
    <section class="health-overview">
      <h2 class="section-title">健康数据概览</h2>
      <div class="stats-grid" ref="statsGrid">
        <!-- 健康统计卡片 (优化尺寸为150px) -->
        <div
            v-for="(stat, index) in healthStats"
            :key="index"
            class="stat-card"
            @mouseenter="handleStatHover(index)"
            @mouseleave="handleStatLeave(index)"
        >
          <div class="stat-icon" :style="{ background: stat.bgColor }">
            <i :class="stat.icon"></i>
          </div>
          <div class="stat-value-container">
            <div class="stat-value" ref="statValueRefs[index]">{{ stat.value }}</div>
            <div class="stat-trend" :class="stat.trendClass">
              <i :class="stat.trendIcon"></i>
              <span>{{ stat.trendValue }}</span>
            </div>
          </div>
          <div class="stat-title">{{ stat.title }}</div>
        </div>

        <!-- 快捷功能卡片 -->
        <div class="quick-action-card" @click="openHealthAssessment">
          <div class="action-icon">
            <i class="fas fa-heartbeat"></i>
          </div>
          <div class="action-content">
            <h3 class="action-title">健康评估</h3>
            <p class="action-desc">快速评估当前健康状态</p>
          </div>
          <div class="action-arrow">
            <i class="fas fa-chevron-right"></i>
          </div>
        </div>
      </div>
    </section>

    <!-- 主要图表区域 -->
    <section class="chart-section" ref="chartSection">
      <div class="chart-container">
        <div class="chart-header">
          <h2 class="chart-title">健康指标趋势</h2>
          <div class="chart-range-selector">
            <button
                v-for="(range, index) in timeRanges"
                :key="index"
                class="range-btn"
                :class="{ 'active-range': currentRange === range.value }"
                @click="changeChartRange(range.value)"
            >
              {{ range.label }}
            </button>
          </div>
        </div>
        <div id="health-trend-chart" class="chart-content"></div>
      </div>

      <div class="vital-signs-card">
        <h2 class="card-title">关键生命体征</h2>
        <div class="vital-signs-grid">
          <div class="vital-sign" v-for="(sign, index) in vitalSigns" :key="index">
            <div class="sign-icon" :style="{ background: sign.bgColor }">
              <i :class="sign.icon"></i>
            </div>
            <div class="sign-value">{{ sign.value }}</div>
            <div class="sign-label">{{ sign.label }}</div>
            <div class="sign-status" :class="sign.statusClass">{{ sign.status }}</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 健康建议与活动区域 -->
    <div class="health-advice-activity">
      <section class="health-advice" ref="healthAdviceSection">
        <h2 class="section-title">今日健康建议</h2>
        <div class="advice-card" v-for="(advice, index) in healthAdvice" :key="index">
          <div class="advice-icon" :style="{ background: advice.bgColor }">
            <i :class="advice.icon"></i>
          </div>
          <div class="advice-content">
            <h3 class="advice-title">{{ advice.title }}</h3>
            <p class="advice-desc">{{ advice.description }}</p>
          </div>
        </div>
      </section>

      <section class="recent-activity" ref="activitySection">
        <div class="activity-header">
          <h2 class="section-title">最近健康活动</h2>
          <button class="view-all" @click="viewAllActivities">查看全部</button>
        </div>
        <div class="activity-timeline">
          <div
              v-for="(activity, index) in healthActivities"
              :key="index"
              class="activity-item"
              :class="{ 'activity-visible': index < 4 || isAllActivitiesView }"
          >
            <div class="activity-dot" :style="{ borderColor: activity.bgColor }"></div>
            <div class="activity-content">
              <div class="activity-meta">
                <div class="activity-title">{{ activity.title }}</div>
                <div class="activity-time">{{ activity.time }}</div>
              </div>
              <div class="activity-desc">{{ activity.description }}</div>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed, reactive } from 'vue';
import gsap from 'gsap';
import { ScrollTrigger } from 'gsap/dist/ScrollTrigger';
import * as echarts from 'echarts/core';
import { LineChart, BarChart } from 'echarts/charts';
import { TooltipComponent, GridComponent, LegendComponent, TitleComponent } from 'echarts/components';
import { CanvasRenderer } from 'echarts/renderers';
import 'element-plus/dist/index.css';

// 注册ECharts组件
echarts.use([LineChart, BarChart, TooltipComponent, GridComponent, LegendComponent, TitleComponent, CanvasRenderer]);

// 健康统计数据
const healthStats = ref([
  {
    value: '7,892',
    title: '累计测量',
    icon: 'fas fa-heart-pulse',
    bgColor: 'rgba(59, 130, 246, 0.1)',
    trendClass: 'trend-up',
    trendIcon: 'fas fa-arrow-up',
    trendValue: '+18.2%'
  },
  {
    value: '86%',
    title: '健康评分',
    icon: 'fas fa-star',
    bgColor: 'rgba(34, 197, 94, 0.1)',
    trendClass: 'trend-up',
    trendIcon: 'fas fa-arrow-up',
    trendValue: '+3.5%'
  },
  {
    value: '7,245',
    title: '今日步数',
    icon: 'fas fa-walking',
    bgColor: 'rgba(234, 179, 8, 0.1)',
    trendClass: 'trend-up',
    trendIcon: 'fas fa-arrow-up',
    trendValue: '+12.1%'
  },
  {
    value: '7.2',
    title: '睡眠质量',
    icon: 'fas fa-moon',
    bgColor: 'rgba(168, 85, 247, 0.1)',
    trendClass: 'trend-down',
    trendIcon: 'fas fa-arrow-down',
    trendValue: '-0.5'
  },
  {
    value: '68',
    title: '心率(次/分)',
    icon: 'fas fa-heart',
    bgColor: 'rgba(239, 68, 68, 0.1)',
    trendClass: 'trend-up',
    trendIcon: 'fas fa-arrow-up',
    trendValue: '+2'
  },
  {
    value: '128/82',
    title: '血压(mmHg)',
    icon: 'fas fa-tachometer-alt',
    bgColor: 'rgba(107, 114, 128, 0.1)',
    trendClass: 'trend-down',
    trendIcon: 'fas fa-arrow-down',
    trendValue: '-5/-2'
  }
]);

// 关键生命体征数据
const vitalSigns = ref([
  {
    value: '68',
    label: '心率',
    icon: 'fas fa-heart',
    bgColor: 'rgba(239, 68, 68, 0.1)',
    status: '正常',
    statusClass: 'status-normal'
  },
  {
    value: '128/82',
    label: '血压',
    icon: 'fas fa-tachometer-alt',
    bgColor: 'rgba(59, 130, 246, 0.1)',
    status: '正常',
    statusClass: 'status-normal'
  },
  {
    value: '98%',
    label: '血氧',
    icon: 'fas fa-lungs',
    bgColor: 'rgba(34, 197, 94, 0.1)',
    status: '正常',
    statusClass: 'status-normal'
  },
  {
    value: '36.5°C',
    label: '体温',
    icon: 'fas fa-thermometer-half',
    bgColor: 'rgba(234, 179, 8, 0.1)',
    status: '正常',
    statusClass: 'status-normal'
  }
]);

// 健康建议数据
const healthAdvice = ref([
  {
    title: '补水提醒',
    description: '今天您已摄入800ml水分，建议继续保持，每日推荐饮水量2000ml',
    icon: 'fas fa-tint',
    bgColor: 'rgba(59, 130, 246, 0.1)'
  },
  {
    title: '运动建议',
    description: '今日运动量不足，建议进行30分钟有氧运动，如快走或游泳',
    icon: 'fas fa-running',
    bgColor: 'rgba(34, 197, 94, 0.1)'
  },
  {
    title: '饮食提醒',
    description: '晚餐建议增加蔬菜摄入，减少油脂类食物，保持营养均衡',
    icon: 'fas fa-utensils',
    bgColor: 'rgba(234, 179, 8, 0.1)'
  }
]);

// 健康活动数据
const healthActivities = ref([
  {
    title: '体重测量',
    description: '今日体重68.5kg，较昨日下降0.2kg',
    time: '10分钟前',
    bgColor: 'rgba(168, 85, 247, 0.1)'
  },
  {
    title: '血压检测',
    description: '血压128/82mmHg，心率68次/分，均在正常范围内',
    time: '1小时前',
    bgColor: 'rgba(59, 130, 246, 0.1)'
  },
  {
    title: '运动记录',
    description: '完成15分钟步行，消耗约80卡路里',
    time: '3小时前',
    bgColor: 'rgba(34, 197, 94, 0.1)'
  },
  {
    title: '睡眠分析',
    description: '昨晚深度睡眠占比22%，睡眠质量评分7.2',
    time: '今天 08:30',
    bgColor: 'rgba(234, 179, 8, 0.1)'
  },
  {
    title: '健康报告',
    description: '月度健康报告已生成，点击查看详细分析',
    time: '昨天 16:45',
    bgColor: 'rgba(239, 68, 68, 0.1)'
  }
]);

// 时间范围设置
const timeRanges = ref([
  { label: '7天', value: 'week' },
  { label: '30天', value: 'month' },
  { label: '90天', value: 'quarter' },
  { label: '1年', value: 'year' }
]);

const currentRange = ref('week');
const isAllActivitiesView = ref(false);

// 日期显示
const currentDate = computed(() => {
  const now = new Date();
  const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' };
  return now.toLocaleDateString('zh-CN', options);
});

// 图表实例
const healthTrendChart = ref(null);

// 统计卡片DOM引用
const statValueRefs = ref([]);

// 初始化健康趋势图表
const initHealthTrendChart = () => {
  healthTrendChart.value = echarts.init(document.getElementById('health-trend-chart'), null, { renderer: 'canvas' });

  const option = {
    animation: true,
    animationDuration: 1000,
    animationEasing: 'cubicOut',
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['心率', '血压(收缩压)', '睡眠评分']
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
        name: '心率/次/分',
        min: 50,
        max: 100,
        interval: 10,
        axisLine: {
          lineStyle: {
            color: '#ef4444'
          }
        },
        axisLabel: {
          color: '#ef4444'
        },
        splitLine: {
          lineStyle: {
            color: '#e2e8f0'
          }
        }
      },
      {
        type: 'value',
        name: '血压/mmHg',
        min: 80,
        max: 160,
        interval: 20,
        axisLine: {
          lineStyle: {
            color: '#3b82f6'
          }
        },
        axisLabel: {
          color: '#3b82f6'
        },
        splitLine: {
          show: false
        }
      },
      {
        type: 'value',
        name: '睡眠评分',
        min: 0,
        max: 10,
        interval: 2,
        axisLine: {
          lineStyle: {
            color: '#10b981'
          }
        },
        axisLabel: {
          color: '#10b981'
        }
      }
    ],
    series: [
      {
        name: '心率',
        type: 'line',
        yAxisIndex: 0,
        smooth: true,
        symbolSize: 6,
        itemStyle: {
          color: '#ef4444'
        },
        lineStyle: {
          color: new echarts.graphic.LinearGradient(
              0, 0, 0, 1,
              [
                { offset: 0, color: '#ef4444' },
                { offset: 1, color: '#dc2626' }
              ]
          ),
          width: 2
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(
              0, 0, 0, 1,
              [
                { offset: 0, color: 'rgba(239, 68, 68, 0.2)' },
                { offset: 1, color: 'rgba(239, 68, 68, 0.05)' }
              ]
          )
        },
        data: getHeartRateData(currentRange.value)
      },
      {
        name: '血压(收缩压)',
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        symbolSize: 6,
        itemStyle: {
          color: '#3b82f6'
        },
        lineStyle: {
          color: new echarts.graphic.LinearGradient(
              0, 0, 0, 1,
              [
                { offset: 0, color: '#3b82f6' },
                { offset: 1, color: '#2563eb' }
              ]
          ),
          width: 2
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(
              0, 0, 0, 1,
              [
                { offset: 0, color: 'rgba(59, 130, 246, 0.2)' },
                { offset: 1, color: 'rgba(59, 130, 246, 0.05)' }
              ]
          )
        },
        data: getBloodPressureData(currentRange.value)
      },
      {
        name: '睡眠评分',
        type: 'line',
        yAxisIndex: 2,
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
        areaStyle: {
          color: new echarts.graphic.LinearGradient(
              0, 0, 0, 1,
              [
                { offset: 0, color: 'rgba(16, 185, 129, 0.2)' },
                { offset: 1, color: 'rgba(16, 185, 129, 0.05)' }
              ]
          )
        },
        data: getSleepData(currentRange.value)
      }
    ]
  };

  healthTrendChart.value.setOption(option);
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

// 根据时间范围获取心率数据
const getHeartRateData = (range) => {
  switch(range) {
    case 'week':
      return [72, 70, 68, 67, 69, 71, 70];
    case 'month':
      return [75, 73, 72, 70, 69, 68, 70];
    case 'quarter':
      return [78, 76, 74, 72, 71, 70, 69];
    case 'year':
      return [82, 80, 78, 76, 74, 72, 70];
    default:
      return [72, 70, 68, 67, 69, 71, 70];
  }
};

// 根据时间范围获取血压数据
const getBloodPressureData = (range) => {
  switch(range) {
    case 'week':
      return [132, 130, 128, 126, 128, 130, 128];
    case 'month':
      return [135, 133, 130, 128, 127, 126, 128];
    case 'quarter':
      return [140, 138, 135, 132, 130, 128, 127];
    case 'year':
      return [145, 142, 140, 138, 135, 132, 130];
    default:
      return [132, 130, 128, 126, 128, 130, 128];
  }
};

// 根据时间范围获取睡眠数据
const getSleepData = (range) => {
  switch(range) {
    case 'week':
      return [7.0, 7.2, 6.8, 7.1, 7.3, 7.5, 7.2];
    case 'month':
      return [6.8, 7.0, 7.1, 7.2, 7.3, 7.4, 7.2];
    case 'quarter':
      return [6.5, 6.7, 6.8, 7.0, 7.1, 7.2, 7.3];
    case 'year':
      return [6.0, 6.2, 6.3, 6.5, 6.7, 6.8, 7.0];
    default:
      return [7.0, 7.2, 6.8, 7.1, 7.3, 7.5, 7.2];
  }
};

// 切换图表时间范围
const changeChartRange = (range) => {
  currentRange.value = range;

  healthTrendChart.value.dispatchAction({
    type: 'showLoading'
  });

  setTimeout(() => {
    healthTrendChart.value.setOption({
      xAxis: {
        data: getChartLabels(range)
      },
      series: [
        { data: getHeartRateData(range) },
        { data: getBloodPressureData(range) },
        { data: getSleepData(range) }
      ]
    });

    healthTrendChart.value.dispatchAction({
      type: 'hideLoading'
    });
  }, 500);
};

// 统计卡片悬停效果
const handleStatHover = (index) => {
  gsap.to(statValueRefs.value[index], {
    duration: 0.3,
    scale: 1.1,
    color: healthStats.value[index].trendClass === 'trend-up' ? '#10b981' : '#ef4444'
  });

  gsap.to(document.querySelectorAll('.stat-card')[index], {
    duration: 0.3,
    y: -5,
    boxShadow: '0 10px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04)'
  });
};

const handleStatLeave = (index) => {
  gsap.to(statValueRefs.value[index], {
    duration: 0.3,
    scale: 1,
    color: '#1e293b'
  });

  gsap.to(document.querySelectorAll('.stat-card')[index], {
    duration: 0.3,
    y: 0,
    boxShadow: '0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06)'
  });
};

// 打开健康评估
const openHealthAssessment = () => {
  console.log('打开健康评估功能');
  // 这里可以添加打开评估页面的逻辑
};

// 查看全部活动
const viewAllActivities = () => {
  isAllActivitiesView.value = !isAllActivitiesView.value;
  console.log(isAllActivitiesView.value ? '显示全部活动' : '收起活动列表');
};

// 滚动动画设置
const setupScrollAnimations = () => {
  gsap.registerPlugin(ScrollTrigger);

  // 健康概览区域动画
  gsap.fromTo(
      ref('statsGrid').value,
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
          trigger: ref('statsGrid').value,
          start: 'top 80%',
          end: 'top 20%',
          toggleActions: 'play none none reverse'
        }
      }
  );

  // 图表区域动画
  gsap.fromTo(
      ref('chartSection').value,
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
          trigger: ref('chartSection').value,
          start: 'top 80%',
          end: 'top 20%',
          toggleActions: 'play none none reverse'
        }
      }
  );

  // 健康建议区域动画
  gsap.fromTo(
      ref('healthAdviceSection').value,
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
          trigger: ref('healthAdviceSection').value,
          start: 'top 80%',
          end: 'top 20%',
          toggleActions: 'play none none reverse'
        }
      }
  );

  // 活动区域动画
  gsap.fromTo(
      ref('activitySection').value,
      {
        opacity: 0,
        y: 30
      },
      {
        opacity: 1,
        y: 0,
        duration: 0.8,
        ease: 'power2.out',
        delay: 0.6,
        scrollTrigger: {
          trigger: ref('activitySection').value,
          start: 'top 80%',
          end: 'top 20%',
          toggleActions: 'play none none reverse'
        }
      }
  );
};

// 数字增长动画
const animateNumbers = () => {
  statValueRefs.value.forEach((el, index) => {
    let targetValue = healthStats.value[index].value;
    // 处理带百分号的值
    if (targetValue.includes('%')) {
      targetValue = parseFloat(targetValue.replace('%', ''));
    }
    // 处理血压值
    else if (targetValue.includes('/')) {
      // 血压值特殊处理，不做动画
      return;
    }
    // 处理普通数字
    else {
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

      if (healthStats.value[index].value.includes('%')) {
        el.textContent = current.toFixed(1) + '%';
      } else if (healthStats.value[index].value.includes('/')) {
        el.textContent = healthStats.value[index].value;
      } else {
        el.textContent = current.toLocaleString();
      }
    }, 1000 / frame);
  });
};

onMounted(() => {
  // 初始化图表
  initHealthTrendChart();

  // 初始化滚动动画
  setupScrollAnimations();

  // 延迟执行数字动画，确保元素已加载
  setTimeout(animateNumbers, 500);

  // 为活动项添加进入动画
  const activityItems = document.querySelectorAll('.activity-item');
  activityItems.forEach((item, index) => {
    if (index < 4) {
      setTimeout(() => {
        item.classList.add('activity-visible');
      }, 300 + index * 150);
    }
  });
});

onBeforeUnmount(() => {
  // 销毁图表实例
  if (healthTrendChart.value) {
    healthTrendChart.value.dispose();
  }
});
</script>

<style scoped lang="scss">
.health-dashboard {
  width: 100%;
  padding: 20px;
  box-sizing: border-box;
  background-color: #f8fafc;
}

/* 顶部状态栏样式 */
.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e2e8f0;
}

.user-info {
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
}

.user-greeting {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.greeting-text {
  font-size: 14px;
  color: #64748b;
  margin: 0;
}

.status-indicators {
  display: flex;
  align-items: center;
  gap: 20px;
}

.notification-badge {
  position: relative;
  cursor: pointer;
}

.notification-badge i {
  font-size: 20px;
  color: #475569;
}

.badge-count {
  position: absolute;
  top: -6px;
  right: -6px;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background-color: #ef4444;
  color: white;
  font-size: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.date-display {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #64748b;
}

.date-display i {
  color: #94a3b8;
}

/* 健康概览区域样式 */
.health-overview {
  margin-bottom: 40px;
}

.section-title {
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  margin: 0 0 24px 0;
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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 18px;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  height: 180px;
  position: relative;
  overflow: hidden;
  border-top: 4px solid transparent;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
}

.stat-card:nth-child(1)::before {
  background: linear-gradient(90deg, #3b82f6, #2563eb);
}
.stat-card:nth-child(2)::before {
  background: linear-gradient(90deg, #10b981, #059669);
}
.stat-card:nth-child(3)::before {
  background: linear-gradient(90deg, #f59e0b, #d97706);
}
.stat-card:nth-child(4)::before {
  background: linear-gradient(90deg, #8b5cf6, #7c3aed);
}
.stat-card:nth-child(5)::before {
  background: linear-gradient(90deg, #ef4444, #dc2626);
}
.stat-card:nth-child(6)::before {
  background: linear-gradient(90deg, #6b7280, #4b5563);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  margin-bottom: 12px;
  color: #334155;
}

.stat-value-container {
  margin-bottom: 8px;
  text-align: center;
  width: 100%;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 4px;
  transition: all 0.3s ease;
}

.stat-trend {
  display: inline-flex;
  align-items: center;
  font-size: 12px;
  margin-top: 2px;
}

.stat-trend.trend-up {
  color: #10b981;
}

.stat-trend.trend-down {
  color: #ef4444;
}

.stat-trend i {
  margin-right: 4px;
  font-size: 10px;
}

.stat-title {
  font-size: 13px;
  color: #64748b;
  margin: 0;
}

.quick-action-card {
  background: white;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  border-top: 4px solid #8b5cf6;
}

.quick-action-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
}

.action-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  background: rgba(139, 92, 246, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8b5cf6;
  font-size: 20px;
}

.action-content {
  flex: 1;
  text-align: left;
}

.action-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 4px 0;
}

.action-desc {
  font-size: 13px;
  color: #64748b;
  margin: 0;
}

.action-arrow {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: rgba(139, 92, 246, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #8b5cf6;
  font-size: 14px;
}

/* 图表区域样式 */
.chart-section {
  display: flex;
  gap: 24px;
  margin-bottom: 40px;
}

@media (max-width: 1024px) {
  .chart-section {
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
  font-size: 20px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.chart-range-selector {
  display: flex;
  gap: 10px;
}

.range-btn {
  padding: 6px 12px;
  font-size: 13px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  background-color: white;
  color: #64748b;
  cursor: pointer;
  transition: all 0.3s ease;
}

.range-btn:hover {
  border-color: #cbd5e1;
}

.active-range {
  background-color: #3b82f6 !important;
  color: white !important;
  border-color: #3b82f6 !important;
}

.chart-content {
  height: 300px;
  position: relative;
}

.vital-signs-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  width: 300px;
}

@media (max-width: 1024px) {
  .vital-signs-card {
    width: 100%;
  }
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 16px 0;
}

.vital-signs-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.vital-sign {
  background: #f8fafc;
  border-radius: 10px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.vital-sign:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.sign-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  margin-bottom: 10px;
}

.sign-value {
  font-size: 22px;
  font-weight: 700;
  color: #1e293b;
  margin-bottom: 4px;
}

.sign-label {
  font-size: 13px;
  color: #64748b;
  margin-bottom: 8px;
}

.sign-status {
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 4px;
}

.status-normal {
  background-color: rgba(34, 197, 94, 0.1);
  color: #10b981;
}

/* 健康建议与活动区域样式 */
.health-advice-activity {
  display: flex;
  gap: 24px;
}

@media (max-width: 768px) {
  .health-advice-activity {
    flex-direction: column;
  }
}

.health-advice {
  flex: 2;
}

.advice-card {
  background: white;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: flex-start;
  gap: 16px;
  margin-bottom: 16px;
  transition: all 0.3s ease;
}

.advice-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
}

.advice-card:last-child {
  margin-bottom: 0;
}

.advice-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.advice-content {
  flex: 1;
}

.advice-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 8px 0;
}

.advice-desc {
  font-size: 14px;
  color: #64748b;
  margin: 0;
  line-height: 1.5;
}

.recent-activity {
  flex: 1;
}

.activity-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.view-all {
  background: none;
  border: none;
  color: #3b82f6;
  font-size: 14px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
}

.view-all:hover {
  text-decoration: underline;
}

.activity-timeline {
  position: relative;
  padding-left: 30px;
}

.activity-timeline::before {
  content: '';
  position: absolute;
  left: 10px;
  top: 0;
  bottom: 0;
  width: 2px;
  background: #e2e8f0;
  border-radius: 1px;
}

.activity-item {
  position: relative;
  margin-bottom: 24px;
  opacity: 0;
  transform: translateY(20px);
  transition: opacity 0.5s ease, transform 0.5s ease;
}

.activity-item.activity-visible {
  opacity: 1;
  transform: translateY(0);
}

.activity-item:last-child {
  margin-bottom: 0;
}

.activity-dot {
  position: absolute;
  left: -20px;
  top: 12px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  background: white;
  border: 3px solid #e2e8f0;
  z-index: 1;
}

.activity-content {
  background: white;
  border-radius: 10px;
  padding: 16px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
}

.activity-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.activity-title {
  font-weight: 600;
  color: #1e293b;
  font-size: 15px;
}

.activity-time {
  font-size: 12px;
  color: #94a3b8;
}

.activity-desc {
  font-size: 13px;
  color: #64748b;
  line-height: 1.5;
  margin: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .health-dashboard {
    padding: 15px;
  }

  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
    padding-bottom: 10px;
  }

  .status-indicators {
    width: 100%;
    justify-content: space-between;
  }

  .section-title {
    font-size: 18px;
  }

  .stats-grid {
    grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
    gap: 12px;
  }

  .stat-card {
    height: 160px;
    padding: 12px;
  }

  .stat-icon {
    width: 40px;
    height: 40px;
    font-size: 18px;
  }

  .stat-value {
    font-size: 20px;
  }

  .quick-action-card {
    padding: 12px;
    gap: 12px;
  }

  .action-icon {
    width: 40px;
    height: 40px;
    font-size: 18px;
  }

  .action-title {
    font-size: 14px;
  }

  .chart-content {
    height: 250px;
  }

  .vital-signs-grid {
    grid-template-columns: 1fr;
  }
}
</style>