package com.health.dto.helpCenter;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author: 黄日盛
 * @ClassName: HelpArticleDTO
 * @Description: 帮助中心文章DTO
 * @Date: 2025-08-19
 * @Version: 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "帮助中心文章DTO")
public class HelpArticleDTO {

    @Schema(description = "文章ID")
    private Long id;

    @Schema(description = "文章标题")
    private String title;

    @Schema(description = "文章内容")
    private String content;

    @Schema(description = "文章摘要")
    private String summary;

    @Schema(description = "浏览次数")
    private Long viewCount;

    @Schema(description = "有帮助的次数")
    private Long helpfulCount;

    @Schema(description = "排序顺序")
    private Integer sortOrder;

    @Schema(description = "是否发布")
    private Boolean published;

    @Schema(description = "是否置顶")
    private Boolean pinned;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "作者ID")
    private Long authorId;

    @Schema(description = "作者姓名")
    private String authorName;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
