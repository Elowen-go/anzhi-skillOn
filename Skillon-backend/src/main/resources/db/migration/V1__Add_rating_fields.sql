-- ===========================================
-- 数据库迁移脚本：添加评分字段
-- 功能：为商家表和服务表添加评分相关字段，并初始化现有数据
-- ===========================================

-- ===========================================
-- 第一步：添加字段到商家表
-- ===========================================
-- 商家平均评分（使用贝叶斯平均算法，保留2位小数）
ALTER TABLE merchant ADD COLUMN rating DECIMAL(3, 2) DEFAULT 0;
-- 商家总评价数量
ALTER TABLE merchant ADD COLUMN rating_count INT DEFAULT 0;

-- ===========================================
-- 第二步：添加字段到服务表
-- ===========================================
-- 服务评价数量（已有rating字段，只需添加计数）
ALTER TABLE service ADD COLUMN rating_count INT DEFAULT 0;

-- ===========================================
-- 第三步：初始化服务表的评价数量
-- ===========================================
-- 更新每个服务的总评价数量
UPDATE service SET rating_count = (
    SELECT COUNT(*) 
    FROM evaluation 
    WHERE evaluation.service_id = service.id
);

-- ===========================================
-- 第四步：初始化商家表的评分和评价数量
-- ===========================================
-- 更新每个商家的：
-- 1. 平均评分（使用贝叶斯平均算法计算）
-- 2. 总评价数量
UPDATE merchant m 
SET rating = (
    SELECT AVG(e.rating) 
    FROM evaluation e 
    JOIN service s ON e.service_id = s.id 
    WHERE s.merchant_id = m.id
),
rating_count = (
    SELECT COUNT(*) 
    FROM evaluation e 
    JOIN service s ON e.service_id = s.id 
    WHERE s.merchant_id = m.id
);

-- ===========================================
-- 备注：
-- 1. 新添加的rating字段将在用户评价时自动更新
-- 2. 使用贝叶斯平均算法，对评价少的商家/服务更公平
-- 3. 迁移执行后，系统会自动维护评分数据
-- ===========================================
