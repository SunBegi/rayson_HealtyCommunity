import axios from "axios";
import { ElMessage } from "element-plus";
import { getBackendBaseURL } from "@/utils/apiBase";

// 确保baseURL在生产环境中是空字符串
const baseURL = getBackendBaseURL();
const request = axios.create({
  baseURL: baseURL || '', // 确保是空字符串而不是undefined
  timeout: 30000
});

request.interceptors.request.use(config => {
    // 只有当请求不是FormData时才设置Content-Type
    if (!(config.data instanceof FormData)) {
        config.headers['Content-Type'] = 'application/json;charset=utf-8';
    } else {
        // FormData请求时，删除Content-Type让浏览器自动设置
        delete config.headers['Content-Type'];
    }
    
    // 自动添加认证头
    const token = sessionStorage.getItem('token');
    if (token) {
        config.headers['Authorization'] = `Bearer ${token}`;
    }
    
    return config
}, error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
});

// 创建管理员专用的axios实例
const adminBaseURL = getBackendBaseURL();
const adminAxios = axios.create({
    baseURL: adminBaseURL || '', // 确保是空字符串而不是undefined
    timeout: 30000
});

// 管理员请求拦截器
adminAxios.interceptors.request.use(config => {
    config.headers['Content-Type'] = 'application/json;charset=utf-8';

    // 自动添加管理员token
    const adminToken = localStorage.getItem('adminToken');
    if (adminToken) {
        config.headers['Authorization'] = `Bearer ${adminToken}`;
    }

    return config;
}, error => {
    console.error('管理员请求错误:', error);
    return Promise.reject(error);
});

// 管理员响应拦截器
adminAxios.interceptors.response.use(response => {
    let res = response.data;
    console.log('管理员响应数据:', res);

    // 处理不同的响应格式
    if (res.code === 200 || res.code === '200' || res.success === true) {
        return res;
    } else {
        ElMessage.error(res.message || res.msg || '操作失败');
        return Promise.reject(res);
    }
}, error => {
    console.error('管理员响应错误:', error);
    let res = error.response;

    if (res) {
        // 处理401未授权错误
        if (res.status === 401) {
            ElMessage.error('登录已过期，请重新登录');
            // 清除token并跳转到登录页
            localStorage.removeItem('adminToken');
            localStorage.removeItem('adminInfo');
            window.location.href = '/admin/login';
            return Promise.reject(error);
        }

        // 处理403权限不足错误
        if (res.status === 403) {
            ElMessage.error('权限不足');
            return Promise.reject(error);
        }

        // 其他错误
        if (res.data && res.data.message) {
            ElMessage.error(res.data.message);
        } else {
            ElMessage.error(res.statusText || '请求失败');
        }
    } else {
        ElMessage.error("网络连接异常");
    }

    return Promise.reject(error);
});

request.interceptors.response.use(response => {
    let res = response.data;
    
    // 检查是否是HTML响应（通常是404页面或路由错误）
    if (typeof res === 'string' && (res.trim().startsWith('<!DOCTYPE') || res.trim().startsWith('<html'))) {
        // HTML响应，静默处理，不显示错误提示
        if (process.env.NODE_ENV === 'development') {
            console.warn('收到HTML响应（可能是404），已静默处理:', response.config?.url);
        }
        return Promise.reject(new Error('HTML响应'));
    }
    
    // 检查是否是对象且包含code字段
    if (res && typeof res === 'object' && res.code) {
        if (res.code === '200') {
            return res;
        } else {
            // 只有明确失败时才显示错误
            if (res.success === false || (res.code !== '200' && res.code !== undefined)) {
                ElMessage.error(res.msg || res.message || '操作失败');
            }
            return Promise.reject(res);
        }
    }
    
    // 如果没有code字段，可能是直接返回的数据，直接返回
    return res;
}, error => {
    console.error('响应错误:', error)
    let res = error.response;
    if (res) {
        // 检查响应是否是HTML
        const responseData = res.data;
        if (typeof responseData === 'string' && (responseData.trim().startsWith('<!DOCTYPE') || responseData.trim().startsWith('<html'))) {
            // HTML响应（通常是404），静默处理
            if (process.env.NODE_ENV === 'development') {
                console.warn('收到HTML错误响应（可能是404），已静默处理:', error.config?.url);
            }
            return Promise.reject(error);
        }
        
        if (res.data && res.data.message) {
            ElMessage.error(res.data.message);
        } else if (res.status === 404) {
            // 404错误静默处理，不显示错误提示
            if (process.env.NODE_ENV === 'development') {
                console.warn('404错误，已静默处理:', error.config?.url);
            }
        } else {
            ElMessage.error(res.statusText || '请求失败');
        }
    } else {
        ElMessage.error("接口请求异常");
    }
    return Promise.reject(error);
});

// 导出默认的request实例（用于普通用户接口）
export default request;

// 导出管理员专用的axios实例
export { adminAxios };