#
# XXL-JOB-TENANT 租户管理表
# Copyright (c) 2015-present, xuxueli.
#

use `xxl_job`;

SET NAMES utf8mb4;

## —————————————————————— 租户表 ——————————————————

CREATE TABLE `xxl_job_tenant`
(
    `id`           int(11)     NOT NULL AUTO_INCREMENT,
    `tenant_code`  varchar(64) NOT NULL COMMENT '租户编码',
    `tenant_name`  varchar(128) NOT NULL COMMENT '租户名称',
    `description`  varchar(256) COMMENT '租户描述',
    `status`       tinyint(4)  NOT NULL DEFAULT '1' COMMENT '状态：0-禁用、1-启用',
    `contact_name` varchar(64) COMMENT '联系人',
    `contact_phone` varchar(32) COMMENT '联系电话',
    `contact_email` varchar(128) COMMENT '联系邮箱',
    `create_time`  datetime     DEFAULT NULL,
    `update_time`  datetime     DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `i_tenant_code` (`tenant_code`) USING BTREE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4;

## —————————————————————— 默认数据 ——————————————————

INSERT INTO `xxl_job_tenant`(`id`, `tenant_code`, `tenant_name`, `description`, `status`, `contact_name`, `contact_phone`, `contact_email`, `create_time`, `update_time`)
VALUES (1, 'default', '默认租户', '系统默认租户', 1, '系统管理员', '13800138000', 'admin@example.com', NOW(), NOW());
