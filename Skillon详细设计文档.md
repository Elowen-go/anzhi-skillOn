# Skillon 技能服务平台详细设计文档

## 1. 技术架构设计

### 1.1 整体架构

```mermaid
flowchart TD
    subgraph 前端层
        A[用户端] --> B[Vue 3]
        C[商家端] --> B
        D[管理端] --> B
        B --> E[Element Plus]
        B --> F[Pinia]
        B --> G[Vue Router]
        B --> H[Axios]
    end
    
    subgraph 后端层
        I[Spring Boot 3.x] --> J[Spring Security]
        I --> K[MyBatis-Plus]
        I --> L[JWT]
        I --> M[Redis]
        I --> N[Quartz]
    end
    
    subgraph 数据层
        O[MySQL 8.x] --> P[技能交换表]
        O --> Q[技能商城表]
        O --> R[用户表]
        O --> S[订单表]
        O --> T[评价表]
        O --> U[消息表]
        O --> V[分类表]
    end
    
    A --> I
    C --> I
    D --> I
    I --> O
    M --> I
```

### 1.2 技术栈选择

| 分类 | 技术 | 版本 | 选择理由 |
| --- | --- | --- | --- |
| 前端框架 | Vue 3 | 3.5.29 | 响应式数据绑定、组件化开发、虚拟DOM，适合构建复杂的单页应用。 |
| UI组件库 | Element Plus | 2.8.3 | 丰富的组件，适合快速构建企业级应用，与Vue 3兼容性好。 |
| 状态管理 | Pinia | 3.0.4 | 简洁的API，更好的TypeScript支持，模块化设计。 |
| 路由 | Vue Router | 5.0.3 | 官方路由管理器，支持嵌套路由和路由守卫。 |
| HTTP客户端 | Axios | 1.7.3 | 支持拦截器、取消请求，跨浏览器兼容。 |
| 构建工具 | Vite | 7.3.1 | 快速的开发服务器启动和热更新速度。 |
| 图表库 | ECharts | 6.0.0 | 丰富的图表类型，交互性强，支持响应式设计。 |
| 后端框架 | Spring Boot | 3.2.0 | 自动配置、内嵌服务器，简化开发流程。 |
| 安全框架 | Spring Security | 6.1.1 | 完整的安全功能，支持认证和授权。 |
| ORM框架 | MyBatis-Plus | 3.5.10.1 | 简化数据库操作，提供代码生成、分页等功能。 |
| 数据库 | MySQL | 8.0.22 | 稳定可靠，适合存储结构化数据，支持事务。 |
| 缓存 | Redis | 7.0+ | 高性能，适合缓存热点数据和管理会话。 |
| 定时任务 | Quartz | 2.3.2 | 功能强大，支持复杂的调度表达式。 |
| 认证 | JWT | 0.12.6 | 无状态认证，便于系统水平扩展。 |

### 1.3 三端架构设计

#### 1.3.1 用户端
- **功能**：技能交换、技能商城、发布需求、个人中心
- **技术实现**：Vue 3 + Element Plus + Pinia + Vue Router
- **访问路径**：`/user` 前缀

#### 1.3.2 商家端
- **功能**：机构入驻、发布服务、订单管理、收益统计
- **技术实现**：Vue 3 + Element Plus + Pinia + Vue Router
- **访问路径**：`/merchant` 前缀

#### 1.3.3 管理端
- **功能**：用户管理、商家审核、服务审核、订单管理、投诉处理、运营管理
- **技术实现**：Vue 3 + Element Plus + Pinia + Vue Router
- **访问路径**：`/admin` 前缀

## 2. 数据库设计

### 2.1 数据库表结构

#### 2.1.1 用户表 (`user`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 用户ID |
| `username` | `VARCHAR(50)` | `UNIQUE, NOT NULL` | 用户名 |
| `password` | `VARCHAR(255)` | `NOT NULL` | 密码（加密存储） |
| `email` | `VARCHAR(100)` | `UNIQUE` | 邮箱 |
| `phone` | `VARCHAR(20)` | `UNIQUE` | 手机号 |
| `avatar` | `VARCHAR(255)` | | 头像URL |
| `nickname` | `VARCHAR(50)` | | 昵称 |
| `bio` | `VARCHAR(500)` | | 个人简介 |
| `city` | `VARCHAR(50)` | | 所在城市 |
| `role` | `INT` | `NOT NULL, DEFAULT 0` | 角色（0：普通用户，1：商家，2：管理员） |
| `status` | `INT` | `NOT NULL, DEFAULT 1` | 状态（1：正常，0：禁用） |
| `credit_score` | `INT` | `NOT NULL, DEFAULT 0` | 信用积分 |
| `exchange_count` | `INT` | `NOT NULL, DEFAULT 0` | 交换次数 |
| `rating` | `DECIMAL(3,2)` | `NOT NULL, DEFAULT 0` | 平均评分 |
| `is_deleted` | `INT` | `NOT NULL, DEFAULT 0` | 是否删除（0：未删除，1：已删除） |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `update_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

#### 2.1.2 商家表 (`merchant`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 商家ID |
| `user_id` | `BIGINT` | `FOREIGN KEY REFERENCES user(id)` | 关联用户ID |
| `merchant_name` | `VARCHAR(100)` | `NOT NULL` | 商家名称 |
| `contact_name` | `VARCHAR(50)` | `NOT NULL` | 联系人姓名 |
| `contact_phone` | `VARCHAR(20)` | `NOT NULL` | 联系人电话 |
| `contact_email` | `VARCHAR(100)` | `NOT NULL` | 联系人邮箱 |
| `business_license` | `VARCHAR(255)` | `NOT NULL` | 营业执照URL |
| `description` | `VARCHAR(1000)` | | 商家描述 |
| `status` | `INT` | `NOT NULL, DEFAULT 0` | 状态（0：待审核，1：审核通过，2：审核驳回） |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `update_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

#### 2.1.3 分类表 (`category`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 分类ID |
| `name` | `VARCHAR(50)` | `NOT NULL` | 分类名称 |
| `parent_id` | `BIGINT` | `DEFAULT 0` | 父分类ID（0：一级分类） |
| `level` | `INT` | `NOT NULL, DEFAULT 1` | 分类级别（1：一级，2：二级） |
| `sort` | `INT` | `NOT NULL, DEFAULT 0` | 排序权重 |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `update_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

#### 2.1.4 技能交换表 (`skill_exchange`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 交换ID |
| `user_id` | `BIGINT` | `FOREIGN KEY REFERENCES user(id)` | 发布用户ID |
| `title` | `VARCHAR(100)` | `NOT NULL` | 交换标题 |
| `i_can` | `VARCHAR(255)` | `NOT NULL` | 我会的技能 |
| `i_want` | `VARCHAR(255)` | `NOT NULL` | 我想学的技能 |
| `category_id` | `BIGINT` | `FOREIGN KEY REFERENCES category(id)` | 分类ID |
| `tags` | `VARCHAR(255)` | | 标签（逗号分隔） |
| `city` | `VARCHAR(50)` | `NOT NULL` | 所在城市 |
| `description` | `VARCHAR(1000)` | | 详细描述 |
| `learn_type` | `INT` | `NOT NULL, DEFAULT 0` | 学习方式（0：线上，1：线下） |
| `status` | `INT` | `NOT NULL, DEFAULT 1` | 状态（1：发布中，2：已匹配，3：已完成，4：已取消） |
| `view_count` | `INT` | `NOT NULL, DEFAULT 0` | 浏览次数 |
| `apply_count` | `INT` | `NOT NULL, DEFAULT 0` | 申请次数 |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `update_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

#### 2.1.5 技能交换申请表 (`skill_exchange_apply`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 申请ID |
| `exchange_id` | `BIGINT` | `FOREIGN KEY REFERENCES skill_exchange(id)` | 交换ID |
| `applicant_id` | `BIGINT` | `FOREIGN KEY REFERENCES user(id)` | 申请人ID |
| `apply_message` | `VARCHAR(500)` | `NOT NULL` | 申请说明 |
| `status` | `INT` | `NOT NULL, DEFAULT 0` | 状态（0：待处理，1：已接受，2：已拒绝） |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `update_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

#### 2.1.6 服务表 (`service`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 服务ID |
| `merchant_id` | `BIGINT` | `FOREIGN KEY REFERENCES merchant(id)` | 商家ID |
| `title` | `VARCHAR(100)` | `NOT NULL` | 服务标题 |
| `category_id` | `BIGINT` | `FOREIGN KEY REFERENCES category(id)` | 分类ID |
| `tags` | `VARCHAR(255)` | | 标签（逗号分隔） |
| `price` | `DECIMAL(10,2)` | `NOT NULL` | 服务价格 |
| `duration` | `INT` | `NOT NULL` | 服务时长（分钟） |
| `description` | `VARCHAR(1000)` | | 详细描述 |
| `cover_image` | `VARCHAR(255)` | | 封面图片URL |
| `detail_images` | `VARCHAR(1000)` | | 详情图片URL（逗号分隔） |
| `status` | `INT` | `NOT NULL, DEFAULT 0` | 状态（0：待审核，1：审核通过，2：审核驳回，3：已下架） |
| `view_count` | `INT` | `NOT NULL, DEFAULT 0` | 浏览次数 |
| `order_count` | `INT` | `NOT NULL, DEFAULT 0` | 订单次数 |
| `rating` | `DECIMAL(3,2)` | `NOT NULL, DEFAULT 0` | 平均评分 |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `update_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

#### 2.1.7 订单表 (`order`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 订单ID |
| `order_no` | `VARCHAR(50)` | `UNIQUE, NOT NULL` | 订单号 |
| `user_id` | `BIGINT` | `FOREIGN KEY REFERENCES user(id)` | 用户ID |
| `merchant_id` | `BIGINT` | `FOREIGN KEY REFERENCES merchant(id)` | 商家ID |
| `service_id` | `BIGINT` | `FOREIGN KEY REFERENCES service(id)` | 服务ID |
| `price` | `DECIMAL(10,2)` | `NOT NULL` | 订单金额 |
| `status` | `INT` | `NOT NULL, DEFAULT 0` | 状态（0：待支付，1：已支付，2：待接单，3：待服务，4：服务中，5：待验收，6：已完成，7：售后中，8：已退款，9：已取消） |
| `payment_method` | `INT` | | 支付方式（0：微信，1：支付宝） |
| `payment_time` | `DATETIME` | | 支付时间 |
| `service_time` | `DATETIME` | | 服务时间 |
| `service_method` | `INT` | | 服务方式（0：线上会议，1：线下见面，2：资料交付） |
| `service_address` | `VARCHAR(255)` | | 服务地址（线下模式） |
| `remark` | `VARCHAR(500)` | | 备注 |
| `refund_reason` | `VARCHAR(500)` | | 退款原因 |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `update_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

#### 2.1.8 评价表 (`evaluation`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 评价ID |
| `target_id` | `BIGINT` | `NOT NULL` | 评价对象ID（服务ID或用户ID） |
| `target_type` | `INT` | `NOT NULL` | 评价对象类型（0：服务，1：用户） |
| `user_id` | `BIGINT` | `FOREIGN KEY REFERENCES user(id)` | 评价用户ID |
| `rating` | `INT` | `NOT NULL` | 评分（1-5星） |
| `comment` | `VARCHAR(1000)` | | 评价内容 |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 |

#### 2.1.9 消息表 (`message`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 消息ID |
| `user_id` | `BIGINT` | `FOREIGN KEY REFERENCES user(id)` | 接收用户ID |
| `type` | `INT` | `NOT NULL` | 消息类型（0：系统通知，1：订单通知，2：交换通知，3：评价通知，4：投诉通知，5：审核通知） |
| `title` | `VARCHAR(100)` | `NOT NULL` | 消息标题 |
| `content` | `VARCHAR(1000)` | `NOT NULL` | 消息内容 |
| `is_read` | `INT` | `NOT NULL, DEFAULT 0` | 是否已读（0：未读，1：已读） |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 |

#### 2.1.10 聊天记录表 (`chat`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 聊天记录ID |
| `sender_id` | `BIGINT` | `FOREIGN KEY REFERENCES user(id)` | 发送者ID |
| `receiver_id` | `BIGINT` | `FOREIGN KEY REFERENCES user(id)` | 接收者ID |
| `content` | `VARCHAR(1000)` | `NOT NULL` | 聊天内容 |
| `type` | `INT` | `NOT NULL` | 聊天类型（0：技能交换，1：服务） |
| `related_id` | `BIGINT` | `NOT NULL` | 关联ID（交换ID或服务ID） |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 |

#### 2.1.11 退款表 (`refund`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 退款ID |
| `order_id` | `BIGINT` | `FOREIGN KEY REFERENCES order(id)` | 订单ID |
| `user_id` | `BIGINT` | `FOREIGN KEY REFERENCES user(id)` | 用户ID |
| `amount` | `DECIMAL(10,2)` | `NOT NULL` | 退款金额 |
| `reason` | `VARCHAR(500)` | `NOT NULL` | 退款原因 |
| `status` | `INT` | `NOT NULL, DEFAULT 0` | 状态（0：待处理，1：退款成功，2：退款失败） |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `update_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

#### 2.1.12 投诉表 (`complaint`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 投诉ID |
| `complainant_id` | `BIGINT` | `FOREIGN KEY REFERENCES user(id)` | 投诉人ID |
| `accused_id` | `BIGINT` | `FOREIGN KEY REFERENCES user(id)` | 被投诉人ID |
| `type` | `INT` | `NOT NULL` | 投诉类型（0：技能交换，1：服务） |
| `related_id` | `BIGINT` | `NOT NULL` | 关联ID（交换ID或服务ID） |
| `reason` | `VARCHAR(1000)` | `NOT NULL` | 投诉原因 |
| `status` | `INT` | `NOT NULL, DEFAULT 0` | 状态（0：待处理，1：已处理，2：已驳回） |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `update_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

#### 2.1.13 收藏表 (`collection`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 收藏ID |
| `user_id` | `BIGINT` | `FOREIGN KEY REFERENCES user(id)` | 用户ID |
| `service_id` | `BIGINT` | `FOREIGN KEY REFERENCES service(id)` | 服务ID |
| `is_deleted` | `INT` | `NOT NULL, DEFAULT 0` | 是否删除（0：未删除，1：已删除） |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 收藏时间 |
| `update_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

#### 2.1.14 交易记录表 (`transaction`)
| 字段名 | 数据类型 | 约束 | 描述 |
| --- | --- | --- | --- |
| `id` | `BIGINT` | `PRIMARY KEY, AUTO_INCREMENT` | 交易ID |
| `order_id` | `BIGINT` | `FOREIGN KEY REFERENCES order(id)` | 订单ID |
| `user_id` | `BIGINT` | `FOREIGN KEY REFERENCES user(id)` | 用户ID |
| `transaction_type` | `INT` | `NOT NULL` | 交易类型（1：支付，2：退款） |
| `amount` | `DECIMAL(10,2)` | `NOT NULL` | 交易金额 |
| `payment_method` | `INT` | `NOT NULL` | 支付方式（1：微信，2：支付宝） |
| `transaction_status` | `INT` | `NOT NULL` | 交易状态（0：待处理，1：成功，2：失败） |
| `third_party_transaction_id` | `VARCHAR(100)` | | 第三方交易号 |
| `is_deleted` | `INT` | `NOT NULL, DEFAULT 0` | 是否删除（0：未删除，1：已删除） |
| `create_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP` | 创建时间 |
| `update_time` | `DATETIME` | `NOT NULL, DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | 更新时间 |

### 2.2 数据库初始化

#### 2.2.1 初始分类数据

```sql
-- 一级分类
INSERT INTO category (name, parent_id, level, sort) VALUES
('编程开发', 0, 1, 1),
('设计创意', 0, 1, 2),
('语言学习', 0, 1, 3),
('生活技能', 0, 1, 4),
('职场技能', 0, 1, 5),
('其他技能', 0, 1, 6);

-- 二级分类
-- 编程开发
INSERT INTO category (name, parent_id, level, sort) VALUES
('Java', 1, 2, 1),
('Python', 1, 2, 2),
('前端开发', 1, 2, 3),
('后端开发', 1, 2, 4),
('移动开发', 1, 2, 5),
('数据库', 1, 2, 6),
('人工智能', 1, 2, 7),
('区块链', 1, 2, 8);

-- 设计创意
INSERT INTO category (name, parent_id, level, sort) VALUES
('平面设计', 2, 2, 1),
('UI/UX设计', 2, 2, 2),
('网页设计', 2, 2, 3),
('插画设计', 2, 2, 4),
('3D设计', 2, 2, 5),
('视频剪辑', 2, 2, 6),
('摄影', 2, 2, 7),
('动画制作', 2, 2, 8);

-- 语言学习
INSERT INTO category (name, parent_id, level, sort) VALUES
('英语', 3, 2, 1),
('日语', 3, 2, 2),
('韩语', 3, 2, 3),
('法语', 3, 2, 4),
('德语', 3, 2, 5),
('西班牙语', 3, 2, 6),
('俄语', 3, 2, 7),
('其他语言', 3, 2, 8);

-- 生活技能
INSERT INTO category (name, parent_id, level, sort) VALUES
('烹饪', 4, 2, 1),
('手工', 4, 2, 2),
('健身', 4, 2, 3),
('摄影', 4, 2, 4),
('园艺', 4, 2, 5),
('宠物护理', 4, 2, 6),
('理财', 4, 2, 7),
('其他生活技能', 4, 2, 8);

-- 职场技能
INSERT INTO category (name, parent_id, level, sort) VALUES
('职场沟通', 5, 2, 1),
('领导力', 5, 2, 2),
('时间管理', 5, 2, 3),
('项目管理', 5, 2, 4),
('销售技巧', 5, 2, 5),
('演讲技巧', 5, 2, 6),
('简历撰写', 5, 2, 7),
('面试技巧', 5, 2, 8);

-- 其他技能
INSERT INTO category (name, parent_id, level, sort) VALUES
('其他技能1', 6, 2, 1),
('其他技能2', 6, 2, 2),
('其他技能3', 6, 2, 3),
('其他技能4', 6, 2, 4),
('其他技能5', 6, 2, 5),
('其他技能6', 6, 2, 6),
('其他技能7', 6, 2, 7),
('其他技能8', 6, 2, 8);
```

## 3. 前端设计

### 3.1 目录结构

```
Skillon-frontend/
├── public/              # 静态资源
├── src/
│   ├── assets/          # 资源文件
│   ├── components/      # 公共组件
│   │   ├── common/      # 通用组件
│   │   ├── user/        # 用户端组件
│   │   ├── merchant/    # 商家端组件
│   │   └── admin/       # 管理端组件
│   ├── views/           # 页面视图
│   │   ├── common/      # 公共页面
│   │   │   ├── Login.vue
│   │   │   └── Register.vue
│   │   ├── user/        # 用户端页面
│   │   │   ├── Home.vue
│   │   │   ├── SkillExchange.vue
│   │   │   ├── SkillMall.vue
│   │   │   ├── PublishExchange.vue
│   │   │   ├── UserCenter.vue
│   │   │   └── Order.vue
│   │   ├── merchant/    # 商家端页面
│   │   │   ├── Home.vue
│   │   │   ├── PublishService.vue
│   │   │   ├── OrderManage.vue
│   │   │   ├── ServiceManage.vue
│   │   │   └── MerchantCenter.vue
│   │   └── admin/       # 管理端页面
│   │       ├── Home.vue
│   │       ├── UserManage.vue
│   │       ├── MerchantManage.vue
│   │       ├── ServiceManage.vue
│   │       ├── OrderManage.vue
│   │       ├── SkillExchangeManage.vue
│   │       └── SystemManage.vue
│   ├── router/          # 路由配置
│   │   └── index.js
│   ├── store/           # 状态管理
│   │   ├── modules/
│   │   │   ├── user.js
│   │   │   ├── merchant.js
│   │   │   └── admin.js
│   │   └── index.js
│   ├── utils/           # 工具函数
│   │   ├── api.js       # API 调用
│   │   ├── auth.js      # 认证相关
│   │   └── common.js    # 通用工具
│   ├── App.vue          # 根组件
│   └── main.js          # 入口文件
├── index.html
├── package.json
├── vite.config.js
└── README.md
```

### 3.2 路由配置

```javascript
// router/index.js
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  // 公共路由
  {
    path: '/',
    redirect: '/user/home'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/common/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/common/Register.vue')
  },
  
  // 用户端路由
  {
    path: '/user',
    name: 'User',
    component: () => import('../views/user/Home.vue'),
    children: [
      {
        path: 'home',
        name: 'UserHome',
        component: () => import('../views/user/Home.vue')
      },
      {
        path: 'skill-exchange',
        name: 'SkillExchange',
        component: () => import('../views/user/SkillExchange.vue')
      },
      {
        path: 'skill-mall',
        name: 'SkillMall',
        component: () => import('../views/user/SkillMall.vue')
      },
      {
        path: 'publish-exchange',
        name: 'PublishExchange',
        component: () => import('../views/user/PublishExchange.vue')
      },
      {
        path: 'user-center',
        name: 'UserCenter',
        component: () => import('../views/user/UserCenter.vue')
      },
      {
        path: 'order',
        name: 'UserOrder',
        component: () => import('../views/user/Order.vue')
      }
    ]
  },
  
  // 商家端路由
  {
    path: '/merchant',
    name: 'Merchant',
    component: () => import('../views/merchant/Home.vue'),
    children: [
      {
        path: 'home',
        name: 'MerchantHome',
        component: () => import('../views/merchant/Home.vue')
      },
      {
        path: 'publish-service',
        name: 'PublishService',
        component: () => import('../views/merchant/PublishService.vue')
      },
      {
        path: 'order-manage',
        name: 'OrderManage',
        component: () => import('../views/merchant/OrderManage.vue')
      },
      {
        path: 'service-manage',
        name: 'ServiceManage',
        component: () => import('../views/merchant/ServiceManage.vue')
      },
      {
        path: 'merchant-center',
        name: 'MerchantCenter',
        component: () => import('../views/merchant/MerchantCenter.vue')
      }
    ]
  },
  
  // 管理端路由
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/admin/Home.vue'),
    children: [
      {
        path: 'home',
        name: 'AdminHome',
        component: () => import('../views/admin/Home.vue')
      },
      {
        path: 'user-manage',
        name: 'UserManage',
        component: () => import('../views/admin/UserManage.vue')
      },
      {
        path: 'merchant-manage',
        name: 'MerchantManage',
        component: () => import('../views/admin/MerchantManage.vue')
      },
      {
        path: 'service-manage',
        name: 'ServiceManage',
        component: () => import('../views/admin/ServiceManage.vue')
      },
      {
        path: 'order-manage',
        name: 'AdminOrderManage',
        component: () => import('../views/admin/OrderManage.vue')
      },
      {
        path: 'skill-exchange-manage',
        name: 'SkillExchangeManage',
        component: () => import('../views/admin/SkillExchangeManage.vue')
      },
      {
        path: 'system-manage',
        name: 'SystemManage',
        component: () => import('../views/admin/SystemManage.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')
  
  // 公共页面不需要认证
  if (to.path === '/login' || to.path === '/register') {
    next()
    return
  }
  
  // 其他页面需要认证
  if (!token) {
    next('/login')
    return
  }
  
  // 权限检查
  if (to.path.startsWith('/admin') && role !== '2') {
    next('/user/home')
    return
  }
  
  if (to.path.startsWith('/merchant') && role !== '1') {
    next('/user/home')
    return
  }
  
  next()
})

export default router
```

### 3.3 状态管理

```javascript
// store/modules/user.js
import { defineStore } from 'pinia'
import api from '../../utils/api'

export const useUserStore = defineStore('user', {
  state: () => ({
    userInfo: null,
    isLoading: false,
    error: null
  }),
  
  getters: {
    isLoggedIn: (state) => !!state.userInfo
  },
  
  actions: {
    async login(username, password) {
      this.isLoading = true
      this.error = null
      try {
        const response = await api.login(username, password)
        this.userInfo = response.data.user
        localStorage.setItem('token', response.data.token)
        localStorage.setItem('role', response.data.user.role)
        return response
      } catch (err) {
        this.error = err.response.data.message
        throw err
      } finally {
        this.isLoading = false
      }
    },
    
    async register(userData) {
      this.isLoading = true
      this.error = null
      try {
        const response = await api.register(userData)
        return response
      } catch (err) {
        this.error = err.response.data.message
        throw err
      } finally {
        this.isLoading = false
      }
    },
    
    async getUserInfo() {
      this.isLoading = true
      this.error = null
      try {
        const response = await api.getUserInfo()
        this.userInfo = response.data
        return response
      } catch (err) {
        this.error = err.response.data.message
        throw err
      } finally {
        this.isLoading = false
      }
    },
    
    logout() {
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('role')
    }
  }
})
```

### 3.4 API 调用

```javascript
// utils/api.js
import axios from 'axios'

// 创建 axios 实例
const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  (response) => {
    return response
  },
  (error) => {
    if (error.response.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

// API 方法
export default {
  // 用户相关
  login: (username, password) => api.post('/auth/login', { username, password }),
  register: (userData) => api.post('/auth/register', userData),
  getUserInfo: () => api.get('/user/info'),
  
  // 技能交换相关
  getSkillExchanges: (params) => api.get('/skill-exchange', { params }),
  getSkillExchangeById: (id) => api.get(`/skill-exchange/${id}`),
  publishSkillExchange: (data) => api.post('/skill-exchange', data),
  applySkillExchange: (id, data) => api.post(`/skill-exchange/${id}/apply`, data),
  getSkillExchangeApplications: (id) => api.get(`/skill-exchange/${id}/applications`),
  handleApplication: (id, applicationId, status) => api.put(`/skill-exchange/${id}/applications/${applicationId}`, { status }),
  
  // 技能商城相关
  getServices: (params) => api.get('/service', { params }),
  getServiceById: (id) => api.get(`/service/${id}`),
  createOrder: (data) => api.post('/order', data),
  getOrders: (params) => api.get('/order', { params }),
  getOrderById: (id) => api.get(`/order/${id}`),
  updateOrderStatus: (id, status) => api.put(`/order/${id}/status`, { status }),
  
  // 商家相关
  registerMerchant: (data) => api.post('/merchant', data),
  getMerchantInfo: () => api.get('/merchant/info'),
  publishService: (data) => api.post('/service', data),
  getMerchantServices: (params) => api.get('/merchant/services', { params }),
  getMerchantOrders: (params) => api.get('/merchant/orders', { params }),
  
  // 评价相关
  createEvaluation: (data) => api.post('/evaluation', data),
  getEvaluations: (params) => api.get('/evaluation', { params }),
  
  // 消息相关
  getMessages: (params) => api.get('/message', { params }),
  markMessageAsRead: (id) => api.put(`/message/${id}/read`),
  
  // 分类相关
  getCategories: (params) => api.get('/category', { params }),
  
  // 管理端相关
  getUsers: (params) => api.get('/admin/user', { params }),
  updateUserStatus: (id, status) => api.put(`/admin/user/${id}/status`, { status }),
  getMerchants: (params) => api.get('/admin/merchant', { params }),
  updateMerchantStatus: (id, status) => api.put(`/admin/merchant/${id}/status`, { status }),
  getAdminServices: (params) => api.get('/admin/service', { params }),
  updateServiceStatus: (id, status) => api.put(`/admin/service/${id}/status`, { status }),
  getAdminOrders: (params) => api.get('/admin/order', { params }),
  getAdminSkillExchanges: (params) => api.get('/admin/skill-exchange', { params }),
  
  // 交易相关
  getTransactions: (params) => api.get('/transaction', { params }),
  getTransactionById: (id) => api.get(`/transaction/${id}`),
  
  // 文件上传相关
  uploadFile: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/api/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}
```

### 3.5 核心页面设计

#### 3.5.1 登录页面

```vue
<template>
  <div class="login-container">
    <el-card class="login-card">
      <template #header>
        <div class="login-header">
          <h2>Skillon 登录</h2>
        </div>
      </template>
      <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="loginForm.username" placeholder="请输入用户名"></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input type="password" v-model="loginForm.password" placeholder="请输入密码"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleLogin" :loading="loading">登录</el-button>
          <el-button @click="$router.push('/register')">注册</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/modules/user'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  await loginFormRef.value.validate()
  loading.value = true
  try {
    await userStore.login(loginForm.username, loginForm.password)
    const role = localStorage.getItem('role')
    if (role === '2') {
      router.push('/admin/home')
    } else if (role === '1') {
      router.push('/merchant/home')
    } else {
      router.push('/user/home')
    }
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f5f7fa;
}

.login-card {
  width: 400px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.login-header {
  text-align: center;
}
</style>
```

#### 3.5.2 技能交换页面

```vue
<template>
  <div class="skill-exchange-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h2>技能交换广场</h2>
          <el-button type="primary" @click="$router.push('/user/publish-exchange')">发布交换需求</el-button>
        </div>
      </template>
      <el-form :model="searchForm" inline>
        <el-form-item label="我会的技能">
          <el-input v-model="searchForm.iCan" placeholder="请输入技能"></el-input>
        </el-form-item>
        <el-form-item label="我想学的技能">
          <el-input v-model="searchForm.iWant" placeholder="请输入技能"></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="请选择分类">
            <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="searchForm.city" placeholder="请输入城市"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">搜索</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="skillExchanges" style="width: 100%">
        <el-table-column prop="title" label="交换标题" width="200"></el-table-column>
        <el-table-column prop="iCan" label="我会的技能" width="150"></el-table-column>
        <el-table-column prop="iWant" label="我想学的技能" width="150"></el-table-column>
        <el-table-column prop="categoryName" label="分类" width="120"></el-table-column>
        <el-table-column prop="city" label="城市" width="100"></el-table-column>
        <el-table-column prop="viewCount" label="浏览次数" width="100"></el-table-column>
        <el-table-column prop="applyCount" label="申请次数" width="100"></el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button type="primary" size="small" @click="viewDetail(scope.row.id)">查看详情</el-button>
            <el-button size="small" @click="applyExchange(scope.row.id)">申请交换</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      ></el-pagination>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../../utils/api'

const router = useRouter()
const skillExchanges = ref([])
const categories = ref([])
const loading = ref(false)

const searchForm = reactive({
  iCan: '',
  iWant: '',
  categoryId: '',
  city: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loadSkillExchanges = async () => {
  loading.value = true
  try {
    const response = await api.getSkillExchanges({
      ...searchForm,
      page: pagination.current,
      size: pagination.size
    })
    skillExchanges.value = response.data.records
    pagination.total = response.data.total
  } catch (error) {
    console.error('获取技能交换列表失败:', error)
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  try {
    const response = await api.getCategories({ level: 1 })
    categories.value = response.data
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const search = () => {
  pagination.current = 1
  loadSkillExchanges()
}

const handleSizeChange = (size) => {
  pagination.size = size
  loadSkillExchanges()
}

const handleCurrentChange = (current) => {
  pagination.current = current
  loadSkillExchanges()
}

const viewDetail = (id) => {
  router.push(`/user/skill-exchange/${id}`)
}

const applyExchange = (id) => {
  router.push(`/user/skill-exchange/${id}/apply`)
}

onMounted(() => {
  loadCategories()
  loadSkillExchanges()
})
</script>

<style scoped>
.skill-exchange-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
```

## 4. 后端设计

### 4.1 目录结构

```
Skillon-backend/
├── src/
│   ├── main/
│   │   ├── java/com/skillon/
│   │   │   ├── controller/       # 控制器
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── UserController.java
│   │   │   │   ├── SkillExchangeController.java
│   │   │   │   ├── ServiceController.java
│   │   │   │   ├── OrderController.java
│   │   │   │   ├── MerchantController.java
│   │   │   │   ├── EvaluationController.java
│   │   │   │   ├── MessageController.java
│   │   │   │   ├── CategoryController.java
│   │   │   │   ├── RefundController.java
│   │   │   │   ├── CollectionController.java
│   │   │   │   ├── ComplaintController.java
│   │   │   │   ├── ChatController.java
│   │   │   │   ├── FileController.java
│   │   │   │   └── admin/         # 管理端控制器
│   │   │   ├── service/          # 服务层
│   │   │   │   ├── impl/         # 服务实现
│   │   │   │   │   ├── UserServiceImpl.java
│   │   │   │   │   ├── SkillExchangeServiceImpl.java
│   │   │   │   │   ├── ServiceServiceImpl.java
│   │   │   │   │   ├── OrderServiceImpl.java
│   │   │   │   │   ├── MerchantServiceImpl.java
│   │   │   │   │   ├── EvaluationServiceImpl.java
│   │   │   │   │   ├── MessageServiceImpl.java
│   │   │   │   │   └── CategoryServiceImpl.java
│   │   │   │   ├── UserService.java
│   │   │   │   ├── SkillExchangeService.java
│   │   │   │   ├── ServiceService.java
│   │   │   │   ├── OrderService.java
│   │   │   │   ├── MerchantService.java
│   │   │   │   ├── EvaluationService.java
│   │   │   │   ├── MessageService.java
│   │   │   │   └── CategoryService.java
│   │   │   ├── dao/              # 数据访问层
│   │   │   │   ├── UserMapper.java
│   │   │   │   ├── SkillExchangeMapper.java
│   │   │   │   ├── SkillExchangeApplyMapper.java
│   │   │   │   ├── ServiceMapper.java
│   │   │   │   ├── OrderMapper.java
│   │   │   │   ├── MerchantMapper.java
│   │   │   │   ├── EvaluationMapper.java
│   │   │   │   ├── MessageMapper.java
│   │   │   │   └── CategoryMapper.java
│   │   │   ├── entity/           # 实体类
│   │   │   │   ├── User.java
│   │   │   │   ├── SkillExchange.java
│   │   │   │   ├── SkillExchangeApply.java
│   │   │   │   ├── Service.java
│   │   │   │   ├── Order.java
│   │   │   │   ├── Merchant.java
│   │   │   │   ├── Evaluation.java
│   │   │   │   ├── Message.java
│   │   │   │   └── Category.java
│   │   │   ├── utils/            # 工具类
│   │   │   │   ├── JwtUtils.java
│   │   │   │   ├── ResponseUtils.java
│   │   │   │   └── SecurityUtils.java
│   │   │   ├── config/           # 配置类
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   ├── MyBatisPlusConfig.java
│   │   │   │   └── RedisConfig.java
│   │   │   └── SkillonApplication.java    # 应用入口
│   │   └── resources/
│   │       ├── application.yml   # 配置文件
│   │       └── init.sql          # 初始化SQL
│   └── test/                     # 测试代码
├── pom.xml                       # Maven配置
└── README.md                     # 项目说明
```

### 4.2 核心配置

#### 4.2.1 application.yml

```yaml
spring:
  application:
    name: skillon
  datasource:
    url: jdbc:mysql://localhost:3306/skillon?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
  redis:
    host: localhost
    port: 6379
    password:
    database: 0
  quartz:
    job-store-type: memory
    auto-startup: true
    start-delay: 1000
    scheduler-name: skillon-quartz

mybatis-plus:
  mapper-locations: classpath:mapper/*.xml
  type-aliases-package: com.skillon.entity
  configuration:
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl

server:
  port: 8080
  servlet:
    context-path: /api

jwt:
  secret: skillon-secret-key
  expire: 86400

logging:
  level:
    com.skillon: debug
```

#### 4.2.2 SecurityConfig.java

```java
package com.skillon.config;

import com.skillon.utils.JwtUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
            .antMatchers("/auth/**", "/category/**").permitAll()
            .antMatchers("/admin/**").hasRole("ADMIN")
            .antMatchers("/merchant/**").hasRole("MERCHANT")
            .anyRequest().authenticated();
        
        http.addFilterBefore(new JwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
```

### 4.3 核心服务实现

#### 4.3.1 UserServiceImpl.java

```java
package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.dao.UserMapper;
import com.skillon.entity.User;
import com.skillon.service.UserService;
import com.skillon.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    @Override
    public Map<String, Object> login(String username, String password) {
        // 查找用户
        User user = baseMapper.selectOne(new LambdaQueryWrapper<User>()
            .eq(User::getUsername, username));
        
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        
        // 生成JWT
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        
        return result;
    }
    
    @Override
    public void register(User user) {
        // 检查用户名是否已存在
        if (baseMapper.selectOne(new LambdaQueryWrapper<User>()
            .eq(User::getUsername, user.getUsername())) != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (user.getEmail() != null && baseMapper.selectOne(new LambdaQueryWrapper<User>()
            .eq(User::getEmail, user.getEmail())) != null) {
            throw new RuntimeException("邮箱已存在");
        }
        
        // 检查手机号是否已存在
        if (user.getPhone() != null && baseMapper.selectOne(new LambdaQueryWrapper<User>()
            .eq(User::getPhone, user.getPhone())) != null) {
            throw new RuntimeException("手机号已存在");
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(0); // 默认普通用户
        user.setStatus(1); // 默认启用
        user.setCreditScore(0);
        user.setExchangeCount(0);
        user.setRating(0.0);
        
        baseMapper.insert(user);
    }
    
    @Override
    public User getByUsername(String username) {
        return baseMapper.selectOne(new LambdaQueryWrapper<User>()
            .eq(User::getUsername, username));
    }
    
    @Override
    public User getByEmail(String email) {
        return baseMapper.selectOne(new LambdaQueryWrapper<User>()
            .eq(User::getEmail, email));
    }
    
    @Override
    public User getByPhone(String phone) {
        return baseMapper.selectOne(new LambdaQueryWrapper<User>()
            .eq(User::getPhone, phone));
    }
}
```

#### 4.3.2 SkillExchangeServiceImpl.java

```java
package com.skillon.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.skillon.dao.SkillExchangeMapper;
import com.skillon.dao.SkillExchangeApplyMapper;
import com.skillon.entity.SkillExchange;
import com.skillon.entity.SkillExchangeApply;
import com.skillon.service.SkillExchangeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SkillExchangeServiceImpl extends ServiceImpl<SkillExchangeMapper, SkillExchange> implements SkillExchangeService {
    
    @Autowired
    private SkillExchangeApplyMapper skillExchangeApplyMapper;
    
    @Override
    public void publish(SkillExchange skillExchange) {
        skillExchange.setStatus(1);
        skillExchange.setViewCount(0);
        skillExchange.setApplyCount(0);
        baseMapper.insert(skillExchange);
    }
    
    @Override
    public void apply(Long exchangeId, Long applicantId, String applyMessage) {
        // 检查是否已经申请过
        if (skillExchangeApplyMapper.selectOne(new LambdaQueryWrapper<SkillExchangeApply>()
            .eq(SkillExchangeApply::getExchangeId, exchangeId)
            .eq(SkillExchangeApply::getApplicantId, applicantId)) != null) {
            throw new RuntimeException("您已经申请过该交换需求");
        }
        
        // 检查申请数量是否达到上限
        int applyCount = skillExchangeApplyMapper.selectCount(new LambdaQueryWrapper<SkillExchangeApply>()
            .eq(SkillExchangeApply::getExchangeId, exchangeId));
        
        if (applyCount >= 10) {
            throw new RuntimeException("申请人数已达到上限");
        }
        
        // 创建申请
        SkillExchangeApply apply = new SkillExchangeApply();
        apply.setExchangeId(exchangeId);
        apply.setApplicantId(applicantId);
        apply.setApplyMessage(applyMessage);
        apply.setStatus(0);
        skillExchangeApplyMapper.insert(apply);
        
        // 更新申请次数
        SkillExchange exchange = baseMapper.selectById(exchangeId);
        exchange.setApplyCount(exchange.getApplyCount() + 1);
        baseMapper.updateById(exchange);
    }
    
    @Override
    public List<SkillExchangeApply> getApplications(Long exchangeId) {
        return skillExchangeApplyMapper.selectList(new LambdaQueryWrapper<SkillExchangeApply>()
            .eq(SkillExchangeApply::getExchangeId, exchangeId));
    }
    
    @Override
    public void handleApplication(Long exchangeId, Long applicationId, Integer status) {
        // 更新申请状态
        SkillExchangeApply apply = skillExchangeApplyMapper.selectById(applicationId);
        apply.setStatus(status);
        skillExchangeApplyMapper.updateById(apply);
        
        // 如果接受申请，更新交换状态
        if (status == 1) {
            SkillExchange exchange = baseMapper.selectById(exchangeId);
            exchange.setStatus(2); // 已匹配
            baseMapper.updateById(exchange);
        }
    }
    
    @Override
    public List<SkillExchange> getByUserId(Long userId) {
        return baseMapper.selectList(new LambdaQueryWrapper<SkillExchange>()
            .eq(SkillExchange::getUserId, userId));
    }
    
    @Override
    public List<SkillExchange> search(String iCan, String iWant, Long categoryId, String city) {
        LambdaQueryWrapper<SkillExchange> wrapper = new LambdaQueryWrapper<>();
        
        if (iCan != null && !iCan.isEmpty()) {
            wrapper.like(SkillExchange::getICan, iCan);
        }
        
        if (iWant != null && !iWant.isEmpty()) {
            wrapper.like(SkillExchange::getIWant, iWant);
        }
        
        if (categoryId != null) {
            wrapper.eq(SkillExchange::getCategoryId, categoryId);
        }
        
        if (city != null && !city.isEmpty()) {
            wrapper.eq(SkillExchange::getCity, city);
        }
        
        wrapper.eq(SkillExchange::getStatus, 1); // 只显示发布中的
        
        return baseMapper.selectList(wrapper);
    }
    
    @Override
    public List<SkillExchange> getByCity(String city) {
        return baseMapper.selectList(new LambdaQueryWrapper<SkillExchange>()
            .eq(SkillExchange::getCity, city)
            .eq(SkillExchange::getStatus, 1));
    }
}
```

### 4.4 核心控制器

#### 4.4.1 AuthController.java

```java
package com.skillon.controller;

import com.skillon.entity.User;
import com.skillon.service.UserService;
import com.skillon.utils.ResponseUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/login")
    public ResponseUtils login(@RequestParam String username, @RequestParam String password) {
        Map<String, Object> result = userService.login(username, password);
        return ResponseUtils.success(result);
    }
    
    @PostMapping("/register")
    public ResponseUtils register(@RequestBody User user) {
        userService.register(user);
        return ResponseUtils.success("注册成功");
    }
}
```

#### 4.4.2 SkillExchangeController.java

```java
package com.skillon.controller;

import com.skillon.entity.SkillExchange;
import com.skillon.entity.SkillExchangeApply;
import com.skillon.service.SkillExchangeService;
import com.skillon.utils.ResponseUtils;
import com.skillon.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/skill-exchange")
public class SkillExchangeController {
    
    @Autowired
    private SkillExchangeService skillExchangeService;
    
    @PostMapping
    public ResponseUtils publish(@RequestBody SkillExchange skillExchange) {
        skillExchange.setUserId(SecurityUtils.getCurrentUserId());
        skillExchangeService.publish(skillExchange);
        return ResponseUtils.success("发布成功");
    }
    
    @GetMapping
    public ResponseUtils getList(
        @RequestParam(required = false) String iCan,
        @RequestParam(required = false) String iWant,
        @RequestParam(required = false) Long categoryId,
        @RequestParam(required = false) String city,
        @RequestParam(defaultValue = "1") Integer page,
        @RequestParam(defaultValue = "10") Integer size
    ) {
        List<SkillExchange> list = skillExchangeService.search(iCan, iWant, categoryId, city);
        return ResponseUtils.success(list);
    }
    
    @GetMapping("/{id}")
    public ResponseUtils getById(@PathVariable Long id) {
        SkillExchange skillExchange = skillExchangeService.getById(id);
        return ResponseUtils.success(skillExchange);
    }
    
    @PostMapping("/{id}/apply")
    public ResponseUtils apply(@PathVariable Long id, @RequestBody String applyMessage) {
        skillExchangeService.apply(id, SecurityUtils.getCurrentUserId(), applyMessage);
        return ResponseUtils.success("申请成功");
    }
    
    @GetMapping("/{id}/applications")
    public ResponseUtils getApplications(@PathVariable Long id) {
        List<SkillExchangeApply> list = skillExchangeService.getApplications(id);
        return ResponseUtils.success(list);
    }
    
    @PutMapping("/{id}/applications/{applicationId}")
    public ResponseUtils handleApplication(@PathVariable Long id, @PathVariable Long applicationId, @RequestParam Integer status) {
        skillExchangeService.handleApplication(id, applicationId, status);
        return ResponseUtils.success("处理成功");
    }
    
    @GetMapping("/user/list")
    public ResponseUtils getUserList() {
        List<SkillExchange> list = skillExchangeService.getByUserId(SecurityUtils.getCurrentUserId());
        return ResponseUtils.success(list);
    }
}
```

## 5. 核心功能实现方案

### 5.1 技能交换功能

#### 5.1.1 发布交换需求
1. 用户登录后，进入发布交换需求页面
2. 填写基础信息：我会的技能、我想学的技能、技能分类、所在城市、简介说明
3. 填写交换意向：希望获得的技能描述、期望的学习方式（在线/线下）、可投入时间
4. 检查个人信息完整性，提示补充（可选）
5. 提交发布，后端保存数据并返回发布成功

#### 5.1.2 申请交换
1. 用户浏览技能交换广场，找到感兴趣的交换需求
2. 点击"申请交换"按钮，填写申请说明
3. 后端检查是否已经申请过、申请人数是否达到上限
4. 创建申请记录，更新申请次数
5. 通知发布者有新的申请

#### 5.1.3 管理申请
1. 发布者收到申请通知，进入申请列表页面
2. 查看申请者资料、技能水平、信用评分、申请说明
3. 选择接受/拒绝/忽略申请
4. 后端更新申请状态，通知申请者结果
5. 如果接受申请，更新交换状态为已匹配

#### 5.1.4 积分机制
1. 交换完成后，双方进行评价
2. 后端检查交换时长、同一对手限制、评分门槛等防刷分机制
3. 根据评价结果计算积分，更新用户积分和等级
4. 积分可用于置顶交换需求、增加曝光、解锁高级筛选、兑换虚拟徽章

### 5.2 技能商城功能

#### 5.2.1 发布付费服务
1. 商家登录后，进入发布服务页面
2. 填写基础信息：服务名称、服务分类、标签、简介、详细介绍
3. 设置价格与交付：服务价格、服务时长/次数、交付物说明
4. 上传展示内容：封面图片、详情图片/视频、成功案例
5. 提交审核，后端保存数据并返回提交成功
6. 管理员审核通过后，服务上线展示

#### 5.2.2 下单购买
1. 用户浏览技能商城，找到感兴趣的服务
2. 查看服务详情，确认需求
3. 点击"立即购买"按钮，填写订单信息
4. 提交订单，后端生成订单号，返回订单信息
5. 用户选择支付方式，完成支付
6. 后端更新订单状态为已支付，通知商家有新订单

#### 5.2.3 商家接单
1. 商家收到订单通知，进入订单管理页面
2. 查看订单详情，评估是否能按时、按要求完成服务
3. 确认接单或拒绝（需填写原因）
4. 如接单，与用户沟通具体服务时间和方式
5. 后端更新订单状态，通知用户

#### 5.2.4 服务进行中
1. 商家按照约定的时间和方式提供服务
2. 服务过程中，双方可以通过平台沟通
3. 服务完成后，商家申请完成服务
4. 后端更新订单状态为待验收，通知用户

#### 5.2.5 验收评价
1. 用户收到服务完成通知，进入订单详情页面
2. 确认服务是否符合要求
3. 如满意，确认验收，后端更新订单状态为已完成，资金解冻给商家
4. 如不满意，申请售后，后端更新订单状态为售后中，平台介入处理
5. 用户对服务进行评价，后端更新服务评分和商家信用

### 5.3 评价与信用体系

#### 5.3.1 评价功能
1. 服务完成或交换完成后，用户可以对对方进行评价
2. 评价维度包括：专业度、服务态度、响应速度、交付质量、推荐意愿
3. 评价等级为1-5星，支持文字评价
4. 后端保存评价数据，更新被评价方的平均评分

#### 5.3.2 信用等级
1. 信用等级分为：青铜、白银、黄金、钻石四个等级
2. 信用等级根据用户的交换次数、评价质量、投诉记录等综合计算
3. 信用等级影响用户在平台的展示权重和权限
4. 后端定期更新用户信用等级

### 5.4 消息通知系统

#### 5.4.1 消息类型
1. 系统通知：平台公告、活动通知等
2. 订单通知：订单状态变更、支付成功等
3. 交换通知：申请状态变更、交换完成等
4. 评价通知：收到新评价、评价回复等
5. 投诉通知：投诉处理结果、平台介入等
6. 审核通知：商家入驻审核、服务审核等

#### 5.4.2 消息展示
1. 顶部导航栏显示未读消息数量
2. 个人中心提供消息列表页
3. 消息详情页显示消息内容和相关操作

#### 5.4.3 消息触发场景
1. 订单相关：创建订单、支付成功、商家接单、服务完成、申请售后等
2. 交换相关：发布需求、收到申请、申请被接受/拒绝、交换完成等
3. 评价相关：收到评价、评价回复等
4. 系统相关：平台公告、活动通知、账户安全等

### 5.5 三端协同工作

#### 5.5.1 用户端
1. 注册登录：支持手机号、邮箱注册，账号密码、手机验证码登录
2. 技能交换：发布交换需求、申请交换、管理交换、查看交换记录
3. 技能商城：浏览服务、下单购买、管理订单、评价服务
4. 个人中心：查看个人信息、修改个人资料、查看积分和信用等级

#### 5.5.2 商家端
1. 机构入驻：提交入驻申请、上传资质证明、查看审核状态
2. 服务管理：发布服务、管理服务、查看服务统计
3. 订单管理：查看订单、接单/拒单、处理售后、查看收益
4. 商家中心：查看商家信息、修改商家资料、查看信用等级

#### 5.5.3 管理端
1. 用户管理：查看用户列表、修改用户状态、处理用户投诉
2. 商家管理：审核商家入驻、查看商家列表、修改商家状态
3. 服务管理：审核服务、查看服务列表、修改服务状态
4. 订单管理：查看订单列表、处理售后、统计订单数据
5. 技能交换管理：查看交换需求、处理交换争议、统计交换数据
6. 系统管理：发布系统公告、管理分类、查看系统日志

## 6. 部署与运维

### 6.1 部署方案

#### 6.1.1 开发环境
- **前端**：Vite 开发服务器，运行在 http://localhost:3000
- **后端**：Spring Boot 开发服务器，运行在 http://localhost:8080/api
- **数据库**：MySQL 8.0，运行在 localhost:3306
- **缓存**：Redis 7.0+，运行在 localhost:6379

#### 6.1.2 生产环境
- **前端**：Nginx 部署，静态资源缓存
- **后端**：Tomcat 部署，集群负载均衡
- **数据库**：MySQL 8.0，主从复制
- **缓存**：Redis 7.0+，集群部署
- **监控**：ELK 日志系统，Prometheus 监控

### 6.2 运维管理

#### 6.2.1 日志管理
- 后端使用 Logback + SLF4J 记录日志
- 日志级别：DEBUG、INFO、WARN、ERROR
- 日志文件按日期轮转，保留30天
- 关键操作记录详细日志，便于问题排查

#### 6.2.2 监控管理
- 服务器监控：CPU、内存、磁盘、网络
- 应用监控：响应时间、错误率、并发数
- 数据库监控：连接数、查询性能、慢查询
- 缓存监控：命中率、内存使用、连接数

#### 6.2.3 安全管理
- HTTPS 传输加密
- 定期更新依赖包，修复安全漏洞
- 防止 SQL 注入、XSS、CSRF 等攻击
- 定期备份数据，确保数据安全

## 7. 项目特色与创新点

### 7.1 产品特色

1. **双轨并行**：技能交换+商城双模式，满足不同层次需求
2. **信用体系**：完善的信用等级，影响展示权重与权限
3. **可扩展架构**：商家端预留个人入驻能力，支持二期扩展
4. **多元领域**：覆盖6大技能领域，服务类型丰富

### 7.2 技术亮点

1. **三端分离**：用户端/商家端/管理端架构清晰，职责明确
2. **RESTful API**：统一接口规范，前后端分离
3. **权限控制**：细粒度RBAC权限，适应多角色场景
4. **数据可视化**：ECharts图表，清晰直观
5. **可扩展设计**：数据库预留字段，支持功能扩展

### 7.3 毕设价值

1. **完整性**：三端完整功能，涵盖主流技术栈
2. **复杂性**：多角色、多业务、多表关联
3. **实用性**：可落地的项目，有商业价值
4. **展示性**：界面美观，交互流畅，适合答辩

## 8. 项目实施计划

### 8.1 开发阶段

1. **需求分析与设计**：1周
   - 需求分析
   - 技术架构设计
   - 数据库设计

2. **后端开发**：3周
   - 基础架构搭建
   - 核心功能实现
   - API 接口开发
   - 单元测试

3. **前端开发**：3周
   - 基础架构搭建
   - 页面开发
   - 交互实现
   - 响应式适配

4. **集成测试**：1周
   - 前后端集成
   - 功能测试
   - 性能测试
   - 安全测试

5. **部署与优化**：1周
   - 生产环境部署
   - 性能优化
   - 安全加固
   - 文档编写

### 8.2 关键里程碑

1. **后端核心功能完成**：第3周末
2. **前端核心页面完成**：第6周末
3. **集成测试完成**：第7周末
4. **项目交付**：第8周末

## 9. 风险与应对策略

### 9.1 技术风险

| 风险 | 应对策略 |
| --- | --- |
| 技术栈选择不当 | 选择成熟稳定的技术栈，进行充分的技术调研 |
| 性能问题 | 合理设计数据库索引，使用缓存，优化查询 |
| 安全问题 | 实施严格的安全措施，定期进行安全测试 |

### 9.2 业务风险

| 风险 | 应对策略 |
| --- | --- |
| 需求变更 | 建立需求变更管理流程，控制变更范围 |
| 用户体验不佳 | 进行用户测试，收集反馈，持续优化 |
| 运营困难 | 制定运营策略，增加用户粘性 |

### 9.3 项目管理风险

| 风险 | 应对策略 |
| --- | --- |
| 进度延迟 | 制定详细的项目计划，定期检查进度 |
| 资源不足 | 合理分配资源，提前规划 |
| 沟通不畅 | 建立有效的沟通机制，定期召开会议 |

## 10. 总结

Skillon 技能服务平台是一个综合性的技能服务平台，通过创新的"双轨制"服务模式，连接技能需求者与技能服务者，实现技能交换（免费互助）与技能商城（付费专业服务）的有机结合。

项目采用前后端分离架构，前端使用 Vue 3 + Element Plus + Pinia + Vue Router，后端使用 Spring Boot 3.x + Spring Security + MyBatis-Plus + MySQL 8.x + Redis，技术栈成熟稳定，架构设计清晰合理。

项目功能完整，包括用户体系与认证、技能交换、技能商城、订单管理、评价与信用体系、消息通知系统等核心模块，覆盖了技能服务平台的主要业务场景。

通过本项目的实施，不仅可以完成毕业设计的要求，还可以为技能服务行业提供一个可落地的解决方案，具有一定的商业价值和社会意义。