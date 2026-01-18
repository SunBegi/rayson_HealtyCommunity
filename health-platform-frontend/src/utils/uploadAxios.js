// src/utils/uploadAxios.js
import axios from "axios";
import { ElMessage } from "element-plus";
import router from "@/router";
import { getBackendBaseURL } from "@/utils/apiBase";

// 确保baseURL在生产环境中是空字符串
// 在开发环境中，baseURL 应该是空字符串，让 Vite 代理处理 /api、/files 路径
// 这样相对路径会被 Vite 代理拦截，而不是直接访问后端
const getBaseURL = () => {
  const backendBaseURL = getBackendBaseURL();
  // 在开发环境和生产环境中都返回空字符串，让代理层处理路径
  if (backendBaseURL && (backendBaseURL.includes('localhost') || backendBaseURL.includes('127.0.0.1'))) {
    // 开发环境：返回空字符串，让 Vite 代理处理 /api、/files 路径
    return '';
  }
  // 生产环境：返回空字符串，让 Nginx 代理处理
  return '';
};

const uploadAxios = axios.create({
    baseURL: getBaseURL(),
    timeout: 10000,
    // 不设置 Content-Type，让 axios 自动处理 multipart/form-data
});

// 添加拦截器
uploadAxios.interceptors.request.use(
    config => {
        const token = sessionStorage.getItem("token");
        if (token) {
            config.headers.Authorization = `Bearer ${token}`;
        }
        return config;
    },
    error => {
        return Promise.reject(error);
    }
);

// 响应拦截器
uploadAxios.interceptors.response.use(
    response => response.data,
    error => {
        // 错误处理
        if (error.response) {
            const { status, data } = error.response;
            // 处理各种状态码...
        }
        return Promise.reject(error);
    }
);

export default uploadAxios;