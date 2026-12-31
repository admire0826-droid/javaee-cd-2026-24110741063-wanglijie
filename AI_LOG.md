# AI_LOG —— AI 辅助编程使用日志

> 项目：校园二手交易平台后台管理系统（campus-second）
> 作者：王立杰（学号 24110741063，24软工2）
> 仓库：`javaee-cd-2026-24110741063-wanglijie`
> 记录范围：2026-11-03 ～ 2026-12-31
> 记录原则：每一条都按「提示词摘要 → AI 输出 → 人工判断与修改 → 运行验证」留痕，只记录真实采纳或真实拒绝的内容。

## 一、使用的 AI 工具与分工

| 工具 | 使用方式 | 主要用途 |
|---|---|---|
| 通义灵码（IntelliJ IDEA 插件） | 行内补全、选中代码问答、报错解释 | 生成 Servlet / DAO / JSP 草稿，解释编译与运行报错 |
| 豆包（对话式 AI 助手） | 粘贴报错日志、配置片段提问 | Tomcat 9 / MySQL 9.7 排错，部署文档与需求、架构文档整理 |

## 二、AI 使用总览

| 编号 | 日期 | 阶段 | 工具 | 主题 | 采纳情况 |
|---|---|---|---|---|---|
| AI-01 | 2026-11-03 | 项目初始化 | 通义灵码 | 基于课程模板生成 Maven WAR 工程骨架 | 部分采纳，技术栈后按课程基线纠正 |
| AI-02 | 2026-11-18 | 举报模块 MVP | 通义灵码 | 生成举报列表查询 DAO / Servlet 草稿 | 采纳逻辑，拒绝 Tomcat 10 新命名空间并人工改写 |
| AI-03 | 2026-12-23 | Tomcat 9 启动失败 | 豆包 | 解释 web.xml XML 解析错误 | 采纳，定位并清除文件开头空行 |
| AI-04 | 2026-12-23 | 驱动适配 | 豆包 | MySQL 9.7 驱动选型与 pom 依赖 | 采纳，升级为 mysql-connector-j 9.7.0 |
| AI-05 | 2026-12-23 | 数据库连接报错 | 豆包 | `Public Key Retrieval is not allowed` 排查 | 采纳，完善 db.properties 连接参数 |
| AI-06 | 2026-12-23 | 数据库补全 | 豆包 | 核对 schema 与实体、补齐 5 张表与示例数据 | 采纳，执行脚本并核对表结构与数据 |
| AI-07 | 2026-12-23 | 业务规则事务化 | 豆包 | 审核三表联动改造为同一 Connection 事务 | 采纳，DAO 增加外部 Connection 重载并经人工验证 |
| AI-08 | 2026-12-23 | 拦截器与校验 | 豆包 | `/hello` 被拦截、新增商品空值 500 | 采纳，调整过滤器映射与默认值处理 |
| AI-09 | 2026-12-23 | 重新打包验证 | 豆包 | 重新构建 WAR 并逐页验证 | 采纳，页面全部验证通过 |
| AI-10 | 2026-12-28 | 仓库整改 | 豆包 | 按下发检查意见规范化仓库 | 采纳，补全必备文件并重写 README（2026-12-29 已补全完整记录） |
| AI-11 | 2026-12-29 | 检查意见整改（第 9 次） | 豆包 | 补全需求/架构文档、数据库索引与外键、补齐 AI_LOG | 采纳，MySQL 9.7.4 与 Maven 实测通过 |
| AI-12 | 2026-12-30 | 检查意见整改（第 10 次） | 豆包 | 抽取 Service 层封装审核事务边界、统一异常处理与错误页、SessionUtil 复用、DashboardDao 聚合看板与文档同步 | 采纳并人工改造，构建、T-01～T-04、看板 11 项与 Tomcat 9 回归全部通过 |
| AI-13 | 2026-12-31 | 检查意见整改（第 11 次） | 豆包 | AuditService 改用 try-with-resources 并补下架前商品存在性校验（不存在回滚并抛 BusinessException）、AuthFilter 改 /* 映射并排除 /login 与 /logout、LoginServlet 支持已登录 GET /login 302、商品价格自动归零规则验证、演示测试数据脚本与文档同步 | 采纳并人工改造，T-01～T-05、P-01～P-06、V-01～V-17、看板 11 项、Tomcat 9 端到端 H-01～H-18 全部通过 |

## 三、详细记录

### AI-01 · 项目初始化（2026-11-03）

- **提示词摘要**：在 IntelliJ IDEA 中用 Java EE 课程模板创建 Maven Web 项目，生成一个 HelloServlet + JSP 的最小可运行示例。
- **AI 输出**：生成 `pom.xml`（当时为 Java 17、Servlet 6.0.0（Tomcat 10 命名空间）、`finalName=java-ee-project`），`HelloServlet.java`、`index.jsp`、`result.jsp`、`style.css`。
- **人工判断与修改**：初版可以构建运行，但课程技术基线明确为 JavaEE 8（`javax.*`）+ Tomcat 9，AI 默认给出的 Tomcat 10 新命名空间组合不符合基线。最终保留 Maven 多模块目录习惯与 WAR 打包方式，把依赖改为 `javax.servlet-api 4.0.1`、编译级别改为 1.8，业务代码全部按 `com.campus.second` 包名重写（见 AI-02 及后续提交）。
- **运行验证**：`mvn clean package` 生成 WAR，放入 Tomcat 9 `webapps` 可启动。
- **教训**：AI 的默认技术栈通常比课程基线更新，提示词必须先写明“JavaEE 8 + javax.* + Tomcat 9”。

### AI-02 · 举报模块草稿与基线冲突处理（2026-11-18）

- **提示词摘要**：用 JDBC 写一个举报列表查询的 DAO 和对应 Servlet，表名 `reports`，字段 `id/target_type/target_id/reason/reporter/status`。
- **AI 输出**：`ReportDao.findAll()` 与 `ReportServlet` 草稿，头部导入了 Tomcat 10 才使用的 Servlet 包（非 `javax.servlet.http.*`）；DAO 中 `Connection`、`PreparedStatement`、`ResultSet` 未关闭。
- **人工判断与修改**：
  1. **拒绝** Tomcat 10 新命名空间，全部改为 `javax.servlet.http.*`（与 JavaEE 8 / Tomcat 9 基线一致）；
  2. DAO 改为 try-with-resources 自动关闭资源，并对空结果返回空列表而非 `null`；
  3. 类名按项目分层统一为 `ReportListServlet`，路由经 `web.xml` 显式映射 `/report/list`。
- **运行验证**：Tomcat 9 部署后 `/report/list` 返回 200，页面正确显示示例举报 2001、2002。
- **采纳情况**：采纳 SQL 与 ResultSet 映射逻辑；拒绝全部非 `javax.*` 的 import 与未关闭资源的写法。

### AI-03 · Tomcat 9 启动报 web.xml 解析错误（2026-12-23）

- **报错现象**：部署 war 后应用上下文启动失败，日志提示“不允许有匹配 [xX][mM][lL] 的处理指令目标”。
- **提示词摘要**：粘贴上述报错，询问原因和排查步骤。
- **AI 输出**：XML 声明前存在空行或 BOM 时解析器会把空行当作内容，导致 XML 声明不在文件开头而报错；建议检查 `web.xml` 第一行并清除所有源码/配置开头的空行与 BOM。
- **人工判断与修改**：检查确认 `web.xml` 首行前确有空行；清除所有源文件开头多余空行，确保 `web.xml` 第一行即 `<?xml version="1.0" encoding="UTF-8"?>`。
- **运行验证**：重新打包部署，Tomcat 9 启动日志无 XML 解析错误，`/campus-second/hello` 返回“校园二手交易平台 服务状态:OK”。

### AI-04 · MySQL 9.7 驱动与 pom 依赖（2026-12-23）

- **提示词摘要**：MySQL Server 9.7.4，原项目使用旧版 `mysql-connector-java 8.0.33`，如何选择与升级 Maven 依赖，是否需要额外运行时依赖。
- **AI 输出**：MySQL 8 之后驱动坐标改为 `com.mysql:mysql-connector-j`，建议使用与服务器匹配的 `9.7.0`，并声明其运行时依赖 `com.google.protobuf:protobuf-java:4.31.1`；同时强调 `javax.servlet-api` 保持 `provided`。
- **人工判断与修改**：核对 AI 建议未引入非 `javax.*` 包名、未建议 Spring 等重框架后采纳；修改 `pom.xml`：`mysql-connector-j:9.7.0` + `protobuf-java:4.31.1`，其他依赖不变。
- **运行验证**：`mvn clean package` 成功，`target/campus-second.war` 的 `WEB-INF/lib` 包含 `mysql-connector-j-9.7.0.jar` 与 `protobuf-java-4.31.1.jar`；部署后登录与各列表页正常查询数据库。

### AI-05 · MySQL 9.x 连接报 `Public Key Retrieval is not allowed`（2026-12-23）

- **提示词摘要**：本地 root 账号连接 MySQL 9.7 报 `Public Key Retrieval is not allowed`，附 `db.properties` 原始 URL。
- **AI 输出**：MySQL 8/9 默认认证插件为 `caching_sha2_password`，非 SSL 连接首次认证需向服务器请求 RSA 公钥，驱动默认禁止；给出 URL 参数 `sslMode=DISABLED&allowPublicKeyRetrieval=true`，并建议同时指定 `characterEncoding=UTF-8`、`connectionTimeZone=Asia/Shanghai`，同时提醒生产环境应使用 SSL。
- **人工判断与修改**：采纳用于本地开发环境，修改 `db.properties` 的 `jdbc.url`；确认仓库中仅保留课程演示账号 `root/root`，不提交真实密码。
- **运行验证**：重启 Tomcat 后登录、商品、订单、举报、审核、用户、看板页面均正常返回数据，无连接异常。

### AI-06 · 数据库结构核对与数据补全（2026-12-23）

- **提示词摘要**：根据 5 个实体类核对 `schema.sql` 是否完整覆盖 users/products/orders/reports/audits，并生成与实体字段一致的示例数据。
- **AI 输出**：给出 5 张表的字段清单、外键关系与示例数据；指出原 `campus_second` 数据库当时只有 `users` 一张表，其余表缺失会导致业务页面 500，建议重新执行完整脚本。
- **人工判断与修改**：人工逐字段核对与 `ProductDao/OrderDao/ReportDao/AuditDao` 中 SELECT/INSERT 字段一致后采纳；确认脚本全部使用 `IF NOT EXISTS` 和 `ON DUPLICATE KEY UPDATE`，可重复执行；重新执行后 `SHOW TABLES` 显示 5 张表，示例商品 1001/1002/1003、订单 3001～3003、举报 2001/2002 齐全。
- **运行验证**：各列表页展示与示例数据一致，商品 1003 显示“已下架”。

### AI-07 · 审核三表联动改造为单连接事务（2026-12-23）

- **问题现象**：业务规则声称“举报核实通过自动下架商品并在同一事务内联动 products/reports/audits 三张表”，但实际代码中三个 DAO 各自 `DBUtil.getConnection()` 并各自提交，失败时可能只改了一部分数据。
- **提示词摘要**：如何在不引入 Spring 事务的前提下，用原生 JDBC 让 `AuditHandleServlet` 的三张表操作处于同一事务。
- **AI 输出**：由 Servlet 获取唯一 `Connection` 并 `setAutoCommit(false)`；DAO 事务方法增加接收外部 `Connection` 的重载，只使用不关闭；Servlet 内 `try { … conn.commit(); } catch { conn.rollback(); throw new ServletException(e); } finally { conn.close(); }`；并提示 `PreparedStatement/ResultSet` 仍需随用随关。
- **人工判断与修改**：检查 AI 方案符合 JavaEE 8（无 Spring、无 Tomcat 10 新命名空间），采纳并人工补齐：举报不存在时先回滚再返回列表页；操作人取会话 `loginUser`，为空默认 `admin`；保持原有动作分支语义不变。
- **运行验证**：登录后在审核管理对举报 2001 执行“审核通过->下架”：举报 2001 变为“已处理”，商品 1003 为“已下架”，`audits` 表新增一条 `action=审核通过->下架, result=已处理, operator=admin` 的记录。
- **事务回滚测试验证（2026-12-29 补充；环境：MySQL 9.7.4 + 项目编译产物 `target/classes` + `mysql-connector-j-9.7.0.jar`）**：
  - **测试案例 T-01（模拟审核过程中断，验证回滚）**：在脚本副本库准备商品 1099（在售）和举报 2099（商品 1099，待处理）。按 `AuditHandleServlet.doPost` 同一调用顺序执行：`DBUtil.getConnection()` → `setAutoCommit(false)` → `ReportDao.findById(conn, 2099)` → `ProductDao.markOffShelf(conn, 1099)`（商品下架）→ `ReportDao.markProcessed(conn, 2099)`（举报置已处理）→ 在 `AuditDao.insert(conn, audit)` 前注入故障：把 `action` 置为 62 个字符（超过 `VARCHAR(50)`），MySQL 严格模式抛出 `MysqlDataTruncation: Data truncation: Data too long for column 'action' at row 1` → `catch` 中 `conn.rollback()`。
  - **T-01 预期结果**：已执行的两步更新被撤销，商品 1099 仍为“在售”、举报 2099 仍为“待处理”、`audits` 中 `report_id=2099` 记录数为 0。
  - **T-01 实际结果**：回滚后查询 `products.status=在售`、`reports.status=待处理`、`audits(report_id=2099)=0`，与执行前完全一致。
  - **测试案例 T-02（对照：正常提交）**：同库商品 1098（在售）和举报 2098（商品 1098，待处理），以合法 `action=审核通过->下架` 执行相同步骤后 `conn.commit()`。实际结果：`products.status=已下架`、`reports.status=已处理`、`audits` 新增 1 条 `report_id=2098, action=审核通过->下架, result=已处理, operator=admin`。
  - **结论**：三张表的写操作共用同一 `Connection` 且处于同一事务，正常路径联动提交，异常路径整体回滚，不产生部分提交的脏数据。

### AI-08 · 拦截器误拦 `/hello` 与新增商品空值 500（2026-12-23）

- **问题现象 1**：部署文档写明 `/hello` 无需登录即可探测，但实际被 `AuthFilter` 拦截跳回登录页。
- **AI 输出 1**：检查 `web.xml` 中 filter-mapping 是否把 `/hello` 或 `/*` 纳入拦截；若采用前缀映射，`/hello` 不应出现在拦截列表中。
- **人工修改 1**：确认过滤器映射仅包含 `/product/*`、`/order/*`、`/report/*`、`/audit/*`、`/user/*`、`/dashboard`，`/hello` 放行；未登录访问 `/hello` 返回 200。

- **问题现象 2**：新增商品时分类、卖家留空会在页面显示 `null`；价格填非数字直接抛 500。
- **AI 输出 2**：参数空值应设默认值，数值解析用 try/catch 兜底，负数按 0 处理。
- **人工修改 2**：`ProductAddServlet` 中做 trim；`category` 空 → “其他”，`seller` 空 → “匿名卖家”，`price` 解析失败或小于 0 → `0`；新商品状态固定“在售”。
- **运行验证**：未登录 `Invoke-WebRequest http://localhost:8080/campus-second/hello` 返回状态 OK；提交中文名称、空分类、空卖家、价格 `abc` 的商品，列表显示正常且无报错。

### AI-09 · 重新打包并逐页验证（2026-12-23）

- **提示词摘要**：汇总以上修改，给出重新打包与部署验证的命令清单。
- **AI 输出**：`mvn -o clean package` → 复制 war 到 `webapps` → 清理旧解压目录与残留 `conf/Catalina/localhost/campus-second.xml` → 重启 Tomcat → 按页面清单逐项验证。
- **人工判断与修改**：采纳命令并在本机执行；确认 Tomcat `conf/Catalina/localhost/` 下 SmartTomcat 残留的 `campus-second.xml`（docBase 为未解析的 `$PROJECT_DIR$`）已改名为 `.bak`，避免与 webapps 中 war 冲突。
- **运行验证**：登录、商品列表、新增商品、订单列表、举报列表、审核管理、用户列表、数据看板、`/hello` 全部 200；未登录访问 `/product/list` 302 跳转 `login.jsp`；注销后再访问业务页重新跳转登录页。

### AI-10 · 按下发检查意见整改仓库（2026-12-28；2026-12-29 补全记录）

- **检查意见**：
  1. 仓库名 `java-ee-project-template` 不符合 `javaee-cd-年份-学号-姓名拼音` 规范；
  2. 缺少必备文件：数据库脚本、AI_LOG、需求文档、架构与数据库文档；
  3. 原 README 仍为课程模板说明（Java 17 + Servlet 6 + Tomcat 10），与课程基线及实际代码不一致。
- **提示词摘要**：按检查意见列出需要修改或新增的仓库文件，并说明“JavaEE 8 + `javax.*` + Tomcat 9 + MySQL 9.7 + 原生 JDBC，不引入 Spring”的基线，请 AI 给出需求文档、架构与数据库文档、AI_LOG、README 的内容框架。
- **AI 输出**：
  1. 仓库根目录应直接可见 `README.md`、`AI_LOG.md`、`需求文档.md`、`架构与数据库文档.md`、`数据库脚本_schema.sql`；
  2. README 需按实际项目重写技术栈与功能；
  3. 文档章节框架建议：需求（角色 / FR 编号 / 非功能 / 验收），架构（分层 / 路由 / 流程 / ER / 表结构），AI_LOG（提示词 → AI 输出 → 人工判断 → 运行验证）。
- **人工判断与修改**：
  1. 仓库名改为 `javaee-cd-2026-24110741063-wanglijie`（在 GitHub 仓库 Settings 中重命名，并更新本地 `origin` 地址）；
  2. 用真实的 `campus-second` 项目替换模板示例代码（删除 `com.example.web.HelloServlet` 等模板文件），整篇重写与课程基线一致的 README；
  3. 数据库脚本放到根目录 `数据库脚本_schema.sql`，同步修正各部署文档中的脚本文件名；
  4. `DEPOLOY.md` 更正拼写为 `DEPLOY.md`，补充 `.gitignore` 忽略 `.smarttomcat/` 等本地文件；
  5. 文档中全部类名、URL、字段、默认值、事务分支逐项对照源码核实后定稿，不写源码中不存在的功能（例如未虚构卖家消息表，如实说明以审核流水留痕）。
- **验证结果**：
  1. `git log --oneline` 共 19 次提交（`b43f27e` 起至 `e0c1a75`），按层次拆分，覆盖 2026-11-03 ～ 2026-12-28 共 3 周；
  2. `git ls-remote origin` 返回 `HEAD = e0c1a752d3998c7d35802eec29af5bca1f80993d` 且 `refs/heads/main` 同值，确认推送成功；
  3. 从 GitHub 重新克隆后根目录 5 个必备文件齐全，`pom.xml`、`src/` 同步在库；
  4. 克隆后核对 `pom.xml` 与 README / 架构文档声明的版本一致：`javax.servlet-api 4.0.1 (provided)`、`mysql-connector-j 9.7.0`、`protobuf-java 4.31.1`、`maven-war-plugin 3.3.2`。

### AI-11 · 按第 9 次检查意见整改文档、数据库脚本与 AI_LOG（2026-12-29）

- **检查意见（课档第 9 次 · 第 1 版 e0c1a75）**：
  1. 需求文档：审核处理缺少具体操作步骤与页面跳转逻辑；README 提到的“数据看板”缺少指标项、数据来源等需求定义（建议补数据看板条目）；
  2. 架构与数据库文档：总体架构图截断在过滤器层，需补全表现层（JSP）、控制层（Servlet）、数据访问层（DAO）和数据库的完整流向；文档声明的 `protobuf-java:4.31.1` 等技术栈需与 `pom.xml` 同步并可核对；
  3. 数据库脚本：缺少索引（`products.status`、`reports(target_type,target_id)` 等）；仅 `orders` 引用 `products`，`reports` 与 `audits` 未建立完整外键关系；
  4. AI_LOG：AI-10 被截断未完成；AI-07 事务化改造记录未说明测试验证方式；
  5. 提交记录：后续提交采用“模块+动作”格式，重大功能改造建特性分支/PR（历史提交不重写，保留真实轨迹）。
- **提示词摘要**：将上述检查意见原样作为整改清单，要求在不改动业务代码、不改变 JavaEE 8 技术基线的前提下修改 `需求文档.md`、`架构与数据库文档.md`、`数据库脚本_schema.sql`、`README.md`、`AI_LOG.md`，并在本机 MySQL 9.7.4 + Maven 环境实际验证。
- **AI 输出**：
  1. 需求文档 V1.1：新增 FR-09.1 审核操作步骤（9 步）与页面跳转路径一览表；FR-11 数据看板补充指标项、计算口径、数据来源、处理流程与实时性；同步 §6 数据关系、NFR-13、AC-01、AC-11～AC-14 与版本记录；
  2. 架构与数据库文档 V1.1：架构图改为 Mermaid 完整流向（表现层 JSP → Filter → 控制层 Servlet → DAO → MySQL）并附纯文本流向；新增 2.1.1 依赖与 `pom.xml` 逐项对照表；更新 ER 图、5.3.4 reports 表、5.4 索引与约束汇总、5.5 初始化数据、5.6 典型 SQL；
  3. 数据库脚本：`reports` 增加存储生成列 `product_id` / `order_id`（按 `target_type` 自动取 `target_id`）、检查约束 `chk_reports_target`、外键 `reports_ibfk_1 → products(id)` 与 `reports_ibfk_2 → orders(id)`；新增索引 `idx_products_status`、`idx_reports_target`、`idx_reports_status`、`idx_reports_product_id`、`idx_reports_order_id`；第 2 节用 `information_schema` + `PREPARE/EXECUTE` 实现旧库幂等升级；
  4. README：新增“核心功能与需求条目对照”表（数据看板 → FR-11，FR-07 为举报列表），更新目录说明、文档导航、已验证项与注意事项；
  5. AI_LOG：补全 AI-10，补充 AI-07 事务回滚测试案例 T-01/T-02，新增本条 AI-11。
- **人工判断与修改**：
  1. **拒绝**“在 `reports.target_id` 上直接加 `FOREIGN KEY REFERENCES products(id)`”的简单做法：示例举报 2002 举报对象是订单 3003，不在 `products` 表，会拒绝合法数据；且 MySQL 不支持按 `target_type` 过滤的条件外键。改用两个存储生成列分别外键指向 `products(id)` 与 `orders(id)`，配合 CHECK 限定类型，既保证引用完整性又无需改 `ReportDao` / `Report` / JSP；
  2. 保留原 FR 编号不重排（审核处理 FR-09、数据看板 FR-11），用 README 对照表明确映射，避免破坏既有文档、AI_LOG 与验收条目的引用；
  3. 核对仓库根目录 `pom.xml` 已提交且版本与文档一致（`javax.servlet-api 4.0.1`、`mysql-connector-j 9.7.0`、`protobuf-java 4.31.1`、`maven-war-plugin 3.3.2`），无需改 `pom.xml`，改为在架构文档 2.1.1 增加逐项对照表；
  4. 数据库脚本必须兼容已建好的旧库：不 DROP 表、不重建，所有升级语句幂等，保留原有示例数据与审核流水；
  5. 提交信息统一为“模块-动作”格式（如“文档-补全审核流程与看板需求”“数据库-新增索引外键与生成列”），不改写已有历史提交。
- **运行验证（本机 MySQL 9.7.4 服务 `MySQL97`、Maven 离线仓库、JDK 18 运行 Java 8 字节码）**：
  1. **全新库**：将脚本库名替换为临时库 `zz_verify_fresh` 连续执行 2 次，退出码均为 0；`SHOW CREATE TABLE reports` 显示生成列、4 个索引、`reports_ibfk_1/2`、`chk_reports_target`；示例举报生成列为 `1003 / NULL` 与 `NULL / 3003`；
  2. **旧库升级**：用 e0c1a75 旧脚本建 `zz_verify_old` 并插入 1 条审核流水，再执行新脚本 2 次，退出码均为 0；升级后索引、约束、生成列名称与全新库完全一致；原有 3 商品、3 订单、2 举报、1 条审核流水全部保留；
  3. **约束反例**：插入 `('商品', 9999)` 报 1452（`reports_ibfk_1`）；插入 `('订单', 8888)` 报 1452（`reports_ibfk_2`）；插入 `target_type='用户'` 报 3819（违反 `chk_reports_target`）；删除被举报商品 1003 报 1451（外键阻止）；
  4. **事务回滚**：见 AI-07 的 T-01 / T-02，回滚与提交结果均符合预期；
  5. **构建验证**：`mvn -o clean package` 退出码 0，生成 `target/campus-second.war`（4,249,047 字节），`WEB-INF/lib` 仅含 `mysql-connector-j-9.7.0.jar` 与 `protobuf-java-4.31.1.jar`；
  6. 临时验证库 `zz_verify_fresh / zz_verify_old / zz_verify_tx` 验证后已删除；未改动本机正式库 `campus_second` 与项目业务代码。

### AI-12 · 按第 10 次检查意见完成 Service 层重构、统一异常处理与数据看板升级（2026-12-30）

- **检查意见（课档第 10 次 · 仓库提交 74ad526）**：
  1. **代码结构改进**：① 事务管理——`AuditHandleServlet.doPost` 直接操作 `Connection`，建议改用 Service 层封装事务边界；② 异常处理——多个 DAO 的查询方法仅打印异常，应向上抛出给 Servlet 统一处理；③ 代码复用——多个 Servlet 的登录校验逻辑重复，建议抽取到 Filter 或工具类；
  2. **提交过程建议**：保持提交频率，拆分功能点提交并使用有意义的提交信息（如“商品模块-新增价格校验逻辑”“审核模块-修复事务回滚异常”）；新功能开发创建 feature 分支（如 `feature/data-board`）；
  3. **中期演示准备**：核心流程验证——审核联动下架（文档 FR-09，检查意见按旧编号写作 FR-05）需准备正常流程（审核通过→商品下架 + 审核流水记录）与异常流程（模拟网络中断→数据回滚）测试用例；数据看板——README 描述的功能须在代码中落地（检查意见称未找到相关 Servlet/JSP）；
  4. **文档待完善点**：接口清单补充审核接口事务说明；数据库设计说明书第 4 章外键关系图体现 `reports` 外键；测试文档补充事务回滚测试用例；
  5. **后续关注点**：本周完成 Service 层抽象；3 天内补充数据看板功能实现；下次提交改进异常处理；创建 feature 分支。
- **提示词摘要**：将上述检查意见作为整改清单，要求保持 JavaEE 8 + Tomcat 9 + MySQL 9.7 基线与全部既有接口 URL / 参数 / 页面不变，按“Service 层封装事务边界 → 统一异常处理 → 会话工具复用 → feature 分支实现数据看板 → 文档同步 → 实测验证 → 分功能点提交并推送 GitHub”的顺序完成整改。
- **AI 输出**：
  1. **异常处理基础设施**：新增 `BusinessException`、`DataAccessException`、`ServiceException`；新增 `BaseServlet` 统一分发 `handleGet / handlePost` 并集中处理异常（业务校验 400、系统异常 500，记录 `java.util.logging` 日志后转发统一错误页 `error.jsp`，不输出堆栈）；新增 `error.jsp` 并在 `web.xml` 配置 500 error-page；
  2. **DAO 层**：5 个既有 DAO 全部方法改为捕获 `SQLException` 后按业务语义包装为 `DataAccessException` 向上抛出，不再吞异常或仅打印；新增 `DashboardDao` 聚合统计；
  3. **会话复用**：新增 `SessionUtil`（`getLoginUser / isLoggedIn / login / logout`），改造 `AuthFilter`、`LoginServlet`、`LogoutServlet`、`AuditHandleServlet` 统一复用，消除各 Servlet 重复的会话判空与 `loginUser` 读取；
  4. **Service 层**：新增 `UserService`、`ProductService`、`OrderService`、`ReportService`、`AuditService`、`DashboardService`；`AuditService.handle(reportId, action, operator)` 封装完整事务边界（`ConnectionProvider` 获取连接 → `setAutoCommit(false)` → `ReportDao.findById` → 业务分支 → `AuditDao.insert` → `commit`；异常 `rollback` 并抛 `ServiceException`；`finally` 关闭）；`ProductService` 承接原 Servlet 中的默认值与价格容错规则；11 个 Servlet 全部改为继承 `BaseServlet`，只解析参数、调用 Service、转发/重定向；
  5. **feature/data-board 分支**：新增 `DashboardStats`、`DashboardDao`（`COUNT / SUM / MAX` 聚合 SQL）、重写 `DashboardService.loadStats()` 单连接实时统计 11 项指标；`dashboard.jsp` 升级为四组统计卡片 + 指标明细表；新增 `DashboardServiceVerifier`；
  6. **验证程序**：新增 `src/test/java/com/campus/second/service/AuditServiceTxVerifier.java`（main 方法直接运行，T-01 动态代理连接在 `INSERT INTO audits` 前抛 `SQLException` 模拟网络中断验证回滚；T-02 正常提交；T-03 举报不存在；T-04 非法动作白名单）；`DBUtil` 支持 `-Dcampus.jdbc.url/username/password` 覆盖以指向临时库；
  7. **文档同步**：接口清单 V1.1（`/audit/handle` 事务边界与异常响应、`/dashboard` 聚合指标、其余接口 Service 调用链）、数据库设计说明书 V1.2（第 4 章新增 4.1 外键关系图、4.2 外键清单、4.3 索引汇总，明确 `reports_ibfk_1 / reports_ibfk_2`）、安全自查表 V1.1（新增第五章审核事务回滚专项测试 T-01～T-04）、测试用例集与测试报告 V1.1（TC-19～TC-25、DEF-09）、架构设计说明书 V1.2、需求规格说明书 V1.2、工程总结报告 V1.1、AI 使用说明 V1.1，以及仓库 README.md、需求文档.md、架构与数据库文档.md。
- **人工判断与修改**：
  1. **如实说明检查意见与 74ad526 源码的差异**：74ad526 中 DAO 已声明 `throws Exception` 且未打印堆栈、`AuthFilter` 已存在，但 `AuditHandleServlet` 确实直接操作 `Connection`、Servlet 内仍有重复的 `session.getAttribute("loginUser")` 判断、看板已存在但仅用 `listAll().size()` 汇总 3 项。本轮不辩解，按更高标准统一重构：异常包装与日志出口、会话工具、Service 层与看板聚合统计一次性落地；
  2. **不为通过检查而夸大或虚构**：看板保留 `DashboardServlet` / `dashboard.jsp` 原类名与路径，在不改变接口契约的前提下升级为真实聚合统计；`FR-09` 与检查意见中的 `FR-05` 编号差异在文档中按仓库实际编号注明；
  3. **事务边界放在 Service 而非 Servlet**：`AuditService` 通过同包可见构造器注入 `ConnectionProvider` 与 DAO，生产默认 `DBUtil::getConnection`，验证程序注入故障连接，避免为测试污染业务代码；
  4. **错误页不泄露内部信息**：`error.jsp` 只输出固定提示或 `BusinessException` 的业务原因，`DataAccessException / ServiceException` 详情仅写入日志；同时保留统一 400 / 405 / 500 行为；
  5. **演示库保护**：所有事务与看板验证程序均对临时库 `zz_verify_tx` 运行；Tomcat HTTP 端到端验证使用的临时商品 1097 / 举报 2097 验证后删除，并将演示库恢复为原始 3 商品 / 3 订单 / 2 举报 / 1 条审核流水；临时库 `zz_verify_tx` 已 DROP；
  6. **提交规范**：按功能点拆分 8 个提交并以 `模块-动作` 命名（异常处理-…、工具类-…、DAO层-…、服务层-…、测试-…；`feature/data-board` 分支 3 个看板/测试提交；`--no-ff` 合并提交），随后文档按主题分别提交；不改写 74ad526 之前的历史提交。
- **运行验证（本机 MySQL 9.7.4 服务 `MySQL97`、Maven 离线仓库、JDK 18 运行 Java 8 字节码、Tomcat 9.0.125）**：
  1. **构建**：`mvn -o clean package` 退出码 0，生成 `target/campus-second.war`（4,267,731 字节，`WEB-INF/lib` 仅 `mysql-connector-j-9.7.0.jar` 与 `protobuf-java-4.31.1.jar`）；
  2. **审核事务验证程序**（临时库 `zz_verify_tx`）：T-01 故障注入=true、抛出 `ServiceException`、回滚后商品 1099 仍为在售、举报 2099 仍为待处理、`audits(report_id=2099)=0`（5 项断言 PASS）；T-02 handle 返回 true，商品 1098 已下架、举报 2098 已处理、流水新增 1 条（result=已处理、operator=admin，5 项 PASS）；T-03 举报 999999 不存在返回 false 且无流水（2 项 PASS）；T-04 非法动作抛 `BusinessException`（1 项 PASS）；`RESULT: ALL PASSED`；
  3. **看板统计验证程序**（临时库 `zz_verify_tx`）：11 项指标与数据库直接 SQL 逐项一致——商品 3（在售 2 / 已下架 1）、订单 3 笔 / 总金额 423.00、举报 2（待处理 2 / 已处理 0）、审核流水 0 / 最近审核时间 null、服务器时间非空；`RESULT: ALL PASSED`；
  4. **Tomcat 9 HTTP 回归**：部署新 WAR 后 `/hello` 200 且含“服务状态:OK”；未登录 `/product/list` 302 `login.jsp`；错误密码提示“用户名或密码错误”；admin 登录后商品 / 订单 / 举报 / 审核 / 用户 / 看板 6 个页面均 200；`POST /audit/handle` 非法 `reportId=abc` 返回 400 且 `error.jsp` 提示“举报编号格式不正确”，非法 `action=非法动作` 返回 400 且提示“不支持的审核动作：非法动作”；`GET /login` 返回 405；注销后访问 `/dashboard` 302；
  5. **端到端审核联动与看板实时性**：临时插入商品 1097（在售）与举报 2097（待处理），以 admin 登录提交“审核通过->下架”后，`products[1097]=已下架`、`reports[2097]=已处理`、`audits` 新增 1 条（action=审核通过->下架、result=已处理、operator=admin），看板“审核流水”卡片由 1 变为 2；验证后删除临时数据，演示库恢复原状（商品 1001 / 1002 / 1003，举报 2001 / 2002，审核流水 1 条）；
  6. **外键复核**：`information_schema.KEY_COLUMN_USAGE` 返回 4 个物理外键：`audits_ibfk_1`、`orders_ibfk_1`、`reports_ibfk_1`、`reports_ibfk_2`，与数据库设计说明书 4.1 / 4.2 节一致；临时库 `zz_verify_tx` 已删除。

### AI-13 · 按第 11 次检查意见补齐事务资源管理、商品状态校验、登录拦截白名单与演示数据（2026-12-31）

- **提示词摘要**：将第 11 次检查意见作为整改清单：① 业务规则——审核联动下架前须先校验商品是否存在，不存在则回滚并抛出 `BusinessException`；② 商品价格校验——需求规定负数价格自动修正为 0，统一按需求口径落地并验证；③ 接口一致性——`AuthFilter` 显式排除 `/login`、`/logout`，补充已登录用户访问 `/login` 的测试用例；④ 安全——事务 `Connection` 改用 try-with-resources 或显式关闭，消除泄漏风险；⑤ 文档——接口清单补“商品状态校验约定”，安全自查表增加“事务回滚验证步骤”；⑥ 后续改进——准备演示用测试数据脚本；提交信息使用统一“类型-描述”格式。要求保持 JavaEE 8 + Tomcat 9 + MySQL 9.7 基线、全部既有 URL/参数/页面不变。
- **AI 输出**：
  1. **DAO 层**：`ProductDao` 新增 `findById(Connection conn, long productId)`（事务内查询，返回 `null` 表示不存在，`SQLException` 包装为 `DataAccessException`）与复用连接重载 `findById(long)`；
  2. **Service 层（审核事务）**：重写 `AuditService.handle(reportId, action, operator)`——使用 `try (Connection conn = connectionProvider.getConnection())` try-with-resources 管理连接，移除 `finally` 手写关闭与 `closeQuietly`；`setAutoCommit(false)` 后依次 `ReportDao.findById`（不存在 `rollback` 返回 `false`）→ 动作白名单校验 → 当 `审核通过->下架` 且举报对象为商品时，先 `productDao.findById(conn, targetId)` 校验商品是否存在，`null` 则 `conn.rollback()` 并抛出 `BusinessException("举报关联的商品不存在，无法下架（reportId=…，productId=…）")`，存在则 `markOffShelf` → `markProcessed` → `AuditDao.insert` → `commit`；`BusinessException` 回滚后原样抛出，`SQLException | RuntimeException` 回滚后包装为 `ServiceException`，连接获取失败包装为 `ServiceException("获取或关闭数据库连接失败…")`；
  3. **过滤器与登录接口**：`AuthFilter` 改为白名单模型——`AUTH_EXCLUDED_PATHS = {"/login", "/logout"}`，`resolvePath` 去掉 `contextPath` 与 `;jsessionid` 后，`if (path.equals("/login") || path.equals("/logout")) { chain.doFilter(req, resp); return; }`；`PUBLIC_PATHS = {"/login.jsp", "/hello", "/hello.jsp", "/error.jsp", "/favicon.ico"}` 与静态资源后缀（css/js/png/jpg/jpeg/gif/ico/svg/woff/woff2）放行；其余路径（含 `/product/list`、`/dashboard.jsp`、业务 POST）未登录统一 302 `contextPath + "/login.jsp"`；`web.xml` 的 `AuthFilter` 映射由 6 个 url-pattern 改为单个 `/*`；
  4. **LoginServlet**：新增 `handleGet`——未登录 GET `/login` forward `/login.jsp`，已登录 GET `/login` 直接 302 `contextPath + "/product/list"`；
  5. **测试程序**：`AuditServiceTxVerifier` 扩展 T-01 增加代理 `Connection.close()` 调用跟踪断言“异常路径下连接已被 try-with-resources 关闭”，新增商品 `1097`/举报 `2097` 场景与 T-05（匿名子类 `ProductDao.findById(conn, id)` 返回 `null` 模拟商品不存在，断言抛 `BusinessException`、商品仍在售、举报仍待处理、审核流水 0 条）；新增 `com.campus.second.verify.AuthFlowVerifier`（动态代理模拟 `HttpServletRequest/Response/Session/FilterChain/RequestDispatcher`，V-01～V-17 共 17 项，含已登录 GET `/login` 被放行并由 `LoginServlet` 302 到 `/product/list`、未登录 GET `/login` forward、未登录直访 `/dashboard.jsp` 302、`;jsessionid` 解析、静态资源放行、`loginUser` 为空仍拦截）；新增 `com.campus.second.service.ProductServiceRuleVerifier`（P-01～P-06：负数 `-12.50`、非数字 `abc`、空白价格自动修正为 `0.00` 且不抛异常，正常 `12.50` 保留，空分类“其他”/空卖家“匿名卖家”，名称等去首尾空格，状态“在售”）；
  6. **演示数据脚本**：新建仓库根目录 `数据库脚本_演示测试数据.sql`（`USE campus_second`，幂等 UPSERT，可反复执行复位）：`users` 确保 admin 存在；`DELETE FROM audits WHERE report_id IN (2001,2002,2003)`；`products` 复位 `1001`、`1002` 为在售、`1003` 为已下架；`orders` 复位 `3001～3003`；`reports` 复位 `2001`（商品 1003）、`2002`（订单 3003），并新增 `2003`（商品 1002，在售，reason“演示用：商品描述与实物不符”，reporter“演示买家”，待处理）用于现场演示“在售商品被举报 → 审核通过->下架 → 看板实时变化”；末尾输出快照 `SELECT`；
  7. **文档同步**：接口清单 V1.2（新增“商品状态校验约定”、`/login` GET/POST、`/logout`、`/*` 映射与 V-01～V-17/H-01～H-18 用例）、安全自查表 V1.2（新增 T-05 与“5.1 事务回滚验证步骤”）、需求规格说明书 V1.3（FR-01/FR-03/FR-05/FR-09/FR-09.1/NFR/验收标准/版本记录）、架构设计说明书 V1.3（分层职责、事务流程、路由表、测试程序 4 个、ADR、WAR 大小）、测试用例集与测试报告 V1.2（TC-22 预期更新、新增 TC-26～TC-31、T3 说明、DEF-10）、工程总结报告 V1.2（新增“7.5 第 11 次检查整改闭环”、交付清单与验证表更新）、AI 使用说明 V1.2（新增 AI-13），以及根目录 `README.md`、`需求文档.md`、`架构与数据库文档.md`、`docs/README.md`。
- **人工判断与修改**：
  1. **区分“防御性校验”与“外键约束”**：`reports_ibfk_1` 外键已保证举报记录引用的商品存在，但商品仍可能因并发或误删在审核瞬间不可用；按检查意见在下架前增加应用层 `findById` 校验，给出明确业务提示（HTTP 400），同时保留数据库外键作为第一道防线；
  2. **事务资源管理按更严格标准重构**：当前代码虽已 `finally` 关闭，但手写关闭在 `commit/rollback` 自身抛异常或 `getConnection` 后初始化失败时仍有泄漏风险；统一改用 try-with-resources，并用代理连接断言 `close()` 被调用，使“无泄漏”可被自动验证；
  3. **价格规则以需求为准**：第 11 次意见误以为代码会将非法价格返回 400/500；经核对 `ProductService.parsePrice` 已按需求 FR-05 将负数/非数字/空白/null 自动修正为 `0.00`，不返回 400；本轮以 `ProductServiceRuleVerifier` 固化该口径并写入接口清单，不反向修改代码去返回 400；
  4. **登录拦截用白名单而非逐个列举业务路径**：`AuthFilter` 映射改为 `/*` 后，任何新增业务页面默认受保护，避免遗漏 `/dashboard.jsp` 等 JSP 直访；`/login`、`/logout` 显式排除，`/login.jsp` 公开，已登录访问 `/login` 由 `LoginServlet.handleGet` 302 到列表页，行为对用户友好且便于测试；
  5. **演示库保护与可复位**：所有数据库验证程序在临时库 `zz_verify_r11` 运行（验证后 DROP）；Tomcat 端到端验证在演示库执行演示脚本后进行，审核举报 2003 造成的数据变化验证后再执行一次演示脚本复位（商品 1001/1002 在售、1003 已下架；举报 2001～2003 待处理；审核流水 0 条）；
  6. **提交信息规范**：按检查意见改用统一“类型-描述”格式（修复-…、新增-…、测试-…、数据库-…、文档-…），不改写历史提交。
- **运行验证（2026-12-31，本机 MySQL 9.7.4 服务 `MySQL97`、Maven 离线仓库、JDK 18 运行 Java 8 字节码、Tomcat 9.0.125，context `/campus-second`）**：
  1. **构建**：`mvn -o clean package` 退出码 0，`BUILD SUCCESS`，编译 37 个 main 源文件与 4 个 test 源文件，`target/campus-second.war` 4,269,739 字节；
  2. **临时验证库**：由 `数据库脚本_schema.sql` 替换库名生成并导入 `zz_verify_r11` 成功（products 3 条、reports 2 条）；
  3. **AuthFlowVerifier**：V-01～V-17 共 17 项全部 PASS，`RESULT: ALL PASSED`（未登录 `/product/list`、`/dashboard.jsp` 302 到 `/campus-second/login.jsp` 且不过链；`/login`、`/logout`、`/login.jsp`、`/hello`、`/error.jsp`、静态资源放行；已登录 GET `/login` 由 `LoginServlet` 302 `/campus-second/product/list`；未登录 GET `/login` forward `/login.jsp`；`;jsessionid` 正确去除；`loginUser` 为空仍拦截）；
  4. **AuditServiceTxVerifier**：T-01～T-05 全部 PASS（T-01：故障注入=true、抛 `ServiceException`、回滚后商品 1099 在售、举报 2099 待处理、流水 0 条、连接已关闭=true；T-02 正常提交；T-03 举报不存在返回 false；T-04 非法动作 `BusinessException`；T-05 商品不存在：`BusinessException`=true、商品 1097 在售、举报 2097 待处理、流水 0 条、4 项断言 PASS），`RESULT: ALL PASSED`；
  5. **ProductServiceRuleVerifier**：P-01～P-06 共 12 项断言全部 PASS（`-12.50`、`abc`、空白均落库 `0.00` 且不抛异常；`12.50` 保留；空分类“其他”、空卖家“匿名卖家”；`null` 兜底；去首尾空格；状态“在售”）；
  6. **DashboardServiceVerifier**：11 项指标与数据库直接 SQL 全部一致，PASS；
  7. **Tomcat 9 HTTP 端到端 H-01～H-18**：全部 PASS——`/hello` 200 含“服务状态:OK”；未登录 `/product/list`、`/dashboard.jsp` 302 `login.jsp`；未登录 GET `/login` 200 登录页；admin/admin123 登录 302 `/product/list`；已登录 GET `/login` 302 `/campus-second/product/list`；非法 `reportId=abc` 返回 400“举报编号格式不正确”；非法 `action` 返回 400“不支持的审核动作”；对演示举报 2003 提交“审核通过->下架”302 回 `/audit/list`，库内 `products[1002]=已下架`、`reports[2003]=已处理`、`audits` 新增 1 条（operator=admin）；看板已下架商品 1→2、待处理举报 3→2、已处理举报 0→1、审核流水 0→1；注销 302，注销后访问再次 302；Tomcat 日志仅 2 条预期的 BaseServlet 400 业务异常 WARNING；
  8. **演示库复位与脚本幂等**：`数据库脚本_演示测试数据.sql` 多次执行均成功，最终演示库状态为商品 1001/1002 在售、1003 已下架，举报 2001/2002/2003 均待处理，审核流水 0 条；临时库 `zz_verify_r11` 验证后已 DROP。

## 四、AI 建议与课程基线冲突记录

| 编号 | AI 建议 | 冲突点 | 处置 |
|---|---|---|---|
| C-01 | 模板/AI 默认 Java 17 + Servlet 6.0.0（Tomcat 10 命名空间）+ Tomcat 10+ | 课程锁定 JavaEE 8（`javax.*`）+ Tomcat 9 | 拒绝，改为 `javax.servlet-api 4.0.1`（provided）+ 编译级别 1.8 |
| C-02 | 举报 Servlet 草稿导入了 Tomcat 10 的 Servlet 包（非 `javax.*`） | 同上 | 拒绝，全部改回 `javax.servlet.http.*` |
| C-03 | AI 曾建议升级到 Spring Boot 3 统一管理事务 | 引入新框架，违背课程分层与 JavaEE8 基线，Tomcat 9 也无法直接部署 | 拒绝，采用原生 JDBC 单 Connection 手动事务 |
| C-04 | 建议将 `allowPublicKeyRetrieval=true` 写入生产配置 | 仅适用于本地非 SSL 开发，存在安全风险 | 仅本地演示使用并注明，生产应改用 SSL |
| C-05 | 旧 README 称项目为 Java 17 + Servlet 6（Tomcat 10 命名空间）+ Tomcat 10 | 与实际代码和课程基线不符 | 重写 README，与真实项目保持一致 |
| C-06 | 检查意见建议在 `reports.target_id` 上直接加外键引用 `products(id)` | 举报对象还可能是订单（例：举报 2002 → 订单 3003），单列外键无法同时指向 `products` 与 `orders`，会拒绝合法数据 | 拒绝简单方案，改为存储生成列 `product_id / order_id` 分别外键指向 `products(id)` 与 `orders(id)`，并用 CHECK 限定 `target_type` |

## 五、AI 使用纪律与声明

1. **先约束再提问**：提示词开头固定写明“JavaEE 8、`javax.*`、Tomcat 9、JDK 8 字节码、MySQL 9.7、不引入 Spring”，减少无效建议。
2. **逐行审查再采纳**：AI 生成的每段代码均人工阅读，重点检查包名（必须是 `javax.*`，而非 Tomcat 10 的新命名空间）、资源是否关闭、SQL 是否参数化、是否偏离基线。
3. **必须运行验证**：所有采纳的修改均经 `mvn clean package`、部署 Tomcat 9、逐页点击验证或数据库查询核实后，才写入项目与文档。
4. **文档不虚构**：需求文档、架构与数据库文档中的每个类名、URL、表字段、默认值、事务分支均与源码一致；AI 仅辅助梳理结构和措辞。
5. **责任声明**：AI 输出仅作为草稿与排错线索，最终提交的代码、配置与文档均经本人审查、修改并对内容负责。