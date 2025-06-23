package com.health.config;

import okhttp3.OkHttpClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import com.health.service.Edamam.BaiduTranslateService;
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
                .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
                .build();
    }

    @Bean
    public BaiduTranslateService baiduTranslateService(OkHttpClient httpClient) {
        return new BaiduTranslateService(appId, appKey, httpClient);
    }
}