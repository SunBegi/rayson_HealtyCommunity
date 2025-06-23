package com.health.dto.Edamam;

import lombok.Data;

import java.util.Map;
@Data
public class Plan {
    private MealAcceptGroup accept; // 全局筛选条件（{ all: [...] }）
    private Map<String, NutrientRange> fit; // 全局营养限制
    private Map<String, MealSection> sections; // 餐段配置（Breakfast/Lunch/Dinner）
}