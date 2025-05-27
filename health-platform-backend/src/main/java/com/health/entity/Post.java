package com.health.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * @Author: 黄日盛
 * @ClassName: Post
 * @Description: 社区实体类
 * @Date: 2025-03-18 19:16
 * @Version: 1.0
 */
@Data
@Entity
@Table(name = "post")
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    private String content;

    private String imageUrl;
    
    private Integer likeCount;
    
    private LocalDateTime createTime;
}