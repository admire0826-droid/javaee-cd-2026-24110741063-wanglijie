# Tomcat9 独立部署说明（不依赖 IDEA）

> 本机已按此流程部署并验证通过：Tomcat 9.0.125 + MySQL Server 9.7.4 + JDK 18。

## 1. 启动并初始化 MySQL

确认服务 `MySQL97` 正在运行（`Get-Service MySQL97`），然后执行建库脚本：

```powershell
& "C:\Program Files\MySQL\MySQL Server 9.7\bin\mysql.exe" --host=127.0.0.1 --port=3306 --user=root --password=root --default-character-set=utf8mb4 < 数据库脚本_schema.sql
```

脚本会创建 `campus_second` 库、5 张表（users / products / orders / reports / audits）以及示例数据。
如果本机 MySQL 密码不是 `root`，修改 `src/main/resources/db.properties` 里的 `jdbc.username`、`jdbc.password`，并重新打包。

## 2. 部署 WAR

已构建好的 WAR：`target\campus-second.war`（内含 `WEB-INF/lib/mysql-connector-j-9.7.0.jar` 与 `protobuf-java-4.31.1.jar`）。

```powershell
$tc = "D:\apache-tomcat-9.0.125-windows-x64\apache-tomcat-9.0.125"
# 清理旧部署和 SmartTomcat 残留的上下文描述符（如有）
Remove-Item "$tc\webapps\campus-second" -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item "$tc\webapps\campus-second.war" -Force -ErrorAction SilentlyContinue
if (Test-Path "$tc\conf\Catalina\localhost\campus-second.xml") {
    Move-Item "$tc\conf\Catalina\localhost\campus-second.xml" "$tc\conf\Catalina\localhost\campus-second.xml.bak" -Force
}
Copy-Item "target\campus-second.war" "$tc\webapps\" -Force
```

## 3. 启动并打开

```powershell
& "D:\apache-tomcat-9.0.125-windows-x64\apache-tomcat-9.0.125\bin\startup.bat"
```

- 登录页：http://localhost:8080/campus-second/login.jsp （admin / admin123）
- 状态探测：http://localhost:8080/campus-second/hello （无需登录，返回“校园二手交易平台 服务状态:OK”）
- 关闭 Tomcat：运行同目录下的 `shutdown.bat`

## 4. 如果改了源码重新打包

```powershell
& "D:\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd" -o clean package
```

生成物在 `target\campus-second.war`。注意：不要在 `web.xml` 开头留空行或 BOM。

## 5. 本次为适配 Tomcat9 做的修改

| 问题 | 修复 |
|---|---|
| `web.xml` 开头有空行，Tomcat 解析失败，Context 启动失败 | 清除所有源码/配置开头的空行，`web.xml` 第一行即 XML 声明 |
| 旧驱动 8.0.33 与 MySQL 9.7 不匹配，pom 与 lib 不一致 | pom 改为 `com.mysql:mysql-connector-j:9.7.0` + `protobuf-java:4.31.1`，清理后重新打包 |
| `db.properties` 未带 `allowPublicKeyRetrieval`，MySQL 9.x 易报公钥检索错误 | 改为 127.0.0.1 + UTF-8 + `connectionTimeZone=Asia/Shanghai` + `sslMode=DISABLED` + `allowPublicKeyRetrieval=true` |
| 数据库只有 users 表 | 重新执行 `数据库脚本_schema.sql`，补齐 5 张表与示例数据 |
| 审核业务声称在事务内联动三表，实际每个 DAO 各开各的连接 | DAO 增加接收外部 `Connection` 的重载，`AuditHandleServlet` 用同一个连接提交/回滚 |
| `/hello` 被 AuthFilter 拦截，与文档验证步骤不符 | 过滤器中移除 `/hello` 映射，状态探测无需登录 |
| 新增商品分类/卖家留空会写入 NULL，页面显示 null | 留空默认“其他”“匿名卖家”；非法价格按 0 处理 |
| Tomcat `conf/Catalina/localhost/campus-second.xml` 残留 `$PROJECT_DIR$` 占位路径 | 改名为 `.bak`，避免和 `webapps/campus-second.war` 冲突 |