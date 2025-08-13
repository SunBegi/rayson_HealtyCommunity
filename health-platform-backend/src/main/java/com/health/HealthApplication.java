package com.health;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @Author: 黄日盛
 * @ClassName: SpringBootApp
 * @Description: 启动类
 * @Date: 2025-03-18 15:07
 * @Version: 1.0
 */
@SpringBootApplication(scanBasePackages = "com.health")
@ComponentScan(basePackages = {"com.health", "com.health.mq"}) // 添加com.health.mq包扫描
@EnableScheduling
@EnableAspectJAutoProxy // 启用AOP功能
public class HealthApplication {
    public static void main(String[] args) {
     /*   // 生成密钥
        byte[] keyBytes = Keys.secretKeyFor(SignatureAlgorithm.HS512).getEncoded();
        String keyString = new String(keyBytes);
        System.out.println("Generated Key (Base64): " + Base64.getEncoder().encodeToString(keyBytes));*/

        SpringApplication.run(HealthApplication.class, args);
    }


}