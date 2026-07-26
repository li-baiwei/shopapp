-- =============================================
-- 在线商城数据库 - shopdb
-- =============================================

CREATE DATABASE IF NOT EXISTS shopdb DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE shopdb;

-- 用户表
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `userId` INT(11) NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `userImg` VARCHAR(255) DEFAULT NULL COMMENT '头像',
  `flag` INT(11) DEFAULT 0 COMMENT '状态 0:正常 1:禁用',
  PRIMARY KEY (`userId`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 商品表
DROP TABLE IF EXISTS `goods`;
CREATE TABLE `goods` (
  `goodsId` INT(11) NOT NULL AUTO_INCREMENT,
  `goodsName` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
  `category` VARCHAR(50) DEFAULT NULL COMMENT '分类',
  `brand` VARCHAR(50) DEFAULT NULL COMMENT '品牌',
  `specifications` VARCHAR(255) DEFAULT NULL COMMENT '规格',
  `description` TEXT COMMENT '描述',
  `image` VARCHAR(500) DEFAULT NULL COMMENT '图片地址',
  `stock` INT(11) DEFAULT 0 COMMENT '库存',
  `sales` INT(11) DEFAULT 0 COMMENT '销量',
  `createTime` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updateTime` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`goodsId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 轮播图表
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner` (
  `bannerId` INT(11) NOT NULL AUTO_INCREMENT,
  `imgurl` VARCHAR(500) NOT NULL COMMENT '轮播图图片地址',
  PRIMARY KEY (`bannerId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='轮播图表';

-- 购物车表
DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart` (
  `cartId` INT(11) NOT NULL AUTO_INCREMENT,
  `userId` INT(11) NOT NULL COMMENT '用户ID',
  `goodsId` INT(11) NOT NULL COMMENT '商品ID',
  `quantity` INT(11) DEFAULT 1 COMMENT '数量',
  `createTime` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`cartId`),
  KEY `idx_user_id` (`userId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 订单表
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `orderId` INT(11) NOT NULL AUTO_INCREMENT,
  `userId` INT(11) NOT NULL COMMENT '用户ID',
  `totalPrice` DECIMAL(10,2) NOT NULL COMMENT '订单总价',
  `createTime` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `paymentStatus` INT(11) DEFAULT 0 COMMENT '支付状态 0:待支付 1:已支付 2:已取消',
  PRIMARY KEY (`orderId`),
  KEY `idx_user_id` (`userId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单详情表
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item` (
  `itemId` INT(11) NOT NULL AUTO_INCREMENT,
  `orderId` INT(11) NOT NULL COMMENT '订单ID',
  `goodsId` INT(11) NOT NULL COMMENT '商品ID',
  `quantity` INT(11) NOT NULL COMMENT '数量',
  `price` DECIMAL(10,2) NOT NULL COMMENT '下单时单价',
  `createTime` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`itemId`),
  KEY `idx_order_id` (`orderId`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单详情表';

-- 测试数据
INSERT INTO `user` (username, password, userImg, flag) VALUES
('zhangsan', '123456', NULL, 0),
('lisi', '123456', NULL, 0),
('wangwu', '123456', NULL, 0);

INSERT INTO `goods` (goodsName, price, category, brand, specifications, description, image, stock, sales) VALUES
('iPhone 15 Pro Max', 9999.00, '手机', 'Apple', '256GB 黑色钛金属', '最新款 iPhone，A17 Pro 芯片', '/images/iphone15.jpg', 100, 520),
('华为Mate 60 Pro', 6999.00, '手机', 'Huawei', '512GB 雅丹黑', '麒麟芯片，卫星通话', '/images/mate60.jpg', 80, 380),
('小米14 Ultra', 5999.00, '手机', 'Xiaomi', '16+512GB 黑色', '徕卡光学镜头', '/images/mi14.jpg', 150, 260),
('MacBook Pro 14寸', 14999.00, '电脑', 'Apple', 'M3 Pro 18G/512GB 深空灰', '专业级笔记本', '/images/macbookpro.jpg', 50, 120),
('联想ThinkPad X1 Carbon', 10999.00, '电脑', 'Lenovo', 'i7-1365U 32G/1TB', '商务旗舰轻薄本', '/images/thinkpad.jpg', 40, 85),
('戴尔XPS 15', 12999.00, '电脑', 'Dell', 'i9-13900H 32G/1TB RTX4070', '高性能创作本', '/images/xps15.jpg', 35, 65),
('AirPods Pro 2代', 1899.00, '配件', 'Apple', 'USB-C 充电盒', '主动降噪，自适应音频', '/images/airpods.jpg', 200, 890),
('索尼WH-1000XM5', 2499.00, '配件', 'Sony', '黑色 头戴式降噪耳机', '业界顶级降噪', '/images/sonyxm5.jpg', 120, 450),
('iPad Air M2', 4799.00, '平板', 'Apple', '11英寸 256GB 星光色', 'M2芯片 性能强劲', '/images/ipadair.jpg', 70, 310),
('小米平板6 Pro', 2999.00, '平板', 'Xiaomi', '11英寸 8+256GB', '骁龙8+ 高刷屏', '/images/mipad.jpg', 90, 180),
('Apple Watch S9', 3199.00, '配件', 'Apple', 'GPS版 45mm 午夜色铝金属', '健康监测 智能生活', '/images/watchs9.jpg', 60, 220),
('智能手表GT4', 1488.00, '配件', 'Huawei', '46mm 曜石黑', '超长续航 运动健康', '/images/gt4.jpg', 180, 560);

INSERT INTO `banner` (imgurl) VALUES
('/images/banner1.jpg'),
('/images/banner2.jpg'),
('/images/banner3.jpg');
