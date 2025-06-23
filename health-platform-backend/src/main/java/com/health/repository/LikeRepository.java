package com.health.repository;

import com.health.entity.ArticleLike;
import com.health.entity.Articles;
import com.health.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<ArticleLike, Long> {
    boolean existsByArticleAndUser(Articles article, User user);

    // 查询某用户是否已点赞某文章
    Optional<ArticleLike> findByArticleIdAndUserId(Long articleId, Long userId);
    // 查询该点赞记录是否存在
    boolean existsByArticleIdAndUserId(Long articleId, Long userId);

    void deleteByArticleIdAndUserId(Long articleId, Long userId);

    void deleteByArticleAndUser(Articles article, User user);

    @Query("SELECT COUNT(l) FROM ArticleLike l WHERE l.article.id = :articleId")
    int countByArticleId(@Param("articleId") Long articleId);
}