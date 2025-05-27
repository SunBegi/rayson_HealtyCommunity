// src/utils/axios.js
import axios from "axios";
import { ElMessage } from "element-plus";
import router from "@/router"; // 确保已正确引入路由实例

const instance = axios.create({
    baseURL: "http://localhost:8080",
    timeout: 10000,
    headers: {
        "Content-Type": "application/json",
    },
});

// 请求拦截器 - 自动携带 Token
instance.interceptors.request.use(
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

// 响应拦截器 - 统一错误处理
instance.interceptors.response.use(
    response => response.data,
    error => {
        // 统一错误日志（开发环境）
        if (process.env.NODE_ENV === "development") {
            console.error("API Error:", error);
        }

        const { response } = error;
        if (!response) {
            // 无响应错误（网络问题）
            ElMessage.error("网络连接异常，请检查网络后重试");
            return Promise.reject(error);
        }

        const { status, data } = response;
        const errorMessage = data?.message || "请求失败，请稍后重试";

        // 状态码分类处理
        switch (status) {
            case 400:
                handleBadRequest(data);
                break;
            case 401:
                handleUnauthorized();
                break;
            case 403:
                ElMessage.error("权限不足，无法访问该资源");
                break;
            case 404:
                ElMessage.error("请求的资源不存在");
                break;
            case 500:
            case 502:
                ElMessage.error("服务器开小差了，请稍后重试");
                break;
            default:
                ElMessage.error(`系统错误 (${status}): ${errorMessage}`);
        }

        return Promise.reject(error);
    }
);

// 400 错误细化处理
function handleBadRequest(data) {
    if (data?.errors) {
        // 参数校验错误（显示第一个错误）
        const firstError = Object.values(data.errors)[0];
        ElMessage.warning(firstError || "提交信息有误");
    } else {
        // 业务逻辑错误
        ElMessage.warning(data.message || "操作失败，请检查输入");
    }
}

// 401 统一处理
function handleUnauthorized() {
    ElMessage.warning("登录已过期，请重新登录");
    sessionStorage.removeItem("token");
    router.push("/login").catch(() => {}); // 防止重复跳转报错
}

export default instance;