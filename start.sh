#!/bin/bash

echo "正在加载Docker镜像..."
docker load -i books-system.tar

echo "正在启动容器..."
docker run -itd -p 80:80 -p 8080:8080 --name books-system books-system:latest

echo "应用已启动！"
echo "前端访问地址: http://localhost"
echo "后端API地址: http://localhost:8080"
echo ""
echo "查看容器状态: docker ps"
echo "查看日志: docker logs books-system"
echo "停止应用: docker stop books-system"
echo "删除容器: docker rm books-system"