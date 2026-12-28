<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>登录 - 校园二手交易平台后台</title>
  <style>
    body { font-family: "Microsoft YaHei", sans-serif; background: #f0f2f5; margin: 0; }
    .box { width: 380px; margin: 120px auto; background: #fff; padding: 30px; border-radius: 6px; box-shadow: 0 2px 8px rgba(0,0,0,.15); }
    h2 { text-align: center; color: #333; }
    input { width: 100%; box-sizing: border-box; padding: 10px; margin: 8px 0; border: 1px solid #ccc; border-radius: 4px; }
    button { width: 100%; padding: 10px; background: #1890ff; color: #fff; border: none; border-radius: 4px; cursor: pointer; font-size: 15px; }
    .err { color: #f5222d; text-align: center; }
  </style>
</head>
<body>
<div class="box">
  <h2>校园二手交易平台后台</h2>
  <form action="<%=request.getContextPath()%>/login" method="post">
    <input type="text" name="username" placeholder="用户名 (admin)" required>
    <input type="password" name="password" placeholder="密码 (admin123)" required>
    <button type="submit">登 录</button>
  </form>
  <% if (request.getAttribute("error") != null) { %>
    <p class="err"><%=request.getAttribute("error")%></p>
  <% } %>
</div>
</body>
</html>
