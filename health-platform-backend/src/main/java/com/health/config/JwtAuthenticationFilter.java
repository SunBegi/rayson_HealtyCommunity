package com.health.config;

import com.health.utils.JwtUtil;
import io.jsonwebtoken.ExpiredJwtException;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * JWT认证过滤器，用于验证请求中的JWT token并设置认证信息
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    @Qualifier("customUserDetailsService")
    private UserDetailsService userDetailsService;

    @Autowired
    @Qualifier("adminUserDetailsService")
    private UserDetailsService adminUserDetailsService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    // 定义需要放行的路径列表（注意：这个列表主要用于日志记录，实际权限控制由SecurityConfig决定）
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/api/auth/",         // 认证相关接口
            "/manager/home",      // 管理首页
            "/api/article/getAllArticles",         // 获取所有文章列表
            "/api/article/getAuthorArticles",      // 获取当前作者文章列表
            "/api/upload",        // 上传接口
            "/upload/",           // 上传目录
            "/files/",            // 文件访问
            "/swagger-ui/",       // Swagger UI
            "/v3/api-docs",      // OpenAPI文档
            "/v3/api-docs/swagger-config",
            "/webjars/",          // WebJars资源
            "/doc.html",          // Knife4j文档
            "/ws/notification",   // 新增：放行 WebSocket 路径
            "/error",             // 错误页面
            "/favicon.ico",
            "/api/healthScience/", // 健康科普所有接口
            "/api/healthScience/getAllKnowledgeCards", // 明确放行知识卡片接口
            "/api/healthScience/getAllKnowledgeVideos", // 明确放行视频接口
            "/api/healthScience/getAllCategories", // 明确放行分类接口
            "/api/food/",         // 食物分析接口
            "/api/food/clarifaiAnalyze",
            "/api/food/generate-meal-plan",
            "/api/food/recognize",
            "/api/ai/hotQuestions",
            "/api/ai/chat",
            "/api/face/login",
            "/api/face/register"
            );

    /**
     * 过滤器的核心处理方法
     * 检查请求头中的JWT token，验证其有效性并设置认证信息
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // 1. 始终尝试解析Token（无论路径是否需要认证）
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                String token = authHeader.substring(7);
                String username = jwtUtil.getUsernameFromToken(token);

                if (username != null) {
                    // 管理员接口用管理员表，其余用用户表，避免管理员 token 查用户表报「用户不存在」
                    boolean isAdminPath = request.getRequestURI() != null && request.getRequestURI().startsWith("/api/admin/");
                    UserDetails userDetails = isAdminPath
                            ? adminUserDetailsService.loadUserByUsername(username)
                            : userDetailsService.loadUserByUsername(username);
                    if (userDetails != null && jwtUtil.validateToken(token)) {
                        // 设置认证信息到SecurityContext
                        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities()
                        );
                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                        log.debug("设置用户认证: {}", username);
                    }
                }
            } catch (Exception e) {
                log.warn("Token解析失败或无须认证: {}", e.getMessage());
            }
        }

        // 2. 执行路径权限检查（由SecurityConfig决定是否放行）
        filterChain.doFilter(request, response);
    }

    /**
     * 从请求中获取token，支持从header或URL参数获取
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        // 1. 从Header获取
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.isNotBlank(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        // 2. 从URL参数获取（可选）
        String tokenParam = request.getParameter("token");
        if (StringUtils.isNotBlank(tokenParam)) {
            return tokenParam;
        }

        return null;
    }
}