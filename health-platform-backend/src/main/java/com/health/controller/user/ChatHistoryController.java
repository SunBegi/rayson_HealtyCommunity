package com.health.controller.user;

import com.health.common.Result;
import com.health.entity.ChatHistory;
import com.health.service.ChatHistoryService;
import com.health.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 聊天历史记录控制器
 */
@RestController
@RequestMapping("/api/chat-history")
@RequiredArgsConstructor
@Slf4j
public class ChatHistoryController {
    
    private final ChatHistoryService chatHistoryService;
    private final JwtUtil jwtUtil;
    
    /**
     * 获取当前用户的会话列表（每个会话显示第一条消息）
     */
    @GetMapping("/sessions")
    public ResponseEntity<Result<List<ChatHistory>>> getChatSessions(
            @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            // 验证token
            if (token == null || !token.startsWith("Bearer ")) {
                return ResponseEntity.ok(Result.error("401", "请先登录"));
            }
            
            String jwtToken = token.substring(7);
            if (!jwtUtil.validateToken(jwtToken)) {
                return ResponseEntity.ok(Result.error("401", "Token无效或已过期"));
            }
            
            // 获取用户ID
            Long userId = jwtUtil.getUserFromToken(jwtToken).getId();
            
            // 获取会话列表（只返回7天内的）
            List<ChatHistory> sessions = chatHistoryService.getUserChatSessions(userId);
            
            // 过滤7天前的记录
            LocalDate sevenDaysAgo = LocalDate.now().minusDays(7);
            List<ChatHistory> filteredList = sessions.stream()
                .filter(h -> h.getChatDate().isAfter(sevenDaysAgo) || h.getChatDate().isEqual(sevenDaysAgo))
                .toList();
            
            return ResponseEntity.ok(Result.success(filteredList));
        } catch (Exception e) {
            log.error("获取聊天会话列表失败", e);
            return ResponseEntity.ok(Result.error("500", "获取历史记录失败: " + e.getMessage()));
        }
    }
    
    /**
     * 根据会话ID获取会话中的所有消息
     */
    @GetMapping("/session/{sessionId}")
    public ResponseEntity<Result<List<ChatHistory>>> getSessionMessages(
            @PathVariable String sessionId,
            @RequestHeader(value = "Authorization", required = false) String token) {
        try {
            if (token == null || !token.startsWith("Bearer ")) {
                return ResponseEntity.ok(Result.error("401", "请先登录"));
            }
            
            String jwtToken = token.substring(7);
            if (!jwtUtil.validateToken(jwtToken)) {
                return ResponseEntity.ok(Result.error("401", "Token无效或已过期"));
            }
            
            Long userId = jwtUtil.getUserFromToken(jwtToken).getId();
            
            // 获取会话消息
            List<ChatHistory> messages = chatHistoryService.getSessionMessages(sessionId);
            
            // 验证会话属于当前用户
            if (!messages.isEmpty() && !messages.get(0).getUserId().equals(userId)) {
                return ResponseEntity.ok(Result.error("403", "无权访问此会话"));
            }
            
            return ResponseEntity.ok(Result.success(messages));
        } catch (Exception e) {
            log.error("获取会话消息失败", e);
            return ResponseEntity.ok(Result.error("500", "获取会话消息失败: " + e.getMessage()));
        }
    }
}

