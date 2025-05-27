package com.health.message;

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
}