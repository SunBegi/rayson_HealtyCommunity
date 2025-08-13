<template>
  <div class="hot-questions-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-left">
          <h1 class="page-title">
            <i class="fas fa-fire"></i>
            热门问题管理
          </h1>
          <p class="page-subtitle">Hot Questions Management</p>
        </div>
        <div class="header-actions">
          <button class="refresh-btn" :class="{ 'refreshing': isRefreshing }" @click="refreshData" :disabled="isRefreshing">
            <i class="fas fa-sync-alt" :class="{ 'fa-spin': isRefreshing }"></i>
            {{ isRefreshing ? '刷新中...' : '刷新数据' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 统计概览 -->
    <div class="stats-overview">
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon">
            <i class="fas fa-question-circle"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ totalHotQuestions }}</div>
            <div class="stat-label">热门问题总数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon today-questions">
            <i class="fas fa-calendar-day"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ todayQuestions }}</div>
            <div class="stat-label">今日新增问题</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon top-question">
            <i class="fas fa-crown"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ topQuestionHeat }}</div>
            <div class="stat-label">最高热度</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon avg-heat">
            <i class="fas fa-chart-line"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ avgHeat }}</div>
            <div class="stat-label">平均热度</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 热度分布和Top5问题 -->
    <div class="insights-section">
      <div class="insights-grid">
        <!-- 热度分布 -->
        <div class="insight-card">
          <div class="card-header">
            <h3>
              <i class="fas fa-chart-pie"></i>
              热度分布
            </h3>
          </div>
          <div class="card-body">
            <div class="distribution-list">
              <div v-for="item in heatDistribution" :key="item.level" class="distribution-item">
                <div class="distribution-label">{{ item.level }}</div>
                <div class="distribution-bar">
                  <div class="distribution-progress" :style="{ width: getDistributionPercentage(item.count) + '%' }"></div>
                </div>
                <div class="distribution-count">{{ item.count }}个</div>
              </div>
            </div>
          </div>
        </div>

        <!-- Top5热门问题 -->
        <div class="insight-card">
          <div class="card-header">
            <h3>
              <i class="fas fa-trophy"></i>
              Top5热门问题
            </h3>
          </div>
          <div class="card-body">
            <div class="top-questions-list">
              <div v-for="(item, index) in topQuestions.slice(0, 5)" :key="index" class="top-question-item">
                <div class="question-rank">
                  <span class="rank-number" :class="getRankClass(index + 1)">{{ index + 1 }}</span>
                </div>
                <div class="question-info">
                  <div class="question-title">{{ item.question }}</div>
                  <div class="question-meta">
                    <span class="question-count">{{ item.count }}次提问</span>
                    <span class="question-time">最后提问：{{ formatRelativeTime(item.lastAsked) }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 热门问题列表 -->
    <div class="questions-table-section">
      <div class="table-header">
        <h3>
          <i class="fas fa-list"></i>
          热门健康话题统计
        </h3>
        <div class="table-info">
          <span>共 {{ pagination.total }} 条热门问题</span>
          <span>第 {{ pagination.current }}/{{ Math.ceil(pagination.total / pagination.pageSize) }} 页</span>
        </div>
      </div>

      <div class="table-container">
        <table class="questions-table">
          <thead>
            <tr>
              <th style="width: 80px;">排名</th>
              <th style="width: auto;">问题内容</th>
              <th style="width: 120px;">热度</th>
              <th style="width: 140px;">最后提问</th>
              <th style="width: 120px;">分类</th>
              <th style="width: 100px;">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(question, index) in hotQuestions" :key="question.id" class="question-row">
              <td class="rank-cell">
                <div class="rank-badge" :class="getRankClass(question.rank || index + 1)">
                  <i v-if="(question.rank || index + 1) <= 3" :class="getRankIcon(question.rank || index + 1)"></i>
                  <span>{{ question.rank || ((pagination.current - 1) * pagination.pageSize + index + 1) }}</span>
                </div>
              </td>
              <td class="content-cell">
                <div class="question-content">
                  <div class="question-text">{{ question.content }}</div>
                  <div class="question-keywords" v-if="question.keywords && question.keywords.trim()">
                    <span v-for="keyword in question.keywords.split(',')" :key="keyword" class="keyword-tag">
                      {{ keyword.trim() }}
                    </span>
                  </div>
                </div>
              </td>
              <td class="heat-cell">
                <div class="heat-info">
                  <div class="heat-value">{{ question.heat }}次</div>
                  <div class="heat-bar">
                    <div class="heat-progress" :style="{ width: getHeatPercentage(question.heat) + '%' }"></div>
                  </div>
                </div>
              </td>
              <td class="time-cell">
                <span class="last-asked">{{ formatDateTime(question.lastAskedAt) }}</span>
              </td>
              <td class="category-cell">
                <span class="category-badge" :class="getCategoryClass(question.category)">
                  {{ getCategoryText(question.category) }}
                </span>
              </td>
              <td class="action-cell">
                <div class="action-buttons">
                  <button class="action-btn view" @click="viewQuestionDetail(question)" title="查看详情">
                    <i class="fas fa-eye"></i>
                  </button>
                  <button class="action-btn delete" @click="deleteQuestion(question)" title="删除问题">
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

    <!-- 问题详情弹窗 -->
    <div v-if="showDetailModal" class="modal-overlay" @click="closeDetailModal">
      <div class="modal-content detail-modal" @click.stop>
        <div class="modal-header">
          <h3>
            <i class="fas fa-question-circle"></i>
            问题详情
          </h3>
          <button class="close-btn" @click="closeDetailModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="question-detail-content">
            <div class="detail-section">
              <h4>问题内容</h4>
              <div class="question-full-text">{{ selectedQuestion?.content }}</div>
            </div>
            
            <div class="detail-section">
              <h4>统计信息</h4>
              <div class="stats-detail-grid">
                <div class="stats-item">
                  <div class="stats-value">{{ selectedQuestion?.heat || 0 }}</div>
                  <div class="stats-label">提问次数</div>
                </div>
                <div class="stats-item">
                  <div class="stats-value">{{ selectedQuestion?.rank || '-' }}</div>
                  <div class="stats-label">热度排名</div>
                </div>
                <div class="stats-item">
                  <div class="stats-value">{{ getCategoryText(selectedQuestion?.category) }}</div>
                  <div class="stats-label">问题分类</div>
                </div>
                <div class="stats-item">
                  <div class="stats-value">{{ formatDateTime(selectedQuestion?.lastAskedAt) }}</div>
                  <div class="stats-label">最后提问</div>
                </div>
              </div>
            </div>
            
            <div class="detail-section" v-if="selectedQuestion?.keywords && selectedQuestion.keywords.trim()">
              <h4>相关关键词</h4>
              <div class="keywords-list">
                <span v-for="keyword in selectedQuestion.keywords.split(',')" :key="keyword" class="keyword-tag large">
                  {{ keyword.trim() }}
                </span>
              </div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-danger" @click="deleteQuestion(selectedQuestion)">
            <i class="fas fa-trash"></i>
            删除问题
          </button>
          <button class="btn btn-secondary" @click="closeDetailModal">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import adminAxios from '@/utils/adminAxios'

export default {
  name: 'HotQuestions',
  data() {
    return {
      // 热门问题列表
      hotQuestions: [],
      
      // 统计数据
      totalHotQuestions: 0,
      todayQuestions: 0,
      topQuestionHeat: 0,
      avgHeat: 0,
      heatDistribution: [],
      topQuestions: [],
      
      // 分页信息
      pagination: {
        current: 1,
        pageSize: 20,
        total: 0
      },
      
      // 弹窗控制
      showDetailModal: false,
      selectedQuestion: null,
      
      // 页面状态
      isRefreshing: false
    }
  },
  
  mounted() {
    this.loadHotQuestions()
    this.loadStatistics()
  },
  
  methods: {
    // 加载热门问题列表
    async loadHotQuestions() {
      try {
        const params = {
          pageNum: this.pagination.current,  // 使用pageNum而不是page
          pageSize: this.pagination.pageSize
        }

        const response = await adminAxios.get('/api/admin/ai-chat/hot-questions', { params })
        if (response && response.success) {
          // 根据实际返回数据结构修正
          this.hotQuestions = (response.data.list || []).map(item => ({
            id: item.rank || Math.random(), // 使用rank作为id，如果没有则生成随机id
            content: item.question,         // question字段映射到content
            heat: item.count,              // count字段映射到heat
            lastAskedAt: item.lastAsked,   // lastAsked字段映射到lastAskedAt
            rank: item.rank,               // 排名
            category: 'UNKNOWN',           // 默认分类，因为接口没有返回
            keywords: ''                   // 默认关键词，因为接口没有返回
          }))

          // 分页信息修正
          this.pagination.total = response.data.total || 0
          this.pagination.current = response.data.pageNum || 1
        }
      } catch (error) {
        console.error('加载热门问题失败:', error)
        this.$message?.error('加载热门问题失败') || alert('加载热门问题失败')
      }
    },
    
    // 加载统计数据
    async loadStatistics() {
      try {
        const response = await adminAxios.get('/api/admin/ai-chat/hot-questions/statistics')
        if (response && response.success) {
          // 根据接口文档更新字段映射
          this.totalHotQuestions = response.data.totalQuestions || 0
          this.todayQuestions = response.data.todayQuestions || 0
          this.topQuestionHeat = response.data.maxHeat || 0  // 使用maxHeat作为最高热度
          this.avgHeat = Math.round(response.data.averageHeat || 0)  // 平均热度取整
          this.heatDistribution = response.data.heatDistribution || []
          this.topQuestions = response.data.topQuestions || []
        }
      } catch (error) {
        console.error('加载统计数据失败:', error)
        // 设置默认值
        this.totalHotQuestions = 0
        this.todayQuestions = 0
        this.topQuestionHeat = 0
        this.avgHeat = 0
        this.heatDistribution = []
        this.topQuestions = []
      }
    },

    // 刷新数据
    async refreshData() {
      this.isRefreshing = true
      try {
        await Promise.all([this.loadHotQuestions(), this.loadStatistics()])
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
      await this.loadHotQuestions()
    },

    // 查看问题详情
    async viewQuestionDetail(question) {
      try {
        // 由于接口可能不支持单个问题详情查询，直接使用当前问题数据
        this.selectedQuestion = {
          id: question.id,
          content: question.content,
          heat: question.heat,
          category: question.category,
          keywords: question.keywords,
          firstAskedAt: question.lastAskedAt, // 暂时使用lastAskedAt作为firstAskedAt
          lastAskedAt: question.lastAskedAt,
          rank: question.rank
        }

        this.showDetailModal = true
        document.body.style.overflow = 'hidden'

        // 将弹窗移动到body顶层
        this.$nextTick(() => {
          const modal = document.querySelector('.modal-overlay')
          if (modal && modal.parentNode !== document.body) {
            document.body.appendChild(modal)
          }
        })
      } catch (error) {
        console.error('获取问题详情失败:', error)
        this.$message?.error('获取问题详情失败') || alert('获取问题详情失败')
      }
    },

    // 删除问题
    async deleteQuestion(question) {
      const confirmed = confirm(`确定要删除这个热门问题吗？\n\n问题内容：${question.content}\n热度：${question.heat}次\n\n⚠️ 删除后无法恢复！`)
      if (!confirmed) return

      try {
        // 使用rank作为删除的标识，如果没有rank则使用id
        const deleteId = question.rank || question.id
        const response = await adminAxios.delete(`/api/admin/ai-chat/hot-questions/${deleteId}`)
        if (response && response.success) {
          this.$message?.success('热门问题删除成功') || alert('热门问题删除成功')

          // 如果是在详情弹窗中删除，关闭弹窗
          if (this.showDetailModal) {
            this.closeDetailModal()
          }

          await this.loadHotQuestions()
          await this.loadStatistics()
        }
      } catch (error) {
        console.error('删除问题失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '删除失败'
        this.$message?.error('删除失败：' + errorMessage) || alert('删除失败：' + errorMessage)
      }
    },

    // 关闭详情弹窗
    closeDetailModal() {
      this.showDetailModal = false
      document.body.style.overflow = ''
    },

    // 获取排名样式类
    getRankClass(rank) {
      if (rank === 1) return 'rank-first'
      if (rank === 2) return 'rank-second'
      if (rank === 3) return 'rank-third'
      return 'rank-normal'
    },

    // 获取排名图标
    getRankIcon(rank) {
      if (rank === 1) return 'fas fa-crown'
      if (rank === 2) return 'fas fa-medal'
      if (rank === 3) return 'fas fa-award'
      return ''
    },

    // 获取热度百分比
    getHeatPercentage(heat) {
      if (this.topQuestionHeat === 0) return 0
      return Math.min((heat / this.topQuestionHeat) * 100, 100)
    },

    // 获取分布百分比
    getDistributionPercentage(count) {
      const maxCount = Math.max(...this.heatDistribution.map(item => item.count))
      if (maxCount === 0) return 0
      return Math.min((count / maxCount) * 100, 100)
    },

    // 格式化相对时间（用于Top5问题）
    formatRelativeTime(dateTime) {
      if (!dateTime) return ''
      const date = new Date(dateTime)
      const now = new Date()
      const diff = now - date

      // 小于1小时显示分钟
      if (diff < 3600000) {
        const minutes = Math.floor(diff / 60000)
        return minutes <= 0 ? '刚刚' : `${minutes}分钟前`
      }

      // 小于24小时显示小时
      if (diff < 86400000) {
        const hours = Math.floor(diff / 3600000)
        return `${hours}小时前`
      }

      // 小于7天显示天数
      if (diff < 604800000) {
        const days = Math.floor(diff / 86400000)
        return `${days}天前`
      }

      // 超过7天显示具体日期
      return date.toLocaleDateString('zh-CN')
    },

    // 获取分类样式类
    getCategoryClass(category) {
      switch (category) {
        case 'NUTRITION': return 'category-nutrition'
        case 'EXERCISE': return 'category-exercise'
        case 'WEIGHT': return 'category-weight'
        case 'DISEASE': return 'category-disease'
        case 'LIFESTYLE': return 'category-lifestyle'
        case 'UNKNOWN': return 'category-unknown'  // 添加UNKNOWN的样式类
        default: return 'category-other'
      }
    },

    // 获取分类文本
    getCategoryText(category) {
      switch (category) {
        case 'NUTRITION': return '营养饮食'
        case 'EXERCISE': return '运动健身'
        case 'WEIGHT': return '体重管理'
        case 'DISEASE': return '疾病预防'
        case 'LIFESTYLE': return '生活方式'
        case 'UNKNOWN': return '健康咨询'  // 将UNKNOWN显示为健康咨询
        default: return '其他'
      }
    },

    // 格式化时间
    formatDateTime(dateTime) {
      if (!dateTime) return ''
      const date = new Date(dateTime)
      const now = new Date()
      const diff = now - date

      // 小于1小时显示分钟
      if (diff < 3600000) {
        const minutes = Math.floor(diff / 60000)
        return minutes <= 0 ? '刚刚' : `${minutes}分钟前`
      }

      // 小于24小时显示小时
      if (diff < 86400000) {
        const hours = Math.floor(diff / 3600000)
        return `${hours}小时前`
      }

      // 小于7天显示天数
      if (diff < 604800000) {
        const days = Math.floor(diff / 86400000)
        return `${days}天前`
      }

      // 超过7天显示具体日期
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
.hot-questions-container {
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

/* 统计概览 */
.stats-overview {
  margin-bottom: 32px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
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
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
}

.stat-icon.today-questions {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
}

.stat-icon.top-question {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.stat-icon.avg-heat {
  background: linear-gradient(135deg, #8b5cf6 0%, #7c3aed 100%);
}

.stat-value {
  font-size: 28px;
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

/* 洞察分析区域 */
.insights-section {
  margin-bottom: 32px;
}

.insights-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 24px;
}

.insight-card {
  background: white;
  border-radius: 16px;
  border: 2px solid #e2e8f0;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.card-header {
  padding: 20px 24px 16px 24px;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  border-bottom: 2px solid #e2e8f0;
}

.card-header h3 {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-body {
  padding: 24px;
}

/* 热度分布样式 */
.distribution-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.distribution-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.distribution-label {
  min-width: 120px;
  font-weight: 600;
  color: #374151;
  font-size: 14px;
}

.distribution-bar {
  flex: 1;
  height: 8px;
  background: #f3f4f6;
  border-radius: 4px;
  overflow: hidden;
}

.distribution-progress {
  height: 100%;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.distribution-count {
  min-width: 50px;
  text-align: right;
  font-weight: 600;
  color: #ef4444;
  font-size: 14px;
}

/* Top5问题样式 */
.top-questions-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.top-question-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  transition: all 0.3s ease;
}

.top-question-item:hover {
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
  border-color: #fecaca;
  transform: translateY(-1px);
}

.question-rank {
  flex-shrink: 0;
}

.rank-number {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  font-weight: 800;
  font-size: 14px;
}

.rank-number.rank-first {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(251, 191, 36, 0.4);
}

.rank-number.rank-second {
  background: linear-gradient(135deg, #e5e7eb 0%, #9ca3af 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(156, 163, 175, 0.4);
}

.rank-number.rank-third {
  background: linear-gradient(135deg, #fbbf24 0%, #d97706 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(217, 119, 6, 0.4);
}

.rank-number.rank-normal {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #374151;
}

.question-info {
  flex: 1;
}

.question-title {
  font-weight: 600;
  color: #1f2937;
  line-height: 1.5;
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.question-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.question-count {
  color: #ef4444;
  font-weight: 600;
  font-size: 13px;
}

.question-time {
  color: #6b7280;
  font-size: 12px;
}

/* 问题表格区域 */
.questions-table-section {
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

.table-header h3 {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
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

.questions-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.questions-table thead {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
}

.questions-table th {
  padding: 16px 12px;
  text-align: left;
  font-weight: 600;
  color: #374151;
  font-size: 14px;
  border-bottom: 2px solid #e2e8f0;
  white-space: nowrap;
}

.questions-table tbody tr {
  transition: all 0.3s ease;
  border-bottom: 1px solid #f3f4f6;
}

.questions-table tbody tr:hover {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
}

.questions-table td {
  padding: 16px 12px;
  vertical-align: middle;
}

/* 排名徽章 */
.rank-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  width: 50px;
  height: 32px;
  border-radius: 16px;
  font-weight: 700;
  font-size: 14px;
}

.rank-badge.rank-first {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(251, 191, 36, 0.4);
}

.rank-badge.rank-second {
  background: linear-gradient(135deg, #e5e7eb 0%, #9ca3af 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(156, 163, 175, 0.4);
}

.rank-badge.rank-third {
  background: linear-gradient(135deg, #fbbf24 0%, #d97706 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(217, 119, 6, 0.4);
}

.rank-badge.rank-normal {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #374151;
}

/* 问题内容 */
.question-content {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.question-text {
  font-weight: 500;
  color: #1f2937;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.question-keywords {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.keyword-tag {
  display: inline-block;
  padding: 2px 6px;
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #1e40af;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 500;
}

.keyword-tag.large {
  padding: 4px 8px;
  font-size: 12px;
}

/* 热度信息 */
.heat-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.heat-value {
  font-weight: 700;
  color: #ef4444;
  font-size: 16px;
}

.heat-bar {
  width: 100%;
  height: 6px;
  background: #f3f4f6;
  border-radius: 3px;
  overflow: hidden;
}

.heat-progress {
  height: 100%;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  border-radius: 3px;
  transition: width 0.3s ease;
}

/* 时间显示 */
.last-asked {
  color: #6b7280;
  font-size: 13px;
}

/* 分类徽章 */
.category-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
}

.category-badge.category-nutrition {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  color: #16a34a;
}

.category-badge.category-exercise {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #1e40af;
}

.category-badge.category-weight {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #d97706;
}

.category-badge.category-disease {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #dc2626;
}

.category-badge.category-lifestyle {
  background: linear-gradient(135deg, #f3e8ff 0%, #e9d5ff 100%);
  color: #7c3aed;
}

.category-badge.category-other {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #6b7280;
}

.category-badge.category-unknown {
  background: linear-gradient(135deg, #e0f2fe 0%, #b3e5fc 100%);
  color: #0277bd;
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

.action-btn.view {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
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
  max-width: 700px;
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
  background: linear-gradient(90deg, #ef4444 0%, #dc2626 50%, #b91c1c 100%);
  border-radius: 20px 20px 0 0;
}

.modal-header h3 {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(135deg, #1f2937 0%, #ef4444 100%);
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

/* 问题详情样式 */
.question-detail-content {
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

.question-full-text {
  color: #374151;
  line-height: 1.6;
  font-size: 15px;
  padding: 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.stats-detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 16px;
}

.stats-item {
  text-align: center;
  padding: 16px;
  background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);
  border-radius: 12px;
  border: 1px solid #fecaca;
}

.stats-value {
  font-size: 18px;
  font-weight: 800;
  color: #dc2626;
  margin-bottom: 4px;
  word-break: break-all;
}

.stats-label {
  color: #991b1b;
  font-size: 12px;
  font-weight: 600;
}

.keywords-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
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

.btn.btn-danger {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  border-color: #ef4444;
}

.btn.btn-danger:hover {
  transform: translateY(-2px) scale(1.02);
  box-shadow: 0 8px 25px rgba(239, 68, 68, 0.4);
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

/* 响应式设计 */
@media (max-width: 1024px) {
  .hot-questions-container {
    padding: 16px;
  }

  .stats-grid {
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  }

  .insights-grid {
    grid-template-columns: 1fr;
  }

  .header-content {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }

  .table-container {
    overflow-x: auto;
  }

  .modal-content {
    width: 95%;
    max-height: 90vh;
  }
}

@media (max-width: 768px) {
  .page-title {
    font-size: 24px;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .table-header {
    flex-direction: column;
    gap: 12px;
    text-align: center;
  }

  .pagination-container {
    flex-direction: column;
    gap: 16px;
    text-align: center;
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

  .stats-detail-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .hot-questions-container {
    padding: 12px;
  }

  .header-content {
    padding: 20px;
  }

  .questions-table-section {
    padding: 16px;
  }

  .rank-badge {
    width: 40px;
    height: 28px;
    font-size: 12px;
  }

  .question-text {
    -webkit-line-clamp: 3;
  }

  .heat-value {
    font-size: 14px;
  }

  .keyword-tag {
    font-size: 10px;
    padding: 1px 4px;
  }
}
</style>
