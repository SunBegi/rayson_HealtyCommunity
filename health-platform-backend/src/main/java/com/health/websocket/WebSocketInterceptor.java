package com.health.websocket;

import com.health.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Enumeration;
import java.util.Map;

public class WebSocketInterceptor implements HandshakeInterceptor {

    private final JwtUtil jwtUtil;

    public WebSocketInterceptor(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, org.springframework.http.server.ServerHttpResponse response, WebSocketHandler wsHandler, Map<String, Object> attributes) throws Exception {

        if (request instanceof ServletServerHttpRequest servletRequest) {
            HttpServletRequest httpRequest = servletRequest.getServletRequest();

            // 打印所有请求头（用于调试）
            System.out.println("===== 所有请求头 =====");
            Enumeration<String> headerNames = httpRequest.getHeaderNames();
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                System.out.println(headerName + ": " + httpRequest.getHeader(headerName));
            }

            // 尝试从请求头获取 Authorization
            String authHeader = httpRequest.getHeader("Authorization");
            System.out.println("Authorization Header: " + authHeader);

            String token = null;

            // 1. 先从请求头提取 Bearer Token
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7).trim(); // 提取 token
            }
            // 2. 再从查询参数 fallback（可选）
            if (token == null) {
                token = httpRequest.getParameter("token");
            }

            // 打印调试信息
            System.out.println("[WebSocket] 提取的 Token: " + (token != null ? token : "缺失"));

            if (token != null) {
                try {
                    if (jwtUtil.validateToken(token)) {
                        String username = jwtUtil.getUsernameFromToken(token);
                        attributes.put("username", username);
                        System.out.println("[WebSocket] Token 验证通过，用户名: " + username);
                        return true;
                    } else {
                        System.out.println("[WebSocket] Token 验证失败");
                    }
                } catch (Exception e) {
                    System.out.println("[WebSocket] Token 验证出错: " + e.getMessage());
                }
            }
        }

        System.out.println("[WebSocket] 握手失败，未通过 Token 验证");
        return false;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, org.springframework.http.server.ServerHttpResponse response, WebSocketHandler wsHandler, Exception exception) {
        // 握手完成后的处理
    }
}