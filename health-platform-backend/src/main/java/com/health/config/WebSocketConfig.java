package com.health.config;

import com.health.utils.JwtUtil;
import com.health.websocket.NotificationWebSocketHandler;
import com.health.websocket.WebSocketInterceptor;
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
                .setAllowedOrigins(
                        "http://localhost:5173",  // 本地开发环境
                        "http://raysonsun.cn",     // 生产环境HTTP
                        "https://raysonsun.cn",    // 生产环境HTTPS
                        "http://www.raysonsun.cn", // 生产环境www HTTP
                        "https://www.raysonsun.cn", // 生产环境www HTTPS
                        "https://qq-auth.raysonsun.cn" // QQ登录回调域名
                )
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