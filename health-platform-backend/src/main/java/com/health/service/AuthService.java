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
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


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
    
    @Autowired
    private ArticleService articleService;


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
            user = userRepository.save(user);
            
            // 4. 自动关注官方账号（ID为1）
            try {
                Long officialAccountId = 1L;
                if (userRepository.existsById(officialAccountId)) {
                    articleService.addFollow(user.getId(), officialAccountId);
                }
            } catch (Exception e) {
                // 如果关注失败（例如官方账号不存在或已关注），记录日志但不影响注册流程
                System.err.println("自动关注官方账号失败: " + e.getMessage());
            }
            
            return user;
        } catch (DataIntegrityViolationException e) {
            // 捕获数据库唯一性约束异常（如手机号重复插入）
            throw new BusinessException("该手机号已注册");
        }
    }

    // 用户登录认证
    public User authenticate(String phone, String password) {
        try {
            // 使用 AuthenticationManager 进行认证
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(phone, password)
            );
            // 如果认证成功，返回用户信息
            User user = userRepository.findByPhone(phone)
                    .orElseThrow(() -> new BusinessException("用户不存在"));
            // 检查用户是否被封禁
            checkUserBanStatus(user);
            return user;
        } catch (AuthenticationException e) {
            throw new BusinessException("密码错误");
        }
    }

    /**
     * 检查用户封禁状态
     * @param user 用户对象
     * @throws BusinessException 如果用户被封禁，抛出异常
     */
    public void checkUserBanStatus(User user) {
        if (user.getIsBanned() != null && user.getIsBanned()) {
            // 检查封禁是否已过期
            if (user.getBanUntil() != null && user.getBanUntil().isAfter(java.time.LocalDateTime.now())) {
                // 封禁未过期，抛出异常
                String message = "您的账号已被封禁";
                if (user.getBanReason() != null && !user.getBanReason().isEmpty()) {
                    message += "，原因：" + user.getBanReason();
                }
                if (user.getBanUntil() != null) {
                    message += "，封禁至：" + user.getBanUntil().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                }
                throw new BusinessException(message);
            } else if (user.getBanUntil() == null) {
                // 永久封禁
                String message = "您的账号已被永久封禁";
                if (user.getBanReason() != null && !user.getBanReason().isEmpty()) {
                    message += "，原因：" + user.getBanReason();
                }
                throw new BusinessException(message);
            } else {
                // 封禁已过期，自动解封
                user.setIsBanned(false);
                user.setBanUntil(null);
                user.setBanReason(null);
                userRepository.save(user);
            }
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