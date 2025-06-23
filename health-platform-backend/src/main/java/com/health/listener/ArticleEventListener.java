package com.health.listener;

import com.health.entity.Notification;
import com.health.event.base.BaseEvent;
import com.health.event.impl.ArticleCommentEvent;
import com.health.service.NotificationService;
import com.health.websocket.NotificationWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.core.RedisTemplate;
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
        try {

            Notification notification = notificationService.createNotification(event);
            if (notification != null) {
                // 根据事件类型调用对应的 WebSocket 发送方法
                switch (event.getEventType()) {
                    case "LIKE":
                        log.info("发送点赞通知");
                        webSocketHandler.sendLikeNotification(event.getArticleId(), notification);
                        break;
                    case "COMMENT":
                        if (event instanceof ArticleCommentEvent commentEvent) {
                            log.info("发送评论通知");
                            webSocketHandler.sendCommentNotification(
                                    commentEvent.getArticleId(),
                                    commentEvent.getUserId(),
                                    commentEvent.getContent(),
                                    commentEvent.getParentId(),
                                    notification
                            );
                        }
                        break;
                    case "FOLLOW":
                        log.info("发送关注通知");
                        webSocketHandler.sendFollowNotification(event.getUserId(), event.getArticleId(), notification);
                        break;
                    case "COLLECT":
                        log.info("发送收藏通知");
                        webSocketHandler.sendCollectionNotification(event.getArticleId(), event.getUserId(), notification);
                        break;
                    case "ARTICLE_PUBLISH":
                        log.info("发送文章发布通知");
                        webSocketHandler.sendArticlePublishNotification(event.getArticleId(), event.getUserId(), notification);
                        break;
                    default:
                        log.warn("未知事件类型: {}", event.getEventType());
                }
            } else {
                log.info("通知创建失败或不需要发送通知");
            }
        } catch (Exception e) {
            log.error("处理事件时发生错误: {}", e.getMessage(), e);
        }
    }
}