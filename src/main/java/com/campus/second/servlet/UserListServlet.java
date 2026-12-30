package com.campus.second.servlet;

import com.campus.second.service.UserService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 用户管理（FR-10）。 */
public class UserListServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final UserService userService = new UserService();

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        req.setAttribute("users", userService.listAll());
        req.getRequestDispatcher("/user/list.jsp").forward(req, resp);
    }
}