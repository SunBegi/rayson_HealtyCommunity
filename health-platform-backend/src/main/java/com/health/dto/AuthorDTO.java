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
    private Integer followerCount;
    private Integer followingCount;

}