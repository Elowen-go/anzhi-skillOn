-- ===============================================
-- Skillon 数据库初始化脚本
-- 版本: 1.0
-- 描述: 包含所有表结构和初始数据
-- ===============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS skillon CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE skillon;

-- ===============================================
-- 用户表
-- 描述: 存储系统用户信息
-- ===============================================
CREATE TABLE IF NOT EXISTS user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码（加密存储）',
    email VARCHAR(100) UNIQUE COMMENT '邮箱',
    phone VARCHAR(20) UNIQUE COMMENT '手机号',
    avatar VARCHAR(255) COMMENT '头像',
    nickname VARCHAR(50) COMMENT '昵称',
    bio VARCHAR(500) COMMENT '个人简介',
    city VARCHAR(50) COMMENT '所在城市',
    role INT NOT NULL DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员，2-商家',
    status INT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    credit_score INT NOT NULL DEFAULT 0 COMMENT '信用分数',
    exchange_count INT NOT NULL DEFAULT 0 COMMENT '技能交换次数',
    rating DECIMAL(3,2) NOT NULL DEFAULT 0 COMMENT '评分',
    is_deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '用户表';


-- ===============================================
-- 商家表
-- 描述: 存储商家信息
-- ===============================================
CREATE TABLE IF NOT EXISTS merchant (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商家ID',
    user_id BIGINT NOT NULL COMMENT '关联的用户ID',
    merchant_name VARCHAR(100) NOT NULL COMMENT '商家名称',
    contact_name VARCHAR(50) NOT NULL COMMENT '联系人姓名',
    contact_phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    contact_email VARCHAR(100) NOT NULL COMMENT '联系邮箱',
    business_license VARCHAR(255) NOT NULL COMMENT '营业执照',
    description VARCHAR(1000) COMMENT '商家描述',
    status INT NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝',
    is_deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id)
) COMMENT '商家表';


-- ===============================================
-- 分类表
-- 描述: 存储技能和服务的分类信息
-- ===============================================
CREATE TABLE IF NOT EXISTS category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
    level INT NOT NULL DEFAULT 1 COMMENT '分类级别',
    sort INT NOT NULL DEFAULT 0 COMMENT '排序顺序',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) COMMENT '分类表';


-- ===============================================
-- 技能交换表
-- 描述: 存储技能交换信息
-- ===============================================
CREATE TABLE IF NOT EXISTS skill_exchange (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '技能交换ID',
    user_id BIGINT NOT NULL COMMENT '发布用户ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    i_can VARCHAR(255) NOT NULL COMMENT '我能提供的技能',
    i_want VARCHAR(255) NOT NULL COMMENT '我想要的技能',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    tags VARCHAR(255) COMMENT '标签',
    city VARCHAR(50) NOT NULL COMMENT '城市',
    description VARCHAR(1000) COMMENT '描述',
    learn_type INT NOT NULL DEFAULT 0 COMMENT '学习方式：0-线上，1-线下',
    status INT NOT NULL DEFAULT 1 COMMENT '状态：0-已关闭，1-进行中',
    view_count INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
    apply_count INT NOT NULL DEFAULT 0 COMMENT '申请次数',
    is_deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (category_id) REFERENCES category(id)
) COMMENT '技能交换表';


-- ===============================================
-- 技能交换申请表
-- 描述: 存储技能交换申请信息
-- ===============================================
CREATE TABLE IF NOT EXISTS skill_exchange_apply (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申请ID',
    skill_exchange_id BIGINT NOT NULL COMMENT '技能交换ID',
    applicant_id BIGINT NOT NULL COMMENT '申请人ID',
    status INT NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (skill_exchange_id) REFERENCES skill_exchange(id),
    FOREIGN KEY (applicant_id) REFERENCES user(id)
) COMMENT '技能交换申请表';


-- ===============================================
-- 服务表
-- 描述: 存储商家提供的服务信息
-- ===============================================
CREATE TABLE IF NOT EXISTS service (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '服务ID',
    merchant_id BIGINT NOT NULL COMMENT '商家ID',
    title VARCHAR(100) NOT NULL COMMENT '服务标题',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    tags VARCHAR(255) COMMENT '标签',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    duration INT NOT NULL COMMENT '服务时长（小时）',
    description VARCHAR(1000) COMMENT '服务描述',
    cover_image VARCHAR(255) COMMENT '封面图片',
    detail_images VARCHAR(1000) COMMENT '详情图片（逗号分隔）',
    status INT NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已上架，2-已下架',
    view_count INT NOT NULL DEFAULT 0 COMMENT '浏览次数',
    order_count INT NOT NULL DEFAULT 0 COMMENT '订单次数',
    rating DECIMAL(3,2) NOT NULL DEFAULT 0 COMMENT '评分',
    is_deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (merchant_id) REFERENCES merchant(id),
    FOREIGN KEY (category_id) REFERENCES category(id)
) COMMENT '服务表';


-- ===============================================
-- 订单表
-- 描述: 存储服务订单信息
-- ===============================================
CREATE TABLE IF NOT EXISTS `order` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) UNIQUE NOT NULL COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    merchant_id BIGINT NOT NULL COMMENT '商家ID',
    service_id BIGINT NOT NULL COMMENT '服务ID',
    price DECIMAL(10,2) NOT NULL COMMENT '订单价格',
    status INT NOT NULL DEFAULT 0 COMMENT '状态：0-待支付，1-已支付，2-已完成，3-已取消，4-退款中，5-已退款',
    payment_method INT COMMENT '支付方式：1-微信，2-支付宝',
    payment_time DATETIME COMMENT '支付时间',
    service_time DATETIME COMMENT '服务时间',
    service_method INT COMMENT '服务方式：1-线上，2-线下',
    service_address VARCHAR(255) COMMENT '服务地址（线下服务时使用）',
    remark VARCHAR(500) COMMENT '备注',
    refund_reason VARCHAR(500) COMMENT '退款原因',
    is_deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (merchant_id) REFERENCES merchant(id),
    FOREIGN KEY (service_id) REFERENCES service(id)
) COMMENT '订单表';


-- ===============================================
-- 评价表
-- 描述: 存储服务评价信息
-- ===============================================
CREATE TABLE IF NOT EXISTS evaluation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评价ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    service_id BIGINT NOT NULL COMMENT '服务ID',
    rating INT NOT NULL COMMENT '评分（1-5星）',
    content VARCHAR(1000) COMMENT '评价内容',
    images VARCHAR(1000) COMMENT '评价图片（逗号分隔）',
    is_deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (order_id) REFERENCES `order`(id),
    FOREIGN KEY (service_id) REFERENCES service(id)
) COMMENT '评价表';


-- ===============================================
-- 消息表
-- 描述: 存储系统消息信息
-- ===============================================
CREATE TABLE IF NOT EXISTS message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    receiver_id BIGINT NOT NULL COMMENT '接收者ID',
    content VARCHAR(1000) NOT NULL COMMENT '消息内容',
    type INT NOT NULL COMMENT '消息类型：1-系统通知，2-订单消息，3-技能交换消息',
    status INT NOT NULL DEFAULT 0 COMMENT '状态：0-未读，1-已读',
    is_deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (sender_id) REFERENCES user(id),
    FOREIGN KEY (receiver_id) REFERENCES user(id)
) COMMENT '消息表';


-- ===============================================
-- 聊天会话表
-- 描述: 存储用户间的聊天会话信息
-- ===============================================
CREATE TABLE IF NOT EXISTS chat_conversation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '会话ID',
    user_id1 BIGINT NOT NULL COMMENT '用户1 ID',
    user_id2 BIGINT NOT NULL COMMENT '用户2 ID',
    status INT NOT NULL DEFAULT 1 COMMENT '状态：0-已关闭，1-活跃',
    is_deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id1) REFERENCES user(id),
    FOREIGN KEY (user_id2) REFERENCES user(id)
) COMMENT '聊天会话表';


-- ===============================================
-- 聊天消息表
-- 描述: 存储聊天消息信息
-- ===============================================
CREATE TABLE IF NOT EXISTS chat_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    conversation_id BIGINT NOT NULL COMMENT '会话ID',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    receiver_id BIGINT NOT NULL COMMENT '接收者ID',
    content VARCHAR(1000) NOT NULL COMMENT '消息内容',
    type INT NOT NULL COMMENT '消息类型：1-文本，2-图片，3-文件',
    status INT NOT NULL DEFAULT 0 COMMENT '状态：0-未读，1-已读',
    is_deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (conversation_id) REFERENCES chat_conversation(id),
    FOREIGN KEY (sender_id) REFERENCES user(id),
    FOREIGN KEY (receiver_id) REFERENCES user(id)
) COMMENT '聊天消息表';


-- ===============================================
-- 退款表
-- 描述: 存储订单退款信息
-- ===============================================
CREATE TABLE IF NOT EXISTS refund (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '退款ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    reason VARCHAR(500) NOT NULL COMMENT '退款原因',
    status INT NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝',
    processing_notes VARCHAR(1000) COMMENT '处理备注',
    is_deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (order_id) REFERENCES `order`(id),
    FOREIGN KEY (user_id) REFERENCES user(id)
) COMMENT '退款表';


-- ===============================================
-- 投诉表
-- 描述: 存储用户投诉信息
-- ===============================================
CREATE TABLE IF NOT EXISTS complaint (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '投诉ID',
    user_id BIGINT NOT NULL COMMENT '投诉人ID',
    target_user_id BIGINT NOT NULL COMMENT '被投诉人ID',
    order_id BIGINT COMMENT '关联订单ID（可选）',
    content VARCHAR(1000) NOT NULL COMMENT '投诉内容',
    evidence VARCHAR(1000) COMMENT '证据（图片或文件链接，逗号分隔）',
    status INT NOT NULL DEFAULT 0 COMMENT '状态：0-待处理，1-已处理，2-已驳回',
    processing_notes VARCHAR(1000) COMMENT '处理备注',
    is_deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (target_user_id) REFERENCES user(id),
    FOREIGN KEY (order_id) REFERENCES `order`(id)
) COMMENT '投诉表';


-- ===============================================
-- 收藏表
-- 描述: 存储用户收藏的服务信息
-- ===============================================
CREATE TABLE IF NOT EXISTS collection (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    service_id BIGINT NOT NULL COMMENT '服务ID',
    is_deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (service_id) REFERENCES service(id)
) COMMENT '收藏表';

-- ===============================================
-- 交易记录表
-- 描述: 存储支付和退款的交易信息
-- ===============================================
CREATE TABLE IF NOT EXISTS transaction (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '交易ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    transaction_type INT NOT NULL COMMENT '交易类型：1-支付，2-退款',
    amount DECIMAL(10,2) NOT NULL COMMENT '交易金额',
    payment_method INT NOT NULL COMMENT '支付方式：1-微信，2-支付宝',
    transaction_status INT NOT NULL COMMENT '交易状态：0-待处理，1-成功，2-失败',
    third_party_transaction_id VARCHAR(100) COMMENT '第三方交易号',
    is_deleted INT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (order_id) REFERENCES `order`(id),
    FOREIGN KEY (user_id) REFERENCES user(id)
) COMMENT '交易记录表';


-- ===============================================
-- 初始分类数据
-- 描述: 系统预设的技能和服务分类
-- ===============================================
INSERT INTO category (id, name, parent_id, level, sort) VALUES
(1, '艺术设计', 0, 1, 1),
(2, '音乐舞蹈', 0, 1, 2),
(3, '运动健身', 0, 1, 3),
(4, '教育培训', 0, 1, 4),
(5, '生活服务', 0, 1, 5),
(6, '技术技能', 0, 1, 6),
(7, '平面设计', 1, 2, 1),
(8, 'UI设计', 1, 2, 2),
(9, '室内设计', 1, 2, 3),
(10, '插画设计', 1, 2, 4),
(11, '声乐', 2, 2, 1),
(12, '器乐', 2, 2, 2),
(13, '舞蹈', 2, 2, 3),
(14, '瑜伽', 3, 2, 1),
(15, '健身', 3, 2, 2),
(16, '球类运动', 3, 2, 3),
(17, '游泳', 3, 2, 4),
(18, '语言培训', 4, 2, 1),
(19, '考试辅导', 4, 2, 2),
(20, '兴趣爱好', 4, 2, 3),
(21, '家政服务', 5, 2, 1),
(22, '烹饪', 5, 2, 2),
(23, '美容美发', 5, 2, 3),
(24, '编程开发', 6, 2, 1),
(25, '网络运维', 6, 2, 2),
(26, '数据分析', 6, 2, 3);

-- ===============================================
-- 初始用户数据
-- 描述: 系统预设的用户账号
-- 密码: 123456
-- ===============================================
INSERT INTO user (id, username, password, email, phone, nickname, role, status) VALUES
(1, 'admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', 'admin@skillon.com', '13800138000', '管理员', 1, 1),  -- 管理员账号
(2, 'merchant1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', 'merchant1@skillon.com', '13800138001', '商家1', 2, 1),  -- 商家账号
(3, 'user1', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', 'user1@skillon.com', '13800138002', '用户1', 0, 1);  -- 普通用户账号

-- ===============================================
-- 初始商家数据
-- 描述: 系统预设的商家信息
-- ===============================================
INSERT INTO merchant (id, user_id, merchant_name, contact_name, contact_phone, contact_email, business_license, description, status) VALUES
(1, 2, '艺术工作室', '张三', '13800138001', 'merchant1@skillon.com', 'license1.jpg', '专业的艺术设计工作室，提供平面设计、UI设计等服务', 1);  -- 已审核通过的商家

-- ===============================================
-- 初始服务数据
-- 描述: 系统预设的服务信息
-- ===============================================
INSERT INTO service (id, merchant_id, title, category_id, tags, price, duration, description, cover_image, status) VALUES
(1, 1, '平面设计服务', 7, '设计,平面', 200.00, 2, '专业的平面设计服务，包括海报、名片、宣传册等', 'cover1.jpg', 1),  -- 已上架的服务
(2, 1, 'UI设计服务', 8, '设计,UI', 500.00, 3, '专业的UI设计服务，包括APP界面、网站界面等', 'cover2.jpg', 1);  -- 已上架的服务

-- ===============================================
-- 初始订单数据
-- 描述: 系统预设的订单信息
-- ===============================================
INSERT INTO `order` (id, order_no, user_id, merchant_id, service_id, price, status, payment_method, payment_time, service_time, service_method, create_time) VALUES
(1, 'SK202401010001', 3, 1, 1, 200.00, 2, 1, '2024-01-01 10:00:00', '2024-01-02 14:00:00', 1, '2024-01-01 09:00:00'),  -- 已完成的订单
(2, 'SK202401010002', 3, 1, 2, 500.00, 1, 2, '2024-01-01 11:00:00', '2024-01-03 10:00:00', 2, '2024-01-01 10:30:00');  -- 已支付的订单

-- ===============================================
-- 初始评价数据
-- 描述: 系统预设的评价信息
-- ===============================================
INSERT INTO evaluation (id, order_id, user_id, service_id, rating, content, create_time) VALUES
(1, 1, 3, 1, 5, '服务非常好，设计师很专业', '2024-01-02 16:00:00');  -- 5星评价

-- ===============================================
-- 初始技能交换数据
-- 描述: 系统预设的技能交换信息
-- ===============================================
INSERT INTO skill_exchange (id, user_id, title, i_can, i_want, category_id, city, description, learn_type, status) VALUES
(1, 3, '交换英语学习', '我可以教你中文', '我想学习英语', 18, '北京', '希望找到一个英语母语者，互相学习语言', 0, 1),  -- 线上学习交换
(2, 3, '交换编程技能', '我可以教你Python', '我想学习Java', 24, '上海', '希望找到一个Java开发者，互相学习编程技能', 1, 1);  -- 线下学习交换