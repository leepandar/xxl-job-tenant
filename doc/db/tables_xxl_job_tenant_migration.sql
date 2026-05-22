###
# 租户功能数据库迁移脚本
###

use `xxl_job`;

-- 为 xxl_job_group 添加租户字段
ALTER TABLE `xxl_job_group` 
ADD COLUMN `tenant_id` int(11) NOT NULL DEFAULT '1' COMMENT '租户ID' AFTER `id`;

-- 为 xxl_job_info 添加租户字段
ALTER TABLE `xxl_job_info` 
ADD COLUMN `tenant_id` int(11) NOT NULL DEFAULT '1' COMMENT '租户ID' AFTER `id`;

-- 为 xxl_job_log 添加租户字段
ALTER TABLE `xxl_job_log` 
ADD COLUMN `tenant_id` int(11) NOT NULL DEFAULT '1' COMMENT '租户ID' AFTER `id`;

-- 为 xxl_job_logglue 添加租户字段
ALTER TABLE `xxl_job_logglue` 
ADD COLUMN `tenant_id` int(11) NOT NULL DEFAULT '1' COMMENT '租户ID' AFTER `id`;

-- 为 xxl_job_log_report 添加租户字段
ALTER TABLE `xxl_job_log_report` 
ADD COLUMN `tenant_id` int(11) NOT NULL DEFAULT '1' COMMENT '租户ID' AFTER `id`;

-- 为 xxl_job_user 添加租户字段
ALTER TABLE `xxl_job_user` 
ADD COLUMN `tenant_id` int(11) NOT NULL DEFAULT '1' COMMENT '租户ID' AFTER `id`;
