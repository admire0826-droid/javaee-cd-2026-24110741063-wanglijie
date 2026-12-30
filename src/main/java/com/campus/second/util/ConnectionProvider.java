package com.campus.second.util;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 数据库连接提供者：Service 层通过该接口获取连接，默认实现为 {@link DBUtil}。
 * 事务验证程序可注入包装连接，在指定 SQL 执行前抛出 SQLException 以模拟网络中断。
 */
@FunctionalInterface
public interface ConnectionProvider {

    Connection getConnection() throws SQLException;
}