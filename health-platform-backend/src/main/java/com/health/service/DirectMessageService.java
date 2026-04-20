package com.health.service;

import com.health.dto.DirectMessageDTO;
import com.health.dto.ThreadDTO;
import com.health.entity.DirectMessage;
import com.health.entity.DirectMessageThread;
import com.health.entity.User;
import com.health.repository.DirectMessageRepository;
import com.health.repository.DirectMessageThreadRepository;
import com.health.repository.FollowRepository;
import com.health.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class DirectMessageService {
    
    private final DirectMessageRepository directMessageRepository;
    private final DirectMessageThreadRepository threadRepository;
    private final UserRepository userRepository;
    private final FollowRepository followRepository;
    private final com.health.repository.UserBlockRepository userBlockRepository;
    
    private static final int MAX_MESSAGES_FOR_NON_FOLLOWERS = 3;
    
    /**
     * 发送私信
     */
    @Transactional
    public DirectMessageDTO sendMessage(Long senderId, Long receiverId, DirectMessage.ContentType contentType, 
                                      String content, String clientMsgId) {
        // 检查是否已存在相同的客户端消息ID（防重复）
        if (clientMsgId != null && directMessageRepository.findByClientMsgId(clientMsgId).isPresent()) {
            log.warn("重复的消息ID: {}", clientMsgId);
            return null;
        }

        // 检查是否被对方拉黑
        if (userBlockRepository.existsByBlockerIdAndBlockedId(receiverId, senderId)) {
            throw new RuntimeException("对方已将你拉黑，无法发送消息");
        }
        // 检查我是否拉黑了对方（拉黑者不得向被拉黑者发送消息）
        if (userBlockRepository.existsByBlockerIdAndBlockedId(senderId, receiverId)) {
            throw new RuntimeException("你已拉黑对方，请先取消拉黑再发送");
        }
        
        // 获取或创建会话
        DirectMessageThread thread = getOrCreateThread(senderId, receiverId);
        
        // 创建消息
        DirectMessage message = new DirectMessage();
        message.setThreadId(thread.getId());
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContentType(contentType);
        message.setContent(content);
        message.setClientMsgId(clientMsgId);
        
        DirectMessage savedMessage = directMessageRepository.save(message);
        
        // 检查发送限制（未关注用户最多3条，但对方回复后解除限制）
        // 基于对方接收到的消息数来判断，即使清空聊天记录也不影响
        if (!isFollowing(senderId, receiverId)) {
            log.info("检查未关注用户的发送限制: senderId={}, receiverId={}", senderId, receiverId);
            
            // 检查对方是否已回复
            boolean hasReply = directMessageRepository.existsBySenderIdAndReceiverId(receiverId, senderId);
            log.info("对方是否已回复: {}", hasReply);
            
            // 如果对方未回复，则检查是否超过限制
            // 注意：这里统计的是对方接收到的消息数（包括刚发送的这条），即使清空聊天记录也不影响
            if (!hasReply) {
                // 统计对方接收到的消息总数（包括刚保存的这条）
                long receivedCount = directMessageRepository.countReceivedMessagesByReceiver(senderId, receiverId);
                log.info("对方接收到的消息数: {}, 限制: {}", receivedCount, MAX_MESSAGES_FOR_NON_FOLLOWERS);
                
                // 如果超过限制，删除刚保存的消息并抛出异常
                if (receivedCount > MAX_MESSAGES_FOR_NON_FOLLOWERS) {
                    directMessageRepository.delete(savedMessage);
                    throw new RuntimeException("对方未回复你之前，最多只能发送3条消息");
                }
            } else {
                log.info("对方已回复，解除发送限制");
            }
        }
        
        // 更新会话的最后消息时间
        thread.setLastMessageAt(LocalDateTime.now());
        threadRepository.save(thread);
        
        return convertToDTO(savedMessage);
    }
    
    /**
     * 获取剩余消息数
     */
    public int getRemainingMessages(Long senderId, Long receiverId) {
        log.info("[getRemainingMessages] 开始检查剩余消息数: senderId={}, receiverId={}", senderId, receiverId);
        
        // 如果已关注，返回-1（无限制）
        boolean following = isFollowing(senderId, receiverId);
        log.info("[getRemainingMessages] 是否已关注: {}", following);
        if (following) {
            log.info("[getRemainingMessages] 已关注，返回-1（无限制）");
            return -1;
        }
        
        // 检查对方是否已回复（对方是senderId，我是receiverId）
        boolean hasReply = directMessageRepository.existsBySenderIdAndReceiverId(receiverId, senderId);
        log.info("[getRemainingMessages] 对方是否已回复: {}", hasReply);
        
        // 如果对方已回复，无限制
        if (hasReply) {
            log.info("[getRemainingMessages] 对方已回复，返回-1（无限制）");
            return -1;
        }
        
        // 如果对方未回复，显示剩余条数
        // 基于对方接收到的消息数来判断，即使清空聊天记录也不影响
        long receivedCount = directMessageRepository.countReceivedMessagesByReceiver(senderId, receiverId);
        log.info("[getRemainingMessages] 对方接收到的消息数: {}, 限制: {}", receivedCount, MAX_MESSAGES_FOR_NON_FOLLOWERS);
        
        int remaining = (int) (MAX_MESSAGES_FOR_NON_FOLLOWERS - receivedCount);
        int result = remaining > 0 ? remaining : 0;
        log.info("[getRemainingMessages] 计算剩余消息数: {} - {} = {}, 最终返回: {}", MAX_MESSAGES_FOR_NON_FOLLOWERS, receivedCount, remaining, result);
        
        return result;
    }
    
    /**
     * 获取用户的所有会话
     */
    public List<ThreadDTO> getUserThreads(Long userId) {
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        List<DirectMessageThread> threads = threadRepository.findRecentThreadsByUserId(userId, sevenDaysAgo);
        
        // 使用Map按peerId去重，保留每个peerId最新的会话
        Map<Long, ThreadDTO> threadMap = new HashMap<>();
        
        for (DirectMessageThread thread : threads) {
            Long peerId = thread.getUserAId().equals(userId) ? thread.getUserBId() : thread.getUserAId();
            User peer = userRepository.findById(peerId).orElse(null);
            if (peer == null) continue;
            
            // 如果已存在该peerId的会话，只保留threadId更大的（最新的）
            if (threadMap.containsKey(peerId)) {
                ThreadDTO existing = threadMap.get(peerId);
                if (thread.getId() <= existing.getThreadId()) {
                    continue;
                }
            }
            
            // 获取未读数量
            int unreadCount = directMessageRepository.countUnreadByUserPair(userId, peerId);
            
            // 获取最后一条消息预览
            Pageable pageable = PageRequest.of(0, 1);
            Page<DirectMessage> lastMessagePage = directMessageRepository.findByUserPairAndCreatedAtAfterOrderByCreatedAtDesc(
                    userId, peerId, sevenDaysAgo, pageable);
            
            String lastMessagePreview = "";
            if (!lastMessagePage.isEmpty()) {
                DirectMessage lastMsg = lastMessagePage.getContent().get(0);
                if (lastMsg.getContentType() == DirectMessage.ContentType.TEXT) {
                    lastMessagePreview = lastMsg.getContent();
                } else if (lastMsg.getContentType() == DirectMessage.ContentType.IMAGE) {
                    lastMessagePreview = "[图片]";
                } else if (lastMsg.getContentType() == DirectMessage.ContentType.AUDIO) {
                    lastMessagePreview = "[语音]";
                } else if (lastMsg.getContentType() == DirectMessage.ContentType.FILE) {
                    lastMessagePreview = "[文件]";
                } else if (lastMsg.getContentType() == DirectMessage.ContentType.VIDEO) {
                    lastMessagePreview = "[视频]";
                } else {
                    lastMessagePreview = "[消息]";
                }
                if (lastMessagePreview.length() > 20) {
                    lastMessagePreview = lastMessagePreview.substring(0, 20) + "...";
                }
            }
            
            ThreadDTO threadDTO = new ThreadDTO();
            threadDTO.setThreadId(thread.getId());
            threadDTO.setPeer(new DirectMessageDTO.UserInfo(peer.getId(), peer.getNickname(), peer.getAvatar()));
            threadDTO.setLastMessagePreview(lastMessagePreview);
            threadDTO.setLastMessageAt(thread.getLastMessageAt());
            threadDTO.setUnreadCount(unreadCount);
            
            threadMap.put(peerId, threadDTO);
        }
        
        return new ArrayList<>(threadMap.values());
    }
    
    /**
     * 获取两个用户之间的消息历史
     * 注意：如果当前用户已删除该会话，则不返回消息（软删除）
     */
    public List<DirectMessageDTO> getMessageHistory(Long userId1, Long userId2, LocalDateTime before, int pageSize) {
        // 检查会话是否被当前用户删除
        Optional<DirectMessageThread> threadOpt = threadRepository.findByUserPair(userId1, userId2);
        if (threadOpt.isPresent()) {
            DirectMessageThread thread = threadOpt.get();
            // 如果当前用户已删除此会话，返回空列表
            if ((thread.getUserAId().equals(userId1) && thread.getDeletedByUserA()) ||
                (thread.getUserBId().equals(userId1) && thread.getDeletedByUserB())) {
                log.info("用户 {} 已删除与用户 {} 的会话，不返回消息历史", userId1, userId2);
                return Collections.emptyList();
            }
        }
        
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        Pageable pageable = PageRequest.of(0, pageSize);
        
        List<DirectMessage> messages;
        if (before != null) {
            messages = directMessageRepository.findByUserPairAndCreatedAtAfterAndCreatedAtBeforeOrderByCreatedAtDesc(
                    userId1, userId2, sevenDaysAgo, before, pageable);
        } else {
            Page<DirectMessage> messagePage = directMessageRepository.findByUserPairAndCreatedAtAfterOrderByCreatedAtDesc(
                    userId1, userId2, sevenDaysAgo, pageable);
            messages = messagePage.getContent();
        }
        
        return messages.stream().map(this::convertToDTO).toList();
    }
    
    /**
     * 标记与指定用户的消息为已读
     */
    @Transactional
    public void markAsRead(Long receiverId, Long senderId) {
        directMessageRepository.markAsReadByUserPair(receiverId, senderId);
    }
    
    /**
     * 将用户所有未读私信标记为已读
     */
    @Transactional
    public void markAllAsRead(Long receiverId) {
        directMessageRepository.markAllAsReadByReceiver(receiverId);
    }
    
    /**
     * 获取用户未读消息数量（按发送者分组）
     */
    public Map<Long, Integer> getUnreadCounts(Long userId) {
        List<Object[]> results = directMessageRepository.countUnreadByReceiverGroupBySender(userId);
        Map<Long, Integer> unreadCounts = new HashMap<>();
        for (Object[] result : results) {
            unreadCounts.put((Long) result[0], ((Number) result[1]).intValue());
        }
        return unreadCounts;
    }
    
    /**
     * 清理7天前的消息和空会话
     * 物理删除7天前的消息，并删除没有消息的会话
     * 注意：这是物理删除，删除后无法恢复，发送限制会重置（因为消息被删除了）
     */
    @Transactional
    public int cleanupOldMessages() {
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        log.info("[cleanupOldMessages] 开始清理7天前的私信消息，截止时间: {}", sevenDaysAgo);
        
        // 1. 物理删除7天前的消息
        int deletedMessageCount = directMessageRepository.deleteByCreatedAtBefore(sevenDaysAgo);
        log.info("[cleanupOldMessages] 已删除 {} 条7天前的消息", deletedMessageCount);
        
        // 2. 删除没有消息的会话（如果会话的所有消息都被删除了，会话也应该被删除）
        // 注意：只删除7天前没有消息的会话，避免删除最近有消息的会话
        List<DirectMessageThread> allThreads = threadRepository.findAll();
        int deletedThreadCount = 0;
        for (DirectMessageThread thread : allThreads) {
            // 如果会话的最后消息时间在7天前，且没有消息了，删除会话
            if (thread.getLastMessageAt() != null && thread.getLastMessageAt().isBefore(sevenDaysAgo)) {
                List<DirectMessage> messages = directMessageRepository.findByThreadId(thread.getId());
                if (messages.isEmpty()) {
                    // 如果会话没有消息了，删除会话
                    threadRepository.delete(thread);
                    deletedThreadCount++;
                    log.debug("[cleanupOldMessages] 删除空会话: threadId={}, userAId={}, userBId={}, lastMessageAt={}", 
                             thread.getId(), thread.getUserAId(), thread.getUserBId(), thread.getLastMessageAt());
                }
            }
        }
        log.info("[cleanupOldMessages] 已删除 {} 个空会话", deletedThreadCount);
        log.info("[cleanupOldMessages] 私信清理完成，共删除 {} 条消息和 {} 个会话", deletedMessageCount, deletedThreadCount);
        return deletedMessageCount; // 返回删除的消息数（与原有接口保持一致）
    }
    
    /**
     * 删除用户的某个会话（软删除：只标记为已删除，不实际删除数据库记录）
     * 这样对方仍然可以看到聊天记录，发送限制也不会重置
     */
    @Transactional
    public void deleteThread(Long userId, Long threadId) {
        DirectMessageThread thread = threadRepository.findById(threadId)
                .orElseThrow(() -> new RuntimeException("会话不存在"));
        
        // 确保用户有权删除这个会话
        if (!thread.getUserAId().equals(userId) && !thread.getUserBId().equals(userId)) {
            throw new RuntimeException("无权删除此会话");
        }
        
        // 软删除：标记为已删除，不实际删除数据库记录
        if (thread.getUserAId().equals(userId)) {
            thread.setDeletedByUserA(true);
        } else {
            thread.setDeletedByUserB(true);
        }
        
        threadRepository.save(thread);
        log.info("用户 {} 软删除会话 {}, 对方仍可见", userId, threadId);
    }
    
    /**
     * 删除用户的所有会话（软删除：只标记为已删除，不实际删除数据库记录）
     * 这样对方仍然可以看到聊天记录，发送限制也不会重置
     */
    @Transactional
    public int deleteAllUserThreads(Long userId) {
        // 获取所有会话（包括已删除的，因为我们需要标记它们）
        List<DirectMessageThread> allThreads = threadRepository.findAll().stream()
                .filter(t -> t.getUserAId().equals(userId) || t.getUserBId().equals(userId))
                .filter(t -> {
                    // 只处理未删除的会话
                    if (t.getUserAId().equals(userId)) {
                        return !t.getDeletedByUserA();
                    } else {
                        return !t.getDeletedByUserB();
                    }
                })
                .collect(java.util.stream.Collectors.toList());
        
        // 软删除：标记为已删除，不实际删除数据库记录
        int count = 0;
        for (DirectMessageThread thread : allThreads) {
            if (thread.getUserAId().equals(userId)) {
                thread.setDeletedByUserA(true);
            } else {
                thread.setDeletedByUserB(true);
            }
            threadRepository.save(thread);
            count++;
        }
        
        log.info("用户 {} 软删除 {} 个会话，对方仍可见，发送限制不重置", userId, count);
        return count;
    }
    
    /**
     * 获取或创建会话
     */
    private DirectMessageThread getOrCreateThread(Long userId1, Long userId2) {
        return threadRepository.findByUserPair(userId1, userId2)
                .orElseGet(() -> {
                    DirectMessageThread thread = new DirectMessageThread();
                    thread.setUserAId(Math.min(userId1, userId2));
                    thread.setUserBId(Math.max(userId1, userId2));
                    return threadRepository.save(thread);
                });
    }
    
    /**
     * 检查是否关注
     */
    private boolean isFollowing(Long followerId, Long followingId) {
        User follower = userRepository.findById(followerId).orElse(null);
        User following = userRepository.findById(followingId).orElse(null);
        if (follower == null || following == null) return false;
        return followRepository.existsByFollowerAndFollowing(follower, following);
    }
    
    /**
     * 转换为DTO
     */
    private DirectMessageDTO convertToDTO(DirectMessage message) {
        User sender = userRepository.findById(message.getSenderId()).orElse(null);
        if (sender == null) return null;
        
        DirectMessageDTO dto = new DirectMessageDTO();
        dto.setId(message.getId());
        dto.setThreadId(message.getThreadId());
        dto.setSenderId(message.getSenderId());
        dto.setSender(new DirectMessageDTO.UserInfo(sender.getId(), sender.getNickname(), sender.getAvatar()));
        dto.setReceiverId(message.getReceiverId());
        dto.setContentType(message.getContentType());
        dto.setContent(message.getContent());
        dto.setIsRead(message.getIsRead());
        dto.setCreatedAt(message.getCreatedAt());
        dto.setClientMsgId(message.getClientMsgId());
        
        return dto;
    }
    
    /**
     * 撤回消息
     */
    @Transactional
    public void recallMessage(Long userId, Long messageId) {
        DirectMessage message = directMessageRepository.findById(messageId)
                .orElseThrow(() -> new RuntimeException("消息不存在"));
        
        // 确保用户是消息的发送者
        if (!message.getSenderId().equals(userId)) {
            throw new RuntimeException("只能撤回自己发送的消息");
        }
        
        // 如果是图片/音频消息，删除物理文件
        try {
            if (message.getContent() != null && message.getContent().startsWith("/files/")) {
                String projectRoot = System.getProperty("user.dir");
                java.nio.file.Path targetPath = java.nio.file.Paths.get(projectRoot + message.getContent())
                        .toAbsolutePath().normalize();
                java.nio.file.Files.deleteIfExists(targetPath);
            }
        } catch (Exception e) {
            log.warn("撤回消息时删除文件失败: {}", e.getMessage());
        }
        
        // 更新消息内容为撤回提示
        message.setContentType(DirectMessage.ContentType.TEXT);
        message.setContent("[撤回了一条消息]");
        
        directMessageRepository.save(message);
    }
}
