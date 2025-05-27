package com.health.enums;

/**
 * 事件类型枚举
 */
public enum EventType {
    // 正向操作（触发通知）
    LIKE("点赞", true),
    COMMENT("评论", true),
    FOLLOW("关注", true),
    COLLECT("收藏", true),
    ARTICLE_PUBLISH("文章发布", true),

    // 反向操作（不触发通知）
    UNLIKE("取消点赞", false),
    DELETE_COMMENT("删除评论", false),
    UNFOLLOW("取消关注", false),
    UNCOLLECT("取消收藏", false);


    private final String description;
    private final boolean shouldNotify; // 是否触发通知

    EventType(String description, boolean shouldNotify) {
        this.description = description;
        this.shouldNotify = shouldNotify;
    }

    public String getDescription() {
        return description;
    }

    public boolean shouldNotify() {
        return shouldNotify;
    }
}