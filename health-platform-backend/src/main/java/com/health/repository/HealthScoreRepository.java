package com.health.repository;

import com.health.entity.HealthScore;
import com.health.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * @Author: 黄日盛
 * @ClassName: HealthScoreRepository
 * @Description: 健康评分数据访问层
 * @Date: 2025-01-15
 * @Version: 1.0
 */
@Repository
public interface HealthScoreRepository extends JpaRepository<HealthScore, Long> {
    
    /**
     * 根据用户ID查找最新的健康评分
     */
    @Query("SELECT hs FROM HealthScore hs WHERE hs.user.id = :userId ORDER BY hs.assessmentDate DESC LIMIT 1")
    Optional<HealthScore> findLatestByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户查找最新的健康评分
     */
    @Query("SELECT hs FROM HealthScore hs WHERE hs.user = :user ORDER BY hs.assessmentDate DESC")
    Optional<HealthScore> findLatestByUser(@Param("user") User user);
    
    /**
     * 根据用户ID查找指定时间范围内的健康评分
     */
    @Query("SELECT hs FROM HealthScore hs WHERE hs.user.id = :userId AND hs.assessmentDate BETWEEN :startDate AND :endDate ORDER BY hs.assessmentDate DESC")
    List<HealthScore> findByUserIdAndDateRange(@Param("userId") Long userId, 
                                               @Param("startDate") LocalDateTime startDate, 
                                               @Param("endDate") LocalDateTime endDate);
    
    /**
     * 根据健康等级统计用户数量
     */
    @Query("SELECT COUNT(hs) FROM HealthScore hs WHERE hs.healthLevel = :healthLevel")
    long countByHealthLevel(@Param("healthLevel") HealthScore.HealthLevel healthLevel);
    
    /**
     * 查找指定分数以上的健康评分
     */
    @Query("SELECT hs FROM HealthScore hs WHERE hs.overallScore >= :minScore ORDER BY hs.overallScore DESC")
    List<HealthScore> findByOverallScoreGreaterThanEqual(@Param("minScore") Integer minScore);
    
    /**
     * 根据用户ID查找所有健康评分记录
     */
    @Query("SELECT hs FROM HealthScore hs WHERE hs.user.id = :userId ORDER BY hs.assessmentDate DESC")
    List<HealthScore> findAllByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID删除所有健康评分记录
     */
    void deleteByUserId(Long userId);
    
    
    /**
     * 计算平均健康评分
     */
    @Query("SELECT AVG(hs.overallScore) FROM HealthScore hs")
    Optional<Double> findAverageOverallScore();
    
    /**
     * 删除指定日期之前的过期健康评分记录（保留每个用户最新的评分）
     */
    @Modifying
    @Query("DELETE FROM HealthScore hs WHERE hs.assessmentDate < :cutoffDate " +
           "AND hs.id NOT IN (" +
           "SELECT MAX(hs2.id) FROM HealthScore hs2 " +
           "WHERE hs2.user = hs.user " +
           "GROUP BY hs2.user)")
    int deleteOldScores(@Param("cutoffDate") LocalDate cutoffDate);
}
