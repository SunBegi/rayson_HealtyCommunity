package com.health.dto;

import com.health.entity.Articles;
import com.health.entity.User;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: 黄日盛
 * @ClassName: Comment
 * @Description: 评论实体类
 * @Date: 2025-05-12 21:19
 * @Version: 1.0
 */

@Data
public class CommentDTO {

    private Long id;
    private Long articleId;
    private Long userId;
    private Long parentId;
    private String content;
    private String nickname;
    private String avatar;
    private String location;
    private Long commentLikeCount;
    private String url;
    private LocalDateTime createdAt;
    public CommentDTO(Long id, Long articleId, Long userId,
                      Long parentId, String content, String nickname,
                      String avatar, String location, Long commentLikeCount,
                      String url, LocalDateTime createdAt) {
        this.id = id;
        this.articleId = articleId;
        this.userId = userId;
        this.parentId = parentId;
        this.content = content;
        this.nickname = nickname;
        this.avatar = avatar;
        this.location = location;
        this.commentLikeCount = commentLikeCount;
        this.url = url;
        this.createdAt = LocalDateTime.now();
    }
}