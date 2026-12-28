package com.campus.second.servlet;

import com.campus.second.dao.AuditDao;
import com.campus.second.dao.ReportDao;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class AuditListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("audits", new AuditDao().listAll());
            req.setAttribute("pendingReports", new ReportDao().listAll());
            req.getRequestDispatcher("/audit/list.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
