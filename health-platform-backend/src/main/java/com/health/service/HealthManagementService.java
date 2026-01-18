package com.health.service;

import com.health.dto.HealthProfileDTO;
import com.health.dto.HealthScoreDTO;
import com.health.dto.HealthDataExtendedDTO;
import com.health.entity.HealthProfile;
import com.health.entity.HealthScore;
import com.health.entity.HealthData;
import com.health.entity.HealthDataExtended;
import com.health.entity.User;
import com.health.repository.*;
import com.health.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// import java.math.BigDecimal; // 暂时注释，后续使用
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Author: 黄日盛
 * @ClassName: HealthManagementService
 * @Description: 健康管理服务
 * @Date: 2025-01-15
 * @Version: 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class HealthManagementService {
    
    private final HealthProfileRepository healthProfileRepository;
    private final HealthScoreRepository healthScoreRepository;
    private final HealthDataExtendedRepository healthDataExtendedRepository;
    private final HealthRepository healthRepository;
    private final UserRepository userRepository;
    
    /**
     * 获取或创建用户健康档案
     */
    @Transactional
    public HealthProfileDTO getOrCreateHealthProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        Optional<HealthProfile> existingProfile = healthProfileRepository.findByUserId(userId);
        
        if (existingProfile.isPresent()) {
            return new HealthProfileDTO(existingProfile.get());
        } else {
            // 创建新的健康档案
            HealthProfile newProfile = new HealthProfile();
            newProfile.setUser(user);
            newProfile.setCreatedAt(LocalDateTime.now());
            newProfile.setUpdatedAt(LocalDateTime.now());
            
            HealthProfile savedProfile = healthProfileRepository.save(newProfile);
            return new HealthProfileDTO(savedProfile);
        }
    }
    
    /**
     * 更新用户健康档案
     */
    @Transactional
    public HealthProfileDTO updateHealthProfile(Long userId, HealthProfileDTO profileDTO) {
        // 验证用户存在
        userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        HealthProfile profile = healthProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("健康档案不存在"));
        
        // 更新档案信息
        if (profileDTO.getHealthGoal() != null) {
            profile.setHealthGoal(HealthProfile.HealthGoal.valueOf(profileDTO.getHealthGoal()));
        }
        if (profileDTO.getActivityLevel() != null) {
            profile.setActivityLevel(HealthProfile.ActivityLevel.valueOf(profileDTO.getActivityLevel()));
        }
        if (profileDTO.getDietaryPreference() != null) {
            profile.setDietaryPreference(profileDTO.getDietaryPreference());
        }
        if (profileDTO.getMedicalHistory() != null) {
            profile.setMedicalHistory(profileDTO.getMedicalHistory());
        }
        if (profileDTO.getAllergies() != null) {
            profile.setAllergies(profileDTO.getAllergies());
        }
        if (profileDTO.getTargetWeight() != null) {
            profile.setTargetWeight(profileDTO.getTargetWeight());
        }
        if (profileDTO.getTargetBmi() != null) {
            profile.setTargetBmi(profileDTO.getTargetBmi());
        }
        if (profileDTO.getDailyStepGoal() != null) {
            profile.setDailyStepGoal(profileDTO.getDailyStepGoal());
        }
        if (profileDTO.getDailySleepGoal() != null) {
            profile.setDailySleepGoal(profileDTO.getDailySleepGoal());
        }
        if (profileDTO.getDailyWaterGoal() != null) {
            profile.setDailyWaterGoal(profileDTO.getDailyWaterGoal());
        }
        
        profile.setUpdatedAt(LocalDateTime.now());
        HealthProfile savedProfile = healthProfileRepository.save(profile);
        
        return new HealthProfileDTO(savedProfile);
    }
    
    /**
     * 计算并保存健康评分
     */
    @Transactional
    public HealthScoreDTO calculateAndSaveHealthScore(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 获取用户最新的健康数据
        List<HealthData> recentHealthData = healthRepository.findByUserIdAndDateBetween(
                userId, LocalDate.now().minusDays(30), LocalDate.now());
        
        if (recentHealthData.isEmpty()) {
            throw new BusinessException("没有足够的健康数据来计算评分");
        }
        
        // 计算各项评分
        HealthScore healthScore = new HealthScore();
        healthScore.setUser(user);
        healthScore.setAssessmentDate(LocalDateTime.now());
        
        // 计算营养评分（基于BMI和体重变化）
        int nutritionScore = calculateNutritionScore(user, recentHealthData);
        healthScore.setNutritionScore(nutritionScore);
        
        // 计算运动评分（基于步数）
        int exerciseScore = calculateExerciseScore(recentHealthData);
        healthScore.setExerciseScore(exerciseScore);
        
        // 计算生活方式评分（基于睡眠等）
        int lifestyleScore = calculateLifestyleScore(recentHealthData);
        healthScore.setLifestyleScore(lifestyleScore);
        
        // 计算睡眠评分
        int sleepScore = calculateSleepScore(recentHealthData);
        healthScore.setSleepScore(sleepScore);
        
        // 计算总体评分
        int overallScore = (nutritionScore + exerciseScore + lifestyleScore + sleepScore) / 4;
        healthScore.setOverallScore(overallScore);
        
        // 设置健康等级
        healthScore.setHealthLevel(HealthScore.HealthLevel.fromScore(overallScore));
        
        // 生成改进建议
        String improvementTips = generateImprovementTips(healthScore);
        healthScore.setImprovementTips(improvementTips);
        
        HealthScore savedScore = healthScoreRepository.save(healthScore);
        
        return new HealthScoreDTO(savedScore);
    }
    
    /**
     * 获取用户最新的健康评分
     */
    public HealthScoreDTO getLatestHealthScore(Long userId) {
        Optional<HealthScore> latestScore = healthScoreRepository.findLatestByUserId(userId);
        
        if (latestScore.isPresent()) {
            return new HealthScoreDTO(latestScore.get());
        } else {
            // 如果没有评分记录，计算一个新的
            return calculateAndSaveHealthScore(userId);
        }
    }

    /**
     * 保存前端计算的健康评分
     */
    @Transactional
    public HealthScoreDTO saveHealthScore(Long userId, HealthScoreDTO scoreDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        HealthScore healthScore = new HealthScore();
        healthScore.setUser(user);
        healthScore.setAssessmentDate(LocalDateTime.now());
        healthScore.setOverallScore(scoreDTO.getOverallScore());
        healthScore.setNutritionScore(scoreDTO.getNutritionScore());
        healthScore.setExerciseScore(scoreDTO.getExerciseScore());
        healthScore.setLifestyleScore(scoreDTO.getLifestyleScore());
        healthScore.setSleepScore(scoreDTO.getSleepScore());
        healthScore.setHealthLevel(scoreDTO.getHealthLevel() != null 
                ? HealthScore.HealthLevel.valueOf(scoreDTO.getHealthLevel()) 
                : HealthScore.HealthLevel.FAIR);
        healthScore.setImprovementTips(scoreDTO.getImprovementTips());

        HealthScore savedScore = healthScoreRepository.save(healthScore);
        log.info("用户 {} 的健康评分已保存: {}", userId, savedScore.getOverallScore());

        return new HealthScoreDTO(savedScore);
    }
    
    /**
     * 保存扩展健康数据
     */
    @Transactional
    public HealthDataExtendedDTO saveExtendedHealthData(Long userId, HealthDataExtendedDTO dataDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 查找或创建基础健康数据
        // 先查找是否存在该日期的健康数据
        List<HealthData> existingData = healthRepository.findByUserIdAndDateBetween(userId, dataDTO.getDate(), dataDTO.getDate());
        final HealthData healthData;
        
        if (!existingData.isEmpty()) {
            healthData = existingData.get(0);
        } else {
            // 创建新的健康数据
            HealthData newData = new HealthData();
            newData.setUser(user);
            newData.setDate(dataDTO.getDate());
            newData.setSteps(dataDTO.getSteps());
            newData.setSleepTime(dataDTO.getSleepTime());
            newData.setWeight(dataDTO.getWeight());
            healthData = healthRepository.save(newData);
        }
        
        // 查找或创建扩展数据
        HealthDataExtended extendedData = healthDataExtendedRepository.findByHealthDataId(healthData.getId())
                .orElseGet(() -> {
                    HealthDataExtended newExtended = new HealthDataExtended();
                    newExtended.setHealthData(healthData);
                    return newExtended;
                });
        
        // 更新扩展数据
        if (dataDTO.getWaterIntake() != null) {
            extendedData.setWaterIntake(dataDTO.getWaterIntake());
        }
        if (dataDTO.getSleepQuality() != null) {
            extendedData.setSleepQuality(dataDTO.getSleepQuality());
        }
        if (dataDTO.getMoodScore() != null) {
            extendedData.setMoodScore(dataDTO.getMoodScore());
        }
        if (dataDTO.getStressScore() != null) {
            extendedData.setStressScore(dataDTO.getStressScore());
        }
        if (dataDTO.getExerciseDuration() != null) {
            extendedData.setExerciseDuration(dataDTO.getExerciseDuration());
        }
        if (dataDTO.getExerciseType() != null) {
            extendedData.setExerciseType(dataDTO.getExerciseType());
        }
        if (dataDTO.getHeartRate() != null) {
            extendedData.setHeartRate(dataDTO.getHeartRate());
        }
        if (dataDTO.getBloodPressureSystolic() != null) {
            extendedData.setBloodPressureSystolic(dataDTO.getBloodPressureSystolic());
        }
        if (dataDTO.getBloodPressureDiastolic() != null) {
            extendedData.setBloodPressureDiastolic(dataDTO.getBloodPressureDiastolic());
        }
        if (dataDTO.getBloodSugar() != null) {
            extendedData.setBloodSugar(dataDTO.getBloodSugar());
        }
        if (dataDTO.getNotes() != null) {
            extendedData.setNotes(dataDTO.getNotes());
        }
        
        HealthDataExtended savedData = healthDataExtendedRepository.save(extendedData);
        return new HealthDataExtendedDTO(savedData);
    }
    
    /**
     * 获取用户健康数据趋势
     */
    public List<HealthDataExtendedDTO> getHealthDataTrend(Long userId, int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);
        
        List<HealthDataExtended> extendedData = healthDataExtendedRepository
                .findByUserIdAndDateRange(userId, startDate, endDate);
        
        return extendedData.stream()
                .map(HealthDataExtendedDTO::new)
                .collect(Collectors.toList());
    }
    
    // 私有方法：计算各项评分
    
    private int calculateNutritionScore(User user, List<HealthData> healthData) {
        // 基于BMI和体重变化趋势计算营养评分
        if (user.getBmi() == null) return 50;
        
        double bmi = user.getBmi().doubleValue();
        int score = 50;
        
        // BMI评分
        if (bmi >= 18.5 && bmi <= 24.9) {
            score += 30; // 正常范围
        } else if (bmi >= 17.0 && bmi <= 29.9) {
            score += 20; // 接近正常
        } else if (bmi >= 15.0 && bmi <= 34.9) {
            score += 10; // 偏瘦或偏胖
        }
        
        // 体重变化趋势评分
        if (healthData.size() >= 7) {
            double weightChange = calculateWeightChange(healthData);
            if (Math.abs(weightChange) < 0.5) {
                score += 20; // 体重稳定
            } else if (Math.abs(weightChange) < 1.0) {
                score += 10; // 体重轻微变化
            }
        }
        
        return Math.min(100, Math.max(0, score));
    }
    
    private int calculateExerciseScore(List<HealthData> healthData) {
        if (healthData.isEmpty()) return 30;
        
        double avgSteps = healthData.stream()
                .filter(data -> data.getSteps() != null)
                .mapToInt(HealthData::getSteps)
                .average()
                .orElse(0);
        
        int score = 30;
        if (avgSteps >= 10000) {
            score += 40; // 优秀
        } else if (avgSteps >= 8000) {
            score += 30; // 良好
        } else if (avgSteps >= 6000) {
            score += 20; // 一般
        } else if (avgSteps >= 4000) {
            score += 10; // 较差
        }
        
        return Math.min(100, Math.max(0, score));
    }
    
    private int calculateLifestyleScore(List<HealthData> healthData) {
        if (healthData.isEmpty()) return 50;
        
        double avgSleep = healthData.stream()
                .filter(data -> data.getSleepTime() != null)
                .mapToDouble(HealthData::getSleepTime)
                .average()
                .orElse(7.0);
        
        int score = 50;
        if (avgSleep >= 7.0 && avgSleep <= 9.0) {
            score += 30; // 睡眠充足
        } else if (avgSleep >= 6.0 && avgSleep <= 10.0) {
            score += 20; // 睡眠基本充足
        } else if (avgSleep >= 5.0 && avgSleep <= 11.0) {
            score += 10; // 睡眠不足或过多
        }
        
        return Math.min(100, Math.max(0, score));
    }
    
    private int calculateSleepScore(List<HealthData> healthData) {
        return calculateLifestyleScore(healthData); // 睡眠评分与生活方式评分相同
    }
    
    private double calculateWeightChange(List<HealthData> healthData) {
        if (healthData.size() < 2) return 0;
        
        HealthData latest = healthData.get(0);
        HealthData oldest = healthData.get(healthData.size() - 1);
        
        if (latest.getWeight() == null || oldest.getWeight() == null) {
            return 0;
        }
        
        return latest.getWeight() - oldest.getWeight();
    }
    
    private String generateImprovementTips(HealthScore healthScore) {
        StringBuilder tips = new StringBuilder();
        
        if (healthScore.getNutritionScore() < 70) {
            tips.append("• 建议关注饮食均衡，控制热量摄入\n");
        }
        if (healthScore.getExerciseScore() < 70) {
            tips.append("• 建议增加日常运动量，每天至少走8000步\n");
        }
        if (healthScore.getLifestyleScore() < 70) {
            tips.append("• 建议保持规律作息，保证充足睡眠\n");
        }
        if (healthScore.getSleepScore() < 70) {
            tips.append("• 建议改善睡眠质量，保持7-9小时睡眠\n");
        }
        
        if (tips.length() == 0) {
            tips.append("• 您的健康状况良好，请继续保持！");
        }
        
        return tips.toString();
    }
}
