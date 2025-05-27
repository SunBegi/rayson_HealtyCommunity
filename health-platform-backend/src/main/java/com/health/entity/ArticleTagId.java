package com.health.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.Objects;

/**
 * @Author: 黄日盛
 * @ClassName: AeticleTag
 * @Description: 文章类别和文章，关联实体
 * @Date: 2025-03-24 16:12
 * @Version: 1.0
 */
@Embeddable
public class ArticleTagId implements Serializable {
    private Long articleId; // 对应 article_id 列
    private Long tagId;     // 对应 tag_id 列

    // 必须实现 equals 和 hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ArticleTagId that = (ArticleTagId) o;
        return Objects.equals(articleId, that.articleId) && Objects.equals(tagId, that.tagId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(articleId, tagId);
    }
}