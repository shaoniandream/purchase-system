package com.example.purchasesystem.exception;

/**
 * 业务异常：可预期的错误（如数据不存在、业务规则不满足），
 * 由全局异常处理器把 message 原样返回给前端。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(400, message);
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
