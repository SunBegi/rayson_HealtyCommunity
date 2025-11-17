package com.health.repository;

import com.health.entity.KnowledgeVideos;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface KnowledgeVideosRepository extends JpaRepository<KnowledgeVideos, Long> {
    @Query("SELECT k FROM KnowledgeVideos k " +
            "LEFT JOIN FETCH k.categories " +
            "ORDER BY k.id DESC")
    Page<KnowledgeVideos> getAllKnowledgeVideos(Pageable pageable);

    @Query("SELECT k FROM KnowledgeVideos k " +
            "LEFT JOIN FETCH k.categories " +
            "WHERE k.categories.id = :categoryId " +
            "ORDER BY k.id DESC")
    Page<KnowledgeVideos> getAllKnowledgeVideosByCategoryId(@Param("categoryId") Integer categoryId, Pageable pageable);
    
    /**
     * 根据分类ID统计视频数量
     */
    @Query("SELECT COUNT(k) FROM KnowledgeVideos k WHERE k.categories.id = :categoryId")
    long countByCategoryId(@Param("categoryId") int categoryId);
    
    /**
     * 根据分类ID删除视频
     */
    @Modifying
    @Query("DELETE FROM KnowledgeVideos k WHERE k.categories.id = :categoryId")
    void deleteByCategoryId(@Param("categoryId") int categoryId);
    
    /**
     * 根据标题搜索视频
     */
    @Query("SELECT k FROM KnowledgeVideos k " +
            "LEFT JOIN FETCH k.categories " +
            "WHERE k.title LIKE %:keyword% " +
            "ORDER BY k.id DESC")
    Page<KnowledgeVideos> searchByTitle(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 根据分类ID和标题搜索视频
     */
    @Query("SELECT k FROM KnowledgeVideos k " +
            "LEFT JOIN FETCH k.categories " +
            "WHERE k.categories.id = :categoryId AND k.title LIKE %:keyword% " +
            "ORDER BY k.id DESC")
    Page<KnowledgeVideos> searchByCategoryAndTitle(@Param("categoryId") Integer categoryId, @Param("keyword") String keyword, Pageable pageable);
}
