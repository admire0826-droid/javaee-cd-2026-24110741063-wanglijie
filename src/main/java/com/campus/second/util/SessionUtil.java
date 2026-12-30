package com.campus.second.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * 会话工具类：统一登录用户的写入、读取与注销。
 * AuthFilter、LoginServlet、LogoutServlet、AuditHandleServlet 共用本类，
 * 不再各自重复编写 session 判空与 loginUser 属性读取逻辑。
 */
public final class SessionUtil {

    /** 会话中保存登录用户名的属性名 */
    public static final String LOGIN_USER = "loginUser";

    private SessionUtil() {
    }

    /** 获取当前登录用户名；未登录或会话不存在时返回 null */
    public static String getLoginUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object user = session.getAttribute(LOGIN_USER);
        return user == null ? null : user.toString();
    }

    /** 当前请求是否已登录 */
    public static boolean isLoggedIn(HttpServletRequest request) {
        return getLoginUser(request) != null;
    }

    /** 登录成功：写入会话属性 loginUser */
    public static void login(HttpServletRequest request, String username) {
        request.getSession().setAttribute(LOGIN_USER, username);
    }

    /** 注销：销毁现有会话 */
    public static void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}