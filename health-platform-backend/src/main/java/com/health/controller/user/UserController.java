package com.health.controller.user;

import com.health.common.Result;
import com.health.entity.User;
import com.health.repository.UserRepository;
import com.health.service.EmailService;
import com.health.service.SmsService;
import com.health.utils.XssUtils;
import org.springframework.data.redis.core.RedisTemplate;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.PageRequest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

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
    private final SmsService smsService;
    private final RedisTemplate<String, String> redisTemplate;
    private final PasswordEncoder passwordEncoder;
    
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
            userInfo.put("bio", user.getBio());
            userInfo.put("cover", user.getCover());
            userInfo.put("createdAt", user.getCreatedAt());
            userInfo.put("ipAddress", user.getIpAddress());
            // 返回封禁信息（用户需要知道自己的封禁状态）
            userInfo.put("isBanned", user.getIsBanned() != null && user.getIsBanned());
            userInfo.put("is_banned", user.getIsBanned() != null && user.getIsBanned() ? 1 : 0);
            userInfo.put("banUntil", user.getBanUntil());
            userInfo.put("banReason", user.getBanReason());
            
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
                String nickname = (String) profileData.get("nickname");
                XssUtils.checkXss(nickname, "昵称");
                user.setNickname(nickname);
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
            if (profileData.containsKey("cover")) {
                user.setCover((String) profileData.get("cover"));
            }
            if (profileData.containsKey("bio")) {
                String bio = (String) profileData.get("bio");
                XssUtils.checkXss(bio, "个人简介");
                user.setBio(bio);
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
            userInfo.put("cover", savedUser.getCover());
            userInfo.put("bio", savedUser.getBio());
            userInfo.put("createdAt", savedUser.getCreatedAt());
            
            return ResponseEntity.ok(Result.success(userInfo));
        } catch (Exception e) {
            log.error("更新用户信息失败", e);
            return ResponseEntity.ok(Result.error("更新用户信息失败: " + e.getMessage()));
        }
    }
    
    /**
     * 更新用户IP地址
     */
    @Operation(summary = "更新IP地址", description = "更新当前用户的IP地址")
    @PutMapping("/updateIpAddress")
    public ResponseEntity<Result<String>> updateIpAddress(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> request) {
        try {
            Long userId = getCurrentUserId(userDetails);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            String ipAddress = request.get("ipAddress");
            if (ipAddress != null && !ipAddress.isEmpty() && !ipAddress.equals("未知") && !ipAddress.equals("未知IP")) {
                user.setIpAddress(ipAddress);
                userRepository.save(user);
                log.info("用户ID: {} IP地址已更新: {}", userId, ipAddress);
                return ResponseEntity.ok(Result.success("IP地址更新成功"));
            } else {
                return ResponseEntity.ok(Result.error("IP地址无效"));
            }
        } catch (Exception e) {
            log.error("更新IP地址失败", e);
            return ResponseEntity.ok(Result.error("更新IP地址失败: " + e.getMessage()));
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
    @Operation(summary = "根据ID获取用户信息", description = "根据用户ID获取用户的基本信息（公开接口，不返回敏感信息）")
    @GetMapping("/{userId}")
    public ResponseEntity<Result<Map<String, Object>>> getUserById(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("nickname", user.getNickname());
            userInfo.put("avatar", user.getAvatar());
            // 不返回敏感信息：phone, gender, age, height, weight, bmi
            // 只返回公开信息
            userInfo.put("followerCount", user.getFollowerCount());
            userInfo.put("followingCount", user.getFollowingCount());
            userInfo.put("bio", user.getBio());
            userInfo.put("cover", user.getCover());
            userInfo.put("createdAt", user.getCreatedAt());
            userInfo.put("ipAddress", user.getIpAddress());
            // 不返回封禁信息（敏感信息）
            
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
     * 绑定/修改手机号
     */
    @Operation(summary = "绑定/修改手机号", description = "用户绑定或修改手机号，需要验证码")
    @PostMapping("/bind-phone")
    public ResponseEntity<Result<Map<String, Object>>> bindPhone(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> request) {
        try {
            Long userId = getCurrentUserId(userDetails);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            String phone = request.get("phone");
            String code = request.get("code");
            
            if (phone == null || phone.isEmpty()) {
                return ResponseEntity.ok(Result.error("手机号不能为空"));
            }
            
            if (code == null || code.isEmpty()) {
                return ResponseEntity.ok(Result.error("验证码不能为空"));
            }
            
            // 验证手机号格式
            if (!phone.matches("^1[3-9]\\d{9}$")) {
                return ResponseEntity.ok(Result.error("手机号格式不正确"));
            }
            
            // 检查手机号是否已被其他用户使用
            userRepository.findByPhone(phone).ifPresent(existingUser -> {
                if (!existingUser.getId().equals(userId)) {
                    throw new RuntimeException("该手机号已被其他用户使用");
                }
            });
            
            // 验证短信验证码
            if (!smsService.validateCode(phone, code)) {
                return ResponseEntity.ok(Result.error("验证码错误或已过期"));
            }
            
            // 绑定/修改手机号
            String oldPhone = user.getPhone();
            user.setPhone(phone);
            userRepository.save(user);
            
            // 删除已使用的验证码
            redisTemplate.delete("code:" + phone);
            
            Map<String, Object> result = new HashMap<>();
            result.put("phone", phone);
            result.put("message", oldPhone == null ? "手机号绑定成功" : "手机号修改成功");
            
            return ResponseEntity.ok(Result.success(result));
        } catch (Exception e) {
            log.error("绑定/修改手机号失败", e);
            return ResponseEntity.ok(Result.error("绑定/修改手机号失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取优质博主（关注量最多的用户）
     */
    @Operation(summary = "获取优质博主", description = "获取关注量最多的用户，最多返回6个")
    @GetMapping("/top-bloggers")
    public ResponseEntity<Result<List<Map<String, Object>>>> getTopBloggers() {
        try {
            // 获取关注量最多的用户，最多6个
            List<User> topUsers = userRepository.findTopUsersByFollowerCount(
                PageRequest.of(0, 6)
            );
            
            List<Map<String, Object>> bloggers = topUsers.stream().map(user -> {
                Map<String, Object> blogger = new HashMap<>();
                blogger.put("id", user.getId());
                blogger.put("nickname", user.getNickname());
                blogger.put("avatar", user.getAvatar());
                blogger.put("followerCount", user.getFollowerCount() != null ? user.getFollowerCount() : 0);
                // 统计文章数量
                int articleCount = user.getArticles() != null ? user.getArticles().size() : 0;
                blogger.put("articleCount", articleCount);
                return blogger;
            }).collect(Collectors.toList());
            
            return ResponseEntity.ok(Result.success(bloggers));
        } catch (Exception e) {
            log.error("获取优质博主失败", e);
            return ResponseEntity.ok(Result.error("获取优质博主失败: " + e.getMessage()));
        }
    }
    
    /**
     * 上传用户封面
     */
    @Operation(summary = "上传用户封面", description = "上传用户封面图片，替换旧封面时会自动删除旧文件")
    @PostMapping(
            value = "/cover",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Result<Map<String, Object>>> uploadCover(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam("file") MultipartFile file) {
        try {
            Long userId = getCurrentUserId(userDetails);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.ok(Result.error("只支持图片文件"));
            }
            
            // 验证文件大小（10MB限制）
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.ok(Result.error("图片大小不能超过10MB"));
            }
            
            // 删除旧封面文件（如果存在）
            String oldCover = user.getCover();
            if (oldCover != null && !oldCover.isEmpty() && oldCover.startsWith("/files/")) {
                try {
                    String projectRoot = System.getProperty("user.dir");
                    Path oldCoverPath = Paths.get(projectRoot + oldCover).toAbsolutePath().normalize();
                    Files.deleteIfExists(oldCoverPath);
                    log.info("已删除旧封面文件: {}", oldCoverPath);
                } catch (Exception e) {
                    log.warn("删除旧封面文件失败: {}", e.getMessage());
                }
            }
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = "cover_" + UUID.randomUUID().toString() + extension;
            
            // 保存文件到项目根目录的files文件夹
            String projectRoot = System.getProperty("user.dir");
            String uploadDir = projectRoot + "/files/";
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            
            Path targetPath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            
            // 更新用户封面
            String coverUrl = "/files/" + filename;
            user.setCover(coverUrl);
            userRepository.save(user);
            
            Map<String, Object> result = new HashMap<>();
            result.put("cover", coverUrl);
            result.put("message", "封面上传成功");
            
            return ResponseEntity.ok(Result.success(result));
        } catch (Exception e) {
            log.error("上传封面失败", e);
            return ResponseEntity.ok(Result.error("上传封面失败: " + e.getMessage()));
        }
    }
    
    /**
     * 修改密码
     */
    @Operation(summary = "修改密码", description = "用户修改登录密码，需要提供当前密码和新密码")
    @PutMapping("/change-password")
    public ResponseEntity<Result<Map<String, Object>>> changePassword(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> request) {
        try {
            Long userId = getCurrentUserId(userDetails);
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            
            String currentPassword = request.get("currentPassword");
            String newPassword = request.get("newPassword");
            
            if (currentPassword == null || currentPassword.isEmpty()) {
                return ResponseEntity.ok(Result.error("当前密码不能为空"));
            }
            
            if (newPassword == null || newPassword.isEmpty()) {
                return ResponseEntity.ok(Result.error("新密码不能为空"));
            }
            
            if (newPassword.length() < 6) {
                return ResponseEntity.ok(Result.error("新密码长度至少为6位"));
            }
            
            // 验证当前密码
            if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
                return ResponseEntity.ok(Result.error("当前密码错误"));
            }
            
            // 检查新密码是否与当前密码相同
            if (passwordEncoder.matches(newPassword, user.getPassword())) {
                return ResponseEntity.ok(Result.error("新密码不能与当前密码相同"));
            }
            
            // 更新密码
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            
            Map<String, Object> result = new HashMap<>();
            result.put("message", "密码修改成功");
            
            log.info("用户修改密码成功，用户ID：{}", userId);
            return ResponseEntity.ok(Result.success(result));
        } catch (Exception e) {
            log.error("修改密码失败", e);
            return ResponseEntity.ok(Result.error("修改密码失败: " + e.getMessage()));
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
