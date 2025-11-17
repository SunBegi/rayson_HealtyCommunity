package com.health.controller.admin;

import com.health.common.Result;
import com.health.service.Admin.AdminAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理端数据分析控制器
 * 提供平台数据分析、用户行为分析、内容效果分析等功能
 */
@RestController
@RequestMapping("/api/admin/analytics")
@Tag(name = "管理员数据分析", description = "数据分析中心相关接口")
@Slf4j
public class AdminAnalyticsController {

    @Autowired
    private AdminAnalyticsService adminAnalyticsService;

    /**
     * 获取平台概览统计
     */
    @Operation(summary = "获取平台概览统计", description = "获取平台的核心指标概览，包括用户数、内容数、活跃度等")
    @GetMapping("/overview")
    public ResponseEntity<Result<Map<String, Object>>> getPlatformOverview(
            @Parameter(description = "时间周期", example = "month") 
            @RequestParam(defaultValue = "month") String period) {
        try {
            Map<String, Object> overview = adminAnalyticsService.getPlatformOverview(period);
            return ResponseEntity.ok(Result.success(overview, "获取平台概览成功"));
        } catch (Exception e) {
            log.error("获取平台概览失败", e);
            return ResponseEntity.ok(Result.error("获取平台概览失败: " + e.getMessage()));
        }
    }

    /**
     * 获取用户行为分析数据
     */
    @Operation(summary = "获取用户行为分析", description = "获取用户活跃度、留存率、参与度等行为分析数据")
    @GetMapping("/user-behavior")
    public ResponseEntity<Result<Map<String, Object>>> getUserBehaviorAnalysis(
            @Parameter(description = "分析类型", example = "activity") 
            @RequestParam(defaultValue = "activity") String type,
            @Parameter(description = "时间周期", example = "month") 
            @RequestParam(defaultValue = "month") String period) {
        try {
            Map<String, Object> analysis = adminAnalyticsService.getUserBehaviorAnalysis(type, period);
            return ResponseEntity.ok(Result.success(analysis, "获取用户行为分析成功"));
        } catch (Exception e) {
            log.error("获取用户行为分析失败", e);
            return ResponseEntity.ok(Result.error("获取用户行为分析失败: " + e.getMessage()));
        }
    }

    /**
     * 获取内容效果分析
     */
    @Operation(summary = "获取内容效果分析", description = "获取文章、视频等内容的效果分析数据")
    @GetMapping("/content")
    public ResponseEntity<Result<Map<String, Object>>> getContentAnalysis(
            @Parameter(description = "时间周期", example = "month") 
            @RequestParam(defaultValue = "month") String period) {
        try {
            Map<String, Object> analysis = adminAnalyticsService.getContentAnalysis(period);
            return ResponseEntity.ok(Result.success(analysis, "获取内容分析成功"));
        } catch (Exception e) {
            log.error("获取内容分析失败", e);
            return ResponseEntity.ok(Result.error("获取内容分析失败: " + e.getMessage()));
        }
    }

    /**
     * 获取内容科普贡献看板
     */
    @Operation(summary = "获取内容科普贡献看板", description = "获取文章/视频新增、总量，近7天发布趋势，表现最佳Top N")
    @GetMapping("/content-contribution")
    public ResponseEntity<Result<Map<String, Object>>> getContentContributionDashboard() {
        try {
            Map<String, Object> dashboard = adminAnalyticsService.getContentContributionDashboard();
            return ResponseEntity.ok(Result.success(dashboard, "获取内容科普贡献看板成功"));
        } catch (Exception e) {
            log.error("获取内容科普贡献看板失败", e);
            return ResponseEntity.ok(Result.error("获取内容科普贡献看板失败: " + e.getMessage()));
        }
    }

    /**
     * 获取健康数据洞察
     */
    @Operation(summary = "获取健康数据洞察", description = "获取用户健康数据的深度分析和洞察")
    @GetMapping("/health-insights")
    public ResponseEntity<Result<Map<String, Object>>> getHealthInsights(
            @Parameter(description = "时间周期", example = "month") 
            @RequestParam(defaultValue = "month") String period) {
        try {
            Map<String, Object> insights = adminAnalyticsService.getHealthInsights(period);
            return ResponseEntity.ok(Result.success(insights, "获取健康数据洞察成功"));
        } catch (Exception e) {
            log.error("获取健康数据洞察失败", e);
            return ResponseEntity.ok(Result.error("获取健康数据洞察失败: " + e.getMessage()));
        }
    }

    /**
     * 获取AI智能分析报告
     */
    @Operation(summary = "获取AI智能分析报告", description = "获取基于AI算法的智能分析报告和建议")
    @GetMapping("/ai-insights")
    public ResponseEntity<Result<Map<String, Object>>> getAIAnalysisReport() {
        try {
            Map<String, Object> report = adminAnalyticsService.getAIAnalysisReport();
            return ResponseEntity.ok(Result.success(report, "获取AI分析报告成功"));
        } catch (Exception e) {
            log.error("获取AI分析报告失败", e);
            return ResponseEntity.ok(Result.error("获取AI分析报告失败: " + e.getMessage()));
        }
    }

    /**
     * 获取趋势预测数据
     */
    @Operation(summary = "获取趋势预测", description = "获取基于历史数据的趋势预测分析")
    @GetMapping("/predictions")
    public ResponseEntity<Result<Map<String, Object>>> getTrendPredictions(
            @Parameter(description = "预测类型", example = "all") 
            @RequestParam(defaultValue = "all") String type) {
        try {
            Map<String, Object> predictions = adminAnalyticsService.getTrendPredictions(type);
            return ResponseEntity.ok(Result.success(predictions, "获取趋势预测成功"));
        } catch (Exception e) {
            log.error("获取趋势预测失败", e);
            return ResponseEntity.ok(Result.error("获取趋势预测失败: " + e.getMessage()));
        }
    }

    /**
     * 获取实时统计数据
     */
    @Operation(summary = "获取实时统计", description = "获取当前实时的统计数据")
    @GetMapping("/realtime")
    public ResponseEntity<Result<Map<String, Object>>> getRealTimeStats() {
        try {
            Map<String, Object> stats = adminAnalyticsService.getRealTimeStats();
            return ResponseEntity.ok(Result.success(stats, "获取实时统计成功"));
        } catch (Exception e) {
            log.error("获取实时统计失败", e);
            return ResponseEntity.ok(Result.error("获取实时统计失败: " + e.getMessage()));
        }
    }

    /**
     * 采纳AI建议
     */
    @Operation(summary = "采纳AI建议", description = "采纳或拒绝AI分析报告中的建议")
    @PostMapping("/ai-insights/implement")
    public ResponseEntity<Result<String>> implementAISuggestion(
            @RequestBody Map<String, Object> request) {
        try {
            Long insightId = Long.valueOf(request.get("insightId").toString());
            String action = request.get("action").toString();
            
            adminAnalyticsService.implementAISuggestion(insightId, action);
            return ResponseEntity.ok(Result.success("AI建议处理成功"));
        } catch (Exception e) {
            log.error("处理AI建议失败", e);
            return ResponseEntity.ok(Result.error("处理AI建议失败: " + e.getMessage()));
        }
    }

    /**
     * 生成分析报告
     */
    @Operation(summary = "生成分析报告", description = "生成自定义的数据分析报告")
    @PostMapping("/generate-report")
    public ResponseEntity<Result<Map<String, Object>>> generateReport(
            @RequestBody Map<String, Object> options) {
        try {
            Map<String, Object> report = adminAnalyticsService.generateReport(options);
            return ResponseEntity.ok(Result.success(report, "生成报告成功"));
        } catch (Exception e) {
            log.error("生成报告失败", e);
            return ResponseEntity.ok(Result.error("生成报告失败: " + e.getMessage()));
        }
    }

    /**
     * 获取数据导出
     */
    @Operation(summary = "导出数据", description = "导出指定类型的分析数据")
    @GetMapping("/export")
    public ResponseEntity<Result<Map<String, Object>>> exportData(
            @Parameter(description = "导出类型", example = "overview") 
            @RequestParam String type,
            @Parameter(description = "时间周期", example = "month") 
            @RequestParam(defaultValue = "month") String period,
            @Parameter(description = "导出格式", example = "excel") 
            @RequestParam(defaultValue = "excel") String format) {
        try {
            Map<String, Object> exportResult = adminAnalyticsService.exportData(type, period, format);
            return ResponseEntity.ok(Result.success(exportResult, "数据导出成功"));
        } catch (Exception e) {
            log.error("数据导出失败", e);
            return ResponseEntity.ok(Result.error("数据导出失败: " + e.getMessage()));
        }
    }

    /**
     * 获取数据对比分析
     */
    @Operation(summary = "获取对比分析", description = "获取不同时间段的数据对比分析")
    @GetMapping("/comparison")
    public ResponseEntity<Result<Map<String, Object>>> getComparisonAnalysis(
            @Parameter(description = "对比类型", example = "period") 
            @RequestParam String type,
            @Parameter(description = "基准周期", example = "month") 
            @RequestParam String basePeriod,
            @Parameter(description = "对比周期", example = "last_month") 
            @RequestParam String comparePeriod) {
        try {
            Map<String, Object> comparison = adminAnalyticsService.getComparisonAnalysis(type, basePeriod, comparePeriod);
            return ResponseEntity.ok(Result.success(comparison, "获取对比分析成功"));
        } catch (Exception e) {
            log.error("获取对比分析失败", e);
            return ResponseEntity.ok(Result.error("获取对比分析失败: " + e.getMessage()));
        }
    }

    /**
     * 获取异常检测报告
     */
    @Operation(summary = "获取异常检测", description = "获取数据异常检测和预警信息")
    @GetMapping("/anomaly-detection")
    public ResponseEntity<Result<Map<String, Object>>> getAnomalyDetection() {
        try {
            Map<String, Object> anomalies = adminAnalyticsService.getAnomalyDetection();
            return ResponseEntity.ok(Result.success(anomalies, "获取异常检测成功"));
        } catch (Exception e) {
            log.error("获取异常检测失败", e);
            return ResponseEntity.ok(Result.error("获取异常检测失败: " + e.getMessage()));
        }
    }

    /**
     * 获取关键业务指标
     */
    @Operation(summary = "获取关键业务指标", description = "获取用户满意度、文章浏览量、AI响应率、新用户增长率等关键业务指标")
    @GetMapping("/business-metrics")
    public ResponseEntity<Result<Map<String, Object>>> getBusinessMetrics() {
        try {
            Map<String, Object> metrics = adminAnalyticsService.getBusinessMetrics();
            return ResponseEntity.ok(Result.success(metrics, "获取关键业务指标成功"));
        } catch (Exception e) {
            log.error("获取关键业务指标失败", e);
            return ResponseEntity.ok(Result.error("获取关键业务指标失败: " + e.getMessage()));
        }
    }
}
