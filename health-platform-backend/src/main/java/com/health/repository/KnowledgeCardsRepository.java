package com.health.repository;

import com.health.entity.KnowledgeCards;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface KnowledgeCardsRepository extends JpaRepository<KnowledgeCards, Long> {

    // 简化查询，只加载必要的分类信息
    @Query("SELECT k FROM KnowledgeCards k " +
            "LEFT JOIN FETCH k.categories " +
            "ORDER BY k.id DESC")
    Page<KnowledgeCards> getAllKnowledgeCards(Pageable pageable);

    @Query("SELECT k FROM KnowledgeCards k " +
            "LEFT JOIN FETCH k.categories " +
            "WHERE k.categories.id = :categoryId " +
            "ORDER BY k.id DESC")
    Page<KnowledgeCards> getAllKnowledgeCardsByCategoryId(
            Integer categoryId,
            Pageable pageable
    );

    // 统计查询方法
    @Query("SELECT SUM(k.views) FROM KnowledgeCards k")
    Long getTotalViews();

    @Query(value = "SELECT c.name, COUNT(k.id) FROM knowledge_cards k " +
            "JOIN categories c ON k.category_id = c.id " +
            "GROUP BY c.id, c.name " +
            "ORDER BY COUNT(k.id) DESC " +
            "LIMIT 1", nativeQuery = true)
    Object[] getMostPopularCategory();
    
    /**
     * 根据分类ID统计卡片数量
     */
    @Query("SELECT COUNT(k) FROM KnowledgeCards k WHERE k.categories.id = :categoryId")
    long countByCategoryId(@Param("categoryId") int categoryId);
    
    /**
     * 根据分类ID删除卡片
     */
    @Modifying
    @Query("DELETE FROM KnowledgeCards k WHERE k.categories.id = :categoryId")
    void deleteByCategoryId(@Param("categoryId") int categoryId);
    
    /**
     * 根据标题搜索卡片
     */
    @Query("SELECT k FROM KnowledgeCards k " +
            "LEFT JOIN FETCH k.categories " +
            "WHERE k.title LIKE %:keyword% " +
            "ORDER BY k.id DESC")
    Page<KnowledgeCards> searchByTitle(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 根据分类ID和标题搜索卡片
     */
    @Query("SELECT k FROM KnowledgeCards k " +
            "LEFT JOIN FETCH k.categories " +
            "WHERE k.categories.id = :categoryId AND k.title LIKE %:keyword% " +
            "ORDER BY k.id DESC")
    Page<KnowledgeCards> searchByCategoryAndTitle(@Param("categoryId") Integer categoryId, @Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 获取Top N卡片（按阅读量排序）
     */
    @Query("SELECT k FROM KnowledgeCards k " +
           "WHERE k.views > 0 " +
           "ORDER BY k.views DESC")
    java.util.List<KnowledgeCards> findTopCardsByViews(Pageable pageable);

}