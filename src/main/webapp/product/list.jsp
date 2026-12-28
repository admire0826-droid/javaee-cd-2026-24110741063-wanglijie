<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.*" %>
<%
  String ctx = request.getContextPath();
  String active = "product";
  String title = "商品管理 — 列表";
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
        <tr><th>ID</th><th>商品名称</th><th>价格</th><th>分类</th><th>卖家</th><th>状态</th></tr>
        <% List<com.campus.second.model.Product> products =
             (List<com.campus.second.model.Product>) request.getAttribute("products");
           for (com.campus.second.model.Product p : products) { %>
        <tr>
          <td><%=p.getId()%></td>
          <td><%=p.getName()%></td>
          <td><%=p.getPrice()%></td>
          <td><%=p.getCategory()%></td>
          <td><%=p.getSeller()%></td>
          <td class="<%= "在售".equals(p.getStatus()) ? "tag-ok" : "tag-off" %>"><%=p.getStatus()%></td>
        </tr>
        <% } %>
      </table>
    </div>
    <div class="card">
      <b>新增商品表单:</b>
      <form class="inline" action="<%=ctx%>/product/add" method="post">
        名称:<input type="text" name="name" required>
        价格:<input type="text" name="price" required>
        分类:<input type="text" name="category">
        卖家:<input type="text" name="seller">
        <button class="btn" type="submit">保存</button>
      </form>
    </div>

  </div>
</div>
</body>
</html>
