package com.health.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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

    public ArticleLikeMessage(Long articleId, Long userId, boolean isLike) {
        this.articleId = articleId;
        this.userId = userId;
        this.isLike = isLike;
    }
}
