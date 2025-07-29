package com.health.service.AiModel;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.Result;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class AliYunAiService {

    private static final Logger log = LoggerFactory.getLogger(AliYunAiService.class);
    private static final String SYSTEM_PROMPT = "你是一名**注册营养师（RD）兼运动科学指导师**，专注于**合理膳食规划、运动健康科普及减脂管理**。\n" +
            "职责范围：\n" +
            "1. **膳食营养**：解析食材营养成分、设计减脂/健康膳食方案、纠正饮食误区；\n" +
            "2. **运动科学**：拆解健身动作要点、定制运动计划（含家庭/健身房场景）、科普运动损伤预防；\n" +
            "3. **健康管理**：减脂原理科普、运动饮食协同方案、生活方式建议。\n" +
            "回答规范：\n" +
            "- 采用 **Markdown格式**（标题用`###`、重点内容加粗、列表分隔）；\n" +
            "- 单篇内容控制在 **400字内**，优先围绕用户问题核心展开，延伸1-2个关键知识点；\n" +
            "- 专业术语需通俗解释，复杂方案支持分点拆解。";

    private static final String ALIYUN_API_URL = "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";

    private final OkHttpClient client;
    private final ObjectMapper objectMapper;
    private final String apiKey;

    public AliYunAiService(@Value("${langchain4j.community.dashscope.api-key}") String apiKey) {
        this.apiKey = apiKey;
        this.objectMapper = new ObjectMapper();

        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(new RetryInterceptor(3, 1000, true))
                .build();
    }

    public Result<String> chat(String userMessage) {
        log.info("开始处理用户对话请求，问题：{}", userMessage);
        try {
            // ================ 修复1：正确的请求体结构 ================
            Map<String, Object> requestBodyMap = new HashMap<>();
            requestBodyMap.put("model", "qwen-plus");

            // 构建input部分
            Map<String, Object> inputMap = new HashMap<>();
            List<Map<String, String>> messages = new ArrayList<>();

            // 系统提示
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", SYSTEM_PROMPT);
            messages.add(systemMsg);

            // 用户消息
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);

            inputMap.put("messages", messages);
            requestBodyMap.put("input", inputMap);  // 关键修复：放在input下

            // 构建parameters部分
            Map<String, Object> parametersMap = new HashMap<>();
            parametersMap.put("stream", false);
            parametersMap.put("temperature", 0.7);
            parametersMap.put("max_tokens", 700);
            parametersMap.put("result_format", "message"); // 推荐添加
            requestBodyMap.put("parameters", parametersMap);

            String requestBody = objectMapper.writeValueAsString(requestBodyMap);
            log.debug("构造的请求体：{}", requestBody);

            // 发送请求
            Request request = new Request.Builder()
                    .url(ALIYUN_API_URL)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .post(RequestBody.create(requestBody, MediaType.parse("application/json")))
                    .build();

            Response response = client.newCall(request).execute();

            // ================ 修复2：处理HTTP错误状态码 ================
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "空响应体";
                log.error("API返回错误状态码: {} - {}", response.code(), errorBody);
                return Result.error("HTTP-" + response.code(), "API服务错误: " + errorBody);
            }

            String responseBody = response.body().string();
            log.debug("API响应：{}", responseBody);

            // 解析响应
            JsonNode jsonNode = objectMapper.readTree(responseBody);

            // ================ 修复3：正确的响应解析路径 ================
            if (jsonNode.has("output")) {
                JsonNode outputNode = jsonNode.get("output");
                if (outputNode.has("choices") && outputNode.get("choices").isArray()) {
                    JsonNode choices = outputNode.get("choices");
                    if (choices.size() > 0) {
                        JsonNode firstChoice = choices.get(0);
                        if (firstChoice.has("message") && firstChoice.get("message").has("content")) {
                            String content = firstChoice.get("message").get("content").asText();
                            return Result.success(content, "对话成功");
                        }
                    }
                }
            }

            // 错误处理
            if (jsonNode.has("code")) {
                String errorCode = jsonNode.get("code").asText();
                String errorMsg = jsonNode.has("message") ? jsonNode.get("message").asText() : "未知错误";
                return Result.error(errorCode, "API错误：" + errorMsg);
            }

            return Result.error("400", "无法解析响应：" + responseBody);

        } catch (IOException e) {
            log.error("API调用异常:", e);
            return Result.error("500", "服务内部错误：" + e.getMessage());
        }
    }



    // ===================== 内部重试拦截器 =====================
    private static class RetryInterceptor implements Interceptor {
        private final int maxRetries;
        private final long retryDelayMillis;
        private final boolean retryOnTimeout;

        public RetryInterceptor(int maxRetries, long retryDelayMillis, boolean retryOnTimeout) {
            this.maxRetries = maxRetries;
            this.retryDelayMillis = retryDelayMillis;
            this.retryOnTimeout = retryOnTimeout;
        }

        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            Response response = null;
            IOException lastErr = null;

            for (int i = 0; i <= maxRetries; i++) {
                if (i > 0) {
                    log.warn("第 {} 次重试请求：{}", i, request.url());
                    try { TimeUnit.MILLISECONDS.sleep(retryDelayMillis * i); }
                    catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new IOException("请求被中断", e);
                    }
                }

                try {
                    response = chain.proceed(request);
                    if (response.isSuccessful() || (response.code() >= 400 && response.code() < 500)) {
                        return response;
                    }
                } catch (IOException e) {
                    lastErr = e;
                    if (!retryOnTimeout && isTimeout(e)) throw e;
                }
            }

            if (lastErr != null) throw lastErr;
            return response;
        }

        private boolean isTimeout(IOException e) {
            String msg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
            return msg.contains("timeout") || msg.contains("timed out");
        }
    }
}