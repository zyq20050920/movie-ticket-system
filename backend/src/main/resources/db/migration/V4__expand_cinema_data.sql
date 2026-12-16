-- 扩充演示数据：16 部真实电影、10 个学生账号 + 2 个管理员、12 个未来场次与 8 笔演示订单。
-- 已有 V1/V2/V3 保持不变；所有新账号密码均为 Test@1234，数据库只保存 BCrypt 哈希。

INSERT INTO users (id, username, nickname, password_hash, role, status) VALUES
(5, 'admin02', '运营管理员', '$2a$10$ngRLQsZ2SoJnv.2I6Eaw5OyDFX8.VjlE6VFEnDsP6TGXU3Madlra2', 'ADMIN', 'ACTIVE'),
(6, '2024004', '苏明月', '$2a$10$L9i4oj4CG3x4Z1ksAzPUG.equ6G8E8o/PH5Q.XL9XyG7gP1oXOM22', 'USER', 'ACTIVE'),
(7, '2024005', '顾景行', '$2a$10$haJFuS5ARxdOFdSjbkyJ0.t1HoeKmIRZS5u.Y1JN2Z9sGGrBef5BC', 'USER', 'ACTIVE'),
(8, '2024006', '许嘉宁', '$2a$10$g3wYclVMUH3EgeSTA9cjUOINR8QnErUTv3.dfwaBQWEYsDyRdiP/m', 'USER', 'ACTIVE'),
(9, '2024007', '沈清和', '$2a$10$cDARq4pchj4dD4FVuArXsetOZgxMCxyebKAuexrtewyxPoFhddAbq', 'USER', 'ACTIVE'),
(10, '2024008', '方若溪', '$2a$10$KmOwE.PiVuuDaiZh2hJMUul09mkd29PJk2k.uZblwoDnSkA3XZrN.', 'USER', 'ACTIVE'),
(11, '2024009', '江予辰', '$2a$10$jpWMFoeL52Af/76YRNH2ju9I9EK77q0oPzc418NlN/BKTFlTY/LvK', 'USER', 'ACTIVE'),
(12, '2024010', '唐知遥', '$2a$10$3EH38WHSoLNrcyxc4Kv0OeeqfM2u6RmLDZ9vh8zreLjESC/A4PNq.', 'USER', 'ACTIVE');

INSERT INTO movies (id, title, director, actors, genre, duration_minutes, rating, poster_url, description, release_date, status) VALUES
(9, '流浪地球', '郭帆', '吴京、屈楚萧、李光洁、吴孟达、赵今麦', '科幻/冒险/灾难', 125, 7.9, '/posters/the-wandering-earth.svg',
 '太阳即将毁灭，人类在地球表面建造巨大行星发动机，带着地球寻找新家园。刘启与救援队员在危机中完成了一次跨越星球的救援。', '2019-02-05', '已下架'),
(10, '满江红', '张艺谋', '沈腾、易烊千玺、张译、雷佳音、岳云鹏、王佳怡', '悬疑/喜剧/古装', 159, 7.0, '/posters/full-river-red.svg',
 '南宋绍兴年间，岳飞死后四年，秦桧率兵与金国会谈。会谈前夜金国使者死在驻地，一封密信失踪，小兵张大与亲兵营副统领孙均被迫在限时内找出真凶。', '2023-01-22', '热映'),
(11, '孤注一掷', '申奥', '张艺兴、金晨、咏梅、王传君、王大陆、周也', '犯罪/剧情', 130, 7.0, '/posters/no-more-bets.svg',
 '程序员潘生与模特梁安娜被高薪招聘骗至境外诈骗工厂，在监控与暴力下被迫行骗；警方与受害者家属跨国追查，一场关于欲望与救赎的较量展开。', '2023-08-08', '热映'),
(12, '长安三万里', '谢君伟、邹靖', '杨天翔、凌振赫、吴俊全、宣晓鸣、卢力峰', '动画/历史/剧情', 168, 8.3, '/posters/chang-an.svg',
 '安史之乱后，高适回忆与李白相识相知的一生。从长安到扬州，从少年意气到山河破碎，唐诗与友情在乱世中留下不朽回响。', '2023-07-08', '热映'),
(13, '人生大事', '刘江江', '朱一龙、杨恩又、王戈、刘陆、罗京民', '剧情/家庭', 112, 7.3, '/posters/lighting-up-the-stars.svg',
 '殡葬师莫三妹在一次出殡中遇到孤儿小文，两人从相互嫌弃到彼此依靠。市井烟火与生死离别之间，一段没有血缘的父女情悄然生长。', '2022-06-24', '已下架'),
(14, '误杀', '柯汶利', '肖央、谭卓、陈冲、姜皓文、秦沛', '悬疑/犯罪/剧情', 112, 7.5, '/posters/sheep-without-a-shepherd.svg',
 '父亲李维杰为保护家人，利用从电影中学到的反侦察手法，与警方展开一场高智商周旋。真相、亲情与正义在层层追问中变得扑朔迷离。', '2019-12-13', '已下架'),
(15, '第二十条', '张艺谋', '雷佳音、马丽、赵丽颖、高叶、刘耀文、王骁', '剧情/喜剧', 141, 7.5, '/posters/article-20.svg',
 '挂职检察官韩明被卷入一起正当防卫案件，在情与法、家庭与职责之间反复权衡。一个关于公平正义的朴素追问，成为全片的情感落点。', '2024-02-10', '热映'),
(16, '爱情神话', '邵艺辉', '徐峥、马伊琍、吴越、倪虹洁、周野芒', '剧情/喜剧/爱情', 112, 8.1, '/posters/love-myth.svg',
 '上海弄堂里的中年男人老白，在教邻居画画时与李小姐、格洛瑞亚、前妻蓓蓓产生交集。人到中年的爱情与生活，在柴米油盐和市井日常中缓缓展开。', '2021-12-24', '已下架');

-- 沿用 V2 的“迁移执行日 + N 天”策略，保证新场次在迁移时全部位于未来。
SET @day5 = DATE_ADD(CURRENT_DATE, INTERVAL 5 DAY);
SET @day6 = DATE_ADD(CURRENT_DATE, INTERVAL 6 DAY);
SET @day7 = DATE_ADD(CURRENT_DATE, INTERVAL 7 DAY);

INSERT INTO showtimes (id, movie_id, hall_id, start_time, end_time, price, status) VALUES
(10, 9, 1, TIMESTAMP(@day5, '10:00:00'), TIMESTAMPADD(MINUTE, 125, TIMESTAMP(@day5, '10:00:00')), 88.00, 'ON_SALE'),
(11, 10, 2, TIMESTAMP(@day5, '10:00:00'), TIMESTAMPADD(MINUTE, 159, TIMESTAMP(@day5, '10:00:00')), 68.00, 'ON_SALE'),
(12, 11, 3, TIMESTAMP(@day5, '10:00:00'), TIMESTAMPADD(MINUTE, 130, TIMESTAMP(@day5, '10:00:00')), 42.00, 'ON_SALE'),
(13, 12, 1, TIMESTAMP(@day5, '14:30:00'), TIMESTAMPADD(MINUTE, 168, TIMESTAMP(@day5, '14:30:00')), 88.00, 'ON_SALE'),
(14, 13, 2, TIMESTAMP(@day5, '14:30:00'), TIMESTAMPADD(MINUTE, 112, TIMESTAMP(@day5, '14:30:00')), 68.00, 'ON_SALE'),
(15, 14, 3, TIMESTAMP(@day5, '14:30:00'), TIMESTAMPADD(MINUTE, 112, TIMESTAMP(@day5, '14:30:00')), 42.00, 'ON_SALE'),
(16, 15, 1, TIMESTAMP(@day6, '10:00:00'), TIMESTAMPADD(MINUTE, 141, TIMESTAMP(@day6, '10:00:00')), 88.00, 'ON_SALE'),
(17, 16, 2, TIMESTAMP(@day6, '10:00:00'), TIMESTAMPADD(MINUTE, 107, TIMESTAMP(@day6, '10:00:00')), 68.00, 'ON_SALE'),
(18, 9, 1, TIMESTAMP(@day6, '14:30:00'), TIMESTAMPADD(MINUTE, 125, TIMESTAMP(@day6, '14:30:00')), 88.00, 'ON_SALE'),
(19, 10, 2, TIMESTAMP(@day6, '14:30:00'), TIMESTAMPADD(MINUTE, 159, TIMESTAMP(@day6, '14:30:00')), 68.00, 'ON_SALE'),
(20, 12, 3, TIMESTAMP(@day6, '14:30:00'), TIMESTAMPADD(MINUTE, 168, TIMESTAMP(@day6, '14:30:00')), 42.00, 'ON_SALE'),
(21, 1, 1, TIMESTAMP(@day7, '19:00:00'), TIMESTAMPADD(MINUTE, 173, TIMESTAMP(@day7, '19:00:00')), 88.00, 'ON_SALE');

-- 8 笔演示订单：2 笔待支付、3 笔已支付已出票、2 笔已取消、1 笔已退款。
-- 每笔订单座位固定为 6 排 1、2 座；取消/退款订单的 occupancy_key 为 NULL，座位释放但保留历史。
INSERT INTO orders (order_no, user_id, showtime_id, total_amount, status, pickup_code, created_at, paid_at, refunded_at)
SELECT 'MTDEMO2026001', u.id, s.id, s.price * 2, 'REFUNDED', '880000000001',
       DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 47 HOUR), DATE_SUB(NOW(), INTERVAL 4 HOUR)
FROM users u JOIN showtimes s ON s.id = 10 WHERE u.username = '2024010';

INSERT INTO orders (order_no, user_id, showtime_id, total_amount, status, pickup_code, created_at, paid_at, refunded_at)
SELECT 'MTDEMO2026002', u.id, s.id, s.price * 2, 'PAID', '880000000002',
       DATE_SUB(NOW(), INTERVAL 7 HOUR), DATE_SUB(NOW(), INTERVAL 6 HOUR), NULL
FROM users u JOIN showtimes s ON s.id = 11 WHERE u.username = '2024005';

INSERT INTO orders (order_no, user_id, showtime_id, total_amount, status, pickup_code, created_at, paid_at, refunded_at)
SELECT 'MTDEMO2026003', u.id, s.id, s.price * 2, 'PAID', '880000000003',
       DATE_SUB(NOW(), INTERVAL 6 HOUR), DATE_SUB(NOW(), INTERVAL 5 HOUR), NULL
FROM users u JOIN showtimes s ON s.id = 12 WHERE u.username = '2024006';

INSERT INTO orders (order_no, user_id, showtime_id, total_amount, status, pickup_code, created_at, paid_at, refunded_at)
SELECT 'MTDEMO2026004', u.id, s.id, s.price * 2, 'PAID', '880000000004',
       DATE_SUB(NOW(), INTERVAL 5 HOUR), DATE_SUB(NOW(), INTERVAL 4 HOUR), NULL
FROM users u JOIN showtimes s ON s.id = 13 WHERE u.username = '2024007';

INSERT INTO orders (order_no, user_id, showtime_id, total_amount, status, pickup_code, created_at, paid_at, refunded_at)
SELECT 'MTDEMO2026005', u.id, s.id, s.price * 2, 'CANCELLED', NULL,
       DATE_SUB(NOW(), INTERVAL 1 DAY), NULL, NULL
FROM users u JOIN showtimes s ON s.id = 15 WHERE u.username = '2024008';

INSERT INTO orders (order_no, user_id, showtime_id, total_amount, status, pickup_code, created_at, paid_at, refunded_at)
SELECT 'MTDEMO2026006', u.id, s.id, s.price * 2, 'CANCELLED', NULL,
       DATE_SUB(NOW(), INTERVAL 27 HOUR), NULL, NULL
FROM users u JOIN showtimes s ON s.id = 16 WHERE u.username = '2024009';

INSERT INTO orders (order_no, user_id, showtime_id, total_amount, status, pickup_code, created_at, paid_at, refunded_at)
SELECT 'MTDEMO2026007', u.id, s.id, s.price * 2, 'PENDING_PAYMENT', NULL,
       DATE_SUB(NOW(), INTERVAL 2 HOUR), NULL, NULL
FROM users u JOIN showtimes s ON s.id = 14 WHERE u.username = '2024004';

INSERT INTO orders (order_no, user_id, showtime_id, total_amount, status, pickup_code, created_at, paid_at, refunded_at)
SELECT 'MTDEMO2026008', u.id, s.id, s.price * 2, 'PENDING_PAYMENT', NULL,
       DATE_SUB(NOW(), INTERVAL 1 HOUR), NULL, NULL
FROM users u JOIN showtimes s ON s.id = 17 WHERE u.username = '2024001';

INSERT INTO order_seats (order_id, showtime_id, row_no, col_no, price, occupancy_key)
SELECT o.id, o.showtime_id, seats.row_no, seats.col_no, s.price,
       CASE
           WHEN o.status IN ('PENDING_PAYMENT', 'PAID')
               THEN CONCAT(o.showtime_id, ':', seats.row_no, ':', seats.col_no)
           ELSE NULL
       END
FROM orders o
JOIN showtimes s ON s.id = o.showtime_id
JOIN (SELECT 6 AS row_no, 1 AS col_no UNION ALL SELECT 6, 2) seats
WHERE o.order_no IN (
    'MTDEMO2026001', 'MTDEMO2026002', 'MTDEMO2026003', 'MTDEMO2026004',
    'MTDEMO2026005', 'MTDEMO2026006', 'MTDEMO2026007', 'MTDEMO2026008'
);
