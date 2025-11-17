import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getApiBaseURL } from '@/utils/apiBase'

// 创建API实例（后端接口前缀为'/api/HealthScience'）
// 注意：getApiBaseURL() 已经返回 '/api' 或 'http://localhost:8080/api'
// 所以这里直接拼接 '/HealthScience' 即可
const healthKnowledgeBaseURL = getApiBaseURL();
const api = axios.create({
  baseURL: `${healthKnowledgeBaseURL}/HealthScience`,
  timeout: 5000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 响应拦截器（统一处理错误）
api.interceptors.response.use(
    response => response,
    error => {
        const status = error.response?.status;
        switch (status) {
            case 404:
                ElMessage.error('请求的资源不存在');
                break;
            case 500:
                ElMessage.error('服务器内部错误');
                break;
            default:
                ElMessage.error('请求失败，请稍后重试');
        }
        return Promise.reject(error);
    }
);

// 分类数据接口（对应后端 /getAllCategories）
export const getCategories = async () => {
    try {
        const response = await api.get('/getAllCategories'); // 正确路径
        return response.data.data; // 假设后端返回的data包含实际数据（如示例中的data是数组）
    } catch (error) {
        console.error('获取分类数据失败:', error);
        throw error;
    }
};

// 知识卡片接口（对应后端 /getAllKnowledgeCards）
export const getKnowledgeCards = async (categoryId = 1, page = 1, pageSize = 6, searchKeyword = null) => {
    try {
        const params = { 
            categoryId,  // 明确传递categoryId=1获取所有数据
            page, 
            pageSize 
        };
        
        // 如果有搜索关键词，添加到参数中
        if (searchKeyword && searchKeyword.trim()) {
            params.searchKeyword = searchKeyword.trim();
        }
        
        console.log("API请求参数:", params);
        const response = await api.get('/getAllKnowledgeCards', { params });
        // 检查响应数据结构，确保正确获取数据列表
        if (response.data.success && response.data.code === '200') {
            console.info("API返回的知识卡片数据:", response.data.data.list);
            console.info("API返回的数据总数:", response.data.data.total);
            // 返回完整的分页响应，包括list、total、pageNum、pageSize等
            return response.data.data;
        } else {
            throw new Error('接口返回数据异常');
        }
    } catch (error) {
        console.error('获取知识卡片失败:', error);
        throw error;
    }
};

// 视频推荐接口（对应后端 /getAllKnowledgeVideos）
export const getRecommendedVideos = async (categoryId = 1, page = 1, pageSize = 10, searchKeyword = null) => {
    try {
        const params = {
            categoryId, // 传递分类ID（如果视频接口需要分类参数）
            page,
            pageSize
        };
        
        // 如果有搜索关键词，添加到参数中
        if (searchKeyword && searchKeyword.trim()) {
            params.searchKeyword = searchKeyword.trim();
        }
        
        console.log('请求视频数据，参数:', params);
        const response = await api.get('/getAllKnowledgeVideos', { params });
        console.log('视频API响应:', response);
        console.log('视频数据:', response.data);
        
        // 检查响应结构
        if (response.data && response.data.success && response.data.code === '200') {
            console.log('视频列表数据:', response.data.data);
            return response.data.data; // 返回分页数据
        } else {
            console.error('视频API返回数据格式异常:', response.data);
            throw new Error('接口返回数据异常');
        }
    } catch (error) {
        console.error('获取推荐视频失败:', error);
        throw error;
    }
};

// 食物分析接口（如果后端有该接口，否则忽略）
export const analyzeFood = async (imageFile) => {
    try {
        const formData = new FormData();
        formData.append('image', imageFile);
        // 假设后端食物分析接口路径为 /food/analyze（需根据实际调整）
        const response = await api.post('/food/analyze', formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        });
        return response.data;
    } catch (error) {
        console.error('食物分析失败:', error);
        throw error;
    }
};

// 更新视频时长接口
export const updateVideoDuration = async (videoId, duration) => {
    try {
        console.log('更新视频时长，ID:', videoId, '时长:', duration);
        const response = await api.put(`/updateVideoDuration/${videoId}`, null, {
            params: { duration }
        });
        
        if (response.data && response.data.success && response.data.code === '200') {
            console.log('视频时长更新成功:', response.data.data);
            return response.data.data;
        } else {
            throw new Error(response.data?.message || '更新视频时长失败');
        }
    } catch (error) {
        console.error('更新视频时长失败:', error);
        throw error;
    }
};

// 导出服务对象
export const healthService = {
    getCategories,
    getKnowledgeCards,
    getRecommendedVideos,
    analyzeFood,
    updateVideoDuration
};