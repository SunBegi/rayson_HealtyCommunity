package com.health.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "手机号不能为空")
    private String phone;

    @NotBlank(message = "密码不能为空")
    private String password;
    private String role;

    @JsonAlias({"captchaCode", "code"}) // 支持captchaCode和code两种字段名
    private String code; // 验证码
    
    private String captchaKey; // 验证码key

    private String image;
} 