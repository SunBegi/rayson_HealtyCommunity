package com.health.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.net.InetSocketAddress;
import java.net.Proxy;

@Configuration
public class RestTemplateConfig {
    
    @Value("${gemini.proxy.enabled:false}")
    private boolean proxyEnabled;
    
    @Value("${gemini.proxy.host:127.0.0.1}")
    private String proxyHost;
    
    @Value("${gemini.proxy.port:7897}")
    private int proxyPort;
    
    /**
     * 通用 RestTemplate（不使用代理）
     */
    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000); // 连接超时 10 秒
        factory.setReadTimeout(30000);    // 读取超时 30 秒
        
        return new RestTemplate(factory);
    }
    
    /**
     * Gemini 专用 RestTemplate（支持代理）
     */
    @Bean(name = "geminiRestTemplate")
    public RestTemplate geminiRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        
        // 如果启用代理，配置代理
        if (proxyEnabled) {
            Proxy proxy = new Proxy(
                    Proxy.Type.HTTP,
                    new InetSocketAddress(proxyHost, proxyPort)
            );
            factory.setProxy(proxy);
        }
        
        // 配置超时时间（Gemini API 可能需要更长时间）
        factory.setConnectTimeout(15000); // 连接超时 15 秒
        factory.setReadTimeout(30000);   // 读取超时 30 秒
        
        return new RestTemplate(factory);
    }
}