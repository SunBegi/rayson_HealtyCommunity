package com.health.message.base;

import lombok.Getter;
import java.time.LocalDateTime;
import java.util.HashMap;

/**
 * 消息基类
 * 所有消息都应该继承这个基类
 */
@Getter
public abstract class BaseMessage extends HashMap<String, Object> {
    public BaseMessage(String type) {
        put("type", type);
        put("timestamp", LocalDateTime.now());
    }
}