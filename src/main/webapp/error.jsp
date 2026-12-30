<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
  String ctx = request.getContextPath();
  Object statusObj = request.getAttribute("errorStatus");
  if (statusObj == null) statusObj = request.getAttribute("javax.servlet.error.status_code");
  Object messageObj = request.getAttribute("errorMessage");
  String statusText = statusObj == null ? "请求失败" : String.valueOf(statusObj);
  String message = messageObj == null ? "请求处理失败，请返回重试。" : String.valueOf(messageObj);
%>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>操作失败 - 校园二手交易平台后台</title>
  <style>
    body { font-family: "Microsoft YaHei", sans-serif; background: #f0f2f5; margin: 0; }
    .box { width: 460px; margin: 120px auto; background: #fff; padding: 30px; border-radius: 6px; box-shadow: 0 2px 8px rgba(0,0,0,.15); text-align: center; }
    h2 { color: #f5222d; margin-top: 0; }
    .msg { color: #555; line-height: 1.7; }
    .code { color: #999; font-size: 13px; margin: 10px 0 20px; }
    a.btn { display: inline-block; padding: 8px 18px; margin: 0 6px; background: #1890ff; color: #fff; text-decoration: none; border-radius: 4px; }
  </style>
</head>
<body>
<div class="box">
  <h2>操作未能完成</h2>
  <p class="msg"><%=message%></p>
  <p class="code">状态码：<%=statusText%></p>
  <a class="btn" href="javascript:history.back()">返回上一页</a>
  <a class="btn" href="<%=ctx%>/product/list">回到后台首页</a>
</div>
</body>
</html>