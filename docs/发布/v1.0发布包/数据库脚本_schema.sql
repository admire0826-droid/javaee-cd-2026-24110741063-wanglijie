-- 校园二手交易平台后台数据库脚本（MySQL 9.7，utf8mb4）
-- 文件：数据库脚本_schema.sql    作者：王立杰（24110741063）
-- 用法：mysql --default-character-set=utf8mb4 < 数据库脚本_schema.sql
-- 幂等说明：
--   1) 全新环境执行：按包含索引、外键、检查约束的完整结构创建 5 张表并写入示例数据；
--   2) 对按旧版脚本建好的库再次执行：不会删除或覆盖已有数据，会自动补齐新增的生成列、索引、检查约束与外键。
CREATE DATABASE IF NOT EXISTS campus_second DEFAULT CHARACTER SET utf8mb4;
USE campus_second;

-- ---------------------------------------------------------------------------
-- 1. 建表（全新环境）
-- ---------------------------------------------------------------------------

-- 1.1 用户表
CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'ADMIN',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 1.2 商品表（idx_products_status：支撑按状态筛选/统计已下架商品）
CREATE TABLE IF NOT EXISTS products (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  price DECIMAL(10,2) NOT NULL DEFAULT 0,
  category VARCHAR(50) DEFAULT '其他',
  seller VARCHAR(50) DEFAULT '匿名卖家',
  status VARCHAR(20) NOT NULL DEFAULT '在售',   -- 在售 / 已下架
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_products_status (status)
);

-- 1.3 订单表（外键 orders.product_id -> products.id，MySQL 自动为外键列建索引）
CREATE TABLE IF NOT EXISTS orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  buyer VARCHAR(50) NOT NULL,
  amount DECIMAL(10,2) NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT '待付款',  -- 待付款/已付款/已完成/已取消
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (product_id) REFERENCES products(id)
);

-- 1.4 举报表
--   target_type + target_id 为多态业务引用（商品 / 订单）；为保证引用完整性，增加两个存储生成列：
--     product_id = target_type='商品' 时取 target_id，否则 NULL -> 外键指向 products(id)
--     order_id   = target_type='订单' 时取 target_id，否则 NULL -> 外键指向 orders(id)
--   生成列由 MySQL 自动计算，应用层 INSERT/SELECT 仍只读写 target_type / target_id，无需改动。
--   CHECK 约束保证 target_type 只能取“商品”或“订单”。
CREATE TABLE IF NOT EXISTS reports (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  target_type VARCHAR(20) NOT NULL,              -- 商品 / 订单
  target_id BIGINT NOT NULL,
  reason VARCHAR(200) NOT NULL,
  reporter VARCHAR(50) DEFAULT '匿名用户',
  status VARCHAR(20) NOT NULL DEFAULT '待处理',  -- 待处理 / 已处理
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  product_id BIGINT GENERATED ALWAYS AS (CASE WHEN target_type = '商品' THEN target_id END) STORED,
  order_id BIGINT GENERATED ALWAYS AS (CASE WHEN target_type = '订单' THEN target_id END) STORED,
  INDEX idx_reports_target (target_type, target_id),   -- 组合索引：按举报对象查询/统计
  INDEX idx_reports_status (status),                   -- 按举报状态筛选待处理
  INDEX idx_reports_product_id (product_id),           -- 支撑外键 fk reports_ibfk_1
  INDEX idx_reports_order_id (order_id),               -- 支撑外键 fk reports_ibfk_2
  CONSTRAINT chk_reports_target CHECK (target_type IN ('商品', '订单')),
  FOREIGN KEY (product_id) REFERENCES products(id),
  FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- 1.5 审核流水表（外键 audits.report_id -> reports.id，MySQL 自动为外键列建索引）
CREATE TABLE IF NOT EXISTS audits (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  report_id BIGINT NOT NULL,
  action VARCHAR(50) NOT NULL,                   -- 审核通过->下架 / 标记违约 / 驳回
  result VARCHAR(20) NOT NULL DEFAULT '已处理',  -- 已处理 / 已驳回
  operator VARCHAR(50) DEFAULT 'admin',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (report_id) REFERENCES reports(id)
);

-- ---------------------------------------------------------------------------
-- 2. 旧库结构升级（幂等：每一步都先查 information_schema，已存在则跳过）
-- ---------------------------------------------------------------------------

-- 2.1 高频查询索引：products.status
SET @exists := (SELECT COUNT(*) FROM information_schema.statistics
                WHERE table_schema = DATABASE() AND table_name = 'products' AND index_name = 'idx_products_status');
SET @ddl := IF(@exists = 0, 'ALTER TABLE products ADD INDEX idx_products_status (status)', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.2 高频查询索引：reports(target_type, target_id) 组合索引、reports(status)
SET @exists := (SELECT COUNT(*) FROM information_schema.statistics
                WHERE table_schema = DATABASE() AND table_name = 'reports' AND index_name = 'idx_reports_target');
SET @ddl := IF(@exists = 0, 'ALTER TABLE reports ADD INDEX idx_reports_target (target_type, target_id)', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exists := (SELECT COUNT(*) FROM information_schema.statistics
                WHERE table_schema = DATABASE() AND table_name = 'reports' AND index_name = 'idx_reports_status');
SET @ddl := IF(@exists = 0, 'ALTER TABLE reports ADD INDEX idx_reports_status (status)', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.3 举报表生成列 product_id / order_id（旧库没有则补充，已有数据由 MySQL 自动回填）
SET @exists := (SELECT COUNT(*) FROM information_schema.columns
                WHERE table_schema = DATABASE() AND table_name = 'reports' AND column_name = 'product_id');
SET @ddl := IF(@exists = 0,
  'ALTER TABLE reports ADD COLUMN product_id BIGINT GENERATED ALWAYS AS (CASE WHEN target_type = ''商品'' THEN target_id END) STORED',
  'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exists := (SELECT COUNT(*) FROM information_schema.columns
                WHERE table_schema = DATABASE() AND table_name = 'reports' AND column_name = 'order_id');
SET @ddl := IF(@exists = 0,
  'ALTER TABLE reports ADD COLUMN order_id BIGINT GENERATED ALWAYS AS (CASE WHEN target_type = ''订单'' THEN target_id END) STORED',
  'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.4 生成列索引
SET @exists := (SELECT COUNT(*) FROM information_schema.statistics
                WHERE table_schema = DATABASE() AND table_name = 'reports' AND index_name = 'idx_reports_product_id');
SET @ddl := IF(@exists = 0, 'ALTER TABLE reports ADD INDEX idx_reports_product_id (product_id)', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exists := (SELECT COUNT(*) FROM information_schema.statistics
                WHERE table_schema = DATABASE() AND table_name = 'reports' AND index_name = 'idx_reports_order_id');
SET @ddl := IF(@exists = 0, 'ALTER TABLE reports ADD INDEX idx_reports_order_id (order_id)', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.5 举报对象类型检查约束
SET @exists := (SELECT COUNT(*) FROM information_schema.table_constraints
                WHERE constraint_schema = DATABASE() AND table_name = 'reports' AND constraint_type = 'CHECK');
SET @ddl := IF(@exists = 0,
  'ALTER TABLE reports ADD CONSTRAINT chk_reports_target CHECK (target_type IN (''商品'', ''订单''))',
  'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.6 外键：reports.product_id -> products.id
SET @exists := (SELECT COUNT(*) FROM information_schema.key_column_usage
                WHERE table_schema = DATABASE() AND table_name = 'reports' AND column_name = 'product_id'
                  AND referenced_table_name = 'products');
SET @ddl := IF(@exists = 0, 'ALTER TABLE reports ADD FOREIGN KEY (product_id) REFERENCES products(id)', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.7 外键：reports.order_id -> orders.id
SET @exists := (SELECT COUNT(*) FROM information_schema.key_column_usage
                WHERE table_schema = DATABASE() AND table_name = 'reports' AND column_name = 'order_id'
                  AND referenced_table_name = 'orders');
SET @ddl := IF(@exists = 0, 'ALTER TABLE reports ADD FOREIGN KEY (order_id) REFERENCES orders(id)', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.8 兜底：若旧库缺 orders.product_id / audits.report_id 外键则补齐（正常由第 1 节建表语句已创建）
SET @exists := (SELECT COUNT(*) FROM information_schema.key_column_usage
                WHERE table_schema = DATABASE() AND table_name = 'orders' AND column_name = 'product_id'
                  AND referenced_table_name = 'products');
SET @ddl := IF(@exists = 0, 'ALTER TABLE orders ADD FOREIGN KEY (product_id) REFERENCES products(id)', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @exists := (SELECT COUNT(*) FROM information_schema.key_column_usage
                WHERE table_schema = DATABASE() AND table_name = 'audits' AND column_name = 'report_id'
                  AND referenced_table_name = 'reports');
SET @ddl := IF(@exists = 0, 'ALTER TABLE audits ADD FOREIGN KEY (report_id) REFERENCES reports(id)', 'DO 0');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ---------------------------------------------------------------------------
-- 3. 初始化数据（幂等，不覆盖已有数据）
-- ---------------------------------------------------------------------------

-- 初始管理员: admin / admin123
INSERT INTO users(username, password, role) VALUES
 ('admin', 'admin123', 'ADMIN')
ON DUPLICATE KEY UPDATE username=username;

-- 示例商品
INSERT INTO products(id, name, price, category, seller, status) VALUES
 (1001, '机械键盘(95新)', 189.00, '数码', '张三', '在售'),
 (1002, '考研英语真题套装', 45.00, '书籍', '李四', '在售'),
 (1003, '台灯', 30.00, '生活', '王五', '已下架')
ON DUPLICATE KEY UPDATE id=id;

-- 示例订单
INSERT INTO orders(id, product_id, buyer, amount, status) VALUES
 (3001, 1001, '赵六', 189.00, '已付款'),
 (3002, 1002, '钱七', 45.00, '已完成'),
 (3003, 1001, '孙八', 189.00, '待付款')
ON DUPLICATE KEY UPDATE id=id;

-- 示例举报（product_id / order_id 为生成列，不参与 INSERT，由 MySQL 自动计算）
INSERT INTO reports(id, target_type, target_id, reason, reporter, status) VALUES
 (2001, '商品', 1003, '描述与实物不符', '买家A', '待处理'),
 (2002, '订单', 3003, '买家恶意下单不付款', '卖家B', '待处理')
ON DUPLICATE KEY UPDATE id=id;