package com.health.dto;

import com.health.entity.HealthProfile;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * @Author: 黄日盛
 * @ClassName: HealthProfileDTO
 * @Description: 健康档案数据传输对象
 * @Date: 2025-01-15
 * @Version: 1.0
 */
@Data
public class HealthProfileDTO {
    private Long id;
    private Long userId;
    private String nickname;
    private String avatar;
    
    // 基础信息
    private Integer age;
    private String gender;
    private Double height;
    private Double weight;
    private Double bmi;
    
    // 健康档案信息
    private String healthGoal;
    private String healthGoalDescription;
    private String activityLevel;
    private String activityLevelDescription;
    private String dietaryPreference;
    private String medicalHistory;
    private String allergies;
    
    // 健康目标
    private Double targetWeight;
    private Double targetBmi;
    private Integer dailyStepGoal;
    private Double dailySleepGoal;
    private Integer dailyWaterGoal;
    
    // 时间信息
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 是否完整
    private Boolean isComplete;
    private Integer completionPercentage;
    
    public HealthProfileDTO() {}
    
    public HealthProfileDTO(HealthProfile healthProfile) {
        if (healthProfile != null) {
            this.id = healthProfile.getId();
            this.userId = healthProfile.getUser().getId();
            this.nickname = healthProfile.getUser().getNickname();
            this.avatar = healthProfile.getUser().getAvatar();
            
            // 基础信息
            this.age = healthProfile.getUser().getAge();
            this.gender = healthProfile.getUser().getGender() != null ? 
                         healthProfile.getUser().getGender().name() : null;
            this.height = healthProfile.getUser().getHeight() != null ? 
                         healthProfile.getUser().getHeight().doubleValue() : null;
            this.weight = healthProfile.getUser().getWeight() != null ? 
                         healthProfile.getUser().getWeight().doubleValue() : null;
            this.bmi = healthProfile.getUser().getBmi() != null ? 
                      healthProfile.getUser().getBmi().doubleValue() : null;
            
            // 健康档案信息
            this.healthGoal = healthProfile.getHealthGoal() != null ? 
                             healthProfile.getHealthGoal().name() : null;
            this.healthGoalDescription = healthProfile.getHealthGoal() != null ? 
                                        healthProfile.getHealthGoal().getDescription() : null;
            this.activityLevel = healthProfile.getActivityLevel() != null ? 
                                healthProfile.getActivityLevel().name() : null;
            this.activityLevelDescription = healthProfile.getActivityLevel() != null ? 
                                           healthProfile.getActivityLevel().getDescription() : null;
            this.dietaryPreference = healthProfile.getDietaryPreference();
            this.medicalHistory = healthProfile.getMedicalHistory();
            this.allergies = healthProfile.getAllergies();
            
            // 健康目标
            this.targetWeight = healthProfile.getTargetWeight();
            this.targetBmi = healthProfile.getTargetBmi();
            this.dailyStepGoal = healthProfile.getDailyStepGoal();
            this.dailySleepGoal = healthProfile.getDailySleepGoal();
            this.dailyWaterGoal = healthProfile.getDailyWaterGoal();
            
            // 时间信息
            this.createdAt = healthProfile.getCreatedAt();
            this.updatedAt = healthProfile.getUpdatedAt();
            
            // 计算完整度
            this.completionPercentage = calculateCompletionPercentage(healthProfile);
            this.isComplete = this.completionPercentage >= 80;
        }
    }
    
    private Integer calculateCompletionPercentage(HealthProfile profile) {
        int totalFields = 10; // 总字段数
        int completedFields = 0;
        
        if (profile.getHealthGoal() != null) completedFields++;
        if (profile.getActivityLevel() != null) completedFields++;
        if (profile.getDietaryPreference() != null && !profile.getDietaryPreference().trim().isEmpty()) completedFields++;
        if (profile.getTargetWeight() != null) completedFields++;
        if (profile.getTargetBmi() != null) completedFields++;
        if (profile.getDailyStepGoal() != null) completedFields++;
        if (profile.getDailySleepGoal() != null) completedFields++;
        if (profile.getDailyWaterGoal() != null) completedFields++;
        if (profile.getMedicalHistory() != null && !profile.getMedicalHistory().trim().isEmpty()) completedFields++;
        if (profile.getAllergies() != null && !profile.getAllergies().trim().isEmpty()) completedFields++;
        
        return (completedFields * 100) / totalFields;
    }
}
