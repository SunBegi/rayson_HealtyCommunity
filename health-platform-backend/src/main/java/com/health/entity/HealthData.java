package com.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

/**
 * @Author: 黄日盛
 * @ClassName: HealthData
 * @Description: 健康数据实体类
 * @Date: 2025-03-18 19:15
 * @Version: 1.0
 */
@Data
@Entity
@Table(name = "health_data")
public class HealthData {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    private LocalDate date;

    private Integer steps;
    
    private Double sleepTime;
    
    private Double weight;
}