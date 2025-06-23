// BaiduAipUtil.java
package com.health.utils;

import okhttp3.*;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.concurrent.TimeUnit;

public class BaiduAipUtil {
    private static final String API_KEY = "RuFemOiaMfpGuqLLIjNlVZdm";
    private static final String SECRET_KEY = "iD4kFKbsEOOBMHzh1P6B0onbwVVEEIo9";
    private static final String ACCESS_TOKEN_URL = "https://aip.baidubce.com/oauth/2.0/token";
    private static final String FOOD_RECOGNIZE_URL = "https://aip.baidubce.com/rest/2.0/image-classify/v2/dish";

    private static String cachedAccessToken;
    private static long accessTokenExpireTime;

    public static synchronized String getAccessToken() throws IOException {
        if (cachedAccessToken != null && System.currentTimeMillis() < accessTokenExpireTime - 5 * 60 * 1000) {
            return cachedAccessToken;
        }

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();

        Request request = new Request.Builder()
                .url(ACCESS_TOKEN_URL + "?grant_type=client_credentials&client_id=" + API_KEY + "&client_secret=" + SECRET_KEY)
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body().string();
            JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();

            if (json.has("error")) {
                throw new IOException("AccessToken错误: " + json.get("error").getAsString());
            }

            cachedAccessToken = json.get("access_token").getAsString();
            accessTokenExpireTime = System.currentTimeMillis() + json.get("expires_in").getAsLong() * 1000;
            return cachedAccessToken;
        }
    }

    public static String recognizeFood(String imageBase64) throws IOException {
        String accessToken = getAccessToken();

        // 关键修改：对Base64进行URL编码
        String encodedImage = URLEncoder.encode(imageBase64, "UTF-8");

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();

        MediaType mediaType = MediaType.parse("application/x-www-form-urlencoded");
        // 确保参数正确拼接，使用top_num=1获取最佳结果
        String param = "image=" + encodedImage + "&top_num=1";

        RequestBody body = RequestBody.create(mediaType, param);
        Request request = new Request.Builder()
                .url(FOOD_RECOGNIZE_URL + "?access_token=" + accessToken)
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("百度API调用失败，状态码: " + response.code());
            }
            return response.body().string();
        }
    }
}