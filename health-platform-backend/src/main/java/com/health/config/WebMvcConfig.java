package com.health.config;

import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.hibernate5.support.OpenSessionInViewFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

/**
 * @Author: 黄日盛
 * @ClassName: WebMvcConfig
 * @Description: web配置类，用于配置跨域、静态资源映射和OpenAPI文档
 * @Date: 2025-03-18 19:17
 * @Version: 1.0
 */
@Configuration
@Slf4j
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.upload.dir:files}")
    private String uploadDir;
    /**
     * 全局 OpenAPI 配置
     */
    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("基于Spring Boot与Vue 3的个性化健康管理平台接口文档")
                        .description("该文档包含了基于Spring Boot与Vue 3的个性化健康管理平台的所有接口信息。")
                        .version("1.0"));
    }


    @Bean
    public GroupedOpenApi userGroup() {
        return GroupedOpenApi.builder()
                .group("用户接口")
                .packagesToScan("com.health.controller.user") // 只扫描用户 Controller 所在包
                .build();
    }

    @Bean
    public GroupedOpenApi adminGroup() {
        return GroupedOpenApi.builder()
                .group("管理员接口")
                .packagesToScan("com.health.controller.admin") // 只扫描管理员 Controller 所在包
                .build();
    }


    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/files/**")
                    .addResourceLocations("file:" + uploadDir + "\\"); // Linux/Mac 用 "file:" + uploadDir + "/"

        registry.addResourceHandler("/sockjs-node/**")
                    .addResourceLocations("classpath:/META-INF/resources/webjars/sockjs-client/");



        // .addResourceLocations("file:" + uploadDir + "\\"); // Windows 需用双反斜杠
       /* registry.addResourceHandler("/swagger-ui/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/swagger-ui/"); // 移除版本号
        registry.addResourceHandler("doc.html")
                .addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");*/
    }


}