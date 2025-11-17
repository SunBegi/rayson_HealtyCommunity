package com.health.entity.HelpCenter;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * @Author: 黄日盛
 * @ClassName: HelpArticle
 * @Description: 帮助中心文章实体
 * @Date: 2025-08-19
 * @Version: 1.0
 */
@Entity
@Table(name = "help_articles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "帮助中心文章")
public class HelpArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "文章ID")
    private Long id;

    @Column(nullable = false, length = 200)
    @Schema(description = "文章标题")
    private String title;

    @Column(columnDefinition = "TEXT")
    @Schema(description = "文章内容")
    private String content;

    @Column(length = 500)
    @Schema(description = "文章摘要")
    private String summary;

    @Column(name = "view_count", nullable = false)
    @Schema(description = "浏览次数")
    private Long viewCount = 0L;

    @Column(name = "helpful_count", nullable = false)
    @Schema(description = "有帮助的次数")
    private Long helpfulCount = 0L;

    @Column(name = "sort_order", nullable = false)
    @Schema(description = "排序顺序")
    private Integer sortOrder = 0;

    @Column(nullable = false)
    @Schema(description = "是否发布")
    private Boolean published = true;

    @Column(nullable = false)
    @Schema(description = "是否置顶")
    private Boolean pinned = false;

    @Column(name = "created_at", nullable = false)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    @Schema(description = "所属分类")
    private HelpCategory category;

    @Column(name = "author_id")
    @Schema(description = "作者ID（管理员ID）")
    private Long authorId;

    @Column(name = "author_name", length = 100)
    @Schema(description = "作者姓名")
    private String authorName;

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // 业务方法
    public void incrementViewCount() {
        this.viewCount++;
    }

    public void incrementHelpfulCount() {
        this.helpfulCount++;
    }
}
