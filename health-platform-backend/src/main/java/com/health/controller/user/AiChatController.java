package com.health.controller.user;


import com.health.common.Result;
import com.health.service.QianFan.AliYunAiService;

import com.health.service.QianFan.HotQuestionService;

import com.health.vo.ChatRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
@Slf4j
public class AiChatController {
    @Autowired
    private AliYunAiService aliYunAiService ;

    @Autowired
    private HotQuestionService hotQuestionService;

    private static final Logger logger = LoggerFactory.getLogger(HotQuestionService.class);
    @PostMapping("/chat")
    public ResponseEntity<Result<String>> chat(@RequestBody ChatRequest request) {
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
            log.info("AI服务返回结果：{}", aiResult.getData());

            return ResponseEntity.ok(aiResult);

        } catch (Exception e) {
            log.error("聊天接口处理失败，详细信息：", e);
            return ResponseEntity.ok(Result.error("500", "AI服务调用失败: " + e.getMessage()));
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
    public ResponseEntity<Result> getHotQuestions(@RequestParam(defaultValue = "6") int limit) {
        try {
            Result result = Result.success(hotQuestionService.getHotQuestions(limit));
            log.info( "返回的数据："+String.valueOf(result));
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            logger.error("获取热门问题失败", e);
            return ResponseEntity.status(500).body(Result.error());
        }
    }
}