import { emitter } from '@/utils/eventBus';
import { ElMessage } from 'element-plus';

/**
 * 打开登录弹窗
 * @param {Object} options
 * @param {'login' | 'register'} options.tab  指定打开的标签页
 */
export const openLoginDialog = (options = {}) => {
  const { tab = 'login' } = options;
  emitter.emit('open-login-dialog', { tab });
};

/**
 * 提示用户登录并打开登录弹窗
 * @param {Object} options
 * @param {'login' | 'register'} options.tab
 * @param {string} options.message  提示语
 * @returns {boolean} 是否已登录
 */
export const requireLogin = (options = {}) => {
  const { tab = 'login', message = '请先登录后再进行操作' } = options;
  const token = sessionStorage.getItem('token');
  if (!token) {
    ElMessage.warning(message);
    openLoginDialog({ tab });
    return false;
  }
  return true;
};

