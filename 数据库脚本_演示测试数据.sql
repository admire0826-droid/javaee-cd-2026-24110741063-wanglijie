-- 校园二手交易平台 演示用测试数据脚本（MySQL 9.7，utf8mb4）
-- 文件：数据库脚本_演示测试数据.sql    作者：王立杰（24110741063）
-- 用法：先执行 数据库脚本_schema.sql 建库建表，再在演示/答辩前执行本脚本复位演示数据：
--       mysql --default-character-set=utf8mb4 --host=127.0.0.1 --port=3306 --user=root --password=root campus_second < 数据库脚本_演示测试数据.sql
-- 作用（可重复执行，幂等）：
--   1) 确保管理员 admin/admin123 存在；
--   2) 复位演示商品：1001、1002 为“在售”，1003 为“已下架”；
--   3) 复位演示订单：3001～3003；
--   4) 复位演示举报：2001（举报已下架商品 1003）、2002（举报订单 3003）、2003（举报在售商品 1002）均为“待处理”；
--   5) 清理演示举报 2001/2002/2003 的历史审核流水，使看板“审核流水”从 0 开始，便于现场演示数字变化。
-- 演示脚本（建议顺序）：
--   ① 登录 admin/admin123 → 打开“数据看板”记录初始数字：商品 3（在售 2 / 已下架 1）、订单 3、举报 3（待处理 3 / 已处理 0）、审核流水 0；
--   ② 打开“审核管理”，对举报 2003（商品 1002，在售）执行“审核通过->下架”；
--   ③ 刷新：举报 2003 变为“已处理”，审核流水新增 1 条（operator=admin）；“商品管理”中 1002 变为“已下架”；
--   ④ “数据看板”实时变化：已下架商品 1→2、待处理举报 3→2、已处理举报 0→1、审核流水 0→1；
--   ⑤ 如需重复演示，再次执行本脚本即可复位。
USE campus_second;

-- 1. 管理员账号（已存在则保持不变）
INSERT INTO users(username, password, role) VALUES
 ('admin', 'admin123', 'ADMIN')
ON DUPLICATE KEY UPDATE username = username;

-- 2. 清理演示举报对应的历史审核流水（audits.report_id 外键指向 reports.id，先删流水）
DELETE FROM audits WHERE report_id IN (2001, 2002, 2003);

-- 3. 复位演示商品
INSERT INTO products(id, name, price, category, seller, status) VALUES
 (1001, '机械键盘(95新)', 189.00, '数码', '张三', '在售'),
 (1002, '考研英语真题套装', 45.00, '书籍', '李四', '在售'),
 (1003, '台灯', 30.00, '生活', '王五', '已下架')
ON DUPLICATE KEY UPDATE
 name = VALUES(name), price = VALUES(price), category = VALUES(category), seller = VALUES(seller), status = VALUES(status);

-- 4. 复位演示订单
INSERT INTO orders(id, product_id, buyer, amount, status) VALUES
 (3001, 1001, '赵六', 189.00, '已付款'),
 (3002, 1002, '钱七', 45.00, '已完成'),
 (3003, 1001, '孙八', 189.00, '待付款')
ON DUPLICATE KEY UPDATE
 product_id = VALUES(product_id), buyer = VALUES(buyer), amount = VALUES(amount), status = VALUES(status);

-- 5. 复位演示举报（product_id / order_id 为存储生成列，不参与 INSERT，由 MySQL 自动计算）
--    2003 为演示新增：举报在售商品 1002，审核通过后可直观看到 1002 由“在售”变为“已下架”
INSERT INTO reports(id, target_type, target_id, reason, reporter, status) VALUES
 (2001, '商品', 1003, '描述与实物不符', '买家A', '待处理'),
 (2002, '订单', 3003, '买家恶意下单不付款', '卖家B', '待处理'),
 (2003, '商品', 1002, '演示用：商品描述与实物不符', '演示买家', '待处理')
ON DUPLICATE KEY UPDATE
 target_type = VALUES(target_type), target_id = VALUES(target_id), reason = VALUES(reason),
 reporter = VALUES(reporter), status = VALUES(status);

-- 6. 打印复位后的演示数据快照，便于核对
SELECT '演示数据已复位' AS notice;
SELECT id, name, price, category, seller, status FROM products WHERE id IN (1001, 1002, 1003) ORDER BY id;
SELECT id, product_id, buyer, amount, status FROM orders WHERE id IN (3001, 3002, 3003) ORDER BY id;
SELECT id, target_type, target_id, reason, status FROM reports WHERE id IN (2001, 2002, 2003) ORDER BY id;
SELECT COUNT(*) AS demo_audit_count FROM audits WHERE report_id IN (2001, 2002, 2003);
