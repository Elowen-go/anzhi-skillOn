# Skillon 技能服务平台

**项目名称：Skillon（Skill + On）**

**——开启技能 · 技能在线**

*Version 1.0 | 2026年度毕业设计项目*

![Build Status](https://img.shields.io/badge/build-passing-brightgreen)
![Version](https://img.shields.io/badge/version-1.0.0-blue)
![License](https://img.shields.io/badge/license-MIT-green)

***

## 目录

1. [项目简介](#项目简介)
2. [技术栈](#技术栈)
3. [项目结构](#项目结构)
4. [快速开始](#快速开始)
5. [功能特性](#功能特性)
6. [开发指南](#开发指南)
7. [部署说明](#部署说明)
8. [常见问题](#常见问题)
9. [贡献指南](#贡献指南)
10. [许可证](#许可证)

> 本地运行环境、搭建步骤、默认账号和注意事项请参阅：[项目运行与搭建说明](项目运行与搭建说明.md)。

***

## 项目简介

Skillon（Skill + On）是一款专注于技能服务的综合性平台，寓意"开启技能、技能在线"。平台致力于连接技能需求者与技能服务者，打造一个集**技能交换（免费互助）**与**技能商城（付费专业服务）**于一体的双向价值平台。

### 核心特色

- **双轨制服务模式**：技能交换（免费互助）+ 技能商城（付费服务）
- **三端架构**：用户端、商家端、管理端
- **完善的评价体系**：基于贝叶斯平均的智能评分
- **安全的交易机制**：资金托管、订单担保
- **实时消息通知**：站内信、订单提醒

***

## 技术栈

### 后端技术栈

- **框架**：Spring Boot 3.2.x
- **持久层**：MyBatis Plus
- **数据库**：MySQL 8.0
- **安全认证**：Spring Security + JWT
- **API文档**：Swagger
- **构建工具**：Maven
- **JDK 版本**：21

### 前端技术栈

- **框架**：Vue 3 + TypeScript
- **UI组件库**：Element Plus
- **路由**：Vue Router 4
- **状态管理**：Pinia
- **HTTP客户端**：Axios
- **构建工具**：Vite

### 其他技术

- **版本控制**：Git
- **包管理**：npm / Maven
- **API设计**：RESTful

***

## 项目结构

```
Skillon/
├── Skillon-backend/         # 后端项目
│   ├── src/
│   │   └── main/
│   │       ├── java/com/skillon/
│   │       │   ├── config/        # 配置类
│   │       │   ├── controller/    # 控制器
│   │       │   ├── entity/        # 实体类
│   │       │   ├── filter/        # 过滤器
│   │       │   ├── mapper/        # 数据访问层
│   │       │   ├── service/       # 业务逻辑层
│   │       │   └── utils/         # 工具类
│   │       └── resources/
│   │           ├── mapper/         # MyBatis映射文件
│   │           ├── application.yml # 配置文件
│   │           └── skillon.sql     # 数据库脚本
│   └── pom.xml
├── Skillon-frontend/        # 前端项目
│   ├── src/
│   │   ├── api/            # API接口
│   │   ├── components/      # 公共组件
│   │   ├── router/          # 路由配置
│   │   ├── stores/          # 状态管理
│   │   ├── types/           # TypeScript类型定义
│   │   ├── views/           # 页面组件
│   │   │   ├── admin/       # 管理端
│   │   │   ├── merchant/    # 商家端
│   │   │   └── user/        # 用户端
│   │   ├── App.vue
│   │   └── main.ts
│   ├── index.html
│   ├── package.json
│   └── vite.config.ts
└── README.md
```

***

## 快速开始

### 环境要求

- **JDK**：21+
- **Node.js**：18+
- **MySQL**：8.0+
- **Maven**：3.6+

### 后端启动

1. 克隆项目

```bash
git clone https://gitee.com/vibe-wave/SkillOn-AnZhi.git
cd Skillon/Skillon-backend
```

1. 配置数据库

编辑 `src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/skillon?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

1. 初始化数据库

```bash
# 执行数据库脚本
mysql -u root -p < src/main/resources/skillon.sql
```

1. 启动后端服务

```bash
mvn clean install
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

### 前端启动

1. 进入前端目录

```bash
cd ../Skillon-frontend
```

1. 安装依赖

```bash
npm install
```

1. 配置环境变量

编辑 `.env.development`：

```
VITE_API_BASE_URL=http://localhost:8080/api
```

1. 启动开发服务器

```bash
npm run dev
```

前端服务将在 `http://localhost:5173` 启动

### 访问平台

- **用户端**：<http://localhost:5173>
- **商家端**：<http://localhost:5173/merchant>
- **管理端**：<http://localhost:5173/admin>
- **API文档**：<http://localhost:8080/swagger-ui.html>

***

## 功能特性

### 用户端功能

- **用户注册登录**：手机号/邮箱注册、密码找回
- **技能交换**：发布交换需求、申请交换、匹配管理
- **技能商城**：浏览服务、下单购买、订单管理
- **个人中心**：个人信息、我的收藏、我的评价
- **消息通知**：站内信、订单提醒
- **评价系统**：服务评价、信用评分

### 商家端功能

- **商家入驻**：资质认证、店铺设置
- **服务管理**：发布服务、服务上下架
- **订单管理**：接单处理、订单跟踪
- **营销工具**：优惠券、促销活动
- **财务管理**：资金明细、提现申请
- **数据统计**：经营数据、业绩分析

### 管理端功能

- **用户管理**：用户审核、账号管理
- **商家管理**：商家入驻审核、店铺管理
- **服务审核**：服务内容审核、违规处理
- **订单管理**：订单监控、纠纷处理
- **财务管理**：资金流水、提现审核
- **数据统计**：平台数据、报表分析
- **系统配置**：系统参数、分类管理

***

## 开发指南

### 后端开发规范

#### 代码结构

```
com.skillon/
├── config/          # 配置类
├── controller/      # 控制器层
├── entity/          # 实体类
├── filter/          # 过滤器
├── mapper/          # 数据访问层
├── service/         # 业务逻辑层
│   └── impl/        # 业务实现
└── utils/           # 工具类
```

#### API接口规范

- 使用RESTful风格
- 统一响应格式：

```java
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

#### 数据库操作

- 使用MyBatis Plus进行CRUD操作
- 复杂查询使用XML映射文件

### 前端开发规范

#### 组件命名

- 页面组件：大驼峰命名，如 `UserProfile.vue`
- 公共组件：大驼峰命名，如 `ServiceCard.vue`

#### API调用

统一使用 `src/api` 目录下的API模块：

```typescript
import { userApi } from '@/api/user'

const userInfo = await userApi.getUserInfo()
```

#### 类型定义

TypeScript类型定义统一放在 `src/types/index.ts`

#### 路由配置

路由配置在 `src/router/index.ts`，按用户角色分模块

### Git分支管理

- `main`：主分支，用于生产环境
- `develop`：开发分支，用于日常开发
- `feature/*`：功能分支
- `hotfix/*`：热修复分支

***

## 部署说明

### 后端部署

1. 打包项目

```bash
cd Skillon-backend
mvn clean package
```

1. 运行JAR包

```bash
java -jar target/skillon-backend.jar --spring.profiles.active=prod
```

### 前端部署

1. 构建生产版本

```bash
cd Skillon-frontend
npm run build
```

1. 部署 `dist` 目录到Web服务器（Nginx、Apache等）

Nginx配置示例：

```nginx
server {
    listen 80;
    server_name your-domain.com;
    root /path/to/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
    }
}
```

### Docker部署（可选）

可以使用Docker进行容器化部署，配置Dockerfile和docker-compose.yml。

***

## 常见问题

### 数据库连接失败

检查 `application.yml` 中的数据库连接配置是否正确，确认MySQL服务是否启动。

### 前端跨域问题

确保后端配置了CORS，或者在开发环境使用Vite的proxy配置。

### JWT Token过期

Token默认有效期为24小时，过期后需要重新登录。可以在后端配置中修改有效期。

### 文件上传失败

检查文件上传目录是否存在，确保有写入权限。

***

## 贡献指南

欢迎提交Issue和Pull Request！

1. Fork本仓库
2. 创建功能分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启Pull Request

***

## 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

***

## 联系方式

- **项目地址**：https://gitee.com/vibe-wave/SkillOn-AnZhi
- **问题反馈**：Issues
- **邮箱**：<your-email@example.com>

***

## 更新日志

### v1.2 (2026-05-02)

#### 前端优化

- **首页视觉升级**
  - 添加自定义背景图片
  - 分类卡片重新设计（圆角、阴影、渐变色）
  - CTA区域改为图标环绕设计
  - 添加毛玻璃效果
- **登录页全面升级**
  - 左侧插画区域（薄荷绿渐变）
  - 右侧表单区（磨砂玻璃效果）
  - 角色选择改为标签页形式（普通用户/商家/管理员）
  - 背景图与首页保持一致
- **用户体验优化**
  - 导航栏滚动效果（顶部透明/滚动后模糊）
  - 登录状态持久化（localStorage存储）
  - 应用启动时自动恢复登录状态
  - 退出登录时清除Token黑名单
- **技能交换详情页优化**
  - 相关技能卡片展示优化
  - 支持用户上传的封面图
  - 图片加载逻辑优化
- **视觉风格统一**
  - 统一配色：薄荷绿 (#a8edea)、淡粉色 (#fed6e3)
  - 圆角风格统一（16px/20px）
  - 阴影效果柔和化

***

```
 Made with ❤️ by Skillon Team
```
