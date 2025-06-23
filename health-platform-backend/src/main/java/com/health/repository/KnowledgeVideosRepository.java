package com.health.repository;

import com.health.entity.KnowledgeCards;
import com.health.entity.KnowledgeVideos;
import org.apache.ibatis.annotations.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface KnowledgeVideosRepository extends JpaRepository<KnowledgeVideos ,Integer> {
    @Query("select k from KnowledgeVideos k")
    Page<KnowledgeVideos> getAllKnowledgeVideos(Pageable pageable);
    @Query("select k from KnowledgeVideos k where k.categories.id =:categoryId")
    Page<KnowledgeVideos> getAllKnowledgeVideosByCategoryId(@Param("categoryId") Integer categoryId, Pageable pageable);
}
