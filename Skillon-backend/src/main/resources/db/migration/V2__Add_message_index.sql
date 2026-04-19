-- ===========================================
-- 数据库迁移脚本：为消息表添加索引
-- 功能：提高按接收者和状态查询消息的效率
-- ===========================================

-- 为message表的receiver_id和status添加复合索引，加速"查询未读消息"场景
ALTER TABLE message ADD INDEX idx_receiver_status (receiver_id, status);
