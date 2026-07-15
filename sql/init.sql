-- 创建数据库
CREATE DATABASE IF NOT EXISTS library_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE library_db;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'user' COMMENT 'admin / user',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 图书表
CREATE TABLE IF NOT EXISTS books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL COMMENT '书名',
    author VARCHAR(100) COMMENT '作者',
    isbn VARCHAR(20) UNIQUE COMMENT 'ISBN',
    publisher VARCHAR(100) COMMENT '出版社',
    category VARCHAR(50) COMMENT '分类',
    total_copies INT DEFAULT 1 COMMENT '总库存',
    available_copies INT DEFAULT 1 COMMENT '可借数量',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

-- 借阅记录表
CREATE TABLE IF NOT EXISTS borrow_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    book_id BIGINT NOT NULL,
    borrow_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    return_time DATETIME,
    status VARCHAR(20) NOT NULL DEFAULT 'borrowed' COMMENT 'borrowed / returned',
    INDEX idx_user_id (user_id),
    INDEX idx_book_id (book_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅记录表';

-- 插入默认管理员账号 (密码: admin123，BCrypt加密)
-- BCrypt hash for 'admin123'
INSERT INTO users (username, password, role) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'admin')
ON DUPLICATE KEY UPDATE username=username;

-- 插入默认普通用户 (密码: user123)
INSERT INTO users (username, password, role) VALUES
('user', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', 'user')
ON DUPLICATE KEY UPDATE username=username;

-- 插入示例图书
INSERT INTO books (title, author, isbn, publisher, category, total_copies, available_copies) VALUES
('三体', '刘慈欣', '9787536692930', '重庆出版社', '科幻', 5, 5),
('活着', '余华', '9787530214664', '北京十月文艺出版社', '文学', 3, 3),
('红楼梦', '曹雪芹', '9787020002207', '人民文学出版社', '古典文学', 2, 2),
('深入理解Java虚拟机', '周志明', '9787111421900', '机械工业出版社', '计算机', 4, 4),
('Spring实战', 'Craig Walls', '9787115417305', '人民邮电出版社', '计算机', 3, 3)
ON DUPLICATE KEY UPDATE title=title;
