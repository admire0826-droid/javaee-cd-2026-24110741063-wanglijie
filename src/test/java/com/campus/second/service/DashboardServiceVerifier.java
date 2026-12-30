package com.campus.second.service;

import com.campus.second.model.DashboardStats;
import com.campus.second.util.DBUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 数据看板统计验证程序（无需 JUnit，直接运行 main 方法）：
 * 调用 DashboardService.loadStats() 获取看板指标，并与数据库直接 SQL 统计结果逐项比对。
 * 可选参数：临时库 JDBC URL（不传则使用 db.properties 中的 campus_second）。
 */
public class DashboardServiceVerifier {

    private static int failures = 0;

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            System.setProperty("campus.jdbc.url", args[0]);
        }
        DashboardStats stats = new DashboardService().loadStats();

        compare("商品总数", stats.getProductTotal(), queryInt("SELECT COUNT(*) FROM products"));
        compare("在售商品数", stats.getProductOnSale(), queryInt("SELECT COUNT(*) FROM products WHERE status = '在售'"));
        compare("已下架商品数", stats.getProductOffShelf(), queryInt("SELECT COUNT(*) FROM products WHERE status = '已下架'"));
        compare("订单总数", stats.getOrderTotal(), queryInt("SELECT COUNT(*) FROM orders"));
        compareAmount("订单总金额", stats.getOrderAmount(), queryAmount("SELECT COALESCE(SUM(amount),0) FROM orders"));
        compare("举报总数", stats.getReportTotal(), queryInt("SELECT COUNT(*) FROM reports"));
        compare("待处理举报数", stats.getReportPending(), queryInt("SELECT COUNT(*) FROM reports WHERE status = '待处理'"));
        compare("已处理举报数", stats.getReportProcessed(), queryInt("SELECT COUNT(*) FROM reports WHERE status = '已处理'"));
        compare("审核流水总数", stats.getAuditTotal(), queryInt("SELECT COUNT(*) FROM audits"));
        String lastAudit = queryString("SELECT MAX(created_at) FROM audits");
        String statLastAudit = stats.getLastAuditTime() == null ? null : stats.getLastAuditTime().toString();
        boolean lastAuditMatch = (lastAudit == null) ? statLastAudit == null : lastAudit.equals(statLastAudit);
        System.out.println("  [" + (lastAuditMatch ? "PASS" : "FAIL") + "] 最近审核时间: 看板=" + statLastAudit + "，数据库=" + lastAudit);
        if (!lastAuditMatch) failures++;
        System.out.println("  [" + (stats.getServerTime() != null ? "PASS" : "FAIL") + "] 服务器时间: " + stats.getServerTime());
        if (stats.getServerTime() == null) failures++;
        System.out.println("  [" + (stats.getProductTotal() == stats.getProductOnSale() + stats.getProductOffShelf() ? "PASS" : "FAIL")
                + "] 商品总数 = 在售 + 已下架（" + stats.getProductTotal() + " = " + stats.getProductOnSale() + " + " + stats.getProductOffShelf() + "）");
        if (stats.getProductTotal() != stats.getProductOnSale() + stats.getProductOffShelf()) failures++;
        System.out.println("  [" + (stats.getReportTotal() == stats.getReportPending() + stats.getReportProcessed() ? "PASS" : "FAIL")
                + "] 举报总数 = 待处理 + 已处理（" + stats.getReportTotal() + " = " + stats.getReportPending() + " + " + stats.getReportProcessed() + "）");
        if (stats.getReportTotal() != stats.getReportPending() + stats.getReportProcessed()) failures++;

        if (failures == 0) {
            System.out.println("RESULT: ALL PASSED");
        } else {
            System.out.println("RESULT: FAILED (" + failures + ")");
            System.exit(1);
        }
    }

    private static void compare(String name, int actual, int expected) {
        boolean ok = actual == expected;
        System.out.println("  [" + (ok ? "PASS" : "FAIL") + "] " + name + ": 看板=" + actual + "，数据库=" + expected);
        if (!ok) failures++;
    }

    private static void compareAmount(String name, BigDecimal actual, BigDecimal expected) {
        boolean ok = actual != null && expected != null && actual.compareTo(expected) == 0;
        System.out.println("  [" + (ok ? "PASS" : "FAIL") + "] " + name + ": 看板=" + actual + "，数据库=" + expected);
        if (!ok) failures++;
    }

    private static int queryInt(String sql) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static BigDecimal queryAmount(String sql) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    private static String queryString(String sql) throws SQLException {
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        }
    }
}