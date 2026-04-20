package com.health.controller.user;

import com.health.service.VideoTranscodeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

/**
 * @Author: 黄日盛
 * @ClassName: FileController
 * @Description: 文件上传类，图片或者视频
 * @Date: 2025-04-03 09:52
 * @Version: 1.0
 */
@RestController
@RequestMapping("/api")
public class FileUploadController {

    private static final Logger log = LoggerFactory.getLogger(FileUploadController.class);

    @Autowired
    private VideoTranscodeService videoTranscodeService;

    @Value("${file.upload.dir:files}")
    private String uploadDir;

    @Value("${server.port:8080}")
    private int serverPort;

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    // 允许的图片类型
    private static final String[] ALLOWED_IMAGE_TYPES = {
            "image/jpeg", "image/png", "image/gif", "image/bmp", "image/webp"
    };

    // 允许的视频类型
    private static final String[] ALLOWED_VIDEO_TYPES = {
            "video/mp4", "video/mpeg", "video/quicktime", "video/x-ms-wmv", "video/webm"
    };

    // 允许的音频类型（用于“音频测试”页面录音上传）
    private static final String[] ALLOWED_AUDIO_TYPES = {
            "audio/webm", "audio/ogg", "audio/wav", "audio/x-wav",
            "audio/mpeg", "audio/mp4", "audio/aac"
    };

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<?> uploadMedia(
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") String type) {

        // 验证文件类型参数（添加file类型支持）
        if (!"image".equals(type) && !"video".equals(type) && !"audio".equals(type) && !"file".equals(type)) {
            return ResponseEntity.badRequest().body("无效的文件类型");
        }

        // 验证文件是否为空
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("文件不能为空");
        }

        // 验证文件内容类型
        String contentType = file.getContentType();
        if (contentType == null) {
            return ResponseEntity.badRequest().body("无法识别文件类型");
        }

        boolean isValidType = false;
        if ("image".equals(type)) {
            for (String allowedType : ALLOWED_IMAGE_TYPES) {
                if (contentType.startsWith(allowedType)) {
                    isValidType = true;
                    break;
                }
            }
        } else if ("video".equals(type)) {
            for (String allowedType : ALLOWED_VIDEO_TYPES) {
                if (contentType.startsWith(allowedType)) {
                    isValidType = true;
                    break;
                }
            }
        } else if ("audio".equals(type)) {
            for (String allowedType : ALLOWED_AUDIO_TYPES) {
                if (contentType.startsWith(allowedType)) {
                    isValidType = true;
                    break;
                }
            }
        } else if ("file".equals(type)) {
            // 通用文件类型，允许所有文件但排除可执行文件
            String fileName = file.getOriginalFilename();
            if (fileName != null) {
                String lowerFileName = fileName.toLowerCase();
                // 禁止上传可执行文件和脚本文件
                if (lowerFileName.endsWith(".exe") || lowerFileName.endsWith(".bat") || 
                    lowerFileName.endsWith(".sh") || lowerFileName.endsWith(".cmd") ||
                    lowerFileName.endsWith(".com") || lowerFileName.endsWith(".msi") ||
                    lowerFileName.endsWith(".jar") || lowerFileName.endsWith(".app")) {
                    return ResponseEntity.badRequest().body("不允许上传可执行文件");
                }
                isValidType = true;
            }
        }

        if (!isValidType) {
            return ResponseEntity.badRequest().body(
                    "无效的文件类型，允许的" + type + "类型: " +
                            ("image".equals(type) ? String.join(", ", ALLOWED_IMAGE_TYPES) :
                                    ("video".equals(type) ? String.join(", ", ALLOWED_VIDEO_TYPES) :
                                            ("audio".equals(type) ? String.join(", ", ALLOWED_AUDIO_TYPES) : "通用文件"))));
        }

        try {
            // 创建上传目录
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 生成安全的文件名
            String fileExtension = getFileExtension(file.getOriginalFilename());
            String safeFileName = type + "_" + UUID.randomUUID() + fileExtension;
            Path targetPath = uploadPath.resolve(safeFileName);

            // 保存原始文件
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            // 如果是视频，尝试转码成 H.264，返回转码后的文件名
            String finalFileName = safeFileName;
            if ("video".equals(type)) {
                try {
                    finalFileName = videoTranscodeService.transcodeToH264(targetPath.toAbsolutePath().toString());
                } catch (Exception e) {
                    log.warn("视频转码失败，使用原始文件: {}", safeFileName, e);
                    finalFileName = safeFileName;
                }
            }

            // 返回与原代码相同的格式，但 url 指向最终文件
            return ResponseEntity.ok(Map.of(
                    "code", 200,
                    "message", "success",
                    "url", buildFileUrl(finalFileName),
                    "type", type,
                    "size", file.getSize(),
                    "fileName", finalFileName
            ));

        } catch (IOException e) {
            log.error("文件传输失败", e);
            return ResponseEntity.internalServerError().body("文件上传失败，数据过大！");
        } catch (Exception e) {
            log.error("文件上传发生未知错误", e);
            return ResponseEntity.internalServerError().body("文件上传发生未知错误");
        }
    }

    // 获取文件扩展名
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }

    // 构建文件访问URL（使用相对路径，由前端处理）
    private String buildFileUrl(String fileName) {
        return String.format("/files/%s", fileName);
    }
}