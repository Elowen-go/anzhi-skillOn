-- Local SkillOn test data. Safe to rerun; only rows with seed usernames/titles are added.
-- Run with: mysql --default-character-set=utf8mb4 -h 127.0.0.1 -u root -p skillon < local_test_seed.sql
SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;
SET @seed_target_ok := DATABASE() = 'skillon';
SET @seed_password := (
    SELECT password
    FROM (
        SELECT password, COUNT(*) AS uses_count
        FROM user
        WHERE role = 0 AND status = 1 AND is_deleted = 0 AND username NOT LIKE 'seed\_%'
        GROUP BY password
        ORDER BY uses_count DESC, password
        LIMIT 1
    ) AS most_used_password
);
CREATE TEMPORARY TABLE seed_assertion (ok INT NOT NULL CHECK (ok = 1));
INSERT INTO seed_assertion VALUES (IF(@seed_target_ok AND @seed_password IS NOT NULL, 1, 0));

START TRANSACTION;

-- Normalize previously inserted rows without touching existing marketplace data.
UPDATE service s JOIN merchant m ON m.id = s.merchant_id JOIN user u ON u.id = m.user_id
SET s.title = REPLACE(s.title, '【测试数据】', '')
WHERE u.username IN ('seed_shop_01', 'seed_shop_02') AND s.title LIKE '【测试数据】%' AND @seed_target_ok;

UPDATE skill_exchange s JOIN user u ON u.id = s.user_id
SET s.title = REPLACE(s.title, '【测试数据】', '')
WHERE u.username REGEXP '^seed_user_0[1-8]$' AND s.title LIKE '【测试数据】%' AND @seed_target_ok;

UPDATE `order`
SET order_no = REPLACE(order_no, 'ORDERSKTEST-', 'ORDER'),
    service_address = REPLACE(service_address, '（测试预约地址）', ''),
    remark = REPLACE(REPLACE(remark, '；仅测试业务状态，无真实支付流水', ''), '测试订单：', '订单')
WHERE order_no LIKE 'ORDERSKTEST-20261024-%' AND @seed_target_ok;

UPDATE evaluation e JOIN `order` o ON o.id = e.order_id
SET e.content = REPLACE(e.content, '【测试数据】', '')
WHERE o.order_no LIKE 'ORDER20261024-%' AND @seed_target_ok;

UPDATE skill_exchange_evaluation e JOIN skill_exchange s ON s.id = e.skill_exchange_id
JOIN user u ON u.id = s.user_id
SET e.comment = REPLACE(e.comment, '【测试数据】', '')
WHERE u.username REGEXP '^seed_user_0[1-8]$' AND @seed_target_ok;

UPDATE message m JOIN user receiver ON receiver.id = m.receiver_id
SET m.content = REPLACE(REPLACE(REPLACE(m.content, '【测试数据】', ''), 'ORDERSKTEST-', 'ORDER'), '欢迎使用测试账号', '欢迎使用 SkillOn')
WHERE receiver.username REGEXP '^seed_user_0[1-8]$' AND @seed_target_ok;

UPDATE coupon
SET name = REPLACE(name, '【测试数据】', ''), code = REPLACE(code, 'SKTEST-', 'SKL-')
WHERE code IN ('SKTEST-DESIGN-10', 'SKTEST-CLASS-5', 'SKTEST-EXPIRED-5') AND @seed_target_ok;

INSERT INTO user (username, password, email, phone, nickname, bio, city, role, status, credit_score, rating)
SELECT u.username, @seed_password, u.email, u.phone, u.nickname, u.bio, u.city, u.role, 1, 0, 0
FROM (
    SELECT 'seed_user_01' username, 'seed_user_01@skillon.test' email, '13900001001' phone, '林小满' nickname, '喜欢分享设计与生活技能。' bio, '成都' city, 0 role UNION ALL
    SELECT 'seed_user_02', 'seed_user_02@skillon.test', '13900001002', '周予安', '正在学习编程和数据分析。', '成都', 0 UNION ALL
    SELECT 'seed_user_03', 'seed_user_03@skillon.test', '13900001003', '陈知夏', '周末练习瑜伽，也喜欢摄影。', '重庆', 0 UNION ALL
    SELECT 'seed_user_04', 'seed_user_04@skillon.test', '13900001004', '许清和', '可以交流英语与吉他。', '广州', 0 UNION ALL
    SELECT 'seed_user_05', 'seed_user_05@skillon.test', '13900001005', '唐可心', '热爱烘焙和插画。', '深圳', 0 UNION ALL
    SELECT 'seed_user_06', 'seed_user_06@skillon.test', '13900001006', '顾星河', '从事前端开发，乐于交流。', '杭州', 0 UNION ALL
    SELECT 'seed_user_07', 'seed_user_07@skillon.test', '13900001007', '宋以宁', '喜欢舞蹈、声乐和运动。', '成都', 0 UNION ALL
    SELECT 'seed_user_08', 'seed_user_08@skillon.test', '13900001008', '陆嘉树', '持续学习摄影与视频剪辑。', '上海', 0 UNION ALL
    SELECT 'seed_shop_01', 'seed_shop_01@skillon.test', '13900001009', '青禾设计工作室', '提供平面设计与品牌视觉服务。', '成都', 2 UNION ALL
    SELECT 'seed_shop_02', 'seed_shop_02@skillon.test', '13900001010', '拾光技能课堂', '专注语言、音乐与生活技能课程。', '成都', 2
) AS u
WHERE @seed_target_ok
  AND @seed_password IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM user existing WHERE existing.username = u.username);

INSERT INTO merchant (user_id, merchant_name, contact_name, contact_phone, contact_email, business_license, description, status, is_enabled, business_hours, address, rating, rating_count)
SELECT u.id, m.merchant_name, m.contact_name, u.phone, u.email, m.business_license, m.description, 1, 1, '周一至周日 09:00-21:00', m.address, 0, 0
FROM (
    SELECT 'seed_shop_01' username, '青禾设计工作室' merchant_name, '林老师' contact_name, 'SEED-LICENSE-QH-001' business_license, '提供品牌视觉、平面设计和作品集辅导。' description, '成都市锦江区春熙路' address UNION ALL
    SELECT 'seed_shop_02', '拾光技能课堂', '周老师', 'SEED-LICENSE-SG-002', '提供语言、音乐及生活技能的一对一课程。', '成都市武侯区科华路'
) AS m
JOIN user u ON u.username = m.username
WHERE @seed_target_ok
  AND NOT EXISTS (SELECT 1 FROM merchant old WHERE old.user_id = u.id);

INSERT INTO service (merchant_id, title, category_id, tags, price, duration, description, status, view_count, rating, stock, is_limited, rating_count)
SELECT m.id, s.title, s.category_id, s.tags, s.price, s.duration, s.description, 1, s.views, 0, 50, 0, 0
FROM (
    SELECT 'seed_shop_01' shop, '品牌视觉入门咨询' title, 7 category_id, '品牌设计,平面设计' tags, 129.00 price, 60 duration, '梳理品牌需求并提供视觉方向建议，适合个人项目与小型团队。' description, 86 views, 4.90 rating, 8 rating_count UNION ALL
    SELECT 'seed_shop_01', 'UI作品集点评', 8, 'UI设计,作品集', 99.00, 45, '针对页面层级、交互说明和作品集表达给出可执行建议。', 64, 4.80, 6 UNION ALL
    SELECT 'seed_shop_01', '海报排版指导', 7, '海报,排版', 79.00, 45, '结合实际需求讲解信息层级、字体搭配和版式调整。', 52, 4.70, 5 UNION ALL
    SELECT 'seed_shop_01', '插画基础辅导', 10, '插画,绘画', 119.00, 60, '从构图、配色到线稿练习，按学习者基础安排内容。', 43, 4.90, 4 UNION ALL
    SELECT 'seed_shop_01', '个人作品集规划', 8, '作品集,求职', 159.00, 75, '帮助明确作品集结构、案例取舍和项目讲述方式。', 39, 5.00, 3 UNION ALL
    SELECT 'seed_shop_01', '小店菜单视觉优化', 7, '菜单,视觉设计', 199.00, 90, '围绕菜单信息、阅读动线和基础视觉规范提供建议。', 35, 4.80, 3 UNION ALL
    SELECT 'seed_shop_02', '英语口语练习课', 18, '英语,口语', 89.00, 45, '围绕日常主题进行口语练习并提供发音和表达反馈。', 91, 4.90, 10 UNION ALL
    SELECT 'seed_shop_02', '吉他和弦入门', 12, '吉他,音乐', 109.00, 60, '认识常用和弦、练习转换，并完成一段简单伴奏。', 75, 4.80, 8 UNION ALL
    SELECT 'seed_shop_02', '声乐发声基础', 11, '声乐,发声', 129.00, 60, '讲解呼吸与基础发声练习，适合零基础体验。', 62, 4.70, 7 UNION ALL
    SELECT 'seed_shop_02', '瑜伽基础体验课', 14, '瑜伽,拉伸', 69.00, 45, '进行基础体式与舒缓拉伸，开始前确认身体状况。', 58, 4.90, 9 UNION ALL
    SELECT 'seed_shop_02', '家庭烘焙答疑', 22, '烘焙,蛋糕', 59.00, 30, '针对配方、烤箱温度和常见失败原因提供在线答疑。', 47, 4.80, 6 UNION ALL
    SELECT 'seed_shop_02', '手机摄影构图课', 20, '摄影,构图', 79.00, 45, '通过实际场景练习主体选择、构图和自然光运用。', 42, 4.70, 5 UNION ALL
    SELECT 'seed_shop_02', 'Excel数据整理', 26, 'Excel,数据分析', 139.00, 60, '练习表格清洗、常用函数和结果呈现。', 37, 4.90, 4 UNION ALL
    SELECT 'seed_shop_02', '基础视频剪辑', 20, '剪辑,短视频', 119.00, 60, '讲解素材整理、节奏剪辑、字幕与导出设置。', 33, 4.80, 4 UNION ALL
    SELECT 'seed_shop_01', '网页配色与排版建议', 8, '网页设计,配色', 89.00, 45, '结合页面截图优化色彩、间距和文字层级。', 28, 4.90, 3
) AS s
JOIN user shop_user ON shop_user.username = s.shop
JOIN merchant m ON m.user_id = shop_user.id
WHERE @seed_target_ok
  AND NOT EXISTS (SELECT 1 FROM service old WHERE old.title = s.title);

INSERT INTO skill_exchange (user_id, title, i_can, i_want, category_id, tags, city, description, learn_type, status, view_count, completed_time, initiator_completed, applicant_completed, initiator_evaluated, applicant_evaluated, evaluation_status)
SELECT u.id, s.title, s.i_can, s.i_want, s.category_id, s.tags, u.city, s.description, s.learn_type,
       CASE s.title
           WHEN '用平面设计交换英语口语' THEN 3
           WHEN '瑜伽练习交换摄影技巧' THEN 4
           WHEN '数据分析交换UI设计' THEN 2
           WHEN '品牌设计交换基础编程' THEN 3
           ELSE 1 END, s.views,
       IF(s.title IN ('用平面设计交换英语口语', '瑜伽练习交换摄影技巧', '品牌设计交换基础编程'), DATE_SUB(NOW(), INTERVAL 1 DAY), NULL),
       s.title IN ('用平面设计交换英语口语', '瑜伽练习交换摄影技巧', '品牌设计交换基础编程'),
       s.title IN ('用平面设计交换英语口语', '瑜伽练习交换摄影技巧', '品牌设计交换基础编程'),
       s.title = '瑜伽练习交换摄影技巧',
       s.title IN ('用平面设计交换英语口语', '瑜伽练习交换摄影技巧'),
       s.title = '瑜伽练习交换摄影技巧'
FROM (
    SELECT 'seed_user_01' username, '用平面设计交换英语口语' title, '海报排版与基础品牌视觉' i_can, '日常英语口语练习' i_want, 7 category_id, '设计,英语' tags, '我可以分享设计思路并一起完成练习，希望找到固定交流伙伴。' description, 0 learn_type, 73 views UNION ALL
    SELECT 'seed_user_02', '前端入门交换吉他教学', 'HTML、CSS和基础JavaScript', '吉他基础和弦', 24, '编程,音乐', '可从页面结构和简单交互开始交流，每周安排一次线上练习。', 1, 61 UNION ALL
    SELECT 'seed_user_03', '瑜伽练习交换摄影技巧', '基础瑜伽与拉伸动作', '手机摄影构图', 14, '瑜伽,摄影', '适合初学者互相练习，具体动作会根据身体情况调整。', 0, 54 UNION ALL
    SELECT 'seed_user_04', '英语交流交换声乐练习', '英语会话与发音纠正', '基础声乐与呼吸练习', 18, '英语,声乐', '通过主题对话和短练习互相反馈，时间可协商。', 0, 49 UNION ALL
    SELECT 'seed_user_05', '烘焙交流交换插画入门', '家庭烘焙与蛋糕装饰', '数字插画基础', 22, '烘焙,插画', '可以分享配方和失败经验，希望学习人物与食物插画。', 1, 45 UNION ALL
    SELECT 'seed_user_06', '数据分析交换UI设计', 'Excel整理与基础数据分析', 'UI布局与原型设计', 26, '数据,UI', '我能带着真实的小数据集练习，也希望学习界面设计。', 0, 41 UNION ALL
    SELECT 'seed_user_07', '舞蹈练习交换英语会话', '街舞基础动作与节奏练习', '英语日常对话', 13, '舞蹈,英语', '节奏和口语都可以从入门内容开始，支持线上交流。', 0, 38 UNION ALL
    SELECT 'seed_user_08', '摄影构图交换视频剪辑', '手机摄影与自然光构图', '短视频剪辑流程', 20, '摄影,剪辑', '可以一起完成一组拍摄练习，再交流素材剪辑。', 1, 35 UNION ALL
    SELECT 'seed_user_01', '海报设计交换数据整理', '活动海报和基础排版', 'Excel表格清理', 7, '平面设计,Excel', '用一次设计指导交换一次表格整理指导。', 0, 32 UNION ALL
    SELECT 'seed_user_02', 'Python基础交换日语入门', 'Python语法与小脚本入门', '日语五十音和基础会话', 24, 'Python,语言', '以实际小练习为主，双方共同设定每周目标。', 0, 29 UNION ALL
    SELECT 'seed_user_03', '插画练习交换瑜伽体验', '简单插画与配色建议', '瑜伽基础体式', 10, '插画,瑜伽', '帮助对方做一张练习插画，也学习安全的基础拉伸。', 1, 27 UNION ALL
    SELECT 'seed_user_04', '吉他弹唱交换网页布局', '民谣吉他弹唱入门', '网页布局和响应式基础', 12, '吉他,前端', '从入门歌曲和简单页面开始，按双方节奏学习。', 0, 25 UNION ALL
    SELECT 'seed_user_05', '烘焙入门交换英语阅读', '基础面包和蛋糕制作', '英文食谱阅读', 22, '烘焙,英语', '一起读懂常见食谱表达，再各自完成一道练习。', 0, 23 UNION ALL
    SELECT 'seed_user_06', 'UI设计交换健身计划', '移动端界面布局与配色', '科学训练动作基础', 8, 'UI,健身', '交流一份简单的应用页面方案与初级训练安排。', 0, 21 UNION ALL
    SELECT 'seed_user_07', '声乐练习交换舞蹈基础', '基础发声与音准练习', '舞蹈节拍与基础动作', 11, '声乐,舞蹈', '适合零基础，不涉及高强度训练。', 1, 19 UNION ALL
    SELECT 'seed_user_08', '摄影后期交换平面排版', '手机照片基础调色', '海报版式和字体搭配', 20, '摄影,设计', '用一组照片和一张海报完成互相点评。', 0, 18 UNION ALL
    SELECT 'seed_user_01', '品牌设计交换基础编程', '品牌标志与色彩搭配建议', '编程思维和网页基础', 7, '品牌,编程', '从一个小项目练习沟通、拆解需求和迭代。', 1, 16 UNION ALL
    SELECT 'seed_user_02', '数据可视化交换英语口语', '基础图表与数据表达', '职场英语对话', 26, '数据,英语', '希望围绕真实场景练习，用图表讲清楚一个结论。', 0, 14 UNION ALL
    SELECT 'seed_user_03', '拉伸训练交换插画点评', '办公室拉伸和基础瑜伽', '插画构图点评', 14, '瑜伽,插画', '活动强度较低，可根据个人情况调整或暂停。', 0, 12 UNION ALL
    SELECT 'seed_user_04', '英语口语交换吉他练习', '英语对话和语音反馈', '吉他节奏型练习', 18, '英语,吉他', '双方轮流带练，安排可以提前协商。', 0, 10
) AS s
JOIN user u ON u.username = s.username
WHERE @seed_target_ok
  AND NOT EXISTS (SELECT 1 FROM skill_exchange old WHERE old.title = s.title);

INSERT INTO skill_exchange_apply (skill_exchange_id, applicant_id, status, apply_description)
SELECT se.id, applicant.id, a.status, a.apply_description
FROM (
    SELECT '用平面设计交换英语口语' title, 'seed_user_04' applicant, 1 status, '我可以带练英语口语，希望学习平面设计。' apply_description UNION ALL
    SELECT '用平面设计交换英语口语', 'seed_user_02', 2, '技能方向暂不匹配，本次未通过申请。' UNION ALL
    SELECT '前端入门交换吉他教学', 'seed_user_04', 0, '我会一些吉他基础，希望一起练习和弦转换。' UNION ALL
    SELECT '瑜伽练习交换摄影技巧', 'seed_user_08', 1, '我可以分享手机摄影经验，想学习舒缓瑜伽。' UNION ALL
    SELECT '英语交流交换声乐练习', 'seed_user_07', 3, '当前时间安排不合适，已撤回申请。' UNION ALL
    SELECT '烘焙交流交换插画入门', 'seed_user_01', 0, '我想学习插画，也愿意分享海报排版经验。' UNION ALL
    SELECT '数据分析交换UI设计', 'seed_user_01', 1, '可以用实际表格练习数据整理并交换UI点评。' UNION ALL
    SELECT '摄影构图交换视频剪辑', 'seed_user_06', 0, '我正在学习视频剪辑，希望和你完成一个小练习。' UNION ALL
    SELECT '海报设计交换数据整理', 'seed_user_02', 0, '我可以分享表格整理方法，希望练习海报排版。' UNION ALL
    SELECT '海报设计交换数据整理', 'seed_user_06', 0, '愿意一起交流设计和数据整理技巧。' UNION ALL
    SELECT '品牌设计交换基础编程', 'seed_user_06', 1, '我会前端编程，可以带练一个小页面。'
) AS a
JOIN skill_exchange se ON se.title = a.title
JOIN user applicant ON applicant.username = a.applicant
WHERE @seed_target_ok
  AND NOT EXISTS (SELECT 1 FROM skill_exchange_apply old WHERE old.skill_exchange_id = se.id AND old.applicant_id = applicant.id);

INSERT INTO `order` (order_no, user_id, merchant_id, service_id, price, original_price, discount_amount, status, payment_method, payment_time, service_time, apply_complete_time, is_evaluated, service_method, service_address, remark, contact_name, contact_phone, create_time)
SELECT CONCAT('ORDER', o.order_no), buyer.id, m.id, s.id, s.price, s.price, 0.00, o.status,
       IF(o.status IN (0, 9), NULL, 1),
       CASE WHEN o.status IN (0, 9) THEN NULL WHEN o.status >= 4 THEN DATE_SUB(NOW(), INTERVAL 2 DAY) ELSE DATE_SUB(NOW(), INTERVAL 10 MINUTE) END,
       IF(o.status >= 4 AND o.status <> 9, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 2 DAY)),
       IF(o.status IN (5, 6), DATE_SUB(NOW(), INTERVAL 12 HOUR), NULL),
       IF(o.status = 6 AND o.reviewed = 1, 1, 0), 1,
       '成都市锦江区', o.remark, buyer.nickname, buyer.phone,
       IF(o.status >= 4 AND o.status <> 9, DATE_SUB(NOW(), INTERVAL 3 DAY), NOW())
FROM (
    SELECT '20261024-01' order_no, 'seed_user_01' buyer, '品牌视觉入门咨询' service_title, 0 status, 0 reviewed, '订单待支付' remark UNION ALL
    SELECT '20261024-02', 'seed_user_02', '英语口语练习课', 1, 0, '订单已支付，等待商家接单' UNION ALL
    SELECT '20261024-03', 'seed_user_03', '吉他和弦入门', 2, 0, '订单等待商家接单' UNION ALL
    SELECT '20261024-04', 'seed_user_04', 'UI作品集点评', 3, 0, '商家已接单，等待开始服务' UNION ALL
    SELECT '20261024-05', 'seed_user_05', '瑜伽基础体验课', 4, 0, '服务进行中' UNION ALL
    SELECT '20261024-06', 'seed_user_06', '家庭烘焙答疑', 5, 0, '等待确认完成' UNION ALL
    SELECT '20261024-07', 'seed_user_07', '声乐发声基础', 6, 1, '订单已完成' UNION ALL
    SELECT '20261024-08', 'seed_user_08', '海报排版指导', 6, 1, '订单已完成' UNION ALL
    SELECT '20261024-09', 'seed_user_01', '手机摄影构图课', 9, 0, '订单已取消' UNION ALL
    SELECT '20261024-10', 'seed_user_02', 'Excel数据整理', 6, 1, '订单已完成' UNION ALL
    SELECT '20261024-11', 'seed_user_03', '基础视频剪辑', 1, 0, '订单已支付' UNION ALL
    SELECT '20261024-12', 'seed_user_04', '个人作品集规划', 6, 1, '订单已完成' UNION ALL
    SELECT '20261024-13', 'seed_user_01', '英语口语练习课', 2, 0, '订单等待商家接单' UNION ALL
    SELECT '20261024-14', 'seed_user_01', 'UI作品集点评', 3, 0, '等待开始服务' UNION ALL
    SELECT '20261024-15', 'seed_user_01', '瑜伽基础体验课', 4, 0, '服务进行中' UNION ALL
    SELECT '20261024-16', 'seed_user_01', '家庭烘焙答疑', 5, 0, '等待确认完成' UNION ALL
    SELECT '20261024-17', 'seed_user_01', '插画基础辅导', 6, 0, '订单已完成，待评价' UNION ALL
    SELECT '20261024-18', 'seed_user_01', '小店菜单视觉优化', 6, 1, '订单已完成'
) AS o
JOIN user buyer ON buyer.username = o.buyer
JOIN service s ON s.title = o.service_title
JOIN merchant m ON m.id = s.merchant_id
WHERE @seed_target_ok
  AND NOT EXISTS (SELECT 1 FROM `order` old WHERE old.order_no = CONCAT('ORDER', o.order_no));

INSERT INTO evaluation (order_id, user_id, service_id, rating, content)
SELECT o.id, o.user_id, o.service_id, r.rating, r.content
FROM (
    SELECT '20261024-07' order_no, 5 rating, '讲解清楚，练习安排适合初学者。' content UNION ALL
    SELECT '20261024-08', 5, '排版建议很实用，修改后页面清晰多了。' UNION ALL
    SELECT '20261024-10', 4, '函数和表格整理的讲解比较细致。' UNION ALL
    SELECT '20261024-12', 5, '作品集结构建议明确，沟通体验很好。' UNION ALL
    SELECT '20261024-18', 5, '菜单信息整理得很清楚，沟通反馈及时。'
) AS r
JOIN `order` o ON o.order_no = CONCAT('ORDER', r.order_no)
WHERE @seed_target_ok
  AND NOT EXISTS (SELECT 1 FROM evaluation old WHERE old.order_id = o.id);

INSERT INTO skill_exchange_evaluation (skill_exchange_id, evaluator_id, evaluatee_id, rating, comment)
SELECT se.id, evaluator.id, evaluatee.id, 5, '沟通顺畅，按约定完成了技能交流。'
FROM (
    SELECT '用平面设计交换英语口语' title, 'seed_user_04' evaluator, 'seed_user_01' evaluatee UNION ALL
    SELECT '瑜伽练习交换摄影技巧', 'seed_user_08', 'seed_user_03' UNION ALL
    SELECT '瑜伽练习交换摄影技巧', 'seed_user_03', 'seed_user_08'
) AS r
JOIN skill_exchange se ON se.title = r.title
JOIN user evaluator ON evaluator.username = r.evaluator
JOIN user evaluatee ON evaluatee.username = r.evaluatee
WHERE @seed_target_ok
  AND NOT EXISTS (SELECT 1 FROM skill_exchange_evaluation old WHERE old.skill_exchange_id = se.id AND old.evaluator_id = evaluator.id);

INSERT INTO collection (user_id, service_id)
SELECT u.id, s.id
FROM (
    SELECT 'seed_user_01' username, '英语口语练习课' title UNION ALL
    SELECT 'seed_user_01', '吉他和弦入门' UNION ALL
    SELECT 'seed_user_02', '品牌视觉入门咨询' UNION ALL
    SELECT 'seed_user_02', '瑜伽基础体验课' UNION ALL
    SELECT 'seed_user_03', '手机摄影构图课' UNION ALL
    SELECT 'seed_user_03', '家庭烘焙答疑' UNION ALL
    SELECT 'seed_user_04', '声乐发声基础' UNION ALL
    SELECT 'seed_user_04', 'UI作品集点评' UNION ALL
    SELECT 'seed_user_05', '插画基础辅导' UNION ALL
    SELECT 'seed_user_06', 'Excel数据整理' UNION ALL
    SELECT 'seed_user_07', '基础视频剪辑' UNION ALL
    SELECT 'seed_user_08', '个人作品集规划'
) AS r
JOIN user u ON u.username = r.username
JOIN service s ON s.title = r.title
WHERE @seed_target_ok
  AND NOT EXISTS (SELECT 1 FROM collection old WHERE old.user_id = u.id AND old.service_id = s.id);

INSERT INTO message (sender_id, receiver_id, content, type, status)
SELECT sender.id, receiver.id, n.content, n.type, n.status
FROM (
    SELECT 'seed_shop_01' sender, 'seed_user_01' receiver, '订单 ORDER20261024-01 已创建，请查看详情。' content, 2 type, 0 status UNION ALL
    SELECT 'seed_shop_02', 'seed_user_02', '订单 ORDER20261024-02 已支付，请查看详情。', 2, 1 UNION ALL
    SELECT 'seed_user_02', 'seed_user_01', '海报设计交换数据整理收到新申请，请查收。', 3, 0 UNION ALL
    SELECT 'seed_user_08', 'seed_user_03', '瑜伽练习交换摄影技巧已完成互评。', 3, 1 UNION ALL
    SELECT 'seed_shop_02', 'seed_user_07', '订单 ORDER20261024-07 已完成并评价。', 2, 0 UNION ALL
    SELECT 'seed_shop_01', 'seed_user_01', '欢迎使用 SkillOn，可在个人中心查看订单、申请和收藏。', 1, 0 UNION ALL
    SELECT 'seed_shop_02', 'seed_user_01', '订单 ORDER20261024-16 待确认完成。', 2, 0
) AS n
JOIN user sender ON sender.username = n.sender
JOIN user receiver ON receiver.username = n.receiver
WHERE @seed_target_ok
  AND NOT EXISTS (
      SELECT 1 FROM message old
      WHERE old.sender_id = sender.id AND old.receiver_id = receiver.id AND old.content = n.content
  );

INSERT INTO chat_conversation (user_id1, user_id2, status, is_deleted)
SELECT a.id, b.id, 1, 0
FROM (
    SELECT 'seed_user_01' first_user, 'seed_shop_01' second_user UNION ALL
    SELECT 'seed_user_02', 'seed_user_01' UNION ALL
    SELECT 'seed_user_03', 'seed_user_08' UNION ALL
    SELECT 'seed_user_04', 'seed_user_07' UNION ALL
    SELECT 'seed_user_05', 'seed_user_01' UNION ALL
    SELECT 'seed_user_06', 'seed_user_02'
) AS pair
JOIN user a ON a.username = pair.first_user
JOIN user b ON b.username = pair.second_user
WHERE @seed_target_ok
  AND NOT EXISTS (
      SELECT 1 FROM chat_conversation old
      WHERE old.is_deleted = 0 AND ((old.user_id1 = a.id AND old.user_id2 = b.id) OR (old.user_id1 = b.id AND old.user_id2 = a.id))
  );

INSERT INTO chat_message (conversation_id, sender_id, receiver_id, content, type, status, is_deleted)
SELECT c.id, sender.id, receiver.id, msg.content, 1, msg.status, 0
FROM (
    SELECT 'seed_user_01' first_user, 'seed_shop_01' second_user, 'seed_user_01' sender, 'seed_shop_01' receiver, '你好，我想咨询一下品牌视觉服务的预约安排。' content, 1 status UNION ALL
    SELECT 'seed_user_01', 'seed_shop_01', 'seed_shop_01', 'seed_user_01', '你好，可以先在订单中选择合适的服务时间。', 1 UNION ALL
    SELECT 'seed_user_02', 'seed_user_01', 'seed_user_02', 'seed_user_01', '我提交了技能交换申请，方便时请看一下。', 0 UNION ALL
    SELECT 'seed_user_02', 'seed_user_01', 'seed_user_01', 'seed_user_02', '收到，我看一下你的技能介绍。', 1 UNION ALL
    SELECT 'seed_user_03', 'seed_user_08', 'seed_user_08', 'seed_user_03', '我可以分享手机摄影构图练习。', 0 UNION ALL
    SELECT 'seed_user_04', 'seed_user_07', 'seed_user_04', 'seed_user_07', '这周末可以一起练习英语和声乐吗？', 0 UNION ALL
    SELECT 'seed_user_05', 'seed_user_01', 'seed_user_05', 'seed_user_01', '我最近在练习插画，也可以交流烘焙。', 1 UNION ALL
    SELECT 'seed_user_06', 'seed_user_02', 'seed_user_02', 'seed_user_06', '数据整理练习我准备了一份小表格。', 0
) AS msg
JOIN user a ON a.username = msg.first_user
JOIN user b ON b.username = msg.second_user
JOIN user sender ON sender.username = msg.sender
JOIN user receiver ON receiver.username = msg.receiver
JOIN chat_conversation c ON c.is_deleted = 0 AND ((c.user_id1 = a.id AND c.user_id2 = b.id) OR (c.user_id1 = b.id AND c.user_id2 = a.id))
WHERE @seed_target_ok
  AND NOT EXISTS (
      SELECT 1 FROM chat_message old
      WHERE old.conversation_id = c.id AND old.sender_id = sender.id AND old.receiver_id = receiver.id AND old.content = msg.content
  );

INSERT INTO coupon (merchant_id, name, code, type, value, min_order_amount, quantity, start_time, end_time, status)
SELECT m.id, c.name, c.code, 1, c.value, c.minimum, 1000,
       DATE_SUB(NOW(), INTERVAL 7 DAY),
       IF(c.expired, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 90 DAY)),
       IF(c.expired, 3, 2)
FROM (
    SELECT 'seed_shop_01' shop, '设计服务满99减10' name, 'SKL-DESIGN-10' code, 10 value, 99 minimum, 0 expired UNION ALL
    SELECT 'seed_shop_02', '技能课堂满59减5', 'SKL-CLASS-5', 5, 59, 0 UNION ALL
    SELECT 'seed_shop_02', '已过期体验券', 'SKL-EXPIRED-5', 5, 59, 1
) c
JOIN user shop ON shop.username = c.shop
JOIN merchant m ON m.user_id = shop.id
WHERE @seed_target_ok AND NOT EXISTS (SELECT 1 FROM coupon old WHERE old.code = c.code);

INSERT INTO user_coupon (user_id, coupon_id, status)
SELECT u.id, c.id, IF(c.status = 3, 2, 0)
FROM user u CROSS JOIN coupon c
WHERE u.username REGEXP '^seed_user_0[1-8]$'
  AND c.code IN ('SKL-DESIGN-10', 'SKL-CLASS-5', 'SKL-EXPIRED-5')
  AND @seed_target_ok
  AND NOT EXISTS (SELECT 1 FROM user_coupon old WHERE old.user_id = u.id AND old.coupon_id = c.id);

INSERT INTO merchant_balance (merchant_id, balance, frozen_amount)
SELECT m.id, 0, 0 FROM merchant m JOIN user u ON u.id = m.user_id
WHERE u.username IN ('seed_shop_01', 'seed_shop_02') AND @seed_target_ok
  AND NOT EXISTS (SELECT 1 FROM merchant_balance old WHERE old.merchant_id = m.id);

-- Recompute only seed-owned summaries from related records; no invented sales or ratings.
UPDATE service s JOIN merchant m ON m.id = s.merchant_id JOIN user u ON u.id = m.user_id
LEFT JOIN (SELECT service_id, COUNT(*) cnt FROM `order` WHERE is_deleted = 0 AND status BETWEEN 1 AND 8 GROUP BY service_id) o ON o.service_id = s.id
LEFT JOIN (SELECT service_id, COUNT(*) cnt, AVG(rating) rating FROM evaluation WHERE is_deleted = 0 GROUP BY service_id) e ON e.service_id = s.id
SET s.order_count = COALESCE(o.cnt, 0), s.rating_count = COALESCE(e.cnt, 0), s.rating = COALESCE(e.rating, 0)
WHERE u.username IN ('seed_shop_01', 'seed_shop_02') AND s.title IN (
    '品牌视觉入门咨询', 'UI作品集点评', '海报排版指导', '插画基础辅导', '个人作品集规划',
    '小店菜单视觉优化', '英语口语练习课', '吉他和弦入门', '声乐发声基础', '瑜伽基础体验课',
    '家庭烘焙答疑', '手机摄影构图课', 'Excel数据整理', '基础视频剪辑', '网页配色与排版建议'
) AND @seed_target_ok;

UPDATE merchant m JOIN user u ON u.id = m.user_id
LEFT JOIN (SELECT s.merchant_id, COUNT(*) cnt, AVG(e.rating) rating FROM evaluation e JOIN service s ON s.id = e.service_id WHERE e.is_deleted = 0 GROUP BY s.merchant_id) e ON e.merchant_id = m.id
SET m.rating_count = COALESCE(e.cnt, 0), m.rating = COALESCE(e.rating, 0)
WHERE u.username IN ('seed_shop_01', 'seed_shop_02') AND @seed_target_ok;

UPDATE skill_exchange s JOIN user u ON u.id = s.user_id
LEFT JOIN (SELECT skill_exchange_id, COUNT(*) cnt FROM skill_exchange_apply GROUP BY skill_exchange_id) a ON a.skill_exchange_id = s.id
SET s.apply_count = COALESCE(a.cnt, 0)
WHERE u.username REGEXP '^seed_user_0[1-8]$' AND s.title IN (
    '用平面设计交换英语口语', '前端入门交换吉他教学', '瑜伽练习交换摄影技巧', '英语交流交换声乐练习',
    '烘焙交流交换插画入门', '数据分析交换UI设计', '舞蹈练习交换英语会话', '摄影构图交换视频剪辑',
    '海报设计交换数据整理', 'Python基础交换日语入门', '插画练习交换瑜伽体验', '吉他弹唱交换网页布局',
    '烘焙入门交换英语阅读', 'UI设计交换健身计划', '声乐练习交换舞蹈基础', '摄影后期交换平面排版',
    '品牌设计交换基础编程', '数据可视化交换英语口语', '拉伸训练交换插画点评', '英语口语交换吉他练习'
) AND @seed_target_ok;

-- Fail before commit if core rows were skipped or any logical relation is inconsistent.
INSERT INTO seed_assertion VALUES (IF((SELECT COUNT(*) FROM user WHERE username REGEXP '^seed_(user_0[1-8]|shop_0[12])$') = 10, 1, 0));
INSERT INTO seed_assertion VALUES (IF((SELECT COUNT(*) FROM `order` WHERE order_no LIKE 'ORDER20261024-%') = 18, 1, 0));
INSERT INTO seed_assertion
SELECT IF(COUNT(*) = 0, 1, 0) FROM `order` o JOIN service s ON s.id = o.service_id
WHERE o.order_no LIKE 'ORDER20261024-%' AND (o.merchant_id <> s.merchant_id OR o.price <> o.original_price - o.discount_amount);
INSERT INTO seed_assertion
SELECT IF(COUNT(*) = 0, 1, 0) FROM evaluation e JOIN `order` o ON o.id = e.order_id
WHERE o.order_no LIKE 'ORDER20261024-%' AND (e.user_id <> o.user_id OR e.service_id <> o.service_id OR o.status <> 6 OR o.is_evaluated <> 1);
INSERT INTO seed_assertion
SELECT IF(COUNT(*) = 0, 1, 0) FROM skill_exchange_evaluation e JOIN skill_exchange s ON s.id = e.skill_exchange_id
WHERE s.title IN ('用平面设计交换英语口语', '瑜伽练习交换摄影技巧', '品牌设计交换基础编程') AND (s.status NOT IN (3, 4) OR e.evaluator_id = e.evaluatee_id
    OR NOT EXISTS (SELECT 1 FROM skill_exchange_apply a WHERE a.skill_exchange_id = s.id AND a.status = 1
        AND ((e.evaluator_id = s.user_id AND e.evaluatee_id = a.applicant_id) OR (e.evaluatee_id = s.user_id AND e.evaluator_id = a.applicant_id))));

COMMIT;
DROP TEMPORARY TABLE seed_assertion;

-- Read-back checks: row totals and UTF-8 sample text should be readable in the terminal.
SELECT 'seed users' AS dataset, COUNT(*) AS rows_added FROM user WHERE username LIKE 'seed\_%';
SELECT 'seed merchants' AS dataset, COUNT(*) AS rows_added FROM merchant m JOIN user u ON u.id = m.user_id WHERE u.username LIKE 'seed\_shop\_%';
SELECT 'seed services' AS dataset, COUNT(*) AS rows_added FROM service WHERE title IN (
    '品牌视觉入门咨询', 'UI作品集点评', '海报排版指导', '插画基础辅导', '个人作品集规划',
    '小店菜单视觉优化', '英语口语练习课', '吉他和弦入门', '声乐发声基础', '瑜伽基础体验课',
    '家庭烘焙答疑', '手机摄影构图课', 'Excel数据整理', '基础视频剪辑', '网页配色与排版建议'
);
SELECT 'seed skills' AS dataset, COUNT(*) AS rows_added FROM skill_exchange WHERE title IN (
    '用平面设计交换英语口语', '前端入门交换吉他教学', '瑜伽练习交换摄影技巧', '英语交流交换声乐练习',
    '烘焙交流交换插画入门', '数据分析交换UI设计', '舞蹈练习交换英语会话', '摄影构图交换视频剪辑',
    '海报设计交换数据整理', 'Python基础交换日语入门', '插画练习交换瑜伽体验', '吉他弹唱交换网页布局',
    '烘焙入门交换英语阅读', 'UI设计交换健身计划', '声乐练习交换舞蹈基础', '摄影后期交换平面排版',
    '品牌设计交换基础编程', '数据可视化交换英语口语', '拉伸训练交换插画点评', '英语口语交换吉他练习'
);
SELECT 'seed orders by status' AS dataset, status, COUNT(*) AS rows_added FROM `order` WHERE order_no LIKE 'ORDER20261024-%' GROUP BY status ORDER BY status;
SELECT username, nickname FROM user WHERE username LIKE 'seed\_%' ORDER BY username LIMIT 5;
