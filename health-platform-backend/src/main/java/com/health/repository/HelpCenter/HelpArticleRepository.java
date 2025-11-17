package com.health.repository.HelpCenter;

import com.health.entity.HelpCenter.HelpArticle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: HelpArticleRepository
 * @Description: 帮助中心文章Repository
 * @Date: 2025-08-19
 * @Version: 1.0
 */
@Repository
public interface HelpArticleRepository extends JpaRepository<HelpArticle, Long> {

    /**
     * 根据分类ID查询已发布的文章，按置顶和排序顺序排列
     */
    @Query("SELECT a FROM HelpArticle a WHERE a.category.id = :categoryId AND a.published = true ORDER BY a.pinned DESC, a.sortOrder ASC, a.createdAt DESC")
    Page<HelpArticle> findByCategoryIdAndPublishedTrue(@Param("categoryId") Long categoryId, Pageable pageable);

    /**
     * 查询所有已发布的文章，按置顶和排序顺序排列
     */
    @Query("SELECT a FROM HelpArticle a WHERE a.published = true ORDER BY a.pinned DESC, a.sortOrder ASC, a.createdAt DESC")
    Page<HelpArticle> findByPublishedTrue(Pageable pageable);

    /**
     * 根据标题搜索已发布的文章
     */
    @Query("SELECT a FROM HelpArticle a WHERE a.published = true AND (a.title LIKE %:keyword% OR a.content LIKE %:keyword%) ORDER BY a.pinned DESC, a.viewCount DESC")
    Page<HelpArticle> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    /**
     * 查询热门文章（按浏览量排序）
     */
    @Query("SELECT a FROM HelpArticle a WHERE a.published = true ORDER BY a.viewCount DESC")
    List<HelpArticle> findPopularArticles(Pageable pageable);

    /**
     * 查询最新文章
     */
    @Query("SELECT a FROM HelpArticle a WHERE a.published = true ORDER BY a.createdAt DESC")
    List<HelpArticle> findLatestArticles(Pageable pageable);

    /**
     * 查询置顶文章
     */
    @Query("SELECT a FROM HelpArticle a WHERE a.published = true AND a.pinned = true ORDER BY a.sortOrder ASC")
    List<HelpArticle> findPinnedArticles();

    /**
     * 统计分类下的文章数量
     */
    Long countByCategoryIdAndPublishedTrue(Long categoryId);

    /**
     * 统计总文章数量
     */
    Long countByPublishedTrue();
}
