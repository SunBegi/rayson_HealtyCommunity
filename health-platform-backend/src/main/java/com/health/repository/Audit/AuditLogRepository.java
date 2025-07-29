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
}