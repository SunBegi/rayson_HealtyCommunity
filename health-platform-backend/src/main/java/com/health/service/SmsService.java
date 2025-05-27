package com.health.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * @Author: 黄日盛
 * @ClassName: SmsService
 * @Description: 实现验证码服务类
 * @Date: 2025-03-20 19:45
 * @Version: 1.0
 */
@Service
public class SmsService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    // 发送验证码（模拟实现）
    public String sendCode(String phone) {
        // 1. 生成随机6位验证码
        String code = String.valueOf((int) ((Math.random() * 9 + 1) * 100000));

        // 2. 模拟发送短信（实际需调用第三方短信服务）
        System.out.println("发送验证码：" + code + " 到手机号：" + phone);

        // 3. 存储验证码到Redis，有效期5分钟
        redisTemplate.opsForValue().set("code:" + phone, code, 5, TimeUnit.MINUTES);

        // 4. 返回验证码（开发环境调试用）
        return code;
    }

    // 校验验证码
    public boolean validateCode(String phone, String code) {
        // 1. 从Redis获取验证码
        String storedCode = redisTemplate.opsForValue().get("code:" + phone);

        // 2. 验证码不存在或已过期
        if (storedCode == null) {
            return false;
        }

        // 3. 验证码匹配
        return storedCode.equals(code);
    }
}