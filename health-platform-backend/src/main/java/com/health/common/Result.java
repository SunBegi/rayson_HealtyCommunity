package com.health.common;

/**
 * @Author: 黄日盛
 * @ClassName: Result
 * @Description: 统一结构返回类
 * @Date: 2025-05-12 15:10
 * @Version: 1.0
 */
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.HashMap;
import java.util.Collections;

@Data
public class Result<T> {
    private boolean success;
    private String code;
    private String message;
    private T data;
    private Map<String, String> errors;
    private LocalDateTime timestamp = LocalDateTime.now();

    // ========== 成功响应 ==========
    public static <T> Result<T> success() {
        return success(null, "操作成功");
    }

    public static <T> Result<T> success(T data) {
        return success(data, "操作成功");
    }

    public static <T> Result<T> success(T data, String message) {
        Result<T> result = new Result<>();
        result.setSuccess(true);
        result.setCode("200");
        result.setMessage(message);
        result.setData(data);
        return result;
    }

    // ========== 通用错误 ==========
    public static <T> Result<T> error() {
        return error("500", "系统错误");
    }

    public static <T> Result<T> error(String message) {
        return error("500", message);
    }

    public static <T> Result<T> error(String code, String message) {
        Result<T> result = new Result<>();
        result.setSuccess(false);
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

    // ========== 业务错误 ==========
    public static <T> Result<T> businessError(String message) {
        return error("400", message);
    }

    // ========== 参数校验错误 ==========
    public static Result<Void> validationError(String message) {
        return validationError(message, Collections.emptyMap());
    }

    public static Result<Void> validationError(Map<String, String> errors) {
        return validationError("参数校验失败", errors);
    }

    public static Result<Void> validationError(String message, Map<String, String> errors) {
        Result<Void> result = new Result<>();
        result.setSuccess(false);
        result.setCode("400");
        result.setMessage(message);
        result.setErrors(errors);
        return result;
    }

    // ========== 认证授权错误 ==========
    public static <T> Result<T> unauthorized() {
        return error("401", "未授权访问");
    }

    public static <T> Result<T> unauthorized(String message) {
        return error("401", message);
    }

    public static <T> Result<T> forbidden() {
        return error("403", "禁止访问");
    }

    // ========== 数据相关错误 ==========
    public static <T> Result<T> notFound() {
        return error("404", "资源不存在");
    }

    public static <T> Result<T> dataConflict() {
        return error("409", "数据冲突");
    }

    // ========== 服务器错误 ==========
    public static <T> Result<T> serverError() {
        return error("500", "服务器内部错误");
    }

    public static <T> Result<T> serverError(String message) {
        return error("500", message);
    }

    // ========== 链式调用支持 ==========
    public Result<T> code(String code) {
        this.code = code;
        return this;
    }

    public Result<T> message(String message) {
        this.message = message;
        return this;
    }

    public Result<T> data(T data) {
        this.data = data;
        return this;
    }

    public Result<T> addError(String field, String error) {
        if (this.errors == null) {
            this.errors = new HashMap<>();
        }
        this.errors.put(field, error);
        return this;
    }
}