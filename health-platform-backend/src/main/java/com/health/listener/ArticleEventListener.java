package com.health.listener;

import com.health.entity.Notification;
import com.health.event.base.BaseEvent;
import com.health.event.impl.ArticleCommentEvent;
import com.health.service.NotificationService;
import com.health.websocket.NotificationWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/*负责事件监听和通知创建*/

@Slf4j
@Component
@RequiredArgsConstructor
public class ArticleEventListener {
    private final NotificationService notificationService;
    private final NotificationWebSocketHandler webSocketHandler;

    @Async
    @EventListener
    public void handleArticleEvent(BaseEvent event) {
        log.info("Processing event: {} for article: {} by user: {}",
                event.getEventType(), event.getArticleId(), event.getUserId());
        try {
// 创建通知并获取实体（关键修改：获取刚创建的通知）
            Notification notification = notificationService.createNotification(event);

            // 根据事件类型调用对应的 WebSocket 发送方法，并传递通知实体
            switch (event.getEventType()) {
                case "LIKE":
                    webSocketHandler.sendLikeNotification(event.getArticleId(), event.getUserId(), true, notification);
                    break;
                case "COMMENT":
                    if (event instanceof ArticleCommentEvent) {
                        ArticleCommentEvent commentEvent = (ArticleCommentEvent) event;
                        webSocketHandler.sendCommentNotification(commentEvent.getArticleId(),
                                commentEvent.getUserId(), commentEvent.getContent(), commentEvent.getParentId(), notification);
                    }
                    break;
                case "FOLLOW":
                    webSocketHandler.sendFollowNotification(event.getUserId(), event.getArticleId(), notification);
                    break;
                case "COLLECT":
                    webSocketHandler.sendCollectionNotification(event.getArticleId(), event.getUserId(), notification);
                    break;
                case "ARTICLE_PUBLISH":
                    webSocketHandler.sendArticlePublishNotification(event.getArticleId(), event.getUserId(), notification);
                    break;
                default:
                    log.warn("Unknown event type: {}", event.getEventType());
            }
        } catch (Exception e) {
            log.error("Error processing event: {}", event, e);
        }
    }
}