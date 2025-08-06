package com.health.repository;

import com.health.entity.Tags;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface TagRepository extends JpaRepository<Tags, Long> {

    // 获取所有标签
    @Query("SELECT t FROM Tags t ORDER BY t.name")
    List<Tags> findAllOrderByName();

    // 获取标签及其文章数量
    @Query("SELECT t.name, COUNT(at.articles.id) as articleCount " +
            "FROM Tags t " +
            "LEFT JOIN ArticleTag at ON t.id = at.tags.id " +
            "GROUP BY t.id, t.name " +
            "ORDER BY t.name")
    List<Object[]> findTagsWithArticleCount();

    // 根据名称查找标签
    Optional<Tags> findByName(String name);


}