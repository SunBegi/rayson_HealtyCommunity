package com.health.controller.user.Face;


import com.health.common.Result;
import com.health.dto.LoginResponseDTO;
import com.health.dto.UserDTO;
import com.health.entity.FaceData;
import com.health.entity.User;
import com.health.repository.FaceDataRepository;
import com.health.repository.UserRepository;
import com.health.service.AuthService;
import com.health.service.UserService;
import com.health.utils.BaiduFaceUtil;
import com.health.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.UUID;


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

    @Autowired
    private FaceDataRepository faceDataRepository;

    @Value("${file.upload.dir:files}")
    private String uploadDir;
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
            byte[] imageBytes = Base64.getDecoder().decode(imageData);

            // 1. 先保存图片到本地文件系统
            String faceImageUrl = saveFaceImageToLocal(imageBytes, phone);
            if (faceImageUrl == null) {
                return Result.error("保存人脸图片失败");
            }

            // 2. 调用百度云API注册人脸
            boolean success = baiduFaceUtil.faceRegister(
                    imageBytes,
                    phone,
                    user.getNickname()
            );

            if (success) {
                // 3. 更新用户isFace字段
                user.setIsFace(1);
                userRepository.save(user);

                // 4. 保存或更新FaceData记录
                FaceData faceData = faceDataRepository.findByPhone(phone).orElse(new FaceData());
                faceData.setPhone(phone);
                faceData.setUserType(FaceData.UserType.USER);
                faceData.setUsername(user.getNickname());
                faceData.setFaceImage(faceImageUrl);
                faceData.setFaceRegisteredAt(LocalDateTime.now());
                faceDataRepository.save(faceData);

                log.info("用户人脸注册成功，手机号：{}，图片URL：{}", phone, faceImageUrl);
                return Result.success("人脸注册成功");
            } else {
                // 如果百度云注册失败，删除已保存的本地图片
                deleteFaceImageFromLocal(faceImageUrl);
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

            // 2. 查找FaceData记录
            FaceData faceData = faceDataRepository.findByPhone(phone).orElse(null);
            String faceImageUrl = faceData != null ? faceData.getFaceImage() : null;

            // 3. 调用百度AI删除人脸
            boolean success = baiduFaceUtil.faceDelete(phone);

            if (success) {
                // 4. 删除本地文件
                if (faceImageUrl != null) {
                    deleteFaceImageFromLocal(faceImageUrl);
                }

                // 5. 删除FaceData记录
                if (faceData != null) {
                    faceDataRepository.delete(faceData);
                }

                // 6. 更新用户isFace字段
                user.setIsFace(0);
                userRepository.save(user);

                log.info("用户人脸删除成功，手机号：{}", phone);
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

    /**
     * 保存人脸图片到本地文件系统
     * @param imageBytes 图片字节数组
     * @param phone 手机号（用于生成文件名）
     * @return 图片URL，失败返回null
     */
    private String saveFaceImageToLocal(byte[] imageBytes, String phone) {
        try {
            // 创建上传目录
            Path uploadPath = Paths.get(uploadDir, "faces").toAbsolutePath().normalize();
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 生成安全的文件名：face_手机号_时间戳_UUID.jpg
            String fileName = "face_" + phone + "_" + System.currentTimeMillis() + "_" + 
                             UUID.randomUUID().toString().substring(0, 8) + ".jpg";
            Path targetPath = uploadPath.resolve(fileName);

            // 保存文件
            Files.write(targetPath, imageBytes);

            // 构建文件URL
            String fileUrl = "/files/faces/" + fileName;
            log.info("人脸图片保存成功：{}", fileUrl);
            return fileUrl;
        } catch (IOException e) {
            log.error("保存人脸图片失败：{}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 从本地文件系统删除人脸图片
     * @param faceImageUrl 图片URL（如：/files/faces/face_xxx.jpg）
     */
    private void deleteFaceImageFromLocal(String faceImageUrl) {
        try {
            if (faceImageUrl == null || faceImageUrl.isEmpty()) {
                return;
            }

            // 从URL中提取文件名
            String fileName = faceImageUrl.substring(faceImageUrl.lastIndexOf("/") + 1);
            Path filePath = Paths.get(uploadDir, "faces", fileName).toAbsolutePath().normalize();

            // 删除文件
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("人脸图片删除成功：{}", filePath);
            }
        } catch (IOException e) {
            log.error("删除人脸图片失败：{}", e.getMessage(), e);
        }
    }
} 