package com.health.controller.user;

import com.health.common.Result;
import com.health.dto.DirectMessageDTO;
import com.health.dto.ThreadDTO;
import com.health.entity.DirectMessage;
import com.health.service.DirectMessageService;
import com.health.websocket.NotificationWebSocketHandler;
import com.health.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/dm")
@RequiredArgsConstructor
@Tag(name = "私信管理", description = "私信相关接口")
public class DirectMessageController {
    
    private final DirectMessageService directMessageService;
    private final NotificationWebSocketHandler notificationWebSocketHandler;
    private final JwtUtil jwtUtil;
    
    @Operation(summary = "获取我的会话列表", description = "获取用户的所有私信会话")
    @GetMapping("/threads")
    public Result<List<ThreadDTO>> getThreads(@RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            List<ThreadDTO> threads = directMessageService.getUserThreads(userId);
            return Result.success(threads);
        } catch (Exception e) {
            return Result.error("获取会话列表失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "获取聊天历史", description = "获取与指定用户的消息历史")
    @GetMapping("/history/{peerId}")
    public Result<List<DirectMessageDTO>> getHistory(
            @PathVariable Long peerId,
            @RequestParam(required = false) String before,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            LocalDateTime beforeTime = before != null ? LocalDateTime.parse(before) : null;
            List<DirectMessageDTO> messages = directMessageService.getMessageHistory(userId, peerId, beforeTime, pageSize);
            return Result.success(messages);
        } catch (Exception e) {
            return Result.error("获取聊天历史失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "上传私信图片", description = "上传私信中的图片")
    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file,
                                    @RequestHeader("Authorization") String token) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }
            
            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("只支持图片文件");
            }
            
            // 检查文件大小（5MB限制）
            if (file.getSize() > 5 * 1024 * 1024) {
                return Result.error("图片大小不能超过5MB");
            }
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = "dm_" + UUID.randomUUID().toString() + extension;
            
            // 保存文件到项目根目录的files文件夹
            // 获取项目根目录
            String projectRoot = System.getProperty("user.dir");
            String uploadDir = projectRoot + "/files/";
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            Path targetPath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            
            // 返回访问URL（files文件夹可以直接被访问，所以路径是/files/filename）
            String imageUrl = "/files/" + filename;
            return Result.success(imageUrl);
        } catch (IOException e) {
            return Result.error("图片上传失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "上传私信音频", description = "上传私信中的音频文件")
    @PostMapping("/audio")
    public Result<String> uploadAudio(@RequestParam("file") MultipartFile file,
                                    @RequestHeader("Authorization") String token) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }
            
            // 检查文件类型（webm格式可能是video/webm，需要兼容）
            String contentType = file.getContentType();
            String originalFilename = file.getOriginalFilename();
            boolean isAudioFile = contentType != null && 
                (contentType.startsWith("audio/") || 
                 contentType.equals("video/webm") || // MediaRecorder 可能返回 video/webm
                 (originalFilename != null && originalFilename.endsWith(".webm")));
            
            if (!isAudioFile) {
                return Result.error("只支持音频文件");
            }
            
            // 检查文件大小（10MB限制）
            if (file.getSize() > 10 * 1024 * 1024) {
                return Result.error("音频大小不能超过10MB");
            }
            
            // 生成唯一文件名
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".webm";
            String filename = "dm_audio_" + UUID.randomUUID().toString() + extension;
            
            // 保存文件到项目根目录的files文件夹
            String projectRoot = System.getProperty("user.dir");
            String uploadDir = projectRoot + "/files/";
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            Path targetPath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            
            // 返回访问URL
            String audioUrl = "/files/" + filename;
            return Result.success(audioUrl);
        } catch (IOException e) {
            return Result.error("音频上传失败: " + e.getMessage());
        }
    }

    @Operation(summary = "上传私信视频", description = "上传私信中的视频文件")
    @PostMapping("/video")
    public Result<String> uploadVideo(@RequestParam("file") MultipartFile file,
                                    @RequestHeader("Authorization") String token) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }
            
            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("video/")) {
                return Result.error("只支持视频文件");
            }
            
            // 检查文件大小（50MB限制）
            if (file.getSize() > 50 * 1024 * 1024) {
                return Result.error("视频大小不能超过50MB");
            }
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".mp4";
            String filename = "dm_video_" + UUID.randomUUID().toString() + extension;
            
            // 保存文件到项目根目录的files文件夹
            String projectRoot = System.getProperty("user.dir");
            String uploadDir = projectRoot + "/files/";
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            Path targetPath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            
            // 返回访问URL
            String videoUrl = "/files/" + filename;
            return Result.success(videoUrl);
        } catch (IOException e) {
            return Result.error("视频上传失败: " + e.getMessage());
        }
    }

    @Operation(summary = "上传私信文件", description = "上传私信中的通用文件")
    @PostMapping("/file")
    public Result<Map<String, Object>> uploadFile(@RequestParam("file") MultipartFile file,
                                                 @RequestHeader("Authorization") String token) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }
            
            // 检查文件大小（10MB限制）
            if (file.getSize() > 10 * 1024 * 1024) {
                return Result.error("文件大小不能超过10MB");
            }
            
            // 禁止上传可执行文件
            String originalFilename = file.getOriginalFilename();
            if (originalFilename != null) {
                String lowerFilename = originalFilename.toLowerCase();
                if (lowerFilename.endsWith(".exe") || lowerFilename.endsWith(".bat") || 
                    lowerFilename.endsWith(".sh") || lowerFilename.endsWith(".cmd") ||
                    lowerFilename.endsWith(".com") || lowerFilename.endsWith(".msi") ||
                    lowerFilename.endsWith(".jar") || lowerFilename.endsWith(".app")) {
                    return Result.error("不允许上传可执行文件");
                }
            }
            
            // 生成唯一文件名
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
            String filename = "dm_file_" + UUID.randomUUID().toString() + extension;
            
            // 保存文件到项目根目录的files文件夹
            String projectRoot = System.getProperty("user.dir");
            String uploadDir = projectRoot + "/files/";
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            Path targetPath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            
            // 返回文件信息
            String fileUrl = "/files/" + filename;
            Map<String, Object> result = new HashMap<>();
            result.put("url", fileUrl);
            result.put("fileName", filename);
            result.put("originalName", originalFilename);
            result.put("size", file.getSize());
            return Result.success(result);
        } catch (IOException e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "标记消息为已读", description = "将与指定用户的消息标记为已读")
    @PostMapping("/read/{peerId}")
    public Result<Void> markAsRead(@PathVariable Long peerId,
                                 @RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            directMessageService.markAsRead(userId, peerId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("标记已读失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "获取未读消息数量", description = "获取按发送者分组的未读消息数量")
    @GetMapping("/unread/count")
    public Result<Map<Long, Integer>> getUnreadCounts(@RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            Map<Long, Integer> unreadCounts = directMessageService.getUnreadCounts(userId);
            return Result.success(unreadCounts);
        } catch (Exception e) {
            return Result.error("获取未读数量失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "获取剩余消息数", description = "获取未关注用户对指定用户的剩余消息数")
    @GetMapping("/remaining/{receiverId}")
    public Result<Integer> getRemainingMessages(@PathVariable Long receiverId,
                                               @RequestHeader("Authorization") String token) {
        try {
            Long senderId = getUserIdFromToken(token);
            int remaining = directMessageService.getRemainingMessages(senderId, receiverId);
            return Result.success(remaining);
        } catch (Exception e) {
            return Result.error("获取剩余消息数失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "发送私信", description = "通过REST接口发送私信（主要用于WebSocket失败时的备用方案）")
    @PostMapping("/send")
    public Result<DirectMessageDTO> sendMessage(@RequestBody SendMessageRequest request,
                                              @RequestHeader("Authorization") String token) {
        try {
            Long senderId = getUserIdFromToken(token);
            DirectMessageDTO message = directMessageService.sendMessage(
                senderId, 
                request.getReceiverId(), 
                request.getContentType(), 
                request.getContent(), 
                request.getClientMsgId()
            );
            // 发送实时WebSocket通知（如果在线）
            try {
                notificationWebSocketHandler.sendDirectMessage(message);
            } catch (Exception ignored) {}
            return Result.success(message);
        } catch (Exception e) {
            return Result.error("发送消息失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "删除会话", description = "删除指定的私信会话及所有消息")
    @DeleteMapping("/thread/{threadId}")
    public Result<Void> deleteThread(@PathVariable Long threadId,
                                    @RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            directMessageService.deleteThread(userId, threadId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除会话失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "清空所有私信", description = "删除用户的所有私信会话及消息")
    @DeleteMapping("/threads/all")
    public Result<Integer> deleteAllThreads(@RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            int count = directMessageService.deleteAllUserThreads(userId);
            return Result.success(count);
        } catch (Exception e) {
            return Result.error("清空消息失败: " + e.getMessage());
        }
    }
    
    @Operation(summary = "撤回消息", description = "撤回指定的私信消息")
    @DeleteMapping("/message/{messageId}")
    public Result<Void> recallMessage(@PathVariable Long messageId,
                                     @RequestHeader("Authorization") String token) {
        try {
            Long userId = getUserIdFromToken(token);
            directMessageService.recallMessage(userId, messageId);
            return Result.success();
        } catch (Exception e) {
            return Result.error("撤回消息失败: " + e.getMessage());
        }
    }
    
    private Long getUserIdFromToken(String token) {
        com.health.entity.User user = jwtUtil.getUserFromToken(token.replace("Bearer ", ""));
        return user.getId();
    }
    
    @lombok.Data
    public static class SendMessageRequest {
        private Long receiverId;
        private DirectMessage.ContentType contentType;
        private String content;
        private String clientMsgId;
    }
}
