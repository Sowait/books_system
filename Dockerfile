# 多阶段构建 - 前端构建阶段
FROM node:18-alpine AS frontend-build
WORKDIR /app/frontend
COPY frontend/package*.json ./
RUN npm install
COPY frontend/ .
RUN npm run build

# 后端构建阶段
FROM maven:3.8-openjdk-11 AS backend-build
WORKDIR /app/backend
COPY backend/pom.xml .
RUN mvn dependency:resolve
COPY backend/src ./src
RUN mvn clean package -DskipTests

# 最终运行镜像
FROM openjdk:11-jre-slim

# 安装必要的工具
RUN apt-get update && apt-get install -y \
    mysql-server \
    nginx \
    && rm -rf /var/lib/apt/lists/*

# 设置MySQL配置
RUN sed -i 's/bind-address\s*=\s*127.0.0.1/bind-address = 0.0.0.0/' /etc/mysql/mysql.conf.d/mysqld.cnf

# 复制应用文件
WORKDIR /app

# 复制后端JAR文件
COPY --from=backend-build /app/backend/target/books-system-1.0.0.jar ./backend.jar

# 复制前端构建文件
COPY --from=frontend-build /app/frontend/dist ./frontend

# 复制数据库初始化脚本
COPY database/database.sql ./init.sql

# 复制nginx配置
COPY nginx.conf /etc/nginx/sites-available/default

# 创建启动脚本
RUN echo '#!/bin/bash\n\
# 启动MySQL\n\
service mysql start\n\
sleep 5\n\
# 初始化数据库\n\
mysql -u root -e "CREATE DATABASE IF NOT EXISTS books_db;"\n\
mysql -u root books_db < /app/init.sql\n\
# 启动nginx\n\
service nginx start\n\
# 启动后端应用\n\
java -jar /app/backend.jar' > /app/start.sh

RUN chmod +x /app/start.sh

# 暴露端口
EXPOSE 80 8080

# 启动命令
CMD ["/app/start.sh"]