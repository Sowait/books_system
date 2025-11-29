# 少儿图书推荐系统 - 技术方案文档

## 1. 技术架构概览

### 1.1 整体架构
采用前后端分离的B/S架构模式：
```
┌─────────────────┐    HTTP/HTTPS    ┌─────────────────┐    JDBC    ┌─────────────────┐
│   前端 Vue.js   │ ◄──────────────► │  后端 Spring    │ ◄──────────► │  数据库 MySQL   │
│   Element Plus  │                  │     Boot        │             │                 │
└─────────────────┘                  └─────────────────┘             └─────────────────┘
```

### 1.2 技术选型原则
- **成熟稳定**: 选择业界广泛使用的技术栈
- **开发效率**: 框架提供快速开发能力
- **维护友好**: 社区活跃，文档完善
- **扩展性**: 支持未来功能扩展

## 2. 后端技术架构

### 2.1 核心技术栈
- **框架版本**: Spring Boot 2.7.14
- **安全框架**: Spring Security 5.7.x
- **数据访问**: MyBatis-Plus 3.5.x
- **数据库**: MySQL 8.0
- **认证方案**: JWT (JSON Web Token)
- **构建工具**: Maven 3.8+
- **JDK版本**: OpenJDK 11

### 2.2 后端分层架构
```
Controller层 (控制器)
    ↓
Service层 (业务逻辑)
    ↓
Mapper层 (数据访问)
    ↓
MySQL数据库
```

### 2.3 核心依赖配置
```xml
<!-- Spring Boot Starter -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>

<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- MyBatis Plus -->
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-boot-starter</artifactId>
    <version>3.5.3</version>
</dependency>

<!-- MySQL Driver -->
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
</dependency>

<!-- JWT -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.11.5</version>
</dependency>
```

### 2.4 项目结构
```
books_system/
├── src/main/java/com/books/
│   ├── BooksApplication.java          # 启动类
│   ├── controller/                    # 控制器层
│   │   ├── UserController.java
│   │   ├── BookController.java
│   │   ├── CommentController.java
│   │   ├── OrderController.java
│   │   └── RecommendController.java
│   ├── service/                       # 业务逻辑层
│   │   ├── UserService.java
│   │   ├── BookService.java
│   │   ├── CommentService.java
│   │   ├── OrderService.java
│   │   └── RecommendService.java
│   ├── mapper/                        # 数据访问层
│   │   ├── UserMapper.java
│   │   ├── BookMapper.java
│   │   ├── CommentMapper.java
│   │   └── OrderMapper.java
│   ├── entity/                        # 实体类
│   │   ├── User.java
│   │   ├── Book.java
│   │   ├── Comment.java
│   │   └── Order.java
│   ├── dto/                          # 数据传输对象
│   ├── config/                       # 配置类
│   │   ├── SecurityConfig.java
│   │   ├── JwtConfig.java
│   │   └── MybatisPlusConfig.java
│   └── utils/                        # 工具类
│       ├── JwtUtil.java
│       ├── PasswordUtil.java
│       └── ResultUtil.java
└── src/main/resources/
    ├── application.yml                # 配置文件
    ├── mapper/                        # MyBatis映射文件
    └── static/                        # 静态资源
```

## 3. 前端技术架构

### 3.1 核心技术栈
- **框架版本**: Vue.js 3.3.x
- **UI组件库**: Element Plus 2.3.x
- **路由管理**: Vue Router 4.2.x
- **状态管理**: Pinia 2.1.x
- **HTTP客户端**: Axios 1.4.x
- **构建工具**: Vite 4.4.x
- **包管理器**: npm 9.x

### 3.2 前端项目结构
```
books_frontend/
├── public/                           # 公共资源
│   ├── index.html
│   └── favicon.ico
├── src/
│   ├── main.js                       # 入口文件
│   ├── App.vue                       # 根组件
│   ├── router/                       # 路由配置
│   │   └── index.js
│   ├── store/                        # 状态管理
│   │   ├── index.js
│   │   ├── modules/
│   │   │   ├── user.js
│   │   │   ├── book.js
│   │   │   └── cart.js
│   ├── views/                        # 页面组件
│   │   ├── Home.vue
│   │   ├── Login.vue
│   │   ├── BookList.vue
│   │   ├── BookDetail.vue
│   │   ├── Personal.vue
│   │   └── admin/
│   ├── components/                   # 公共组件
│   │   ├── Header.vue
│   │   ├── Footer.vue
│   │   ├── BookCard.vue
│   │   └── Pagination.vue
│   ├── utils/                        # 工具函数
│   │   ├── request.js
│   │   ├── auth.js
│   │   └── storage.js
│   └── assets/                       # 静态资源
│       ├── css/
│       ├── images/
│       └── fonts/
├── package.json                      # 依赖配置
├── vite.config.js                    # Vite配置
└── .env.development                  # 环境变量
```

### 3.3 核心依赖配置
```json
{
  "dependencies": {
    "vue": "^3.3.4",
    "vue-router": "^4.2.4",
    "pinia": "^2.1.6",
    "element-plus": "^2.3.9",
    "axios": "^1.4.0",
    "@element-plus/icons-vue": "^2.1.0"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^4.3.1",
    "vite": "^4.4.9",
    "sass": "^1.66.1"
  }
}
```

## 4. 数据库设计

### 4.1 数据库选型
- **数据库**: MySQL 8.0
- **字符集**: utf8mb4
- **存储引擎**: InnoDB
- **连接池**: HikariCP (Spring Boot默认)

### 4.2 核心数据表设计

#### 用户表 (users)
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(加密)',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    role ENUM('CHILD', 'PARENT', 'RECOMMENDER', 'ADMIN') DEFAULT 'CHILD' COMMENT '角色',
    age_range VARCHAR(20) COMMENT '年龄段',
    avatar VARCHAR(500) COMMENT '头像URL',
    status TINYINT DEFAULT 1 COMMENT '状态(1:正常 0:禁用)',
    parent_id BIGINT COMMENT '家长ID(儿童用户关联)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_username (username),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
```

#### 图书表 (books)
```sql
CREATE TABLE books (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图书ID',
    isbn VARCHAR(20) UNIQUE COMMENT 'ISBN号',
    title VARCHAR(255) NOT NULL COMMENT '书名',
    author VARCHAR(100) COMMENT '作者',
    publisher VARCHAR(100) COMMENT '出版社',
    category_id BIGINT COMMENT '分类ID',
    age_range VARCHAR(20) COMMENT '适龄范围',
    cover_image VARCHAR(500) COMMENT '封面图片',
    description TEXT COMMENT '图书描述',
    price DECIMAL(10,2) COMMENT '价格',
    status TINYINT DEFAULT 0 COMMENT '状态(0:待审核 1:已发布 2:已下架)',
    created_by BIGINT COMMENT '创建者ID',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_title (title),
    INDEX idx_author (author),
    INDEX idx_status (status),
    INDEX idx_created_by (created_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';
```

#### 图书标签表 (book_tags)
```sql
CREATE TABLE book_tags (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '标签ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    tag_name VARCHAR(50) NOT NULL COMMENT '标签名称',
    tag_type ENUM('EDUCATION', 'INTEREST', 'DIFFICULTY') DEFAULT 'INTEREST' COMMENT '标签类型',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_book_id (book_id),
    INDEX idx_tag_name (tag_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书标签表';
```

#### 用户行为表 (user_behaviors)
```sql
CREATE TABLE user_behaviors (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '行为ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    behavior_type ENUM('VIEW', 'LIKE', 'COLLECT', 'RATE', 'PURCHASE') NOT NULL COMMENT '行为类型',
    rating TINYINT COMMENT '评分(1-5)',
    duration INT COMMENT '浏览时长(秒)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_book_id (book_id),
    INDEX idx_behavior_type (behavior_type),
    UNIQUE KEY uk_user_book_type (user_id, book_id, behavior_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户行为表';
```

#### 评论表 (comments)
```sql
CREATE TABLE comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    content TEXT NOT NULL COMMENT '评论内容',
    rating TINYINT COMMENT '评分(1-5)',
    status TINYINT DEFAULT 1 COMMENT '状态(1:正常 0:已删除)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_book_id (book_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';
```

#### 订单表 (orders)
```sql
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) UNIQUE NOT NULL COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    status TINYINT DEFAULT 0 COMMENT '状态(0:待支付 1:已支付 2:已发货 3:已完成)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_no (order_no),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';
```

#### 订单详情表 (order_items)
```sql
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单项ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    book_title VARCHAR(255) NOT NULL COMMENT '图书名称',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_order_id (order_id),
    INDEX idx_book_id (book_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单详情表';
```

#### 推荐书单表 (recommendation_lists)
```sql
CREATE TABLE recommendation_lists (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '书单ID',
    title VARCHAR(255) NOT NULL COMMENT '书单标题',
    description TEXT COMMENT '书单描述',
    creator_id BIGINT NOT NULL COMMENT '创建者ID',
    status TINYINT DEFAULT 1 COMMENT '状态(1:正常 0:隐藏)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_creator_id (creator_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推荐书单表';
```

## 5. 接口设计规范

### 5.1 RESTful API设计
- **基础URL**: `/api/v1`
- **认证方式**: JWT Token (Header: `Authorization: Bearer <token>`)
- **数据格式**: JSON
- **字符编码**: UTF-8

### 5.2 统一响应格式
```json
{
  "code": 200,
  "message": "success",
  "data": {},
  "timestamp": "2024-01-01T12:00:00Z"
}
```

### 5.3 状态码定义
- **200**: 成功
- **400**: 请求参数错误
- **401**: 未认证
- **403**: 权限不足
- **404**: 资源不存在
- **500**: 服务器内部错误

### 5.4 分页参数
```json
{
  "page": 1,
  "size": 10,
  "total": 100,
  "pages": 10
}
```

## 6. 安全设计

### 6.1 认证机制
- **JWT Token**: 无状态认证，包含用户ID、角色、权限信息
- **Token过期**: 24小时自动过期，支持刷新Token
- **密码加密**: BCrypt算法加密存储

### 6.2 权限控制
- **基于角色的访问控制(RBAC)**: 不同角色拥有不同权限
- **方法级权限控制**: 使用Spring Security注解
- **数据级权限控制**: 用户只能访问自己相关的数据

### 6.3 安全防护
- **SQL注入防护**: 使用MyBatis参数化查询
- **XSS防护**: 前端输入过滤，后端输出转义
- **CSRF防护**: Spring Security内置CSRF保护
- **接口限流**: 防止恶意请求攻击

## 7. 性能优化

### 7.1 数据库优化
- **索引优化**: 为常用查询字段添加索引
- **查询优化**: 避免N+1查询问题
- **连接池配置**: 合理配置数据库连接池

### 7.2 应用优化
- **缓存策略**: 热点数据缓存
- **异步处理**: 耗时操作异步执行
- **分页查询**: 大数据量分页加载

### 7.3 前端优化
- **懒加载**: 图片和组件懒加载
- **代码分割**: 路由级别代码分割
- **资源压缩**: 静态资源压缩

## 8. 部署方案

### 8.1 开发环境
- **后端**: Spring Boot内嵌Tomcat运行
- **前端**: Vite开发服务器
- **数据库**: 本地MySQL实例

### 8.2 生产环境
- **应用服务器**: Spring Boot Jar包运行
- **Web服务器**: Nginx反向代理
- **数据库**: MySQL主从复制
- **进程管理**: Systemd或Docker

### 8.3 监控运维
- **应用监控**: Spring Boot Actuator
- **日志管理**: Logback日志框架
- **备份策略**: 数据库定期备份

## 9. 开发规范

### 9.1 代码规范
- **Java**: 遵循阿里巴巴Java开发手册
- **JavaScript**: 遵循ESLint标准
- **命名规范**: 统一的命名约定
- **注释规范**: 关键逻辑必须注释

### 9.2 Git规范
- **分支策略**: Git Flow工作流
- **提交规范**: Conventional Commits
- **代码审查**: Pull Request必须审查

### 9.3 测试规范
- **单元测试**: 核心业务逻辑必须测试
- **集成测试**: API接口集成测试
- **测试覆盖率**: 代码覆盖率>70%