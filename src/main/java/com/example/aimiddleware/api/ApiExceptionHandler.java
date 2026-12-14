package com.example.aimiddleware.api;

import java.time.Instant;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    /** 将请求体参数校验错误转换为统一的 HTTP 400 错误响应。
     * @param exception Spring 校验框架产生的异常
     * @return 包含首个字段错误信息的响应实体
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> invalidRequest(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst().map(error -> error.getField() + " " + error.getDefaultMessage())
                .orElse("请求参数不合法");
        return response(HttpStatus.BAD_REQUEST, message);
    }

    /** 将业务参数不合法异常转换为 HTTP 400。
     * @param exception 描述无效参数的异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiError> badRequest(IllegalArgumentException exception) {
        return response(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    /** 将查询对象不存在的异常转换为 HTTP 404。
     * @param exception 描述未找到对象的异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(NoSuchElementException.class)
    ResponseEntity<ApiError> notFound(NoSuchElementException exception) {
        return response(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    /** 将外部模型服务或服务状态错误转换为 HTTP 502。
     * @param exception 描述服务调用失败的异常
     * @return 统一格式的错误响应
     */
    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<ApiError> serviceError(IllegalStateException exception) {
        return response(HttpStatus.BAD_GATEWAY, exception.getMessage());
    }

    /** 兜底处理未预期异常，避免向客户端泄露内部异常细节。
     * @param exception 未预期的异常
     * @return 统一格式的 HTTP 500 响应
     */
    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> unexpected(Exception exception) {
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "服务内部错误");
    }

    /** 按给定状态和说明构造带时间戳的统一错误响应。
     * @param status HTTP 状态码
     * @param message 可向客户端展示的错误说明
     * @return 错误响应实体
     */
    private ResponseEntity<ApiError> response(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ApiError(Instant.now(), status.value(), message));
    }

    /** 统一 API 错误响应体。
     * @param timestamp 错误发生时间
     * @param status HTTP 状态码
     * @param message 面向调用方的错误说明
     */
    public record ApiError(Instant timestamp, int status, String message) { }
}
