package com.campus.second.exception;

/**
 * 业务校验异常：请求参数或业务规则不满足要求时抛出（例如审核动作不在白名单内），
 * Servlet 基类统一返回 HTTP 400 并在错误页提示具体原因。
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }
}