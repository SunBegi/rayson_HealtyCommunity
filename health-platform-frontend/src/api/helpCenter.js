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
 * 已移除，使用静态数据
 */
export const helpCenterApi = {
  // 帮助中心功能已移除，使用静态数据
}

export default helpCenterApi
