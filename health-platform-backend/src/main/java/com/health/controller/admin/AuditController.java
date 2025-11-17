package com.health.controller.admin;

import com.baidu.aip.contentcensor.AipContentCensor;
import com.health.annotation.AdminOperationLog;
import com.health.common.PageResult;
import com.health.common.Result;
import com.health.dto.audit.ArticleCommentAuditDTO;
import com.health.dto.audit.AuditStatisticsDTO;
import com.health.entity.Articles;
import com.health.entity.Audit.AuditLog;
import com.health.enums.CommentAuditStatus;
import com.health.service.ArticleService;
import com.health.service.Audit.Impl.AuditServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.SystemProperties;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@Tag(name = "评论审核", description = "评论审核")
@RestController
@RequestMapping("/api/admin/audit")
public class AuditController {

    private final AuditServiceImpl auditService;

    @Autowired
    ArticleService articleService;

    public AuditController(AuditServiceImpl auditService) {
        this.auditService = auditService;
    }


    /**
     * 人工审核评论
     */
    @Operation(summary = "人工审核评论", description = "根据评论ID对评论进行人工审核，设置审核状态、原因和审核人ID")
    @PostMapping("/comments/{commentId}/manual")
    @AdminOperationLog(
        actionType = "AUDIT",
        actionDetail = "人工审核评论, ID: #{#commentId}, 状态: #{#status}, 原因: #{#reason}",
        targetType = "COMMENT",
        targetIdParam = "commentId"
    )
    public ResponseEntity<Result<AuditLog>> manualAuditComment(
            @PathVariable Long commentId,
            @RequestParam CommentAuditStatus status,
            @RequestParam String reason,
            @RequestParam Long adminId) {

        try {
            AuditLog auditLog = auditService.manualAuditComment(commentId, status, reason, adminId);
            return ResponseEntity.ok(Result.success(auditLog, "审核操作成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("审核操作失败: " + e.getMessage()));
        }
    }

    /**
     * 获取待人工审核的评论（包括AI审核失败和有歧义的）
     */
    @Operation(summary = "获取待人工审核的评论", description = "获取需要人工审核的评论列表，包括AI审核失败和有歧义的评论，支持分页和排序")
    @GetMapping("/pending-human")
    public ResponseEntity<Result<PageResult<ArticleCommentAuditDTO>>> getPendingHumanAuditComments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String auditStatus  // 新增筛选参数
    ) {
        try {
            // 创建 Pageable
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);

            // 传递筛选参数到Service
            PageResult<ArticleCommentAuditDTO> result = auditService.getPendingHumanAuditComments(pageable, auditStatus);
            return ResponseEntity.ok(Result.success(result, "获取待审核评论成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("获取待审核评论失败: " + e.getMessage()));
        }
    }

    /**
     * 获取需要人工处理的审核日志（拒绝的和有歧义的）
     */
    @Operation(summary = "获取待处理的审核日志", description = "获取需要人工处理的审核日志列表，包括拒绝的和有歧义的审核记录，支持分页")
    @GetMapping("/logs/pending-review")
    public ResponseEntity<Result<Page<AuditLog>>> getPendingReviewLogs(Pageable pageable) {
        try {
            Page<AuditLog> logs = auditService.getPendingManualReviewLogs(pageable);
            return ResponseEntity.ok(Result.success(logs, "获取待处理审核日志成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("获取待处理审核日志失败: " + e.getMessage()));
        }
    }

    /**
     * 获取所有审核日志
     */
    @Operation(summary = "获取所有审核日志", description = "获取系统中所有的审核日志记录，支持分页")
    @GetMapping("/logs")
    public ResponseEntity<Result<Page<AuditLog>>> getAuditLogs(Pageable pageable) {
        try {
            Page<AuditLog> logs = auditService.getAuditLogs(pageable);
            return ResponseEntity.ok(Result.success(logs, "获取审核日志成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("获取审核日志失败: " + e.getMessage()));
        }
    }

    /**
     * 根据评论ID获取审核历史
     */
    @Operation(summary = "获取评论的审核历史", description = "根据评论ID查询该评论的所有审核历史记录")
    @GetMapping("/comments/{commentId}/history")
    public ResponseEntity<Result<?>> getCommentAuditHistory(@PathVariable Long commentId) {
        try {
            var history = auditService.getCommentAuditHistory(commentId);
            return ResponseEntity.ok(Result.success(history, "获取审核历史成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("获取审核历史失败: " + e.getMessage()));
        }
    }

    @Operation(summary = "测试审核API", description = "测试百度内容审核API是否正常工作，使用测试文本进行验证")
    @GetMapping("/test-audit-api")
    public ResponseEntity<Result<String>> testAuditApi() {
        try {
            AipContentCensor client = auditService.getBaiduClient();
            JSONObject response = client.textCensorUserDefined("测试内容");
            return ResponseEntity.ok(Result.success("API测试成功: " + response.toString(), "API测试成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("API测试失败: " + e.getMessage()));
        }
    }

    /**
     * 清理Redis缓存（测试用）
     */
    @Operation(summary = "清理Redis缓存", description = "根据文章ID清理该文章在Redis中的缓存，主要用于测试环境")
    @PostMapping("/clearCache/{articleId}")
    @AdminOperationLog(
        actionType = "UPDATE",
        actionDetail = "清理文章缓存, 文章ID: #{#articleId}",
        targetType = "ARTICLE",
        targetIdParam = "articleId"
    )
    public ResponseEntity<Result> clearCache(@PathVariable Long articleId) {
        try {
            articleService.clearRedisCache(articleId);
            return ResponseEntity.ok(Result.success("缓存清理成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("缓存清理失败: " + e.getMessage()));
        }
    }

    /**
     * 按审核状态查询评论（通用接口，支持任意状态包括FAILED）
     */
    @Operation(summary = "按状态查询评论", description = "根据审核状态查询评论列表，支持所有状态（包括FAILED），可以对这些评论进行操作")
    @GetMapping("/comments")
    public ResponseEntity<Result<PageResult<ArticleCommentAuditDTO>>> getCommentsByAuditStatus(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) String auditStatus  // 审核状态筛选（可选）
    ) {
        try {
            // 创建 Pageable
            Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);

            // 调用新的通用查询方法
            PageResult<ArticleCommentAuditDTO> result = auditService.getCommentsByAuditStatus(pageable, auditStatus);
            return ResponseEntity.ok(Result.success(result, "获取评论列表成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("获取评论列表失败: " + e.getMessage()));
        }
    }

    /**
     * 获取审核统计数据
     */
    @Operation(summary = "获取审核统计数据", description = "获取审核相关的统计信息，包括各种状态的评论数量和今日审核情况")
    @GetMapping("/statistics")
    public ResponseEntity<Result<AuditStatisticsDTO>> getAuditStatistics() {
        try {
            AuditStatisticsDTO statistics = auditService.getAuditStatistics();
            return ResponseEntity.ok(Result.success(statistics, "获取审核统计成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("获取审核统计失败: " + e.getMessage()));
        }
    }
}