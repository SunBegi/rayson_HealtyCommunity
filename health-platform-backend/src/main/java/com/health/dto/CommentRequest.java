package com.health.dto;

import lombok.Data;

@Data
public class CommentRequest {
    private String content;
    private Long parentId; // 可选，父评论 ID（顶级评论为 null）
    private String url; // 可选，父评论 ID（顶级评论为 null）
    private String location; // 评论发布时的地理位置（如：广东珠海）
}