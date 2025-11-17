package com.health.service.Admin;

import com.health.dto.admin.CreateKnowledgeCardRequest;
import com.health.dto.admin.CreateKnowledgeVideoRequest;
import com.health.dto.admin.UpdateKnowledgeCardRequest;
import com.health.dto.admin.UpdateKnowledgeVideoRequest;
import com.health.entity.Categories;
import com.health.entity.KnowledgeCards;
import com.health.entity.KnowledgeVideos;
import com.health.repository.CategoriesRepository;
import com.health.repository.KnowledgeCardsRepository;
import com.health.repository.KnowledgeVideosRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: 黄日盛
 * @ClassName: AdminHealthScienceService
 * @Description: 管理端健康科普服务
 * @Date: 2025-01-16 16:30
 * @Version: 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminHealthScienceService {

    private final KnowledgeCardsRepository knowledgeCardsRepository;
    private final KnowledgeVideosRepository knowledgeVideosRepository;
    private final CategoriesRepository categoriesRepository;

    /**
     * 获取健康科普统计数据
     */
    public Map<String, Object> getHealthScienceStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        try {
            // 获取卡片总数
            long totalCards = knowledgeCardsRepository.count();
            statistics.put("totalCards", totalCards);
            
            // 获取视频总数
            long totalVideos = knowledgeVideosRepository.count();
            statistics.put("totalVideos", totalVideos);
            
            // 获取分类总数
            long totalCategories = categoriesRepository.count();
            statistics.put("totalCategories", totalCategories);
            
            // 获取总浏览量（卡片）
            Long totalViews = knowledgeCardsRepository.getTotalViews();
            statistics.put("totalViews", totalViews != null ? totalViews : 0L);
            
            // 计算平均浏览量
            double avgViews = totalCards > 0 ? (totalViews != null ? totalViews : 0L) / (double) totalCards : 0;
            statistics.put("avgViews", Math.round(avgViews * 100.0) / 100.0);
            
            // 获取最受欢迎的分类
            Object[] popularCategory = knowledgeCardsRepository.getMostPopularCategory();
            if (popularCategory != null && popularCategory.length >= 2) {
                Map<String, Object> categoryInfo = new HashMap<>();
                categoryInfo.put("name", popularCategory[0]);
                categoryInfo.put("count", popularCategory[1]);
                statistics.put("popularCategory", categoryInfo);
            } else {
                statistics.put("popularCategory", null);
            }
            
            log.info("健康科普统计数据: {}", statistics);
            
        } catch (Exception e) {
            log.error("获取健康科普统计数据失败", e);
            // 返回默认值
            statistics.put("totalCards", 0L);
            statistics.put("totalVideos", 0L);
            statistics.put("totalCategories", 0L);
            statistics.put("totalViews", 0L);
            statistics.put("avgViews", 0.0);
            statistics.put("popularCategory", null);
        }
        
        return statistics;
    }

    /**
     * 创建健康科普卡片
     */
    @Transactional
    public KnowledgeCards createKnowledgeCard(CreateKnowledgeCardRequest request) {
        // 验证分类是否存在
        Categories category = categoriesRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("分类不存在"));

        KnowledgeCards card = new KnowledgeCards();
        card.setTitle(request.getTitle());
        card.setDescription(request.getDescription());
        card.setContent(request.getContent());
        card.setCategories(category);
        card.setImage(request.getImage());
        card.setViews(0); // 初始浏览量为0

        return knowledgeCardsRepository.save(card);
    }

    /**
     * 更新健康科普卡片
     */
    @Transactional
    public KnowledgeCards updateKnowledgeCard(Long id, UpdateKnowledgeCardRequest request) {
        KnowledgeCards card = knowledgeCardsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("健康科普卡片不存在"));

        // 验证分类是否存在
        Categories category = categoriesRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("分类不存在"));

        card.setTitle(request.getTitle());
        card.setDescription(request.getDescription());
        card.setContent(request.getContent());
        card.setCategories(category);
        card.setImage(request.getImage());

        return knowledgeCardsRepository.save(card);
    }

    /**
     * 删除健康科普卡片
     */
    @Transactional
    public void deleteKnowledgeCard(Long id) {
        if (!knowledgeCardsRepository.existsById(id)) {
            throw new RuntimeException("健康科普卡片不存在");
        }
        knowledgeCardsRepository.deleteById(id);
    }

    /**
     * 创建健康科普视频
     */
    @Transactional
    public KnowledgeVideos createKnowledgeVideo(CreateKnowledgeVideoRequest request) {
        // 验证分类是否存在
        Categories category = categoriesRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("分类不存在"));

        KnowledgeVideos video = new KnowledgeVideos();
        video.setTitle(request.getTitle());
        video.setDuration(request.getDuration());
        video.setThumbnail(request.getThumbnail());
        video.setUrl(request.getUrl());
        video.setCategories(category);

        return knowledgeVideosRepository.save(video);
    }

    /**
     * 更新健康科普视频
     */
    @Transactional
    public KnowledgeVideos updateKnowledgeVideo(Long id, UpdateKnowledgeVideoRequest request) {
        KnowledgeVideos video = knowledgeVideosRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("健康科普视频不存在"));

        // 验证分类是否存在
        Categories category = categoriesRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("分类不存在"));

        video.setTitle(request.getTitle());
        video.setDuration(request.getDuration());
        video.setThumbnail(request.getThumbnail());
        video.setUrl(request.getUrl());
        video.setCategories(category);

        return knowledgeVideosRepository.save(video);
    }

    /**
     * 删除健康科普视频
     */
    @Transactional
    public void deleteKnowledgeVideo(Long id) {
        if (!knowledgeVideosRepository.existsById(id)) {
            throw new RuntimeException("健康科普视频不存在");
        }
        knowledgeVideosRepository.deleteById(id);
    }
}
