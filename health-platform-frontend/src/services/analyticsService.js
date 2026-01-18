import axios from 'axios'
import { getBackendBaseURL } from '@/utils/apiBase'

// 创建axios实例
// 注意：baseURL 使用相对路径，由 apiBase.js 统一管理
// 在开发环境中，baseURL应该是空字符串，让Vite代理处理/api路径
// 在生产环境中，baseURL也应该是空字符串，让Nginx代理处理/api路径
const getAnalyticsBaseURL = () => {
  const backendBaseURL = getBackendBaseURL();
  // 在开发环境和生产环境中都返回空字符串，让代理层处理路径
  if (backendBaseURL && (backendBaseURL.includes('localhost') || backendBaseURL.includes('127.0.0.1'))) {
    // 开发环境：返回空字符串，让 Vite 代理处理 /api 路径
    return '';
  }
  // 生产环境：返回空字符串，让 Nginx 代理处理
  return '';
};

const apiClient = axios.create({
  baseURL: getAnalyticsBaseURL(),
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器 - 添加认证token
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('adminToken') || sessionStorage.getItem('adminToken')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器 - 统一错误处理
apiClient.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    console.error('API请求错误:', error)
    if (error.response?.status === 401) {
      // token过期，跳转到登录页
      localStorage.removeItem('adminToken')
      sessionStorage.removeItem('adminToken')
      window.location.href = '/admin/login'
    }
    return Promise.reject(error)
  }
)

/**
 * 数据分析服务类
 */
class AnalyticsService {
  
  /**
   * 获取平台概览统计
   * @param {string} period - 时间周期 (today, week, month, quarter, year)
   * @returns {Promise} 平台统计数据
   */
  async getPlatformOverview(period = 'month') {
    try {
      const response = await apiClient.get('/api/admin/analytics/overview', {
        params: { period }
      })
      return response
    } catch (error) {
      console.error('获取平台概览失败:', error)
      throw error
    }
  }

  /**
   * 获取用户行为分析数据
   * @param {string} type - 分析类型 (activity, retention, engagement)
   * @param {string} period - 时间周期
   * @returns {Promise} 用户行为数据
   */
  async getUserBehaviorAnalysis(type = 'activity', period = 'month') {
    try {
      const response = await apiClient.get('/api/admin/analytics/user-behavior', {
        params: { type, period }
      })
      return response
    } catch (error) {
      console.error('获取用户行为分析失败:', error)
      throw error
    }
  }

  /**
   * 获取内容效果分析
   * @param {string} period - 时间周期
   * @returns {Promise} 内容分析数据
   */
  async getContentAnalysis(period = 'month') {
    try {
      const response = await apiClient.get('/api/admin/analytics/content', {
        params: { period }
      })
      return response
    } catch (error) {
      console.error('获取内容分析失败:', error)
      throw error
    }
  }

  /**
   * 获取健康数据洞察
   * @param {string} period - 时间周期
   * @returns {Promise} 健康数据洞察
   */
  async getHealthInsights(period = 'month') {
    try {
      const response = await apiClient.get('/api/admin/analytics/health-insights', {
        params: { period }
      })
      return response
    } catch (error) {
      console.error('获取健康数据洞察失败:', error)
      throw error
    }
  }

  /**
   * 获取AI智能分析报告
   * @returns {Promise} AI分析报告
   */
  async getAIAnalysisReport() {
    try {
      const response = await apiClient.get('/api/admin/analytics/ai-insights')
      return response
    } catch (error) {
      console.error('获取AI分析报告失败:', error)
      throw error
    }
  }

  /**
   * 获取趋势预测数据
   * @param {string} type - 预测类型 (user_growth, content_engagement, health_trends)
   * @returns {Promise} 预测数据
   */
  async getTrendPredictions(type = 'all') {
    try {
      const response = await apiClient.get('/api/admin/analytics/predictions', {
        params: { type }
      })
      return response
    } catch (error) {
      console.error('获取趋势预测失败:', error)
      throw error
    }
  }

  /**
   * 获取实时统计数据
   * @returns {Promise} 实时数据
   */
  async getRealTimeStats() {
    try {
      const response = await apiClient.get('/api/admin/analytics/realtime')
      return response
    } catch (error) {
      console.error('获取实时统计失败:', error)
      throw error
    }
  }

  /**
   * 采纳AI建议
   * @param {number} insightId - 建议ID
   * @param {string} action - 操作类型
   * @returns {Promise} 操作结果
   */
  async implementAISuggestion(insightId, action = 'accept') {
    try {
      const response = await apiClient.post('/api/admin/analytics/ai-insights/implement', {
        insightId,
        action
      })
      return response
    } catch (error) {
      console.error('采纳AI建议失败:', error)
      throw error
    }
  }

  /**
   * 生成分析报告
   * @param {Object} options - 报告选项
   * @returns {Promise} 报告数据
   */
  async generateReport(options = {}) {
    try {
      const response = await apiClient.post('/api/admin/analytics/generate-report', options)
      return response
    } catch (error) {
      console.error('生成报告失败:', error)
      throw error
    }
  }

  /**
   * 获取用户统计数据（从现有API）
   * @returns {Promise} 用户统计
   */
  async getUserStatistics() {
    try {
      const response = await apiClient.get('/api/admin/users/statistics')
      return response
    } catch (error) {
      console.error('获取用户统计失败:', error)
      throw error
    }
  }

  /**
   * 获取健康科普统计（从现有API）
   * @returns {Promise} 健康科普统计
   */
  async getHealthScienceStatistics() {
    try {
      const response = await apiClient.get('/api/admin/health-science/statistics')
      return response
    } catch (error) {
      console.error('获取健康科普统计失败:', error)
      throw error
    }
  }

  /**
   * 获取AI问答统计（从现有API）
   * @returns {Promise} AI问答统计
   */
  async getAIChatStatistics() {
    try {
      const response = await apiClient.get('/api/admin/ai-chat/statistics')
      return response
    } catch (error) {
      console.error('获取AI问答统计失败:', error)
      throw error
    }
  }

  /**
   * 获取审核统计（从现有API）
   * @returns {Promise} 审核统计
   */
  async getAuditStatistics() {
    try {
      const response = await apiClient.get('/api/admin/audit/statistics')
      return response
    } catch (error) {
      console.error('获取审核统计失败:', error)
      throw error
    }
  }

  /**
   * 模拟数据生成器（用于开发测试）
   */
  generateMockData(period = 'month') {
    const multiplier = period === 'today' ? 0.1 : 
                     period === 'week' ? 0.3 :
                     period === 'month' ? 1 :
                     period === 'quarter' ? 3 : 12

    return {
      overview: {
        totalUsers: Math.floor(12580 * multiplier),
        totalArticles: Math.floor(3420 * multiplier),
        userEngagement: 78.5,
        healthScore: 85.2,
        trends: {
          users: 15.2,
          articles: 8.7,
          engagement: -2.1,
          health: 12.3
        }
      },
      userBehavior: {
        newUsers: [120, 132, 101, 134, 90, 230, 210],
        activeUsers: [220, 182, 191, 234, 290, 330, 310],
        retentionUsers: [150, 232, 201, 154, 190, 330, 410]
      },
      contentMetrics: {
        hotArticles: 156,
        avgReadTime: 4.2,
        engagementRate: 23.8,
        categoryDistribution: [
          { name: '健康科普', value: 35 },
          { name: '疾病预防', value: 28 },
          { name: '营养指导', value: 22 },
          { name: '运动健身', value: 15 }
        ]
      },
      healthInsights: {
        overallScore: 85,
        trends: [
          { label: '用户满意度', percentage: 88, value: '4.4/5.0' },
          { label: '内容质量', percentage: 92, value: '优秀' },
          { label: '系统稳定性', percentage: 96, value: '99.8%' },
          { label: '响应速度', percentage: 85, value: '1.2s' }
        ]
      }
    }
  }
}

// 导出单例实例
export default new AnalyticsService()
