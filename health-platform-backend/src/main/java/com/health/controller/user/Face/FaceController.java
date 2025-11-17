package com.health.controller.user.Face;


import com.health.common.Result;
import com.health.dto.LoginResponseDTO;
import com.health.dto.UserDTO;
import com.health.entity.User;
import com.health.repository.UserRepository;
import com.health.service.AuthService;
import com.health.service.UserService;
import com.health.utils.BaiduFaceUtil;
import com.health.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.Base64;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/face")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@Slf4j
public class FaceController {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserService userService;

    @Autowired
    private BaiduFaceUtil baiduFaceUtil;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;
    /**
     * 人脸识别登录
     * @param params 包含base64编码的图片数据
     * @return 登录结果
     */
    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> params) {
        try {
            // 获取base64图片数据
            String imageData = params.get("image");
            if (imageData == null) {
                return Result.error("图片数据不能为空");
            }
            // 移除base64前缀
            imageData = imageData.replace("data:image/jpeg;base64,", "");
            // 调用百度云人脸识别
            String phone = baiduFaceUtil.faceSearch(Base64.getDecoder().decode(imageData));
            if (phone == null) {
                return Result.error("未找到匹配的人脸信息");
            }
            // 根据用户名获取用户信息
           User user = authService.searchUserPasswordByPhone(phone);
            if (user == null) {
                return Result.error("用户不存在");
            }
            String token = jwtUtil.generateToken(user.getPhone());
            UserDTO userDTO = convertToDTO(user);
            LoginResponseDTO responseData = new LoginResponseDTO(token, userDTO);
            return Result.success(responseData);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("人脸识别失败：" + e.getMessage());
        }
    }
    /**
     * 人脸注册
     * @param params 包含用户名和图片数据
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result register(@RequestBody Map<String, String> params) {
        try {
            String phone = params.get("phone");
            String password = params.get("password");
            String imageData = params.get("image");
            log.info("收到人脸注册请求，手机号：{}", phone); // 不记录密码和图片数据，避免安全风险
            // 参数完整性检查
            if (phone == null || password == null || imageData == null) {
                return Result.error("参数不完整");
            }
            // 检查用户是否存在
            User user = authService.searchUserPasswordByPhone(phone);
            if (user == null) {
                return Result.error("用户不存在");
            }
            // 正确的验证方式
            if (!passwordEncoder.matches(password, user.getPassword())) {
                return Result.error("密码错误");
            }
            // 移除base64前缀
            imageData = imageData.replace("data:image/jpeg;base64,", "");
            // 注册人脸
            boolean success = baiduFaceUtil.faceRegister(
                    Base64.getDecoder().decode(imageData),
                    phone,
                    user.getNickname()
            );

            if (success) {
                user.setIsFace(1);
                // 持久化保存 is_face 字段
                try {
                    userService.findByPhone(user.getPhone()); // 确保依赖加载
                } catch (Exception ignored) {}
                userRepository.save(user);
                return Result.success("人脸注册成功");
            } else {
                return Result.error("人脸注册失败，请确保图片中包含清晰的人脸");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("人脸注册失败：" + e.getMessage());
        }
    }
    /**
     * 删除百度云人脸识别库的注册信息
     * @Result Result 包含用户名和图片数据
     * @return 注册结果
     */
    @DeleteMapping("/register/{phone}")
    public Result deleteFace(@PathVariable String phone,
                             @RequestParam(required = false) String password) {
        try {
            // 1. 验证用户存在性（可选，根据你的安全需求）
            User user = userService.searchUserPasswordByPhone(phone);
            if (user == null) {
                return Result.error("用户不存在");
            }

            // 2. 调用百度AI删除人脸
            boolean success = baiduFaceUtil.faceDelete(phone);

            if (success) {
                return Result.success("人脸信息删除成功");
            } else {
                return Result.error("人脸信息删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    private UserDTO convertToDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getNickname(),
                user.getAvatar(),
                user.getPhone(),
                user.getFollowingCount(),
                user.getFollowerCount(),
                user.getCreatedAt()
        );
    }

    @Operation(summary = "查找用户是否注册人脸")
    @GetMapping("/isFace")
    public Result isFace(@RequestParam String phone){
        try {
            if (phone == null || phone.trim().isEmpty()) {
                return Result.error("手机号不能为空");
            }
            boolean hasFace = userService.findIsFace(phone);

            if (hasFace) {
                return Result.success("用户已注册人脸");
            } else {
                return Result.error("用户未注册人脸");
            }
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
} 