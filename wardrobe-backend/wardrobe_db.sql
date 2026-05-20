-- =====================================================
-- 智能衣柜管理系统 - 数据库初始化脚本
-- =====================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS wardrobe_db DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE wardrobe_db;

-- =====================================================
-- 用户表
-- =====================================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码（MD5加密）',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `avatar` VARCHAR(255) DEFAULT '/static/images/default-avatar.png' COMMENT '头像URL',
    `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
    `signature` VARCHAR(255) DEFAULT NULL COMMENT '个性签名',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =====================================================
-- 衣物表
-- =====================================================
DROP TABLE IF EXISTS `clothing`;
CREATE TABLE `clothing` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '衣物ID',
    `user_id` BIGINT NOT NULL COMMENT '所属用户ID',
    `name` VARCHAR(100) NOT NULL COMMENT '衣物名称',
    `type` VARCHAR(50) NOT NULL COMMENT '衣物类型',
    `image_url` VARCHAR(255) DEFAULT NULL COMMENT '衣物图片URL',
    `color` VARCHAR(50) DEFAULT NULL COMMENT '颜色',
    `season` VARCHAR(50) DEFAULT NULL COMMENT '适合季节',
    `brand` VARCHAR(50) DEFAULT NULL COMMENT '品牌',
    `price` DECIMAL(10,2) DEFAULT NULL COMMENT '价格',
    `tags` VARCHAR(255) DEFAULT NULL COMMENT '标签（JSON格式）',
    `description` TEXT DEFAULT NULL COMMENT '描述',
    `ai_recognition` TEXT DEFAULT NULL COMMENT 'AI识别结果（JSON格式）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='衣物表';

-- =====================================================
-- 穿搭方案表
-- =====================================================
DROP TABLE IF EXISTS `outfit`;
CREATE TABLE `outfit` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '穿搭方案ID',
    `user_id` BIGINT NOT NULL COMMENT '所属用户ID',
    `name` VARCHAR(100) NOT NULL COMMENT '穿搭方案名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '穿搭描述',
    `occasion` VARCHAR(50) DEFAULT NULL COMMENT '适用场合',
    `style` VARCHAR(50) DEFAULT NULL COMMENT '风格',
    `items` TEXT COMMENT '穿搭方案（衣物ID列表，JSON格式）',
    `reason` TEXT DEFAULT NULL COMMENT 'AI推荐理由',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='穿搭方案表';

-- =====================================================
-- 插入测试数据
-- =====================================================

-- 插入测试用户（密码：123456，MDY加密后：e10adc3949ba59abbe56e057f20f883e）
INSERT INTO `user` (`username`, `password`, `nickname`, `phone`) VALUES
('test', 'e10adc3949ba59abbe56e057f20f883e', '测试用户', '13800138000'),
('admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', '13800138001');

-- 插入测试衣物数据
INSERT INTO `clothing` (`user_id`, `name`, `type`, `color`, `season`, `brand`) VALUES
(1, '白色T恤', '上衣', '白色', '春夏', 'Uniqlo'),
(1, '蓝色牛仔裤', '裤子', '蓝色', '四季', 'Levis'),
(1, '黑色运动鞋', '鞋子', '黑色', '四季', 'Nike'),
(1, '灰色卫衣', '上衣', '灰色', '秋冬', 'Uniqlo'),
(1, '卡其色休闲裤', '裤子', '卡其色', '四季', 'Uniqlo'),
(1, '白色帆布鞋', '鞋子', '白色', '春夏', 'Converse');

-- =====================================================
-- 查询验证
-- =====================================================
-- SELECT * FROM user;
-- SELECT * FROM clothing;
-- SELECT * FROM outfit;
