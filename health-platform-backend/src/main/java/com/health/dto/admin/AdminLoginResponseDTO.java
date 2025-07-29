package com.health.dto.admin;

import com.health.dto.UserDTO;
import com.health.entity.Admin.Admin;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @Author: 黄日盛
 * @ClassName: AdminLoginRequest
 * @Description: 管理端登录信息回应
 * @Date: 2025-07-29 10:09
 * @Version: 1.0
 */
@Data // 添加@Data注解生成无参构造函数和getter/setter
@AllArgsConstructor // 保留全参构造函数
public class AdminLoginResponseDTO {
    private String token;
    private Admin admin; // 使用精简的DTO
}