import axios from 'axios'
import { getApiBaseURL } from '@/utils/apiBase'

// 创建帮助中心API实例
const helpBaseURL = getApiBaseURL();
const helpApi = axios.create({
  baseURL: `${helpBaseURL}/help`,
  timeout: 10000
})

// 请求拦截器
helpApi.interceptors.request.use(
  config => {
    // 添加认证token（如果需要）
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
helpApi.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    console.error('帮助中心API请求失败:', error)
    return Promise.reject(error)
  }
)

/**
 * 帮助中心API接口
 */
export const helpCenterApi = {
  // ==================== 分类相关 ====================
  
  /**
   * 获取帮助分类列表
   */
  getCategories() {
    return helpApi.get('/categories')
  },

  // ==================== 文章相关 ====================
  
  /**
   * 获取文章列表
   * @param {Object} params - 查询参数
   * @param {number} params.categoryId - 分类ID（可选）
   * @param {number} params.page - 页码
   * @param {number} params.size - 每页大小
   */
  getArticles(params = {}) {
    return helpApi.get('/articles', { params })
  },

  /**
   * 搜索文章
   * @param {Object} params - 搜索参数
   * @param {string} params.keyword - 搜索关键词
   * @param {number} params.page - 页码
   * @param {number} params.size - 每页大小
   */
  searchArticles(params) {
    return helpApi.get('/articles/search', { params })
  },

  /**
   * 获取文章详情
   * @param {number} id - 文章ID
   */
  getArticleById(id) {
    return helpApi.get(`/articles/${id}`)
  },

  /**
   * 获取热门文章
   * @param {number} limit - 返回数量
   */
  getPopularArticles(limit = 5) {
    return helpApi.get('/articles/popular', { params: { limit } })
  },

  /**
   * 获取最新文章
   * @param {number} limit - 返回数量
   */
  getLatestArticles(limit = 5) {
    return helpApi.get('/articles/latest', { params: { limit } })
  },

  /**
   * 获取置顶文章
   */
  getPinnedArticles() {
    return helpApi.get('/articles/pinned')
  },

  /**
   * 标记文章为有帮助
   * @param {number} id - 文章ID
   */
  markArticleHelpful(id) {
    return helpApi.post(`/articles/${id}/helpful`)
  },

  // ==================== 反馈相关 ====================
  
  /**
   * 提交用户反馈
   * @param {Object} feedback - 反馈数据
   */
  submitFeedback(feedback) {
    return helpApi.post('/feedback', feedback)
  },

  /**
   * 获取用户反馈列表
   * @param {Object} params - 查询参数
   * @param {number} params.userId - 用户ID
   * @param {number} params.page - 页码
   * @param {number} params.size - 每页大小
   */
  getUserFeedback(params) {
    return helpApi.get('/feedback', { params })
  },

  /**
   * 获取反馈类型列表
   */
  getFeedbackTypes() {
    return helpApi.get('/feedback/types')
  }
}

export default helpCenterApi
