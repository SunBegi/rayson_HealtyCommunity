package com.health.repository;

import com.health.entity.HealthData;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: HealthRepository
 * @Description: 健康数据访问层
 * @Date: 2025-03-18 19:20
 * @Version: 1.0
 */
public interface
HealthRepository extends JpaRepository<HealthData, Long> {

    List<HealthData> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
}