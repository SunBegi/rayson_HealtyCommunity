package com.health.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * @Author: 黄日盛
 * @ClassName: Follow
 * @Description: 用户关注实体类
 * @Date: 2025-05-12 21:23
 * @Version: 1.0
 */
@Entity
@Data
@Table(name = "user_follows")
public class Follow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "follower_id")
    private User follower; // 关注者

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "following_id")
    private User following; // 被关注者

    @Column(name = "created_at")
    private java.sql.Timestamp createdAt;
}