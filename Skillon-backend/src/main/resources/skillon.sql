/*
 Navicat Premium Dump SQL

 Source Server         : mysql_1
 Source Server Type    : MySQL
 Source Server Version : 80040 (8.0.40)
 Source Host           : localhost:3306
 Source Schema         : skillon

 Target Server Type    : MySQL
 Target Server Version : 80040 (8.0.40)
 File Encoding         : 65001

 Date: 05/07/2026 13:46:12
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for ai_chat_message
-- ----------------------------
DROP TABLE IF EXISTS `ai_chat_message`;
CREATE TABLE `ai_chat_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `session_id` bigint NOT NULL COMMENT '会话ID',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色：user-用户，assistant-AI',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '消息内容',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '是否删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_session_id`(`session_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2072513885876334595 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI客服消息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of ai_chat_message
-- ----------------------------
INSERT INTO `ai_chat_message` VALUES (2048777116463521794, 2048777116463521793, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-04-27 22:51:44');
INSERT INTO `ai_chat_message` VALUES (2048777282566348802, 2048777116463521793, 'user', '如何发布技能？', 0, '2026-04-27 22:52:23');
INSERT INTO `ai_chat_message` VALUES (2048777290938179586, 2048777116463521793, 'assistant', '发布技能很简单，你可以在平台首页点击“发布技能”按钮，然后填写你擅长的技能名称、技能描述以及想交换的技能。如果描述不清楚，我可以帮你用AI生成更专业的介绍。需要我一步步指导吗？', 0, '2026-04-27 22:52:25');
INSERT INTO `ai_chat_message` VALUES (2048777362279096321, 2048777116463521793, 'user', '需要', 0, '2026-04-27 22:52:42');
INSERT INTO `ai_chat_message` VALUES (2048777372676775937, 2048777116463521793, 'assistant', '好的，请按以下步骤操作：\n\n第一步，登录你的Skillon账号，进入首页。\n\n第二步，点击页面上的“发布技能”按钮。\n\n第三步，在弹出页面中，先填写“我能提供什么技能”，比如编程、摄影等。\n\n第四步，再填写“我想学习什么技能”，比如英语、吉他等。\n\n第五步，在技能描述框里，简单写几句你的经验或水平。如果你不确定怎么写，可以告诉我，我让AI帮你生成专业描述。\n\n第六步，确认信息无误后，点击“发布”按钮。\n\n发布成功后，其他用户就能看到你的技能，并申请与你交换。如果操作中遇到任何问题，随时告诉我。', 0, '2026-04-27 22:52:45');
INSERT INTO `ai_chat_message` VALUES (2048997967535824897, 2048997967519047681, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-04-28 13:29:19');
INSERT INTO `ai_chat_message` VALUES (2053001457463472130, 2053001457346031618, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-05-09 14:37:45');
INSERT INTO `ai_chat_message` VALUES (2065857235010494466, 2065857234872082433, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-14 02:02:01');
INSERT INTO `ai_chat_message` VALUES (2065858192796590081, 2065858192733675521, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-14 02:05:50');
INSERT INTO `ai_chat_message` VALUES (2065859708961988610, 2065859708899074049, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-14 02:11:51');
INSERT INTO `ai_chat_message` VALUES (2065861033162481667, 2065861033162481666, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-14 02:17:07');
INSERT INTO `ai_chat_message` VALUES (2065861368010547203, 2065861368010547202, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-14 02:18:27');
INSERT INTO `ai_chat_message` VALUES (2065861571161661442, 2065861571161661441, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-14 02:19:15');
INSERT INTO `ai_chat_message` VALUES (2065861682168111106, 2065861682134556673, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-14 02:19:42');
INSERT INTO `ai_chat_message` VALUES (2065861915933450242, 2065861915895701506, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-14 02:20:37');
INSERT INTO `ai_chat_message` VALUES (2065862072867528705, 2065862072796225538, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-14 02:21:15');
INSERT INTO `ai_chat_message` VALUES (2065862691539951617, 2065862691518980098, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-14 02:23:42');
INSERT INTO `ai_chat_message` VALUES (2068243509986476033, 2068243509910978562, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-20 16:04:14');
INSERT INTO `ai_chat_message` VALUES (2068243634850906114, 2068243634850906113, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-20 16:04:43');
INSERT INTO `ai_chat_message` VALUES (2068260454106415105, 2068260454039306242, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-20 17:11:33');
INSERT INTO `ai_chat_message` VALUES (2068261891163045889, 2068261891100131329, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-20 17:17:16');
INSERT INTO `ai_chat_message` VALUES (2068262550998368258, 2068262550998368257, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-20 17:19:53');
INSERT INTO `ai_chat_message` VALUES (2068282126838546434, 2068282126838546433, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-20 18:37:41');
INSERT INTO `ai_chat_message` VALUES (2068849873951133698, 2068849873854664705, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-22 08:13:42');
INSERT INTO `ai_chat_message` VALUES (2070024021281345537, 2070024021235208193, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-06-25 13:59:21');
INSERT INTO `ai_chat_message` VALUES (2072513858491723778, 2072513858491723777, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-07-02 10:53:04');
INSERT INTO `ai_chat_message` VALUES (2072513878444027906, 2072513858491723777, 'user', '如何修改个人信息？', 0, '2026-07-02 10:53:09');
INSERT INTO `ai_chat_message` VALUES (2072513885876334594, 2072513858491723777, 'assistant', '进入「我的」页面，点击顶部的头像或旁边的编辑按钮，就可以修改昵称、头像等个人信息啦。如果还有不清楚的地方，随时问我哦！', 0, '2026-07-02 10:53:11');

-- ----------------------------
-- Table structure for ai_chat_session
-- ----------------------------
DROP TABLE IF EXISTS `ai_chat_session`;
CREATE TABLE `ai_chat_session`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NULL DEFAULT NULL COMMENT '用户ID（游客可为NULL）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态：0-进行中，1-已结束',
  `is_deleted` tinyint NOT NULL DEFAULT 0 COMMENT '是否删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2072513858491723778 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI客服会话表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of ai_chat_session
-- ----------------------------
INSERT INTO `ai_chat_session` VALUES (2048777116463521793, 3, 0, 0, '2026-04-27 22:51:44', '2026-04-27 22:51:44');
INSERT INTO `ai_chat_session` VALUES (2048997967519047681, 3, 0, 0, '2026-04-28 13:29:19', '2026-04-28 13:29:19');
INSERT INTO `ai_chat_session` VALUES (2053001457346031618, NULL, 0, 0, '2026-05-09 14:37:45', '2026-05-09 14:37:45');
INSERT INTO `ai_chat_session` VALUES (2065857234872082433, 3, 0, 0, '2026-06-14 02:02:01', '2026-06-14 02:02:01');
INSERT INTO `ai_chat_session` VALUES (2065858192733675521, 3, 0, 0, '2026-06-14 02:05:50', '2026-06-14 02:05:50');
INSERT INTO `ai_chat_session` VALUES (2065859708899074049, 3, 0, 0, '2026-06-14 02:11:51', '2026-06-14 02:11:51');
INSERT INTO `ai_chat_session` VALUES (2065861033162481666, 3, 0, 0, '2026-06-14 02:17:07', '2026-06-14 02:17:07');
INSERT INTO `ai_chat_session` VALUES (2065861368010547202, 3, 0, 0, '2026-06-14 02:18:27', '2026-06-14 02:18:27');
INSERT INTO `ai_chat_session` VALUES (2065861571161661441, 3, 0, 0, '2026-06-14 02:19:15', '2026-06-14 02:19:15');
INSERT INTO `ai_chat_session` VALUES (2065861682134556673, 3, 0, 0, '2026-06-14 02:19:42', '2026-06-14 02:19:42');
INSERT INTO `ai_chat_session` VALUES (2065861915895701506, 3, 0, 0, '2026-06-14 02:20:37', '2026-06-14 02:20:37');
INSERT INTO `ai_chat_session` VALUES (2065862072796225538, 3, 0, 0, '2026-06-14 02:21:15', '2026-06-14 02:21:15');
INSERT INTO `ai_chat_session` VALUES (2065862691518980098, 3, 0, 0, '2026-06-14 02:23:42', '2026-06-14 02:23:42');
INSERT INTO `ai_chat_session` VALUES (2068243509910978562, 2065840190067888130, 0, 0, '2026-06-20 16:04:14', '2026-06-20 16:04:14');
INSERT INTO `ai_chat_session` VALUES (2068243634850906113, NULL, 0, 0, '2026-06-20 16:04:43', '2026-06-20 16:04:43');
INSERT INTO `ai_chat_session` VALUES (2068260454039306242, 2065840190067888130, 0, 0, '2026-06-20 17:11:33', '2026-06-20 17:11:33');
INSERT INTO `ai_chat_session` VALUES (2068261891100131329, 2065840190067888130, 0, 0, '2026-06-20 17:17:16', '2026-06-20 17:17:16');
INSERT INTO `ai_chat_session` VALUES (2068262550998368257, 2065840190067888130, 0, 0, '2026-06-20 17:19:53', '2026-06-20 17:19:53');
INSERT INTO `ai_chat_session` VALUES (2068282126838546433, 2065840190067888130, 0, 0, '2026-06-20 18:37:41', '2026-06-20 18:37:41');
INSERT INTO `ai_chat_session` VALUES (2068849873854664705, NULL, 0, 0, '2026-06-22 08:13:42', '2026-06-22 08:13:42');
INSERT INTO `ai_chat_session` VALUES (2070024021235208193, NULL, 0, 0, '2026-06-25 13:59:21', '2026-06-25 13:59:21');
INSERT INTO `ai_chat_session` VALUES (2072513858491723777, 3, 0, 0, '2026-07-02 10:53:04', '2026-07-02 10:53:04');

-- ----------------------------
-- Table structure for badge
-- ----------------------------
DROP TABLE IF EXISTS `badge`;
CREATE TABLE `badge`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '徽章ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '徽章名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '徽章描述',
  `icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '徽章图标（备用）',
  `icon_active` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '徽章图标-点亮',
  `icon_inactive` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '徽章图标-未点亮',
  `type` tinyint NOT NULL DEFAULT 1 COMMENT '徽章类型：1-积分等级',
  `condition_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '获取条件类型',
  `condition_value` int NULL DEFAULT NULL COMMENT '获取条件值',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序',
  `is_active` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用：1-启用，0-禁用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2049785900870684674 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '徽章表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of badge
-- ----------------------------
INSERT INTO `badge` VALUES (1, '铜牌徽章', '积分达到50分', NULL, '铜牌_点亮.png', '铜牌_未点亮.png', 1, 'credit', 50, 1, 1, '2026-04-30 15:15:34', '2026-04-30 16:26:58');
INSERT INTO `badge` VALUES (2, '银牌徽章', '积分达到200分', NULL, '银牌_点亮.png', '银牌_未点亮.png', 1, 'credit', 200, 2, 1, '2026-04-30 15:15:34', '2026-04-30 16:27:04');
INSERT INTO `badge` VALUES (3, '金牌徽章', '积分达到500分', NULL, '金牌_点亮.png', '金牌_未点亮.png', 1, 'credit', 500, 3, 1, '2026-04-30 15:15:34', '2026-05-14 09:09:13');
INSERT INTO `badge` VALUES (4, '钻石徽章', '积分达到1000分', NULL, '钻石_点亮.png', '钻石_未点亮.png', 1, 'credit', 1000, 4, 1, '2026-04-30 15:15:34', '2026-04-30 16:27:10');

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类名称',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父分类ID，0表示顶级分类',
  `level` int NOT NULL DEFAULT 1 COMMENT '分类级别',
  `sort` int NOT NULL DEFAULT 0 COMMENT '排序顺序',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 27 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1, '艺术设计', 0, 1, 1, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (2, '音乐舞蹈', 0, 1, 2, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (3, '运动健身', 0, 1, 3, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (4, '教育培训', 0, 1, 4, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (5, '生活服务', 0, 1, 5, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (6, '技术技能', 0, 1, 6, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (7, '平面设计', 1, 2, 1, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (8, 'UI设计', 1, 2, 2, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (9, '室内设计', 1, 2, 3, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (10, '插画设计', 1, 2, 4, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (11, '声乐', 2, 2, 1, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (12, '器乐', 2, 2, 2, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (13, '舞蹈', 2, 2, 3, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (14, '瑜伽', 3, 2, 1, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (15, '健身', 3, 2, 2, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (16, '球类运动', 3, 2, 3, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (17, '游泳', 3, 2, 4, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (18, '语言培训', 4, 2, 1, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (19, '考试辅导', 4, 2, 2, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (20, '兴趣爱好', 4, 2, 3, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (21, '家政服务', 5, 2, 1, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (22, '烹饪', 5, 2, 2, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (23, '美容美发', 5, 2, 3, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (24, '编程开发', 6, 2, 1, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (25, '网络运维', 6, 2, 2, '2026-04-12 17:40:38', '2026-04-12 17:40:38');
INSERT INTO `category` VALUES (26, '数据分析', 6, 2, 3, '2026-04-12 17:40:38', '2026-04-12 17:40:38');

-- ----------------------------
-- Table structure for chat_conversation
-- ----------------------------
DROP TABLE IF EXISTS `chat_conversation`;
CREATE TABLE `chat_conversation`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  `user_id1` bigint NOT NULL COMMENT '用户1 ID',
  `user_id2` bigint NOT NULL COMMENT '用户2 ID',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态：0-已关闭，1-活跃',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id1`(`user_id1` ASC) USING BTREE,
  INDEX `user_id2`(`user_id2` ASC) USING BTREE,
  CONSTRAINT `chat_conversation_ibfk_1` FOREIGN KEY (`user_id1`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chat_conversation_ibfk_2` FOREIGN KEY (`user_id2`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2065721961631219714 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '聊天会话表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_conversation
-- ----------------------------
INSERT INTO `chat_conversation` VALUES (2044468067927879681, 3, 4, 1, 0, '2026-04-16 01:29:06', '2026-06-13 15:27:29');
INSERT INTO `chat_conversation` VALUES (2044659629903384578, 3, 1, 1, 0, '2026-04-16 14:10:18', '2026-04-16 14:23:42');
INSERT INTO `chat_conversation` VALUES (2044702851543404546, 3, 2, 1, 0, '2026-04-16 17:02:03', '2026-04-19 23:36:50');
INSERT INTO `chat_conversation` VALUES (2065721961631219713, 3, 5, 1, 0, '2026-06-13 17:04:30', '2026-06-13 17:04:30');

-- ----------------------------
-- Table structure for chat_message
-- ----------------------------
DROP TABLE IF EXISTS `chat_message`;
CREATE TABLE `chat_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `conversation_id` bigint NOT NULL COMMENT '会话ID',
  `sender_id` bigint NOT NULL COMMENT '发送者ID',
  `receiver_id` bigint NOT NULL COMMENT '接收者ID',
  `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息内容',
  `type` int NOT NULL COMMENT '消息类型：1-文本，2-图片，3-文件',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态：0-未读，1-已读',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `conversation_id`(`conversation_id` ASC) USING BTREE,
  INDEX `sender_id`(`sender_id` ASC) USING BTREE,
  INDEX `receiver_id`(`receiver_id` ASC) USING BTREE,
  CONSTRAINT `chat_message_ibfk_1` FOREIGN KEY (`conversation_id`) REFERENCES `chat_conversation` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chat_message_ibfk_2` FOREIGN KEY (`sender_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chat_message_ibfk_3` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2065697547174838274 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '聊天消息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_message
-- ----------------------------
INSERT INTO `chat_message` VALUES (2044468572708171778, 2044468067927879681, 3, 4, '你好\n', 1, 1, 0, '2026-04-16 01:31:07', '2026-04-16 01:49:41');
INSERT INTO `chat_message` VALUES (2044579600779513857, 2044468067927879681, 4, 3, '你好\n', 1, 1, 0, '2026-04-16 08:52:18', '2026-04-16 08:57:33');
INSERT INTO `chat_message` VALUES (2044581017539907585, 2044468067927879681, 4, 3, '你好\n', 1, 1, 0, '2026-04-16 08:57:56', '2026-04-16 08:58:09');
INSERT INTO `chat_message` VALUES (2044663000920035329, 2044659629903384578, 3, 1, '你好', 1, 0, 0, '2026-04-16 14:23:42', '2026-04-16 14:23:42');
INSERT INTO `chat_message` VALUES (2044703028312346625, 2044702851543404546, 3, 2, '你好\n', 1, 1, 0, '2026-04-16 17:02:45', '2026-04-16 17:02:52');
INSERT INTO `chat_message` VALUES (2045049926122496001, 2044468067927879681, 3, 4, 'e6808a9e-35f3-4906-8d64-841508442d26.jpg', 2, 1, 0, '2026-04-17 16:01:12', '2026-05-14 21:04:32');
INSERT INTO `chat_message` VALUES (2045887935131267073, 2044702851543404546, 3, 2, '你好\n', 1, 1, 0, '2026-04-19 23:31:09', '2026-04-19 23:31:20');
INSERT INTO `chat_message` VALUES (2045889364231303170, 2044702851543404546, 2, 3, '你好\n', 1, 1, 0, '2026-04-19 23:36:50', '2026-04-19 23:36:56');
INSERT INTO `chat_message` VALUES (2065693447334952961, 2044468067927879681, 3, 4, '11', 1, 0, 0, '2026-06-13 15:11:11', '2026-06-13 15:11:11');
INSERT INTO `chat_message` VALUES (2065697547174838273, 2044468067927879681, 3, 4, '😛', 1, 0, 0, '2026-06-13 15:27:29', '2026-06-13 15:27:29');

-- ----------------------------
-- Table structure for collection
-- ----------------------------
DROP TABLE IF EXISTS `collection`;
CREATE TABLE `collection`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `service_id` bigint NOT NULL COMMENT '服务ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `service_id`(`service_id` ASC) USING BTREE,
  CONSTRAINT `collection_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `collection_ibfk_2` FOREIGN KEY (`service_id`) REFERENCES `service` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2065710446563852290 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of collection
-- ----------------------------
INSERT INTO `collection` VALUES (2065710446563852289, 3, 1, '2026-06-13 16:18:44', '2026-06-13 16:18:44');

-- ----------------------------
-- Table structure for complaint
-- ----------------------------
DROP TABLE IF EXISTS `complaint`;
CREATE TABLE `complaint`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '投诉ID',
  `user_id` bigint NOT NULL COMMENT '投诉人ID',
  `target_user_id` bigint NULL DEFAULT NULL,
  `merchant_id` bigint NULL DEFAULT NULL COMMENT '商家ID',
  `order_id` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '关联订单ID（可选）',
  `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '投诉内容',
  `evidence` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '证据（图片或文件链接，逗号分隔）',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态：0-待处理，1-已处理，2-已处理  3-已驳回',
  `processing_notes` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '处理备注',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `complaint_type` int NOT NULL DEFAULT 0 COMMENT '投诉类型：0-服务投诉（商家处理），1-对商家的投诉（管理员处理）',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `target_user_id`(`target_user_id` ASC) USING BTREE,
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  CONSTRAINT `complaint_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `complaint_ibfk_2` FOREIGN KEY (`target_user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2045537449576325122 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '投诉表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of complaint
-- ----------------------------
INSERT INTO `complaint` VALUES (2045108187190894594, 3, 1, 1, '2043735430691074049', '测试', 'http://localhost:8080/api/files/a6d23620-17c3-45d3-a8c3-dfb5b35d4d5a.jpg', 3, '处理完毕', 0, '2026-04-17 19:52:43', '2026-04-19 00:17:26', 0);
INSERT INTO `complaint` VALUES (2045168833974611969, 3, 1, 1, '2043735430691074049', '111', '', 0, NULL, 0, '2026-04-17 23:53:42', '2026-04-19 00:17:27', 0);
INSERT INTO `complaint` VALUES (2045441678814257153, 3, 1, 1, '2043735430691074049', '1', 'http://localhost:8080/api/files/125d7263-410d-4338-82d5-ae57f3bbf6f1.jpg', 0, NULL, 0, '2026-04-18 17:57:53', '2026-04-19 00:17:27', 0);
INSERT INTO `complaint` VALUES (2045445110656724993, 3, 1, 1, NULL, '测试', 'http://localhost:8080/api/files/e419c89c-a95c-4249-8ecd-52dffb36773e.jpg', 0, NULL, 0, '2026-04-18 18:11:32', '2026-04-19 00:17:29', 1);
INSERT INTO `complaint` VALUES (2045537449576325121, 3, 1, 1, '2043736888870219777', '测试', '', 0, NULL, 0, '2026-04-19 00:18:27', '2026-04-19 00:18:27', 0);

-- ----------------------------
-- Table structure for coupon
-- ----------------------------
DROP TABLE IF EXISTS `coupon`;
CREATE TABLE `coupon`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '优惠券名称',
  `code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '优惠券码',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '优惠券图片相对路径或URL',
  `type` int NOT NULL COMMENT '类型：1-满减券, 2-折扣券',
  `value` decimal(10, 2) NOT NULL COMMENT '满减金额或折扣比例',
  `min_order_amount` decimal(10, 2) NOT NULL COMMENT '最低订单金额',
  `quantity` int NOT NULL COMMENT '发放数量',
  `used_quantity` int NOT NULL DEFAULT 0 COMMENT '已使用数量',
  `view_count` bigint NOT NULL DEFAULT 0 COMMENT '浏览量',
  `is_recommend` tinyint NOT NULL DEFAULT 0 COMMENT '是否推荐：0-否，1-是',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` int NOT NULL COMMENT '状态：1-未开始, 2-进行中, 3-已结束',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `merchant_id`(`merchant_id` ASC) USING BTREE,
  CONSTRAINT `coupon_ibfk_1` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '优惠券表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of coupon
-- ----------------------------
INSERT INTO `coupon` VALUES (4, 1, '1', '1', NULL, 1, 1.00, 1.00, 1, 1, 12, 0, '2026-04-17 19:11:32', '2026-04-29 16:00:00', 3, '2026-04-18 03:11:39', '2026-04-30 08:41:19');
INSERT INTO `coupon` VALUES (5, 1, '1', '1', NULL, 1, 1.00, 1.00, 1, 1, 0, 0, '2026-04-17 19:11:32', '2026-04-18 16:00:00', 3, '2026-04-18 03:12:14', '2026-04-19 18:26:10');
INSERT INTO `coupon` VALUES (6, 1, '1', '1', NULL, 1, 1.00, 1.00, 1, 1, 0, 0, '2026-04-17 19:11:32', '2026-04-18 16:00:00', 3, '2026-04-18 03:12:24', '2026-04-19 18:26:10');
INSERT INTO `coupon` VALUES (7, 1, 'UI测试优惠券', '123456', NULL, 1, 12.00, 100.00, 100, 1, 0, 0, '2026-06-11 16:00:00', '2026-06-25 16:00:00', 3, '2026-06-13 19:28:58', '2026-07-02 10:53:34');
INSERT INTO `coupon` VALUES (8, 1, 'UI测试优惠券2', '123456', NULL, 1, 20.00, 100.00, 100, 0, 5, 0, '2026-06-11 16:00:00', '2026-06-19 16:00:00', 3, '2026-06-13 19:40:29', '2026-07-02 10:53:34');

-- ----------------------------
-- Table structure for credit_record
-- ----------------------------
DROP TABLE IF EXISTS `credit_record`;
CREATE TABLE `credit_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `type` int NOT NULL COMMENT '记录类型：1-技能交换获得，2-系统奖励，3-积分消耗',
  `score_change` int NOT NULL COMMENT '积分数量',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '积分变动原因',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `total_score` int NOT NULL DEFAULT 0 COMMENT '总积分',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_type_time`(`user_id` ASC, `type` ASC, `create_time` ASC) USING BTREE,
  CONSTRAINT `credit_record_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2044577996122689538 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '积分记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of credit_record
-- ----------------------------
INSERT INTO `credit_record` VALUES (2044447861146947585, 3, 1, 10, '技能交换完成', '2026-04-16 00:08:49', 10);
INSERT INTO `credit_record` VALUES (2044447861272776706, 4, 1, 10, '技能交换完成', '2026-04-16 00:08:49', 10);
INSERT INTO `credit_record` VALUES (2044474628356214786, 3, 1, 10, '技能交换完成', '2026-04-16 01:55:11', 20);
INSERT INTO `credit_record` VALUES (2044474628427517954, 4, 1, 10, '技能交换完成', '2026-04-16 01:55:11', 20);
INSERT INTO `credit_record` VALUES (2044476573041070082, 3, 1, 10, '技能交换完成', '2026-04-16 02:02:54', 30);
INSERT INTO `credit_record` VALUES (2044476573187870721, 4, 1, 10, '技能交换完成', '2026-04-16 02:02:54', 30);
INSERT INTO `credit_record` VALUES (2044500453646405633, 3, 1, 10, '技能交换完成', '2026-04-16 03:37:48', 40);
INSERT INTO `credit_record` VALUES (2044500453856120833, 4, 1, 10, '技能交换完成', '2026-04-16 03:37:48', 40);
INSERT INTO `credit_record` VALUES (2044577995950723073, 4, 1, 10, '技能交换完成', '2026-04-16 08:45:55', 50);
INSERT INTO `credit_record` VALUES (2044577996017831937, 3, 1, 10, '技能交换完成', '2026-04-16 08:45:55', 50);
INSERT INTO `credit_record` VALUES (2044577996080746498, 4, 2, 5, '技能交换评价奖励：互评高分', '2026-04-16 08:45:55', 55);
INSERT INTO `credit_record` VALUES (2044577996122689537, 3, 2, 5, '技能交换评价奖励：互评高分', '2026-04-16 08:45:55', 55);

-- ----------------------------
-- Table structure for evaluation
-- ----------------------------
DROP TABLE IF EXISTS `evaluation`;
CREATE TABLE `evaluation`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `service_id` bigint NOT NULL COMMENT '服务ID',
  `rating` int NOT NULL COMMENT '评分（1-5星）',
  `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '评价内容',
  `images` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '评价图片（逗号分隔）',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `merchant_reply` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '商家回复',
  `reply_time` datetime NULL DEFAULT NULL COMMENT '回复时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  INDEX `service_id`(`service_id` ASC) USING BTREE,
  CONSTRAINT `evaluation_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `evaluation_ibfk_2` FOREIGN KEY (`order_id`) REFERENCES `order` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `evaluation_ibfk_3` FOREIGN KEY (`service_id`) REFERENCES `service` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2044810178984468483 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '评价表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of evaluation
-- ----------------------------
INSERT INTO `evaluation` VALUES (2044810178984468482, 2043735430691074049, 3, 1, 5, '非常好', 'e6808a9e-35f3-4906-8d64-841508442d26.jpg', 0, '2026-04-17 00:08:32', '2026-05-14 21:05:44', '感谢认可', '2026-04-17 22:46:45');

-- ----------------------------
-- Table structure for finance_record
-- ----------------------------
DROP TABLE IF EXISTS `finance_record`;
CREATE TABLE `finance_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '财务记录ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `type` int NOT NULL COMMENT '记录类型：1-收入, 2-提现, 3-退款',
  `amount` decimal(10, 2) NOT NULL COMMENT '金额',
  `status` int NOT NULL COMMENT '状态：1-待处理, 2-已完成, 3-失败',
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '订单号',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `merchant_id`(`merchant_id` ASC) USING BTREE,
  INDEX `idx_merchant_type_status_time`(`merchant_id` ASC, `type` ASC, `status` ASC, `create_time` ASC) USING BTREE,
  CONSTRAINT `finance_record_ibfk_1` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2045847771285618690 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '财务记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of finance_record
-- ----------------------------
INSERT INTO `finance_record` VALUES (2044796799393746946, 1, 1, 200.00, 2, 'ORDER1776099472098533AF479', '订单收入', '2026-04-16 23:15:22', '2026-04-16 23:15:22');
INSERT INTO `finance_record` VALUES (2045794450805940225, 1, 2, 100.00, 2, NULL, '提现申请 # 1：审核通过', '2026-04-19 17:19:41', '2026-04-19 17:19:41');
INSERT INTO `finance_record` VALUES (2045847771285618689, 1, 1, 500.00, 2, 'ORDER17760998197724581A4EE', '订单收入', '2026-04-19 20:51:33', '2026-04-19 20:51:33');

-- ----------------------------
-- Table structure for merchant
-- ----------------------------
DROP TABLE IF EXISTS `merchant`;
CREATE TABLE `merchant`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商家ID',
  `user_id` bigint NOT NULL COMMENT '关联的用户ID',
  `merchant_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '商家名称',
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '联系电话',
  `contact_email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '联系邮箱',
  `business_license` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '营业执照',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '商家描述',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝',
  `is_enabled` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否启用：1-启用，0-禁用',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `business_hours` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '营业时间',
  `announcement` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '店铺公告',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '店铺地址',
  `logo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '店铺logo',
  `rating` decimal(3, 2) NULL DEFAULT 0.00 COMMENT '评分',
  `rating_count` int NULL DEFAULT 0 COMMENT '评价数量',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `merchant_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商家表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of merchant
-- ----------------------------
INSERT INTO `merchant` VALUES (1, 2, '艺术工作室', '张三', '13800138001', 'merchant1@skillon.com', 'http://localhost:8080/api/files/e69c23de-c596-4300-9cab-1ed23ab1bb94.jpg', '专业的艺术设计工作室，提供平面设计、UI设计等服务', 1, 1, 0, '2026-04-12 17:40:38', '2026-04-19 20:11:26', '[{\"name\":\"周一\",\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"isOpen\":true},{\"name\":\"周二\",\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"isOpen\":true},{\"name\":\"周三\",\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"isOpen\":true},{\"name\":\"周四\",\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"isOpen\":true},{\"name\":\"周五\",\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"isOpen\":true},{\"name\":\"周六\",\"startTime\":\"10:00\",\"endTime\":\"16:00\",\"isOpen\":true},{\"name\":\"周日\",\"startTime\":\"10:00\",\"endTime\":\"16:00\",\"isOpen\":false}]', '专业的艺术设计工作室，提供平面设计、UI设计等服务', '北京', 'http://localhost:8080/api/files/867bda64-63d0-4593-bb08-219940f5794c.jpg', 5.00, 1);

-- ----------------------------
-- Table structure for merchant_balance
-- ----------------------------
DROP TABLE IF EXISTS `merchant_balance`;
CREATE TABLE `merchant_balance`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '余额ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `balance` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '当前余额',
  `frozen_amount` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '冻结金额',
  `last_update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `merchant_id`(`merchant_id` ASC) USING BTREE,
  CONSTRAINT `merchant_balance_ibfk_1` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商家余额表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of merchant_balance
-- ----------------------------
INSERT INTO `merchant_balance` VALUES (1, 1, 200.00, 0.00, '2026-04-17 21:11:50');

-- ----------------------------
-- Table structure for message
-- ----------------------------
DROP TABLE IF EXISTS `message`;
CREATE TABLE `message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `sender_id` bigint NOT NULL COMMENT '发送者ID',
  `receiver_id` bigint NOT NULL COMMENT '接收者ID',
  `content` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息内容',
  `type` int NOT NULL COMMENT '消息类型：1-系统通知，2-订单消息，3-技能交换消息',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态：0-未读，1-已读',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `sender_id`(`sender_id` ASC) USING BTREE,
  INDEX `idx_receiver_status`(`receiver_id` ASC, `status` ASC) USING BTREE,
  INDEX `idx_receiver_status_time`(`receiver_id` ASC, `status` ASC, `create_time` ASC) USING BTREE,
  CONSTRAINT `message_ibfk_1` FOREIGN KEY (`sender_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `message_ibfk_2` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2070031098791858179 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '消息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of message
-- ----------------------------
INSERT INTO `message` VALUES (2044796799486021634, 1, 3, '订单 ORDER1776099472098533AF479 已完成', 2, 1, 0, '2026-04-16 23:15:22', '2026-04-19 23:15:06');
INSERT INTO `message` VALUES (2045131742293032961, 1, 2, '您有一个新的订单 ORDER17764323787017823B79F 待处理', 2, 1, 0, '2026-04-17 21:26:19', '2026-04-19 23:36:38');
INSERT INTO `message` VALUES (2045131761494556674, 1, 2, '订单 ORDER17764323787017823B79F 已支付，请及时处理', 2, 1, 0, '2026-04-17 21:26:23', '2026-04-19 23:36:38');
INSERT INTO `message` VALUES (2045131868176678913, 1, 2, '您有一个新的订单 ORDER1776432408739756ECCB4 待处理', 2, 1, 0, '2026-04-17 21:26:49', '2026-04-19 23:36:41');
INSERT INTO `message` VALUES (2045140947792158721, 1, 2, '您有一个新的订单 ORDER177643457346254557E0B 待处理', 2, 1, 0, '2026-04-17 22:02:54', '2026-04-19 23:36:38');
INSERT INTO `message` VALUES (2045382877780152321, 1, 2, '您有一个新的订单 ORDER1776492254060DB601CEB 待处理', 2, 1, 0, '2026-04-18 14:04:14', '2026-04-19 23:36:38');
INSERT INTO `message` VALUES (2045384481837191169, 1, 2, '您有一个新的订单 ORDER1776492636513C92538E4 待处理', 2, 1, 0, '2026-04-18 14:10:37', '2026-04-19 23:36:38');
INSERT INTO `message` VALUES (2045384526674300930, 1, 2, '订单 ORDER1776492636513C92538E4 已支付，请及时处理', 2, 1, 0, '2026-04-18 14:10:47', '2026-04-19 23:36:38');
INSERT INTO `message` VALUES (2045385894562664450, 1, 2, '您有一个新的订单 ORDER1776492973348F7D43D75 待处理', 2, 1, 0, '2026-04-18 14:16:13', '2026-04-19 23:36:38');
INSERT INTO `message` VALUES (2045386971114692610, 1, 2, '您有一个新的订单 ORDER1776493230013691C572B 待处理', 2, 1, 0, '2026-04-18 14:20:30', '2026-04-19 23:36:38');
INSERT INTO `message` VALUES (2045387809329639426, 1, 2, '订单 ORDER1776493230013691C572B 已支付，请及时处理', 2, 1, 0, '2026-04-18 14:23:50', '2026-04-19 23:36:38');
INSERT INTO `message` VALUES (2045390815102103555, 1, 2, '您有一个新的订单 ORDER177649414649559854850 待处理', 2, 1, 0, '2026-04-18 14:35:47', '2026-04-19 23:36:38');
INSERT INTO `message` VALUES (2045390883150491649, 1, 2, '订单 ORDER177649414649559854850 已支付，请及时处理', 2, 1, 0, '2026-04-18 14:36:03', '2026-04-19 23:36:36');
INSERT INTO `message` VALUES (2045395257343975425, 1, 2, '您有一个新的订单 ORDER1776495205599683D4973 待处理', 2, 1, 0, '2026-04-18 14:53:26', '2026-04-19 23:36:25');
INSERT INTO `message` VALUES (2045395273986973697, 1, 2, '订单 ORDER1776495205599683D4973 已支付，请及时处理', 2, 1, 0, '2026-04-18 14:53:30', '2026-04-19 23:36:22');
INSERT INTO `message` VALUES (2045847771398864897, 1, 3, '订单 ORDER17760998197724581A4EE 已完成', 2, 1, 0, '2026-04-19 20:51:33', '2026-04-19 23:15:05');
INSERT INTO `message` VALUES (2046512877144674306, 1, 1, '您有一个新的订单 ORDER1776761666915578335A9 待处理', 2, 0, 0, '2026-04-21 16:54:27', '2026-04-21 16:54:27');
INSERT INTO `message` VALUES (2046512898174914562, 1, 1, '订单 ORDER1776761666915578335A9 已支付，请及时处理', 2, 0, 0, '2026-04-21 16:54:32', '2026-04-21 16:54:32');
INSERT INTO `message` VALUES (2054757563474931713, 1, 1, '您有一个新的订单 ORDER17787273532842112DB65 待处理', 2, 0, 0, '2026-05-14 10:55:53', '2026-05-14 10:55:53');
INSERT INTO `message` VALUES (2054770215148367873, 1, 1, '您有一个新的订单 ORDER1778730369724FEC947A6 待处理', 2, 0, 0, '2026-05-14 11:46:10', '2026-05-14 11:46:10');
INSERT INTO `message` VALUES (2054785908564631553, 1, 1, '您有一个新的订单 ORDER17787341112923585B308 待处理', 2, 0, 0, '2026-05-14 12:48:31', '2026-05-14 12:48:31');
INSERT INTO `message` VALUES (2054792256102678529, 1, 1, '您有一个新的订单 ORDER177873562467243F26613 待处理', 2, 0, 0, '2026-05-14 13:13:45', '2026-05-14 13:13:45');
INSERT INTO `message` VALUES (2054809123567472641, 1, 1, '您有一个新的订单 ORDER1778739646187113C1CEF 待处理', 2, 0, 0, '2026-05-14 14:20:46', '2026-05-14 14:20:46');
INSERT INTO `message` VALUES (2054868219415003137, 1, 1, '您有一个新的订单 ORDER1778753735732622D1189 待处理', 2, 0, 0, '2026-05-14 18:15:36', '2026-05-14 18:15:36');
INSERT INTO `message` VALUES (2054878370108928002, 1, 1, '您有一个新的订单 ORDER1778756155868F9C9B67A 待处理', 2, 0, 0, '2026-05-14 18:55:56', '2026-05-14 18:55:56');
INSERT INTO `message` VALUES (2054882388835090434, 1, 1, '订单 ORDER1778756155868F9C9B67A 已支付，请及时处理', 2, 0, 0, '2026-05-14 19:11:54', '2026-05-14 19:11:54');
INSERT INTO `message` VALUES (2054882501372461058, 1, 1, '您有一个新的订单 ORDER17787571408430283268B 待处理', 2, 0, 0, '2026-05-14 19:12:21', '2026-05-14 19:12:21');
INSERT INTO `message` VALUES (2065738100579008514, 1, 5, '您的技能交换 \"标题信息\" 收到了新的申请，请及时处理。', 3, 0, 0, '2026-06-13 18:08:37', '2026-06-13 18:08:37');
INSERT INTO `message` VALUES (2065766552166236161, 1, 1, '您有一个新的订单 ORDER17813521007731F8BAE43 待处理', 2, 0, 0, '2026-06-13 20:01:41', '2026-06-13 20:01:41');
INSERT INTO `message` VALUES (2070031098791858178, 1, 1, '您有一个新的订单 ORDER1782368847927CBB87C1E 待处理', 2, 0, 0, '2026-06-25 14:27:28', '2026-06-25 14:27:28');

-- ----------------------------
-- Table structure for operation_log
-- ----------------------------
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint NOT NULL COMMENT '操作用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作用户名',
  `operation` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '操作内容',
  `ip_address` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `request_method` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '请求方法',
  `request_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '请求URL',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态：1-成功，0-失败',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2045591441618509826 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '操作日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of operation_log
-- ----------------------------
INSERT INTO `operation_log` VALUES (2045587867249418241, 1, 'admin', '更新基础配置', '127.0.0.1', 'POST', '/system/basic', 1, '2026-04-19 03:38:47');
INSERT INTO `operation_log` VALUES (2045587943564779524, 1, 'admin', '更新基础配置', '127.0.0.1', 'POST', '/system/basic', 1, '2026-04-19 03:39:05');
INSERT INTO `operation_log` VALUES (2045588010170327043, 1, 'admin', '更新基础配置', '127.0.0.1', 'POST', '/system/basic', 1, '2026-04-19 03:39:21');
INSERT INTO `operation_log` VALUES (2045591393216241666, 1, 'admin', '更新基础配置', '127.0.0.1', 'POST', '/system/basic', 1, '2026-04-19 03:52:48');
INSERT INTO `operation_log` VALUES (2045591441618509825, 1, 'admin', '更新基础配置', '127.0.0.1', 'POST', '/system/basic', 1, '2026-04-19 03:52:59');

-- ----------------------------
-- Table structure for order
-- ----------------------------
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `service_id` bigint NOT NULL COMMENT '服务ID',
  `price` decimal(10, 2) NOT NULL COMMENT '订单价格',
  `status` int NOT NULL DEFAULT 0 COMMENT '0-待支付，\n1-已支付\n，2-待接单\n，3-待服务\n，4-服务中\n，5-待验收，\n6-已完成，\n7-售后中，\n8-已退款，\n9-已取消',
  `payment_method` int NULL DEFAULT NULL COMMENT '支付方式： 1-银行卡，2-微信，3-支付宝',
  `payment_time` datetime NULL DEFAULT NULL COMMENT '支付时间',
  `service_time` datetime NULL DEFAULT NULL COMMENT '服务时间',
  `apply_complete_time` datetime NULL DEFAULT NULL COMMENT '申请完成时间',
  `is_evaluated` tinyint(1) NULL DEFAULT 0 COMMENT '是否已评价：0-未评价，1-已评价',
  `service_method` int NULL DEFAULT NULL COMMENT '服务方式：1-线上，2-线下',
  `service_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '服务地址（线下服务时使用）',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  `refund_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '退款原因',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `contact_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系人电话',
  `trade_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '支付宝交易号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `order_no`(`order_no` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `merchant_id`(`merchant_id` ASC) USING BTREE,
  INDEX `service_id`(`service_id` ASC) USING BTREE,
  INDEX `idx_status_create_time`(`status` ASC, `create_time` ASC) USING BTREE,
  CONSTRAINT `order_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `order_ibfk_2` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `order_ibfk_3` FOREIGN KEY (`service_id`) REFERENCES `service` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2070031098791858178 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '订单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order
-- ----------------------------
INSERT INTO `order` VALUES (2043735430691074049, 'ORDER1776099472098533AF479', 3, 1, 1, 200.00, 6, 2, '2026-04-14 01:02:29', '2026-04-14 00:57:00', NULL, 1, 2, '2', '2', NULL, 0, '2026-04-14 00:57:52', '2026-04-17 00:18:32', '2', '2', NULL);
INSERT INTO `order` VALUES (2043736888870219777, 'ORDER17760998197724581A4EE', 3, 1, 2, 500.00, 6, 2, '2026-04-14 01:03:44', '2026-04-14 01:03:00', '2026-04-16 23:44:06', 0, 2, '1', '1', NULL, 0, '2026-04-14 01:03:40', '2026-04-19 20:51:33', '1', '1', NULL);
INSERT INTO `order` VALUES (2043888694686453761, 'ORDER1776136013075F0E52B06', 3, 1, 1, 200.00, 9, 2, '2026-04-14 11:10:47', '2026-04-14 11:06:00', NULL, 0, 2, '4', '4', NULL, 0, '2026-04-14 11:06:53', '2026-04-17 00:18:35', '4', '4', NULL);
INSERT INTO `order` VALUES (2045131742221729794, 'ORDER17764323787017823B79F', 3, 1, 1, 200.00, 9, 2, '2026-04-17 21:26:23', '2026-04-17 21:26:00', NULL, 0, NULL, '123', '123', NULL, 0, '2026-04-17 21:26:19', '2026-04-18 21:30:00', '123', '123', NULL);
INSERT INTO `order` VALUES (2045140947737632770, 'ORDER177643457346254557E0B', 3, 1, 2, 500.00, 9, NULL, NULL, '2026-04-17 22:02:00', NULL, 0, NULL, '2222222222', '2222222222', NULL, 0, '2026-04-17 22:02:53', '2026-04-17 22:40:03', '2222222', '22222222222', NULL);
INSERT INTO `order` VALUES (2045382877742403586, 'ORDER1776492254060DB601CEB', 3, 1, 1, 199.00, 9, NULL, NULL, '2026-04-18 14:04:00', NULL, 0, NULL, '1', '1', NULL, 0, '2026-04-18 14:04:14', '2026-04-18 14:40:00', '1', '1', NULL);
INSERT INTO `order` VALUES (2046512877081759746, 'ORDER1776761666915578335A9', 3, 1, 1, 200.00, 9, 2, '2026-04-21 16:54:32', '2026-04-21 16:54:00', NULL, 0, NULL, '1', '1', NULL, 0, '2026-04-21 16:54:27', '2026-04-22 17:00:00', '1', '1', NULL);
INSERT INTO `order` VALUES (2054757563349102593, 'ORDER17787273532842112DB65', 3, 1, 1, 200.00, 9, NULL, NULL, '2026-05-15 00:00:00', NULL, 0, NULL, '北京市朝阳区', '无', NULL, 0, '2026-05-14 10:55:53', '2026-05-14 11:30:00', '赖宇杰', '15282606949', NULL);
INSERT INTO `order` VALUES (2054770215127396354, 'ORDER1778730369724FEC947A6', 3, 1, 1, 200.00, 9, NULL, NULL, '2026-05-15 00:00:00', NULL, 0, NULL, '背景朝阳', '无', NULL, 0, '2026-05-14 11:46:10', '2026-05-14 12:20:00', '赖宇杰', '15282606949', NULL);
INSERT INTO `order` VALUES (2054785908493328386, 'ORDER17787341112923585B308', 3, 1, 1, 200.00, 9, NULL, NULL, '2026-05-15 00:00:00', NULL, 0, NULL, '北京朝阳', '无', NULL, 0, '2026-05-14 12:48:31', '2026-05-14 13:20:00', '赖宇杰', '15282606949', NULL);
INSERT INTO `order` VALUES (2054792256022986754, 'ORDER177873562467243F26613', 3, 1, 2, 500.00, 9, NULL, NULL, '2026-05-15 00:00:00', NULL, 0, NULL, '北京朝阳市', '无', NULL, 0, '2026-05-14 13:13:45', '2026-05-14 13:50:21', '赖宇杰', '15282606949', NULL);
INSERT INTO `order` VALUES (2054809123462615042, 'ORDER1778739646187113C1CEF', 3, 1, 1, 200.00, 9, NULL, NULL, '2026-05-15 00:00:00', NULL, 0, NULL, '成都成华', '无', NULL, 0, '2026-05-14 14:20:46', '2026-05-14 16:21:00', '安之', '15282606949', NULL);
INSERT INTO `order` VALUES (2054868219318534145, 'ORDER1778753735732622D1189', 3, 1, 1, 200.00, 9, NULL, NULL, '2026-05-15 00:00:00', NULL, 0, NULL, '北京朝阳', '无', NULL, 0, '2026-05-14 18:15:36', '2026-05-14 18:50:00', '赖宇杰', '15282606949', NULL);
INSERT INTO `order` VALUES (2054878370092150785, 'ORDER1778756155868F9C9B67A', 3, 1, 2, 500.00, 9, 2, '2026-05-14 19:11:54', '2026-05-15 00:00:00', NULL, 0, NULL, '成都市', '成都市内，具体地方具体联系', NULL, 0, '2026-05-14 18:55:56', '2026-06-04 15:30:00', '胡钰', '12585206948', NULL);
INSERT INTO `order` VALUES (2054882501305352194, 'ORDER17787571408430283268B', 3, 1, 2, 500.00, 9, 3, '2026-05-14 19:12:45', '2026-05-15 00:00:00', NULL, 0, NULL, '成都', '无', NULL, 0, '2026-05-14 19:12:21', '2026-06-04 15:30:00', '胡玉', '12585648965', '2026051422001437460509620196');
INSERT INTO `order` VALUES (2065766552103321601, 'ORDER17813521007731F8BAE43', 3, 1, 1, 200.00, 9, NULL, NULL, '2026-06-13 20:01:00', NULL, 0, NULL, '北京', '测试UI', NULL, 0, '2026-06-13 20:01:41', '2026-06-13 20:40:00', '弯腰（UI测试）', '15282606949', NULL);
INSERT INTO `order` VALUES (2070031098791858177, 'ORDER1782368847927CBB87C1E', 3, 1, 2, 500.00, 9, NULL, NULL, '2026-06-26 00:00:00', NULL, 0, NULL, '1', '1', NULL, 0, '2026-06-25 14:27:28', '2026-06-25 18:02:19', '11', '11', NULL);

-- 订单金额和优惠券关联字段。放在订单数据导入后，兼容上面的历史数据行。
ALTER TABLE `order`
  ADD COLUMN `user_coupon_id` bigint NULL DEFAULT NULL COMMENT '用户优惠券记录ID' AFTER `trade_no`,
  ADD COLUMN `original_price` decimal(10, 2) NULL DEFAULT NULL COMMENT '下单时服务原价' AFTER `user_coupon_id`,
  ADD COLUMN `discount_amount` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT '订单优惠金额' AFTER `original_price`;

-- ----------------------------
-- Table structure for payment_method
-- ----------------------------
DROP TABLE IF EXISTS `payment_method`;
CREATE TABLE `payment_method`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '支付方式ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '支付方式名称',
  `type` int NOT NULL COMMENT '支付类型：1-微信，2-支付宝， 3-银行卡',
  `bank_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '银行名称（银行卡类型时必填）',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `merchant_id`(`merchant_id` ASC) USING BTREE,
  CONSTRAINT `payment_method_ibfk_1` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '支付方式表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of payment_method
-- ----------------------------
INSERT INTO `payment_method` VALUES (1, 1, '微信支付', 1, NULL, 1, '2026-04-18 13:43:17', '2026-04-18 13:43:17');
INSERT INTO `payment_method` VALUES (2, 1, '支付宝支付', 2, NULL, 1, '2026-04-18 13:43:23', '2026-04-18 13:43:23');
INSERT INTO `payment_method` VALUES (4, 1, '银联支付', 3, '农业银行', 1, '2026-04-18 13:44:18', '2026-04-18 13:44:18');

-- ----------------------------
-- Table structure for promotion
-- ----------------------------
DROP TABLE IF EXISTS `promotion`;
CREATE TABLE `promotion`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '促销活动ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '活动名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '活动描述',
  `type` int NOT NULL COMMENT '类型：1-限时折扣, 2-买一送一, 3-满减',
  `discount` decimal(4, 2) NOT NULL COMMENT '折扣比例',
  `min_spend` decimal(10, 2) NULL DEFAULT NULL COMMENT '最低消费',
  `max_discount` decimal(10, 2) NULL DEFAULT NULL COMMENT '最大折扣金额',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` int NOT NULL COMMENT '状态：1-未开始, 2-进行中, 3-已结束',
  `view_count` bigint NOT NULL DEFAULT 0 COMMENT '浏览量',
  `is_recommend` tinyint NOT NULL DEFAULT 0 COMMENT '是否推荐：0-否，1-是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `merchant_id`(`merchant_id` ASC) USING BTREE,
  CONSTRAINT `promotion_ibfk_1` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '促销活动表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of promotion
-- ----------------------------

-- ----------------------------
-- Table structure for promotion_service
-- ----------------------------
DROP TABLE IF EXISTS `promotion_service`;
CREATE TABLE `promotion_service`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  `promotion_id` bigint NOT NULL COMMENT '促销活动ID',
  `service_id` bigint NOT NULL COMMENT '服务ID',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `promotion_id`(`promotion_id` ASC) USING BTREE,
  INDEX `service_id`(`service_id` ASC) USING BTREE,
  CONSTRAINT `promotion_service_ibfk_1` FOREIGN KEY (`promotion_id`) REFERENCES `promotion` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `promotion_service_ibfk_2` FOREIGN KEY (`service_id`) REFERENCES `service` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '促销活动服务关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of promotion_service
-- ----------------------------

-- ----------------------------
-- Table structure for refund
-- ----------------------------
DROP TABLE IF EXISTS `refund`;
CREATE TABLE `refund`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '退款ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '退款原因',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝',
  `processing_notes` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '处理备注',
  `merchant_status` int NULL DEFAULT 0 COMMENT '商家反馈：0-待反馈，1-同意，2-有异议',
  `merchant_notes` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '商家反馈说明',
  `merchant_responded_at` datetime NULL DEFAULT NULL COMMENT '商家反馈时间',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `refund_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `order` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `refund_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '退款表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of refund
-- ----------------------------

-- ----------------------------
-- Table structure for service
-- ----------------------------
DROP TABLE IF EXISTS `service`;
CREATE TABLE `service`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '服务ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '服务标题',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '标签',
  `price` decimal(10, 2) NOT NULL COMMENT '价格',
  `duration` int NOT NULL COMMENT '服务时长（小时）',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '服务描述',
  `cover_image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '封面图片',
  `detail_images` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '详情图片（逗号分隔）',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已上架，2-已下架',
  `view_count` int NOT NULL DEFAULT 0 COMMENT '浏览次数',
  `order_count` int NOT NULL DEFAULT 0 COMMENT '订单次数',
  `rating` decimal(3, 2) NOT NULL DEFAULT 0.00 COMMENT '评分',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `stock` int NULL DEFAULT NULL COMMENT '库存数量',
  `is_limited` tinyint(1) NULL DEFAULT 0 COMMENT '是否限量',
  `version` int NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  `rating_count` int NULL DEFAULT 0 COMMENT '评价数量',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `merchant_id`(`merchant_id` ASC) USING BTREE,
  INDEX `category_id`(`category_id` ASC) USING BTREE,
  CONSTRAINT `service_ibfk_1` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `service_ibfk_2` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '服务表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service
-- ----------------------------
INSERT INTO `service` VALUES (1, 1, '平面设计服务', 7, '设计,平面', 200.00, 2, '专业的平面设计服务，包括海报、名片、宣传册等', 'ebc28507-d892-442a-9ec0-4f4f99705e3d.jpg', '68154855-f81c-4876-b324-01047dc9c57e.jpg', 1, 10186, 6, 5.00, 0, '2026-04-12 17:40:38', '2026-06-13 20:40:00', 88, 1, 266, 1);
INSERT INTO `service` VALUES (2, 1, 'UI设计服务', 8, '设计,UI', 500.00, 3, '专业的UI设计服务，包括APP界面、网站界面等', '046db07e-f60b-4f17-a953-cb61a3957a9a.jpg', 'eff4749e-4480-4213-9942-36570bf0bbf0.jpg', 1, 4136, 4, 0.00, 0, '2026-04-12 17:40:38', '2026-05-14 21:06:58', 0, 0, 225, 0);
INSERT INTO `service` VALUES (10, 1, '33', 10, '1', 0.01, 2, '1', NULL, NULL, 1, 182, 0, 0.00, 0, '2026-04-13 15:40:26', '2026-06-12 19:12:40', NULL, 0, 115, 0);

-- ----------------------------
-- Table structure for skill_exchange
-- ----------------------------
DROP TABLE IF EXISTS `skill_exchange`;
CREATE TABLE `skill_exchange`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '技能交换ID',
  `user_id` bigint NOT NULL COMMENT '发布用户ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标题',
  `i_can` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '我能提供的技能',
  `i_want` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '我想要的技能',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `tags` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '标签',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '城市',
  `description` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '描述',
  `learn_type` int NOT NULL DEFAULT 0 COMMENT '学习方式：0-线上，1-线下',
  `status` int NOT NULL DEFAULT 1 COMMENT '0 - 待审核，1 - 已发布，2 - 进行中，3 - 已完成，4 - 已评论， 5-已关闭',
  `view_count` int NOT NULL DEFAULT 0 COMMENT '浏览次数',
  `apply_count` int NOT NULL DEFAULT 0 COMMENT '申请次数',
  `cover_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '封面图片URL',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `completed_time` datetime NULL DEFAULT NULL COMMENT '完成时间',
  `evaluation_status` int NOT NULL DEFAULT 0 COMMENT '评价状态：0-未评价，1-已评价',
  `initiator_completed` tinyint(1) NULL DEFAULT 0 COMMENT '发布者是否已确认完成',
  `applicant_completed` tinyint(1) NULL DEFAULT 0 COMMENT '申请者是否已确认完成',
  `initiator_evaluated` tinyint(1) NULL DEFAULT 0 COMMENT '发起者是否已评价',
  `applicant_evaluated` tinyint(1) NULL DEFAULT 0 COMMENT '申请者是否已评价',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `category_id`(`category_id` ASC) USING BTREE,
  CONSTRAINT `skill_exchange_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `skill_exchange_ibfk_2` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2049762318194630659 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '技能交换表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of skill_exchange
-- ----------------------------
INSERT INTO `skill_exchange` VALUES (1, 3, '交换英语学习', '我可以教你中文', '我想学习英语', 1, '1', '北京', '希望找到一个英语母语者，互相学习语言', 0, 4, 4, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-12 17:40:38', '2026-04-30 09:05:30', NULL, 0, 1, 1, 1, 1);
INSERT INTO `skill_exchange` VALUES (2, 3, '交换编程技能', '我可以教你Python', '我想学习Java', 1, '1', '上海', '希望找到一个Java开发者，互相学习编程技能', 1, 4, 0, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-12 17:40:38', '2026-04-30 09:05:20', NULL, 1, 1, 1, 1, 1);
INSERT INTO `skill_exchange` VALUES (3, 3, '学习1111111', '学习1111111', '学习111111', 1, '1', '北京', '1111111111111学习', 1, 4, 0, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-13 09:07:19', '2026-04-30 09:05:15', NULL, 1, 1, 1, 1, 1);
INSERT INTO `skill_exchange` VALUES (2043520076790460400, 3, '测试', '测试', '测试', 1, '测试', '北京', '测试', 1, 4, 1, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-13 10:42:07', '2026-04-30 09:05:10', NULL, 1, 1, 1, 1, 1);
INSERT INTO `skill_exchange` VALUES (2044759560735436802, 3, '1', '1', '1', 1, '测试', '北京', '111111', 1, 0, 0, 0, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-16 20:47:23', '2026-04-30 09:05:05', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2045819203365203970, 3, '1', '1', '1', 1, '测试', '广州', '1', 0, 1, 21, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-19 18:58:02', '2026-06-12 21:59:48', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2045908625649610753, 3, '2', '2', '2', 1, '测试1', '广州', '2', 0, 1, 17, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-20 00:53:22', '2026-06-12 21:59:47', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2048623043558309889, 5, '标题信息', '提供的技能信息', '想要的技能信息', 1, '标签信息', '城市信息', '技能描述信息', 0, 1, 76, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-27 12:39:29', '2026-06-12 21:31:02', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2049762318194630658, 3, '蛋糕烹饪', '我会基础的蛋糕烹饪', '想学习吉他基础验证', 5, '烹饪,蛋糕', '广州', '你好！我是广州的烘焙爱好者，熟练掌握基础的蛋糕烹饪技巧，包括海绵蛋糕、戚风蛋糕和奶油裱花的制作。我能根据需求调整配方，确保口感松软、甜度适中，并乐于分享家庭烘焙中的小窍门，比如如何避免蛋糕塌陷或让奶油更顺滑。我期待通过线上视频或图文教程，与你交流蛋糕制作经验，并帮助你从零开始掌握基础烘焙。\n\n同时，我正积极学习吉他基础验证，希望掌握正确的持琴姿势、基础和弦转换以及简单的弹唱技巧。我偏爱线上学习方式，可以灵活安排时间，并愿意认真练习、反馈进度。如果你有吉他教学经验，无论是古典还是民谣风格，我都乐于接受指导。让我们在技能交换中共同成长，用蛋糕的甜蜜换取吉他的旋律！', 0, 1, 44, 0, '545ac101-b37b-4301-800e-9c9596dc204c.jpg', 0, '2026-04-30 16:06:34', '2026-04-30 16:06:34', NULL, 0, 0, 0, 0, 0);

-- ----------------------------
-- Table structure for skill_exchange_apply
-- ----------------------------
DROP TABLE IF EXISTS `skill_exchange_apply`;
CREATE TABLE `skill_exchange_apply`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `skill_exchange_id` bigint NOT NULL COMMENT '技能交换ID',
  `applicant_id` bigint NOT NULL COMMENT '申请人ID',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝 3-已撤回',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `apply_description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '申请说明',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `skill_exchange_id`(`skill_exchange_id` ASC) USING BTREE,
  INDEX `applicant_id`(`applicant_id` ASC) USING BTREE,
  CONSTRAINT `skill_exchange_apply_ibfk_1` FOREIGN KEY (`skill_exchange_id`) REFERENCES `skill_exchange` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `skill_exchange_apply_ibfk_2` FOREIGN KEY (`applicant_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2065738100444790786 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '技能交换申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of skill_exchange_apply
-- ----------------------------
INSERT INTO `skill_exchange_apply` VALUES (2043901218509099010, 2043520076790460400, 4, 1, '2026-04-14 11:56:39', '2026-04-14 11:56:39', NULL);
INSERT INTO `skill_exchange_apply` VALUES (2044020959651360769, 1, 4, 1, '2026-04-14 19:52:27', '2026-04-14 19:52:27', NULL);
INSERT INTO `skill_exchange_apply` VALUES (2044021114102411266, 2, 4, 1, '2026-04-14 19:53:04', '2026-04-14 19:53:04', NULL);
INSERT INTO `skill_exchange_apply` VALUES (2044486357073047554, 3, 4, 1, '2026-04-16 02:41:46', '2026-04-16 02:41:46', '测试');
INSERT INTO `skill_exchange_apply` VALUES (2045915352721911809, 2045908625649610753, 4, 0, '2026-04-20 01:20:06', '2026-04-20 01:20:06', '测试');
INSERT INTO `skill_exchange_apply` VALUES (2046525442558038017, 2045819203365203970, 4, 0, '2026-04-21 17:44:22', '2026-04-21 17:44:22', '我会2222222申请交换');
INSERT INTO `skill_exchange_apply` VALUES (2065738100444790785, 2048623043558309889, 3, 0, '2026-06-13 18:08:37', '2026-06-13 18:08:37', '样式测试申请');

-- ----------------------------
-- Table structure for skill_exchange_evaluation
-- ----------------------------
DROP TABLE IF EXISTS `skill_exchange_evaluation`;
CREATE TABLE `skill_exchange_evaluation`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  `skill_exchange_id` bigint NOT NULL COMMENT '技能交换ID',
  `evaluator_id` bigint NOT NULL COMMENT '评价人ID',
  `evaluatee_id` bigint NOT NULL COMMENT '被评价人ID',
  `rating` int NOT NULL COMMENT '评分（1-5星）',
  `comment` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '评价内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `skill_exchange_id`(`skill_exchange_id` ASC) USING BTREE,
  INDEX `evaluator_id`(`evaluator_id` ASC) USING BTREE,
  INDEX `evaluatee_id`(`evaluatee_id` ASC) USING BTREE,
  CONSTRAINT `skill_exchange_evaluation_ibfk_1` FOREIGN KEY (`skill_exchange_id`) REFERENCES `skill_exchange` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `skill_exchange_evaluation_ibfk_2` FOREIGN KEY (`evaluator_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `skill_exchange_evaluation_ibfk_3` FOREIGN KEY (`evaluatee_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2044577995745202178 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '技能交换评价表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of skill_exchange_evaluation
-- ----------------------------
INSERT INTO `skill_exchange_evaluation` VALUES (2044448476640088065, 2, 4, 3, 5, '好', '2026-04-16 00:11:16');
INSERT INTO `skill_exchange_evaluation` VALUES (2044448613676388354, 2, 3, 4, 5, '好', '2026-04-16 00:11:48');
INSERT INTO `skill_exchange_evaluation` VALUES (2044475047530762242, 1, 4, 3, 5, '好', '2026-04-16 01:56:50');
INSERT INTO `skill_exchange_evaluation` VALUES (2044475095035449345, 1, 3, 4, 5, '好', '2026-04-16 01:57:02');
INSERT INTO `skill_exchange_evaluation` VALUES (2044478454345826306, 2043520076790460400, 3, 4, 5, '好', '2026-04-16 02:10:23');
INSERT INTO `skill_exchange_evaluation` VALUES (2044478482808373249, 2043520076790460400, 4, 3, 5, '好', '2026-04-16 02:10:30');
INSERT INTO `skill_exchange_evaluation` VALUES (2044577861439393793, 3, 4, 3, 5, '好', '2026-04-16 08:45:23');
INSERT INTO `skill_exchange_evaluation` VALUES (2044577995745202177, 3, 3, 4, 5, '好', '2026-04-16 08:45:55');

-- ----------------------------
-- Table structure for system_config
-- ----------------------------
DROP TABLE IF EXISTS `system_config`;
CREATE TABLE `system_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置键',
  `config_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '配置值',
  `config_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'basic' COMMENT '配置类型：basic-基础配置，email-邮件配置，payment-支付配置',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '配置描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_config_key`(`config_key` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2045591441551400964 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of system_config
-- ----------------------------
INSERT INTO `system_config` VALUES (2045591441484292097, 'systemName', 'SkillOn - 技能交换平台', 'basic', NULL, '2026-04-19 03:52:59', '2026-04-19 03:52:59');
INSERT INTO `system_config` VALUES (2045591441551400961, 'systemDescription', '一个专注于技能交换的在线平台，让每个人都能分享自己的技能，学习新的技能。无论是编程、设计、语言、艺术还是生活技能，都能在这里找到志同道合的伙伴。', 'basic', NULL, '2026-04-19 03:52:59', '2026-04-19 03:52:59');
INSERT INTO `system_config` VALUES (2045591441551400962, 'contact', '邮箱： contact@skillon.com  微信：SkillOn_Official', 'basic', NULL, '2026-04-19 03:52:59', '2026-04-19 03:52:59');
INSERT INTO `system_config` VALUES (2045591441551400963, 'copyright', '© 2026 SkillOn. All rights reserved.', 'basic', NULL, '2026-04-19 03:52:59', '2026-04-19 03:52:59');

-- ----------------------------
-- Table structure for transaction
-- ----------------------------
DROP TABLE IF EXISTS `transaction`;
CREATE TABLE `transaction`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '交易ID',
  `order_id` bigint NOT NULL COMMENT '订单ID',
  `transaction_type` int NOT NULL COMMENT '交易类型：1-支付，2-退款',
  `amount` decimal(10, 2) NOT NULL COMMENT '交易金额',
  `payment_method` int NOT NULL COMMENT '支付方式：1-微信，2-支付宝',
  `transaction_status` int NOT NULL COMMENT '交易状态：0-待处理，1-成功，2-失败',
  `third_party_transaction_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '第三方交易号',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  CONSTRAINT `transaction_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `order` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '交易记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of transaction
-- ----------------------------

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码（加密存储）',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '昵称',
  `bio` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '个人简介',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '所在城市',
  `role` int NOT NULL DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员，2-商家',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `credit_score` int NOT NULL DEFAULT 0 COMMENT '信用分数',
  `exchange_count` int NOT NULL DEFAULT 0 COMMENT '技能交换次数',
  `rating` decimal(3, 2) NOT NULL DEFAULT 0.00 COMMENT '评分',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `email`(`email` ASC) USING BTREE,
  UNIQUE INDEX `phone`(`phone` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2065840190067888131 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'admin@skillon.com', '13800138000', NULL, '管理员', NULL, NULL, 1, 1, 0, 0, 0.00, 0, '2026-04-12 17:40:38', '2026-04-12 17:47:12');
INSERT INTO `user` VALUES (2, 'merchant1', '$2a$10$QGzRRlnHxyt1qSY8z5iEm.r5QAuNTA2WyGxxNwfXcRMXNk3oAYVJ2', 'merchant1@skillon.com', '13800138001', NULL, '商家1', NULL, NULL, 2, 1, 0, 0, 0.00, 0, '2026-04-12 17:40:38', '2026-04-12 17:47:14');
INSERT INTO `user` VALUES (3, 'vayo', '$2a$10$RFpWSoE/bC8wsWvOiehEvuQVtsthK1TPMcG3auv/LfG9GCL6LQlci', 'user1@skillon.com', '13800138002', '9232c208-ef5f-4cf4-a132-9f5caf647334.jpg', 'vayo', '安之.', '成都', 0, 1, 55, 0, 0.00, 0, '2026-04-12 17:40:38', '2026-05-14 21:06:20');
INSERT INTO `user` VALUES (4, 'user2', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'user2@skillon.com', '13800138006', 'f680d6e6-9b42-499b-9a9f-4f72ab06f4d9.jpg', '用户2', '', '成都', 0, 1, 0, 0, 0.00, 0, '2026-04-14 11:28:38', '2026-05-14 21:06:26');
INSERT INTO `user` VALUES (5, 'user3', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'user3@skillon.com', '13800138003', NULL, '用户3', NULL, '成都', 0, 1, 0, 0, 0.00, 0, '2026-04-15 17:38:25', '2026-04-21 18:00:03');
INSERT INTO `user` VALUES (2065839607055437826, 'merchant2', '$2a$10$gdfid9vFLhz2wQRGSCBGY.DQWVD9x76wwNoqiMe7hIjY6yLLsQurS', '2060903276@qq.com', '15282606949', NULL, NULL, NULL, NULL, 2, 1, 0, 0, 0.00, 0, '2026-06-14 00:51:58', '2026-06-14 01:31:59');
INSERT INTO `user` VALUES (2065840190067888130, '安之', '$2a$10$gO1bQcGzEEWXVkPfZTjob.VKgE5vNMmqBHjyAvtMiWQ5XcCyCPtfK', '206090327@qq.com', '15282606941', NULL, NULL, NULL, NULL, 0, 1, 0, 0, 0.00, 0, '2026-06-14 00:54:17', '2026-06-14 00:54:17');

-- ----------------------------
-- Table structure for user_badge
-- ----------------------------
DROP TABLE IF EXISTS `user_badge`;
CREATE TABLE `user_badge`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `badge_id` bigint NOT NULL COMMENT '徽章ID',
  `is_new` tinyint(1) NOT NULL DEFAULT 1 COMMENT '是否新获得：1-是，0-否',
  `obtain_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '获得时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_badge`(`user_id` ASC, `badge_id` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `badge_id`(`badge_id` ASC) USING BTREE,
  CONSTRAINT `user_badge_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `user_badge_ibfk_2` FOREIGN KEY (`badge_id`) REFERENCES `badge` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户徽章表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user_badge
-- ----------------------------
INSERT INTO `user_badge` VALUES (1, 3, 1, 1, '2026-04-30 15:35:36', '2026-04-30 15:35:36', '2026-04-30 16:26:18');

-- ----------------------------
-- Table structure for user_coupon
-- ----------------------------
DROP TABLE IF EXISTS `user_coupon`;
CREATE TABLE `user_coupon`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户优惠券ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `coupon_id` bigint NOT NULL COMMENT '优惠券ID',
  `claim_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态：0-未使用，1-已使用，2-已过期',
  `used_time` datetime NULL DEFAULT NULL COMMENT '使用时间',
  `order_id` bigint NULL DEFAULT NULL COMMENT '使用的订单ID',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `coupon_id`(`coupon_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2065760867936403458 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户优惠券表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_coupon
-- ----------------------------
INSERT INTO `user_coupon` VALUES (2045220231445491714, 3, 6, '2026-04-18 03:17:56', 2, NULL, NULL, 0, '2026-04-18 03:17:56', '2026-04-19 18:29:46');
INSERT INTO `user_coupon` VALUES (2045222338517008386, 3, 5, '2026-04-18 03:26:19', 1, '2026-04-18 14:04:14', 2045382877742403586, 0, '2026-04-18 03:26:18', '2026-04-18 03:26:18');
INSERT INTO `user_coupon` VALUES (2046889228775256066, 3, 4, '2026-04-22 17:49:56', 2, NULL, NULL, 0, '2026-04-22 17:49:56', '2026-04-30 09:01:13');
INSERT INTO `user_coupon` VALUES (2065760867936403457, 3, 7, '2026-06-13 19:39:06', 0, NULL, NULL, 0, '2026-06-13 19:39:05', '2026-06-13 19:39:05');

-- ----------------------------
-- Table structure for user_credit
-- ----------------------------
DROP TABLE IF EXISTS `user_credit`;
CREATE TABLE `user_credit`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '积分ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `credit_score` int NOT NULL DEFAULT 0 COMMENT '积分分数',
  `level` int NOT NULL DEFAULT 1 COMMENT '积分等级',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `user_credit_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2044447861209862147 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户积分表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_credit
-- ----------------------------
INSERT INTO `user_credit` VALUES (2044447459559137282, 3, 55, 1, '2026-04-16 00:07:13', '2026-04-16 08:45:55');
INSERT INTO `user_credit` VALUES (2044447861209862146, 4, 55, 1, '2026-04-16 00:08:49', '2026-04-16 08:45:55');

-- ----------------------------
-- Table structure for withdrawal_account
-- ----------------------------
DROP TABLE IF EXISTS `withdrawal_account`;
CREATE TABLE `withdrawal_account`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '账户ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `account_type` int NOT NULL COMMENT '账户类型：1-银行卡，2-支付宝，3-微信',
  `account_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '账户名称',
  `account_number` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '账户账号',
  `bank_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '银行名称（银行卡类型时必填）',
  `status` int NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `is_default` int NOT NULL DEFAULT 0 COMMENT '是否默认：0-否，1-是',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `merchant_id`(`merchant_id` ASC) USING BTREE,
  CONSTRAINT `withdrawal_account_ibfk_1` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '提现账户表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of withdrawal_account
-- ----------------------------
INSERT INTO `withdrawal_account` VALUES (7, 1, 1, '张三', '9234659792345234', '农业银行', 1, 1, '2026-04-18 15:43:04', '2026-04-18 15:43:04');

-- ----------------------------
-- Table structure for withdrawal_apply
-- ----------------------------
DROP TABLE IF EXISTS `withdrawal_apply`;
CREATE TABLE `withdrawal_apply`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '提现申请ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `amount` decimal(10, 2) NOT NULL COMMENT '提现金额',
  `bank_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '银行名称',
  `bank_account` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '银行账号',
  `account_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '账户名称',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '商家备注',
  `status` int NOT NULL DEFAULT 0 COMMENT '状态：0-待处理，1-处理中，2-已完成，3-已拒绝',
  `processing_notes` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '处理备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `merchant_id`(`merchant_id` ASC) USING BTREE,
  CONSTRAINT `withdrawal_apply_ibfk_1` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '提现申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of withdrawal_apply
-- ----------------------------
INSERT INTO `withdrawal_apply` VALUES (1, 1, 100.00, '农业银行', '9234659792345234', '张三', '提现', 2, '审核通过', '2026-04-19 16:11:27', '2026-04-19 17:19:41');

SET FOREIGN_KEY_CHECKS = 1;
