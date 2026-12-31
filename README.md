# 校园二手交易平台后台管理系统（campus-second）

> JavaEE 课程综合项目 · 基于 **Servlet + JSP + JDBC + Maven** 的 JavaEE8 Web 应用，面向校内师生，对**商品、订单、举报、审核**四类业务实体进行后台管理，并在审核环节落地“举报核实通过 → 关联商品自动下架”的业务闭环。

## 作者信息

| 项目 | 内容 |
|---|---|
| 姓名 | 王立杰 |
| 学号 | 24110741063 |
| 班级 | 24软工2 |
| 课程 | JavaEE技术 |
| GitHub 仓库 | `javaee-cd-2026-24110741063-wanglijie` |
| 打包方式 | WAR，contextPath = `/campus-second` |

## 项目简介

校园二手交易平台后台管理系统，采用经典分层架构（Filter → Servlet → Service → DAO → Model → DBUtil，视图为 JSP）。控制层 Servlet 统一继承 `BaseServlet`，只负责解析参数、调用 Service 与转发/重定向；业务规则与事务边界封装在 Service 层；DAO 将 SQL 异常统一包装为 `DataAccessException` 向上抛出，由 `BaseServlet` 集中记录日志并转发统一错误页 `error.jsp`。系统支持管理员登录鉴权、商品查询与新增、订单查询、举报查询、审核处理（核心业务规则生效）、用户查询、数据看板以及服务状态探测。所有数据库访问均使用 `PreparedStatement`，资源使用 try-with-resources 自动关闭；审核处理在 `AuditService` 封装的同一个数据库事务中联动 `products / reports / audits` 三张表，全部成功才提交，任一步异常整体回滚；`Connection` 由 try-with-resources 管理，异常路径也会自动关闭；下架商品前先校验商品是否存在，不存在则回滚并抛出 `BusinessException`。

## 技术栈（技术基线）

| 层次 | 技术 / 版本 | 说明 |
|---|---|---|
| 语言与字节码 | Java，JDK 8 兼容字节码（`maven.compiler.source/target = 1.8`） | JDK 8 及以上均可运行 |
| Web 规范 | JavaEE 8（`javax.*`，全仓仅使用 `javax.*` 命名空间） | 课程锁定基线 |
| Servlet API | `javax.servlet:javax.servlet-api:4.0.1`（`provided`） | 由 Tomcat 9 容器提供 |
| Web 容器 | Apache Tomcat 9.0.x（本机验证 9.0.125） | **不要使用 Tomcat 10+** |
| 数据库 | MySQL Server 9.7（本机 9.7.4），字符集 utf8mb4 | 库名 `campus_second` |
| JDBC 驱动 | `com.mysql:mysql-connector-j:9.7.0` + `com.google.protobuf:protobuf-java:4.31.1` | 与 MySQL 9.7 匹配 |
| 视图 | JSP（JSP 2.3，脚本片段 + 原生 CSS） | UTF-8 编码 |
| 构建 | Maven，`maven-war-plugin:3.3.2` | 产物 `target/campus-second.war` |

## 核心功能

1. **登录 / 注销**：管理员 `admin / admin123` 登录后台；登录、注销、拦截与审核操作人读取统一复用 `SessionUtil`（`login / logout / isLoggedIn / getLoginUser`）；注销销毁会话 `session.invalidate()`。`GET /login` 未登录展示登录页，已登录用户再访问直接 302 跳转 `/product/list`（不重复登录）。`AuthFilter` 映射 `/*`，白名单放行 `/login`、`/logout`、`login.jsp`、`/hello`、`error.jsp` 与静态资源，其余路径未登录一律 302 跳转 `login.jsp`。
2. **商品管理**：列表展示在售 / 已下架商品；支持新增商品（`ProductService` 负责去空格、分类留空默认“其他”、卖家留空默认“匿名卖家”、非法/空白/负数价格自动修正为 0（不返回 400/500）、新商品默认“在售”）。
3. **订单管理**：订单列表通过 `LEFT JOIN products` 关联显示商品名称。
4. **举报管理**：展示举报对象、原因、举报人、状态、创建时间。
5. **审核管理（业务规则生效）**：
   - 业务规则：**举报核实通过后，自动将关联商品置为“已下架”，并记录审核流水（通知卖家）**。
   - 可选处理动作：`审核通过->下架`、`标记违约`、`驳回`；`AuditService` 对动作做白名单校验，非法动作抛出 `BusinessException`（HTTP 400 统一错误页）。
   - 商品状态校验：`审核通过->下架` 且举报对象为商品时，先在同一事务内调用 `ProductDao.findById(conn, targetId)`；商品不存在则回滚事务并抛出 `BusinessException`（HTTP 400 错误页“举报关联的商品不存在，无法下架…”），商品、举报、审核流水均不变化。
   - 实现要点：`AuditHandleServlet` 只解析参数并调用 `AuditService.handle(reportId, action, operator)`；事务边界（`try (Connection conn = connectionProvider.getConnection())` 获取唯一 `Connection`、`setAutoCommit(false)`、`commit`、异常 `rollback`、try-with-resources 自动 `close`）统一封装在 Service 层 `AuditService` 中，Servlet 不再直接操作 `Connection`，异常路径也不会泄漏连接。
6. **用户管理**：查看系统用户（ID、用户名、角色）。
7. **数据看板**：`DashboardService` 在同一个数据库连接上调用 `DashboardDao` 执行聚合 SQL（`COUNT / SUM / MAX`）实时统计 11 项指标——商品总数、在售商品数、已下架商品数、订单总数、订单总金额、举报总数、待处理举报数、已处理举报数、审核流水总数、最近审核时间、服务器时间；页面以四组指标卡片 + 指标明细表展示（口径见需求文档 FR-11）。
8. **服务状态探测**：`GET /hello` 无需登录，返回“校园二手交易平台 服务状态:OK”。

### 核心功能与需求条目对照

README 列出的每项功能在《[需求文档.md](需求文档.md)》中均有对应条目，不存在“README 有、需求文档无”的功能（注：数据看板的需求编号为 **FR-11**，FR-07 为举报列表）：

| README 核心功能 | 需求条目 | 实现位置（Servlet / JSP / 类） |
|---|---|---|
| 登录 / 注销 | FR-01 管理员登录、FR-02 注销 | `LoginServlet`、`LogoutServlet`、`UserService`、`SessionUtil`、`login.jsp` |
| 未登录拦截 | FR-03 登录拦截 | `AuthFilter`（`/*` 映射 + 白名单放行 `/login`、`/logout` 等，调用 `SessionUtil.isLoggedIn`，`web.xml` 映射） |
| 商品管理（列表 + 新增） | FR-04 商品列表、FR-05 新增商品 | `ProductListServlet`、`ProductAddServlet`、`ProductService`、`ProductDao`、`product/list.jsp` |
| 订单管理 | FR-06 订单列表 | `OrderListServlet`、`OrderService`、`OrderDao`、`order/list.jsp` |
| 举报管理 | FR-07 举报列表 | `ReportListServlet`、`ReportService`、`ReportDao`、`report/list.jsp` |
| 审核管理（页面 + 业务规则） | FR-08 审核管理页面、FR-09 审核处理（含 FR-09.1 操作步骤与页面跳转） | `AuditListServlet`、`AuditHandleServlet`、`AuditService`（事务边界）、`ReportDao`、`ProductDao`、`AuditDao`、`audit/list.jsp` |
| 用户管理 | FR-10 用户管理 | `UserListServlet`、`UserService`、`UserDao`、`user/list.jsp` |
| 数据看板 | FR-11 数据看板（指标项、计算口径、数据来源） | `DashboardServlet`、`DashboardService`、`DashboardDao`、`DashboardStats`、`dashboard.jsp` |
| 服务状态探测 | FR-12 服务状态探测 | `HelloServlet`、`hello.jsp` |
| 统一异常处理（横切） | NFR-05 健壮性、NFR-06 可维护性 | `BaseServlet`、`BusinessException`、`DataAccessException`、`ServiceException`、`error.jsp` |

## 目录结构

```
javaee-cd-2026-24110741063-wanglijie/
├── pom.xml                          # Maven 配置（war，javax.servlet 4.0.1，mysql-connector-j 9.7.0）
├── README.md                        # 项目说明（本文件）
├── 数据库脚本_schema.sql            # 建库、5 张表（含索引 / 外键 / 检查约束）、示例数据（可重复执行，支持旧库升级）
├── 数据库脚本_演示测试数据.sql      # 演示/答辩用测试数据复位脚本（幂等：复位商品/订单/举报 2001～2003 及审核流水）
├── 需求文档.md                      # 需求规格说明书
├── 架构与数据库文档.md              # 系统架构、分层设计、数据库设计
├── AI_LOG.md                        # AI 辅助编程使用日志（提示词—输出—人工修改—验证）
├── DEPLOY.md                        # 命令级部署指南（搭档可独立复现）
├── Tomcat9部署说明.md               # Tomcat9 独立部署（不依赖 IDEA）
├── IDEA运行说明.md                  # IntelliJ IDEA 运行说明
├── .gitignore
└── src/
    ├── main/
    │   ├── java/com/campus/second/
    │   │   ├── servlet/                 # BaseServlet（统一分发与异常处理）+ 11 个 Servlet：
    │   │   │                            #   Login Logout ProductList ProductAdd OrderList
    │   │   │                            #   ReportList AuditList AuditHandle UserList Dashboard Hello
    │   │   ├── service/                 # UserService ProductService OrderService ReportService
    │   │   │                            #   AuditService（审核事务边界） DashboardService
    │   │   ├── dao/                     # UserDao ProductDao OrderDao ReportDao AuditDao DashboardDao
    │   │   ├── model/                   # User Product Order Report Audit DashboardStats
    │   │   ├── exception/               # BusinessException DataAccessException ServiceException
    │   │   ├── filter/                  # AuthFilter 登录拦截（复用 SessionUtil）
    │   │   └── util/                    # DBUtil ConnectionProvider SessionUtil
    │   ├── resources/db.properties      # JDBC 连接配置（支持 -Dcampus.jdbc.* 覆盖）
    │   └── webapp/                      # login.jsp dashboard.jsp hello.jsp error.jsp
    │       ├── product/list.jsp  order/list.jsp  report/list.jsp  audit/list.jsp  user/list.jsp
    │       └── WEB-INF/web.xml          # Servlet / Filter / error-page / welcome-file / session 配置
    └── test/java/com/campus/second/
        ├── service/
        │   ├── AuditServiceTxVerifier.java      # 审核事务验证程序（T-01 回滚+连接关闭 / T-02 提交 / T-03 不存在 / T-04 白名单 / T-05 商品不存在回滚）
        │   ├── ProductServiceRuleVerifier.java  # 新增商品规则验证程序（P-01～P-06 负数/非数字/空白价格归零、默认值、去空格）
        │   └── DashboardServiceVerifier.java    # 数据看板 11 项指标与数据库直接 SQL 一致性验证程序
        └── verify/
            └── AuthFlowVerifier.java            # 登录拦截白名单与已登录访问 /login 行为验证程序（V-01～V-17，无需数据库）
```

> 仓库根目录下 `实验一` 至 `实验八` 的 docx 为课程各次实验报告（模板格式），与源码相互独立，不影响构建与部署。

## 本地启动（IDEA）

1. IDEA 打开本仓库根目录（含 `pom.xml`），等待 Maven 导入依赖（JDK 8 或 17/18 均可，字节码为 Java 8）。
2. 启动 MySQL 9.7 服务，执行根目录 `数据库脚本_schema.sql` 建库建表并写入示例数据。
3. 按本机实际修改 `src/main/resources/db.properties` 的 `jdbc.username / jdbc.password`（默认 `root / root`）。
4. 配置 Tomcat 9（Local 或 Smart Tomcat 插件），Deployment 选 `campus-second:war exploded`，Application context 填 `/campus-second`，启动后访问 `http://localhost:8080/campus-second/login.jsp`。
5. 详细点击路径见 [IDEA运行说明.md](IDEA运行说明.md)。

## 部署（不依赖 IDEA）

```powershell
# 1. 初始化数据库（在仓库根目录执行；PowerShell 下可用 cmd /c 重定向）
cmd /c '"C:\Program Files\MySQL\MySQL Server 9.7\bin\mysql.exe" --host=127.0.0.1 --port=3306 --user=root --password=root --default-character-set=utf8mb4 < 数据库脚本_schema.sql'

# 2. 打包（本机 Maven 未入 PATH 时用 IDEA 自带 Maven）
mvn clean package

# 3. 部署到 Tomcat 9
Copy-Item target\campus-second.war "D:\apache-tomcat-9.0.125-windows-x64\apache-tomcat-9.0.125\webapps\" -Force

# 4. 启动 Tomcat 9
& "D:\apache-tomcat-9.0.125-windows-x64\apache-tomcat-9.0.125\bin\startup.bat"
```

- 登录页：http://localhost:8080/campus-second/login.jsp （`admin / admin123`）
- 状态探测：http://localhost:8080/campus-second/hello （无需登录）

命令级部署步骤、常见坑与 FAQ 见 [DEPLOY.md](DEPLOY.md)，纯命令行部署见 [Tomcat9部署说明.md](Tomcat9部署说明.md)。

## 文档导航

| 文件 | 内容 |
|---|---|
| [需求文档.md](需求文档.md) | V1.3：项目背景、角色、功能需求（FR-01～FR-12，含 Service 层审核事务边界与商品状态校验、数据看板 11 项指标口径）、非功能需求、验收标准 |
| [架构与数据库文档.md](架构与数据库文档.md) | V1.3：技术架构与 `pom.xml` 版本对照、四层分层与包结构（Filter → Servlet → Service → DAO）、请求流程与统一异常处理、路由表、审核事务与安全设计、ER 图与五张表结构（含生成列、索引、外键、检查约束） |
| [AI_LOG.md](AI_LOG.md) | AI 辅助编程记录：阶段、提示词摘要、AI 输出、采纳与人工修改、运行验证（含 AI-07 事务测试、AI-10/AI-11 整改记录、AI-12 第 10 次检查整改、AI-13 第 11 次检查整改） |
| [数据库脚本_schema.sql](数据库脚本_schema.sql) | 建库建表（主键、唯一约束、高频查询索引、4 个外键、`reports` 生成列与 CHECK 约束）+ 初始管理员 + 示例商品 / 订单 / 举报（幂等，全新执行或旧库升级均不丢数据） |
| [数据库脚本_演示测试数据.sql](数据库脚本_演示测试数据.sql) | 演示/答辩测试数据复位脚本（幂等）：复位商品 1001～1003、订单 3001～3003、举报 2001～2003（新增 2003 举报在售商品 1002）并清理 2001～2003 审核流水，供现场演示“审核通过->下架”与看板实时变化 |
| [DEPLOY.md](DEPLOY.md) | 环境要求、部署步骤、验证清单、常见问题 |
| [Tomcat9部署说明.md](Tomcat9部署说明.md) | Tomcat 9 独立部署与本次适配修改记录 |
| [IDEA运行说明.md](IDEA运行说明.md) | IDEA 打开、数据库初始化、Tomcat9 运行配置 |

## 课程设计交付材料（docs/）

课程设计阶段的正式文档与答辩材料统一归档在 [docs/](docs/README.md)，包含需求规格说明书、选题确认单、架构设计说明书、数据库设计说明书、接口清单、架构评审记录、测试报告、安全自查表、部署说明、AI 使用说明、工程总结报告、答辩 PPT/演示脚本与 v1.0 发布包。

- 需求：`docs/需求`
- 设计：`docs/设计`
- 测试：`docs/测试`
- 部署：`docs/部署`
- 答辩：`docs/答辩`
- 总结：`docs/总结`
- 发布：`docs/发布`

## 配对部署验证

- 可复现性不是“我能跑起来”，而是“陌生人在干净环境照着文档一次跑起来”。
- 已验证项：
  - `数据库脚本_schema.sql` 建库建表 + 示例数据可一次执行成功，5 张表齐全（users / products / orders / reports / audits）；
  - 数据库脚本在 MySQL 9.7.4 实测：全新环境连续执行 2 次均成功；对旧版脚本建好的库连续执行 2 次均成功，原有数据保留，补齐的索引、生成列、外键、检查约束与全新结构完全一致；
  - 约束实测：举报不存在的商品被外键 `reports_ibfk_1` 拒绝（错误 1452），举报类型填“用户”被 CHECK `chk_reports_target` 拒绝（错误 3819），删除仍被举报的商品被拒绝（错误 1451）；
  - 审核事务实测：模拟写审核流水时数据库异常，`products`、`reports` 的修改整体回滚且 `audits` 无新增；正常“审核通过->下架”时三表联动提交成功（详见 AI_LOG.md AI-07）；
  - Service 层重构后回归（2026-12-30）：`AuditServiceTxVerifier` 对临时库实测 T-01（动态代理连接在 `INSERT INTO audits` 前抛 SQLException 模拟网络中断 → 商品仍在售、举报仍待处理、流水 0 条）、T-02（正常提交三表联动）、T-03（举报不存在返回 false）、T-04（非法动作 BusinessException）全部 PASS；`DashboardServiceVerifier` 的 11 项看板指标与数据库直接 SQL 统计全部一致；
  - `mvn -o clean package` 构建成功，`target/campus-second.war` 的 `WEB-INF/lib` 含 `mysql-connector-j-9.7.0.jar` 与 `protobuf-java-4.31.1.jar`；
  - `target/campus-second.war` 直接放入 Tomcat 9 `webapps` 自动解压部署，war 名与 contextPath 对应（`campus-second.war` → `/campus-second`）；
  - 登录、商品管理（含新增）、订单列表、举报列表、审核管理（含业务规则生效）、用户列表、数据看板、`/hello` 全部页面返回 200；
  - 未登录访问 `/product/list` 自动 302 跳转 `login.jsp`；注销后再次访问业务页面重新跳转登录页；
  - 统一异常处理实测：非法 `reportId=abc`、非法 `action=非法动作` 返回 HTTP 400 并转发 `error.jsp` 显示具体原因；`GET /login` 未登录返回 200 登录页，已登录返回 302 `/product/list`；
  - 端到端审核联动实测（Tomcat 9，临时商品 1097 / 举报 2097）：提交“审核通过->下架”后商品已下架、举报已处理、审核流水新增 1 条（operator=admin），看板“审核流水”卡片 1→2；验证后已清理临时数据并恢复演示库；
  - 第 11 次检查整改回归（2026-12-31，Tomcat 9 + 临时库 `zz_verify_r11`）：
    - `AuthFlowVerifier` V-01～V-17 全部 PASS（未登录访问 `/product/list`、`/dashboard.jsp` 302；`/login`、`/logout`、`/login.jsp`、`/hello`、`/error.jsp`、静态资源放行；已登录 GET `/login` 由 `LoginServlet` 302 `/product/list`）；
    - `AuditServiceTxVerifier` T-01～T-05 全部 PASS（T-01 回滚且 `Connection.close()` 被调用；T-05 商品不存在回滚并抛 `BusinessException`，商品仍在售、举报仍待处理、流水 0 条）；
    - `ProductServiceRuleVerifier` P-01～P-06 全部 PASS（负数 `-12.50`、非数字 `abc`、空白价格均修正为 0.00，分类/卖家默认值生效，不返回 400/500）；
    - `DashboardServiceVerifier` 11 项指标全部 PASS；
    - Tomcat HTTP 端到端 18 项全部 PASS（含 H-05 未登录直接访问 `/dashboard.jsp` 302、H-09 已登录 GET `/login` 302 `/product/list`、H-14/H-15 对演示举报 2003 审核通过->下架后看板已下架 1→2、待处理 3→2、已处理 0→1、审核流水 0→1）；
    - `数据库脚本_演示测试数据.sql` 连续执行 2 次成功（幂等），验证后已再次复位演示库（举报 2001～2003 待处理、审核流水 0 条）。

## 注意事项

- 课程基线为 **JavaEE 8 + Tomcat 9**，全仓仅使用 `javax.*` 依赖与 import；请勿使用 Tomcat 10+。
- `web.xml` 第一行必须是 `<?xml ...?>`，前面不能有空行或 BOM，否则 Tomcat 启动报“不允许有匹配 [xX][mM][lL] 的处理指令目标”。
- `db.properties` 中为本地课程演示账号（`root / root`），实际环境请按本机修改，不要把真实密码提交到仓库。
- MySQL 9.x 默认 `caching_sha2_password`，本地非 SSL 连接 URL 需带 `allowPublicKeyRetrieval=true`（已写入 `db.properties`）。
- 数据库脚本可重复执行：全新环境直接创建带索引、外键、检查约束的 5 张表；旧库执行时会自动补齐缺失的 `reports` 生成列与约束（原数据保留）。若旧库中手工写入过“引用的商品/订单已不存在”的孤儿举报数据，需先修正这些记录再执行脚本，否则外键无法建立。
- 举报表的 `product_id`、`order_id` 是 MySQL 存储生成列，由 `target_type + target_id` 自动计算，应用层只读写 `target_type / target_id`，无需也不应手工给生成列赋值。