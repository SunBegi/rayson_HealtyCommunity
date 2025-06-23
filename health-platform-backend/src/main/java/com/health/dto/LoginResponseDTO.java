package com.health.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data // 添加@Data注解生成无参构造函数和getter/setter
@AllArgsConstructor // 保留全参构造函数
public class LoginResponseDTO {
    private String token;
    private UserDTO user; // 使用精简的DTO
}