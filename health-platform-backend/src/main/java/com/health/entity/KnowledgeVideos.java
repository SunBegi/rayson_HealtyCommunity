package com.health.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;

/**
 * @Author: 黄日盛
 * @ClassName: knowledgeVideos
 * @Description: 健康科普视频实体类
 * @Date: 2025-06-03 16:29
 * @Version: 1.0
 */
@Entity
@Data
@Table(name = "knowledge_videos")
public class KnowledgeVideos {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;
    private String duration;
    private String thumbnail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonBackReference // 避免循环引用
    @JoinColumn(name = "categories")
    private Categories categories;
}