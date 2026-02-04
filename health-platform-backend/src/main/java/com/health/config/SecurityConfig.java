package com.health.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * @Author: 黄日盛
 * @ClassName: SecurityConfig
 * @Description: Spring Security安全配置类，配置认证和授权规则
 * @Date: 2025-03-18 19:16
 * @Version: 1.0
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Autowired
    private JwtAuthenticationFilter jwtAuthFilter;

    // 从配置文件读取CORS允许的源地址（如果配置不存在，使用默认值）
    @Value("${cors.allowed-origins:http://localhost:5173,http://180.76.135.54,http://180.76.135.54:80,http://180.76.135.54:8080,http://raysonsun.cn,http://www.raysonsun.cn,https://raysonsun.cn,https://www.raysonsun.cn,https://qq-auth.raysonsun.cn}")
    private String allowedOriginsString;

    /**
     * 配置Spring Security的安全过滤链
     * @param http HttpSecurity配置对象
     * @return 配置好的SecurityFilterChain
     * @throws Exception 配置过程中可能发生的异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 禁用CSRF
                .csrf(csrf -> csrf.disable())
                /*.csrf(csrf -> csrf.ignoringRequestMatchers("/ws/notification","/api/auth/logout"))*/
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // 添加CORS配置
                // 配置请求授权
                .authorizeHttpRequests(auth -> auth
                        // 放行预检请求
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // 明确放行不需要认证的接口（按优先级排序）
                        .requestMatchers(
                                "/v3/api-docs/**",        // 包含所有分组的文档（如 /v3/api-docs/用户接口）
                                "/swagger-ui/**",         // Swagger UI 页面
                                "/swagger-resources/**",  // Swagger 资源
                                "/doc.html",              // 如果你用的是 knife4j 或 springdoc 的 doc.html
                                "/webjars/**",            // 前端依赖

                                "/api/auth/**",         // 认证相关
                                "/api/admin/login",     // 管理员登录
                                "/api/admin/register",  // 管理员注册
                                "/api/health",         // 健康检查端点
                                "/api/healthScience/**", // 健康科普所有接口
                                "/api/admin/audit/**",            //审核评论相关
                                "/api/admin/audit/pending-human", //审核评论
                                "/manager/home",        // 管理首页
                                "/api/article/getAllArticles",  // 获取文章列表（公共接口，必须放在前面）
                                "/api/article/getAuthorArticles", // 获取作者文章（公共接口）
                                "/api/article/**",      // 其他文章查询类接口
                                "/api/user/top-bloggers", // 获取优质博主（公共接口）
                                "/api/user/*",          // 根据ID获取用户信息（公共接口，用于作者主页，已移除敏感信息）
                                "/api/upload",          // 上传入口
                                "/files/**",            // 文件访问
                                "/upload/**",           // 上传目录
                                "/logo.png",            // 系统logo
                                "/v3/api-docs/swagger-config",
                                "/v3/api-docs",
                                "/swagger-ui/**",       // 放行OpenAPI JSON
                                "/doc.html",
                                "/webjars/**",
                                "/favicon.ico",
                                "/static/**",
                                "/ws/notification/**",  // 放行WebSocket路径
                                "/ws/notification/*/**",
                                "/sockjs-node/**",
                                "/api/food/**",
                                "/api/food/clarifaiAnalyze",
                                "/api/food/recognize",
                                "/api/food/generate-meal-plan",
                                "/api/ai/hotQuestions",
                                "/api/ai/chat",
                                "/api/ai/image/**",
                                "/api/ai/video/**",
                                "/api/face/login",
                                "/api/face/**",
                                "/api/face/register",
                                "/api/admin/auth/faceLogin",  // 管理员人脸登录接口
                                "/api/admin/auth/sendEmailCode",  // 管理员发送邮箱验证码接口
                                "/api/admin/auth/resetPasswordByEmail",  // 管理员通过邮箱重置密码接口
                                "/api/admin/article/**",
                                "/api/feedback/list",   // 获取反馈列表（公共）
                                "/api/feedback/stats",  // 获取反馈统计（公共）
                                "/api/system-config/maintenance",  // 获取维护模式状态（公共）
                                "/api/system-config/system-name",  // 获取系统名称（公共）
                                "/api/system-config/system-logo",  // 获取系统Logo（公共）
                                "/error"                // 错误页面
                        ).permitAll()

                        // 管理员接口需要认证
                        .requestMatchers("/api/admin/**").authenticated()

                        // 需要认证的敏感操作（精确匹配）
                        .requestMatchers(
                                new AntPathRequestMatcher("/api/article/deleteArticle/**", HttpMethod.DELETE.name()),
                                new AntPathRequestMatcher("/api/article/updateArticle/**", HttpMethod.PUT.name())
                        ).authenticated()

                        // 其他所有请求需要认证
                        .anyRequest().authenticated()
                )

                // 会话管理（无状态）
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)

                )

                // 添加JWT过滤器
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 配置密码编码器
     * @return BCrypt密码编码器实例
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 配置认证管理器
     * @param config 认证配置
     * @return AuthenticationManager实例
     * @throws Exception 配置过程中可能发生的异常
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // 从配置文件读取允许的源地址（支持逗号分隔的字符串或列表格式）
        if (allowedOriginsString != null && !allowedOriginsString.isEmpty()) {
            // 如果是逗号分隔的字符串，分割成列表
            List<String> origins = Arrays.asList(allowedOriginsString.split(",\\s*"));
            configuration.setAllowedOrigins(origins);
        } else {
            // 如果配置不存在，使用默认值
            configuration.setAllowedOrigins(Arrays.asList(
                    "http://localhost:5173",
                    "http://180.76.135.54",
                    "http://180.76.135.54:80",
                    "http://180.76.135.54:8080"
            ));
        }
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "X-Requested-With",
                "Accept",
                "Origin",
                "Access-Control-Request-Method",
                "Access-Control-Request-Headers"
        ));
        configuration.setAllowCredentials(true);
        configuration.setExposedHeaders(Arrays.asList(
                "Authorization", 
                "content-type",
                "Content-Length",
                "Content-Type"
        ));

        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}