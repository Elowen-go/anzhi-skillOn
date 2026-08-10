-- Existing database migration for the user order amount/coupon contract.
ALTER TABLE `order`
  ADD COLUMN `user_coupon_id` bigint NULL DEFAULT NULL COMMENT 'user coupon record id' AFTER `trade_no`,
  ADD COLUMN `original_price` decimal(10, 2) NULL DEFAULT NULL COMMENT 'original service price' AFTER `user_coupon_id`,
  ADD COLUMN `discount_amount` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT 'discount amount' AFTER `original_price`;
