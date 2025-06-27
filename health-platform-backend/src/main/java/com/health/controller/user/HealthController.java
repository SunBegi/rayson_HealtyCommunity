package com.health.controller.user;

import com.health.entity.HealthData;
import com.health.service.HealthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * @Author: 黄日盛
 * @ClassName: HealthController
 * @Description: 健康数据管理控制器，处理健康数据的上传和查询
 * @Date: 2025-03-18 19:10
 * @Version: 1.0
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {
    @Autowired
    private HealthService healthService;

    /**
     * 上传健康数据
     * @param data 健康数据，包含步数、睡眠时间等信息
     * @return 保存成功的健康数据记录
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadData(@RequestBody HealthData data) {
        HealthData savedData = healthService.saveData(data);
        return ResponseEntity.ok(Map.of("message", "数据上传成功", "data", savedData));
    }

    /**
     * 获取指定日期范围的健康数据
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 该日期范围内的健康数据列表
     */
    @GetMapping("/data")
    public ResponseEntity<?> getHealthData(
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<HealthData> data = healthService.getUserHealthData(userId, startDate, endDate);
        return ResponseEntity.ok(data);
    }

    /**
     * 获取用户的每周健康报告
     * @param userId 用户ID
     * @return 包含健康数据统计和建议的报告
     */
    @GetMapping("/report")
    public ResponseEntity<?> getWeeklyReport(@RequestParam Long userId) {
        return ResponseEntity.ok(healthService.generateReport(userId));
    }
}