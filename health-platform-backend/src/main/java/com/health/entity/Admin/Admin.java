package com.health.entity.Admin;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

/**
 * @Author: 黄日盛
 * @ClassName: Admin
 * @Description: 管理员实体类
 * @Date: 2025-07-29 09:31
 * @Version: 1.0
 */
@Entity
@Data
@Table(name = "admin")
public class Admin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nickname; // 管理员昵称
    private String avatar;   // 管理员头像
    @Column(nullable = false, unique = true, length = 11)
    private String phone;

    private String email;    // 管理员邮箱

    @Column(nullable = false, length = 100)
    private String password;

    private Integer permission; // 0：只读，1：完全权限
    private Boolean faceRegistered; // 是否注册人脸
    private Date createdAt; // 创建时间
}