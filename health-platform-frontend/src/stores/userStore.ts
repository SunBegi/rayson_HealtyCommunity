import { defineStore } from 'pinia';
import type { UserState } from '@/types/user';
import { initUserLocation } from '@/utils/location';
import { initUserIpAddress } from '@/utils/ipAddress';

// 改进的初始化逻辑
const initialUserInfo = () => {
    try {
        const userInfo = sessionStorage.getItem('userInfo');
        // 检查是否为 null 或 "undefined" 字符串
        if (!userInfo || userInfo === 'undefined') {
            return null;
        }
        return JSON.parse(userInfo);
    } catch (error) {
        console.error('解析用户信息失败:', error);
        // 发生错误时清除可能损坏的数据
        sessionStorage.removeItem('userInfo');
        return null;
    }
};

const initialToken = sessionStorage.getItem('token') || null;

export const useUserStore = defineStore('user', {
    state: () => ({
        token: initialToken,
        userInfo: initialUserInfo() as UserState['userInfo'] || null,
    }),
    actions: {
        async loginSuccess(token: string, userInfo: UserState['userInfo']) {
            this.token = token;
            this.userInfo = userInfo;
            sessionStorage.setItem('token', token);
            sessionStorage.setItem('userInfo', JSON.stringify(userInfo));
            // 登录成功后立即开始获取位置信息（异步，不阻塞）
            initUserLocation().catch(error => {
                console.warn('初始化位置获取失败:', error);
            });
            // 登录成功后立即开始获取IP地址并发送到后端（异步，不阻塞）
            console.log('[UserStore] 登录成功，开始获取IP地址...');
            initUserIpAddress().then(async (ipAddress) => {
                console.log('[UserStore] IP地址获取结果:', ipAddress);
                if (ipAddress && ipAddress !== '未知' && ipAddress !== '未知IP') {
                    try {
                        console.log('[UserStore] 准备发送IP地址到后端:', ipAddress);
                        // 发送IP地址到后端更新用户信息
                        const axios = (await import('@/utils/axios.js')).default;
                        const response = await axios.put('/api/user/updateIpAddress', { ipAddress }, {
                            headers: { 'Content-Type': 'application/json' }
                        });
                        console.log('[UserStore] ✓ IP地址已更新到后端:', ipAddress, '响应:', response);
                    } catch (error) {
                        console.error('[UserStore] ✗ 更新IP地址到后端失败:', error);
                        console.error('[UserStore] 错误详情:', error.response?.data || error.message);
                    }
                } else {
                    console.warn('[UserStore] IP地址无效或为默认值，跳过更新:', ipAddress);
                }
            }).catch(error => {
                console.error('[UserStore] ✗ 初始化IP地址获取失败:', error);
            });
        },
        logout() {
            this.token = null;
            this.userInfo = null;
            sessionStorage.removeItem('token');
            sessionStorage.removeItem('userInfo');
        },
        updateUserInfo(data: Partial<UserState['userInfo']>) {
            if (this.userInfo) {
                this.userInfo = { ...this.userInfo, ...data };
                sessionStorage.setItem('userInfo', JSON.stringify(this.userInfo));
            }
        },
        setUserInfo(userInfo: UserState['userInfo']) {
            this.userInfo = userInfo;
            sessionStorage.setItem('userInfo', JSON.stringify(userInfo));
        },
        clearUserInfo() {
            this.token = null;
            this.userInfo = null;
            sessionStorage.removeItem('token');
            sessionStorage.removeItem('userInfo');
            localStorage.removeItem('user');
        },
    },
});