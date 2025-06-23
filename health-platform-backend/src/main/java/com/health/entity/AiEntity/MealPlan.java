package com.health.entity.AiEntity;

import lombok.Data;
import java.util.HashMap;
import java.util.Map;

@Data
public class MealPlan {
    private final Map<String, MealDay> days = new HashMap<>(); // 存储多天计划，如"day1", "day2"

    public void addDay(String dayKey, MealDay day) {
        days.put(dayKey, day);
    }
}