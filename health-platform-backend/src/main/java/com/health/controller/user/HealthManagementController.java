package com.health.controller.user;

import com.health.common.Result;
import com.health.dto.HealthProfileDTO;
import com.health.dto.HealthScoreDTO;
import com.health.dto.HealthDataExtendedDTO;
import com.health.entity.User;
import com.health.repository.UserRepository;
import com.health.service.HealthManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: HealthManagementController
 * @Description: 健康管理控制器
 * @Date: 2025-01-15
 * @Version: 1.0
 */
@RestController
@RequestMapping("/api/health-management")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "健康管理", description = "用户健康管理相关接口")
public class HealthManagementController {
    
    private final HealthManagementService healthManagementService;
    private final UserRepository userRepository;
    
    /**
     * 获取用户健康档案
     */
    @Operation(summary = "获取用户健康档案", description = "获取或创建用户的健康档案信息")
    @GetMapping("/profile")
    public ResponseEntity<Result<HealthProfileDTO>> getHealthProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getCurrentUserId(userDetails);
            HealthProfileDTO profile = healthManagementService.getOrCreateHealthProfile(userId);
            return ResponseEntity.ok(Result.success(profile));
        } catch (Exception e) {
            log.error("获取健康档案失败", e);
            return ResponseEntity.ok(Result.error("获取健康档案失败: " + e.getMessage()));
        }
    }
    
    /**
     * 更新用户健康档案
     */
    @Operation(summary = "更新用户健康档案", description = "更新用户的健康档案信息")
    @PutMapping("/profile")
    public ResponseEntity<Result<HealthProfileDTO>> updateHealthProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody HealthProfileDTO profileDTO) {
        try {
            Long userId = getCurrentUserId(userDetails);
            HealthProfileDTO updatedProfile = healthManagementService.updateHealthProfile(userId, profileDTO);
            return ResponseEntity.ok(Result.success(updatedProfile));
        } catch (Exception e) {
            log.error("更新健康档案失败", e);
            return ResponseEntity.ok(Result.error("更新健康档案失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取用户健康评分
     */
    @Operation(summary = "获取用户健康评分", description = "获取用户最新的健康评分")
    @GetMapping("/score")
    public ResponseEntity<Result<HealthScoreDTO>> getHealthScore(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getCurrentUserId(userDetails);
            HealthScoreDTO score = healthManagementService.getLatestHealthScore(userId);
            return ResponseEntity.ok(Result.success(score));
        } catch (Exception e) {
            log.error("获取健康评分失败", e);
            return ResponseEntity.ok(Result.error("获取健康评分失败: " + e.getMessage()));
        }
    }
    
    /**
     * 计算健康评分
     */
    @Operation(summary = "计算健康评分", description = "基于最新数据重新计算健康评分")
    @PostMapping("/score/calculate")
    public ResponseEntity<Result<HealthScoreDTO>> calculateHealthScore(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getCurrentUserId(userDetails);
            HealthScoreDTO score = healthManagementService.calculateAndSaveHealthScore(userId);
            return ResponseEntity.ok(Result.success(score));
        } catch (Exception e) {
            log.error("计算健康评分失败", e);
            return ResponseEntity.ok(Result.error("计算健康评分失败: " + e.getMessage()));
        }
    }

    /**
     * 保存前端计算的健康评分
     */
    @Operation(summary = "保存健康评分", description = "保存前端计算的健康评分到数据库")
    @PostMapping("/score/save")
    public ResponseEntity<Result<HealthScoreDTO>> saveHealthScore(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody HealthScoreDTO scoreDTO) {
        try {
            Long userId = getCurrentUserId(userDetails);
            HealthScoreDTO savedScore = healthManagementService.saveHealthScore(userId, scoreDTO);
            return ResponseEntity.ok(Result.success(savedScore, "健康评分保存成功"));
        } catch (Exception e) {
            log.error("保存健康评分失败", e);
            return ResponseEntity.ok(Result.error("保存健康评分失败: " + e.getMessage()));
        }
    }
    
    /**
     * 保存扩展健康数据
     */
    @Operation(summary = "保存扩展健康数据", description = "保存用户的扩展健康数据")
    @PostMapping("/data/extended")
    public ResponseEntity<Result<HealthDataExtendedDTO>> saveExtendedHealthData(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody HealthDataExtendedDTO dataDTO) {
        try {
            Long userId = getCurrentUserId(userDetails);
            HealthDataExtendedDTO savedData = healthManagementService.saveExtendedHealthData(userId, dataDTO);
            return ResponseEntity.ok(Result.success(savedData));
        } catch (Exception e) {
            log.error("保存扩展健康数据失败", e);
            return ResponseEntity.ok(Result.error("保存扩展健康数据失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取健康数据趋势
     */
    @Operation(summary = "获取健康数据趋势", description = "获取用户指定天数内的健康数据趋势")
    @GetMapping("/data/trend")
    public ResponseEntity<Result<List<HealthDataExtendedDTO>>> getHealthDataTrend(
            @AuthenticationPrincipal UserDetails userDetails,
            @Parameter(description = "天数", example = "30") @RequestParam(defaultValue = "30") int days) {
        try {
            Long userId = getCurrentUserId(userDetails);
            List<HealthDataExtendedDTO> trendData = healthManagementService.getHealthDataTrend(userId, days);
            return ResponseEntity.ok(Result.success(trendData));
        } catch (Exception e) {
            log.error("获取健康数据趋势失败", e);
            return ResponseEntity.ok(Result.error("获取健康数据趋势失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取健康概览
     */
    @Operation(summary = "获取健康概览", description = "获取用户健康档案、评分和趋势的综合概览")
    @GetMapping("/overview")
    public ResponseEntity<Result<Object>> getHealthOverview(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getCurrentUserId(userDetails);
            
            // 获取健康档案
            HealthProfileDTO profile = healthManagementService.getOrCreateHealthProfile(userId);
            
            // 获取健康评分
            HealthScoreDTO score = healthManagementService.getLatestHealthScore(userId);
            
            // 获取最近7天的健康数据趋势
            List<HealthDataExtendedDTO> trendData = healthManagementService.getHealthDataTrend(userId, 7);
            
            // 构建概览数据
            HealthOverviewDTO overview = new HealthOverviewDTO();
            overview.setProfile(profile);
            overview.setScore(score);
            overview.setTrendData(trendData);
            
            return ResponseEntity.ok(Result.success(overview));
        } catch (Exception e) {
            log.error("获取健康概览失败", e);
            return ResponseEntity.ok(Result.error("获取健康概览失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId(UserDetails userDetails) {
        if (userDetails == null) {
            throw new RuntimeException("用户未登录");
        }
        // 根据用户名（手机号）查找用户ID
        String phone = userDetails.getUsername();
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return user.getId();
    }
    
    /**
     * 健康概览DTO
     */
    public static class HealthOverviewDTO {
        private HealthProfileDTO profile;
        private HealthScoreDTO score;
        private List<HealthDataExtendedDTO> trendData;
        
        // Getters and Setters
        public HealthProfileDTO getProfile() { return profile; }
        public void setProfile(HealthProfileDTO profile) { this.profile = profile; }
        
        public HealthScoreDTO getScore() { return score; }
        public void setScore(HealthScoreDTO score) { this.score = score; }
        
        public List<HealthDataExtendedDTO> getTrendData() { return trendData; }
        public void setTrendData(List<HealthDataExtendedDTO> trendData) { this.trendData = trendData; }
    }
}
