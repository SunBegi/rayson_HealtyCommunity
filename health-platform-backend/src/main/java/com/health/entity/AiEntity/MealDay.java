package com.health.entity.AiEntity;


import lombok.Data;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class MealDay {
    private final Map<String, List<MealItem>> meals = new HashMap<>(); // 支持多级餐段，如"lunch.starter"

    public void setMeal(String sectionPath, List<MealItem> items) {
        meals.put(sectionPath.toLowerCase(), items);
    }
}