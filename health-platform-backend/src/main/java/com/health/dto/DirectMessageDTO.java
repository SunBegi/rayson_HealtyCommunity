package com.health.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.health.entity.DirectMessage;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DirectMessageDTO {
    private Long id;
    private Long threadId;
    private Long senderId;
    private UserInfo sender;
    private Long receiverId;
    private DirectMessage.ContentType contentType;
    private String content;
    private Boolean isRead;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "Asia/Shanghai")
    private LocalDateTime createdAt;
    private String clientMsgId;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private Long id;
        private String nickname;
        private String avatar;
    }
}
