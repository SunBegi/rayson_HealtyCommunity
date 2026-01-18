package com.health.vo;

import lombok.Data;

@Data
public class ChatRequest {
    private String message;
    private String mode;
    private String sessionId; // 会话ID，如果为空则创建新会话
    private Integer messageOrder; // 消息在会话中的顺序
}