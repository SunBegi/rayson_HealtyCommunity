package com.health.service.HelpCenter;

import com.health.common.PageResult;
import com.health.dto.helpCenter.HelpArticleDTO;
import com.health.dto.helpCenter.HelpCategoryDTO;
import com.health.entity.HelpCenter.HelpArticle;
import com.health.entity.HelpCenter.HelpCategory;
import com.health.repository.HelpCenter.HelpArticleRepository;
import com.health.repository.HelpCenter.HelpCategoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Author: 黄日盛
 * @ClassName: HelpCenterService
 * @Description: 帮助中心服务类
 * @Date: 2025-08-19
 * @Version: 1.0
 */
@Service
@Slf4j
public class HelpCenterService {

    @Autowired
    private HelpCategoryRepository helpCategoryRepository;

    @Autowired
    private HelpArticleRepository helpArticleRepository;

    // ==================== 分类相关 ====================

    /**
     * 获取所有启用的分类
     */
    public List<HelpCategoryDTO> getAllCategories() {
        List<HelpCategory> categories = helpCategoryRepository.findByEnabledTrueOrderBySortOrderAsc();
        return categories.stream().map(this::convertToCategoryDTO).collect(Collectors.toList());
    }

    /**
     * 获取分类及其文章数量
     */
    public List<HelpCategoryDTO> getCategoriesWithArticleCount() {
        List<Object[]> results = helpCategoryRepository.findCategoriesWithArticleCount();
        return results.stream().map(result -> {
            HelpCategory category = (HelpCategory) result[0];
            Long articleCount = (Long) result[1];
            HelpCategoryDTO dto = convertToCategoryDTO(category);
            dto.setArticleCount(articleCount);
            return dto;
        }).collect(Collectors.toList());
    }

    // ==================== 文章相关 ====================

    /**
     * 根据分类ID获取文章列表
     */
    public PageResult<HelpArticleDTO> getArticlesByCategory(Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<HelpArticle> articles;
        
        if (categoryId != null && categoryId > 0) {
            articles = helpArticleRepository.findByCategoryIdAndPublishedTrue(categoryId, pageable);
        } else {
            articles = helpArticleRepository.findByPublishedTrue(pageable);
        }
        
        List<HelpArticleDTO> articleDTOs = articles.getContent().stream()
                .map(this::convertToArticleDTO)
                .collect(Collectors.toList());
        
        return new PageResult<>(
                articleDTOs,
                articles.getTotalElements(),
                page,
                size,
                articles.getTotalPages()
        );
    }

    /**
     * 搜索文章
     */
    public PageResult<HelpArticleDTO> searchArticles(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<HelpArticle> articles = helpArticleRepository.searchByKeyword(keyword, pageable);
        
        List<HelpArticleDTO> articleDTOs = articles.getContent().stream()
                .map(this::convertToArticleDTO)
                .collect(Collectors.toList());
        
        return new PageResult<>(
                articleDTOs,
                articles.getTotalElements(),
                page,
                size,
                articles.getTotalPages()
        );
    }

    /**
     * 获取文章详情
     */
    @Transactional
    public HelpArticleDTO getArticleById(Long id) {
        Optional<HelpArticle> articleOpt = helpArticleRepository.findById(id);
        if (articleOpt.isPresent()) {
            HelpArticle article = articleOpt.get();
            // 增加浏览量
            article.incrementViewCount();
            helpArticleRepository.save(article);
            return convertToArticleDTO(article);
        }
        return null;
    }

    /**
     * 获取热门文章
     */
    public List<HelpArticleDTO> getPopularArticles(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<HelpArticle> articles = helpArticleRepository.findPopularArticles(pageable);
        return articles.stream().map(this::convertToArticleDTO).collect(Collectors.toList());
    }

    /**
     * 获取最新文章
     */
    public List<HelpArticleDTO> getLatestArticles(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<HelpArticle> articles = helpArticleRepository.findLatestArticles(pageable);
        return articles.stream().map(this::convertToArticleDTO).collect(Collectors.toList());
    }

    /**
     * 获取置顶文章
     */
    public List<HelpArticleDTO> getPinnedArticles() {
        List<HelpArticle> articles = helpArticleRepository.findPinnedArticles();
        return articles.stream().map(this::convertToArticleDTO).collect(Collectors.toList());
    }

    /**
     * 标记文章为有帮助
     */
    @Transactional
    public boolean markArticleHelpful(Long id) {
        Optional<HelpArticle> articleOpt = helpArticleRepository.findById(id);
        if (articleOpt.isPresent()) {
            HelpArticle article = articleOpt.get();
            article.incrementHelpfulCount();
            helpArticleRepository.save(article);
            return true;
        }
        return false;
    }


    // ==================== 转换方法 ====================

    private HelpCategoryDTO convertToCategoryDTO(HelpCategory category) {
        HelpCategoryDTO dto = new HelpCategoryDTO();
        BeanUtils.copyProperties(category, dto);
        return dto;
    }

    private HelpArticleDTO convertToArticleDTO(HelpArticle article) {
        HelpArticleDTO dto = new HelpArticleDTO();
        BeanUtils.copyProperties(article, dto);
        if (article.getCategory() != null) {
            dto.setCategoryId(article.getCategory().getId());
            dto.setCategoryName(article.getCategory().getName());
        }
        return dto;
    }

}
