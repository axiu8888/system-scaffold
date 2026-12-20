# 数据库脚本

| 脚本 | 用途 |
|------|------|
| [public.sql](public.sql) | **唯一实际使用的脚本**：全量导出（表结构 + 索引约束 + 种子 + 运行期数据 + 中文注释），新库、存量库都用它 |
| [init_rbac.sql](init_rbac.sql) | 全新库一键初始化（`IF NOT EXISTS` / `ON CONFLICT` 幂等写法），与 `public.sql` 保持一致，作为精简版参考 |

## 表/字段中文注释

全部表与字段的中文 `COMMENT`（表注释 + 字段注释）已**直接包含在 `public.sql` 和 `init_rbac.sql` 中**，不单独维护临时脚本。

- **新库**：直接用 `public.sql` 或 `init_rbac.sql`，注释已随脚本建好，无需额外操作。
- 这些注释会被「系统管理 → 数据库管理 → 数据表」页面读取：字段列表展示中文描述，反推的「SQL 预览」也会带上 `COMMENT ON TABLE/COLUMN` 语句。
- **改注释时两处同步**：`public.sql` 与 `init_rbac.sql` 的 COMMENT 段保持一致。

## 维护约定（改表必读）

**任何表结构、索引、字典/菜单/按钮种子的改动，只维护两个文件，不要再新建增量/升级脚本：**

1. `public.sql`（**主用**）—— 同步完整快照：
   - 表结构放在文件前段（按表名字典序，`DROP TABLE IF EXISTS` + `CREATE TABLE "public"."xxx"`），并补齐 `-- Records of xxx` 段（无数据就留空占位）；
   - 主键/索引/唯一约束放在文件后段对应的 `-- Primary Key structure` / `-- Indexes structure` 块里，同样按表名字典序；
   - 种子数据（如新增菜单、按钮权限、角色授权）追加到对应 `Records of` 段的末尾；`ROLE_ADMIN` 的授权主键用 `substr(md5(权限ID || 'r01admin'), 1, 32)` 生成，与 `init_rbac.sql` 保持一致。
2. `init_rbac.sql` —— 用 `IF NOT EXISTS` / `ON CONFLICT DO NOTHING` / `DO UPDATE` 写成可重复执行的形态，保证与 `public.sql` 的表、种子一致。

> `public.sql` 由 Navicat 从实库导出，字段写成 `varchar(32) COLLATE "pg_catalog"."default"`、`int2`/`int8`、布尔用 `'t'`/`'f'`、时间用 `timestamptz(6)`。手改时请沿用这套写法，不要混入 `init_rbac.sql` 的简写风格，否则 diff 噪音很大，也容易漏掉约束块。
>
> **⚠️ 从实库重新导出时务必勾选 `biz` schema**：Navicat 默认只导出当前 schema（`public`），会漏掉 `biz.biz_patients` / `biz.biz_devices`——而逻辑菜单（`patient*` / `deviceManager*`）正是引用这两张表，漏了会导致重建库后逻辑菜单报错。`public.sql` 文件头部已内置 `CREATE SCHEMA IF NOT EXISTS "biz"` 及两张表的完整 DDL/数据/约束，重新导出后请确认这段仍在（可对照 `init_rbac.sql` 的 biz 段）。
>
> 存量库升级也直接执行 `public.sql`（`DROP TABLE` + `CREATE` 为主，执行前确认数据可重建），不要再单独写 `xxx_upgrade.sql`。

## 全新环境

```bash
createdb scaffold
psql -h 127.0.0.1 -U postgres -d scaffold -f docs/sql/public.sql
```

`public.sql` 以 `DROP TABLE IF EXISTS` + `CREATE TABLE` 为主，执行即得到与当前开发库一致的完整结构、种子和示例数据。若只想快速起一个干净库、不要运行期数据，可改用 `init_rbac.sql`（幂等、只建必要结构 + 种子）。

## 默认数据（RBAC）

- 用户：`admin` / `Admin@123`
- 角色：`ROLE_ADMIN`（种子菜单全量授权）
- 根机构：`平台根机构`（`org_category=root`，`parent_id=0`）
- 超管判定以配置 `system.security.super-admins` 为准，不仅依赖角色码

## 多端与 Tab 权限种子
- `sys_permission.target_app`：`all`（通用）/ `web`（前台）/ `web_admin`（后台）/ `mobile`（预留）。
- web 菜单统一挂在隐藏父级「前端系统」（`w00frontsys000000000000000000000`，`hidden=true`、`target_app='web'`）下，首页 `/` 与患者管理为其子项；父级在后台权限树可见、web 顶部导航不显示。旧库中若存在更早的「前端门户」父级节点，脚本末尾会幂等删除。
- 患者管理（`w02patient...`）是 `menu_type='tabgroup'` 的 Tab 容器，`url` 填可读编码（`patient`），路径由后端生成 `/tab-group/patient`（未填/旧格式回退 `/tab-group/{id}`）。其下 3 个 `logic` 子菜单（各带一份 `sys_logic_menu` 配置 + 列 + 搜索），权限码：
  - `sys:logic:patientInpatient`（住院患者，`fixed_filter={"patient_type":"inpatient"}`）
  - `sys:logic:patientOutpatient`（出院患者，`fixed_filter={"patient_type":"outpatient"}`）
  - `sys:logic:patientClinic`（门诊患者，`fixed_filter={"patient_type":"clinic"}`）
- 三张 Tab 共用数据表 `biz.biz_patients`（原 `public.hs_patient` 改名迁入 `biz` schema），靠 `fixed_filter` 自动按 `patient_type` 隔离。旧的 `sys:patient:add/edit/delete/tab:*` 权限码已弃用。
- 上述 web 权限均以 `target_app='web'` 授权给 `ROLE_ADMIN`；后台授权排除了 `id LIKE 'w%'`。
- 逻辑菜单配置引出了 `sys_logic_menu` 新列 `fixed_filter`（JSON 固定过滤条件）；`public.sql` 的全量 INSERT 与 `init_rbac.sql` 的幂等建表/种子都已同步。

## 日志表

| 表 | 说明 |
|----|------|
| `sys_audit_log` | 审计日志。操作日志与登录日志合并为一张表，`log_type` 区分类型 |

- `log_type=oper`：`OperLogAspect` 切所有标注 `@AopWebPointCut` 的控制器，默认只记 POST/PUT/PATCH/DELETE，标题取 `@Operation(summary)`；异步落库，`trace_id` 可回查服务端文件日志。
- `log_type=login`：登录成功、失败（含密码错误）、登出三类事件，`business_type=LOGIN/LOGOUT`，`status=0` 成功 / `1` 失败。登录是匿名接口，切面拿不到上下文，由 `LoginLogRecorder` 在 `LoginController` 中显式埋点。
- 合并后两类记录共用 `create_time / ip / status / username / trace_id` 等基础字段，其余字段按类型留空（登录记录没有请求参数与耗时，操作记录没有失败原因）。
- 表**不继承** `BaseLogicEntity`，没有 `del_flag`，按 `create_time` 物理清理；操作日志保留 `system.log.retention-days`（默认 90 天），登录日志保留 `system.log.login-retention-days`（默认 180 天，安全回溯需要），`LogCleanJob` 每天 03:30 执行。
- 数据隔离：非超管的操作日志按 `org_id` 限定本机构，登录日志只能看本人 `username`。合并成一张表后两条规则写在同一个 OR 条件里（`LogServiceImpl#applyScope`），删除与清空同样套用。
- 菜单只有一个「审计日志」（`p09auditlog...`，`/system/log`），按钮权限 `sys:log:remove`、`sys:log:clean`。
- 表、索引、菜单与授权均已包含在 `public.sql` 中，执行该脚本即可（`init_rbac.sql` 同样已包含）。

## 字典默认项

`sys_dict` 增加两列，用于「指定字典默认项 + 开关控制是否生效」：

| 列 | 类型 | 说明 |
|----|------|------|
| `default_item_id` | `varchar(32)` | 默认字典项 ID，指向 `sys_dict_item.id`；空表示未设置 |
| `use_default` | `boolean NOT NULL DEFAULT false` | 是否启用默认项 |

- 存量库补列（幂等，已在 `init_rbac.sql` 里）：
  ```sql
  ALTER TABLE sys_dict ADD COLUMN IF NOT EXISTS default_item_id varchar(32);
  ALTER TABLE sys_dict ADD COLUMN IF NOT EXISTS use_default boolean NOT NULL DEFAULT false;
  ```
- 按钮权限 `sys:dict:default`（「设置默认项」），挂在「字典管理」下，授权给 `ROLE_ADMIN`。
- 详细用法见 [guide-dev.md 字典默认项](../guide-dev.md)。

