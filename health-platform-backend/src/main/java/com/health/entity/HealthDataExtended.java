package com.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * @Author: 黄日盛
 * @ClassName: HealthDataExtended
 * @Description: 扩展健康数据实体类（新增字段，不影响原有HealthData）
 * @Date: 2025-01-15
 * @Version: 1.0
 */
@Entity
@Data
@Table(name = "health_data_extended")
public class HealthDataExtended {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "health_data_id", nullable = false)
    private HealthData healthData;
    
    // 饮水量（毫升）
    @Column(name = "water_intake")
    private Integer waterIntake;
    
    // 睡眠质量评分 (1-10)
    @Column(name = "sleep_quality")
    private Integer sleepQuality;
    
    // 心情评分 (1-10)
    @Column(name = "mood_score")
    private Integer moodScore;
    
    // 压力评分 (1-10)
    @Column(name = "stress_score")
    private Integer stressScore;
    
    // 运动时长（分钟）
    @Column(name = "exercise_duration")
    private Integer exerciseDuration;
    
    // 运动类型
    @Column(name = "exercise_type", length = 100)
    private String exerciseType;
    
    // 心率（次/分钟）
    @Column(name = "heart_rate")
    private Integer heartRate;
    
    // 血压收缩压
    @Column(name = "blood_pressure_systolic")
    private Integer bloodPressureSystolic;
    
    // 血压舒张压
    @Column(name = "blood_pressure_diastolic")
    private Integer bloodPressureDiastolic;
    
    // 血糖值
    @Column(name = "blood_sugar", columnDefinition = "DECIMAL(4,2)")
    private Double bloodSugar;
    
    // 备注
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
