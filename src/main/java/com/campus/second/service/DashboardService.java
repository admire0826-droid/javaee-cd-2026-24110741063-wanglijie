package com.campus.second.service;

import com.campus.second.dao.DashboardDao;
import com.campus.second.exception.ServiceException;
import com.campus.second.model.DashboardStats;
import com.campus.second.util.ConnectionProvider;
import com.campus.second.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;

/**
 * 数据看板服务（FR-11）：在同一个数据库连接上执行聚合统计，保证一次请求内各指标口径一致。
 * 统计 SQL 位于 DashboardDao；本类负责连接生命周期、指标组装与异常转换。
 */
public class DashboardService {

    private final ConnectionProvider connectionProvider;
    private final DashboardDao dashboardDao;

    public DashboardService() {
        this(DBUtil::getConnection, new DashboardDao());
    }

    DashboardService(ConnectionProvider connectionProvider, DashboardDao dashboardDao) {
        this.connectionProvider = connectionProvider;
        this.dashboardDao = dashboardDao;
    }

    /**
     * 实时查询并组装看板指标（不做缓存，每次请求重新统计）。
     */
    public DashboardStats loadStats() {
        try (Connection conn = connectionProvider.getConnection()) {
            DashboardStats stats = new DashboardStats();
            stats.setProductTotal(dashboardDao.countProducts(conn));
            stats.setProductOnSale(dashboardDao.countProductsByStatus(conn, ProductService.STATUS_ON_SALE));
            stats.setProductOffShelf(dashboardDao.countProductsByStatus(conn, ProductService.STATUS_OFF_SHELF));
            stats.setOrderTotal(dashboardDao.countOrders(conn));
            stats.setOrderAmount(dashboardDao.sumOrderAmount(conn));
            stats.setReportTotal(dashboardDao.countReports(conn));
            stats.setReportPending(dashboardDao.countReportsByStatus(conn, ReportService.STATUS_PENDING));
            stats.setReportProcessed(dashboardDao.countReportsByStatus(conn, ReportService.STATUS_PROCESSED));
            stats.setAuditTotal(dashboardDao.countAudits(conn));
            stats.setLastAuditTime(dashboardDao.findLastAuditTime(conn));
            stats.setServerTime(new Date());
            return stats;
        } catch (SQLException e) {
            throw new ServiceException("加载数据看板统计信息失败", e);
        }
    }
}