-- 真实电影、影厅、未来场次与默认账号种子数据
-- 所有账号的登录密码均为 Test@1234，数据库只保存 BCrypt 哈希（cost=10）。

INSERT INTO users (id, username, nickname, password_hash, role, status) VALUES
(1, 'admin01', '票务管理员', '$2a$10$A/DFwmKf0amK2zWM5DjJX.Lr3c5FpGyNdcLEETT0yv.pfNDLn89J.', 'ADMIN', 'ACTIVE'),
(2, '2024001', '林知夏', '$2a$10$A0U0uS6GQjByrfPNtGRbTuaz.wd76K5mnWdxuRnlsU/H5rLM8bP6C', 'USER', 'ACTIVE'),
(3, '2024002', '周予安', '$2a$10$3ISel9DsPt6t6Am4YWU6qeQegDyYnYA7F5miURu4/z.G.uH4WZaBC', 'USER', 'ACTIVE'),
(4, '2024003', '陈星野', '$2a$10$vsa0KYfvqDXgjgiHB/D2KeSAIljBko/cuCMJu6HQkNHXPCDcYv4Zy', 'USER', 'ACTIVE');

INSERT INTO movies (id, title, director, actors, genre, duration_minutes, rating, poster_url, description, release_date, status) VALUES
(1, '流浪地球2', '郭帆', '吴京、刘德华、李雪健、沙溢、宁理、王智、朱颜曼滋', '科幻/冒险/灾难', 173, 8.3, '/posters/the-wandering-earth-2.svg',
 '太阳危机全面爆发后，人类启动移山计划，建造上万台行星发动机推动地球寻找新家园。中国航天员与科研人员再次肩负起拯救地球的使命。', '2023-01-22', '热映'),
(2, '肖申克的救赎', '弗兰克·德拉邦特', '蒂姆·罗宾斯、摩根·弗里曼、鲍勃·冈顿、威廉·赛德勒', '剧情/犯罪', 142, 9.7, '/posters/the-shawshank-redemption.svg',
 '银行家安迪被冤枉入狱，在肖申克监狱结识了瑞德。凭借智慧与坚韧，他在高墙之内守住了希望，也开启了一场漫长的自我救赎。', '1994-09-23', '已下架'),
(3, '星际穿越', '克里斯托弗·诺兰', '马修·麦康纳、安妮·海瑟薇、杰西卡·查斯坦、麦肯吉·弗依、卡西·阿弗莱克', '科幻/冒险/剧情', 169, 9.4, '/posters/interstellar.svg',
 '近未来地球环境恶化，前 NASA 宇航员库珀穿越虫洞，前往遥远星系寻找人类新的家园。跨越时间的亲情与人类存续的希望交织在一起。', '2014-11-12', '即将上映'),
(4, '奥本海默', '克里斯托弗·诺兰', '基里安·墨菲、艾米莉·布朗特、马特·达蒙、小罗伯特·唐尼、弗洛伦丝·皮尤', '剧情/传记/历史', 180, 8.8, '/posters/oppenheimer.svg',
 '二战期间，理论物理学家罗伯特·奥本海默领导曼哈顿计划，研制出人类第一枚原子弹。胜利与毁灭同时降临，他的内心也陷入长久的挣扎。', '2023-08-30', '即将上映'),
(5, '哪吒之魔童闹海', '饺子', '吕艳婷、囧森瑟夫、瀚墨、陈浩、绿绮', '动画/奇幻/喜剧', 144, 8.4, '/posters/ne-zha-2.svg',
 '天劫之后，哪吒与敖丙的灵魂得以保存，却在重塑肉身时遭遇重重阻碍。面对东海龙族的复仇与命运的考验，哪吒再次踏上逆天改命之路。', '2025-01-29', '热映'),
(6, '热辣滚烫', '贾玲', '贾玲、雷佳音、张小斐、杨紫、沙溢', '剧情/喜剧', 129, 7.5, '/posters/yolo.svg',
 '在家宅了多年的杜乐莹在人生低谷中选择练习拳击，从一次次跌倒中重新认识自己。她想要赢一次，也想要为自己认真活一次。', '2024-02-10', '已下架'),
(7, '封神第一部', '乌尔善', '费翔、李雪健、黄渤、于适、陈牧驰、娜然', '动作/奇幻/古装', 148, 7.7, '/posters/creation-of-the-gods.svg',
 '商王殷寿命人寻找长生之术，朝堂暗流涌动。质子姬发在忠义与真相之间艰难抉择，逐渐看清殷寿的野心，并踏上觉醒之路。', '2023-07-20', '热映'),
(8, '消失的她', '崔睿、刘翔', '朱一龙、倪妮、文咏珊、杜江、黄子琪', '悬疑/犯罪/剧情', 121, 6.2, '/posters/lost-in-the-stars.svg',
 '妻子李木子在海岛度假时神秘失踪，丈夫何非焦急寻人。随着调查深入，更多秘密浮出水面，一场精心设计的迷局逐渐展开。', '2023-06-22', '热映');

INSERT INTO halls (id, name, type, row_count, column_count) VALUES
(1, '1号IMAX厅', 'IMAX', 6, 8),
(2, '2号杜比厅', '杜比', 6, 8),
(3, '3号普通厅', '普通', 6, 8);

-- 以迁移执行日（CURRENT_DATE）为基准生成未来 1-4 天的场次，避免种子场次随时间过期。
SET @day1 = DATE_ADD(CURRENT_DATE, INTERVAL 1 DAY);
SET @day2 = DATE_ADD(CURRENT_DATE, INTERVAL 2 DAY);
SET @day3 = DATE_ADD(CURRENT_DATE, INTERVAL 3 DAY);
SET @day4 = DATE_ADD(CURRENT_DATE, INTERVAL 4 DAY);

INSERT INTO showtimes (id, movie_id, hall_id, start_time, end_time, price, status) VALUES
(1, 1, 1, TIMESTAMP(@day1, '10:00:00'), TIMESTAMPADD(MINUTE, 173, TIMESTAMP(@day1, '10:00:00')), 78.00, 'ON_SALE'),
(2, 5, 2, TIMESTAMP(@day1, '14:00:00'), TIMESTAMPADD(MINUTE, 144, TIMESTAMP(@day1, '14:00:00')), 68.00, 'ON_SALE'),
(3, 7, 3, TIMESTAMP(@day1, '19:00:00'), TIMESTAMPADD(MINUTE, 148, TIMESTAMP(@day1, '19:00:00')), 42.00, 'ON_SALE'),
(4, 8, 3, TIMESTAMP(@day2, '14:00:00'), TIMESTAMPADD(MINUTE, 121, TIMESTAMP(@day2, '14:00:00')), 42.00, 'ON_SALE'),
(5, 1, 2, TIMESTAMP(@day2, '19:00:00'), TIMESTAMPADD(MINUTE, 173, TIMESTAMP(@day2, '19:00:00')), 68.00, 'ON_SALE'),
(6, 7, 1, TIMESTAMP(@day3, '19:30:00'), TIMESTAMPADD(MINUTE, 148, TIMESTAMP(@day3, '19:30:00')), 88.00, 'ON_SALE'),
(7, 8, 2, TIMESTAMP(@day3, '13:30:00'), TIMESTAMPADD(MINUTE, 121, TIMESTAMP(@day3, '13:30:00')), 58.00, 'ON_SALE'),
(8, 5, 1, TIMESTAMP(@day4, '15:00:00'), TIMESTAMPADD(MINUTE, 144, TIMESTAMP(@day4, '15:00:00')), 88.00, 'ON_SALE'),
(9, 1, 3, TIMESTAMP(@day4, '19:30:00'), TIMESTAMPADD(MINUTE, 173, TIMESTAMP(@day4, '19:30:00')), 42.00, 'ON_SALE');
