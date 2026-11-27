# 数据库脚本

| 脚本 | 用途 |
|------|------|
| [init_rbac.sql](init_rbac.sql) | **全新库**一键初始化：表结构 + 字典/菜单/超管种子 + Quartz 示例任务 |
| [public.sql](public.sql) | 全量导出（含运行期数据），仅作对照；正式初始化请用 `init_rbac.sql` |

## 全新环境

```bash
createdb scaffold
psql -h 127.0.0.1 -U postgres -d scaffold -f docs/sql/init_rbac.sql
```

脚本使用 `IF NOT EXISTS` / `ON CONFLICT`，可重复执行。已有库升级时需重跑本脚本以补齐 `sys_permission.target_app` 列及归属端数据（脚本末尾的 `UPDATE ... WHERE target_app = 'all'` 是幂等的）。

## 默认数据（RBAC）

- 用户：`admin` / `Admin@123`
- 角色：`ROLE_ADMIN`（种子菜单全量授权）
- 根机构：`平台根机构`（`org_category=root`，`parent_id=0`）
- 超管判定以配置 `scaffold.security.super-admins` 为准，不仅依赖角色码

## 多端与 Tab 权限种子

- `sys_permission.target_app`：`all`（通用）/ `web`（前台）/ `web_admin`（后台）/ `mobile`（预留）。
- web 菜单统一挂在隐藏父级「前端系统」（`w00frontsys000000000000000000000`，`hidden=true`、`target_app='web'`）下，首页 `/` 与患者管理 `/patient` 为其子项；父级在后台权限树可见、web 顶部导航不显示。旧库中若存在更早的「前端门户」父级节点，脚本末尾会幂等删除。
- 患者管理下有 3 个按钮权限（`sys:patient:add/edit/delete`）和 3 个页面内 Tab 权限：
  - `sys:patient:tab:inpatient`（住院患者）
  - `sys:patient:tab:outpatient`（出院患者）
  - `sys:patient:tab:clinic`（门诊患者）
- 上述 web 权限均以 `target_app='web'` 授权给 `ROLE_ADMIN`；后台授权排除了 `id LIKE 'w%'`。
