package com.health.repository;

import com.health.dto.KnowledgeCardDTO;
import com.health.entity.KnowledgeCards;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface KnowledgeCardsRepository extends JpaRepository<KnowledgeCards, Long> {

    // 使用JOIN FETCH直接加载关联实体，避免使用COLLECT
    @Query("SELECT k FROM KnowledgeCards k " +
            "LEFT JOIN FETCH k.categories " + // 新增FETCH categories关联
            "LEFT JOIN FETCH k.recommendedCards reco " +
            "LEFT JOIN FETCH reco.targetCard " +
            "ORDER BY k.id DESC")
    Page<KnowledgeCards> getAllKnowledgeCards(Pageable pageable);

    @Query("SELECT k FROM KnowledgeCards k " +
            "LEFT JOIN FETCH k.categories " + // 新增FETCH categories关联
            "LEFT JOIN FETCH k.recommendedCards reco " +
            "LEFT JOIN FETCH reco.targetCard " +
            "WHERE k.categories.id = :categoryId " +
            "ORDER BY k.id DESC")
    Page<KnowledgeCards> getAllKnowledgeCardsByCategoryId(
            Integer categoryId,
            Pageable pageable
    );

}