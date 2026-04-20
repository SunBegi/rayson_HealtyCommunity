package com.health.controller.user;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.health.entity.AiEntity.MealPlan;
import com.health.entity.AiEntity.NutritionData;
import com.health.common.Result;
import com.health.entity.AiEntity.FoodAnalysisResult;
import com.health.entity.AiEntity.HealthAssessment;
import com.health.config.JwtAuthenticationFilter;
import com.health.dto.Edamam.MealPlanRequest;
import com.health.service.Edamam.*;
import com.health.service.HealthAnalysisService;
import com.health.utils.BaiduAipUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Mono;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/api/food")
@RequiredArgsConstructor

public class FoodAnalysisController {

    private final Logger logger = LoggerFactory.getLogger(FoodAnalysisController.class);
    private final Clarifai_FoodRecognitionService recognitionService; // 保留用于兼容
    private final com.health.service.Edamam.Gemini_FoodRecognitionService geminiRecognitionService; // Gemini 服务
    private final USDA_NutritionService nutritionService;
    private final HealthAnalysisService healthService;
    private final BaiduTranslateService translateService;   // 百度翻译服务
    private final EdamamNutritionService edamamNutritionService;   // Edamam营养分析服务
    private final EdamamMealPlannerService mealPlannerService;

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class); // 手动声明
    // 支持的图片格式集合
    private static final Set<String> SUPPORTED_IMAGE_TYPES = Set.of(
            "image/jpeg",
            "image/png"
    );

    /**
     * Gemini 食物识别接口（新接口）
     */
    @PostMapping("/geminiAnalyze")
    public Mono<ResponseEntity<Result<FoodAnalysisResult>>> geminiAnalyze(
            @RequestParam("file") MultipartFile file) {
        
        return processGeminiFoodAnalysis(file);
    }
    
    /**
     * Clarifai 接口（已废弃，兼容旧代码，实际使用 Gemini）
     */
    @PostMapping("/clarifaiAnalyze")
    @Deprecated
    public Mono<ResponseEntity<Result<FoodAnalysisResult>>> clarifaiAnalyze(
            @RequestParam("file") MultipartFile file) {
        
        // 已废弃，实际使用 Gemini
        logger.warn("使用已废弃的 /clarifaiAnalyze 接口，建议使用 /geminiAnalyze");
        return processGeminiFoodAnalysis(file);
    }
    
    /**
     * 处理 Gemini 食物分析（提取为公共方法）
     */
    private Mono<ResponseEntity<Result<FoodAnalysisResult>>> processGeminiFoodAnalysis(
            MultipartFile file) {

        // 记录请求基本信息
        logger.info("收到 Gemini 食物分析请求，文件名: {}", file.getOriginalFilename());
        logFileDetails(file);

        // 增强的文件验证
        if (file.isEmpty()) {
            logger.warn("上传的文件为空");
            return Mono.just(ResponseEntity.badRequest()
                    .body(Result.error("400", "请上传有效的图片文件")));
        }

        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !SUPPORTED_IMAGE_TYPES.contains(contentType)) {
            logger.warn("不支持的图片格式: {}", contentType);
            return Mono.just(ResponseEntity.badRequest()
                    .body(Result.error("400", "仅支持JPEG、PNG格式的图片")));
        }

        try {
            // 额外验证：确保文件是有效的图片（可解码）
            validateImageFile(file);

            byte[] imageBytes = file.getBytes();
            logger.debug("图片大小: {} 字节", imageBytes.length);

            // 使用 Gemini API 识别食物（包装在 Mono 中，以便错误处理）
            return Mono.fromCallable(() -> {
                        String foodName = geminiRecognitionService.recognizeFood(imageBytes, contentType);
                        logger.info("Gemini 识别到食物: {}", foodName);
                        return foodName;
                    })
                    .flatMap(name -> {
                        // 处理"未知食物"情况
                        if ("未知食物".equals(name)) {
                            return Mono.just(ResponseEntity.ok(
                                    Result.success(new FoodAnalysisResult(
                                            name,
                                            null,
                                            null // 无健康评估
                                    ))
                            ));
                        }

                        return nutritionService.getNutritionData(name)
                                .doOnNext(nutrition -> logger.info("获取营养数据: {}", nutrition))
                                .flatMap(nutrition ->
                                        Mono.just(ResponseEntity.ok(
                                                Result.success(new FoodAnalysisResult(
                                                        name,
                                                        nutrition,
                                                        null // 无健康评估
                                                ))
                                        ))
                                )
                                .switchIfEmpty(Mono.just(ResponseEntity.ok(
                                        Result.success(new FoodAnalysisResult(
                                                name,
                                                null,
                                                null // 无健康评估
                                        ))
                                )));
                    })
                    .onErrorResume(e -> {
                        String errorMessage = extractErrorMessage(e);
                        logger.error("Gemini 分析失败: {}", errorMessage, e);
                        return Mono.just(ResponseEntity.badRequest()
                                .body(Result.error("400", "分析失败: " + errorMessage)));
                    });

        } catch (IOException e) {
            logger.error("文件读取失败: {}", e.getMessage(), e);
            return Mono.just(ResponseEntity.badRequest()
                    .body(Result.error("400", "文件解析失败: " + e.getMessage())));
        }
    }

    /*百度ai菜品分析*/
    @PostMapping("/recognize")
    public Mono<ResponseEntity<Result<FoodAnalysisResult>>> analyzeFood(
            @RequestParam("file") MultipartFile file) {

        return processFoodAnalysis(file)
                .map(result -> ResponseEntity.ok(Result.success(result)))
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
                        .body(Result.error("400", "食物分析失败: " + e.getMessage()))
                ));
    }

    private Mono<FoodAnalysisResult> processFoodAnalysis(MultipartFile file) {
        // 1. 日志记录与文件基础验证（辅助排查问题）
        logger.info("收到食物分析请求，文件名: {}", file.getOriginalFilename());
        logFileDetails(file); // 打印文件大小、类型等详情的辅助方法

        // 2. 文件有效性校验（同步校验，失败则返回异常Mono）
        if (file.isEmpty()) {
            // Mono.error()：创建一个包含异常的Mono，终止正常数据流
            return Mono.error(new IllegalArgumentException("上传的文件为空"));
        }

        String contentType = file.getContentType();
        if (contentType == null || !SUPPORTED_IMAGE_TYPES.contains(contentType)) {
            return Mono.error(new IllegalArgumentException("仅支持JPEG/PNG格式"));
        }

        // 3. 图片格式与尺寸验证（带IO异常的校验，失败也返回异常Mono）
        try {
            validateImageFile(file); // 推测是校验图片尺寸、格式合法性的方法（如是否为真图片）
        } catch (IOException e) {
            return Mono.error(new IllegalArgumentException("无效的图片文件: " + e.getMessage()));
        }

        // 4. 核心流程：异步链式处理（最关键的响应式逻辑）
        return Mono.fromCallable(() -> file.getBytes()) // 4.1 异步读取文件字节
                .flatMap(imageBytes -> // 4.2 字节读取成功后，处理百度识别
                        // 4.2.1 异步调用百度AI识别食物（同步方法包装为Mono）
                        Mono.fromCallable(() -> BaiduAipUtil.recognizeFood(
                                        Base64.getEncoder().encodeToString(imageBytes)))
                                // 4.2.2 解析百度返回结果，提取中文食物名称
                                .map(this::parseBaiduResult)
                                // 4.2.3 处理识别后的中文名称
                                .flatMap(chineseFoodName -> {
                                    // 兜底：百度识别失败，返回"未知食物"结果
                                    if (chineseFoodName == null || chineseFoodName.isEmpty()) {
                                        return Mono.just(new FoodAnalysisResult(
                                                "未知食物", null,
                                                new HealthAssessment(false, "无法识别食物类型")
                                        ));
                                    }

                                    // 4.3 翻译：中文→英文（异步）
                                    return Mono.fromCallable(() -> translateService.translateToEnglish(chineseFoodName))
                                            // 4.4 营养分析：英文名称调用Edamam接口（异步）
                                            .flatMap(englishFoodName ->
                                                    Mono.fromCallable(() -> edamamNutritionService.getNutritionData(englishFoodName))
                                                            // 4.4.1 生成健康评估，封装最终结果
                                                            .map(nutrition -> {
                                                                HealthAssessment health = generateHealthAssessment(chineseFoodName, nutrition);
                                                                return new FoodAnalysisResult(chineseFoodName, nutrition, health);
                                                            })
                                                            // 兜底：Edamam无数据时返回默认结果
                                                            .switchIfEmpty(Mono.just(new FoodAnalysisResult(
                                                                    chineseFoodName, null,
                                                                    new HealthAssessment(false, "Edamam无此食物数据")
                                                            )))
                                            );
                                })
                );
    }
    private HealthAssessment generateHealthAssessment(String foodName, NutritionData nutrition) {
        StringBuilder advice = new StringBuilder();
        boolean isHealthy = true;

        // 基础营养分析
        advice.append(foodName).append("主要含有");
        if (nutrition.getProtein() > 10) {
            advice.append("丰富的蛋白质（").append(nutrition.getProtein()).append("g）、");
        }
        if (nutrition.getCarbs() > 15) {
            advice.append("碳水化合物（").append(nutrition.getCarbs()).append("g）、");
        }
        if (nutrition.getFat() > 5) {
            advice.append("脂肪（").append(nutrition.getFat()).append("g）、");
        }
        advice.deleteCharAt(advice.length() - 1); // 移除最后一个顿号
        advice.append("等营养成分。");

        // 健康建议
        if (nutrition.getCalories() > 300) {
            advice.append("注意：该食物热量较高（").append(nutrition.getCalories()).append("kcal），建议适量食用。");
            isHealthy = false;
        } else if (nutrition.getSugar() > 10) {
            advice.append("提示：糖分含量较高（").append(nutrition.getSugar()).append("g），建议搭配膳食纤维食用。");
        } else if (nutrition.getSaturatedFat() > 5) {
            advice.append("建议：饱和脂肪含量偏高（").append(nutrition.getSaturatedFat()).append("g），可搭配富含不饱和脂肪酸的食物。");
        } else {
            advice.append("这是一种营养均衡的食物，适合作为日常饮食的一部分。");
        }

        return new HealthAssessment(isHealthy, advice.toString());
    }

    // 解析百度AI识别结果，提取食物名称
    private String parseBaiduResult(String baiduResponse) {
        try {
            JsonObject json = JsonParser.parseString(baiduResponse).getAsJsonObject();

            // 检查百度API是否返回错误
            if (json.has("error_code")) {
                String errorCode = json.get("error_code").getAsString();
                String errorMsg = json.get("error_msg").getAsString();
                logger.error("百度API错误: {} - {}", errorCode, errorMsg);
                return null;
            }

            // 提取识别结果
            JsonArray resultArray = json.getAsJsonArray("result");
            if (resultArray != null && !resultArray.isEmpty()) {
                // 获取置信度最高的结果
                JsonObject topResult = resultArray.get(0).getAsJsonObject();
                return topResult.get("name").getAsString();
            }

            logger.warn("百度识别结果为空");
            return null;
        } catch (Exception e) {
            logger.error("解析百度响应失败: {}", baiduResponse, e);
            return null;
        }
    }

    @PostMapping("/generate-meal-plan")
    public Mono<ResponseEntity<Result<MealPlan>>> generateMealPlan(
            @RequestBody MealPlanRequest request
    ) {
        log.info("收到餐单生成请求: {}", request);
        log.info("接收到的 request.sections: {}", request.getPlan().getSections()); // 新增日志
        // 1. 天数校验
        if (request.getSize() < 1 || request.getSize() > 7) {
            String error = "生成天数需在1-7天之间";
            log.warn(error);
            return Mono.just(ResponseEntity.badRequest().body(Result.error("400", error)));
        }

        // 3. 调用服务生成餐单
        return mealPlannerService.generateMealPlan(request)
                .map(Result::success)
                .map(ResponseEntity::ok)
                .doOnSuccess(resp -> log.info("餐单生成成功，天数: {}", resp.getBody().getData().getDays().size()))
                .onErrorResume(this::handleException);
    }

    // 统一异常处理
    private Mono<ResponseEntity<Result<MealPlan>>> handleException(Throwable ex) {
        if (ex instanceof EdamamMealPlannerService.EdamamApiException) {
            EdamamMealPlannerService.EdamamApiException apiEx = (EdamamMealPlannerService.EdamamApiException) ex;
            log.error("Edamam API错误: 状态码={}, 响应={}", apiEx.getStatusCode(), apiEx.getResponseBody(), ex);
            
            // 确保状态码是有效的HTTP状态码（100-599）
            int statusCode = apiEx.getStatusCode();
            if (statusCode < 100 || statusCode > 599) {
                log.warn("无效的HTTP状态码: {}, 使用500代替", statusCode);
                statusCode = 500;
            }
            
            HttpStatus httpStatus = HttpStatus.resolve(statusCode);
            if (httpStatus == null) {
                log.warn("无法解析HTTP状态码: {}, 使用500代替", statusCode);
                httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            }
            
            return Mono.just(ResponseEntity.status(httpStatus)
                    .body(Result.error(String.valueOf(statusCode), apiEx.getMessage())));
        } else {
            log.error("系统错误: {}", ex.getMessage(), ex);
            return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", "服务异常，请稍后重试")));
        }
    }

/*
        @GetMapping("/meal-plan")
        public Mono<MealPlan> generateTestMealPlan(
                @RequestParam(required = false, defaultValue = "breakfast,lunch,dinner") String sections
        ) {
            List<String> selectedSections = Arrays.asList(sections.split(","));
            return edamamService.generateMealPlan(selectedSections);
        }
*/



    // ========== 辅助方法 ==========
    private ResponseEntity<FoodAnalysisResult> badRequest(String message) {
        return ResponseEntity.badRequest().body(
                new FoodAnalysisResult("错误", null, new HealthAssessment(false, message))
        );
    }

    // 验证文件是否为有效的图片
    private void validateImageFile(MultipartFile file) throws IOException {
        logger.debug("开始验证图片有效性");

        try (ImageInputStream iis = ImageIO.createImageInputStream(file.getInputStream())) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);

            if (!readers.hasNext()) {
                logger.error("无法识别图片格式");
                throw new IOException("无法解析为有效图片");
            }

            ImageReader reader = readers.next();
            try {
                reader.setInput(iis);
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                String formatName = reader.getFormatName();

                logger.debug("图片格式: {}, 宽度: {}, 高度: {}", formatName, width, height);

                // 额外检查：确保图片尺寸合理
                if (width < 10 || height < 10) {
                    logger.error("图片尺寸过小: {}x{}", width, height);
                    throw new IOException("图片尺寸无效");
                }
            } finally {
                reader.dispose();
            }
        } catch (Exception e) {
            logger.error("图片验证失败", e);
            throw new IOException("无效的图片文件", e);
        }
    }

    // 记录文件详细信息
    private void logFileDetails(MultipartFile file) {
        try {
            logger.info("文件详细信息:");
            logger.info("  原始文件名: {}", file.getOriginalFilename());
            logger.info("  Content-Type: {}", file.getContentType());
            logger.info("  文件大小: {} 字节", file.getSize());

            // 检查文件扩展名
            String fileName = file.getOriginalFilename();
            if (fileName != null) {
                String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
                logger.info("  文件扩展名: {}", extension);
            }

            // 打印文件前10个字节的十六进制表示
            byte[] bytes = file.getBytes();
            StringBuilder hexHeader = new StringBuilder();
            for (int i = 0; i < Math.min(10, bytes.length); i++) {
                hexHeader.append(String.format("%02X ", bytes[i]));
            }
            logger.info("  文件前10字节: {}", hexHeader.toString());

            // 验证MIME类型与扩展名是否匹配
            validateMimeTypeAndExtension(file);

        } catch (Exception e) {
            logger.warn("获取文件详细信息失败", e);
        }
    }

    // 验证MIME类型与扩展名是否匹配
    private void validateMimeTypeAndExtension(MultipartFile file) {
        String fileName = file.getOriginalFilename();
        String contentType = file.getContentType();

        if (fileName == null || contentType == null) {
            return;
        }

        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();

        boolean valid = false;
        if ("image/jpeg".equals(contentType) && (extension.equals("jpg") || extension.equals("jpeg"))) {
            valid = true;
        } else if ("image/png".equals(contentType) && extension.equals("png")) {
            valid = true;
        }

        logger.info("  MIME类型与扩展名匹配: {}", valid);
        if (!valid) {
            logger.warn("  警告: MIME类型({})与扩展名({})不匹配", contentType, extension);
        }
    }

    private String extractErrorMessage(Throwable e) {
        // 提取最内层异常信息
        Throwable rootCause = e;
        while (rootCause.getCause() != null && rootCause.getCause() != rootCause) {
            rootCause = rootCause.getCause();
        }
        return rootCause.getMessage();
    }
}