package com.campus.second.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库工具类：类加载时读取 classpath 下的 db.properties 并注册 JDBC 驱动。
 * 连接参数默认取自 db.properties；验证程序可通过 JVM 参数
 * -Dcampus.jdbc.url / -Dcampus.jdbc.username / -Dcampus.jdbc.password 临时覆盖（例如指向临时验证库）。
 */
public final class DBUtil {

    private static final Properties PROPS = new Properties();

    private static final String OVERRIDE_URL = "campus.jdbc.url";
    private static final String OVERRIDE_USERNAME = "campus.jdbc.username";
    private static final String OVERRIDE_PASSWORD = "campus.jdbc.password";

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("classpath 下未找到 db.properties");
            }
            PROPS.load(in);
            Class.forName(PROPS.getProperty("jdbc.driver"));
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBUtil() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                System.getProperty(OVERRIDE_URL, PROPS.getProperty("jdbc.url")),
                System.getProperty(OVERRIDE_USERNAME, PROPS.getProperty("jdbc.username")),
                System.getProperty(OVERRIDE_PASSWORD, PROPS.getProperty("jdbc.password")));
    }
}