package com.health.repository;

import com.health.dto.ArticleWithAuthorDTO;
import com.health.entity.Articles;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


/*
* 基于 Spring Data JPA 编写的数据访问层接口，
* 用于对 Article 实体进行数据库操作。
* 它扩展了 JpaRepository，
* 从而继承了 Spring Data JPA 提供的一系列默认 CRUD 方法和分页功能。
* */
@Repository
public interface ArticleRepository extends JpaRepository<Articles,Long>, JpaSpecificationExecutor<Articles> {
    // 使用 JOIN FETCH 加载所有关联数据
    @Query("SELECT a FROM Articles a " +
            "LEFT JOIN FETCH a.tags " +
            "LEFT JOIN FETCH a.media " +
            "LEFT JOIN FETCH a.author " +
            "WHERE (:mainTag IS NULL OR a.mainTag = :mainTag) " +
            "AND (:authorId IS NULL OR a.author.id = :authorId)")
    Page<Articles> findArticlesFull(
            @Param("mainTag") String mainTag,
            @Param("authorId") Long authorId,
            Pageable pageable
    );

    // 方法 1: 使用 Spring Data JPA 自动生成查询
    /*List<Articles> findByAuthorId(Long authorId, Sort sort );*/
    @Query("SELECT a FROM Articles a " +
            "JOIN FETCH a.author " + // 确保加载作者
            "LEFT JOIN FETCH a.tags " + // 使用LEFT JOIN，允许文章没有标签
            "LEFT JOIN FETCH a.media " + // 使用LEFT JOIN，允许文章没有媒体
            "WHERE a.author.id = :authorId " +
            "ORDER BY a.createdAt DESC")
    List<Articles> findByAuthorId(@Param("authorId") Long authorId );
    // 使用 JPQL 查询直接投影所需字段
    @Query("SELECT new com.health.dto.ArticleWithAuthorDTO(a.id, a.title, a.author.id, a.author.nickname) " +
            "FROM Articles a " +
            "WHERE a.id = :articleId")
    Optional<ArticleWithAuthorDTO> findArticleWithAuthor(@Param("articleId") Long articleId);

    // 方法 2: 或使用自定义 JPQL 查询（可选）
/*    @Query("SELECT a FROM Articles a WHERE a.author.id = :authorId")
    List<Articles> findArticlesByAuthorId(@Param("authorId") Long authorId);*/

    //  正确查询方法（无@Modifying）
    @Query("SELECT a FROM Articles a WHERE a.author.id = :authorId AND a.id = :articleId")
    Optional<Articles> findByAuthorIdAndId(@Param("authorId") Long authorId,
                                           @Param("articleId") Long articleId);

    // 正确删除方法（使用@Modifying）
    @Modifying
    @Transactional
    @Query("DELETE FROM Articles a WHERE a.author.id = :authorId AND a.id = :articleId")
    int deleteByAuthorAndArticle(@Param("authorId") Long authorId,
                                 @Param("articleId") Long articleId);

    @Query("SELECT a FROM Articles a LEFT JOIN FETCH a.author WHERE a.id = :id")
    Optional<Articles> findByIdWithAuthor(@Param("id") Long id);
    
    @Query("SELECT a FROM Articles a LEFT JOIN FETCH a.author ORDER BY a.createdAt DESC")
    Page<Articles> findAllWithAuthor(Pageable pageable);
    
    @Query("SELECT a FROM Articles a LEFT JOIN FETCH a.author ORDER BY a.likeCount DESC")
    Page<Articles> findAllOrderByLikeCount(Pageable pageable);

    @Query("SELECT a FROM Articles a LEFT JOIN FETCH a.author WHERE a.id = :id")
    Articles fetchArticleWithAuthor(@Param("id") Long id);


}
