package com.health.repository;

import com.health.dto.CommentDTO;
import com.health.entity.ArticleComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface CommentRepository extends JpaRepository<ArticleComment, Long> {
    boolean existsByArticleIdAndUserId(Long id, Long id1);

    @Query("SELECT COUNT(c) FROM ArticleComment c WHERE c.article.id = :articleId")
    int countByArticleId(@Param("articleId") Long articleId);

    // 获取根评论并按点赞数排序，同时获取所有回复
    @Query("SELECT c FROM ArticleComment c " +
            "JOIN FETCH c.user u " +
            "JOIN FETCH c.article a " +
            "LEFT JOIN FETCH c.replies r " + // 新增：获取评论的回复
            "WHERE a.id = :articleId AND c.parentComment IS NULL " +
            "ORDER BY c.commentLikeCount DESC")
    List<ArticleComment> getRootCommentsByArticleIdOrderByLikeCount(Long articleId);

    // 获取根评论并按时间排序，同时获取所有回复
    @Query("SELECT c FROM ArticleComment c " +
            "JOIN FETCH c.user u " +
            "JOIN FETCH c.article a " +
            "LEFT JOIN FETCH c.replies r " + // 新增：获取评论的回复
            "WHERE a.id = :articleId AND c.parentComment IS NULL " +
            "ORDER BY c.createdAt DESC")
    List<ArticleComment> getRootCommentsByArticleIdOrderByTime(Long articleId);
}
