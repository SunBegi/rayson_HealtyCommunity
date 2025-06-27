package com.health.controller.user;

import cn.hutool.core.util.StrUtil;
import com.health.service.CaptchaService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import java.io.IOException;

@RestController
@RequestMapping("/api/auth")
public class CaptchaController {

    @Autowired
    private CaptchaService captchaService;

    /**
     * 生成验证码图片
     * @param key 客户端生成的唯一标识（建议使用UUID）
     * @param response 响应对象
     */
    @GetMapping("/captcha")
    public void generateCaptcha(
            @RequestParam(required = false) String key,
            HttpServletResponse response) {
        try {
            // 设置 CORS 头
            response.setHeader("Access-Control-Allow-Origin", "http://localhost:5173");
            response.setHeader("Access-Control-Allow-Credentials", "true");
            if (StrUtil.isBlank(key)) {
                throw new RuntimeException("验证码标识不能为空");
            }

            CaptchaService.CaptchaVO captcha = captchaService.generateCaptcha(key);

            response.setContentType("image/png");
            response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setDateHeader("Expires", 0);

            ImageIO.write(captcha.getImage(), "png", response.getOutputStream());
        } catch (IOException e) {
            throw new RuntimeException("验证码生成失败", e);
        }
    }
}