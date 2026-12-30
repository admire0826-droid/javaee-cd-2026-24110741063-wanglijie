package com.campus.second.servlet;

import com.campus.second.service.AuditService;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/** 审核管理页面（FR-08）：展示举报处理区与审核流水区。 */
public class AuditListServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final AuditService auditService = new AuditService();

    @Override
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        req.setAttribute("audits", auditService.listAudits());
        req.setAttribute("pendingReports", auditService.listReports());
        req.getRequestDispatcher("/audit/list.jsp").forward(req, resp);
    }
}