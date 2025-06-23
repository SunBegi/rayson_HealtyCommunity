package com.health.entity.AiEntity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FoodAnalysisResult {
    private String foodName;
    private NutritionData nutrition;
    private HealthAssessment health;
}