package com.campus.second.servlet;

import com.campus.second.dao.AuditDao;
import com.campus.second.dao.ProductDao;
import com.campus.second.dao.ReportDao;
import com.campus.second.model.Audit;
import com.campus.second.model.Report;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;

public class AuditHandleServlet extends HttpServlet {

    /**
     * 业务规则: 审核通过 -> 自动将关联商品置"已下架"并通知卖家(记录审核流水)。
     * 三个 DAO 操作共用同一个 Connection，在同一个事务内提交或回滚。
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        long reportId = Long.parseLong(req.getParameter("reportId"));
        String action = req.getParameter("action");   // 审核通过->下架 / 标记违约 / 驳回
        String operator = (String) req.getSession().getAttribute("loginUser");

        ReportDao reportDao = new ReportDao();
        AuditDao auditDao = new AuditDao();
        ProductDao productDao = new ProductDao();

        Connection conn = null;
        try {
            conn = com.campus.second.util.DBUtil.getConnection();
            conn.setAutoCommit(false);

            Report report = reportDao.findById(conn, reportId);
            if (report == null) {
                conn.rollback();
                resp.sendRedirect(req.getContextPath() + "/audit/list");
                return;
            }

            Audit audit = new Audit();
            audit.setReportId(reportId);
            audit.setAction(action);
            audit.setOperator(operator == null ? "admin" : operator);

            if ("审核通过->下架".equals(action) && "商品".equals(report.getTargetType())) {
                // 业务规则生效: 商品自动下架（同一事务内联动 products / reports / audits 三张表）
                productDao.markOffShelf(conn, report.getTargetId());
                audit.setResult("已处理");
                reportDao.markProcessed(conn, reportId);
            } else if ("标记违约".equals(action)) {
                audit.setResult("已处理");
                reportDao.markProcessed(conn, reportId);
            } else {
                audit.setResult("已驳回");
            }
            auditDao.insert(conn, audit);

            conn.commit();
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ignore) { }
            }
            throw new ServletException(e);
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (Exception ignore) { }
            }
        }
        resp.sendRedirect(req.getContextPath() + "/audit/list");
    }
}