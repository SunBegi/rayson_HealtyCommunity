package com.health.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

/**
 * @Author: 黄日盛
 * @ClassName: CardRelatedR
 * @Description: 健康科普卡片相关推荐
 * @Date: 2025-06-03 20:36
 * @Version: 1.0
 */
@Entity
@Data
@Table(name = "related_recommendations")
public class CardRelatedReco {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // 忽略源卡片（反向关联，避免循环）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_card_id")
    @JsonIgnore
    private KnowledgeCards sourceCard;

    // 忽略目标卡片（DTO已提取，无需序列化）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_card_id")
    @JsonIgnore
    private KnowledgeCards targetCard;

}