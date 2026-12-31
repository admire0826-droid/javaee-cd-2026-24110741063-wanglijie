package com.campus.second.service;

import com.campus.second.dao.AuditDao;
import com.campus.second.dao.ProductDao;
import com.campus.second.dao.ReportDao;
import com.campus.second.exception.BusinessException;
import com.campus.second.exception.ServiceException;
import com.campus.second.model.Audit;
import com.campus.second.model.Product;
import com.campus.second.model.Report;
import com.campus.second.util.ConnectionProvider;
import com.campus.second.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 审核服务：事务边界统一封装在 Service 层。
 *
 * <p>核心业务规则：举报核实通过后自动将关联商品置为“已下架”，更新举报状态并写入审核流水。
 * 商品下架、举报置已处理、审核流水写入三步共用同一个 Connection，全部成功才 commit，
 * 任一步异常整体 rollback。控制层 AuditHandleServlet 只负责解析参数与重定向，不再直接操作 Connection。</p>
 *
 * <p>事务资源管理：Connection 通过 try-with-resources 获取，代码块结束（含异常路径）自动关闭，避免连接泄漏；
 * 下架商品前先按主键查询商品是否存在，不存在时回滚事务并抛出 BusinessException。</p>
 */
public class AuditService {

    public static final String ACTION_OFF_SHELF = "审核通过->下架";
    public static final String ACTION_BREACH = "标记违约";
    public static final String ACTION_REJECT = "驳回";

    public static final String TARGET_TYPE_PRODUCT = "商品";
    public static final String AUDIT_RESULT_PROCESSED = "已处理";
    public static final String AUDIT_RESULT_REJECTED = "已驳回";
    public static final String DEFAULT_OPERATOR = "admin";

    private static final Set<String> ALLOWED_ACTIONS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(ACTION_OFF_SHELF, ACTION_BREACH, ACTION_REJECT)));

    private static final Logger LOGGER = Logger.getLogger(AuditService.class.getName());

    private final ConnectionProvider connectionProvider;
    private final ReportDao reportDao;
    private final ProductDao productDao;
    private final AuditDao auditDao;

    public AuditService() {
        this(DBUtil::getConnection, new ReportDao(), new ProductDao(), new AuditDao());
    }

    /** 供事务验证程序注入故障连接（同包可见） */
    AuditService(ConnectionProvider connectionProvider, ReportDao reportDao, ProductDao productDao, AuditDao auditDao) {
        this.connectionProvider = connectionProvider;
        this.reportDao = reportDao;
        this.productDao = productDao;
        this.auditDao = auditDao;
    }

    public List<Audit> listAudits() {
        return auditDao.listAll();
    }

    public List<Report> listReports() {
        return reportDao.listAll();
    }

    /**
     * 审核处理（事务边界封装在 Service 层）。
     *
     * @param reportId 举报 ID
     * @param action   处理动作：审核通过-&gt;下架 / 标记违约 / 驳回
     * @param operator 操作人（会话 loginUser，为空时默认 admin）
     * @return true 表示已处理并提交；false 表示举报不存在（已回滚，未写入任何数据）
     * @throws BusinessException 审核动作不在白名单内，或“审核通过-&gt;下架”时举报关联的商品不存在（事务已回滚）
     * @throws ServiceException  获取连接、事务执行或关闭连接失败（事务已回滚）
     */
    public boolean handle(long reportId, String action, String operator) {
        if (action == null || !ALLOWED_ACTIONS.contains(action)) {
            throw new BusinessException("不支持的审核动作：" + action);
        }
        // try-with-resources：无论正常提交、回滚还是抛出异常，Connection 都会在本方法结束时自动关闭
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Report report = reportDao.findById(conn, reportId);
                if (report == null) {
                    conn.rollback();
                    return false;
                }

                Audit audit = new Audit();
                audit.setReportId(reportId);
                audit.setAction(action);
                audit.setOperator((operator == null || operator.trim().isEmpty()) ? DEFAULT_OPERATOR : operator);

                if (ACTION_OFF_SHELF.equals(action) && TARGET_TYPE_PRODUCT.equals(report.getTargetType())) {
                    // 商品状态校验：下架前先在同一事务内查询商品是否存在；不存在则回滚事务并抛出 BusinessException
                    Product product = productDao.findById(conn, report.getTargetId());
                    if (product == null) {
                        conn.rollback();
                        throw new BusinessException("举报关联的商品不存在，无法下架（reportId=" + reportId
                                + "，productId=" + report.getTargetId() + "）");
                    }
                    // 业务规则生效: 商品自动下架（同一事务内联动 products / reports / audits 三张表）
                    productDao.markOffShelf(conn, report.getTargetId());
                    audit.setResult(AUDIT_RESULT_PROCESSED);
                    reportDao.markProcessed(conn, reportId);
                } else if (ACTION_BREACH.equals(action)) {
                    audit.setResult(AUDIT_RESULT_PROCESSED);
                    reportDao.markProcessed(conn, reportId);
                } else {
                    audit.setResult(AUDIT_RESULT_REJECTED);
                }
                auditDao.insert(conn, audit);

                conn.commit();
                return true;
            } catch (BusinessException e) {
                // 商品不存在等业务校验失败：回滚后原样抛出 BusinessException，由 BaseServlet 统一返回 HTTP 400 错误页
                rollbackQuietly(conn);
                throw e;
            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(conn);
                throw new ServiceException("审核处理失败，事务已回滚（reportId=" + reportId + "，action=" + action + "）", e);
            }
        } catch (SQLException e) {
            // 获取连接失败或 try-with-resources 关闭连接失败
            throw new ServiceException("获取或关闭数据库连接失败（reportId=" + reportId + "）", e);
        }
    }

    private static void rollbackQuietly(Connection conn) {
        if (conn == null) {
            return;
        }
        try {
            conn.rollback();
        } catch (SQLException ex) {
            LOGGER.log(Level.WARNING, "事务回滚失败", ex);
        }
    }
}