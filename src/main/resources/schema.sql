-- ============================================================
-- 潮流衣橱 AI 客服系统 - 数据库建表脚本
-- 新建数据库时执行，所有表从零创建
-- ============================================================

DROP TABLE IF EXISTS `cs_message`;
DROP TABLE IF EXISTS `cs_order`;
DROP TABLE IF EXISTS `cs_session`;
DROP TABLE IF EXISTS `cs_product`;
DROP TABLE IF EXISTS `cs_user`;

CREATE TABLE `cs_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户 ID',
    `username`    VARCHAR(64)  NOT NULL                COMMENT '用户名',
    `password`    VARCHAR(128) NOT NULL                COMMENT '密码（SHA-256）',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

CREATE TABLE `cs_session` (
    `id`                 BIGINT      NOT NULL AUTO_INCREMENT COMMENT '会话 ID',
    `user_id`            BIGINT      NOT NULL                COMMENT '用户 ID',
    `user_name`          VARCHAR(64) NULL                    COMMENT '用户名',
    `merchant_id`        BIGINT      NOT NULL                COMMENT '商家 ID',
    `status`             TINYINT     NOT NULL DEFAULT 0      COMMENT '0=AI自动回复, 1=人工接管',
    `last_question_time` DATETIME    NULL                    COMMENT '最后提问时间',
    `create_time`        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time`        DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_user_id`     (`user_id`),
    INDEX `idx_merchant_id` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客服会话表';

CREATE TABLE `cs_message` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '消息 ID',
    `session_id`  BIGINT      NOT NULL                COMMENT '所属会话',
    `sender_type` VARCHAR(16) NOT NULL                COMMENT 'USER / AI / MERCHANT',
    `content`     TEXT        NOT NULL                COMMENT '消息内容',
    `intent_tag`  VARCHAR(32) NULL                    COMMENT 'LOGISTICS / GUIDE / CHITCHAT',
    `create_time` DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_session_id`  (`session_id`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='聊天消息表';

CREATE TABLE `cs_product` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT,
    `name`        VARCHAR(128)  NOT NULL,
    `category`    VARCHAR(32)   NOT NULL,
    `price`       DECIMAL(10,2) NOT NULL,
    `description` TEXT          NULL,
    `stock`       INT           NOT NULL DEFAULT 0,
    `create_time` DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    INDEX `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品表';

CREATE TABLE `cs_order` (
    `id`               BIGINT        NOT NULL AUTO_INCREMENT,
    `user_id`          BIGINT        NOT NULL,
    `user_name`        VARCHAR(64)   NULL     COMMENT '用户名',
    `merchant_id`      BIGINT        NOT NULL DEFAULT 2001,
    `order_no`         VARCHAR(32)   NOT NULL,
    `product_id`       BIGINT        NULL,
    `product_name`     VARCHAR(128)  NOT NULL,
    `price`            DECIMAL(10,2) NOT NULL,
    `quantity`         INT           NOT NULL DEFAULT 1,
    `status`           VARCHAR(16)   NOT NULL DEFAULT 'PENDING',
    `paid`             TINYINT       NOT NULL DEFAULT 0 COMMENT '0=未付款, 1=已付款',
    `pay_method`       VARCHAR(16)   NULL     COMMENT 'WECHAT/ALIPAY/NONE',
    `tracking_number`  VARCHAR(64)   NULL,
    `shipping_company` VARCHAR(32)   NULL,
    `create_time`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uk_order_no` (`order_no`),
    INDEX `idx_user_id`     (`user_id`),
    INDEX `idx_merchant_id` (`merchant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';
