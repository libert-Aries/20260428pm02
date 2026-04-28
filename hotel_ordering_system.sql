-- 酒店点餐系统数据库设计
-- 数据库名: hotel_ordering

-- 创建数据库
CREATE DATABASE IF NOT EXISTS hotel_ordering DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE hotel_ordering;

-- 1. 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    role TINYINT NOT NULL DEFAULT 0 COMMENT '角色：0-普通用户，1-管理员',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 桌位表
CREATE TABLE IF NOT EXISTS tables (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '桌位ID',
    table_number VARCHAR(20) NOT NULL UNIQUE COMMENT '桌号',
    capacity INT NOT NULL COMMENT '容纳人数',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-空闲，1-已预订，2-使用中',
    description VARCHAR(255) COMMENT '描述',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='桌位表';

-- 3. 菜品分类表
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort INT NOT NULL DEFAULT 0 COMMENT '排序',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类表';

-- 4. 菜品表
CREATE TABLE IF NOT EXISTS dishes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜品ID',
    name VARCHAR(100) NOT NULL COMMENT '菜品名称',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    original_price DECIMAL(10,2) COMMENT '原价',
    image VARCHAR(500) COMMENT '图片',
    description VARCHAR(500) COMMENT '描述',
    sales INT NOT NULL DEFAULT 0 COMMENT '销量',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-下架，1-上架',
    is_featured TINYINT NOT NULL DEFAULT 0 COMMENT '是否特色菜：0-否，1-是',
    popularity_score DECIMAL(3,1) NOT NULL DEFAULT 5.0 COMMENT '受欢迎度评分（1-10）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_category_id (category_id),
    INDEX idx_status (status),
    INDEX idx_is_featured (is_featured)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

-- 5. 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    table_id BIGINT COMMENT '桌位ID',
    total_amount DECIMAL(10,2) NOT NULL COMMENT '总金额',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待确认，1-已确认，2-已完成，3-已取消',
    reservation_time DATETIME COMMENT '预订时间',
    actual_time DATETIME COMMENT '实际用餐时间',
    contact_name VARCHAR(50) COMMENT '联系人姓名',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    people_count INT COMMENT '用餐人数',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_user_id (user_id),
    INDEX idx_table_id (table_id),
    INDEX idx_status (status),
    INDEX idx_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 6. 订单详情表
CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单详情ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    dish_id BIGINT NOT NULL COMMENT '菜品ID',
    quantity INT NOT NULL COMMENT '数量',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    amount DECIMAL(10,2) NOT NULL COMMENT '金额',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_id (order_id),
    INDEX idx_dish_id (dish_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单详情表';

-- 7. 桌位预订记录表
CREATE TABLE IF NOT EXISTS table_reservations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '预订ID',
    reservation_no VARCHAR(50) NOT NULL UNIQUE COMMENT '预订号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    table_id BIGINT NOT NULL COMMENT '桌位ID',
    reservation_time DATETIME NOT NULL COMMENT '预订时间',
    people_count INT NOT NULL COMMENT '用餐人数',
    contact_name VARCHAR(50) COMMENT '联系人姓名',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待确认，1-已确认，2-已使用，3-已取消',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_user_id (user_id),
    INDEX idx_table_id (table_id),
    INDEX idx_reservation_time (reservation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='桌位预订记录表';

-- 插入初始数据

-- 管理员用户（密码：admin123，使用BCrypt加密）
INSERT INTO users (username, password, real_name, phone, email, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '系统管理员', '13800138000', 'admin@hotel.com', 1, 1),
('user1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E', '张三', '13800138001', 'zhangsan@example.com', 0, 1);

-- 桌位数据
INSERT INTO tables (table_number, capacity, status, description) VALUES
('A01', 2, 0, '靠窗两人桌'),
('A02', 2, 0, '靠窗两人桌'),
('A03', 4, 0, '四人小桌'),
('A04', 4, 0, '四人小桌'),
('B01', 6, 0, '六人中桌'),
('B02', 6, 0, '六人中桌'),
('B03', 8, 0, '八人大桌'),
('C01', 10, 0, '十人大包厢');

-- 菜品分类
INSERT INTO categories (name, sort, status) VALUES
('热菜', 1, 1),
('凉菜', 2, 1),
('主食', 3, 1),
('汤类', 4, 1),
('饮品', 5, 1);

-- 菜品数据
INSERT INTO dishes (name, category_id, price, original_price, image, description, sales, status, is_featured, popularity_score) VALUES
('宫保鸡丁', 1, 38.00, 48.00, NULL, '经典川菜，鸡肉嫩滑，花生酥脆，麻辣鲜香', 156, 1, 1, 9.5),
('红烧肉', 1, 58.00, 68.00, NULL, '肥而不腻，入口即化，传统工艺制作', 128, 1, 1, 9.2),
('酸菜鱼', 1, 68.00, 78.00, NULL, '选用新鲜草鱼，配以秘制酸菜，酸辣可口', 98, 1, 1, 9.0),
('麻婆豆腐', 1, 28.00, 35.00, NULL, '麻辣鲜香，豆腐嫩滑，下饭神器', 205, 1, 0, 8.8),
('水煮鱼', 1, 58.00, 68.00, NULL, '麻辣鲜香，鱼肉嫩滑，配菜丰富', 85, 1, 0, 8.5),
('拍黄瓜', 2, 18.00, 25.00, NULL, '清爽解腻，开胃小菜', 156, 1, 0, 8.6),
('凉拌木耳', 2, 22.00, 28.00, NULL, '营养丰富，口感爽脆', 120, 1, 0, 8.3),
('扬州炒饭', 3, 28.00, 35.00, NULL, '粒粒分明，配料丰富，色香味俱全', 189, 1, 1, 8.9),
('馒头', 3, 12.00, 15.00, NULL, '手工制作，暄软可口', 145, 1, 0, 7.5),
('西红柿鸡蛋汤', 4, 18.00, 25.00, NULL, '家常汤品，营养丰富', 256, 1, 0, 8.2),
('紫菜蛋花汤', 4, 15.00, 20.00, NULL, '清淡可口，营养丰富', 189, 1, 0, 7.8),
('可乐', 5, 8.00, 10.00, NULL, '冰镇可乐，解渴消暑', 325, 1, 0, 8.0),
('鲜榨橙汁', 5, 28.00, 38.00, NULL, '新鲜橙子压榨，酸甜可口', 156, 1, 1, 8.7);