package com.health.entity;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(name = "article_tags")
public class ArticleTag implements Serializable { // 修正类名拼写

    @EmbeddedId
    private ArticleTagId id; // 使用复合主键

    @ManyToOne
    @MapsId("articleId") // 映射到复合主键的 articleId 字段
    @JoinColumn(name = "article_id") // 对应数据库列名
    private Articles articles;

    @ManyToOne
    @MapsId("tagId") // 映射到复合主键的 tagId 字段
    @JoinColumn(name = "tag_id") // 对应数据库列名
    private Tags tags;

    // 其他字段（如创建时间等，可选）
    // 必须有无参构造方法
    public ArticleTag() {}
}