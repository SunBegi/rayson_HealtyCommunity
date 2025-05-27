package com.health.event.impl;

import com.health.event.base.BaseEvent;
import com.health.enums.EventType;

/**
 * 文章发布事件
 */
public class ArticlePublishEvent extends BaseEvent {
    public ArticlePublishEvent(Long articleId, Long authorId) {
        super(articleId, authorId, EventType.ARTICLE_PUBLISH.name());
    }
}