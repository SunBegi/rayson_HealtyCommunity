package com.health.service;

import com.health.common.PageResult;
import com.health.dto.KnowledgeCardDTO;
import com.health.entity.KnowledgeCards;
import com.health.repository.KnowledgeCardsRepository;
import com.health.utils.PageUtils;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KnowledgeCardsService {

    private final KnowledgeCardsRepository repository;

    public PageResult<KnowledgeCardDTO> getAllKnowledgeCards(
            int categoryId,
            int pageNum,
            int pageSize,
            String sortField,
            String sortDirection
    ) {
        return getAllKnowledgeCards(categoryId, pageNum, pageSize, sortField, sortDirection, null);
    }
    
    public PageResult<KnowledgeCardDTO> getAllKnowledgeCards(
            int categoryId,
            int pageNum,
            int pageSize,
            String sortField,
            String sortDirection,
            String searchKeyword
    ) {
        // 修复：使用PageRequest.of静态方法创建Pageable，兼容所有Spring Data版本
        Sort sort = Sort.by(sortDirection.equals("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sortField);
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, sort);

        Page<KnowledgeCards> page;
        
        // 如果有搜索关键词
        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            if (categoryId == 1) {
                page = repository.searchByTitle(searchKeyword.trim(), pageable);
            } else {
                page = repository.searchByCategoryAndTitle(categoryId, searchKeyword.trim(), pageable);
            }
        } else {
            // 没有搜索关键词，按原逻辑处理
            if (categoryId == 1) {
                page = repository.getAllKnowledgeCards(pageable);
            } else {
                page = repository.getAllKnowledgeCardsByCategoryId(categoryId, pageable);
            }
        }

        // 将KnowledgeCards转换为KnowledgeCardDTO，提取关联的targetCard
        List<KnowledgeCardDTO> dtos = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        // 转换为分页结果
        return PageUtils.toPageResult(dtos, page.getTotalElements(), pageNum, pageSize);
    }

    private KnowledgeCardDTO convertToDTO(KnowledgeCards knowledgeCard) {
        // 简化DTO转换，不再需要复杂的相关推荐逻辑
        return new KnowledgeCardDTO(knowledgeCard, new ArrayList<>());
    }
    
    /**
     * 根据分类ID统计卡片数量
     */
    public long getCardCountByCategoryId(int categoryId) {
        return repository.countByCategoryId(categoryId);
    }
    
    /**
     * 根据分类ID删除卡片
     */
    @Transactional
    public void deleteByCategoryId(int categoryId) {
        repository.deleteByCategoryId(categoryId);
    }

}