// EdamamConfig.java
package com.health.config;

import com.rabbitmq.client.BasicProperties;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "edamam")
public class EdamamConfig {

    // 对应配置里的 edamam.nutrition
    private NutritionConfig nutrition;
    // 对应配置里的 edamam.meal-planner，属性名是 mealPlanner（驼峰）
    private MealPlannerConfig mealPlanner;

    @Data
    public static class NutritionConfig {
        private String appId;   // 对应 edamam.nutrition.app-id
        private String appKey;  // 对应 edamam.nutrition.app-key
        private String apiUrl = "https://api.edamam.com/api/nutrition-data";
    }

    @Data
    public static class MealPlannerConfig {
        private String appId;   // 对应 edamam.meal-planner.app-id
        private String appKey;  // 对应 edamam.meal-planner.app-key
        private String apiUrl = "https://api.edamam.com";

    }
}