package com.health.enums;

public enum CommentAuditStatus {
    PENDING("待审核"),       // 用户提交后初始状态
    APPROVED("已通过"),      // AI/人工审核通过，正常展示
    REJECTED("已拒绝"),      // AI/人工审核拒绝，需隐藏/删除
    PENDING_HUMAN("待人工审核"), // AI 无法判定，需人工介入
    FAILED("审核失败");      // AI 审核调用异常等故障状态

    private final String description;

    CommentAuditStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}