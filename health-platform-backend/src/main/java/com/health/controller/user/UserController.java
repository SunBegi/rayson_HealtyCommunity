package com.health.controller.user;

import com.health.common.Result;
import com.health.entity.User;
import com.health.repository.UserRepository;
import com.health.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户个人中心控制器
 * 提供用户个人资料管理功能
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "用户个人中心", description = "用户个人资料管理相关接口")
public class UserController {
    
    private final UserRepository userRepository;
    private final EmailService emailService;
    
    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取用户信息", description = "获取当前登录用户的基本信息")
    @GetMapping("/profile")
    public ResponseEntity<Result<Map<String, Object>>> getUserProfile(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getCurrentUserId(userDetails);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("nickname", user.getNickname());
            userInfo.put("avatar", user.getAvatar());
            userInfo.put("phone", user.getPhone());
            userInfo.put("email", user.getEmail());
            userInfo.put("gender", user.getGender());
            userInfo.put("age", user.getAge());
            userInfo.put("height", user.getHeight());
            userInfo.put("weight", user.getWeight());
            userInfo.put("bmi", user.getBmi());
            userInfo.put("followerCount", user.getFollowerCount());
            userInfo.put("followingCount", user.getFollowingCount());
            userInfo.put("createdAt", user.getCreatedAt());
            
            return ResponseEntity.ok(Result.success(userInfo));
        } catch (Exception e) {
            log.error("获取用户信息失败", e);
            return ResponseEntity.ok(Result.error("获取用户信息失败: " + e.getMessage()));
        }
    }
    
    /**
     * 更新用户基本信息
     */
    @Operation(summary = "更新用户信息", description = "更新用户的基本信息（昵称、性别、年龄、身高、体重等）")
    @PutMapping("/profile")
    public ResponseEntity<Result<Map<String, Object>>> updateUserProfile(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody Map<String, Object> profileData) {
        try {
            Long userId = getCurrentUserId(userDetails);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            // 更新基本信息
            if (profileData.containsKey("nickname")) {
                user.setNickname((String) profileData.get("nickname"));
            }
            if (profileData.containsKey("avatar")) {
                user.setAvatar((String) profileData.get("avatar"));
            }
            if (profileData.containsKey("gender")) {
                user.setGender(User.Gender.valueOf((String) profileData.get("gender")));
            }
            if (profileData.containsKey("age")) {
                user.setAge((Integer) profileData.get("age"));
            }
            if (profileData.containsKey("height")) {
                user.setHeight(new java.math.BigDecimal(profileData.get("height").toString()));
            }
            if (profileData.containsKey("weight")) {
                user.setWeight(new java.math.BigDecimal(profileData.get("weight").toString()));
            }
            if (profileData.containsKey("bmi")) {
                user.setBmi(new java.math.BigDecimal(profileData.get("bmi").toString()));
            }
            
            User savedUser = userRepository.save(user);
            
            // 返回更新后的用户信息
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", savedUser.getId());
            userInfo.put("nickname", savedUser.getNickname());
            userInfo.put("avatar", savedUser.getAvatar());
            userInfo.put("phone", savedUser.getPhone());
            userInfo.put("gender", savedUser.getGender());
            userInfo.put("age", savedUser.getAge());
            userInfo.put("height", savedUser.getHeight());
            userInfo.put("weight", savedUser.getWeight());
            userInfo.put("bmi", savedUser.getBmi());
            userInfo.put("followerCount", savedUser.getFollowerCount());
            userInfo.put("followingCount", savedUser.getFollowingCount());
            userInfo.put("createdAt", savedUser.getCreatedAt());
            
            return ResponseEntity.ok(Result.success(userInfo));
        } catch (Exception e) {
            log.error("更新用户信息失败", e);
            return ResponseEntity.ok(Result.error("更新用户信息失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取用户统计信息
     */
    @Operation(summary = "获取用户统计", description = "获取用户的统计信息（文章数、粉丝数、关注数等）")
    @GetMapping("/statistics")
    public ResponseEntity<Result<Map<String, Object>>> getUserStatistics(
            @AuthenticationPrincipal UserDetails userDetails) {
        try {
            Long userId = getCurrentUserId(userDetails);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            // 计算文章数量
            int articleCount = user.getArticles() != null ? user.getArticles().size() : 0;
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("userId", userId);
            statistics.put("nickname", user.getNickname());
            statistics.put("articleCount", articleCount);
            statistics.put("followerCount", user.getFollowerCount() != null ? user.getFollowerCount() : 0);
            statistics.put("followingCount", user.getFollowingCount() != null ? user.getFollowingCount() : 0);
            
            return ResponseEntity.ok(Result.success(statistics));
        } catch (Exception e) {
            log.error("获取用户统计信息失败", e);
            return ResponseEntity.ok(Result.error("获取用户统计信息失败: " + e.getMessage()));
        }
    }
    
    /**
     * 根据用户ID获取用户信息
     */
    @Operation(summary = "根据ID获取用户信息", description = "根据用户ID获取用户的基本信息")
    @GetMapping("/{userId}")
    public ResponseEntity<Result<Map<String, Object>>> getUserById(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("nickname", user.getNickname());
            userInfo.put("avatar", user.getAvatar());
            userInfo.put("phone", user.getPhone());
            userInfo.put("gender", user.getGender());
            userInfo.put("age", user.getAge());
            userInfo.put("height", user.getHeight());
            userInfo.put("weight", user.getWeight());
            userInfo.put("bmi", user.getBmi());
            userInfo.put("followerCount", user.getFollowerCount());
            userInfo.put("followingCount", user.getFollowingCount());
            userInfo.put("createdAt", user.getCreatedAt());
            
            return ResponseEntity.ok(Result.success(userInfo));
        } catch (Exception e) {
            log.error("获取用户信息失败", e);
            return ResponseEntity.ok(Result.error("获取用户信息失败: " + e.getMessage()));
        }
    }
    
    /**
     * 绑定邮箱
     */
    @Operation(summary = "绑定邮箱", description = "用户绑定邮箱，需要验证码")
    @PostMapping("/bind-email")
    public ResponseEntity<Result<Map<String, Object>>> bindEmail(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> request) {
        try {
            Long userId = getCurrentUserId(userDetails);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            String email = request.get("email");
            String code = request.get("code");
            
            if (email == null || email.isEmpty()) {
                return ResponseEntity.ok(Result.error("邮箱不能为空"));
            }
            
            if (code == null || code.isEmpty()) {
                return ResponseEntity.ok(Result.error("验证码不能为空"));
            }
            
            // 验证邮箱格式
            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                return ResponseEntity.ok(Result.error("邮箱格式不正确"));
            }
            
            // 检查邮箱是否已被其他用户绑定
            userRepository.findByEmail(email).ifPresent(existingUser -> {
                if (!existingUser.getId().equals(userId)) {
                    throw new RuntimeException("该邮箱已被其他用户绑定");
                }
            });
            
            // 验证邮箱验证码
            if (!emailService.validateEmailCode(email, code)) {
                return ResponseEntity.ok(Result.error("验证码错误或已过期"));
            }
            
            // 绑定邮箱
            user.setEmail(email);
            userRepository.save(user);
            
            // 删除已使用的验证码
            emailService.deleteEmailCode(email);
            
            Map<String, Object> result = new HashMap<>();
            result.put("email", email);
            result.put("message", "邮箱绑定成功");
            
            return ResponseEntity.ok(Result.success(result));
        } catch (Exception e) {
            log.error("绑定邮箱失败", e);
            return ResponseEntity.ok(Result.error("绑定邮箱失败: " + e.getMessage()));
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
}
