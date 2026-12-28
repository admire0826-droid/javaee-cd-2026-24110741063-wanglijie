<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*" %>
<%
  String ctx = request.getContextPath();
  String active = "audit";
  String title = "审核管理 — 举报处理";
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
    input, select { padding: 6px; margin-right: 6px; border: 1px solid #ccc; border-radius: 4px; }
    button.btn { background: #1890ff; color: #fff; border: none; padding: 6px 14px; border-radius: 4px; cursor: pointer; }
    .hint { color: #888; font-size: 13px; }
    form.inline { display: inline; }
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

    <div class="card">
      <table>
        <tr><th>举报ID</th><th>对象</th><th>原因</th><th>状态</th><th>处理动作</th></tr>
        <% List<com.campus.second.model.Report> pendingReports =
             (List<com.campus.second.model.Report>) request.getAttribute("pendingReports");
           for (com.campus.second.model.Report r : pendingReports) { %>
        <tr>
          <td><%=r.getId()%></td>
          <td><%=r.getTargetType()%><%=r.getTargetId()%></td>
          <td><%=r.getReason()%></td>
          <td class="<%= "待处理".equals(r.getStatus()) ? "tag-pending" : "tag-ok" %>"><%=r.getStatus()%></td>
          <td>
            <% if ("待处理".equals(r.getStatus())) { %>
            <form class="inline" action="<%=ctx%>/audit/handle" method="post">
              <input type="hidden" name="reportId" value="<%=r.getId()%>">
              <select name="action">
                <option>审核通过->下架</option>
                <option>标记违约</option>
                <option>驳回</option>
              </select>
              <button class="btn" type="submit">提交</button>
            </form>
            <% } else { %>
              <span class="hint">已处理</span>
            <% } %>
          </td>
        </tr>
        <% } %>
      </table>
      <p class="hint">业务规则: 举报核实通过自动将关联商品置为"已下架"并通知卖家。</p>
    </div>
    <div class="card">
      <b>审核流水:</b>
      <table>
        <tr><th>ID</th><th>举报ID</th><th>处理动作</th><th>结果</th><th>操作人</th><th>时间</th></tr>
        <% List<com.campus.second.model.Audit> audits =
             (List<com.campus.second.model.Audit>) request.getAttribute("audits");
           for (com.campus.second.model.Audit a : audits) { %>
        <tr>
          <td><%=a.getId()%></td>
          <td><%=a.getReportId()%></td>
          <td><%=a.getAction()%></td>
          <td><%=a.getResult()%></td>
          <td><%=a.getOperator()%></td>
          <td><%=a.getCreatedAt()%></td>
        </tr>
        <% } %>
      </table>
    </div>

  </div>
</div>
</body>
</html>
