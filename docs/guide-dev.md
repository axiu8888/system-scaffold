# 本地开发指南

## 环境

| 组件 | 版本要求 |
|------|----------|
| JDK | 21 |
| Gradle | 8.14+（推荐使用 `backend/gradle-local.bat` 或本机 `D:\develop\env\gradles\8.14`） |
| Node.js | 18+（前端） |
| PostgreSQL | 14+ |
| Redis | 6+ |

## 后端模块

```
backend/
├── settings.gradle          # include :app, :base:core
├── build.gradle             # 统一版本（Boot 3.2.5 等）
├── app/                     # 业务与启动入口 com.hsrg.scaffold.ScaffoldApplication
└── base/core/               # 基础能力（@EnableSwaggerApi、@EnableHttpLoggingHandler 等）
```

常用命令（在 `backend/` 下）：

```bash
gradle-local.bat :app:compileJava
gradle-local.bat :app:bootRun
```

配置文件：

- `app/src/main/resources/application.yml` — 公共配置  
- `app/src/main/resources/application-dev.yml` — 开发覆盖（如有）

关键配置项：

```yaml
scaffold.security.jwt.header: Authorization   # Bearer Token
scaffold.security.super-admins: [admin]
scaffold.recycle.retain-days: 60
spring.aop.http-logging.print: true       # 请求日志
```

## 前端

```bash
cd web-front-admin
npm install
npm run dev
```

- 开发代理一般指向 `/api` → 后端 `8080`  
- Token 存本地，请求头：`Authorization: Bearer <token>`  
- 路由由登录后菜单动态生成

### 菜单打开方式

菜单管理中通过「打开方式」配置，**不必手写 iframe 组件路径**：

| 打开方式 | 填写 | 落库约定 | 运行时 |
|----------|------|----------|--------|
| 内部页面 | 路由 path + 下拉选页面 | `url`=path，`component`=如 `system/UserList`，`internal_or_external=false` | 动态路由进 `src/views/**` |
| 外链跳转 | `https://...` | `url`=完整地址，`component` 空，`internal_or_external=true` | 新窗口打开，不注册路由 |
| 内嵌页面 | `https://...` | `url`=完整地址，`component=system/Iframe`，`internal_or_external=false` | 路由 `/iframe/{菜单id}`，iframe 加载；目标站若禁嵌套可能空白 |

父级目录选「内部页面」+ 页面 `RouteView` 即可。改菜单后需重新登录或重新拉权限。

## 包结构约定（后端业务）

```
com.hsrg.scaffold.modules.<域>/
  controller/
  service/ + service/impl/
  mapper/
  entity/
  dto/   # 可选
```

当前域：`system`、`recycle`、`quartz`。
