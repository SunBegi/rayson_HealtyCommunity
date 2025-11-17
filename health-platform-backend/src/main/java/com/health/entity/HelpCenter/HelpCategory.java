package com.health.entity.HelpCenter;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: HelpCategory
 * @Description: 帮助中心分类实体
 * @Date: 2025-08-19
 * @Version: 1.0
 */
@Entity
@Table(name = "help_categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "帮助中心分类")
public class HelpCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "分类ID")
    private Long id;

    @Column(nullable = false, length = 100)
    @Schema(description = "分类名称")
    private String name;

    @Column(length = 500)
    @Schema(description = "分类描述")
    private String description;

    @Column(name = "icon_url", length = 255)
    @Schema(description = "分类图标URL")
    private String iconUrl;

    @Column(name = "sort_order", nullable = false)
    @Schema(description = "排序顺序")
    private Integer sortOrder = 0;

    @Column(nullable = false)
    @Schema(description = "是否启用")
    private Boolean enabled = true;

    @Column(name = "created_at", nullable = false)
    @Schema(description = "创建时间")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Schema(description = "该分类下的帮助文章")
    private List<HelpArticle> articles;

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
