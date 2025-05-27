package com.health.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: 黄日盛
 * @ClassName: Like
 * @Description: 点赞实体类
 * @Date: 2025-05-12 21:20
 * @Version: 1.0
 */
@Entity
@Data
@Table(name = "article_likes")
public class ArticleLike {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 定义与 Article 的多对一关联，通过外键 article_id 关联
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id") // 外键列名，需与数据库表一致
    private Articles article; // 该字段名需与 Article 中 @OneToMany(mappedBy) 的值一致

    // 其他字段（如点赞用户）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}