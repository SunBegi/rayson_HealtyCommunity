<template>
  <div class="system-logs-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-left">
          <h1 class="page-title">
            <i class="fas fa-clipboard-list"></i>
            系统操作日志
          </h1>
          <p class="page-subtitle">System Operation Logs</p>
        </div>
        <div class="header-actions">
          <button class="refresh-btn" :class="{ 'refreshing': isRefreshing }" @click="refreshData" :disabled="isRefreshing">
            <i class="fas fa-sync-alt" :class="{ 'fa-spin': isRefreshing }"></i>
            {{ isRefreshing ? '刷新中...' : '刷新数据' }}
          </button>
          <button class="export-btn" @click="exportLogs">
            <i class="fas fa-download"></i>
            导出日志
          </button>
        </div>
      </div>
    </div>

    <!-- 统计概览 -->
    <div class="stats-overview">
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon">
            <i class="fas fa-list-alt"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ totalLogs }}</div>
            <div class="stat-label">总日志数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon today-logs">
            <i class="fas fa-calendar-day"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ todayLogs }}</div>
            <div class="stat-label">今日操作</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon admin-count">
            <i class="fas fa-user-shield"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ adminList.length }}</div>
            <div class="stat-label">管理员数量</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 操作类型统计 -->
    <div class="operation-stats-section">
      <div class="stats-grid">
        <div class="stat-item create">
          <div class="stat-icon">
            <i class="fas fa-plus-circle"></i>
          </div>
          <div class="stat-info">
            <div class="stat-count">{{ operationStats.CREATE || 0 }}</div>
            <div class="stat-label">创建操作</div>
          </div>
        </div>
        <div class="stat-item update">
          <div class="stat-icon">
            <i class="fas fa-edit"></i>
          </div>
          <div class="stat-info">
            <div class="stat-count">{{ operationStats.UPDATE || 0 }}</div>
            <div class="stat-label">更新操作</div>
          </div>
        </div>
        <div class="stat-item delete">
          <div class="stat-icon">
            <i class="fas fa-trash-alt"></i>
          </div>
          <div class="stat-info">
            <div class="stat-count">{{ operationStats.DELETE || 0 }}</div>
            <div class="stat-label">删除操作</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 搜索筛选区域 -->
    <div class="search-section">
      <div class="search-content">
        <div class="search-row">
          <div class="search-group">
            <label>管理员</label>
            <select v-model="searchForm.adminId" class="search-select">
              <option value="">全部管理员</option>
              <option v-for="admin in adminList" :key="admin.id" :value="admin.id">
                {{ admin.nickname || admin.name }}
              </option>
            </select>
          </div>
          <div class="search-group">
            <label>操作类型</label>
            <select v-model="searchForm.actionType" class="search-select">
              <option value="">全部类型</option>
              <option value="CREATE">创建操作</option>
              <option value="UPDATE">更新操作</option>
              <option value="DELETE">删除操作</option>
              <option value="AUDIT">审核操作</option>
            </select>
          </div>
          <div class="search-group">
            <label>目标类型</label>
            <select v-model="searchForm.targetType" class="search-select">
              <option value="">全部目标</option>
              <option value="USER">用户管理</option>
              <option value="USER_HEALTH">用户健康管理</option>
              <option value="ARTICLE">文章管理</option>
              <option value="TAG">文章标签</option>
              <option value="COMMENT">评论/审核</option>
              <option value="HEALTH_SCIENCE_CARD">健康科普卡片</option>
              <option value="HEALTH_SCIENCE_VIDEO">健康科普视频</option>
              <option value="AI_CONFIG">AI配置</option>
              <option value="HOT_QUESTION">热门问答</option>
              <option value="FEEDBACK">用户反馈</option>
              <option value="ADMIN">管理员管理</option>
            </select>
          </div>
          <div class="search-group">
            <label>开始时间</label>
            <input v-model="searchForm.startTime" type="datetime-local" class="search-input">
          </div>
          <div class="search-group">
            <label>结束时间</label>
            <input v-model="searchForm.endTime" type="datetime-local" class="search-input">
          </div>
          <div class="search-actions">
            <button class="search-btn" @click="searchLogs">
              <i class="fas fa-search"></i>
              搜索
            </button>
            <button class="reset-btn" @click="resetSearch">
              <i class="fas fa-undo"></i>
              重置
            </button>
          </div>
        </div>
      </div>
    </div>



    <!-- 日志列表 -->
    <div class="logs-table-section">
      <div class="table-header">
        <h3>
          <i class="fas fa-list"></i>
          操作日志记录
        </h3>
        <div class="table-info">
          <span>共 {{ pagination.total }} 条日志</span>
          <span>第 {{ pagination.current }}/{{ Math.ceil(pagination.total / pagination.pageSize) }} 页</span>
          <span v-if="selectedLogIds.length > 0" class="selected-count">
            已选择 {{ selectedLogIds.length }} 条
          </span>
        </div>
        <div class="table-actions">
          <button 
            v-if="selectedLogIds.length > 0" 
            class="batch-delete-btn" 
            @click="batchDeleteLogs"
            :disabled="isDeleting"
          >
            <i class="fas fa-trash-alt"></i>
            批量删除 ({{ selectedLogIds.length }})
          </button>
        </div>
      </div>

      <div class="table-container">
        <transition name="fade" mode="out-in">
          <div v-if="isLoading" key="loading" class="loading-state">
            <div class="loading-spinner"></div>
            <p>正在加载日志数据...</p>
          </div>

          <div v-else-if="systemLogs.length === 0" key="empty" class="empty-state">
            <div class="empty-icon">
              <i class="fas fa-inbox"></i>
            </div>
            <h4>暂无操作日志数据</h4>
            <p>请尝试调整搜索条件或稍后再试</p>
          </div>

          <div v-else key="content" class="table-content">
            <table class="logs-table">
              <thead>
                <tr>
                  <th style="width: 50px; min-width: 50px;">
                    <input 
                      type="checkbox" 
                      :checked="isAllSelected" 
                      @change="toggleSelectAll"
                      class="select-checkbox"
                    />
                  </th>
                  <th style="width: 70px; min-width: 70px;">ID</th>
                  <th style="width: 110px; min-width: 110px;">操作人员</th>
                  <th style="width: 90px; min-width: 90px;">操作类型</th>
                  <th style="width: 110px; min-width: 110px;">目标类型</th>
                  <th style="min-width: 200px;">操作详情</th>
                  <th style="width: 90px; min-width: 90px;">审核结果</th>
                  <th style="width: 150px; min-width: 150px;">操作时间</th>
                  <th style="width: 130px; min-width: 130px;">操作</th>
                </tr>
              </thead>
              <transition-group name="table-row" tag="tbody">
                <tr v-for="(log, index) in systemLogs" :key="log.id" class="log-row"
                    :style="{ 'animation-delay': `${index * 50}ms` }">
                  <td class="checkbox-cell">
                    <input 
                      type="checkbox" 
                      :value="log.id"
                      v-model="selectedLogIds"
                      class="select-checkbox"
                    />
                  </td>
                  <td class="id-cell">
                    <span class="log-id">{{ log.id }}</span>
                  </td>
                  <td class="admin-cell">
                    <div class="admin-info">
                      <div class="admin-name">{{ log.adminName }}</div>
                      <div class="admin-id">ID: {{ log.adminId }}</div>
                    </div>
                  </td>
                  <td class="action-type-cell">
                    <span class="action-type-badge" :class="getActionTypeClass(log.actionType)">
                      <i :class="getActionTypeIcon(log.actionType)"></i>
                      {{ getActionTypeText(log.actionType) }}
                    </span>
                  </td>
                  <td class="target-type-cell">
                    <span class="target-type-badge" :class="getTargetTypeClass(log.targetType)">
                      {{ getTargetTypeText(log.targetType) }}
                    </span>
                  </td>
                  <td class="detail-cell">
                    <div class="action-detail">
                      <div class="detail-text">{{ log.actionDetail }}</div>
                      <div class="target-id" v-if="log.targetId">目标ID: {{ log.targetId }}</div>
                    </div>
                  </td>
                  <td class="audit-result-cell">
                    <span v-if="log.actionType === 'AUDIT'" class="audit-badge" :class="getAuditResultClass(log)">
                      {{ getAuditResultText(log) }}
                    </span>
                    <span v-else class="audit-badge none">—</span>
                  </td>
                  <td class="time-cell">
                    <span class="action-time">{{ formatDateTime(log.actionTime) }}</span>
                  </td>
                  <td class="operation-cell">
                    <div class="operation-buttons">
                      <button class="operation-btn detail" @click="viewLogDetail(log)" title="查看详情">
                        <i class="fas fa-eye"></i>
                      </button>
                      <button class="operation-btn compare" @click="compareData(log)" title="数据对比" v-if="log.beforeData || log.afterData">
                        <i class="fas fa-exchange-alt"></i>
                      </button>
                      <button class="operation-btn delete" @click="deleteLog(log)" title="删除" :disabled="isDeleting">
                        <i class="fas fa-trash-alt"></i>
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
        <div class="pagination-container" v-if="!isLoading && systemLogs.length > 0">
          <div class="pagination-info">
            共 {{ pagination.total }} 条记录，第 {{ pagination.current }} / {{ Math.ceil(pagination.total / pagination.pageSize) }} 页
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
              :disabled="pagination.current >= Math.ceil(pagination.total / pagination.pageSize)"
              @click="changePage(pagination.current + 1)"
            >
              下一页
              <i class="fas fa-chevron-right"></i>
            </button>
          </div>
        </div>
      </transition>
    </div>

    <!-- 日志详情弹窗 -->
    <div v-if="showDetailModal" class="modal-overlay" @click="closeDetailModal">
      <div class="modal-content detail-modal" @click.stop>
        <div class="modal-header">
          <h3>
            <i class="fas fa-info-circle"></i>
            操作日志详情 - {{ selectedLog?.id }}
          </h3>
          <button class="close-btn" @click="closeDetailModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="log-detail-content">
            <div class="detail-section">
              <h4>基本信息</h4>
              <div class="detail-grid">
                <div class="detail-item">
                  <label>日志ID</label>
                  <span>{{ selectedLog?.id }}</span>
                </div>
                <div class="detail-item">
                  <label>操作人员</label>
                  <span>{{ selectedLog?.adminName }} (ID: {{ selectedLog?.adminId }})</span>
                </div>
                <div class="detail-item">
                  <label>操作类型</label>
                  <span class="action-type-badge" :class="getActionTypeClass(selectedLog?.actionType)">
                    <i :class="getActionTypeIcon(selectedLog?.actionType)"></i>
                    {{ getActionTypeText(selectedLog?.actionType) }}
                  </span>
                </div>
                <div class="detail-item">
                  <label>目标类型</label>
                  <span class="target-type-badge" :class="getTargetTypeClass(selectedLog?.targetType)">
                    {{ getTargetTypeText(selectedLog?.targetType) }}
                  </span>
                </div>
                <div class="detail-item">
                  <label>目标ID</label>
                  <span>{{ selectedLog?.targetId || '无' }}</span>
                </div>
                <div class="detail-item">
                  <label>操作时间</label>
                  <span>{{ formatDateTime(selectedLog?.actionTime) }}</span>
                </div>
              </div>
            </div>
            
            <div class="detail-section">
              <h4>操作详情</h4>
              <div class="action-detail-text">{{ selectedLog?.actionDetail }}</div>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="closeDetailModal">关闭</button>
        </div>
      </div>
    </div>

    <!-- 数据对比弹窗 -->
    <div v-if="showCompareModal" class="modal-overlay" @click="closeCompareModal">
      <div class="modal-content compare-modal" @click.stop>
        <div class="modal-header">
          <h3>
            <i class="fas fa-exchange-alt"></i>
            数据变更对比 - {{ selectedLog?.id }}
          </h3>
          <button class="close-btn" @click="closeCompareModal">
            <i class="fas fa-times"></i>
          </button>
        </div>
        <div class="modal-body">
          <div class="compare-content">
            <div v-if="diffRows.length > 0" class="diff-table-wrapper">
              <table class="diff-table">
                <thead>
                  <tr>
                    <th style="width: 40px;">#</th>
                    <th style="width: 200px;">字段名称</th>
                    <th style="width: 100px;">变更类型</th>
                    <th>变更前</th>
                    <th>变更后</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(row, idx) in diffRows" :key="row.path" :class="['diff-row', row.type]">
                    <td>{{ idx + 1 }}</td>
                    <td><code>{{ row.path }}</code></td>
                    <td>
                      <span class="diff-badge" :class="row.type">
                        {{ row.type === 'added' ? '新增' : (row.type === 'removed' ? '删除' : '修改') }}
                      </span>
                    </td>
                    <td><pre class="diff-cell">{{ row.before || '—' }}</pre></td>
                    <td><pre class="diff-cell">{{ row.after || '—' }}</pre></td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div v-else class="no-data-message">
              <i class="fas fa-info-circle"></i>
              <p>没有检测到数据变更</p>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="closeCompareModal">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import adminAxios from '@/utils/adminAxios'
import { ElMessage, ElMessageBox } from 'element-plus'

// 创建高优先级的 ElMessage 包装函数，确保 z-index 最高
// 使用最大 z-index 值 2147483647，确保在所有弹窗之上
const showMessage = {
  success: (message) => ElMessage.success({ message, zIndex: 2147483647 }),
  error: (message) => ElMessage.error({ message, zIndex: 2147483647 }),
  warning: (message) => ElMessage.warning({ message, zIndex: 2147483647 }),
  info: (message) => ElMessage.info({ message, zIndex: 2147483647 })
}

export default {
  name: 'SystemLogs',
  data() {
    return {
      // 日志列表
      systemLogs: [],

      // 统计数据
      totalLogs: 0,
      todayLogs: 0,



      // 管理员列表
      adminList: [],

      // 操作类型统计
      operationStats: {
        CREATE: 0,
        UPDATE: 0,
        DELETE: 0
      },

      // 搜索表单
      searchForm: {
        adminId: '',
        actionType: '',
        targetType: '',
        startTime: '',
        endTime: ''
      },

      // 分页信息
      pagination: {
        current: 1,
        pageSize: 5,
        total: 0
      },

      // 弹窗控制
      showDetailModal: false,
      showCompareModal: false,
      selectedLog: null,
      diffRows: [],

      // 页面状态
      isRefreshing: false,

      // 删除相关
      selectedLogIds: [],
      isDeleting: false
    }
  },

  computed: {
    // 是否全选
    isAllSelected() {
      return this.systemLogs.length > 0 && this.selectedLogIds.length === this.systemLogs.length
    }
  },

  async mounted() {
    // 先加载基础数据
    await this.loadSystemLogs()
    await this.loadAdminList()

    // 再加载统计数据
    await this.loadStatistics()
    await this.loadOperationStats()
  },

  methods: {
    // 加载系统日志列表
    async loadSystemLogs() {
      this.isLoading = true;
      try {
        const params = {
          page: this.pagination.current,
          size: this.pagination.pageSize
        }

        // 添加搜索条件
        if (this.searchForm.adminId) params.adminId = this.searchForm.adminId
        if (this.searchForm.actionType) params.actionType = this.searchForm.actionType
        if (this.searchForm.targetType) params.targetType = this.searchForm.targetType
        if (this.searchForm.startTime) params.startTime = this.searchForm.startTime
        if (this.searchForm.endTime) params.endTime = this.searchForm.endTime

        let url = '/api/admin/system-logs'

        // 根据搜索条件选择不同的接口
        if (this.searchForm.adminId || this.searchForm.actionType || this.searchForm.targetType || this.searchForm.startTime || this.searchForm.endTime) {
          url = '/api/admin/system-logs/search'
        }

        const response = await adminAxios.get(url, {params})

        // 后端返回 Result<PageResult>，adminAxios 拦截器返回 response.data，所以这里拿到的是 Result 对象
        if (response && (response.success || response.code === '200' || response.code === 200)) {
          const pageData = response.data // PageResult 对象
          if (pageData && pageData.list) {
            this.systemLogs = pageData.list || []
            this.pagination.total = pageData.total || 0
            this.pagination.current = pageData.pageNum || 1
            // 保持当前的pageSize，不从后端更新（因为用户可能已经选择了不同的pageSize）
          } else {
            // 兼容处理：如果 data 为空，使用默认值
            this.systemLogs = []
            this.pagination.total = 0
            this.pagination.current = 1
          }
        } else {
          // 如果响应失败，清空数据
          this.systemLogs = []
          this.pagination.total = 0
        }
        // 过滤掉已删除的日志ID（保留仍在列表中的选中项）
        this.selectedLogIds = this.selectedLogIds.filter(id => 
          this.systemLogs.some(log => log.id === id)
        )
      } catch (error) {
        console.error('加载系统日志失败:', error)
        this.$message?.error('加载系统日志失败') || alert('加载系统日志失败')
      } finally {
        this.isLoading = false;
      }
    },

    // 加载统计数据
    async loadStatistics() {
      try {
        // 方法1：使用现有的统计接口
        await this.loadStatisticsFromAPI()

        // 方法2：如果API统计有问题，从全部数据中计算（备用方案）
        // await this.loadStatisticsFromData()
      } catch (error) {
        console.error('加载统计数据失败:', error)
        // 如果API统计失败，尝试从数据中计算
        await this.loadStatisticsFromData()
      }
    },

    // 从API获取统计数据
    async loadStatisticsFromAPI() {
      // 获取今日日志统计
      const today = new Date()
      const startTime = today.toISOString().split('T')[0] + ' 00:00:00'
      const endTime = today.toISOString().split('T')[0] + ' 23:59:59'

      const todayResponse = await adminAxios.get('/api/admin/system-logs/time-range/count', {
        params: {startTime, endTime}
      })

      if (todayResponse && todayResponse.success) {
        this.todayLogs = todayResponse.data || 0
      }

      // 获取总日志数
      const totalResponse = await adminAxios.get('/api/admin/system-logs', {
        params: {page: 1, size: 1}
      })

      if (totalResponse && totalResponse.success) {
        this.totalLogs = totalResponse.data.total || 0
      }
    },

    // 从全部数据中计算统计（备用方案）
    async loadStatisticsFromData() {
      try {
        // 获取所有数据来计算统计
        const allDataResponse = await adminAxios.get('/api/admin/system-logs', {
          params: {page: 1, size: 1000} // 获取大量数据用于统计
        })

        if (allDataResponse && allDataResponse.success) {
          const allLogs = allDataResponse.data.list || []
          this.totalLogs = allDataResponse.data.total || 0

          // 计算今日操作
          const today = new Date().toISOString().split('T')[0]
          this.todayLogs = allLogs.filter(log => {
            const logDate = new Date(log.actionTime).toISOString().split('T')[0]
            return logDate === today
          }).length

          // 计算操作类型统计
          this.operationStats = {
            CREATE: allLogs.filter(log => log.actionType === 'CREATE').length,
            UPDATE: allLogs.filter(log => log.actionType === 'UPDATE').length,
            DELETE: allLogs.filter(log => log.actionType === 'DELETE').length
          }

          console.log('从数据计算的统计结果:')
          console.log('总日志数:', this.totalLogs)
          console.log('今日操作:', this.todayLogs)
          console.log('操作统计:', this.operationStats)
        }
      } catch (error) {
        console.error('从数据计算统计失败:', error)
      }
    },

    // 加载管理员列表
    async loadAdminList() {
      try {
        const response = await adminAxios.get('/api/admin/list')
        console.log('管理员列表API响应:', response)

        if (response && response.success) {
          // adminAxios已经处理了response.data，所以直接使用response
          if (Array.isArray(response.data)) {
            this.adminList = response.data
          } else if (response.data && Array.isArray(response.data.list)) {
            this.adminList = response.data.list
          } else if (response.data && Array.isArray(response.data.content)) {
            this.adminList = response.data.content
          } else {
            this.adminList = []
          }
          console.log('处理后的管理员列表:', this.adminList)
        } else {
          this.adminList = []
        }
      } catch (error) {
        console.error('加载管理员列表失败:', error)
        // 如果接口不存在，设置默认值
        this.adminList = []
      }
    },

    // 加载操作类型统计
    async loadOperationStats() {
      try {
        // 优先使用API统计
        const actionTypes = ['CREATE', 'UPDATE', 'DELETE']
        const promises = actionTypes.map(type =>
            adminAxios.get(`/api/admin/system-logs/action-type/${type}/count`)
        )

        const responses = await Promise.all(promises)
        console.log('操作统计API响应:', responses)

        actionTypes.forEach((type, index) => {
          // adminAxios已经处理了response.data，所以直接使用responses[index].data
          this.operationStats[type] = responses[index]?.data || 0
          console.log(`${type} 操作统计:`, responses[index]?.data)
        })

        console.log('最终操作统计:', this.operationStats)

        // 如果所有统计都是0，可能是API问题，使用备用方案
        const totalStats = Object.values(this.operationStats).reduce((sum, count) => sum + count, 0)
        if (totalStats === 0 && this.systemLogs.length > 0) {
          console.log('API统计结果为0，使用当前数据计算')
          this.calculateStatsFromCurrentData()
        }
      } catch (error) {
        console.error('加载操作统计失败:', error)
        // API失败时，从当前数据计算
        this.calculateStatsFromCurrentData()
      }
    },

    // 从当前数据计算统计
    calculateStatsFromCurrentData() {
      this.operationStats = {
        CREATE: this.systemLogs.filter(log => log.actionType === 'CREATE').length,
        UPDATE: this.systemLogs.filter(log => log.actionType === 'UPDATE').length,
        DELETE: this.systemLogs.filter(log => log.actionType === 'DELETE').length
      }
      console.log('从当前数据计算的操作统计:', this.operationStats)
    },



    // 搜索日志
    async searchLogs() {
      this.pagination.current = 1
      await this.loadSystemLogs()
    },

    // 重置搜索
    async resetSearch() {
      this.searchForm = {
        adminId: '',
        actionType: '',
        targetType: '',
        startTime: '',
        endTime: ''
      }
      this.pagination.current = 1
      await this.loadSystemLogs()
    },

    // 刷新数据
    async refreshData() {
      this.isRefreshing = true
      try {
        await Promise.all([
          this.loadSystemLogs(),
          this.loadStatistics(),
          this.loadOperationStats()
        ])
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
      const maxPage = Math.max(1, Math.ceil(this.pagination.total / this.pagination.pageSize) || 1);
      if (page < 1 || page > maxPage || page === this.pagination.current) {
        return;
      }

      this.pagination.current = page;

      setTimeout(async () => {
        await this.loadSystemLogs();
      }, 150);
    },

    handlePageSizeChange(event) {
      const newSize = Number(event.target.value);
      if (!newSize || newSize === this.pagination.pageSize) return;

      this.pagination.pageSize = newSize;
      this.pagination.current = 1;

      setTimeout(async () => {
        await this.loadSystemLogs();
      }, 150);
    },

    getPageNumbers() {
      const current = this.pagination.current;
      const totalPages = Math.max(1, Math.ceil(this.pagination.total / this.pagination.pageSize) || 1);
      const pages = [];

      if (totalPages <= 5) {
        for (let i = 1; i <= totalPages; i++) {
          pages.push(i);
        }
      } else {
        if (current <= 3) {
          for (let i = 1; i <= 4; i++) {
            pages.push(i);
          }
          pages.push('...');
          pages.push(totalPages);
        } else if (current >= totalPages - 2) {
          pages.push(1);
          pages.push('...');
          for (let i = totalPages - 3; i <= totalPages; i++) {
            pages.push(i);
          }
        } else {
          pages.push(1);
          pages.push('...');
          for (let i = current - 1; i <= current + 1; i++) {
            pages.push(i);
          }
          pages.push('...');
          pages.push(totalPages);
        }
      }
      return pages;
    },

    // 导出日志
    exportLogs() {
      // 这里可以实现日志导出功能
      this.$message?.info('导出功能开发中...') || alert('导出功能开发中...')
    },

    // 查看日志详情
    viewLogDetail(log) {
      this.selectedLog = log
      this.showDetailModal = true
      document.body.style.overflow = 'hidden'

      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay')
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal)
        }
      })
    },

    // 数据对比
    compareData(log) {
      this.selectedLog = log
      this.diffRows = this.buildDiffRows(log?.beforeData, log?.afterData)
      this.showCompareModal = true
      document.body.style.overflow = 'hidden'

      // 将弹窗移动到body顶层
      this.$nextTick(() => {
        const modal = document.querySelector('.modal-overlay')
        if (modal && modal.parentNode !== document.body) {
          document.body.appendChild(modal)
        }
      })
    },

    // 关闭详情弹窗
    closeDetailModal() {
      this.showDetailModal = false
      document.body.style.overflow = ''
    },

    // 关闭对比弹窗
    closeCompareModal() {
      this.showCompareModal = false
      document.body.style.overflow = ''
    },

    // 获取操作类型样式类
    getActionTypeClass(actionType) {
      switch (actionType) {
        case 'CREATE':
          return 'action-create'
        case 'UPDATE':
          return 'action-update'
        case 'DELETE':
          return 'action-delete'
        case 'AUDIT':
          return 'action-audit'
        case 'QUERY':
          return 'action-query'
        default:
          return 'action-unknown'
      }
    },

    // 获取操作类型图标
    getActionTypeIcon(actionType) {
      switch (actionType) {
        case 'CREATE':
          return 'fas fa-plus'
        case 'UPDATE':
          return 'fas fa-edit'
        case 'DELETE':
          return 'fas fa-trash'
        case 'AUDIT':
          return 'fas fa-check-double'
        case 'QUERY':
          return 'fas fa-search'
        default:
          return 'fas fa-question'
      }
    },

    // 获取操作类型文本
    getActionTypeText(actionType) {
      switch (actionType) {
        case 'CREATE':
          return '创建'
        case 'UPDATE':
          return '更新'
        case 'DELETE':
          return '删除'
        case 'AUDIT':
          return '审核'
        case 'QUERY':
          return '查询'
        default:
          return '未知'
      }
    },

    // 获取目标类型样式类
    getTargetTypeClass(targetType) {
      switch (targetType) {
        case 'USER':
          return 'target-user'
        case 'USER_HEALTH':
          return 'target-user-health'
        case 'AI_CONFIG':
          return 'target-ai-config'
        case 'HOT_QUESTION':
          return 'target-hot-question'
        case 'ARTICLE':
          return 'target-article'
        case 'TAG':
          return 'target-tag'
        case 'COMMENT':
          return 'target-comment'
        case 'HEALTH_SCIENCE_CARD':
          return 'target-health-card'
        case 'HEALTH_SCIENCE_VIDEO':
          return 'target-health-video'
        case 'FEEDBACK':
          return 'target-feedback'
        case 'ADMIN':
          return 'target-admin'
        default:
          return 'target-unknown'
      }
    },

    // 获取目标类型文本
    getTargetTypeText(targetType) {
      switch (targetType) {
        case 'USER':
          return '用户管理'
        case 'USER_HEALTH':
          return '用户健康管理'
        case 'AI_CONFIG':
          return 'AI配置'
        case 'AI_SERVICE_CONFIG':
          return 'AI服务配置'
        case 'HOT_QUESTION':
          return '热门问答'
        case 'ARTICLE':
          return '文章管理'
        case 'TAG':
          return '文章标签'
        case 'COMMENT':
          return '评论/审核'
        case 'HEALTH_SCIENCE_CARD':
          return '健康科普卡片'
        case 'HEALTH_SCIENCE_VIDEO':
          return '健康科普视频'
        case 'FEEDBACK':
          return '用户反馈'
        case 'ADMIN':
          return '管理员管理'
        case 'MESSAGE':
          return '消息'
        case 'MESSAGE_CONFIG':
          return '消息配置'
        case 'NOTIFICATION':
          return '系统通知'
        default:
          return '未知'
      }
    },

    // 审核结果解析
    getAuditResultClass(log) {
      const text = this.getAuditResultText(log)
      if (text.includes('通过')) return 'audit-pass'
      if (text.includes('拒绝') || text.includes('失败')) return 'audit-reject'
      return 'audit-neutral'
    },
    getAuditResultText(log) {
      if (log.actionType !== 'AUDIT') return '—'
      const detail = (log?.actionDetail || '').toUpperCase()
      if (detail.includes('APPROVED') || detail.includes('通过')) return '通过'
      if (detail.includes('REJECTED') || detail.includes('拒绝')) return '拒绝'
      if (detail.includes('FAILED') || detail.includes('失败')) return '失败'
      return '—'
    },



    // 格式化JSON数据
    formatJsonData(data) {
      if (!data) return ''
      try {
        if (typeof data === 'string') {
          return JSON.stringify(JSON.parse(data), null, 2)
        }
        return JSON.stringify(data, null, 2)
      } catch (error) {
        return data.toString()
      }
    },

    // 安全解析JSON
    parseJsonSafe(data) {
      if (!data) return null
      if (typeof data === 'object') return data
      try { return JSON.parse(data) } catch { return null }
    },

    // 生成差异行
    buildDiffRows(beforeData, afterData) {
      const before = this.parseJsonSafe(beforeData)
      const after = this.parseJsonSafe(afterData)
      const rows = []
      const visit = (path, a, b) => {
        const isObjA = a && typeof a === 'object'
        const isObjB = b && typeof b === 'object'
        if (!isObjA && !isObjB) {
          if (a === b) return
          rows.push({ path: path || '(root)', type: a === undefined ? 'added' : (b === undefined ? 'removed' : 'changed'), before: this.pretty(a), after: this.pretty(b) })
          return
        }
        const keys = new Set([...(isObjA ? Object.keys(a) : []), ...(isObjB ? Object.keys(b) : [])])
        keys.forEach(k => visit(path ? `${path}.${k}` : k, isObjA ? a[k] : undefined, isObjB ? b[k] : undefined))
      }
      visit('', before, after)
      return rows
    },

    pretty(val) {
      if (val === undefined) return ''
      if (val === null) return 'null'
      if (typeof val === 'object') { try { return JSON.stringify(val) } catch { return '[Object]' } }
      return String(val)
    },

    // 格式化时间
    formatDateTime(dateTime) {
      if (!dateTime) return ''
      const date = new Date(dateTime)
      return date.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      })
    },

    // 全选/取消全选
    toggleSelectAll() {
      if (this.isAllSelected) {
        this.selectedLogIds = []
      } else {
        this.selectedLogIds = this.systemLogs.map(log => log.id)
      }
    },

    // 删除单个日志
    async deleteLog(log) {
      try {
        await ElMessageBox.confirm(
          `确定要删除日志 ${log.id} 吗？此操作不可恢复。`,
          '确认删除',
          {
            confirmButtonText: '确定删除',
            cancelButtonText: '取消',
            type: 'warning',
            customClass: 'delete-confirm-dialog'
          }
        )

        this.isDeleting = true
        const response = await adminAxios.delete(`/api/admin/system-logs/${log.id}`)
        
        if (response && response.success) {
          showMessage.success('删除日志成功')
          // 从选中列表中移除
          this.selectedLogIds = this.selectedLogIds.filter(id => id !== log.id)
          // 重新加载日志列表
          await this.loadSystemLogs()
          // 重新加载统计数据
          await this.loadStatistics()
          await this.loadOperationStats()
        } else {
          showMessage.error(response?.message || '删除日志失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除日志失败:', error)
          showMessage.error('删除日志失败: ' + (error.response?.data?.message || error.message))
        }
      } finally {
        this.isDeleting = false
      }
    },

    // 批量删除日志
    async batchDeleteLogs() {
      if (this.selectedLogIds.length === 0) {
        showMessage.warning('请选择要删除的日志')
        return
      }

      try {
        await ElMessageBox.confirm(
          `确定要删除选中的 ${this.selectedLogIds.length} 条日志吗？此操作不可恢复。`,
          '确认批量删除',
          {
            confirmButtonText: '确定删除',
            cancelButtonText: '取消',
            type: 'warning',
            customClass: 'delete-confirm-dialog'
          }
        )

        this.isDeleting = true
        const response = await adminAxios.delete('/api/admin/system-logs/batch', {
          data: this.selectedLogIds
        })
        
        if (response && response.success) {
          showMessage.success(`成功删除 ${this.selectedLogIds.length} 条日志`)
          // 清空选中列表
          this.selectedLogIds = []
          // 重新加载日志列表
          await this.loadSystemLogs()
          // 重新加载统计数据
          await this.loadStatistics()
          await this.loadOperationStats()
        } else {
          showMessage.error(response?.message || '批量删除日志失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('批量删除日志失败:', error)
          showMessage.error('批量删除日志失败: ' + (error.response?.data?.message || error.message))
        }
      } finally {
        this.isDeleting = false
      }
    }
  }
}
</script>

<style scoped>
/* 主容器 */
.system-logs-container {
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

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.refresh-btn, .export-btn {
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
  color: white;
  border: 2px solid transparent;
}

.refresh-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
}

.export-btn {
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
}

.refresh-btn::before, .export-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.6s ease;
}

.refresh-btn:hover:not(:disabled), .export-btn:hover {
  transform: translateY(-3px) scale(1.05);
  box-shadow: 0 12px 30px rgba(59, 130, 246, 0.5);
}

.refresh-btn:hover::before, .export-btn:hover::before {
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
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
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
  gap: 6px;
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
  background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
}

.stat-icon.today-logs {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
}

.stat-icon.admin-count {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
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

/* 搜索区域 */
.search-section {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.search-content {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.search-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 12px;
  align-items: end;
}

.search-group {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 160px;
}

.search-group label {
  font-weight: 500;
  color: #374151;
  font-size: 13px;
}

.search-select, .search-input {
  padding: 8px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  font-size: 13px;
  transition: all 0.2s ease;
  background: white;
  height: 36px;
}

.search-select:focus, .search-input:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.1);
}

.search-actions {
  display: flex;
  gap: 8px;
  align-items: end;
  grid-column: span 2;
  justify-content: flex-end;
}

.search-btn, .reset-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 6px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  height: 36px;
  min-width: 80px;
  justify-content: center;
}

.search-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  color: white;
}

.reset-btn {
  background: linear-gradient(135deg, #6b7280 0%, #4b5563 100%);
  color: white;
}

.search-btn:hover, .reset-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

/* 操作统计区域 */
.operation-stats-section {
  background: white;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  border: 1px solid #e2e8f0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  border-radius: 8px;
  transition: all 0.2s ease;
}

.stat-item.create {
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  border: 1px solid #bbf7d0;
}

.stat-item.update {
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border: 1px solid #93c5fd;
}

.stat-item.delete {
  background: linear-gradient(135deg, #fef2f2 0%, #fecaca 100%);
  border: 1px solid #fca5a5;
}

.stat-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: white;
}

.stat-item.create .stat-icon {
  background: linear-gradient(135deg, #16a34a 0%, #22c55e 100%);
}

.stat-item.update .stat-icon {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
}

.stat-item.delete .stat-icon {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
}

.stat-info {
  flex: 1;
}

.stat-count {
  font-size: 20px;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 2px;
}

.stat-label {
  font-size: 13px;
  color: #6b7280;
  font-weight: 500;
}

/* 日志表格区域 */
.logs-table-section {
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
  flex-wrap: wrap;
  gap: 12px;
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
  align-items: center;
  flex-wrap: wrap;
}

.selected-count {
  color: #3b82f6;
  font-weight: 600;
  padding: 4px 12px;
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  border-radius: 8px;
  border: 1px solid #93c5fd;
}

.table-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.batch-delete-btn {
  padding: 10px 20px;
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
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

.batch-delete-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(239, 68, 68, 0.4);
}

.batch-delete-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.table-container {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  border: 2px solid #e2e8f0;
}

.logs-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.logs-table thead {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
}

.logs-table th {
  padding: 12px 8px;
  text-align: left;
  font-weight: 600;
  color: #374151;
  font-size: 13px;
  border-bottom: 2px solid #e2e8f0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.logs-table tbody tr {
  transition: all 0.3s ease;
  border-bottom: 1px solid #f3f4f6;
}

.logs-table tbody tr:hover {
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
}

.logs-table td {
  padding: 10px 8px;
  vertical-align: middle;
  overflow: hidden;
}

/* 表格单元格样式 */
.log-id {
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-weight: 600;
  color: #6366f1;
  font-size: 13px;
}

.admin-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.admin-name {
  font-weight: 600;
  color: #1f2937;
  font-size: 13px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.admin-id {
  color: #6b7280;
  font-size: 10px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  white-space: nowrap;
}

/* 操作类型徽章 */
.action-type-cell {
  white-space: nowrap;
}

.action-type-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
}

.action-type-badge.action-create {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  color: #16a34a;
}

.action-type-badge.action-update {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #1e40af;
}

.action-type-badge.action-delete {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #dc2626;
}

.action-type-badge.action-audit {
  background: linear-gradient(135deg, #e0f2fe 0%, #bae6fd 100%);
  color: #0369a1;
}

.action-type-badge.action-query {
  background: linear-gradient(135deg, #f3e8ff 0%, #e9d5ff 100%);
  color: #7c3aed;
}

.action-type-badge.action-unknown {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #6b7280;
}

/* 目标类型徽章 */
.target-type-cell {
  white-space: nowrap;
}

.target-type-badge {
  display: inline-flex;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
}

.target-type-badge.target-user {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #d97706;
}

.target-type-badge.target-ai-config {
  background: linear-gradient(135deg, #e0f2fe 0%, #b3e5fc 100%);
  color: #0277bd;
}

.target-type-badge.target-hot-question {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #dc2626;
}

.target-type-badge.target-article {
  background: linear-gradient(135deg, #f3e8ff 0%, #e9d5ff 100%);
  color: #7c3aed;
}

.target-type-badge.target-admin {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  color: #16a34a;
}

.target-type-badge.target-user-health {
  background: linear-gradient(135deg, #cffafe 0%, #a5f3fc 100%);
  color: #0e7490;
}

.target-type-badge.target-tag {
  background: linear-gradient(135deg, #ede9fe 0%, #ddd6fe 100%);
  color: #5b21b6;
}

.target-type-badge.target-comment {
  background: linear-gradient(135deg, #e0f2fe 0%, #b3e5fc 100%);
  color: #0277bd;
}

.target-type-badge.target-health-card {
  background: linear-gradient(135deg, #ecfccb 0%, #d9f99d 100%);
  color: #3f6212;
}

.target-type-badge.target-health-video {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #b91c1c;
}

.target-type-badge.target-feedback {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  color: #b45309;
}

.target-type-badge.target-unknown {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #6b7280;
}

/* 审核结果徽章 - 与徽章体系统一 */
.audit-result-cell {
  white-space: nowrap;
  text-align: center;
}

.audit-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
}

.audit-badge.audit-pass {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  color: #16a34a;
}

.audit-badge.audit-reject {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #dc2626;
}

.audit-badge.audit-neutral,
.audit-badge.none {
  background: linear-gradient(135deg, #f3f4f6 0%, #e5e7eb 100%);
  color: #6b7280;
}

/* 操作详情 */
.detail-cell {
  min-width: 200px;
  max-width: 100%;
}

.action-detail {
  display: flex;
  flex-direction: column;
  gap: 4px;
  min-width: 0;
}

.detail-text {
  color: #374151;
  font-size: 12px;
  line-height: 1.4;
  word-break: break-word;
  overflow-wrap: break-word;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.target-id {
  color: #6b7280;
  font-size: 10px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.action-time {
  color: #6b7280;
  font-size: 11px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  white-space: nowrap;
}

/* 复选框样式 */
.checkbox-cell {
  text-align: center;
  padding: 12px 8px !important;
}

.select-checkbox {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: #3b82f6;
}

.select-checkbox:hover {
  transform: scale(1.1);
}

/* 操作按钮 */
.operation-buttons {
  display: flex;
  gap: 4px;
  justify-content: center;
  flex-wrap: wrap;
}

.operation-btn {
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

.operation-btn.detail {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
  color: white;
}

.operation-btn.compare {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
}

.operation-btn.delete {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
}

.operation-btn:hover:not(:disabled) {
  transform: scale(1.1);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

.operation-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

/* 无数据显示 */
.no-data-row {
  background: #fafafa;
}

.no-data-cell {
  padding: 60px 20px !important;
  text-align: center;
  border: none !important;
}

.no-data-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}

.no-data-icon {
  font-size: 48px;
  color: #d1d5db;
  margin-bottom: 8px;
}

.no-data-text {
  font-size: 16px;
  font-weight: 500;
  color: #6b7280;
}

.no-data-hint {
  font-size: 14px;
  color: #9ca3af;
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

/* 弹窗样式 - 参考现有页面，确保最顶层显示 */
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
  max-width: 800px;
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

.compare-modal {
  max-width: 1200px;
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

/* 日志详情样式 */
.log-detail-content {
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

.detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.detail-item label {
  font-weight: 600;
  color: #6b7280;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.detail-item span {
  color: #1f2937;
  font-weight: 500;
}

.action-detail-text {
  color: #374151;
  line-height: 1.6;
  font-size: 15px;
  padding: 16px;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.data-comparison {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.diff-table-wrapper {
  margin-bottom: 12px;
}

.diff-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
  border: 1px solid #e5e7eb;
}

.diff-table thead th {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  padding: 8px;
  font-size: 12px;
  color: #374151;
  border-bottom: 1px solid #e5e7eb;
}

.diff-table td {
  padding: 6px 8px;
  border-bottom: 1px solid #f3f4f6;
  vertical-align: top;
  font-size: 12px;
}

.diff-row.added {
  background: linear-gradient(135deg, #ecfccb 0%, #d9f99d 100%);
}
.diff-row.removed {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
}
.diff-row.changed {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
}

.diff-badge {
  display: inline-flex;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 700;
  font-size: 11px;
}
.diff-badge.added { color: #3f6212; }
.diff-badge.removed { color: #b91c1c; }
.diff-badge.changed { color: #b45309; }

.diff-cell {
  white-space: pre-wrap;
  word-break: break-all;
}

.data-before h5, .data-after h5 {
  font-size: 14px;
  font-weight: 600;
  margin: 0 0 12px 0;
  padding: 8px 12px;
  border-radius: 6px;
}

.data-before h5 {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  color: #dc2626;
}

.data-after h5 {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  color: #16a34a;
}

.data-content {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 16px;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 12px;
  line-height: 1.5;
  color: #374151;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 300px;
  overflow-y: auto;
}

/* 数据对比样式 */
.compare-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-height: 300px;
}

.compare-content .diff-table-wrapper {
  overflow-x: auto;
}

.compare-content .diff-table {
  width: 100%;
  min-width: 700px;
}

.no-data-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #9ca3af;
  gap: 12px;
}

.no-data-message i {
  font-size: 48px;
  color: #d1d5db;
}

.no-data-message p {
  font-size: 16px;
  margin: 0;
  font-style: italic;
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

/* 响应式设计 */
@media (max-width: 1024px) {
  .system-logs-container {
    padding: 16px;
  }

  .stats-grid {
    grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  }

  .operation-stats-grid {
    grid-template-columns: 1fr;
  }

  .search-row {
    flex-direction: column;
    align-items: stretch;
  }

  .search-group {
    min-width: auto;
  }

  .search-actions {
    align-self: center;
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

  .compare-content .diff-table {
    min-width: 100%;
    font-size: 11px;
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

  .operation-buttons {
    flex-direction: column;
    gap: 2px;
  }

  .operation-btn {
    width: 100%;
    height: 24px;
    font-size: 10px;
  }

  .detail-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .system-logs-container {
    padding: 12px;
  }

  .header-content {
    padding: 20px;
  }

  .logs-table-section {
    padding: 16px;
  }

  .operation-stat-card {
    flex-direction: column;
    text-align: center;
    gap: 12px;
  }

  .operation-percentage {
    align-items: center;
  }
}
</style>

<style>
/* 删除确认对话框样式 */
.delete-confirm-dialog {
  border-radius: 16px;
}

.delete-confirm-dialog .el-message-box__header {
  background: linear-gradient(135deg, #fee2e2 0%, #fecaca 100%);
  padding: 20px;
  border-radius: 16px 16px 0 0;
}

.delete-confirm-dialog .el-message-box__title {
  color: #dc2626;
  font-weight: 700;
  font-size: 18px;
}

.delete-confirm-dialog .el-message-box__message {
  padding: 20px;
  color: #374151;
  font-size: 15px;
  line-height: 1.6;
}

.delete-confirm-dialog .el-message-box__btns {
  padding: 16px 20px;
  border-top: 1px solid #e5e7eb;
}

.delete-confirm-dialog .el-button--primary {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  border: none;
  border-radius: 8px;
  font-weight: 600;
  padding: 10px 20px;
}

.delete-confirm-dialog .el-button--primary:hover {
  opacity: 0.9;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.4);
}

.delete-confirm-dialog .el-button {
  border-radius: 8px;
  font-weight: 500;
  padding: 10px 20px;
}
</style>
