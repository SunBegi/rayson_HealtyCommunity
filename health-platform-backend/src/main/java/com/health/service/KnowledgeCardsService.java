package com.health.service;

import com.health.common.PageResult;
import com.health.dto.KnowledgeCardDTO;
import com.health.entity.KnowledgeCards;
import com.health.repository.KnowledgeCardsRepository;
import com.health.utils.PageUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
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
        // 修复：使用PageRequest.of静态方法创建Pageable，兼容所有Spring Data版本
        Sort sort = Sort.by(sortDirection.equals("asc") ? Sort.Direction.ASC : Sort.Direction.DESC, sortField);
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, sort);

        Page<KnowledgeCards> page;
        if (categoryId == 1) {
            page = repository.getAllKnowledgeCards(pageable);
        } else {
            page = repository.getAllKnowledgeCardsByCategoryId(categoryId, pageable);
        }

        // 将KnowledgeCards转换为KnowledgeCardDTO，提取关联的targetCard
        List<KnowledgeCardDTO> dtos = page.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        // 转换为分页结果
        return PageUtils.toPageResult(dtos, page.getTotalElements(), pageNum, pageSize);
    }

    private KnowledgeCardDTO convertToDTO(KnowledgeCards knowledgeCard) {
        // 从recommendedCards中提取有效的targetCard（过滤null）
        List<KnowledgeCards> relatedCards = knowledgeCard.getRecommendedCards().stream()
                .map(reco -> reco.getTargetCard())
                .filter(Objects::nonNull) // 过滤掉未关联的卡片
                .collect(Collectors.toList());

        return new KnowledgeCardDTO(knowledgeCard, relatedCards);
    }
}