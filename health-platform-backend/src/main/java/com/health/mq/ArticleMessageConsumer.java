package com.health.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.event.impl.*;

import com.health.message.*;

import com.health.entity.*;
import com.health.repository.LikeRepository;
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
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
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
    @Autowired
    private LikeRepository likeRepository;
    public ArticleMessageConsumer(ArticleService articleService,
                                  NotificationService notificationService,
                                  NotificationWebSocketHandler webSocketHandler,
                                  ApplicationEventPublisher eventPublisher) {
        this.articleService = articleService;
        this.notificationService = notificationService;
        this.webSocketHandler = webSocketHandler;
        this.eventPublisher = eventPublisher;
        log.info("ArticleMessageConsumer initialized - articleService: {}, notificationService: {}",
                articleService, notificationService); // 新增日志
    }
/*
    @RabbitListener(queues = RabbitMQConfig.TEST_QUEUE)
    public void receiveMessage(TestMessage message) {
        System.out.println("收到测试消息: " + message.getContent());
        System.out.println("消费者消费：");
        log.info("测试消费者接收到消息: {}", message);
    }
*/

    @RabbitListener(queues = RabbitMQConfig.ARTICLE_LIKE_QUEUE)
    public void handleLikeMessage(ArticleLikeMessage likeMessage, Channel channel, Message message) {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            log.info("Processing like message: {}", likeMessage);
            Long articleId = likeMessage.getArticleId();
            Long userId = likeMessage.getUserId();
            boolean currentLikeStatus = likeMessage.getIsLike();

            if (currentLikeStatus) {
                log.info("Removing like for articleId: {}, userId: {}", articleId, userId);
                articleService.removeLike(articleId, userId);
            } else {
                log.info("Adding like for articleId: {}, userId: {}", articleId, userId);
                articleService.addLike(articleId, userId);

                // 创建点赞事件
                ArticleLikeEvent likeEvent = new ArticleLikeEvent(articleId, userId);

                eventPublisher.publishEvent(likeEvent);
            }
            
            // 业务处理成功，确认消息
            channel.basicAck(deliveryTag, false);
            log.info("Successfully processed like message for articleId: {}", articleId);
        } catch (Exception e) {
            try {
                // 业务处理失败，拒绝消息并重新入队
                channel.basicNack(deliveryTag, false, true);
                log.error("消息处理失败，articleId={}, userId={}, 异常信息：{}",
                        likeMessage.getArticleId(), likeMessage.getUserId(), e.getMessage(), e);
            } catch (IOException ex) {
                log.error("消息确认失败", ex);
            }
        }
    }

    @RabbitListener(queues = RabbitMQConfig.ARTICLE_COMMENT_QUEUE)
    public void handleCommentMessage(ArticleCommentMessage message, Channel channel, Message amqpMessage) {
        long deliveryTag = amqpMessage.getMessageProperties().getDeliveryTag();
        try {
            log.info("Processing comment message: {}", message);
            Long articleId = message.getArticleId();
            Long userId = message.getUserId();
            String content = message.getContent();
            Long parentId = message.getParentId();

            // 保存评论
            articleService.saveComment(articleId, userId, content, parentId);

            // 创建评论事件
            ArticleCommentEvent commentEvent = new ArticleCommentEvent(articleId, userId, content, parentId);

            // 发布事件
            eventPublisher.publishEvent(commentEvent);
            
            // 业务处理成功，确认消息
            channel.basicAck(deliveryTag, false);
            log.info("Successfully processed comment message for articleId: {}", articleId);
        } catch (Exception e) {
            try {
                // 业务处理失败，拒绝消息并重新入队
                channel.basicNack(deliveryTag, false, true);
                log.error("Error processing comment message: {}", message, e);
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
    public void handleCollectionMessage(ArticleCollectionMessage message, Channel channel, Message amqpMessage) {
        long deliveryTag = amqpMessage.getMessageProperties().getDeliveryTag();
        try {
            log.info("Processing collection message: {}", message);
            Long articleId = message.getArticleId();
            Long userId = message.getUserId();
            boolean isCollect = message.getIsCollect();

            if (isCollect) {
                log.info("Adding collection - articleId: {}, userId: {}", articleId, userId);
                articleService.addCollection(articleId, userId);
                
                // 创建收藏事件
                ArticleCollectEvent collectEvent = new ArticleCollectEvent(articleId, userId);

                // 发布事件
                eventPublisher.publishEvent(collectEvent);
            } else {
                log.info("Removing collection - articleId: {}, userId: {}", articleId, userId);
                articleService.removeCollection(articleId, userId);
            }
            
            // 业务处理成功，确认消息
            channel.basicAck(deliveryTag, false);
            log.info("Successfully processed collection message for articleId: {}", articleId);
        } catch (Exception e) {
            try {
                // 业务处理失败，拒绝消息并重新入队
                channel.basicNack(deliveryTag, false, true);
                log.error("Error processing collection message: {}", e.getMessage(), e);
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
}