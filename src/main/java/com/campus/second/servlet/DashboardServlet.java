package com.campus.second.servlet;

import com.campus.second.service.DashboardService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 数据看板（FR-11）：调用 DashboardService 获取实时统计指标并转发 dashboard.jsp。 */
public class DashboardServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final DashboardService dashboardService = new DashboardService();

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        req.setAttribute("stats", dashboardService.loadStats());
        req.getRequestDispatcher("/dashboard.jsp").forward(req, resp);
    }
}