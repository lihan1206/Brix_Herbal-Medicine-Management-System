-- Add merchant_id to medicine table
ALTER TABLE `medicine` ADD COLUMN `merchant_id` bigint(20) DEFAULT NULL COMMENT '关联商户ID';

-- Create Auditor user
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `role`) 
VALUES ('auditor', '$2a$10$K0cOAjhDgVK4vBjxS9ADNuLu3JxtT61kI9823/bG50Wv/1ZzeXCDG', '系统审核员', 'AUDITOR');

-- Create Normal user
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `role`) 
VALUES ('user', '$2a$10$K0cOAjhDgVK4vBjxS9ADNuLu3JxtT61kI9823/bG50Wv/1ZzeXCDG', '普通用户', 'USER');
