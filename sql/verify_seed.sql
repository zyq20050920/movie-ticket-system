-- 只读验证脚本：检查 movie_ticket 的表结构、迁移记录、种子数据和关键约束。
USE movie_ticket;

SELECT VERSION() AS mysql_version, DATABASE() AS current_db;

SELECT DEFAULT_CHARACTER_SET_NAME AS db_charset, DEFAULT_COLLATION_NAME AS db_collation
FROM information_schema.SCHEMATA
WHERE SCHEMA_NAME = 'movie_ticket';

SHOW TABLES;

-- 期望：6（不含 Flyway 自身的 flyway_schema_history 表）
SELECT COUNT(*) AS core_table_count
FROM information_schema.tables
WHERE table_schema = 'movie_ticket'
  AND table_name IN ('users', 'movies', 'halls', 'showtimes', 'orders', 'order_seats');

-- 期望：V1、V2、V3 三条成功记录
SELECT installed_rank, version, description, success
FROM flyway_schema_history
ORDER BY installed_rank;

-- 期望：users=4, movies=8, halls=3, showtimes=9, orders=0, order_seats=0
SELECT 'users' AS table_name, COUNT(*) AS row_count FROM users
UNION ALL SELECT 'movies', COUNT(*) FROM movies
UNION ALL SELECT 'halls', COUNT(*) FROM halls
UNION ALL SELECT 'showtimes', COUNT(*) FROM showtimes
UNION ALL SELECT 'orders', COUNT(*) FROM orders
UNION ALL SELECT 'order_seats', COUNT(*) FROM order_seats;

SELECT id, title, status, rating, release_date, duration_minutes, poster_url
FROM movies
ORDER BY id;

SELECT id, name, type, row_count, column_count
FROM halls
ORDER BY id;

-- 期望：>= 6（当前执行迁移时为 9）
SELECT COUNT(*) AS future_showtime_count
FROM showtimes
WHERE start_time > NOW();

SELECT s.id, m.title, h.name AS hall, s.start_time, s.end_time, s.price, s.status,
       TIMESTAMPDIFF(MINUTE, s.start_time, s.end_time) AS duration_minutes
FROM showtimes s
JOIN movies m ON m.id = s.movie_id
JOIN halls h ON h.id = s.hall_id
ORDER BY s.start_time, s.id;

-- 账号默认密码均为 Test@1234；BCrypt 哈希应为 60 位，前缀为 $2a$10$
SELECT id, username, nickname, role, status,
       LEFT(password_hash, 7) AS bcrypt_prefix, LENGTH(password_hash) AS hash_length
FROM users
ORDER BY id;

-- 期望：occupancy_key 上的唯一索引，用于约束同一场次同一座位的有效占用
SHOW INDEX FROM order_seats WHERE Key_name = 'uk_order_seats_active_seat';

-- 期望：showtime_id, occupancy_key 上的普通索引，用于座位图查询
SHOW INDEX FROM order_seats WHERE Key_name = 'idx_order_seats_showtime_active';

-- 期望：0，0
SELECT
    (SELECT COUNT(*) FROM (
        SELECT showtime_id, row_no, col_no
        FROM order_seats
        WHERE occupancy_key IS NOT NULL
        GROUP BY showtime_id, row_no, col_no
        HAVING COUNT(*) > 1
    ) duplicate_seats) AS duplicate_seat_groups,
    (SELECT COUNT(*) FROM showtimes a
     JOIN showtimes b ON a.hall_id = b.hall_id AND a.id < b.id
     WHERE a.start_time < b.end_time AND b.start_time < a.end_time) AS overlapping_showtime_pairs;
