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

                    return parseMealPlan(responseBody, request.getPlan().getSections());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new EdamamApiException("请求被中断", 500, e.getMessage());
                } catch (IOException e) {
                    throw new EdamamApiException("HTTP请求失败", e.hashCode(), e.getMessage());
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
        if (request.getPlan().getAccept() != null) {
            JsonObject acceptJson = new JsonObject();
            JsonArray allConditions = new JsonArray();

            MealAcceptItem acceptItem = request.getPlan().getAccept().getAll().get(0); // 假设只有一个条件集合

            // 添加各种类型的筛选条件
            addConditionIfNotNull(allConditions, "dish", acceptItem.getDish());
            addConditionIfNotNull(allConditions, "meal", acceptItem.getMeal());
            addConditionIfNotNull(allConditions, "health", acceptItem.getHealth());
            addConditionIfNotNull(allConditions, "diet", acceptItem.getDiet());
            addConditionIfNotNull(allConditions, "cuisine", acceptItem.getCuisine());
            addConditionIfNotNull(allConditions, "caution", acceptItem.getCaution());

            if (!allConditions.isEmpty()) {
                acceptJson.add("all", allConditions);
                planJson.add("accept", acceptJson);
            }
        }

        // 处理全局营养限制
        if (request.getPlan().getFit() != null) {
            JsonObject fitJson = new JsonObject();
            request.getPlan().getFit().forEach((nutrient, range) -> {
                fitJson.add(nutrient, buildRangeObject(range));
            });
            planJson.add("fit", fitJson);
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
            if (sectionConfig.getAccept() != null) {
                JsonObject acceptJson = new JsonObject();
                JsonArray allConditions = new JsonArray();

                MealAcceptItem acceptItem = sectionConfig.getAccept().getAll().get(0); // 假设只有一个条件集合

                addConditionIfNotNull(allConditions, "dish", acceptItem.getDish());
                addConditionIfNotNull(allConditions, "meal", acceptItem.getMeal());
                addConditionIfNotNull(allConditions, "health", acceptItem.getHealth());
                addConditionIfNotNull(allConditions, "diet", acceptItem.getDiet());
                addConditionIfNotNull(allConditions, "cuisine", acceptItem.getCuisine());
                addConditionIfNotNull(allConditions, "caution", acceptItem.getCaution());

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
     */
    private void addConditionIfNotNull(JsonArray conditions, String key, List<String> values) {
        if (values != null && !values.isEmpty()) {
            JsonObject condition = new JsonObject();
            condition.add(key, buildJsonArray(values));
            conditions.add(condition);
        }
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
                log.info("从_links.self.href获取食谱URL: {}", recipeUrl);
            }
            // 备用：从assigned构建URL
            else if (section.has("assigned") && !section.get("assigned").isJsonNull()) {
                String recipeUri = section.get("assigned").getAsString();
                log.info("从assigned字段获取食谱URI: {}", recipeUri);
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
            log.info("从缓存获取食谱详情: {}", recipeUrl);
            return mapToMealItem(recipeCache.get(recipeUrl));
        }

        // 构建带认证参数的URL
        String fullUrl = appendApiCredentials(recipeUrl);
        log.info("调用食谱详情API: {}", fullUrl);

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
                log.info("验证结果: 状态码{}，有效:{}", response.code(), valid);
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
        log.info("================ Edamam 请求详情 ================");
        log.info("URL: {}", buildEdamamUrl());
        log.info("方法: POST");
        log.info("头: Authorization=Basic ******, Edamam-Account-User=anonymous, Content-Type=application/json");
        log.info("请求体:");
        log.info(requestBody);
        log.info("==================================================");
    }

    /**
     * 记录响应详情
     */
    private void logResponseDetails(Response response, String responseBody) {
        log.info("================ Edamam 响应详情 ================");
        log.info("状态码: {}", response.code());
        log.info("响应体:");
        log.info(responseBody);
        log.info("==================================================");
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