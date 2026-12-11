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

## 环境

- JDK 21 + Gradle 8.14（`/d/develop/env/gradles/8.14/bin/gradle`），命令：`:app:compileJava`。
- 项目无自动化测试，验证以编译 + `npm run build` 为准。
- 本地库名 `scaffold`（虽已 system 化，库名保留）。
