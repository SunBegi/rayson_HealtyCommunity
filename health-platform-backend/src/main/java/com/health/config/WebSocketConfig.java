package com.health.config;

import com.health.repository.UserRepository;
import com.health.service.ArticleService;
import com.health.service.NotificationService;
import com.health.utils.JwtUtil;
import com.health.websocket.NotificationWebSocketHandler;
import com.health.websocket.WebSocketInterceptor;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final JwtUtil jwtUtil;
    private final NotificationWebSocketHandler notificationWebSocketHandler;

    public WebSocketConfig(JwtUtil jwtUtil, NotificationWebSocketHandler notificationWebSocketHandler) {
        this.jwtUtil = jwtUtil;
        this.notificationWebSocketHandler = notificationWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(notificationWebSocketHandler, "/ws/notification")
                .setAllowedOrigins("http://localhost:5173") // 明确指定前端域名
              /*  .setAllowedOriginPatterns("*")  // 允许所有来源（生产环境需改为具体域名）*/
                .addInterceptors(webSocketInterceptor());
                /*.withSockJS()*/

    }

    @Bean
    public WebSocketInterceptor webSocketInterceptor() {
        return new WebSocketInterceptor(jwtUtil);
    }

    @Bean
    public ServletServerContainerFactoryBean createWebSocketContainer() {
        ServletServerContainerFactoryBean container = new ServletServerContainerFactoryBean();
        container.setMaxTextMessageBufferSize(8192);
        container.setMaxBinaryMessageBufferSize(8192);
        return container;
    }
}