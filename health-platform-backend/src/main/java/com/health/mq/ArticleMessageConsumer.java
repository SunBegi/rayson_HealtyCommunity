package com.health.mq;

import com.health.enums.EventType;
import com.health.enums.RedisKeys;
import com.health.event.impl.*;

import com.health.message.*;

import com.health.entity.*;
import com.health.repository.ArticleRepository;
import com.health.repository.LikeRepository;
import com.health.repository.UserRepository;
import com.health.service.ArticleService;
import com.health.service.NotificationService;
import com.health.websocket.NotificationWebSocketHandler;
import com.health.config.RabbitMQConfig;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.databind.ObjectMapper;

/*
* eventPublisher.publishEvent(commentEvent); 这行代码的作用是发布一个事件。
* 在 Spring 框架中，事件发布是一种实现解耦的设计模式，允许一个组件（发布者）在不直
* 接调用其他组件的情况下通知其他组件发生了某个事件。
* */
@Component
@Slf4j
public class ArticleMessageConsumer {

    private final ArticleService articleService;
    private final NotificationService notificationService;
    private final NotificationWebSocketHandler webSocketHandler;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;
    private static final long REDIS_EXPIRE_TIME = 86400; // 1天过期时间（秒）

    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private LikeRepository likeRepository;
    @Autowired
    private ArticleRepository  articleRepository;
    @Autowired
    private UserRepository userRepository;

    public ArticleMessageConsumer(ArticleService articleService,
                                  NotificationService notificationService,
                                  NotificationWebSocketHandler webSocketHandler,
                                  ApplicationEventPublisher eventPublisher,
                                  ObjectMapper objectMapper) {
        this.articleService = articleService;
        this.notificationService = notificationService;
        this.webSocketHandler = webSocketHandler;
        this.eventPublisher = eventPublisher;
        this.objectMapper = objectMapper;
        log.info("ArticleMessageConsumer initialized - articleService: {}, notificationService: {}",
                articleService, notificationService);
    }

    @RabbitListener(queues = RabbitMQConfig.ARTICLE_LIKE_QUEUE)
    public void handleLikeMessage(ArticleLikeMessage likeMessage, Channel channel, Message message) throws IOException {

        String operationId = likeMessage.getOperationId();

        // 复合键：用户ID-文章ID-目标状态
        String processedKey = String.format(
                "%s:user:%d:article:%d:target:%s:ts:%d",
                RedisKeys.PROCESSED_OPERATIONS.getKeyPattern(),
                likeMessage.getUserId(),
                likeMessage.getArticleId(),
                likeMessage.getEventType().name(),
                likeMessage.getTimestamp()
        );

        // 1.幂等性检查，确保同一操作ID只处理一次
        if (redisTemplate.hasKey(processedKey)){
            log.info("重复操作，跳过处理：{}" , operationId);
            ackMessage(channel,message);
            return;
        }
        // 2.处理点业务
        try {
            Long articleId = likeMessage.getArticleId();
            Long userId = likeMessage.getUserId();
            EventType eventType = likeMessage.getEventType();
            
            // 根据事件类型执行相应操作
            if (eventType == EventType.UNLIKE) {

                articleService.removeLike(articleId, userId);
            } else if (eventType == EventType.LIKE) {

                articleService.addLike(articleId, userId);
            }

            // 创建点赞事件
            ArticleLikeEvent likeEvent = new ArticleLikeEvent(articleId, userId, eventType.name());
            eventPublisher.publishEvent(likeEvent);


            // 3.同步Redis计数（从数据库获取最新值，保证最终一致性）
            syncRedisCount(RedisKeys.ARTICLE_LIKE_COUNT, articleId);

            // 4.标记操作ID为已处理（有效期1天）
            redisTemplate.opsForValue().set(processedKey, "done", ArticleMessageConsumer.REDIS_EXPIRE_TIME, TimeUnit.SECONDS);

            // 5.获取文章最新状态并广播更新
            Articles article = articleRepository.findById(articleId)
                    .orElseThrow(() -> new RuntimeException("文章不存在"));
            
            // 使用新的广播方法
            webSocketHandler.broadcastArticleStateUpdate(
                articleId,
                article.getLikeCount(),
                eventType == EventType.LIKE,
                "LIKE"
            );
            ackMessage(channel,message);
        } catch (Exception e) {
            try {
                nackMessage(channel,message,e);
            } catch (IOException ex) {
                log.error("消息确认失败", ex);
            }
        }
    }


    /**
     * 处理评论消息
     * @param commentMessage
     * @param channel
     * @param message
     * @throws IOException
     */
    @RabbitListener(queues = RabbitMQConfig.ARTICLE_COMMENT_QUEUE)
    public void handleCommentMessage(ArticleCommentMessage commentMessage, Channel channel, Message message) throws IOException {
        String operationId = commentMessage.getOperationId();

        // 使用 operationId 作为幂等性检查的键
        String processedKey = String.format(
                "%s:operation:%s",
                RedisKeys.PROCESSED_OPERATIONS.getKeyPattern(),
                operationId
        );

        // 1.幂等性检查，确保同一操作ID只处理一次
        if (redisTemplate.hasKey(processedKey)){
            log.info("重复操作，跳过处理：{}" , operationId);
            ackMessage(channel,message);
            return;
        }

        try {
            // 2.
            Long articleId = commentMessage.getArticleId();
            Long userId = commentMessage.getUserId();
            String content = commentMessage.getContent();
            Long parentId = commentMessage.getParentId();
            String location = commentMessage.getLocation(); // 获取位置信息
            if (content == null || content.trim().isEmpty()) {
                log.error("评论内容不能为空，消息: {}", commentMessage);
                channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false); // 拒绝消息且不再重新入队
                return;
            }
            // 保存评论（包含位置信息，永久存储）
            articleService.saveComment(articleId, userId, content, parentId, location);

            // 创建评论事件
            ArticleCommentEvent commentEvent = new ArticleCommentEvent(articleId, userId, content, parentId);

            // 发布事件
            eventPublisher.publishEvent(commentEvent);
            // 3.同步Redis计数（从数据库获取最新值，保证最终一致性）
            syncRedisCount(RedisKeys.ARTICLE_COMMENT_COUNT, articleId);

            // 4.标记操作ID为已处理（有效期1天）
            redisTemplate.opsForValue().set(processedKey, "done", ArticleMessageConsumer.REDIS_EXPIRE_TIME, TimeUnit.SECONDS);

            // 5.获取文章最新状态并广播更新
            Articles article = articleRepository.findById(articleId)
                    .orElseThrow(() -> new RuntimeException("文章不存在"));

            // 使用新的广播方法
            webSocketHandler.broadcastArticleStateUpdate(
                    articleId,
                    article.getCommentCount(),
                    EventType.COMMENT.shouldNotify(),
                    "COMMENT"
            );
            ackMessage(channel,message);
        } catch (Exception e) {
            try {
                // 业务处理失败，拒绝消息并重新入队
                nackMessage(channel,message,e);
            } catch (IOException ex) {
                log.error("消息确认失败", ex);
            }
        }
    }

    @RabbitListener(queues = RabbitMQConfig.ARTICLE_FOLLOW_QUEUE)
    @Transactional
    public void handleFollowMessage(UserFollowMessage message, Channel channel, Message amqpMessage) {
        long deliveryTag = amqpMessage.getMessageProperties().getDeliveryTag();
        try {
            log.info("Processing follow message: {}", message);
            Long followerId = message.getFollowerId();
            Long followingId = message.getFollowingId();
            boolean isFollow = message.getIsFollow();

            if (isFollow) {
                log.info("Adding follow - followerId: {}, followingId: {}", followerId, followingId);
                articleService.addFollow(followerId, followingId);

                // 创建关注事件
                UserFollowEvent followEvent = new UserFollowEvent(followerId, followingId);

                eventPublisher.publishEvent(followEvent);
            } else {
                log.info("Removing follow - followerId: {}, followingId: {}", followerId, followingId);
                articleService.removeFollow(followerId, followingId);
            }

            // 业务处理成功，确认消息
            channel.basicAck(deliveryTag, false);
            log.info("Successfully processed follow message for followerId: {}", followerId);
        } catch (Exception e) {
            try {
                // 业务处理失败，拒绝消息并重新入队
                channel.basicNack(deliveryTag, false, true);
                log.error("Error processing follow message: {}", e.getMessage(), e);
            } catch (IOException ex) {
                log.error("消息确认失败", ex);
            }
        }
    }

    @RabbitListener(queues = RabbitMQConfig.ARTICLE_COLLECTION_QUEUE)
    @Transactional
    public void handleCollectionMessage(ArticleCollectionMessage collectionMessage, Channel channel, Message message) throws IOException {


        String operationId = collectionMessage.getOperationId();

        // 复合键：用户ID-文章ID-目标状态
        String processedKey = String.format(
                "%s:user:%d:article:%d:target:%s:ts:%d",
                RedisKeys.PROCESSED_OPERATIONS.getKeyPattern(),
                collectionMessage.getUserId(),
                collectionMessage.getArticleId(),
                collectionMessage.getEventType().name(),
                collectionMessage.getTimestamp()
        );

        // 1.幂等性检查，确保同一操作ID只处理一次
        if (redisTemplate.hasKey(processedKey)){
            log.info("重复操作，跳过处理：{}" , operationId);
            ackMessage(channel,message);
            return;
        }
        try {

            Long articleId = collectionMessage.getArticleId();
            Long userId = collectionMessage.getUserId();
            EventType eventType = collectionMessage.getEventType();

            if (eventType == EventType.COLLECT) {
                articleService.addCollection(articleId, userId);
            } else {
                articleService.removeCollection(articleId, userId);
            }
            // 创建收藏事件
            ArticleCollectEvent collectEvent = new ArticleCollectEvent(articleId, userId ,eventType.name());
            // 发布事件
            eventPublisher.publishEvent(collectEvent);

            // 3.同步Redis计数（从数据库获取最新值，保证最终一致性）
            syncRedisCount(RedisKeys.ARTICLE_COLLECT_COUNT, articleId);

            // 4.标记操作ID为已处理（有效期1天）
            redisTemplate.opsForValue().set(processedKey, "done", ArticleMessageConsumer.REDIS_EXPIRE_TIME, TimeUnit.SECONDS);

            // 5.获取文章最新状态并广播更新
            Articles article = articleRepository.findById(articleId)
                    .orElseThrow(() -> new RuntimeException("文章不存在"));

            // 使用新的广播方法
            webSocketHandler.broadcastArticleStateUpdate(
                    articleId,
                    article.getCollection(),
                    eventType == EventType.COLLECT,
                    "COLLECT"
            );

            ackMessage(channel,message);
        } catch (Exception e) {
            try {
                // 业务处理失败，拒绝消息并重新入队
                nackMessage(channel,message,e);
            } catch (IOException ex) {
                log.error("消息确认失败", ex);
            }
        }
    }

    @RabbitListener(queues = RabbitMQConfig.ARTICLE_PUBLISH_QUEUE)
    @Transactional
    public void handleArticlePublishMessage(ArticlePublishMessage message, Channel channel, Message amqpMessage) {
        long deliveryTag = amqpMessage.getMessageProperties().getDeliveryTag();
        try {
            log.info("Processing article publish message: {}", message);
            Long articleId = message.getArticleId();
            Long authorId = message.getAuthorId();

            // 创建文章发布事件
            ArticlePublishEvent publishEvent = new ArticlePublishEvent(articleId, authorId);


            eventPublisher.publishEvent(publishEvent);

            // 业务处理成功，确认消息
            channel.basicAck(deliveryTag, false);
            log.info("Successfully processed article publish message for articleId: {}", articleId);
        } catch (Exception e) {
            try {
                // 业务处理失败，拒绝消息并重新入队
                channel.basicNack(deliveryTag, false, true);
                log.error("Error processing article publish message: {}", message, e);
            } catch (IOException ex) {
                log.error("消息确认失败", ex);
            }
        }
    }

    // 工具方法：确认消息
    private void ackMessage(Channel channel, Message message) throws IOException {
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }

    // 工具方法：拒绝消息
    private void nackMessage(Channel channel, Message message, Throwable e) throws IOException {
        log.error("消息处理失败，重试中: {}", e.getMessage());
        channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true); // 重新入队
    }
    // 统一Redis计数同步
    private void syncRedisCount(RedisKeys keyEnum, Long resourceId) {
        Integer dbCount = getDbCount(keyEnum, resourceId);
        String key = String.format(keyEnum.getKeyPattern(), resourceId);
        redisTemplate.opsForValue().set(key, dbCount);
    }
    private Integer getDbCount(RedisKeys keyEnum, Long resourceId) {
        switch (keyEnum) {
            case ARTICLE_LIKE_COUNT:
                return articleRepository.findById(resourceId).map(Articles::getLikeCount).orElse(0);
            case ARTICLE_COMMENT_COUNT:
                return articleRepository.findById(resourceId).map(Articles::getCommentCount).orElse(0);
            case USER_FOLLOWER_COUNT:
                return userRepository.findById(resourceId).map(User::getFollowerCount).orElse(0);
            case ARTICLE_COLLECT_COUNT:
                return articleRepository.findById(resourceId).map(Articles::getCollection).orElse(0);
            default:
                throw new IllegalArgumentException("不支持的计数类型");
        }
    }
}