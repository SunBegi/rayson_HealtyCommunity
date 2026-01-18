package com.health.controller.user;

import cn.hutool.core.util.StrUtil;
import com.health.service.CaptchaService;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import java.io.IOException;

@RestController
@RequestMapping("/api/auth")
public class CaptchaController {

    private static final Logger log = LoggerFactory.getLogger(CaptchaController.class);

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
            response.setHeader("Access-Control-Allow-Origin", "*");
            response.setHeader("Access-Control-Allow-Credentials", "true");
            
            // 验证key参数
            if (StrUtil.isBlank(key)) {
                log.warn("验证码生成失败：key参数为空");
                response.setStatus(HttpStatus.BAD_REQUEST.value());
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":\"400\",\"message\":\"验证码标识不能为空\"}");
                return;
            }

            // 生成验证码
            CaptchaService.CaptchaVO captcha = captchaService.generateCaptcha(key);

            // 设置响应头
            response.setContentType("image/png");
            response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setDateHeader("Expires", 0);

            // 输出图片
            ImageIO.write(captcha.getImage(), "png", response.getOutputStream());
            log.debug("验证码生成成功，key: {}", key);
        } catch (IOException e) {
            log.error("验证码生成失败，IO异常", e);
            try {
                if (!response.isCommitted()) {
                    response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":\"500\",\"message\":\"验证码生成失败\"}");
                }
            } catch (IOException ex) {
                log.error("写入错误响应失败", ex);
            }
        } catch (Exception e) {
            log.error("验证码生成失败，未知异常", e);
            try {
                if (!response.isCommitted()) {
                    response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":\"500\",\"message\":\"验证码生成失败：" + e.getMessage() + "\"}");
                }
            } catch (IOException ex) {
                log.error("写入错误响应失败", ex);
            }
        }
    }
}