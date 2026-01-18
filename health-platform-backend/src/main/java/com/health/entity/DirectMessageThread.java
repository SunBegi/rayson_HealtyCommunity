package com.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "direct_message_threads")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DirectMessageThread {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_a_id", nullable = false)
    private Long userAId;
    
    @Column(name = "user_b_id", nullable = false)
    private Long userBId;
    
    @Column(name = "last_message_at")
    private LocalDateTime lastMessageAt;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Column(name = "deleted_by_user_a", nullable = false)
    private Boolean deletedByUserA = false; // 用户A是否删除了此会话
    
    @Column(name = "deleted_by_user_b", nullable = false)
    private Boolean deletedByUserB = false; // 用户B是否删除了此会话
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (lastMessageAt == null) {
            lastMessageAt = LocalDateTime.now();
        }
        if (deletedByUserA == null) {
            deletedByUserA = false;
        }
        if (deletedByUserB == null) {
            deletedByUserB = false;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

