package com.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String recipient; // 接收者用户名

    // @Column(nullable = false)
    // private String message; // 通知内容 - 不再直接存储字符串消息

    @Column(name = "is_read")
    private boolean isRead;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt; // 创建时间戳

    // 添加发送者相关字段
    private String senderAvatar;
    private String senderNickname;
    private Long senderId;

    // 添加事件数据字段，存储JSON字符串
    @Column(columnDefinition = "TEXT") // 使用TEXT类型以存储较长的JSON字符串
    private String eventData; // 存储事件相关的结构化数据 (JSON)

    // 添加通知类型字段
    private String type; // 例如: LIKE, COMMENT, FOLLOW, COLLECT, ARTICLE_PUBLISH
}