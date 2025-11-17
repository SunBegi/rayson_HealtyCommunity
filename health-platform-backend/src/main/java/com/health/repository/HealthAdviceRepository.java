package com.health.repository;

import com.health.entity.HealthAdvice;
import com.health.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * @Author: 黄日盛
 * @ClassName: HealthAdviceRepository
 * @Description: 健康建议数据访问层
 * @Date: 2025-01-15
 * @Version: 1.0
 */
@Repository
public interface HealthAdviceRepository extends JpaRepository<HealthAdvice, Long> {
    
    /**
     * 根据用户ID查找健康建议
     */
    List<HealthAdvice> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * 根据用户查找健康建议
     */
    List<HealthAdvice> findByUserOrderByCreatedAtDesc(User user);
    
    /**
     * 根据用户ID和建议类型查找健康建议
     */
    List<HealthAdvice> findByUserIdAndAdviceTypeOrderByCreatedAtDesc(Long userId, HealthAdvice.AdviceType adviceType);
    
    /**
     * 根据用户ID查找未读的健康建议
     */
    List<HealthAdvice> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);
    
    /**
     * 根据用户ID查找未执行的健康建议
     */
    List<HealthAdvice> findByUserIdAndIsExecutedFalseOrderByCreatedAtDesc(Long userId);
    
    /**
     * 根据用户ID和优先级查找健康建议
     */
    @Query("SELECT ha FROM HealthAdvice ha WHERE ha.user.id = :userId AND ha.priority >= :minPriority ORDER BY ha.priority DESC, ha.createdAt DESC")
    List<HealthAdvice> findByUserIdAndPriorityGreaterThanEqual(@Param("userId") Long userId, @Param("minPriority") Integer minPriority);
    
    /**
     * 根据用户ID查找有效的健康建议（未过期）
     */
    @Query("SELECT ha FROM HealthAdvice ha WHERE ha.user.id = :userId AND (ha.expiresAt IS NULL OR ha.expiresAt > :currentTime) ORDER BY ha.priority DESC, ha.createdAt DESC")
    List<HealthAdvice> findValidAdviceByUserId(@Param("userId") Long userId, @Param("currentTime") LocalDateTime currentTime);
    
    /**
     * 根据建议来源统计数量
     */
    @Query("SELECT COUNT(ha) FROM HealthAdvice ha WHERE ha.source = :source")
    long countBySource(@Param("source") HealthAdvice.AdviceSource source);
    
    /**
     * 根据建议类型统计数量
     */
    @Query("SELECT COUNT(ha) FROM HealthAdvice ha WHERE ha.adviceType = :adviceType")
    long countByAdviceType(@Param("adviceType") HealthAdvice.AdviceType adviceType);
    
    /**
     * 根据用户ID删除所有健康建议
     */
    void deleteByUserId(Long userId);
}
