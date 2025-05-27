package com.health.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class MessageIdempotencyService {
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    private static final String PROCESSED_MESSAGES_KEY = "processed_messages:";
    private static final long MESSAGE_EXPIRY_DAYS = 7;
    
    public boolean isMessageProcessed(String operationId) {
        String key = PROCESSED_MESSAGES_KEY + operationId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    public void markMessageAsProcessed(String operationId) {
        String key = PROCESSED_MESSAGES_KEY + operationId;
        redisTemplate.opsForValue().set(key, "1", MESSAGE_EXPIRY_DAYS, TimeUnit.DAYS);
    }
}