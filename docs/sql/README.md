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

脚本使用 `IF NOT EXISTS` / `ON CONFLICT DO NOTHING`，可重复执行。

## 默认数据（RBAC）

- 用户：`admin` / `Admin@123`
- 角色：`ROLE_ADMIN`（种子菜单全量授权）
- 根机构：`平台根机构`（`org_category=root`，`parent_id=0`）
- 超管判定以配置 `scaffold.security.super-admins` 为准，不仅依赖角色码
