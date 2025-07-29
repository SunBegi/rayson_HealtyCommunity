package com.health.controller.admin;

import com.health.entity.Audit.AuditLog;
import com.health.entity.ArticleComment;
import com.health.enums.CommentAuditStatus;
import com.health.service.Audit.AuditService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@Tag(name = "评论审核", description = "评论审核")
@RestController
@RequestMapping("/api/admin/audit")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    /**
     * 人工审核评论
     */
    @PostMapping("/comments/{commentId}/manual")
    public ResponseEntity<AuditLog> manualAuditComment(
            @PathVariable Long commentId,
            @RequestParam CommentAuditStatus status,
            @RequestParam String reason,
            @RequestParam Long auditorId) {
        
        AuditLog auditLog = auditService.manualAuditComment(commentId, status, reason, auditorId);
        return ResponseEntity.ok(auditLog);
    }

    /**
     * 获取待人工审核的评论（包括AI审核失败和有歧义的）
     */
    @GetMapping("/pending-human")
    public ResponseEntity<Page<ArticleComment>> getPendingHumanAuditComments(Pageable pageable) {
        Page<ArticleComment> comments = auditService.getPendingHumanAuditComments(pageable);
        return ResponseEntity.ok(comments);
    }

    /**
     * 获取需要人工处理的审核日志（拒绝的和有歧义的）
     */
    @GetMapping("/logs/pending-review")
    public ResponseEntity<Page<AuditLog>> getPendingReviewLogs(Pageable pageable) {
        Page<AuditLog> logs = auditService.getPendingManualReviewLogs(pageable);
        return ResponseEntity.ok(logs);
    }

    /**
     * 获取所有审核日志
     */
    @GetMapping("/logs")
    public ResponseEntity<Page<AuditLog>> getAuditLogs(Pageable pageable) {
        Page<AuditLog> logs = auditService.getAuditLogs(pageable);
        return ResponseEntity.ok(logs);
    }

    /**
     * 根据评论ID获取审核历史
     */
    @GetMapping("/comments/{commentId}/history")
    public ResponseEntity<?> getCommentAuditHistory(@PathVariable Long commentId) {
        try {
            var history = auditService.getCommentAuditHistory(commentId);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("获取审核历史失败: " + e.getMessage());
        }
    }
}