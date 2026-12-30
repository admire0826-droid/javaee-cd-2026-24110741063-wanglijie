package com.campus.second.dao;

import com.campus.second.exception.DataAccessException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * 数据看板统计 DAO：使用 COUNT / SUM / MAX 聚合 SQL 在数据库侧完成统计，
 * 不再把整表查询到内存再 size()。状态过滤条件分别命中 idx_products_status、idx_reports_status 索引。
 * 所有方法复用调用方传入的同一个连接，不负责关闭连接。
 */
public class DashboardDao {

    public int countProducts(Connection conn) {
        return queryInt(conn, "SELECT COUNT(*) FROM products", null, "统计商品总数失败");
    }

    public int countProductsByStatus(Connection conn, String status) {
        return queryInt(conn, "SELECT COUNT(*) FROM products WHERE status = ?", status, "统计商品状态数量失败");
    }

    public int countOrders(Connection conn) {
        return queryInt(conn, "SELECT COUNT(*) FROM orders", null, "统计订单总数失败");
    }

    public BigDecimal sumOrderAmount(Connection conn) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM orders";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        } catch (SQLException e) {
            throw new DataAccessException("统计订单总金额失败", e);
        }
    }

    public int countReports(Connection conn) {
        return queryInt(conn, "SELECT COUNT(*) FROM reports", null, "统计举报总数失败");
    }

    public int countReportsByStatus(Connection conn, String status) {
        return queryInt(conn, "SELECT COUNT(*) FROM reports WHERE status = ?", status, "统计举报状态数量失败");
    }

    public int countAudits(Connection conn) {
        return queryInt(conn, "SELECT COUNT(*) FROM audits", null, "统计审核流水总数失败");
    }

    public Timestamp findLastAuditTime(Connection conn) {
        String sql = "SELECT MAX(created_at) FROM audits";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getTimestamp(1) : null;
        } catch (SQLException e) {
            throw new DataAccessException("查询最近审核时间失败", e);
        }
    }

    private int queryInt(Connection conn, String sql, String param, String errorMessage) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException(errorMessage, e);
        }
    }
}