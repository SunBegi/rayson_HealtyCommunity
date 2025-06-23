package com.health.message;

import com.health.enums.EventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 收藏消息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleCollectionMessage {
    private Long articleId;
    private Long userId;
    private Boolean isCollect;
    private String operationId;
    private EventType eventType;
    private Long timestamp;

    public ArticleCollectionMessage(Long articleId, Long userId,
                                    Boolean isCollect, String operationId,
                                    EventType eventType) {
        this.articleId = articleId;
        this.userId = userId;
        this.isCollect = isCollect;
        this.operationId = operationId;
        this.eventType = eventType;
        this.timestamp = System.currentTimeMillis();
    }
}