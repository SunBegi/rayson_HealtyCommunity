package com.health.dto;

import lombok.Data;

/**
 * @Author: 黄日盛
 * @ClassName: AuthorDTO
 * @Description: 作者传输数据类
 * @Date: 2025-03-26 23:18
 * @Version: 1.0
 */
@Data
public class AuthorDTO {
    private Long id;
    private String nickname;
    private String avatar;
    private String cover;  // 用户封面（背景图）
    private String bio;    // 用户简介
    private Integer followerCount;
    private Integer followingCount;
    private String ipAddress; // IP地址

}