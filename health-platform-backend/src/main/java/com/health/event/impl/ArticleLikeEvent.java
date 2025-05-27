package com.health.event.impl;

import com.health.event.base.BaseEvent;
import com.health.enums.EventType;

/**
 * 文章点赞事件
 */
public class ArticleLikeEvent extends BaseEvent {
    public ArticleLikeEvent(Long articleId, Long userId) {
        super(articleId, userId, EventType.LIKE.name());
    }
}
