package com.health.dto.Edamam;

import lombok.Data;

import java.util.List;

@Data
public class MealAcceptItem {
    private List<String> dish;
    private List<String> meal;
    private List<String> health;
    private List<String> diet;
    private List<String> cuisine;
    private List<String> caution;
}