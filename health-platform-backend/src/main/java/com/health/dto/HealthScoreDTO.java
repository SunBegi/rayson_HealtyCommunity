package com.health.dto;

import com.health.entity.HealthScore;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * @Author: 黄日盛
 * @ClassName: HealthScoreDTO
 * @Description: 健康评分数据传输对象
 * @Date: 2025-01-15
 * @Version: 1.0
 */
@Data
public class HealthScoreDTO {
    private Long id;
    private Long userId;
    private String nickname;
    
    // 各项评分
    private Integer overallScore;
    private Integer nutritionScore;
    private Integer exerciseScore;
    private Integer lifestyleScore;
    private Integer sleepScore;
    
    // 健康等级
    private String healthLevel;
    private String healthLevelDescription;
    private String healthLevelColor;
    
    // 改进建议
    private String improvementTips;
    
    // 评估时间
    private LocalDateTime assessmentDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 评分趋势
    private String trend; // "up", "down", "stable"
    private Integer previousScore;
    
    public HealthScoreDTO() {}
    
    public HealthScoreDTO(HealthScore healthScore) {
        if (healthScore != null) {
            this.id = healthScore.getId();
            this.userId = healthScore.getUser().getId();
            this.nickname = healthScore.getUser().getNickname();
            
            this.overallScore = healthScore.getOverallScore();
            this.nutritionScore = healthScore.getNutritionScore();
            this.exerciseScore = healthScore.getExerciseScore();
            this.lifestyleScore = healthScore.getLifestyleScore();
            this.sleepScore = healthScore.getSleepScore();
            
            this.healthLevel = healthScore.getHealthLevel() != null ? 
                              healthScore.getHealthLevel().name() : null;
            this.healthLevelDescription = healthScore.getHealthLevel() != null ? 
                                         healthScore.getHealthLevel().getDescription() : null;
            this.healthLevelColor = getHealthLevelColor(healthScore.getHealthLevel());
            
            this.improvementTips = healthScore.getImprovementTips();
            this.assessmentDate = healthScore.getAssessmentDate();
            this.createdAt = healthScore.getCreatedAt();
            this.updatedAt = healthScore.getUpdatedAt();
        }
    }
    
    private String getHealthLevelColor(HealthScore.HealthLevel level) {
        if (level == null) return "#6B7280";
        
        switch (level) {
            case EXCELLENT:
                return "#10B981"; // 绿色
            case GOOD:
                return "#3B82F6"; // 蓝色
            case FAIR:
                return "#F59E0B"; // 黄色
            case POOR:
                return "#EF4444"; // 红色
            case VERY_POOR:
                return "#DC2626"; // 深红色
            default:
                return "#6B7280"; // 灰色
        }
    }
}
