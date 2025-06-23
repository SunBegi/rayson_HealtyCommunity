// types/user.d.ts
export interface Customer {
    id: number;
    phone: string;
    nickname?: string;
    avatar?: string;
    gender: 'MALE' | 'FEMALE' | 'SECRET';
    age?: number;
    height?: number; // 数据库 decimal 转前端 number（如 175.5）
    weight?: number;
    bmi?: number;
    createTime?: string; // 数据库 datetime 转 ISO 字符串
    role?: 'USER' | 'ADMIN';
    followerCount?: number;
    followingCount?: number;
}
export interface UserState {
    token: string | null;
    userInfo: User | null;
}