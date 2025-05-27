package com.health.service;

import com.health.entity.HealthData;
import com.health.entity.User;
import com.health.exception.BusinessException;
import com.health.repository.HealthRepository;
import com.health.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author: 黄日盛
 * @ClassName: HealthService
 * @Description:
 * @Date: 2025-03-19 08:36
 * @Version: 1.0
 */
@Service
public class HealthService {
    @Autowired
    private HealthRepository healthRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Transactional
    public HealthData saveData(HealthData data) {
        // 验证用户存在
        User user = userRepository.findById(data.getUser().getId())
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 设置记录日期
        if (data.getDate() == null) {
            data.setDate(LocalDate.now());
        }
        
        // 保存健康数据
        return healthRepository.save(data);
    }

    public List<HealthData> getUserHealthData(Long userId, LocalDate startDate, LocalDate endDate) {
        return healthRepository.findByUserIdAndDateBetween(userId, startDate, endDate);
    }

    public Map<String, Object> generateReport(Long userId) {
        // 获取最近一周的数据
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(7);
        List<HealthData> weekData = getUserHealthData(userId, startDate, endDate);
        
        // 计算统计数据
        Map<String, Object> report = new HashMap<>();
        
        // 计算平均步数
        double avgSteps = weekData.stream()
                .mapToInt(HealthData::getSteps)
                .average()
                .orElse(0.0);
        
        // 计算平均睡眠时间
        double avgSleep = weekData.stream()
                .mapToDouble(HealthData::getSleepTime)
                .average()
                .orElse(0.0);
        
        // 生成建议
        String suggestion = generateHealthSuggestion(avgSteps, avgSleep);
        
        // 组装报告数据
        report.put("avgSteps", avgSteps);
        report.put("avgSleep", avgSleep);
        report.put("suggestion", suggestion);
        report.put("dailyData", weekData);
        
        return report;
    }

    private String generateHealthSuggestion(double avgSteps, double avgSleep) {
        StringBuilder suggestion = new StringBuilder();
        
        // 步数建议
        if (avgSteps < 6000) {
            suggestion.append("您的日均步数偏低，建议增加运动量，每天至少走8000步。");
        } else if (avgSteps > 10000) {
            suggestion.append("您的运动量很好，请继续保持！");
        }
        
        // 睡眠建议
        if (avgSleep < 7) {
            suggestion.append("您的睡眠时间不足，建议保证每天7-8小时的睡眠时间。");
        } else if (avgSleep > 9) {
            suggestion.append("您的睡眠时间偏多，建议控制在7-8小时为宜。");
        }
        
        return suggestion.toString();
    }
}