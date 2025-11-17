package com.health.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
    private Long id;

    private String title;
    private String duration;        //分钟
    private String thumbnail;       //封面
    private String url;             //视频路径

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categories")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Categories categories;


}

