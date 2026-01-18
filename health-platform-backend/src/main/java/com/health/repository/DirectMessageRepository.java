package com.health.repository;

import com.health.entity.DirectMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DirectMessageRepository extends JpaRepository<DirectMessage, Long> {
    
    /**
     * 获取会话的消息历史（分页）
     */
    @Query("SELECT dm FROM DirectMessage dm WHERE dm.threadId = :threadId " +
           "AND dm.createdAt >= :sevenDaysAgo ORDER BY dm.createdAt DESC")
    Page<DirectMessage> findByThreadIdAndCreatedAtAfterOrderByCreatedAtDesc(
            @Param("threadId") Long threadId, 
            @Param("sevenDaysAgo") LocalDateTime sevenDaysAgo, 
            Pageable pageable);
    
    /**
     * 获取两个用户之间的消息历史（分页）
     */
    @Query("SELECT dm FROM DirectMessage dm WHERE " +
           "((dm.senderId = :userId1 AND dm.receiverId = :userId2) OR " +
           "(dm.senderId = :userId2 AND dm.receiverId = :userId1)) " +
           "AND dm.createdAt >= :sevenDaysAgo ORDER BY dm.createdAt DESC")
    Page<DirectMessage> findByUserPairAndCreatedAtAfterOrderByCreatedAtDesc(
            @Param("userId1") Long userId1, 
            @Param("userId2") Long userId2, 
            @Param("sevenDaysAgo") LocalDateTime sevenDaysAgo, 
            Pageable pageable);
    
    /**
     * 获取两个用户之间的消息历史（游标分页）
     */
    @Query("SELECT dm FROM DirectMessage dm WHERE " +
           "((dm.senderId = :userId1 AND dm.receiverId = :userId2) OR " +
           "(dm.senderId = :userId2 AND dm.receiverId = :userId1)) " +
           "AND dm.createdAt >= :sevenDaysAgo " +
           "AND dm.createdAt < :beforeTime ORDER BY dm.createdAt DESC")
    List<DirectMessage> findByUserPairAndCreatedAtAfterAndCreatedAtBeforeOrderByCreatedAtDesc(
            @Param("userId1") Long userId1, 
            @Param("userId2") Long userId2, 
            @Param("sevenDaysAgo") LocalDateTime sevenDaysAgo,
            @Param("beforeTime") LocalDateTime beforeTime,
            Pageable pageable);
    
    /**
     * 标记与指定用户的所有消息为已读
     */
    @Modifying
    @Query("UPDATE DirectMessage dm SET dm.isRead = true WHERE dm.receiverId = :receiverId " +
           "AND dm.senderId = :senderId AND dm.isRead = false")
    int markAsReadByUserPair(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);

    /**
     * 将接收者的所有未读消息标记为已读
     */
    @Modifying
    @Query("UPDATE DirectMessage dm SET dm.isRead = true WHERE dm.receiverId = :receiverId AND dm.isRead = false")
    int markAllAsReadByReceiver(@Param("receiverId") Long receiverId);
    
    /**
     * 获取用户与指定用户的未读消息数量
     */
    @Query("SELECT COUNT(dm) FROM DirectMessage dm WHERE dm.receiverId = :receiverId " +
           "AND dm.senderId = :senderId AND dm.isRead = false")
    int countUnreadByUserPair(@Param("receiverId") Long receiverId, @Param("senderId") Long senderId);
    
    /**
     * 获取用户所有未读消息数量（按发送者分组）
     */
    @Query("SELECT dm.senderId, COUNT(dm) FROM DirectMessage dm WHERE dm.receiverId = :receiverId " +
           "AND dm.isRead = false GROUP BY dm.senderId")
    List<Object[]> countUnreadByReceiverGroupBySender(@Param("receiverId") Long receiverId);
    
    /**
     * 删除7天前的消息
     */
    @Modifying
    @Query("DELETE FROM DirectMessage dm WHERE dm.createdAt < :sevenDaysAgo")
    int deleteByCreatedAtBefore(@Param("sevenDaysAgo") LocalDateTime sevenDaysAgo);
    
    /**
     * 根据客户端消息ID查找消息（用于去重）
     */
    Optional<DirectMessage> findByClientMsgId(String clientMsgId);
    
    /**
     * 根据threadId查找所有消息
     */
    List<DirectMessage> findByThreadId(Long threadId);
    
    /**
     * 统计已发送给指定用户的消息总数
     */
    @Query("SELECT COUNT(dm) FROM DirectMessage dm WHERE dm.senderId = :senderId AND dm.receiverId = :receiverId")
    long countBySenderIdAndReceiverId(@Param("senderId") Long senderId, @Param("receiverId") Long receiverId);
    
    /**
     * 检查对方是否已回复（是否存在对方发给我的消息）
     */
    @Query("SELECT COUNT(dm) > 0 FROM DirectMessage dm WHERE dm.senderId = :senderId AND dm.receiverId = :receiverId")
    boolean existsBySenderIdAndReceiverId(@Param("senderId") Long senderId, @Param("receiverId") Long receiverId);
    
    /**
     * 统计对方接收到的消息总数（用于判断发送限制，即使清空聊天记录也不影响）
     */
    @Query("SELECT COUNT(dm) FROM DirectMessage dm WHERE dm.senderId = :senderId AND dm.receiverId = :receiverId")
    long countReceivedMessagesByReceiver(@Param("senderId") Long senderId, @Param("receiverId") Long receiverId);
}
