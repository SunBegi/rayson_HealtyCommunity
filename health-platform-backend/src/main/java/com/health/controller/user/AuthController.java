package com.health.controller.user;


import com.health.config.JwtAuthenticationFilter;
import com.health.dto.*;
import com.health.entity.User;
import com.health.exception.BusinessException;
import com.health.repository.UserRepository;
import com.health.service.AuthService;
import com.health.service.SmsService;
import com.health.service.EmailService;
import com.health.utils.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import io.micrometer.common.util.StringUtils;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.AuthenticationException;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @Author: 黄日盛
 * @ClassName: AuthController
 * @Description: 用户认证控制器，处理用户登录注册相关请求
 * @Date: 2025-03-18 19:09
 * @Version: 1.0
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SmsService smsService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate; // 注入 RedisTemplate

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class); // 手动声明
    public AuthController() {
    }


    // 用户注册
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody @Valid RegisterRequest request) {
        log.info("收到注册请求，手机号：{}", request.getPhone()); // 不记录密码，避免安全风险
        try {
            // 1. 校验验证码
            if (!smsService.validateCode(request.getPhone(), request.getCode())) {
                throw new BusinessException("验证码错误或已过期");
            }

            // 2. 原有注册逻辑
            User user = authService.register(request);
            /*String token = jwtUtil.generateToken(user.getPhone());*/

            // 3. 删除已使用的验证码
            redisTemplate.delete("code:" + request.getPhone());

            // 4. 返回响应
            return ResponseEntity.ok(Map.of(
                    "code", "200",
                    "message", "注册成功",
                    "user", user
            ));
        } catch (BusinessException e) {
            return ResponseEntity.status(400).body(Map.of("code", "400", "message", e.getMessage()));
        }
    }

    // 用户登录（整合验证码版本）
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest request) {
        final String logPrefix = "[登录] ";
        log.info("{}收到请求，手机号：{}，验证码Key：{}", logPrefix, request.getPhone(), request.getCaptchaKey());

        try {
            // ================= 1. 验证码校验 =================
            validateCaptcha(request.getCaptchaKey(), request.getCode());

            // ================= 2. 用户认证 =================
            User user = authService.authenticate(request.getPhone(), request.getPassword());

            // ================= 3. 生成令牌 =================
            String token = jwtUtil.generateToken(user.getPhone());

            // ================= 4. 清理验证码 =================
            redisTemplate.delete("CAPTCHA:" + request.getCaptchaKey());

            // ================= 5. 构造响应 =================
            UserDTO userDTO = convertToDTO(user);
            LoginResponseDTO responseData = new LoginResponseDTO(token, userDTO);

            Map<String, Object> response = Map.of(
                    "code", "200",
                    "message", "登录成功",
                    "data", responseData
            );
            log.info("{}登录成功，用户ID：{}", logPrefix, user.getId());
            return ResponseEntity.ok(response);

        } catch (CaptchaException e) {
            // 验证码相关异常处理
            log.warn("{}验证码错误：{}", logPrefix, e.getMessage());
            return ResponseEntity.status(400).body(Map.of(
                    "code", "400",
                    "message", e.getMessage()
            ));
        } catch (AuthenticationException e) {
            // 认证失败处理
            log.warn("{}认证失败：{}", logPrefix, e.getMessage());
            return ResponseEntity.status(401).body(Map.of(
                    "code", "401",
                    "message", "手机号或密码错误"
            ));
        } catch (Exception e) {
            // 系统异常处理
            log.error("{}系统异常：", logPrefix, e);
            return ResponseEntity.status(500).body(Map.of(
                    "code", "500",
                    "message", "系统繁忙，请稍后重试"
            ));
        }
    }
    private UserDTO convertToDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getNickname(),
                user.getAvatar(),
                user.getPhone(),
                user.getFollowingCount(),
                user.getFollowerCount(),
                user.getCreatedAt()
        );
    }
    // 验证码校验方法
    private void validateCaptcha(String captchaKey, String inputCode) {
        // 参数基础校验
        if (StringUtils.isBlank(captchaKey)) {
            throw new CaptchaException("验证码标识不能为空");
        }
        if (StringUtils.isBlank(inputCode)) {
            throw new CaptchaException("请输入验证码");
        }

        // 从Redis获取验证码
        String redisKey = "CAPTCHA:" + captchaKey;
        String storedCode = redisTemplate.opsForValue().get(redisKey);

        // 清理已使用的验证码（无论对错）
        redisTemplate.delete(redisKey);

        if (storedCode == null) {
            throw new CaptchaException("验证码已过期");
        }
        if (!storedCode.equalsIgnoreCase(inputCode)) {
            throw new CaptchaException("验证码错误");
        }
    }

    // 自定义验证码异常
    public static class CaptchaException extends RuntimeException {
        public CaptchaException(String message) {
            super(message);
        }
    }
        // 示例：受保护的接口
        @PostMapping("/some-protected-endpoint")
        public ResponseEntity<?> someProtectedEndpoint(@RequestHeader("Authorization") String authHeader) {
            // 检查 Authorization 头部是否为空或格式是否正确
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("无效的 Token");
            }

            // 提取 Token（去掉 "Bearer " 前缀）
            String token = authHeader.substring(7);

            // 验证 Token 是否有效
            if (!jwtUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("无效的 Token");
            }

            // 获取用户名
            String username = jwtUtil.getUsernameFromToken(token);

            // 根据用户名获取用户信息等逻辑（这里只是示例，实际应用中可以根据用户名查询数据库）
            // 示例返回信息
            return ResponseEntity.ok("验证成功，用户：" + username);
        }


        /**
         *  注册 添加发送验证码接口
         * @param request
         * @return
         */
        @PostMapping("/sendCode")
        public ResponseEntity<?> sendCode(@RequestBody Map<String, String> request) {
            String phone = request.get("phone");
            // 判断手机号码格式
            if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
                return ResponseEntity.badRequest().body(Map.of("message", "手机号格式错误"));
            }

            // 2. 发送验证码并获取生成的 code
            String code = smsService.sendCode(phone);


            // 3. 返回响应（开发环境返回 codeValue）
            return ResponseEntity.ok(Map.of(
                    "code", "200",
                    "message", "验证码已发送",
                    "codeValue", code // 返回验证码供前端显示
            ));
        }

        /**
         * 发送邮箱验证码
         */
        @PostMapping("/sendEmailCode")
        public ResponseEntity<?> sendEmailCode(@RequestBody Map<String, String> request) {
            String email = request.get("email");
            if (email == null || email.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("code", "400", "message", "邮箱不能为空"));
            }

            // 验证邮箱格式
            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                return ResponseEntity.badRequest().body(Map.of("code", "400", "message", "邮箱格式不正确"));
            }

            try {
                // 发送邮箱验证码
                String code = emailService.sendEmailCode(email);

                // 返回响应（开发环境返回 codeValue）
                return ResponseEntity.ok(Map.of(
                        "code", "200",
                        "message", "验证码已发送到邮箱",
                        "codeValue", code // 开发环境返回验证码，生产环境应移除
                ));
            } catch (Exception e) {
                log.error("发送邮箱验证码失败", e);
                return ResponseEntity.status(500).body(Map.of(
                        "code", "500",
                        "message", "发送验证码失败：" + e.getMessage()
                ));
            }
        }

        /**
         * 手机号验证码登录（无需密码）
         */
        @PostMapping("/login-by-sms")
        public ResponseEntity<?> loginBySms(@RequestBody @Valid Map<String, String> request) {
            final String logPrefix = "[手机号验证码登录] ";
            String phone = request.get("phone");
            String code = request.get("code");

            log.info("{}收到请求，手机号：{}", logPrefix, phone);

            try {
                // 1. 验证手机号格式
                if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
                    throw new BusinessException("手机号格式不正确");
                }

                // 2. 验证验证码
                if (code == null || code.isEmpty()) {
                    throw new BusinessException("验证码不能为空");
                }

                if (!smsService.validateCode(phone, code)) {
                    throw new BusinessException("验证码错误或已过期");
                }

                // 3. 查找用户（如果不存在则自动注册）
                User user = userRepository.findByPhone(phone).orElse(null);
                if (user == null) {
                    // 自动注册新用户
                    user = new User();
                    user.setPhone(phone);
                    user.setPassword(passwordEncoder.encode("SMS_LOGIN_" + System.currentTimeMillis())); // 生成随机密码
                    user.setNickname("用户" + phone.substring(7)); // 默认昵称
                    user.setCreatedAt(java.time.LocalDateTime.now());
                    user = userRepository.save(user);
                    log.info("{}自动注册新用户，手机号：{}，用户ID：{}", logPrefix, phone, user.getId());
                }

                // 4. 生成JWT Token
                String token = jwtUtil.generateToken(user.getPhone());

                // 5. 删除已使用的验证码
                redisTemplate.delete("code:" + phone);

                // 6. 返回响应
                UserDTO userDTO = convertToDTO(user);
                LoginResponseDTO responseData = new LoginResponseDTO(token, userDTO);
                
                log.info("{}登录成功，用户ID：{}", logPrefix, user.getId());
                return ResponseEntity.ok(Map.of(
                        "code", "200",
                        "message", "登录成功",
                        "data", responseData
                ));
            } catch (BusinessException e) {
                // 业务异常（如验证码错误等），只记录info级别日志
                log.info("{}登录失败：{}", logPrefix, e.getMessage());
                return ResponseEntity.status(400).body(Map.of(
                        "code", "400",
                        "message", e.getMessage()
                ));
            } catch (Exception e) {
                log.error("{}登录异常", logPrefix, e);
                return ResponseEntity.status(500).body(Map.of(
                        "code", "500",
                        "message", "登录失败：" + e.getMessage()
                ));
            }
        }

        /**
         * 邮箱登录
         */
        @PostMapping("/login-by-email")
        public ResponseEntity<?> loginByEmail(@RequestBody @Valid Map<String, String> request) {
            final String logPrefix = "[邮箱登录] ";
            String email = request.get("email");
            String code = request.get("code");

            log.info("{}收到请求，邮箱：{}", logPrefix, email);

            try {
                // 1. 验证邮箱格式
                if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                    throw new BusinessException("邮箱格式不正确");
                }

                // 2. 验证验证码
                if (code == null || code.isEmpty()) {
                    throw new BusinessException("验证码不能为空");
                }

                if (!emailService.validateEmailCode(email, code)) {
                    throw new BusinessException("验证码错误或已过期");
                }

                // 3. 查找用户
                User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new BusinessException("该邮箱未绑定账号"));

                // 4. 生成JWT Token
                String token = jwtUtil.generateToken(user.getPhone());

                // 5. 删除已使用的验证码
                emailService.deleteEmailCode(email);

                // 6. 返回响应
                return ResponseEntity.ok(Map.of(
                        "code", "200",
                        "message", "登录成功",
                        "token", token,
                        "user", Map.of(
                                "id", user.getId(),
                                "phone", user.getPhone(),
                                "nickname", user.getNickname() != null ? user.getNickname() : "",
                                "avatar", user.getAvatar() != null ? user.getAvatar() : ""
                        )
                ));
            } catch (BusinessException e) {
                // 业务异常（如验证码错误、邮箱未绑定等），只记录info级别日志，不记录warn
                log.info("{}登录失败：{}", logPrefix, e.getMessage());
                return ResponseEntity.status(400).body(Map.of(
                        "code", "400",
                        "message", e.getMessage()
                ));
            } catch (Exception e) {
                log.error("{}登录异常", logPrefix, e);
                return ResponseEntity.status(500).body(Map.of(
                        "code", "500",
                        "message", "登录失败：" + e.getMessage()
                ));
            }
        }

    /**
     * 验证密码（用于更新人脸等操作，不需要验证码）
     */
    @PostMapping("/verifyPassword")
    public ResponseEntity<?> verifyPassword(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> passwordData) {
        try {
            // 1. 提取Token
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                        "code", "401",
                        "message", "无效的Token"
                ));
            }

            String token = authHeader.substring(7);
            if (!jwtUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of(
                        "code", "401",
                        "message", "Token已过期"
                ));
            }

            // 2. 从Token获取手机号
            String phone = jwtUtil.getUsernameFromToken(token);
            User user = userRepository.findByPhone(phone)
                    .orElseThrow(() -> new BusinessException("用户不存在"));

            // 3. 验证密码
            String password = passwordData.get("password");
            if (password == null || password.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "code", "400",
                        "message", "密码不能为空"
                ));
            }

            boolean isValid = passwordEncoder.matches(password, user.getPassword());

            if (isValid) {
                return ResponseEntity.ok(Map.of(
                        "code", "200",
                        "message", "密码验证成功",
                        "data", true
                ));
            } else {
                return ResponseEntity.ok(Map.of(
                        "code", "400",
                        "message", "密码错误"
                ));
            }
        } catch (BusinessException e) {
            return ResponseEntity.ok(Map.of(
                    "code", "400",
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            log.error("验证密码失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "code", "500",
                    "message", "验证密码失败: " + e.getMessage()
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
            // 4.将未过期的Token加入黑名单,计算剩余有效时间（毫秒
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

    /**
     * 通过手机号重置密码
     */
    @PostMapping("/resetPasswordByPhone")
    public ResponseEntity<?> resetPasswordByPhone(@RequestBody Map<String, String> request) {
        final String logPrefix = "[手机号重置密码] ";
        String phone = request.get("phone");
        String code = request.get("code");
        String newPassword = request.get("newPassword");

        log.info("{}收到请求，手机号：{}", logPrefix, phone);

        try {
            // 1. 验证手机号格式
            if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
                throw new BusinessException("手机号格式不正确");
            }

            // 2. 验证验证码
            if (code == null || code.isEmpty()) {
                throw new BusinessException("验证码不能为空");
            }

            if (!smsService.validateCode(phone, code)) {
                throw new BusinessException("验证码错误或已过期");
            }

            // 3. 验证新密码
            if (newPassword == null || newPassword.length() < 6) {
                throw new BusinessException("密码长度至少为6位");
            }

            // 4. 查找用户
            User user = userRepository.findByPhone(phone)
                    .orElseThrow(() -> new BusinessException("该手机号未注册"));

            // 5. 更新密码
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);

            // 6. 删除已使用的验证码
            redisTemplate.delete("code:" + phone);

            log.info("{}密码重置成功，用户ID：{}", logPrefix, user.getId());
            return ResponseEntity.ok(Map.of(
                    "code", "200",
                    "message", "密码重置成功"
            ));
        } catch (BusinessException e) {
            log.info("{}重置失败：{}", logPrefix, e.getMessage());
            return ResponseEntity.status(400).body(Map.of(
                    "code", "400",
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            log.error("{}重置异常", logPrefix, e);
            return ResponseEntity.status(500).body(Map.of(
                    "code", "500",
                    "message", "重置密码失败：" + e.getMessage()
            ));
        }
    }

    /**
     * 通过邮箱重置密码
     */
    @PostMapping("/resetPasswordByEmail")
    public ResponseEntity<?> resetPasswordByEmail(@RequestBody Map<String, String> request) {
        final String logPrefix = "[邮箱重置密码] ";
        String email = request.get("email");
        String code = request.get("code");
        String newPassword = request.get("newPassword");

        log.info("{}收到请求，邮箱：{}", logPrefix, email);

        try {
            // 1. 验证邮箱格式
            if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new BusinessException("邮箱格式不正确");
            }

            // 2. 验证验证码
            if (code == null || code.isEmpty()) {
                throw new BusinessException("验证码不能为空");
            }

            if (!emailService.validateEmailCode(email, code)) {
                throw new BusinessException("验证码错误或已过期");
            }

            // 3. 验证新密码
            if (newPassword == null || newPassword.length() < 6) {
                throw new BusinessException("密码长度至少为6位");
            }

            // 4. 通过邮箱查找用户
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new BusinessException("该邮箱未绑定账号"));

            // 5. 更新密码
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);

            // 6. 删除已使用的验证码
            emailService.deleteEmailCode(email);

            log.info("{}密码重置成功，用户ID：{}", logPrefix, user.getId());
            return ResponseEntity.ok(Map.of(
                    "code", "200",
                    "message", "密码重置成功"
            ));
        } catch (BusinessException e) {
            log.info("{}重置失败：{}", logPrefix, e.getMessage());
            return ResponseEntity.status(400).body(Map.of(
                    "code", "400",
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            log.error("{}重置异常", logPrefix, e);
            return ResponseEntity.status(500).body(Map.of(
                    "code", "500",
                    "message", "重置密码失败：" + e.getMessage()
            ));
        }
    }

}

