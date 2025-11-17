package com.health.controller.admin;

import com.health.common.PageResult;
import com.health.common.Result;
import com.health.dto.audit.AuditHistoryDTO;
import com.health.dto.audit.AuditStatisticsDTO;
import com.health.service.Audit.AuditHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Tag(name = "审核历史", description = "审核历史记录相关接口")
@RestController
@RequestMapping("/api/admin/audit")
public class AuditHistoryController {

    private final AuditHistoryService auditHistoryService;

    @Autowired
    public AuditHistoryController(AuditHistoryService auditHistoryService) {
        this.auditHistoryService = auditHistoryService;
    }

    /**
     * 获取审核历史记录列表
     */
    @Operation(summary = "获取审核历史记录", description = "获取系统中的审核历史记录，支持分页和多条件筛选")
    @GetMapping("/history")
    public ResponseEntity<Result<PageResult<AuditHistoryDTO>>> getAuditHistory(
            @Parameter(description = "审核状态筛选") @RequestParam(required = false) String status,
            @Parameter(description = "审核类型筛选(AI/HUMAN)") @RequestParam(required = false) String auditType,
            @Parameter(description = "时间范围筛选(today/week/month)") @RequestParam(required = false) String timeRange,
            @Parameter(description = "审核员ID或姓名筛选") @RequestParam(required = false) String auditor,
            @Parameter(description = "分页参数") @PageableDefault(size = 20, sort = "auditTime", direction = Sort.Direction.DESC) Pageable pageable) {
        
        try {
            PageResult<AuditHistoryDTO> result = auditHistoryService.getAuditHistory(
                    status, auditType, timeRange, auditor, pageable);
            return ResponseEntity.ok(Result.success(result, "获取审核历史成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("获取审核历史失败: " + e.getMessage()));
        }
    }

    /**
     * 获取审核历史统计数据
     */
    @Operation(summary = "获取审核历史统计数据", description = "获取审核历史相关的统计信息，包括总数、AI审核数、人工审核数等")
    @GetMapping("/history/stats")
    public ResponseEntity<Result<AuditStatisticsDTO>> getAuditHistoryStats() {
        try {
            AuditStatisticsDTO stats = auditHistoryService.getAuditHistoryStatistics();
            return ResponseEntity.ok(Result.success(stats, "获取审核统计数据成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("获取审核统计数据失败: " + e.getMessage()));
        }
    }

    /**
     * 导出审核历史记录
     */
    @Operation(summary = "导出审核历史记录", description = "将符合筛选条件的审核历史记录导出为Excel文件")
    @GetMapping("/history/export")
    public void exportAuditHistory(
            @Parameter(description = "审核状态筛选") @RequestParam(required = false) String status,
            @Parameter(description = "审核类型筛选(AI/HUMAN)") @RequestParam(required = false) String auditType,
            @Parameter(description = "时间范围筛选(today/week/month)") @RequestParam(required = false) String timeRange,
            @Parameter(description = "审核员ID或姓名筛选") @RequestParam(required = false) String auditor,
            HttpServletResponse response) throws IOException {
        
        try {
            // 设置响应头信息
            response.setContentType("application/vnd.ms-excel");
            String fileName = "审核历史记录_" + System.currentTimeMillis() + ".xlsx";
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=\"" + new String(fileName.getBytes("UTF-8"), "ISO-8859-1") + "\"");
            
            // 调用服务层导出数据
            auditHistoryService.exportAuditHistory(status, auditType, timeRange, auditor, response.getOutputStream());
            
            response.flushBuffer();
        } catch (Exception e) {
            response.sendError(HttpStatus.INTERNAL_SERVER_ERROR.value(), "导出审核历史失败: " + e.getMessage());
        }
    }

    /**
     * 删除单个审核记录
     */
    @Operation(summary = "删除审核记录", description = "根据ID删除单个审核历史记录")
    @DeleteMapping("/history/{id}")
    public ResponseEntity<Result<Void>> deleteAuditLog(
            @Parameter(description = "审核记录ID") @PathVariable Long id) {
        try {
            auditHistoryService.deleteAuditLog(id);
            return ResponseEntity.ok(Result.success(null, "删除审核记录成功"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("删除审核记录失败: " + e.getMessage()));
        }
    }

    /**
     * 批量删除审核记录
     */
    @Operation(summary = "批量删除审核记录", description = "根据ID列表批量删除审核历史记录")
    @DeleteMapping("/history/batch")
    public ResponseEntity<Result<Void>> deleteAuditLogs(
            @Parameter(description = "审核记录ID列表") @RequestBody List<Long> ids) {
        try {
            if (ids == null || ids.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Result.error("删除ID列表不能为空"));
            }
            auditHistoryService.deleteAuditLogs(ids);
            return ResponseEntity.ok(Result.success(null, "批量删除审核记录成功，共删除 " + ids.size() + " 条记录"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("批量删除审核记录失败: " + e.getMessage()));
        }
    }
}