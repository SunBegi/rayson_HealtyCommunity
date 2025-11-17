package com.health.service.Audit;

import com.health.common.PageResult;
import com.health.dto.audit.ArticleCommentAuditDTO;
import com.health.entity.ArticleComment;
import com.health.entity.Audit.AuditLog;
import com.health.enums.CommentAuditStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.concurrent.CompletableFuture;

public interface AuditService {

    /**
     * AI 自动审核评论
     * @param comment 待审核评论实体
     * @return 审核日志（含状态、原因等）
     */
    CompletableFuture<AuditLog> autoAuditComment(ArticleComment comment);

    /**
     * 人工审核评论
     * @param commentId 评论 ID
     * @param status 目标状态（APPROVED/REJECTED 等）
     * @param reason 审核原因（拒绝时必填）
     * @param auditorId 审核人 ID（管理员 ID）
     * @return 审核后日志
     */
    AuditLog manualAuditComment(Long commentId, CommentAuditStatus status, String reason, Long auditorId);


    /**
     * 查询待人工审核的评论列表
     * @param pageable 分页参数
     * @return 评论分页数据
     */
    PageResult<ArticleCommentAuditDTO> getPendingHumanAuditComments(Pageable pageable, String auditStatus);

    /**
     * 按审核状态查询评论（通用方法，支持任意状态包括FAILED）
     * @param pageable 分页参数
     * @param auditStatus 审核状态（可选，为空时查询所有可操作状态）
     * @return 评论分页数据
     */
    PageResult<ArticleCommentAuditDTO> getCommentsByAuditStatus(Pageable pageable, String auditStatus);

    /**
     * 查询审核日志（支持按状态、时间筛选）
     * @param pageable 分页参数
     * @return 审核日志分页数据
     */
    Page<AuditLog> getAuditLogs(Pageable pageable);

    /**
     * 查询需要人工处理的审核日志（拒绝的和有歧义的）
     * @param pageable 分页参数
     * @return 需要人工处理的审核日志
     */
    Page<AuditLog> getPendingManualReviewLogs(Pageable pageable);

    /**
     * 获取评论的审核历史
     * @param commentId 评论ID
     * @return 审核历史列表
     */
    java.util.List<AuditLog> getCommentAuditHistory(Long commentId);
}