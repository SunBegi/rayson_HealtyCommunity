package com.health.message;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文章发布消息
 */
/*
@Data
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonTypeName("ArticlePublishMessage")
public class ArticlePublishMessage {
    @JsonProperty("articleId")
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Long articleId;

    @JsonProperty("authorId")
    @JsonFormat(shape = JsonFormat.Shape.NUMBER)
    private Long authorId;

    public ArticlePublishMessage() {}

    public ArticlePublishMessage(Long articleId, Long authorId) {
        this.articleId = articleId;
        this.authorId = authorId;
    }
}*/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticlePublishMessage {
    private Long articleId;
    private Long authorId;
}