package com.health.dto;

import com.health.entity.Categories;
import com.health.entity.KnowledgeCards;
import lombok.Data;

import java.util.List;
@Data
public class KnowledgeCardDTO {
    private KnowledgeCards knowledgeCard;
    private List<KnowledgeCards> relatedCards;
    private Categories category; // 新增分类字段

    public KnowledgeCardDTO(KnowledgeCards knowledgeCard, List<KnowledgeCards> relatedCards) {
        this.knowledgeCard = knowledgeCard;
        this.relatedCards = relatedCards;
        this.category = knowledgeCard.getCategories(); // 初始化分类
    }
}

