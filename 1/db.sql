-- 山海序 · 商品表
-- 用途：第二课把 Java 里的 List 换成 MySQL 时用
-- 执行方式：命令行里 mysql -u root -p < db.sql

CREATE DATABASE IF NOT EXISTS shanhaixu DEFAULT CHARACTER SET utf8mb4;
USE shanhaixu;

DROP TABLE IF EXISTS product;

CREATE TABLE product (
  id      INT PRIMARY KEY AUTO_INCREMENT,
  name    VARCHAR(100)  NOT NULL COMMENT '商品名',
  price   DECIMAL(10,2) NOT NULL COMMENT '售价',
  cost    DECIMAL(10,2) NOT NULL COMMENT '1688代发价',
  freight DECIMAL(10,2) NOT NULL DEFAULT 0 COMMENT '运费'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

INSERT INTO product (name, price, cost, freight) VALUES
('中古风胡桃木双层置物架', 129.00, 62.00,  8.00),
('复古海棠花三层层架',     168.00, 78.00, 10.00),
('小型陶瓷纸巾盒',          41.20, 33.80,  0.00);

-- 验证：查一下，应该看到 3 行
SELECT id, name, price, cost, freight FROM product;
