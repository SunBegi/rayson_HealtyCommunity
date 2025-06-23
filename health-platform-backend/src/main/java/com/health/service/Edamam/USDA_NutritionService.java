package com.health.service.Edamam;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.entity.AiEntity.NutritionData;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class USDA_NutritionService {

    @Value("${usda.api-key}")
    private String apiKey;

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public USDA_NutritionService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.baseUrl("https://api.nal.usda.gov").build();
        this.objectMapper = objectMapper;
    }

    public Mono<NutritionData> getNutritionData(String foodName) {
        String encodedFoodName = URLEncoder.encode(foodName, StandardCharsets.UTF_8);
        String url = String.format("/fdc/v1/foods/search?api_key=%s&query=%s&pageSize=1", apiKey, encodedFoodName);

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(String.class)
                .flatMap(this::parseNutritionResponse);
    }

    private Mono<NutritionData> parseNutritionResponse(String jsonResponse) {
        try {
            JsonNode rootNode = objectMapper.readTree(jsonResponse);
            JsonNode foods = rootNode.path("foods");

            if (foods.isEmpty()) {
                return Mono.just(new NutritionData()); // 返回空数据
            }

            JsonNode firstFood = foods.get(0);
            JsonNode nutrients = firstFood.path("foodNutrients");

            NutritionData nutrition = new NutritionData();
            nutrition.setFoodName(firstFood.path("description").asText());

            for (JsonNode nutrient : nutrients) {
                String nutrientName = nutrient.path("nutrientName").asText();
                double value = nutrient.path("value").asDouble();

                switch (nutrientName) {
                    case "Energy":
                        nutrition.setCalories(value);
                        break;
                    case "Protein":
                        nutrition.setProtein(value);
                        break;
                    case "Total lipid (fat)":
                        nutrition.setFat(value);
                        break;
                    case "Fatty acids, total saturated":
                        nutrition.setSaturatedFat(value);
                        break;
                    case "Carbohydrate, by difference":
                        nutrition.setCarbs(value);
                        break;
                    case "Fiber, total dietary":
                        nutrition.setFiber(value);
                        break;
                    case "Sugars, total including NLEA":
                        nutrition.setSugar(value);
                        break;
                }
            }

            return Mono.just(nutrition);
        } catch (Exception e) {
            return Mono.error(new RuntimeException("解析营养数据失败", e));
        }
    }
}