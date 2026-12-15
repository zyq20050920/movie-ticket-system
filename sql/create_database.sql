-- 创建本项目独立数据库。只创建，不删除或修改任何已有数据库。
-- 需要 MySQL 管理员账号执行；表结构不在此脚本中创建，由 Flyway 自动管理。
CREATE DATABASE IF NOT EXISTS movie_ticket
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

-- 专用应用账号与授权请参考 docs/DATABASE.md。
-- 不要把真实密码写入本文件或提交到 Git。
