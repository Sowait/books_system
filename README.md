# 少儿图书推荐系统

一个基于Spring Boot + Vue.js的少儿图书推荐系统，支持用户注册登录、图书浏览、评论互动、智能推荐等功能。

## 技术栈

### 后端
- **框架**: Spring Boot 2.7.14
- **安全**: Spring Security + JWT
- **数据库**: MySQL 8.0
- **ORM**: MyBatis-Plus 3.5.3
- **构建工具**: Maven
- **JDK**: OpenJDK 11

### 前端
- **框架**: Vue.js 3.3.4
- **UI组件**: Element Plus 2.3.9
- **路由**: Vue Router 4.2.4
- **状态管理**: Pinia 2.1.6
- **HTTP客户端**: Axios 1.4.0
- **构建工具**: Vite 4.4.9

## 项目结构

```
books_system/
├── backend/                    # 后端服务
│   ├── src/main/java/com/books/
│   │   ├── controller/         # 控制器层
│   │   ├── service/           # 业务逻辑层
│   │   ├── mapper/             # 数据访问层
│   │   ├── entity/             # 实体类
│   │   ├── config/             # 配置类
│   │   └── utils/              # 工具类
│   ├── src/main/resources/
│   │   └── application.yml     # 配置文件
│   └── pom.xml                 # Maven配置
├── frontend/                   # 前端服务
│   ├── src/
│   │   ├── views/              # 页面组件
│   │   ├── components/         # 公共组件
│   │   ├── router/             # 路由配置
│   │   ├── store/              # 状态管理
│   │   ├── api/                # API接口
│   │   └── utils/              # 工具函数
│   ├── package.json            # 依赖配置
│   └── vite.config.js          # Vite配置
├── database/
│   └── database.sql            # 数据库脚本
└── docs/                       # 文档
    ├── requirements.md         # 需求文档
    └── technical-design.md     # 技术设计文档
```

## 快速开始

### 1. 环境准备

- JDK 11+
- Node.js 16+
- MySQL 8.0+
- Maven 3.8+

### 2. 数据库初始化

```bash
# 创建数据库
mysql -u root -p
CREATE DATABASE books_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

# 导入数据
mysql -u root -p books_system < database/database.sql
```

### 3. 后端启动

```bash
cd backend

# 修改数据库配置（如果需要）
# 编辑 src/main/resources/application.yml

# 启动后端服务
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

### 4. 前端启动

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端服务将在 `http://localhost:3000` 启动

## 功能特性

### 用户角色
- **儿童用户**: 浏览图书、收藏、评分、购买、发表评论
- **家长**: 管理子女账户、查看子女统计
- **推荐者**: 创建图书、管理推荐书单
- **管理员**: 全系统管理、内容审核、数据统计

### 核心功能
- ✅ 用户注册登录
- ✅ 图书浏览搜索
- ✅ 个人信息管理
- 🚧 图书评论互动
- 🚧 智能推荐系统
- 🚧 订单购买管理
- 🚧 数据统计分析

## API文档

### 认证接口
- `POST /api/user/register` - 用户注册
- `POST /api/user/login` - 用户登录
- `GET /api/user/info` - 获取用户信息
- `PUT /api/user/update` - 更新用户信息

### 图书接口
- `GET /api/book/list` - 获取图书列表
- `GET /api/book/detail` - 获取图书详情
- `GET /api/book/search` - 搜索图书

## 默认账户

系统初始化后包含以下测试账户：

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | 123456 | 管理员 | 系统管理员 |
| recommender1 | 123456 | 推荐者 | 推荐者账户 |
| parent1 | 123456 | 家长 | 家长账户 |
| child1 | 123456 | 儿童 | 儿童用户 |

## 开发说明

### 后端开发
- 遵循RESTful API设计规范
- 使用MyBatis-Plus简化数据访问
- 集成Spring Security进行权限控制
- 使用JWT进行无状态认证

### 前端开发
- 使用Vue 3 Composition API
- 集成Element Plus UI组件库
- 使用Pinia进行状态管理
- 支持响应式设计

## 部署说明

### 后端部署
```bash
# 打包
mvn clean package

# 运行
java -jar target/books-system-1.0.0.jar
```

### 前端部署
```bash
# 构建
npm run build

# 部署dist目录到Web服务器
```

## 贡献指南

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 联系方式

如有问题或建议，请通过以下方式联系：

- 邮箱: your-email@example.com
- 项目地址: https://github.com/your-username/books-system
