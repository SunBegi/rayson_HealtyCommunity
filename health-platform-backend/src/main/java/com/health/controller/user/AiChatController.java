package com.health.controller.user;


import com.health.common.Result;
import com.health.service.AiModel.AliYunAiService;
import com.health.service.AiModel.HotQuestionService;
import com.health.service.ChatHistoryService;
import com.health.utils.JwtUtil;
import com.health.vo.ChatRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai")
@Slf4j
public class AiChatController {
    @Autowired
    private AliYunAiService aliYunAiService ;

    @Autowired
    private HotQuestionService hotQuestionService;
    
    @Autowired
    private ChatHistoryService chatHistoryService;
    
    @Autowired
    private JwtUtil jwtUtil;

    private static final Logger logger = LoggerFactory.getLogger(HotQuestionService.class);
    @PostMapping("/chat")
    public ResponseEntity<Result<String>> chat(
            @RequestBody ChatRequest request,
            @RequestHeader(value = "Authorization", required = false) String token) {
        log.info("接收到聊天请求，参数：{}", request);

        try {
            // 校验必填参数
            if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
                log.warn("请求中message为空，返回错误");
                return ResponseEntity.ok(Result.error("400", "问题不能为空"));
            }

            // 记录热门问题（带异常处理）
            recordHotQuestionSafely(request.getMessage());

            // 调用AI服务（直接返回服务层结果）
            Result<String> aiResult = aliYunAiService.chat(request.getMessage());
            if (aiResult != null) {
                if (aiResult.isSuccess()) {
                    String data = aiResult.getData();
                    log.info("AI服务调用成功，返回长度: {}", data == null ? 0 : data.length());
                } else {
                    log.warn("AI服务调用失败，code={}, message={}", aiResult.getCode(), aiResult.getMessage());
                }
            } else {
                log.error("AI服务返回结果为null（不应该发生）");
            }

            // 如果用户已登录且AI回答成功，保存历史记录
            if (aiResult.isSuccess() && aiResult.getData() != null && token != null && token.startsWith("Bearer ")) {
                saveChatHistorySafely(token, request.getMessage(), aiResult.getData(), 
                    request.getSessionId(), request.getMessageOrder());
            }

            return ResponseEntity.ok(aiResult);

        } catch (Exception e) {
            log.error("聊天接口处理失败，详细信息：", e);
            return ResponseEntity.ok(Result.error("500", "AI服务调用失败: " + e.getMessage()));
        }
    }
    
    /**
     * 安全保存聊天历史记录（避免异常影响主流程）
     */
    private void saveChatHistorySafely(String token, String question, String answer, 
                                      String sessionId, Integer messageOrder) {
        try {
            String jwtToken = token.substring(7);
            if (jwtUtil.validateToken(jwtToken)) {
                Long userId = jwtUtil.getUserFromToken(jwtToken).getId();
                // 如果sessionId为空或messageOrder为空，说明是第一次保存，需要生成sessionId
                if (sessionId == null || sessionId.isEmpty() || messageOrder == null) {
                    // 这里应该由前端生成sessionId，如果前端没有传，则后端生成
                    // 但为了保持一致性，建议前端生成
                    log.warn("sessionId或messageOrder为空，无法保存历史记录");
                    return;
                }
                chatHistoryService.saveChatHistory(userId, sessionId, question, answer, messageOrder);
                log.debug("成功保存聊天历史记录，用户ID: {}, 会话ID: {}, 消息顺序: {}", 
                    userId, sessionId, messageOrder);
            }
        } catch (Exception e) {
            log.error("保存聊天历史记录失败，问题：{}，异常：{}", question, e.getMessage());
        }
    }

    /**
     * 安全记录热门问题（避免异常影响主流程）
     */
    private void recordHotQuestionSafely(String message) {
        try {
            if (hotQuestionService != null) {
                hotQuestionService.recordQuestion(message);
                log.debug("成功记录热门问题：{}", message);
            }
        } catch (Exception e) {
            log.error("记录热门问题失败，问题：{}，异常：{}", message, e.getMessage());
        }
    }
    @GetMapping("/hotQuestions")
    public ResponseEntity<Result<List<String>>> getHotQuestions(@RequestParam(defaultValue = "6") int limit) {
        try {
            Result<List<String>> result = Result.success(hotQuestionService.getHotQuestions(limit));
            log.info( "返回的数据："+String.valueOf(result));
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("获取热门问题失败", e);
            return ResponseEntity.status(500).body(Result.error());
        }
    }
}