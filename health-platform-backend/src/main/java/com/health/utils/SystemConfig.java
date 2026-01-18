package com.health.utils;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

/**
 * @Author: 系统开发团队
 * @ClassName: SystemConfig
 * @Description: 系统配置工具类，统一管理系统logo、名称等配置
 * @Date: 2025-01-XX
 * @Version: 1.0
 */
public class SystemConfig {
    
    /**
     * 系统名称（用于通知显示）
     */
    public static final String SYSTEM_NAME = "智慧健康社区";
    
    /**
     * 系统名称缩写（用于通知显示）
     */
    public static final String SYSTEM_NAME_SHORT = "智慧健康社区：";
    
    /**
     * Logo文件路径（相对于resources目录）
     */
    private static final String LOGO_PATH = "logo.png";
    
    /**
     * Logo的Base64编码缓存（避免重复读取）
     */
    private static String logoBase64Cache = null;
    
    /**
     * 获取系统Logo的Base64编码
     * 优先从resources目录读取，如果不存在则使用默认SVG logo
     * 
     * @return Base64编码的logo（data:image/png;base64,... 或 data:image/svg+xml;base64,...）
     */
    public static String getLogoBase64() {
        // 如果缓存存在，直接返回
        if (logoBase64Cache != null) {
            return logoBase64Cache;
        }
        
        try {
            // 方法1: 优先从resources目录读取
            Resource resource = new ClassPathResource(LOGO_PATH);
            if (resource.exists() && resource.isReadable()) {
                byte[] imageBytes = resource.getInputStream().readAllBytes();
                logoBase64Cache = "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
                return logoBase64Cache;
            }
            
            // 方法2: 尝试从项目根目录的相对路径读取（开发环境）
            String projectRoot = System.getProperty("user.dir");
            Path logoPath = Paths.get(projectRoot, "health-platform-frontend", "public", "logo.png");
            
            if (Files.exists(logoPath)) {
                byte[] imageBytes = Files.readAllBytes(logoPath);
                logoBase64Cache = "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
                return logoBase64Cache;
            }
            
            // 方法3: 尝试其他相对路径
            Path[] relativePaths = {
                Paths.get("..", "health-platform-frontend", "public", "logo.png"),
                Paths.get("health-platform-frontend", "public", "logo.png"),
                Paths.get("public", "logo.png")
            };
            
            for (Path relPath : relativePaths) {
                if (Files.exists(relPath)) {
                    byte[] imageBytes = Files.readAllBytes(relPath);
                    logoBase64Cache = "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
                    return logoBase64Cache;
                }
            }
            
            // 如果都找不到，返回默认SVG logo
            logoBase64Cache = getDefaultLogoBase64();
            return logoBase64Cache;
        } catch (Exception e) {
            // 如果读取失败，使用默认logo（不抛出异常，避免影响邮件发送）
            System.err.println("无法读取logo文件，使用默认logo: " + e.getMessage());
            e.printStackTrace();
            // 确保即使出错也返回默认logo，避免影响邮件发送
            try {
                logoBase64Cache = getDefaultLogoBase64();
                return logoBase64Cache;
            } catch (Exception ex) {
                // 如果连默认logo都生成失败，返回一个简单的占位符
                System.err.println("生成默认logo失败: " + ex.getMessage());
                return "data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iNjQiIGhlaWdodD0iNjQiIHZpZXdCb3g9IjAgMCA1NiA1NiIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48Y2lyY2xlIGN4PSIyOCIgY3k9IjI4IiByPSIyMCIgZmlsbD0iIzEwYjk4MSIgb3BhY2l0eT0iMC45NSIvPjwvc3ZnPg==";
            }
        }
    }
    
    /**
     * 获取系统Logo的URL（用于前端显示）
     * 注意：需要确保logo.png在静态资源目录中可访问
     * 
     * @return Logo的URL路径
     */
    public static String getLogoUrl() {
        // 使用统一的logo路径，确保前端可以访问
        return "/logo.png";
    }
    
    /**
     * 获取默认Logo（SVG格式，作为fallback）
     */
    private static String getDefaultLogoBase64() {
        // 返回一个简单的SVG logo作为fallback
        String svg = "<svg width='64' height='64' viewBox='0 0 56 56' fill='none' xmlns='http://www.w3.org/2000/svg'><circle cx='28' cy='28' r='20' fill='#10b981' opacity='0.95'/><path d='M28 22C26.5 20 24 21.5 24 24.5C24 27.5 28 32 28 32C28 32 32 27.5 32 24.5C32 21.5 29.5 20 28 22Z' fill='#ffffff'/><path d='M18 34L20 32L22 33L24 30L26 33L28 31L30 33L32 30L34 33L36 31L38 34' stroke='#ffffff' stroke-width='2.5' stroke-linecap='round' stroke-linejoin='round' fill='none'/></svg>";
        return "data:image/svg+xml;base64," + Base64.getEncoder().encodeToString(svg.getBytes());
    }
    
    /**
     * 清除logo缓存（如果需要重新加载logo）
     */
    public static void clearLogoCache() {
        logoBase64Cache = null;
    }
}

