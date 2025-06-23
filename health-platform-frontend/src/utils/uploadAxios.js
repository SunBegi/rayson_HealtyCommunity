// src/utils/uploadAxios.js
import axios from "axios";
import { ElMessage } from "element-plus";
import router from "@/router";

const uploadAxios = axios.create({
    baseURL: "http://localhost:8080",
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