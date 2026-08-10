# Skillon 部署指南

## 目录
- [部署架构概述](#部署架构概述)
- [前端部署](#前端部署)
- [后端部署](#后端部署)
- [Nginx反向代理配置](#nginx反向代理配置)
- [常见问题](#常见问题)

---

## 部署架构概述

推荐使用 **Nginx + Spring Boot + MySQL + Redis** 的架构：

```
用户浏览器
    ↓
Nginx (80/443端口)
    ├─→ 前端静态资源 (/路径)
    └─→ 后端API代理 (/api路径 → localhost:8080)
            ↓
        Spring Boot (8080端口)
            ├─→ MySQL数据库
            └─→ Redis缓存
```

---

## 前端部署

### 1. 修改环境配置

确保生产环境配置正确：

**`.env.production`**：
```env
VITE_API_BASE_URL = /api
```

### 2. 打包前端项目

```bash
cd Skillon-frontend
npm install
npm run build
```

打包后会生成 `dist` 目录。

### 3. 部署前端

将 `dist` 目录上传到服务器，例如：
```
/var/www/skillon/dist
```

---

## 后端部署

### 1. 修改生产环境配置

编辑 `Skillon-backend/src/main/resources/application-prod.yml`：
- 修改数据库连接信息
- 修改Redis连接信息

### 2. 打包后端项目

```bash
cd Skillon-backend
mvn clean package -DskipTests
```

打包后会生成 `target/skillon-backend.jar`

### 3. 部署并运行后端

方式一：直接运行
```bash
java -jar skillon-backend.jar --spring.profiles.active=prod
```

方式二：使用 systemd 服务管理 (推荐)
```bash
# 创建服务文件
sudo nano /etc/systemd/system/skillon.service
```

添加以下内容：
```ini
[Unit]
Description=Skillon Backend Service
After=network.target mysql.service redis.service

[Service]
Type=simple
User=www-data
WorkingDirectory=/var/www/skillon
ExecStart=/usr/bin/java -jar /var/www/skillon/skillon-backend.jar --spring.profiles.active=prod
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
```

启动服务：
```bash
sudo systemctl daemon-reload
sudo systemctl enable skillon
sudo systemctl start skillon
sudo systemctl status skillon
```

---

## Nginx反向代理配置

### 1. 安装Nginx
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install nginx

# CentOS/RHEL
sudo yum install nginx
```

### 2. 配置Nginx

使用项目中的 `nginx.conf`，复制到Nginx配置目录：
```bash
sudo cp nginx.conf /etc/nginx/sites-available/skillon
sudo ln -s /etc/nginx/sites-available/skillon /etc/nginx/sites-enabled/
```

### 3. 修改配置

根据你的实际情况修改以下内容：
- `server_name`：你的域名或服务器IP
- `root`：前端dist目录的路径
- 数据库和Redis连接信息

### 4. 测试并重启Nginx
```bash
sudo nginx -t
sudo systemctl restart nginx
```

---

## URL说明

### 部署后的访问地址

| 服务 | 访问地址 | 说明 |
|------|---------|------|
| 前端应用 | http://your-domain.com/ | 用户界面 |
| 后端API | http://your-domain.com/api/ | Nginx代理到8080端口 |
| API文档 | http://your-domain.com/api/swagger-ui.html | 如果启用了Swagger |

### 前端API调用流程

1. 前端发起请求：`/api/auth/login`
2. Nginx接收到 `/api` 开头的请求
3. Nginx代理到 `http://localhost:8080/auth/login`
4. 后端处理请求并返回响应

---

## 常见问题

### Q1: 部署后前端找不到API？

**检查清单：**
1. ✅ 确认 `.env.production` 中的 `VITE_API_BASE_URL = /api`
2. ✅ 确认Nginx配置中有 `/api` 的location块
3. ✅ 确认后端服务正在运行（`curl localhost:8080/actuator/health`）
4. ✅ 检查Nginx错误日志：`sudo tail -f /var/log/nginx/error.log`

### Q2: CORS跨域错误？

**解决方案：**
- 已在 `SecurityConfig.java` 中添加了允许所有域名的配置
- 生产环境建议修改为具体域名：
```java
config.setAllowedOrigins(Arrays.asList("https://your-domain.com"));
```

### Q3: 刷新页面404？

**原因：** Vue Router使用history模式
**解决方案：** 确认Nginx配置中有 `try_files $uri $uri/ /index.html;`

### Q4: 如何启用HTTPS？

1. 获取SSL证书（Let's Encrypt免费）
2. 使用配置文件中的HTTPS示例配置
3. 确保防火墙开放443端口

---

## 安全建议

1. **不要提交密钥文件** - 数据库、JWT、支付私钥和 AI Key 使用环境变量或密钥管理服务
2. **修改默认密码** - 数据库、Redis等
2. **配置防火墙** - 只开放必要的端口 (80, 443)
3. **定期备份** - 数据库和文件
4. **使用HTTPS** - 生产环境必须
5. **隐藏版本信息** - 配置Nginx和Spring Boot

---

需要帮助？参考项目README或提交Issue！
