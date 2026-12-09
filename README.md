# 校园二手物品交易平台 - 部署与启动指南

## 一、 环境要求
- **JDK**: 17
- **数据库**: MySQL 8.0 (本项目使用 WampServer 内置 MySQL)
- **构建工具**: Maven (项目自带 mvnw)

## 二、 启动步骤 (请严格按顺序操作)

1. **启动数据库**：打开 WampServer，等待电脑右下角的 WampServer 图标变为 **绿色**，确认 MySQL 服务已正常运行。
2. **初始化数据**：使用 Navicat 等工具连接本机 MySQL，新建 `secondhand_db` 数据库，并执行本项目 **`sql/secondhand_db_v1.1.sql`** 脚本。
3. **配置数据库**：检查 `src/main/resources/application-dev.yml` 中的数据库账号和密码是否与答辩机一致。
4. **启动服务**：在项目根目录执行 `.\mvnw.cmd spring-boot:run`，或在 IDE 中运行 `SecondhandApplication.java`。
5. **访问系统**：打开浏览器，输入 `http://localhost:8080` 即可进入平台首页。