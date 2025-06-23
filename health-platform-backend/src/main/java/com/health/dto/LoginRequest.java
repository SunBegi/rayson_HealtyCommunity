package com.health.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "手机号不能为空")
    private String phone;

    @NotBlank(message = "密码不能为空")
    private String password;
    private String role;

    @NotBlank(message = "验证码不能为空")
    private String code; // 验证码

    @NotBlank(message = "验证码标识不能为空")
    private String captchaKey; // 验证码key

    private String image;
} 