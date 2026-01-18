package com.health.service.Admin;

import com.health.dto.RegisterRequest;
import com.health.entity.Admin.Admin;
import com.health.entity.User;
import com.health.exception.BusinessException;
import com.health.repository.Admin.AdminRepository;
import com.health.repository.UserRepository;
import jakarta.validation.Valid;
import com.health.common.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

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
            admin.setAvatar("/files/article_2.png");
            admin.setPermission(0); // 默认只读权限
            admin.setFaceRegistered(false); // 初始未注册人脸
            admin.setCreatedAt(new Date()); // 设置创建时间


            // 3. 保存用户
            return adminRepository.save(admin);
        } catch (DataIntegrityViolationException e) {
            // 捕获数据库唯一性约束异常（如手机号重复插入）
            throw new BusinessException("该手机号已注册");
        }
    }

    // 用户登录认证
    // 不使用 AuthenticationManager，直接进行管理员认证
    public Admin authenticate(String phone, String password) {
        Admin admin = adminRepository.findByPhone(phone)
                .orElseThrow(() -> new BusinessException("管理员账号不存在"));

        if (!passwordEncoder.matches(password, admin.getPassword())) {
            throw new BusinessException("密码错误");
        }

        return admin;
    }

    public Admin searchUserPasswordByPhone(String keyword) {
        return adminRepository.searchUserPasswordByPhone(keyword);
    }

    /**
     * 添加管理员（默认密码hrs123并加密）
     */
    public Admin addAdmin(String nickname, String phone, String avatar, PasswordEncoder passwordEncoder) {
        // 校验手机号是否已存在
        if (adminRepository.existsByPhone(phone)) {
            throw new BusinessException("手机号已被注册");
        }

        // 构建管理员对象
        Admin admin = new Admin();
        admin.setNickname(nickname);
        admin.setPhone(phone);
        admin.setAvatar(avatar);
        admin.setPermission(0); // 默认只读权限
        admin.setFaceRegistered(false); // 初始未注册人脸
        admin.setCreatedAt(new Date());

        // 设置默认密码并加密（hrs123）
        String encodedPassword = passwordEncoder.encode("hrs123");
        admin.setPassword(encodedPassword);

        return adminRepository.save(admin);
    }

    /**
     * 更新管理员信息
     */
    public Admin updateAdmin(Long id, String nickname, String phone, String avatar) {
        // 校验管理员是否存在
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new BusinessException("管理员不存在"));

        // 校验手机号是否被其他管理员占用
        if (!admin.getPhone().equals(phone) && adminRepository.existsByPhone(phone)) {
            throw new BusinessException("手机号已被使用");
        }

        // 更新字段
        admin.setNickname(nickname);
        admin.setPhone(phone);
        admin.setAvatar(avatar);
        return adminRepository.save(admin);
    }

    /**
     * 删除管理员（禁止删除超级管理员）
     */
    public void deleteAdmin(Long id) {
        // 禁止删除超级管理员
        if (id == 1) {
            throw new BusinessException("无法删除超级管理员");
        }

        // 校验管理员是否存在
        if (!adminRepository.existsById(id)) {
            throw new BusinessException("管理员不存在");
        }

        adminRepository.deleteById(id);
    }

    /**
     * 更新管理员权限
     */
    public Admin updatePermission(Long id, Integer permission) {
        // 校验权限值合法性
        if (permission != 0 && permission != 1) {
            throw new BusinessException("权限值只能是0（只读）或1（完全权限）");
        }

        // 禁止修改超级管理员权限
        if (id == 1) {
            throw new BusinessException("无法修改超级管理员权限");
        }

        // 校验管理员是否存在
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new BusinessException("管理员不存在"));

        admin.setPermission(permission);
        return adminRepository.save(admin);
    }

    /**
     * 根据手机号查询管理员
     */
    public Optional<Admin> findByPhone(String phone) {
        return adminRepository.findByPhone(phone);
    }

    /**
     * 根据邮箱查询管理员
     */
    public Optional<Admin> findByEmail(String email) {
        return adminRepository.findByEmail(email);
    }

    public List<Admin> findAll() {
        return adminRepository.findAll();
    }

    /**
     * 分页查询所有管理员
     */
    public PageResult<Admin> findAll(Pageable pageable) {
        Page<Admin> page = adminRepository.findAll(pageable);
        return new PageResult<>(
            page.getContent(),
            page.getTotalElements(),
            page.getNumber() + 1,
            page.getSize(),
            page.getTotalPages()
        );
    }

    /**
     * 更新人脸注册状态
     */
    @Transactional
    public Admin updateFaceRegistered(Long id, Boolean faceRegistered) {
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new BusinessException("管理员不存在"));
        admin.setFaceRegistered(faceRegistered);
        return adminRepository.save(admin);
    }

    /**
     * 更新密码
     */
    @Transactional
    public Admin updatePassword(Long id, String newPassword) {
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new BusinessException("管理员不存在"));
        admin.setPassword(passwordEncoder.encode(newPassword));
        return adminRepository.save(admin);
    }

    /**
     * 批量删除管理员
     */
    @Transactional
    public void deleteAdmins(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("请选择要删除的管理员");
        }

        // 禁止删除超级管理员
        if (ids.contains(1L)) {
            throw new BusinessException("无法删除超级管理员（ID=1）");
        }

        // 批量删除
        adminRepository.deleteAllById(ids);
    }
}