package com.health.repository;

import com.health.dto.ArticleDTO;
import com.health.dto.ArticleWithAuthorDTO;
import com.health.entity.Articles;
import io.lettuce.core.dynamic.annotation.Param;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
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
            "WHERE (:authorId IS NULL OR a.author.id = :authorId)")
    Page<Articles> findArticlesFull(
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

    /**
     * 分页查询指定作者的文章
     */
    @Query("SELECT a FROM Articles a WHERE a.author.id = :authorId")
    Page<Articles> findByAuthorId(@Param("authorId") Long authorId, Pageable pageable);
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
    Articles fetchArticleWithAuthor(@Param("id") Long id);

    /** 详情页用：一次性加载文章 + 作者 + 媒体，避免 LazyInitializationException（不 FETCH tags 以免多 bag 报错） */
    @Query("SELECT DISTINCT a FROM Articles a " +
            "LEFT JOIN FETCH a.author " +
            "LEFT JOIN FETCH a.media " +
            "WHERE a.id = :id")
    Optional<Articles> findByIdWithMediaAndAuthor(@Param("id") Long id);


    /******************管理端业务*********************/
    @Query(
        value = "SELECT DISTINCT a FROM Articles a " +
            "LEFT JOIN FETCH a.tags " +
            "LEFT JOIN FETCH a.media " +
                "LEFT JOIN FETCH a.author ",
        countQuery = "SELECT COUNT(DISTINCT a) FROM Articles a"
           )
    Page<Articles> findAdminArticlesFull(Pageable pageable); //获取文章


    @Query(
        value = "SELECT DISTINCT a FROM Articles a " +
            "LEFT JOIN FETCH a.tags " +
            "LEFT JOIN FETCH a.media " +
            "LEFT JOIN FETCH a.author " +
            "WHERE (:startTime IS NULL OR a.createdAt >= :startTime) " +
                "AND (:endTime IS NULL OR a.createdAt <= :endTime)",
        countQuery = "SELECT COUNT(DISTINCT a) FROM Articles a " +
                     "WHERE (:startTime IS NULL OR a.createdAt >= :startTime) " +
                     "AND (:endTime IS NULL OR a.createdAt <= :endTime)"
    )
    Page<Articles> findAdminArticlesFullByDateRange(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable
    );
    @Query("select t from Tags t ")
    Page<Articles> findArticlesTag(Pageable pageable); // 获取文章分类

    // 修复：获取所有文章（用于文章管理页面）
    // 注意：由于存在多对多/一对多关联，这里必须使用 DISTINCT，并为 countQuery 单独指定去重统计，
    // 否则 total 会因为关联表产生重复记录而大于真实文章数量。
    @Query(
        value = "SELECT DISTINCT a FROM Articles a " +
            "LEFT JOIN FETCH a.tags " +
            "LEFT JOIN FETCH a.media " +
                "LEFT JOIN FETCH a.author ",
        countQuery = "SELECT COUNT(DISTINCT a) FROM Articles a"
    )
    Page<Articles> findAllArticlesForManagement(Pageable pageable);

    // 新增：根据标签筛选文章
    // 同样需要 DISTINCT + 专门的 countQuery 来保证 total 真实
    @Query(
        value = "SELECT DISTINCT a FROM Articles a " +
            "INNER JOIN FETCH a.tags t " +
            "LEFT JOIN FETCH a.media " +
            "LEFT JOIN FETCH a.author " +
                "WHERE t.name = :tagName",
        countQuery = "SELECT COUNT(DISTINCT a) FROM Articles a JOIN a.tags t WHERE t.name = :tagName"
    )
    Page<Articles> findArticlesByTag(@Param("tagName") String tagName, Pageable pageable);
    
    /**
     * 统计指定时间范围内创建的文章数量
     */
    @Query("SELECT COUNT(a) FROM Articles a WHERE a.createdAt BETWEEN :startTime AND :endTime")
    Long countByCreatedAtBetween(@Param("startTime") LocalDateTime startTime, 
                                 @Param("endTime") LocalDateTime endTime);
    
    /**
     * 按日期分组统计文章数量（最近7天）
     */
    @Query(value = "SELECT DATE_FORMAT(created_at, '%m-%d') as date, COUNT(*) as count " +
           "FROM articles " +
           "WHERE created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
           "GROUP BY DATE(created_at) " +
           "ORDER BY DATE(created_at) ASC", nativeQuery = true)
    List<Object[]> countArticlesGroupByDate();
    
    /**
     * 获取Top N文章（按阅读量+点赞数排序）
     */
    @Query("SELECT a FROM Articles a " +
           "WHERE (a.viewCount > 0 OR a.likeCount > 0) " +
           "ORDER BY (COALESCE(a.viewCount, 0) + COALESCE(a.likeCount, 0)) DESC")
    List<Articles> findTopArticlesByViewsAndLikes(Pageable pageable);
    // 在 ArticleRepository 中替换原 getArticlesById 方法
    @Query("SELECT DISTINCT a FROM Articles a " +
            "LEFT JOIN FETCH a.tags t " +  // 加载文章标签
            "LEFT JOIN FETCH a.media m " +  // 加载文章媒体
            "LEFT JOIN FETCH a.author u " +  // 加载文章作者
            "WHERE a.id = :articleId")  // 按文章ID筛选
    Optional<Articles> findArticleWithDetailsById(@Param("articleId") Long articleId);
}
