package com.health.exception;

import com.health.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.catalina.connector.ClientAbortException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice(basePackages = "com.health.controller")
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ================== 参数校验异常 ==================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> handleValidationException(MethodArgumentNotValidException ex) {
        // 收集错误信息
        BindingResult bindingResult = ex.getBindingResult();
        List<FieldError> fieldErrors = bindingResult.getFieldErrors();
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : fieldErrors) {
            errors.put(error.getField(), error.getDefaultMessage());
        }

        log.warn("参数校验失败: {}", errors);
        // 使用 Result 的 validationError 方法
        return new ResponseEntity<>(
                Result.validationError("参数校验失败", errors),
                HttpStatus.BAD_REQUEST
        );
    }

    // ================== 业务异常 ==================
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<Void>> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        // 使用 Result 的 error 方法（code=400）
        return new ResponseEntity<>(
                Result.businessError(e.getMessage()),
                HttpStatus.BAD_REQUEST
        );
    }

    // ================== 数据库唯一约束异常 ==================
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Result<Void>> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        log.warn("数据冲突: {}", e.getMessage());
        // 判断是否为唯一约束冲突（示例逻辑，需根据实际数据库错误信息调整）
        String message = e.getMessage().contains("Duplicate entry")
                ? "数据已存在（手机号/用户名可能重复）"
                : "数据操作失败";
        // 使用 Result 的 error 方法（code=409）
        return new ResponseEntity<>(
                Result.error("409", message),
                HttpStatus.CONFLICT
        );
    }

    // ================== 系统异常 ==================
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception e, HttpServletRequest request) {
        // 排除静态资源请求，让Spring的静态资源处理器处理
        String requestPath = request.getRequestURI();
        if (requestPath != null && (requestPath.startsWith("/files/") || requestPath.startsWith("/upload/"))) {
            log.debug("静态资源请求异常，不处理，交由Spring处理: {}", requestPath);
            // 对于静态资源请求，返回404 JSON
            return new ResponseEntity<>(
                    Result.error("404", "文件不存在"),
                    HttpStatus.NOT_FOUND
            );
        }
        
        log.error("系统异常: ", e);
        // 使用 Result 的 serverError 方法（code=500）
        return new ResponseEntity<>(
                Result.serverError("服务器内部错误"),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
    // 新增客户端中断处理
    @ExceptionHandler(ClientAbortException.class)
    public void handleClientAbort(ClientAbortException e) {
        log.debug("客户端中断请求: {}", e.getMessage()); // 使用 DEBUG 级别日志
    }
}