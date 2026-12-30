package com.campus.second.exception;

/**
 * 业务服务异常：Service 层事务执行失败（如审核联动写库异常）时抛出，
 * 原始异常保存在 cause 中，由 Servlet 基类统一处理。
 */
public class ServiceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}