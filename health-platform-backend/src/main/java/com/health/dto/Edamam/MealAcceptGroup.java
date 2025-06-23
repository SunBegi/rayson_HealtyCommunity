package com.health.dto.Edamam;

import lombok.Data;

import java.util.List;

@Data
public class MealAcceptGroup {
    private List<MealAcceptItem> all; // 筛选条件集合
}