package com.health.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.entity.ChatHistory;
import com.health.repository.ChatHistoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 聊天历史记录服务
 * 实现Redis缓存 + 数据库持久化
 */
@Service
@Slf4j
public class ChatHistoryService {
    
    private final ChatHistoryRepository chatHistoryRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    
    // 创建ObjectMapper用于类型转换（配置与Redis序列化器一致）
    private final ObjectMapper objectMapper;
    
    public ChatHistoryService(ChatHistoryRepository chatHistoryRepository, RedisTemplate<String, Object> redisTemplate) {
        this.chatHistoryRepository = chatHistoryRepository;
        this.redisTemplate = redisTemplate;
        // 配置ObjectMapper以支持Java 8日期时间类型
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        this.objectMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }
    
    private static final String REDIS_SESSION_PREFIX = "chat:session:";
    private static final String REDIS_USER_SESSIONS_PREFIX = "chat:user:sessions:";
    private static final int REDIS_EXPIRE_DAYS = 7; // Redis缓存7天
    
    /**
     * 将Redis中的Object转换为ChatHistory对象
     * Redis反序列化可能返回LinkedHashMap，需要手动转换
     */
    private ChatHistory convertToChatHistory(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof ChatHistory) {
            return (ChatHistory) obj;
        }
        if (obj instanceof LinkedHashMap) {
            try {
                // 将LinkedHashMap转换为ChatHistory
                return objectMapper.convertValue(obj, ChatHistory.class);
            } catch (Exception e) {
                log.error("转换LinkedHashMap到ChatHistory失败: {}", e.getMessage());
                return null;
            }
        }
        log.warn("未知的对象类型: {}", obj.getClass().getName());
        return null;
    }
    
    /**
     * 更新聊天历史记录的答案（用于视频生成成功后更新 videoUrl）
     * @param userId 用户ID
     * @param sessionId 会话ID
     * @param messageOrder 消息在会话中的顺序
     * @param newAnswer 新的答案内容
     */
    @Async
    public void updateChatHistoryAnswer(Long userId, String sessionId, Integer messageOrder, String newAnswer) {
        try {
            // 从数据库查找记录
            List<ChatHistory> existing = chatHistoryRepository.findByUserIdAndSessionIdOrderByMessageOrder(userId, sessionId);
            ChatHistory target = existing.stream()
                    .filter(ch -> ch.getMessageOrder() != null && ch.getMessageOrder().equals(messageOrder))
                    .findFirst()
                    .orElse(null);
            
            if (target == null) {
                log.warn("未找到要更新的历史记录，userId={}, sessionId={}, messageOrder={}", userId, sessionId, messageOrder);
                return;
            }
            
            target.setAnswer(newAnswer);
            
            // 更新Redis
            String sessionRedisKey = REDIS_SESSION_PREFIX + sessionId;
            List<Object> redisMessages = redisTemplate.opsForList().range(sessionRedisKey, 0, -1);
            if (redisMessages != null) {
                for (int i = 0; i < redisMessages.size(); i++) {
                    ChatHistory ch = convertToChatHistory(redisMessages.get(i));
                    if (ch != null && ch.getMessageOrder() != null && ch.getMessageOrder().equals(messageOrder)) {
                        redisTemplate.opsForList().set(sessionRedisKey, i, target);
                        break;
                    }
                }
            }
            
            // 更新数据库
            chatHistoryRepository.save(target);
            
            log.debug("更新聊天历史记录成功，userId={}, sessionId={}, messageOrder={}", userId, sessionId, messageOrder);
        } catch (Exception e) {
            log.error("更新聊天历史记录失败，userId={}, sessionId={}, messageOrder={}, 错误: {}", 
                userId, sessionId, messageOrder, e.getMessage(), e);
        }
    }
    
    /**
     * 保存聊天历史记录（会话模式）
     * @param userId 用户ID
     * @param sessionId 会话ID
     * @param question 用户问题
     * @param answer AI回答
     * @param messageOrder 消息在会话中的顺序
     */
    @Async
    public void saveChatHistory(Long userId, String sessionId, String question, String answer, Integer messageOrder) {
        try {
            LocalDate chatDate = LocalDate.now();
            LocalDateTime createdAt = LocalDateTime.now();
            
            ChatHistory chatHistory = new ChatHistory();
            chatHistory.setUserId(userId);
            chatHistory.setSessionId(sessionId);
            chatHistory.setQuestion(question);
            chatHistory.setAnswer(answer);
            chatHistory.setMessageOrder(messageOrder);
            chatHistory.setChatDate(chatDate);
            chatHistory.setCreatedAt(createdAt);
            
            // 1. 保存到Redis（按会话存储）
            String sessionRedisKey = REDIS_SESSION_PREFIX + sessionId;
            redisTemplate.opsForList().rightPush(sessionRedisKey, chatHistory);
            redisTemplate.expire(sessionRedisKey, REDIS_EXPIRE_DAYS, TimeUnit.DAYS);
            
            // 如果是会话的第一条消息，添加到用户的会话列表中（检查是否已存在，避免重复）
            if (messageOrder == 0) {
                String userSessionsKey = REDIS_USER_SESSIONS_PREFIX + userId;
                // 检查sessionId是否已存在于列表中
                List<Object> existingSessionIds = redisTemplate.opsForList().range(userSessionsKey, 0, -1);
                boolean exists = false;
                if (existingSessionIds != null) {
                    for (Object existingId : existingSessionIds) {
                        if (sessionId.equals(existingId)) {
                            exists = true;
                            break;
                        }
                    }
                }
                // 如果不存在，才添加
                if (!exists) {
                    redisTemplate.opsForList().rightPush(userSessionsKey, sessionId);
                }
                redisTemplate.expire(userSessionsKey, REDIS_EXPIRE_DAYS, TimeUnit.DAYS);
            }
            
            // 2. 持久化到数据库
            chatHistoryRepository.save(chatHistory);
            
            log.debug("保存聊天历史记录成功，用户ID: {}, 会话ID: {}, 消息顺序: {}", 
                userId, sessionId, messageOrder);
        } catch (Exception e) {
            log.error("保存聊天历史记录失败，用户ID: {}, 会话ID: {}, 错误: {}", 
                userId, sessionId, e.getMessage(), e);
        }
    }
    
    /**
     * 获取用户的会话列表（每个会话显示第一条消息）
     * 返回每个会话的第一条消息，用于历史记录列表显示
     */
    public List<ChatHistory> getUserChatSessions(Long userId) {
        try {
            // 1. 从Redis获取用户的会话ID列表
            String userSessionsKey = REDIS_USER_SESSIONS_PREFIX + userId;
            List<Object> sessionIds = redisTemplate.opsForList().range(userSessionsKey, 0, -1);
            
            List<ChatHistory> sessions = new java.util.ArrayList<>();
            Set<String> seenSessionIds = new java.util.HashSet<>(); // 用于去重
            
            if (sessionIds != null && !sessionIds.isEmpty()) {
                // 从Redis获取每个会话的第一条消息（去重）
                for (Object sessionIdObj : sessionIds) {
                    String sessionId = (String) sessionIdObj;
                    
                    // 跳过重复的sessionId
                    if (seenSessionIds.contains(sessionId)) {
                        continue;
                    }
                    seenSessionIds.add(sessionId);
                    
                    String sessionKey = REDIS_SESSION_PREFIX + sessionId;
                    List<Object> messages = redisTemplate.opsForList().range(sessionKey, 0, 0);
                    if (messages != null && !messages.isEmpty()) {
                        ChatHistory firstMsg = convertToChatHistory(messages.get(0));
                        if (firstMsg != null && firstMsg.getMessageOrder() != null && firstMsg.getMessageOrder() == 0) {
                            sessions.add(firstMsg);
                        }
                    }
                }
            }
            
            // 2. 如果Redis没有，从数据库读取
            if (sessions.isEmpty()) {
                List<ChatHistory> dbFirstMessages = chatHistoryRepository.findFirstMessagesByUserId(userId);
                
                // 使用Set去重（按sessionId）
                seenSessionIds.clear();
                for (ChatHistory msg : dbFirstMessages) {
                    if (msg != null && msg.getSessionId() != null && !seenSessionIds.contains(msg.getSessionId())) {
                        sessions.add(msg);
                        seenSessionIds.add(msg.getSessionId());
                    }
                }
                
                // 缓存到Redis（清理旧的，重新添加）
                redisTemplate.delete(userSessionsKey);
                if (!seenSessionIds.isEmpty()) {
                    for (String sessionId : seenSessionIds) {
                        redisTemplate.opsForList().rightPush(userSessionsKey, sessionId);
                    }
                    redisTemplate.expire(userSessionsKey, REDIS_EXPIRE_DAYS, TimeUnit.DAYS);
                }
            }
            
            // 按创建时间倒序排列（最新的在前）
            sessions.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
            
            return sessions;
        } catch (Exception e) {
            log.error("获取用户会话列表失败，用户ID: {}, 错误: {}", userId, e.getMessage(), e);
            // 异常时从数据库读取
            List<ChatHistory> dbFirstMessages = chatHistoryRepository.findFirstMessagesByUserId(userId);
            Set<String> seenSessionIds = new java.util.HashSet<>();
            return dbFirstMessages.stream()
                .filter(msg -> msg != null && msg.getSessionId() != null && seenSessionIds.add(msg.getSessionId()))
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .collect(Collectors.toList());
        }
    }
    
    /**
     * 根据会话ID获取会话中的所有消息
     */
    public List<ChatHistory> getSessionMessages(String sessionId) {
        try {
            // 1. 从Redis获取
            String sessionKey = REDIS_SESSION_PREFIX + sessionId;
            List<Object> redisMessages = redisTemplate.opsForList().range(sessionKey, 0, -1);
            
            if (redisMessages != null && !redisMessages.isEmpty()) {
                List<ChatHistory> messages = redisMessages.stream()
                    .map(this::convertToChatHistory)
                    .filter(msg -> msg != null)
                    .sorted((a, b) -> {
                        int orderA = a.getMessageOrder() != null ? a.getMessageOrder() : 0;
                        int orderB = b.getMessageOrder() != null ? b.getMessageOrder() : 0;
                        int orderCompare = Integer.compare(orderA, orderB);
                        return orderCompare != 0 ? orderCompare : a.getCreatedAt().compareTo(b.getCreatedAt());
                    })
                    .collect(Collectors.toList());
                log.debug("从Redis获取会话消息，会话ID: {}, 数量: {}", sessionId, messages.size());
                return messages;
            }
            
            // 2. 从数据库获取
            List<ChatHistory> dbMessages = chatHistoryRepository.findBySessionIdOrderByMessageOrder(sessionId);
            
            // 3. 缓存到Redis
            if (!dbMessages.isEmpty()) {
                for (ChatHistory msg : dbMessages) {
                    redisTemplate.opsForList().rightPush(sessionKey, msg);
                }
                redisTemplate.expire(sessionKey, REDIS_EXPIRE_DAYS, TimeUnit.DAYS);
            }
            
            return dbMessages;
        } catch (Exception e) {
            log.error("获取会话消息失败，会话ID: {}, 错误: {}", sessionId, e.getMessage(), e);
            return chatHistoryRepository.findBySessionIdOrderByMessageOrder(sessionId);
        }
    }
    
    
    /**
     * 删除7天前的历史记录（定时任务调用）
     */
    @Transactional
    public int deleteExpiredHistory() {
        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(7);
            int deletedCount = chatHistoryRepository.deleteByCreatedAtBefore(cutoffDate);
            
            // 清理Redis中过期的缓存
            clearExpiredRedisCache();
            
            log.info("删除过期历史记录成功，删除数量: {}", deletedCount);
            return deletedCount;
        } catch (Exception e) {
            log.error("删除过期历史记录失败，错误: {}", e.getMessage(), e);
            return 0;
        }
    }
    
    /**
     * 清理Redis中过期的缓存
     */
    private void clearExpiredRedisCache() {
        try {
            Set<String> sessionKeys = redisTemplate.keys(REDIS_SESSION_PREFIX + "*");
            if (sessionKeys != null && !sessionKeys.isEmpty()) {
                redisTemplate.delete(sessionKeys);
            }
            
            Set<String> userSessionKeys = redisTemplate.keys(REDIS_USER_SESSIONS_PREFIX + "*");
            if (userSessionKeys != null && !userSessionKeys.isEmpty()) {
                redisTemplate.delete(userSessionKeys);
            }
            
            log.debug("清理Redis过期缓存完成");
        } catch (Exception e) {
            log.warn("清理Redis过期缓存失败: {}", e.getMessage());
        }
    }
}

