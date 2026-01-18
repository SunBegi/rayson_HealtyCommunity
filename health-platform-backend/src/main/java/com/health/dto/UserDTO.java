package com.health.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class UserDTO {
    private Long id;
    private String nickname;
    private String avatar;
    private String phone;
    private String email; // 添加邮箱字段
    private Integer followingCount;
    private Integer followerCount;
    private LocalDateTime createdAt;
    private Integer articleCount; // 添加文章数统计字段
    private Boolean isBanned; // 是否被封禁
    private LocalDateTime banUntil; // 封禁到期时间
    private String banReason; // 封禁理由
    private String ipAddress; // IP地址

    // 为了兼容性，添加不包含articleCount的构造函数
    public UserDTO(Long id, String nickname, String avatar, String phone,
                   Integer followingCount, Integer followerCount, LocalDateTime createdAt) {
        this.id = id;
        this.nickname = nickname;
        this.avatar = avatar;
        this.phone = phone;
        this.email = null; // 默认值为null
        this.followingCount = followingCount;
        this.followerCount = followerCount;
        this.createdAt = createdAt;
        this.articleCount = 0; // 默认值
    }

    // 包含email的构造函数（为了兼容性）
    public UserDTO(Long id, String nickname, String avatar, String phone, String email,
                   Integer followingCount, Integer followerCount, LocalDateTime createdAt) {
        this.id = id;
        this.nickname = nickname;
        this.avatar = avatar;
        this.phone = phone;
        this.email = email;
        this.followingCount = followingCount;
        this.followerCount = followerCount;
        this.createdAt = createdAt;
        this.articleCount = 0; // 默认值
    }

    // 包含email和articleCount的构造函数
    public UserDTO(Long id, String nickname, String avatar, String phone, String email,
                   Integer followingCount, Integer followerCount, LocalDateTime createdAt, Integer articleCount) {
        this.id = id;
        this.nickname = nickname;
        this.avatar = avatar;
        this.phone = phone;
        this.email = email;
        this.followingCount = followingCount;
        this.followerCount = followerCount;
        this.createdAt = createdAt;
        this.articleCount = articleCount;
    }

    // 只包含需要的字段，排除articles等敏感/懒加载字段
    // 构造方法、getters
}