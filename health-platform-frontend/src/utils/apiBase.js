/**
 * API基础URL统一管理
 * 自动识别开发环境和生产环境
 */

/**
 * 去除URL末尾的斜杠
 */
export const trimTrailingSlash = (value = '') => value.replace(/\/+$/, '');

/**
 * 解析后端服务的基础URL
 * 开发环境：http://localhost:8080（或通过Vite代理使用相对路径）
 * 生产环境：空字符串（由Nginx代理）
 */
const resolveOrigin = () => {
  // 优先使用环境变量
  const envBase = import.meta.env.VITE_API_BASE_URL;
  if (envBase) {
    return trimTrailingSlash(envBase);
  }

  // 检查是否是开发模式（Vite开发服务器）
  // 在开发模式下，无论hostname是什么，都应该使用相对路径，让Vite代理处理
  // 因为移动端可能通过局域网IP访问（如 192.168.x.x:5173），此时Vite代理仍然有效
  if (import.meta.env.DEV === true) {
    // 开发环境：返回空字符串，让Vite代理处理所有请求
    // Vite代理配置在 vite.config.js 中，会直接转发 /api、/files、/ws 路径
    return '';
  }

  // 生产环境：检查hostname
  if (typeof window !== 'undefined' && window.location) {
    const hostname = window.location.hostname;
    
    // 如果是localhost或127.0.0.1，可能是本地测试生产版本
    // 但通常生产环境不会在localhost运行，所以返回空字符串让Nginx代理
    // 生产环境：返回空字符串，使用相对路径，由Nginx代理到后端
    // 重要：在生产环境中，绝对不能返回 window.location.origin
    // 因为那会导致请求直接访问前端服务器，而不是通过Nginx代理
    return '';
  }

  // 生产环境：使用相对路径，由Nginx代理
  // 返回空字符串，这样axios会使用相对路径
  // 注意：在生产环境中，所有请求都应该使用相对路径，由Nginx代理到后端
  return '';
};

/**
 * 获取后端服务的基础URL（不含/api）
 * @returns {string} 后端服务基础URL
 */
export const getBackendBaseURL = () => resolveOrigin();

/**
 * 获取API基础URL（直接使用/api路径）
 * @returns {string} API基础URL
 * 
 * 重要：无论是开发环境还是生产环境，都返回相对路径 /api
 * - 开发环境：Vite代理会直接转发 /api 请求到后端
 * - 生产环境：Nginx会直接转发 /api 请求到后端
 */
export const getApiBaseURL = () => {
  // 直接返回 /api 路径，不使用路径隐藏
  return '/api';
};

/**
 * 获取文件服务的基础URL（直接使用/files路径）
 * @returns {string} 文件服务基础URL
 * 
 * 重要：无论是开发环境还是生产环境，都返回相对路径 /files
 * - 开发环境：Vite代理会直接转发 /files 请求到后端
 * - 生产环境：Nginx会直接转发 /files 请求到后端
 */
export const getFileBaseURL = () => {
  // 直接返回 /files 路径，不使用路径隐藏
  return '/files';
};

/**
 * 获取上传服务的基础URL（直接使用/api/upload路径）
 * @returns {string} 上传服务基础URL
 * 
 * 重要：无论是开发环境还是生产环境，都返回相对路径 /api/upload
 * - 开发环境：Vite代理会直接转发 /api/upload 请求到后端
 * - 生产环境：Nginx会直接转发 /api/upload 请求到后端
 */
export const getUploadBaseURL = () => {
  // 直接返回 /api/upload 路径，不使用路径隐藏
  return '/api/upload';
};
