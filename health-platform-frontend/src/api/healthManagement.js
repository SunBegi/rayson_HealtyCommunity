import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getBackendBaseURL } from '@/utils/apiBase'

// 创建健康管理专用axios实例
const healthManagementBaseURL = getBackendBaseURL();
const healthApi = axios.create({
  baseURL: healthManagementBaseURL || '', // 确保是空字符串而不是undefined
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器 - 自动携带Token
healthApi.interceptors.request.use(
  config => {
    const token = sessionStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器 - 统一处理响应
healthApi.interceptors.response.use(
  response => {
    const res = response.data
    // 检查后端返回的Result结构
    if (res.success !== undefined) {
      return res // 直接返回Result结构
    }
    return response // 返回完整响应
  },
  error => {
    console.error('健康管理API错误:', error)
    const message = error.response?.data?.message || error.message || '请求失败'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

/**
 * 健康管理相关API
 */
export const healthManagementApi = {
  /**
   * 获取用户健康档案
   */
  getHealthProfile() {
    return healthApi.get('/api/health-management/profile')
  },

  /**
   * 更新用户健康档案
   */
  updateHealthProfile(data) {
    return healthApi.put('/api/health-management/profile', data)
  },

  /**
   * 获取用户健康评分
   */
  getHealthScore() {
    return healthApi.get('/api/health-management/score')
  },

  /**
   * 计算健康评分
   */
  calculateHealthScore() {
    return healthApi.post('/api/health-management/score/calculate')
  },

  /**
   * 保存扩展健康数据
   */
  saveExtendedHealthData(data) {
    return healthApi.post('/api/health-management/data/extended', data)
  },

  /**
   * 获取健康数据趋势
   */
  getHealthDataTrend(days = 30) {
    return healthApi.get('/api/health-management/data/trend', {
      params: { days }
    })
  },

  /**
   * 获取健康概览
   */
  getHealthOverview() {
    return healthApi.get('/api/health-management/overview')
  },

  /**
   * 获取健康记录列表
   */
  getHealthRecords(userId, startDate, endDate) {
    // 使用健康管理API获取包含扩展数据的记录
    return healthApi.get('/api/health-management/data/trend', {
      params: { days: 30 } // 获取最近30天的数据
    })
  },

  /**
   * 获取最近7天的健康记录
   */
  getRecentHealthRecords(userId) {
    const endDate = new Date().toISOString().split('T')[0]
    const startDate = new Date(Date.now() - 7 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]
    return healthApi.get('/api/health/data', {
      params: { userId, startDate, endDate }
    })
  }
}
