package com.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * @Author: 黄日盛
 * @ClassName: HealthProfile
 * @Description: 用户健康档案实体类
 * @Date: 2025-01-15
 * @Version: 1.0
 */
@Entity
@Data
@Table(name = "health_profile")
public class HealthProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    // 健康目标
    @Enumerated(EnumType.STRING)
    @Column(name = "health_goal")
    private HealthGoal healthGoal;
    
    // 活动水平
    @Enumerated(EnumType.STRING)
    @Column(name = "activity_level")
    private ActivityLevel activityLevel;
    
    // 饮食偏好
    @Column(name = "dietary_preference", length = 500)
    private String dietaryPreference;
    
    // 病史
    @Column(name = "medical_history", columnDefinition = "TEXT")
    private String medicalHistory;
    
    // 过敏信息
    @Column(name = "allergies", columnDefinition = "TEXT")
    private String allergies;
    
    // 目标体重
    @Column(name = "target_weight", columnDefinition = "DECIMAL(5,2)")
    private Double targetWeight;
    
    // 目标BMI
    @Column(name = "target_bmi", columnDefinition = "DECIMAL(4,2)")
    private Double targetBmi;
    
    // 每日目标步数
    @Column(name = "daily_step_goal")
    private Integer dailyStepGoal;
    
    // 每日目标睡眠时间
    @Column(name = "daily_sleep_goal", columnDefinition = "DECIMAL(4,2)")
    private Double dailySleepGoal;
    
    // 每日目标饮水量（毫升）
    @Column(name = "daily_water_goal")
    private Integer dailyWaterGoal;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 健康目标枚举
    public enum HealthGoal {
        WEIGHT_LOSS("减重"),
        WEIGHT_GAIN("增重"),
        MUSCLE_GAIN("增肌"),
        HEALTH_MAINTENANCE("保持健康"),
        FITNESS_IMPROVEMENT("提升体能"),
        NUTRITION_OPTIMIZATION("营养优化");
        
        private final String description;
        
        HealthGoal(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 活动水平枚举
    public enum ActivityLevel {
        SEDENTARY("久坐不动"),
        LIGHTLY_ACTIVE("轻度活动"),
        MODERATELY_ACTIVE("中度活动"),
        VERY_ACTIVE("高度活动"),
        EXTRA_ACTIVE("极度活动");
        
        private final String description;
        
        ActivityLevel(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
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
