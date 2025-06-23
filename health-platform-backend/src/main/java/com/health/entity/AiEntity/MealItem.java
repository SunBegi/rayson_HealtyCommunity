package com.health.entity.AiEntity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class MealItem {

    private String label;         // 菜品名称
    private double calories;      // 热量（千卡）
    private String description;   // 菜品描述
    private String url;
    private String imageUrl;
   /* @JsonProperty("ingredientLines")  // 映射 JSON 中的字段名*/
    private List<String> ingredients;

    @JsonProperty("dietLabels")       // 直接匹配
    private List<String> dietLabels;
    private NutritionData nutrients;  // 营养成分（可选，根据API响应扩展）

}