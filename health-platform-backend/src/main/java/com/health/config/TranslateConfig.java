package com.health.config;

import okhttp3.OkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import com.health.service.Edamam.BaiduTranslateService;
import java.util.concurrent.TimeUnit;
/**
* @Description: 百度翻译
* @Return:
*/
@Configuration
public class TranslateConfig {

    @Value("${baidu.translate.app-id}")
    private String appId;

    @Value("${baidu.translate.app-key}")
    private String appKey;

    @Bean
    public OkHttpClient okHttpClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)  // 连接超时：30秒
                .readTimeout(90, TimeUnit.SECONDS)     // 读取超时：90秒（Edamam API可能较慢）
                .writeTimeout(30, TimeUnit.SECONDS)     // 写入超时：30秒
                .build();
    }

    @Bean
    public BaiduTranslateService baiduTranslateService(OkHttpClient httpClient) {
        return new BaiduTranslateService(appId, appKey, httpClient);
    }
}