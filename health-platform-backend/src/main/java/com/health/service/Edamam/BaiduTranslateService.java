package com.health.service.Edamam;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.logging.Logger;

public class BaiduTranslateService {
    private static final Logger logger = Logger.getLogger(BaiduTranslateService.class.getName());
    private final String appId;
    private final String appKey;
    private final OkHttpClient httpClient;

    public BaiduTranslateService(String appId, String appKey, OkHttpClient httpClient) {
        this.appId = appId;
        this.appKey = appKey;
        this.httpClient = httpClient;
    }

    public String translateToEnglish(String chineseText) {
        try {
            String rawQuery = chineseText; // 原始文本
            String salt = generateSalt(); // 生成随机盐
            String sign = calculateSign(rawQuery, salt); // 计算签名（使用原始文本）
            String encodedQuery = urlEncode(rawQuery); // URL编码文本

            // 构建参数（q为编码后，sign为计算后的）
            Map<String, String> params = new TreeMap<>();
            params.put("appid", appId);
            params.put("from", "zh");
            params.put("q", encodedQuery);
            params.put("salt", salt);
            params.put("to", "en");
            params.put("sign", sign);

            String url = buildRequestUrl(params);
            logger.info("请求参数: " + params);
            logger.info("请求URL: " + url);

            Request request = new Request.Builder().url(url).build();
            try (Response response = httpClient.newCall(request).execute()) {
                String jsonResult = response.body().string();
                logger.info("响应内容: " + jsonResult);
                return parseTranslation(jsonResult);
            }
        } catch (Exception e) {
            logger.severe("翻译失败: " + e.getMessage());
            return null;
        }
    }

    // ========== 辅助方法 ==========
    private String calculateSign(String rawQuery, String salt) throws Exception {
        String rawSign = appId + rawQuery + salt + appKey; // 原始签名字符串（未编码）
        logger.info("原始签名字符串（未编码）: " + rawSign);

        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(rawSign.getBytes("UTF-8"));
        StringBuilder hexString = new StringBuilder();
        for (byte b : digest) {
            hexString.append(String.format("%02x", b));
        }
        return hexString.toString().toLowerCase();
    }

    private String buildRequestUrl(Map<String, String> params) {
        StringBuilder url = new StringBuilder("http://api.fanyi.baidu.com/api/trans/vip/translate?");
        for (Map.Entry<String, String> entry : params.entrySet()) {
            url.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
        }
        return url.deleteCharAt(url.length() - 1).toString();
    }

    private String generateSalt() {
        return String.valueOf(System.currentTimeMillis()); // 使用时间戳（与官方示例一致）
    }

    private String urlEncode(String text) throws Exception {
        return java.net.URLEncoder.encode(text, "UTF-8")
                .replaceAll("\\+", "%20")
                .replaceAll("\\*", "%2A")
                .replaceAll("%7E", "~");
    }

    private String parseTranslation(String jsonResult) {
        try {
            JsonObject root = JsonParser.parseString(jsonResult).getAsJsonObject();
            if (root.has("error_code")) {
                logger.severe("百度翻译错误: " + root.get("error_code") + " - " + root.get("error_msg"));
                return null;
            }
            JsonArray transResult = root.getAsJsonArray("trans_result");
            return transResult != null && !transResult.isEmpty()
                    ? transResult.get(0).getAsJsonObject().get("dst").getAsString()
                    : null;
        } catch (Exception e) {
            logger.severe("解析失败: " + jsonResult);
            return null;
        }
    }
}