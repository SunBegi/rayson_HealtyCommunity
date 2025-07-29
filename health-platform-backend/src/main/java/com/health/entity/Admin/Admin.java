package com.health.entity.Admin;

import jakarta.persistence.*;
import lombok.Data;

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

    @Column(nullable = false, length = 100)
    private String password;
}