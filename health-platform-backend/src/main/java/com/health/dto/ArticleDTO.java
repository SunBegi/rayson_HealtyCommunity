package com.health.dto;

import com.health.entity.ArticleMedia;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: ArticleDTO
 * @Description: 文章数据传输类
 * @Date: 2025-03-26 23:16
 * @Version: 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleDTO {
    // 基础字段
    private Long id;
    private String title;
    private String content;
    @Schema(description = "文章分类标签（如营养健康、疾病预防）")
    private List<String> tags;
    private String coverImage; // 添加封面图字段

    private String bgmUrl; // 背景音乐URL（移动端 Feed 使用）

    // 互动数据
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer collection;
    private Integer followCount;

    // 时间信息
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


    // 作者信息
    private AuthorDTO author;

    private List<MediaDTO> media;
    
    // 互动状态（当前用户）
    private Boolean isLiked;
    private Boolean isFollowed;
    private Boolean isCollected;
}