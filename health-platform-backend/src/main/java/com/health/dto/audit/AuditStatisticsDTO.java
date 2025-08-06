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

    @Schema(description = "今日审核通过率（百分比）")
    private Double approvalRate;

    @Schema(description = "今日总审核数量")
    private Long totalAuditedToday;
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
        this.approvalRate = 0.0;
        this.totalAuditedToday = 0L;
    }

    public void calculateTotalAudited() {
        this.totalAuditedToday = this.approvedToday + this.rejectedToday;
    }

    public void calculateApprovalRate() {
        if (this.totalAuditedToday > 0) {
            this.approvalRate = (double) this.approvedToday / this.totalAuditedToday * 100;
            this.approvalRate = Math.round(this.approvalRate * 100.0) / 100.0;
        } else {
            this.approvalRate = 0.0;
        }
    }
}