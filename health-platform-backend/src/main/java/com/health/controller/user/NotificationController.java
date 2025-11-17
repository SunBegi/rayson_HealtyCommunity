package com.health.controller.user;

import com.health.common.Result;
import com.health.entity.Notification;
import com.health.service.NotificationService;
import com.health.service.DirectMessageService;
import com.health.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;
    private final DirectMessageService directMessageService;
    private final JwtUtil jwtUtil;

    @GetMapping
    public Result<List<Notification>> getNotifications(@RequestHeader("Authorization") String token) {
        try {
            // 从token中获取用户手机号
            String phone = jwtUtil.getUsernameFromToken(token.replace("Bearer ", ""));
            // 获取用户昵称
            String nickname = jwtUtil.getNicknameFromToken(token.replace("Bearer ", ""));
            System.out.println("电话号码+姓名：" + phone+nickname);
            // 获取通知列表
            List<Notification> notifications = notificationService.getUserNotifications(nickname);
            return Result.success(notifications);
        } catch (Exception e) {
            return Result.error("获取通知列表失败");
        }
    }

    @PostMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        try {
            notificationService.markAsRead(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error("标记通知为已读失败");
        }
    }

    @PostMapping("/markAllRead")
    public Result<Void> markAllRead(@RequestHeader("Authorization") String token) {
        try {
            String nickname = jwtUtil.getNicknameFromToken(token.replace("Bearer ", ""));
            notificationService.markAllAsReadByReceiver(nickname);
            // 同步：将消息中心的未读也全部标记为已读
            Long userId = jwtUtil.getUserFromToken(token.replace("Bearer ", "")).getId();
            directMessageService.markAllAsRead(userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("全部已读失败");
        }
    }

    @DeleteMapping("/clear")
    public Result<Void> clearAll(@RequestHeader("Authorization") String token) {
        try {
            String nickname = jwtUtil.getNicknameFromToken(token.replace("Bearer ", ""));
            notificationService.clearAllByReceiver(nickname);
            return Result.success();
        } catch (Exception e) {
            return Result.error("清空通知失败");
        }
    }
} 