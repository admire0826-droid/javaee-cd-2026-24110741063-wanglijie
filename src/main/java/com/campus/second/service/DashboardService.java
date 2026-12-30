package com.campus.second.service;

import com.campus.second.dao.OrderDao;
import com.campus.second.dao.ProductDao;
import com.campus.second.dao.ReportDao;

/**
 * 数据看板服务（基础版）：汇总商品、订单、举报总数。
 * 多维统计指标由 feature/data-board 分支升级。
 */
public class DashboardService {

    private final ProductDao productDao;
    private final OrderDao orderDao;
    private final ReportDao reportDao;

    public DashboardService() {
        this(new ProductDao(), new OrderDao(), new ReportDao());
    }

    DashboardService(ProductDao productDao, OrderDao orderDao, ReportDao reportDao) {
        this.productDao = productDao;
        this.orderDao = orderDao;
        this.reportDao = reportDao;
    }

    public int countProducts() {
        return productDao.listAll().size();
    }

    public int countOrders() {
        return orderDao.listAll().size();
    }

    public int countReports() {
        return reportDao.listAll().size();
    }
}