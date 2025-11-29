# 少儿图书推荐系统 Docker 部署指南

## 概述

本项目提供完整的 Docker 容器化部署方案，支持一键部署和运行。

## 系统架构

```
┌─────────────┐    ┌─────────────┐    ┌─────────────┐
│   前端服务   │────│  后端服务    │────│  数据库服务  │
│  (Nginx)    │    │ (Spring Boot)│    │  (MySQL)   │
│    Port 80  │    │  Port 8080  │    │  Port 3306  │
└─────────────┘    └─────────────┘    └─────────────┘
```

## 快速部署

### 方式一：使用打包脚本（推荐）

1. **生成部署包**
   ```bash
   cd books_system
   ./package.sh
   ```

2. **部署到目标服务器**
   ```bash
   # 复制 deploy.tar.gz 到目标服务器
   scp deploy.tar.gz user@target-server:/path/
   
   # 在目标服务器上解压并启动
   tar -xzf deploy.tar.gz
   cd deploy
   ./start.sh
   ```

### 方式二：直接使用源码部署

```bash
cd books_system
./start.sh
```

## 详细配置

### 环境变量

编辑 `.env` 文件：

```bash
# 数据库配置
DB_USERNAME=books_user
DB_PASSWORD=12345678

# JWT配置
JWT_SECRET=booksSystemSecretKey2024ForJWTTokenGenerationAndValidation
JWT_EXPIRATION=86400000

# 应用配置
SPRING_PROFILES_ACTIVE=docker
```

### 端口配置

默认端口映射：
- **前端**: 80 → 80
- **后端**: 8080 → 8080  
- **数据库**: 3306 → 3306

如需修改，编辑 `docker-compose.yml`：

```yaml
services:
  frontend:
    ports:
      - "8888:80"  # 修改前端端口为8888
  backend:
    ports:
      - "9999:8080"  # 修改后端端口为9999
```

## 服务管理

### 启动服务
```bash
./start.sh start
# 或
docker-compose up -d --build
```

### 停止服务
```bash
./start.sh stop
# 或
docker-compose down
```

### 重启服务
```bash
./start.sh restart
# 或
docker-compose restart
```

### 查看日志
```bash
./start.sh logs
# 或
docker-compose logs -f
```

### 查看服务状态
```bash
./start.sh status
# 或
docker-compose ps
```

## 数据持久化

### 数据库数据
数据库数据存储在 Docker volume `mysql_data` 中，即使容器重启数据也不会丢失。

### 数据备份
```bash
# 备份数据库
docker exec books_mysql mysqldump -u root -p12345678 books_system > backup.sql

# 恢复数据库
docker exec -i books_mysql mysql -u root -p12345678 books_system < backup.sql
```

## 性能优化

### 资源限制

可以在 `docker-compose.yml` 中添加资源限制：

```yaml
services:
  backend:
    deploy:
      resources:
        limits:
          cpus: '1.0'
          memory: 1G
        reservations:
          cpus: '0.5'
          memory: 512M
```

### 缓存优化

前端已配置静态资源缓存：
- JS/CSS 文件：1年
- 图片文件：1年

## 安全配置

### 网络安全

- 使用自定义 Docker 网络 `books_network`
- 只有内部服务可以访问数据库
- 前端通过反向代理访问后端

### 应用安全

- JWT Token 加密
- 密码 BCrypt 加密
- CORS 跨域配置
- 安全响应头设置

## 监控与日志

### 健康检查

所有服务都配置了健康检查：
```bash
# 查看健康状态
docker-compose ps
```

### 日志管理

```bash
# 查看所有服务日志
docker-compose logs

# 查看特定服务日志
docker-compose logs frontend
docker-compose logs backend
docker-compose logs mysql

# 日志轮转配置
# 在 docker-compose.yml 中添加：
logging:
  driver: "json-file"
  options:
    max-size: "10m"
    max-file: "3"
```

## 故障排除

### 常见问题

1. **端口冲突**
   ```bash
   # 检查端口占用
   lsof -i :80
   lsof -i :8080
   lsof -i :3306
   ```

2. **内存不足**
   ```bash
   # 检查系统资源
   docker stats
   free -h
   ```

3. **数据库连接失败**
   ```bash
   # 检查数据库日志
   docker-compose logs mysql
   
   # 进入数据库容器
   docker exec -it books_mysql mysql -u root -p
   ```

4. **构建失败**
   ```bash
   # 清理并重新构建
   docker-compose down
   docker system prune -a
   docker-compose build --no-cache
   docker-compose up -d
   ```

### 调试模式

启用调试模式：
```bash
# 设置环境变量
export LOG_LEVEL=debug

# 或修改 docker-compose.yml
environment:
  - LOG_LEVEL=debug
```

## 扩展部署

### 负载均衡

可以使用 Nginx 或 HAProxy 进行负载均衡：

```yaml
# nginx.conf 示例
upstream backend {
    server backend1:8080;
    server backend2:8080;
}
```

### 多节点部署

使用 Docker Swarm 或 Kubernetes 进行多节点部署。

## 更新与维护

### 应用更新

1. 更新代码
2. 重新构建镜像
3. 滚动更新

```bash
# 滚动更新
docker-compose up -d --no-deps backend
```

### 版本管理

建议使用 Git 标签管理版本：
```bash
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0
```

## 生产环境建议

1. **使用 HTTPS**: 配置 SSL 证书
2. **防火墙**: 限制不必要的端口访问
3. **备份策略**: 定期备份数据和配置
4. **监控告警**: 集成监控系统
5. **日志聚合**: 集中管理日志
6. **安全扫描**: 定期安全检查

## 技术支持

如遇到问题，请：
1. 查看日志文件
2. 检查配置文件
3. 参考故障排除章节
4. 联系技术支持

---
*更新时间: 2024-01-01*
*版本: 1.0.0*