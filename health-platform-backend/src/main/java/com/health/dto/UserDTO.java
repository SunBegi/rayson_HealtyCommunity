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
    private Integer followingCount;
    private Integer followerCount;
    private LocalDateTime createdAt;
    private Integer articleCount; // 添加文章数统计字段

    // 为了兼容性，添加不包含articleCount的构造函数
    public UserDTO(Long id, String nickname, String avatar, String phone,
                   Integer followingCount, Integer followerCount, LocalDateTime createdAt) {
        this.id = id;
        this.nickname = nickname;
        this.avatar = avatar;
        this.phone = phone;
        this.followingCount = followingCount;
        this.followerCount = followerCount;
        this.createdAt = createdAt;
        this.articleCount = 0; // 默认值
    }

    // 只包含需要的字段，排除articles等敏感/懒加载字段
    // 构造方法、getters
}