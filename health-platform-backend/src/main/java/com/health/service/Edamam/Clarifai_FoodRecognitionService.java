package com.health.service.Edamam;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.Base64;

@Service
public class Clarifai_FoodRecognitionService {

    private final Logger logger = LoggerFactory.getLogger(Clarifai_FoodRecognitionService.class);

    @Value("${clarifai.api-key}")
    private String apiKey; // 对应官网示例中的 PAT

    private final WebClient webClient;
    private final ObjectMapper objectMapper;



    public Clarifai_FoodRecognitionService(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.baseUrl("https://api.clarifai.com").build();
        this.objectMapper = objectMapper;
    }

    public Mono<String> recognizeFood(byte[] imageBytes) {
        String base64Image = Base64.getEncoder().encodeToString(imageBytes);
        
        // Clarifai 新 API 格式：需要使用 user_id 和 app_id
        // 对于公共模型，使用 "clarifai" 作为 user_id，"main" 作为 app_id
        String userId = "clarifai";
        String appId = "main";
        String modelId = "food-item-recognition";
        String uri = String.format("/v2/users/%s/apps/%s/models/%s/outputs", userId, appId, modelId);

        // 构建请求体（按照 Clarifai 官方文档格式）
        // URL 路径中已经包含了 user_id 和 app_id，请求体中不需要 user_app_id
        Map<String, Object> requestBody = new HashMap<>();
        
        // 构建输入数据
        Map<String, Object> inputData = new HashMap<>();
        Map<String, Object> imageData = new HashMap<>();
        imageData.put("base64", base64Image);  // 使用 base64 格式发送图片
        inputData.put("image", imageData);
        
        Map<String, Object> input = new HashMap<>();
        input.put("data", inputData);
        
        // 请求体只需要 inputs 数组
        requestBody.put("inputs", new Object[]{input});

        logger.info("调用 Clarifai API，URI: {}, user_id: {}, app_id: {}", uri, userId, appId);

        return webClient.post()
                .uri(uri)
                .header(HttpHeaders.AUTHORIZATION, "Key " + apiKey)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(BodyInserters.fromValue(requestBody))
                .retrieve()
                .onStatus(
                        status -> status.is4xxClientError() || status.is5xxServerError(),
                        clientResponse -> clientResponse.bodyToMono(String.class)
                                .flatMap(errorBody -> {
                                    int statusCode = clientResponse.statusCode().value();
                                    logger.error("Clarifai API 错误 ({}): {}", statusCode, errorBody);
                                    
                                    // 解析错误信息，提取友好的错误提示
                                    String friendlyMessage = parseErrorMessage(errorBody, statusCode);
                                    return Mono.error(new RuntimeException(friendlyMessage));
                                })
                )
                .bodyToMono(String.class)
                .flatMap(this::parseResponse);
    }

    private Mono<String> parseResponse(String jsonResponse) {
        try {
            JsonNode rootNode = objectMapper.readTree(jsonResponse);
            JsonNode concepts = rootNode.path("outputs")
                    .get(0)
                    .path("data")
                    .path("concepts");

            if (concepts.isArray() && !concepts.isEmpty()) {
                return Mono.just(concepts.get(0).path("name").asText());
            }
            return Mono.just("未知食物");
        } catch (Exception e) {
            logger.error("解析响应失败: {}", e.getMessage());
            return Mono.error(new RuntimeException("解析响应失败"));
        }
    }

    /**
     * 解析 Clarifai API 错误信息，返回友好的错误提示
     */
    private String parseErrorMessage(String errorBody, int statusCode) {
        try {
            JsonNode errorNode = objectMapper.readTree(errorBody);
            JsonNode statusNode = errorNode.path("status");
            
            int errorCode = statusNode.path("code").asInt();
            String description = statusNode.path("description").asText();
            String details = statusNode.path("details").asText();
            
            // 处理余额不足错误 (402 PAYMENT_REQUIRED, code: 11006)
            if (statusCode == 402 || errorCode == 11006) {
                return "Clarifai 账户余额不足，请充值后继续使用。当前余额：$0.00";
            }
            
            // 处理其他常见错误
            if (errorCode == 11102) {
                return "Clarifai API 请求格式错误，请联系管理员检查配置";
            }
            
            // 返回详细错误信息
            if (!details.isEmpty()) {
                return String.format("Clarifai API 错误: %s - %s", description, details);
            }
            
            return String.format("Clarifai API 错误: %s", description);
        } catch (Exception e) {
            logger.warn("解析错误信息失败，返回原始错误: {}", e.getMessage());
            return "Clarifai API 调用失败，请稍后重试";
        }
    }
}