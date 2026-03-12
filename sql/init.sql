CREATE DATABASE IF NOT EXISTS medicine_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE medicine_db;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `nickname` varchar(50) DEFAULT NULL COMMENT '昵称',
  `role` varchar(20) DEFAULT 'USER' COMMENT '角色',
  `merchant_id` bigint(20) DEFAULT NULL COMMENT '关联商户ID',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- Table structure for merchant
-- ----------------------------
DROP TABLE IF EXISTS `merchant`;
CREATE TABLE `merchant` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL COMMENT '商户名称',
  `contact` varchar(50) DEFAULT NULL COMMENT '联系人',
  `phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `address` varchar(255) DEFAULT NULL COMMENT '地址',
  `status` int(11) DEFAULT 0 COMMENT '状态: 0-待审核, 1-已通过, 2-已拒绝',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='商户表';

-- ----------------------------
-- Table structure for medicine
-- ----------------------------
DROP TABLE IF EXISTS `medicine`;
CREATE TABLE `medicine` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `code` varchar(50) NOT NULL COMMENT '药材编码',
  `name` varchar(100) NOT NULL COMMENT '药材名称',
  `spec` varchar(50) DEFAULT NULL COMMENT '规格',
  `category` varchar(50) DEFAULT NULL COMMENT '分类',
  `origin` varchar(100) DEFAULT NULL COMMENT '产地',
  `price` decimal(10,2) DEFAULT NULL COMMENT '参考价格',
  `unit` varchar(20) DEFAULT 'kg' COMMENT '单位',
  `merchant_id` bigint(20) DEFAULT NULL COMMENT '商户ID',
  `status` int(11) DEFAULT 1 COMMENT '状态: 0-停用, 1-启用',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='药材基础信息表';

-- ----------------------------
-- Table structure for inventory
-- ----------------------------
DROP TABLE IF EXISTS `inventory`;
CREATE TABLE `inventory` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `medicine_id` bigint(20) NOT NULL COMMENT '药材ID',
  `merchant_id` bigint(20) DEFAULT NULL COMMENT '商户ID',
  `batch_no` varchar(50) NOT NULL COMMENT '批次号',
  `quantity` int(11) DEFAULT 0 COMMENT '库存数量',
  `unit` varchar(20) DEFAULT 'kg' COMMENT '单位',
  `warehouse` varchar(50) DEFAULT NULL COMMENT '仓库位置',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='库存管理表';

-- ----------------------------
-- Table structure for trace
-- ----------------------------
DROP TABLE IF EXISTS `trace`;
CREATE TABLE `trace` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `trace_no` varchar(50) NOT NULL COMMENT '追溯编号',
  `medicine_id` bigint(20) NOT NULL COMMENT '药材ID',
  `merchant_id` bigint(20) DEFAULT NULL COMMENT '商户ID',
  `node` varchar(50) NOT NULL COMMENT '追溯节点',
  `operator` varchar(50) NOT NULL COMMENT '操作人',
  `operate_time` datetime NOT NULL COMMENT '操作时间',
  `deleted` tinyint(1) DEFAULT 0 COMMENT '逻辑删除',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_trace_no` (`trace_no`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='质量追溯表';

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `role`, `merchant_id`) VALUES 
('admin', '$2a$10$K0cOAjhDgVK4vBjxS9ADNuLu3JxtT61kI9823/bG50Wv/1ZzeXCDG', '管理员', 'ADMIN', NULL),
('trt_admin', '$2a$10$K0cOAjhDgVK4vBjxS9ADNuLu3JxtT61kI9823/bG50Wv/1ZzeXCDG', '同仁堂管理员', 'MERCHANT', 1),
('ynyb_admin', '$2a$10$K0cOAjhDgVK4vBjxS9ADNuLu3JxtT61kI9823/bG50Wv/1ZzeXCDG', '云南白药管理员', 'MERCHANT', 2),
('pzh_admin', '$2a$10$K0cOAjhDgVK4vBjxS9ADNuLu3JxtT61kI9823/bG50Wv/1ZzeXCDG', '片仔癀管理员', 'MERCHANT', 3),
('gzbys_admin', '$2a$10$K0cOAjhDgVK4vBjxS9ADNuLu3JxtT61kI9823/bG50Wv/1ZzeXCDG', '广药白云山管理员', 'MERCHANT', 5);

-- ----------------------------
-- Records of merchant
-- ----------------------------
INSERT INTO `merchant` VALUES 
(1, '同仁堂', '张掌柜', '13800138000', '北京市东城区安定门内大街', 1, 0, NOW(), NOW()),
(2, '云南白药', '李经理', '13900139000', '云南省昆明市官渡区', 1, 0, NOW(), NOW()),
(3, '片仔癀', '王主管', '13700137000', '福建省漳州市芗城区', 1, 0, NOW(), NOW()),
(4, '德仁堂', '赵店长', '13600136000', '陕西省西安市碑林区', 1, 0, NOW(), NOW()),
(5, '广药白云山', '周主任', '13500135000', '广东省广州市白云区', 1, 0, NOW(), NOW());

-- ----------------------------
-- Records of medicine
-- ----------------------------
INSERT INTO `medicine` VALUES 
(1, 'Y001', '当归', '补血药', '甘肃岷县', 50.00, 1, 1, 0, NOW(), NOW()),
(2, 'Y002', '黄芪', '补气药', '内蒙古赤峰', 45.00, 2, 1, 0, NOW(), NOW()),
(3, 'Y003', '三七', '活血化瘀', '云南文山', 320.00, 2, 1, 0, NOW(), NOW()),
(4, 'Y004', '人参', '补气药', '吉林通化', 680.00, 3, 1, 0, NOW(), NOW()),
(5, 'Y005', '灵芝', '补虚药', '浙江丽水', 260.00, 1, 0, 0, NOW(), NOW()),
(6, 'Y006', '枸杞', '补肾药', '宁夏中宁', 36.00, 4, 1, 0, NOW(), NOW()),
(7, 'Y007', '牛黄', '清热药', '广西南宁', 980.00, 5, 1, 0, NOW(), NOW()),
(8, 'Y008', '川芎', '活血化瘀', '四川都江堰', 58.00, 3, 1, 0, NOW(), NOW());

-- ----------------------------
-- Records of inventory
-- ----------------------------
INSERT INTO `inventory` VALUES 
(1, 1, 1, 'B20231001', 500, 'kg', '北京一号库', 0, NOW(), NOW()),
(2, 2, 2, 'B20231002', 300, 'kg', '昆明二号库', 0, NOW(), NOW()),
(3, 3, 2, 'B20231115', 120, 'kg', '昆明文山仓', 0, NOW(), NOW()),
(4, 4, 3, 'B20231220', 80, 'kg', '漳州特级仓', 0, NOW(), NOW()),
(5, 6, 4, 'B20240105', 1000, 'kg', '西安中药仓', 0, NOW(), NOW()),
(6, 8, 3, 'B20240118', 450, 'kg', '通化活血仓', 0, NOW(), NOW());

-- ----------------------------
-- Records of trace
-- ----------------------------
INSERT INTO `trace` VALUES 
(1, 'TR-20231001-0001', 1, 1, '采收', '王工', '2023-10-01 09:30:00', 0, NOW(), NOW()),
(2, 'TR-20231002-0002', 2, 2, '加工', '李工', '2023-10-02 13:20:00', 0, NOW(), NOW()),
(3, 'TR-20231115-0003', 3, 2, '检测', '赵检', '2023-11-15 15:00:00', 0, NOW(), NOW()),
(4, 'TR-20231220-0004', 4, 3, '入库', '周管', '2023-12-20 10:10:00', 0, NOW(), NOW()),
(5, 'TR-20240105-0005', 6, 4, '入库', '钱管', '2024-01-05 11:45:00', 0, NOW(), NOW()),
(6, 'TR-20240118-0006', 8, 3, '检测', '孙检', '2024-01-18 16:25:00', 0, NOW(), NOW());

SET FOREIGN_KEY_CHECKS = 1;
