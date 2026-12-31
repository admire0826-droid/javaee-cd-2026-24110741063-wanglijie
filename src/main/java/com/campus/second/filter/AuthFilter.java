package com.campus.second.filter;

import com.campus.second.util.SessionUtil;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 登录拦截过滤器：统一校验会话中的 loginUser（校验逻辑复用 SessionUtil），
 * 未登录访问受保护地址一律 302 跳转 login.jsp；已登录请求放行到对应 Servlet。
 *
 * <p>在 web.xml 中以 /* 全路径映射，采用“白名单放行 + 其余全部拦截”的方式：</p>
 * <ul>
 *   <li>路径排除：/login、/logout 不参与登录校验，直接放行（已登录用户访问 /login 由 LoginServlet 决定跳回后台首页）；</li>
 *   <li>公开页面：login.jsp、/hello、/hello.jsp、error.jsp 与静态资源（css/js/图片等）直接放行；</li>
 *   <li>其余路径（/product/*、/order/*、/report/*、/audit/*、/user/*、/dashboard 及各业务 JSP）均需登录，
 *       未登录 302 跳转 login.jsp。</li>
 * </ul>
 */
public class AuthFilter implements Filter {

    /** 登录校验排除路径（精确匹配，相对 contextPath）：登录与注销接口 */
    private static final Set<String> AUTH_EXCLUDED_PATHS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("/login", "/logout")));

    /** 其他公开路径（精确匹配）：登录页、状态探测、统一错误页、站点图标 */
    private static final Set<String> PUBLIC_PATHS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("/login.jsp", "/hello", "/hello.jsp", "/error.jsp", "/favicon.ico")));

    /** 静态资源后缀：不拦截 */
    private static final String[] STATIC_SUFFIXES = {
            ".css", ".js", ".png", ".jpg", ".jpeg", ".gif", ".ico", ".svg", ".woff", ".woff2"
    };

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) resp;
        String path = resolvePath(request);

        // 路径排除：/login 与 /logout 不做登录校验，直接放行
        if (path.equals("/login") || path.equals("/logout")) {
            chain.doFilter(request, response);
            return;
        }
        // 其他公开路径与静态资源放行
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }
        if (!SessionUtil.isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        chain.doFilter(request, response);
    }

    /**
     * 解析应用内路径：去掉 contextPath 与 ;jsessionid 等路径参数。
     * 例如 requestURI=/campus-second/product/list、contextPath=/campus-second → 返回 /product/list。
     */
    static String resolvePath(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri == null) {
            return "";
        }
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
            uri = uri.substring(contextPath.length());
        }
        int semicolon = uri.indexOf(';');
        if (semicolon >= 0) {
            uri = uri.substring(0, semicolon);
        }
        return uri.isEmpty() ? "/" : uri;
    }

    /** 是否为公开路径或静态资源 */
    static boolean isPublicPath(String path) {
        if (AUTH_EXCLUDED_PATHS.contains(path) || PUBLIC_PATHS.contains(path)) {
            return true;
        }
        String lower = path.toLowerCase(Locale.ROOT);
        for (String suffix : STATIC_SUFFIXES) {
            if (lower.endsWith(suffix)) {
                return true;
            }
        }
        return false;
    }
}
