package com.campus.second.servlet;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;

/** 服务状态探测（FR-12）：无需登录，返回服务状态与服务器时间。 */
public class HelloServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        req.setAttribute("contentType", "text/html;charset=UTF-8");
        req.setAttribute("response", "校园二手交易平台 服务状态:OK");
        req.setAttribute("serverTime", new Date());
        req.getRequestDispatcher("/hello.jsp").forward(req, resp);
    }
}