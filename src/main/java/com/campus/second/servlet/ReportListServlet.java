package com.campus.second.servlet;

import com.campus.second.service.ReportService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 举报列表（FR-07）。 */
public class ReportListServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final ReportService reportService = new ReportService();

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        req.setAttribute("reports", reportService.listAll());
        req.getRequestDispatcher("/report/list.jsp").forward(req, resp);
    }
}