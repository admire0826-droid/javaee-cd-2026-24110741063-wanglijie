package com.campus.second.exception;

/**
 * 数据访问异常：DAO 层捕获 SQLException 后统一包装为该异常并继续向上抛出，
 * 由 Servlet 基类记录日志并返回统一错误页，DAO 内不再吞掉异常或只打印堆栈。
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}