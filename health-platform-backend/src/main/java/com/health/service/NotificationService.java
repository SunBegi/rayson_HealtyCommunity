package com.health.service;

import com.health.entity.Articles;
import com.health.entity.Notification;
import com.health.entity.User;
import com.health.event.base.BaseEvent;
import com.health.enums.EventType;
import com.health.enums.RedisKeys;
import com.health.event.impl.ArticleCommentEvent;
import com.health.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final FollowRepository followRepository;
    private final ArticleService articleService;
    private final ObjectMapper objectMapper;
    private final RedisTemplate redisTemplate;
    @Autowired
    private CollectionRepository collectionRepository;
    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private CommentRepository commentRepository;
    @Transactional
    public Notification createNotification(BaseEvent event) {
        EventType eventType = EventType.valueOf(event.getEventType());
        if (!eventType.shouldNotify()) {
            log.info("忽略反向操作: {}", eventType);
            return null;
        }
        System.out.println("创建通知：获取的事件类型：" + eventType);
        System.out.println("创建通知：获取的事件类型：" + eventType.shouldNotify());
        Long senderUserId = event.getUserId();
        Long articleId = event.getArticleId();
        String eventTypeStr = eventType.name();

        User senderUser = userRepository.findById(senderUserId)
                .orElseThrow(() -> new RuntimeException("发送者用户不存在: " + senderUserId));
        User recipientUser = getRecipientUser(eventTypeStr, articleId, event);
        Articles article = getRelatedArticle(eventTypeStr, articleId);

        Notification notification = buildNotificationEntity(senderUser, recipientUser, eventTypeStr, article);
        Map<String, Object> eventData = buildEventDataWithCount(eventType, event, article, recipientUser, senderUser);

        try {
            notification.setEventData(objectMapper.writeValueAsString(eventData));
        } catch (JsonProcessingException e) {
            log.error("JSON转换失败: {}", e.getMessage());
            throw new RuntimeException("通知创建失败", e);
        }

        return notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsReadByReceiver(String receiverNickname) {
        notificationRepository.markAllReadByRecipient(receiverNickname);
    }

    @Transactional
    public void clearAllByReceiver(String receiverNickname) {
        notificationRepository.deleteAllByRecipient(receiverNickname);
    }

    private User getRecipientUser(String eventType, Long articleId, BaseEvent event) {
        if (EventType.FOLLOW.name().equals(eventType)) {
            return userRepository.findById(articleId)
                    .orElseThrow(() -> new RuntimeException("被关注用户不存在: " + articleId));
        } else if (EventType.DIRECT_MESSAGE.name().equals(eventType)) {
            // 私信事件的接收者从事件中获取
            if (event instanceof com.health.event.impl.DirectMessageEvent dmEvent) {
                return userRepository.findById(dmEvent.getReceiverId())
                        .orElseThrow(() -> new RuntimeException("私信接收者不存在: " + dmEvent.getReceiverId()));
            }
            throw new RuntimeException("私信事件类型错误");
        } else {
            Articles article = articleService.getArticleEntityById(articleId);
            return article.getAuthor();
        }
    }

    private Articles getRelatedArticle(String eventType, Long articleId) {
        return (EventType.FOLLOW.name().equals(eventType) || EventType.DIRECT_MESSAGE.name().equals(eventType)) ? null :
                articleService.getArticleEntityById(articleId);
    }

    private Notification buildNotificationEntity(User senderUser, User recipientUser, String eventType, Articles article) {
        Notification notification = new Notification();
        notification.setRecipient(recipientUser.getNickname());
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notification.setSenderAvatar(senderUser.getAvatar());
        notification.setSenderNickname(senderUser.getNickname());
        notification.setSenderId(senderUser.getId());
        notification.setType(eventType);
        return notification;
    }

    private Map<String, Object> buildEventDataWithCount(EventType eventType, BaseEvent event, Articles article, User recipientUser, User senderUser) {
        Map<String, Object> eventData = new HashMap<>();
        eventData.put("userId", event.getUserId());
        eventData.put("userNickname", senderUser.getNickname());
        eventData.put("userAvatar", senderUser.getAvatar());
        eventData.put("eventType", eventType.name());

        if (article != null) {
            eventData.put("articleId", article.getId());
            eventData.put("articleTitle", article.getTitle());
            eventData.put("articleAuthorId", article.getAuthor().getId());
            eventData.put("articleAuthorNickname", article.getAuthor().getNickname());
            eventData.put("isLiked" , likeRepository.existsByArticleIdAndUserId(article.getId(), article.getAuthor().getId()));
            eventData.put("isCollected" , collectionRepository.existsByArticleIdAndUserId(article.getId(), article.getAuthor().getId()));
            eventData.put("isFollow" , followRepository.existsByFollowerIdAndFollowingId(senderUser.getId(), article.getAuthor().getId()));
            eventData.put("isComment" , commentRepository.existsByArticleIdAndUserId(article.getId(), article.getAuthor().getId()));

        }

        addEventTypeSpecificData(event, eventType, recipientUser, eventData);

        eventData.put("count", getRealTimeCount(eventType, event.getArticleId()));

        return eventData;
    }

    private void addEventTypeSpecificData(BaseEvent event, EventType eventType, User recipientUser, Map<String, Object> eventData) {
        if (eventType == EventType.COMMENT && event instanceof ArticleCommentEvent) {
            ArticleCommentEvent commentEvent = (ArticleCommentEvent) event;
            eventData.put("content", commentEvent.getContent());
        } else if (eventType == EventType.FOLLOW) {
            eventData.put("followingId", recipientUser.getId());
            eventData.put("followingNickname", recipientUser.getNickname());
        } else if (eventType == EventType.DIRECT_MESSAGE && event instanceof com.health.event.impl.DirectMessageEvent) {
            com.health.event.impl.DirectMessageEvent dmEvent = (com.health.event.impl.DirectMessageEvent) event;
            eventData.put("receiverId", dmEvent.getReceiverId());
            eventData.put("contentType", dmEvent.getContentType());
            eventData.put("content", dmEvent.getContent());
            eventData.put("contentPreview", dmEvent.getContent().length() > 20 ? 
                dmEvent.getContent().substring(0, 20) + "..." : dmEvent.getContent());
        }
    }

    private Integer getRealTimeCount(EventType eventType, Long resourceId) {
        RedisKeys redisKey = getRedisKeyByEventType(eventType);
        if (redisKey == null) {
            log.warn("未找到事件类型对应的Redis键: {}", eventType);
            return 0;
        }

        String key = String.format(redisKey.getKeyPattern(), resourceId);
        Object count = redisTemplate.opsForValue().get(key);

        if (count == null) {
            // 如果Redis中没有值，从数据库获取
            switch (eventType) {
                case LIKE:
                case UNLIKE:
                    return likeRepository.countByArticleId(resourceId);
                case COMMENT:
                    return commentRepository.countByArticleId(resourceId);
                case COLLECT:
                    return collectionRepository.countByArticleId(resourceId);
                case FOLLOW:
                    return followRepository.countByFollowingId(resourceId);
                default:
                    return 0;
            }
        }
        
        return (Integer) count;
    }

    private RedisKeys getRedisKeyByEventType(EventType eventType) {
        switch (eventType) {
            case LIKE:
            case UNLIKE:
                return RedisKeys.ARTICLE_LIKE_COUNT;
            case COMMENT: return RedisKeys.ARTICLE_COMMENT_COUNT;
            case COLLECT: return RedisKeys.ARTICLE_COLLECT_COUNT;
            case FOLLOW: return RedisKeys.USER_FOLLOWER_COUNT;
            case ARTICLE_PUBLISH: return RedisKeys.ARTICLE_LIKE_COUNT;
            default: return null;
        }
    }

    @Transactional
    public List<String> getFollowers(String nickname) {
        User user = userRepository.findByNickname(nickname)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return followRepository.findByFollowingId(user.getId()).stream()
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