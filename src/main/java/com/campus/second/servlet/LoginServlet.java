package com.campus.second.servlet;

import com.campus.second.model.User;
import com.campus.second.service.UserService;
import com.campus.second.util.SessionUtil;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 管理员登录（FR-01）：校验通过后通过 SessionUtil 写入 loginUser，失败回登录页提示。 */
public class LoginServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final UserService userService = new UserService();

    /**
     * GET /login：未登录时展示登录页；已登录用户再次访问时不再重复登录，直接 302 跳转后台首页 /product/list。
     * （AuthFilter 已将 /login 列入排除路径，请求会直接进入本方法，由本方法决定响应。）
     */
    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        if (SessionUtil.isLoggedIn(req)) {
            resp.sendRedirect(req.getContextPath() + "/product/list");
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        User user = userService.login(username, password);
        if (user != null) {
            SessionUtil.login(req, user.getUsername());
            resp.sendRedirect(req.getContextPath() + "/product/list");
            return;
        }
        req.setAttribute("error", "用户名或密码错误");
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }
}