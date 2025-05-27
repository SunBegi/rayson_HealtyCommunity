package com.health.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 文章评论消息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleCommentMessage  {
    private Long articleId;
    private Long userId;
    private String content;
    private Long parentId;
}
