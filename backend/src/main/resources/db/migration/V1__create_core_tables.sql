-- 电影票务管理系统核心表结构
-- 由 Flyway 管理；已执行过的迁移脚本不得修改，后续变更请新增版本文件。

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL COMMENT '账号',
    nickname VARCHAR(50) NOT NULL COMMENT '昵称',
    password_hash VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
    role ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER' COMMENT '角色：USER/ADMIN',
    status ENUM('ACTIVE', 'DISABLED') NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/DISABLED',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username),
    KEY idx_users_role_status (role, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

CREATE TABLE movies (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '电影ID',
    title VARCHAR(100) NOT NULL COMMENT '片名',
    director VARCHAR(100) NOT NULL COMMENT '导演',
    actors VARCHAR(500) NOT NULL COMMENT '主演',
    genre VARCHAR(100) NOT NULL COMMENT '类型',
    duration_minutes INT NOT NULL COMMENT '时长（分钟）',
    rating DECIMAL(3, 1) NOT NULL COMMENT '评分（0-10）',
    poster_url VARCHAR(500) NOT NULL COMMENT '海报地址',
    description TEXT NOT NULL COMMENT '简介',
    release_date DATE NOT NULL COMMENT '上映日期',
    status ENUM('热映', '即将上映', '已下架') NOT NULL DEFAULT '即将上映' COMMENT '状态：热映/即将上映/已下架',
    PRIMARY KEY (id),
    KEY idx_movies_status_release (status, release_date),
    CONSTRAINT chk_movies_duration CHECK (duration_minutes > 0),
    CONSTRAINT chk_movies_rating CHECK (rating >= 0.0 AND rating <= 10.0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='电影表';

CREATE TABLE halls (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '影厅ID',
    name VARCHAR(50) NOT NULL COMMENT '影厅名',
    type ENUM('普通', 'IMAX', '杜比') NOT NULL COMMENT '影厅类型：普通/IMAX/杜比',
    row_count INT NOT NULL COMMENT '座位行数',
    column_count INT NOT NULL COMMENT '座位列数',
    PRIMARY KEY (id),
    UNIQUE KEY uk_halls_name (name),
    CONSTRAINT chk_halls_seat_grid CHECK (row_count > 0 AND column_count > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='影厅表';

CREATE TABLE showtimes (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '场次ID',
    movie_id BIGINT NOT NULL COMMENT '电影ID',
    hall_id BIGINT NOT NULL COMMENT '影厅ID',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    price DECIMAL(8, 2) NOT NULL COMMENT '票价',
    status ENUM('ON_SALE', 'SOLD_OUT', 'CANCELLED') NOT NULL DEFAULT 'ON_SALE' COMMENT '状态：ON_SALE/SOLD_OUT/CANCELLED',
    PRIMARY KEY (id),
    UNIQUE KEY uk_showtimes_hall_start (hall_id, start_time),
    KEY idx_showtimes_movie_start (movie_id, start_time),
    CONSTRAINT fk_showtimes_movie FOREIGN KEY (movie_id) REFERENCES movies (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_showtimes_hall FOREIGN KEY (hall_id) REFERENCES halls (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_showtimes_time CHECK (end_time > start_time),
    CONSTRAINT chk_showtimes_price CHECK (price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='场次表';

CREATE TABLE orders (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(32) NOT NULL COMMENT '订单号',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    showtime_id BIGINT NOT NULL COMMENT '场次ID',
    total_amount DECIMAL(10, 2) NOT NULL COMMENT '订单总金额',
    status ENUM('待支付', '已支付已出票', '已取消', '已退款') NOT NULL DEFAULT '待支付' COMMENT '订单状态',
    pickup_code VARCHAR(20) DEFAULT NULL COMMENT '取票码',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    paid_at DATETIME DEFAULT NULL COMMENT '支付时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_orders_order_no (order_no),
    UNIQUE KEY uk_orders_pickup_code (pickup_code),
    KEY idx_orders_user_created (user_id, created_at),
    KEY idx_orders_showtime (showtime_id),
    KEY idx_orders_status (status),
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_orders_showtime FOREIGN KEY (showtime_id) REFERENCES showtimes (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_orders_total_amount CHECK (total_amount >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单表';

CREATE TABLE order_seats (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单座位ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    showtime_id BIGINT NOT NULL COMMENT '场次ID',
    row_no INT NOT NULL COMMENT '座位行号',
    col_no INT NOT NULL COMMENT '座位列号',
    price DECIMAL(8, 2) NOT NULL COMMENT '票价',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_seats_showtime_seat (showtime_id, row_no, col_no),
    KEY idx_order_seats_order (order_id),
    CONSTRAINT fk_order_seats_order FOREIGN KEY (order_id) REFERENCES orders (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_order_seats_showtime FOREIGN KEY (showtime_id) REFERENCES showtimes (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_order_seats_position CHECK (row_no > 0 AND col_no > 0),
    CONSTRAINT chk_order_seats_price CHECK (price >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单座位表';
