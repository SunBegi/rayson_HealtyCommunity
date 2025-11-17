package com.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * @Author: 黄日盛
 * @ClassName: HealthAdvice
 * @Description: 健康建议实体类
 * @Date: 2025-01-15
 * @Version: 1.0
 */
@Entity
@Data
@Table(name = "health_advice")
public class HealthAdvice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    // 建议类型
    @Enumerated(EnumType.STRING)
    @Column(name = "advice_type", nullable = false)
    private AdviceType adviceType;
    
    // 建议标题
    @Column(name = "title", nullable = false, length = 200)
    private String title;
    
    // 建议内容
    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;
    
    // 优先级 (1-5, 5最高)
    @Column(name = "priority")
    private Integer priority;
    
    // 是否已读
    @Column(name = "is_read")
    private Boolean isRead = false;
    
    // 是否已执行
    @Column(name = "is_executed")
    private Boolean isExecuted = false;
    
    // 执行反馈
    @Column(name = "execution_feedback", columnDefinition = "TEXT")
    private String executionFeedback;
    
    // 建议来源
    @Enumerated(EnumType.STRING)
    @Column(name = "source")
    private AdviceSource source;
    
    // 相关数据ID（如健康数据ID）
    @Column(name = "related_data_id")
    private Long relatedDataId;
    
    // 建议生成时间
    @Column(name = "generated_at")
    private LocalDateTime generatedAt;
    
    // 建议有效期
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 建议类型枚举
    public enum AdviceType {
        NUTRITION("营养建议"),
        EXERCISE("运动建议"),
        LIFESTYLE("生活方式建议"),
        SLEEP("睡眠建议"),
        STRESS("压力管理建议"),
        WEIGHT("体重管理建议"),
        HEALTH_MONITORING("健康监测建议"),
        GENERAL("综合建议");
        
        private final String description;
        
        AdviceType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 建议来源枚举
    public enum AdviceSource {
        AI_ANALYSIS("AI分析"),
        DATA_TREND("数据趋势"),
        GOAL_TRACKING("目标追踪"),
        EXPERT_SYSTEM("专家系统"),
        USER_INPUT("用户输入");
        
        private final String description;
        
        AdviceSource(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (generatedAt == null) {
            generatedAt = LocalDateTime.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
