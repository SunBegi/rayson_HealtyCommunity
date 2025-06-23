package com.health.entity.AiEntity;

import lombok.Data;

@Data
public class NutritionData {
    private double calories;         // 卡路里（ENERC_KCAL）
    private double protein;          // 蛋白质（PROCNT）
    private double fat;              // 总脂肪（FAT）
    private double saturatedFat;     // 饱和脂肪（FASAT）
    private double fapU; // 多不饱和脂肪（对应Edamam的FAPU字段）
    private double carbs;            // 碳水化合物（CHOCDF）
    private double fiber;            // 纤维（FIBTG）
    private double sugar;            // 糖（SUGAR）
    private String foodName;         // 食物名称
}