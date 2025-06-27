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

        // 根据sortField决定排序方式
        if ("hot".equals(sortField)) {
            return commentRepository.getRootCommentsByArticleIdOrderByLikeCount(articleId);
        } else {
            return commentRepository.getRootCommentsByArticleIdOrderByTime(articleId);
        }
    }
/*************************管理端*************************/
    /**
     * 文章审核
     * @param sortField
     * @return
     */
/*    public List<ArticleComment> getCommentsReview(String sortField) {

    }*/
}