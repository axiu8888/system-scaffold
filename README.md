# 前后端管理系统

Java 21 · Spring Boot 3.2 · PostgreSQL · Redis · MyBatis-Plus  
管理端：Vue 3 · TypeScript · Vite · Ant Design Vue 4  
通用前端骨架：Vue 3 · TypeScript · Vite · Ant Design Vue 4（`web-front`）

## 文档索引

| 文档 | 说明 |
|------|------|
| [docs/README.md](docs/README.md) | 文档目录总览 |
| [docs/guide-dev.md](docs/guide-dev.md) | 本地开发与启动 |
| [docs/guide-api.md](docs/guide-api.md) | 接口与 Swagger |
| [docs/rbac-design-v2.md](docs/rbac-design-v2.md) | RBAC / 机构 / 回收站设计（现行） |
| [docs/sql/README.md](docs/sql/README.md) | 数据库脚本说明 |

## 工程结构

| 路径 | 说明 |
|------|------|
| `backend/` | Gradle 多模块根工程 |
| `backend/app/` | Spring Boot 启动模块（业务） |
| `backend/base/core/` | 公共基础库（AOP 日志、SpringDoc 启用等） |
| `web-front-admin/` | 管理端前端 |
| `web-front/` | 通用前端骨架（登录 / 布局 / 路由） |
| `docs/` | 设计与运维文档、SQL |

## 快速开始

### 1. 数据库

```bash
createdb scaffold
psql -d scaffold -f docs/sql/public.sql
```

`public.sql` 是完整快照（表结构 + 种子 + 示例数据），新库和存量库都用它；`docs/sql/init_rbac.sql` 是仅含必要结构与种子的幂等版本，供快速起干净库。

默认账号：`admin` / `Admin@123`

### 2. 后端

需要 **JDK 21**、**Gradle 8.14+**。

修改 `backend/app/src/main/resources/application.yml`（及 `application-dev.yml`）中的库、Redis 后：

```bash
cd backend
# 本机已安装 Gradle 时
gradle-local.bat :app:bootRun
# 或
gradlew.bat :app:bootRun
```

- API：`http://127.0.0.1:8080/api`
- Swagger：`http://127.0.0.1:8080/api/swagger-ui.html`

### 3. 前端（管理端）

```bash
cd web-front-admin
npm install
npm run dev
```

### 4. 前端（通用骨架）

```bash
cd web-front
npm install
npm run dev
```

默认：`http://127.0.0.1:4001`，说明见 [web-front/README.md](web-front/README.md)。

## 已实现能力

- 登录 / JWT（请求头 `Authorization: Bearer <token>`）
- 机构树、用户、角色、菜单权限（含按钮授权；支持内部页 / 外链跳转 / 内嵌 iframe；可配置「仅一个子菜单时自动隐藏父级」）、字典（字典与字典项均支持启用/停用，停用的字典整组不进缓存；支持为字典指定「默认项」并用开关控制是否生效，启用后使用该字典的表单自动预填默认值）
- 多端权限隔离（前台 web / 后台 web_admin / 手机端预留）与元素类型（菜单 / 按钮 / 页面内 Tab）
- 患者管理（住院 / 出院 / 门诊三类，已改造为 **Tab 容器 + 逻辑菜单**：`biz.biz_patients` 表按 `patient_type` 固定过滤拆成三个 Tab，配置驱动、前端零业务代码）
- 调度任务（Quartz：启停、执行一次、日志）
- 日志管理（审计日志：操作日志与登录日志同表，`log_type` 区分；切面自动采集、异步落库、失败原因、traceId 关联、超期自动清理）
- 逻辑删除 → 回收站 → 超期归档
- SpringDoc 接口文档、AOP HTTP 请求日志
- 两个前端的列表查询均为「双向绑定 + 输入即查询」（300ms 防抖，无需点击查询按钮），实现约定见 [docs/guide-dev.md](docs/guide-dev.md)

超管用户名配置（改配置即可）：

```yaml
system:
  security:
    super-admins:
      - admin
```
