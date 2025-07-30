package com.health.controller.admin;

import com.health.controller.user.AuthController;
import com.health.dto.LoginRequest;
import com.health.dto.LoginResponseDTO;
import com.health.dto.RegisterRequest;
import com.health.dto.admin.AdminLoginResponseDTO;
import com.health.entity.Admin.Admin;
import com.health.exception.BusinessException;
import com.health.service.Admin.AdminService;
import com.health.utils.JwtUtil;
import io.micrometer.common.util.StringUtils;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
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
@RequestMapping("/api/admin/operation")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, String> redisTemplate; // 注入 RedisTemplate

    private static final Logger log = LoggerFactory.getLogger(AuthController.class); // 修改了日志类引用

    public AdminController() {
    }

    // 用户注册
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterRequest request) {
        log.info("收到注册请求，手机号：{}，密码：{}", request.getPhone(), request.getPassword()); // 详细日志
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

            // 生成令牌
            String token = jwtUtil.generateToken(admin.getPhone());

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
}