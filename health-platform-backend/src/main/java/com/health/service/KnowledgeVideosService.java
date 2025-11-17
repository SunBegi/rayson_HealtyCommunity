package com.health.service;

import com.health.common.PageResult;
import com.health.entity.KnowledgeVideos;
import com.health.repository.KnowledgeVideosRepository;
import com.health.utils.PageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Author: 黄日盛
 * @ClassName: KnowledgeVideosService
 * @Description: 健康科普视频处理
 * @Date: 2025-06-03 20:20
 * @Version: 1.0
 */
@Service
public class KnowledgeVideosService {
    @Autowired
    private KnowledgeVideosRepository knowledgeVideosRepository;
    
    public PageResult<KnowledgeVideos> getAllKnowledgeVideos(int categoryId, int pageNum, int pageSize, String sortField, String sortDirection) {
        return getAllKnowledgeVideos(categoryId, pageNum, pageSize, sortField, sortDirection, null);
    }
    
    public PageResult<KnowledgeVideos> getAllKnowledgeVideos(int categoryId, int pageNum, int pageSize, String sortField, String sortDirection, String searchKeyword) {
        Sort sort = Sort.by(sortDirection.equals("asc") ? Sort.Direction.ASC : Sort.Direction.DESC , sortField);
        Pageable pageable = PageRequest.of(pageNum-1,pageSize,sort);

        Page<KnowledgeVideos> page;
        
        // 如果有搜索关键词
        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            if (categoryId == 1) {
                page = knowledgeVideosRepository.searchByTitle(searchKeyword.trim(), pageable);
            } else {
                page = knowledgeVideosRepository.searchByCategoryAndTitle(categoryId, searchKeyword.trim(), pageable);
            }
        } else {
            // 没有搜索关键词，按原逻辑处理
            if (categoryId == 1) {
                page = knowledgeVideosRepository.getAllKnowledgeVideos(pageable);
            } else {
                page = knowledgeVideosRepository.getAllKnowledgeVideosByCategoryId(categoryId, pageable);
            }
        }
        
        return PageUtils.toPageResult(page, pageNum);
    }
    
    /**
     * 根据分类ID统计视频数量
     */
    public long getVideoCountByCategoryId(int categoryId) {
        return knowledgeVideosRepository.countByCategoryId(categoryId);
    }
    
    /**
     * 根据分类ID删除视频
     */
    @Transactional
    public void deleteByCategoryId(int categoryId) {
        knowledgeVideosRepository.deleteByCategoryId(categoryId);
    }
    
    /**
     * 更新视频时长
     * @param videoId 视频ID
     * @param duration 时长（格式：MM:SS 或 HH:MM:SS）
     * @return 更新后的视频对象
     */
    @Transactional
    public KnowledgeVideos updateVideoDuration(Long videoId, String duration) {
        KnowledgeVideos video = knowledgeVideosRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("视频不存在，ID: " + videoId));
        
        video.setDuration(duration);
        return knowledgeVideosRepository.save(video);
    }
}