package com.health.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

/**
 * @Author: 黄日盛
 * @ClassName: ArticleMedia
 * @Description: 媒体实体类（图片和视频）
 * @Date: 2025-03-25 12:03
 * @Version: 1.0
 * @ManyToMany关联的标签中间表会自动由JPA管理，删除文章时会自动清理关联关系，无需额外处理。
 */
@Entity
@Data
@Table(name = "article_media")
public class ArticleMedia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id", nullable = false)
    @JsonIgnore // 阻止序列化该字段
    private Articles article;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MediaType type;

    @Column(nullable = false)
    private String url;

    private String poster;


    private Integer sortOrder;

/*兼容大小写，可以添加 @JsonCreator 注解：*/
    public enum MediaType {
        IMAGE, VIDEO;

    }
}