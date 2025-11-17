package com.health.repository;

import com.health.entity.HealthDataExtended;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 扩展健康数据Repository
 */
@Repository
public interface HealthDataExtendedRepository extends JpaRepository<HealthDataExtended, Long> {
    
    /**
     * 根据健康数据ID查找扩展数据
     */
    Optional<HealthDataExtended> findByHealthDataId(Long healthDataId);
    
    /**
     * 根据用户ID和日期范围查找扩展数据
     */
    @Query("SELECT hde FROM HealthDataExtended hde " +
           "JOIN hde.healthData hd " +
           "WHERE hd.user.id = :userId " +
           "AND hd.date BETWEEN :startDate AND :endDate " +
           "ORDER BY hd.date DESC")
    List<HealthDataExtended> findByUserIdAndDateRange(@Param("userId") Long userId, 
                                                      @Param("startDate") LocalDate startDate, 
                                                      @Param("endDate") LocalDate endDate);
    
    /**
     * 删除指定日期之前的扩展健康数据
     */
    @Modifying
    @Query("DELETE FROM HealthDataExtended hde " +
           "WHERE hde.healthData.date < :cutoffDate")
    int deleteByDateBefore(@Param("cutoffDate") LocalDate cutoffDate);
}