# 项目规则

本文件用于约束《电影票务管理系统》的开发过程。后续开发、评审与自动化操作都必须遵守。

## 1. 工作区边界

- 只允许修改本项目工作区（`电影票务管理系统/`）内的文件。
- 不得修改其他课程项目、旧项目、桌面文件与系统配置。
- 不从其他项目复制与本项目无关的代码、配置或数据。

## 2. 环境与运行方式

- 使用本机已安装的 Java 21、Maven、MySQL 8、Node.js、Git，不重复安装或升级环境。
- 不引入 Docker、Docker Compose 或容器化依赖。
- 终端临时找不到 `java`、`mvn`、`node` 时，先查找本机安装路径并临时补充当前会话 `PATH`，不要重新下载安装。
- 后端固定使用 8080 端口，前端开发服务器固定使用 5173 端口。

## 3. 技术栈

- 后端：Spring Boot 4.1.1 + Java 21 + Maven + MySQL 8 + Spring Data JPA + Flyway + Spring Security + JWT + Validation。
- 前端：Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios。
- 未经明确要求，不替换框架、不降级或升级主版本、不混入其他同类技术。

## 4. 目录与代码约定

- 后端代码放在 `backend/`，包名统一以 `com.movieticket` 开头。
- 前端代码放在 `frontend/`，页面放在 `src/views/`，通用组件放在 `src/components/`。
- 数据库相关脚本放在 `sql/`；Flyway 版本化迁移文件放在 `backend/src/main/resources/db/migration/`。
- 本项目数据库固定为 `movie_ticket`，字符集为 `utf8mb4`；不得连接、复用或修改其他项目的数据库。
- 表结构只能通过新增 Flyway 迁移变更，已执行的迁移文件不得修改；种子数据必须使用电影票务领域的真实内容。
- 数据库连接信息只放在本地 `backend/.env`，仓库只保留 `backend/.env.example` 模板。
- 项目文档放在 `docs/`，根目录只保留入口文档与工程配置。
- 接口统一使用 `/api` 前缀；响应统一为 `{ code, message, data }`，成功 `code=0`，失败时 `code` 与 HTTP 状态码一致。
- 除 `/api/health`、`/api/auth/login`、`/api/auth/register` 与静态资源外，其余接口必须登录；`/api/admin/**` 仅 ADMIN 可访问。
- 页面、种子数据与文档只使用电影票务领域术语，不混入其他项目的业务词汇或占位内容。
- 不提交 `target/`、`node_modules/`、`dist/`、`.env`、`logs/`、`uploads/` 等构建产物、密钥与运行时文件。

## 5. 阶段边界

- 第一阶段已完成工程骨架、`/api/health` 与前端首页。
- 第二阶段已完成 `movie_ticket` 数据库、6 张核心表、Flyway 迁移与真实种子数据。
- 第三阶段已完成账号注册登录、JWT 无状态认证、USER/ADMIN 权限基础与前端登录、注册、退出流程。
- 当前阶段不做电影、选座、订单等业务功能；后续按任务单逐步推进，不提前扩大范围。
- 每个阶段完成后必须实际执行构建或测试，并确保前后端能够启动。

## 6. 安全约定

- 不在代码、配置文件、提交记录或文档中写入数据库密码、JWT 密钥、GitHub Token 等敏感信息。
- 敏感配置使用环境变量或本地 `.env` 提供，仓库只保留必要的示例（如有）。
- 业务接口默认需要鉴权；只有健康检查、登录等明确公开的接口可以放行。
- 数据库应用账号使用最小权限，不把管理员密码写入项目；真实密码只保存在本地 `backend/.env`。
- 密码只使用 BCrypt 哈希保存，不保存或记录明文密码；JWT 密钥与数据库密码一样只放在本地 `.env`，并且至少使用 32 字节随机内容。
- JWT Token 不写入日志、文档或提交记录；前端遇到 401 必须清理本地会话并返回登录页。
- 接口权限最终由后端校验，前端路由守卫只负责页面访问体验；管理员接口统一置于 `/api/admin/**` 并受 ADMIN 角色保护。
- 不把本地绝对路径、个人凭据或机器专属配置提交到 Git。

## 7. Git 约定

- 主分支为 `main`，远程仓库为 `origin`（`https://github.com/zyq20050920/movie-ticket-system.git`）。
- 提交信息使用约定式提交，例如 `feat:`、`fix:`、`docs:`、`chore:`。
- 提交前检查 `git status`，确保没有构建产物、密钥或无关文件。
- 不强制推送到 `main`，不覆盖远程已有提交；推送失败时先排查原因。
