package com.health.event.impl;

import com.health.event.base.BaseEvent;
import com.health.enums.EventType;
import lombok.Getter;

/**
 * 文章评论事件
 */
@Getter
public class ArticleCommentEvent extends BaseEvent {
    private final String content;
    private final Long parentId;

    public ArticleCommentEvent(Long articleId, Long userId, String content, Long parentId) {
        super(articleId, userId, EventType.COMMENT.name());
        this.content = content;
        this.parentId = parentId;
    }

}
