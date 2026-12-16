# 前后端管理系统 — 用户 / 角色 / 权限 / 机构 设计稿 v1

> **已废止。** 请以 [rbac-design-v2.md](rbac-design-v2.md) 为准。本文仅保留历史对照。  
> 对齐参考系统（support）：部门角色、数据规则、多端授权  
> 机构类型：字典配置（建议默认：医院 / 科室 / 病区），**每个子机构数据与授权独立**  
> 前端约定：Vue3 + TS + Vite + Ant Design Vue 3  
> 后端约定：Java 17、Spring Boot 3、PostgreSQL、Redis、MyBatis-Plus  
> 状态：**历史稿，勿再按此实现**

---

## 1. 设计原则（相对参考系统的取舍）

| 点 | 参考系统 | 本系统 |
|----|----------|--------|
| 机构类型 | Java 枚举 `OrgTypeEnum`（root/distributor/hospital/...） | **字典 `org_category`**，默认项：医院/科室/病区，可扩展 |
| 子机构 | 树形挂靠，角色可 `downward` 向下复用 | **树形仍保留（展示/归属）**，但默认 **互不共享用户/角色/权限数据**；每个机构自有角色池、权限池 |
| 全局角色 | `sys_role` + `org_id` | 保留；增加 `scope_type`：平台级 / 机构级 |
| 部门角色 | `sys_depart_role*` | 保留为 **机构角色**（命名 `sys_org_role*`） |
| 数据规则 | `sys_permission_data_rule` + 角色/机构绑定 | 对齐保留 |
| 多端授权 | `sys_role_permission.target_app` + 字典 `app_type` | 对齐保留 |
| 业务类型授权 | `sys_business_type*`（偏算法业务） | **保留表结构**，业务项按通用业务模块改造（见 §3.12） |
| 主键 | UUID varchar(32) | **UUID** `varchar(32)`，与参考一致，便于迁移习惯 |

**“子机构独立”落地约定：**

1. 用户通过 `sys_user_org` 绑定一个或多个机构；登录后 JWT 携带当前 `orgId`。  
2. 列表查询默认强制 `org_id = 当前机构`（平台超管除外）。  
3. 机构角色、机构权限池、机构级菜单授权均按 `org_id` 隔离，**不自动继承父机构**。  
4. 父子关系仅用于组织树展示与（可选）统计；不用于数据穿透，除非显式配置数据规则。

---

## 2. ER 关系（逻辑）

```
sys_user ──< sys_user_role >── sys_role ──< sys_role_permission >── sys_permission
                                      │              │                    │
                                      │         target_app            parent_id 树
                                      │         data_rule_ids              │
                                      │                                    └─ sys_permission_data_rule
                                      └─ org_id（机构级角色）

sys_user ──< sys_user_org >── sys_org (parent_id 树, org_category 字典)
sys_org  ──< sys_org_permission >── sys_permission（机构可用权限池）
sys_org  ──  sys_org_role ──< sys_org_role_user >── sys_user
                  └─< sys_org_role_permission >── sys_permission

sys_role / sys_org_role / sys_role_permission 均可关联 data_rule_ids
sys_business_module ──< sys_business_permission >── (target: role | role_app)
sys_dict / sys_dict_item（含 org_category、app_type、user_status…）
```

---

## 3. 数据库表设计（PostgreSQL DDL 草案）

> 约定：时间用 `timestamptz`；布尔用 `boolean`；软删 `del_flag smallint`（0 正常 / 1 删除）；审计四字段齐全。

### 3.0 公共说明

```sql
-- 建议统一 schema
-- CREATE SCHEMA IF NOT EXISTS scaffold;  -- 可选
```

### 3.1 字典

```sql
-- 字典主表
CREATE TABLE sys_dict (
  id            varchar(32)  PRIMARY KEY,
  dict_name     varchar(50)  NOT NULL,
  dict_code     varchar(64)  NOT NULL,
  description   varchar(255),
  type          smallint     DEFAULT 0,          -- 预留：0 普通
  del_flag      smallint     NOT NULL DEFAULT 0,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz,
  CONSTRAINT uk_sys_dict_code UNIQUE (dict_code)
);

-- 字典项
CREATE TABLE sys_dict_item (
  id            varchar(32)  PRIMARY KEY,
  dict_id       varchar(32)  NOT NULL REFERENCES sys_dict(id),
  item_text     varchar(100) NOT NULL,           -- 显示名
  item_value    varchar(100) NOT NULL,           -- 存库值
  description   varchar(255),
  sort_order    int          DEFAULT 0,
  status        smallint     NOT NULL DEFAULT 1, -- 1 启用 0 禁用
  org_id        varchar(32),                     -- 可选：机构私有字典项；空=全局
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz,
  CONSTRAINT uk_sys_dict_item UNIQUE (dict_id, item_value, org_id)
);

COMMENT ON TABLE sys_dict IS '数据字典';
COMMENT ON TABLE sys_dict_item IS '数据字典项';
```

**内置字典（初始化数据建议）：**

| dict_code | 用途 | 建议项 (value = text) |
|-----------|------|------------------------|
| `org_category` | 机构类型 | `hospital=医院`, `department=科室`, `ward=病区`（可后续加 `outpatient` 等） |
| `app_type` | 多端客户端 | `web_admin=管理后台`, `web_doctor=医生端`, `app_patient=患者端`… |
| `user_status` | 用户状态 | `1=正常`, `2=冻结` |
| `menu_type` | 菜单类型 | `catalog=一级菜单`, `menu=子菜单`, `button=按钮`, `tab=页面内 Tab`, `group=分组` |
| `sex` | 性别 | `1=男`, `2=女` |
| `del_flag` | 删除标记 | `0=正常`, `1=已删除` |
| `enable_status` | 通用启用 | `1=启用`, `0=停用` |

### 3.2 机构 `sys_org`

```sql
CREATE TABLE sys_org (
  id              varchar(32)  PRIMARY KEY,
  parent_id       varchar(32),                   -- 空=顶级（如某医院）
  org_name        varchar(100) NOT NULL,
  org_name_abbr   varchar(50),
  org_category    varchar(50)  NOT NULL,          -- 字典 org_category.item_value
  org_code        varchar(64),                   -- 层级编码，便于前缀查询（可选）
  code            varchar(64),                   -- 外部编码/医院编号
  sort_order      int          DEFAULT 0,
  address         varchar(255),
  mobile          varchar(20),
  memo            varchar(255),
  status          smallint     NOT NULL DEFAULT 1, -- 1 启用 0 停用
  del_flag        smallint     NOT NULL DEFAULT 0,
  -- 独立机构标识：1=独立租户单元（默认：医院及用户指定的独立节点为 1）
  independent     smallint     NOT NULL DEFAULT 1,
  create_by       varchar(32),
  create_time     timestamptz  NOT NULL DEFAULT now(),
  update_by       varchar(32),
  update_time     timestamptz
);

CREATE INDEX idx_sys_org_parent ON sys_org(parent_id);
CREATE INDEX idx_sys_org_code ON sys_org(org_code);
CREATE INDEX idx_sys_org_category ON sys_org(org_category);

COMMENT ON TABLE sys_org IS '机构（医院/科室/病区等，类型来自字典）';
COMMENT ON COLUMN sys_org.independent IS '1=数据与授权独立；子机构默认独立';
COMMENT ON COLUMN sys_org.org_category IS '字典 org_category 的 item_value';
```

### 3.3 用户 `sys_user`

```sql
CREATE TABLE sys_user (
  id              varchar(32)  PRIMARY KEY,
  username        varchar(50)  NOT NULL,
  realname        varchar(50)  NOT NULL,
  password        varchar(128) NOT NULL,
  salt            varchar(50),
  avatar          text,
  birthday        date,
  sex             smallint,
  email           varchar(80),
  phone           varchar(20),
  org_id          varchar(32),                   -- 当前登录机构（会话冗余）
  status          smallint     NOT NULL DEFAULT 1, -- 1 正常 2 冻结
  del_flag        smallint     NOT NULL DEFAULT 0,
  user_type       varchar(30),                   -- 如 doctor/therapist/nurse；可字典化
  work_no         varchar(32),
  post            varchar(50),
  user_identity   smallint     DEFAULT 1,        -- 1 成员 2 上级
  fail_times      int          DEFAULT 0,
  create_by       varchar(32),
  create_time     timestamptz  NOT NULL DEFAULT now(),
  update_by       varchar(32),
  update_time     timestamptz,
  CONSTRAINT uk_sys_user_username UNIQUE (username)
);

CREATE INDEX idx_sys_user_org ON sys_user(org_id);
CREATE INDEX idx_sys_user_phone ON sys_user(phone);
```

### 3.4 用户 ↔ 机构

```sql
CREATE TABLE sys_user_org (
  id            varchar(32)  PRIMARY KEY,
  user_id       varchar(32)  NOT NULL,
  org_id        varchar(32)  NOT NULL,
  active        smallint     NOT NULL DEFAULT 0, -- 1=默认登录机构
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz,
  CONSTRAINT uk_sys_user_org UNIQUE (user_id, org_id)
);

CREATE INDEX idx_sys_user_org_org ON sys_user_org(org_id);
```

### 3.5 角色（平台 / 机构级）`sys_role`

```sql
CREATE TABLE sys_role (
  id            varchar(32)  PRIMARY KEY,
  role_name     varchar(50)  NOT NULL,
  role_code     varchar(64)  NOT NULL,
  description   varchar(255),
  org_id        varchar(32),                   -- 空=平台角色；非空=该机构自有角色
  scope_type    smallint     NOT NULL DEFAULT 1, -- 0 平台 1 机构
  -- 是否允许子机构「选用」本角色模板（默认 0=否，落实子机构独立）
  share_child   smallint     NOT NULL DEFAULT 0,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz,
  CONSTRAINT uk_sys_role_code_org UNIQUE (role_code, org_id)
);

CREATE INDEX idx_sys_role_org ON sys_role(org_id);
```

### 3.6 用户 ↔ 角色

```sql
CREATE TABLE sys_user_role (
  id            varchar(32)  PRIMARY KEY,
  user_id       varchar(32)  NOT NULL,
  role_id       varchar(32)  NOT NULL,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz,
  CONSTRAINT uk_sys_user_role UNIQUE (user_id, role_id)
);
```

### 3.7 权限 / 菜单 `sys_permission`

```sql
CREATE TABLE sys_permission (
  id                    varchar(32)  PRIMARY KEY,
  parent_id             varchar(32),
  name                  varchar(50)  NOT NULL,
  perms                 varchar(255),            -- 按钮权限码，如 sys:user:add
  perms_type            varchar(5),              -- 1 显示 2 禁用
  icon                  varchar(100),
  component             varchar(200),            -- 前端组件路径
  component_name        varchar(100),
  url                   varchar(255),            -- 路由 path
  redirect              varchar(255),
  sort_no               numeric(10,2) DEFAULT 0,
  menu_type             varchar(32)  NOT NULL,   -- 字典 menu_type
  is_leaf               boolean      DEFAULT false,
  is_route              boolean      DEFAULT true,
  keep_alive            boolean      DEFAULT true,
  hidden                boolean      DEFAULT false,
  hide_tab              boolean      DEFAULT false,
  always_show           boolean      DEFAULT true,
  internal_or_external  boolean      DEFAULT false, -- false 内部 true 外链
  description           varchar(255),
  rule_flag             smallint     DEFAULT 0,  -- 是否配置了数据规则
  status                smallint     DEFAULT 1,  -- 按钮有效性等
  del_flag              smallint     NOT NULL DEFAULT 0,
  create_by             varchar(32),
  create_time           timestamptz  NOT NULL DEFAULT now(),
  update_by             varchar(32),
  update_time           timestamptz
);

CREATE INDEX idx_sys_permission_parent ON sys_permission(parent_id);
CREATE INDEX idx_sys_permission_perms ON sys_permission(perms);
```

### 3.8 角色 ↔ 权限（含多端）`sys_role_permission`

```sql
CREATE TABLE sys_role_permission (
  id              varchar(32)  PRIMARY KEY,
  role_id         varchar(32)  NOT NULL,
  permission_id   varchar(32)  NOT NULL,
  data_rule_ids   varchar(500),                -- 逗号分隔的数据规则 id
  target_app      varchar(64),                 -- 字典 app_type；空=管理后台默认端
  operate_date    timestamptz,
  operate_ip      varchar(64),
  create_by       varchar(32),
  create_time     timestamptz  NOT NULL DEFAULT now(),
  update_by       varchar(32),
  update_time     timestamptz
);

CREATE UNIQUE INDEX uk_sys_role_perm_app
  ON sys_role_permission (role_id, permission_id, COALESCE(target_app, ''));
CREATE INDEX idx_sys_role_perm_role ON sys_role_permission(role_id);
CREATE INDEX idx_sys_role_perm_app ON sys_role_permission(target_app);
```

### 3.9 数据规则 `sys_permission_data_rule`

```sql
CREATE TABLE sys_permission_data_rule (
  id               varchar(32)  PRIMARY KEY,
  permission_id    varchar(32)  NOT NULL,
  rule_name        varchar(50)  NOT NULL,
  rule_column      varchar(64),                 -- 字段名，如 org_id
  rule_conditions  varchar(32),                 -- =, !=, >, <, LIKE, IN, USE_SQL_RULES…
  rule_value       varchar(500),                -- 支持占位：#{sys_org_code} 等
  status           smallint     NOT NULL DEFAULT 1,
  create_by        varchar(32),
  create_time      timestamptz  NOT NULL DEFAULT now(),
  update_by        varchar(32),
  update_time      timestamptz
);

CREATE INDEX idx_sys_perm_rule_perm ON sys_permission_data_rule(permission_id);
```

### 3.10 机构权限池 `sys_org_permission`

```sql
-- 某机构「可用」的菜单/按钮上限（从平台菜单中划拨）
CREATE TABLE sys_org_permission (
  id              varchar(32)  PRIMARY KEY,
  org_id          varchar(32)  NOT NULL,
  permission_id   varchar(32)  NOT NULL,
  data_rule_ids   varchar(500),
  create_by       varchar(32),
  create_time     timestamptz  NOT NULL DEFAULT now(),
  update_by       varchar(32),
  update_time     timestamptz,
  CONSTRAINT uk_sys_org_permission UNIQUE (org_id, permission_id)
);
```

### 3.11 机构角色（对齐参考 sys_depart_role）

```sql
CREATE TABLE sys_org_role (
  id            varchar(32)  PRIMARY KEY,
  org_id        varchar(32)  NOT NULL,
  role_name     varchar(50)  NOT NULL,
  role_code     varchar(64)  NOT NULL,
  description   varchar(255),
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz,
  CONSTRAINT uk_sys_org_role UNIQUE (org_id, role_code)
);

CREATE TABLE sys_org_role_user (
  id            varchar(32)  PRIMARY KEY,
  user_id       varchar(32)  NOT NULL,
  org_role_id   varchar(32)  NOT NULL,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz,
  CONSTRAINT uk_sys_org_role_user UNIQUE (user_id, org_role_id)
);

CREATE TABLE sys_org_role_permission (
  id              varchar(32)  PRIMARY KEY,
  org_id          varchar(32)  NOT NULL,
  org_role_id     varchar(32)  NOT NULL,
  permission_id   varchar(32)  NOT NULL,
  data_rule_ids   varchar(500),
  operate_date    timestamptz,
  operate_ip      varchar(64),
  create_by       varchar(32),
  create_time     timestamptz  NOT NULL DEFAULT now(),
  update_by       varchar(32),
  update_time     timestamptz
);

CREATE UNIQUE INDEX uk_sys_org_role_perm
  ON sys_org_role_permission (org_role_id, permission_id);
```

**用户有效菜单 = UNION：**

1. `sys_user_role` → `sys_role_permission`（按 `target_app` 过滤）  
2. `sys_org_role_user` → `sys_org_role_permission`（当前机构）  
3. 且权限须落在当前机构的 `sys_org_permission` 池内（平台超管跳过）

### 3.12 业务模块授权（对齐多端业务授权，领域改为通用业务）

```sql
-- 业务模块树（替代参考 sys_business_type 的算法域，改为通用业务模块）
CREATE TABLE sys_business_module (
  id            varchar(32)  PRIMARY KEY,
  parent_id     varchar(32),
  name          varchar(100) NOT NULL,
  code          varchar(64)  NOT NULL,           -- 如 assess / train / report
  module_type   varchar(30),                   -- 预留分类
  status        smallint     NOT NULL DEFAULT 1,
  sort_order    int          DEFAULT 0,
  description   varchar(255),
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz,
  CONSTRAINT uk_sys_business_module_code UNIQUE (code)
);

-- 角色 ↔ 业务模块（含多端）
CREATE TABLE sys_business_permission (
  id            varchar(32)  PRIMARY KEY,
  business_id   varchar(32)  NOT NULL,         -- sys_business_module.id
  target_id     varchar(32)  NOT NULL,         -- roleId 或 role_permission 关联键
  target_type   varchar(20)  NOT NULL,         -- role | role_app
  target_app    varchar(64),                   -- 当 target_type=role_app 时必填
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz
);

CREATE INDEX idx_sys_biz_perm_target ON sys_business_permission(target_type, target_id);
```

### 3.13 表清单汇总

| 表名 | 说明 |
|------|------|
| `sys_dict` / `sys_dict_item` | 字典（含机构类型、端类型） |
| `sys_org` | 机构树 |
| `sys_user` | 用户 |
| `sys_user_org` | 用户机构绑定 |
| `sys_role` | 平台/机构角色 |
| `sys_user_role` | 用户角色 |
| `sys_permission` | 菜单+按钮树 |
| `sys_role_permission` | 角色菜单授权（含 `target_app`） |
| `sys_permission_data_rule` | 数据规则定义 |
| `sys_org_permission` | 机构权限池 |
| `sys_org_role` | 机构角色 |
| `sys_org_role_user` | 用户↔机构角色 |
| `sys_org_role_permission` | 机构角色↔权限 |
| `sys_business_module` | 业务模块树 |
| `sys_business_permission` | 业务授权（含多端） |

---

## 4. 接口清单（草案）

> 统一前缀：`/api`  
> 鉴权头：`Authorization: Bearer <token>`（原写作 `X-Access-Token`，已按实现订正）  
> 统一响应：`{ success, code, message, result, timestamp }`  
> 分页参数：`pageNo`, `pageSize`（与参考一致，便于前端迁移习惯）

### 4.1 认证 / 会话 — `/sys`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/sys/login` | 登录；body: username/password/captcha/`targetApp`/`targetOrg` |
| POST | `/sys/logout` | 登出 |
| GET | `/sys/token/refresh` | 刷新 accessToken |
| GET | `/sys/user/getUserInfo` | 当前用户信息 |
| POST | `/sys/change/org` | 切换当前机构，重发 Token |
| PUT | `/sys/selectOrg` | 选择/更新默认机构 |
| GET | `/sys/randomImage/{key}` | 验证码 |
| GET | `/sys/login/config` | 登录配置（是否验证码等） |

**登录返回要点：** `token`, `refreshToken`, `userInfo`, `orgs[]`

### 4.2 当前用户权限 — `/sys/permission`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/permission/getUserPermissionByToken` | 菜单树 + `auth` 按钮码 + 业务模块权限；按 JWT 的 `targetApp`/`orgId` |
| GET | `/sys/permission/getPermCode` | 仅权限码列表 |

### 4.3 用户 — `/sys/user`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/user/list` | 分页；**默认按当前 orgId 过滤** |
| GET | `/sys/user/queryById` | 详情 |
| POST | `/sys/user/add` | 新增（含角色、机构绑定） |
| PUT | `/sys/user/edit` | 编辑 |
| DELETE | `/sys/user/delete` | 软删 |
| DELETE | `/sys/user/deleteBatch` | 批量软删 |
| PUT | `/sys/user/frozenBatch` | 冻结/解冻 |
| PUT | `/sys/user/changePassword` | 管理员改密码 |
| PUT | `/sys/user/updatePassword` | 本人改密码 |
| GET | `/sys/user/checkOnlyUser` | 用户名唯一 |
| GET | `/sys/user/queryUserRole` | 用户已绑角色 id 列表 |
| GET | `/sys/user/userOrgList` | 用户所属机构 |
| POST | `/sys/user/addUserRole` | 给角色批量加人 |
| DELETE | `/sys/user/deleteUserRole` | 解除用户角色 |
| DELETE | `/sys/user/deleteUserRoleBatch` | 批量解除 |
| GET | `/sys/user/userRoleList` | 某角色下用户 |
| POST | `/sys/user/editUserOrg` | 绑定用户到机构 |
| DELETE | `/sys/user/deleteUserInOrg` | 从机构移除用户 |
| GET | `/sys/user/orgUserList` | 机构下用户（含子树可选参数 `includeChildren=false` 默认） |
| GET | `/sys/user/recycleBin` | 回收站 |
| PUT | `/sys/user/putRecycleBin` | 还原 |
| DELETE | `/sys/user/deleteRecycleBin` | 物理删除 |

### 4.4 角色 — `/sys/role`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/role/list` | 分页；按 `orgId` 隔离 |
| GET | `/sys/role/usable/list` | 当前机构可用角色（含平台角色；`share_child` 规则） |
| GET | `/sys/role/queryById` | 详情 |
| GET | `/sys/role/queryall` | 全部（受限） |
| GET | `/sys/role/checkRoleCode` | 编码唯一（同机构内） |
| POST | `/sys/role/add` | 新增 |
| PUT | `/sys/role/edit` | 编辑 |
| DELETE | `/sys/role/delete` | 删除 |
| DELETE | `/sys/role/deleteBatch` | 批量删除 |
| GET | `/sys/role/queryTreeList` | 授权用权限树 |
| GET | `/sys/role/datarule/{permissionId}/{roleId}` | 查角色在某权限上的数据规则 |
| POST | `/sys/role/datarule` | 保存角色数据规则 |

### 4.5 菜单权限管理 — `/sys/permission`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/permission/list` | 全量树 |
| GET | `/sys/permission/queryTreeList` | 管理端树 + ids |
| GET | `/sys/permission/queryListAsync` | 异步子节点 |
| POST | `/sys/permission/add` | 新增菜单/按钮 |
| PUT | `/sys/permission/edit` | 编辑 |
| DELETE | `/sys/permission/delete` | 删除 |
| DELETE | `/sys/permission/deleteBatch` | 批量删除 |
| GET | `/sys/permission/queryRolePermission` | 角色已授权 permissionId（可带 `targetApp`） |
| POST | `/sys/permission/saveRolePermission` | 保存角色菜单授权（diff：`permissionIds`/`lastpermissionIds`/`targetApp`） |
| GET | `/sys/permission/appTree` | **多端授权树**（按字典 `app_type` 分组） |
| GET | `/sys/permission/getPermRuleListByPermId` | 某菜单的数据规则列表 |
| POST | `/sys/permission/addPermissionRule` | 新增数据规则 |
| PUT | `/sys/permission/editPermissionRule` | 编辑数据规则 |
| DELETE | `/sys/permission/deletePermissionRule` | 删除数据规则 |
| GET | `/sys/permission/queryPermissionRule` | 条件查询数据规则 |
| GET | `/sys/permission/queryOrgPermission` | 机构权限池已选 id |
| POST | `/sys/permission/saveOrgPermission` | 保存机构权限池 |

### 4.6 机构 — `/sys/org`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/org/queryTreeList` | 机构树（可按权限裁剪） |
| GET | `/sys/org/queryMyOrgTreeList` | 当前用户可见机构树 |
| GET | `/sys/org/queryOrgTreeSync` | 懒加载树 |
| GET | `/sys/org/queryById` | 详情 |
| POST | `/sys/org/add` | 新增（`org_category` 取自字典） |
| PUT | `/sys/org/edit` | 编辑 |
| PUT | `/sys/org/move` | 移动节点 |
| DELETE | `/sys/org/delete` | 删除（有子节点/用户时拒绝或级联策略需定） |
| DELETE | `/sys/org/deleteBatch` | 批量删除 |
| GET | `/sys/org/searchBy` | 关键字搜索 |
| GET | `/sys/org/listAll` | 平坦列表 |

### 4.7 机构权限 / 机构角色 — `/sys/orgPermission`、`/sys/orgRole`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/orgPermission/list` | 机构权限池分页 |
| GET | `/sys/orgPermission/datarule/{permissionId}/{orgId}` | 机构数据规则 |
| POST | `/sys/orgPermission/datarule` | 保存 |
| GET | `/sys/orgPermission/queryOrgRolePermission` | 机构角色已授权 |
| POST | `/sys/orgPermission/saveOrgRolePermission` | 保存机构角色菜单 |
| GET | `/sys/orgPermission/queryTreeListForOrgRole` | 仅机构池内的授权树 |
| GET | `/sys/orgRole/list` | 机构角色分页 |
| POST | `/sys/orgRole/add` | 新增机构角色 |
| PUT | `/sys/orgRole/edit` | 编辑 |
| DELETE | `/sys/orgRole/delete` | 删除 |
| DELETE | `/sys/orgRole/deleteBatch` | 批量删除 |
| GET | `/sys/orgRole/queryById` | 详情 |
| GET | `/sys/orgRole/getOrgRoleList` | 某机构角色列表 |
| POST | `/sys/orgRole/orgRoleUserAdd` | 用户分配机构角色 |
| GET | `/sys/orgRole/getOrgRoleByUserId` | 用户的机构角色 |
| GET | `/sys/orgRole/datarule/{permissionId}/{orgId}/{orgRoleId}` | 机构角色数据规则 |
| POST | `/sys/orgRole/datarule` | 保存 |

### 4.8 业务模块授权 — `/sys/business`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/business/module/list` | 业务模块树/列表 |
| POST | `/sys/business/module/add` | 新增模块 |
| PUT | `/sys/business/module/edit` | 编辑 |
| DELETE | `/sys/business/module/delete` | 删除 |
| GET | `/sys/business/getPermission` | 角色业务授权树（`targetType=role`） |
| POST | `/sys/business/savePermission` | 保存角色业务授权 |
| GET | `/sys/business/getRoleAppPermission` | 某端业务授权 |
| POST | `/sys/business/roleAppPermission` | 保存多端业务授权 |
| GET | `/sys/business/user/list` | 当前用户可用业务模块 |

### 4.9 字典 — `/sys/dict`、`/sys/dictItem`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/dict/list` | 字典分页 |
| GET | `/sys/dict/queryAllDictItems` | 全量字典（登录缓存） |
| GET | `/sys/dict/getDictItems/{dictCode}` | 按 code 取项（`org_category`/`app_type`） |
| POST | `/sys/dict/add` | 新增字典 |
| PUT | `/sys/dict/edit` | 编辑 |
| DELETE | `/sys/dict/delete` | 删除 |
| POST | `/sys/dict/refleshCache` | 刷新 Redis 字典缓存 |
| GET | `/sys/dictItem/list` | 字典项分页 |
| POST | `/sys/dictItem/add` | 新增项 |
| PUT | `/sys/dictItem/edit` | 编辑项 |
| DELETE | `/sys/dictItem/delete` | 删除项 |
| GET | `/sys/dictItem/dictItemCheck` | 值唯一校验 |

---

## 5. 关键业务流（评审用）

### 5.1 多端授权

1. 字典维护 `app_type`（web_admin / web_doctor / app_patient…）。  
2. 角色「菜单授权」可切换端：`saveRolePermission(roleId, permissionIds, targetApp)`。  
3. `appTree` 按端展示勾选状态。  
4. 登录传 `targetApp`，JWT 写入；拉菜单时按端过滤。

### 5.2 数据规则

1. 在菜单上配置规则（列、条件、值）。  
2. 角色授权时勾选启用哪些 `data_rule_ids`。  
3. 请求进入带 `@PermissionData` 的接口时，切面注入规则到查询条件（如强制 `org_id = 当前机构`）。

### 5.3 机构独立 + 机构角色

1. 新建医院/科室/病区（类型来自字典），`independent=1`。  
2. 平台超管给该机构划拨 `sys_org_permission` 权限池。  
3. 机构内建 `sys_org_role`，在池内勾选菜单，再把机构角色赋给用户。  
4. 同树下的兄弟机构互不可见对方用户/角色（查询按 `org_id`）。

---

## 6. 待你确认的问题

1. **机构删除策略**：有子节点或用户时 —— 禁止删除 / 级联软删 / 仅移入回收？  
2. **平台超管**：是否单独内置角色 `ROLE_ADMIN`（`scope_type=0`），不受机构池限制？  
3. **科室/病区是否也一律 `independent=1`**：按你的描述默认是；若医院下科室仅作分类、不独立授权，是否允许某节点 `independent=0`（跟随父机构权限）？  
4. **业务模块**第一期是否只做「角色↔模块授权」壳子，模块内容（评估/训练/报告）等业务表后续再加？  
5. **表命名**：本文用 `sys_org*`；若希望与参考完全同名 `sys_depart*`，可改回。

---

## 7. 下一步

你确认本设计（尤其 §6）后，再开始：

1. 落地 `docs/sql/init_rbac.sql`（含字典初始数据 + 超管种子）  
2. 搭建 `backend/`（Spring Boot 3）与 `web-front-admin/`（Vue3 + Ant Design Vue 3）骨架  
3. 按本清单实现接口与管理页（机构中心 → 用户 / 角色 / 授权）
