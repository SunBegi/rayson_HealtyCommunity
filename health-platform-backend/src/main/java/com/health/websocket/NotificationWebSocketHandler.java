// src/main/java/com/health/websocket/NotificationWebSocketHandler.java
package com.health.websocket;

import com.health.dto.ArticleWithAuthorDTO;
import com.health.entity.Articles;
import com.health.entity.Notification;
import com.health.entity.User;
import com.health.repository.ArticleRepository;
import com.health.service.ArticleService;
import com.health.service.NotificationService;
import com.health.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.health.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import com.health.event.base.BaseEvent;
import com.health.event.impl.ArticleLikeEvent;
import com.health.event.impl.ArticleCommentEvent;
import com.health.event.impl.UserFollowEvent;
import com.health.event.impl.ArticleCollectEvent;
import com.health.event.impl.ArticlePublishEvent;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationWebSocketHandler extends TextWebSocketHandler {
    private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
    private final ArticleService articleService;
    private final NotificationService notificationService;
    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;
    private final ArticleRepository articleRepository;
    private final JwtUtil jwtUtil; // 注入 JwtUtil 用于令牌验证

    /**
     * 发送未读计数
     * @param session
     * @throws Exception
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String username = (String) session.getAttributes().get("username");
        if (username != null) {
            // 获取用户的nickname
            User user = userRepository.findByPhone(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            String nickname = user.getNickname();
            sessions.put(nickname, session);
            int unreadCount = notificationService.getUnreadNotificationCount(nickname);
            sendMessage(session, "notificationCount", unreadCount);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String username = (String) session.getAttributes().get("username");
        if (username != null) {
            // 获取用户的nickname
            User user = userRepository.findByPhone(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            String nickname = user.getNickname();
            sessions.remove(nickname);
        }
    }

    // 发送点赞通知
    public void sendLikeNotification(Long articleId, Long userId, boolean isLike, Notification notification) {
        //只处理点赞操作，取消点赞不发送通知
        if (!isLike) {
            return;
        }
        try {
            // 获取刚刚保存的通知，并发送给文章作者
            Articles article = articleRepository.fetchArticleWithAuthor(articleId);
            String authorNickname = article.getAuthor().getNickname();
            WebSocketSession session = sessions.get(authorNickname);
            if (session != null && session.isOpen()) {
                // 直接使用传入的通知实体（不再查询数据库）
                sendMessage(session, "notification", notification);
            }
        } catch (Exception e) {
            log.error("Error sending like notification: {}", e.getMessage(), e);
        }
    }

    // 发送评论通知
    public void sendCommentNotification(Long articleId, Long userId, String content, Long parentId, Notification notification) { // 添加 parentId 参数
        try {
            // 获取刚刚保存的通知，并发送给文章作者
            Articles article = articleRepository.fetchArticleWithAuthor(articleId);
            String authorNickname = article.getAuthor().getNickname();
            WebSocketSession session = sessions.get(authorNickname);
            if (session != null && session.isOpen()) {
                // 直接使用传入的通知实体（不再查询数据库）
                sendMessage(session, "notification", notification);
            }
        } catch (Exception e) {
            log.error("Error sending comment notification: {}", e.getMessage(), e);
        }
    }

    // 发送关注通知
    public void sendFollowNotification(Long followerId, Long followingId, Notification notification) {
        try {

            /*错误代码，因为已经在事件监听类中创建消息了，不需重复创建*/
           /* // 创建关注事件并交给 NotificationService 处理
            // UserFollowEvent 构造函数参数顺序： followerId, followingId
            BaseEvent event = new UserFollowEvent(followerId, followingId); // event 中的 userId 是关注者，articleId 是被关注者
            notificationService.createNotification(event);*/

            // 获取刚刚保存的通知，并发送给被关注者
            User followingUser = userRepository.findById(followingId)
                                 .orElseThrow(() -> new RuntimeException("被关注者没有找到, ID: " + followingId));
            String followingNickname = followingUser.getNickname();
            WebSocketSession session = sessions.get(followingNickname);
            if (session != null && session.isOpen()) {
                // 直接使用传入的通知实体（不再查询数据库）
                sendMessage(session, "notification", notification);
            }
        } catch (Exception e) {
            log.error("Error sending follow notification: {}", e.getMessage(), e);
        }
    }

    // 发送收藏通知
    public void sendCollectionNotification(Long articleId, Long userId, Notification notification) {
        try {
           /* // 创建收藏事件并交给 NotificationService 处理
            BaseEvent event = new ArticleCollectEvent(articleId, userId);
             notificationService.createNotification(event);
*/
            // 获取刚刚保存的通知，并发送给文章作者
            Articles article = articleRepository.fetchArticleWithAuthor(articleId);
            String authorNickname = article.getAuthor().getNickname();
            WebSocketSession session = sessions.get(authorNickname);
            if (session != null && session.isOpen()) {
                // 直接使用传入的通知实体（不再查询数据库）
                sendMessage(session, "notification", notification);
            }
        } catch (Exception e) {
            log.error("Error sending collection notification: {}", e.getMessage(), e);
        }
    }

    // 发送消息的工具方法 - 现在 data 可以是任何对象，包括 Notification 实体
    private void sendMessage(WebSocketSession session, String type, Object data) throws IOException {
        Map<String, Object> message = new HashMap<>();
        message.put("type", type);
        message.put("data", data); // data 可以是 Notification 对象
        String messageJson = objectMapper.writeValueAsString(message);
        log.debug("发送WebSocket消息 - Type: {}, Session ID: {}, Data: {}", type, session.getId(), messageJson);
        session.sendMessage(new TextMessage(messageJson));

        // 如果是通知消息，更新未读通知数量 - 现在由前端收到 'notification' 消息后自行触发更新或等待后端推送
        // 保留后端推送逻辑，确保实时性
        if ("notification".equals(type) && data instanceof Notification sentNotification) {
            String recipientNickname = sentNotification.getRecipient();
             // 找到接收者的 session 并更新计数
             WebSocketSession recipientSession = sessions.get(recipientNickname);
             if (recipientSession != null && recipientSession.isOpen()) {
                  int unreadCount = notificationService.getUnreadNotificationCount(recipientNickname);
                  log.debug("发送未读通知计数 - Recipient: {}, Count: {}", recipientNickname, unreadCount);
                  sendMessage(recipientSession, "notificationCount", unreadCount);
             } else {
                 log.warn("发送未读通知计数失败：未找到接收者 {} 的 WebSocket Session", recipientNickname);
             }
        } else if ("notificationCount".equals(type)) {
             log.debug("已发送 notificationCount 消息给 Session ID: {}", session.getId());
        }
    }

/*    public void sendUserUpdateNotification(Long userId, String eventType) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "userUpdate");
            notification.put("event", eventType);
            notification.put("userId", userId);
            notification.put("nickname", user.getNickname());
            // 手动初始化 author 代理对象
            Hibernate.initialize(article.getAuthor()); // 添加此行
            WebSocketSession session = sessions.get(user.getNickname());
            if (session != null && session.isOpen()) {
                sendMessage(session, "notification", notification);
            }
        } catch (Exception e) {
            log.error("Error sending user update notification: {}", e.getMessage(), e);
        }
    }*/

    public void sendArticleUpdateNotification(Long articleId, String updateType) {
        // 此处需要修改以使用 NotificationService 并处理接收者
        log.warn("sendArticleUpdateNotification 方法需要实现，目前未使用 NotificationService");
        // TODO: Implement using NotificationService to create and send notification
    }


    // 发送文章发布通知
    public void sendArticlePublishNotification(Long articleId, Long authorId, Notification notification) {
         try {
            // 创建文章发布事件并交给 NotificationService 处理
            BaseEvent event = new ArticlePublishEvent(articleId, authorId); // articleId 和 userId 参数
            notificationService.createNotification(event);

            // 获取刚刚保存的通知，并发送给作者的所有粉丝
            User author = userRepository.findById(authorId)
                    .orElseThrow(() -> new RuntimeException("找不到该作者！"));
            /*获取该用户的所有粉丝*/
            List<String> followers = notificationService.getFollowers(author.getNickname());

             for (String followerNickname : followers) {
                 WebSocketSession session = sessions.get(followerNickname);
                 if (session != null && session.isOpen()) {
                     sendMessage(session, "notification", notification);
                 }
             }
        } catch (Exception e) {
            log.error("Error sending article publish notification: {}", e.getMessage(), e);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.debug("收到消息：{}", payload);
        Map<String, Object> data = objectMapper.readValue(payload, Map.class);

        if ("auth".equals(data.get("type"))) { // 处理认证消息
            String token = (String) data.get("token");
            if (token != null && jwtUtil.validateToken(token)) {
                String username = jwtUtil.getUsernameFromToken(token);
                session.getAttributes().put("username", username); // 存储用户名到会话属性
                // 获取用户的nickname
                 User user = userRepository.findByPhone(username)
                            .orElseThrow(() -> new RuntimeException("User not found"));
                 String nickname = user.getNickname();
                 sessions.put(nickname, session); // 使用 nickname 作为 key

                sendAuthResponse(session, true, "认证成功部分");

                 // 认证成功后，立即发送未读通知数量
                 int unreadCount = notificationService.getUnreadNotificationCount(nickname);
                 sendMessage(session, "notificationCount", unreadCount);

            } else {
                sendAuthResponse(session, false, "无效令牌");
                session.close(new CloseStatus(1008, "UNAUTHORIZED")); // 1008 是自定义状态码，字符串为状态描述
            }
        }
        // 其他消息类型（如心跳）可在此扩展
    }

    // 发送认证响应
    private void sendAuthResponse(WebSocketSession session, boolean success, String message) throws IOException {
        Map<String, Object> response = new HashMap<>();
        response.put("type", "auth_response");
        response.put("success", success);
        response.put("message", message);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
    }
    // 获取 Session 的方法
    public WebSocketSession getSession(String nickname) {
        return sessions.get(nickname);
    }
}