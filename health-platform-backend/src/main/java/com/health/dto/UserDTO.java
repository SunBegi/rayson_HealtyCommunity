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


    // 只包含需要的字段，排除articles等敏感/懒加载字段
    // 构造方法、getters
}