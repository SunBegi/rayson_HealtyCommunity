package com.health.message;

import com.health.enums.EventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 文章评论消息
 */
@Data
@NoArgsConstructor

public class ArticleCommentMessage  {
    private Long articleId;
    private Long userId;
    private String content;
    private Long parentId;
    private String operationId;
    private String location; // 评论发布时的地理位置
    private Long timestamp;
    
    public ArticleCommentMessage(Long articleId, Long userId, String content, Long parentId, String operationId) {
        this.articleId = articleId;
        this.userId = userId;
        this.content = content;
        this.parentId = parentId;
        this.operationId = operationId;
        this.timestamp = System.currentTimeMillis();
    }
    
    public ArticleCommentMessage(Long articleId, Long userId, String content, Long parentId, String operationId, String location) {
        this.articleId = articleId;
        this.userId = userId;
        this.content = content;
        this.parentId = parentId;
        this.operationId = operationId;
        this.location = location;
        this.timestamp = System.currentTimeMillis();
    }
}
