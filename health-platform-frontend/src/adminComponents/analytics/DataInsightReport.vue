<template>
  <!-- 智能分析报告弹窗 - 参考UserManagement设计，确保顶层显示 -->
  <div v-if="visible" class="modal-overlay" @click="closeModal">
    <div class="modal-content insight-modal" @click.stop>
      <div class="modal-header">
        <h3>
          <i class="fas fa-brain"></i>
          智能数据分析报告
        </h3>
        <button class="close-btn" @click="closeModal">
          <i class="fas fa-times"></i>
        </button>
      </div>

      <div class="modal-body">
        <div class="report-summary">
          <div class="summary-card">
            <div class="summary-header">
              <span class="summary-icon">🎯</span>
              <h4>总体评估</h4>
            </div>
            <div class="summary-content">
              <div class="score-display">
                <div class="score-circle" :class="getScoreClass(overallScore)">
                  <span class="score-number">{{ overallScore }}</span>
                  <span class="score-label">分</span>
                </div>
                <div class="score-description">
                  <p class="score-title">{{ getScoreTitle(overallScore) }}</p>
                  <p class="score-subtitle">{{ getScoreSubtitle(overallScore) }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="report-sections">
          <!-- 用户增长分析 -->
          <div class="report-section">
            <div class="section-header">
              <span class="section-icon">👥</span>
              <h4>用户增长分析</h4>
            </div>
            <div class="section-content">
              <div class="analysis-text">
                <p>{{ userGrowthAnalysis.description }}</p>
                <div class="key-metrics">
                  <div class="metric-item">
                    <span class="metric-label">用户总数:</span>
                    <span class="metric-value">{{ formatNumber(stats.totalUsers) }}</span>
                  </div>
                  <div class="metric-item">
                    <span class="metric-label">活跃用户:</span>
                    <span class="metric-value">{{ formatNumber(stats.activeUsers) }}</span>
                  </div>
                  <div class="metric-item">
                    <span class="metric-label">活跃率:</span>
                    <span class="metric-value">{{ userActiveRate }}%</span>
                  </div>
                </div>
              </div>
              <div class="analysis-suggestions">
                <h5>📈 改进建议</h5>
                <ul>
                  <li v-for="suggestion in userGrowthAnalysis.suggestions" :key="suggestion">
                    {{ suggestion }}
                  </li>
                </ul>
              </div>
            </div>
          </div>

          <!-- 内容运营分析 -->
          <div class="report-section">
            <div class="section-header">
              <span class="section-icon">📝</span>
              <h4>内容运营分析</h4>
            </div>
            <div class="section-content">
              <div class="analysis-text">
                <p>{{ contentAnalysis.description }}</p>
                <div class="key-metrics">
                  <div class="metric-item">
                    <span class="metric-label">文章总数:</span>
                    <span class="metric-value">{{ formatNumber(stats.totalArticles) }}</span>
                  </div>
                  <div class="metric-item">
                    <span class="metric-label">科普卡片:</span>
                    <span class="metric-value">{{ formatNumber(stats.totalCards) }}</span>
                  </div>
                  <div class="metric-item">
                    <span class="metric-label">内容丰富度:</span>
                    <span class="metric-value">{{ contentRichness }}</span>
                  </div>
                </div>
              </div>
              <div class="analysis-suggestions">
                <h5>💡 优化建议</h5>
                <ul>
                  <li v-for="suggestion in contentAnalysis.suggestions" :key="suggestion">
                    {{ suggestion }}
                  </li>
                </ul>
              </div>
            </div>
          </div>

          <!-- AI服务分析 -->
          <div class="report-section">
            <div class="section-header">
              <span class="section-icon">🤖</span>
              <h4>AI服务分析</h4>
            </div>
            <div class="section-content">
              <div class="analysis-text">
                <p>{{ aiServiceAnalysis.description }}</p>
                <div class="key-metrics">
                  <div class="metric-item">
                    <span class="metric-label">问答总数:</span>
                    <span class="metric-value">{{ formatNumber(stats.totalQuestions) }}</span>
                  </div>
                  <div class="metric-item">
                    <span class="metric-label">今日问答:</span>
                    <span class="metric-value">{{ formatNumber(stats.todayQuestions) }}</span>
                  </div>
                  <div class="metric-item">
                    <span class="metric-label">服务活跃度:</span>
                    <span class="metric-value">{{ aiServiceActivity }}</span>
                  </div>
                </div>
              </div>
              <div class="analysis-suggestions">
                <h5>🚀 提升建议</h5>
                <ul>
                  <li v-for="suggestion in aiServiceAnalysis.suggestions" :key="suggestion">
                    {{ suggestion }}
                  </li>
                </ul>
              </div>
            </div>
          </div>

          <!-- 平台健康度分析 -->
          <div class="report-section">
            <div class="section-header">
              <span class="section-icon">🏥</span>
              <h4>平台健康度分析</h4>
            </div>
            <div class="section-content">
              <div class="analysis-text">
                <p>{{ platformHealthAnalysis.description }}</p>
                <div class="key-metrics">
                  <div class="metric-item">
                    <span class="metric-label">审核通过率:</span>
                    <span class="metric-value">{{ stats.approvalRate }}%</span>
                  </div>
                  <div class="metric-item">
                    <span class="metric-label">系统稳定性:</span>
                    <span class="metric-value">{{ systemStability }}</span>
                  </div>
                  <div class="metric-item">
                    <span class="metric-label">健康指数:</span>
                    <span class="metric-value">{{ platformHealthScore }}/100</span>
                  </div>
                </div>
              </div>
              <div class="analysis-suggestions">
                <h5>🛡️ 维护建议</h5>
                <ul>
                  <li v-for="suggestion in platformHealthAnalysis.suggestions" :key="suggestion">
                    {{ suggestion }}
                  </li>
                </ul>
              </div>
            </div>
          </div>
        </div>

        <div class="modal-footer">
          <div class="footer-info">
            <p class="generate-time">报告生成时间: {{ generateTime }}</p>
            <p class="data-source">数据来源: 平台实时统计数据</p>
          </div>
          <div class="footer-actions">
            <button class="btn btn-secondary" @click="closeModal">关闭</button>
            <button class="btn btn-primary" @click="exportReport">
              <i class="fas fa-download"></i>
              导出报告
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, nextTick } from 'vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  stats: {
    type: Object,
    default: () => ({
      totalUsers: 0,
      activeUsers: 0,
      newUsersToday: 0,
      totalArticles: 0,
      totalCards: 0,
      totalQuestions: 0,
      todayQuestions: 0,
      approvalRate: 0,
      activeConfigs: 0
    })
  }
})

const emit = defineEmits(['close'])

const generateTime = ref('')

// 更新生成时间和处理顶层显示
watch(() => props.visible, (newVal) => {
  if (newVal) {
    generateTime.value = new Date().toLocaleString('zh-CN')
    // 禁止body滚动
    document.body.style.overflow = 'hidden'

    // 将弹窗移动到body顶层
    nextTick(() => {
      const modal = document.querySelector('.modal-overlay')
      if (modal && modal.parentNode !== document.body) {
        document.body.appendChild(modal)
      }
    })
  } else {
    // 恢复body滚动
    document.body.style.overflow = ''
  }
})

// 计算各种指标
const userActiveRate = computed(() => {
  if (props.stats.totalUsers === 0) return 0
  return Math.round((props.stats.activeUsers / props.stats.totalUsers) * 100)
})

const contentRichness = computed(() => {
  const total = props.stats.totalArticles + props.stats.totalCards
  if (total >= 1000) return '丰富'
  if (total >= 500) return '良好'
  if (total >= 100) return '一般'
  return '待提升'
})

const aiServiceActivity = computed(() => {
  if (props.stats.totalQuestions >= 5000) return '非常活跃'
  if (props.stats.totalQuestions >= 1000) return '活跃'
  if (props.stats.totalQuestions >= 100) return '一般'
  return '待激活'
})

const systemStability = computed(() => {
  if (props.stats.approvalRate >= 90) return '优秀'
  if (props.stats.approvalRate >= 80) return '良好'
  if (props.stats.approvalRate >= 70) return '一般'
  return '需改进'
})

const platformHealthScore = computed(() => {
  let score = 0
  
  // 用户活跃度权重 30%
  score += Math.min(userActiveRate.value, 100) * 0.3
  
  // 内容丰富度权重 25%
  const contentScore = Math.min((props.stats.totalArticles + props.stats.totalCards) / 10, 100)
  score += contentScore * 0.25
  
  // AI服务活跃度权重 25%
  const aiScore = Math.min(props.stats.totalQuestions / 50, 100)
  score += aiScore * 0.25
  
  // 审核通过率权重 20%
  score += props.stats.approvalRate * 0.2
  
  return Math.round(score)
})

const overallScore = computed(() => {
  return platformHealthScore.value
})

// 工具函数
const formatNumber = (num) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  } else if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return num.toString()
}

const getScoreClass = (score) => {
  if (score >= 85) return 'excellent'
  if (score >= 70) return 'good'
  if (score >= 50) return 'average'
  return 'poor'
}

const getScoreTitle = (score) => {
  if (score >= 85) return '平台运营优秀'
  if (score >= 70) return '平台运营良好'
  if (score >= 50) return '平台运营一般'
  return '平台需要改进'
}

const getScoreSubtitle = (score) => {
  if (score >= 85) return '各项指标表现出色，继续保持'
  if (score >= 70) return '整体表现良好，有提升空间'
  if (score >= 50) return '基础运营正常，需要优化'
  return '多项指标待改进，需要重点关注'
}

// 分析模板生成
const userGrowthAnalysis = computed(() => {
  const activeRate = userActiveRate.value
  const totalUsers = props.stats.totalUsers
  
  if (activeRate >= 80 && totalUsers >= 5000) {
    return {
      description: `平台用户增长表现优异，总用户数达到${formatNumber(totalUsers)}，用户活跃率高达${activeRate}%，说明平台具有强大的用户吸引力和粘性。这表明平台的内容质量和用户体验都达到了较高水平。`,
      suggestions: [
        '继续保持高质量内容输出，维持用户活跃度',
        '考虑推出用户激励计划，进一步提升用户参与度',
        '分析高活跃用户行为，复制成功经验到其他用户群体'
      ]
    }
  } else if (activeRate >= 60 && totalUsers >= 1000) {
    return {
      description: `平台用户基础良好，总用户数为${formatNumber(totalUsers)}，活跃率为${activeRate}%。用户规模已具备一定基础，但活跃度仍有提升空间，需要通过优化内容和功能来提高用户参与度。`,
      suggestions: [
        '分析用户行为数据，找出影响活跃度的关键因素',
        '优化用户体验，简化操作流程',
        '增加互动功能，提升用户参与感',
        '定期推送个性化内容，提高用户粘性'
      ]
    }
  } else {
    return {
      description: `平台处于发展初期，总用户数为${formatNumber(totalUsers)}，活跃率为${activeRate}%。需要重点关注用户获取和留存，通过多渠道推广和内容优化来扩大用户基础。`,
      suggestions: [
        '制定用户增长策略，多渠道获取新用户',
        '优化新用户引导流程，提高转化率',
        '建立用户反馈机制，及时响应用户需求',
        '推出新用户福利活动，提高留存率'
      ]
    }
  }
})

const contentAnalysis = computed(() => {
  const totalContent = props.stats.totalArticles + props.stats.totalCards
  
  if (totalContent >= 1000) {
    return {
      description: `平台内容资源丰富，共有${formatNumber(props.stats.totalArticles)}篇文章和${formatNumber(props.stats.totalCards)}张科普卡片。内容体系完善，能够满足用户多样化的健康知识需求，为平台的专业性和权威性奠定了坚实基础。`,
      suggestions: [
        '建立内容质量评估体系，确保内容专业性',
        '优化内容分类和标签，提高内容发现效率',
        '推出内容推荐算法，提升用户阅读体验',
        '鼓励用户生成内容，丰富平台内容生态'
      ]
    }
  } else if (totalContent >= 500) {
    return {
      description: `平台内容基础良好，目前有${formatNumber(props.stats.totalArticles)}篇文章和${formatNumber(props.stats.totalCards)}张科普卡片。内容数量已达到一定规模，但仍需持续丰富内容类型和提升内容质量。`,
      suggestions: [
        '制定内容生产计划，保持稳定的内容更新频率',
        '邀请专业医生和营养师贡献高质量内容',
        '开展内容专题活动，围绕热点健康话题',
        '建立内容审核标准，确保信息准确性'
      ]
    }
  } else {
    return {
      description: `平台内容正在建设中，目前有${formatNumber(props.stats.totalArticles)}篇文章和${formatNumber(props.stats.totalCards)}张科普卡片。需要加快内容建设步伐，丰富平台的知识库，为用户提供更全面的健康信息。`,
      suggestions: [
        '制定内容建设路线图，明确内容发展方向',
        '建立内容创作团队，确保内容产出质量和数量',
        '引入外部优质内容资源，快速丰富平台内容',
        '设立内容激励机制，鼓励高质量内容创作'
      ]
    }
  }
})

const aiServiceAnalysis = computed(() => {
  const totalQuestions = props.stats.totalQuestions
  const todayQuestions = props.stats.todayQuestions
  
  if (totalQuestions >= 5000) {
    return {
      description: `AI问答服务表现出色，累计处理${formatNumber(totalQuestions)}次咨询，今日处理${formatNumber(todayQuestions)}次。用户对AI服务的接受度和依赖度都很高，说明AI功能已成为平台的核心竞争力之一。`,
      suggestions: [
        '持续优化AI模型，提高回答准确性和专业性',
        '扩展AI服务场景，如健康评估、饮食建议等',
        '建立AI服务质量监控体系，确保服务稳定性',
        '收集用户反馈，不断改进AI交互体验'
      ]
    }
  } else if (totalQuestions >= 1000) {
    return {
      description: `AI问答服务运行良好，累计处理${formatNumber(totalQuestions)}次咨询，今日处理${formatNumber(todayQuestions)}次。用户开始接受和使用AI服务，但仍有很大的增长潜力。`,
      suggestions: [
        '加强AI服务的宣传推广，提高用户认知度',
        '优化AI回答质量，增加用户信任度',
        '简化AI服务使用流程，降低使用门槛',
        '推出AI服务引导教程，帮助用户更好地使用'
      ]
    }
  } else {
    return {
      description: `AI问答服务刚刚起步，累计处理${formatNumber(totalQuestions)}次咨询，今日处理${formatNumber(todayQuestions)}次。需要重点推广AI服务，让更多用户了解和使用这一功能。`,
      suggestions: [
        '制定AI服务推广策略，提高用户使用率',
        '完善AI知识库，提升回答覆盖面和准确性',
        '设计AI服务入口，提高功能可发现性',
        '推出AI服务体验活动，吸引用户尝试使用'
      ]
    }
  }
})

const platformHealthAnalysis = computed(() => {
  const approvalRate = props.stats.approvalRate
  const healthScore = platformHealthScore.value
  
  if (healthScore >= 85) {
    return {
      description: `平台整体健康状况优秀，审核通过率达到${approvalRate}%，各项运营指标均表现良好。平台生态健康，用户体验优质，具备持续发展的良好基础。`,
      suggestions: [
        '建立长期发展规划，保持平台持续健康发展',
        '完善风险预警机制，及时发现和处理潜在问题',
        '加强数据安全和隐私保护，维护用户信任',
        '持续监控平台健康指标，确保服务质量稳定'
      ]
    }
  } else if (healthScore >= 70) {
    return {
      description: `平台健康状况良好，审核通过率为${approvalRate}%，大部分指标表现正常。平台运营稳定，但仍有优化空间，需要持续关注和改进。`,
      suggestions: [
        '优化内容审核流程，提高审核效率和准确性',
        '加强用户行为监控，及时发现异常活动',
        '完善平台规则和政策，规范用户行为',
        '建立健康度评估体系，定期检查平台状态'
      ]
    }
  } else {
    return {
      description: `平台健康状况需要改进，审核通过率为${approvalRate}%，部分指标表现不佳。需要重点关注平台运营质量，采取措施提升整体健康水平。`,
      suggestions: [
        '全面检查平台运营流程，识别问题根源',
        '加强内容质量控制，提高审核标准',
        '优化用户管理机制，提升用户质量',
        '制定平台健康提升计划，分步骤改进各项指标'
      ]
    }
  }
})

const closeModal = () => {
  emit('close')
}

const exportReport = () => {
  // 这里可以实现报告导出功能
  alert('报告导出功能开发中...')
}
</script>

<style scoped>
/* 弹窗样式 - 参考UserManagement，确保最顶层显示 */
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
  backdrop-filter: blur(4px);
  padding: 20px;
  isolation: isolate;
  contain: layout style paint;
}

.modal-content {
  background: white;
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  max-width: 1000px;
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

.insight-modal {
  max-width: 1000px;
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
  width: 40px;
  height: 40px;
  border: 2px solid #e2e8f0;
  background: white;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #64748b;
  font-size: 16px;
  transition: all 0.2s ease;
}

.close-btn:hover {
  background: #ef4444;
  border-color: #ef4444;
  color: white;
  transform: scale(1.1) rotate(90deg);
}

.modal-body {
  padding: 28px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  flex: 1;
  overflow-y: auto;
  max-height: calc(85vh - 140px);
}

.report-summary {
  padding: 24px;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  border-bottom: 1px solid #e5e7eb;
}

.summary-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.summary-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.summary-icon {
  font-size: 20px;
}

.summary-header h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #374151;
}

.score-display {
  display: flex;
  align-items: center;
  gap: 20px;
}

.score-circle {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  border: 4px solid;
}

.score-circle.excellent {
  border-color: #10b981;
  background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
  color: #065f46;
}

.score-circle.good {
  border-color: #3b82f6;
  background: linear-gradient(135deg, #dbeafe 0%, #93c5fd 100%);
  color: #1e40af;
}

.score-circle.average {
  border-color: #f59e0b;
  background: linear-gradient(135deg, #fef3c7 0%, #fcd34d 100%);
  color: #92400e;
}

.score-circle.poor {
  border-color: #ef4444;
  background: linear-gradient(135deg, #fee2e2 0%, #fca5a5 100%);
  color: #dc2626;
}

.score-number {
  font-size: 24px;
  font-weight: 700;
  line-height: 1;
}

.score-label {
  font-size: 12px;
  font-weight: 500;
}

.score-description {
  flex: 1;
}

.score-title {
  font-size: 18px;
  font-weight: 600;
  color: #374151;
  margin: 0 0 4px 0;
}

.score-subtitle {
  font-size: 14px;
  color: #6b7280;
  margin: 0;
}

.report-sections {
  padding: 0;
}

.report-section {
  border-bottom: 1px solid #e5e7eb;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 20px 24px 16px;
  background: #f9fafb;
}

.section-icon {
  font-size: 20px;
}

.section-header h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #374151;
}

.section-content {
  padding: 0 24px 20px;
}

.analysis-text {
  margin-bottom: 16px;
}

.analysis-text p {
  margin: 0 0 12px 0;
  line-height: 1.6;
  color: #4b5563;
}

.key-metrics {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.metric-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #f3f4f6;
  border-radius: 8px;
}

.metric-label {
  font-size: 14px;
  color: #6b7280;
}

.metric-value {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
}

.analysis-suggestions h5 {
  margin: 0 0 8px 0;
  font-size: 14px;
  font-weight: 600;
  color: #374151;
}

.analysis-suggestions ul {
  margin: 0;
  padding-left: 20px;
}

.analysis-suggestions li {
  margin-bottom: 4px;
  font-size: 14px;
  color: #4b5563;
  line-height: 1.5;
}

.modal-footer {
  padding: 20px 28px 28px 28px;
  display: flex;
  gap: 16px;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%);
  border-top: 1px solid #e2e8f0;
}

.footer-info {
  flex: 1;
}

.footer-info p {
  margin: 0;
  font-size: 12px;
  color: #6b7280;
}

.footer-actions {
  display: flex;
  gap: 12px;
}

.btn {
  padding: 10px 20px;
  border-radius: 12px;
  border: none;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 8px;
}

.btn-secondary {
  background: #e5e7eb;
  color: #374151;
  border: 2px solid #e5e7eb;
}

.btn-secondary:hover {
  background: #d1d5db;
  border-color: #d1d5db;
}

.btn-primary {
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
  color: white;
  border: 2px solid transparent;
  box-shadow: 0 4px 12px rgba(22, 163, 74, 0.3);
}

.btn-primary:hover {
  background: linear-gradient(135deg, #15803d 0%, #16a34a 100%);
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(22, 163, 74, 0.4);
}

@media (max-width: 768px) {
  .modal-content {
    width: 95%;
    margin: 20px;
  }
  
  .score-display {
    flex-direction: column;
    text-align: center;
    gap: 12px;
  }
  
  .key-metrics {
    grid-template-columns: 1fr;
  }
  
  .modal-footer {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .footer-actions {
    justify-content: center;
  }
}

/* 全局样式确保弹窗在最顶层 */
:global(body .modal-overlay) {
  z-index: 9999999 !important;
}

:global(body .modal-content) {
  z-index: 10000000 !important;
}
</style>
