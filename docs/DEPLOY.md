# 部署与联调说明

## 环境要求

| 组件 | 版本 |
|---|---|
| JDK | 17（或 21） |
| Maven | 3.8+ |
| Node.js | 18+ |
| MySQL | 8.x |
| Docker（可选） | 20+ |

> ⚠️ 注意：本机当前安装的是 JDK 25，但 Spring Boot 3.3.5 官方支持到 Java 22。建议安装 JDK 17 或 21 运行后端。

## 本地开发联调

### 1. 初始化数据库

```bash
# 方式一：直接执行 SQL
mysql -uroot -p < sql/schema.sql
mysql -uroot -p < sql/data.sql

# 方式二：手动在客户端执行这两个文件
```

### 2. 启动后端

```bash
cd backend
# 修改 src/main/resources/application.yml 中的数据库账号密码
mvn spring-boot:run
```

- 后端地址：http://localhost:8080
- 接口文档：http://localhost:8080/doc.html
- 默认管理员：`admin / admin123`（启动时自动创建）

### 3. 启动管理后台

```bash
cd admin-web
npm install
npm run dev
```

- 后台地址：http://localhost:5173
- 已配置 `/api` 代理到 8080

### 4. 运行小程序

用微信开发者工具导入 `miniprogram/` 目录。

- 若后端跑在本机，`app.js` 的 `baseUrl` 已配置为 `http://localhost:8080`
- 需在开发者工具中勾选「不校验合法域名」
- 真机调试时需改为局域网 IP 或已备案域名

## Docker 一键部署

```bash
docker compose up -d
```

启动三个服务：
- MySQL（3306，自动执行初始化 SQL）
- 后端（8080）
- 管理后台（80，nginx 反向代理 `/api`）

## 联调清单

| 功能 | 验证点 |
|---|---|
| 登录 | 后台 `admin/admin123` 登录；小程序注册/登录 |
| 非遗管理 | 后台增删改查项目/传承人/地域/分类 |
| 数字图谱 | 后台图谱页 + 小程序图谱页展示关联网络 |
| 知识测试 | 小程序抽题答题、判分、积分奖励 |
| 数据看板 | 后台看板图表数据 |

## 常见问题

1. **后端启动报数据库连接失败**：检查 `application.yml` 的账号密码、数据库是否已创建。
2. **小程序请求失败**：确认后端已启动，且开发者工具关闭域名校验。
3. **端口占用**：8080/5173/3306 被占用时修改配置或释放端口。
