package com.health.dto;

import com.health.entity.Articles;
import com.health.entity.User;
import jakarta.persistence.*;
import lombok.Data;

/**
 * @Author: 黄日盛
 * @ClassName: Comment
 * @Description: 评论实体类
 * @Date: 2025-05-12 21:19
 * @Version: 1.0
 */
@Entity
@Data
@Table(name = "comments")
public class CommentDTO {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    private Articles article;

    @Column(name = "created_at")
    private java.sql.Timestamp createdAt;
}