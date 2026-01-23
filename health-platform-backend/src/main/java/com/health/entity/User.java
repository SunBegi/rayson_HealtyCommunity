package com.health.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: User
 * @Description: 用户实体类
 * @Date: 2025-03-18 19:15
 * @Version: 1.0
 */
// User.java
@Entity
@Data
@Table(name = "user")
@ToString(exclude = {"articles"})
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nickname; // 用户昵称
    private String avatar;   // 用户头像
    private String cover;    // 用户封面（背景图）
    @Column(length = 500)
    private String bio;      // 用户简介
    @Column(nullable = false, unique = true, length = 11)
    private String phone;

    @Column(nullable = false, length = 100)
    private String password;

    @Column(name = "following_count" ,columnDefinition = "INT UNSIGNED DEFAULT 0")
    private Integer followingCount; // 粉丝数

    @Column(name = "follower_count" ,columnDefinition = "INT UNSIGNED DEFAULT 0")
    private Integer followerCount; // 关注数

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Gender gender;

    private Integer age;
    private BigDecimal height;
    private BigDecimal weight;
    private BigDecimal bmi;


    public User() {
        super();
    }


    public enum Gender {
        MALE, FEMALE, SECRET
    }
    // 关联文章（可选）
    @OneToMany(mappedBy = "author", fetch = FetchType.LAZY)
    @JsonManagedReference // 标记为正向引用（序列化）
    private List<Articles> articles = new ArrayList<>();

    // 构造函数、getter 和 setter
    public User(String phone, Long userId, String nickname, String avatar) {
        this.phone = phone;
        this.id = userId;
        this.nickname = nickname;
        this.avatar = avatar;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", nickname='" + nickname + '\'' +
                ", avatar='" + avatar + '\'' +
                ", phone='" + phone + '\'' +
                ", followingCount=" + followingCount +
                ", followerCount=" + followerCount +
                ", gender=" + gender +
                ", age=" + age +
                ", height=" + height +
                ", weight=" + weight +
                ", bmi=" + bmi +
                '}';
    }
    @Column(name = "created_at" )
    private LocalDateTime createdAt;

    @Column(name = "is_face")
    private Integer isFace;

    @Column(name = "email", unique = true, length = 100)
    private String email; // 用户邮箱

    @Column(name = "is_banned", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isBanned = false; // 是否被封禁

    @Column(name = "ban_until")
    private LocalDateTime banUntil; // 封禁到期时间（null表示永久封禁）

    @Column(name = "ban_reason", length = 500)
    private String banReason; // 封禁理由

    @Column(name = "ip_address", length = 45)
    private String ipAddress; // 用户IP地址

    @Column(name = "qq_openid", length = 100, unique = true)
    private String qqOpenid; // QQ openid

    @Column(name = "wx_openid", length = 100, unique = true)
    private String wxOpenid; // 微信 openid
}