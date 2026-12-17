ALTER TABLE `refund`
  ADD COLUMN `merchant_status` int NULL DEFAULT 0 COMMENT '商家反馈：0-待反馈，1-同意，2-有异议' AFTER `processing_notes`,
  ADD COLUMN `merchant_notes` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '商家反馈说明' AFTER `merchant_status`,
  ADD COLUMN `merchant_responded_at` datetime NULL DEFAULT NULL COMMENT '商家反馈时间' AFTER `merchant_notes`;

-- Existing refund applications remain reviewable by the merchant as pending.
UPDATE `refund` SET `merchant_status` = 0 WHERE `status` = 0 AND `merchant_status` IS NULL;
