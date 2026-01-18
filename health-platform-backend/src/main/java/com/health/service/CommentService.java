package com.health.service;

import com.health.dto.CommentDTO;
import com.health.entity.ArticleComment;
import com.health.repository.CollectionRepository;
import com.health.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: CommentService
 * @Description: 文章评论业务层
 * @Date: 2025-06-01 13:41
 * @Version: 1.0
 */
@Service
public class CommentService {

    @Autowired
    CommentRepository commentRepository;

    public List<ArticleComment> getCommentsByArticleId(Long articleId, String sortField) {
/*        System.out.println("=== 开始获取评论 ===");
        System.out.println("文章ID: " + articleId);
        System.out.println("排序字段: " + sortField);*/

        List<ArticleComment> comments;
        // 根据sortField决定排序方式
        if ("hot".equals(sortField)) {
            comments = commentRepository.getRootCommentsByArticleIdOrderByLikeCount(articleId);
        } else {
            comments = commentRepository.getRootCommentsByArticleIdOrderByTime(articleId);
        }
        
/*
        System.out.println("查询到的评论数量: " + comments.size());
*/
/*        for (ArticleComment comment : comments) {
            System.out.println("评论ID: " + comment.getId() + ", 内容: " + comment.getContent() +
                             ", 回复数量: " + (comment.getReplies() != null ? comment.getReplies().size() : 0));
            if (comment.getReplies() != null && !comment.getReplies().isEmpty()) {
                for (ArticleComment reply : comment.getReplies()) {
                    System.out.println("  - 回复ID: " + reply.getId() + ", 内容: " + reply.getContent());
                }
            }
        }*/
        
        return comments;
    }




}