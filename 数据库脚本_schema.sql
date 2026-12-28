-- 校园二手交易平台后台数据库脚本（MySQL 9.7，utf8mb4）
-- 文件：数据库脚本_schema.sql    作者：王立杰（24110741063）
-- 用法：mysql --default-character-set=utf8mb4 < 数据库脚本_schema.sql
CREATE DATABASE IF NOT EXISTS campus_second DEFAULT CHARACTER SET utf8mb4;
USE campus_second;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL DEFAULT 'ADMIN',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS products (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  price DECIMAL(10,2) NOT NULL DEFAULT 0,
  category VARCHAR(50) DEFAULT '其他',
  seller VARCHAR(50) DEFAULT '匿名卖家',
  status VARCHAR(20) NOT NULL DEFAULT '在售',   -- 在售 / 已下架
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  buyer VARCHAR(50) NOT NULL,
  amount DECIMAL(10,2) NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT '待付款',  -- 待付款/已付款/已完成/已取消
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE IF NOT EXISTS reports (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  target_type VARCHAR(20) NOT NULL,              -- 商品 / 订单
  target_id BIGINT NOT NULL,
  reason VARCHAR(200) NOT NULL,
  reporter VARCHAR(50) DEFAULT '匿名用户',
  status VARCHAR(20) NOT NULL DEFAULT '待处理',  -- 待处理 / 已处理
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS audits (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  report_id BIGINT NOT NULL,
  action VARCHAR(50) NOT NULL,                   -- 审核通过->下架 / 标记违约 / 驳回
  result VARCHAR(20) NOT NULL DEFAULT '已处理',  -- 已处理 / 已驳回
  operator VARCHAR(50) DEFAULT 'admin',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (report_id) REFERENCES reports(id)
);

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

-- 示例举报
INSERT INTO reports(id, target_type, target_id, reason, reporter, status) VALUES
 (2001, '商品', 1003, '描述与实物不符', '买家A', '待处理'),
 (2002, '订单', 3003, '买家恶意下单不付款', '卖家B', '待处理')
ON DUPLICATE KEY UPDATE id=id;
