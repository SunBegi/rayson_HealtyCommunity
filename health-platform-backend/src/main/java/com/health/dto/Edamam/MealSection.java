package com.health.dto.Edamam;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class MealSection {
    private MealAcceptGroup accept; // 餐段筛选条件（同全局结构）
    private Map<String, MealSection> sections; // 子餐段（递归支持）
    private List<String> exclude; // 排除食谱
    private Map<String, NutrientRange> fit; // 餐段营养限制
}