package com.health.entity;

/**
 * @Author: 黄日盛
 * @ClassName: comment
 * @Description: 用户评论实体类
 * @Date: 2025-05-12 21:35
 * @Version: 1.0
 */
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.health.enums.CommentAuditStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@Table(name = "article_comments")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = {"user", "article", "parentComment", "replies"})
@EqualsAndHashCode(exclude = {"user", "article", "parentComment", "replies"})
public class ArticleComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Articles article;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @JsonBackReference // 避免循环引用，表示关系的反向部分
    private ArticleComment parentComment;

    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // 表示关系的正向部分，会序列化replies
    private List<ArticleComment> replies = new ArrayList<>();

    @Column(name = "location")
    private String location;

    @Column(name = "url")
    private String url;

    @Column(name = "images", columnDefinition = "TEXT")
    private String images; // JSON格式存储图片URL列表，如：["/files/comment/xxx.jpg", "/files/comment/yyy.jpg"]

    @Column(name = "comment_like_count", columnDefinition = "BIGINT DEFAULT 0")
    private Long commentLikeCount = 0L;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = true)
    private LocalDateTime updatedAt;

    @Column(name = "audit_status", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private CommentAuditStatus auditStatus;

    @Column(name = "audit_reason", columnDefinition = "TEXT")
    private String auditReason;

    @Column(name = "audit_time")
    private LocalDateTime auditTime;

    @Column(name = "auditor_id")
    private Long auditorId;

    @Column(name = "is_ai_audit", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean isAiAudit = false;

    @Column(name = "review_count", columnDefinition = "INT DEFAULT 0")
    private Integer reviewCount = 0;

    @Column(name = "deleted", columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean deleted = false;

    // 添加业务方法
    public void addReply(ArticleComment reply) {
        reply.setParentComment(this);
        this.replies.add(reply);
    }

    public void removeReply(ArticleComment reply) {
        reply.setParentComment(null);
        this.replies.remove(reply);
    }

    public void approve() {
        this.auditStatus = CommentAuditStatus.APPROVED;
        this.auditTime = LocalDateTime.now();
    }

    public void reject(String reason) {
        this.auditStatus = CommentAuditStatus.REJECTED;
        this.auditReason = reason;
        this.auditTime = LocalDateTime.now();
    }

    public void markForHumanReview() {
        this.auditStatus = CommentAuditStatus.PENDING_HUMAN;
        this.auditTime = LocalDateTime.now();
    }

    public boolean isApproved() {
        return CommentAuditStatus.APPROVED.equals(this.auditStatus);
    }

    public boolean isRejected() {
        return CommentAuditStatus.REJECTED.equals(this.auditStatus);
    }

    public boolean isPendingHumanReview() {
        return CommentAuditStatus.PENDING_HUMAN.equals(this.auditStatus);
    }

    // 判断评论是否可见（已通过审核且未删除）
    public boolean isVisible() {
        return isApproved() && !Boolean.TRUE.equals(deleted);
    }
}
