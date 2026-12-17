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

 Date: 30/10/2026 17:25:08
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
) ENGINE = InnoDB AUTO_INCREMENT = 2114175707012210690 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI客服消息表' ROW_FORMAT = Dynamic;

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
INSERT INTO `ai_chat_message` VALUES (2086098557428342785, 2086098557298319362, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-08-08 22:33:49');
INSERT INTO `ai_chat_message` VALUES (2086103500935700482, 2086098557298319362, 'user', '如何修改个人信息？', 0, '2026-08-08 22:53:27');
INSERT INTO `ai_chat_message` VALUES (2086103503225790465, 2086098557298319362, 'assistant', '抱歉，我现在有点忙，请稍后再试，或直接联系我们的人工客服。', 0, '2026-08-08 22:53:28');
INSERT INTO `ai_chat_message` VALUES (2099655652912140289, 2086098557298319362, 'user', '你好', 0, '2026-09-15 08:24:52');
INSERT INTO `ai_chat_message` VALUES (2099655654430478338, 2086098557298319362, 'assistant', '抱歉，我现在有点忙，请稍后再试，或直接联系我们的人工客服。', 0, '2026-09-15 08:24:52');
INSERT INTO `ai_chat_message` VALUES (2099655725322604545, 2086098557298319362, 'user', '如何发布技能？', 0, '2026-09-15 08:25:09');
INSERT INTO `ai_chat_message` VALUES (2099655728019542018, 2086098557298319362, 'assistant', '抱歉，我现在有点忙，请稍后再试，或直接联系我们的人工客服。', 0, '2026-09-15 08:25:10');
INSERT INTO `ai_chat_message` VALUES (2099663053736431617, 2086098557298319362, 'user', '如何发布技能？', 0, '2026-09-15 08:54:17');
INSERT INTO `ai_chat_message` VALUES (2099663061340704770, 2086098557298319362, 'assistant', '你好！发布技能很简单：点击首页的「发布技能」按钮，填写「我能提供」和「我想学习」的内容，选择好分类和城市就行。如果想让描述更专业，还可以点击「AI生成描述」来优化哦。', 0, '2026-09-15 08:54:18');
INSERT INTO `ai_chat_message` VALUES (2099677382867210242, 2086098557298319362, 'user', 'AI智能匹配功能是什么？', 0, '2026-09-15 09:51:13');
INSERT INTO `ai_chat_message` VALUES (2099677386939879426, 2086098557298319362, 'assistant', 'AI智能匹配是根据你填写的技能，自动为你推荐合适的交换对象。你可以在技能交换页面看到「AI智能匹配」区域，里面就是为你推荐的匹配结果。', 0, '2026-09-15 09:51:14');
INSERT INTO `ai_chat_message` VALUES (2099758357185900546, 2099758357118791681, 'assistant', '你好！我是Skillon的智能客服，有什么可以帮你的吗？', 0, '2026-09-15 15:12:59');
INSERT INTO `ai_chat_message` VALUES (2099758438182105089, 2099758357118791681, 'user', '如何修改个人信息？', 0, '2026-09-15 15:13:18');
INSERT INTO `ai_chat_message` VALUES (2099758446918840321, 2099758357118791681, 'assistant', '进入「我的」页面，点击头像或编辑按钮就可以修改个人信息啦。如果修改过程中遇到问题，也可以随时告诉我。', 0, '2026-09-15 15:13:20');
INSERT INTO `ai_chat_message` VALUES (2101927789668646913, 2086098557298319362, 'user', '你是谁', 0, '2026-09-21 14:53:32');
INSERT INTO `ai_chat_message` VALUES (2101927795897188353, 2086098557298319362, 'assistant', '我是Skillon技能交换平台的智能客服，专门帮你解答使用平台时遇到的问题。有什么需要帮忙的吗？', 0, '2026-09-21 14:53:33');
INSERT INTO `ai_chat_message` VALUES (2114175670081363969, 2086098557298319362, 'user', '你好', 0, '2026-10-25 10:02:14');
INSERT INTO `ai_chat_message` VALUES (2114175675173249026, 2086098557298319362, 'assistant', '你好！有什么可以帮你的吗？', 0, '2026-10-25 10:02:15');
INSERT INTO `ai_chat_message` VALUES (2114175702633357313, 2086098557298319362, 'user', '如何发布技能？', 0, '2026-10-25 10:02:22');
INSERT INTO `ai_chat_message` VALUES (2114175707012210689, 2086098557298319362, 'assistant', '点击首页的「发布技能」按钮，填写「我能提供」和「我想学习」的内容，选择分类和城市即可。还可以点击「AI生成描述」来优化内容哦。', 0, '2026-10-25 10:02:23');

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
) ENGINE = InnoDB AUTO_INCREMENT = 2099758357118791682 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = 'AI客服会话表' ROW_FORMAT = Dynamic;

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
INSERT INTO `ai_chat_session` VALUES (2086098557298319362, 3, 0, 0, '2026-08-08 22:33:49', '2026-08-08 22:33:49');
INSERT INTO `ai_chat_session` VALUES (2099758357118791681, 4, 0, 0, '2026-09-15 15:12:59', '2026-09-15 15:12:59');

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
) ENGINE = InnoDB AUTO_INCREMENT = 2114238331141849090 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '聊天会话表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_conversation
-- ----------------------------
INSERT INTO `chat_conversation` VALUES (2044468067927879681, 3, 4, 1, 0, '2026-04-16 01:29:06', '2026-10-13 09:39:10');
INSERT INTO `chat_conversation` VALUES (2044659629903384578, 3, 1, 1, 0, '2026-04-16 14:10:18', '2026-04-16 14:23:42');
INSERT INTO `chat_conversation` VALUES (2044702851543404546, 3, 2, 1, 0, '2026-04-16 17:02:03', '2026-09-15 20:01:43');
INSERT INTO `chat_conversation` VALUES (2065721961631219713, 3, 5, 1, 0, '2026-06-13 17:04:30', '2026-06-13 17:04:30');
INSERT INTO `chat_conversation` VALUES (2065721961631219721, 2085561670452207633, 2085561670452207641, 1, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_conversation` VALUES (2065721961631219722, 2085561670452207634, 2085561670452207633, 1, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_conversation` VALUES (2065721961631219723, 2085561670452207635, 2085561670452207640, 1, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_conversation` VALUES (2065721961631219724, 2085561670452207636, 2085561670452207639, 1, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_conversation` VALUES (2065721961631219725, 2085561670452207637, 2085561670452207633, 1, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_conversation` VALUES (2065721961631219726, 2085561670452207638, 2085561670452207634, 1, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_conversation` VALUES (2113933918518943746, 3, 2085561670452207636, 1, 0, '2026-10-24 18:01:36', '2026-10-24 18:01:43');
INSERT INTO `chat_conversation` VALUES (2113935499238875138, 3, 2085561670452207633, 1, 0, '2026-10-24 18:07:53', '2026-10-24 18:07:53');
INSERT INTO `chat_conversation` VALUES (2114238331141849089, 3, 2085561670452207634, 1, 0, '2026-10-25 14:11:13', '2026-10-25 14:11:22');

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
) ENGINE = InnoDB AUTO_INCREMENT = 2114238365765828610 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '聊天消息表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_message
-- ----------------------------
INSERT INTO `chat_message` VALUES (2044468572708171778, 2044468067927879681, 3, 4, '你好\n', 1, 1, 0, '2026-04-16 01:31:07', '2026-04-16 01:49:41');
INSERT INTO `chat_message` VALUES (2044579600779513857, 2044468067927879681, 4, 3, '你好\n', 1, 1, 0, '2026-04-16 08:52:18', '2026-10-13 09:39:10');
INSERT INTO `chat_message` VALUES (2044581017539907585, 2044468067927879681, 4, 3, '你好\n', 1, 1, 0, '2026-04-16 08:57:56', '2026-10-13 09:39:10');
INSERT INTO `chat_message` VALUES (2044663000920035329, 2044659629903384578, 3, 1, '你好', 1, 0, 0, '2026-04-16 14:23:42', '2026-04-16 14:23:42');
INSERT INTO `chat_message` VALUES (2044703028312346625, 2044702851543404546, 3, 2, '你好\n', 1, 1, 0, '2026-04-16 17:02:45', '2026-04-16 17:02:52');
INSERT INTO `chat_message` VALUES (2045049926122496001, 2044468067927879681, 3, 4, 'e6808a9e-35f3-4906-8d64-841508442d26.jpg', 2, 1, 0, '2026-04-17 16:01:12', '2026-05-14 21:04:32');
INSERT INTO `chat_message` VALUES (2045887935131267073, 2044702851543404546, 3, 2, '你好\n', 1, 1, 0, '2026-04-19 23:31:09', '2026-04-19 23:31:20');
INSERT INTO `chat_message` VALUES (2045889364231303170, 2044702851543404546, 2, 3, '你好\n', 1, 1, 0, '2026-04-19 23:36:50', '2026-10-13 10:48:14');
INSERT INTO `chat_message` VALUES (2065693447334952961, 2044468067927879681, 3, 4, '11', 1, 1, 0, '2026-06-13 15:11:11', '2026-09-15 15:10:41');
INSERT INTO `chat_message` VALUES (2065697547174838273, 2044468067927879681, 3, 4, '😛', 1, 1, 0, '2026-06-13 15:27:29', '2026-09-15 15:10:41');
INSERT INTO `chat_message` VALUES (2099831019149012994, 2044702851543404546, 3, 2, '🤭', 1, 1, 0, '2026-09-15 20:01:43', '2026-09-28 14:38:42');
INSERT INTO `chat_message` VALUES (2109818085274333186, 2044468067927879681, 3, 4, '你好', 1, 0, 0, '2026-10-13 09:26:45', '2026-10-13 09:26:45');
INSERT INTO `chat_message` VALUES (2109821210815119361, 2044468067927879681, 3, 4, '3b2c76a8-d887-45b7-9c60-88e5ebfc2666.jpg', 2, 0, 0, '2026-10-13 09:39:10', '2026-10-13 09:39:10');
INSERT INTO `chat_message` VALUES (2109821210815119377, 2065721961631219721, 2085561670452207633, 2085561670452207641, '你好，我想咨询一下品牌视觉服务的预约安排。', 1, 1, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_message` VALUES (2109821210815119378, 2065721961631219721, 2085561670452207641, 2085561670452207633, '你好，可以先在订单中选择合适的服务时间。', 1, 1, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_message` VALUES (2109821210815119379, 2065721961631219722, 2085561670452207634, 2085561670452207633, '我提交了技能交换申请，方便时请看一下。', 1, 0, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_message` VALUES (2109821210815119380, 2065721961631219722, 2085561670452207633, 2085561670452207634, '收到，我看一下你的技能介绍。', 1, 1, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_message` VALUES (2109821210815119381, 2065721961631219723, 2085561670452207640, 2085561670452207635, '我可以分享手机摄影构图练习。', 1, 0, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_message` VALUES (2109821210815119382, 2065721961631219724, 2085561670452207636, 2085561670452207639, '这周末可以一起练习英语和声乐吗？', 1, 0, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_message` VALUES (2109821210815119383, 2065721961631219725, 2085561670452207637, 2085561670452207633, '我最近在练习插画，也可以交流烘焙。', 1, 1, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_message` VALUES (2109821210815119384, 2065721961631219726, 2085561670452207634, 2085561670452207638, '数据整理练习我准备了一份小表格。', 1, 0, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `chat_message` VALUES (2113933950236270593, 2113933918518943746, 3, 2085561670452207636, '你好', 1, 0, 0, '2026-10-24 18:01:43', '2026-10-24 18:01:43');
INSERT INTO `chat_message` VALUES (2114238365765828609, 2114238331141849089, 3, 2085561670452207634, '你好', 1, 0, 0, '2026-10-25 14:11:22', '2026-10-25 14:11:22');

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
) ENGINE = InnoDB AUTO_INCREMENT = 2114239225208078338 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of collection
-- ----------------------------
INSERT INTO `collection` VALUES (2092964309318037505, 3, 2, '2026-08-27 21:15:51', '2026-08-27 21:15:51');
INSERT INTO `collection` VALUES (2099830718580994065, 2085561670452207636, 26, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `collection` VALUES (2099830718580994066, 2085561670452207640, 27, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `collection` VALUES (2099830718580994067, 2085561670452207634, 28, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `collection` VALUES (2099830718580994068, 2085561670452207637, 30, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `collection` VALUES (2099830718580994069, 2085561670452207638, 33, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `collection` VALUES (2099830718580994070, 2085561670452207633, 34, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `collection` VALUES (2099830718580994071, 2085561670452207639, 35, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `collection` VALUES (2099830718580994072, 2085561670452207636, 36, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `collection` VALUES (2099830718580994073, 2085561670452207635, 37, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `collection` VALUES (2099830718580994074, 2085561670452207635, 38, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `collection` VALUES (2099830718580994075, 2085561670452207634, 39, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `collection` VALUES (2099830718580994076, 2085561670452207633, 40, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `collection` VALUES (2114239225208078337, 3, 1, '2026-10-25 14:14:47', '2026-10-25 14:14:47');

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
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '优惠券表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of coupon
-- ----------------------------
INSERT INTO `coupon` VALUES (4, 1, '1', '1', NULL, 1, 1.00, 1.00, 1, 1, 12, 0, '2026-04-17 19:11:32', '2026-04-29 16:00:00', 3, '2026-04-18 03:11:39', '2026-04-30 08:41:19');
INSERT INTO `coupon` VALUES (5, 1, '1', '1', NULL, 1, 1.00, 1.00, 1, 1, 0, 0, '2026-04-17 19:11:32', '2026-04-18 16:00:00', 3, '2026-04-18 03:12:14', '2026-04-19 18:26:10');
INSERT INTO `coupon` VALUES (6, 1, '1', '1', NULL, 1, 1.00, 1.00, 1, 1, 0, 0, '2026-04-17 19:11:32', '2026-04-18 16:00:00', 3, '2026-04-18 03:12:24', '2026-04-19 18:26:10');
INSERT INTO `coupon` VALUES (7, 1, '平台专享优惠券', '123456', NULL, 1, 12.00, 100.00, 100, 1, 0, 0, '2026-06-11 16:00:00', '2026-06-25 16:00:00', 3, '2026-06-13 19:28:58', '2026-10-24 09:01:10');
INSERT INTO `coupon` VALUES (8, 1, '精选服务体验券', '123456', NULL, 1, 20.00, 100.00, 100, 0, 5, 0, '2026-06-11 16:00:00', '2026-06-19 16:00:00', 3, '2026-06-13 19:40:29', '2026-10-24 09:01:10');
INSERT INTO `coupon` VALUES (9, 1, '满20减10超值优惠券', '1658351', 'coupons/season-thanks.png', 1, 10.00, 20.00, 20, 2, 0, 0, '2026-09-13 16:00:00', '2027-09-13 16:00:00', 2, '2026-09-15 13:35:24', '2026-10-24 15:10:06');
INSERT INTO `coupon` VALUES (13, 5, '设计服务满99减10', 'SKL-DESIGN-10', 'services/UI作品集点评.png', 1, 10.00, 99.00, 1000, 1, 0, 0, '2026-10-17 08:44:26', '2027-01-22 08:44:26', 2, '2026-10-24 08:44:26', '2026-10-24 16:22:50');
INSERT INTO `coupon` VALUES (14, 6, '技能课堂满59减5', 'SKL-CLASS-5', 'coupons/colorful-balloons.png', 1, 5.00, 59.00, 1000, 0, 0, 0, '2026-10-17 08:44:26', '2027-01-22 08:44:26', 2, '2026-10-24 08:44:26', '2026-10-24 15:10:06');
INSERT INTO `coupon` VALUES (15, 6, '已过期体验券', 'SKL-EXPIRED-5', NULL, 1, 5.00, 59.00, 1000, 0, 0, 0, '2026-10-17 08:44:26', '2026-10-23 08:44:26', 3, '2026-10-24 08:44:26', '2026-10-24 09:00:02');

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
) ENGINE = InnoDB AUTO_INCREMENT = 2044810178984468495 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '评价表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of evaluation
-- ----------------------------
INSERT INTO `evaluation` VALUES (2044810178984468482, 2043735430691074049, 3, 1, 5, '非常好', 'e6808a9e-35f3-4906-8d64-841508442d26.jpg', 0, '2026-04-17 00:08:32', '2026-05-14 21:05:44', '感谢认可', '2026-04-17 22:46:45');
INSERT INTO `evaluation` VALUES (2044810178984468490, 2104463972256731180, 2085561670452207639, 36, 5, '讲解清楚，练习安排适合初学者。', NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26', NULL, NULL);
INSERT INTO `evaluation` VALUES (2044810178984468491, 2104463972256731176, 2085561670452207640, 31, 5, '排版建议很实用，修改后页面清晰多了。', NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26', NULL, NULL);
INSERT INTO `evaluation` VALUES (2044810178984468492, 2104463972256731177, 2085561670452207634, 33, 4, '函数和表格整理的讲解比较细致。', NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26', NULL, NULL);
INSERT INTO `evaluation` VALUES (2044810178984468493, 2104463972256731172, 2085561670452207636, 27, 5, '作品集结构建议明确，沟通体验很好。', NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26', NULL, NULL);
INSERT INTO `evaluation` VALUES (2044810178984468494, 2104463972256731174, 2085561670452207633, 29, 5, '菜单信息整理得很清楚，沟通反馈及时。', NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26', NULL, NULL);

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
) ENGINE = InnoDB AUTO_INCREMENT = 2114240140413599747 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '财务记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of finance_record
-- ----------------------------
INSERT INTO `finance_record` VALUES (2044796799393746946, 1, 1, 200.00, 2, 'ORDER1776099472098533AF479', '订单收入', '2026-04-16 23:15:22', '2026-04-16 23:15:22');
INSERT INTO `finance_record` VALUES (2045794450805940225, 1, 2, 100.00, 2, NULL, '提现申请 # 1：审核通过', '2026-04-19 17:19:41', '2026-04-19 17:19:41');
INSERT INTO `finance_record` VALUES (2045847771285618689, 1, 1, 500.00, 2, 'ORDER17760998197724581A4EE', '订单收入', '2026-04-19 20:51:33', '2026-04-19 20:51:33');
INSERT INTO `finance_record` VALUES (2114233233040809985, 1, 1, 500.00, 2, 'ORDER17928376270586180B242', '订单收入', '2026-10-25 13:50:58', '2026-10-25 13:50:58');
INSERT INTO `finance_record` VALUES (2114235851695816705, 1, 3, 500.00, 2, 'ORDER17928376270586180B242', '订单退款', '2026-10-25 14:01:22', '2026-10-25 14:01:22');
INSERT INTO `finance_record` VALUES (2114239994086916098, 1, 1, 190.00, 2, 'ORDER1792908913542B306D174', '订单收入', '2026-10-25 14:17:50', '2026-10-25 14:17:50');
INSERT INTO `finance_record` VALUES (2114240140413599746, 1, 3, 190.00, 2, 'ORDER1792908913542B306D174', '订单退款', '2026-10-25 14:18:25', '2026-10-25 14:18:25');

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
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商家表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of merchant
-- ----------------------------
INSERT INTO `merchant` VALUES (1, 2, '艺术工作室', '张三', '13800138001', 'merchant1@skillon.com', 'http://localhost:8080/api/files/e69c23de-c596-4300-9cab-1ed23ab1bb94.jpg', '专业的艺术设计工作室，提供平面设计、UI设计等服务', 1, 1, 0, '2026-04-12 17:40:38', '2026-04-19 20:11:26', '[{\"name\":\"周一\",\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"isOpen\":true},{\"name\":\"周二\",\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"isOpen\":true},{\"name\":\"周三\",\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"isOpen\":true},{\"name\":\"周四\",\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"isOpen\":true},{\"name\":\"周五\",\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"isOpen\":true},{\"name\":\"周六\",\"startTime\":\"10:00\",\"endTime\":\"16:00\",\"isOpen\":true},{\"name\":\"周日\",\"startTime\":\"10:00\",\"endTime\":\"16:00\",\"isOpen\":false}]', '专业的艺术设计工作室，提供平面设计、UI设计等服务', '北京', 'http://localhost:8080/api/files/867bda64-63d0-4593-bb08-219940f5794c.jpg', 5.00, 1);
INSERT INTO `merchant` VALUES (5, 2085561670452207641, '青禾设计工作室', '林老师', '13900001009', 'seed_shop_01@skillon.test', 'SEED-LICENSE-QH-001', '提供品牌视觉、平面设计和作品集辅导。', 1, 1, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26', '周一至周日 09:00-21:00', NULL, '成都市锦江区春熙路', NULL, 5.00, 3);
INSERT INTO `merchant` VALUES (6, 2085561670452207642, '拾光技能课堂', '周老师', '13900001010', 'seed_shop_02@skillon.test', 'SEED-LICENSE-SG-002', '提供语言、音乐及生活技能的一对一课程。', 1, 1, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26', '周一至周日 09:00-21:00', NULL, '成都市武侯区科华路', NULL, 4.50, 2);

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
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商家余额表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of merchant_balance
-- ----------------------------
INSERT INTO `merchant_balance` VALUES (1, 1, 200.00, 0.00, '2026-04-17 21:11:50');
INSERT INTO `merchant_balance` VALUES (5, 5, 0.00, 0.00, '2026-10-24 08:44:26');
INSERT INTO `merchant_balance` VALUES (6, 6, 0.00, 0.00, '2026-10-24 08:44:26');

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
) ENGINE = InnoDB AUTO_INCREMENT = 2114239994149830659 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '消息表' ROW_FORMAT = Dynamic;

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
INSERT INTO `message` VALUES (2045395257343975425, 1, 2, '您有一个新的订单 ORDER1776495205599683D4973 待处理', 2, 1, 0, '2026-04-18 14:53:26', '2026-09-15 09:09:21');
INSERT INTO `message` VALUES (2045395273986973697, 1, 2, '订单 ORDER1776495205599683D4973 已支付，请及时处理', 2, 1, 0, '2026-04-18 14:53:30', '2026-09-15 09:09:14');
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
INSERT INTO `message` VALUES (2085561749586141186, 1, 1, '您有一个新的订单 ORDER1786071643620B396BBD6 待处理', 2, 0, 0, '2026-08-07 11:00:44', '2026-08-07 11:00:44');
INSERT INTO `message` VALUES (2085567691702726659, 1, 1, '您有一个新的订单 ORDER17860730603209865D94B 待处理', 2, 0, 0, '2026-08-07 11:24:20', '2026-08-07 11:24:20');
INSERT INTO `message` VALUES (2085567692155711489, 1, 1, '订单 ORDER17860730603209865D94B 已支付，请及时处理', 2, 0, 0, '2026-08-07 11:24:20', '2026-08-07 11:24:20');
INSERT INTO `message` VALUES (2085568241601093633, 1, 1, '您有一个新的订单 ORDER17860731914265F8D249E 待处理', 2, 0, 0, '2026-08-07 11:26:31', '2026-08-07 11:26:31');
INSERT INTO `message` VALUES (2085568242121187329, 1, 1, '订单 ORDER17860731914265F8D249E 已支付，请及时处理', 2, 0, 0, '2026-08-07 11:26:32', '2026-08-07 11:26:32');
INSERT INTO `message` VALUES (2085568243165569026, 1, 1, '订单 ORDER17860731914265F8D249E 已完成', 2, 0, 0, '2026-08-07 11:26:32', '2026-08-07 11:26:32');
INSERT INTO `message` VALUES (2099830902325063682, 1, 2, 'Order ORDER17894736648177FC34569 paid, please accept it', 2, 1, 0, '2026-09-15 20:01:15', '2026-09-28 14:38:33');
INSERT INTO `message` VALUES (2101939447363321857, 1, 2, 'Order ORDER17899763832052EB120FE paid, please accept it', 2, 1, 0, '2026-09-21 15:39:51', '2026-09-28 14:38:37');
INSERT INTO `message` VALUES (2104461206239072257, 1, 2, 'Order ORDER179057761717708D5342D paid, please accept it', 2, 1, 0, '2026-09-28 14:40:25', '2026-09-28 14:48:07');
INSERT INTO `message` VALUES (2104461547575726082, 1, 2, 'Order ORDER17905777026070B23A80A paid, please accept it', 2, 1, 0, '2026-09-28 14:41:47', '2026-09-28 14:48:05');
INSERT INTO `message` VALUES (2104463816010518529, 1, 2, 'Order ORDER1790578243815156B83C1 paid, please accept it', 2, 1, 0, '2026-09-28 14:50:47', '2026-10-25 13:50:00');
INSERT INTO `message` VALUES (2104464107493675009, 1, 2, 'Order ORDER17905782846998DF7EB5B paid, please accept it', 2, 1, 0, '2026-09-28 14:51:57', '2026-10-25 13:50:00');
INSERT INTO `message` VALUES (2104464107493675017, 2085561670452207641, 2085561670452207633, '订单 ORDER20261024-01 已创建，请查看详情。', 2, 0, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02');
INSERT INTO `message` VALUES (2104464107493675018, 2085561670452207642, 2085561670452207634, '订单 ORDER20261024-02 已支付，请查看详情。', 2, 1, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02');
INSERT INTO `message` VALUES (2104464107493675019, 2085561670452207634, 2085561670452207633, '海报设计交换数据整理收到新申请，请查收。', 3, 0, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02');
INSERT INTO `message` VALUES (2104464107493675020, 2085561670452207640, 2085561670452207635, '瑜伽练习交换摄影技巧已完成互评。', 3, 1, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02');
INSERT INTO `message` VALUES (2104464107493675021, 2085561670452207642, 2085561670452207639, '订单 ORDER20261024-07 已完成并评价。', 2, 0, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02');
INSERT INTO `message` VALUES (2104464107493675022, 2085561670452207641, 2085561670452207633, '欢迎使用 SkillOn，可在个人中心查看订单、申请和收藏。', 1, 0, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02');
INSERT INTO `message` VALUES (2104464107493675023, 2085561670452207642, 2085561670452207633, '订单 ORDER20261024-16 待确认完成。', 2, 0, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02');
INSERT INTO `message` VALUES (2113909133273526273, 1, 2085561670452207641, 'Order ORDER1792830176413067858E9 paid, please accept it', 2, 0, 0, '2026-10-24 16:23:07', '2026-10-24 16:23:07');
INSERT INTO `message` VALUES (2113919207651975169, 1, 2, 'Order ORDER17928321938012145FA70 paid, please accept it', 2, 1, 0, '2026-10-24 17:03:08', '2026-10-25 13:50:00');
INSERT INTO `message` VALUES (2113922996706516994, 1, 2, 'Order ORDER1792832943098C4BDF0CA paid, please accept it', 2, 1, 0, '2026-10-24 17:18:12', '2026-10-25 13:50:00');
INSERT INTO `message` VALUES (2113940703690694657, 1, 2, 'Order ORDER17928376270586180B242 paid, please accept it', 2, 1, 0, '2026-10-24 18:28:34', '2026-10-25 13:49:58');
INSERT INTO `message` VALUES (2114233011657056258, 2, 3, '订单 ORDER17928376270586180B242 已接单，商家将按约定时间提供服务。', 2, 1, 0, '2026-10-25 13:50:05', '2026-10-25 13:50:48');
INSERT INTO `message` VALUES (2114233024244162561, 2, 3, '订单 ORDER17928376270586180B242 已开始服务。', 2, 1, 0, '2026-10-25 13:50:08', '2026-10-25 13:50:47');
INSERT INTO `message` VALUES (2114233049636478977, 2, 3, '订单 ORDER17928376270586180B242 已完成服务，请及时验收。', 2, 1, 0, '2026-10-25 13:50:14', '2026-10-25 13:50:47');
INSERT INTO `message` VALUES (2114233233107918849, 1, 3, '订单 ORDER17928376270586180B242 已完成，感谢您的使用。', 2, 1, 0, '2026-10-25 13:50:58', '2026-10-25 14:01:36');
INSERT INTO `message` VALUES (2114233233191804930, 1, 2, '订单 ORDER17928376270586180B242 已完成', 2, 0, 0, '2026-10-25 13:50:58', '2026-10-25 13:50:58');
INSERT INTO `message` VALUES (2114238491389427714, 1, 2085561670452207634, '您的技能交换 \"前端入门交换吉他教学\" 收到了新的申请，请及时处理。', 3, 0, 0, '2026-10-25 14:11:52', '2026-10-25 14:11:52');
INSERT INTO `message` VALUES (2114238944353288194, 1, 2085561670452207634, '您的技能交换 \"前端入门交换吉他教学\" 收到了新的申请，请及时处理。', 3, 0, 0, '2026-10-25 14:13:40', '2026-10-25 14:13:40');
INSERT INTO `message` VALUES (2114239042969763842, 1, 2085561670452207636, '您对技能交换 \"前端入门交换吉他教学\" 的申请已被接受，请开始进行技能交换。', 3, 0, 0, '2026-10-25 14:14:03', '2026-10-25 14:14:03');
INSERT INTO `message` VALUES (2114239042969763843, 1, 3, '您对技能交换 \"前端入门交换吉他教学\" 的申请已被拒绝。', 3, 0, 0, '2026-10-25 14:14:03', '2026-10-25 14:14:03');
INSERT INTO `message` VALUES (2114239042969763844, 1, 2085561670452207633, '您对技能交换 \"前端入门交换吉他教学\" 的申请已被拒绝。', 3, 0, 0, '2026-10-25 14:14:03', '2026-10-25 14:14:03');
INSERT INTO `message` VALUES (2114239456536526850, 1, 2, 'Order ORDER1792908913542B306D174 paid, please accept it', 2, 0, 0, '2026-10-25 14:15:42', '2026-10-25 14:15:42');
INSERT INTO `message` VALUES (2114239614565318657, 2, 3, '订单 ORDER1792908913542B306D174 已接单，商家将按约定时间提供服务。', 2, 0, 0, '2026-10-25 14:16:19', '2026-10-25 14:16:19');
INSERT INTO `message` VALUES (2114239693929938946, 2, 3, '订单 ORDER1792908913542B306D174 已开始服务。', 2, 0, 0, '2026-10-25 14:16:38', '2026-10-25 14:16:38');
INSERT INTO `message` VALUES (2114239698296209410, 2, 3, '订单 ORDER1792908913542B306D174 已完成服务，请及时验收。', 2, 0, 0, '2026-10-25 14:16:39', '2026-10-25 14:16:39');
INSERT INTO `message` VALUES (2114239994149830657, 1, 3, '订单 ORDER1792908913542B306D174 已完成，感谢您的使用。', 2, 1, 0, '2026-10-25 14:17:50', '2026-10-25 14:21:06');
INSERT INTO `message` VALUES (2114239994149830658, 1, 2, '订单 ORDER1792908913542B306D174 已完成', 2, 0, 0, '2026-10-25 14:17:50', '2026-10-25 14:17:50');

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
  `payment_method` int NULL DEFAULT NULL COMMENT '支付方式： 1-微信，2-支付宝，3-银行卡',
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
  `user_coupon_id` bigint NULL DEFAULT NULL COMMENT 'user coupon record id',
  `original_price` decimal(10, 2) NULL DEFAULT NULL COMMENT 'original service price',
  `discount_amount` decimal(10, 2) NOT NULL DEFAULT 0.00 COMMENT 'discount amount',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `order_no`(`order_no` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  INDEX `merchant_id`(`merchant_id` ASC) USING BTREE,
  INDEX `service_id`(`service_id` ASC) USING BTREE,
  INDEX `idx_status_create_time`(`status` ASC, `create_time` ASC) USING BTREE,
  CONSTRAINT `order_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `order_ibfk_2` FOREIGN KEY (`merchant_id`) REFERENCES `merchant` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `order_ibfk_3` FOREIGN KEY (`service_id`) REFERENCES `service` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2114239338160685058 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '订单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order
-- ----------------------------
INSERT INTO `order` VALUES (2043735430691074049, 'ORDER1776099472098533AF479', 3, 1, 1, 200.00, 6, 2, '2026-04-14 01:02:29', '2026-04-14 00:57:00', NULL, 1, 2, '2', '2', NULL, 0, '2026-04-14 00:57:52', '2026-04-17 00:18:32', '2', '2', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2043736888870219777, 'ORDER17760998197724581A4EE', 3, 1, 2, 500.00, 6, 2, '2026-04-14 01:03:44', '2026-04-14 01:03:00', '2026-04-16 23:44:06', 0, 2, '1', '1', NULL, 0, '2026-04-14 01:03:40', '2026-04-19 20:51:33', '1', '1', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2043888694686453761, 'ORDER1776136013075F0E52B06', 3, 1, 1, 200.00, 9, 2, '2026-04-14 11:10:47', '2026-04-14 11:06:00', NULL, 0, 2, '4', '4', NULL, 0, '2026-04-14 11:06:53', '2026-04-17 00:18:35', '4', '4', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2045131742221729794, 'ORDER17764323787017823B79F', 3, 1, 1, 200.00, 9, 2, '2026-04-17 21:26:23', '2026-04-17 21:26:00', NULL, 0, NULL, '123', '123', NULL, 0, '2026-04-17 21:26:19', '2026-04-18 21:30:00', '123', '123', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2045140947737632770, 'ORDER177643457346254557E0B', 3, 1, 2, 500.00, 9, NULL, NULL, '2026-04-17 22:02:00', NULL, 0, NULL, '2222222222', '2222222222', NULL, 0, '2026-04-17 22:02:53', '2026-04-17 22:40:03', '2222222', '22222222222', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2045382877742403586, 'ORDER1776492254060DB601CEB', 3, 1, 1, 199.00, 9, NULL, NULL, '2026-04-18 14:04:00', NULL, 0, NULL, '1', '1', NULL, 0, '2026-04-18 14:04:14', '2026-04-18 14:40:00', '1', '1', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2046512877081759746, 'ORDER1776761666915578335A9', 3, 1, 1, 200.00, 9, 2, '2026-04-21 16:54:32', '2026-04-21 16:54:00', NULL, 0, NULL, '1', '1', NULL, 0, '2026-04-21 16:54:27', '2026-04-22 17:00:00', '1', '1', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2054757563349102593, 'ORDER17787273532842112DB65', 3, 1, 1, 200.00, 9, NULL, NULL, '2026-05-15 00:00:00', NULL, 0, NULL, '北京市朝阳区', '无', NULL, 0, '2026-05-14 10:55:53', '2026-05-14 11:30:00', '赖宇杰', '15282606949', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2054770215127396354, 'ORDER1778730369724FEC947A6', 3, 1, 1, 200.00, 9, NULL, NULL, '2026-05-15 00:00:00', NULL, 0, NULL, '背景朝阳', '无', NULL, 0, '2026-05-14 11:46:10', '2026-05-14 12:20:00', '赖宇杰', '15282606949', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2054785908493328386, 'ORDER17787341112923585B308', 3, 1, 1, 200.00, 9, NULL, NULL, '2026-05-15 00:00:00', NULL, 0, NULL, '北京朝阳', '无', NULL, 0, '2026-05-14 12:48:31', '2026-05-14 13:20:00', '赖宇杰', '15282606949', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2054792256022986754, 'ORDER177873562467243F26613', 3, 1, 2, 500.00, 9, NULL, NULL, '2026-05-15 00:00:00', NULL, 0, NULL, '北京朝阳市', '无', NULL, 0, '2026-05-14 13:13:45', '2026-05-14 13:50:21', '赖宇杰', '15282606949', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2054809123462615042, 'ORDER1778739646187113C1CEF', 3, 1, 1, 200.00, 9, NULL, NULL, '2026-05-15 00:00:00', NULL, 0, NULL, '成都成华', '无', NULL, 0, '2026-05-14 14:20:46', '2026-05-14 16:21:00', '安之', '15282606949', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2054868219318534145, 'ORDER1778753735732622D1189', 3, 1, 1, 200.00, 9, NULL, NULL, '2026-05-15 00:00:00', NULL, 0, NULL, '北京朝阳', '无', NULL, 0, '2026-05-14 18:15:36', '2026-05-14 18:50:00', '赖宇杰', '15282606949', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2054878370092150785, 'ORDER1778756155868F9C9B67A', 3, 1, 2, 500.00, 9, 2, '2026-05-14 19:11:54', '2026-05-15 00:00:00', NULL, 0, NULL, '成都市', '成都市内，具体地方具体联系', NULL, 0, '2026-05-14 18:55:56', '2026-06-04 15:30:00', '胡钰', '12585206948', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2054882501305352194, 'ORDER17787571408430283268B', 3, 1, 2, 500.00, 9, 3, '2026-05-14 19:12:45', '2026-05-15 00:00:00', NULL, 0, NULL, '成都', '无', NULL, 0, '2026-05-14 19:12:21', '2026-06-04 15:30:00', '胡玉', '12585648965', '2026051422001437460509620196', NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2065766552103321601, 'ORDER17813521007731F8BAE43', 3, 1, 1, 200.00, 9, NULL, NULL, '2026-06-13 20:01:00', NULL, 0, NULL, '北京', '测试UI', NULL, 0, '2026-06-13 20:01:41', '2026-06-13 20:40:00', '弯腰（UI测试）', '15282606949', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2070031098791858177, 'ORDER1782368847927CBB87C1E', 3, 1, 2, 500.00, 9, NULL, NULL, '2026-06-26 00:00:00', NULL, 0, NULL, '1', '1', NULL, 0, '2026-06-25 14:27:28', '2026-06-25 18:02:19', '11', '11', NULL, NULL, NULL, 0.00);
INSERT INTO `order` VALUES (2099830860763705346, 'ORDER17894736648177FC34569', 3, 1, 1, 190.00, 9, 3, '2026-09-15 20:01:15', '2026-09-24 00:00:00', NULL, 0, NULL, '1', '11', NULL, 0, '2026-09-15 20:01:05', '2026-09-21 15:00:00', '1', '1', NULL, 2099830740525592578, 200.00, 10.00);
INSERT INTO `order` VALUES (2101939414463201282, 'ORDER17899763832052EB120FE', 3, 1, 2, 490.00, 9, 3, '2026-09-21 15:39:51', '2026-09-22 00:00:00', NULL, 0, NULL, '1', '1', NULL, 0, '2026-09-21 15:39:43', '2026-09-28 14:40:00', '1', '1', NULL, 2099830740525592578, 500.00, 10.00);
INSERT INTO `order` VALUES (2104461172533645313, 'ORDER179057761717708D5342D', 3, 1, 1, 200.00, 9, 1, '2026-09-28 14:40:25', '2026-09-29 14:40:00', NULL, 0, NULL, '1', '1', NULL, 0, '2026-09-28 14:40:17', '2026-10-02 19:50:00', '1', '1', NULL, NULL, 200.00, 0.00);
INSERT INTO `order` VALUES (2104461530819481601, 'ORDER17905777026070B23A80A', 3, 1, 1, 200.00, 9, 3, '2026-09-28 14:41:47', '2026-09-29 00:00:00', NULL, 0, NULL, '2', '2', NULL, 0, '2026-09-28 14:41:43', '2026-10-02 19:50:00', '2', '2', NULL, NULL, 200.00, 0.00);
INSERT INTO `order` VALUES (2104461602382696449, 'ORDER179057771967719B4D2EB', 3, 1, 1, 200.00, 9, NULL, NULL, '2026-09-29 00:00:00', NULL, 0, NULL, '3', '3', NULL, 0, '2026-09-28 14:42:00', '2026-09-28 15:20:00', '3', '3', NULL, NULL, 200.00, 0.00);
INSERT INTO `order` VALUES (2104463800751640577, 'ORDER1790578243815156B83C1', 3, 1, 1, 200.00, 9, 3, '2026-09-28 14:50:47', '2026-09-29 00:00:00', NULL, 0, NULL, '4', '4', NULL, 0, '2026-09-28 14:50:44', '2026-10-02 19:50:00', '4', '4', NULL, NULL, 200.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731138, 'ORDER17905782846998DF7EB5B', 3, 1, 1, 200.00, 9, 1, '2026-09-28 14:51:57', '2026-09-29 00:00:00', NULL, 0, NULL, '5', '5', NULL, 0, '2026-09-28 14:51:25', '2026-10-02 19:50:00', '5', '5', NULL, NULL, 200.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731170, 'ORDER20261024-04', 2085561670452207636, 5, 26, 99.00, 3, 1, '2026-10-24 08:34:26', '2026-10-26 08:44:26', NULL, 0, 1, '成都市锦江区', '订单商家已接单，待开始服务', NULL, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02', '许清和', '13900001004', NULL, NULL, 99.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731171, 'ORDER20261024-14', 2085561670452207633, 5, 26, 99.00, 3, 1, '2026-10-24 08:34:26', '2026-10-26 08:44:26', NULL, 0, 1, '成都市锦江区', '订单待服务', NULL, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02', '林小满', '13900001001', NULL, NULL, 99.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731172, 'ORDER20261024-12', 2085561670452207636, 5, 27, 159.00, 6, 1, '2026-10-22 08:44:26', '2026-10-23 08:44:26', '2026-10-23 20:44:26', 1, 1, '成都市锦江区', '订单已完成并评价', NULL, 0, '2026-10-21 08:44:26', '2026-10-24 09:00:02', '许清和', '13900001004', NULL, NULL, 159.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731173, 'ORDER20261024-01', 2085561670452207633, 5, 28, 129.00, 9, NULL, NULL, '2026-10-26 08:44:26', NULL, 0, 1, '成都市锦江区', '订单待支付', NULL, 0, '2026-10-24 08:44:26', '2026-10-24 09:20:00', '林小满', '13900001001', NULL, NULL, 129.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731174, 'ORDER20261024-18', 2085561670452207633, 5, 29, 199.00, 6, 1, '2026-10-22 08:44:26', '2026-10-23 08:44:26', '2026-10-23 20:44:26', 1, 1, '成都市锦江区', '订单已完成并评价', NULL, 0, '2026-10-21 08:44:26', '2026-10-24 09:00:02', '林小满', '13900001001', NULL, NULL, 199.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731175, 'ORDER20261024-17', 2085561670452207633, 5, 30, 119.00, 6, 1, '2026-10-22 08:44:26', '2026-10-23 08:44:26', '2026-10-23 20:44:26', 0, 1, '成都市锦江区', '订单已完成待评价', NULL, 0, '2026-10-21 08:44:26', '2026-10-24 09:00:02', '林小满', '13900001001', NULL, NULL, 119.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731176, 'ORDER20261024-08', 2085561670452207640, 5, 31, 79.00, 6, 1, '2026-10-22 08:44:26', '2026-10-23 08:44:26', '2026-10-23 20:44:26', 1, 1, '成都市锦江区', '订单已完成并评价', NULL, 0, '2026-10-21 08:44:26', '2026-10-24 09:00:02', '陆嘉树', '13900001008', NULL, NULL, 79.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731177, 'ORDER20261024-10', 2085561670452207634, 6, 33, 139.00, 6, 1, '2026-10-22 08:44:26', '2026-10-23 08:44:26', '2026-10-23 20:44:26', 1, 1, '成都市锦江区', '订单已完成并评价', NULL, 0, '2026-10-21 08:44:26', '2026-10-24 09:00:02', '周予安', '13900001002', NULL, NULL, 139.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731178, 'ORDER20261024-03', 2085561670452207635, 6, 34, 109.00, 9, 1, '2026-10-24 08:34:26', '2026-10-26 08:44:26', NULL, 0, 1, '成都市锦江区', '订单待商家接单', NULL, 0, '2026-10-24 08:44:26', '2026-10-25 08:40:00', '陈知夏', '13900001003', NULL, NULL, 109.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731179, 'ORDER20261024-11', 2085561670452207635, 6, 35, 119.00, 1, 1, '2026-10-24 08:34:26', '2026-10-26 08:44:26', NULL, 0, 1, '成都市锦江区', '订单已支付', NULL, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02', '陈知夏', '13900001003', NULL, NULL, 119.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731180, 'ORDER20261024-07', 2085561670452207639, 6, 36, 129.00, 6, 1, '2026-10-22 08:44:26', '2026-10-23 08:44:26', '2026-10-23 20:44:26', 1, 1, '成都市锦江区', '订单已完成并评价', NULL, 0, '2026-10-21 08:44:26', '2026-10-24 09:00:02', '宋以宁', '13900001007', NULL, NULL, 129.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731181, 'ORDER20261024-06', 2085561670452207638, 6, 37, 59.00, 5, 1, '2026-10-22 08:44:26', '2026-10-23 08:44:26', '2026-10-23 20:44:26', 0, 1, '成都市锦江区', '订单待用户确认完成', NULL, 0, '2026-10-21 08:44:26', '2026-10-24 09:00:02', '顾星河', '13900001006', NULL, NULL, 59.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731182, 'ORDER20261024-16', 2085561670452207633, 6, 37, 59.00, 5, 1, '2026-10-22 08:44:26', '2026-10-23 08:44:26', '2026-10-23 20:44:26', 0, 1, '成都市锦江区', '订单待确认完成', NULL, 0, '2026-10-21 08:44:26', '2026-10-24 09:00:02', '林小满', '13900001001', NULL, NULL, 59.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731183, 'ORDER20261024-09', 2085561670452207633, 6, 38, 79.00, 9, NULL, NULL, '2026-10-26 08:44:26', NULL, 0, 1, '成都市锦江区', '订单已取消', NULL, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02', '林小满', '13900001001', NULL, NULL, 79.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731184, 'ORDER20261024-05', 2085561670452207637, 6, 39, 69.00, 4, 1, '2026-10-22 08:44:26', '2026-10-23 08:44:26', NULL, 0, 1, '成都市锦江区', '订单服务进行中', NULL, 0, '2026-10-21 08:44:26', '2026-10-24 09:00:02', '唐可心', '13900001005', NULL, NULL, 69.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731185, 'ORDER20261024-15', 2085561670452207633, 6, 39, 69.00, 4, 1, '2026-10-22 08:44:26', '2026-10-23 08:44:26', NULL, 0, 1, '成都市锦江区', '订单服务中', NULL, 0, '2026-10-21 08:44:26', '2026-10-24 09:00:02', '林小满', '13900001001', NULL, NULL, 69.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731186, 'ORDER20261024-02', 2085561670452207634, 6, 40, 89.00, 1, 1, '2026-10-24 08:34:26', '2026-10-26 08:44:26', NULL, 0, 1, '成都市锦江区', '订单已支付，待商家接单', NULL, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02', '周予安', '13900001002', NULL, NULL, 89.00, 0.00);
INSERT INTO `order` VALUES (2104463972256731187, 'ORDER20261024-13', 2085561670452207633, 6, 40, 89.00, 9, 1, '2026-10-24 08:34:26', '2026-10-26 08:44:26', NULL, 0, 1, '成都市锦江区', '订单待接单', NULL, 0, '2026-10-24 08:44:26', '2026-10-25 08:40:00', '林小满', '13900001001', NULL, NULL, 89.00, 0.00);
INSERT INTO `order` VALUES (2113909090697146370, 'ORDER1792830176413067858E9', 3, 5, 29, 189.00, 2, 1, '2026-10-24 16:23:06', '2026-10-25 00:00:00', NULL, 0, NULL, '北京朝阳市朝阳区花园公寓', '', NULL, 0, '2026-10-24 16:22:56', '2026-10-24 16:23:06', '赖宇杰', '15282606949', NULL, 2113909064986062850, 199.00, 10.00);
INSERT INTO `order` VALUES (2113909331429224450, 'ORDER1792830233815F1065B0A', 3, 1, 2, 500.00, 9, NULL, NULL, '2026-10-25 00:00:00', NULL, 0, NULL, '1', '', NULL, 0, '2026-10-24 16:23:54', '2026-10-24 17:00:00', '1', '1', NULL, NULL, 500.00, 0.00);
INSERT INTO `order` VALUES (2113917552286015490, 'ORDER17928321938012145FA70', 3, 1, 2, 500.00, 2, 3, '2026-10-24 17:03:08', '2026-10-25 00:00:00', NULL, 0, NULL, '北京市朝阳区阳光公寓', '', NULL, 0, '2026-10-24 16:56:34', '2026-10-24 17:03:08', '赖宇杰', '15254685355', NULL, NULL, 500.00, 0.00);
INSERT INTO `order` VALUES (2113920694998310913, 'ORDER1792832943098C4BDF0CA', 3, 1, 1, 200.00, 2, 3, '2026-10-24 17:18:12', '2026-10-25 00:00:00', NULL, 0, NULL, '1', '', NULL, 0, '2026-10-24 17:09:03', '2026-10-24 17:18:12', '1', '1', NULL, NULL, 200.00, 0.00);
INSERT INTO `order` VALUES (2113940341076336641, 'ORDER17928376270586180B242', 3, 1, 2, 500.00, 8, 3, '2026-10-24 18:28:34', '2026-10-25 00:00:00', '2026-10-25 13:50:14', 0, NULL, '北京市朝阳市', '', NULL, 0, '2026-10-24 18:27:07', '2026-10-25 14:01:22', 'lyj', '15282606949', '2026102422001437460510367476', NULL, 500.00, 0.00);
INSERT INTO `order` VALUES (2114239338160685057, 'ORDER1792908913542B306D174', 3, 1, 1, 190.00, 8, 3, '2026-10-25 14:15:42', '2026-10-26 00:00:00', '2026-10-25 14:16:39', 0, NULL, '北京市', '', NULL, 0, '2026-10-25 14:15:14', '2026-10-25 14:18:25', '赖宇杰', '15282606949', '2026102522001437460510367478', 2099830740525592578, 200.00, 10.00);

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
  `merchant_status` int NULL DEFAULT 0 COMMENT '鍟嗗?鍙嶉?锛?-寰呭弽棣堬紝1-鍚屾剰锛?-鏈夊紓璁',
  `merchant_notes` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '鍟嗗?鍙嶉?璇存槑',
  `merchant_responded_at` datetime NULL DEFAULT NULL COMMENT '鍟嗗?鍙嶉?鏃堕棿',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `refund_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `order` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `refund_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2114240030573166595 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '退款表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of refund
-- ----------------------------
INSERT INTO `refund` VALUES (2114233376448258049, 2113940341076336641, 3, '服务不达标', 1, '管理员审核通过', 0, NULL, NULL, 0, '2026-10-25 13:51:32', '2026-10-25 14:01:22');
INSERT INTO `refund` VALUES (2114240030573166594, 2114239338160685057, 3, '1', 1, '管理员审核通过', 0, NULL, NULL, 0, '2026-10-25 14:17:59', '2026-10-25 14:18:25');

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
) ENGINE = InnoDB AUTO_INCREMENT = 41 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '服务表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service
-- ----------------------------
INSERT INTO `service` VALUES (1, 1, '平面设计服务', 7, '设计,平面', 200.00, 2, '专业的平面设计服务，包括海报、名片、宣传册等', 'ebc28507-d892-442a-9ec0-4f4f99705e3d.jpg', '68154855-f81c-4876-b324-01047dc9c57e.jpg', 1, 15726, 13, 5.00, 0, '2026-04-12 17:40:38', '2026-10-25 14:15:14', 86, 1, 593, 1);
INSERT INTO `service` VALUES (2, 1, 'UI设计服务', 8, '设计,UI', 500.00, 3, '专业的UI设计服务，包括APP界面、网站界面等', '046db07e-f60b-4f17-a953-cb61a3957a9a.jpg', 'eff4749e-4480-4213-9942-36570bf0bbf0.jpg', 1, 6892, 7, 0.00, 0, '2026-04-12 17:40:38', '2026-05-14 21:06:58', 0, 0, 496, 0);
INSERT INTO `service` VALUES (26, 5, 'UI作品集点评', 8, 'UI设计,作品集', 99.00, 45, '针对页面层级、交互说明和作品集表达给出可执行建议。', 'services/UI作品集点评.png', NULL, 1, 94, 2, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', 50, 0, 8, 0);
INSERT INTO `service` VALUES (27, 5, '个人作品集规划', 8, '作品集,求职', 159.00, 75, '帮助明确作品集结构、案例取舍和项目讲述方式。', 'services/个人作品集规划.png', NULL, 1, 42, 1, 5.00, 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', 50, 0, 1, 1);
INSERT INTO `service` VALUES (28, 5, '品牌视觉入门咨询', 7, '品牌设计,平面设计', 129.00, 60, '梳理品牌需求并提供视觉方向建议，适合个人项目与小型团队。', 'services/品牌视觉入门咨询.png', NULL, 1, 105, 0, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', 50, 0, 10, 0);
INSERT INTO `service` VALUES (29, 5, '小店菜单视觉优化', 7, '菜单,视觉设计', 199.00, 90, '围绕菜单信息、阅读动线和基础视觉规范提供建议。', 'services/小店菜单视觉优化.png', NULL, 1, 201, 2, 5.00, 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', 50, 0, 59, 1);
INSERT INTO `service` VALUES (30, 5, '插画基础辅导', 10, '插画,绘画', 119.00, 60, '从构图、配色到线稿练习，按学习者基础安排内容。', 'services/插画基础辅导.png', NULL, 1, 44, 1, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', 50, 0, 1, 0);
INSERT INTO `service` VALUES (31, 5, '海报排版指导', 7, '海报,排版', 79.00, 45, '结合实际需求讲解信息层级、字体搭配和版式调整。', 'services/海报排版辅导.png', NULL, 1, 52, 1, 5.00, 0, '2026-10-24 08:44:26', '2026-10-24 13:10:46', 50, 0, 0, 1);
INSERT INTO `service` VALUES (32, 5, '网页配色与排版建议', 8, '网页设计,配色', 89.00, 45, '结合页面截图优化色彩、间距和文字层级。', 'services/网页配色与排版建议.png', NULL, 1, 28, 0, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', 50, 0, 0, 0);
INSERT INTO `service` VALUES (33, 6, 'Excel数据整理', 26, 'Excel,数据分析', 139.00, 60, '练习表格清洗、常用函数和结果呈现。', 'services/Excel数据整理.png', NULL, 1, 39, 1, 4.00, 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', 50, 0, 2, 1);
INSERT INTO `service` VALUES (34, 6, '吉他和弦入门', 12, '吉他,音乐', 109.00, 60, '认识常用和弦、练习转换，并完成一段简单伴奏。', 'services/吉他和弦入门.png', NULL, 1, 75, 1, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', 50, 0, 0, 0);
INSERT INTO `service` VALUES (35, 6, '基础视频剪辑', 20, '剪辑,短视频', 119.00, 60, '讲解素材整理、节奏剪辑、字幕与导出设置。', 'services/基础视频剪辑.png', NULL, 1, 40, 1, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', 50, 0, 3, 0);
INSERT INTO `service` VALUES (36, 6, '声乐发声基础', 11, '声乐,发声', 129.00, 60, '讲解呼吸与基础发声练习，适合零基础体验。', 'services/声乐发声基础.png', NULL, 1, 62, 1, 5.00, 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', 50, 0, 0, 1);
INSERT INTO `service` VALUES (37, 6, '家庭烘焙答疑', 22, '烘焙,蛋糕', 59.00, 30, '针对配方、烤箱温度和常见失败原因提供在线答疑。', 'services/home-baking.jpg', NULL, 1, 106, 2, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 14:58:06', 50, 0, 46, 0);
INSERT INTO `service` VALUES (38, 6, '手机摄影构图课', 20, '摄影,构图', 79.00, 45, '通过实际场景练习主体选择、构图和自然光运用。', 'services/photography-landscape.jpg', NULL, 1, 43, 0, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 14:58:06', 50, 0, 1, 0);
INSERT INTO `service` VALUES (39, 6, '瑜伽基础体验课', 14, '瑜伽,拉伸', 69.00, 45, '进行基础体式与舒缓拉伸，开始前确认身体状况。', 'services/瑜伽基础体验课.png', NULL, 1, 71, 2, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', 50, 0, 10, 0);
INSERT INTO `service` VALUES (40, 6, '英语口语练习课', 18, '英语,口语', 89.00, 45, '围绕日常主题进行口语练习并提供发音和表达反馈。', 'services/英语口语练习课.png', NULL, 1, 183, 2, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', 50, 0, 52, 0);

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
) ENGINE = InnoDB AUTO_INCREMENT = 2114154400216326147 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '技能交换表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of skill_exchange
-- ----------------------------
INSERT INTO `skill_exchange` VALUES (1, 3, '交换英语学习', '我可以教你中文', '我想学习英语', 1, '1', '北京', '希望找到一个英语母语者，互相学习语言', 0, 4, 20, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-12 17:40:38', '2026-04-30 09:05:30', NULL, 0, 1, 1, 1, 1);
INSERT INTO `skill_exchange` VALUES (2, 3, '交换编程技能', '我可以教你Python', '我想学习Java', 1, '1', '上海', '希望找到一个Java开发者，互相学习编程技能', 1, 4, 12, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-12 17:40:38', '2026-04-30 09:05:20', NULL, 1, 1, 1, 1, 1);
INSERT INTO `skill_exchange` VALUES (3, 3, '绘画', '学习1111111', '学习111111', 1, '1', '北京', '1111111111111学习', 1, 4, 13, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-13 09:07:19', '2026-10-24 08:26:00', NULL, 1, 1, 1, 1, 1);
INSERT INTO `skill_exchange` VALUES (2043520076790460400, 3, '交换英语技能', '会写代码，爱好是摄影', '想学习英语口语和听力', 1, '测试', '北京', '测试', 1, 4, 13, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-13 10:42:07', '2026-10-24 08:26:47', NULL, 1, 1, 1, 1, 1);
INSERT INTO `skill_exchange` VALUES (2044759560735436802, 3, '1', '1', '1', 1, '测试', '北京', '111111', 1, 0, 0, 0, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-16 20:47:23', '2026-04-30 09:05:05', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2045819203365203970, 3, '1', '1', '1', 1, '测试', '广州', '1', 0, 1, 28, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-19 18:58:02', '2026-06-12 21:59:48', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2045908625649610753, 3, '2', '2', '2', 1, '测试1', '广州', '2', 0, 1, 27, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-20 00:53:22', '2026-06-12 21:59:47', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2048623043558309889, 5, '标题信息', '提供的技能信息', '想要的技能信息', 1, '标签信息', '城市信息', '技能描述信息', 0, 1, 139, 1, '545af6fc-ac1f-4bdc-b8ea-362742b3e0af.jpg', 0, '2026-04-27 12:39:29', '2026-06-12 21:31:02', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2049762318194630658, 3, '蛋糕烹饪', '我会基础的蛋糕烹饪', '想学习吉他基础验证', 5, '烹饪,蛋糕', '广州', '你好！我是广州的烘焙爱好者，熟练掌握基础的蛋糕烹饪技巧，包括海绵蛋糕、戚风蛋糕和奶油裱花的制作。我能根据需求调整配方，确保口感松软、甜度适中，并乐于分享家庭烘焙中的小窍门，比如如何避免蛋糕塌陷或让奶油更顺滑。我期待通过线上视频或图文教程，与你交流蛋糕制作经验，并帮助你从零开始掌握基础烘焙。\n\n同时，我正积极学习吉他基础验证，希望掌握正确的持琴姿势、基础和弦转换以及简单的弹唱技巧。我偏爱线上学习方式，可以灵活安排时间，并愿意认真练习、反馈进度。如果你有吉他教学经验，无论是古典还是民谣风格，我都乐于接受指导。让我们在技能交换中共同成长，用蛋糕的甜蜜换取吉他的旋律！', 0, 1, 50, 0, '545ac101-b37b-4301-800e-9c9596dc204c.jpg', 0, '2026-04-30 16:06:34', '2026-04-30 16:06:34', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673793, 3, '交换画画技能', '吉他', '画画', 1, '', '成都', '我可以教你吉他，从基础和弦到简单弹唱，有耐心、讲方法。想找一位会画画的朋友线下交换，零基础想学素描或水彩，希望从基础开始。诚意交换，时间地点可商量。', 0, 1, 7, 0, 'skills/交换画画技能.png', 0, '2026-09-15 20:04:15', '2026-10-24 13:07:52', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673825, 2085561670452207633, '用平面设计交换英语口语', '海报排版与基础品牌视觉', '日常英语口语练习', 7, '设计,英语', '成都', '我可以分享设计思路并一起完成练习，希望找到固定交流伙伴。', 0, 3, 75, 2, 'skills/平面设计交换英语口语.jpg', 0, '2026-10-24 08:44:26', '2026-10-24 13:10:46', '2026-10-23 08:44:26', 0, 1, 1, 0, 1);
INSERT INTO `skill_exchange` VALUES (2099831662240673826, 2085561670452207634, '前端入门交换吉他教学', 'HTML、CSS和基础JavaScript', '吉他基础和弦', 24, '编程,音乐', '成都', '可从页面结构和简单交互开始交流，每周安排一次线上练习。', 1, 2, 67, 3, 'skills/前端入门交换吉他教学.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673827, 2085561670452207635, '瑜伽练习交换摄影技巧', '基础瑜伽与拉伸动作', '手机摄影构图', 14, '瑜伽,摄影', '重庆', '适合初学者互相练习，具体动作会根据身体情况调整。', 0, 4, 54, 1, 'skills/瑜伽练习交换摄影技巧.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', '2026-10-23 08:44:26', 1, 1, 1, 1, 1);
INSERT INTO `skill_exchange` VALUES (2099831662240673828, 2085561670452207636, '英语交流交换声乐练习', '英语会话与发音纠正', '基础声乐与呼吸练习', 18, '英语,声乐', '广州', '通过主题对话和短练习互相反馈，时间可协商。', 0, 1, 53, 1, 'skills/英语交流交换声乐练习.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673829, 2085561670452207637, '烘焙交流交换插画入门', '家庭烘焙与蛋糕装饰', '数字插画基础', 22, '烘焙,插画', '深圳', '可以分享配方和失败经验，希望学习人物与食物插画。', 1, 1, 45, 1, 'skills/烘焙交流交换插画入门.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673830, 2085561670452207638, '数据分析交换UI设计', 'Excel整理与基础数据分析', 'UI布局与原型设计', 26, '数据,UI', '杭州', '我能带着真实的小数据集练习，也希望学习界面设计。', 0, 2, 41, 1, 'skills/数据分析交换UI设计.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673831, 2085561670452207639, '舞蹈练习交换英语会话', '街舞基础动作与节奏练习', '英语日常对话', 13, '舞蹈,英语', '成都', '节奏和口语都可以从入门内容开始，支持线上交流。', 0, 1, 38, 0, 'skills/舞蹈练习交换英语会话.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673832, 2085561670452207640, '摄影构图交换视频剪辑', '手机摄影与自然光构图', '短视频剪辑流程', 20, '摄影,剪辑', '上海', '可以一起完成一组拍摄练习，再交流素材剪辑。', 1, 1, 35, 1, 'skills/摄影构图交换视频剪辑.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673833, 2085561670452207633, '海报设计交换数据整理', '活动海报和基础排版', 'Excel表格清理', 7, '平面设计,Excel', '成都', '用一次设计指导交换一次表格整理指导。', 0, 1, 36, 2, 'skills/海报设计交换数据整理.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673834, 2085561670452207634, 'Python基础交换日语入门', 'Python语法与小脚本入门', '日语五十音和基础会话', 24, 'Python,语言', '成都', '以实际小练习为主，双方共同设定每周目标。', 0, 1, 29, 0, 'skills/python基础交换日语入门.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673835, 2085561670452207635, '插画练习交换瑜伽体验', '简单插画与配色建议', '瑜伽基础体式', 10, '插画,瑜伽', '重庆', '帮助对方做一张练习插画，也学习安全的基础拉伸。', 1, 1, 27, 0, 'skills/插画练习交换瑜伽体验.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673836, 2085561670452207636, '吉他弹唱交换网页布局', '民谣吉他弹唱入门', '网页布局和响应式基础', 12, '吉他,前端', '广州', '从入门歌曲和简单页面开始，按双方节奏学习。', 0, 1, 25, 0, 'skills/吉他弹唱交换网页布局.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:24:10', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673837, 2085561670452207637, '烘焙入门交换英语阅读', '基础面包和蛋糕制作', '英文食谱阅读', 22, '烘焙,英语', '深圳', '一起读懂常见食谱表达，再各自完成一道练习。', 0, 1, 23, 0, 'skills/烘焙入门交换英语入门.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:24:10', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673838, 2085561670452207638, 'UI设计交换健身计划', '移动端界面布局与配色', '科学训练动作基础', 8, 'UI,健身', '杭州', '交流一份简单的应用页面方案与初级训练安排。', 0, 1, 21, 0, 'skills/UI设计交换健身计划.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673839, 2085561670452207639, '声乐练习交换舞蹈基础', '基础发声与音准练习', '舞蹈节拍与基础动作', 11, '声乐,舞蹈', '成都', '适合零基础，不涉及高强度训练。', 1, 1, 19, 0, 'skills/声乐练习交换舞蹈基础.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673840, 2085561670452207640, '摄影后期交换平面排版', '手机照片基础调色', '海报版式和字体搭配', 20, '摄影,设计', '上海', '用一组照片和一张海报完成互相点评。', 0, 1, 18, 0, 'skills/摄影后期交换平面编排.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:10:46', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673841, 2085561670452207633, '品牌设计交换基础编程', '品牌标志与色彩搭配建议', '编程思维和网页基础', 7, '品牌,编程', '成都', '从一个小项目练习沟通、拆解需求和迭代。', 1, 3, 16, 1, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02', '2026-10-23 08:44:26', 0, 1, 1, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673842, 2085561670452207634, '数据可视化交换英语口语', '基础图表与数据表达', '职场英语对话', 26, '数据,英语', '成都', '希望围绕真实场景练习，用图表讲清楚一个结论。', 0, 1, 14, 0, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673843, 2085561670452207635, '拉伸训练交换插画点评', '办公室拉伸和基础瑜伽', '插画构图点评', 14, '瑜伽,插画', '重庆', '活动强度较低，可根据个人情况调整或暂停。', 0, 1, 12, 0, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 09:00:02', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2099831662240673844, 2085561670452207636, '英语口语交换吉他练习', '英语对话和语音反馈', '吉他节奏型练习', 18, '英语,吉他', '广州', '双方轮流带练，安排可以提前协商。', 0, 1, 12, 0, 'skills/英语口语交换吉他练习.png', 0, '2026-10-24 08:44:26', '2026-10-24 13:07:52', NULL, 0, 0, 0, 0, 0);
INSERT INTO `skill_exchange` VALUES (2114154400216326146, 3, '学习英语', '我会俄语', '我想学习英语基础发音', 6, '英语,俄语', '成都', '本人俄语母语水平，现居成都，可线上提供俄语基础教学与口语陪练。希望交换英语基础发音指导，从音标和拼读入手，纠正发音习惯。时间灵活，欢迎对俄语感兴趣、愿教英语发音的朋友联系，互相学习，共同进步。', 0, 1, 4, 0, '3723df02-d2ee-4a31-bfce-bfa3ca52dc45.png', 0, '2026-10-25 08:37:42', '2026-10-25 08:45:39', NULL, 0, 0, 0, 0, 0);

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
) ENGINE = InnoDB AUTO_INCREMENT = 2114238944223264771 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '技能交换申请表' ROW_FORMAT = Dynamic;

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
INSERT INTO `skill_exchange_apply` VALUES (2065738100444790801, 2099831662240673825, 2085561670452207634, 2, '2026-10-24 08:44:26', '2026-10-24 08:44:26', '技能方向暂不匹配，本次未通过申请。');
INSERT INTO `skill_exchange_apply` VALUES (2065738100444790802, 2099831662240673825, 2085561670452207636, 1, '2026-10-24 08:44:26', '2026-10-24 08:44:26', '我可以带练英语口语，希望学习平面设计。');
INSERT INTO `skill_exchange_apply` VALUES (2065738100444790803, 2099831662240673826, 2085561670452207636, 1, '2026-10-24 08:44:26', '2026-10-24 08:44:26', '我会一些吉他基础，希望一起练习和弦转换。');
INSERT INTO `skill_exchange_apply` VALUES (2065738100444790804, 2099831662240673827, 2085561670452207640, 1, '2026-10-24 08:44:26', '2026-10-24 08:44:26', '我可以分享手机摄影经验，想学习舒缓瑜伽。');
INSERT INTO `skill_exchange_apply` VALUES (2065738100444790805, 2099831662240673828, 2085561670452207639, 3, '2026-10-24 08:44:26', '2026-10-24 08:44:26', '当前时间安排不合适，已撤回申请。');
INSERT INTO `skill_exchange_apply` VALUES (2065738100444790806, 2099831662240673829, 2085561670452207633, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26', '我想学习插画，也愿意分享海报排版经验。');
INSERT INTO `skill_exchange_apply` VALUES (2065738100444790807, 2099831662240673830, 2085561670452207633, 1, '2026-10-24 08:44:26', '2026-10-24 08:44:26', '可以用实际表格练习数据整理并交换UI点评。');
INSERT INTO `skill_exchange_apply` VALUES (2065738100444790808, 2099831662240673832, 2085561670452207638, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26', '我正在学习视频剪辑，希望和你完成一个小练习。');
INSERT INTO `skill_exchange_apply` VALUES (2065738100444790809, 2099831662240673833, 2085561670452207638, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26', '愿意一起交流设计和数据整理技巧。');
INSERT INTO `skill_exchange_apply` VALUES (2065738100444790810, 2099831662240673833, 2085561670452207634, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26', '我可以分享表格整理方法，希望练习海报排版。');
INSERT INTO `skill_exchange_apply` VALUES (2065738100444790811, 2099831662240673841, 2085561670452207638, 1, '2026-10-24 08:44:26', '2026-10-24 08:44:26', '我会前端编程，可以带练一个小页面。');
INSERT INTO `skill_exchange_apply` VALUES (2114238491188101121, 2099831662240673826, 3, 2, '2026-10-25 14:11:51', '2026-10-25 14:11:51', '我会基础的吉他，想学习自己搭建网站\n');
INSERT INTO `skill_exchange_apply` VALUES (2114238944223264770, 2099831662240673826, 2085561670452207633, 2, '2026-10-25 14:13:39', '2026-10-25 14:13:39', '你好');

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
) ENGINE = InnoDB AUTO_INCREMENT = 2044577995745202184 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '技能交换评价表' ROW_FORMAT = Dynamic;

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
INSERT INTO `skill_exchange_evaluation` VALUES (2044577995745202181, 2099831662240673825, 2085561670452207636, 2085561670452207633, 5, '沟通顺畅，按约定完成了技能交流。', '2026-10-24 08:44:26');
INSERT INTO `skill_exchange_evaluation` VALUES (2044577995745202182, 2099831662240673827, 2085561670452207635, 2085561670452207640, 5, '沟通顺畅，按约定完成了技能交流。', '2026-10-24 08:44:26');
INSERT INTO `skill_exchange_evaluation` VALUES (2044577995745202183, 2099831662240673827, 2085561670452207640, 2085561670452207635, 5, '沟通顺畅，按约定完成了技能交流。', '2026-10-24 08:44:26');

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
) ENGINE = InnoDB AUTO_INCREMENT = 2085561670452207643 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'admin@skillon.com', '13800138000', NULL, '管理员', NULL, NULL, 1, 1, 0, 0, 0.00, 0, '2026-04-12 17:40:38', '2026-07-09 20:56:54');
INSERT INTO `user` VALUES (2, 'merchant1', '$2a$10$QGzRRlnHxyt1qSY8z5iEm.r5QAuNTA2WyGxxNwfXcRMXNk3oAYVJ2', 'merchant1@skillon.com', '13800138001', NULL, '商家1', NULL, NULL, 2, 1, 0, 0, 0.00, 0, '2026-04-12 17:40:38', '2026-04-12 17:47:14');
INSERT INTO `user` VALUES (3, 'vayo', '$2a$10$RFpWSoE/bC8wsWvOiehEvuQVtsthK1TPMcG3auv/LfG9GCL6LQlci', 'user1@skillon.com', '13800138002', '9232c208-ef5f-4cf4-a132-9f5caf647334.jpg', 'vayo', '安之.', '成都', 0, 1, 55, 0, 0.00, 0, '2026-04-12 17:40:38', '2026-05-14 21:06:20');
INSERT INTO `user` VALUES (4, 'user2', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'user2@skillon.com', '13800138006', 'f680d6e6-9b42-499b-9a9f-4f72ab06f4d9.jpg', '用户2', '', '成都', 0, 1, 0, 0, 0.00, 0, '2026-04-14 11:28:38', '2026-05-14 21:06:26');
INSERT INTO `user` VALUES (5, 'user3', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'user3@skillon.com', '13800138003', NULL, '用户3', NULL, '成都', 0, 1, 0, 0, 0.00, 0, '2026-04-15 17:38:25', '2026-04-21 18:00:03');
INSERT INTO `user` VALUES (2065839607055437826, 'merchant2', '$2a$10$gdfid9vFLhz2wQRGSCBGY.DQWVD9x76wwNoqiMe7hIjY6yLLsQurS', '2060903276@qq.com', '15282606949', NULL, NULL, NULL, NULL, 2, 1, 0, 0, 0.00, 0, '2026-06-14 00:51:58', '2026-06-14 01:31:59');
INSERT INTO `user` VALUES (2065840190067888130, '安之', '$2a$10$gO1bQcGzEEWXVkPfZTjob.VKgE5vNMmqBHjyAvtMiWQ5XcCyCPtfK', '206090327@qq.com', '15282606941', NULL, NULL, NULL, NULL, 0, 1, 0, 0, 0.00, 0, '2026-06-14 00:54:17', '2026-06-14 00:54:17');
INSERT INTO `user` VALUES (2085561670452207633, 'seed_user_01', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'seed_user_01@skillon.test', '13900001001', NULL, '林小满', '喜欢分享设计与生活技能。', '成都', 0, 1, 0, 0, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user` VALUES (2085561670452207634, 'seed_user_02', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'seed_user_02@skillon.test', '13900001002', NULL, '周予安', '正在学习编程和数据分析。', '成都', 0, 1, 0, 0, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user` VALUES (2085561670452207635, 'seed_user_03', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'seed_user_03@skillon.test', '13900001003', NULL, '陈知夏', '周末练习瑜伽，也喜欢摄影。', '重庆', 0, 1, 0, 0, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user` VALUES (2085561670452207636, 'seed_user_04', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'seed_user_04@skillon.test', '13900001004', NULL, '许清和', '可以交流英语与吉他。', '广州', 0, 1, 0, 0, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user` VALUES (2085561670452207637, 'seed_user_05', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'seed_user_05@skillon.test', '13900001005', NULL, '唐可心', '热爱烘焙和插画。', '深圳', 0, 1, 0, 0, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user` VALUES (2085561670452207638, 'seed_user_06', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'seed_user_06@skillon.test', '13900001006', NULL, '顾星河', '从事前端开发，乐于交流。', '杭州', 0, 1, 0, 0, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user` VALUES (2085561670452207639, 'seed_user_07', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'seed_user_07@skillon.test', '13900001007', NULL, '宋以宁', '喜欢舞蹈、声乐和运动。', '成都', 0, 1, 0, 0, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user` VALUES (2085561670452207640, 'seed_user_08', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'seed_user_08@skillon.test', '13900001008', NULL, '陆嘉树', '持续学习摄影与视频剪辑。', '上海', 0, 1, 0, 0, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user` VALUES (2085561670452207641, 'seed_shop_01', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'seed_shop_01@skillon.test', '13900001009', NULL, '青禾设计工作室', '提供平面设计与品牌视觉服务。', '成都', 2, 1, 0, 0, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user` VALUES (2085561670452207642, 'seed_shop_02', '$2a$10$t9XGgYOMNwxBPPO3O75fTeNldJr1/9MWg.EcUtKYA52wtDIGEdCb2', 'seed_shop_02@skillon.test', '13900001010', NULL, '拾光技能课堂', '专注语言、音乐与生活技能课程。', '成都', 2, 1, 0, 0, 0.00, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');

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
) ENGINE = InnoDB AUTO_INCREMENT = 2113909064986062851 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户优惠券表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_coupon
-- ----------------------------
INSERT INTO `user_coupon` VALUES (2045220231445491714, 3, 6, '2026-04-18 03:17:56', 2, NULL, NULL, 0, '2026-04-18 03:17:56', '2026-04-19 18:29:46');
INSERT INTO `user_coupon` VALUES (2045222338517008386, 3, 5, '2026-04-18 03:26:19', 1, '2026-04-18 14:04:14', 2045382877742403586, 0, '2026-04-18 03:26:18', '2026-04-18 03:26:18');
INSERT INTO `user_coupon` VALUES (2046889228775256066, 3, 4, '2026-04-22 17:49:56', 2, NULL, NULL, 0, '2026-04-22 17:49:56', '2026-04-30 09:01:13');
INSERT INTO `user_coupon` VALUES (2065760867936403457, 3, 7, '2026-06-13 19:39:06', 2, NULL, NULL, 0, '2026-06-13 19:39:05', '2026-08-08 22:30:08');
INSERT INTO `user_coupon` VALUES (2099784235412434945, 4, 9, '2026-09-15 16:55:48', 0, NULL, NULL, 0, '2026-09-15 16:55:48', '2026-09-15 16:55:48');
INSERT INTO `user_coupon` VALUES (2099830740525592578, 3, 9, '2026-09-15 20:00:36', 1, '2026-10-25 14:15:42', 2114239338160685057, 0, '2026-09-15 20:00:36', '2026-10-25 14:15:42');
INSERT INTO `user_coupon` VALUES (2099830740525592610, 2085561670452207633, 15, '2026-10-24 08:44:26', 2, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592611, 2085561670452207633, 14, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592612, 2085561670452207633, 13, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592613, 2085561670452207634, 15, '2026-10-24 08:44:26', 2, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592614, 2085561670452207634, 14, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592615, 2085561670452207634, 13, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592616, 2085561670452207635, 15, '2026-10-24 08:44:26', 2, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592617, 2085561670452207635, 14, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592618, 2085561670452207635, 13, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592619, 2085561670452207636, 15, '2026-10-24 08:44:26', 2, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592620, 2085561670452207636, 14, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592621, 2085561670452207636, 13, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592622, 2085561670452207637, 15, '2026-10-24 08:44:26', 2, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592623, 2085561670452207637, 14, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592624, 2085561670452207637, 13, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592625, 2085561670452207638, 15, '2026-10-24 08:44:26', 2, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592626, 2085561670452207638, 14, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592627, 2085561670452207638, 13, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592628, 2085561670452207639, 15, '2026-10-24 08:44:26', 2, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592629, 2085561670452207639, 14, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592630, 2085561670452207639, 13, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592631, 2085561670452207640, 15, '2026-10-24 08:44:26', 2, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592632, 2085561670452207640, 14, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2099830740525592633, 2085561670452207640, 13, '2026-10-24 08:44:26', 0, NULL, NULL, 0, '2026-10-24 08:44:26', '2026-10-24 08:44:26');
INSERT INTO `user_coupon` VALUES (2113909064986062850, 3, 13, '2026-10-24 16:22:50', 1, '2026-10-24 16:23:07', 2113909090697146370, 0, '2026-10-24 16:22:50', '2026-10-24 16:23:07');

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
