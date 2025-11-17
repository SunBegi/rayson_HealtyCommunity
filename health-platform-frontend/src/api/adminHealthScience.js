import adminAxios from '@/utils/adminAxios.js';

/**
 * 管理端健康科普API
 */

// 获取健康科普统计数据
export const getHealthScienceStatistics = async () => {
  try {
    const response = await adminAxios.get('/api/admin/health-science/statistics');
    return response;
  } catch (error) {
    console.error('获取健康科普统计数据失败:', error);
    throw error;
  }
};

// 获取健康科普分类列表
export const getHealthScienceCategories = async () => {
  try {
    const response = await adminAxios.get('/api/admin/health-science/categories');
    return response;
  } catch (error) {
    console.error('获取健康科普分类失败:', error);
    throw error;
  }
};

// 获取健康科普卡片列表
export const getHealthScienceCards = async (params = {}) => {
  try {
    const response = await adminAxios.get('/api/admin/health-science/cards', { params });
    return response;
  } catch (error) {
    console.error('获取健康科普卡片列表失败:', error);
    throw error;
  }
};

// 创建健康科普卡片
export const createHealthScienceCard = async (data) => {
  try {
    const response = await adminAxios.post('/api/admin/health-science/cards', data);
    return response;
  } catch (error) {
    console.error('创建健康科普卡片失败:', error);
    throw error;
  }
};

// 更新健康科普卡片
export const updateHealthScienceCard = async (id, data) => {
  try {
    const response = await adminAxios.put(`/api/admin/health-science/cards/${id}`, data);
    return response;
  } catch (error) {
    console.error('更新健康科普卡片失败:', error);
    throw error;
  }
};

// 删除健康科普卡片
export const deleteHealthScienceCard = async (id) => {
  try {
    const response = await adminAxios.delete(`/api/admin/health-science/cards/${id}`);
    return response;
  } catch (error) {
    console.error('删除健康科普卡片失败:', error);
    throw error;
  }
};

// 获取健康科普视频列表
export const getHealthScienceVideos = async (params = {}) => {
  try {
    const response = await adminAxios.get('/api/admin/health-science/videos', { params });
    return response;
  } catch (error) {
    console.error('获取健康科普视频列表失败:', error);
    throw error;
  }
};

// 创建健康科普视频
export const createHealthScienceVideo = async (data) => {
  try {
    const response = await adminAxios.post('/api/admin/health-science/videos', data);
    return response;
  } catch (error) {
    console.error('创建健康科普视频失败:', error);
    throw error;
  }
};

// 更新健康科普视频
export const updateHealthScienceVideo = async (id, data) => {
  try {
    const response = await adminAxios.put(`/api/admin/health-science/videos/${id}`, data);
    return response;
  } catch (error) {
    console.error('更新健康科普视频失败:', error);
    throw error;
  }
};

// 删除健康科普视频
export const deleteHealthScienceVideo = async (id) => {
  try {
    const response = await adminAxios.delete(`/api/admin/health-science/videos/${id}`);
    return response;
  } catch (error) {
    console.error('删除健康科普视频失败:', error);
    throw error;
  }
};

// 导出所有API方法
export const adminHealthScienceAPI = {
  getHealthScienceStatistics,
  getHealthScienceCategories,
  getHealthScienceCards,
  createHealthScienceCard,
  updateHealthScienceCard,
  deleteHealthScienceCard,
  getHealthScienceVideos,
  createHealthScienceVideo,
  updateHealthScienceVideo,
  deleteHealthScienceVideo
};

export default adminHealthScienceAPI;
