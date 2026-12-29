# IDEA 运行说明（MySQL 9.7 + Tomcat9）

## 1. 打开项目

1. 打开 IntelliJ IDEA。
2. 选择 **File → Open**，选择包含 `pom.xml` 的 `campus-second` 文件夹。
3. 等待 Maven 自动导入依赖；如果没有自动导入，右键 `pom.xml` → **Maven → Reload Project**。
4. 项目 SDK 建议选择 JDK 8；使用 JDK 17/18 也可编译运行该 JavaEE8 项目，但课程基线为 JDK 8。

## 2. 初始化 MySQL 9.7

1. 启动 MySQL 9.7 服务。
2. 执行项目根目录下的 `数据库脚本_schema.sql`。

PowerShell 示例：

```powershell
$mysql = "C:\Program Files\MySQL\MySQL Server 9.7\bin\mysql.exe"
$sql = (Resolve-Path .\schema.sql).Path
$tmp = Join-Path $env:TEMP "campus_schema.sql"
Copy-Item $sql $tmp -Force
cmd /c "`"$mysql`" --host=127.0.0.1 --port=3306 --user=root --password=root --default-character-set=utf8mb4 < `"$tmp`""
```

> 说明：直接用 `cmd /c '... < schema.sql'` 在这个 PowerShell 里容易因引号/中文路径报“系统找不到指定的路径”，所以先复制到临时英文路径再重定向。也可以直接在 Navicat / MySQL Workbench 里打开 schema.sql 执行。若 Tomcat 已按 `Tomcat9部署说明.md` 部署好，无需在 IDEA 里再配一遍。

3. 打开 `src/main/resources/db.properties`，按本机 MySQL 密码修改：

```properties
jdbc.driver=com.mysql.cj.jdbc.Driver
jdbc.url=jdbc:mysql://127.0.0.1:3306/campus_second?characterEncoding=UTF-8&connectionTimeZone=Asia/Shanghai&sslMode=DISABLED&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=root
```

MySQL 9.x 默认使用 `caching_sha2_password`。本机非 SSL 连接出现 `Public Key Retrieval is not allowed` 时，URL 中的 `allowPublicKeyRetrieval=true` 可用于本地开发；生产环境应改用 SSL。

## 3. 配置 Tomcat9

推荐使用 IDEA Ultimate 的 **Run → Edit Configurations → Add New Configuration → Tomcat Server → Local**：

- Application server：选择本机 Tomcat 9.0.x 目录。
- Deployment：添加 `campus-second:war exploded`。
- Application context：设置为 `/campus-second`。
- Server port：默认 `8080`；若被占用可改为 `8081`。
- JRE：建议 JDK 8。

如果使用 Smart Tomcat 插件，可直接使用项目已有的运行配置，确认：

- Tomcat 路径为 Tomcat 9.0.x；
- Context Path 为 `/campus-second`；
- Doc Base 为 `src/main/webapp`；
- Module 为 `campus-second`。

## 4. 启动并验证

启动后访问：

```text
http://localhost:8080/campus-second/login.jsp
```

管理员账号：

```text
admin / admin123
```

验证路径：

1. 未登录访问 `/product/list` 时跳转到登录页。
2. 登录后商品列表显示 1001、1002 在售，1003 已下架。
3. 在审核管理中处理举报 2001，商品 1003 应变为“已下架”，并新增审核记录。
4. 注销后再次访问业务页面，应重新跳转登录页。

## 5. Maven 命令

如果 IDEA 的 Maven 面板不可用，可在项目根目录执行：

```powershell
mvn clean package
```

生成的 WAR 位于：

```text
target/campus-second.war
```

也可以把该 WAR 复制到 Tomcat9 的 `webapps` 目录后启动 Tomcat。

## 6. 常见问题

- `Access denied for user 'root'`：检查 `db.properties` 中的用户名和密码。
- `Unknown database 'campus_second'`：先执行 `数据库脚本_schema.sql`。
- `Public Key Retrieval is not allowed`：确认 URL 包含 `allowPublicKeyRetrieval=true`，或改用 SSL。
- `ClassNotFoundException: com.mysql.cj.jdbc.Driver`：重新加载 Maven，确认依赖为 `com.mysql:mysql-connector-j:9.7.0`。
- 访问 404：确认部署上下文为 `/campus-second`，访问地址不要漏掉项目名。
- 页面中文乱码：确认数据库和表使用 `utf8mb4`，JSP 页面编码为 UTF-8。
