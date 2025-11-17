package com.health.dto.audit;

/**
 * @Author: 黄日盛
 * @ClassName: AuditStatisticsDTO
 * @Description: 审核统计
 * @Date: 2025-08-03 15:52
 * @Version: 1.0
 */

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "审核统计数据")
public class AuditStatisticsDTO {

    @Schema(description = "AI审核中的评论数量")
    private Long aiProcessing;

    @Schema(description = "待人工审核的评论数量")
    private Long pendingHuman;

    @Schema(description = "今日审核通过的评论数量")
    private Long approvedToday;

    @Schema(description = "今日审核拒绝的评论数量")
    private Long rejectedToday;

    @Schema(description = "总体审核通过率（百分比）")
    private Double approvalRate;

    @Schema(description = "今日总审核数量")
    private Long totalAuditedToday;

    @Schema(description = "总体通过的评论数量")
    private Long totalApproved;

    @Schema(description = "总体拒绝的评论数量")
    private Long totalRejected;

    @Schema(description = "总体审核失败数量（系统/AI异常）")
    private Long totalFailed;

    @Schema(description = "总体审核数量")
    private Long totalAudited;
    @Schema(description = "总审核记录数")
    private Long total;

    @Schema(description = "AI审核总数")
    private Long aiAudit;

    @Schema(description = "人工审核总数")
    private Long humanAudit;

    @Schema(description = "AI审核占比(百分比)")
    private Double aiPercent;

    @Schema(description = "人工审核占比(百分比)")
    private Double humanPercent;

    @Schema(description = "今日审核总数")
    private Long today;
    public AuditStatisticsDTO() {
        this.aiProcessing = 0L;
        this.pendingHuman = 0L;
        this.approvedToday = 0L;
        this.rejectedToday = 0L;
        this.approvalRate = 100.0; // 默认100%通过率
        this.totalAuditedToday = 0L;
        this.totalApproved = 0L;
        this.totalRejected = 0L;
        this.totalFailed = 0L;
        this.totalAudited = 0L;
    }

    public void calculateTotalAudited() {
        this.totalAuditedToday = this.approvedToday + this.rejectedToday;
    }

    public void calculateApprovalRate() {
        // 注意：这个方法只计算今日审核通过率，不影响总体通过率
        // 总体通过率由服务层手动设置
        if (this.totalAuditedToday > 0) {
            double todayApprovalRate = (double) this.approvedToday / this.totalAuditedToday * 100;
            // 不覆盖已设置的总体通过率，只在没有设置时才使用今日数据
            if (this.approvalRate == null || this.approvalRate == 100.0) {
                this.approvalRate = Math.round(todayApprovalRate * 100.0) / 100.0;
            }
        }
        // 如果没有今日数据且没有设置总体通过率，保持默认值100%
    }
}