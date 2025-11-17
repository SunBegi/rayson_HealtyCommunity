package com.health.enums;

/**
 * @Author: 黄日盛
 * @ClassName: FeedbackStatus
 * @Description: 反馈状态枚举
 * @Date: 2025-08-19
 * @Version: 1.0
 */
public enum FeedbackStatus {
    PENDING("待处理"),
    IN_PROGRESS("处理中"),
    REPLIED("已回复"),
    RESOLVED("已解决"),
    CLOSED("已关闭");

    private final String description;

    FeedbackStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
