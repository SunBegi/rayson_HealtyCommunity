package com.health.config;

import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;
import org.springframework.web.servlet.resource.ResourceResolver;
import org.springframework.core.io.Resource;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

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
        // 统一使用Linux路径分隔符（Docker容器中）
        String filePath = uploadDir.endsWith("/") ? uploadDir : uploadDir + "/";
        
        // 自定义ResourceResolver，正确处理URL编码的中文文件名
        ResourceResolver urlDecodingResolver = new PathResourceResolver() {
            @Override
            protected Resource getResource(String resourcePath, Resource location) throws java.io.IOException {
                try {
                    // 对URL编码的文件名进行解码，确保中文文件名正确处理
                    String decodedPath = URLDecoder.decode(resourcePath, StandardCharsets.UTF_8.name());
                    Resource resource = location.createRelative(decodedPath);
                    if (resource.exists() && resource.isReadable()) {
                        return resource;
                    }
                } catch (Exception e) {
                    log.debug("URL解码失败，尝试使用原始路径: {}", resourcePath, e);
                }
                // 如果解码失败，尝试使用原始路径
                return super.getResource(resourcePath, location);
            }
        };
        
        // 配置文件访问，支持中文文件名
        // /files/** 路径映射到文件目录
        registry.addResourceHandler("/files/**")
                    .addResourceLocations("file:" + filePath)
                    .setCachePeriod(3600) // 缓存1小时
                    .resourceChain(false)
                    .addResolver(urlDecodingResolver);
        
        // /upload/** 路径向后兼容（已统一使用 /files/）
        // 映射到 files 目录，以兼容旧的路径
        // 注意：新上传的文件统一使用 /files/ 路径
        registry.addResourceHandler("/upload/**")
                    .addResourceLocations("file:" + filePath)  // 映射到 files 目录
                    .setCachePeriod(3600) // 缓存1小时
                    .resourceChain(false)
                    .addResolver(urlDecodingResolver);
        
        registry.addResourceHandler("/sockjs-node/**")
                    .addResourceLocations("classpath:/META-INF/resources/webjars/sockjs-client/");
        
        // 配置系统logo访问路径（从resources目录读取）
        registry.addResourceHandler("/logo.png")
                    .addResourceLocations("classpath:/")
                    .setCachePeriod(86400); // 缓存24小时
        
        log.info("文件服务配置完成，文件目录: {}，主要路径: /files/，兼容路径: /upload/，支持URL编码的中文文件名", filePath);



        // .addResourceLocations("file:" + uploadDir + "\\"); // Windows 需用双反斜杠
       /* registry.addResourceHandler("/swagger-ui/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/swagger-ui/"); // 移除版本号
        registry.addResourceHandler("doc.html")
                .addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**")
                .addResourceLocations("classpath:/META-INF/resources/webjars/");*/
    }


}