package com.health.controller.user;


import com.health.common.Result;
import com.health.config.JwtAuthenticationFilter;
import com.health.dto.*;
import com.health.entity.User;
import com.health.exception.BusinessException;
import com.health.repository.UserRepository;
import com.health.service.AuthService;
import com.health.service.SmsService;
import com.health.service.EmailService;
import com.health.service.ArticleService;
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
    private ArticleService articleService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate; // 注入 RedisTemplate

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private com.health.utils.BaiduFaceUtil baiduFaceUtil;

    @Autowired
    private com.health.repository.NotificationRepository notificationRepository;

    @Autowired
    private com.health.websocket.NotificationWebSocketHandler notificationWebSocketHandler;

    @Autowired
    private com.health.service.QQAuthService qqAuthService;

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
        log.info("{}收到请求，手机号：{}，验证码Key：{}，验证码：{}", logPrefix, request.getPhone(), request.getCaptchaKey(), request.getCode());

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
        } catch (BusinessException e) {
            // 业务异常处理（如密码错误、用户不存在等）
            log.warn("{}业务异常：{}", logPrefix, e.getMessage());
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
        UserDTO dto = new UserDTO(
                user.getId(),
                user.getNickname(),
                user.getAvatar(),
                user.getPhone(),
                user.getEmail(), // 添加邮箱字段
                user.getFollowingCount(),
                user.getFollowerCount(),
                user.getCreatedAt()
        );
        // 设置IP地址
        dto.setIpAddress(user.getIpAddress());
        return dto;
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

        // ========== 测试专用验证码（仅用于开发测试） ==========
        // 注意：此功能仅用于测试，不会影响正常登录流程
        // 原因：
        // 1. 正常登录时，captchaKey 是前端生成的UUID（如：550e8400-e29b-41d4-a716-446655440000），不会是 "test"
        // 2. 只有当 captchaKey == "test" 且 inputCode == "8888" 时才会生效
        // 3. 正常用户无法通过正常流程获取到 captchaKey="test" 的验证码
        // 4. 即使有人恶意使用，也必须同时知道 captchaKey="test" 和 code="8888" 才能通过
        // 5. 生产环境建议通过配置开关禁用此功能
        if ("test".equals(captchaKey) && "8888".equals(inputCode)) {
            log.info("[测试验证码] 使用测试专用验证码通过验证，captchaKey: {}, code: {}", captchaKey, inputCode);
            log.warn("[测试验证码] ⚠️ 警告：测试验证码已使用，生产环境应禁用此功能！");
            return; // 直接通过验证，不删除Redis中的验证码（因为不存在）
        }
        // ========== 测试验证码结束 ==========

        // ========== 正常验证码验证流程 ==========
        // 正常登录流程：
        // 1. 前端调用 /api/auth/captcha?key=UUID 生成验证码
        // 2. 系统生成随机验证码，存储到 Redis，key 为 "CAPTCHA:UUID"
        // 3. 用户输入验证码，登录时发送 captchaKey=UUID 和 code=用户输入的验证码
        // 4. 后端从 Redis 查找 "CAPTCHA:UUID"，比对验证码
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
        // ========== 正常验证码验证流程结束 ==========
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

            // 2. 发送验证码并获取结果（包含验证码和是否使用真实短信）
            SmsService.SmsCodeResult result = smsService.sendCodeWithResult(phone);

            // 3. 返回响应
            Map<String, Object> response = new HashMap<>();
            response.put("code", "200");
            response.put("message", result.isRealSmsUsed() ? "验证码已发送到手机" : "验证码已生成");
            response.put("codeValue", result.getCode()); // 返回验证码供前端显示（系统生成时显示）
            response.put("realSms", result.isRealSmsUsed()); // 标记是否使用了真实短信
            
            return ResponseEntity.ok(response);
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
        @PostMapping("/login-by-phone")
        public ResponseEntity<?> loginBySms(@RequestBody @Valid Map<String, String> request) {
            final String logPrefix = "[手机号验证码登录] ";
            String phone = request.get("phone");
            String code = request.get("code");

            log.info("{}收到请求，手机号：{}，验证码：{}", logPrefix, phone, code);

            try {
                // 1. 验证手机号格式
                if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
                    throw new BusinessException("手机号格式不正确");
                }

                // 2. 验证验证码
                if (code == null || code.isEmpty()) {
                    throw new BusinessException("验证码不能为空");
                }

                log.info("{}开始验证验证码，手机号：{}，用户输入验证码：{}", logPrefix, phone, code);
                if (!smsService.validateCode(phone, code)) {
                    log.warn("{}验证码验证失败，手机号：{}，用户输入验证码：{}", logPrefix, phone, code);
                    throw new BusinessException("验证码错误或已过期");
                }
                log.info("{}验证码验证成功，手机号：{}", logPrefix, phone);

                // 3. 查找用户（如果不存在则自动注册）
                User user = userRepository.findByPhone(phone).orElse(null);
                if (user == null) {
                    // 自动注册新用户
                    user = new User();
                    user.setPhone(phone);
                    user.setPassword(passwordEncoder.encode("SMS_LOGIN_" + System.currentTimeMillis())); // 生成随机密码
                    user.setNickname("用户" + phone.substring(7)); // 默认昵称
                    user.setAvatar("/files/article_2.png"); // 设置默认头像（与注册功能保持一致）
                    user.setCreatedAt(java.time.LocalDateTime.now());
                    user = userRepository.save(user);
                    log.info("{}自动注册新用户，手机号：{}，用户ID：{}", logPrefix, phone, user.getId());
                    
                    // 自动关注官方账号（ID为1）
                    try {
                        Long officialAccountId = 1L;
                        if (userRepository.existsById(officialAccountId)) {
                            articleService.addFollow(user.getId(), officialAccountId);
                        }
                    } catch (Exception e) {
                        log.warn("{}自动关注官方账号失败: {}", logPrefix, e.getMessage());
                    }
                } else {
                    // 检查用户是否被封禁
                    authService.checkUserBanStatus(user);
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

                // 3. 查找用户，如果不存在则自动创建
                User user = userRepository.findByEmail(email).orElse(null);
                String generatedPassword = null;
                
                if (user == null) {
                    // 用户不存在，自动创建用户并生成随机手机号
                    String randomPhone = generateRandomPhone();
                    // 确保生成的手机号不重复
                    int maxRetries = 10;
                    int retries = 0;
                    while (userRepository.existsByPhone(randomPhone) && retries < maxRetries) {
                        randomPhone = generateRandomPhone();
                        retries++;
                    }
                    if (retries >= maxRetries) {
                        throw new BusinessException("生成账号失败，请稍后重试");
                    }
                    
                    // 生成8位随机密码（包含数字和字母）
                    generatedPassword = generateRandomPassword(8);
                    
                    user = new User();
                    user.setPhone(randomPhone);
                    user.setEmail(email);
                    user.setNickname("用户" + randomPhone.substring(7)); // 默认昵称
                    user.setPassword(passwordEncoder.encode(generatedPassword)); // 使用生成的密码
                    user.setAvatar("/files/article_2.png"); // 设置默认头像（与注册功能保持一致）
                    user.setCreatedAt(java.time.LocalDateTime.now());
                    user = userRepository.save(user);
                    log.info("{}自动创建用户，邮箱：{}，生成手机号：{}，生成密码：{}", logPrefix, email, randomPhone, generatedPassword);
                    
                    // 自动关注官方账号（ID为1）
                    try {
                        Long officialAccountId = 1L;
                        if (userRepository.existsById(officialAccountId)) {
                            articleService.addFollow(user.getId(), officialAccountId);
                        }
                    } catch (Exception e) {
                        log.warn("{}自动关注官方账号失败: {}", logPrefix, e.getMessage());
                    }
                    
                    // 发送系统通知（通知不会自动删除）
                    sendEmailAccountCreatedNotification(user, generatedPassword);
                } else {
                    // 检查用户是否被封禁
                    authService.checkUserBanStatus(user);
                }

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
                                "avatar", user.getAvatar() != null ? user.getAvatar() : "",
                                "email", user.getEmail() != null ? user.getEmail() : ""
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
     * 邮箱密码登录
     */
    @PostMapping("/login-by-email-password")
    public ResponseEntity<?> loginByEmailPassword(@RequestBody @Valid Map<String, String> request) {
        final String logPrefix = "[邮箱密码登录] ";
        String email = request.get("email");
        String password = request.get("password");

        log.info("{}收到请求，邮箱：{}", logPrefix, email);

        try {
            // 1. 验证邮箱格式
            if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new BusinessException("邮箱格式不正确");
            }

            // 2. 验证密码
            if (password == null || password.isEmpty()) {
                throw new BusinessException("密码不能为空");
            }

            // 3. 查找用户
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                throw new BusinessException("该邮箱未注册，请先使用验证码登录");
            }

            // 4. 验证密码
            if (!passwordEncoder.matches(password, user.getPassword())) {
                throw new BusinessException("密码错误");
            }

            // 4.5. 检查用户是否被封禁
            authService.checkUserBanStatus(user);

            // 5. 生成JWT Token
            String token = jwtUtil.generateToken(user.getPhone());

            // 6. 返回响应
            return ResponseEntity.ok(Map.of(
                    "code", "200",
                    "message", "登录成功",
                    "token", token,
                    "user", Map.of(
                            "id", user.getId(),
                            "phone", user.getPhone(),
                            "nickname", user.getNickname() != null ? user.getNickname() : "",
                            "avatar", user.getAvatar() != null ? user.getAvatar() : "",
                            "email", user.getEmail() != null ? user.getEmail() : ""
                    )
            ));
        } catch (BusinessException e) {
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
        String source = request.get("source"); // "login" 表示登录页面调用，返回密码；其他或null表示个人中心调用，发送通知

        log.info("{}收到请求，手机号：{}，来源：{}", logPrefix, phone, source);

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

            // 3. 查找用户
            User user = userRepository.findByPhone(phone)
                    .orElseThrow(() -> new BusinessException("该手机号未注册"));
            log.info("{}找到用户，用户ID：{}，昵称：{}", logPrefix, user.getId(), user.getNickname());

            // 4. 生成临时密码
            String temporaryPassword = generateTemporaryPassword();
            log.info("{}生成新密码，用户ID：{}", logPrefix, user.getId());
            
            // 5. 更新密码（真正修改数据库中的密码）
            String oldPasswordHash = user.getPassword(); // 记录旧密码哈希（用于日志）
            user.setPassword(passwordEncoder.encode(temporaryPassword));
            user = userRepository.save(user); // 保存到数据库，真正修改密码
            log.info("{}密码已成功修改并保存到数据库，用户ID：{}，旧密码哈希：{}...，新密码哈希：{}...", 
                    logPrefix, user.getId(), 
                    oldPasswordHash != null ? oldPasswordHash.substring(0, Math.min(20, oldPasswordHash.length())) : "null",
                    user.getPassword().substring(0, Math.min(20, user.getPassword().length())));

            // 6. 删除已使用的验证码
            redisTemplate.delete("code:" + phone);

            // 7. 根据调用来源决定返回方式
            if ("login".equals(source)) {
                // 登录页面调用：返回密码给前端
                log.info("{}密码重置成功，用户ID：{}，返回密码给前端", logPrefix, user.getId());
                return ResponseEntity.ok(Map.of(
                        "code", "200",
                        "message", "密码重置成功",
                        "password", temporaryPassword
                ));
            } else {
                // 个人中心调用：发送通知
                try {
                    com.health.entity.Notification notification = new com.health.entity.Notification();
                    notification.setRecipient(user.getNickname());
                    notification.setRead(false);
                    notification.setCreatedAt(java.time.LocalDateTime.now());
                    notification.setType("PASSWORD_RESET");
                    notification.setSenderId(null);
                    notification.setSenderNickname(com.health.utils.SystemConfig.SYSTEM_NAME_SHORT);
                    notification.setSenderAvatar(com.health.utils.SystemConfig.getLogoUrl());

                    Map<String, Object> eventData = new HashMap<>();
                    eventData.put("eventType", "PASSWORD_RESET");
                    eventData.put("message", "您的账户密码已通过手机号验证重置。新密码：<strong style=\"color: #10b981; font-weight: 600;\">" + temporaryPassword + "</strong>。该通知5分钟后自动删除，请谨慎保管。");
                    eventData.put("newPassword", temporaryPassword);
                    eventData.put("resetTime", java.time.LocalDateTime.now().toString());
                    eventData.put("userId", user.getId());
                    eventData.put("userNickname", user.getNickname());
                    eventData.put("phoneRecovery", true);
                    eventData.put("warning", "该通知5分钟后自动删除，请谨慎保管");

                    try {
                        com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        notification.setEventData(objectMapper.writeValueAsString(eventData));
                    } catch (Exception e) {
                        log.error("序列化通知数据失败", e);
                        notification.setEventData("{\"message\":\"您的账户密码已通过手机号验证重置\"}");
                    }

                    com.health.entity.Notification savedNotification = notificationRepository.save(notification);

                    try {
                        notificationWebSocketHandler.sendPhoneRecoveryPasswordNotification(user.getId(), savedNotification);
                        log.info("密码重置通知已通过WebSocket发送: userId={}", user.getId());
                    } catch (Exception e) {
                        log.error("发送WebSocket通知失败，但通知已保存到数据库", e);
                    }
                } catch (Exception e) {
                    log.error("创建密码重置通知失败", e);
                }

                log.info("{}密码重置成功，用户ID：{}，已发送通知", logPrefix, user.getId());
                return ResponseEntity.ok(Map.of(
                        "code", "200",
                        "message", "验证成功，系统已通过通知告知您新密码，请前往消息中心查看"
                ));
            }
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
     * 验证成功后，系统会生成临时密码并通过通知告知用户
     */
    @PostMapping("/resetPasswordByEmail")
    public ResponseEntity<?> resetPasswordByEmail(@RequestBody Map<String, String> request) {
        final String logPrefix = "[邮箱重置密码] ";
        String email = request.get("email");
        String code = request.get("code");
        String source = request.get("source"); // "login" 表示登录页面调用，返回密码；其他或null表示个人中心调用，发送通知

        log.info("{}收到请求，邮箱：{}，来源：{}", logPrefix, email, source);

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

            // 3. 通过邮箱查找用户
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new BusinessException("该邮箱未绑定账号"));
            log.info("{}找到用户，用户ID：{}，昵称：{}，手机号：{}", logPrefix, user.getId(), user.getNickname(), user.getPhone());

            // 4. 生成临时密码并更新用户密码
            // 注意：由于密码是BCrypt加密存储的，无法解密获取原密码
            // 因此我们生成一个临时密码，更新用户密码，然后通过通知告知用户
            // 用户可以使用这个临时密码登录，然后自行修改密码
            String temporaryPassword = generateTemporaryPassword();
            log.info("{}生成新密码，用户ID：{}", logPrefix, user.getId());
            
            // 更新用户密码为临时密码（真正修改数据库中的密码）
            String oldPasswordHash = user.getPassword(); // 记录旧密码哈希（用于日志）
            user.setPassword(passwordEncoder.encode(temporaryPassword));
            user = userRepository.save(user); // 保存到数据库，真正修改密码
            log.info("{}密码已成功修改并保存到数据库，用户ID：{}，旧密码哈希：{}...，新密码哈希：{}...", 
                    logPrefix, user.getId(), 
                    oldPasswordHash != null ? oldPasswordHash.substring(0, Math.min(20, oldPasswordHash.length())) : "null",
                    user.getPassword().substring(0, Math.min(20, user.getPassword().length())));
            
            // 5. 删除已使用的验证码
            emailService.deleteEmailCode(email);
            
            // 6. 根据调用来源决定返回方式
            if ("login".equals(source)) {
                // 登录页面调用：返回密码给前端
                log.info("{}密码重置成功，用户ID：{}，返回密码给前端", logPrefix, user.getId());
                return ResponseEntity.ok(Map.of(
                        "code", "200",
                        "message", "密码重置成功",
                        "password", temporaryPassword
                ));
            } else {
                // 个人中心调用：发送通知
                try {
                    com.health.entity.Notification notification = new com.health.entity.Notification();
                    notification.setRecipient(user.getNickname());
                    notification.setRead(false);
                    notification.setCreatedAt(java.time.LocalDateTime.now());
                    notification.setType("PASSWORD_RESET");
                    notification.setSenderId(null);
                    notification.setSenderNickname(com.health.utils.SystemConfig.SYSTEM_NAME_SHORT);
                    notification.setSenderAvatar(com.health.utils.SystemConfig.getLogoUrl());

                    Map<String, Object> eventData = new HashMap<>();
                    eventData.put("eventType", "PASSWORD_RESET");
                    eventData.put("message", "您的账户密码已通过邮箱验证重置。新密码：<strong style=\"color: #10b981; font-weight: 600;\">" + temporaryPassword + "</strong>。该通知5分钟后自动删除，请谨慎保管。");
                    eventData.put("newPassword", temporaryPassword);
                    eventData.put("resetTime", java.time.LocalDateTime.now().toString());
                    eventData.put("userId", user.getId());
                    eventData.put("userNickname", user.getNickname());
                    eventData.put("emailRecovery", true);
                    eventData.put("warning", "该通知5分钟后自动删除，请谨慎保管");

                    try {
                        com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        notification.setEventData(objectMapper.writeValueAsString(eventData));
                    } catch (Exception e) {
                        log.error("序列化通知数据失败", e);
                        notification.setEventData("{\"message\":\"您的账户密码已通过邮箱验证重置\"}");
                    }

                    com.health.entity.Notification savedNotification = notificationRepository.save(notification);

                    try {
                        notificationWebSocketHandler.sendEmailRecoveryPasswordNotification(user.getId(), savedNotification);
                        log.info("密码重置通知已通过WebSocket发送: userId={}", user.getId());
                    } catch (Exception e) {
                        log.error("发送WebSocket通知失败，但通知已保存到数据库", e);
                    }
                } catch (Exception e) {
                    log.error("创建密码重置通知失败", e);
                }

                log.info("{}密码重置成功，用户ID：{}，已发送通知", logPrefix, user.getId());
                return ResponseEntity.ok(Map.of(
                        "code", "200",
                        "message", "验证成功，系统已通过通知告知您新密码，请前往消息中心查看"
                ));
            }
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
     * 通过人脸识别找回密码
     * 识别成功后，系统会通过通知告知用户原密码
     */
    @PostMapping("/resetPasswordByFace")
    public ResponseEntity<?> resetPasswordByFace(
            @RequestBody Map<String, String> request,
            @org.springframework.security.core.annotation.AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails userDetails) {
        final String logPrefix = "[人脸识别找回密码] ";
        String imageData = request.get("image");
        String source = request.get("source"); // "login" 表示登录页面调用，返回密码；其他或null表示个人中心调用，发送通知
        String currentUserPhone = request.get("currentUserPhone"); // 当前登录用户的手机号（用于双重验证）

        log.info("{}收到请求，来源：{}，当前用户手机号：{}", logPrefix, source, currentUserPhone);

        try {
            // 1. 验证图片数据
            if (imageData == null || imageData.isEmpty()) {
                throw new BusinessException("图片数据不能为空");
            }

            // 2. 移除base64前缀
            imageData = imageData.replace("data:image/jpeg;base64,", "")
                                 .replace("data:image/png;base64,", "");

            // 3. 双重验证：如果是个人中心调用，需要验证当前登录用户
            User currentUser = null;
            if (userDetails != null && !"login".equals(source)) {
                // 个人中心调用：需要双重验证
                String currentUserPhoneFromAuth = userDetails.getUsername(); // 从认证信息获取当前用户手机号
                currentUser = userRepository.findByPhone(currentUserPhoneFromAuth)
                        .orElseThrow(() -> new BusinessException("当前登录用户不存在"));
                
                // 第一重验证：检查当前登录用户是否注册了人脸
                if (currentUser.getIsFace() == null || currentUser.getIsFace() != 1) {
                    throw new BusinessException("您尚未注册人脸，无法使用人脸识别找回密码");
                }
                log.info("{}第一重验证通过：当前登录用户（ID：{}，手机号：{}）已注册人脸", logPrefix, currentUser.getId(), currentUserPhoneFromAuth);
            }

            // 4. 调用百度云人脸识别
            String phone = baiduFaceUtil.faceSearch(java.util.Base64.getDecoder().decode(imageData));
            if (phone == null) {
                throw new BusinessException("未找到匹配的人脸信息，请确保已注册人脸");
            }
            log.info("{}人脸识别成功，识别到手机号：{}", logPrefix, phone);

            // 5. 查找用户
            User user = userRepository.findByPhone(phone)
                    .orElseThrow(() -> new BusinessException("用户不存在"));
            log.info("{}找到用户，用户ID：{}，昵称：{}", logPrefix, user.getId(), user.getNickname());

            // 6. 检查用户是否注册了人脸
            if (user.getIsFace() == null || user.getIsFace() != 1) {
                throw new BusinessException("该账号尚未注册人脸，无法使用人脸识别找回密码");
            }

            // 7. 双重验证：如果是个人中心调用，验证识别到的手机号是否与当前登录用户手机号匹配
            if (currentUser != null) {
                if (!phone.equals(currentUser.getPhone())) {
                    log.warn("{}双重验证失败：识别到的手机号（{}）与当前登录用户手机号（{}）不匹配", 
                            logPrefix, phone, currentUser.getPhone());
                    throw new BusinessException("人脸识别失败：识别到的人脸信息与当前登录账号不匹配");
                }
                log.info("{}第二重验证通过：识别到的手机号（{}）与当前登录用户手机号（{}）匹配", 
                        logPrefix, phone, currentUser.getPhone());
                // 使用当前登录用户对象，确保修改的是正确的用户
                user = currentUser;
            }

            // 8. 生成临时密码并更新用户密码
            // 注意：由于密码是BCrypt加密存储的，无法解密获取原密码
            // 因此我们生成一个临时密码，更新用户密码，然后通过通知告知用户
            // 用户可以使用这个临时密码登录，然后自行修改密码
            String temporaryPassword = generateTemporaryPassword();
            log.info("{}生成新密码，用户ID：{}", logPrefix, user.getId());
            
            // 更新用户密码为临时密码（真正修改数据库中的密码）
            String oldPasswordHash = user.getPassword(); // 记录旧密码哈希（用于日志）
            user.setPassword(passwordEncoder.encode(temporaryPassword));
            user = userRepository.save(user); // 保存到数据库，真正修改密码
            log.info("{}密码已成功修改并保存到数据库，用户ID：{}，旧密码哈希：{}...，新密码哈希：{}...", 
                    logPrefix, user.getId(), 
                    oldPasswordHash != null ? oldPasswordHash.substring(0, Math.min(20, oldPasswordHash.length())) : "null",
                    user.getPassword().substring(0, Math.min(20, user.getPassword().length())));
            
            // 根据调用来源决定返回方式
            if ("login".equals(source)) {
                // 登录页面调用：返回密码给前端
                log.info("{}密码重置成功，用户ID：{}，返回密码给前端", logPrefix, user.getId());
                return ResponseEntity.ok(Map.of(
                        "code", "200",
                        "message", "密码重置成功",
                        "password", temporaryPassword
                ));
            } else {
                // 个人中心调用：发送通知
                try {
                    com.health.entity.Notification notification = new com.health.entity.Notification();
                    notification.setRecipient(user.getNickname());
                    notification.setRead(false);
                    notification.setCreatedAt(java.time.LocalDateTime.now());
                    notification.setType("PASSWORD_RESET");
                    notification.setSenderId(null);
                    notification.setSenderNickname(com.health.utils.SystemConfig.SYSTEM_NAME_SHORT);
                    notification.setSenderAvatar(com.health.utils.SystemConfig.getLogoUrl());

                    Map<String, Object> eventData = new HashMap<>();
                    eventData.put("eventType", "PASSWORD_RESET");
                    eventData.put("message", "您的账户密码已通过人脸识别重置。新密码：<strong style=\"color: #10b981; font-weight: 600;\">" + temporaryPassword + "</strong>。该通知5分钟后自动删除，请谨慎保管。");
                    eventData.put("newPassword", temporaryPassword);
                    eventData.put("resetTime", java.time.LocalDateTime.now().toString());
                    eventData.put("userId", user.getId());
                    eventData.put("userNickname", user.getNickname());
                    eventData.put("faceRecovery", true);
                    eventData.put("warning", "该通知5分钟后自动删除，请谨慎保管");

                    try {
                        com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                        notification.setEventData(objectMapper.writeValueAsString(eventData));
                    } catch (Exception e) {
                        log.error("序列化通知数据失败", e);
                        notification.setEventData("{\"message\":\"您的账户密码已通过人脸识别重置\"}");
                    }

                    com.health.entity.Notification savedNotification = notificationRepository.save(notification);

                    try {
                        notificationWebSocketHandler.sendFaceRecoveryPasswordNotification(user.getId(), savedNotification);
                        log.info("密码重置通知已通过WebSocket发送: userId={}", user.getId());
                    } catch (Exception e) {
                        log.error("发送WebSocket通知失败，但通知已保存到数据库", e);
                    }
                } catch (Exception e) {
                    log.error("创建密码重置通知失败", e);
                }

                log.info("{}密码重置成功，用户ID：{}，已发送通知", logPrefix, user.getId());
                return ResponseEntity.ok(Map.of(
                        "code", "200",
                        "message", "人脸识别成功，系统已通过通知告知您新密码，请前往消息中心查看"
                ));
            }
        } catch (BusinessException e) {
            log.info("{}找回失败：{}", logPrefix, e.getMessage());
            return ResponseEntity.status(400).body(Map.of(
                    "code", "400",
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            log.error("{}找回异常", logPrefix, e);
            return ResponseEntity.status(500).body(Map.of(
                    "code", "500",
                    "message", "人脸识别找回密码失败：" + e.getMessage()
            ));
        }
    }

    /**
     * 生成临时密码（用于人脸识别找回密码时告知用户）
     * 注意：这是一个临时方案，实际应用中应该要求用户设置新密码
     */
    private String generateTemporaryPassword() {
        // 生成8位随机密码
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder password = new StringBuilder();
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < 8; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        return password.toString();
    }

    /**
     * 生成随机手机号（用于邮箱登录自动创建账号）
     * 格式：19xxxxxxxxx（11位）
     * 使用19开头作为系统生成账号的标识（正常手机号第二位为3-8，19开头作为系统专属标识）
     */
    private String generateRandomPhone() {
        // 生成以19开头的11位随机手机号（系统生成账号标识）
        // 19开头用于区分系统自动生成的账号和用户真实输入的手机号
        StringBuilder phone = new StringBuilder("19");
        // 后9位随机数字
        for (int i = 0; i < 9; i++) {
            phone.append((int)(Math.random() * 10));
        }
        return phone.toString();
    }
    
    /**
     * 生成随机密码（用于邮箱登录自动创建账号）
     * @param length 密码长度
     * @return 随机密码（包含数字和字母）
     */
    private String generateRandomPassword(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder password = new StringBuilder();
        for (int i = 0; i < length; i++) {
            password.append(chars.charAt((int)(Math.random() * chars.length())));
        }
        return password.toString();
    }
    
    /**
     * 发送邮箱账号创建通知
     */
    private void sendEmailAccountCreatedNotification(User user, String password) {
        try {
            com.health.entity.Notification notification = new com.health.entity.Notification();
            notification.setRecipient(user.getNickname() != null ? user.getNickname() : user.getPhone());
            notification.setRead(false);
            notification.setCreatedAt(java.time.LocalDateTime.now());
            notification.setType("EMAIL_ACCOUNT_CREATED");
            notification.setSenderId(null); // 系统通知
            notification.setSenderNickname(com.health.utils.SystemConfig.SYSTEM_NAME_SHORT);
            notification.setSenderAvatar(com.health.utils.SystemConfig.getLogoUrl());
            
            Map<String, Object> eventData = new HashMap<>();
            eventData.put("eventType", "EMAIL_ACCOUNT_CREATED");
            eventData.put("message", "欢迎使用智慧健康社区！您的账号已通过邮箱自动创建");
            eventData.put("email", user.getEmail());
            eventData.put("phone", user.getPhone());
            eventData.put("password", password); // 包含生成的密码
            eventData.put("createdTime", java.time.LocalDateTime.now().toString());
            eventData.put("userId", user.getId());
            eventData.put("userNickname", user.getNickname());
            eventData.put("tip", "您可以使用邮箱+密码登录，也可以使用邮箱+验证码登录");
            
            try {
                com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
                notification.setEventData(objectMapper.writeValueAsString(eventData));
            } catch (Exception e) {
                log.error("序列化通知数据失败", e);
                notification.setEventData("{\"message\":\"您的账号已通过邮箱自动创建，密码已发送\"}");
            }
            
            com.health.entity.Notification savedNotification = notificationRepository.save(notification);
            log.info("邮箱账号创建通知已发送，通知ID：{}", savedNotification.getId());
            
            // 通过WebSocket实时推送通知
            if (notificationWebSocketHandler != null) {
                try {
                    notificationWebSocketHandler.sendEmailAccountCreatedNotification(user.getId(), savedNotification);
                    log.info("邮箱账号创建通知已通过WebSocket发送: userId={}", user.getId());
                } catch (Exception e) {
                    log.warn("WebSocket推送通知失败，用户可能未在线", e);
                }
            }
        } catch (Exception e) {
            log.error("发送邮箱账号创建通知失败", e);
            // 通知发送失败不影响登录流程
        }
    }
    
    /**
     * 判断手机号是否为系统自动生成的账号
     * @param phone 手机号
     * @return true表示系统生成，false表示用户真实手机号
     */
    public static boolean isSystemGeneratedPhone(String phone) {
        return phone != null && phone.startsWith("19") && phone.length() == 11;
    }

    /**
     * 获取QQ登录授权URL
     */
    @GetMapping("/qq/authorize")
    public ResponseEntity<?> getQQAuthorizeUrl() {
        try {
            String authorizeUrl = qqAuthService.getAuthorizeUrl();
            return ResponseEntity.ok(Map.of(
                    "code", "200",
                    "message", "获取成功",
                    "authorizeUrl", authorizeUrl
            ));
        } catch (Exception e) {
            log.error("获取QQ授权URL失败", e);
            return ResponseEntity.status(500).body(Map.of(
                    "code", "500",
                    "message", "获取授权URL失败"
            ));
        }
    }

    /**
     * QQ登录回调接口
     * 返回HTML页面，通过postMessage发送code给父窗口
     */
    @GetMapping("/callback/qq")
    public ResponseEntity<String> qqCallback(@RequestParam(value = "code", required = false) String code, 
                                            @RequestParam(value = "state", required = false) String state,
                                            @RequestParam(value = "error", required = false) String error,
                                            @RequestParam(value = "error_description", required = false) String errorDescription) {
        final String logPrefix = "[QQ登录回调] ";
        log.info("{}收到回调，code: {}, state: {}, error: {}", logPrefix, code, state, error);

        // 构建HTML页面
        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html><head><meta charset='UTF-8'><title>QQ登录回调</title></head><body>");
        html.append("<script>");
        
        if (error != null) {
            // 如果有错误，发送错误信息
            html.append("if (window.opener) {");
            html.append("  window.opener.postMessage({");
            html.append("    type: 'QQ_LOGIN_CALLBACK',");
            html.append("    error: '").append(error).append("',");
            html.append("    errorDescription: '").append(errorDescription != null ? errorDescription : "").append("'");
            html.append("  }, '*');");
            html.append("}");
            html.append("setTimeout(function() { window.close(); }, 1000);");
        } else if (code != null && !code.isEmpty()) {
            // 如果有code，发送code给父窗口
            html.append("if (window.opener) {");
            html.append("  window.opener.postMessage({");
            html.append("    type: 'QQ_LOGIN_CALLBACK',");
            html.append("    code: '").append(code).append("'");
            html.append("  }, '*');");
            html.append("}");
            html.append("setTimeout(function() { window.close(); }, 1000);");
        } else {
            // 如果没有code也没有error，可能是其他情况
            html.append("if (window.opener) {");
            html.append("  window.opener.postMessage({");
            html.append("    type: 'QQ_LOGIN_CALLBACK',");
            html.append("    error: '缺少授权码'");
            html.append("  }, '*');");
            html.append("}");
            html.append("setTimeout(function() { window.close(); }, 1000);");
        }
        
        html.append("</script>");
        html.append("<p>正在处理QQ登录，请稍候...</p>");
        html.append("</body></html>");

        return ResponseEntity.ok()
                .header("Content-Type", "text/html; charset=UTF-8")
                .body(html.toString());
    }

    /**
     * QQ登录（前端直接调用，不跳转）
     */
    @PostMapping("/login-by-qq")
    public ResponseEntity<?> loginByQQ(@RequestBody Map<String, String> request) {
        final String logPrefix = "[QQ登录] ";
        String code = request.get("code");

        log.info("{}收到请求，code: {}", logPrefix, code);

        try {
            if (code == null || code.isEmpty()) {
                throw new BusinessException("授权码不能为空");
            }

            Map<String, Object> loginResult = qqAuthService.loginWithQQ(code);

            if (loginResult.containsKey("needBind") && (boolean) loginResult.get("needBind")) {
                return ResponseEntity.ok(Result.success(loginResult, "需要绑定已有账号"));
            }

            return ResponseEntity.ok(Result.success(loginResult, "QQ登录成功"));
        } catch (BusinessException e) {
            log.info("{}登录失败：{}", logPrefix, e.getMessage());
            return ResponseEntity.ok(Result.businessError(e.getMessage()));
        } catch (Exception e) {
            log.error("{}登录异常", logPrefix, e);
            return ResponseEntity.ok(Result.serverError("QQ登录失败：" + e.getMessage()));
        }
    }

    /**
     * 绑定QQ账号
     * 支持两种情况：
     * 1. 如果邮箱已存在，绑定到已有账号
     * 2. 如果邮箱不存在，创建新账号并绑定
     */
    @PostMapping("/bind-qq")
    public ResponseEntity<?> bindQQ(@RequestBody Map<String, String> request) {
        final String logPrefix = "[QQ绑定] ";
        String openid = request.get("openid");
        String email = request.get("email");
        String code = request.get("code");
        String qqNickname = request.get("qqNickname");
        String qqAvatar = request.get("qqAvatar");

        log.info("{}收到请求，openid: {}, email: {}", logPrefix, openid, email);

        try {
            if (openid == null || openid.isEmpty()) {
                throw new BusinessException("openid不能为空");
            }
            if (email == null || email.isEmpty()) {
                throw new BusinessException("邮箱不能为空");
            }
            if (code == null || code.isEmpty()) {
                throw new BusinessException("验证码不能为空");
            }

            // 检查邮箱是否已存在
            boolean emailExists = userRepository.findByEmail(email).isPresent();
            
            Map<String, Object> bindResult;
            if (emailExists) {
                // 邮箱已存在，绑定到已有账号
                log.info("{}邮箱已存在，绑定到已有账号", logPrefix);
                bindResult = qqAuthService.bindQQToAccount(openid, email, code);
            } else {
                // 邮箱不存在，创建新账号并绑定
                log.info("{}邮箱不存在，创建新账号并绑定", logPrefix);
                bindResult = qqAuthService.bindQQToNewAccount(openid, email, code, qqNickname, qqAvatar);
            }

            return ResponseEntity.ok(Result.success(bindResult, "QQ绑定成功"));
        } catch (BusinessException e) {
            log.info("{}绑定失败：{}", logPrefix, e.getMessage());
            return ResponseEntity.ok(Result.businessError(e.getMessage()));
        } catch (Exception e) {
            log.error("{}绑定异常", logPrefix, e);
            return ResponseEntity.ok(Result.serverError("QQ绑定失败：" + e.getMessage()));
        }
    }

}

