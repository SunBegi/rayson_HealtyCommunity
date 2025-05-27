package com.health.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * @Author: 黄日盛
 * @ClassName: CaptchaService
 * @Description: 生成图片验证码、存储验证码到Redis
 * @Date: 2025-03-21 22:18
 * @Version: 1.0
 */
@Configuration
@ConfigurationProperties(prefix = "captcha")
@Data
class CaptchaConfig {
    private int width = 120;
    private int height = 40;
    private int codeLength = 4;
    private int lineCount = 20;
    private String chars = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    private String redisKeyPrefix = "CAPTCHA:";
}

@Service
public class CaptchaService {
    private static final Logger log = LoggerFactory.getLogger(CaptchaService.class);

    private final CaptchaConfig config;
    private final ThreadLocalRandom random = ThreadLocalRandom.current();
    private final RedisTemplate<String, String> redisTemplate;

    public CaptchaService(RedisTemplate<String, String> redisTemplate,
                          CaptchaConfig config) {
        this.redisTemplate = redisTemplate;
        this.config = config;
    }

    /**
     * 生成验证码并存储到Redis
     *
     * @param key 验证码键值
     * @return 验证码图片
     */
    @Transactional
    public CaptchaVO generateCaptcha(String key) {
        try {
            String code = generateRandomCode();
            BufferedImage image = generateImage(code);

            // 存储到Redis（添加过期时间）
            redisTemplate.opsForValue().set(
                    config.getRedisKeyPrefix() + key,
                    code,
                    5, TimeUnit.MINUTES
            );

            log.info("生成验证码成功，键值：{}", key);
            return new CaptchaVO(code, image);
        } catch (Exception e) {
            log.error("生成验证码失败", e);
            throw new RuntimeException("生成验证码失败");
        }
    }

    private String generateRandomCode() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < config.getCodeLength(); i++) {
            sb.append(config.getChars().charAt(
                    random.nextInt(config.getChars().length())
            ));
        }
        return sb.toString();
    }

    private BufferedImage generateImage(String code) {
        BufferedImage image = new BufferedImage(
                config.getWidth(),
                config.getHeight(),
                BufferedImage.TYPE_INT_RGB
        );
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, config.getWidth(), config.getHeight());

            drawCode(g, code);
            drawInterferenceLines(g);
        } finally {
            g.dispose();
        }
        return image;
    }

    private void drawCode(Graphics2D g, String code) {
        g.setFont(new Font("Arial", Font.BOLD, 30));
        for (int i = 0; i < code.length(); i++) {
            g.setColor(new Color(
                    random.nextInt(150),
                    random.nextInt(150),
                    random.nextInt(150)
            ));
            g.drawString(
                    String.valueOf(code.charAt(i)),
                    20 + i * 25,
                    30 + random.nextInt(8)
            );
        }
    }

    private void drawInterferenceLines(Graphics2D g) {
        for (int i = 0; i < config.getLineCount(); i++) {
            int x1 = random.nextInt(config.getWidth());
            int y1 = random.nextInt(config.getHeight());
            int x2 = random.nextInt(config.getWidth());
            int y2 = random.nextInt(config.getHeight());

            g.setColor(getRandomColor());
            g.drawLine(x1, y1, x2, y2);
        }
    }

    private Color getRandomColor() {
        return new Color(
                random.nextInt(200),
                random.nextInt(200),
                random.nextInt(200)
        );
    }

    @Data
    @AllArgsConstructor
    public static class CaptchaVO {
        private String code;
        private BufferedImage image;
    }
}