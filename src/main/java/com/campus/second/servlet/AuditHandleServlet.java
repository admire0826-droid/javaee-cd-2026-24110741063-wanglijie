package com.campus.second.servlet;

import com.campus.second.exception.BusinessException;
import com.campus.second.service.AuditService;
import com.campus.second.util.SessionUtil;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 审核处理接口（FR-09）：
 * 只负责解析请求参数、调用 AuditService、重定向回列表页；
 * 事务边界（获取连接、开启事务、提交 / 回滚、关闭连接）统一由 Service 层封装。
 */
public class AuditHandleServlet extends BaseServlet {

    private static final long serialVersionUID = 1L;

    private final AuditService auditService = new AuditService();

    @Override
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        req.setCharacterEncoding("UTF-8");
        long reportId = parseReportId(req.getParameter("reportId"));
        String action = req.getParameter("action");   // 审核通过->下架 / 标记违约 / 驳回
        String operator = SessionUtil.getLoginUser(req);

        // 举报不存在时 Service 内部回滚并返回 false，同样重定向回列表页
        auditService.handle(reportId, action, operator);

        resp.sendRedirect(req.getContextPath() + "/audit/list");
    }

    private static long parseReportId(String text) {
        try {
            return Long.parseLong(text == null ? "" : text.trim());
        } catch (NumberFormatException e) {
            throw new BusinessException("举报编号格式不正确");
        }
    }
}