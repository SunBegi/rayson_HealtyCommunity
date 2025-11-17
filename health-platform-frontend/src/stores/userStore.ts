import { defineStore } from 'pinia';
import type { UserState } from '@/types/user';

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
        loginSuccess(token: string, userInfo: UserState['userInfo']) {
            this.token = token;
            this.userInfo = userInfo;
            sessionStorage.setItem('token', token);
            sessionStorage.setItem('userInfo', JSON.stringify(userInfo));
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