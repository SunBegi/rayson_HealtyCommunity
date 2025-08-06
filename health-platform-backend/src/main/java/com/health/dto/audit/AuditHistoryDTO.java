package com.health.dto.audit;

/**
 * @Author: 黄日盛
 * @ClassName: AuditHistoryDTO
 * @Description: 审核历史记录详情
 * @Date: 2025-08-04 08:57
 * @Version: 1.0
 */
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AuditHistoryDTO {
    private Long id; // 审核记录ID
    private String commentContent; // 评论内容
    private String status; // 审核状态（对应 CommentAuditStatus）
    private String result; // 审核结果（通过/拒绝/待定）
    private String reason; // 审核原因
    private Boolean isAiAudit; // 是否AI审核
    private Long auditorId; // 审核员ID
    private String auditorName; // 审核员姓名（从Admin表获取）
    private String auditorAvatar; // 审核员头像（从Admin表获取）
    private Long userId; // 评论用户ID
    private String userName; // 评论用户昵称
    private Long articleId; // 关联文章ID
    private String articleTitle; // 关联文章标题
    private Long commentId; // 评论ID
    private LocalDateTime auditTime; // 审核时间
}