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
 * 开发环境：http://localhost:8080
 * 生产环境：空字符串（由Nginx代理）
 */
const resolveOrigin = () => {
  // 优先使用环境变量
  const envBase = import.meta.env.VITE_API_BASE_URL;
  if (envBase) {
    return trimTrailingSlash(envBase);
  }

  // 强制检测：如果hostname不是localhost或127.0.0.1，就是生产环境
  // 这是最可靠的检测方式，因为构建后的代码在服务器上运行时，hostname不会是localhost
  if (typeof window !== 'undefined' && window.location) {
    const hostname = window.location.hostname;
    
    // 开发环境：只有localhost或127.0.0.1才使用完整URL
    if (hostname === 'localhost' || hostname === '127.0.0.1') {
      // 开发环境：返回完整URL
      return 'http://localhost:8080';
    }
    
    // 生产环境：其他所有情况都返回空字符串，使用相对路径
    // 这样axios会使用相对路径，由Nginx代理到后端
    // 重要：在生产环境中，绝对不能返回 window.location.origin
    // 因为那会导致请求直接访问前端服务器，而不是通过Nginx代理
    // 返回空字符串，axios会自动使用相对路径
    return '';
  }

  // 如果没有window对象（SSR环境），检查Vite环境变量
  // 如果是在开发模式（npm run dev），import.meta.env.DEV 会被替换为 true
  // 如果是在生产构建（npm run build），import.meta.env.DEV 会被替换为 false
  if (import.meta.env.DEV === true) {
    return 'http://localhost:8080';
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
 * 获取API基础URL（包含/api前缀）
 * @returns {string} API基础URL
 */
export const getApiBaseURL = () => {
  const origin = resolveOrigin();
  return origin ? `${origin}/api` : '/api';
};

/**
 * 获取文件服务的基础URL
 * @returns {string} 文件服务基础URL
 */
export const getFileBaseURL = () => {
  const origin = resolveOrigin();
  // 生产环境使用相对路径 /files，由Nginx代理
  // 开发环境使用完整URL
  return origin ? `${origin}/files` : '/files';
};
