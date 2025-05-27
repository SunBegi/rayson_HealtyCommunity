package com.health.repository;

import org.springframework.data.jpa.repository.JpaRepository;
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
} 