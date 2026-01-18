// src/utils/axios.js
import axios from "axios";
import { ElMessage, ElMessageBox } from "element-plus";
import { getBackendBaseURL } from "@/utils/apiBase";
import { openLoginDialog } from "@/utils/authDialog";

// 确保baseURL在生产环境中是空字符串
// 在开发环境中，baseURL 应该是空字符串，让 Vite 代理处理 /api、/files、/ws 路径
// 这样相对路径会被 Vite 代理拦截，而不是直接访问后端
const getBaseURL = () => {
  const backendBaseURL = getBackendBaseURL();
  // 在开发环境和生产环境中都返回空字符串，让代理层处理路径
  if (backendBaseURL && (backendBaseURL.includes('localhost') || backendBaseURL.includes('127.0.0.1'))) {
    // 开发环境：返回空字符串，让 Vite 代理处理 /api、/files、/ws 路径
    return '';
  }
  // 生产环境：返回空字符串，让 Nginx 代理处理
  return '';
};

const instance = axios.create({
    baseURL: getBaseURL(),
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
    response => {
        // 检查响应数据，如果是Result格式且code不是200，也当作错误处理
        const data = response.data;
        
        // 检查是否是HTML响应（通常是404页面或路由错误）
        if (typeof data === 'string' && (data.trim().startsWith('<!DOCTYPE') || data.trim().startsWith('<html'))) {
            // HTML响应，静默处理，不显示错误提示
            if (process.env.NODE_ENV === 'development') {
                console.warn('收到HTML响应（可能是404），已静默处理:', response.config?.url);
            }
            return Promise.reject(new Error('HTML响应'));
        }
        
        // 只有当success明确为false且code不是200时才当作错误处理
        // 避免误判：如果success为true或code为200，即使有code字段也不报错
        if (data && typeof data === 'object' && data.code && data.code !== '200' && data.success === false) {
            const errorMessage = data.message || "操作失败";
            
            // 检查是否是封禁错误（只有明确说明"已被封禁"、"账号已被封禁"等才认为是封禁错误）
            const isBanError = (errorMessage.includes('已被封禁') || 
                              errorMessage.includes('账号已被封禁') ||
                              errorMessage.includes('永久封禁')) &&
                              !errorMessage.includes('警告');
            
            if (isBanError) {
                // 封禁错误，强制退出登录
                handleBanError(errorMessage);
                return Promise.reject(new Error(errorMessage));
            }
            
            // 检查是否是人脸状态检查接口，如果是则静默处理，不显示错误提示
            const isFaceStatusCheck = response.config?.url?.includes('/api/face/isFace');
            if (isFaceStatusCheck) {
                // 人脸状态检查接口，静默处理，不显示错误提示
                if (process.env.NODE_ENV === 'development') {
                    console.warn('人脸状态检查失败（静默处理）:', errorMessage);
                }
                return Promise.reject(new Error(errorMessage));
            }

            // 只在开发环境显示详细错误，生产环境静默处理
            if (process.env.NODE_ENV === 'development') {
                console.warn('API返回错误响应:', data);
            }
            ElMessage.error(errorMessage);
            return Promise.reject(new Error(errorMessage));
        }
        return response.data;
    },
    error => {
        // 统一错误日志（开发环境）
        if (process.env.NODE_ENV === "development") {
            console.error("API Error:", error);
        }
        const { response, config } = error;
        if (!response) {
            // 无响应错误（网络问题）
            ElMessage.error("网络连接异常，请检查网络后重试");
            return Promise.reject(error);
        }
        const { status, data } = response;
        const errorMessage = data?.message || "请求失败，请稍后重试";
        
        // 检查响应是否是HTML（通常是404页面）
        if (typeof data === 'string' && (data.trim().startsWith('<!DOCTYPE') || data.trim().startsWith('<html'))) {
            // HTML响应（通常是404），静默处理，不显示错误提示
            if (process.env.NODE_ENV === 'development') {
                console.warn('收到HTML错误响应（可能是404），已静默处理:', config?.url);
            }
            return Promise.reject(error);
        }
        
        // 检查是否是登录接口（登录接口的401应该显示后端返回的错误消息，而不是"登录已过期"）
        const isLoginRequest = config?.url?.includes('/auth/login') || 
                               config?.url?.includes('/admin/login') ||
                               config?.url?.includes('/face/login');
        
        // 检查是否是封禁错误（只有明确说明"已被封禁"、"账号已被封禁"等才认为是封禁错误）
        // 警告信息（包含"警告"、"提醒"但不包含"已被封禁"）不算封禁错误
        const isBanError = errorMessage && (
            errorMessage.includes('已被封禁') || 
            errorMessage.includes('账号已被封禁') ||
            errorMessage.includes('永久封禁')
        ) && !errorMessage.includes('警告');
        
        if (isBanError && !isLoginRequest) {
            // 非登录请求的封禁错误，强制退出登录
            handleBanError(errorMessage);
            return Promise.reject(error);
        }
        
        // 状态码分类处理
        switch (status) {
            case 400:
                // 登录请求的封禁错误已经在登录组件中处理，这里不重复处理
                if (!isBanError || isLoginRequest) {
                    handleBadRequest(data);
                }
                break;
            case 401:
                // 登录接口的401错误，显示后端返回的具体错误消息
                if (isLoginRequest) {
                    ElMessage.error(errorMessage || "手机号或密码错误");
                } else {
                    // 其他接口的401错误，按原来的逻辑处理
                    handleUnauthorized();
                }
                break;
            case 403:
                ElMessage.error("权限不足，无法访问该资源");
                break;
            case 404:
                // 404错误静默处理，不显示错误提示（通常是路由不存在或资源不存在）
                if (process.env.NODE_ENV === 'development') {
                    console.warn('404错误，已静默处理:', config?.url);
                }
                break;
            case 500:
            case 502:
                // 检查是否是人脸状态检查接口，如果是则静默处理
                const isFaceStatusCheck = config?.url?.includes('/api/face/isFace');
                if (!isFaceStatusCheck) {
                    ElMessage.error("服务器开小差了，请稍后重试");
                } else {
                    // 人脸状态检查接口，静默处理，不显示错误提示
                    if (process.env.NODE_ENV === 'development') {
                        console.warn('人脸状态检查失败（静默处理）:', config?.url);
                    }
                }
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
        ElMessage.error(firstError || "提交信息有误");
    } else {
        // 业务逻辑错误（如验证码错误、邮箱未绑定等）
        ElMessage.error(data.message || "操作失败，请检查输入");
    }
}
// 401 统一处理
function handleUnauthorized() {
    ElMessage.warning("登录已过期，请重新登录");
    sessionStorage.removeItem("token");
    openLoginDialog();
}

// 处理封禁错误，强制退出登录
function handleBanError(errorMessage) {
    try {
        ElMessageBox.alert(
            `账号异常\n\n${errorMessage}\n\n您的账号已被强制退出登录，如有疑问请联系客服：rayson_sun@foxmail.com`,
            '账号异常',
            {
                confirmButtonText: '我知道了',
                type: 'error',
                center: true,
                dangerouslyUseHTMLString: false,
                closeOnClickModal: false,
                closeOnPressEscape: false,
                callback: () => {
                    // 清除登录信息
                    sessionStorage.removeItem('token');
                    sessionStorage.removeItem('userInfo');
                    sessionStorage.removeItem('userId');
                    
                    // 跳转到首页并强制刷新
                    window.location.href = '/';
                }
            }
        );
        
        // 如果用户没有点击确认，5秒后强制退出
        setTimeout(() => {
            sessionStorage.removeItem('token');
            sessionStorage.removeItem('userInfo');
            sessionStorage.removeItem('userId');
            window.location.href = '/';
        }, 5000);
    } catch (error) {
        console.error('处理封禁错误失败:', error);
        // 即使出错也强制退出
        sessionStorage.removeItem('token');
        sessionStorage.removeItem('userInfo');
        sessionStorage.removeItem('userId');
        window.location.href = '/';
    }
}

export default instance;