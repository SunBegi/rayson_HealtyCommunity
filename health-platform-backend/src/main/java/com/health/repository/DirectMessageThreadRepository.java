package com.health.repository;

import com.health.entity.DirectMessageThread;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DirectMessageThreadRepository extends JpaRepository<DirectMessageThread, Long> {
    
    /**
     * 查找两个用户之间的会话
     */
    @Query("SELECT t FROM DirectMessageThread t WHERE " +
           "(t.userAId = :userId1 AND t.userBId = :userId2) OR " +
           "(t.userAId = :userId2 AND t.userBId = :userId1)")
    Optional<DirectMessageThread> findByUserPair(@Param("userId1") Long userId1, @Param("userId2") Long userId2);
    
    /**
     * 获取用户的所有会话，按最后消息时间排序（排除用户已删除的会话）
     */
    @Query("SELECT t FROM DirectMessageThread t WHERE " +
           "((t.userAId = :userId AND t.deletedByUserA = false) OR " +
           "(t.userBId = :userId AND t.deletedByUserB = false)) " +
           "ORDER BY t.lastMessageAt DESC")
    List<DirectMessageThread> findByUserIdOrderByLastMessageAtDesc(@Param("userId") Long userId);
    
    /**
     * 获取用户最近7天有消息的会话（排除用户已删除的会话）
     */
    @Query("SELECT t FROM DirectMessageThread t WHERE " +
           "((t.userAId = :userId AND t.deletedByUserA = false) OR " +
           "(t.userBId = :userId AND t.deletedByUserB = false)) " +
           "AND t.lastMessageAt >= :sevenDaysAgo ORDER BY t.lastMessageAt DESC")
    List<DirectMessageThread> findRecentThreadsByUserId(@Param("userId") Long userId, @Param("sevenDaysAgo") java.time.LocalDateTime sevenDaysAgo);
}

