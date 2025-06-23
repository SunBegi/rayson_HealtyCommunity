package com.health.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: knowledgeCards
 * @Description: 健康科普卡片实体类
 * @Date: 2025-06-03 16:19
 * @Version: 1.0
 */
@Entity
@Data
@Table(name = "knowledge_cards")
public class KnowledgeCards {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;
    @Column(name = "description")
    private String description;
    private String content;
    private Integer views;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference // 避免循环引用
    @JoinColumn(name = "category_id") // 修改列名更符合规范
    private Categories categories;

    private String image;

    @OneToMany(mappedBy = "sourceCard", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // 添加JsonManagedReference注解
    private List<CardRelatedReco> recommendedCards = new ArrayList<>();


}