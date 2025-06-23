package com.health.repository;

import com.health.entity.Articles;
import com.health.entity.ArticleCollection;
import com.health.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CollectionRepository extends JpaRepository<ArticleCollection, Long> {
    boolean existsByArticleAndUser(Articles article, User user);

    boolean existsByUserIdAndArticleId(Long userId, Long articleId);

    void deleteByUserIdAndArticleId(Long userId, Long articleId);

    void deleteByArticleAndUser(Articles article, User user);

    boolean existsByArticleIdAndUserId(Long id, Long id1);

    @Query("SELECT COUNT(c) FROM ArticleCollection c WHERE c.article.id = :articleId")
    int countByArticleId(@Param("articleId") Long articleId);
}