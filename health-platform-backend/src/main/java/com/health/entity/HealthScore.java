package com.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * @Author: 黄日盛
 * @ClassName: HealthScore
 * @Description: 健康评分实体类
 * @Date: 2025-01-15
 * @Version: 1.0
 */
@Entity
@Data
@Table(name = "health_score")
public class HealthScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    // 总体健康评分 (0-100)
    @Column(name = "overall_score")
    private Integer overallScore;
    
    // 营养评分 (0-100)
    @Column(name = "nutrition_score")
    private Integer nutritionScore;
    
    // 运动评分 (0-100)
    @Column(name = "exercise_score")
    private Integer exerciseScore;
    
    // 生活方式评分 (0-100)
    @Column(name = "lifestyle_score")
    private Integer lifestyleScore;
    
    // 睡眠评分 (0-100)
    @Column(name = "sleep_score")
    private Integer sleepScore;
    
    // 健康等级
    @Enumerated(EnumType.STRING)
    @Column(name = "health_level")
    private HealthLevel healthLevel;
    
    // 改进建议
    @Column(name = "improvement_tips", columnDefinition = "TEXT")
    private String improvementTips;
    
    // 评估日期
    @Column(name = "assessment_date")
    private LocalDateTime assessmentDate;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 健康等级枚举
    public enum HealthLevel {
        EXCELLENT("优秀", 90, 100),
        GOOD("良好", 80, 89),
        FAIR("一般", 70, 79),
        POOR("较差", 60, 69),
        VERY_POOR("很差", 0, 59);
        
        private final String description;
        private final int minScore;
        private final int maxScore;
        
        HealthLevel(String description, int minScore, int maxScore) {
            this.description = description;
            this.minScore = minScore;
            this.maxScore = maxScore;
        }
        
        public String getDescription() {
            return description;
        }
        
        public int getMinScore() {
            return minScore;
        }
        
        public int getMaxScore() {
            return maxScore;
        }
        
        public static HealthLevel fromScore(int score) {
            for (HealthLevel level : values()) {
                if (score >= level.minScore && score <= level.maxScore) {
                    return level;
                }
            }
            return VERY_POOR;
        }
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (assessmentDate == null) {
            assessmentDate = LocalDateTime.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
