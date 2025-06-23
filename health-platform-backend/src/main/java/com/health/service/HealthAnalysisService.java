package com.health.service;


import com.health.entity.AiEntity.HealthAssessment;
import com.health.entity.AiEntity.NutritionData;
import org.springframework.stereotype.Service;

@Service
public class HealthAnalysisService {

    public HealthAssessment analyze(NutritionData nutrition) {
        if (nutrition == null || nutrition.getCalories() == 0) {
            return new HealthAssessment(false, "无法获取营养数据");
        }
        double calories = nutrition.getCalories();
        double sugar = nutrition.getSugar();
        double saturatedFat = nutrition.getSaturatedFat();
        
        boolean isHealthy = calories < 500 && sugar < 15 && saturatedFat < 5;
        
        String advice;
        if (isHealthy) {
            advice = "健康选择！富含" + getMainBenefit(nutrition);
        } else {
            advice = "建议适量食用，注意" + getHealthConcern(nutrition);
        }

        return new HealthAssessment(isHealthy, advice);
    }
    private String getMainBenefit(NutritionData nutrition) {
        if (nutrition.getFiber() > 5) return "膳食纤维";
        if (nutrition.getProtein() > 15) return "优质蛋白质";
        if (nutrition.getCalories() < 300) return "低热量";
        return "多种营养素";
    }
    private String getHealthConcern(NutritionData nutrition) {
        StringBuilder concerns = new StringBuilder();
        
        if (nutrition.getCalories() > 500) concerns.append("高热量");
        if (nutrition.getSugar() > 15) {
            if (!concerns.isEmpty()) concerns.append("、");
            concerns.append("高糖分");
        }
        if (nutrition.getSaturatedFat() > 5) {
            if (!concerns.isEmpty()) concerns.append("、");
            concerns.append("高饱和脂肪");
        }
        
        if (concerns.isEmpty()) return "营养均衡";
        return concerns.toString();
    }
}