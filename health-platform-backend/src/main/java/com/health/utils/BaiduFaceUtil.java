package com.health.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class BaiduFaceUtil {

    @Value("${baidu.face.api-key}")
    private String apiKey;

    @Value("${baidu.face.secret-key}")
    private String secretKey;

    private String accessToken;
    private static final String FACE_SEARCH_URL = "https://aip.baidubce.com/rest/2.0/face/v3/search";
    private static final String FACE_DETECT_URL = "https://aip.baidubce.com/rest/2.0/face/v3/detect";
    private static final String FACE_REGISTER_URL = "https://aip.baidubce.com/rest/2.0/face/v3/faceset/user/add";
    private static final String FACE_GROUP_ADD_URL = "https://aip.baidubce.com/rest/2.0/face/v3/faceset/group/add";
    private static final String GROUP_ID = "Healthy_communityPlatform_User";//百度云中，可视化人脸库，用户组名
    private static final String GROUP_ID_admin = "Healthy_communityPlatform_admin";//百度云中，可视化人脸库，用户组名-管理端

    /**
     * 获取百度云访问令牌
     */
    private String getAccessToken() {
        if (accessToken != null) {
            return accessToken;
        }

        try {
            String tokenUrl = String.format(
                    "https://aip.baidubce.com/oauth/2.0/token?grant_type=client_credentials&client_id=%s&client_secret=%s",
                    apiKey, secretKey
            );

            URL url = new URL(tokenUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);

            InputStream inputStream = conn.getInputStream();
            ByteArrayOutputStream result = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) != -1) {
                result.write(buffer, 0, length);
            }

            JSONObject jsonObject = JSON.parseObject(result.toString("UTF-8"));
            accessToken = jsonObject.getString("access_token");
            return accessToken;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 确保用户组存在
     */
    private void ensureGroupExists() {
        try {
            JSONObject params = new JSONObject();
            params.put("group_id", GROUP_ID);

            String result = request(FACE_GROUP_ADD_URL, params);
            JSONObject jsonResult = JSON.parseObject(result);

            // 如果返回错误码223103，说明组已存在，这是正常的
            if (jsonResult.getInteger("error_code") != 0 && jsonResult.getInteger("error_code") != 223103) {
                throw new RuntimeException("创建用户组失败：" + jsonResult.getString("error_msg"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 人脸搜索（用户版）
     * @param image 图片字节数组
     * @return 匹配的用户ID
     */
    public String faceSearch(byte[] image) {
        try {
            String base64Image = java.util.Base64.getEncoder().encodeToString(image);

            JSONObject params = new JSONObject();
            params.put("image", base64Image);
            params.put("image_type", "BASE64");
            params.put("group_id_list", GROUP_ID);
            params.put("match_threshold", 80); // 匹配阈值

            String result = request(FACE_SEARCH_URL, params);
            JSONObject jsonResult = JSON.parseObject(result);

            if (jsonResult.getInteger("error_code") == 0) {
                JSONObject resultObj = jsonResult.getJSONObject("result");
                List<JSONObject> userList = resultObj.getJSONArray("user_list").toJavaList(JSONObject.class);

                if (!userList.isEmpty()) {
                    JSONObject bestMatch = userList.get(0);
                    if (bestMatch.getDouble("score") >= 80) {
                        return bestMatch.getString("user_id");
                    }
                }
            } else {
                System.out.println("人脸搜索失败：" + jsonResult.getString("error_msg"));
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 人脸搜索（管理员版）
     * @param image 图片字节数组
     * @return 匹配的管理员手机号
     */
    public String faceSearchAdmin(byte[] image) {
        try {
            String base64Image = java.util.Base64.getEncoder().encodeToString(image);

            JSONObject params = new JSONObject();
            params.put("image", base64Image);
            params.put("image_type", "BASE64");
            params.put("group_id_list", GROUP_ID_admin);
            params.put("match_threshold", 80); // 匹配阈值

            String result = request(FACE_SEARCH_URL, params);
            JSONObject jsonResult = JSON.parseObject(result);

            if (jsonResult.getInteger("error_code") == 0) {
                JSONObject resultObj = jsonResult.getJSONObject("result");
                List<JSONObject> userList = resultObj.getJSONArray("user_list").toJavaList(JSONObject.class);

                if (!userList.isEmpty()) {
                    JSONObject bestMatch = userList.get(0);
                    if (bestMatch.getDouble("score") >= 80) {
                        return bestMatch.getString("user_id");
                    }
                }
            } else {
                System.out.println("管理员人脸搜索失败：" + jsonResult.getString("error_msg"));
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 发送HTTP请求到百度云API
     */
    private String request(String apiUrl, JSONObject params) throws Exception {
        URL url = new URL(apiUrl + "?access_token=" + getAccessToken());
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        conn.getOutputStream().write(params.toString().getBytes());
        conn.getOutputStream().flush();

        InputStream inputStream = conn.getInputStream();
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int length;
        while ((length = inputStream.read(buffer)) != -1) {
            result.write(buffer, 0, length);
        }

        return result.toString("UTF-8");
    }

    /**
     * 人脸注册-用户版
     * @param image 图片字节数组
     * @param username 用户名
     * @param userInfo 用户信息
     * @return 是否注册成功
     */
    public boolean faceRegister(byte[] image, String username, String userInfo) {
        try {
            // 确保用户组存在
            ensureGroupExists();

            // 先进行人脸检测
            if (!detectFace(image)) {
                System.out.println("人脸检测失败：未检测到有效人脸");
                return false;
            }

            String base64Image = java.util.Base64.getEncoder().encodeToString(image);

            JSONObject params = new JSONObject();
            params.put("image", base64Image);
            params.put("image_type", "BASE64");
            params.put("group_id", GROUP_ID);
            params.put("user_id", username);
            params.put("user_info", userInfo);
            params.put("quality_control", "NORMAL");
            params.put("liveness_control", "NORMAL");

            String result = request(FACE_REGISTER_URL, params);
            JSONObject jsonResult = JSON.parseObject(result);

            if (jsonResult.getInteger("error_code") == 0) {
                return true;
            } else {
                System.out.println("人脸注册失败，错误码：" + jsonResult.getInteger("error_code") +
                        "，错误信息：" + jsonResult.getString("error_msg"));
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 人脸注册-用户版
     * @param image 图片字节数组
     * @param username 用户名
     * @param userInfo 用户信息
     * @return 是否注册成功
     */
    public boolean faceRegisterAdmin(byte[] image, String username, String userInfo) {
        try {
            // 确保用户组存在
            ensureGroupExists();

            // 先进行人脸检测
            if (!detectFace(image)) {
                System.out.println("人脸检测失败：未检测到有效人脸");
                return false;
            }

            String base64Image = java.util.Base64.getEncoder().encodeToString(image);

            JSONObject params = new JSONObject();
            params.put("image", base64Image);
            params.put("image_type", "BASE64");
            params.put("group_id", GROUP_ID_admin);
            params.put("user_id", username);
            params.put("user_info", userInfo);
            params.put("quality_control", "NORMAL");
            params.put("liveness_control", "NORMAL");

            String result = request(FACE_REGISTER_URL, params);
            JSONObject jsonResult = JSON.parseObject(result);

            if (jsonResult.getInteger("error_code") == 0) {
                return true;
            } else {
                System.out.println("人脸注册失败，错误码：" + jsonResult.getInteger("error_code") +
                        "，错误信息：" + jsonResult.getString("error_msg"));
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    /**
     * 人脸检测
     * @param image 图片字节数组
     * @return 是否检测到人脸
     */
    private boolean detectFace(byte[] image) {
        try {
            String base64Image = java.util.Base64.getEncoder().encodeToString(image);

            JSONObject params = new JSONObject();
            params.put("image", base64Image);
            params.put("image_type", "BASE64");
            params.put("face_field", "age,beauty,expression,face_shape,gender,glasses,landmark,race,quality,eye_status,emotion,face_type");

            String result = request(FACE_DETECT_URL, params);
            JSONObject jsonResult = JSON.parseObject(result);

            if (jsonResult.getInteger("error_code") == 0) {
                JSONObject resultObj = jsonResult.getJSONObject("result");
                return resultObj.getInteger("face_num") > 0;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 从百度人脸库中删除用户-用户版
     */
    public boolean faceDelete(String phone) {
        try {
            JSONObject params = new JSONObject();
            params.put("user_id", phone);
            params.put("group_id", GROUP_ID);

            String result = request(
                    "https://aip.baidubce.com/rest/2.0/face/v3/faceset/user/delete",
                    params
            );

            return JSON.parseObject(result).getInteger("error_code") == 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 从百度人脸库中删除用户-管理员版
     */
    public boolean faceDeleteAdmin(String phone) {
        try {
            JSONObject params = new JSONObject();
            params.put("user_id", phone);
            params.put("group_id", GROUP_ID_admin);

            String result = request(
                    "https://aip.baidubce.com/rest/2.0/face/v3/faceset/user/delete",
                    params
            );

            return JSON.parseObject(result).getInteger("error_code") == 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
} 