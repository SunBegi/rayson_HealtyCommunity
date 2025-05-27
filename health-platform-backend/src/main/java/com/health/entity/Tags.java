package com.health.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * @Author: 黄日盛
 * @ClassName: Tag
 * @Description: 文章类别
 * @Date: 2025-03-24 16:09
 * @Version: 1.0
 */
@Entity
@Data
@Table(name = "tag")
public class Tags {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true,nullable = false,length = 50)
    private String name;





}