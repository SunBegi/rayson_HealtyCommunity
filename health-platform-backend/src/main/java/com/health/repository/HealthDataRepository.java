package com.health.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.health.entity.HealthData;
import com.health.entity.User;

@Repository
public interface HealthDataRepository extends JpaRepository<HealthData, Long> {
    List<HealthData> findByUserAndDateBetween(User user, LocalDate startDate, LocalDate endDate);
    
    Optional<HealthData> findByUserAndDate(User user, LocalDate date);
    
    // 根据用户ID查找健康数据（分页）
    org.springframework.data.domain.Page<HealthData> findByUserId(Long userId, org.springframework.data.domain.Pageable pageable);
    
    // 根据用户ID统计健康记录数量
    long countByUserId(Long userId);
    
    // 根据用户ID查找最新的健康记录
    Optional<HealthData> findTopByUserIdOrderByDateDesc(Long userId);
    
    // 删除指定日期之前的健康记录
    @Modifying
    @Query("DELETE FROM HealthData hd WHERE hd.date < :cutoffDate")
    int deleteByDateBefore(@Param("cutoffDate") LocalDate cutoffDate);
} 