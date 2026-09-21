-- Run once against an existing Skillon database before restarting the backend.
ALTER TABLE `coupon`
  ADD COLUMN `image_url` varchar(500) NULL DEFAULT NULL COMMENT '优惠券图片相对路径或URL' AFTER `code`;
