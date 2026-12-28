package com.campus.second.servlet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;

public class HelloServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("contentType", "text/html;charset=UTF-8");
        req.setAttribute("response", "校园二手交易平台 服务状态:OK");
        req.setAttribute("serverTime", new Date());
        req.getRequestDispatcher("/hello.jsp").forward(req, resp);
    }
}
