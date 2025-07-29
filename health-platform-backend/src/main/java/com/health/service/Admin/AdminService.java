package com.health.service.Admin;

import com.health.dto.RegisterRequest;
import com.health.entity.Admin.Admin;
import com.health.entity.User;
import com.health.exception.BusinessException;
import com.health.repository.Admin.AdminRepository;
import com.health.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: AdminService
 * @Description: 管理员服务类
 * @Date: 2025-07-29 09:35
 * @Version: 1.0
 */
@Service
public class AdminService {
    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    // 发送短信验证码
    public void sendSmsCode(String phone) {
        // TODO: 接入短信服务商SDK
        // 这里模拟发送验证码
        System.out.println("向手机号" + phone + "发送验证码: 1234");
    }

    // 用户注册
    @Transactional
    public Admin register(@Valid RegisterRequest request) {
        try {
            // 1. 验证手机号是否已注册
            if (adminRepository.existsByPhone(request.getPhone())) {
                throw new BusinessException("该手机号已注册");
            }

            // 2. 创建用户
            Admin admin = new Admin();
            admin.setPhone(request.getPhone());
            admin.setPassword(passwordEncoder.encode(request.getPassword()));
            admin.setNickname(request.getNickname());

            // 默认注册时用户的属性
            admin.setAvatar("http://localhost:8080/upload/article_2.png");


            // 3. 保存用户
            return adminRepository.save(admin);
        } catch (DataIntegrityViolationException e) {
            // 捕获数据库唯一性约束异常（如手机号重复插入）
            throw new BusinessException("该手机号已注册");
        }
    }

    // 用户登录认证
    public Admin authenticate(String phone, String password) {
        try {
            // 使用 AuthenticationManager 进行认证
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(phone, password)
            );

            // 如果认证成功，返回用户信息
            return adminRepository.findByPhone(phone)
                    .orElseThrow(() -> new BusinessException("用户不存在"));
        } catch (AuthenticationException e) {
            throw new BusinessException("密码错误");
        }
    }

    public Admin searchUserPasswordByPhone(String keyword) {
        return adminRepository.searchUserPasswordByPhone(keyword);
    }
}