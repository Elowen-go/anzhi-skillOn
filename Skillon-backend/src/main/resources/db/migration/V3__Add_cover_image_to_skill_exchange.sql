-- 为技能交换表添加封面图片字段
ALTER TABLE `skill_exchange` ADD COLUMN `cover_image` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '封面图片URL' AFTER `apply_count`;
