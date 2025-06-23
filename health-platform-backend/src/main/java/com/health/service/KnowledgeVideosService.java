package com.health.service;

import com.health.common.PageResult;
import com.health.entity.KnowledgeCards;
import com.health.entity.KnowledgeVideos;
import com.health.repository.KnowledgeVideosRepository;
import com.health.utils.PageUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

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
        Sort sort = Sort.by(sortDirection.equals("asc") ? Sort.Direction.ASC : Sort.Direction.DESC , sortField);
        Pageable pageable = PageRequest.of(pageNum-1,pageSize,sort);

        if(categoryId == 1){
            Page<KnowledgeVideos> page = knowledgeVideosRepository.getAllKnowledgeVideos(pageable);
            return PageUtils.toPageResult(page,pageNum);
        }
        else {
            Page<KnowledgeVideos> page = knowledgeVideosRepository.getAllKnowledgeVideosByCategoryId(categoryId,pageable);
            return PageUtils.toPageResult(page,pageNum);
        }
    }
}