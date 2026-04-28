-- 创建数据库
CREATE DATABASE IF NOT EXISTS hotel_ordering_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE hotel_ordering_system;

-- 1. 用户表（管理员/员工）
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) DEFAULT 'employee' COMMENT '角色：admin-管理员，employee-员工',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_username (username),
    INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 餐桌表
CREATE TABLE IF NOT EXISTS restaurant_table (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '餐桌ID',
    table_name VARCHAR(50) NOT NULL UNIQUE COMMENT '餐桌名称/编号',
    capacity INT NOT NULL COMMENT '容纳人数',
    status VARCHAR(20) DEFAULT 'available' COMMENT '状态：available-可用，reserved-已预订，occupied-使用中',
    description VARCHAR(255) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='餐桌表';

-- 3. 菜品分类表
CREATE TABLE IF NOT EXISTS dish_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_sort (sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品分类表';

-- 4. 菜品表
CREATE TABLE IF NOT EXISTS dish (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '菜品ID',
    category_id BIGINT NOT NULL COMMENT '分类ID',
    dish_name VARCHAR(100) NOT NULL COMMENT '菜品名称',
    price DECIMAL(10,2) NOT NULL COMMENT '价格',
    description VARCHAR(500) COMMENT '菜品描述',
    image VARCHAR(255) COMMENT '菜品图片URL',
    is_featured TINYINT DEFAULT 0 COMMENT '是否特色菜：0-否，1-是',
    is_popular TINYINT DEFAULT 1 COMMENT '是否大众口味：0-否，1-是',
    status TINYINT DEFAULT 1 COMMENT '状态：0-下架，1-上架',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_category_id (category_id),
    INDEX idx_is_featured (is_featured),
    INDEX idx_is_popular (is_popular),
    INDEX idx_status (status),
    FOREIGN KEY (category_id) REFERENCES dish_category(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';

-- 5. 订单表
CREATE TABLE IF NOT EXISTS `order` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    table_id BIGINT NOT NULL COMMENT '餐桌ID',
    customer_name VARCHAR(50) COMMENT '顾客姓名',
    customer_phone VARCHAR(20) COMMENT '顾客电话',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '订单总金额',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态：pending-待确认，confirmed-已确认，completed-已完成，cancelled-已取消，refunded-已退订',
    order_type VARCHAR(20) DEFAULT 'dine_in' COMMENT '订单类型：dine_in-堂食，reservation-预订',
    reservation_time DATETIME COMMENT '预订时间',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_order_no (order_no),
    INDEX idx_table_id (table_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time),
    FOREIGN KEY (table_id) REFERENCES restaurant_table(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 6. 订单明细表
CREATE TABLE IF NOT EXISTS order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    dish_id BIGINT NOT NULL COMMENT '菜品ID',
    dish_name VARCHAR(100) NOT NULL COMMENT '菜品名称（冗余字段，防止菜品修改影响订单）',
    price DECIMAL(10,2) NOT NULL COMMENT '菜品单价（冗余字段）',
    quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
    subtotal DECIMAL(10,2) NOT NULL COMMENT '小计',
    status VARCHAR(20) DEFAULT 'normal' COMMENT '状态：normal-正常，cancelled-已取消',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_order_id (order_id),
    INDEX idx_dish_id (dish_id),
    FOREIGN KEY (order_id) REFERENCES `order`(id) ON DELETE CASCADE,
    FOREIGN KEY (dish_id) REFERENCES dish(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- 7. 预订记录表（退订记录）
CREATE TABLE IF NOT EXISTS reservation_cancel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '退订记录ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    cancel_reason VARCHAR(500) COMMENT '退订原因',
    cancel_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '退订时间',
    operator_id BIGINT COMMENT '操作人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_order_id (order_id),
    FOREIGN KEY (order_id) REFERENCES `order`(id) ON DELETE RESTRICT,
    FOREIGN KEY (operator_id) REFERENCES sys_user(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预订退订记录表';

-- 插入初始数据

-- 管理员用户（密码：admin123，使用MD5加密）
INSERT INTO sys_user (username, password, nickname, phone, role, status) VALUES
('admin', '0192023a7bbd73250516f069df18b500', '管理员', '13800138000', 'admin', 1);

-- 员工用户（密码：123456）
INSERT INTO sys_user (username, password, nickname, phone, role, status) VALUES
('employee1', 'e10adc3949ba59abbe56e057f20f883e', '张三', '13800138001', 'employee', 1);

-- 餐桌数据
INSERT INTO restaurant_table (table_name, capacity, status, description) VALUES
('A1', 2, 'available', '双人桌'),
('A2', 2, 'available', '双人桌'),
('A3', 2, 'available', '双人桌'),
('B1', 4, 'available', '四人桌'),
('B2', 4, 'available', '四人桌'),
('B3', 4, 'available', '四人桌'),
('C1', 6, 'available', '六人桌'),
('C2', 6, 'available', '六人桌'),
('D1', 8, 'available', '八人桌（包间）'),
('D2', 10, 'available', '十人桌（大包间）');

-- 菜品分类
INSERT INTO dish_category (category_name, sort, status) VALUES
('招牌菜', 1, 1),
('热菜', 2, 1),
('凉菜', 3, 1),
('主食', 4, 1),
('汤品', 5, 1),
('饮品', 6, 1);

-- 菜品数据
INSERT INTO dish (category_id, dish_name, price, description, image, is_featured, is_popular, status, sort) VALUES
-- 招牌菜（特色菜）
(1, '红烧狮子头', 68.00, '精选五花肉，手工制作，口感鲜嫩多汁', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Chinese%20braised%20meatball%20dish%20in%20restaurant%20setting%20professional%20food%20photography&image_size=square_hd', 1, 1, 1, 1),
(1, '宫保鸡丁', 58.00, '经典川菜，花生酥脆，鸡肉嫩滑', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Kung%20Pao%20Chicken%20Chinese%20dish%20with%20peanuts%20chili%20professional%20food%20photography&image_size=square_hd', 1, 1, 1, 2),
(1, '糖醋里脊', 52.00, '外酥里嫩，酸甜可口，老少皆宜', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=sweet%20and%20sour%20pork%20Chinese%20dish%20golden%20color%20professional%20food%20photography&image_size=square_hd', 1, 1, 1, 3),

-- 热菜
(2, '麻婆豆腐', 38.00, '麻辣鲜香，嫩滑可口，下饭神器', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Mapo%20Tofu%20Sichuan%20Chinese%20dish%20spicy%20red%20chili%20oil%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 1),
(2, '鱼香肉丝', 42.00, '咸甜酸辣，味道丰富，经典家常菜', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fish%20fragrant%20shredded%20pork%20Chinese%20dish%20with%20vegetables%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 2),
(2, '水煮肉片', 56.00, '肉质嫩滑，麻辣鲜香，过瘾', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=boiled%20sliced%20meat%20in%20chili%20oil%20Sichuan%20Chinese%20dish%20spicy%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 3),
(2, '回锅肉', 48.00, '肥而不腻，香气四溢，川菜经典', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=twice%20cooked%20pork%20Chinese%20Sichuan%20dish%20with%20garlic%20scallions%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 4),
(2, '干煸四季豆', 32.00, '外焦里嫩，香辣开胃，下饭好菜', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=dry%20fried%20green%20beans%20Chinese%20dish%20Sichuan%20style%20spicy%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 5),

-- 凉菜
(3, '凉拌黄瓜', 18.00, '清爽可口，开胃解腻', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cold%20cucumber%20salad%20Chinese%20appetizer%20garlic%20vinegar%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 1),
(3, '凉拌木耳', 22.00, '脆爽可口，营养丰富', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cold%20wood%20ear%20mushroom%20salad%20Chinese%20appetizer%20with%20vinegar%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 2),
(3, '拍黄瓜', 16.00, '简单美味，开胃小菜', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=smashed%20cucumber%20salad%20Chinese%20style%20garlic%20chili%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 3),

-- 主食
(4, '蛋炒饭', 18.00, '粒粒分明，蛋香浓郁', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=egg%20fried%20rice%20Chinese%20style%20golden%20color%20green%20onion%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 1),
(4, '扬州炒饭', 28.00, '料足味美，营养均衡', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Yangzhou%20fried%20rice%20Chinese%20dish%20with%20eggs%20ham%20vegetables%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 2),
(4, '馒头', 12.00, '暄软可口，传统面食', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=steamed%20buns%20mantou%20Chinese%20white%20fluffy%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 3),
(4, '米饭', 3.00, '香喷喷的白米饭', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=white%20steamed%20rice%20in%20bowl%20Chinese%20style%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 4),

-- 汤品
(5, '紫菜蛋花汤', 16.00, '清淡鲜美，营养丰富', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=seaweed%20egg%20drop%20soup%20Chinese%20light%20soup%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 1),
(5, '番茄蛋汤', 18.00, '酸甜可口，开胃下饭', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=tomato%20egg%20soup%20Chinese%20home%20style%20red%20color%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 2),
(5, '酸辣汤', 22.00, '酸辣开胃，暖身暖胃', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=hot%20and%20sour%20soup%20Chinese%20style%20with%20tofu%20mushrooms%20professional%20food%20photography&image_size=square_hd', 0, 1, 1, 3),

-- 饮品
(6, '可乐', 8.00, '冰爽可口', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cola%20soda%20in%20glass%20with%20ice%20cubes%20restaurant%20setting%20professional%20photography&image_size=square_hd', 0, 1, 1, 1),
(6, '雪碧', 8.00, '清新柠檬味', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Sprite%20soda%20in%20glass%20with%20ice%20lemon%20slice%20restaurant%20professional%20photography&image_size=square_hd', 0, 1, 1, 2),
(6, '橙汁', 18.00, '鲜榨橙汁，维C满满', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20orange%20juice%20in%20glass%20with%20orange%20slices%20restaurant%20professional%20photography&image_size=square_hd', 0, 1, 1, 3),
(6, '茶水', 5.00, '免费续杯', 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Chinese%20tea%20in%20teacup%20traditional%20ceramic%20restaurant%20professional%20photography&image_size=square_hd', 0, 1, 1, 4);
