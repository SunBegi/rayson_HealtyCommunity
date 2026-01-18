import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getApiBaseURL } from '@/utils/apiBase'
import { openLoginDialog } from '@/utils/authDialog'

// 确保baseURL在生产环境中是空字符串
const articleBaseURL = getApiBaseURL();
const api = axios.create({
  baseURL: articleBaseURL || '/api', // 直接使用/api路径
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
    '/article/deleteComment/', // 添加删除评论接口
]; // 匹配所有以/article/开头的路径（包括点赞、关注、删除等）
// 请求拦截器（动态添加Token）
api.interceptors.request.use(config => {
    // 如果是FormData，让浏览器自动设置Content-Type（包含boundary）
    if (config.data instanceof FormData) {
        delete config.headers['Content-Type'];
    }
    
    const needsAuth = securedEndpoints.some(endpoint =>
        config.url?.startsWith(endpoint) // 使用startsWith匹配前缀，更可靠
    );
    if (needsAuth) {
        const token = sessionStorage.getItem('token');
        if (!token) {
            ElMessage.warning('请先登录后再进行操作');
            openLoginDialog();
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
                    ElMessage.warning('登录状态已过期，请重新登录');
                    openLoginDialog();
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
                sort: params.sort || 'newest',
                // 添加时间戳避免缓存，确保获取最新数据
                _t: params._t || Date.now()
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
        // 管理端API返回格式：Result<PageResult<ArticleDTO>>
        // 用户端API返回格式：Page<ArticleDTO>
        const data = response.data;
        
        // 检查是否是 Result 格式
        if (data && typeof data === 'object' && (data.success !== undefined || data.code !== undefined)) {
            // Result 格式：{success: true, code: "200", data: {...}}
            if (data.success === true || data.code === '200') {
                const resultData = data.data;
                if (resultData && resultData.list) {
                    // PageResult 格式：{list: [], total: 0, pages: 0}
                    return {
                        content: resultData.list || [],
                        totalElements: resultData.total || 0,
                        totalPages: resultData.pages || 0
                    };
                } else if (resultData && resultData.content) {
                    // Page 格式：{content: [], totalElements: 0, totalPages: 0}
                    return {
                        content: resultData.content || [],
                        totalElements: resultData.totalElements || 0,
                        totalPages: resultData.totalPages || 0
                    };
                }
            } else {
                // Result 格式但失败，返回空列表（静默处理）
                if (process.env.NODE_ENV === 'development') {
                    console.warn('获取文章API返回失败（已静默处理）:', data);
                }
                return {
                    content: [],
                    totalElements: 0,
                    totalPages: 0
                };
            }
        }
        
        // 直接是 Page 格式或 PageResult 格式
        if (data && data.content) {
            return {
                content: data.content || [],
                totalElements: data.totalElements || 0,
                totalPages: data.totalPages || 0
            };
        } else if (data && data.list) {
            return {
                content: data.list || [],
                totalElements: data.total || 0,
                totalPages: data.pages || 0
            };
        } else if (data && data.records) {
            return {
                content: data.records || [],
                totalElements: data.total || 0,
                totalPages: data.pages || 0
            };
        } else if (Array.isArray(data)) {
            // 直接是数组
            return {
                content: data,
                totalElements: data.length,
                totalPages: 1
            };
        }
        
        // 默认返回空列表
        if (process.env.NODE_ENV === 'development') {
            console.warn('获取文章API响应格式未知（已静默处理）:', data);
        }
        return {
            content: [],
            totalElements: 0,
            totalPages: 0
        };
    } catch (error) {
        // 静默失败，返回空列表而不是抛出错误（避免触发axios拦截器显示"操作失败"）
        if (process.env.NODE_ENV === 'development') {
            console.warn('获取文章失败（已静默处理）:', error);
        }
        return {
            content: [],
            totalElements: 0,
            totalPages: 0
        };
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
        // 后端返回的是 ResponseEntity<List<ArticleDTO>>，直接返回列表
        // response.data 就是 List<ArticleDTO>
        return response.data || []
    } catch (error) {
        // 如果是404（作者不存在），返回空数组而不是抛出错误
        if (error.response && error.response.status === 404) {
            console.warn('作者不存在或没有文章:', authorId);
            return [];
        }
        // 其他错误也静默处理，返回空数组
        if (process.env.NODE_ENV === 'development') {
            console.warn('获取作者文章失败（已静默处理）:', error);
        }
        return [];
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
        return api.post(`/article/comment/${articleId}`, formData); // 拦截器自动处理Token和FormData的Content-Type
    },
    getCommentsByArticleId: async (articleId) =>{
        const response = await api.get(`/article/getCommentsByArticleId/${articleId}`)
        return response.data
    },
    deleteComment: async (commentId) => {
        // 使用用户端API删除评论（后端会验证用户身份）
        const response = await api.delete(`/article/deleteComment/${commentId}`)
        return response.data
    },
    getArticleById: async (articleId) => {
        // 改为调用用户端受保护接口，携带Token，以拿到 isFollowed 等状态
        const token = sessionStorage.getItem('token');
        try {
            const response = await api.get(`/article/detail/${articleId}`, {
                headers: token ? { Authorization: `Bearer ${token}` } : {}
            });
            // 处理响应格式：可能是 Result 格式或直接数据
            const data = response.data;
            if (data && (data.success === true || data.code === '200')) {
                return data; // 返回 Result 格式
            } else if (data && !data.code && !data.success) {
                // 直接是数据对象，包装成 Result 格式
                return { success: true, code: '200', data: data };
            }
            return data;
        } catch (error) {
            // 如果是404（文章不存在），返回错误格式
            if (error.response && error.response.status === 404) {
                return { success: false, code: '404', message: '文章不存在', data: null };
            }
            // 其他错误也返回错误格式
            throw error;
        }
    },
    followAuthor: async (followingId) => {
        const response = await api.post(`/article/toggleFollow/${followingId}`); // 拦截器自动处理Token
        return response.data;
    }
}

