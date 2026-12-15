-- 订单交易闭环：
-- 1. 订单状态改为英文状态码，并记录退款时间；
-- 2. 订单座位增加占用唯一键，取消/退款后释放占用但保留历史记录；
-- 3. 使用数据库唯一索引保证同一场次同一座位同时只能存在一条有效占用记录。

ALTER TABLE orders MODIFY COLUMN status VARCHAR(20) NOT NULL DEFAULT '待支付';

UPDATE orders
SET status = CASE status
    WHEN '待支付' THEN 'PENDING_PAYMENT'
    WHEN '已支付已出票' THEN 'PAID'
    WHEN '已取消' THEN 'CANCELLED'
    WHEN '已退款' THEN 'REFUNDED'
    ELSE status
END;

ALTER TABLE orders
    MODIFY COLUMN status ENUM('PENDING_PAYMENT', 'PAID', 'CANCELLED', 'REFUNDED')
        NOT NULL DEFAULT 'PENDING_PAYMENT'
        COMMENT '订单状态：PENDING_PAYMENT/PAID/CANCELLED/REFUNDED';

ALTER TABLE orders
    ADD COLUMN refunded_at DATETIME NULL COMMENT '退款时间' AFTER paid_at;

ALTER TABLE order_seats
    ADD COLUMN occupancy_key VARCHAR(64) NULL COMMENT '占用中的场次座位唯一键，释放后为 NULL' AFTER price;

UPDATE order_seats os
JOIN orders o ON o.id = os.order_id
SET os.occupancy_key = CASE
    WHEN o.status IN ('PENDING_PAYMENT', 'PAID')
        THEN CONCAT(os.showtime_id, ':', os.row_no, ':', os.col_no)
    ELSE NULL
END;

ALTER TABLE order_seats
    ADD UNIQUE KEY uk_order_seats_active_seat (occupancy_key),
    ADD KEY idx_order_seats_showtime_active (showtime_id, occupancy_key);

ALTER TABLE order_seats
    DROP INDEX uk_order_seats_showtime_seat;
