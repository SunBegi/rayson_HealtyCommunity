package com.health.repository.Audit;

import com.health.entity.Audit.AuditLog;
import com.health.enums.CommentAuditStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // 根据评论ID查询审核历史
    List<AuditLog> findByCommentIdOrderByAuditTimeDesc(Long commentId);

    // 查询特定状态的审核日志（用于管理端显示）
    Page<AuditLog> findByStatusInOrderByAuditTimeDesc(List<CommentAuditStatus> statuses, Pageable pageable);

    // 查询指定时间范围内的审核日志
    @Query("SELECT al FROM AuditLog al WHERE al.auditTime BETWEEN :startTime AND :endTime ORDER BY al.auditTime DESC")
    Page<AuditLog> findByAuditTimeBetween(@Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime,
                                         Pageable pageable);

    // 查询需要人工处理的审核日志（拒绝的和有歧义的）
    @Query("SELECT al FROM AuditLog al WHERE al.status IN ('REJECTED', 'PENDING_HUMAN', 'FAILED') ORDER BY al.auditTime DESC")
    Page<AuditLog> findPendingManualReviewLogs(Pageable pageable);

    // 在AuditLogRepository中
    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.status = :status AND a.auditTime BETWEEN :start AND :end")
    Long countByStatusAndAuditTimeBetween(@Param("status") CommentAuditStatus status,
                                          @Param("start") LocalDateTime start,
                                          @Param("end") LocalDateTime end);


    // 根据审核类型（AI/人工）和时间范围查询
    Page<AuditLog> findByIsAiAuditAndAuditTimeBetween(Boolean isAiAudit, LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    // 根据审核状态查询
    Page<AuditLog> findByStatus(CommentAuditStatus status, Pageable pageable);

    Page<AuditLog> findByStatusAndAuditTimeBetween(CommentAuditStatus status, LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    long countByIsAiAudit(boolean b);

    Long countByAuditTimeBetween(LocalDateTime todayStart, LocalDateTime todayEnd);

    Long countByStatus(CommentAuditStatus commentAuditStatus);

    // 根据审核类型查询
    Page<AuditLog> findByIsAiAudit(Boolean isAiAudit, Pageable pageable);

    // 根据审核状态和审核类型查询
    Page<AuditLog> findByStatusAndIsAiAudit(CommentAuditStatus status, Boolean isAiAudit, Pageable pageable);

    // 根据审核状态、审核类型和时间范围查询
    @Query("SELECT al FROM AuditLog al WHERE al.status = :status AND al.isAiAudit = :isAiAudit AND al.auditTime BETWEEN :startTime AND :endTime ORDER BY al.auditTime DESC")
    Page<AuditLog> findByStatusAndIsAiAuditAndAuditTimeBetween(
            @Param("status") CommentAuditStatus status,
            @Param("isAiAudit") Boolean isAiAudit,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    // 根据审核员ID查询
    Page<AuditLog> findByAuditorId(Long auditorId, Pageable pageable);

    // 根据审核员ID和时间范围查询
    @Query("SELECT al FROM AuditLog al WHERE al.auditorId = :auditorId AND al.auditTime BETWEEN :startTime AND :endTime ORDER BY al.auditTime DESC")
    Page<AuditLog> findByAuditorIdAndAuditTimeBetween(
            @Param("auditorId") Long auditorId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    // 根据审核状态和审核员ID查询
    Page<AuditLog> findByStatusAndAuditorId(CommentAuditStatus status, Long auditorId, Pageable pageable);

    // 根据审核类型和审核员ID查询
    Page<AuditLog> findByIsAiAuditAndAuditorId(Boolean isAiAudit, Long auditorId, Pageable pageable);
}