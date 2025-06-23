package com.health.event.impl;

import com.health.event.base.BaseEvent;
import com.health.enums.EventType;

/**
 * 文章收藏事件
 */
public class ArticleCollectEvent extends BaseEvent {
    private final boolean isCollect;
    private final Integer count;

    public ArticleCollectEvent(Long articleId, Long userId, String eventType) {
        super(articleId, userId, eventType);
        this.isCollect = false;
        this.count = 0;
    }

    public ArticleCollectEvent(Long articleId, Long userId, String eventType, boolean isLiked, Integer count) {
        super(articleId, userId, eventType);
        this.isCollect = isLiked;
        this.count = count;
    }
}
