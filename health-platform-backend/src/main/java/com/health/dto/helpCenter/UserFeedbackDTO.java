package com.health.dto.helpCenter;

import com.health.enums.FeedbackStatus;
import com.health.enums.FeedbackType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author: 黄日盛
 * @ClassName: UserFeedbackDTO
 * @Description: 用户反馈DTO
 * @Date: 2025-08-19
 * @Version: 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户反馈DTO")
public class UserFeedbackDTO {

    @Schema(description = "反馈ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户姓名")
    private String userName;

    @Schema(description = "用户邮箱")
    private String userEmail;

    @Schema(description = "用户手机号")
    private String userPhone;

    @Schema(description = "反馈类型")
    private FeedbackType type;

    @Schema(description = "反馈类型描述")
    private String typeDescription;

    @Schema(description = "反馈标题")
    private String title;

    @Schema(description = "反馈内容")
    private String content;

    @Schema(description = "附件URL列表")
    private String attachmentUrls;

    @Schema(description = "处理状态")
    private FeedbackStatus status;

    @Schema(description = "状态描述")
    private String statusDescription;

    @Schema(description = "管理员回复")
    private String adminReply;

    @Schema(description = "处理管理员ID")
    private Long adminId;

    @Schema(description = "处理管理员姓名")
    private String adminName;

    @Schema(description = "回复时间")
    private LocalDateTime repliedAt;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
