package com.health.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: Categories
 * @Description: 健康知识科普分类实体
 * @Date: 2025-06-03 16:27
 * @Version: 1.0
 */
@Entity
@Data
@Table(name = "categories")
public class Categories {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;

    /*// 和KnowledgeCards的@JsonBackReference配对
    @OneToMany(mappedBy = "categories")
    @JsonManagedReference
    private List<KnowledgeCards> knowledgeCards;*/
}