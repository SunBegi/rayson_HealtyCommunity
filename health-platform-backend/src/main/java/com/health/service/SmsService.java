package com.health.service;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.health.entity.SystemConfig;
import com.health.repository.SystemConfigRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Base64;

/**
 * @Author: 黄日盛
 * @ClassName: SmsService
 * @Description: 实现验证码服务类（支持模拟和真实短信）
 * @Date: 2025-03-20 19:45
 * @Version: 1.0
 */
@Slf4j
@Service
public class SmsService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private SystemConfigRepository systemConfigRepository;

    // 阿里云短信配置（从application.yml读取）
    @Value("${aliyun.sms.enabled:false}")
    private boolean smsEnabled; // 是否启用真实短信服务

    @Value("${aliyun.sms.access-key-id:}")
    private String accessKeyId;

    @Value("${aliyun.sms.access-key-secret:}")
    private String accessKeySecret;

    @Value("${aliyun.sms.sign-name:智慧健康社区}")
    private String signName; // 短信签名（需要与阿里云申请的签名一致）

    @Value("${aliyun.sms.template-code:}")
    private String templateCode; // 短信模板CODE（审核通过后获得）

    @Value("${aliyun.sms.use-sms-auth:true}")
    private boolean useSmsAuth; // true=使用短信认证服务API, false=使用传统短信服务API

    @Value("${aliyun.sms.scheme-name:}")
    private String schemeName; // 号码认证方案名称（可选）

    /**
     * 发送验证码（双重保护机制：先尝试真实短信，失败则自动降级到模拟模式）
     * @param phone 手机号
     * @return 验证码（开发环境返回，生产环境不返回）
     */
    public String sendCode(String phone) {
        SmsCodeResult result = sendCodeWithResult(phone);
        return result.getCode();
    }

    /**
     * 发送验证码并返回结果（包含是否使用真实短信的标记）
     * @param phone 手机号
     * @return 验证码结果（包含验证码和是否使用真实短信）
     */
    public SmsCodeResult sendCodeWithResult(String phone) {
        // 1. 生成随机6位验证码
        String code = String.valueOf((int) ((Math.random() * 9 + 1) * 100000));
        
        // 记录验证码日志（仅后端日志，开发调试用）
        log.info("📱 生成验证码：{} 发送到手机号：{}", code, phone);

        // 2. 存储验证码到Redis，有效期5分钟
        redisTemplate.opsForValue().set("code:" + phone, code, 5, TimeUnit.MINUTES);

        // 3. 检查系统配置：是否启用真实短信
        boolean realSmsEnabled = isRealSmsEnabled();

        // 4. 双重保护机制：先尝试真实短信，失败则自动降级到模拟模式
        boolean realSmsUsed = false;
        if (realSmsEnabled && smsEnabled && !accessKeyId.isEmpty() && !accessKeySecret.isEmpty()) {
            // 尝试使用阿里云发送真实短信
            try {
                sendRealSms(phone, code);
                log.info("✅ 真实短信验证码已发送到手机号：{}", phone);
                realSmsUsed = true;
            } catch (Exception e) {
                // 真实短信发送失败，自动降级到模拟模式
                log.warn("⚠️ 真实短信发送失败，自动降级到模拟模式，手机号：{}，错误：{}", phone, e.getMessage());
                log.info("【模拟短信】发送验证码：{} 到手机号：{}（真实短信发送失败，已自动降级）", code, phone);
                System.out.println("【模拟短信】发送验证码：" + code + " 到手机号：" + phone + "（真实短信发送失败，已自动降级）");
                realSmsUsed = false;
            }
        } else {
            // 配置未启用，直接使用模拟模式
            log.info("【模拟短信】发送验证码：{} 到手机号：{}（短信服务未启用或系统配置已关闭）", code, phone);
            System.out.println("【模拟短信】发送验证码：" + code + " 到手机号：" + phone);
            realSmsUsed = false;
        }

        // 5. 返回结果
        return new SmsCodeResult(code, realSmsUsed);
    }

    /**
     * 检查系统配置：是否启用真实短信
     * @return true-启用真实短信，false-使用系统生成验证码
     */
    private boolean isRealSmsEnabled() {
        try {
            Optional<SystemConfig> configOpt = systemConfigRepository.findByConfigKey("sms.real.enabled");
            if (configOpt.isPresent()) {
                String value = configOpt.get().getConfigValue();
                return "true".equalsIgnoreCase(value) || "1".equals(value);
            }
            // 如果配置不存在，默认返回true（启用真实短信）
            return true;
        } catch (Exception e) {
            log.error("读取系统配置失败，使用默认值（启用真实短信）", e);
            return true;
        }
    }

    /**
     * 验证码发送结果
     */
    public static class SmsCodeResult {
        private String code;
        private boolean realSmsUsed;

        public SmsCodeResult(String code, boolean realSmsUsed) {
            this.code = code;
            this.realSmsUsed = realSmsUsed;
        }

        public String getCode() {
            return code;
        }

        public boolean isRealSmsUsed() {
            return realSmsUsed;
        }
    }

    /**
     * 使用阿里云发送真实短信
     * @param phone 手机号
     * @param code 验证码
     */
    private void sendRealSms(String phone, String code) throws Exception {
        if (useSmsAuth) {
            // 使用短信认证服务API（号码认证服务）
            sendSmsVerifyCode(phone, code);
        } else {
            // 使用传统短信服务API
            sendTraditionalSms(phone, code);
        }
    }

    /**
     * 使用短信认证服务API发送验证码（号码认证服务）
     * @param phone 手机号
     * @param code 验证码
     */
    private void sendSmsVerifyCode(String phone, String code) throws Exception {
        try {
            // 使用HTTP直接调用号码认证服务API
            String endpoint = "https://dypnsapi.aliyuncs.com";
            String apiVersion = "2017-05-25";
            String action = "SendSmsVerifyCode";
            
            // 构建请求参数
            Map<String, String> params = new HashMap<>();
            params.put("Action", action);
            params.put("Version", apiVersion);
            params.put("PhoneNumber", phone);
            params.put("SignName", signName);
            params.put("TemplateCode", templateCode);
            params.put("TemplateParam", String.format("{\"code\":\"%s\",\"min\":\"%d\"}", code, 5));
            
            // 如果配置了方案名称，添加SchemeName参数
            if (schemeName != null && !schemeName.isEmpty()) {
                params.put("SchemeName", schemeName);
            }
            
            params.put("AccessKeyId", accessKeyId);
            params.put("Format", "JSON");
            params.put("SignatureMethod", "HMAC-SHA1");
            params.put("SignatureVersion", "1.0");
            params.put("SignatureNonce", UUID.randomUUID().toString());
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
            params.put("Timestamp", sdf.format(new Date()));
            
            // 生成签名
            String signature = generateSignature(params, accessKeySecret, "POST");
            params.put("Signature", signature);
            
            // 发送HTTP请求
            String response = sendHttpRequest(endpoint, params);
            log.info("短信认证服务API响应：{}", response);
            
            // 解析响应
            if (response.contains("\"Success\":true") || response.contains("\"Code\":\"OK\"")) {
                log.info("短信发送成功，手机号：{}", phone);
            } else if (response.contains("OFFER_NOT_ORDER_STATUS")) {
                // 未开通服务，抛出异常以触发降级机制
                log.warn("号码认证服务未开通（OFFER_NOT_ORDER_STATUS），将自动降级到模拟模式");
                log.warn("请到阿里云控制台开通'号码认证服务'功能，或使用传统短信服务");
                throw new RuntimeException("号码认证服务未开通（OFFER_NOT_ORDER_STATUS）");
            } else {
                log.error("短信发送失败，响应：{}", response);
                throw new RuntimeException("短信发送失败，响应：" + response);
            }
        } catch (Exception e) {
            log.error("调用短信认证服务API失败", e);
            throw e;
        }
    }

    /**
     * 使用传统短信服务API发送验证码
     * @param phone 手机号
     * @param code 验证码
     */
    private void sendTraditionalSms(String phone, String code) throws Exception {
        // 配置阿里云客户端
        Config config = new Config()
                .setAccessKeyId(accessKeyId)
                .setAccessKeySecret(accessKeySecret)
                .setEndpoint("dysmsapi.aliyuncs.com"); // 短信服务接入点

        Client client = new Client(config);

        // 构建发送请求
        // 模板参数：根据模板内容，需要传递 code 和 min（有效期，单位：分钟）
        String templateParam = String.format("{\"code\":\"%s\",\"min\":\"%d\"}", code, 5);
        SendSmsRequest request = new SendSmsRequest()
                .setPhoneNumbers(phone) // 手机号
                .setSignName(signName) // 短信签名（需要与阿里云申请的签名一致）
                .setTemplateCode(templateCode) // 短信模板CODE
                .setTemplateParam(templateParam); // 模板参数（JSON格式）

        // 发送短信
        SendSmsResponse response = client.sendSms(request);

        // 检查响应
        String responseCode = response.getBody().getCode();
        if (!"OK".equals(responseCode)) {
            String errorMessage = response.getBody().getMessage();
            log.error("阿里云短信发送失败，Code: {}, Message: {}", responseCode, errorMessage);
            throw new RuntimeException("短信发送失败：" + errorMessage);
        }

        log.info("短信发送成功，手机号：{}，请求ID：{}", phone, response.getBody().getRequestId());
    }

    /**
     * 生成阿里云API签名
     */
    private String generateSignature(Map<String, String> params, String secret, String method) throws Exception {
        // 排序参数
        String sortedParams = params.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    try {
                        return percentEncode(e.getKey()) + "=" + percentEncode(e.getValue());
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                })
                .collect(Collectors.joining("&"));
        
        // 构建待签名字符串
        String stringToSign = method + "&" + percentEncode("/") + "&" + percentEncode(sortedParams);
        
        // 计算HMAC-SHA1签名
        Mac mac = Mac.getInstance("HmacSHA1");
        SecretKeySpec keySpec = new SecretKeySpec((secret + "&").getBytes(StandardCharsets.UTF_8), "HmacSHA1");
        mac.init(keySpec);
        byte[] signatureBytes = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));
        
        // Base64编码
        return Base64.getEncoder().encodeToString(signatureBytes);
    }

    /**
     * URL编码
     */
    private String percentEncode(String value) throws Exception {
        return java.net.URLEncoder.encode(value, "UTF-8")
                .replace("+", "%20")
                .replace("*", "%2A")
                .replace("%7E", "~");
    }

    /**
     * 发送HTTP POST请求
     */
    private String sendHttpRequest(String endpoint, Map<String, String> params) throws Exception {
        URL url = new URL(endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        conn.setDoOutput(true);
        
        // 构建请求体
        String requestBody = params.entrySet().stream()
                .map(e -> {
                    try {
                        return percentEncode(e.getKey()) + "=" + percentEncode(e.getValue());
                    } catch (Exception ex) {
                        throw new RuntimeException(ex);
                    }
                })
                .collect(Collectors.joining("&"));
        
        // 发送请求
        try (OutputStream os = conn.getOutputStream()) {
            os.write(requestBody.getBytes(StandardCharsets.UTF_8));
        }
        
        // 读取响应
        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }
        
        return response.toString();
    }

    /**
     * 校验验证码
     * @param phone 手机号
     * @param code 用户输入的验证码
     * @return true-验证码正确，false-验证码错误或已过期
     */
    public boolean validateCode(String phone, String code) {
        // 1. 从Redis获取验证码
        String storedCode = redisTemplate.opsForValue().get("code:" + phone);

        // 2. 验证码不存在或已过期
        if (storedCode == null) {
            log.warn("验证码不存在或已过期，手机号：{}", phone);
            return false;
        }

        // 3. 验证码匹配
        boolean isValid = storedCode.equals(code);
        if (isValid) {
            log.info("验证码验证成功，手机号：{}", phone);
        } else {
            log.warn("验证码错误，手机号：{}，输入：{}，正确：{}", phone, code, storedCode);
        }
        return isValid;
    }
}