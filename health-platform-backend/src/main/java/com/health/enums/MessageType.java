package com.health.enums;

/**
 * 消息类型枚举
 */
public enum MessageType {
    LIKE("点赞"),
    COMMENT("评论"),
    FOLLOW("关注"),
    COLLECT("收藏"),
    ARTICLE_UPDATE("文章更新");

    private final String description;

    MessageType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
