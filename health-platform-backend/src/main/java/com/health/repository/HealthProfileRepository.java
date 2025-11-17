package com.health.repository;

import com.health.entity.HealthProfile;
import com.health.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @Author: 黄日盛
 * @ClassName: HealthProfileRepository
 * @Description: 健康档案数据访问层
 * @Date: 2025-01-15
 * @Version: 1.0
 */
@Repository
public interface HealthProfileRepository extends JpaRepository<HealthProfile, Long> {
    
    /**
     * 根据用户ID查找健康档案
     */
    Optional<HealthProfile> findByUserId(Long userId);
    
    /**
     * 根据用户查找健康档案
     */
    Optional<HealthProfile> findByUser(User user);
    
    /**
     * 检查用户是否有健康档案
     */
    boolean existsByUserId(Long userId);
    
    /**
     * 根据健康目标统计用户数量
     */
    @Query("SELECT COUNT(hp) FROM HealthProfile hp WHERE hp.healthGoal = :healthGoal")
    long countByHealthGoal(@Param("healthGoal") HealthProfile.HealthGoal healthGoal);
    
    /**
     * 根据活动水平统计用户数量
     */
    @Query("SELECT COUNT(hp) FROM HealthProfile hp WHERE hp.activityLevel = :activityLevel")
    long countByActivityLevel(@Param("activityLevel") HealthProfile.ActivityLevel activityLevel);
}
