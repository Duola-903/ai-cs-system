-- ============================================================
-- AI 多智能体电商客服系统 - 数据库 DDL
-- 适用于 MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS `ai_cs` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `ai_cs`;

-- -----------------------------------------------------------
-- 1. 聊天会话表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `cs_session`;
CREATE TABLE `cs_session` (
    `id`                 BIGINT       NOT NULL AUTO_INCREMENT COMMENT '会话 ID',
    `user_id`            BIGINT       NOT NULL                COMMENT '用户 ID',
    `merchant_id`        BIGINT       NOT NULL                COMMENT '商家 ID',
    `status`             TINYINT      NOT NULL DEFAULT 0      COMMENT '会话状态: 0-AI自动回复, 1-人工接管中',
    `last_question_time` DATETIME     NULL                    COMMENT '最后一次用户提问时间',
    `create_time`        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id`     (`user_id`),
    INDEX `idx_merchant_id` (`merchant_id`),
    INDEX `idx_status`      (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客服聊天会话表';

-- -----------------------------------------------------------
-- 2. 聊天消息明细表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `cs_message`;
CREATE TABLE `cs_message` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '消息 ID',
    `session_id`  BIGINT       NOT NULL                COMMENT '所属会话 ID',
    `sender_type` VARCHAR(16)  NOT NULL                COMMENT '发送者类型: USER / AI / MERCHANT',
    `content`     TEXT         NOT NULL                COMMENT '消息内容',
    `intent_tag`  VARCHAR(32)  NULL                    COMMENT '意图标签: LOGISTICS / GUIDE / CHITCHAT',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_session_id`  (`session_id`),
    INDEX `idx_sender_type` (`sender_type`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客服聊天消息明细表';

-- -----------------------------------------------------------
-- 3. 商品表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `cs_product`;
CREATE TABLE `cs_product` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '商品 ID',
    `name`        VARCHAR(128)  NOT NULL                COMMENT '商品名称',
    `category`    VARCHAR(32)   NOT NULL                COMMENT '商品分类',
    `price`       DECIMAL(10,2) NOT NULL                COMMENT '价格',
    `description` TEXT          NULL                    COMMENT '商品描述',
    `stock`       INT           NOT NULL DEFAULT 0      COMMENT '库存数量',
    `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

-- -----------------------------------------------------------
-- 4. 订单表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `cs_order`;
CREATE TABLE `cs_order` (
    `id`               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '订单 ID',
    `user_id`          BIGINT        NOT NULL                COMMENT '用户 ID',
    `user_name`        VARCHAR(64)   NULL                    COMMENT '用户名',
    `merchant_id`      BIGINT        NOT NULL                COMMENT '商家 ID',
    `order_no`         VARCHAR(32)   NOT NULL                COMMENT '订单编号',
    `product_id`       BIGINT        NULL                    COMMENT '商品 ID',
    `product_name`     VARCHAR(128)  NOT NULL                COMMENT '商品名称',
    `price`            DECIMAL(10,2) NOT NULL                COMMENT '单价',
    `quantity`         INT           NOT NULL DEFAULT 1      COMMENT '数量',
    `paid`             TINYINT       NOT NULL DEFAULT 0      COMMENT '是否已付款: 0-否, 1-是',
    `pay_method`       VARCHAR(16)   NULL                    COMMENT '支付方式: WECHAT/ALIPAY/NONE',
    `status`           VARCHAR(16)   NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/SHIPPED/DELIVERED/REFUNDING',
    `tracking_number`  VARCHAR(64)   NULL                    COMMENT '物流单号',
    `shipping_company` VARCHAR(32)   NULL                    COMMENT '快递公司',
    `create_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_order_no` (`order_no`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_merchant_id` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- -----------------------------------------------------------
-- 5. 用户表
-- -----------------------------------------------------------
DROP TABLE IF EXISTS `cs_user`;
CREATE TABLE `cs_user` (
    `id`               BIGINT        NOT NULL AUTO_INCREMENT COMMENT '用户 ID',
    `username`         VARCHAR(64)   NOT NULL                COMMENT '用户名',
    `password`         VARCHAR(128)  NOT NULL                COMMENT '密码（加密存储）',
    `create_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';
