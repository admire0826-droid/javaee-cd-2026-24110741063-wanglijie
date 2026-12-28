# AI_LOG —— AI 辅助编程使用日志

> 项目：校园二手交易平台后台管理系统（campus-second）
> 作者：王立杰（学号 24110741063，24软工2）
> 仓库：`javaee-cd-2026-24110741063-wanglijie`
> 记录范围：2026-11-03 ～ 2026-12-28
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
| AI-10 | 2026-12-28 | 仓库整改 | 豆包 | 按下发检查意见规范化仓库 | 采纳，补全必备文件并重写 README |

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

### AI-10 · 按下发检查意见整改仓库（2026-12-28）

- **检查意见**：仓库名 `java-ee-project-template` 不符合 `javaee-cd-年份-学号-姓名拼音` 规范；缺少必备文件：数据库脚本、AI_LOG、需求文档、架构与数据库文档。
- **提示词摘要**：根据检查意见梳理需要修改的仓库文件，并生成需求文档、架构与数据库文档、AI_LOG、README 的内容框架。
- **AI 输出**：仓库根目录应直接可见 `README.md`、`AI_LOG.md`、`需求文档.md`、`架构与数据库文档.md`、`数据库脚本_schema.sql`；README 需重写为与实际项目一致的 JavaEE 8 技术栈；文档章节框架建议（需求：角色/功能编号/非功能/验收；架构：分层/路由/流程/ER/表结构）。
- **人工判断与修改**：
  1. 仓库名按规定改为 `javaee-cd-2026-24110741063-wanglijie`（在 GitHub 仓库 Settings 中重命名，并更新本地 `origin` 地址）；
  2. 用真实的 `campus-second` 项目替换模板示例代码（删除 `com.example.web.HelloServlet` 等模板文件），原模板 README 中 Java 17 / Servlet 6（Tomcat 10 命名空间）/ Tomcat 10 的描述与课程基线冲突，已整篇重写；
  3. 数据库脚本放到根目录 `数据库脚本_schema.sql`，同步修正各部署文档中的脚本文件名；
  4. `DEPOLOY.md` 更正拼写为 `DEPLOY.md`，补充 `.gitignore` 忽略 `.smarttomcat/` 等本地文件；
  5. 文档中全部类名、URL、字段、默认值、事务分支均对照源码逐项核实后定稿，不写源码中不存在的功能（例如未虚构卖家消息表，如实说明以审核流水留痕）。
- **运行验证**：`git log` 按层次拆分提交；推送到 GitHub 后在仓库首页确认文件名与内容显示正常。

## 四、AI 建议与课程基线冲突记录

| 编号 | AI 建议 | 冲突点 | 处置 |
|---|---|---|---|
| C-01 | 模板/AI 默认 Java 17 + Servlet 6.0.0（Tomcat 10 命名空间）+ Tomcat 10+ | 课程锁定 JavaEE 8（`javax.*`）+ Tomcat 9 | 拒绝，改为 `javax.servlet-api 4.0.1`（provided）+ 编译级别 1.8 |
| C-02 | 举报 Servlet 草稿导入了 Tomcat 10 的 Servlet 包（非 `javax.*`） | 同上 | 拒绝，全部改回 `javax.servlet.http.*` |
| C-03 | AI 曾建议升级到 Spring Boot 3 统一管理事务 | 引入新框架，违背课程分层与 JavaEE8 基线，Tomcat 9 也无法直接部署 | 拒绝，采用原生 JDBC 单 Connection 手动事务 |
| C-04 | 建议将 `allowPublicKeyRetrieval=true` 写入生产配置 | 仅适用于本地非 SSL 开发，存在安全风险 | 仅本地演示使用并注明，生产应改用 SSL |
| C-05 | 旧 README 称项目为 Java 17 + Servlet 6（Tomcat 10 命名空间）+ Tomcat 10 | 与实际代码和课程基线不符 | 重写 README，与真实项目保持一致 |

## 五、AI 使用纪律与声明

1. **先约束再提问**：提示词开头固定写明“JavaEE 8、`javax.*`、Tomcat 9、JDK 8 字节码、MySQL 9.7、不引入 Spring”，减少无效建议。
2. **逐行审查再采纳**：AI 生成的每段代码均人工阅读，重点检查包名（必须是 `javax.*`，而非 Tomcat 10 的新命名空间）、资源是否关闭、SQL 是否参数化、是否偏离基线。
3. **必须运行验证**：所有采纳的修改均经 `mvn clean package`、部署 Tomcat 9、逐页点击验证或数据库查询核实后，才写入项目与文档。
4. **文档不虚构**：需求文档、架构与数据库文档中的每个类名、URL、表字段、默认值、事务分支均与源码一致；AI 仅辅助梳理结构和措辞。
5. **责任声明**：AI 输出仅作为草稿与排错线索，最终提交的代码、配置与文档均经本人审查、修改并对内容负责。