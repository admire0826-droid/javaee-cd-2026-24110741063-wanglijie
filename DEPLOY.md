# DEPLOY.md - 命令级部署指南 (搭档独立验证可复现)

## 环境要求
| 软件 | 版本 |
|---|---|
| JDK | 1.8 及以上（本项目字节码为 Java 8；JDK 18 验证可运行） |
| Maven | 3.8+（仅重新打包时需要；本机可用 IDEA 自带 Maven 3.9.11） |
| Tomcat | 9.0.x（本机 9.0.125；不支持 Tomcat10，否则 javax.* 全挂） |
| MySQL | Server 9.7（本机 9.7.4），驱动 `com.mysql:mysql-connector-j:9.7.0` + `protobuf-java:4.31.1` |

> 坑1: 切勿使用 Tomcat10，本课程锁定 JavaEE8（`javax.*`）基线。
> 坑2: `web.xml` 第一行必须是 `<?xml ...?>`，前面不能有空行或 BOM，否则 Tomcat 报“不允许有匹配 [xX][mM][lL] 的处理指令目标”并启动失败（本版已修复）。
> 坑3: MySQL 9.x 默认 `caching_sha2_password`，本地非 SSL 连接 URL 必须带 `allowPublicKeyRetrieval=true`（本版已写入 db.properties）。
> 坑4: `db.properties` 中的密码按本机实际修改，不要把真实密码提交到仓库（示例为 root/root）。
> 坑5: Tomcat 的 `conf/Catalina/localhost/` 下不要残留 SmartTomcat 生成的 `campus-second.xml`（docBase 里的 `$PROJECT_DIR$` 不会解析，会和 webapps 里的 war 冲突）。本机已把该文件改名为 `campus-second.xml.bak`。

## 步骤 (Windows PowerShell，Linux/macOS 同理)
```powershell
# 1. 进入项目根目录 (含 pom.xml 的目录 campus-second)

# 2. 建库建表 + 示例数据
& "C:\Program Files\MySQL\MySQL Server 9.7\bin\mysql.exe" --host=127.0.0.1 --port=3306 --user=root --password=root --default-character-set=utf8mb4 < 数据库脚本_schema.sql

# 3. 修改数据库连接（如密码不是 root）
#    编辑 src/main/resources/db.properties 的 jdbc.username / jdbc.password

# 4. 构建（可选，target/campus-second.war 已构建好）
mvn clean package
#    本机 mvn 不在 PATH 时：
#    & "D:\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd" -o clean package

# 5. 部署到 Tomcat9
Copy-Item target\campus-second.war D:\apache-tomcat-9.0.125-windows-x64\apache-tomcat-9.0.125\webapps\ -Force

# 6. 启动 Tomcat（若已启动可跳过；关闭用 shutdown.bat）
& "D:\apache-tomcat-9.0.125-windows-x64\apache-tomcat-9.0.125\bin\startup.bat"

# 7. 验证
#    浏览器访问: http://localhost:8080/campus-second/login.jsp  (admin / admin123)
#    或 PowerShell: Invoke-WebRequest http://localhost:8080/campus-second/hello
#    预期输出包含: 校园二手交易平台 服务状态:OK
```

## 验证清单
- [x] `/hello` 返回 服务状态:OK（已放行，无需登录）
- [x] 未登录访问 `/product/list` 自动 302 跳转 login.jsp
- [x] 登录 admin 后商品列表展示 1001/1002 在售、1003 已下架
- [x] 审核管理中对举报 2001（商品1003）执行"审核通过->下架"，举报变"已处理"，审核流水新增记录（事务提交）
- [x] 新增商品（中文名称）正常入库并回显不乱码
- [x] 注销后访问业务页面再次跳转 login.jsp

## 常见问题
1. 中文乱码: 确认 MySQL 库为 utf8mb4，JSP 页面均为 UTF-8，Tomcat9 默认 URIEncoding 已是 UTF-8（server.xml 的 Connector 也可显式加 `URIEncoding="UTF-8"`）。
2. 404: 检查 war 是否已解压为 webapps/campus-second，访问路径必须带 contextPath `/campus-second`。
3. 500/驱动错误: 检查 db.properties 与 MySQL 服务是否启动；`Public Key Retrieval is not allowed` 时确认 URL 含 `allowPublicKeyRetrieval=true`。
4. Tomcat 启动报 web.xml 解析错误: 确认 web.xml 开头没有空行/BOM。