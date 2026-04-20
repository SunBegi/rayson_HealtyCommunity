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

    <!-- 热门问题列表 -->
    <div class="questions-table-section">
      <div class="table-header">
        <div class="table-header-left">
          <h3>
            <i class="fas fa-list"></i>
            热门健康话题统计
          </h3>
          <button 
            class="batch-delete-btn" 
            :disabled="!selectedQuestionIds.length"
            @click="openBatchDeleteModal"
            title="批量删除选中的热门问题"
          >
            <i class="fas fa-trash"></i>
            批量删除
          </button>
        </div>
        <div class="table-info">
          <span>共 {{ pagination.total }} 条热门问题</span>
          <span>第 {{ pagination.current }}/{{ totalPagesDisplay }} 页</span>
        </div>
      </div>

      <div class="table-container">
        <transition name="fade" mode="out-in">
          <div v-if="isRefreshing" key="loading" class="loading-state">
            <div class="loading-spinner"></div>
            <p>正在加载热门问题...</p>
          </div>

          <div v-else-if="hotQuestions.length === 0" key="empty" class="empty-state">
            <div class="empty-icon">
              <i class="fas fa-question-circle"></i>
            </div>
            <h4>暂无热门问题</h4>
            <p>还没有热门问题数据</p>
          </div>

          <div v-else key="content" class="questions-table-wrapper">
        <table class="questions-table">
          <thead>
            <tr>
              <th style="width: 50px;" class="select-col">
                <input
                  type="checkbox"
                  :checked="isAllSelected"
                  @change="toggleSelectAll($event)"
                  title="全选/取消全选"
                >
              </th>
              <th style="width: 80px;">排名</th>
              <th style="width: auto;">问题内容</th>
              <th style="width: 120px;">热度</th>
              <th style="width: 140px;">最后提问</th>
              <th style="width: 120px;">分类</th>
              <th style="width: 100px;">操作</th>
            </tr>
          </thead>
              <transition-group name="table-row" tag="tbody">
                <tr v-for="(question, index) in hotQuestions" :key="question.id" class="question-row"
                    :style="{ 'animation-delay': `${index * 50}ms` }">
              <td class="select-cell">
                <input
                  type="checkbox"
                  :value="question.id"
                  :checked="selectedQuestionIds.includes(question.id)"
                  @change="toggleSelectQuestion(question.id, $event)"
                  title="选择此问题"
                >
              </td>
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
              </transition-group>
        </table>
          </div>
        </transition>
      </div>

      <!-- 分页组件（完全照搬健康科普样式与动效） -->
      <transition name="slide-up">
        <div class="pagination-container" v-if="!isRefreshing && hotQuestions.length > 0">
        <div class="pagination-info">
            共 {{ pagination.total }} 条记录，第 {{ pagination.current }} / {{ totalPagesDisplay }} 页
            <span class="page-size-wrapper">
              每页
              <select
                class="page-size-select"
                :value="pagination.pageSize"
                @change="handlePageSizeChange($event)"
              >
                <option :value="5">5</option>
                <option :value="10">10</option>
                <option :value="20">20</option>
                <option :value="50">50</option>
              </select>
              条
            </span>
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

            <div class="page-numbers">
              <transition-group name="page-number" tag="div" class="page-numbers-group">
                <template v-for="(page, index) in getPageNumbers()" :key="`page-${index}-${page}`">
                  <button
                    v-if="page !== '...'"
                    class="page-number"
                    :class="{ active: page === pagination.current }"
                    @click="changePage(page)"
                  >
                    {{ page }}
                  </button>
                  <span v-else class="page-ellipsis">...</span>
                </template>
              </transition-group>
            </div>

          <button 
            class="page-btn" 
            :disabled="pagination.current >= totalPagesDisplay" 
            @click="changePage(pagination.current + 1)"
          >
            下一页
            <i class="fas fa-chevron-right"></i>
          </button>
        </div>
      </div>
      </transition>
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

    <!-- 批量删除确认弹窗 -->
    <div v-if="showBatchDeleteModal" class="modal-overlay" @click="closeBatchDeleteModal">
      <div class="modal-content delete-modal" @click.stop>
        <div class="modal-header danger">
          <h3>
            <i class="fas fa-exclamation-triangle"></i>
            批量删除热门问题
          </h3>
          <button class="close-btn" @click="closeBatchDeleteModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="delete-warning">
            <p class="warning-text">
              <i class="fas fa-exclamation-circle"></i>
              确定要删除选中的 <strong>{{ selectedQuestionIds.length }}</strong> 个热门问题吗？
            </p>
            <p class="warning-detail">⚠️ 警告：删除后无法恢复！</p>
            <div class="selected-questions-list" v-if="selectedQuestions.length > 0">
              <p class="list-title">将要删除的问题：</p>
              <ul>
                <li v-for="question in selectedQuestions" :key="question.id">
                  <span class="question-info">{{ question.content }} (热度: {{ question.heat }}次)</span>
                </li>
              </ul>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-danger" @click="batchDeleteQuestions" :disabled="isDeleting">
            <i class="fas fa-trash"></i>
            {{ isDeleting ? '删除中...' : '确认删除' }}
          </button>
          <button class="btn btn-secondary" @click="closeBatchDeleteModal" :disabled="isDeleting">取消</button>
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
      
      // 分页信息
      pagination: {
        current: 1,
        pageSize: 5,
        total: 0
      },
      
      // 弹窗控制
      showDetailModal: false,
      selectedQuestion: null,
      
      // 批量删除相关
      selectedQuestionIds: [],
      showBatchDeleteModal: false,
      isDeleting: false,
      
      // 页面状态
      isRefreshing: false
    }
  },
  
  computed: {
    // 总页数（至少为 1，避免出现 第x/0页）
    totalPagesDisplay() {
      const n = Math.ceil(this.pagination.total / this.pagination.pageSize) || 1
      return Math.max(1, n)
    },

    // 全选状态
    isAllSelected() {
      return this.hotQuestions.length > 0 &&
             this.hotQuestions.every(q => this.selectedQuestionIds.includes(q.id))
    },

    // 选中的问题列表
    selectedQuestions() {
      return this.hotQuestions.filter(q => this.selectedQuestionIds.includes(q.id))
    }
  },
  
  mounted() {
    this.loadHotQuestions()
    this.loadStatistics()
  },
  
  methods: {
    // 加载热门问题列表
    async loadHotQuestions() {
      this.isRefreshing = true
      try {
        const params = {
          page: this.pagination.current,
          size: this.pagination.pageSize
        }

        const response = await adminAxios.get('/api/admin/ai-chat/hot-questions', { params })
        
        // 后端返回 Result<PageResult>，adminAxios 拦截器返回 response.data，所以这里拿到的是 Result 对象
        if (response && (response.success || response.code === '200' || response.code === 200)) {
          const pageData = response.data // PageResult 对象
          if (pageData && pageData.list) {
            this.hotQuestions = pageData.list.map((item, index) => ({
              id: item.id,                   // 必须使用后端返回的数据库主键，删除接口依赖此 id
              content: item.question,        // question 字段映射到 content
              heat: item.count,              // count 字段映射到 heat
              lastAskedAt: item.lastAsked ? new Date(item.lastAsked).toISOString() : null,
              rank: item.rank ?? ((this.pagination.current - 1) * this.pagination.pageSize + index + 1),
              category: 'UNKNOWN',
              keywords: ''
            }))

            this.pagination.total = pageData.total || 0
            this.pagination.current = pageData.pageNum || 1
          } else {
            this.hotQuestions = []
            this.pagination.total = pageData?.total ?? 0
            this.pagination.current = pageData?.pageNum ?? 1
          }

          // 删除最后一页全部内容后：当前页无数据但总数>0 说明当前页已超出总页数，自动跳到最后一页再拉一次
          const totalPages = Math.max(1, Math.ceil(this.pagination.total / this.pagination.pageSize) || 1)
          if (this.hotQuestions.length === 0 && this.pagination.total > 0 && this.pagination.current > totalPages) {
            this.pagination.current = totalPages
            await this.loadHotQuestions()
            return
          }
        } else {
          this.hotQuestions = []
          this.pagination.total = 0
        }
        // 过滤掉已删除的问题ID（保留仍在列表中的选中项）
        this.selectedQuestionIds = this.selectedQuestionIds.filter(id =>
          this.hotQuestions.some(q => q.id === id)
        )
      } catch (error) {
        console.error('加载热门问题失败:', error)
        this.$message?.error('加载热门问题失败') || alert('加载热门问题失败')
        this.hotQuestions = []
        this.pagination.total = 0
      } finally {
        this.isRefreshing = false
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

    // 分页相关（完全照搬健康科普缓冲效果）
    async changePage(page) {
      const maxPage = Math.max(1, Math.ceil(this.pagination.total / this.pagination.pageSize) || 1)
      if (page < 1 || page > maxPage || page === this.pagination.current) {
        return
      }

      this.pagination.current = page

      setTimeout(async () => {
        await this.loadHotQuestions()
      }, 150)
    },

    handlePageSizeChange(event) {
      const newSize = Number(event.target.value)
      if (!newSize || newSize === this.pagination.pageSize) return

      this.pagination.pageSize = newSize
      this.pagination.current = 1

      setTimeout(async () => {
        await this.loadHotQuestions()
      }, 150)
    },

    getPageNumbers() {
      const current = this.pagination.current
      const totalPages = Math.max(1, Math.ceil(this.pagination.total / this.pagination.pageSize) || 1)
      const pages = []

      if (totalPages <= 5) {
        for (let i = 1; i <= totalPages; i++) {
          pages.push(i)
        }
      } else {
        if (current <= 3) {
          for (let i = 1; i <= 4; i++) {
            pages.push(i)
          }
          pages.push('...')
          pages.push(totalPages)
        } else if (current >= totalPages - 2) {
          pages.push(1)
          pages.push('...')
          for (let i = totalPages - 3; i <= totalPages; i++) {
            pages.push(i)
          }
        } else {
          pages.push(1)
          pages.push('...')
          for (let i = current - 1; i <= current + 1; i++) {
            pages.push(i)
          }
          pages.push('...')
          pages.push(totalPages)
        }
      }
      return pages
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
        // 需要先找到问题的真实ID（从数据库查询或使用问题内容）
        // 由于后端API使用questionId，我们需要通过问题内容查找ID
        // 暂时使用问题内容作为标识，或者需要修改后端API支持通过问题内容删除
        const response = await adminAxios.delete(`/api/admin/ai-chat/hot-questions/${question.id}`)
        if (response && (response.success || response.code === '200' || response.code === 200)) {
          this.$message?.success('热门问题删除成功') || alert('热门问题删除成功')

          // 从选中列表中移除
          this.selectedQuestionIds = this.selectedQuestionIds.filter(id => id !== question.id)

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

    // 切换选择单个问题
    toggleSelectQuestion(questionId, event) {
      if (event.target.checked) {
        if (!this.selectedQuestionIds.includes(questionId)) {
          this.selectedQuestionIds.push(questionId)
        }
      } else {
        this.selectedQuestionIds = this.selectedQuestionIds.filter(id => id !== questionId)
      }
    },

    // 全选/取消全选
    toggleSelectAll(event) {
      if (event.target.checked) {
        // 全选
        this.selectedQuestionIds = this.hotQuestions.map(q => q.id)
      } else {
        // 取消全选
        this.selectedQuestionIds = []
      }
    },

    // 打开批量删除确认弹窗
    openBatchDeleteModal() {
      if (this.selectedQuestionIds.length === 0) {
        this.$message?.warning('请先选择要删除的热门问题') || alert('请先选择要删除的热门问题')
        return
      }

      this.showBatchDeleteModal = true
      document.body.style.overflow = 'hidden'
    },

    // 关闭批量删除弹窗
    closeBatchDeleteModal() {
      this.showBatchDeleteModal = false
      document.body.style.overflow = ''
    },

    // 批量删除问题
    async batchDeleteQuestions() {
      if (this.isDeleting) return

      if (this.selectedQuestionIds.length === 0) {
        this.$message?.warning('没有可删除的问题') || alert('没有可删除的问题')
        this.closeBatchDeleteModal()
        return
      }

      this.isDeleting = true

      try {
        const response = await adminAxios.delete('/api/admin/ai-chat/hot-questions/batch', {
          data: this.selectedQuestionIds
        })

        if (response && (response.success || response.code === '200' || response.code === 200)) {
          const message = response.message || `已成功删除 ${this.selectedQuestionIds.length} 个热门问题`
          this.$message?.success(message) || alert(message)
          
          // 清空选中列表
          this.selectedQuestionIds = []
          // 刷新列表和统计
          await this.loadHotQuestions()
          await this.loadStatistics()
          this.closeBatchDeleteModal()
        } else {
          const errorMessage = response?.message || '批量删除失败'
          this.$message?.error(errorMessage) || alert(errorMessage)
        }
      } catch (error) {
        console.error('批量删除问题失败:', error)
        const errorMessage = error.response?.data?.message || error.message || '批量删除失败'
        this.$message?.error('批量删除失败：' + errorMessage) || alert('批量删除失败：' + errorMessage)
      } finally {
        this.isDeleting = false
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

.batch-delete-btn {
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
  font-size: 14px;
  white-space: nowrap;
}

.batch-delete-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(239, 68, 68, 0.3);
}

.batch-delete-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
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

.table-header-left {
  display: flex;
  align-items: center;
  gap: 16px;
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

.select-col {
  text-align: center;
}

.select-cell {
  text-align: center;
  padding: 16px 12px;
}

.select-cell input[type="checkbox"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: #ef4444;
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

/* 分页样式（完全照搬健康科普页面） */
.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-top: 1px solid #e2e8f0;
}

.pagination-info {
  font-size: 14px;
  color: #6b7280;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-btn {
  padding: 8px 16px;
  border: 1px solid #e2e8f0;
  background: white;
  color: #374151;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.page-btn:hover:not(:disabled) {
  background: #16a34a;
  color: white;
  border-color: #16a34a;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-numbers {
  display: flex;
  gap: 4px;
}

.page-number {
  width: 36px;
  height: 36px;
  border: 2px solid #e5e7eb;
  background: white;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: #374151;
}

.page-number:hover {
  border-color: #3b82f6;
  color: #3b82f6;
  transform: translateY(-1px);
}

.page-number.active {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  border-color: #3b82f6;
  color: white;
}

.page-ellipsis {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #6b7280;
  font-weight: 600;
}

.page-size-wrapper {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-left: 16px;
  font-size: 14px;
  color: #4b5563;
}

.page-size-select {
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 6px 10px;
  background: white;
  color: #374151;
  font-size: 14px;
  cursor: pointer;
  outline: none;
  transition: all 0.2s ease;
}

.page-size-select:hover {
  border-color: #16a34a;
  box-shadow: 0 0 0 2px rgba(22, 163, 74, 0.15);
}

.page-numbers-group {
  display: flex;
  gap: 4px;
}

/* 过渡动画样式（完全照搬健康科普页面） */
.fade-enter-active, .fade-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.fade-enter-from {
  opacity: 0;
  transform: translateY(20px) scale(0.95);
}

.fade-leave-to {
  opacity: 0;
  transform: translateY(-20px) scale(0.95);
}

.table-row-enter-active {
  transition: all 0.5s cubic-bezier(0.4, 0, 0.2, 1);
  animation: slideInUp 0.5s ease-out forwards;
}

.table-row-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: absolute;
  width: 100%;
}

.table-row-enter-from {
  opacity: 0;
  transform: translateY(30px) scale(0.95);
}

.table-row-leave-to {
  opacity: 0;
  transform: translateY(-30px) scale(0.95);
}

.table-row-move {
  transition: transform 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes slideInUp {
  0% {
    opacity: 0;
    transform: translateY(30px) scale(0.95);
  }
  50% {
    opacity: 0.7;
    transform: translateY(10px) scale(0.98);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.slide-up-enter-active, .slide-up-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.slide-up-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.slide-up-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}

.page-number-enter-active, .page-number-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-number-enter-from {
  opacity: 0;
  transform: scale(0.8);
}

.page-number-leave-to {
  opacity: 0;
  transform: scale(0.8);
}

.page-number-move {
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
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

.modal-header.danger {
  background: linear-gradient(135deg, #ffffff 0%, #fff7f7 100%);
  border-bottom: 1px solid #fca5a5;
}

.modal-header.danger::before {
  background: linear-gradient(90deg, #ef4444 0%, #dc2626 50%, #b91c1c 100%);
}

.modal-header.danger h3 {
  background: linear-gradient(135deg, #dc2626 0%, #ef4444 100%);
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
}

.delete-modal {
  max-width: 520px;
}

.delete-warning {
  padding: 20px;
}

.warning-text {
  font-size: 16px;
  color: #1f2937;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.warning-text i {
  color: #ef4444;
  font-size: 20px;
}

.warning-text strong {
  color: #ef4444;
  font-size: 18px;
}

.warning-detail {
  color: #dc2626;
  font-weight: 600;
  margin-bottom: 20px;
  padding: 12px;
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  border-radius: 8px;
  border-left: 4px solid #ef4444;
}

.selected-questions-list {
  margin-top: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  max-height: 200px;
  overflow-y: auto;
}

.list-title {
  font-weight: 600;
  color: #374151;
  margin-bottom: 12px;
  font-size: 14px;
}

.selected-questions-list ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.selected-questions-list li {
  padding: 8px 0;
  border-bottom: 1px solid #e5e7eb;
  font-size: 14px;
  color: #6b7280;
}

.selected-questions-list li:last-child {
  border-bottom: none;
}

.question-info {
  display: block;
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
  font-weight: 400;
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
  grid-template-columns: repeat(auto-fit, minmax(100px, 1fr));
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
  font-size: 13px;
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
