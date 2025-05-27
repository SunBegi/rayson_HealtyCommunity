// src/main/java/com/health/service/NotificationService.java
package com.health.service;

import com.health.entity.Articles;
import com.health.entity.Follow;
import com.health.entity.Notification;
import com.health.entity.User;
import com.health.event.base.BaseEvent;
import com.health.enums.EventType;
import com.health.event.impl.ArticleCommentEvent;
import com.health.repository.FollowRepository;
import com.health.repository.NotificationRepository;
import com.health.repository.UserRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*负责通知的持久化存储
* 创建通知：createNotification 方法根据事件信息创建通知并保存到数据库中。
生成通知消息：generateNotificationMessage 方法根据事件类型生成相应的通知消息。
获取粉丝列表：getFollowers 方法根据用户名获取用户的粉丝列表。
获取未读通知数量：getUnreadNotificationCount 方法根据用户名获取用户的未读通知数量。
标记通知为已读：markAsRead 方法根据通知 ID 将通知标记为已读。
获取用户通知列表：getUserNotifications 方法根据用户名获取用户的通知列表，并按创建时间降序排列。
* */

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final FollowRepository followRepository;
    private final ArticleService articleService;
    private final ObjectMapper objectMapper; // 注入ObjectMapper

    @Transactional
    public Notification createNotification(BaseEvent event) {
        // 对于关注事件，event.getUserId() 是关注者ID，event.getArticleId() 是被关注者ID
        Long senderUserId = event.getUserId(); // 事件发起者ID
        Long articleId = event.getArticleId(); // 对于文章相关事件，这是文章ID；对于关注事件，这是被关注者ID
        String eventType = event.getEventType();

        User senderUser = userRepository.findById(senderUserId)
                .orElseThrow(() -> new RuntimeException("Sender user not found with ID: " + senderUserId));

        User recipientUser = null;
        Articles article = null;

        // 根据事件类型确定接收者和相关数据
        switch (eventType) {
            case "LIKE":
            case "COMMENT":
            case "COLLECT":
            case "ARTICLE_PUBLISH":
                 if (articleId == null) {
                     throw new RuntimeException("Article ID is required for event type: " + eventType);
                 }
                 article = articleService.getArticleEntityById(articleId);
                 if (article == null || article.getAuthor() == null) {
                      throw new RuntimeException("Article or author not found for article ID: " + articleId);
                 }
                 recipientUser = article.getAuthor(); // 接收者为文章作者
                 break;
            case "FOLLOW":
                 // 对于关注事件，articleId 实际是被关注者的用户ID
                 Long followingUserId = articleId; // 被关注者ID
                 if (followingUserId == null) {
                     throw new RuntimeException("Following user ID is required for FOLLOW event");
                 }
                 recipientUser = userRepository.findById(followingUserId)
                                .orElseThrow(() -> new RuntimeException("Recipient User not found for FOLLOW event with ID: " + followingUserId)); // 接收者为被关注的人
                 // 对于关注事件，发送者就是发起关注的用户 (senderUser)
                 break;
            default:
                throw new RuntimeException("Unknown event type: " + eventType);
        }

        if (recipientUser == null) {
             throw new RuntimeException("Unable to determine notification recipient for event type: " + eventType);
        }

        Notification notification = new Notification();
        notification.setRecipient(recipientUser.getNickname());  // 设置接收者
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setSenderAvatar(senderUser.getAvatar()); // 添加发送者头像
        notification.setSenderNickname(senderUser.getNickname()); // 添加发送者昵称
        notification.setSenderId(senderUser.getId()); // 添加发送者ID
        System.out.println("事件类型：" +eventType );
        System.out.println("事件类型：" +event.getEventType() );
        notification.setType(eventType); // 设置通知类型

        // 构建事件数据Map并转换为JSON字符串
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("userId", senderUser.getId()); // 事件发起者的ID
        eventData.put("userNickname", senderUser.getNickname()); // 事件发起者的昵称
        eventData.put("userAvatar", senderUser.getAvatar()); // 事件发起者的头像

        // 添加文章相关数据 (如果适用)
        if (article != null) {
            eventData.put("articleId", article.getId());
            eventData.put("articleTitle", article.getTitle());
             if (article.getAuthor() != null) {
                 eventData.put("articleAuthorId", article.getAuthor().getId());
                 eventData.put("articleAuthorNickname", article.getAuthor().getNickname());
             }
        }

        // 根据事件类型添加特定数据
        switch (eventType) {
            case "COMMENT":
                 // 假设 ArticleCommentEvent 传递了 content 和 commentId
                 // 由于 BaseEvent 没有这些字段，我们需要通过事件对象本身获取，这可能需要类型转换
                 // 为了简化，假设 event 对象是正确的子类实例，并且有相应 getter
                 if (event instanceof ArticleCommentEvent) {
                     ArticleCommentEvent commentEvent = (ArticleCommentEvent) event;
                     eventData.put("content", commentEvent.getContent());
                     // 如果需要 commentId，可以添加: eventData.put("commentId", commentEvent.getCommentId());
                 }
                break;
            case "FOLLOW":
                 // FOLLOW 事件数据已在通用部分添加了关注者信息，被关注者信息在确定 recipientUser 时已处理
                eventData.put("followingId", recipientUser.getId()); // 被关注者ID
                eventData.put("followingNickname", recipientUser.getNickname()); // 被关注者昵称
                break;
            // LIKE, COLLECT, ARTICLE_PUBLISH 的特定数据已在添加文章相关数据时处理
        }

        try {
            notification.setEventData(objectMapper.writeValueAsString(eventData));
        } catch (JsonProcessingException e) {
            // 处理JSON转换异常
            throw new RuntimeException("Error converting event data to JSON", e);
        }

        notificationRepository.save(notification);
        return notification;
    }

    // generateNotificationMessage 方法不再需要，可以移除或修改其用途
    /* private String generateNotificationMessage(BaseEvent event,String nickname) {
        return switch (event.getEventType()) {
            case "LIKE" -> String.format("%s 点赞了你的文章", nickname);
            case "COMMENT" -> String.format("%s 评论了你的文章", nickname);
            case "FOLLOW" -> String.format("%s 关注了你", nickname);
            case "COLLECT" -> String.format("%s 收藏了你的文章", nickname);
            case "ARTICLE_PUBLISH" -> String.format("%s 发布了新文章", nickname);
            default -> "系统通知";
        };
    } */

    @Transactional // 确保在事务范围内访问懒加载属性
    public List<String> getFollowers(String nickname) {
        User user = userRepository.findByNickname(nickname)
                .orElseThrow(() -> new RuntimeException("User not found"));
        // 查询该用户的粉丝列表
        List<Follow> follows = followRepository.findByFollowingId(user.getId());
        // 提取粉丝的昵称
        return follows.stream()
                .map(follow -> follow.getFollower().getNickname())
                .toList();
    }

    public int getUnreadNotificationCount(String username) {
        return notificationRepository.countByRecipientAndIsReadFalse(username);
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId)
                .ifPresent(notification -> {
                    notification.setRead(true);
                    notificationRepository.save(notification);
                });
    }

    public List<Notification> getUserNotifications(String username) {
        return notificationRepository.findByRecipientOrderByCreatedAtDesc(username);
    }
}