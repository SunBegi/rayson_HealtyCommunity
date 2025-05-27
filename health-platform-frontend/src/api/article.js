import axios from 'axios'
import {ElMessage} from "element-plus";


const api = axios.create({
    baseURL: 'http://localhost:8080/api', // 根据你的后端地址配置
    timeout: 5000,
    headers: {
        'Content-Type': 'application/json'
    }
})


// 需要认证的接口列表
const securedEndpoints = [
    '/article/deleteArticle/',
    '/article/updateArticle/',
    '/article/toggleLike'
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
        const response = await api.get('/article/getAllArticles', {
            params: {
                page: params.page || 1,
                size: params.size || 10,
                tag: params.tag,
                sort: params.sort || 'newest'
            }
        })
        return response.data
    } catch (error) {
        console.error('获取文章失败:', error)
        throw error
    }
}

export const getAuthorArticles = async (authorId,timestamp = {}) => {
    try {
        const response = await api.get(`/article/getAuthorArticles/${authorId}`, {
            params: { t: timestamp } // 添加时间戳参数
        })
        return response.data
    } catch (error) {
        console.error('获取作者文章失败:', error)
        throw error
    }
}

/*
export const delAuthorArticle = async (authorId,articleId = {}) => {
    // 参数校验
    if (!authorId || !articleId) {
        throw new Error('缺少必要参数')
    }

    try {
        const response = await api.delete(`/deleteArticle/${authorId}/${articleId}`, {
        })
        return response.data
    } catch (error) {
        console.error('删除文章失败:', error)
        throw error
    }
}
*/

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
    likeArticle: async (id) => {
        return api.post(`/article/${id}/toggleLike`); // 拦截器自动处理Token（基于securedEndpoints匹配）
    }
}

