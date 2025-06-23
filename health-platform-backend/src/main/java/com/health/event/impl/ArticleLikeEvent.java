package com.health.event.impl;

import com.health.event.base.BaseEvent;
import lombok.Getter;

/**
 * 文章点赞事件
 */
@Getter
public class ArticleLikeEvent extends BaseEvent {
    private final boolean isLiked;
    private final Integer count;

    public ArticleLikeEvent(Long articleId, Long userId, String eventType) {
        super(articleId, userId, eventType);
        this.isLiked = false;
        this.count = 0;
    }

    public ArticleLikeEvent(Long articleId, Long userId, String eventType, boolean isLiked, Integer count) {
        super(articleId, userId, eventType);
        this.isLiked = isLiked;
        this.count = count;
    }
}
