package com.health.repository;

import com.health.dto.CommentDTO;
import com.health.entity.ArticleComment;
import com.health.enums.CommentAuditStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface CommentRepository extends JpaRepository<ArticleComment, Long> {
    boolean existsByArticleIdAndUserId(Long id, Long id1);

    // 只统计已通过审核且未删除的评论
    @Query("SELECT COUNT(c) FROM ArticleComment c WHERE c.article.id = :articleId " +
           "AND c.auditStatus = 'APPROVED' AND c.deleted = false")
    int countByArticleId(@Param("articleId") Long articleId);

    // 获取根评论并按点赞数排序，同时获取已通过审核的回复
    @Query("SELECT DISTINCT c FROM ArticleComment c " +
            "JOIN FETCH c.user u " +
            "JOIN FETCH c.article a " +
            "LEFT JOIN FETCH c.replies r " +
            "WHERE a.id = :articleId AND c.parentComment IS NULL " +
            "AND (c.auditStatus = 'APPROVED' OR c.auditStatus = 'PENDING') " + // 显示已通过和待审核的
            "AND c.deleted = false " +
            "AND (r IS NULL OR (r.auditStatus = 'APPROVED' AND r.deleted = false)) " +
            "ORDER BY c.commentLikeCount DESC")
    List<ArticleComment> getRootCommentsByArticleIdOrderByLikeCount(Long articleId);

    // 获取根评论并按时间排序，同时获取已通过审核的回复
    @Query("SELECT DISTINCT c FROM ArticleComment c " +
            "JOIN FETCH c.user u " +
            "JOIN FETCH c.article a " +
            "LEFT JOIN FETCH c.replies r " +
            "WHERE a.id = :articleId AND c.parentComment IS NULL " +
            "AND (c.auditStatus = 'APPROVED' OR c.auditStatus = 'PENDING') " + // 显示已通过和待审核的
            "AND c.deleted = false " +
            "AND (r IS NULL OR (r.auditStatus = 'APPROVED' AND r.deleted = false)) " +
            "ORDER BY c.createdAt DESC")
    List<ArticleComment> getRootCommentsByArticleIdOrderByTime(Long articleId);

    // 根据审核状态分页查询评论
    Page<ArticleComment> findByAuditStatusIn(List<CommentAuditStatus> auditStatuses, Pageable pageable);

    // 根据单个审核状态分页查询评论
    Page<ArticleComment> findByAuditStatus(CommentAuditStatus auditStatus, Pageable pageable);

    // 在CommentRepository中
    @Query("SELECT COUNT(c) FROM ArticleComment c WHERE c.auditStatus = :status")
    Long countByAuditStatus(@Param("status") CommentAuditStatus status);

    @Query("SELECT c FROM ArticleComment c WHERE " +
            "(:auditStatus IS NULL OR c.auditStatus = :auditStatus) AND " +
            "c.auditStatus IN ('PENDING_HUMAN', 'FAILED', 'REJECTED') " +
            "ORDER BY c.createdAt DESC")
    Page<ArticleComment> findPendingCommentsWithFilter(@Param("auditStatus") CommentAuditStatus auditStatus,
                                                       Pageable pageable);
}
