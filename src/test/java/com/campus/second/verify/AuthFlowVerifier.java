package com.campus.second.verify;

import com.campus.second.filter.AuthFilter;
import com.campus.second.servlet.LoginServlet;
import com.campus.second.util.SessionUtil;

import javax.servlet.FilterChain;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * 登录拦截与 /login 行为验证程序（无需 JUnit、无需数据库与 Tomcat，直接运行 main 方法）。
 *
 * <p>对应第 11 次检查意见：AuthFilter 补充对 /login、/logout 的路径排除，并补充测试用例验证
 * “已登录用户访问 /login 的行为”。使用动态代理模拟 HttpServletRequest / HttpSession /
 * HttpServletResponse / FilterChain / RequestDispatcher，逐个断言：</p>
 * <ul>
 *   <li>V-01 ~ V-05：未登录访问业务地址与业务 JSP 一律 302 跳转 login.jsp，请求不进入后续链路；</li>
 *   <li>V-06 ~ V-11：/login、/logout、/hello、login.jsp、error.jsp 与静态资源在未登录时放行；</li>
 *   <li>V-12 ~ V-14：已登录访问业务地址放行；已登录访问 /login 时 AuthFilter 放行（不重定向到 login.jsp），
 *       由 LoginServlet.handleGet 302 跳转 /product/list；已登录访问 login.jsp 正常放行展示登录页；</li>
 *   <li>V-15：requestURI 含 contextPath 与 ;jsessionid 路径参数时路径解析正确。</li>
 * </ul>
 */
public class AuthFlowVerifier {

    private static final String CTX = "/campus-second";
    private static int failures = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("== AuthFlowVerifier：登录拦截白名单与已登录访问 /login 行为验证（不依赖数据库与容器） ==");
        AuthFilter filter = new AuthFilter();

        Scenario s1 = filter(filter, "/product/list", "GET", null, false);
        check("V-01 未登录 GET /product/list → 拦截并 302 到 " + CTX + "/login.jsp",
                !s1.chainCalled && (CTX + "/login.jsp").equals(s1.redirect));

        Scenario s2 = filter(filter, "/dashboard", "GET", "admin", false);
        check("V-02 已登录 GET /dashboard → 放行（FilterChain 被调用）",
                s2.chainCalled && s2.redirect == null);

        Scenario s3 = filter(filter, "/login", "GET", null, false);
        check("V-03 未登录 GET /login → /login 属于排除路径，放行（FilterChain 被调用、不重定向）",
                s3.chainCalled && s3.redirect == null);

        Scenario s4 = filter(filter, "/logout", "GET", null, false);
        check("V-04 未登录 GET /logout → /logout 属于排除路径，放行",
                s4.chainCalled && s4.redirect == null);

        Scenario s5 = filter(filter, "/hello", "GET", null, false);
        check("V-05 未登录 GET /hello → 公开路径放行（状态探测无需登录）",
                s5.chainCalled && s5.redirect == null);

        Scenario s6 = filter(filter, "/dashboard.jsp", "GET", null, false);
        check("V-06 未登录直接访问 /dashboard.jsp → 拦截并 302 到 login.jsp（/* 映射覆盖业务 JSP）",
                !s6.chainCalled && (CTX + "/login.jsp").equals(s6.redirect));

        Scenario s7 = filter(filter, "/product/list", "GET", null, true);
        check("V-07 存在会话但 loginUser 为空 → 仍视为未登录并拦截",
                !s7.chainCalled && (CTX + "/login.jsp").equals(s7.redirect));

        Scenario s8 = filter(filter, "/login.jsp", "GET", null, false);
        check("V-08 未登录 GET /login.jsp → 登录页放行",
                s8.chainCalled && s8.redirect == null);

        Scenario s9 = filter(filter, "/error.jsp", "GET", null, false);
        check("V-09 未登录 GET /error.jsp → 统一错误页放行",
                s9.chainCalled && s9.redirect == null);

        Scenario s10 = filter(filter, "/static/app.css", "GET", null, false);
        check("V-10 未登录 GET /static/app.css → 静态资源放行",
                s10.chainCalled && s10.redirect == null);

        Scenario s11 = filter(filter, "/product/list;jsessionid=TESTID", "GET", null, false);
        check("V-11 未登录 GET /product/list;jsessionid=TESTID → 去掉路径参数后按 /product/list 拦截",
                !s11.chainCalled && (CTX + "/login.jsp").equals(s11.redirect));

        Scenario s12 = filter(filter, "/product/list;jsessionid=TESTID", "GET", "admin", false);
        check("V-12 已登录 GET /product/list;jsessionid=TESTID → 路径解析正确并放行",
                s12.chainCalled && s12.redirect == null);

        // 已登录用户访问 /login：AuthFilter 放行（不拦截、不重定向到 login.jsp），由 LoginServlet 处理
        Scenario s13 = filter(filter, "/login", "GET", "admin", false);
        check("V-13 已登录 GET /login → AuthFilter 放行（不重定向到 login.jsp）",
                s13.chainCalled && s13.redirect == null);

        Scenario s14 = loginGet("/login", "admin");
        check("V-14 已登录用户 GET /login → LoginServlet 302 跳转 " + CTX + "/product/list（不重复登录）",
                (CTX + "/product/list").equals(s14.redirect) && s14.forwarded == null && s14.status == 0);

        Scenario s15 = loginGet("/login", null);
        check("V-15 未登录用户 GET /login → LoginServlet forward 到 /login.jsp 展示登录页",
                "/login.jsp".equals(s15.forwarded) && s15.redirect == null);

        Scenario s16 = filter(filter, "/login.jsp", "GET", "admin", false);
        check("V-16 已登录 GET /login.jsp → 公开路径放行（可正常访问登录页）",
                s16.chainCalled && s16.redirect == null);

        Scenario s17 = filter(filter, "/user/list", "POST", null, false);
        check("V-17 未登录 POST /user/list → 拦截并 302 到 login.jsp",
                !s17.chainCalled && (CTX + "/login.jsp").equals(s17.redirect));

        if (failures == 0) {
            System.out.println("RESULT: ALL PASSED");
        } else {
            System.out.println("RESULT: FAILED (" + failures + ")");
            System.exit(1);
        }
    }

    /** 通过 AuthFilter 执行一次请求，返回观测结果 */
    private static Scenario filter(AuthFilter authFilter, String path, String method, String loginUser,
                                   boolean emptySession) throws Exception {
        Scenario s = new Scenario();
        HttpServletRequest req = request(path, method, loginUser, emptySession, s);
        HttpServletResponse resp = response(s);
        FilterChain chain = (FilterChain) Proxy.newProxyInstance(AuthFlowVerifier.class.getClassLoader(),
                new Class<?>[]{FilterChain.class}, (proxy, m, args) -> {
                    if ("doFilter".equals(m.getName())) {
                        s.chainCalled = true;
                        return null;
                    }
                    return defaultReturn(m);
                });
        authFilter.doFilter(req, resp, chain);
        return s;
    }

    /** LoginServlet 的 doGet 在 BaseServlet 中是 protected final，这里通过同包子类暴露给验证程序调用 */
    static class TestableLoginServlet extends LoginServlet {
        private static final long serialVersionUID = 1L;

        void invokeGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
            doGet(req, resp);
        }
    }

    /** 模拟一次 GET /login 请求并调用 LoginServlet.doGet */
    private static Scenario loginGet(String path, String loginUser) throws Exception {
        Scenario s = new Scenario();
        HttpServletRequest req = request(path, "GET", loginUser, false, s);
        HttpServletResponse resp = response(s);
        new TestableLoginServlet().invokeGet(req, resp);
        return s;
    }

    private static HttpServletRequest request(String path, String method, String loginUser, boolean emptySession,
                                             Scenario s) {
        Map<String, Object> attrs = new HashMap<>();
        String uri = CTX + path;
        HttpSession session = null;
        if (loginUser != null || emptySession) {
            Map<String, Object> sessionAttrs = new HashMap<>();
            if (loginUser != null) {
                sessionAttrs.put(SessionUtil.LOGIN_USER, loginUser);
            }
            session = (HttpSession) Proxy.newProxyInstance(AuthFlowVerifier.class.getClassLoader(),
                    new Class<?>[]{HttpSession.class}, (proxy, m, args) -> {
                        switch (m.getName()) {
                            case "getAttribute":
                                return sessionAttrs.get(args[0]);
                            case "setAttribute":
                                sessionAttrs.put((String) args[0], args[1]);
                                return null;
                            case "removeAttribute":
                                sessionAttrs.remove(args[0]);
                                return null;
                            case "invalidate":
                                sessionAttrs.clear();
                                return null;
                            case "getId":
                                return "TEST-SESSION-ID";
                            case "toString":
                                return "MockHttpSession";
                            case "hashCode":
                                return System.identityHashCode(proxy);
                            case "equals":
                                return proxy == args[0];
                            default:
                                return defaultReturn(m);
                        }
                    });
        }
        final HttpSession sessionRef = session;
        return (HttpServletRequest) Proxy.newProxyInstance(AuthFlowVerifier.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class}, (proxy, m, args) -> {
                    switch (m.getName()) {
                        case "getContextPath":
                            return CTX;
                        case "getRequestURI":
                            return uri;
                        case "getMethod":
                            return method;
                        case "getServletPath":
                            return path;
                        case "getSession":
                            if (args != null && args.length == 1 && Boolean.FALSE.equals(args[0])) {
                                return sessionRef;
                            }
                            return sessionRef;
                        case "getRequestDispatcher":
                            final String target = String.valueOf(args[0]);
                            return Proxy.newProxyInstance(AuthFlowVerifier.class.getClassLoader(),
                                    new Class<?>[]{RequestDispatcher.class}, (p2, m2, a2) -> {
                                        if ("forward".equals(m2.getName())) {
                                            s.forwarded = target;
                                            return null;
                                        }
                                        return defaultReturn(m2);
                                    });
                        case "setAttribute":
                            attrs.put((String) args[0], args[1]);
                            return null;
                        case "getAttribute":
                            return attrs.get(args[0]);
                        case "removeAttribute":
                            attrs.remove(args[0]);
                            return null;
                        case "getParameter":
                            return null;
                        case "toString":
                            return "MockHttpServletRequest[" + method + " " + uri + "]";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            return defaultReturn(m);
                    }
                });
    }

    private static HttpServletResponse response(Scenario s) {
        return (HttpServletResponse) Proxy.newProxyInstance(AuthFlowVerifier.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class}, (proxy, m, args) -> {
                    switch (m.getName()) {
                        case "sendRedirect":
                            s.redirect = String.valueOf(args[0]);
                            return null;
                        case "isCommitted":
                            return false;
                        case "reset":
                            return null;
                        case "setStatus":
                            s.status = (Integer) args[0];
                            return null;
                        case "sendError":
                            s.status = (Integer) args[0];
                            return null;
                        case "toString":
                            return "MockHttpServletResponse";
                        case "hashCode":
                            return System.identityHashCode(proxy);
                        case "equals":
                            return proxy == args[0];
                        default:
                            return defaultReturn(m);
                    }
                });
    }

    /** 为未显式实现的接口方法返回类型默认值（基本类型返回 0/false，引用类型返回 null） */
    private static Object defaultReturn(Method m) {
        Class<?> rt = m.getReturnType();
        if (rt == boolean.class) {
            return false;
        }
        if (rt == int.class) {
            return 0;
        }
        if (rt == long.class) {
            return 0L;
        }
        if (rt == void.class) {
            return null;
        }
        return null;
    }

    private static void check(String name, boolean passed) {
        System.out.println("  [" + (passed ? "PASS" : "FAIL") + "] " + name);
        if (!passed) {
            failures++;
        }
    }

    /** 单次请求的观测结果 */
    private static class Scenario {
        boolean chainCalled;
        String redirect;
        String forwarded;
        int status;
    }
}
