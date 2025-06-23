package com.health.message;

import com.health.enums.EventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/*
*
 * 文章点赞消息
*/
@Data
@NoArgsConstructor
@AllArgsConstructor
/*@JsonTypeInfo(
        use = JsonTypeInfo.Id.CLASS,
        include = JsonTypeInfo.As.PROPERTY,
        property = "@class"
)*/
/*@JsonTypeName("ArticleLikeMessage")*/
public class ArticleLikeMessage {
    private Long articleId;
    private Long userId;
    private Boolean isLike;
    private String operationId;
    private EventType eventType;
    private Long timestamp;
    public ArticleLikeMessage(Long articleId, Long userId, boolean isLike, String operationId, EventType eventType) {
        this.articleId = articleId;
        this.userId = userId;
        this.isLike = isLike;
        this.operationId =operationId;
        this.eventType =eventType;
        this.timestamp= System.currentTimeMillis();
    }
}
