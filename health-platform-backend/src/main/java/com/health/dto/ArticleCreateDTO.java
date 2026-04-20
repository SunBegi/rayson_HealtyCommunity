package com.health.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * @Author: 黄日盛
 * @ClassName: ArticleCreateDTO
 * @Description: 创建文章数据传输类
 * @Date: 2025-04-02 11:26
 * @Version: 1.0
 */
@Data
public class ArticleCreateDTO {
    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题最长100字符")
    private String title;

    // 内容改为可选，不再强制要求
    @Size(max = 5000, message = "内容最长5000字符")
    private String content;


    private String coverImage; // 封面图URL（可选）

    private String bgmUrl; // 背景音乐URL（移动端 Feed 使用，PC 端不展示）

    @Valid
    private List<MediaDTO> media; // 媒体列表

    private List<String> tags; // 标签集合

    // 作者信息不需要在此DTO中，从Token获取
}