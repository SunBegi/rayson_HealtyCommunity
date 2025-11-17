package com.health.enums;

/**
 * @Author: 黄日盛
 * @ClassName: FeedbackType
 * @Description: 反馈类型枚举
 * @Date: 2025-08-19
 * @Version: 1.0
 */
public enum FeedbackType {
    BUG_REPORT("问题反馈"),
    FEATURE_REQUEST("功能建议"),
    CONTENT_ISSUE("内容问题"),
    ACCOUNT_ISSUE("账户问题"),
    PAYMENT_ISSUE("支付问题"),
    PERFORMANCE_ISSUE("性能问题"),
    OTHER("其他");

    private final String description;

    FeedbackType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
