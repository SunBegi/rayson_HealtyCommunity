package com.health.dto.audit;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.health.dto.UserDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.ALWAYS) // 确保所有字段都序列化，包括null值
public class ArticleCommentAuditDTO {
    private Long id;
    private String content;
    private UserDTO user; // 只用你已有的UserDTO
    private ArticleSimpleDTO article; // 只用简化版
    private String location;
    private String url;
    private Long commentLikeCount;
    private LocalDateTime createdAt;
    private String auditStatus;
    private String auditReason;
    private LocalDateTime auditTime;
    private Boolean isAiAudit;
    private String images; // JSON格式存储图片URL列表
}