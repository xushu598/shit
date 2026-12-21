# 滁州非遗数字导览与徽章系统

面向滁州非遗数字化传播的双端系统。Web 端用于内容维护，微信小程序面向大众，提供主题路线、线上任务和数字徽章。

> 当前版本是可运行的 MVP 基线。演示数据不代表已核验的非遗事实，公开地址、级别、保护单位、坐标和授权仍需以官方来源逐项确认。

## 技术栈

| 端 | 技术 |
|---|---|
| 后端 | Spring Boot 3.3.5、Java 17、MyBatis-Plus 3.5.7、MySQL 8、JWT、Knife4j |
| 管理后台 | Vue 3、Vite、Element Plus、Pinia、Vue Router、Axios、ECharts |
| 小程序 | 微信原生小程序 WXML/WXSS/JavaScript |

## 核心功能

### Web 管理端

- 非遗项目、传承人公开名录、地域和分类管理。
- 主题路线、路线点位、路线任务、资料来源和数字徽章管理。
- 数据看板、用户和权限管理。

### 微信小程序

- 非遗项目浏览、检索和详情，详情页展示公开传承人名录。
- 主题路线列表、路线点位和任务说明。
- 阅读任务和知识题任务。
- 完成任务后自动获得数字徽章，并防止重复领取。
- 非遗知识测试、数字图谱关联浏览。
- 我的徽章、积分和个人档案。

## 核心闭环

1. 管理员在 Web 端创建主题路线、点位、任务和徽章。
2. 用户在小程序浏览路线并完成线上任务。
3. 后端记录进度，达到条件后发放徽章。
4. 用户在小程序查看徽章，后台同步统计数据。

## 目录结构

```text
chuzhou-ich/
├── backend/       # Spring Boot 后端
├── admin-web/     # Vue 3 + Element Plus 管理后台
├── miniprogram/   # 微信原生小程序
└── sql/           # 建表和演示数据
```

## 本地启动

### 1. 数据库

编辑 `backend/src/main/resources/application.yml`，或设置环境变量：

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`

默认数据库名为 `cz_ich`。先执行：

```text
sql/schema.sql
sql/data.sql
```

也可以运行 `init-db.bat`。正式部署前请参考 `.env.example` 设置 `DB_PASSWORD` 和 `JWT_SECRET`，不要把默认值提交到公开仓库。

### 2. 后端

```text
cd backend
mvn spring-boot:run
```

接口文档：`http://localhost:8081/doc.html`

默认管理员：`admin / admin123`

### 3. 管理后台

```text
cd admin-web
npm install
npm run dev
```

访问：`http://localhost:5173`

### 4. 小程序

使用微信开发者工具导入 `miniprogram/` 目录，在开发阶段可选择不校验合法域名。项目不再申请 `scope.userLocation`。

小程序默认请求 `http://127.0.0.1:8081`。真机调试时，可修改 `miniprogram/utils/config.js` 为电脑局域网 IP 或已备案 HTTPS 域名。

## 关键接口

### 公共浏览

- `GET /api/heritage/project/page`
- `GET /api/heritage/project/{id}`
- `GET /api/heritage/inheritor/page`
- `GET /api/routes`
- `GET /api/routes/{id}`

### 登录后

- `POST /api/auth/login`
- `POST /api/auth/register`
- `GET /api/auth/me`
- `GET /api/routes/{id}/progress`
- `POST /api/routes/{id}/progress`
- `GET /api/badges/mine`
- `GET /api/quiz/questions`
- `POST /api/quiz/submit`

### 管理员

- `GET /api/admin/routes/list`
- `POST /api/admin/routes`
- `PUT /api/admin/routes`
- `DELETE /api/admin/routes/{id}`
- 路线点位、任务和徽章接口位于 `/api/admin/routes/**`
- 资料来源接口位于 `/api/admin/sources/**`

## 尚未完成和注意事项

- 路线点位坐标尚未核验，演示数据中经纬度保持 `NULL`。
- 已按滁州市文化馆官方名录页和补充清单写入 74 个项目、58 名传承人、6 条路线和 4 个徽章。
- 官方名录页未公开个人传承人姓名，数据库暂不写入虚构姓名或私人信息。
- 坐标、开放状态和媒体授权均标记为未核验，不能用“真实核验”表述。
- 定位打卡相关代码已移除；数字图谱和知识测试已接入首页快捷入口，测试题数据以官方公开名录字段为准。
- `admin-web` 已增加路线点位、任务和资料来源 CRUD 页面。
- 后端干净构建受当前执行环境限制，本轮仅完成源码和页面级校验。

## 数据原则

- 只使用政府、文化馆、非遗名录和公开地图来源。
- 每条资料记录来源网址、访问日期和可信等级。
- 未现场核验时不写“已核验”。
- 不使用传承人私人住址、电话和未授权照片。
- 路线地图连线只表示主题关联，不作为真实导航路线。
