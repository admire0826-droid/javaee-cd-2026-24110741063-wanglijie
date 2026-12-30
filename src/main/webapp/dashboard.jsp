<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*" %>
<%@ page import="com.campus.second.model.DashboardStats" %>
<%
  String ctx = request.getContextPath();
  String active = "dashboard";
  String title = "数据看板";
  DashboardStats stats = (DashboardStats) request.getAttribute("stats");
  String lastAuditText = (stats.getLastAuditTime() == null) ? "暂无审核记录" : stats.getLastAuditTime().toString();
%>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title><%=title%> - 校园二手交易平台后台</title>

  <style>
    body { font-family: "Microsoft YaHei", sans-serif; margin: 0; background: #f0f2f5; }
    .top { background: #001529; color: #fff; padding: 12px 20px; }
    .top span { font-size: 14px; color: #aaa; margin-left: 12px; }
    .wrap { display: flex; }
    .side { width: 160px; background: #fff; min-height: calc(100vh - 48px); padding-top: 12px; }
    .side-item a { display: block; padding: 10px 20px; color: #333; text-decoration: none; }
    .side-item.on a { background: #1890ff; color: #fff; }
    .main { flex: 1; padding: 20px; }
    .card { background: #fff; padding: 20px; border-radius: 6px; box-shadow: 0 1px 4px rgba(0,0,0,.08); margin-bottom: 16px; }
    table { width: 100%; border-collapse: collapse; }
    th { background: #1890ff; color: #fff; padding: 8px 10px; text-align: left; }
    td { padding: 8px 10px; border-bottom: 1px solid #eee; }
    .tag-ok { color: #52c41a; }
    .tag-off { color: #f5222d; }
    .tag-pending { color: #fa8c16; }
    .hint { color: #888; font-size: 13px; }
    .cards { display: flex; gap: 16px; margin-bottom: 16px; flex-wrap: wrap; }
    .stat { flex: 1; min-width: 180px; background: #fff; padding: 18px 20px; border-radius: 6px; box-shadow: 0 1px 4px rgba(0,0,0,.08); border-left: 4px solid #1890ff; }
    .stat .label { color: #666; font-size: 14px; }
    .stat .num { font-size: 30px; font-weight: bold; color: #001529; margin: 8px 0 4px; }
    .stat .sub { color: #888; font-size: 12px; }
    .stat .sub b { color: #333; font-weight: normal; }
    .stat.green { border-left-color: #52c41a; }
    .stat.orange { border-left-color: #fa8c16; }
    .stat.purple { border-left-color: #722ed1; }
  </style>

</head>
<body>
<div class="top"><b>校园二手交易平台后台</b><span><%=title%></span></div>
<div class="wrap">

  <div class="side">
    <div class="side-item <%=active.equals("product")?"on":""%>"><a href="<%=ctx%>/product/list">商品管理</a></div>
    <div class="side-item <%=active.equals("order")?"on":""%>"><a href="<%=ctx%>/order/list">订单管理</a></div>
    <div class="side-item <%=active.equals("report")?"on":""%>"><a href="<%=ctx%>/report/list">举报管理</a></div>
    <div class="side-item <%=active.equals("audit")?"on":""%>"><a href="<%=ctx%>/audit/list">审核管理</a></div>
    <div class="side-item <%=active.equals("user")?"on":""%>"><a href="<%=ctx%>/user/list">用户管理</a></div>
    <div class="side-item <%=active.equals("dashboard")?"on":""%>"><a href="<%=ctx%>/dashboard">数据看板</a></div>
    <div class="side-item"><a href="<%=ctx%>/logout">注销</a></div>
  </div>

  <div class="main">

    <div class="cards">
      <div class="stat">
        <div class="label">商品总数</div>
        <div class="num"><%=stats.getProductTotal()%></div>
        <div class="sub">在售 <b><%=stats.getProductOnSale()%></b> · 已下架 <b><%=stats.getProductOffShelf()%></b></div>
      </div>
      <div class="stat green">
        <div class="label">订单总数</div>
        <div class="num"><%=stats.getOrderTotal()%></div>
        <div class="sub">订单总金额 <b>￥<%=stats.getOrderAmount()%></b></div>
      </div>
      <div class="stat orange">
        <div class="label">举报总数</div>
        <div class="num"><%=stats.getReportTotal()%></div>
        <div class="sub">待处理 <b><%=stats.getReportPending()%></b> · 已处理 <b><%=stats.getReportProcessed()%></b></div>
      </div>
      <div class="stat purple">
        <div class="label">审核流水</div>
        <div class="num"><%=stats.getAuditTotal()%></div>
        <div class="sub">最近审核 <b><%=lastAuditText%></b></div>
      </div>
    </div>

    <div class="card">
      <b>指标明细（实时统计）</b>
      <table>
        <tr><th>指标项</th><th>计算口径</th><th>数值</th></tr>
        <tr><td>商品总数</td><td>products 表全部记录数（在售 + 已下架）</td><td><%=stats.getProductTotal()%></td></tr>
        <tr><td>在售商品数</td><td>products 中 status = '在售' 的记录数</td><td><%=stats.getProductOnSale()%></td></tr>
        <tr><td>已下架商品数</td><td>products 中 status = '已下架' 的记录数</td><td><%=stats.getProductOffShelf()%></td></tr>
        <tr><td>订单总数</td><td>orders 表全部记录数（各状态均计入）</td><td><%=stats.getOrderTotal()%></td></tr>
        <tr><td>订单总金额（元）</td><td>orders.amount 求和，无订单时为 0</td><td><%=stats.getOrderAmount()%></td></tr>
        <tr><td>举报总数</td><td>reports 表全部记录数（待处理 + 已处理）</td><td><%=stats.getReportTotal()%></td></tr>
        <tr><td>待处理举报数</td><td>reports 中 status = '待处理' 的记录数</td><td><%=stats.getReportPending()%></td></tr>
        <tr><td>已处理举报数</td><td>reports 中 status = '已处理' 的记录数</td><td><%=stats.getReportProcessed()%></td></tr>
        <tr><td>审核流水总数</td><td>audits 表全部记录数</td><td><%=stats.getAuditTotal()%></td></tr>
        <tr><td>最近审核时间</td><td>audits.created_at 的最大值</td><td><%=lastAuditText%></td></tr>
        <tr><td>服务器时间</td><td>Tomcat 处理本次请求时刻的系统时间</td><td><%=stats.getServerTime()%></td></tr>
      </table>
      <p class="hint">数据实时性：每次访问看板均通过聚合 SQL 实时查询数据库，不做缓存；新增商品或审核处理后再访问，统计数字同步变化。</p>
    </div>

  </div>
</div>
</body>
</html>