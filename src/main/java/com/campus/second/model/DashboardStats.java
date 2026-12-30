package com.campus.second.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

/**
 * 数据看板统计结果（FR-11）：一次请求内通过聚合 SQL 实时计算得到的所有指标。
 */
public class DashboardStats {

    /** 商品总数（在售 + 已下架） */
    private int productTotal;
    /** 在售商品数 */
    private int productOnSale;
    /** 已下架商品数 */
    private int productOffShelf;
    /** 订单总数 */
    private int orderTotal;
    /** 订单总金额（元） */
    private BigDecimal orderAmount = BigDecimal.ZERO;
    /** 举报总数 */
    private int reportTotal;
    /** 待处理举报数 */
    private int reportPending;
    /** 已处理举报数 */
    private int reportProcessed;
    /** 审核流水总数 */
    private int auditTotal;
    /** 最近一次审核时间，无流水时为 null */
    private Timestamp lastAuditTime;
    /** 服务器当前时间 */
    private Date serverTime;

    public int getProductTotal() { return productTotal; }
    public void setProductTotal(int productTotal) { this.productTotal = productTotal; }
    public int getProductOnSale() { return productOnSale; }
    public void setProductOnSale(int productOnSale) { this.productOnSale = productOnSale; }
    public int getProductOffShelf() { return productOffShelf; }
    public void setProductOffShelf(int productOffShelf) { this.productOffShelf = productOffShelf; }
    public int getOrderTotal() { return orderTotal; }
    public void setOrderTotal(int orderTotal) { this.orderTotal = orderTotal; }
    public BigDecimal getOrderAmount() { return orderAmount; }
    public void setOrderAmount(BigDecimal orderAmount) { this.orderAmount = orderAmount; }
    public int getReportTotal() { return reportTotal; }
    public void setReportTotal(int reportTotal) { this.reportTotal = reportTotal; }
    public int getReportPending() { return reportPending; }
    public void setReportPending(int reportPending) { this.reportPending = reportPending; }
    public int getReportProcessed() { return reportProcessed; }
    public void setReportProcessed(int reportProcessed) { this.reportProcessed = reportProcessed; }
    public int getAuditTotal() { return auditTotal; }
    public void setAuditTotal(int auditTotal) { this.auditTotal = auditTotal; }
    public Timestamp getLastAuditTime() { return lastAuditTime; }
    public void setLastAuditTime(Timestamp lastAuditTime) { this.lastAuditTime = lastAuditTime; }
    public Date getServerTime() { return serverTime; }
    public void setServerTime(Date serverTime) { this.serverTime = serverTime; }
}