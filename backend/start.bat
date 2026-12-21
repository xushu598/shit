@echo off
REM 后端启动脚本（Windows）
REM 需先安装 Maven 并配置环境变量，或使用 IDE 运行

cd /d %~dp0
mvn spring-boot:run
