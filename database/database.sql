-- 少儿图书推荐系统完整数据库脚本
-- 创建时间: 2024-01-01
-- 说明: 包含数据库初始化、测试数据、性能优化的完整脚本
-- 执行顺序: 直接执行此脚本即可完成所有数据库设置

-- ================================================================================
-- 第一部分：数据库初始化
-- ================================================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS books_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE books_system;

SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 1. 用户表 (users)
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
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
    INDEX idx_email (email),
    INDEX idx_phone (phone),
    INDEX idx_role (role),
    INDEX idx_parent_id (parent_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 2. 图书分类表 (categories)
CREATE TABLE categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(100) NOT NULL COMMENT '分类名称',
    description TEXT COMMENT '分类描述',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态(1:启用 0:禁用)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_parent_id (parent_id),
    INDEX idx_status (status),
    INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书分类表';

-- 3. 图书表 (books)
CREATE TABLE books (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '图书ID',
    isbn VARCHAR(20) UNIQUE COMMENT 'ISBN号',
    title VARCHAR(255) NOT NULL COMMENT '书名',
    subtitle VARCHAR(255) COMMENT '副标题',
    author VARCHAR(100) COMMENT '作者',
    publisher VARCHAR(100) COMMENT '出版社',
    publish_date DATE COMMENT '出版日期',
    category_id BIGINT COMMENT '分类ID',
    age_range VARCHAR(20) COMMENT '适龄范围',
    cover_image VARCHAR(500) COMMENT '封面图片',
    description TEXT COMMENT '图书描述',
    price DECIMAL(10,2) COMMENT '价格',
    page_count INT COMMENT '页数',
    language VARCHAR(20) DEFAULT '中文' COMMENT '语言',
    status TINYINT DEFAULT 0 COMMENT '状态(0:待审核 1:已发布 2:已下架)',
    created_by BIGINT COMMENT '创建者ID',
    reviewer_id BIGINT COMMENT '审核者ID',
    review_note TEXT COMMENT '审核备注',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_isbn (isbn),
    INDEX idx_title (title),
    INDEX idx_author (author),
    INDEX idx_category_id (category_id),
    INDEX idx_age_range (age_range),
    INDEX idx_status (status),
    INDEX idx_created_by (created_by),
    INDEX idx_created_at (created_at),
    FULLTEXT idx_fulltext (title, author, description)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书表';

-- 4. 图书标签表 (book_tags)
CREATE TABLE book_tags (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '标签ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    tag_name VARCHAR(50) NOT NULL COMMENT '标签名称',
    tag_type ENUM('EDUCATION', 'INTEREST', 'DIFFICULTY') DEFAULT 'INTEREST' COMMENT '标签类型',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    INDEX idx_book_id (book_id),
    INDEX idx_tag_name (tag_name),
    INDEX idx_tag_type (tag_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图书标签表';

-- 5. 用户行为表 (user_behaviors)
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
    INDEX idx_created_at (created_at),
    UNIQUE KEY uk_user_book_type (user_id, book_id, behavior_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户行为表';

-- 6. 评论表 (comments)
CREATE TABLE comments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    content TEXT NOT NULL COMMENT '评论内容',
    rating TINYINT COMMENT '评分(1-5)',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    status TINYINT DEFAULT 1 COMMENT '状态(1:正常 0:已删除)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_user_id (user_id),
    INDEX idx_book_id (book_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- 7. 订单表 (orders)
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) UNIQUE NOT NULL COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '订单总金额',
    payment_method VARCHAR(50) COMMENT '支付方式',
    payment_status TINYINT DEFAULT 0 COMMENT '支付状态(0:未支付 1:已支付)',
    status TINYINT DEFAULT 0 COMMENT '订单状态(0:待支付 1:已支付 2:已发货 3:已完成 4:已取消)',
    receiver_name VARCHAR(100) COMMENT '收货人姓名',
    receiver_phone VARCHAR(20) COMMENT '收货人电话',
    receiver_address TEXT COMMENT '收货地址',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_order_no (order_no),
    INDEX idx_user_id (user_id),
    INDEX idx_status (status),
    INDEX idx_payment_status (payment_status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';

-- 8. 订单详情表 (order_items)
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单项ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    book_title VARCHAR(255) NOT NULL COMMENT '图书名称',
    book_author VARCHAR(100) COMMENT '图书作者',
    cover_image VARCHAR(500) COMMENT '封面图片',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    INDEX idx_order_id (order_id),
    INDEX idx_book_id (book_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单详情表';

-- 9. 推荐书单表 (recommendation_lists)
CREATE TABLE recommendation_lists (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '书单ID',
    title VARCHAR(255) NOT NULL COMMENT '书单标题',
    description TEXT COMMENT '书单描述',
    cover_image VARCHAR(500) COMMENT '封面图片',
      reason VARCHAR(500) COMMENT '推荐理由',
    creator_id BIGINT NOT NULL COMMENT '创建者ID',
    view_count INT DEFAULT 0 COMMENT '浏览次数',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    status TINYINT DEFAULT 1 COMMENT '状态(1:正常 0:隐藏)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_creator_id (creator_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='推荐书单表';

-- 10. 书单图书关联表 (recommendation_books)
CREATE TABLE recommendation_books (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    list_id BIGINT NOT NULL COMMENT '书单ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    INDEX idx_list_id (list_id),
    INDEX idx_book_id (book_id),
    INDEX idx_sort_order (sort_order),
    UNIQUE KEY uk_list_book (list_id, book_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='书单图书关联表';


-- 添加外键约束
ALTER TABLE users ADD CONSTRAINT fk_users_parent FOREIGN KEY (parent_id) REFERENCES users(id) ON DELETE SET NULL;
ALTER TABLE books ADD CONSTRAINT fk_books_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL;
ALTER TABLE books ADD CONSTRAINT fk_books_creator FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL;
ALTER TABLE books ADD CONSTRAINT fk_books_reviewer FOREIGN KEY (reviewer_id) REFERENCES users(id) ON DELETE SET NULL;
ALTER TABLE book_tags ADD CONSTRAINT fk_book_tags_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE;
ALTER TABLE user_behaviors ADD CONSTRAINT fk_user_behaviors_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE user_behaviors ADD CONSTRAINT fk_user_behaviors_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE;
ALTER TABLE comments ADD CONSTRAINT fk_comments_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE comments ADD CONSTRAINT fk_comments_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE;
ALTER TABLE orders ADD CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE order_items ADD CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE;
ALTER TABLE order_items ADD CONSTRAINT fk_order_items_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE;
ALTER TABLE recommendation_lists ADD CONSTRAINT fk_recommendation_lists_creator FOREIGN KEY (creator_id) REFERENCES users(id) ON DELETE CASCADE;
ALTER TABLE recommendation_books ADD CONSTRAINT fk_recommendation_books_list FOREIGN KEY (list_id) REFERENCES recommendation_lists(id) ON DELETE CASCADE;
ALTER TABLE recommendation_books ADD CONSTRAINT fk_recommendation_books_book FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE;

-- ================================================================================
-- 推荐分析与关键词统计（新增）
-- ================================================================================

CREATE TABLE reco_behavior_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '事件ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    book_id BIGINT COMMENT '图书ID（可空，搜索等无图书时为空）',
    event_type ENUM('VIEW', 'COLLECT', 'PURCHASE', 'COMMENT', 'SEARCH', 'RECOMMENDER') NOT NULL COMMENT '事件类型',
    duration INT COMMENT '停留/浏览时长(秒)',
    payload TEXT COMMENT '扩展信息（如搜索词、来源等）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    INDEX idx_reco_events_user_id (user_id),
    INDEX idx_reco_events_book_id (book_id),
    INDEX idx_reco_events_type (event_type),
    INDEX idx_reco_events_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='推荐行为事件流水表';

CREATE TABLE reco_user_keyword_daily (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    keyword VARCHAR(100) NOT NULL COMMENT '关键词',
    keyword_type ENUM('BOOK_TAG', 'CATEGORY', 'AUTHOR', 'TITLE', 'SEARCH', 'COMMENT') NOT NULL COMMENT '关键词来源类型',
    day DATE NOT NULL COMMENT '统计日期',
    cnt INT DEFAULT 0 COMMENT '次数',
    last_seen_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后一次出现时间',
    
    UNIQUE KEY uk_reco_kw_day (user_id, keyword, keyword_type, day),
    INDEX idx_reco_kw_user_id (user_id),
    INDEX idx_reco_kw_day (day),
    INDEX idx_reco_kw_type (keyword_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户关键词日统计表';

CREATE TABLE reco_weight_config (
    `signal` VARCHAR(30) PRIMARY KEY COMMENT '信号标识',
    weight DECIMAL(6,4) NOT NULL COMMENT '权重(0-1)',
    enabled TINYINT DEFAULT 1 COMMENT '是否启用(1启用0禁用)',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='推荐权重配置表';

CREATE TABLE reco_sentiment_lexicon (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    word VARCHAR(20) NOT NULL COMMENT '情绪词',
    polarity TINYINT NOT NULL COMMENT '极性(1正向,-1负向)',
    weight DECIMAL(4,2) DEFAULT 1.00 COMMENT '权重',
    enabled TINYINT DEFAULT 1 COMMENT '是否启用(1启用0禁用)',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    UNIQUE KEY uk_reco_sent_word (word),
    INDEX idx_reco_sent_enabled (enabled),
    INDEX idx_reco_sent_polarity (polarity)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论情绪词典表';

CREATE TABLE reco_comment_analysis (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    comment_id BIGINT NOT NULL COMMENT '评论ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    book_id BIGINT NOT NULL COMMENT '图书ID',
    char_len INT DEFAULT 0 COMMENT '评论字数',
    pos_hit INT DEFAULT 0 COMMENT '正向词命中数',
    neg_hit INT DEFAULT 0 COMMENT '负向词命中数',
    sentiment_score DECIMAL(6,4) DEFAULT 0.0000 COMMENT '情绪分(-1~1)',
    extracted_keywords VARCHAR(500) COMMENT '抽取出的关键词（逗号分隔）',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    
    UNIQUE KEY uk_reco_comment_id (comment_id),
    INDEX idx_reco_comment_user_book (user_id, book_id),
    INDEX idx_reco_comment_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论情绪分析结果表';

INSERT INTO reco_weight_config (`signal`, weight, enabled) VALUES
('SEARCH', 0.1500, 1),
('VIEW', 0.2000, 1),
('COLLECT', 0.1800, 1),
('PURCHASE', 0.2200, 1),
('COMMENT', 0.1200, 1),
('RECOMMENDER', 0.1300, 1),
('AGE', 0.3000, 1);

INSERT INTO reco_sentiment_lexicon (word, polarity, weight, enabled) VALUES
('好', 1, 1.00, 1),
('很好', 1, 1.20, 1),
('棒', 1, 1.20, 1),
('推荐', 1, 1.10, 1),
('喜欢', 1, 1.00, 1),
('差', -1, 1.00, 1),
('不好', -1, 1.10, 1),
('失望', -1, 1.20, 1),
('糟糕', -1, 1.30, 1);


-- ================================================================================
-- 第二部分：测试数据
-- ================================================================================

-- 插入测试用户数据
-- 密码都是 123456 (BCrypt加密后的值)
INSERT INTO users (username, password, email, phone, role, age_range, avatar, status) VALUES
-- 管理员
('admin', '$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa', 'admin@example.com', '13800138000', 'ADMIN', NULL, 'https://q5.itc.cn/q_70/images03/20250129/44d8063b393848408f95cf45a1634176.jpeg', 1),

-- 推荐者
('recommender1', '$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa', 'recommender1@example.com', '13800138001', 'RECOMMENDER', NULL, 'https://tvax2.sinaimg.cn/crop.0.0.1080.1080.1024/007xn4GKly8gajanzgs79j30u00u0q62.jpg?KID=imgbed,tva&Expires=1653706209&ssig=dYwl9jFjeP', 1),
('recommender2', '$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa', 'recommender2@example.com', '13800138002', 'RECOMMENDER', NULL, '/images/recommender-avatar2.jpg', 1),

-- 家长
('parent1', '$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa', 'parent1@example.com', '13800138003', 'PARENT', '30-40', 'https://img0.baidu.com/it/u=3473162105,1580365154&fm=253&app=120&f=JPEG?w=800&h=800', 1),
('parent2', '$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa', 'parent2@example.com', '13800138004', 'PARENT', '35-45', '/images/parent-avatar2.jpg', 1),

-- 儿童用户
('child1', '$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa', 'child1@example.com', '13800138005', 'CHILD', '6-8', 'https://img1.baidu.com/it/u=2396852803,3266932725&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 1),
('child2', '$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa', 'child2@example.com', '13800138006', 'CHILD', '9-12', '/images/child-avatar2.jpg', 1),
('child3', '$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa', 'child3@example.com', '13800138007', 'CHILD', '3-5', '/images/child-avatar3.jpg', 1),
('child4', '$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa', 'child4@example.com', '13800138008', 'CHILD', '13-15', '/images/child-avatar4.jpg', 1);
('child5', '$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa', 'child5@example.com', '13800138015', 'CHILD', '6-8', 'https://img1.baidu.com/it/u=2396852803,3266932725&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 1),
('child6', '$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa', 'child6@example.com', '13800138016', 'CHILD', '9-12', '/images/child-avatar2.jpg', 1),
('child7', '$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa', 'child7@example.com', '13800138017', 'CHILD', '3-5', '/images/child-avatar3.jpg', 1),
('child8', '$2a$10$Wo2pFO8oWOzUayKYHiT9M..R9p8aeyleFvqEohEvulCKkGA1YtaUa', 'child8@example.com', '13800138018', 'CHILD', '13-15', '/images/child-avatar4.jpg', 1);

-- 更新儿童用户的家长关联
UPDATE users SET parent_id = 5 WHERE username IN ('child1', 'child2');
UPDATE users SET parent_id = 6 WHERE username IN ('child3', 'child4');

-- 插入图书分类数据
INSERT INTO categories (name, description, parent_id, sort_order, status) VALUES
-- 一级分类
('文学艺术', '包含童话、诗歌、小说等文学作品', 0, 1, 1),
('科普百科', '自然科学、社会科学等科普读物', 0, 2, 1),
('教育学习', '教材教辅、学习辅导书籍', 0, 3, 1),
('生活益智', '生活常识、智力开发类书籍', 0, 4, 1),
('绘本漫画', '图画书、漫画类读物', 0, 5, 1),

-- 二级分类 - 文学艺术
('童话故事', '经典童话、现代童话', 1, 1, 1),
('儿童文学', '适合儿童阅读的文学作品', 1, 2, 1),
('诗歌散文', '儿童诗歌、散文作品', 1, 3, 1),
('名著改编', '经典名著的儿童改编版', 1, 4, 1),

-- 二级分类 - 科普百科
('自然科学', '物理、化学、生物等自然科学', 2, 1, 1),
('天文地理', '天文、地理相关科普读物', 2, 2, 1),
('动物植物', '动物、植物科普书籍', 2, 3, 1),
('历史人文', '历史、人文社科类科普', 2, 4, 1),

-- 二级分类 - 教育学习
('语文辅导', '语文学习辅导书籍', 3, 1, 1),
('数学辅导', '数学学习辅导书籍', 3, 2, 1),
('英语学习', '英语学习相关书籍', 3, 3, 1),
('综合学习', '综合能力培养书籍', 3, 4, 1),

-- 二级分类 - 生活益智
('智力开发', '智力游戏、思维训练', 4, 1, 1),
('手工制作', '手工、DIY类书籍', 4, 2, 1),
('生活常识', '日常生活知识普及', 4, 3, 1),
('安全教育', '儿童安全教育书籍', 4, 4, 1),

-- 二级分类 - 绘本漫画
('图画故事', '以图画为主的故事书', 5, 1, 1),
('科普绘本', '科普类图画书', 5, 2, 1),
('习惯养成', '行为习惯培养绘本', 5, 3, 1),
('情绪管理', '情绪管理类绘本', 5, 4, 1);

-- 插入图书数据
INSERT INTO books (isbn, title, subtitle, author, publisher, publish_date, category_id, age_range, cover_image, description, price, page_count, language, status, created_by) VALUES
('9787020002207', '小王子', '经典童话故事', '安托万·德·圣埃克苏佩里', '人民文学出版社', '2003-08-01', 1, '9-12', 'https://img0.baidu.com/it/u=599268149,373343896&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=655', '这是一部关于爱与责任的经典童话，讲述了小王子从自己星球出发前往地球的过程中，所经历的各种历险。', 22.00, 120, '中文', 1, 2),

('9787533259342', '夏洛的网', '关于友谊与生命的经典', 'E.B.怀特', '明天出版社', '2004-05-01', 2, '9-12', 'https://img2.baidu.com/it/u=2487295928,597854475&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=654', '一个关于友谊、生命和死亡的温暖故事，小猪威尔伯和蜘蛛夏洛之间的友谊感动了无数读者。', 28.00, 200, '中文', 1, 2),

('9787544242548', '窗边的小豆豆', '黑柳彻子经典作品', '黑柳彻子', '南海出版公司', '2008-04-01', 1, '6-8', 'https://img2.baidu.com/it/u=614372611,2111334735&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=708', '作者黑柳彻子上小学时的一段真实经历，讲述了小豆豆在巴学园的快乐学习生活。', 25.00, 280, '中文', 1, 2),

('9787530213121', '神奇校车', '科普图画书系列', '乔安娜·柯尔', '新蕾出版社', '2011-06-01', 3, '6-8', 'https://img2.baidu.com/it/u=1918048323,3284083841&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=717', '卷毛老师带着学生们乘坐神奇校车，进行各种奇妙的科学探险，让孩子们在轻松愉快的阅读中学习科学知识。', 15.00, 40, '中文', 1, 2),

('9787544816471', '猜猜我有多爱你', '温馨的亲子绘本', '山姆·麦克布雷尼', '明天出版社', '2008-12-01', 4, '3-5', 'https://img0.baidu.com/it/u=2420282054,3627933386&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=606', '大兔子和小兔子关于爱的对话，温馨感人，是亲子共读的经典绘本。', 35.00, 32, '中文', 1, 2),

('9787544253994', '好饿的毛毛虫', '经典认知绘本', '艾瑞·卡尔', '明天出版社', '2008-04-01', 1, '3-5', 'https://img2.baidu.com/it/u=645316368,4226391425&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=981', '一条毛毛虫从出生到变成蝴蝶的过程，帮助幼儿认识星期、数字和食物。', 39.80, 24, '中文', 1, 2),

('9787506365437', '哈利·波特与魔法石', '魔法世界的冒险', 'J.K.罗琳', '人民文学出版社', '2008-07-01', 2, '13-15', 'https://img2.baidu.com/it/u=1662201138,1694734436&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=666', '哈利·波特发现自己是巫师，进入霍格沃茨魔法学校学习，开始了奇妙的魔法冒险。', 45.00, 309, '中文', 1, 2),

('9787532748280', '昆虫记', '法布尔经典作品', '让-亨利·法布尔', '上海译文出版社', '2001-09-01', 2, '9-12', 'https://p1.ssl.qhimgs1.com/sdr/400__/t013d4128333c50a22b.jpg', '法国昆虫学家法布尔对昆虫世界的详细观察记录，生动有趣，是科普经典。', 28.00, 320, '中文', 1, 2),

('9787544238977', '爷爷一定有办法', '创意与温情并存', '菲比·吉尔曼', '明天出版社', '2008-12-01', 3, '3-5', '/images/yeyeyidingyoubanfa.jpg', '爷爷总能把旧东西变成新宝贝，体现了节约精神和创造力，温暖感人。', 32.80, 32, '中文', 1, 2),

('9787544247278', '我爸爸', '父爱主题绘本', '安东尼·布朗', '河北教育出版社', '2007-01-01', 4, '3-5', 'https://img2.baidu.com/it/u=3514802342,1824415707&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=572', '通过孩子的视角描述爸爸的各种形象，温馨幽默，增进父子感情。', 29.80, 32, '中文', 1, 2),

('9787530215583', '小猪唏哩呼噜', '幽默童话故事', '孙幼军', '新蕾出版社', '2008-12-01', 4, '6-8', '/images/xiaozhuxilihulu.jpg', '小猪唏哩呼噜的有趣冒险故事，语言幽默，情节生动，深受小朋友喜爱。', 18.00, 150, '中文', 1, 2),

('9787544234177', '逃家小兔', '母爱主题经典绘本', '玛格丽特·怀兹·布朗', '明天出版社', '2008-12-01', 4, '3-5', 'https://img0.baidu.com/it/u=3641038219,1295637590&fm=253&fmt=auto&app=138&f=JPEG?w=911&h=800', '小兔子想要离家出走，但妈妈总是能找到它，体现了母爱的伟大。', 29.80, 32, '中文', 1, 2),

('9787544248992', '爱心树', '关于给予与接受', '谢尔·希尔弗斯坦', '南海出版公司', '2007-06-01', 1, '6-8', '/images/aixinshu.jpg', '一棵苹果树和一个男孩的故事，探讨了给予与接受的关系，感人至深。', 25.00, 64, '中文', 1, 2),

('9787530213114', '神奇的校车·桥梁书版', '科学启蒙读物', '乔安娜·柯尔', '新蕾出版社', '2011-06-01', 2, '6-8', 'https://img0.baidu.com/it/u=3930402744,2896167877&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=656', '适合低年级学生阅读的科学启蒙读物，内容丰富，图文并茂。', 12.00, 80, '中文', 1, 2),

('9787544254006', '大卫，不可以', '行为习惯养成绘本', '大卫·香农', '河北教育出版社', '2007-01-01', 3, '3-5', 'https://img1.baidu.com/it/u=2115290944,1308916150&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=632', '通过大卫的各种调皮行为，帮助幼儿建立正确的行为规范。', 33.80, 32, '中文', 1, 2);

-- 插入图书标签数据
INSERT INTO book_tags (book_id, tag_name, tag_type) VALUES
-- 小王子的标签
(1, '经典童话', 'INTEREST'),
(1, '友谊', 'EDUCATION'),
(1, '责任', 'EDUCATION'),
(1, '中等难度', 'DIFFICULTY'),

-- 夏洛的网的标签
(2, '动物故事', 'INTEREST'),
(2, '友谊', 'EDUCATION'),
(2, '生命教育', 'EDUCATION'),
(2, '中等难度', 'DIFFICULTY'),

-- 窗边的小豆豆的标签
(3, '校园生活', 'INTEREST'),
(3, '成长故事', 'EDUCATION'),
(3, '简单易懂', 'DIFFICULTY'),

-- 神奇校车的标签
(4, '科学探险', 'INTEREST'),
(4, '科普知识', 'EDUCATION'),
(4, '简单易懂', 'DIFFICULTY'),

-- 猜猜我有多爱你的标签
(5, '亲子关系', 'INTEREST'),
(5, '情感教育', 'EDUCATION'),
(5, '简单易懂', 'DIFFICULTY'),

-- 好饿的毛毛虫的标签
(6, '认知启蒙', 'INTEREST'),
(6, '数字学习', 'EDUCATION'),
(6, '简单易懂', 'DIFFICULTY'),

-- 哈利·波特的标签
(7, '魔法冒险', 'INTEREST'),
(7, '勇气成长', 'EDUCATION'),
(7, '较难理解', 'DIFFICULTY'),

-- 昆虫记的标签
(8, '自然科学', 'INTEREST'),
(8, '观察学习', 'EDUCATION'),
(8, '中等难度', 'DIFFICULTY'),

-- 爷爷一定有办法的标签
(9, '创意思维', 'INTEREST'),
(9, '节约环保', 'EDUCATION'),
(9, '简单易懂', 'DIFFICULTY'),

-- 我爸爸的标签
(10, '父爱', 'INTEREST'),
(10, '家庭关系', 'EDUCATION'),
(10, '简单易懂', 'DIFFICULTY'),

-- 小猪唏哩呼噜的标签
(11, '幽默故事', 'INTEREST'),
(11, '品德教育', 'EDUCATION'),
(11, '简单易懂', 'DIFFICULTY'),

-- 逃家小兔的标签
(12, '母爱', 'INTEREST'),
(12, '情感教育', 'EDUCATION'),
(12, '简单易懂', 'DIFFICULTY'),

-- 爱心树的标签
(13, '给予与接受', 'INTEREST'),
(13, '情感教育', 'EDUCATION'),
(13, '中等难度', 'DIFFICULTY'),

-- 神奇校车桥梁书版的标签
(14, '科学启蒙', 'INTEREST'),
(14, '科普知识', 'EDUCATION'),
(14, '简单易懂', 'DIFFICULTY'),

-- 大卫，不可以的标签
(15, '行为规范', 'INTEREST'),
(15, '习惯养成', 'EDUCATION'),
(15, '简单易懂', 'DIFFICULTY');

-- 插入推荐书单数据
INSERT INTO recommendation_lists (title, description, cover_image, creator_id, status) VALUES
('3-5岁宝宝必读绘本', '适合3-5岁幼儿的经典绘本，培养阅读兴趣和良好习惯', 'https://img1.baidu.com/it/u=3794253550,2476868249&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=500', 2, 1),
('小学生课外阅读推荐', '适合小学生的课外读物，拓展知识面，培养阅读习惯', 'https://ns-strategy.cdn.bcebos.com/ns-strategy/upload/fc_big_pic/part-00548-610.jpg', 2, 1),
('科普启蒙书单', '培养科学兴趣的科普读物，适合各个年龄段的孩子', 'https://img1.baidu.com/it/u=2968296760,83588160&fm=253&fmt=auto&app=138&f=JPEG?w=800&h=1067', 3, 1),
('经典童话故事集', '世界经典童话故事，培养想象力和道德观念', 'https://img1.baidu.com/it/u=1909972556,377879673&fm=253&fmt=auto&app=138&f=JPEG?w=500&h=667', 3, 1);

-- 插入书单图书关联数据
INSERT INTO recommendation_books (list_id, book_id, sort_order) VALUES
-- 3-5岁宝宝必读绘本
(1, 5, 1),
(1, 6, 2),
(1, 9, 3),
(1, 10, 4),
(1, 12, 5),
(1, 15, 6),

-- 小学生课外阅读推荐
(2, 1, 1),
(2, 2, 2),
(2, 3, 3),
(2, 8, 4),
(2, 11, 5),
(2, 13, 6),

-- 科普启蒙书单
(3, 4, 1),
(3, 8, 2),
(3, 14, 3),

-- 经典童话故事集
(4, 1, 1),
(4, 2, 2),
(4, 11, 3);

-- 插入用户行为数据
INSERT INTO user_behaviors (user_id, book_id, behavior_type, rating, duration) VALUES
-- 儿童用户1(child1)的行为数据 - ID应为6
(6, 1, 'VIEW', NULL, 120),
(6, 1, 'LIKE', NULL, NULL),
(6, 1, 'COLLECT', NULL, NULL),
(6, 1, 'RATE', 5, NULL),
(6, 2, 'VIEW', NULL, 90),
(6, 2, 'RATE', 4, NULL),
(6, 5, 'VIEW', NULL, 60),
(6, 5, 'LIKE', NULL, NULL),
(6, 5, 'COLLECT', NULL, NULL),
(6, 5, 'RATE', 5, NULL),
(6, 6, 'VIEW', NULL, 45),
(6, 6, 'RATE', 4, NULL),

-- 儿童用户2(child2)的行为数据 - ID应为7
(7, 1, 'VIEW', NULL, 100),
(7, 1, 'RATE', 5, NULL),
(7, 3, 'VIEW', NULL, 80),
(7, 3, 'LIKE', NULL, NULL),
(7, 3, 'COLLECT', NULL, NULL),
(7, 3, 'RATE', 4, NULL),
(7, 7, 'VIEW', NULL, 150),
(7, 7, 'LIKE', NULL, NULL),
(7, 7, 'COLLECT', NULL, NULL),
(7, 7, 'RATE', 5, NULL),

-- 儿童用户3(child3)的行为数据 - ID应为8
(8, 5, 'VIEW', NULL, 50),
(8, 5, 'RATE', 5, NULL),
(8, 6, 'VIEW', NULL, 40),
(8, 6, 'LIKE', NULL, NULL),
(8, 6, 'RATE', 4, NULL),
(8, 9, 'VIEW', NULL, 45),
(8, 9, 'COLLECT', NULL, NULL),
(8, 9, 'RATE', 5, NULL),
(8, 10, 'VIEW', NULL, 35),
(8, 10, 'RATE', 4, NULL),

-- 儿童用户4(child4)的行为数据 - ID应为9
(9, 1, 'VIEW', NULL, 110),
(9, 1, 'LIKE', NULL, NULL),
(9, 1, 'RATE', 5, NULL),
(9, 2, 'VIEW', NULL, 95),
(9, 2, 'COLLECT', NULL, NULL),
(9, 2, 'RATE', 4, NULL),
(9, 7, 'VIEW', NULL, 180),
(9, 7, 'RATE', 5, NULL),
(9, 8, 'VIEW', NULL, 120),
(9, 8, 'LIKE', NULL, NULL),
(9, 8, 'RATE', 4, NULL);

-- 插入评论数据
INSERT INTO comments (user_id, book_id, content, rating, status) VALUES
-- 对小王子的评论
(7, 1, '这本书真的很棒！小王子的故事让我明白了什么是真正的友谊和责任。', 5, 1),
(8, 1, '经典中的经典，每次读都有新的感悟。推荐给所有的小朋友。', 5, 1),
(9, 1, '小王子的冒险故事很精彩，让我学会了珍惜身边的人。', 4, 1),

-- 对夏洛的网的评论
(7, 2, '夏洛和威尔伯的友谊真的很感人，看完后我哭了。', 4, 1),
(9, 2, '这本书教会了我什么是真正的友谊，很温暖的故事。', 5, 1),

-- 对窗边的小豆豆的评论
(8, 3, '小豆豆的学校生活真有趣，我也想去这样的学校上学！', 4, 1),

-- 对神奇校车的评论
(7, 4, '神奇校车太酷了！跟着卷毛老师学到了很多科学知识。', 5, 1),

-- 对猜猜我有多爱你的评论
(8, 5, '妈妈给我读这本书的时候，我觉得很温暖。我也很爱妈妈！', 5, 1),
(8, 5, '书中的大兔子和小兔子很可爱，故事很温馨。', 5, 1),

-- 对好饿的毛毛虫的评论
(8, 6, '毛毛虫吃了很多东西，最后变成了美丽的蝴蝶，真神奇！', 4, 1),

-- 对哈利·波特的评论
(8, 7, '哈利·波特的魔法世界太精彩了，我也想收到霍格沃茨的录取通知书！', 5, 1),
(9, 7, '魔法故事很吸引人，哈利、罗恩和赫敏的友谊很棒。', 5, 1),

-- 对昆虫记的评论
(9, 8, '原来昆虫的世界这么有趣，法布尔观察得真仔细。', 4, 1),

-- 对爷爷一定有办法的评论
(8, 9, '爷爷真的很聪明，能把旧东西变成新的宝贝。我也要学习节约。', 5, 1),

-- 对我爸爸的评论
(8, 10, '我的爸爸也像书中的爸爸一样厉害！我很爱爸爸。', 5, 1),

-- 对逃家小兔的评论
(8, 12, '妈妈的爱就像书中的兔妈妈一样，无论我跑到哪里都能找到我。', 5, 1),

-- 对爱心树的评论
(8, 13, '苹果树很伟大，一直为小男孩付出。这个故事让我很感动。', 4, 1),

-- 对大卫，不可以的评论
(8, 15, '大卫有时候很调皮，但是妈妈还是很爱他。我也要做个好孩子。', 4, 1);

-- 插入订单数据
INSERT INTO orders (order_no, user_id, total_amount, payment_method, payment_status, status, receiver_name, receiver_phone, receiver_address) VALUES
('ORD20240101001', 6, 47.00, '支付宝', 1, 3, '张三', '13800138005', '北京市朝阳区某某街道123号'),
('ORD20240101002', 7, 73.00, '微信支付', 1, 3, '李四', '13800138006', '上海市浦东新区某某路456号'),
('ORD20240101003', 8, 67.60, '支付宝', 1, 2, '王五', '13800138007', '广州市天河区某某大道789号'),
('ORD20240101004', 9, 91.00, '微信支付', 1, 1, '赵六', '13800138008', '深圳市南山区某某街321号');

-- 插入订单详情数据
INSERT INTO order_items (order_id, book_id, book_title, book_author, cover_image, price, quantity) VALUES
-- 订单1的详情
(1, 1, '小王子', '安托万·德·圣埃克苏佩里', '/images/xiaowangzi.jpg', 22.00, 1),
(1, 5, '猜猜我有多爱你', '山姆·麦克布雷尼', '/images/caicaiwoyouduoaini.jpg', 35.00, 1),

-- 订单2的详情
(2, 1, '小王子', '安托万·德·圣埃克苏佩里', '/images/xiaowangzi.jpg', 22.00, 1),
(2, 3, '窗边的小豆豆', '黑柳彻子', '/images/chuangbiandexiaodoudou.jpg', 25.00, 1),
(2, 7, '哈利·波特与魔法石', 'J.K.罗琳', '/images/halibote.jpg', 45.00, 1),

-- 订单3的详情
(3, 5, '猜猜我有多爱你', '山姆·麦克布雷尼', '/images/caicaiwoyouduoaini.jpg', 35.00, 1),
(3, 6, '好饿的毛毛虫', '艾瑞·卡尔', '/images/haooedemaomaochong.jpg', 39.80, 1),

-- 订单4的详情
(4, 2, '夏洛的网', 'E.B.怀特', '/images/xialuodewang.jpg', 28.00, 1),
(4, 7, '哈利·波特与魔法石', 'J.K.罗琳', '/images/halibote.jpg', 45.00, 1),
(4, 8, '昆虫记', '让-亨利·法布尔', '/images/kunchongji.jpg', 28.00, 1);
