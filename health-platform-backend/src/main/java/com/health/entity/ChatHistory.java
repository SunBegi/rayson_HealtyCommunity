package com.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * AI聊天历史记录实体类（会话中的单条消息）
 * 按会话存储，同一sessionId的所有消息属于同一个对话会话
 * 7天后自动删除
 */
@Entity
@Table(name = "chat_history", indexes = {
    @Index(name = "idx_user_date", columnList = "user_id,chat_date"),
    @Index(name = "idx_created_at", columnList = "created_at"),
    @Index(name = "idx_session", columnList = "session_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId; // 用户ID
    
    @Column(name = "session_id", nullable = false, length = 64)
    private String sessionId; // 会话ID，同一会话的所有消息共享同一个sessionId
    
    @Column(name = "question", columnDefinition = "TEXT", nullable = false)
    private String question; // 用户问题
    
    @Column(name = "answer", columnDefinition = "TEXT", nullable = false)
    private String answer; // AI回答
    
    @Column(name = "message_order", nullable = false)
    private Integer messageOrder; // 消息在会话中的顺序（从0开始）
    
    @Column(name = "chat_date", nullable = false)
    private LocalDate chatDate; // 聊天日期（按天存储）
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt; // 创建时间
    
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (chatDate == null) {
            chatDate = LocalDate.now();
        }
        if (messageOrder == null) {
            messageOrder = 0;
        }
    }
}

