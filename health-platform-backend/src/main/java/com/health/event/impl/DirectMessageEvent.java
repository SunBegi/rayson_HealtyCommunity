package com.health.event.impl;

import com.health.event.base.BaseEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class DirectMessageEvent extends BaseEvent {
    private Long receiverId;
    private String contentType;
    private String content;
    
    public DirectMessageEvent(Long senderId, Long receiverId, String contentType, String content) {
        super(0L, senderId, "DIRECT_MESSAGE"); // 私信不需要articleId，传入0L
        this.receiverId = receiverId;
        this.contentType = contentType;
        this.content = content;
    }
}
