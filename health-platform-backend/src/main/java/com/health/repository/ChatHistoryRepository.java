package com.health.repository;

import com.health.entity.ChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 聊天历史记录Repository
 */
@Repository
public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {
    
    /**
     * 根据用户ID和日期查询历史记录（按时间倒序）
     */
    @Query("SELECT ch FROM ChatHistory ch WHERE ch.userId = :userId AND ch.chatDate = :chatDate ORDER BY ch.createdAt DESC")
    List<ChatHistory> findByUserIdAndChatDateOrderByCreatedAtDesc(
        @Param("userId") Long userId, 
        @Param("chatDate") LocalDate chatDate
    );
    
    /**
     * 根据用户ID查询最近的历史记录（按时间倒序）
     */
    @Query("SELECT ch FROM ChatHistory ch WHERE ch.userId = :userId ORDER BY ch.createdAt DESC")
    List<ChatHistory> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);
    
    /**
     * 根据用户ID查询最近N条历史记录
     */
    @Query("SELECT ch FROM ChatHistory ch WHERE ch.userId = :userId ORDER BY ch.createdAt DESC")
    List<ChatHistory> findTopByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);
    
    /**
     * 删除7天前的历史记录
     */
    @Modifying
    @Query("DELETE FROM ChatHistory ch WHERE ch.createdAt < :cutoffDate")
    int deleteByCreatedAtBefore(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    /**
     * 根据用户ID和日期范围查询
     */
    @Query("SELECT ch FROM ChatHistory ch WHERE ch.userId = :userId AND ch.chatDate >= :startDate AND ch.chatDate <= :endDate ORDER BY ch.createdAt DESC")
    List<ChatHistory> findByUserIdAndChatDateBetween(
        @Param("userId") Long userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    /**
     * 根据会话ID查询会话中的所有消息（按顺序）
     */
    @Query("SELECT ch FROM ChatHistory ch WHERE ch.sessionId = :sessionId ORDER BY ch.messageOrder ASC, ch.createdAt ASC")
    List<ChatHistory> findBySessionIdOrderByMessageOrder(@Param("sessionId") String sessionId);
    
    /**
     * 根据用户ID查询所有会话的第一条消息（用于获取会话列表）
     * 注意：不使用DISTINCT，而是查询所有messageOrder=0的记录，在Service层去重
     */
    @Query("SELECT ch FROM ChatHistory ch WHERE ch.userId = :userId AND ch.messageOrder = 0 ORDER BY ch.createdAt DESC")
    List<ChatHistory> findFirstMessagesByUserId(@Param("userId") Long userId);
    
    /**
     * 根据会话ID获取会话的第一条消息（用于显示在历史记录列表中）
     */
    @Query("SELECT ch FROM ChatHistory ch WHERE ch.sessionId = :sessionId AND ch.messageOrder = 0")
    ChatHistory findFirstMessageBySessionId(@Param("sessionId") String sessionId);
    
    /**
     * 根据用户ID和会话ID查询会话中的所有消息
     */
    @Query("SELECT ch FROM ChatHistory ch WHERE ch.userId = :userId AND ch.sessionId = :sessionId ORDER BY ch.messageOrder ASC, ch.createdAt ASC")
    List<ChatHistory> findByUserIdAndSessionIdOrderByMessageOrder(
        @Param("userId") Long userId,
        @Param("sessionId") String sessionId
    );
}

