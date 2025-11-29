#!/bin/bash

echo "开始构建Docker镜像..."

# 构建Docker镜像
docker build -t books-system:latest .

echo "镜像构建完成，正在导出为tar文件..."

# 导出镜像为tar文件
docker save -o books-system.tar books-system:latest

echo "打包完成！"
echo "生成的文件："
echo "- books-system.tar (Docker镜像文件)"
echo "- start.sh (启动脚本)"
echo ""
echo "使用方法："
echo "1. 将这两个文件复制到目标机器"
echo "2. 确保目标机器已安装Docker"
echo "3. 运行: chmod +x start.sh && ./start.sh"
echo ""
echo "文件大小："
ls -lh books-system.tar