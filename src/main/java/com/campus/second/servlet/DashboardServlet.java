package com.campus.second.servlet;

import com.campus.second.dao.OrderDao;
import com.campus.second.dao.ProductDao;
import com.campus.second.dao.ReportDao;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            req.setAttribute("productCount", new ProductDao().listAll().size());
            req.setAttribute("orderCount", new OrderDao().listAll().size());
            req.setAttribute("reportCount", new ReportDao().listAll().size());
            req.setAttribute("serverTime", new java.util.Date());
            req.getRequestDispatcher("/dashboard.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
