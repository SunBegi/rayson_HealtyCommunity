package com.health.event.impl;

import com.health.event.base.BaseEvent;
import com.health.enums.EventType;

/**
 * 文章收藏事件
 */
public class ArticleCollectEvent extends BaseEvent {
    public ArticleCollectEvent(Long articleId, Long userId) {
        super(articleId, userId, EventType.COLLECT.name());
    }
}
