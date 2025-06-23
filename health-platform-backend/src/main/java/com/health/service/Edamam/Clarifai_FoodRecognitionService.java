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
        String uri = "/v2/models/food-item-recognition/outputs"; // 公共模型端点

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("inputs", new Object[]{
                Map.of(
                        "data", Map.of(
                                "image", Map.of("base64", base64Image)
                        )
                )
        });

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
                                    logger.error("Clarifai API 错误 ({}): {}", clientResponse.statusCode(), errorBody);
                                    return Mono.error(new RuntimeException("Clarifai API 调用失败"));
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
}