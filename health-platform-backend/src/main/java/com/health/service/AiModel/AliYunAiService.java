package com.health.service.AiModel;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.common.Result;

import com.health.service.Admin.AdminAiConfigService;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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

    // 默认配置（当数据库配置不可用时使用）
    private static final String DEFAULT_SYSTEM_PROMPT = "你是一名**注册营养师（RD）兼运动科学指导师**，专注于**合理膳食规划、运动健康科普及减脂管理**。\n" +
            "职责范围：\n" +
            "1. **膳食营养**：解析食材营养成分、设计减脂/健康膳食方案、纠正饮食误区；\n" +
            "2. **运动科学**：拆解健身动作要点、定制运动计划（含家庭/健身房场景）、科普运动损伤预防；\n" +
            "3. **健康管理**：减脂原理科普、运动饮食协同方案、生活方式建议。\n" +
            "回答规范：\n" +
            "- 采用 **Markdown格式**（标题用`###`、重点内容加粗、列表分隔）；\n" +
            "- 单篇内容控制在 **500-800字**，优先围绕用户问题核心展开，延伸1-2个关键知识点；\n" +
            "- 专业术语需通俗解释，复杂方案支持分点拆解。";

    /**
     * DashScope 原生接口 base url（注意：不是可直接POST的完整接口）
     * Python SDK 会在 base_http_api_url 之上自动拼接具体 path；
     * Java 这里需要手动拼接完整 endpoint。
     */
    private static final String DEFAULT_DASHSCOPE_BASE_URL = "https://dashscope.aliyuncs.com/api/v1";
    /** DashScope 多模态生成 endpoint（qwen3.5-plus 等多模态模型必须用此端点） */
    private static final String MULTIMODAL_GENERATION_PATH = "/services/aigc/multimodal-generation/generation";

    /** 使用 multimodal-generation 端点的模型（与 text-generation 端点不兼容，会报 url error） */
    private static final java.util.Set<String> MULTIMODAL_MODELS = java.util.Set.of(
            "qwen3.5-plus", "qwen3.5-plus-latest",
            "qwen3-vl-plus", "qwen3-vl-plus-latest",
            "qwen-vl-plus", "qwen-vl-max", "qwen-vl-max-latest"
    );

    /** 文本生成 path（纯文本模型：qwen-plus、qwen-turbo、qwen-max、deepseek 等） */
    private static final String TEXT_GENERATION_PATH = "/services/aigc/text-generation/generation";

    private final OkHttpClient client;
    private final ObjectMapper objectMapper;
    /**
     * 兜底用的API Key（来自 application.yml / 环境变量）。
     * 实际运行优先从数据库 ai_config 读取：aliyun.dashscope.api.key
     */
    private final String defaultApiKey;

    /**
     * DashScope base url（可通过配置覆盖）。注意：这里期望的是原生 api/v1（非 compatible-mode）。
     * - 原生：https://dashscope.aliyuncs.com/api/v1
     * - OpenAI兼容：https://dashscope.aliyuncs.com/compatible-mode/v1 （若使用该模式，需要改请求/响应结构）
     */
    /**
     * 兜底用的 DashScope base url（来自 application.yml）。
     * 实际运行优先从数据库 ai_config 读取：aliyun.dashscope.base.url
     */
    private final String defaultDashscopeBaseUrl;

    @Autowired
    private AdminAiConfigService adminAiConfigService;

    public AliYunAiService(
            @Value("${langchain4j.community.dashscope.api-key:}") String apiKey,
            @Value("${aliyun.dashscope.base-url:}") String dashscopeBaseUrl
    ) {
        this.defaultApiKey = apiKey;
        this.objectMapper = new ObjectMapper();
        this.defaultDashscopeBaseUrl = (dashscopeBaseUrl == null || dashscopeBaseUrl.isBlank())
                ? DEFAULT_DASHSCOPE_BASE_URL
                : dashscopeBaseUrl.trim();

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
            String actualApiKey = getDashscopeApiKey();
            // 获取动态配置
            String systemPrompt = getSystemPrompt();
            String modelName = getModelName();
            int maxTokens = getMaxTokens();
            double temperature = getTemperature();

            // 打印关键诊断信息（避免“看起来有额度但实际被拒”的情况难定位）
            String endpointUrl = buildTextGenerationEndpointUrl();
            boolean isMultimodalEndpoint = endpointUrl.contains("multimodal-generation");
            log.info("DashScope请求参数 - model={}, endpoint={}, baseUrl={}, max_tokens={}, temperature={}, apiKeySuffix={}{}",
                    modelName, endpointUrl, getDashscopeBaseUrl(), maxTokens, temperature, maskApiKey(actualApiKey),
                    isMultimodalEndpoint ? " (多模态端点)" : "");

            // 记录系统提示词长度，帮助诊断
            log.debug("使用配置 - 模型: {}, 最大字数: {}, 创造性: {}", modelName, maxTokens, temperature);
            log.debug("系统提示词长度: {} 字符", systemPrompt.length());
            log.debug("用户消息长度: {} 字符", userMessage.length());

            // ================ 请求体：兼容 text-generation（纯文本）与 multimodal-generation（多模态） ================
            Map<String, Object> requestBodyMap = new HashMap<>();
            requestBodyMap.put("model", modelName);

            boolean useMultimodalEndpoint = isMultimodalModel(modelName);
            Map<String, Object> inputMap = new HashMap<>();
            List<Map<String, Object>> messages = buildMessages(systemPrompt, userMessage, useMultimodalEndpoint);
            inputMap.put("messages", messages);
            requestBodyMap.put("input", inputMap);

            // 构建parameters部分（使用动态配置）
            Map<String, Object> parametersMap = new HashMap<>();
            parametersMap.put("stream", false);
            parametersMap.put("temperature", temperature);
            parametersMap.put("max_tokens", maxTokens);
            parametersMap.put("result_format", "message");
            requestBodyMap.put("parameters", parametersMap);

            String requestBody = objectMapper.writeValueAsString(requestBodyMap);
            log.debug("构造的请求体：{}", requestBody);

            // 发送请求
            Request request = new Request.Builder()
                    .url(endpointUrl)
                    .header("Authorization", "Bearer " + actualApiKey)
                    .header("Content-Type", "application/json")
                    .post(RequestBody.create(requestBody, MediaType.parse("application/json")))
                    .build();

            Response response = client.newCall(request).execute();

            // ================ 修复2：处理HTTP错误状态码 ================
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "空响应体";
                log.error("API返回错误状态码: {} - {}", response.code(), errorBody);
                // 解析标准错误结构：{ code, message, request_id }
                try {
                    JsonNode err = objectMapper.readTree(errorBody);
                    String apiCode = err.has("code") ? err.get("code").asText() : ("HTTP-" + response.code());
                    String apiMsg = err.has("message") ? err.get("message").asText() : errorBody;
                    String requestId = err.has("request_id") ? err.get("request_id").asText() : "";
                    String msg = requestId == null || requestId.isBlank()
                            ? apiMsg
                            : (apiMsg + " (request_id=" + requestId + ")");
                    return Result.error(apiCode, msg);
                } catch (Exception ignore) {
                    return Result.error("HTTP-" + response.code(), "API服务错误: " + errorBody);
                }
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
                        
                        // 检查是否被截断（检查finish_reason字段）
                        if (firstChoice.has("finish_reason")) {
                            String finishReason = firstChoice.get("finish_reason").asText();
                            if ("length".equals(finishReason)) {
                                log.warn("⚠️ AI回答因达到max_tokens限制而被截断！finish_reason: {}, 当前max_tokens: {}, 建议增加max_tokens配置", 
                                    finishReason, maxTokens);
                            } else if ("stop".equals(finishReason)) {
                                log.debug("✓ AI回答正常完成，finish_reason: {}", finishReason);
                            } else {
                                log.warn("⚠️ AI回答可能不完整，finish_reason: {}", finishReason);
                            }
                        }
                        
                        if (firstChoice.has("message")) {
                            JsonNode messageNode = firstChoice.get("message");
                            String content = extractContentFromMessage(messageNode);
                            if (content != null) {
                                log.info("AI返回内容长度: {} 字符", content.length());
                                if (content.length() > 500) {
                                    log.debug("AI返回内容预览（前500字符）: {}", content.substring(0, Math.min(500, content.length())));
                                    log.debug("AI返回内容预览（后200字符）: {}", content.substring(Math.max(0, content.length() - 200)));
                                } else {
                                    log.debug("AI返回完整内容: {}", content);
                                }
                                return Result.success(content, "对话成功");
                            }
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

    private String buildTextGenerationEndpointUrl() {
        String modelName = getModelName();
        String u = getDashscopeBaseUrl();
        if (u.endsWith("/")) {
            u = u.substring(0, u.length() - 1);
        }
        if (u.endsWith("/services/aigc/text-generation/generation") || u.endsWith("/services/aigc/multimodal-generation/generation")) {
            return u;
        }
        return u + (isMultimodalModel(modelName) ? MULTIMODAL_GENERATION_PATH : TEXT_GENERATION_PATH);
    }

    /**
     * 是否为需走 multimodal-generation 端点的模型（与 text-generation 不兼容）
     */
    private boolean isMultimodalModel(String modelName) {
        return modelName != null && MULTIMODAL_MODELS.contains(modelName.trim());
    }

    /**
     * 构建 messages：兼容两种端点格式。
     * - 纯文本端点：content 为字符串。
     * - 多模态端点：content 为数组 [{"text": "..."}]，便于后续扩展图片等输入。
     */
    private List<Map<String, Object>> buildMessages(String systemPrompt, String userMessage, boolean useMultimodalEndpoint) {
        List<Map<String, Object>> messages = new ArrayList<>();
        if (useMultimodalEndpoint) {
            Map<String, Object> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", List.of(Map.of("text", systemPrompt != null ? systemPrompt : "")));
            messages.add(systemMsg);
            Map<String, Object> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", List.of(Map.of("text", userMessage != null ? userMessage : "")));
            messages.add(userMsg);
        } else {
            Map<String, Object> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt != null ? systemPrompt : "");
            messages.add(systemMsg);
            Map<String, Object> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage != null ? userMessage : "");
            messages.add(userMsg);
        }
        return messages;
    }

    /**
     * 从 message 节点解析 content：兼容纯文本（content 为字符串）与多模态（content 为 [{"text":"..."}]）返回格式。
     */
    private String extractContentFromMessage(JsonNode messageNode) {
        if (!messageNode.has("content")) return null;
        JsonNode contentNode = messageNode.get("content");
        if (contentNode.isTextual()) {
            return contentNode.asText();
        }
        if (contentNode.isArray()) {
            StringBuilder sb = new StringBuilder();
            for (JsonNode part : contentNode) {
                if (part.has("text")) {
                    sb.append(part.get("text").asText());
                }
            }
            return sb.length() > 0 ? sb.toString() : null;
        }
        return null;
    }

    private String getDashscopeApiKey() {
        try {
            String v = adminAiConfigService.getConfigValue("aliyun.dashscope.api.key", "");
            if (v != null && !v.isBlank()) return v.trim();
        } catch (Exception ignore) {}
        return defaultApiKey;
    }

    private String getDashscopeBaseUrl() {
        try {
            String v = adminAiConfigService.getConfigValue("aliyun.dashscope.base.url", "");
            if (v != null && !v.isBlank()) {
                String u = v.trim();
                // 本服务使用 DashScope 原生 api/v1；如果误填 OpenAI compatible-mode，则自动修正避免 404
                if (u.contains("/compatible-mode/v1")) {
                    log.warn("检测到DashScope baseUrl 使用了 compatible-mode/v1，将自动修正为原生 api/v1 以供本模块使用。原值={}", u);
                    return "https://dashscope.aliyuncs.com/api/v1";
                }
                return u;
            }
        } catch (Exception ignore) {}
        return defaultDashscopeBaseUrl;
    }

    private String maskApiKey(String key) {
        if (key == null) return "null";
        String k = key.trim();
        if (k.length() <= 6) return "***";
        return "***" + k.substring(k.length() - 4);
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

    /**
     * 获取系统提示（优先从数据库配置获取）
     */
    private String getSystemPrompt() {
        try {
            return adminAiConfigService.getConfigValue(
                AdminAiConfigService.SYSTEM_PROMPT_KEY,
                DEFAULT_SYSTEM_PROMPT
            );
        } catch (Exception e) {
            log.warn("获取系统提示配置失败，使用默认配置: {}", e.getMessage());
            return DEFAULT_SYSTEM_PROMPT;
        }
    }

    /**
     * 获取模型名称
     */
    private String getModelName() {
        try {
            return adminAiConfigService.getConfigValue(
                AdminAiConfigService.MODEL_NAME_KEY,
                "qwen-plus"
            );
        } catch (Exception e) {
            log.warn("获取模型名称配置失败，使用默认配置: {}", e.getMessage());
            return "qwen-plus";
        }
    }

    /**
     * 获取最大字数
     * 注意：max_tokens 是 tokens 数，不是字符数
     * 对于中文，1个字符约等于1-2个tokens
     * 
     * 重要说明：
     * - max_tokens 是生成内容的最大tokens数，不包括输入（系统提示词+用户消息）占用的tokens
     * - 系统提示词约占用200-300 tokens
     * - 用户消息也会占用tokens
     * - 为了确保生成400-500字的中文内容不被截断，需要设置足够的max_tokens
     * - 默认设置为2000 tokens，可生成约1000-1200字的中文内容，确保有足够余量
     */
    private int getMaxTokens() {
        try {
            String maxTokensStr = adminAiConfigService.getConfigValue(
                AdminAiConfigService.MAX_TOKENS_KEY,
                "2000"  // 默认2000 tokens，可生成约1000-1200字的中文内容，确保有足够余量
            );
            int maxTokens = Integer.parseInt(maxTokensStr);
            log.info("获取max_tokens配置: {} (从数据库读取: {})", maxTokens, maxTokensStr);
            
            // 如果配置值异常小（小于200），强制使用默认值2000
            // 注意：200-500之间的值虽然小，但可能是用户有意设置的，不强制覆盖
            // 只对明显异常的值（<200）进行保护
            if (maxTokens < 500) {
                log.warn("⚠️ 检测到max_tokens配置值异常小: {}，强制使用默认值2000", maxTokens);
                return 2000;
            }
            
            return maxTokens;
        } catch (NumberFormatException e) {
            log.error("解析max_tokens配置失败，配置值格式错误: {}", e.getMessage());
            return 2000;  // 默认2000 tokens，可生成约1000-1200字的中文内容，确保有足够余量
        } catch (Exception e) {
            log.warn("获取最大字数配置失败，使用默认配置: {}", e.getMessage());
            return 2000;  // 默认2000 tokens，可生成约1000-1200字的中文内容，确保有足够余量
        }
    }

    /**
     * 获取创造性参数
     */
    private double getTemperature() {
        try {
            String temperatureStr = adminAiConfigService.getConfigValue(
                AdminAiConfigService.TEMPERATURE_KEY,
                "0.7"
            );
            return Double.parseDouble(temperatureStr);
        } catch (Exception e) {
            log.warn("获取创造性参数配置失败，使用默认配置: {}", e.getMessage());
            return 0.7;
        }
    }
}