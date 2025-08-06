package com.health.entity.Audit;

import com.health.enums.CommentAuditStatus;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Data
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 关联评论 ID
    @Column(name = "comment_id")
    private Long commentId;

    // 审核状态
    @Enumerated(EnumType.STRING)
    @Column(name = "audit_status")
    private CommentAuditStatus status;

    // 审核拒绝/备注原因
    @Column(name = "reason")
    private String reason;

    // 审核时间
    @Column(name = "audit_time")
    private LocalDateTime auditTime;

    // 审核人（AI 审核填 -1，人工审核填管理员 ID）
    @Column(name = "auditor_id")
    private Long auditorId;

    // 是否是 AI 审核（true:AI 审核；false:人工审核）
    @Column(name = "is_ai_audit")
    private Boolean isAiAudit;

    // 审核详情（存储 AI 响应、人工操作记录等 JSON 数据）
    @Column(name = "audit_details", columnDefinition = "TEXT")
    private String auditDetails;


}