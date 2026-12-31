package com.campus.second.service;

import com.campus.second.dao.AuditDao;
import com.campus.second.dao.ProductDao;
import com.campus.second.dao.ReportDao;
import com.campus.second.exception.BusinessException;
import com.campus.second.exception.ServiceException;
import com.campus.second.model.Product;
import com.campus.second.util.DBUtil;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 审核事务验证程序（无需 JUnit，直接运行 main 方法）。
 *
 * <p>验证目标：审核事务边界已迁移到 AuditService 后，核心业务规则“审核通过->下架”
 * 在正常流程与异常流程下的数据一致性。</p>
 * <ul>
 *   <li>T-01 异常流程（模拟网络中断）：商品下架、举报置已处理之后，写审核流水时连接断开，
 *       整个事务应回滚：商品仍在售、举报仍待处理、audits 无新增；</li>
 *   <li>T-02 正常流程：审核通过->下架 一次性提交：商品已下架、举报已处理、审核流水新增；</li>
 *   <li>T-03 举报不存在：回滚返回 false，不写入任何数据；</li>
 *   <li>T-04 审核动作白名单：非法 action 抛出 BusinessException，不写入任何数据；</li>
 *   <li>T-05 商品状态校验：审核通过-&gt;下架 时举报关联的商品不存在，回滚事务并抛出 BusinessException，
 *       不修改商品/举报、不写入审核流水。</li>
 * </ul>
 *
 * <p>运行示例（可传入临时库 JDBC URL，不传则使用 db.properties 中的 campus_second）：
 * {@code java -cp target/classes;target/test-classes;... com.campus.second.service.AuditServiceTxVerifier "jdbc:mysql://127.0.0.1:3306/zz_verify_tx?..."}</p>
 */
public class AuditServiceTxVerifier {

    private static final long PRODUCT_ROLLBACK = 1099L;
    private static final long REPORT_ROLLBACK = 2099L;
    private static final long PRODUCT_COMMIT = 1098L;
    private static final long REPORT_COMMIT = 2098L;
    private static final long PRODUCT_MISSING = 1097L;
    private static final long REPORT_MISSING = 2097L;
    private static final long REPORT_NOT_EXIST = 999999L;

    private static int failures = 0;

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            System.setProperty("campus.jdbc.url", args[0]);
        }
        try {
            prepareData();

            System.out.println("== T-01 模拟网络中断：审核通过->下架 应整体回滚 ==");
            verifyRollback();

            System.out.println("== T-02 正常流程：审核通过->下架 应三表联动提交 ==");
            verifyCommit();

            System.out.println("== T-03 举报不存在：回滚返回 false，不写入数据 ==");
            verifyReportNotExist();

            System.out.println("== T-04 审核动作白名单：非法动作抛出 BusinessException ==");
            verifyInvalidAction();

            System.out.println("== T-05 商品状态校验：审核通过->下架 时商品不存在，应回滚并抛出 BusinessException ==");
            verifyProductNotExist();
        } finally {
            cleanup();
        }
        if (failures == 0) {
            System.out.println("RESULT: ALL PASSED");
        } else {
            System.out.println("RESULT: FAILED (" + failures + ")");
            System.exit(1);
        }
    }

    /** 准备验证数据：商品 1099/1098/1097 在售，举报 2099/2098/2097 分别举报 1099/1098/1097 且待处理 */
    private static void prepareData() throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM audits WHERE report_id IN (?, ?, ?)")) {
                ps.setLong(1, REPORT_ROLLBACK);
                ps.setLong(2, REPORT_COMMIT);
                ps.setLong(3, REPORT_MISSING);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM reports WHERE id IN (?, ?, ?)")) {
                ps.setLong(1, REPORT_ROLLBACK);
                ps.setLong(2, REPORT_COMMIT);
                ps.setLong(3, REPORT_MISSING);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id IN (?, ?, ?)")) {
                ps.setLong(1, PRODUCT_ROLLBACK);
                ps.setLong(2, PRODUCT_COMMIT);
                ps.setLong(3, PRODUCT_MISSING);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO products(id, name, price, category, seller, status) VALUES(?,?,?,?,?,?)")) {
                insertProduct(ps, PRODUCT_ROLLBACK, "事务验证商品-回滚");
                insertProduct(ps, PRODUCT_COMMIT, "事务验证商品-提交");
                insertProduct(ps, PRODUCT_MISSING, "事务验证商品-不存在模拟");
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO reports(id, target_type, target_id, reason, reporter, status) VALUES(?,?,?,?,?,?)")) {
                insertReport(ps, REPORT_ROLLBACK, PRODUCT_ROLLBACK, "事务验证-模拟网络中断");
                insertReport(ps, REPORT_COMMIT, PRODUCT_COMMIT, "事务验证-正常提交");
                insertReport(ps, REPORT_MISSING, PRODUCT_MISSING, "事务验证-商品不存在");
            }
        }
        System.out.println("已准备验证数据：商品 " + PRODUCT_ROLLBACK + "/" + PRODUCT_COMMIT + "/" + PRODUCT_MISSING
                + "（在售），举报 " + REPORT_ROLLBACK + "/" + REPORT_COMMIT + "/" + REPORT_MISSING + "（待处理）");
    }

    private static void insertProduct(PreparedStatement ps, long id, String name) throws SQLException {
        ps.setLong(1, id);
        ps.setString(2, name);
        ps.setBigDecimal(3, new java.math.BigDecimal("10.00"));
        ps.setString(4, "其他");
        ps.setString(5, "验证程序");
        ps.setString(6, ProductService.STATUS_ON_SALE);
        ps.executeUpdate();
    }

    private static void insertReport(PreparedStatement ps, long id, long productId, String reason) throws SQLException {
        ps.setLong(1, id);
        ps.setString(2, "商品");
        ps.setLong(3, productId);
        ps.setString(4, reason);
        ps.setString(5, "验证程序");
        ps.setString(6, "待处理");
        ps.executeUpdate();
    }

    /** T-01：用动态代理包装真实连接，在写审核流水（INSERT INTO audits）时抛出 SQLException 模拟网络中断 */
    private static void verifyRollback() throws SQLException {
        final AtomicBoolean faultInjected = new AtomicBoolean(false);
        final AtomicBoolean connectionClosed = new AtomicBoolean(false);
        final Connection real = DBUtil.getConnection();
        Connection faulty = (Connection) Proxy.newProxyInstance(
                AuditServiceTxVerifier.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if ("prepareStatement".equals(method.getName()) && args != null && args.length > 0
                            && args[0].toString().trim().toUpperCase(Locale.ROOT).startsWith("INSERT INTO AUDITS")) {
                        faultInjected.set(true);
                        throw new SQLException("模拟网络中断：写入审核流水时连接断开", "08S01", 40001);
                    }
                    if ("close".equals(method.getName())) {
                        connectionClosed.set(true);
                    }
                    try {
                        return method.invoke(real, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });

        AuditService service = new AuditService(() -> faulty, new ReportDao(), new ProductDao(), new AuditDao());
        boolean serviceExceptionThrown = false;
        try {
            service.handle(REPORT_ROLLBACK, AuditService.ACTION_OFF_SHELF, "admin");
        } catch (ServiceException e) {
            serviceExceptionThrown = true;
            System.out.println("  捕获预期异常: ServiceException - " + e.getMessage());
            System.out.println("  根因: " + e.getCause().getClass().getSimpleName() + ": " + e.getCause().getMessage());
        }

        String productStatus = queryString("SELECT status FROM products WHERE id = ?", PRODUCT_ROLLBACK);
        String reportStatus = queryString("SELECT status FROM reports WHERE id = ?", REPORT_ROLLBACK);
        int auditCount = queryInt("SELECT COUNT(*) FROM audits WHERE report_id = ?", REPORT_ROLLBACK);

        System.out.println("  故障注入=" + faultInjected.get() + "，抛出ServiceException=" + serviceExceptionThrown
                + "，连接已关闭=" + connectionClosed.get());
        System.out.println("  回滚后 products[" + PRODUCT_ROLLBACK + "].status=" + productStatus
                + "，reports[" + REPORT_ROLLBACK + "].status=" + reportStatus
                + "，audits(report_id=" + REPORT_ROLLBACK + ")=" + auditCount);
        check("T-01 故障已注入", faultInjected.get());
        check("T-01 Service 抛出 ServiceException", serviceExceptionThrown);
        check("T-01 异常路径下 Connection 已被 try-with-resources 自动关闭（无连接泄漏）", connectionClosed.get());
        check("T-01 商品仍为在售", "在售".equals(productStatus));
        check("T-01 举报仍为待处理", "待处理".equals(reportStatus));
        check("T-01 审核流水无新增", auditCount == 0);
    }

    /** T-02：正常流程，Service 默认使用 DBUtil 连接，三表联动提交 */
    private static void verifyCommit() throws SQLException {
        AuditService service = new AuditService();
        boolean handled = service.handle(REPORT_COMMIT, AuditService.ACTION_OFF_SHELF, "admin");

        String productStatus = queryString("SELECT status FROM products WHERE id = ?", PRODUCT_COMMIT);
        String reportStatus = queryString("SELECT status FROM reports WHERE id = ?", REPORT_COMMIT);
        int auditCount = queryInt("SELECT COUNT(*) FROM audits WHERE report_id = ?", REPORT_COMMIT);
        String auditResult = queryString("SELECT result FROM audits WHERE report_id = ? ORDER BY id DESC LIMIT 1", REPORT_COMMIT);
        String auditOperator = queryString("SELECT operator FROM audits WHERE report_id = ? ORDER BY id DESC LIMIT 1", REPORT_COMMIT);

        System.out.println("  handle返回=" + handled + "，products[" + PRODUCT_COMMIT + "].status=" + productStatus
                + "，reports[" + REPORT_COMMIT + "].status=" + reportStatus
                + "，audits新增=" + auditCount + "（result=" + auditResult + "，operator=" + auditOperator + "）");
        check("T-02 handle 返回 true", handled);
        check("T-02 商品已下架", "已下架".equals(productStatus));
        check("T-02 举报已处理", "已处理".equals(reportStatus));
        check("T-02 审核流水新增 1 条且 result=已处理", auditCount == 1 && "已处理".equals(auditResult));
        check("T-02 审核流水 operator=admin", "admin".equals(auditOperator));
    }

    /** T-03：举报不存在时回滚并返回 false */
    private static void verifyReportNotExist() throws SQLException {
        AuditService service = new AuditService();
        boolean handled = service.handle(REPORT_NOT_EXIST, AuditService.ACTION_BREACH, "admin");
        int auditCount = queryInt("SELECT COUNT(*) FROM audits WHERE report_id = ?", REPORT_NOT_EXIST);
        System.out.println("  handle返回=" + handled + "，audits(report_id=" + REPORT_NOT_EXIST + ")=" + auditCount);
        check("T-03 举报不存在返回 false", !handled);
        check("T-03 未写入审核流水", auditCount == 0);
    }

    /** T-04：非法审核动作被白名单拒绝 */
    private static void verifyInvalidAction() throws SQLException {
        AuditService service = new AuditService();
        boolean businessExceptionThrown = false;
        try {
            service.handle(REPORT_NOT_EXIST, "非法动作", "admin");
        } catch (BusinessException e) {
            businessExceptionThrown = true;
            System.out.println("  捕获预期异常: BusinessException - " + e.getMessage());
        }
        check("T-04 非法动作抛出 BusinessException", businessExceptionThrown);
    }

    /**
     * T-05：商品状态校验。真实外键 reports_ibfk_1 会阻止举报指向不存在的商品，
     * 这里通过重写 ProductDao.findById(conn, id) 返回 null，模拟“举报关联的商品已不存在”的脏数据场景，
     * 验证 AuditService 在调用 markOffShelf 之前先查询商品、不存在时回滚事务并抛出 BusinessException。
     */
    private static void verifyProductNotExist() throws SQLException {
        ProductDao missingProductDao = new ProductDao() {
            @Override
            public Product findById(Connection conn, long productId) {
                return null;
            }
        };
        AuditService service = new AuditService(DBUtil::getConnection, new ReportDao(), missingProductDao, new AuditDao());
        boolean businessExceptionThrown = false;
        try {
            service.handle(REPORT_MISSING, AuditService.ACTION_OFF_SHELF, "admin");
        } catch (BusinessException e) {
            businessExceptionThrown = true;
            System.out.println("  捕获预期异常: BusinessException - " + e.getMessage());
        }

        String productStatus = queryString("SELECT status FROM products WHERE id = ?", PRODUCT_MISSING);
        String reportStatus = queryString("SELECT status FROM reports WHERE id = ?", REPORT_MISSING);
        int auditCount = queryInt("SELECT COUNT(*) FROM audits WHERE report_id = ?", REPORT_MISSING);
        System.out.println("  抛出BusinessException=" + businessExceptionThrown
                + "，products[" + PRODUCT_MISSING + "].status=" + productStatus
                + "，reports[" + REPORT_MISSING + "].status=" + reportStatus
                + "，audits(report_id=" + REPORT_MISSING + ")=" + auditCount);
        check("T-05 商品不存在抛出 BusinessException", businessExceptionThrown);
        check("T-05 商品未被下架（仍为在售）", "在售".equals(productStatus));
        check("T-05 举报未被处理（仍为待处理）", "待处理".equals(reportStatus));
        check("T-05 审核流水无新增", auditCount == 0);
    }

    private static String queryString(String sql, long id) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private static int queryInt(String sql, long id) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    private static void cleanup() {
        try (Connection conn = DBUtil.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM audits WHERE report_id IN (?, ?, ?)")) {
                ps.setLong(1, REPORT_ROLLBACK);
                ps.setLong(2, REPORT_COMMIT);
                ps.setLong(3, REPORT_MISSING);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM reports WHERE id IN (?, ?, ?)")) {
                ps.setLong(1, REPORT_ROLLBACK);
                ps.setLong(2, REPORT_COMMIT);
                ps.setLong(3, REPORT_MISSING);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id IN (?, ?, ?)")) {
                ps.setLong(1, PRODUCT_ROLLBACK);
                ps.setLong(2, PRODUCT_COMMIT);
                ps.setLong(3, PRODUCT_MISSING);
                ps.executeUpdate();
            }
            System.out.println("已清理验证数据（商品 " + PRODUCT_ROLLBACK + "/" + PRODUCT_COMMIT + "/" + PRODUCT_MISSING
                    + "、举报 " + REPORT_ROLLBACK + "/" + REPORT_COMMIT + "/" + REPORT_MISSING + " 及对应审核流水）");
        } catch (SQLException e) {
            System.out.println("清理验证数据失败: " + e.getMessage());
        }
    }

    private static void check(String name, boolean passed) {
        System.out.println("  [" + (passed ? "PASS" : "FAIL") + "] " + name);
        if (!passed) {
            failures++;
        }
    }
}