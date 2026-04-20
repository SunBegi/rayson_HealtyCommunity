package com.health.controller.admin;

import com.health.annotation.AdminOperationLog;
import com.health.common.PageResult;
import com.health.common.Result;
import com.health.controller.user.AuthController;
import com.health.dto.LoginRequest;
import com.health.dto.RegisterRequest;
import com.health.dto.admin.AdminLoginResponseDTO;
import com.health.entity.Admin.Admin;
import com.health.exception.BusinessException;
import com.health.service.Admin.AdminService;
import com.health.utils.JwtUtil;
import io.micrometer.common.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @Author: 黄日盛
 * @ClassName: AdminComtroller
 * @Description: 管理员控制层
 * @Date: 2025-07-29 08:55
 * @Version: 1.0
 */
@Tag(name = "管理员接口", description = "管理员相关操作")
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, String> redisTemplate; // 注入 RedisTemplate
    @Autowired

    private PasswordEncoder passwordEncoder; // 密码加密工具

    private static final Logger log = LoggerFactory.getLogger(AuthController.class); // 修改了日志类引用

    public AdminController() {
    }

    // 用户注册
    @PostMapping("/register")
    @AdminOperationLog(
        actionType = "CREATE",
        actionDetail = "管理员注册, 手机号: #{#request.phone}",
        targetType = "ADMIN",
        recordAfter = true
    )
    public ResponseEntity<?> register(@RequestBody @Valid RegisterRequest request) {
        log.info("收到管理员注册请求，手机号：{}", request.getPhone()); // 不记录密码，避免安全风险
        try {
            // 原有注册逻辑
            Admin admin = adminService.register(request);

            // 返回响应
            return ResponseEntity.ok(Map.of(
                    "code", "200",
                    "message", "注册成功",
                    "admin", admin
            ));
        } catch (BusinessException e) {
            return ResponseEntity.status(400).body(Map.of("code", "400", "message", e.getMessage()));
        }
    }

    // 用户登录
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest request) {

        try {
            // 用户认证
            Admin admin = adminService.authenticate(request.getPhone(), request.getPassword());

            // 生成管理员令牌（不查用户表，避免管理员手机号不在用户表时 500）
            String token = jwtUtil.generateAdminToken(
                    admin.getPhone(),
                    admin.getId(),
                    admin.getNickname() != null ? admin.getNickname() : "",
                    admin.getAvatar() != null ? admin.getAvatar() : ""
            );

            // 构造响应
            AdminLoginResponseDTO responseData = new AdminLoginResponseDTO(token, admin);

            Map<String, Object> response = Map.of(
                    "code", "200",
                    "message", "登录成功",
                    "data", responseData
            );

            return ResponseEntity.ok(response);

        } catch (AuthenticationException | BusinessException e) {
            // 认证失败处理
            return ResponseEntity.status(401).body(Map.of(
                    "code", "401",
                    "message", "手机号或密码错误"
            ));
        } catch (Exception e) {

            return ResponseEntity.status(500).body(Map.of(
                    "code", "500",
                    "message", "系统繁忙，请稍后重试"
            ));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value = "Authorization", required = false) String authHeader,
                                    @RequestParam(value = "isLogout", required = false, defaultValue = "false") boolean isLogout) {
        Map<String, Object> response = new HashMap<>();
        // 1. 校验Authorization头
        if (StringUtils.isBlank(authHeader)) {
            response.put("code", 401);
            response.put("message", "缺少Authorization头");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        if (!authHeader.startsWith("Bearer ")) {
            response.put("code", 400);
            response.put("message", "Token格式错误");
            return ResponseEntity.badRequest().body(response);
        }
        // 2. 提取Token
        String token = authHeader.substring(7);
        try {
            // 3.验证Token有效性
            if (!jwtUtil.validateToken(token)) {
                // 这里判断是否是退出操作，如果是则继续处理退出
                if (isLogout) {
                    // 将token加入黑名单（如果有此机制）
                    // 假设此处有添加到黑名单的逻辑
                    return ResponseEntity.ok(Map.of("code", 200, "message", "退出成功"));
                }
                return ResponseEntity.status(401).body(Map.of("code", 401, "message", "无效的Token"));
            }
            // 4.将未过期的Token加入黑名单,计算剩余有效时间（毫秒）
            Date expiration = jwtUtil.getExpirationDateFromToken(token);
            long ttl = expiration.getTime() - System.currentTimeMillis();
            // 5. 有效期内才加入黑名单
            if (ttl > 0) {
                // 使用Redis存储黑名单，key格式：logout:token
                redisTemplate.opsForValue().set(
                        "logout:" + token,
                        "invalid",
                        ttl,
                        TimeUnit.MILLISECONDS
                );
            }
            return ResponseEntity.ok(Map.of("code", 200, "message", "退出成功"));
        } catch (Exception e) {
            log.error("退出时发生异常：", e);
            return ResponseEntity.internalServerError().body(Map.of("code", 500, "message", "服务器错误"));
        }
    }

    @Operation(summary = "获取管理员列表", description = "获取管理员列表（支持分页）")
    @GetMapping("/list")
    public Result<PageResult<Admin>> getAdminList(
            @Parameter(description = "页码，从1开始") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        PageResult<Admin> admins = adminService.findAll(pageable);
        return Result.success(admins);
    }

    @Operation(summary = "添加管理员", description = "添加管理员，默认密码为hrs123（自动加密）")
    @PostMapping("/add")
    @AdminOperationLog(
        actionType = "CREATE",
        actionDetail = "添加管理员: #{#nickname} (手机号: #{#phone})",
        targetType = "ADMIN",
        recordAfter = true
    )
    public Result<Admin> addAdmin(
            @RequestParam String nickname,
            @RequestParam String phone,
            @RequestParam(required = false) String avatar,
            @RequestHeader("Authorization") String authHeader) {

        // 1. 权限校验：仅超级管理员（id=1）可操作
        validateSuperAdmin(authHeader);

        // 2. 调用服务层添加管理员
        Admin newAdmin = adminService.addAdmin(nickname, phone, avatar, passwordEncoder);
        return Result.success(newAdmin);
    }

    @Operation(summary = "更新管理员信息", description = "更新管理员的昵称、手机号、头像")
    @PutMapping("/update/{id}")
    @AdminOperationLog(
        actionType = "UPDATE",
        actionDetail = "更新管理员信息: #{#nickname} (ID: #{#id})",
        targetType = "ADMIN",
        targetIdParam = "id",
        recordBefore = true,
        recordAfter = true
    )
    public Result<Admin> updateAdmin(
            @PathVariable Long id,
            @RequestParam String nickname,
            @RequestParam String phone,
            @RequestParam(required = false) String avatar,
            @RequestHeader("Authorization") String authHeader) {

        // 1. 权限校验
        validateSuperAdmin(authHeader);

        // 2. 调用服务层更新
        Admin updatedAdmin = adminService.updateAdmin(id, nickname, phone, avatar);
        return Result.success(updatedAdmin);
    }

    @Operation(summary = "删除管理员", description = "根据ID删除管理员，超级管理员（ID=1）不可删除")
    @DeleteMapping("/delete/{id}")
    @AdminOperationLog(
        actionType = "DELETE",
        actionDetail = "删除管理员 (ID: #{#id})",
        targetType = "ADMIN",
        targetIdParam = "id",
        recordBefore = true
    )
    public Result<Void> deleteAdmin(
            @PathVariable Long id,
            @RequestHeader("Authorization") String authHeader) {

        // 1. 权限校验
        validateSuperAdmin(authHeader);

        // 2. 调用服务层删除
        adminService.deleteAdmin(id);
        return Result.success();
    }

    @Operation(summary = "更新管理员权限", description = "更新权限等级（0：只读，1：完全权限）")
    @PutMapping("/permission/{id}")
    @AdminOperationLog(
        actionType = "UPDATE",
        actionDetail = "更新管理员权限, ID: #{#id}, 权限等级: #{#permission}",
        targetType = "ADMIN",
        targetIdParam = "id",
        recordBefore = true,
        recordAfter = true
    )
    public Result<Admin> updatePermission(
            @PathVariable Long id,
            @RequestParam Integer permission,
            @RequestHeader("Authorization") String authHeader) {

        // 1. 权限校验
        validateSuperAdmin(authHeader);

        // 2. 调用服务层更新权限
        Admin updatedAdmin = adminService.updatePermission(id, permission);
        return Result.success(updatedAdmin);
    }

    @Operation(summary = "批量删除管理员", description = "根据ID列表批量删除管理员，超级管理员（ID=1）不可删除")
    @DeleteMapping("/batch")
    @AdminOperationLog(
        actionType = "DELETE",
        actionDetail = "批量删除管理员, 数量: #{#ids.size()}",
        targetType = "ADMIN",
        recordBefore = true
    )
    public Result<Void> deleteAdmins(
            @Parameter(description = "管理员ID列表") @RequestBody List<Long> ids,
            @RequestHeader("Authorization") String authHeader) {

        // 1. 权限校验
        validateSuperAdmin(authHeader);

        // 2. 调用服务层批量删除
        adminService.deleteAdmins(ids);
        return Result.success(null, "批量删除管理员成功，共删除 " + ids.size() + " 个管理员");
    }

    /**
     * 校验当前登录用户是否为超级管理员（id=1）
     */
    private void validateSuperAdmin(String authHeader) {
        // 1. 验证token格式
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BusinessException("未授权访问：缺少有效token");
        }
        String token = authHeader.substring(7);

        // 2. 验证token有效性
        if (!jwtUtil.validateToken(token)) {
            throw new BusinessException("未授权访问：无效的token");
        }

        // 3. 获取当前登录管理员信息
        String currentPhone = jwtUtil.getUsernameFromToken(token);
        Admin currentAdmin = adminService.findByPhone(currentPhone)
                .orElseThrow(() -> new BusinessException("当前管理员不存在"));

        // 4. 校验是否为超级管理员
        if (currentAdmin.getId() != 1) {
            throw new BusinessException("权限不足：仅超级管理员可执行此操作");
        }
    }
}