import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getApiBaseURL } from '@/utils/apiBase'

// 确保baseURL在生产环境中是空字符串
const articleBaseURL = getApiBaseURL();
const api = axios.create({
  baseURL: articleBaseURL || '/api', // 确保是字符串
  timeout: 5000,
  headers: {
    'Content-Type': 'application/json'
  }
})


// 需要认证的接口列表
const securedEndpoints = [
    '/article/deleteArticle/',
    '/article/updateArticle/',
    '/article/toggleLike',
    '/article/toggleCollect',
    '/article/toggleFollow',
    '/article/comment',
]; // 匹配所有以/article/开头的路径（包括点赞、关注、删除等）
// 请求拦截器（动态添加Token）
api.interceptors.request.use(config => {
    const needsAuth = securedEndpoints.some(endpoint =>
        config.url?.startsWith(endpoint) // 使用startsWith匹配前缀，更可靠
    );
    if (needsAuth) {
        const token = sessionStorage.getItem('token');
        if (!token) {
            ElMessage.error('请先登录');
            window.location.href = '/login';
            throw new Error('未登录');
        }
        config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
});
// 响应拦截器优化
api.interceptors.response.use(
    response => response,
    error => {
        const status = error.response?.status
        const securedRequest = securedEndpoints.some(endpoint =>
            error.config.url?.includes(endpoint))

        // 仅处理需要认证的请求错误
        if (securedRequest) {
            switch(status) {
                case 401:
                    window.location.href = '/login?redirect=' + encodeURIComponent(window.location.pathname)
                    break
                case 403:
                    alert('没有操作权限')
                    break
            }
        }
        return Promise.reject(error)
    }
)



export const getArticles = async (params = {}) => {
    try {
        // 检查是否需要添加 Token
        let config = {
            params: {
                page: params.page || 1,
                size: params.size || 10,
                tagName: params.tagName, // 使用tagName而不是tag
                sort: params.sort || 'newest'
            }
        };

        // 如果用户已登录，则添加 Authorization 头
        const token = sessionStorage.getItem('token');
        if (token) {
            config.headers = {
                Authorization: `Bearer ${token}`
            };
        }

        console.info("获取文章参数:", config.params);

        // 根据是否有标签筛选选择不同的API端点
        let endpoint = '/article/getAllArticles';
        if (params.tagName) {
            // 如果有标签筛选，使用管理端的API（支持标签筛选）
            endpoint = '/admin/article/getAllArticles';
        }

        const response = await api.get(endpoint, config);

        // 统一返回格式
        if (response.data.data) {
            // 管理端API返回格式（嵌套data）
            return {
                content: response.data.data.list || response.data.data.records || [],
                totalElements: response.data.data.total || 0,
                totalPages: response.data.data.pages || 0
            };
        } else if (response.data.content) {
            // 管理端API返回格式（直接包含content）
            return {
                content: response.data.content || [],
                totalElements: response.data.totalElements || 0,
                totalPages: response.data.totalPages || 0
            };
        } else {
            // 用户端API返回格式
            return response.data;
        }
    } catch (error) {
        console.error('获取文章失败:', error);
        throw error;
    }
}

export const getAuthorArticles = async (authorId,timestamp = {}) => {
    try {
        // 携带 Token，后端才能识别当前用户，计算 isFollowed
        const token = sessionStorage.getItem('token');
        const response = await api.get(`/article/getAuthorArticles/${authorId}`, {
            params: { t: timestamp },
            headers: token ? { Authorization: `Bearer ${token}` } : {}
        })
        return response.data
    } catch (error) {
        console.error('获取作者文章失败:', error)
        throw error
    }
}
export const articleApi = {
    // 删除文章（需要认证）
    deleteArticle: async (authorId, articleId) => {
        // 参数校验修复（修正原代码的语法错误）
        if (isNaN(authorId) || isNaN(articleId)) {
            throw new Error('参数格式错误')
        }

        const response = await api.delete(`/article/deleteArticle/${authorId}/${articleId}`)
        return response.data
    },

    // 编辑文章（需要认证）
    updateArticle: async (articleId, data) => {
        const response = await api.put(`/article/updateArticle/${articleId}`, data)
        return response.data
    },
    likeArticle: async (articleId) => {
        return api.post(`/article/toggleLike/${articleId}`); // 拦截器自动处理Token（基于securedEndpoints匹配）
    },
    collectArticle: async (articleId) => {
        return api.post(`/article/toggleCollect/${articleId}`); // 拦截器自动处理Token（基于securedEndpoints匹配）
    },
    commentArticles: async (articleId,formData) => {
        console.log(formData)
        return api.post(`/article/comment/${articleId}`,formData); // 拦截器自动处理Token（基于securedEndpoints匹配）
    },
    getCommentsByArticleId: async (articleId) =>{
        const response = await api.get(`/article/getCommentsByArticleId/${articleId}`)
        return response.data
    },
    getArticleById: async (articleId) => {
        // 改为调用用户端受保护接口，携带Token，以拿到 isFollowed 等状态
        const token = sessionStorage.getItem('token');
        const response = await api.get(`/article/detail/${articleId}`, {
            headers: token ? { Authorization: `Bearer ${token}` } : {}
        });
        return response.data;
    },
    followAuthor: async (followingId) => {
        const response = await api.post(`/article/toggleFollow/${followingId}`); // 拦截器自动处理Token
        return response.data;
    }
}

