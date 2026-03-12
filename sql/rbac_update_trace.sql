-- Add merchant_id to trace table
ALTER TABLE `trace` ADD COLUMN `merchant_id` bigint(20) DEFAULT NULL COMMENT '关联商户ID';
