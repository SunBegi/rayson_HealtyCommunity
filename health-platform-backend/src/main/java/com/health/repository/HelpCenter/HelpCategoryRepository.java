package com.health.repository.HelpCenter;

import com.health.entity.HelpCenter.HelpCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: HelpCategoryRepository
 * @Description: 帮助中心分类Repository
 * @Date: 2025-08-19
 * @Version: 1.0
 */
@Repository
public interface HelpCategoryRepository extends JpaRepository<HelpCategory, Long> {

    /**
     * 查询启用的分类，按排序顺序排列
     */
    List<HelpCategory> findByEnabledTrueOrderBySortOrderAsc();

    /**
     * 查询所有分类，按排序顺序排列
     */
    List<HelpCategory> findAllByOrderBySortOrderAsc();

    /**
     * 根据名称查询分类
     */
    HelpCategory findByName(String name);

    /**
     * 查询分类及其文章数量
     */
    @Query("SELECT c, COUNT(a) FROM HelpCategory c LEFT JOIN c.articles a WHERE c.enabled = true AND (a.published = true OR a IS NULL) GROUP BY c ORDER BY c.sortOrder ASC")
    List<Object[]> findCategoriesWithArticleCount();
}
