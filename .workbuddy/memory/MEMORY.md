# 项目长期记忆

## 数据库脚本：改表必须两处同步（用户明确要求，不要再等提醒）

**用户只用 `public.sql`，不要新建独立的增量/升级脚本（如 `xxx_upgrade.sql`）。任何表结构 / 索引 / 字典、菜单、按钮、授权种子 的改动，必须同时落到两个文件：**

1. `docs/sql/public.sql`（**主用**）—— Navicat 全量快照，必须同步，否则视为未完成：
   - 表结构放文件前段（表名字典序），`DROP TABLE IF EXISTS "public"."x";` + `CREATE TABLE "public"."x"`
   - 后段补 `-- Primary Key structure` / `-- Indexes structure` / `-- Uniques structure` 块
   - 种子数据追加到 `-- Records of xxx` 段末尾；`ROLE_ADMIN`（`r01admin00000000000000000000001`）授权主键用 `substr(md5(权限ID || 'r01admin'), 1, 32)`
2. `docs/sql/init_rbac.sql` —— 全新库精简初始化，写成幂等（`IF NOT EXISTS` / `ON CONFLICT DO NOTHING` / `DO UPDATE`），表与种子要和 `public.sql` 一致。

`public.sql` 风格：`varchar(32) COLLATE "pg_catalog"."default"`、`int2`/`int8`、布尔 `'t'/'f'`、时间 `timestamptz(6)`。不要混用 `init_rbac.sql` 的简写。

## 命名与结构

- Java 包 `com.hsrg.system`（原 `com.hsrg.scaffold` 已改）；配置前缀 `system.*`（`system.security` / `system.recycle` / `system.upload` / `system.filedesk` / `system.log`）。
- 表：`sys_*` 后台 / `hs_*` 业务；实体 `SysXxx` / `HsXxx`。
- 日志只有一张表 `sys_audit_log`，`log_type` 区分 `oper`（操作）/ `login`（登录），**不要再按两张表去找**；写入口分别是 `OperLogAspect` 与 `LoginLogRecorder`，隔离规则集中在 `LogServiceImpl#applyScope`。
- Lombok 坑：同一实体里不要出现只差大小写的字段（如 `username` 与 `userName`），访问器会被判定冲突而不生成，编译报 `cannot find symbol`。
- 权限：`sys_permission.target_app`（`all/web/web_admin/mobile`）；超管按配置 `system.security.super-admins` 判定；非超管按 `org_id` 强隔离，登录日志按 `username` 限本人。

## 前端约定

- 两个前端列表查询统一用 `useAutoQuery`（300ms 防抖，输入即查，不要加"查询"按钮）。
- `web-front-admin` 新页面放在 `src/views/system/`，api 放 `src/api/`，菜单靠 `sys_permission.component` 自动挂路由。
- **登录态存 sessionStorage，偏好存 localStorage**：
  - 后台 `web-front-admin` 登录态用 sessionStorage（`admin_ACCESS_TOKEN` / `admin_REFRESH_TOKEN`），关标签页即失效；`utils/auth.ts` 顶层会把早期 localStorage 里的 token 迁过来并删掉残留。
  - 前台 `web-front` 登录态仍在 localStorage（`web_token` / `web_refresh_token`）。
  - 记住账号、网盘目录、阅读器主题/音量等偏好一律留在 localStorage，别跟着搬。
- **token 失效自动续期**：accessToken 过期时用 refreshToken 调 `GET /api/sys/token/refresh` 换新的，续期成功后重放原请求；refreshToken 也失效才退出登录。核心在两端各自的 `src/utils/session.ts`（单飞刷新 + `isAuthFailed` 判定），拦截器在 `src/utils/request.ts`。后端未认证返回 401、权限不足返回 403（`RestAuthenticationEntryPoint` / `RestAccessDeniedHandler`）。
- **字典默认项**：`sys_dict.default_item_id` + `sys_dict.use_default`（开关）。开启后用该字典渲染表单时自动选中默认项。
  - 接口：`GET /sys/dict/getDictItems/{code}` 返回 `{items, useDefault, defaultItemId, defaultValue, defaultText}`；`PUT /sys/dict/setDefault`（按钮权限 `sys:dict:default`）。
  - 默认项被停用/删除时后端自动清引用并关开关；开关关闭时默认项保留但不生效。
  - 前端统一用 `api/dict.ts` 的 `fetchDictOptions(code, asNumber)` 拿 `{options, defaultValue}` 预填表单。
  - 改这两列必须同步 `public.sql` 与 `init_rbac.sql`（init 里有幂等 ALTER 补列）。
- **表单里的账号/密码字段必须显式声明 `autocomplete`**：ant-design-vue 的 `a-form-item name="x"` 会把 name 渲染成 input 的 DOM id（实际是 `form_item_x`），Chromium 的自动填充按 id/name 里的 `username`、`password` 等关键词匹配，于是把登录页保存过的账号密码回填进「新增用户」「修改密码」弹窗——看起来就像"弹窗自带默认值"。
  - 规则：弹窗表单整体加 `autocomplete="off"`（同时关掉姓名/手机号/邮箱的资料自动填充）；账号字段 `autocomplete="off"` + 用不含关键词的 `id`；新密码字段 `autocomplete="new-password"` + `id="new-password"`（Google 官方对注册/改密表单的建议）。
  - 覆盖了 `id` 就要同步给 `a-form-item` 加 `html-for`，否则 label 的 `for` 指向不存在的 id，点标签无法聚焦。
  - 参考实现：`web-front-admin/src/views/system/UserList.vue` 的新增用户弹窗与修改密码弹窗。
- 实际数据库不在本机：`application-dev.yml` 指向 `192.168.1.92:55432`（Postgres）/ `:56379`（Redis）。

## 环境

- JDK 21 + Gradle 8.14（`/d/develop/env/gradles/8.14/bin/gradle`），命令：`:app:compileJava`。
- 项目无自动化测试，验证以编译 + `npm run build` 为准。
- 本地库名 `scaffold`（虽已 system 化，库名保留）。
