package com.health.service;

import com.health.dto.RegisterRequest;
import com.health.entity.User;
import com.health.exception.BusinessException;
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
 * @ClassName: AuthService
 * @Description:
 * @Date: 2025-03-19 08:30
 * @Version: 1.0
 */
@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private AuthenticationManager authenticationManager;


    // 用户注册
    @Transactional
    public User register(@Valid RegisterRequest request) {
        try {
            // 1. 验证手机号是否已注册
            if (userRepository.existsByPhone(request.getPhone())) {
                throw new BusinessException("该手机号已注册");
            }

            // 2. 创建用户
            User user = new User();
            user.setPhone(request.getPhone());
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.setNickname(request.getNickname());

            // 默认注册时用户的属性
            user.setAvatar("/files/article_2.png");
            

            // 3. 保存用户
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            // 捕获数据库唯一性约束异常（如手机号重复插入）
            throw new BusinessException("该手机号已注册");
        }
    }

    // 用户登录认证
    public User authenticate(String phone, String password) {
        try {
            // 使用 AuthenticationManager 进行认证
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(phone, password)
            );
            
            // 如果认证成功，返回用户信息
            return userRepository.findByPhone(phone)
                    .orElseThrow(() -> new BusinessException("用户不存在"));
        } catch (AuthenticationException e) {
            throw new BusinessException("密码错误");
        }
    }


    public User searchUserPasswordByPhone(String keyword) {
        return userRepository.searchUserPasswordByPhone(keyword);
    }

    /**
     * 查找用户是否注册人脸
     * @return
     */
    public boolean findIsFace(String phone) {
        try {
            return userRepository.countByIsFaceAndPhone(phone) > 0;
        } catch (Exception e) {
            // 打印详细错误信息，方便排查问题
            System.err.println("查询人脸注册状态失败，手机号：" + phone);
            e.printStackTrace();
            throw new RuntimeException("查询人脸注册状态失败", e);
        }
    }
}