package com.health.dto;

import com.health.entity.HealthDataExtended;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Author: 黄日盛
 * @ClassName: HealthDataExtendedDTO
 * @Description: 扩展健康数据传输对象
 * @Date: 2025-01-15
 * @Version: 1.0
 */
@Data
public class HealthDataExtendedDTO {
    private Long id;
    private Long healthDataId;
    private Long userId;
    private LocalDate date;
    
    // 基础健康数据
    private Integer steps;
    private Double sleepTime;
    private Double weight;
    
    // 扩展健康数据
    private Integer waterIntake;
    private Integer sleepQuality;
    private Integer moodScore;
    private Integer stressScore;
    private Integer exerciseDuration;
    private String exerciseType;
    private Integer heartRate;
    private Integer bloodPressureSystolic;
    private Integer bloodPressureDiastolic;
    private Double bloodSugar;
    private String notes;
    
    // 时间信息
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 数据完整性
    private Integer dataCompleteness; // 数据完整度百分比
    
    public HealthDataExtendedDTO() {}
    
    public HealthDataExtendedDTO(HealthDataExtended healthDataExtended) {
        if (healthDataExtended != null) {
            this.id = healthDataExtended.getId();
            this.healthDataId = healthDataExtended.getHealthData().getId();
            this.userId = healthDataExtended.getHealthData().getUser().getId();
            this.date = healthDataExtended.getHealthData().getDate();
            
            // 基础健康数据
            this.steps = healthDataExtended.getHealthData().getSteps();
            this.sleepTime = healthDataExtended.getHealthData().getSleepTime();
            this.weight = healthDataExtended.getHealthData().getWeight();
            
            // 扩展健康数据
            this.waterIntake = healthDataExtended.getWaterIntake();
            this.sleepQuality = healthDataExtended.getSleepQuality();
            this.moodScore = healthDataExtended.getMoodScore();
            this.stressScore = healthDataExtended.getStressScore();
            this.exerciseDuration = healthDataExtended.getExerciseDuration();
            this.exerciseType = healthDataExtended.getExerciseType();
            this.heartRate = healthDataExtended.getHeartRate();
            this.bloodPressureSystolic = healthDataExtended.getBloodPressureSystolic();
            this.bloodPressureDiastolic = healthDataExtended.getBloodPressureDiastolic();
            this.bloodSugar = healthDataExtended.getBloodSugar();
            this.notes = healthDataExtended.getNotes();
            
            // 时间信息
            this.createdAt = healthDataExtended.getCreatedAt();
            this.updatedAt = healthDataExtended.getUpdatedAt();
            
            // 计算数据完整度
            this.dataCompleteness = calculateDataCompleteness(healthDataExtended);
        }
    }
    
    private Integer calculateDataCompleteness(HealthDataExtended data) {
        int totalFields = 12; // 总字段数
        int completedFields = 0;
        
        if (data.getWaterIntake() != null) completedFields++;
        if (data.getSleepQuality() != null) completedFields++;
        if (data.getMoodScore() != null) completedFields++;
        if (data.getStressScore() != null) completedFields++;
        if (data.getExerciseDuration() != null) completedFields++;
        if (data.getExerciseType() != null && !data.getExerciseType().trim().isEmpty()) completedFields++;
        if (data.getHeartRate() != null) completedFields++;
        if (data.getBloodPressureSystolic() != null) completedFields++;
        if (data.getBloodPressureDiastolic() != null) completedFields++;
        if (data.getBloodSugar() != null) completedFields++;
        if (data.getNotes() != null && !data.getNotes().trim().isEmpty()) completedFields++;
        if (data.getHealthData().getSteps() != null) completedFields++;
        
        return (completedFields * 100) / totalFields;
    }
}
