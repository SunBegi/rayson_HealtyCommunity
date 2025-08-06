package com.health.repository.Audit;

import com.health.entity.ArticleComment;
import com.health.enums.CommentAuditStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ArticleCommentRepository extends JpaRepository<ArticleComment, Long> {

    // 根据审核状态分页查询评论
    Page<ArticleComment> findByAuditStatus(CommentAuditStatus status, Pageable pageable);

    // 查询特定状态的评论
    @Query("SELECT c FROM ArticleComment c " +
            "LEFT JOIN FETCH c.user " +
            "LEFT JOIN FETCH c.article " +
            "WHERE c.auditStatus IN :statuses")
    Page<ArticleComment> findByAuditStatusIn(Pageable pageable, CommentAuditStatus... statuses);

    // 批量更新评论状态（逻辑删除）
    @Modifying
    @Transactional
    @Query("UPDATE ArticleComment c SET c.deleted = true WHERE c.id IN :ids")
    void markCommentsAsDeleted(@Param("ids") List<Long> ids);

    // 根据文章ID查询评论
    Page<ArticleComment> findByArticleId(Long articleId, Pageable pageable);


    // 根据用户ID查询评论
    Page<ArticleComment> findByUserId(Long userId, Pageable pageable);
}