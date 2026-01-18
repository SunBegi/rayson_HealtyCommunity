// src/api/chat.js
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getApiBaseURL } from '@/utils/apiBase'

// 创建AI模块API实例
const aiBaseURL = getApiBaseURL();
const aiApi = axios.create({
  baseURL: `${aiBaseURL}/ai`,
  timeout: 60000, // 延长至60秒（根据实际响应时间调整）
  headers: {
    'Content-Type': 'application/json'
  }
})
// 响应拦截器优化（区分HTTP错误和业务错误）
aiApi.interceptors.response.use(
    response => {
        // 直接返回原始响应，由具体API处理业务逻辑
        return response;
    },
    error => {
        const status = error.response?.status;
        const message = error.response?.data?.message || '网络请求失败，请稍后重试';

        switch (status) {
            case 400:
                ElMessage.error(`请求参数错误：${message}`);
                break;
            case 401:
                ElMessage.error('未授权，请先登录');
                break;
            case 403:
                ElMessage.error('权限不足，无法访问');
                break;
            case 404:
                ElMessage.error('请求的资源不存在');
                break;
            case 500:
                ElMessage.error(`服务器内部错误：${message}`);
                break;
            default:
                ElMessage.error(message);
        }

        return Promise.reject(error);
    }
);

// 获取热门健康问题
export const getHotQuestions = async (limit = 6) => {
    try {
        const response = await aiApi.get('/hotQuestions', { params: { limit } });
        console.info("热门数据响应:", response);

        // 正确访问后端数据：response.data
        if (response.data.success) {
            console.info("热门问题列表:", response.data.data);
            return response.data.data; // 返回实际的问题列表
        } else {
            ElMessage.warning(response.data.message || '获取热门问题失败');
            return [];
        }
    } catch (error) {
        console.error('获取热门问题失败:', error);
        ElMessage.error('获取热门问题失败，请稍后重试');
        return [];
    }
};


// 与AI聊天（明确返回Result结构）
export const chatWithAI = async (message, mode = 'simple', sessionId = null, messageOrder = null) => {
    try {
        const requestBody = {
            message: String(message).trim(),
            mode,
            sessionId: sessionId,
            messageOrder: messageOrder
        };
        
        // 添加token到请求头
        const token = sessionStorage.getItem('token');
        const headers = {};
        if (token) {
            headers['Authorization'] = `Bearer ${token}`;
        }

        const response = await aiApi.post('/chat', requestBody, { headers });

        // 核心修改：显式返回Result结构中的字段
        return {
            success: response.data.success,
            data: response.data.data,
            message: response.data.message
        };

    } catch (error) {
        console.error('AI聊天请求异常:', error);
        throw error;
    }
};

// 获取聊天会话列表（每个会话显示第一条消息）
export const getChatSessions = async () => {
    try {
        const token = sessionStorage.getItem('token');
        if (!token) {
            return [];
        }
        
        const baseURL = getApiBaseURL();
        const response = await axios.get(`${baseURL}/chat-history/sessions`, {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        
        if (response.data.success) {
            return response.data.data || [];
        } else {
            console.warn('获取会话列表失败:', response.data.message);
            return [];
        }
    } catch (error) {
        console.error('获取聊天会话列表失败:', error);
        return [];
    }
};

// 根据会话ID获取会话中的所有消息
export const getSessionMessages = async (sessionId) => {
    try {
        const token = sessionStorage.getItem('token');
        if (!token) {
            return [];
        }
        
        const baseURL = getApiBaseURL();
        const response = await axios.get(`${baseURL}/chat-history/session/${sessionId}`, {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        
        if (response.data.success) {
            return response.data.data || [];
        } else {
            console.warn('获取会话消息失败:', response.data.message);
            return [];
        }
    } catch (error) {
        console.error('获取会话消息失败:', error);
        return [];
    }
};

export const aiService = {
    getHotQuestions,
    chatWithAI,
    getChatSessions,
    getSessionMessages
};