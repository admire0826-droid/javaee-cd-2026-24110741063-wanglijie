package com.campus.second.servlet;

import com.campus.second.util.SessionUtil;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 注销（FR-02）：销毁会话并回到登录页。 */
public class LogoutServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        SessionUtil.logout(req);
        resp.sendRedirect(req.getContextPath() + "/login.jsp");
    }
}