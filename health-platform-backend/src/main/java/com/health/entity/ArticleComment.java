package com.health.entity;

/**
 * @Author: 黄日盛
 * @ClassName: comment
 * @Description: 用户评论实体类
 * @Date: 2025-05-12 21:35
 * @Version: 1.0
 */
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "article_comments")
public class ArticleComment {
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @JsonIgnore // 关键修改：添加JsonIgnore避免循环引用
    private ArticleComment parentComment; // 父评论关联

    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ArticleComment> replies = new ArrayList<>(); // 子评论列表

    @JoinColumn(name = "location")
    private String location;

    @JoinColumn(name = "url")
    private String url;

    @JoinColumn(name = "commentLikeCount")
    private Long commentLikeCount;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}