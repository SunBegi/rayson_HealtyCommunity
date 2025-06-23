package com.health.vo;

import lombok.Data;

@Data
public class ChatRequest {
    private String message;
    private String mode;
}