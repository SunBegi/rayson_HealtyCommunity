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
    private UserDetailsService userDetailsService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    // 定义需要放行的路径列表
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
            "/api/auth/",         // 认证相关接口
            "/manager/home",      // 管理首页
            "/api/article/getAllArticles",         // 获取所有文章列表
            "/api/article/getAuthorArticles",      // 获取当前作者文章列表
            "/api/upload",        // 上传接口
            "/upload/",           // 上传目录
            "/files/",            // 文件访问
            "/swagger-ui/",       // Swagger UI
            "/v3/api-docs/",      // OpenAPI文档
            "/webjars/",          // WebJars资源
            "/doc.html",          // Knife4j文档
            "/ws/notification",   // 新增：放行 WebSocket 路径
            "/error"              // 错误页面
    );

    /**
     * 过滤器的核心处理方法
     * 检查请求头中的JWT token，验证其有效性并设置认证信息
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String requestURI = request.getRequestURI();
        log.info("请求路径：{}", requestURI);

        // 使用startsWith()方法进行前缀匹配，放行公共路径
        if (PUBLIC_PATHS.stream().anyMatch(requestURI::startsWith)) {
            log.debug("放行公共路径: {}", requestURI);
            filterChain.doFilter(request, response);
            return;
        }

        // 处理需要认证的请求
        final String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("未提供有效的Bearer Token，继续过滤器链");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "未提供有效的Bearer Token");
            return;
        }

        try {
            final String jwt = authHeader.substring(7);
            log.info("收到Token：{}", jwt); // 打印Token（测试时用，生产需移除）
            final String username = jwtUtil.getUsernameFromToken(jwt);
            log.info("解析用户名：{}", username); // 检查是否为null

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if (userDetails != null && jwtUtil.validateToken(jwt)) { // 先验证Token有效性
                    String token = getTokenFromRequest(request);
                    if (StringUtils.isNotBlank(token)) {
                        // 检查token是否在黑名单中
                        Boolean isBlacklisted = redisTemplate.hasKey("logout:" + token);
                        if (Boolean.TRUE.equals(isBlacklisted)) {
                            log.warn("检测到黑名单Token：{}", token);
                            response.sendError(HttpStatus.UNAUTHORIZED.value(), "Token已失效");
                            return;
                        }

                        // 设置认证信息
                        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );
                        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                        log.debug("成功设置用户认证: {}", username);
                    }
                }
            }
        } catch (ExpiredJwtException e) {
            // Token过期处理
            log.error("JWT 已过期: {}", e.getMessage());
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token 已过期，请重新登录");
            return;
        } catch (Exception e) {
            // 统一异常处理
            log.error("无法设置用户认证", e);
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token 无效");
        }

        // 继续过滤器链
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