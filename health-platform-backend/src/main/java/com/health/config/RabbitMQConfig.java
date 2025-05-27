package com.health.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.health.message.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.ConditionalRejectingErrorHandler;
import org.springframework.amqp.rabbit.listener.FatalExceptionStrategy;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.RetryPolicy;
import org.springframework.retry.backoff.BackOffPolicy;
import org.springframework.retry.backoff.ExponentialBackOffPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.ErrorHandler;

@Configuration
@Slf4j
public class RabbitMQConfig {

    // 定义交换机名称
    public static final String ARTICLE_EXCHANGE = "article.exchange";
    public static final String DLX_EXCHANGE = "dlx.exchange";

    // 定义队列名称
    public static final String ARTICLE_LIKE_QUEUE = "article.like.queue";
    public static final String ARTICLE_COMMENT_QUEUE = "article.comment.queue";
    public static final String ARTICLE_FOLLOW_QUEUE = "article.follow.queue";
    public static final String ARTICLE_COLLECTION_QUEUE = "article.collection.queue";
    public static final String ARTICLE_PUBLISH_QUEUE = "article.publish.queue";

    // 定义路由键
    public static final String ROUTING_KEY_LIKE = "article.like";
    public static final String ROUTING_KEY_COMMENT = "article.comment";
    public static final String ROUTING_KEY_FOLLOW = "article.follow";
    public static final String ROUTING_KEY_COLLECTION = "article.collection";
    public static final String ROUTING_KEY_PUBLISH = "article.publish";
    public static final String DLX_ROUTING_KEY = "dlx.routing.key";

    // 创建死信交换机
    @Bean
    public DirectExchange dlxExchange() {
        return new DirectExchange(DLX_EXCHANGE, true, false);
    }

    // 创建队列（添加死信队列配置）
    @Bean
    public Queue articleLikeQueue() {
        return QueueBuilder.durable(ARTICLE_LIKE_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DLX_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue articleCommentQueue() {
        return QueueBuilder.durable(ARTICLE_COMMENT_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DLX_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue articleFollowQueue() {
        return QueueBuilder.durable(ARTICLE_FOLLOW_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DLX_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue articleCollectionQueue() {
        return QueueBuilder.durable(ARTICLE_COLLECTION_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DLX_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue articlePublishQueue() {
        return QueueBuilder.durable(ARTICLE_PUBLISH_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DLX_ROUTING_KEY)
                .build();
    }

    // 错误处理器
    @Bean
    public ErrorHandler rabbitErrorHandler() {
        return new ConditionalRejectingErrorHandler(new FatalExceptionStrategy() {
            @Override
            public boolean isFatal(Throwable t) {
                log.error("Failed to process inbound message: {}", t.getMessage());
                return false;
            }
        });
    }

    // 配置 RabbitTemplate
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jackson2JsonMessageConverter());
        
        // 添加确认回调
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                log.error("消息发送失败：{}", cause);
            }
        });
        
        // 添加返回回调
        rabbitTemplate.setReturnsCallback(returned -> {
            log.error("消息被退回：{}", returned);
        });
        
        return rabbitTemplate;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter jackson2JsonMessageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jackson2JsonMessageConverter);
        factory.setConcurrentConsumers(1);
        factory.setMaxConcurrentConsumers(1);
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        factory.setAutoStartup(true);
        factory.setErrorHandler(rabbitErrorHandler());

        // 添加重试策略
        RetryPolicy retryPolicy = new SimpleRetryPolicy();
        ((SimpleRetryPolicy) retryPolicy).setMaxAttempts(3);
        BackOffPolicy backOffPolicy = new ExponentialBackOffPolicy();
        ((ExponentialBackOffPolicy) backOffPolicy).setInitialInterval(1000);
        ((ExponentialBackOffPolicy) backOffPolicy).setMultiplier(2.0);
        ((ExponentialBackOffPolicy) backOffPolicy).setMaxInterval(10000);

        RetryTemplate retryTemplate = new RetryTemplate();
        retryTemplate.setRetryPolicy(retryPolicy);
        retryTemplate.setBackOffPolicy(backOffPolicy);
        factory.setRetryTemplate(retryTemplate);

        return factory;
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY
        );
        return new Jackson2JsonMessageConverter(mapper);
    }

    // 创建交换机 /**
    //         * 1、name:    队列名称
    //         * 2、durable: 是否持久化
    //         * 3、exclusive: 是否独享、排外的。如果设置为true，定义为排他队列。则只有创建者可以使用此队列。也就是private私有的。
    //         * 4、autoDelete: 是否自动删除。也就是临时队列。当最后一个消费者断开连接后，会自动删除。
    //         * */

    @Bean
    public DirectExchange articleExchange() {
        return new DirectExchange(ARTICLE_EXCHANGE,true,false);
    }

    // 绑定队列到交换机
    @Bean
    public Binding bindingLikeQueue() {
        return BindingBuilder.bind(articleLikeQueue())
                .to(articleExchange())
                .with(ROUTING_KEY_LIKE);
    }

    @Bean
    public Binding bindingCommentQueue() {
        return BindingBuilder.bind(articleCommentQueue())
                .to(articleExchange())
                .with(ROUTING_KEY_COMMENT);
    }

    @Bean
    public Binding bindingFollowQueue() {
        return BindingBuilder.bind(articleFollowQueue())
                .to(articleExchange())
                .with(ROUTING_KEY_FOLLOW);
    }

    @Bean
    public Binding bindingCollectionQueue() {
        return BindingBuilder.bind(articleCollectionQueue())
                .to(articleExchange())
                .with(ROUTING_KEY_COLLECTION);
    }

    @Bean
    public Binding bindingPublishQueue() {
        return BindingBuilder.bind(articlePublishQueue())
                .to(articleExchange())
                .with(ROUTING_KEY_PUBLISH);
    }

}

@Component
class RabbitMQStartupWaiter implements ApplicationListener<ApplicationReadyEvent> {
    private final RabbitTemplate rabbitTemplate;

    public RabbitMQStartupWaiter(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }


    public void onApplicationEvent(ApplicationReadyEvent event) {
        // 等待RabbitMQ连接就绪（可通过发送测试消息或检查连接状态）
        try {
            rabbitTemplate.getConnectionFactory().createConnection().close();
            System.out.println("RabbitMQ connection ready.");
        } catch (Exception e) {
            System.out.println("Waiting for RabbitMQ connection...");
            // 可添加重试逻辑
        }
    }

}