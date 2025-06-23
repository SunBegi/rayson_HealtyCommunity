package com.health.service.Edamam;

import com.google.gson.*;
import com.health.entity.AiEntity.NutritionData;
import com.health.config.EdamamConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
@Slf4j
public class EdamamNutritionService {
    private final EdamamConfig edamamConfig;
    private final OkHttpClient httpClient;

    public NutritionData getNutritionData(String englishFoodName) throws IOException {
        String encodedFoodName = URLEncoder.encode("100g " + englishFoodName, StandardCharsets.UTF_8);
        String url = edamamConfig.getNutrition().getApiUrl() + "?" +
                "app_id=" + edamamConfig.getNutrition().getAppId() +
                "&app_key=" + edamamConfig.getNutrition().getAppKey() +
                "&ingr=" + encodedFoodName;

        Request request = new Request.Builder().url(url).get().build();

        try (Response response = httpClient.newCall(request).execute()) {
            String json = response.body().string();
            log.debug("Edamam API响应: {}", json);
            return parseNutrition(json);
        }
    }

    private NutritionData parseNutrition(String json) {
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonArray ingredients = root.getAsJsonArray("ingredients");

            if (ingredients == null || ingredients.isEmpty()) {
                log.warn("Edamam响应中缺少食材信息");
                return new NutritionData();
            }

            // 1. 解析食材对象
            JsonObject ingredient = ingredients.get(0).getAsJsonObject();
            JsonArray parsed = ingredient.getAsJsonArray("parsed"); // 获取parsed数组

            if (parsed == null || parsed.isEmpty()) {
                log.warn("Edamam响应中缺少parsed数据");
                return new NutritionData();
            }

            JsonObject parsedItem = parsed.get(0).getAsJsonObject();
            JsonObject nutrients = parsedItem.getAsJsonObject("nutrients"); // 营养数据在此处

            if (nutrients == null) {
                log.warn("Edamam响应中缺少营养数据");
                return new NutritionData();
            }

            // 2. 填充营养数据
            NutritionData data = new NutritionData();
            data.setCalories(getValue(nutrients, "ENERC_KCAL"));       // 卡路里
            data.setProtein(getValue(nutrients, "PROCNT"));           // 蛋白质
            data.setFat(getValue(nutrients, "FAT"));                  // 总脂肪
            data.setSaturatedFat(getValue(nutrients, "FASAT"));       // 饱和脂肪
            data.setFapU(getValue(nutrients, "FAPU"));                // 新增解析FAPU字段
            data.setCarbs(getValue(nutrients, "CHOCDF"));             // 碳水化合物
            data.setFiber(getValue(nutrients, "FIBTG"));              // 纤维
            data.setSugar(getValue(nutrients, "SUGAR"));              // 糖

            // 3. 解析食物名称（从parsed中获取）
            data.setFoodName(parsedItem.has("food") ?
                    parsedItem.get("food").getAsString() :
                    "Unknown");

            return data;
        } catch (Exception e) {
            log.error("解析Edamam响应失败: {}", json, e);
            return new NutritionData();
        }
    }

    private double getValue(JsonObject nutrients, String key) {
        JsonElement element = nutrients.get(key);
        if (element == null) return 0;

        try {
            if (element.isJsonPrimitive()) {
                return element.getAsDouble(); // 处理直接数值（如部分旧接口返回的格式）
            } else if (element.isJsonObject()) {
                JsonObject obj = element.getAsJsonObject();
                return obj.has("quantity") ? obj.get("quantity").getAsDouble() : 0; // 处理标准格式
            }
        } catch (Exception e) {
            log.warn("解析营养数据{}失败: {}", key, e.getMessage());
        }
        return 0;
    }
}