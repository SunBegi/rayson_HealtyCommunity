package com.health.event.base;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 事件基类
 * 所有事件都应该继承这个基类
 */
@Data
public class BaseEvent {
    private final Long articleId;
    private final Long userId;
    private final String eventType;
    private final LocalDateTime timestamp;

    public BaseEvent(Long articleId, Long userId, String eventType) {
        this.articleId = articleId;
        this.userId = userId;
        this.eventType = eventType;
        this.timestamp = LocalDateTime.now();
    }
}