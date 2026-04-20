<template>
  <div class="health-management-container">
    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <el-skeleton :rows="8" animated />
      <div class="loading-text">正在加载健康数据...</div>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error-container">
      <el-result
        icon="error"
        title="加载失败"
        :sub-title="error"
      >
        <template #extra>
          <el-button type="primary" @click="() => { error = null; onMounted() }">
            重新加载
          </el-button>
        </template>
      </el-result>
    </div>

    <!-- 正常内容 -->
    <div v-else>
      <!-- 页面头部 -->
      <div class="page-header">
        <div class="header-content">
          <h1 class="page-title">
            <el-icon><Monitor /></el-icon>
            我的健康
          </h1>
          <p class="page-subtitle">智能健康管理 · 个性化健康建议 · 数据追踪分析</p>
        </div>
      </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <el-row :gutter="20">
        <!-- 左侧内容 -->
        <el-col :span="16">
          <!-- 健康状况评估 -->
          <div class="content-card">
            <div class="card-header">
              <div class="health-status-header">
                <div class="status-title-section">
              <h3 class="card-title">
                <el-icon><Monitor /></el-icon>
                健康状况
              </h3>
                  <div v-if="healthScore?.overallScore" class="health-score-display">
                    <span class="score-label">健康分数：</span>
                    <span class="score-value" :style="{ color: getScoreColor(healthScore.overallScore) }">
                      {{ healthScore.overallScore }}分
                    </span>
                    <el-tag :type="getScoreTagType(healthScore.healthLevel)" size="small">
                      {{ getHealthLevelDescription(healthScore.healthLevel) }}
                    </el-tag>
                  </div>
                </div>
                <div class="status-actions">
                  <el-button type="info" size="small" @click="showScoreStandardDialog = true" class="standard-btn">
                    <el-icon><InfoFilled /></el-icon>
                    评分标准
                  </el-button>
                  <el-button type="primary" size="small" @click="calculateHealthScore" class="evaluate-btn">
                    <el-icon><TrendCharts /></el-icon>
                    健康评估
                  </el-button>
                  <el-button type="primary" size="small" @click.stop="showDataInputDialog = true" class="record-btn">
                    <el-icon><Edit /></el-icon>
                    记录数据
                  </el-button>
                  <el-button type="primary" size="small" @click="showProfileDialog = true" class="profile-btn">
                    <el-icon><User /></el-icon>
                    完善档案
                  </el-button>
                  <el-button type="primary" size="small" @click="goToHealthChat" class="chat-btn">
                    <el-icon><ChatDotRound /></el-icon>
                    AI问答
                  </el-button>
                  <el-button type="primary" size="small" @click="showHealthRecordsDialog = true" class="health-records-btn">
                    <el-icon><Document /></el-icon>
                    健康记录
                  </el-button>
                <el-button type="text" size="small" @click="refreshHealthStatus" class="refresh-btn">
                  <el-icon><Refresh /></el-icon>
                  刷新状态
                </el-button>
                </div>
              </div>
            </div>
            <div class="card-content">
              <div class="health-status-container">
                <!-- 今日健康数据概览 -->
                <div class="today-health-overview">
                  <h4 class="overview-title">今日健康数据</h4>
                  <p v-if="!todayData" class="no-data-hint">
                    <el-icon><InfoFilled /></el-icon>
                    今天还未记录健康数据
                  </p>
                  <div class="health-metrics-grid">
                    <!-- 基础数据 -->
                    <div class="metric-card">
                      <div class="metric-icon steps">
                        <el-icon><TrendCharts /></el-icon>
                      </div>
                      <div class="metric-content">
                        <div class="metric-value">{{ currentHealthData.steps || '--' }}</div>
                        <div class="metric-label">步数</div>
                      </div>
                    </div>
                    
                    <div class="metric-card">
                      <div class="metric-icon sleep">
                        <el-icon><Moon /></el-icon>
                      </div>
                      <div class="metric-content">
                        <div class="metric-value">{{ currentHealthData.sleepTime || '--' }}h</div>
                        <div class="metric-label">睡眠时长</div>
                      </div>
                    </div>
                    
                    <div class="metric-card">
                      <div class="metric-icon water">
                        <el-icon><Position /></el-icon>
                      </div>
                      <div class="metric-content">
                        <div class="metric-value">{{ currentHealthData.waterIntake || '--' }}ml</div>
                        <div class="metric-label">饮水量</div>
                      </div>
                    </div>
                    
                    <div class="metric-card">
                      <div class="metric-icon exercise">
                        <el-icon><Bicycle /></el-icon>
                      </div>
                      <div class="metric-content">
                        <div class="metric-value">{{ currentHealthData.exerciseDuration || '--' }}min</div>
                        <div class="metric-label">运动时长</div>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- 详细健康指标 -->
                <div class="detailed-health-indicators">
                  <h4 class="indicators-title">健康指标详情</h4>
                  <div class="indicators-grid">
                    <!-- 第一行：BMI、体重、身高 -->
                  <div class="indicator-card">
                    <div class="indicator-header">
                      <div class="indicator-icon bmi">
                          <el-icon><Monitor /></el-icon>
                      </div>
                      <div class="indicator-info">
                        <h4>BMI指数</h4>
                        <p>身体质量指数</p>
                        <div class="bmi-formula">BMI = 体重(kg) ÷ 身高²(m)</div>
                      </div>
                    </div>
                    <div class="indicator-value">
                      <span class="value-number">{{ currentHealthData.bmi || '--' }}</span>
                      <span class="value-unit">kg/m²</span>
                    </div>
                      <div class="indicator-status">
                        <el-tag :type="getBMITagType(currentHealthData.bmi)" size="small">
                          {{ getBMIStatus(currentHealthData.bmi) }}
                        </el-tag>
                      </div>
                      </div>

                    <div class="indicator-card">
                      <div class="indicator-header">
                        <div class="indicator-icon weight">
                          <el-icon><svg t="1760274600086" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="4476" width="256" height="256"><path d="M366.6 367.2m-55.7 0a55.7 55.7 0 1 0 111.4 0 55.7 55.7 0 1 0-111.4 0Z" fill="#C7B299" p-id="4477"></path><path d="M656.1 367.2m-55.7 0a55.7 55.7 0 1 0 111.4 0 55.7 55.7 0 1 0-111.4 0Z" fill="#C7B299" p-id="4478"></path><path d="M366.6 656.8m-55.7 0a55.7 55.7 0 1 0 111.4 0 55.7 55.7 0 1 0-111.4 0Z" fill="#C7B299" p-id="4479"></path><path d="M656.1 656.8m-55.7 0a55.7 55.7 0 1 0 111.4 0 55.7 55.7 0 1 0-111.4 0Z" fill="#C7B299" p-id="4480"></path><path d="M681.6 782.3H341c-55.2 0-100-44.9-100-100V341.7c0-55.2 44.9-100 100-100h340.6c55.2 0 100 44.9 100 100v340.6c0.1 55.2-44.8 100-100 100zM341 270.1c-39.5 0-71.6 32.1-71.6 71.6v340.6c0 39.5 32.1 71.6 71.6 71.6h340.6c39.5 0 71.6-32.1 71.6-71.6V341.7c0-39.5-32.1-71.6-71.6-71.6H341z" fill="#998675" p-id="4481"></path></svg></el-icon>
                      </div>
                        <div class="indicator-info">
                          <h4>体重</h4>
                          <p>当前体重</p>
                        </div>
                      </div>
                      <div class="indicator-value">
                        <span class="value-number">{{ currentHealthData.weight || '--' }}</span>
                        <span class="value-unit">kg</span>
                    </div>
                    <div class="indicator-status">
                        <el-tag :type="getWeightTagType(currentHealthData.weight)" size="small">
                          {{ getWeightStatus(currentHealthData.weight) }}
                      </el-tag>
                    </div>
                  </div>

                    <div class="indicator-card">
                      <div class="indicator-header">
                        <div class="indicator-icon height">
                          <el-icon><User /></el-icon>
                        </div>
                        <div class="indicator-info">
                          <h4>身高</h4>
                          <p>当前身高</p>
                        </div>
                      </div>
                      <div class="indicator-value">
                        <span class="value-number">{{ currentHealthData.height || '--' }}</span>
                        <span class="value-unit">cm</span>
                      </div>
                      <div class="indicator-status">
                        <el-tag :type="getHeightTagType(currentHealthData.height)" size="small">
                          {{ getHeightStatus(currentHealthData.height) }}
                        </el-tag>
                      </div>
                    </div>

                    <!-- 第二行：心率、血压、睡眠质量 -->
                  <div class="indicator-card">
                    <div class="indicator-header">
                      <div class="indicator-icon heart">
                          <el-icon><FirstAidKit /></el-icon>
                      </div>
                      <div class="indicator-info">
                        <h4>心率</h4>
                        <p>静息心率</p>
                      </div>
                    </div>
                    <div class="indicator-value">
                      <span class="value-number">{{ currentHealthData.heartRate || '--' }}</span>
                      <span class="value-unit">bpm</span>
                    </div>
                    <div class="indicator-status">
                      <el-tag :type="getHeartRateTagType(currentHealthData.heartRate)" size="small">
                        {{ getHeartRateStatus(currentHealthData.heartRate) }}
                      </el-tag>
                    </div>
                  </div>

                  <div class="indicator-card">
                    <div class="indicator-header">
                        <div class="indicator-icon blood-pressure">
                          <el-icon><Monitor /></el-icon>
                      </div>
                      <div class="indicator-info">
                        <h4>血压</h4>
                        <p>收缩压/舒张压</p>
                      </div>
                    </div>
                    <div class="indicator-value">
                      <span class="value-number">{{ currentHealthData.bloodPressure || '--' }}</span>
                      <span class="value-unit">mmHg</span>
                    </div>
                    <div class="indicator-status">
                      <el-tag :type="getBloodPressureTagType(currentHealthData.bloodPressureSystolic, currentHealthData.bloodPressureDiastolic)" size="small">
                        {{ getBloodPressureStatus(currentHealthData.bloodPressureSystolic, currentHealthData.bloodPressureDiastolic) }}
                      </el-tag>
                    </div>
                  </div>

                  <div class="indicator-card">
                    <div class="indicator-header">
                      <div class="indicator-icon sleep">
                        <el-icon><Moon /></el-icon>
                      </div>
                      <div class="indicator-info">
                        <h4>睡眠质量</h4>
                          <p>睡眠评分</p>
                      </div>
                    </div>
                    <div class="indicator-value">
                        <span class="value-number">{{ currentHealthData.sleepQuality || '--' }}</span>
                        <span class="value-unit">/10</span>
                    </div>
                      <div class="indicator-status">
                        <el-tag :type="getSleepTagType(currentHealthData.sleepTime)" size="small">
                          {{ getSleepStatus(currentHealthData.sleepTime) }}
                        </el-tag>
                      </div>
                      </div>

                    <!-- 第三行：心情评分、压力评分、血糖 -->
                    <div class="indicator-card">
                      <div class="indicator-header">
                        <div class="indicator-icon mood">
                          <el-icon><svg t="1760274784974" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="6621" width="256" height="256"><path d="M344.841467 429.701119c30.007139 0 54.355858-24.314457 54.355858-54.321596 0-30.0414-24.314457-54.355858-54.355858-54.355858s-54.355858 24.314457-54.355858 54.355858C290.48561 405.386662 314.800067 429.701119 344.841467 429.701119zM671.011071 429.701119c30.007139 0 54.390317-24.314457 54.390317-54.321596 0-30.0414-24.382979-54.355858-54.390317-54.355858-30.007139 0-54.355858 24.314457-54.355858 54.355858C616.655214 405.386662 641.003932 429.701119 671.011071 429.701119zM507.909238 16.562103c-276.203321 0-500.108427 223.905107-500.108427 500.108427 0 276.169059 223.905107 500.108427 500.108427 500.108427s500.108427-223.939368 500.108427-500.108427C1008.051926 240.46721 784.14682 16.562103 507.909238 16.562103zM507.909238 973.294153c-252.197609 0-456.623821-204.426211-456.623821-456.589361 0-252.197609 204.426013-456.657884 456.623821-456.657884s456.623623 204.426211 456.623623 456.623623S760.106847 973.294153 507.909238 973.294153zM747.143691 516.704791c-12.037117 0-21.742303 9.705187-21.742303 21.742303 0 120.097278-97.360413 217.49215-217.457889 217.49215-120.063017 0-217.457889-97.394873-217.457889-217.49215 0-12.037117-9.739448-21.742303-21.742303-21.742303s-21.742303 9.705187-21.742303 21.742303c0 144.068728 116.839507 260.908235 260.942496 260.908235s260.908235-116.839507 260.908235-260.908235C768.817473 526.409978 759.112286 516.704791 747.143691 516.704791z" fill="#ffffff" p-id="6622"></path></svg></el-icon>
                      </div>
                        <div class="indicator-info">
                          <h4>心情评分</h4>
                          <p>情绪状态</p>
                        </div>
                      </div>
                      <div class="indicator-value">
                        <span class="value-number">{{ currentHealthData.moodScore || '--' }}</span>
                        <span class="value-unit">/10</span>
                    </div>
                    <div class="indicator-status">
                        <el-tag :type="getMoodTagType(currentHealthData.moodScore)" size="small">
                          {{ getMoodStatus(currentHealthData.moodScore) }}
                      </el-tag>
                  </div>
                </div>

                    <div class="indicator-card">
                      <div class="indicator-header">
                        <div class="indicator-icon stress">
                          <el-icon><WarningFilled /></el-icon>
                      </div>
                        <div class="indicator-info">
                          <h4>压力评分</h4>
                          <p>压力水平</p>
                    </div>
                      </div>
                      <div class="indicator-value">
                        <span class="value-number">{{ currentHealthData.stressScore || '--' }}</span>
                        <span class="value-unit">/10</span>
                    </div>
                      <div class="indicator-status">
                        <el-tag :type="getStressTagType(currentHealthData.stressScore)" size="small">
                          {{ getStressStatus(currentHealthData.stressScore) }}
                        </el-tag>
                  </div>
                      </div>

                    <div class="indicator-card">
                      <div class="indicator-header">
                        <div class="indicator-icon blood-sugar">
                          <el-icon><svg t="1760274745061" class="icon" viewBox="0 0 1024 1024" version="1.1" xmlns="http://www.w3.org/2000/svg" p-id="5520" width="256" height="256"><path d="M0 0m182.857143 0l658.285714 0q182.857143 0 182.857143 182.857143l0 658.285714q0 182.857143-182.857143 182.857143l-658.285714 0q-182.857143 0-182.857143-182.857143l0-658.285714q0-182.857143 182.857143-182.857143Z" fill="#FFF8EF" p-id="5521"></path><path d="M824.429714 487.497143c15.323429 37.741714 22.820571 70.253714 22.820572 102.948571 0 178.176-142.592 323.84-318.500572 323.84-173.202286 0-313.380571-140.617143-318.464-316.306285 68.900571-22.637714 165.705143-45.238857 242.102857-32.694858 86.564571 15.104 254.829714-27.465143 372.041143-77.750857z m-402.614857 150.162286H360.265143v168.448h59.867428l3.108572 0.036571c26.550857 0 46.884571-6.912 60.489143-20.553143 14.116571-14.189714 20.955429-35.657143 20.406857-63.890286-1.718857-54.052571-29.293714-82.322286-82.285714-84.041142z m143.725714 0h-33.645714v168.448h28.342857v-109.750858l44.434286 109.750858h18.212571l44.470858-107.446858v107.446858h29.915428v-168.411429h-33.645714l-47.689143 118.235429-1.316571 3.510857-1.389715-4.388572-47.689143-117.394285z m-162.816 8.411428c27.245714 1.682286 41.069714 23.552 42.203429 66.706286 0.365714 45.421714-13.165714 66.889143-42.642286 67.401143h-24.393143v-134.070857h24.832z m82.797715-517.522286a59.245714 59.245714 0 0 1 86.637714 0c56.027429 60.233143 155.428571 178.212571 219.099429 291.218286-99.364571 42.678857-247.149714 87.881143-326.107429 72.777143-76.434286-15.030857-168.192 2.486857-242.066286 22.601143 45.860571-138.057143 193.645714-311.296 262.436572-386.596572z" fill="#F78F00" p-id="5522"></path></svg></el-icon>
                    </div>
                        <div class="indicator-info">
                          <h4>血糖</h4>
                          <p>血糖值</p>
                      </div>
                    </div>
                      <div class="indicator-value">
                        <span class="value-number">{{ currentHealthData.bloodSugar || '--' }}</span>
                        <span class="value-unit">mmol/L</span>
                  </div>
                      <div class="indicator-status">
                        <el-tag :type="getBloodSugarTagType(currentHealthData.bloodSugar)" size="small">
                          {{ getBloodSugarStatus(currentHealthData.bloodSugar) }}
                        </el-tag>
                </div>
                    </div>
                  </div>
                </div>


              </div>
            </div>
          </div>

        </el-col>

        <!-- 右侧内容 -->
        <el-col :span="8">
          <!-- AI健康建议 -->
          <div class="content-card ai-advice-card">
            <div class="card-header">
              <div class="ai-consultant-header">
                <div class="ai-title-section">
                <div class="ai-icon">
                  <el-icon><ChatDotRound /></el-icon>
                  <div class="ai-pulse"></div>
                </div>
                  <div class="ai-title-meta">
                    <h3 class="card-title">AI智能健康顾问</h3>
                    <span class="analysis-time">刚刚分析</span>
                  </div>
                </div>
                <div class="header-actions">
              <el-button type="text" size="small" @click="refreshAdvice" class="refresh-btn">
                <el-icon><Refresh /></el-icon>
                重新分析
              </el-button>
                  <el-button type="primary" size="small" plain @click="generateHtmlReport">
                    <el-icon><TrendCharts /></el-icon>
                    生成报告
              </el-button>
                </div>
              </div>
            </div>
            <div class="card-content">
              <div class="ai-advice">
                <div v-if="healthScore?.improvementTips" class="advice-content">
                  
                  <!-- 健康分析概览 -->
                  <div class="health-analysis-overview">
                    <div class="analysis-item">
                      <div class="analysis-icon nutrition">
                        <el-icon><Apple /></el-icon>
                      </div>
                      <div class="analysis-content">
                        <h4>营养分析</h4>
                        <p>建议增加蛋白质摄入，减少糖分，多食用新鲜蔬菜水果</p>
                      </div>
                    </div>
                    
                    <div class="analysis-item">
                      <div class="analysis-icon exercise">
                        <el-icon><TrendCharts /></el-icon>
                      </div>
                      <div class="analysis-content">
                        <h4>运动建议</h4>
                        <p>建议每周进行3-4次有氧运动，每次30-45分钟</p>
                      </div>
                    </div>
                    
                    <div class="analysis-item">
                      <div class="analysis-icon sleep">
                        <el-icon><Moon /></el-icon>
                      </div>
                      <div class="analysis-content">
                        <h4>睡眠优化</h4>
                        <p>建议保持7-8小时规律睡眠，睡前避免使用电子设备</p>
                      </div>
                    </div>
                    
                    <div class="analysis-item">
                      <div class="analysis-icon hydration">
                        <el-icon><Position /></el-icon>
                      </div>
                      <div class="analysis-content">
                        <h4>水分补充</h4>
                        <p>建议每日饮水量达到2000-2500ml，分多次饮用</p>
                      </div>
                    </div>
                    
                    <div class="analysis-item">
                      <div class="analysis-icon lifestyle">
                        <el-icon><Calendar /></el-icon>
                      </div>
                      <div class="analysis-content">
                        <h4>生活方式</h4>
                        <p>建议减少久坐时间，每小时起身活动5-10分钟</p>
                      </div>
                    </div>
                  </div>
                </div>
                <div v-else class="no-advice">
                  <div class="ai-avatar">
                    <el-icon><ChatDotRound /></el-icon>
                  </div>
                  <div class="no-advice-content">
                    <h4>AI正在分析您的健康数据</h4>
                    <p>请完善健康档案，AI将为您提供个性化建议</p>
                    <el-button type="primary" size="default" @click="showProfileDialog = true">
                      完善档案
                    </el-button>
                  </div>
                </div>
          </div>
        </div>
      </div>
          
          <!-- 健康快讯 -->
          <div class="content-card news-card">
            <div class="card-header">
              <h3 class="card-title">
                <el-icon><Bell /></el-icon>
                健康快讯
              </h3>
            </div>
            <div class="card-content">
              <div class="news-container">
                <!-- 数据完整度 -->
                <div class="completion-summary">
                  <div class="completion-info">
                    <span class="completion-label">数据完整度</span>
                    <span class="completion-rate">{{ getDataCompletionRate() }}%</span>
                  </div>
                  <div class="completion-bar">
                    <div class="completion-fill" :style="{ width: getDataCompletionRate() + '%' }"></div>
                  </div>
                </div>

                <!-- 快速统计 -->
                <div class="quick-stats">
                  <div class="stat-item">
                    <div class="stat-icon">
                      <el-icon><Calendar /></el-icon>
                    </div>
                    <div class="stat-content">
                      <span class="stat-value">{{ getWeeklyRecordCount() }}</span>
                      <span class="stat-label">天记录</span>
                    </div>
                  </div>
                  <div class="stat-item">
                    <div class="stat-icon">
                      <el-icon><Check /></el-icon>
                    </div>
                    <div class="stat-content">
                      <span class="stat-value">{{ getCompletedGoalsCount() }}</span>
                      <span class="stat-label">目标达成</span>
                    </div>
                  </div>
                </div>

                <!-- 今日提醒 -->
                <div class="today-reminder">
                  <div class="reminder-icon">
                    <el-icon><Bell /></el-icon>
                  </div>
                  <div class="reminder-text">
                    {{ getTodayReminder() }}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 详细目标展示区域 -->
      <div class="detailed-goals-section">
        <div class="content-card goals-detail-card">
          <div class="card-header">
            <h3 class="card-title">
              <el-icon><Target /></el-icon>
              目标详情与进度
            </h3>
            <div class="card-actions">
              <el-button type="text" size="small" @click.stop="showDataInputDialog = true">
                <el-icon><Plus /></el-icon>
                记录数据
              </el-button>
              <el-button type="text" size="small" @click.stop="showDataSourceHelp = true">
                <el-icon><QuestionFilled /></el-icon>
                数据说明
              </el-button>
            </div>
          </div>
          <div class="card-content">
            <div class="goals-grid">
              <div class="goal-detail-item">
                <div class="goal-header">
                  <div class="goal-icon steps-icon">
                    <div class="icon-content">👟</div>
                  </div>
                  <div class="goal-info">
                    <span class="goal-name">步数目标</span>
                    <span class="goal-target">{{ getPersonalizedStepGoal() }}步</span>
                    <div class="data-source">
                      <el-tag size="small" type="info">智能估算</el-tag>
                    </div>
                  </div>
                </div>
                <div class="goal-progress-section">
                  <div class="progress-info">
                    <span class="current-value">{{ getStepsProgress().current }}步</span>
                    <span class="progress-percentage">
                      {{ getStepsProgress().percentage }}%
                    </span>
                  </div>
                  <el-progress 
                    :percentage="getStepsProgress().percentage" 
                    :stroke-width="8" 
                    :show-text="false"
                    :color="getProgressColor(getStepsProgress().percentage)"
                  />
                  <div class="progress-tip">{{ getStepsProgress().tip }}</div>
                </div>
              </div>

              <div class="goal-detail-item">
                <div class="goal-header">
                  <div class="goal-icon sleep-icon">
                    <div class="icon-content">😴</div>
                  </div>
                  <div class="goal-info">
                    <span class="goal-name">睡眠目标</span>
                    <span class="goal-target">{{ getPersonalizedSleepGoal() }}小时</span>
                    <div class="data-source">
                      <el-tag size="small" type="info">智能估算</el-tag>
                    </div>
                  </div>
                </div>
                <div class="goal-progress-section">
                  <div class="progress-info">
                    <span class="current-value">{{ getSleepProgress().current }}小时</span>
                    <span class="progress-percentage">
                      {{ getSleepProgress().percentage }}%
                    </span>
                  </div>
                  <el-progress 
                    :percentage="getSleepProgress().percentage" 
                    :stroke-width="8" 
                    :show-text="false"
                    :color="getProgressColor(getSleepProgress().percentage)"
                  />
                  <div class="progress-tip">{{ getSleepProgress().tip }}</div>
                </div>
              </div>

              <div class="goal-detail-item">
                <div class="goal-header">
                  <div class="goal-icon water-icon">
                    <div class="icon-content">💧</div>
                  </div>
                  <div class="goal-info">
                    <span class="goal-name">饮水目标</span>
                    <span class="goal-target">{{ getPersonalizedWaterGoal() }}ml</span>
                    <div class="data-source">
                      <el-tag size="small" type="info">智能估算</el-tag>
                    </div>
                  </div>
                </div>
                <div class="goal-progress-section">
                  <div class="progress-info">
                    <span class="current-value">{{ getWaterProgress().current }}ml</span>
                    <span class="progress-percentage">
                      {{ getWaterProgress().percentage }}%
                    </span>
                  </div>
                  <el-progress 
                    :percentage="getWaterProgress().percentage" 
                    :stroke-width="8" 
                    :show-text="false"
                    :color="getProgressColor(getWaterProgress().percentage)"
                  />
                  <div class="progress-tip">{{ getWaterProgress().tip }}</div>
                </div>
              </div>

              <div class="goal-detail-item">
                <div class="goal-header">
                  <div class="goal-icon exercise-icon">
                    <div class="icon-content">🏃</div>
                  </div>
                  <div class="goal-info">
                    <span class="goal-name">运动目标</span>
                    <span class="goal-target">{{ getPersonalizedExerciseGoal() }}分钟</span>
                    <div class="data-source">
                      <el-tag size="small" type="info">智能估算</el-tag>
                    </div>
                  </div>
                </div>
                <div class="goal-progress-section">
                  <div class="progress-info">
                    <span class="current-value">{{ getExerciseProgress().current }}分钟</span>
                    <span class="progress-percentage">
                      {{ getExerciseProgress().percentage }}%
                    </span>
                  </div>
                  <el-progress 
                    :percentage="getExerciseProgress().percentage" 
                    :stroke-width="8" 
                    :show-text="false"
                    :color="getProgressColor(getExerciseProgress().percentage)"
                  />
                  <div class="progress-tip">{{ getExerciseProgress().tip }}</div>
                </div>
              </div>

              <div class="goal-detail-item">
                <div class="goal-header">
                  <div class="goal-icon nutrition-icon">
                    <div class="icon-content">🥗</div>
                  </div>
                  <div class="goal-info">
                    <span class="goal-name">营养目标</span>
                    <span class="goal-target">{{ getPersonalizedNutritionGoal() }}</span>
                    <div class="data-source">
                      <el-tag size="small" type="info">AI分析</el-tag>
                    </div>
                  </div>
                </div>
                <div class="goal-progress-section">
                  <div class="progress-info">
                    <span class="current-value">{{ getNutritionProgress() }}%</span>
                    <span class="progress-percentage">
                      {{ getNutritionProgress() }}%
                    </span>
                  </div>
                  <el-progress 
                    :percentage="getNutritionProgress()" 
                    :stroke-width="8" 
                    :show-text="false"
                    :color="getProgressColor(getNutritionProgress())"
                  />
                  <div class="progress-tip">基于BMI和饮食记录AI分析</div>
                </div>
              </div>
            </div>
            <div class="goal-explanation">
              <strong>营养目标：</strong>基于BMI和饮食记录AI分析，评估营养均衡程度
            </div>
          </div>
        </div>
        
        <div class="help-section">
          <h4>💡 使用建议</h4>
          <ul class="suggestions">
            <li>定期更新您的健康档案，让AI分析更准确</li>
            <li>养成记录健康数据的习惯，数据越完整分析越精准</li>
            <li>系统会根据您的目标提供个性化建议</li>
            <li>未来可接入智能设备实现自动数据同步</li>
          </ul>
        </div>
      </div>
    </div>

    <!-- 健康档案对话框 -->
    <HealthProfileDialog 
      v-model="showProfileDialog" 
      :profile="userProfile"
      @profile-updated="loadHealthProfile"
    />

    <!-- 健康评分标准说明对话框 -->
    <el-dialog
      v-model="showScoreStandardDialog"
      title="健康评分标准说明"
      width="700px"
      :before-close="() => showScoreStandardDialog = false"
    >
      <div class="score-standard-help">
        <div class="help-section">
          <h4>📊 综合健康评分计算方式</h4>
          <p class="formula-desc">综合评分 = BMI评分×25% + 步数评分×30% + 睡眠评分×25% + 血压评分×20%</p>
        </div>

        <div class="help-section">
          <h4>🎯 各项评分标准</h4>
          <div class="standard-items">
            <div class="standard-item">
              <div class="item-header">
                <el-tag type="success">BMI指数 (25%)</el-tag>
              </div>
              <ul>
                <li><strong>满分100分：</strong>BMI在 18.5 ~ 24 之间</li>
                <li><strong>扣分规则：</strong>每偏离正常范围1个单位扣2分，最低40分</li>
                <li>BMI = 体重(kg) ÷ 身高²(m)</li>
              </ul>
            </div>

            <div class="standard-item">
              <div class="item-header">
                <el-tag type="primary">步数达成 (30%)</el-tag>
              </div>
              <ul>
                <li><strong>满分100分：</strong>达到或超过每日步数目标</li>
                <li><strong>计算公式：</strong>实际步数 ÷ 目标步数 × 100（上限100分）</li>
                <li>默认目标：8000步/天（可在档案中自定义）</li>
              </ul>
            </div>

            <div class="standard-item">
              <div class="item-header">
                <el-tag type="warning">睡眠时长 (25%)</el-tag>
              </div>
              <ul>
                <li><strong>满分100分：</strong>睡眠时长在 7~9 小时之间</li>
                <li><strong>扣分规则：</strong>每偏离正常范围1小时扣2分，最低40分</li>
                <li>建议保持规律作息，避免熬夜</li>
              </ul>
            </div>

            <div class="standard-item">
              <div class="item-header">
                <el-tag type="danger">血压指标 (20%)</el-tag>
              </div>
              <ul>
                <li><strong>收缩压满分：</strong>90~140 mmHg</li>
                <li><strong>舒张压满分：</strong>60~90 mmHg</li>
                <li><strong>计算方式：</strong>（收缩压评分 + 舒张压评分）÷ 2</li>
                <li>未记录血压时默认60分</li>
              </ul>
            </div>
          </div>
        </div>

        <div class="help-section">
          <h4>🏆 健康等级划分</h4>
          <div class="level-items">
            <div class="level-item excellent">
              <span class="level-badge">优秀</span>
              <span class="level-range">≥ 85分</span>
              <span class="level-desc">各项指标均达到理想水平</span>
            </div>
            <div class="level-item good">
              <span class="level-badge">良好</span>
              <span class="level-range">75~84分</span>
              <span class="level-desc">大部分指标处于正常范围</span>
            </div>
            <div class="level-item fair">
              <span class="level-badge">一般</span>
              <span class="level-range">65~74分</span>
              <span class="level-desc">部分指标需要关注和改善</span>
            </div>
            <div class="level-item poor">
              <span class="level-badge">较差</span>
              <span class="level-range">&lt; 65分</span>
              <span class="level-desc">多项指标需要重点关注</span>
            </div>
          </div>
        </div>

        <div class="help-section tips-section">
          <h4>💡 提升建议</h4>
          <ul>
            <li>保持BMI在正常范围内，注意饮食均衡</li>
            <li>每天坚持步行，逐步达成步数目标</li>
            <li>保证7-9小时睡眠，固定作息时间</li>
            <li>定期测量血压，及时记录数据</li>
          </ul>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" @click="showScoreStandardDialog = false">我知道了</el-button>
      </template>
    </el-dialog>

    <!-- 数据来源说明对话框 -->
    <el-dialog
      v-model="showDataSourceHelp"
      title="健康数据来源说明"
      width="600px"
      :before-close="() => showDataSourceHelp = false"
    >
      <div class="data-source-help">
        <div class="help-section">
          <h4>📊 数据来源分类</h4>
          <div class="source-types">
            <div class="source-type">
              <el-tag type="success" size="small">AI分析</el-tag>
              <span>基于用户档案和BMI等基础信息，通过AI算法智能分析</span>
            </div>
            <div class="source-type">
              <el-tag type="info" size="small">智能估算</el-tag>
              <span>根据用户活动水平、年龄、体重等因素智能估算</span>
            </div>
            <div class="source-type">
              <el-tag type="warning" size="small">手动记录</el-tag>
              <span>需要用户主动记录，系统提供便捷的输入界面</span>
            </div>
          </div>
        </div>
        
        <div class="help-section">
          <h4>🎯 各项目标说明</h4>
          <div class="goal-explanations">
            <div class="goal-explanation">
              <strong>步数目标：</strong>基于您的活动水平智能估算，建议多走动增加日常活动量
            </div>
            <div class="goal-explanation">
              <strong>睡眠目标：</strong>需要手动记录睡眠时长，建议保持7-9小时规律作息
            </div>
            <div class="goal-explanation">
              <strong>饮水目标：</strong>需要手动记录饮水量，建议每日2000-2500ml
            </div>
            <div class="goal-explanation">
              <strong>运动目标：</strong>需要手动记录运动时长，建议每周150分钟中等强度运动
            </div>
            <div class="goal-explanation">
              <strong>营养目标：</strong>基于BMI和饮食记录AI分析，评估营养均衡程度
            </div>
          </div>
        </div>
        
        <div class="help-section">
          <h4>💡 使用建议</h4>
          <ul class="suggestions">
            <li>定期更新您的健康档案，让AI分析更准确</li>
            <li>养成记录健康数据的习惯，数据越完整分析越精准</li>
            <li>系统会根据您的目标提供个性化建议</li>
            <li>未来可接入智能设备实现自动数据同步</li>
          </ul>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="showDataSourceHelp = false">知道了</el-button>
      </template>
    </el-dialog>

    <!-- 数据录入对话框 -->
    <HealthDataInputDialog 
      v-model="showDataInputDialog"
      :user-profile="userProfile"
      :current-health-data="currentHealthData"
      @data-saved="handleDataSaved"
    />

    <!-- 健康记录弹窗 -->
    <el-dialog
      v-model="showHealthRecordsDialog"
      title="📋 健康记录"
      width="900px"
      :before-close="() => showHealthRecordsDialog = false"
    >
      <div class="health-records-dialog">
        <!-- 数据保留政策提示 -->
        <div class="data-retention-notice">
          <div class="notice-icon">
            <el-icon><InfoFilled /></el-icon>
          </div>
          <div class="notice-content">
            <h5>数据保留政策</h5>
            <p>为了确保数据安全和隐私保护，系统将自动清理超过30天的健康记录数据。建议您定期导出并备份重要的健康数据。</p>
          </div>
        </div>

        <!-- 记录统计 -->
        <div class="records-header">
          <div class="stats-info">
            <span class="total-records">共 {{ totalRecords }} 条记录</span>
          </div>
          <el-button type="primary" @click="exportHealthData" size="small">
            <el-icon><Download /></el-icon>
            导出Excel
          </el-button>
        </div>

        <!-- 记录列表 -->
        <div v-if="healthRecords.length === 0" class="empty-records">
          <el-icon class="no-data-icon"><DocumentDelete /></el-icon>
          <p>暂无健康记录</p>
          <p style="font-size: 14px; color: #909399;">请先添加健康数据</p>
        </div>

        <div v-else class="records-table">
          <table class="health-records-table">
            <thead>
              <tr>
                <th>日期</th>
                <th>步数</th>
                <th>睡眠</th>
                <th>饮水量</th>
                <th>心率</th>
                <th>体重</th>
                <th>心情</th>
                <th>备注</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(record, index) in healthRecords" :key="index">
                <td class="date-cell">
                  <span class="date">{{ formatDate(record.date || record.createdAt) }}</span>
                  <span class="weekday">{{ getWeekDay(record.date || record.createdAt) }}</span>
                </td>
                <td>{{ record.steps || '--' }}</td>
                <td>{{ record.sleepTime ? `${record.sleepTime}h` : '--' }}</td>
                <td>{{ record.waterIntake ? `${record.waterIntake}ml` : '--' }}</td>
                <td>{{ record.heartRate ? `${record.heartRate}bpm` : '--' }}</td>
                <td>{{ record.weight ? `${record.weight}kg` : '--' }}</td>
                <td>{{ record.moodScore ? `${record.moodScore}/10` : '--' }}</td>
                <td class="notes-cell" :title="record.notes">{{ record.notes || '--' }}</td>
              </tr>
            </tbody>
          </table>
        </div>

        <!-- 分页器 -->
        <div v-if="totalRecords > pageSize" class="records-pagination">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="totalRecords"
            @current-change="handlePageChange"
            layout="prev, pager, next"
            small
          />
        </div>
      </div>
    </el-dialog>
    
      </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Monitor, TrendCharts, Flag, User, Calendar, Plus,
  Position, Moon, ChatDotRound, Refresh, InfoFilled,
  Operation, Edit, Apple, Check, FirstAidKit,
  Download, Document, Star, DocumentDelete
} from '@element-plus/icons-vue'
import HealthProfileDialog from './HealthProfileDialog.vue'
import HealthDataInputDialog from './HealthDataInputDialog.vue'
import { healthManagementApi } from '@/api/healthManagement'
import { createHealthReportHtml, generateRecommendationsHtml } from '@/utils/healthReportTemplate'
import * as XLSX from 'xlsx'

const router = useRouter()

// 响应式数据
const healthScore = ref(null)
const userProfile = ref(null)
const todayData = ref(null)
const showProfileDialog = ref(false)
const showDataSourceHelp = ref(false)
const showDataInputDialog = ref(false)
const showHealthRecordsDialog = ref(false)
const showScoreStandardDialog = ref(false)
const loading = ref(false)
const error = ref(null)
const healthRecords = ref([])
const currentPage = ref(1)
const pageSize = ref(5)
const totalRecords = ref(0)

// 当前健康数据 - 从用户实际记录中获取
const currentHealthData = ref({
  bmi: null,
  heartRate: null,
  bloodPressureSystolic: null,
  bloodPressureDiastolic: null,
  bloodPressure: null,
  sleepTime: null,
  sleepQuality: null,
  moodScore: null,
  stressScore: null,
  waterIntake: null,
  steps: null,
  exerciseDuration: null
})

// 计算属性
const goalProgress = computed(() => {
  if (!userProfile.value) return 0
  const profile = userProfile.value
  let completedGoals = 0
  let totalGoals = 0
  
  if (profile.dailyStepGoal) {
    totalGoals++
    if (todayData.value?.steps >= profile.dailyStepGoal) completedGoals++
  }
  if (profile.dailySleepGoal) {
    totalGoals++
    if (todayData.value?.sleepTime >= profile.dailySleepGoal) completedGoals++
  }
  if (profile.dailyWaterGoal) {
    totalGoals++
    if (todayData.value?.waterIntake >= profile.dailyWaterGoal) completedGoals++
  }
  
  return totalGoals > 0 ? Math.round((completedGoals / totalGoals) * 100) : 0
})

// 方法
const loadHealthProfile = async () => {
  try {
    const response = await healthManagementApi.getHealthProfile()
    // 处理Result结构响应
    if (response.success) {
      userProfile.value = response.data
      // 同步用户基础信息到当前健康数据中
      if (userProfile.value?.bmi && !currentHealthData.value.bmi) {
        currentHealthData.value.bmi = userProfile.value.bmi
      }
      if (userProfile.value?.height && !currentHealthData.value.height) {
        currentHealthData.value.height = userProfile.value.height
      }
      if (userProfile.value?.weight && !currentHealthData.value.weight) {
        currentHealthData.value.weight = userProfile.value.weight
      }
    } else {
      console.error('获取健康档案失败:', response.message)
    }
  } catch (error) {
    console.error('加载健康档案失败:', error)
  }
}

const loadHealthScore = async () => {
  try {
    const response = await healthManagementApi.getHealthScore()
    if (response && response.success && response.data) {
      healthScore.value = response.data
      console.log('已加载最新健康评分:', response.data.overallScore)
    } else {
      // 无历史评分时使用兜底展示，避免页面空白
      healthScore.value = {
        overallScore: 85,
        nutritionScore: 80,
        exerciseScore: 90,
        lifestyleScore: 85,
        sleepScore: 75,
        healthLevel: 'GOOD',
        improvementTips: '建议增加有氧运动,保持规律作息',
        assessmentDate: new Date().toISOString()
      }
      if (response && !response.success) {
        console.warn('获取健康评分失败，使用兜底数据:', response.message)
      }
    }
  } catch (error) {
    console.error('加载健康评分失败:', error)
    healthScore.value = {
      overallScore: 85,
      nutritionScore: 80,
      exerciseScore: 90,
      lifestyleScore: 85,
      sleepScore: 75,
      healthLevel: 'GOOD',
      improvementTips: '建议增加有氧运动,保持规律作息',
      assessmentDate: new Date().toISOString()
    }
  }
}

// 检查日期是否是今天
const isTodayDate = (dateString) => {
  if (!dateString) return false
  
  const inputDate = new Date(dateString)
  const today = new Date()
  
  // 比较年月日，不考虑时间
  const inputDateOnly = new Date(inputDate.getFullYear(), inputDate.getMonth(), inputDate.getDate())
  const todayOnly = new Date(today.getFullYear(), today.getMonth(), today.getDate())
  
  return inputDateOnly.getTime() === todayOnly.getTime()
}

const loadTodayData = async () => {
  try {
    console.log('开始加载今日数据...')
    
    // 先尝试获取健康概览数据
    const overviewResponse = await healthManagementApi.getHealthOverview()
    console.log('概览API响应:', overviewResponse)
    
    let rawData = null
    
    if (overviewResponse.success && overviewResponse.data) {
      // 如果概览数据包含趋势数据，使用最新的趋势数据
      if (overviewResponse.data.trendData && overviewResponse.data.trendData.length > 0) {
        rawData = overviewResponse.data.trendData[0]
        console.log('使用概览中的趋势数据:', rawData)
      } else {
        rawData = overviewResponse.data
        console.log('使用概览数据:', rawData)
      }
    } else {
      // 如果概览API失败，使用趋势API
      console.log('概览API失败，尝试趋势API...')
      const response = await healthManagementApi.getHealthDataTrend(1)
      console.log('趋势API响应:', response)
      
      if (response.success && response.data && response.data.length > 0) {
        rawData = response.data[0]
        console.log('使用趋势数据:', rawData)
      }
    }
    
    // 检查数据是否是今天的
    if (rawData && rawData.date) {
      const isToday = isTodayDate(rawData.date)
      console.log('数据日期:', rawData.date, '是否是今天:', isToday)
      
      if (isToday) {
        todayData.value = rawData
      } else {
        console.log('数据不是今天的，设置为null')
        todayData.value = null
      }
    } else if (rawData && rawData.createdAt) {
      // 如果使用 createdAt 字段
      const isToday = isTodayDate(rawData.createdAt)
      console.log('数据创建日期:', rawData.createdAt, '是否是今天:', isToday)
      
      if (isToday) {
        todayData.value = rawData
      } else {
        console.log('数据不是今天的，设置为null')
        todayData.value = null
      }
    } else {
      console.log('没有数据或没有日期字段，设置为null')
      todayData.value = null
    }
    
    // 更新当前健康数据
    if (todayData.value) {
      currentHealthData.value = {
        bmi: todayData.value.bmi || userProfile.value?.bmi || null,
        height: todayData.value.height || userProfile.value?.height || null,
        weight: todayData.value.weight || userProfile.value?.weight || null,
        heartRate: todayData.value.heartRate || null,
        bloodPressureSystolic: todayData.value.bloodPressureSystolic || null,
        bloodPressureDiastolic: todayData.value.bloodPressureDiastolic || null,
        bloodPressure: todayData.value.bloodPressure || 
          (todayData.value.bloodPressureSystolic && todayData.value.bloodPressureDiastolic ? 
            `${todayData.value.bloodPressureSystolic}/${todayData.value.bloodPressureDiastolic}` : null),
        sleepTime: todayData.value.sleepTime || null,
        sleepQuality: todayData.value.sleepQuality || null,
        moodScore: todayData.value.moodScore || null,
        stressScore: todayData.value.stressScore || null,
        waterIntake: todayData.value.waterIntake || null,
        steps: todayData.value.steps || null,
        exerciseDuration: todayData.value.exerciseDuration || null,
        exerciseType: todayData.value.exerciseType || null,
        bloodSugar: todayData.value.bloodSugar || null,
        notes: todayData.value.notes || null
      }
      console.log('当前健康数据:', currentHealthData.value)
    } else {
      console.log('今天没有记录数据，设置为空状态')
      // 没有今天的数据时，只保留档案数据
      currentHealthData.value = {
        bmi: userProfile.value?.bmi || null,
        height: userProfile.value?.height || null,
        weight: userProfile.value?.weight || null,
        heartRate: null,
        bloodPressureSystolic: null,
        bloodPressureDiastolic: null,
        bloodPressure: null,
        sleepTime: null,
        sleepQuality: null,
        moodScore: null,
        stressScore: null,
        waterIntake: null,
        steps: null,
        exerciseDuration: null,
        exerciseType: null,
        bloodSugar: null,
        notes: null
      }
    }
  } catch (error) {
    console.error('加载今日数据失败:', error)
    // 出错时设置为空状态
    todayData.value = null
  }
}

const calculateHealthScore = async () => {
  // 检查必填数据
  const requiredFields = [
    { key: 'bmi', name: 'BMI指数', hasValue: currentHealthData.value.bmi !== null && currentHealthData.value.bmi !== undefined },
    { key: 'heartRate', name: '心率', hasValue: currentHealthData.value.heartRate !== null && currentHealthData.value.heartRate !== undefined },
    { key: 'bloodPressureSystolic', name: '血压收缩压', hasValue: currentHealthData.value.bloodPressureSystolic !== null && currentHealthData.value.bloodPressureSystolic !== undefined },
    { key: 'bloodPressureDiastolic', name: '血压舒张压', hasValue: currentHealthData.value.bloodPressureDiastolic !== null && currentHealthData.value.bloodPressureDiastolic !== undefined },
    { key: 'sleepTime', name: '睡眠时长', hasValue: currentHealthData.value.sleepTime !== null && currentHealthData.value.sleepTime !== undefined },
    { key: 'moodScore', name: '心情评分', hasValue: currentHealthData.value.moodScore !== null && currentHealthData.value.moodScore !== undefined },
    { key: 'stressScore', name: '压力评分', hasValue: currentHealthData.value.stressScore !== null && currentHealthData.value.stressScore !== undefined },
    { key: 'weight', name: '体重', hasValue: currentHealthData.value.weight !== null && currentHealthData.value.weight !== undefined }
  ]
  
  const missingFields = requiredFields.filter(field => !field.hasValue)
  
  if (missingFields.length > 0) {
    const missingFieldNames = missingFields.map(field => field.name).join('、')
    ElMessage.warning({
      message: `请先完善以下必填信息：${missingFieldNames}`,
      duration: 5000,
      showClose: true
    })
    
    // 显示详细提示
    ElMessageBox.alert(
      `健康评估需要以下必填数据：\n\n${missingFields.map(field => `• ${field.name}`).join('\n')}\n\n请先完善这些信息后再进行评估。`,
      '数据不完整',
      {
        confirmButtonText: '去完善数据',
        type: 'warning',
        callback: () => {
          showDataInputDialog.value = true
        }
      }
    )
    return
  }
  
  // 统一使用前端计算逻辑，确保前后端评分一致
  try {
    await localEvaluateHealthScore()
    ElMessage.success('健康评分已更新')
    
    // 显示生成健康报告提示
    setTimeout(() => {
      ElMessageBox.confirm(
        '健康评估已完成！需要生成健康报告吗？',
        '健康评估完成',
        {
          confirmButtonText: '生成报告',
          cancelButtonText: '稍后再说',
          type: 'success',
          center: true
        }
      ).then(() => {
        generateHtmlReport()
      }).catch(() => {
        // 用户取消，不做任何操作
      })
    }, 1000)
  } catch (error) {
    console.error('计算健康评分失败:', error)
    ElMessage.error('健康评分计算失败')
  }
}

const refreshAdvice = () => {
  loadHealthScore()
}
// 本地兜底健康评估
const localEvaluateHealthScore = async () => {
  const bmi = currentHealthData.value.bmi
  const steps = todayData.value?.steps || 0
  const sleep = todayData.value?.sleepTime || 0
  const bpS = currentHealthData.value.bloodPressureSystolic
  const bpD = currentHealthData.value.bloodPressureDiastolic

  const scoreOf = (val, okMin, okMax, full = 100) => {
    if (val == null) return 60
    if (val >= okMin && val <= okMax) return full
    const diff = Math.min(Math.abs(val - okMin), Math.abs(val - okMax))
    return Math.max(40, full - diff * 2)
  }

  const bmiScore = scoreOf(bmi, 18.5, 24)
  const stepScore = Math.min(100, Math.round((steps / getPersonalizedStepGoal()) * 100))
  const sleepScore = scoreOf(sleep, 7, 9)
  const bpScore = (bpS && bpD) ? (scoreOf(bpS, 90, 140) + scoreOf(bpD, 60, 90)) / 2 : 60

  const overall = Math.round((bmiScore * 0.25) + (stepScore * 0.3) + (sleepScore * 0.25) + (bpScore * 0.2))

  const scoreData = {
    overallScore: overall,
    nutritionScore: Math.round(bmiScore),
    exerciseScore: Math.round(stepScore),
    lifestyleScore: Math.round((bpScore + stepScore) / 2),
    sleepScore: Math.round(sleepScore),
    healthLevel: overall >= 85 ? 'EXCELLENT' : overall >= 75 ? 'GOOD' : overall >= 65 ? 'FAIR' : 'POOR',
    improvementTips: genImprovementTips(overall, bmi, steps, sleep)
  }

  healthScore.value = scoreData

  // 保存评分到数据库，确保管理端数据同步
  try {
    const response = await healthManagementApi.saveHealthScore(scoreData)
    if (response && response.success) {
      console.log('健康评分已保存到数据库，评分:', overall)
    } else {
      console.warn('保存健康评分返回失败:', response?.message)
    }
  } catch (error) {
    console.error('保存健康评分到数据库失败:', error)
    // 不影响本地显示，但记录错误
  }
}

const genImprovementTips = (overall, bmi, steps, sleep) => {
  const tips = []
  if (bmi && (bmi < 18.5 || bmi > 24)) tips.push('BMI偏离正常范围，建议调整饮食结构与总热量。')
  if (steps < getPersonalizedStepGoal()) tips.push('今日步数未达标，可增加通勤步行与饭后散步。')
  if (sleep < 7 || sleep > 9) tips.push('睡眠时长不佳，建议固定作息并减少睡前用屏。')
  if (!tips.length) tips.push('各项指标良好，请继续保持健康生活方式。')
  return tips.join(' ')
}


// 生成 HTML 报告并下载
const generateHtmlReport = () => {
  console.log('生成报告函数被调用')
  ElMessage.info('正在生成健康报告...')
  
  try {
    // 获取健康等级文本
    const getHealthLevelText = (score) => {
      if (score >= 90) return '优秀'
      if (score >= 80) return '良好'
      if (score >= 70) return '一般'
      if (score >= 60) return '较差'
      return '需要改善'
    }
    
    const getLevelDescription = (score) => {
      if (score >= 90) return '您的健康状况非常优秀，各项指标都达到了理想水平，请继续保持！'
      if (score >= 80) return '您的健康状况良好，大部分指标都处于正常范围，还有进一步提升的空间。'
      if (score >= 70) return '您的健康状况一般，部分指标需要关注和改善，建议调整生活方式。'
      if (score >= 60) return '您的健康状况较差，多项指标需要重点关注，建议及时调整并咨询医生。'
      return '您的健康状况需要立即改善，建议尽快调整生活方式并寻求专业医疗建议。'
    }
    
    const overallScore = typeof healthScore.value === 'object' ? (healthScore.value?.overallScore || 0) : (healthScore.value || 0)
    const healthLevelText = getHealthLevelText(overallScore)
    const healthLevelDescription = getLevelDescription(overallScore)
    
    // 生成建议HTML
    const recommendationsHtml = generateRecommendationsHtml(overallScore, todayData.value, currentHealthData.value)
    
    // 调试数据
    console.log('todayData.value:', todayData.value)
    console.log('currentHealthData.value:', currentHealthData.value)
    console.log('userProfile.value:', userProfile.value)
    
    // 使用本次评估的真实各项分数（与雷达图、健康评估一致），无则按综合分比例兜底
    const hs = healthScore.value
    const reportData = {
      overallScore,
      healthLevelText,
      healthLevelDescription,
      profile: userProfile.value,
      current: currentHealthData.value,
      stepGoal: userProfile.value?.dailyStepGoal || 8000,
      sleepGoal: userProfile.value?.dailySleepGoal || 8,
      waterGoal: userProfile.value?.dailyWaterGoal || 2000,
      exerciseGoal: userProfile.value?.dailyExerciseGoal || 30,
      currentSteps: todayData.value?.steps || currentHealthData.value?.steps || 0,
      currentSleep: todayData.value?.sleepTime || currentHealthData.value?.sleepTime || 0,
      currentWater: todayData.value?.waterIntake || currentHealthData.value?.waterIntake || 0,
      currentExerciseDuration: todayData.value?.exerciseDuration || currentHealthData.value?.exerciseDuration || 0,
      today: todayData.value,
      nutritionScore: hs?.nutritionScore ?? Math.round(overallScore * 0.9),
      exerciseScore: hs?.exerciseScore ?? Math.round(overallScore * 0.8),
      sleepScore: hs?.sleepScore ?? Math.round(overallScore * 0.85),
      lifestyleScore: hs?.lifestyleScore ?? Math.round(overallScore * 0.75),
      recommendationsHtml
    }
    
    console.log('reportData:', reportData)
    
    // 生成HTML内容
    const htmlContent = createHealthReportHtml(reportData)
    
    // 创建并下载文件
    const blob = new Blob([htmlContent], { type: 'text/html;charset=utf-8' })
  const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `AI个性化健康报告_${new Date().toISOString().split('T')[0]}.html`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
  URL.revokeObjectURL(url)
    
    console.log('健康报告生成完成')
    ElMessage.success('个性化健康报告已生成并下载！')
  } catch (error) {
    console.error('生成报告失败:', error)
    ElMessage.error('生成报告失败: ' + (error.message || '未知错误'))
  }
}


// 处理数据保存后的回调
const handleDataSaved = async () => {
  try {
    console.log('数据保存成功，开始刷新页面数据...')
    
    // 添加短暂延迟确保后端数据同步
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    console.log('开始刷新今日数据...')
    await loadTodayData()
    
    console.log('开始刷新健康记录...')
    await loadHealthRecords(1)
    
    console.log('开始刷新健康评分...')
    await loadHealthScore()
    
    console.log('数据刷新完成')
    ElMessage.success('健康数据已更新')
  } catch (error) {
    console.error('刷新数据失败:', error)
    ElMessage.error('数据更新失败，请手动刷新')
  }
}

// 刷新健康状况
const refreshHealthStatus = () => {
  loadTodayData()
  ElMessage.success('健康状况已刷新')
}

// BMI状态判断
const getBMIStatus = (bmi) => {
  if (!bmi) return '未测量'
  if (bmi < 18.5) return '偏瘦'
  if (bmi < 24) return '正常'
  if (bmi < 28) return '超重'
  return '肥胖'
}

const getBMITagType = (bmi) => {
  if (!bmi) return 'info'
  if (bmi < 18.5) return 'warning'
  if (bmi < 24) return 'success'
  if (bmi < 28) return 'warning'
  return 'danger'
}

// 心率状态判断
const getHeartRateStatus = (heartRate) => {
  if (!heartRate) return '未测量'
  if (heartRate < 50) return '过慢'
  if (heartRate < 60) return '偏慢'
  if (heartRate <= 100) return '正常'
  if (heartRate <= 120) return '偏快'
  return '过快'
}

const getHeartRateTagType = (heartRate) => {
  if (!heartRate) return 'info'
  if (heartRate < 50 || heartRate > 120) return 'danger'
  if (heartRate < 60 || heartRate > 100) return 'warning'
  return 'success'
}

// 血压状态判断
const getBloodPressureStatus = (systolic, diastolic) => {
  if (!systolic || !diastolic) return '未测量'
  if (systolic < 90 || diastolic < 60) return '低血压'
  if (systolic < 120 && diastolic < 80) return '正常'
  if (systolic < 140 && diastolic < 90) return '偏高'
  return '高血压'
}

const getBloodPressureTagType = (systolic, diastolic) => {
  if (!systolic || !diastolic) return 'info'
  if (systolic < 90 || diastolic < 60) return 'warning'
  if (systolic < 120 && diastolic < 80) return 'success'
  if (systolic < 140 && diastolic < 90) return 'warning'
  return 'danger'
}

// 睡眠状态判断
const getSleepStatus = (sleepTime) => {
  if (!sleepTime) return '未记录'
  if (sleepTime < 6) return '不足'
  if (sleepTime < 7) return '偏少'
  if (sleepTime <= 9) return '充足'
  return '过多'
}

const getSleepTagType = (sleepTime) => {
  if (!sleepTime) return 'info'
  if (sleepTime < 6 || sleepTime > 9) return 'danger'
  if (sleepTime < 7 || sleepTime > 8) return 'warning'
  return 'success'
}

const goToHealthChat = () => {
  router.push('/healthChat')
}

const getScoreColor = (score) => {
  if (!score) return '#909399'
  if (score >= 90) return '#67C23A'
  if (score >= 80) return '#409EFF'
  if (score >= 70) return '#E6A23C'
  if (score >= 60) return '#F56C6C'
  return '#F56C6C'
}

const getScoreTagType = (level) => {
  if (!level) return 'info'
  const levelMap = {
    'EXCELLENT': 'success',
    'GOOD': 'primary',
    'FAIR': 'warning',
    'POOR': 'danger',
    'VERY_POOR': 'danger'
  }
  return levelMap[level] || 'info'
}

const getHealthLevelDescription = (level) => {
  if (!level) return '未评估'
  const levelMap = {
    'EXCELLENT': '优秀',
    'GOOD': '良好',
    'FAIR': '一般',
    'POOR': '较差',
    'VERY_POOR': '很差'
  }
  return levelMap[level] || '未评估'
}

// 心情状态判断
const getMoodStatus = (moodScore) => {
  if (!moodScore) return '未记录'
  if (moodScore >= 8) return '很好'
  if (moodScore >= 6) return '良好'
  if (moodScore >= 4) return '一般'
  return '较差'
}

const getMoodTagType = (moodScore) => {
  if (!moodScore) return 'info'
  if (moodScore >= 8) return 'success'
  if (moodScore >= 6) return 'primary'
  if (moodScore >= 4) return 'warning'
  return 'danger'
}

// 压力状态判断
const getStressStatus = (stressScore) => {
  if (!stressScore) return '未记录'
  if (stressScore <= 3) return '很低'
  if (stressScore <= 5) return '较低'
  if (stressScore <= 7) return '中等'
  return '较高'
}

const getStressTagType = (stressScore) => {
  if (!stressScore) return 'info'
  if (stressScore <= 3) return 'success'
  if (stressScore <= 5) return 'primary'
  if (stressScore <= 7) return 'warning'
  return 'danger'
}

// 血糖状态判断
const getBloodSugarStatus = (bloodSugar) => {
  if (!bloodSugar) return '未记录'
  if (bloodSugar < 3.9) return '偏低'
  if (bloodSugar <= 6.1) return '正常'
  if (bloodSugar <= 7.0) return '偏高'
  return '过高'
}

const getBloodSugarTagType = (bloodSugar) => {
  if (!bloodSugar) return 'info'
  if (bloodSugar < 3.9) return 'warning'
  if (bloodSugar <= 6.1) return 'success'
  if (bloodSugar <= 7.0) return 'warning'
  return 'danger'
}

// 体重状态判断
const getWeightStatus = (weight) => {
  if (!weight) return '未记录'
  // 这里可以根据用户的身高和BMI来判断体重是否正常
  // 暂时简单判断
  if (weight < 40) return '偏轻'
  if (weight > 120) return '偏重'
  return '正常'
}

const getWeightTagType = (weight) => {
  if (!weight) return 'info'
  if (weight < 40) return 'warning'
  if (weight > 120) return 'warning'
  return 'success'
}

// 运动类型状态判断
const getExerciseTypeStatus = (exerciseType) => {
  if (!exerciseType || exerciseType.trim() === '') return '未记录'
  return '已记录'
}

const getExerciseTypeTagType = (exerciseType) => {
  if (!exerciseType || exerciseType.trim() === '') return 'info'
  return 'success'
}

// 身高状态判断
const getHeightStatus = (height) => {
  if (!height) return '未记录'
  if (height < 150) return '偏矮'
  if (height > 190) return '偏高'
  return '正常'
}

const getHeightTagType = (height) => {
  if (!height) return 'info'
  if (height < 150) return 'warning'
  if (height > 190) return 'warning'
  return 'success'
}

// 健康趋势相关函数
const getTrendValue = (type) => {
  switch (type) {
    case 'steps':
      return currentHealthData.value.steps || '--'
    case 'sleep':
      return currentHealthData.value.sleepTime ? `${currentHealthData.value.sleepTime}h` : '--'
    case 'weight':
      return currentHealthData.value.weight ? `${currentHealthData.value.weight}kg` : '--'
    default:
      return '--'
  }
}

const getTrendDirection = (type) => {
  // 模拟趋势方向，实际应该基于历史数据计算
  const directions = ['up', 'down']
  return directions[Math.floor(Math.random() * directions.length)]
}

const getTrendPercentage = (type) => {
  // 模拟趋势百分比，实际应该基于历史数据计算
  return Math.floor(Math.random() * 20) + 1
}

const getTrendChangeClass = (type) => {
  const direction = getTrendDirection(type)
  return direction === 'up' ? 'trend-up' : 'trend-down'
}

// 数据统计相关函数
const getDataCompletionRate = () => {
  // 基础必填字段（从用户档案获取）
  const basicFields = ['height', 'weight', 'bmi']
  // 健康记录字段
  const healthFields = [
    'heartRate', 'bloodPressureSystolic', 'bloodPressureDiastolic',
    'sleepTime', 'moodScore', 'stressScore', 'steps',
    'waterIntake', 'sleepQuality', 'exerciseDuration', 'bloodSugar'
  ]
  
  const allFields = [...basicFields, ...healthFields]
  
  const completedFields = allFields.filter(field => {
    const value = currentHealthData.value[field]
    return value !== null && value !== undefined && value !== ''
  })
  
  return Math.round((completedFields.length / allFields.length) * 100)
}

const getWeeklyRecordCount = () => {
  // 基于实际健康记录总数计算
  return totalRecords.value
}

const getCompletedGoalsCount = () => {
  // 基于实际数据计算完成的目标数量
  let completedCount = 0
  
  // 检查步数目标
  if (currentHealthData.value.steps && userProfile.value?.dailyStepGoal) {
    if (currentHealthData.value.steps >= userProfile.value.dailyStepGoal * 0.8) {
      completedCount++
    }
  }
  
  // 检查睡眠目标
  if (currentHealthData.value.sleepTime && userProfile.value?.dailySleepGoal) {
    if (currentHealthData.value.sleepTime >= userProfile.value.dailySleepGoal * 0.8) {
      completedCount++
    }
  }
  
  // 检查饮水目标
  if (currentHealthData.value.waterIntake && userProfile.value?.dailyWaterGoal) {
    if (currentHealthData.value.waterIntake >= userProfile.value.dailyWaterGoal * 0.8) {
      completedCount++
    }
  }
  
  return completedCount
}

const getHealthReminders = () => {
  const reminders = []
  
  // 基于当前数据生成提醒
  if (!currentHealthData.value.steps || currentHealthData.value.steps < 5000) {
    reminders.push({
      id: 'steps',
      type: 'warning',
      icon: 'TrendCharts',
      text: '今日步数不足，建议增加运动',
      time: '2小时前'
    })
  }
  
  if (!currentHealthData.value.waterIntake || currentHealthData.value.waterIntake < 1500) {
    reminders.push({
      id: 'water',
      type: 'info',
      icon: 'Position',
      text: '记得多喝水，保持身体水分',
      time: '1小时前'
    })
  }
  
  if (!currentHealthData.value.sleepTime || currentHealthData.value.sleepTime < 7) {
    reminders.push({
      id: 'sleep',
      type: 'warning',
      icon: 'Moon',
      text: '睡眠时间不足，建议早睡',
      time: '30分钟前'
    })
  }
  
  // 默认提醒
  if (reminders.length === 0) {
    reminders.push({
      id: 'default',
      type: 'success',
      icon: 'Check',
      text: '今日健康数据记录良好',
      time: '刚刚'
    })
  }
  
  return reminders.slice(0, 3) // 最多显示3个提醒
}

const getTodayReminder = () => {
  const reminders = getHealthReminders()
  if (reminders.length > 0) {
    return reminders[0].text
  }
  return '今日健康数据记录良好，继续保持！'
}

// 健康记录相关方法
const loadHealthRecords = async (page = 1) => {
  try {
    console.log('加载健康记录...')
    
    // 使用新的API获取健康记录（包含扩展数据）
    const response = await healthManagementApi.getHealthRecords()
    console.log('健康记录API响应:', response)
    
    // 处理不同的响应格式
    let allRecords = []
    if (response.success !== undefined) {
      // 如果是Result格式
      if (response.success) {
        allRecords = response.data || []
      } else {
        console.error('获取健康记录失败:', response.message)
        allRecords = []
      }
    } else if (Array.isArray(response)) {
      // 如果直接返回数组
      allRecords = response
    } else if (response.data) {
      // 如果包装在data字段中
      allRecords = response.data
    } else {
      console.error('未知的响应格式:', response)
      allRecords = []
    }
    
    // 设置总数
    totalRecords.value = allRecords.length
    
    // 分页处理
    const startIndex = (page - 1) * pageSize.value
    const endIndex = startIndex + pageSize.value
    healthRecords.value = allRecords.slice(startIndex, endIndex)
    
    currentPage.value = page
    
    console.log('健康记录数据:', healthRecords.value)
    console.log('总记录数:', totalRecords.value)
  } catch (error) {
    console.error('加载健康记录失败:', error)
    healthRecords.value = []
    totalRecords.value = 0
  }
}

const refreshHealthRecords = () => {
  loadHealthRecords(currentPage.value)
}

const handlePageChange = (page) => {
  loadHealthRecords(page)
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN', {
    month: '2-digit',
    day: '2-digit'
  })
}

const getWeekDay = (dateString) => {
  const date = new Date(dateString)
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return weekDays[date.getDay()]
}

const viewRecordDetail = (record) => {
  // 查看记录详情
  ElMessage.info('查看记录详情功能开发中...')
}

// 导出健康数据到Excel
const exportHealthData = async () => {
  try {
    if (healthRecords.value.length === 0) {
      ElMessage.warning('暂无健康记录数据可导出')
      return
    }

    // 显示加载提示
    const loadingMessage = ElMessage({
      message: '正在准备导出数据...',
      type: 'info',
      duration: 0
    })

    // 获取所有健康记录数据（不分页）
    const response = await healthManagementApi.getHealthRecords()
    let allRecords = []
    
    if (response.success !== undefined) {
      if (response.success) {
        allRecords = response.data || []
      }
    } else if (Array.isArray(response)) {
      allRecords = response
    } else if (response.data) {
      allRecords = response.data
    }

    if (allRecords.length === 0) {
      loadingMessage.close()
      ElMessage.warning('暂无健康记录数据可导出')
      return
    }

    // 准备Excel数据
    const excelData = allRecords.map((record, index) => {
      return {
        '序号': index + 1,
        '日期': record.date,
        '步数': record.steps || '--',
        '睡眠时长(小时)': record.sleepTime || '--',
        '体重(kg)': record.weight || '--',
        '饮水量(ml)': record.waterIntake || '--',
        '心率(bpm)': record.heartRate || '--',
        '收缩压(mmHg)': record.bloodPressureSystolic || '--',
        '舒张压(mmHg)': record.bloodPressureDiastolic || '--',
        '睡眠质量(1-10)': record.sleepQuality || '--',
        '心情评分(1-10)': record.moodScore || '--',
        '压力评分(1-10)': record.stressScore || '--',
        '血糖(mmol/L)': record.bloodSugar || '--',
        '运动类型': record.exerciseType || '--',
        '运动时长(分钟)': record.exerciseDuration || '--',
        '备注': record.notes || '--'
      }
    })

    // 创建工作簿
    const wb = XLSX.utils.book_new()
    
    // 创建工作表
    const ws = XLSX.utils.json_to_sheet(excelData)
    
    // 设置列宽
    const colWidths = [
      { wch: 8 },   // 序号
      { wch: 12 },  // 日期
      { wch: 10 },  // 步数
      { wch: 15 },  // 睡眠时长
      { wch: 12 },  // 体重
      { wch: 12 },  // 饮水量
      { wch: 10 },  // 心率
      { wch: 15 },  // 收缩压
      { wch: 15 },  // 舒张压
      { wch: 15 },  // 睡眠质量
      { wch: 15 },  // 心情评分
      { wch: 15 },  // 压力评分
      { wch: 15 },  // 血糖
      { wch: 15 },  // 运动类型
      { wch: 15 },  // 运动时长
      { wch: 20 }   // 备注
    ]
    ws['!cols'] = colWidths

    // 添加工作表到工作簿
    XLSX.utils.book_append_sheet(wb, ws, '健康记录数据')

    // 生成文件名
    const now = new Date()
    const fileName = `健康记录数据_${now.getFullYear()}${(now.getMonth() + 1).toString().padStart(2, '0')}${now.getDate().toString().padStart(2, '0')}.xlsx`

    // 导出文件
    XLSX.writeFile(wb, fileName)

    loadingMessage.close()
    ElMessage.success(`健康数据导出成功！共导出 ${allRecords.length} 条记录`)

  } catch (error) {
    console.error('导出健康数据失败:', error)
    ElMessage.error('导出失败，请重试')
  }
}


const getGoalProgress = (current, target) => {
  if (!current || !target) return 0
  return Math.min(100, Math.round((current / target) * 100))
}

// 个性化目标计算函数
const getPersonalizedStepGoal = () => {
  const age = userProfile.value?.age || 30
  const activityLevel = userProfile.value?.activityLevel || 'MODERATELY_ACTIVE'
  
  // 根据年龄和活动水平设定步数目标
  const baseSteps = {
    'SEDENTARY': 5000,
    'LIGHTLY_ACTIVE': 7500,
    'MODERATELY_ACTIVE': 10000,
    'VERY_ACTIVE': 12500,
    'EXTREMELY_ACTIVE': 15000
  }
  
  let target = baseSteps[activityLevel] || 10000
  
  // 年龄调整
  if (age > 65) target = Math.round(target * 0.8)
  else if (age < 25) target = Math.round(target * 1.1)
  
  return target
}

const getPersonalizedSleepGoal = () => {
  const age = userProfile.value?.age || 30
  
  // 根据年龄设定睡眠目标
  if (age < 18) return 9
  if (age < 25) return 8.5
  if (age < 65) return 8
  return 7.5
}

const getPersonalizedWaterGoal = () => {
  const weight = userProfile.value?.weight || 70
  const activityLevel = userProfile.value?.activityLevel || 'MODERATELY_ACTIVE'
  
  // 基础饮水量：体重(kg) * 35ml
  let baseWater = Math.round(weight * 35)
  
  // 活动水平调整
  const multiplier = {
    'SEDENTARY': 1.0,
    'LIGHTLY_ACTIVE': 1.2,
    'MODERATELY_ACTIVE': 1.4,
    'VERY_ACTIVE': 1.6,
    'EXTREMELY_ACTIVE': 1.8
  }
  
  return Math.round(baseWater * (multiplier[activityLevel] || 1.4))
}

const getPersonalizedExerciseGoal = () => {
  const healthGoal = userProfile.value?.healthGoal || 'MAINTAIN_HEALTH'
  const activityLevel = userProfile.value?.activityLevel || 'MODERATELY_ACTIVE'
  
  // 根据健康目标和活动水平设定运动时间
  const baseMinutes = {
    'LOSE_WEIGHT': 60,
    'GAIN_MUSCLE': 90,
    'MAINTAIN_HEALTH': 30,
    'IMPROVE_ENDURANCE': 45,
    'OTHER': 30
  }
  
  let target = baseMinutes[healthGoal] || 30
  
  // 活动水平调整
  if (activityLevel === 'SEDENTARY') target = Math.round(target * 1.5)
  else if (activityLevel === 'VERY_ACTIVE' || activityLevel === 'EXTREMELY_ACTIVE') {
    target = Math.round(target * 0.7)
  }
  
  return target
}

const getPersonalizedNutritionGoal = () => {
  const bmi = currentHealthData.value.bmi || 22.5
  const healthGoal = userProfile.value?.healthGoal || 'MAINTAIN_HEALTH'
  
  if (bmi < 18.5) return '增加营养摄入'
  if (bmi > 28) return '控制热量摄入'
  if (healthGoal === 'LOSE_WEIGHT') return '均衡饮食减脂'
  if (healthGoal === 'GAIN_MUSCLE') return '高蛋白增肌饮食'
  return '均衡营养饮食'
}

const getNutritionProgress = () => {
  // 基于用户档案和BMI计算营养目标完成度
  const bmi = currentHealthData.value.bmi || userProfile.value?.bmi || 22.5
  const healthGoal = userProfile.value?.healthGoal || 'MAINTAIN_HEALTH'
  
  // 根据BMI和健康目标计算营养完成度
  let baseScore = 80 // 基础分数
  
  // BMI调整
  if (bmi >= 18.5 && bmi <= 24) {
    baseScore += 15 // BMI正常范围加分
  } else if (bmi < 18.5 || bmi > 28) {
    baseScore -= 10 // BMI异常范围减分
  }
  
  // 健康目标调整
  if (healthGoal === 'LOSE_WEIGHT' && bmi > 24) {
    baseScore += 5 // 减重目标且BMI偏高时加分
  } else if (healthGoal === 'GAIN_MUSCLE' && bmi < 24) {
    baseScore += 5 // 增肌目标且BMI偏低时加分
  }
  
  return Math.min(100, Math.max(60, baseScore)) // 限制在60-100之间
}

// 获取进度条颜色
const getProgressColor = (percentage) => {
  if (percentage >= 80) return '#10b981'
  if (percentage >= 60) return '#f59e0b'
  if (percentage >= 40) return '#f97316'
  return '#ef4444'
}

// 智能步数进度计算
const getStepsProgress = () => {
  const current = currentHealthData.value.steps || 0
  const target = getPersonalizedStepGoal()
  const percentage = Math.min(100, Math.round((current / target) * 100))
  
  let tip = ''
  if (current === 0) {
    tip = '💡 请记录您的步数数据，建议根据活动水平设定目标'
  } else if (percentage < 50) {
    tip = '💡 建议：增加日常活动，如爬楼梯、步行通勤'
  } else if (percentage < 80) {
    tip = '💡 建议：继续保持，可适当增加运动强度'
  } else {
    tip = '💡 优秀：已达到目标，继续保持！'
  }
  
  return { current, percentage, tip }
}

// 睡眠进度计算
const getSleepProgress = () => {
  const current = currentHealthData.value.sleepTime || 0
  const target = getPersonalizedSleepGoal()
  const percentage = Math.min(100, Math.round((current / target) * 100))
  
  let tip = ''
  if (current === 0) {
    tip = '💡 请记录您的睡眠时长，建议7-9小时'
  } else if (current < 6) {
    tip = '💡 睡眠不足，建议调整作息时间'
  } else if (current > 9) {
    tip = '💡 睡眠过多，建议保持7-8小时'
  } else {
    tip = '💡 睡眠时长良好，继续保持规律作息'
  }
  
  return { current, percentage, tip }
}

// 饮水进度计算
const getWaterProgress = () => {
  const current = currentHealthData.value.waterIntake || 0
  const target = getPersonalizedWaterGoal()
  const percentage = Math.min(100, Math.round((current / target) * 100))
  
  let tip = ''
  if (current === 0) {
    tip = '💡 请记录您的饮水量，建议根据体重和活动量设定目标'
  } else if (percentage < 50) {
    tip = '💡 饮水不足，建议增加饮水量'
  } else if (percentage < 80) {
    tip = '💡 饮水良好，可适当增加'
  } else {
    tip = '💡 饮水充足，继续保持！'
  }
  
  return { current, percentage, tip }
}

// 运动进度计算
const getExerciseProgress = () => {
  const current = currentHealthData.value.exerciseDuration || 0
  const target = getPersonalizedExerciseGoal()
  const percentage = Math.min(100, Math.round((current / target) * 100))
  
  let tip = ''
  if (current === 0) {
    tip = '💡 请记录您的运动时长，建议根据健康目标设定运动计划'
  } else if (percentage < 50) {
    tip = '💡 运动不足，建议增加运动时间'
  } else if (percentage < 80) {
    tip = '💡 运动良好，可适当增加强度'
  } else {
    tip = '💡 运动充足，继续保持！'
  }
  
  return { current, percentage, tip }
}

// 步数状态判断
const getStepsStatus = (steps) => {
  if (!steps) return '未记录'
  if (steps < 5000) return '不足'
  if (steps < 8000) return '偏少'
  if (steps <= 12000) return '良好'
  return '优秀'
}

const getStepsTagType = (steps) => {
  if (!steps) return 'info'
  if (steps < 5000) return 'danger'
  if (steps < 8000) return 'warning'
  if (steps <= 12000) return 'success'
  return 'success'
}



// 生命周期
onMounted(async () => {
  loading.value = true
  error.value = null
  
  try {
    await Promise.all([
      loadHealthProfile(),
      loadHealthScore(),
      loadTodayData(),
      loadHealthRecords()
    ])
  } catch (err) {
    error.value = '加载健康数据失败，请稍后重试'
    console.error('初始化健康管理页面失败:', err)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.health-management-container {
  max-width: 1320px;
  margin: 0 auto;
  padding: 24px 32px;
  background: linear-gradient(135deg, #f0f9ff 0%, #ecfdf5 50%, #f0fdf4 100%);
  min-height: 100vh;
  position: relative;
}

.health-management-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(circle at 20% 20%, rgba(16, 185, 129, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(34, 197, 94, 0.06) 0%, transparent 50%),
    radial-gradient(circle at 40% 60%, rgba(59, 130, 246, 0.04) 0%, transparent 50%);
  pointer-events: none;
  z-index: 0;
}

.health-management-container > * {
  position: relative;
  z-index: 1;
}

.page-header {
  margin-bottom: 32px;
  position: relative;
  z-index: 1;
}

.header-content {
  text-align: center;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(248, 250, 252, 0.95) 100%);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 32px;
  box-shadow:
    0 20px 60px rgba(0, 0, 0, 0.08),
    0 8px 32px rgba(16, 185, 129, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(16, 185, 129, 0.1);
}

.page-title {
  font-size: 36px;
  font-weight: 800;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 16px 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  letter-spacing: -0.5px;
}

.page-subtitle {
  font-size: 16px;
  color: #64748b;
  margin: 0;
  font-weight: 500;
}

/* 紧凑布局优化 */
.health-management-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 0 16px;
}




/* 每日目标卡片 - 更紧凑的设计 */
.daily-goal-card {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.08) 0%, rgba(59, 130, 246, 0.06) 100%);
  border: 1px solid rgba(16, 185, 129, 0.2);
}

.goal-summary {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-bottom: 8px;
  flex: 1;
}

.goal-item-mini {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 11px;
  color: #64748b;
}

.goal-progress-mini {
  font-weight: 600;
  color: #10b981;
  font-size: 12px;
}

.goal-action-btn {
  width: 100%;
  height: 28px;
  font-size: 12px;
  margin-top: 4px;
}

/* 详细目标展示区域 - 更紧凑的网格 */
.detailed-goals-section {
  margin-bottom: 20px;
}

.goals-detail-card {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(248, 250, 252, 0.95) 100%);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  padding: 20px;
}

.goals-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.goal-detail-item {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 12px;
  padding: 16px;
  border: 1px solid rgba(16, 185, 129, 0.1);
  transition: all 0.3s ease;
}

.goal-detail-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(16, 185, 129, 0.15);
  border-color: rgba(16, 185, 129, 0.3);
}

.goal-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

/* 目标图标样式 - 使用emoji */
.goal-icon {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.steps-icon {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
}

.sleep-icon {
  background: linear-gradient(135deg, #8b5cf6, #7c3aed);
}

.water-icon {
  background: linear-gradient(135deg, #06b6d4, #0891b2);
}

.exercise-icon {
  background: linear-gradient(135deg, #f59e0b, #d97706);
}

.nutrition-icon {
  background: linear-gradient(135deg, #10b981, #059669);
}

.icon-content {
  filter: grayscale(0);
}

/* 数据源标签 */
.data-source {
  margin-top: 4px;
}

.data-source .el-tag {
  font-size: 10px;
  height: 18px;
  line-height: 16px;
}

/* 健康评分标准说明对话框样式 */
.score-standard-help {
  padding: 10px 0;
}

.score-standard-help .help-section {
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e5e7eb;
}

.score-standard-help .help-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
}

.score-standard-help h4 {
  margin: 0 0 16px 0;
  font-size: 16px;
  color: #1f2937;
  font-weight: 600;
}

.formula-desc {
  background: linear-gradient(135deg, #ecfdf5 0%, #d1fae5 100%);
  padding: 16px;
  border-radius: 10px;
  font-size: 15px;
  color: #065f46;
  font-weight: 500;
  text-align: center;
  border: 1px solid #a7f3d0;
}

.standard-items {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.standard-item {
  background: #f9fafb;
  border-radius: 10px;
  padding: 16px;
  border: 1px solid #e5e7eb;
}

.standard-item .item-header {
  margin-bottom: 12px;
}

.standard-item ul {
  margin: 0;
  padding-left: 20px;
  font-size: 13px;
  color: #4b5563;
  line-height: 1.8;
}

.standard-item ul li strong {
  color: #1f2937;
}

.level-items {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.level-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 16px;
  border-radius: 8px;
  background: #f9fafb;
}

.level-item.excellent {
  background: linear-gradient(135deg, #ecfdf5 0%, #d1fae5 100%);
  border-left: 4px solid #10b981;
}

.level-item.good {
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border-left: 4px solid #3b82f6;
}

.level-item.fair {
  background: linear-gradient(135deg, #fffbeb 0%, #fef3c7 100%);
  border-left: 4px solid #f59e0b;
}

.level-item.poor {
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
  border-left: 4px solid #ef4444;
}

.level-badge {
  font-weight: 600;
  font-size: 14px;
  min-width: 50px;
}

.level-range {
  font-size: 14px;
  color: #6b7280;
  min-width: 80px;
}

.level-desc {
  font-size: 13px;
  color: #4b5563;
  flex: 1;
}

.tips-section ul {
  margin: 0;
  padding-left: 20px;
  font-size: 14px;
  color: #4b5563;
  line-height: 2;
}

.tips-section ul li {
  padding-left: 8px;
}

@media (max-width: 768px) {
  .standard-items {
    grid-template-columns: 1fr;
  }
}

/* 数据来源说明对话框样式 */
.data-source-help {
  padding: 20px 0;
}

.help-section {
  margin-bottom: 24px;
}

.help-section h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #1f2937;
  font-weight: 600;
}

.source-types {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.source-type {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f9fafb;
  border-radius: 8px;
  border-left: 4px solid #10b981;
}

.source-type span {
  font-size: 14px;
  color: #4b5563;
  line-height: 1.5;
}

.goal-explanations {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.goal-explanation {
  padding: 8px 12px;
  background: #f3f4f6;
  border-radius: 6px;
  font-size: 14px;
  color: #374151;
  line-height: 1.5;
}

.goal-explanation strong {
  color: #1f2937;
}

.suggestions {
  margin: 0;
  padding-left: 20px;
}

.suggestions li {
  margin-bottom: 8px;
  font-size: 14px;
  color: #4b5563;
  line-height: 1.5;
}

.goal-info {
  flex: 1;
}

.goal-name {
  display: block;
  font-size: 12px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 2px;
}

.goal-target {
  font-size: 10px;
  color: #6b7280;
}

.goal-progress-section {
  margin-top: 8px;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.current-value {
  font-size: 14px;
  font-weight: 700;
  color: #1f2937;
}

.progress-percentage {
  font-size: 10px;
  font-weight: 600;
  color: #10b981;
  background: rgba(16, 185, 129, 0.1);
  padding: 2px 6px;
  border-radius: 4px;
}

/* 主要内容区域 - 更紧凑的布局 */
.main-content {
  margin-top: 20px;
}

.main-content .el-row {
  margin: 0 -10px;
}

.main-content .el-col {
  padding: 0 10px;
}

/* 内容卡片 - 更紧凑的设计 */
.content-card {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(248, 250, 252, 0.95) 100%);
  backdrop-filter: blur(20px);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  padding: 20px;
  margin-bottom: 20px;
}

.content-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid rgba(16, 185, 129, 0.1);
}

.content-card .card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin: 0;
}

.content-card .card-title .el-icon {
  color: #10b981;
  font-size: 18px;
}


.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.card-icon {
  font-size: 20px;
  color: #409EFF;
}

.card-title {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
}

.card-content {
  text-align: center;
}

.score-display {
  margin-bottom: 12px;
}

.score-number {
  font-size: 36px;
  font-weight: 700;
  line-height: 1;
}

.score-unit {
  font-size: 14px;
  color: #909399;
  margin-left: 4px;
}

.score-level {
  margin-top: 8px;
}

.bmi-display {
  margin-bottom: 12px;
}

.bmi-number {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
}

.bmi-unit {
  font-size: 12px;
  color: #909399;
  margin-left: 4px;
}

.progress-display, .completion-display {
  margin-bottom: 12px;
}

.progress-number, .completion-number {
  font-size: 28px;
  font-weight: 700;
  color: #67C23A;
  line-height: 1;
}

.main-content {
  margin-bottom: 32px;
  position: relative;
  z-index: 1;
}

.content-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.content-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #EBEEF5;
}

.content-card .card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.health-status-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.status-title-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.health-score-display {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 4px;
}

.score-label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.score-value {
  font-size: 18px;
  font-weight: 600;
}

.status-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.status-actions .el-button {
  font-size: 12px;
  padding: 6px 12px;
  height: 28px;
}

.status-actions .evaluate-btn {
  background: linear-gradient(135deg, #10b981, #059669);
  border: none;
  color: white;
}

.status-actions .record-btn {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  border: none;
  color: white;
}

.status-actions .profile-btn {
  background: linear-gradient(135deg, #8b5cf6, #7c3aed);
  border: none;
  color: white;
}

.status-actions .chat-btn {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  border: none;
  color: white;
}

.status-actions .health-records-btn {
  background: linear-gradient(135deg, #6366f1, #4f46e5);
  border: none;
  color: white;
}

.status-actions .refresh-btn {
  color: #6b7280;
  font-size: 12px;
  padding: 4px 8px;
}

.evaluate-btn {
  background: linear-gradient(135deg, #10b981, #059669);
  border: none;
  color: white;
}

.evaluate-btn:hover {
  background: linear-gradient(135deg, #059669, #047857);
}

.health-status-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.today-health-overview {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.05) 0%, rgba(59, 130, 246, 0.05) 100%);
  border-radius: 12px;
  padding: 20px;
  border: 1px solid rgba(16, 185, 129, 0.1);
}

.overview-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.overview-title::before {
  content: '📊';
  font-size: 18px;
}

.no-data-hint {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #909399;
  font-size: 14px;
  margin: -10px 0 16px 0;
  padding: 8px 12px;
  background: rgba(144, 147, 153, 0.1);
  border-radius: 6px;
}

.no-data-hint .el-icon {
  font-size: 16px;
}

.health-metrics-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.metric-card {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  transition: all 0.3s ease;
}

.metric-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.metric-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.metric-icon.steps {
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
}

.metric-icon.sleep {
  background: linear-gradient(135deg, #6366f1, #4f46e5);
  color: white;
}

.metric-icon.water {
  background: linear-gradient(135deg, #06b6d4, #0891b2);
  color: white;
}

.metric-icon.exercise {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  color: white;
}

.indicator-icon.weight {
  background: linear-gradient(135deg, #8b5cf6, #7c3aed);
  color: white;
}

.indicator-icon.exercise-type {
  background: linear-gradient(135deg, #06b6d4, #0891b2);
  color: white;
}

.indicator-icon.blood-sugar {
  background: linear-gradient(135deg, #ef4444, #dc2626);
  color: white;
}

.indicator-icon.mood {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  color: white;
}

.indicator-icon.stress {
  background: linear-gradient(135deg, #f97316, #ea580c);
  color: white;
}

.indicator-icon.heart {
  background: linear-gradient(135deg, #ef4444, #dc2626);
  color: white;
}

.indicator-icon.blood-pressure {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  color: white;
}

.indicator-icon.sleep {
  background: linear-gradient(135deg, #6366f1, #4f46e5);
  color: white;
}

.indicator-icon.bmi {
  background: linear-gradient(135deg, #8b5cf6, #7c3aed);
  color: white;
}

.indicator-icon.height {
  background: linear-gradient(135deg, #06b6d4, #0891b2);
  color: white;
}

/* 健康快讯样式 */
.news-card {
  margin-top: 16px;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.05) 0%, rgba(147, 197, 253, 0.03) 100%);
  border: 1px solid rgba(59, 130, 246, 0.2);
}

.news-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.completion-summary {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
  padding: 12px;
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.completion-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.completion-label {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.completion-rate {
  font-size: 16px;
  font-weight: 700;
  color: #3b82f6;
}

.completion-bar {
  width: 100%;
  height: 6px;
  background: rgba(59, 130, 246, 0.1);
  border-radius: 3px;
  overflow: hidden;
}

.completion-fill {
  height: 100%;
  background: linear-gradient(90deg, #3b82f6, #60a5fa);
  border-radius: 3px;
  transition: width 0.3s ease;
}

.quick-stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 6px;
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.stat-icon {
  width: 24px;
  height: 24px;
  border-radius: 4px;
  background: linear-gradient(135deg, #10b981, #34d399);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
}

.stat-content {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-value {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1;
}

.stat-label {
  font-size: 11px;
  color: #6b7280;
}

.today-reminder {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 6px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-left: 3px solid #3b82f6;
}

.reminder-icon {
  width: 20px;
  height: 20px;
  border-radius: 4px;
  background: linear-gradient(135deg, #3b82f6, #60a5fa);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
}

.reminder-text {
  font-size: 10px;
  color: #374151;
  line-height: 1.4;
  margin: 0;
}

/* 数据保留政策提示样式 */
.data-retention-notice {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  margin-bottom: 20px;
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border: 1px solid #f59e0b;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(245, 158, 11, 0.1);
}

.notice-icon {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #d97706;
  font-size: 18px;
}

.notice-content {
  flex: 1;
}

.notice-content h5 {
  margin: 0 0 6px 0;
  font-size: 14px;
  font-weight: 600;
  color: #92400e;
}

.notice-content p {
  margin: 0;
  font-size: 13px;
  color: #92400e;
  line-height: 1.4;
}

.empty-records {
  text-align: center;
  padding: 40px 20px;
  color: #6b7280;
}

.empty-records .el-icon {
  font-size: 48px;
  color: #d1d5db;
  margin-bottom: 16px;
}

.empty-records p {
  margin: 16px 0;
  font-size: 16px;
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.record-item {
  display: flex;
  align-items: center;
  padding: 16px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  transition: all 0.3s ease;
}

.record-item:hover {
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.record-date {
  min-width: 80px;
  text-align: center;
  margin-right: 16px;
}

.date-main {
  font-size: 18px;
  font-weight: 600;
  color: #374151;
  line-height: 1;
}

.date-week {
  font-size: 12px;
  color: #6b7280;
  margin-top: 4px;
}

.record-data {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.data-row {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.data-row-horizontal {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.data-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #374151;
}

.data-item .el-icon {
  font-size: 16px;
  color: #6366f1;
}

.record-actions {
  margin-left: 16px;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 16px;
  padding: 16px 0;
}

/* 详细目标展示区域样式 */

.stats-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stats-section {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
  padding: 16px;
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.stats-section h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
  color: #374151;
}

.stats-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.completion-rate {
  font-size: 18px;
  font-weight: 700;
  color: #10b981;
}

.completion-bar {
  width: 100%;
  height: 8px;
  background: rgba(16, 185, 129, 0.1);
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 8px;
}

.completion-fill {
  height: 100%;
  background: linear-gradient(90deg, #10b981, #34d399);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.completion-tip {
  margin: 0;
  font-size: 12px;
  color: #6b7280;
  font-style: italic;
}

.record-stats {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.record-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 6px;
}

.record-icon {
  width: 24px;
  height: 24px;
  border-radius: 4px;
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
}

.record-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.record-count {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1;
}

.record-label {
  font-size: 11px;
  color: #6b7280;
}

.health-reminders {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.reminder-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 8px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 6px;
  border-left: 3px solid transparent;
}

.reminder-item.warning {
  border-left-color: #f59e0b;
}

.reminder-item.info {
  border-left-color: #3b82f6;
}

.reminder-item.success {
  border-left-color: #10b981;
}

.reminder-icon {
  width: 20px;
  height: 20px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  margin-top: 2px;
}

.reminder-icon.warning {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  color: white;
}

.reminder-icon.info {
  background: linear-gradient(135deg, #3b82f6, #2563eb);
  color: white;
}

.reminder-icon.success {
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
}

.reminder-content {
  flex: 1;
}

.reminder-text {
  margin: 0 0 4px 0;
  font-size: 12px;
  color: #374151;
  line-height: 1.4;
}

.reminder-time {
  font-size: 10px;
  color: #9ca3af;
}

.trend-chart-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.trend-metrics {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.trend-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  transition: all 0.3s ease;
}

.trend-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.trend-icon {
  width: 32px;
  height: 32px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.trend-icon.steps {
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
}

.trend-icon.sleep {
  background: linear-gradient(135deg, #6366f1, #4f46e5);
  color: white;
}

.trend-icon.weight {
  background: linear-gradient(135deg, #8b5cf6, #7c3aed);
  color: white;
}

.trend-content {
  flex: 1;
}

.trend-value {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  line-height: 1;
  margin-bottom: 4px;
}

.trend-label {
  font-size: 11px;
  color: #6b7280;
  font-weight: 500;
  margin-bottom: 4px;
}

.trend-change {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  font-weight: 600;
}

.trend-up {
  color: #10b981;
}

.trend-down {
  color: #ef4444;
}

.trend-chart {
  height: 120px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 8px;
  border: 1px solid rgba(255, 255, 255, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-placeholder {
  text-align: center;
  color: #9ca3af;
}

.chart-placeholder .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.chart-placeholder p {
  margin: 0 0 4px 0;
  font-size: 14px;
  font-weight: 500;
}

.chart-placeholder small {
  font-size: 12px;
  color: #6b7280;
}

.metric-content {
  flex: 1;
}

.metric-value {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  line-height: 1;
  margin-bottom: 4px;
}

.metric-label {
  font-size: 12px;
  color: #6b7280;
  font-weight: 500;
}

.detailed-health-indicators {
  background: rgba(255, 255, 255, 0.6);
  border-radius: 12px;
  padding: 20px;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.indicators-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.indicators-title::before {
  content: '🏥';
  font-size: 18px;
}

.indicators-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.health-indicators {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.indicator-card {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.9) 0%, rgba(248, 250, 252, 0.9) 100%);
  border-radius: 16px;
  padding: 20px;
  border: 1px solid rgba(16, 185, 129, 0.1);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.indicator-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, #10b981 0%, #059669 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.indicator-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
}

.indicator-card:hover::before {
  opacity: 1;
}

.indicator-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.indicator-icon {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
}

.indicator-icon.bmi {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.indicator-icon.heart {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
}

.indicator-icon.blood {
  background: linear-gradient(135deg, #4ecdc4 0%, #44a08d 100%);
}

.indicator-icon.sleep {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
}

.indicator-info h4 {
  margin: 0 0 4px 0;
  font-size: 16px;
  font-weight: 600;
  color: #374151;
}

.indicator-info p {
  margin: 0;
  font-size: 12px;
  color: #6b7280;
}

.bmi-formula {
  font-size: 10px;
  color: #9ca3af;
  margin-top: 2px;
  font-style: italic;
}

.indicator-value {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 16px;
}

.value-number {
  font-size: 28px;
  font-weight: 700;
  color: #1f2937;
}

.value-unit {
  font-size: 14px;
  color: #6b7280;
  font-weight: 500;
}

.indicator-range {
  margin-bottom: 12px;
}

.range-bar {
  display: flex;
  height: 8px;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 8px;
}

.range-segment {
  height: 100%;
}

.range-segment.excellent {
  background: linear-gradient(90deg, #10b981 0%, #059669 100%);
}

.range-segment.good {
  background: linear-gradient(90deg, #22c55e 0%, #16a34a 100%);
}

.range-segment.normal {
  background: linear-gradient(90deg, #3b82f6 0%, #2563eb 100%);
}

.range-segment.warning {
  background: linear-gradient(90deg, #f59e0b 0%, #d97706 100%);
}

.range-segment.danger {
  background: linear-gradient(90deg, #ef4444 0%, #dc2626 100%);
}

.range-labels {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  color: #6b7280;
  margin-bottom: 4px;
}

.range-categories {
  display: flex;
  justify-content: space-between;
  font-size: 9px;
  color: #9ca3af;
}

.indicator-status {
  display: flex;
  justify-content: center;
}


.quick-actions-inline {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 120px;
}

.action-row {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.inline-action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 8px 12px;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: none;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  min-width: 100px;
}

.inline-action-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.inline-action-btn .el-icon {
  font-size: 14px;
}

/* 现代化按钮样式 */
.action-btn-modern {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 12px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.9) 0%, rgba(248, 250, 252, 0.9) 100%);
  border-radius: 16px;
  border: 1px solid rgba(16, 185, 129, 0.1);
  cursor: pointer;
  transition: all 0.3s ease;
  min-width: 100px;
}

.action-btn-modern:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(248, 250, 252, 0.95) 100%);
}

.btn-icon {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
}

.btn-icon.success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.btn-icon.info {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
}

.btn-icon.primary {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
}

.btn-icon.warning {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.action-btn-modern span {
  font-size: 12px;
  font-weight: 500;
  color: #374151;
  text-align: center;
}

.daily-goals {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.daily-goal-highlight {
  background: linear-gradient(135deg, rgba(16,185,129,0.08) 0%, rgba(59,130,246,0.06) 100%);
  border: 1px solid rgba(16,185,129,0.25);
  box-shadow: 0 16px 40px rgba(16,185,129,0.12);
}

.daily-goal-highlight .card-header {
  border-bottom: 1px dashed rgba(16,185,129,0.35);
}

.goal-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
}

.goal-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
}

.goal-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.goal-icon {
  font-size: 16px;
  color: #409EFF;
}

.goal-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.goal-progress {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 200px;
}

.goal-current {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.goal-target {
  font-size: 12px;
  color: #909399;
}

.ai-advice {
  min-height: 120px;
}

.advice-content {
  padding: 16px;
  background: #f0f9ff;
  border-radius: 8px;
  border-left: 4px solid #409EFF;
}

.advice-text {
  font-size: 14px;
  line-height: 1.6;
  color: #303133;
  white-space: pre-line;
}

.no-advice {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 120px;
  color: #909399;
}

.no-advice .el-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.quick-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.action-btn {
  width: 100%;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

/* 加载状态样式 */
.loading-container {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  padding: 32px;
  margin: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.loading-text {
  text-align: center;
  margin-top: 16px;
  color: #64748b;
  font-size: 16px;
  font-weight: 500;
}

/* AI健康建议样式 */
.ai-advice-card {
  background: linear-gradient(135deg, rgba(16, 185, 129, 0.05) 0%, rgba(34, 197, 94, 0.03) 100%);
  border: 1px solid rgba(16, 185, 129, 0.2);
}

.ai-icon {
  position: relative;
  display: flex;
  align-items: center;
}

.ai-pulse {
  position: absolute;
  top: -2px;
  right: -2px;
  width: 8px;
  height: 8px;
  background: #10b981;
  border-radius: 50%;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% {
    transform: scale(0.95);
    box-shadow: 0 0 0 0 rgba(16, 185, 129, 0.7);
  }
  70% {
    transform: scale(1);
    box-shadow: 0 0 0 10px rgba(16, 185, 129, 0);
  }
  100% {
    transform: scale(0.95);
    box-shadow: 0 0 0 0 rgba(16, 185, 129, 0);
  }
}

.ai-avatar {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
  margin-right: 12px;
  flex-shrink: 0;
}

.ai-consultant-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.ai-title-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ai-title-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.analysis-time {
  font-size: 12px;
  color: #64748b;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.ai-consultant-header .card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.advice-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
  margin-left: 12px;
}

.advice-source {
  font-weight: 600;
  color: #10b981;
  font-size: 14px;
}

.advice-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.advice-time {
  font-size: 12px;
  color: #64748b;
}

.advice-text {
  background: rgba(16, 185, 129, 0.05);
  border-left: 4px solid #10b981;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 16px;
  line-height: 1.6;
  color: #374151;
}

.advice-actions {
  display: flex;
  gap: 8px;
}

.no-advice {
  display: flex;
  align-items: center;
  padding: 20px;
  text-align: center;
}

.no-advice-content h4 {
  color: #374151;
  margin-bottom: 8px;
  font-weight: 600;
}

.no-advice-content p {
  color: #64748b;
  margin-bottom: 16px;
  font-size: 14px;
}

.refresh-btn {
  color: #10b981 !important;
}

.refresh-btn:hover {
  background: rgba(16, 185, 129, 0.1) !important;
}

/* 健康分析概览样式 */
.health-analysis-overview {
  margin: 20px 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.analysis-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 12px;
  border-left: 4px solid #10b981;
  transition: all 0.3s ease;
}

.analysis-item:hover {
  background: rgba(255, 255, 255, 0.9);
  transform: translateX(4px);
}

.analysis-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
}

.analysis-icon.nutrition {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
}

.analysis-icon.exercise {
  background: linear-gradient(135deg, #4ecdc4 0%, #44a08d 100%);
}

.analysis-icon.sleep {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.analysis-icon.mental {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
}

.analysis-icon.hydration {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
}

.analysis-icon.lifestyle {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
}

.analysis-content {
  flex: 1;
}

.analysis-content h4 {
  margin: 0 0 4px 0;
  font-size: 14px;
  font-weight: 600;
  color: #374151;
}

.analysis-content p {
  margin: 0;
  font-size: 12px;
  color: #6b7280;
  line-height: 1.4;
}


/* 快速操作新样式 */
.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.8) 0%, rgba(248, 250, 252, 0.8) 100%);
  border-radius: 12px;
  border: 1px solid rgba(16, 185, 129, 0.1);
  transition: all 0.3s ease;
}

.action-item:hover {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(248, 250, 252, 0.95) 100%);
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(16, 185, 129, 0.15);
}

.action-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
  flex-shrink: 0;
}

.action-icon.profile {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.action-icon.assessment {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.action-icon.record {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.action-icon.consult {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.action-content {
  flex: 1;
}

.action-content h4 {
  margin: 0 0 4px 0;
  font-size: 14px;
  font-weight: 600;
  color: #374151;
}

.action-content p {
  margin: 0;
  font-size: 12px;
  color: #6b7280;
  line-height: 1.4;
}

/* 错误状态样式 */
.error-container {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  margin: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

@media (max-width: 1200px) {
  .goals-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1024px) {
  .main-content .el-col {
    width: 100% !important;
    flex: 0 0 100% !important;
    max-width: 100% !important;
  }
  
  .main-content .el-row {
    flex-direction: column;
  }
}

@media (max-width: 768px) {
  .health-management-container {
    padding: 16px 12px; /* 增大内边距 */
    min-height: auto; /* 移除固定高度 */
  }
  
  .page-header {
    margin-bottom: 24px;
  }
  
  .header-content {
    padding: 24px 20px; /* 增大内边距 */
    border-radius: 16px;
  }
  
  .page-title {
    font-size: 26px; /* 增大字体 */
    gap: 14px;
  }
  
  .page-title .el-icon {
    font-size: 30px; /* 增大图标 */
  }
  
  .page-subtitle {
    font-size: 15px; /* 增大字体 */
    margin-top: 8px;
  }
  
  .main-content {
    padding: 0;
  }
  
  .main-content .el-col {
    width: 100% !important;
    flex: 0 0 100% !important;
    max-width: 100% !important;
    margin-bottom: 20px; /* 增大间距 */
  }
  
  .content-card {
    padding: 20px 16px; /* 增大内边距 */
    margin-bottom: 20px; /* 增大间距 */
    border-radius: 12px;
  }
  
  .card-header {
    margin-bottom: 18px; /* 增大间距 */
  }
  
  .card-title {
    font-size: 20px; /* 增大字体 */
  }
  
  .health-status-header {
    flex-direction: column;
    gap: 16px; /* 增大间距 */
    align-items: flex-start;
  }
  
  .status-title-section {
    width: 100%;
  }
  
  .health-score-display {
    margin-top: 12px;
    flex-wrap: wrap;
    gap: 10px;
  }
  
  .status-actions {
    flex-wrap: wrap;
    gap: 10px; /* 增大间距 */
    width: 100%;
  }
  
  .status-actions .el-button {
    flex: 1 1 calc(50% - 5px);
    min-width: 0;
    font-size: 14px; /* 增大字体 */
    padding: 12px 16px; /* 增大内边距 */
    height: auto;
  }
  
  .health-metrics-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 14px; /* 增大间距 */
  }
  
  .metric-card {
    padding: 16px 14px; /* 增大内边距 */
  }
  
  .metric-value {
    font-size: 24px; /* 增大字体 */
  }
  
  .metric-label {
    font-size: 14px; /* 增大字体 */
  }
  
  .indicators-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 14px; /* 增大间距 */
  }
  
  .indicator-card {
    padding: 16px 14px; /* 增大内边距 */
  }
  
  .indicator-value {
    font-size: 24px; /* 增大字体 */
  }
  
  .indicator-info h4 {
    font-size: 16px; /* 增大字体 */
  }
  
  .indicator-info p {
    font-size: 13px; /* 增大字体 */
  }
  
  .goals-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 14px; /* 增大间距 */
  }
  
  .goal-card {
    padding: 16px 14px; /* 增大内边距 */
  }
  
  .record-stats {
    grid-template-columns: 1fr;
    gap: 12px; /* 增大间距 */
  }
  
  .goal-detail-item {
    padding: 16px 14px; /* 增大内边距 */
  }
  
  .trend-metrics {
    grid-template-columns: 1fr;
    gap: 14px; /* 增大间距 */
  }
  
  .quick-actions {
    grid-template-columns: repeat(2, 1fr);
    gap: 14px; /* 增大间距 */
  }
  
  .action-item {
    padding: 18px 16px; /* 增大内边距 */
  }
  
  .action-content h4 {
    font-size: 16px; /* 增大字体 */
  }
  
  .action-content p {
    font-size: 13px; /* 增大字体 */
  }
}

/* 健康记录弹窗样式 */
.health-records-dialog {
  padding: 0;
}

/* 弹窗内的数据保留提示样式 */
.health-records-dialog .data-retention-notice {
  margin-bottom: 16px;
  padding: 14px 16px;
}

.records-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 2px solid #f0f0f0;
  margin-bottom: 16px;
}

.stats-info {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.total-records {
  color: #10b981;
  margin-right: 8px;
}

.empty-records {
  text-align: center;
  padding: 60px 20px;
  color: #909399;
}

.no-data-icon {
  font-size: 64px;
  margin-bottom: 16px;
  opacity: 0.3;
}

.empty-records p {
  margin: 8px 0;
  font-size: 16px;
}

/* 表格样式 */
.records-table {
  max-height: 500px;
  overflow-y: auto;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
}

.health-records-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
  background: white;
}

.health-records-table thead {
  background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
  color: white;
  position: sticky;
  top: 0;
  z-index: 10;
}

.health-records-table th {
  padding: 10px 8px;
  text-align: left;
  font-weight: 600;
  font-size: 12px;
  white-space: nowrap;
}

.health-records-table tbody tr {
  border-bottom: 1px solid #f0f0f0;
  transition: all 0.2s ease;
}

.health-records-table tbody tr:hover {
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.03) 0%, rgba(79, 70, 229, 0.02) 100%);
}

.health-records-table td {
  padding: 10px 8px;
  color: #4b5563;
  font-size: 13px;
  vertical-align: middle;
}

.date-cell {
  font-weight: 600;
  color: #1f2937;
  min-width: 70px;
}

.date-cell .date {
  display: block;
  font-size: 14px;
  margin-bottom: 2px;
}

.date-cell .weekday {
  display: block;
  font-size: 11px;
  color: #9ca3af;
  font-weight: 500;
}

.notes-cell {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.records-pagination {
  display: flex;
  justify-content: center;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
  margin-top: 16px;
}

@media (max-width: 480px) {
  .health-management-container {
    padding: 12px;
  }
  
  .page-header {
    margin-bottom: 20px;
  }
  
  .header-content {
    padding: 16px 12px;
    border-radius: 12px;
  }
  
  .page-title {
    font-size: 20px;
    gap: 10px;
    margin-bottom: 12px;
  }
  
  .page-title .el-icon {
    font-size: 24px;
  }
  
  .page-subtitle {
    font-size: 13px;
  }
  
  .content-card {
    padding: 12px;
    margin-bottom: 12px;
    border-radius: 10px;
  }
  
  .card-title {
    font-size: 16px;
  }
  
  .status-actions {
    gap: 6px;
  }
  
  .status-actions .el-button {
    flex: 1 1 100%;
    font-size: 11px;
    padding: 6px 10px;
  }
  
  .health-metrics-grid {
    grid-template-columns: 1fr;
    gap: 8px;
  }
  
  .metric-card {
    padding: 10px;
  }
  
  .metric-value {
    font-size: 18px;
  }
  
  .metric-label {
    font-size: 11px;
  }
  
  .indicators-grid {
    grid-template-columns: 1fr;
    gap: 8px;
  }
  
  .indicator-card {
    padding: 10px;
  }
  
  .indicator-value {
    font-size: 18px;
  }
  
  .indicator-label {
    font-size: 12px;
  }
  
  .goals-grid {
    grid-template-columns: 1fr;
    gap: 8px;
  }
  
  .goal-card {
    padding: 10px;
  }
  
  .trend-metrics {
    grid-template-columns: 1fr;
    gap: 8px;
  }
  
  .quick-actions {
    grid-template-columns: 1fr;
    gap: 8px;
  }
  
  .loading-container,
  .error-container {
    margin: 12px;
    padding: 20px;
  }
  
  .health-records-dialog :deep(.el-dialog) {
    width: 95% !important;
    margin: 5vh auto;
  }
  
  .health-records-table {
    font-size: 11px;
  }
  
  .health-records-table th,
  .health-records-table td {
    padding: 8px 6px;
    font-size: 11px;
  }
}
</style>
