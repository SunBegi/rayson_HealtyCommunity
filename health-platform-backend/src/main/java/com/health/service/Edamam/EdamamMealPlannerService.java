package com.health.service.Edamam;

import com.google.gson.*;
import com.health.entity.AiEntity.MealDay;
import com.health.entity.AiEntity.MealItem;
import com.health.entity.AiEntity.MealPlan;
import com.health.entity.AiEntity.NutritionData;
import com.health.config.EdamamConfig;
import com.health.dto.Edamam.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EdamamMealPlannerService {
    private final EdamamConfig edamamConfig;
    private final OkHttpClient httpClient;
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final String API_ENDPOINT = "/api/meal-planner/v1/{app_id}/select";
    private static final String RECIPE_DETAIL_ENDPOINT = "/api/recipes/v2/by-uri";
    private static final int MAX_RETRIES = 3;
    private static final Set<Integer> RETRYABLE_STATUS_CODES = Set.of(429, 500, 502, 503, 504);
    private final Map<String, JsonObject> recipeCache = new ConcurrentHashMap<>();
    private final Map<String, Boolean> apiKeyCache = new ConcurrentHashMap<>();

    /**
     * 生成膳食计划的核心方法
     */
    public Mono<MealPlan> generateMealPlan(MealPlanRequest request) {
        return Mono.fromCallable(() -> {
            if (!validateMealPlannerApiKey()) {
                throw new EdamamApiException("API密钥验证失败", 401, "无效的API密钥或权限不足");
            }

            JsonObject requestBody = buildEdamamRequestBody(request);
            String jsonBody = requestBody.toString();
            logRequestDetails(jsonBody);

            String url = buildEdamamUrl();
            int retries = 0;

            while (true) {
                try (Response response = executeRequest(url, jsonBody)) {
                    String responseBody = response.body().string();
                    logResponseDetails(response, responseBody);

                    if (!response.isSuccessful()) {
                        if (retries < MAX_RETRIES && RETRYABLE_STATUS_CODES.contains(response.code())) {
                            int backoffMillis = (int) (Math.pow(2, retries) * 1000);
                            log.warn("请求失败，状态码: {}, 尝试重试 {} / {}", response.code(), retries + 1, MAX_RETRIES);
                            Thread.sleep(backoffMillis);
                            retries++;
                            continue;
                        }
                        handleErrorResponse(response.code(), responseBody);
                    }

                    // 检查是否返回INCOMPLETE状态
                    MealPlan mealPlan = parseMealPlan(responseBody, request.getPlan().getSections());
                    if (mealPlan.getDays().isEmpty()) {
                        // 如果返回INCOMPLETE或空结果，尝试减少条件重试
                        JsonObject responseJson = JsonParser.parseString(responseBody).getAsJsonObject();
                        if (responseJson.has("status") && "INCOMPLETE".equals(responseJson.get("status").getAsString())) {
                            log.warn("API返回INCOMPLETE状态，尝试减少筛选条件后重试");
                            JsonObject relaxedRequestBody = buildRelaxedRequestBody(request);
                            if (relaxedRequestBody != null) {
                                jsonBody = relaxedRequestBody.toString();
                                log.debug("使用放宽条件后的请求体重试，请求体长度: {}字符", jsonBody.length());
                                retries = 0; // 重置重试计数
                                continue; // 使用放宽后的条件重试
                            }
                        }
                    }
                    
                    return mealPlan;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new EdamamApiException("请求被中断", 500, e.getMessage());
                } catch (IOException e) {
                    // 网络错误使用503（服务不可用）状态码，而不是hashCode
                    throw new EdamamApiException("HTTP请求失败: " + e.getMessage(), 503, e.getMessage());
                }
            }
        });
    }

    /**
     * 构建符合Edamam API规范的请求体
     */
    private JsonObject buildEdamamRequestBody(MealPlanRequest request) {
        JsonObject root = new JsonObject();
        root.addProperty("size", request.getSize());

       /* // 添加代谢信息
        if (request.getProfile() != null) {
            JsonObject profile = new JsonObject();
            profile.addProperty("gender", request.getProfile().getGender());
            profile.addProperty("height", request.getProfile().getHeight());
            profile.addProperty("weight", request.getProfile().getWeight());
            profile.addProperty("age", request.getProfile().getAge());
            profile.addProperty("activity-level", "moderate_activity");
            root.add("profile", profile);
        }*/

        // 构建plan部分
        JsonObject planJson = new JsonObject();

        // 处理全局筛选条件
        if (request.getPlan().getAccept() != null && request.getPlan().getAccept().getAll() != null) {
            JsonObject acceptJson = new JsonObject();
            JsonArray allConditions = new JsonArray();

            // 合并所有acceptItem的字段（前端可能传多个item，每个item包含不同的字段）
            List<String> mealList = new ArrayList<>();
            List<String> dishList = new ArrayList<>();
            List<String> dietList = new ArrayList<>();
            List<String> healthList = new ArrayList<>();
            List<String> cautionList = new ArrayList<>();
            List<String> cuisineList = new ArrayList<>();

            for (MealAcceptItem acceptItem : request.getPlan().getAccept().getAll()) {
                if (acceptItem.getMeal() != null) mealList.addAll(acceptItem.getMeal());
                if (acceptItem.getDish() != null) dishList.addAll(acceptItem.getDish());
                if (acceptItem.getDiet() != null) dietList.addAll(acceptItem.getDiet());
                if (acceptItem.getHealth() != null) healthList.addAll(acceptItem.getHealth());
                if (acceptItem.getCaution() != null) cautionList.addAll(acceptItem.getCaution());
                if (acceptItem.getCuisine() != null) cuisineList.addAll(acceptItem.getCuisine());
            }

            // 添加各种类型的筛选条件（按API要求的顺序，并验证格式）
            addConditionIfNotNull(allConditions, "meal", mealList.isEmpty() ? null : mealList);
            addConditionIfNotNull(allConditions, "dish", dishList.isEmpty() ? null : dishList);
            addConditionIfNotNull(allConditions, "diet", dietList.isEmpty() ? null : dietList);
            addConditionIfNotNull(allConditions, "health", healthList.isEmpty() ? null : healthList);
            addConditionIfNotNull(allConditions, "caution", cautionList.isEmpty() ? null : cautionList);
            addConditionIfNotNull(allConditions, "cuisine", cuisineList.isEmpty() ? null : cuisineList);

            if (!allConditions.isEmpty()) {
                acceptJson.add("all", allConditions);
                planJson.add("accept", acceptJson);
            }
        }

        // 处理全局营养限制（验证营养代码是否有效）
        if (request.getPlan().getFit() != null && !request.getPlan().getFit().isEmpty()) {
            JsonObject fitJson = new JsonObject();
            request.getPlan().getFit().forEach((nutrient, range) -> {
                // 验证营养代码格式（应该是大写字母和数字，如 ENERC_KCAL）
                if (nutrient != null && range != null && 
                    (range.getMin() != null || range.getMax() != null)) {
                    // 只添加有效的营养范围（min和max至少有一个不为null）
                    if (range.getMin() != null || range.getMax() != null) {
                fitJson.add(nutrient, buildRangeObject(range));
                    }
                }
            });
            if (fitJson.size() > 0) {
            planJson.add("fit", fitJson);
            }
        }

        // 处理餐段配置
        if (request.getPlan().getSections() != null) {
            planJson.add("sections", buildSections(request.getPlan().getSections()));
        }

        root.add("plan", planJson);
        log.debug("构建的请求体: {}", root);
        return root;
    }

    /**
     * 构建放宽条件的请求体（当API返回INCOMPLETE时使用）
     * 策略：减少health和diet标签数量，只保留最基础的几个
     */
    private JsonObject buildRelaxedRequestBody(MealPlanRequest request) {
        try {
            JsonObject root = new JsonObject();
            root.addProperty("size", request.getSize());

            JsonObject planJson = new JsonObject();

            // 处理全局筛选条件 - 减少health和diet标签
            if (request.getPlan().getAccept() != null && request.getPlan().getAccept().getAll() != null) {
                JsonObject acceptJson = new JsonObject();
                JsonArray allConditions = new JsonArray();

                List<String> mealList = new ArrayList<>();
                List<String> dishList = new ArrayList<>();
                List<String> dietList = new ArrayList<>();
                List<String> healthList = new ArrayList<>();
                List<String> cautionList = new ArrayList<>();
                List<String> cuisineList = new ArrayList<>();

                for (MealAcceptItem acceptItem : request.getPlan().getAccept().getAll()) {
                    if (acceptItem.getMeal() != null) mealList.addAll(acceptItem.getMeal());
                    if (acceptItem.getDish() != null) dishList.addAll(acceptItem.getDish());
                    if (acceptItem.getDiet() != null) dietList.addAll(acceptItem.getDiet());
                    if (acceptItem.getHealth() != null) healthList.addAll(acceptItem.getHealth());
                    if (acceptItem.getCaution() != null) cautionList.addAll(acceptItem.getCaution());
                    if (acceptItem.getCuisine() != null) cuisineList.addAll(acceptItem.getCuisine());
                }

                // 放宽策略：只保留最基础的标签
                // diet: 只保留balanced（最基础的）
                List<String> relaxedDietList = dietList.isEmpty() ? Collections.emptyList() : List.of("balanced");
                // health: 只保留前3个（如果有很多的话）
                List<String> relaxedHealthList = healthList.isEmpty() ? Collections.emptyList() : 
                    healthList.size() > 3 ? healthList.subList(0, 3) : healthList;
                
                // 过滤并添加条件
                addConditionIfNotNull(allConditions, "meal", mealList.isEmpty() ? null : mealList);
                addConditionIfNotNull(allConditions, "dish", dishList.isEmpty() ? null : dishList);
                addConditionIfNotNull(allConditions, "diet", relaxedDietList.isEmpty() ? null : relaxedDietList);
                addConditionIfNotNull(allConditions, "health", relaxedHealthList.isEmpty() ? null : relaxedHealthList);
                // caution和cuisine不添加（减少条件）

                if (!allConditions.isEmpty()) {
                    acceptJson.add("all", allConditions);
                    planJson.add("accept", acceptJson);
                }
            }

            // 保留营养限制
            if (request.getPlan().getFit() != null && !request.getPlan().getFit().isEmpty()) {
                JsonObject fitJson = new JsonObject();
                request.getPlan().getFit().forEach((nutrient, range) -> {
                    if (nutrient != null && range != null && 
                        (range.getMin() != null || range.getMax() != null)) {
                        if (range.getMin() != null || range.getMax() != null) {
                            fitJson.add(nutrient, buildRangeObject(range));
                        }
                    }
                });
                if (fitJson.size() > 0) {
                    planJson.add("fit", fitJson);
                }
            }

            // 保留餐段配置（但减少dish条件）
            if (request.getPlan().getSections() != null) {
                planJson.add("sections", buildRelaxedSections(request.getPlan().getSections()));
            }

            root.add("plan", planJson);
            log.debug("构建放宽条件后的请求体完成");
            return root;
        } catch (Exception e) {
            log.error("构建放宽条件请求体失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 构建放宽条件的餐段配置
     */
    private JsonObject buildRelaxedSections(Map<String, MealSection> sectionsMap) {
        JsonObject sectionsJson = new JsonObject();

        if (sectionsMap == null) {
            return sectionsJson;
        }

        sectionsMap.forEach((sectionName, sectionConfig) -> {
            JsonObject sectionJson = new JsonObject();

            // 处理筛选条件 - 只保留meal，移除dish等其他条件
            if (sectionConfig.getAccept() != null && sectionConfig.getAccept().getAll() != null) {
                JsonObject acceptJson = new JsonObject();
                JsonArray allConditions = new JsonArray();

                List<String> mealList = new ArrayList<>();

                for (MealAcceptItem acceptItem : sectionConfig.getAccept().getAll()) {
                    if (acceptItem.getMeal() != null) mealList.addAll(acceptItem.getMeal());
                    // 不添加dish、diet、health等条件，减少限制
                }

                // 只添加meal条件
                addConditionIfNotNull(allConditions, "meal", mealList.isEmpty() ? null : mealList);

                if (!allConditions.isEmpty()) {
                    acceptJson.add("all", allConditions);
                    sectionJson.add("accept", acceptJson);
                }
            }

            sectionsJson.add(sectionName, sectionJson);
        });

        return sectionsJson;
    }

    /**
     * 递归构建餐段配置
     */
    private JsonObject buildSections(Map<String, MealSection> sectionsMap) {
        JsonObject sectionsJson = new JsonObject();

        if (sectionsMap == null) {
            return sectionsJson;
        }

        sectionsMap.forEach((sectionName, sectionConfig) -> {
            JsonObject sectionJson = new JsonObject();

            // 处理筛选条件
            if (sectionConfig.getAccept() != null && sectionConfig.getAccept().getAll() != null) {
                JsonObject acceptJson = new JsonObject();
                JsonArray allConditions = new JsonArray();

                // 合并所有acceptItem的字段（前端可能传多个item，每个item包含不同的字段）
                List<String> mealList = new ArrayList<>();
                List<String> dishList = new ArrayList<>();
                List<String> dietList = new ArrayList<>();
                List<String> healthList = new ArrayList<>();
                List<String> cautionList = new ArrayList<>();
                List<String> cuisineList = new ArrayList<>();

                for (MealAcceptItem acceptItem : sectionConfig.getAccept().getAll()) {
                    if (acceptItem.getMeal() != null) mealList.addAll(acceptItem.getMeal());
                    if (acceptItem.getDish() != null) dishList.addAll(acceptItem.getDish());
                    if (acceptItem.getDiet() != null) dietList.addAll(acceptItem.getDiet());
                    if (acceptItem.getHealth() != null) healthList.addAll(acceptItem.getHealth());
                    if (acceptItem.getCaution() != null) cautionList.addAll(acceptItem.getCaution());
                    if (acceptItem.getCuisine() != null) cuisineList.addAll(acceptItem.getCuisine());
                }

                // 添加各种类型的筛选条件（按API要求的顺序，并验证格式）
                addConditionIfNotNull(allConditions, "meal", mealList.isEmpty() ? null : mealList);
                addConditionIfNotNull(allConditions, "dish", dishList.isEmpty() ? null : dishList);
                addConditionIfNotNull(allConditions, "diet", dietList.isEmpty() ? null : dietList);
                addConditionIfNotNull(allConditions, "health", healthList.isEmpty() ? null : healthList);
                addConditionIfNotNull(allConditions, "caution", cautionList.isEmpty() ? null : cautionList);
                addConditionIfNotNull(allConditions, "cuisine", cuisineList.isEmpty() ? null : cuisineList);

                if (!allConditions.isEmpty()) {
                    acceptJson.add("all", allConditions);
                    sectionJson.add("accept", acceptJson);
                }
            }

            // 处理营养限制
            if (sectionConfig.getFit() != null) {
                JsonObject fitJson = new JsonObject();
                sectionConfig.getFit().forEach((nutrient, range) -> {
                    fitJson.add(nutrient, buildRangeObject(range));
                });
                sectionJson.add("fit", fitJson);
            }

            // 处理排除食谱
            if (sectionConfig.getExclude() != null && !sectionConfig.getExclude().isEmpty()) {
                sectionJson.add("exclude", buildJsonArray(sectionConfig.getExclude()));
            }

            // 递归处理子餐段
            if (sectionConfig.getSections() != null && !sectionConfig.getSections().isEmpty()) {
                sectionJson.add("sections", buildSections(sectionConfig.getSections()));
            }

            sectionsJson.add(sectionName, sectionJson);
        });

        return sectionsJson;
    }

    /**
     * 添加条件到JSON数组（如果不为空）
     * 兜底策略：如果用户选择了选项但全部被过滤，自动添加一个基础的、确定支持的选项，确保有结果输出
     */
    private void addConditionIfNotNull(JsonArray conditions, String key, List<String> values) {
        if (values != null && !values.isEmpty()) {
            // 验证和过滤标签
            List<String> filteredValues = filterValidLabels(key, values);
            // 只在DEBUG级别记录过滤详情，减少日志量
            if (filteredValues.size() < values.size()) {
                log.debug("过滤{}标签: 原始{}个 -> 过滤后{}个", key, values.size(), filteredValues.size());
            }
            
            // 兜底策略：如果用户选择了选项但全部被过滤，添加一个基础的、确定支持的选项
            if (filteredValues.isEmpty() && !values.isEmpty()) {
                List<String> fallbackValues = getFallbackLabels(key);
                if (!fallbackValues.isEmpty()) {
                    filteredValues = fallbackValues;
                    log.debug("{}标签全部被过滤，自动添加兜底选项: {}", key, fallbackValues);
                } else {
                    log.debug("{}标签全部被过滤，且无兜底选项，不添加到请求中", key);
                }
            }
            
            if (!filteredValues.isEmpty()) {
            JsonObject condition = new JsonObject();
                condition.add(key, buildJsonArray(filteredValues));
            conditions.add(condition);
            }
        }
    }
    
    /**
     * 获取兜底标签（当用户选择的所有选项都被过滤时使用）
     * 返回基础的、确定支持的选项，确保API能够返回结果
     */
    private List<String> getFallbackLabels(String labelType) {
        if ("diet".equals(labelType)) {
            // diet: 使用最基础的"balanced"（均衡饮食）
            return List.of("balanced");
        } else if ("dish".equals(labelType)) {
            // dish: 使用最基础的"main course"（主菜）
            return List.of("main course");
        } else if ("meal".equals(labelType)) {
            // meal: 使用基础的三个餐段
            return List.of("breakfast", "lunch", "dinner");
        } else if ("health".equals(labelType)) {
            // health: 不添加兜底（health是可选的，不影响结果生成）
            return Collections.emptyList();
        } else if ("caution".equals(labelType)) {
            // caution: 不添加兜底（caution全部不支持，且不影响结果生成）
            return Collections.emptyList();
        } else {
            // 其他类型：不添加兜底
            return Collections.emptyList();
        }
    }

    /**
     * 验证和过滤标签，只保留Edamam API支持的标签
     */
    private List<String> filterValidLabels(String labelType, List<String> labels) {
        if (labels == null || labels.isEmpty()) {
            return Collections.emptyList();
        }

        Set<String> validLabels;
        if ("diet".equals(labelType)) {
            // Edamam Meal Planner API 支持的 diet 标签（全小写）
            validLabels = Set.of(
                "balanced", "high-fiber", "high-protein", 
                "low-carb", "low-fat", "low-sodium"
            );
        } else if ("health".equals(labelType)) {
            // Edamam API 支持的 health 标签（全小写）
            validLabels = Set.of(
                "vegetarian", "vegan", "gluten-free", "peanut-free",
                "tree-nut-free", "soy-free", "fish-free", "shellfish-free",
                "egg-free", "dairy-free", "alcohol-free", "pork-free",
                "red-meat-free", "crustacean-free", "sesame-free", "wheat-free"
            );
        } else if ("caution".equals(labelType)) {
            // Edamam Meal Planner API 对 caution 标签的支持非常有限
            // 根据实际API错误：Dairy-Free、Gluten-Free 都不支持
            // 采用最保守策略：过滤掉所有caution标签，避免API报错
            // 如果将来确认某些标签支持，可以添加到这个集合中
            validLabels = Collections.emptySet(); // 空集合，所有caution标签都会被过滤
            // 注意：目前Meal Planner API似乎不支持caution标签，所有caution标签都会被过滤掉
        } else if ("meal".equals(labelType)) {
            // Edamam API 支持的 meal 类型
            validLabels = Set.of("breakfast", "lunch", "dinner", "snack", "teatime");
        } else if ("dish".equals(labelType)) {
            // Edamam Meal Planner API 支持的 dish 类型（注意：API使用小写，&前后有空格）
            // 根据实际API错误，采用最保守策略，只保留最基础的、确定支持的标签
            // API明确不支持（根据错误日志）：
            //   - cookies & biscuits, grain, sandwich, beverage, pie & tart
            // 采用最保守策略：只保留最基础的几个标签，其他不确定的一律过滤
            // 只保留最基础的、确定支持的标签，避免API报错
            validLabels = Set.of(
                "main course", "side dish",
                "salad", "soup",
                "seafood", "pasta", "pizza"
                // 注意：已移除的不支持标签（API明确报错）：
                //   cookies & biscuits, grain, sandwich, beverage, pie & tart
                // 已移除的不确定标签（保守策略）：
                //   dessert, appetizer, bread, pancake, pastry, egg
                // 如果还有其他标签报错，继续移除，只保留确定支持的
            );
        } else {
            // 其他类型（cuisine等）直接返回，但转换为小写
            return labels.stream()
                .map(String::toLowerCase)
                .distinct()
                .collect(Collectors.toList());
        }

        // 过滤标签（caution保持原始格式，其他转换为小写）
        List<String> filtered;
        if ("caution".equals(labelType)) {
            // caution标签保持原始格式（首字母大写）
            filtered = labels.stream()
                .map(this::convertCautionLabel)
                .filter(label -> label != null) // 过滤掉null值（不支持的标签）
                .filter(validLabels::contains)
                .distinct()
                .collect(Collectors.toList());
        } else if ("dish".equals(labelType)) {
            // dish标签需要特殊处理：转换为小写并处理&符号
            filtered = labels.stream()
                .map(label -> {
                    if (label == null) return null;
                    String lower = label.toLowerCase().trim();
                    // 处理可能的格式差异
                    lower = lower.replace("&", " & "); // 确保 & 前后有空格
                    lower = lower.replaceAll("\\s+", " "); // 规范化空格
                    return lower;
                })
                .filter(label -> label != null && validLabels.contains(label))
                .distinct()
                .collect(Collectors.toList());
        } else {
            // 其他类型转换为小写
            filtered = labels.stream()
                .map(String::toLowerCase)
                .filter(validLabels::contains)
                .distinct()
                .collect(Collectors.toList());
        }

        if (filtered.size() < labels.size()) {
            List<String> removed = new ArrayList<>();
            if ("caution".equals(labelType)) {
                // caution标签需要转换格式后再检查
                for (String label : labels) {
                    String converted = convertCautionLabel(label);
                    if (converted == null || !validLabels.contains(converted)) {
                        removed.add(label);
                    }
                }
            } else if ("dish".equals(labelType)) {
                // dish标签需要转换格式后再检查
                for (String label : labels) {
                    String normalized = label != null ? label.toLowerCase().trim() : null;
                    if (normalized != null) {
                        normalized = normalized.replace("&", " & ").replaceAll("\\s+", " ");
                    }
                    if (normalized == null || !validLabels.contains(normalized)) {
                        removed.add(label);
                    }
                }
            } else {
                removed = labels.stream()
                    .map(String::toLowerCase)
                    .filter(label -> !validLabels.contains(label))
                    .collect(Collectors.toList());
            }
            log.warn("过滤了不支持的{}标签: 原始{}个，过滤后{}个，已移除: {}", 
                labelType, labels.size(), filtered.size(), removed);
        }

        return filtered;
    }

    /**
     * 转换caution标签格式（转换为首字母大写格式，并处理特殊映射）
     * 注意：由于Meal Planner API对caution标签支持非常有限（Dairy-Free、Gluten-Free都不支持），
     * 目前采用最保守策略：过滤掉所有caution标签，避免API报错
     */
    private String convertCautionLabel(String label) {
        if (label == null || label.isEmpty()) {
            return label;
        }
        
        // 注意：由于Meal Planner API对caution标签支持有限，所有caution标签都会被过滤
        // 根据实际API错误：Dairy-Free、Gluten-Free 都不支持
        // 如果将来API支持某些标签，可以在这里添加映射逻辑
        // 目前直接返回null，让所有caution标签都被过滤掉
        return null; // 所有caution标签都被过滤，避免API报错
    }

    /**
     * 构建JSON数组
     */
    private JsonArray buildJsonArray(List<String> list) {
        JsonArray array = new JsonArray();
        list.forEach(array::add);
        return array;
    }

    /**
     * 构建范围对象
     */
    private JsonObject buildRangeObject(NutrientRange range) {
        JsonObject rangeObj = new JsonObject();
        if (range.getMin() != null) rangeObj.addProperty("min", range.getMin());
        if (range.getMax() != null) rangeObj.addProperty("max", range.getMax());
        return rangeObj;
    }

    /**
     * 执行HTTP请求
     */
    private Response executeRequest(String url, String jsonBody) throws IOException {
        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(JSON, jsonBody))
                .addHeader("Authorization", buildBasicAuth())
                .addHeader("Edamam-Account-User", "anonymous")
                .addHeader("Content-Type", "application/json")
                .build();

        return httpClient.newCall(request).execute();
    }

    /**
     * 解析膳食计划响应
     */
    private MealPlan parseMealPlan(String json, Map<String, MealSection> requestSections) {
        MealPlan mealPlan = new MealPlan();

        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();

            // 检查API返回的状态
            if (root.has("status")) {
                String status = root.get("status").getAsString();
                if ("INCOMPLETE".equals(status)) {
                    log.warn("Edamam API返回INCOMPLETE状态，可能原因：1) 条件过于严格无法生成餐单 2) API正在异步处理中");
                    // 返回空的MealPlan，而不是抛出异常，让前端显示友好提示
                    return mealPlan;
                }
            }

            if (root.has("selection") && root.get("selection").isJsonArray()) {
                JsonArray selection = root.getAsJsonArray("selection");

                List<MealDay> mealDays = selection.asList().parallelStream()
                        .map(dayElement -> parseDay(dayElement.getAsJsonObject(), requestSections))
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

                AtomicInteger dayCounter = new AtomicInteger(1);
                mealDays.forEach(day -> {
                    mealPlan.addDay("day" + dayCounter.getAndIncrement(), day);
                });
            } else {
                log.warn("Edamam API响应中未找到selection字段，响应内容: {}", json);
            }

            return mealPlan;
        } catch (Exception e) {
            log.error("解析膳食计划失败: {}", e.getMessage(), e);
            throw new RuntimeException("解析膳食计划响应失败", e);
        }
    }

    /**
     * 解析单日的膳食安排
     */
    private MealDay parseDay(JsonObject dayData, Map<String, MealSection> requestSections) {
        MealDay mealDay = new MealDay();
        requestSections = Objects.requireNonNullElse(requestSections, Collections.emptyMap());

        // 处理响应中的sections结构
        if (dayData.has("sections")) {
            parseSections(mealDay, "", dayData.getAsJsonObject("sections"));
            log.debug("成功解析复杂膳食结构（包含sections）");
        }
        // 无sections时，使用请求中的餐段名称
        else if (!requestSections.isEmpty()) {
            requestSections.forEach((sectionName, sectionConfig) -> {
                parseSimpleMeal(mealDay, dayData, sectionName);
            });
            log.debug("成功解析简单膳食结构（使用请求餐段名称）");
        }
        // 兜底逻辑：请求中无餐段时使用default
        else {
            log.warn("请求中未定义餐段，使用默认餐段名称");
            parseLinksMeal(mealDay, dayData);
            parseAssignedMeal(mealDay, dayData);
        }

        return mealDay;
    }

    /**
     * 解析简单餐段
     */
    private void parseSimpleMeal(MealDay mealDay, JsonObject dayData, String sectionName) {
        try {
            // 优先从_links解析
            if (dayData.has("_links")) {
                String recipeUrl = dayData.getAsJsonObject("_links")
                        .getAsJsonObject("self")
                        .get("href").getAsString();
                MealItem item = fetchRecipeDetails(recipeUrl);
                if (item != null) {
                    mealDay.setMeal(sectionName.toLowerCase(), Collections.singletonList(item));
                }
            }
            // 备用从assigned解析
            else if (dayData.has("assigned")) {
                String recipeUri = dayData.get("assigned").getAsString();
                String recipeApiUrl = buildRecipeApiUrl(recipeUri);
                MealItem item = fetchRecipeDetails(recipeApiUrl);
                if (item != null) {
                    mealDay.setMeal(sectionName.toLowerCase(), Collections.singletonList(item));
                }
            }
        } catch (Exception e) {
            log.error("解析简单餐段失败: {}", e.getMessage());
        }
    }

    /**
     * 解析_links字段中的API端点URL
     */
    private void parseLinksMeal(MealDay mealDay, JsonObject dayData) {
        try {
            if (dayData.has("_links") && dayData.getAsJsonObject("_links").has("self")) {
                String recipeUrl = dayData.getAsJsonObject("_links")
                        .getAsJsonObject("self").get("href").getAsString();
                MealItem item = fetchRecipeDetails(recipeUrl);
                if (item != null) {
                    mealDay.setMeal("default", Collections.singletonList(item));
                }
            }
        } catch (Exception e) {
            log.error("解析_links结构失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 解析assigned字段中的本体URI
     */
    private void parseAssignedMeal(MealDay mealDay, JsonObject dayData) {
        try {
            if (dayData.has("assigned")) {
                String recipeUri = dayData.get("assigned").getAsString();
                String recipeApiUrl = buildRecipeApiUrl(recipeUri);
                MealItem item = fetchRecipeDetails(recipeApiUrl);
                if (item != null) {
                    mealDay.setMeal("default", Collections.singletonList(item));
                }
            }
        } catch (Exception e) {
            log.error("解析assigned结构失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 递归解析餐段结构
     */
    private void parseSections(MealDay mealDay, String parentPath, JsonObject sectionsJson) {
        sectionsJson.entrySet().forEach(sectionEntry -> {
            String sectionPath = parentPath.isEmpty() ?
                    sectionEntry.getKey().toLowerCase() :
                    parentPath + "." + sectionEntry.getKey().toLowerCase();
            JsonObject sectionData = sectionEntry.getValue().getAsJsonObject();

            if (sectionData.has("sections")) {
                // 递归处理子餐段
                parseSections(mealDay, sectionPath, sectionData.getAsJsonObject("sections"));
            } else {
                // 解析叶节点餐品
                MealItem item = parseMealItem(sectionData);
                if (item != null) {
                    mealDay.setMeal(sectionPath, Collections.singletonList(item));
                }
            }
        });
    }

    /**
     * 解析餐品信息
     */
    private MealItem parseMealItem(JsonObject section) {
        try {
            String recipeUrl = null;

            // 优先使用_links中的URL
            if (section.has("_links") && !section.get("_links").isJsonNull()) {
                recipeUrl = section.getAsJsonObject("_links")
                        .getAsJsonObject("self")
                        .get("href").getAsString();
                log.debug("从_links.self.href获取食谱URL");
            }
            // 备用：从assigned构建URL
            else if (section.has("assigned") && !section.get("assigned").isJsonNull()) {
                String recipeUri = section.get("assigned").getAsString();
                log.debug("从assigned字段获取食谱URI");
                recipeUrl = buildRecipeApiUrl(recipeUri);
            }

            if (recipeUrl == null) {
                log.warn("无法获取食谱URL: {}", section);
                return null;
            }

            return fetchRecipeDetails(recipeUrl);
        } catch (Exception e) {
            log.error("解析餐品失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 获取食谱详情（带缓存）
     */
    private MealItem fetchRecipeDetails(String recipeUrl) {
        if (recipeCache.containsKey(recipeUrl)) {
            log.debug("从缓存获取食谱详情");
            return mapToMealItem(recipeCache.get(recipeUrl));
        }

        // 构建带认证参数的URL
        String fullUrl = appendApiCredentials(recipeUrl);
        log.debug("调用食谱详情API");

        try {
            int retries = 0;
            while (true) {
                Request request = new Request.Builder()
                        .url(fullUrl)
                        .get()
                        .addHeader("Edamam-Account-User", "anonymous")
                        .build();

                try (Response response = httpClient.newCall(request).execute()) {
                    if (!response.isSuccessful()) {
                        if (retries < MAX_RETRIES && RETRYABLE_STATUS_CODES.contains(response.code())) {
                            int backoffMillis = (int) (Math.pow(2, retries) * 1000);
                            log.warn("获取食谱详情失败，状态码: {}, 尝试重试 {} / {}",
                                    response.code(), retries + 1, MAX_RETRIES);
                            Thread.sleep(backoffMillis);
                            retries++;
                            continue;
                        }
                        log.error("获取食谱详情失败: {} {}", response.code(), fullUrl);
                        return null;
                    }

                    String responseBody = response.body().string();
                    log.debug("食谱详情响应: {}", responseBody);

                    JsonObject recipeDetails = JsonParser.parseString(responseBody).getAsJsonObject();
                    JsonObject recipe = extractRecipeFromResponse(recipeDetails);

                    if (recipe != null) {
                        recipeCache.put(recipeUrl, recipe); // 缓存结果
                        return mapToMealItem(recipe);
                    } else {
                        log.warn("食谱详情中未找到有效数据: {}", fullUrl);
                        return null;
                    }
                }
            }
        } catch (Exception e) {
            log.error("网络异常: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 将食谱详情映射到MealItem对象
     */
    private MealItem mapToMealItem(JsonObject recipe) {
        MealItem item = new MealItem();

        if (recipe.has("label"))
            item.setLabel(recipe.get("label").getAsString());

        if (recipe.has("image"))
            item.setImageUrl(recipe.get("image").getAsString());

        if (recipe.has("calories"))
            item.setCalories(recipe.get("calories").getAsDouble());

        if (recipe.has("ingredientLines")) {
            JsonArray ingredients = recipe.getAsJsonArray("ingredientLines");
            List<String> ingredientList = ingredients.asList().stream()
                    .map(JsonElement::getAsString)
                    .collect(Collectors.toList());
            item.setIngredients(ingredientList);
        }

        if (recipe.has("dietLabels")) {
            JsonArray dietLabels = recipe.getAsJsonArray("dietLabels");
            List<String> dietLabelList = dietLabels.asList().stream()
                    .map(JsonElement::getAsString)
                    .collect(Collectors.toList());
            item.setDietLabels(dietLabelList);
        }

        // 解析营养成分
        if (recipe.has("totalNutrients") && !recipe.get("totalNutrients").isJsonNull()) {
            JsonObject nutrients = recipe.getAsJsonObject("totalNutrients");
            item.setNutrients(parseNutritionData(nutrients));
        }

        return item;
    }

    /**
     * 统一添加API凭证到URL
     */
    private String appendApiCredentials(String url) {
        // 解析现有参数，避免重复添加
        if (url.contains("app_id=") && url.contains("app_key=")) {
            return url;
        }

        String separator = url.contains("?") ? "&" : "?";
        return url + separator +
                "app_id=" + edamamConfig.getMealPlanner().getAppId() +
                "&app_key=" + edamamConfig.getMealPlanner().getAppKey();
    }

    /**
     * 构建食谱API URL
     */
    private String buildRecipeApiUrl(String recipeUri) {
        // 确保使用by-uri端点
        if (!recipeUri.contains("/api/recipes/v2/by-uri")) {
            String encodedUri = URLEncoder.encode(recipeUri, StandardCharsets.UTF_8);
            return edamamConfig.getMealPlanner().getApiUrl() + RECIPE_DETAIL_ENDPOINT + "?r=" + encodedUri;
        }
        return recipeUri;
    }

    /**
     * 从API响应中提取食谱对象
     */
    private JsonObject extractRecipeFromResponse(JsonObject response) {
        try {
            // 格式1: 直接返回recipe对象
            if (response.has("recipe")) {
                return response.getAsJsonObject("recipe");
            }

            // 格式2: 返回包含recipe的hits数组
            if (response.has("hits") && !response.get("hits").isJsonNull()) {
                JsonArray hits = response.getAsJsonArray("hits");
                if (hits.size() > 0) {
                    return hits.get(0).getAsJsonObject().getAsJsonObject("recipe");
                }
            }

            // 格式3: 直接返回食谱数据（无包装）
            if (response.has("label") && response.has("calories")) {
                return response;
            }

            return null;
        } catch (Exception e) {
            log.error("解析食谱详情失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 解析营养成分数据
     */
    private NutritionData parseNutritionData(JsonObject nutrients) {
        NutritionData nutrition = new NutritionData();

        // 处理主要营养成分
        if (nutrients != null) {
            // 卡路里
            if (nutrients.has("ENERC_KCAL")) {
                nutrition.setCalories(getNutrientValue(nutrients, "ENERC_KCAL"));
            }

            // 蛋白质
            if (nutrients.has("PROCNT")) {
                nutrition.setProtein(getNutrientValue(nutrients, "PROCNT"));
            }

            // 脂肪
            if (nutrients.has("FAT")) {
                nutrition.setFat(getNutrientValue(nutrients, "FAT"));
            }

            // 饱和脂肪
            if (nutrients.has("FASAT")) {
                nutrition.setSaturatedFat(getNutrientValue(nutrients, "FASAT"));
            }

            // 碳水化合物
            if (nutrients.has("CHOCDF")) {
                nutrition.setCarbs(getNutrientValue(nutrients, "CHOCDF"));
            }

            // 纤维
            if (nutrients.has("FIBTG")) {
                nutrition.setFiber(getNutrientValue(nutrients, "FIBTG"));
            }

            // 糖
            if (nutrients.has("SUGAR")) {
                nutrition.setSugar(getNutrientValue(nutrients, "SUGAR"));
            }
        }

        return nutrition;
    }

    /**
     * 获取营养成分值（处理不同格式）
     */
    private double getNutrientValue(JsonObject nutrients, String key) {
        JsonElement element = nutrients.get(key);
        if (element == null || element.isJsonNull()) {
            return 0;
        }

        if (element.isJsonObject()) {
            // 对象格式：{ "quantity": 100, "unit": "g" }
            JsonObject obj = element.getAsJsonObject();
            return obj.has("quantity") ? obj.get("quantity").getAsDouble() : 0;
        } else {
            // 直接数值格式
            return element.getAsDouble();
        }
    }

    /**
     * 构建Edamam API URL
     */
    private String buildEdamamUrl() {
        String appId = edamamConfig.getMealPlanner().getAppId();
        return edamamConfig.getMealPlanner().getApiUrl() +
                API_ENDPOINT.replace("{app_id}", appId) +
                "?type=public";
    }

    /**
     * 构建Basic认证头
     */
    private String buildBasicAuth() {
        String cred = edamamConfig.getMealPlanner().getAppId() + ":" +
                edamamConfig.getMealPlanner().getAppKey();
        return "Basic " + Base64.getEncoder().encodeToString(cred.getBytes());
    }

    /**
     * 验证API密钥
     */
    private boolean validateMealPlannerApiKey() {
        String cacheKey = "api_key_valid_" + edamamConfig.getMealPlanner().getAppId();

        if (apiKeyCache.containsKey(cacheKey)) {
            log.info("从缓存获取API密钥验证结果");
            return apiKeyCache.get(cacheKey);
        }

        try {
            log.info("验证API密钥...");
            String url = buildEdamamUrl();

            Request request = new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(JSON, "{}"))
                    .addHeader("Authorization", buildBasicAuth())
                    .addHeader("Edamam-Account-User", "anonymous")
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                boolean valid = response.code() == 200 || response.code() == 400;
                log.debug("API密钥验证: 状态码{}，有效:{}", response.code(), valid);
                apiKeyCache.put(cacheKey, valid); // 缓存验证结果
                return valid;
            }
        } catch (Exception e) {
            log.error("验证异常: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 记录请求详情
     */
    private void logRequestDetails(String requestBody) {
        // 只在DEBUG级别记录详细请求信息，减少生产环境日志量
        log.debug("Edamam API请求: URL={}, Body长度={}字符", buildEdamamUrl(), requestBody != null ? requestBody.length() : 0);
    }

    /**
     * 记录响应详情
     */
    private void logResponseDetails(Response response, String responseBody) {
        // 只在DEBUG级别记录详细响应信息，错误时记录ERROR级别
        if (response.isSuccessful()) {
            log.debug("Edamam API响应: 状态码={}, 响应体长度={}字符", response.code(), responseBody != null ? responseBody.length() : 0);
        } else {
            log.error("Edamam API错误响应: 状态码={}, 响应体={}", response.code(), responseBody);
        }
    }

    /**
     * 处理错误响应
     */
    private void handleErrorResponse(int statusCode, String responseBody) throws IOException {
        log.error("API错误: 状态码{}，响应{}", statusCode, responseBody);
        String detail = "Internal Server Error";

        try {
            JsonObject errorJson = JsonParser.parseString(responseBody).getAsJsonObject();
            if (errorJson.has("errors")) {
                JsonArray errors = errorJson.getAsJsonArray("errors");
                if (!errors.isJsonNull() && errors.size() > 0) {
                    detail = errors.get(0).getAsJsonObject().get("error").getAsString();
                }
            }
        } catch (Exception e) {
            detail = responseBody;
        }

        throw new IOException("Edamam API错误: " + detail);
    }

    /**
     * 自定义API异常
     */
    public static class EdamamApiException extends RuntimeException {
        private final int statusCode;
        private final String responseBody;

        public EdamamApiException(String msg, int code, String body) {
            super(msg);
            this.statusCode = code;
            this.responseBody = body;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public String getResponseBody() {
            return responseBody;
        }
    }
}