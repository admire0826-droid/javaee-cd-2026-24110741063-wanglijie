package com.campus.second.servlet;

import com.campus.second.exception.BusinessException;
import com.campus.second.exception.DataAccessException;
import com.campus.second.exception.ServiceException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet 基类：统一分发 doGet / doPost 到 handleGet / handlePost，并集中处理各层向上抛出的异常。
 *
 * <ul>
 *   <li>业务校验异常（BusinessException）→ HTTP 400 + 错误页显示具体原因；</li>
 *   <li>数据访问异常（DataAccessException）与服务异常（ServiceException）→ 记录 SEVERE 日志 + HTTP 500 统一错误页；</li>
 *   <li>其他未知异常 → 同上，不向页面输出异常堆栈。</li>
 * </ul>
 *
 * 子类只负责解析请求参数、调用 Service、设置 request 属性与转发 / 重定向，不再各自编写 try/catch。
 */
public abstract class BaseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String ERROR_VIEW = "/error.jsp";

    @Override
    protected final void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            handleGet(req, resp);
        } catch (ServletException | IOException e) {
            throw e;
        } catch (Exception e) {
            handleException(req, resp, e);
        }
    }

    @Override
    protected final void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            handlePost(req, resp);
        } catch (ServletException | IOException e) {
            throw e;
        } catch (Exception e) {
            handleException(req, resp, e);
        }
    }

    /** 子类按需覆写：处理 GET 请求 */
    protected void handleGet(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "不支持 GET 请求");
    }

    /** 子类按需覆写：处理 POST 请求 */
    protected void handlePost(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED, "不支持 POST 请求");
    }

    /** 统一异常处理：按异常类型记录日志并转发到统一错误页 */
    protected void handleException(HttpServletRequest req, HttpServletResponse resp, Exception e)
            throws ServletException, IOException {
        Logger logger = Logger.getLogger(getClass().getName());
        String target = req.getMethod() + " " + req.getRequestURI();
        if (e instanceof BusinessException) {
            logger.log(Level.WARNING, "业务校验未通过: " + target + " - " + e.getMessage(), e);
            renderError(req, resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        }
        if (e instanceof DataAccessException || e instanceof ServiceException) {
            logger.log(Level.SEVERE, "业务处理失败: " + target + " - " + e.getMessage(), e);
        } else {
            logger.log(Level.SEVERE, "请求处理异常: " + target, e);
        }
        renderError(req, resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "系统处理请求时发生异常，本次操作未生效，请稍后重试。");
    }

    private void renderError(HttpServletRequest req, HttpServletResponse resp, int status, String message)
            throws ServletException, IOException {
        if (resp.isCommitted()) {
            return;
        }
        resp.reset();
        resp.setStatus(status);
        req.setAttribute("errorStatus", status);
        req.setAttribute("errorMessage", message);
        req.getRequestDispatcher(ERROR_VIEW).forward(req, resp);
    }
}