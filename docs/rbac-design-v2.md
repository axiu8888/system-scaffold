# 前后端管理系统 — 用户 / 角色 / 权限 / 机构 设计稿 v2

> **现行设计稿**。v1 见 [rbac-design-v1.md](rbac-design-v1.md)（已废止对照）。  
> 对齐参考系统：部门角色、数据规则、多端授权、字典管理  
> 机构：`sys_org*`，类型走字典 `org_category`（医院/科室/病区），**子机构一律独立**  
> 删除：逻辑删除 → 回收站 → 超期归档表 → 物理删除  
> 超级管理员 **配置化**；机构 **仅独立**（不做跟随父机构）  
> 业务模块授权本期不做（后续自建）  
> 前端：Vue3 + TS + Vite + Ant Design Vue  
> 后端：Java 21、Spring Boot 3、PostgreSQL、Redis、MyBatis-Plus  
> 状态：**设计修订稿 v2.1（实现中以代码与 init_rbac.sql 为准）**

---

## 0. 评审结论落地

| # | 你的决定 | 设计落地 |
|---|----------|----------|
| 1 | 逻辑删除；超期归档可找回；有子机构禁止删；删机构级联关联数据 | 见 §4 删除与回收站 |
| 2 | 超级管理员最好配置 | 见 §2.1：**配置文件声明超管账号**，代码按配置判定，不写死 |
| 3 | **只要独立，不要跟随父机构** | 无 `independent`/`share_child`；全部按 `org_id` 隔离 |
| 4 | 业务暂未定 | **去掉** `sys_business_*` 表与接口 |
| 5 | 用 `sys_org` | 全文统一 |
| 6 | 要字典管理 | 表 + 完整 CRUD 接口 + 管理页（必做） |

---

## 1. 「跟随父机构权限」是什么意思？（问题 3 说明）

这是我上一版里的**可选模式**，用来区分两种组织用法：

| 模式 | 含义 | 例子 |
|------|------|------|
| **独立（你要的）** | 科室/病区各自有用户、角色、权限池；查数据只看当前 `org_id` | 「心内科」和「呼吸科」互不共享账号与菜单授权 |
| **跟随父机构** | 子节点只是树上的分类标签，**不单独做授权**；用户/角色挂在医院上，子节点不建自己的角色池 | 「某某医院」下挂「一病区」仅用于患者归属展示，权限全跟医院走 |

已定稿：**只做独立，不做跟随**。

- 无 `independent` / `share_child` 字段  
- 父子关系只用于：组织树展示、禁止删除有子节点的机构、业务归属展示  

---

## 2. 设计原则

1. 用户通过 `sys_user_org` 绑定机构；JWT 带当前 `orgId` + `targetApp`。  
2. 非超管查询强制 `org_id = 当前机构`。  
3. 机构角色 / 机构权限池均按 `org_id` 隔离，**绝不继承父机构**。  
4. 超级管理员见 §2.1（**配置化**）。  
5. 业务模块授权本期不做。  
6. 字典为一级管理能力（含 `org_category`、`app_type` 等）。

### 2.1 超级管理员（配置化）

**判定来源是配置，不是写死在代码里的用户名。**

```yaml
system:
  security:
    # 超级管理员用户名列表（可配多个；改配置 + 重启或热刷新即生效）
    super-admins:
      - admin
      # - ops_root
```

落地约定：

| 项 | 约定 |
|----|------|
| 判定 | `SecurityUtils.isSuperAdmin()`：当前登录用户名 ∈ `system.security.super-admins` |
| 能力 | 跨机构看全部数据；跳过机构权限池与数据规则；可操作回收站强制清理等 |
| 种子数据 | 初始化 SQL **可选**插入用户 `admin`（方便开箱），但是否算超管 **只看配置** |
| 角色 | 可保留平台角色 `ROLE_ADMIN` 便于菜单全量授权；**超管身份以配置为准**，避免仅靠角色码写死 |
| 运维 | 新增/撤销超管 = 改配置，无需改代码；生产建议配合配置中心或环境变量 `SYSTEM_SECURITY_SUPER_ADMINS` |

> 库里的 `ROLE_ADMIN` 与配置超管可同时存在：配置超管一定全能；仅有 `ROLE_ADMIN` 角色但未进配置的账号，按普通平台角色走菜单授权（仍建议生产只把真正超管写进配置）。

---

## 3. ER 关系

```
sys_user ──< sys_user_role >── sys_role ──< sys_role_permission >── sys_permission
                 │                  │              │                    │
                 │             org_id(可空)    target_app           parent_id 树
                 │             scope_type      data_rule_ids             │
                 │                                                      └─ sys_permission_data_rule
                 └─ 超管角色 ROLE_ADMIN（platform）

sys_user ──< sys_user_org >── sys_org (parent_id 树, org_category←字典)
sys_org  ──< sys_org_permission >── sys_permission（机构权限池）
sys_org  ──  sys_org_role ──< sys_org_role_user >── sys_user
                  └─< sys_org_role_permission >── sys_permission

sys_dict / sys_dict_item
sys_recycle_bin（逻辑删除登记）
sys_recycle_archive（超期归档快照，可找回）
```

**用户有效菜单 = UNION：**

1. `sys_user_role` → `sys_role_permission`（按 `target_app`）  
2. `sys_org_role_user` → `sys_org_role_permission`（当前机构）  
3. 非超管：权限须 ∈ 当前机构 `sys_org_permission`  
4. 超管：返回全部未删除菜单

---

## 4. 删除、回收站、归档（对应决定 1）

### 4.1 三阶段生命周期

```
正常数据 (del_flag=0)
    │  用户点「删除」
    ▼
逻辑删除 (del_flag=1)  +  写入 sys_recycle_bin
    │  可在「数据回收站」还原 / 或保留
    │  定时任务：deleted_at 超过 N 天（默认 60，配置项 recycle.retain-days）
    ▼
归档 sys_recycle_archive（整行 JSON 快照 + 元数据）
    │  同时从业务表物理 DELETE
    │  回收站仍可「从归档找回」→ 按 table_name 插回业务表并清归档
    ▼
（可选二期）归档再超期后彻底清除 —— 本期可先只做归档保留
```

### 4.2 机构删除特殊规则

| 规则 | 说明 |
|------|------|
| **有子机构** | **禁止删除**（含子节点 `del_flag=0` 即视为仍有子机构） |
| **无子机构** | 允许逻辑删除该机构 |
| **级联范围** | 同步逻辑删除（或解绑）该机构关联数据，并逐条/按批写入回收站 |

**级联关联（第一期明确列出，后续业务表用同一机制注册）：**

| 关联对象 | 处理 |
|----------|------|
| `sys_org_role` / `sys_org_role_permission` / `sys_org_role_user` | 逻辑删除或随机构删除登记回收站 |
| `sys_role` where `org_id=该机构` | 逻辑删除 + 回收站 |
| `sys_role_permission`（上述角色） | 随角色删除 |
| `sys_org_permission` | 删除登记 |
| `sys_user_org` | 解除绑定；若用户**仅属于该机构** → 用户一并逻辑删除；若还属于其他机构 → 只解绑，并若 `sys_user.org_id` 指向本机构则清空/切到其他机构 |
| 设备等业务表 | 预留 `RecycleCascadeHandler` 注册；第一期可先接口占位，表有了再挂 |

### 4.3 回收站元数据表

```sql
-- 逻辑删除登记（回收站列表）
CREATE TABLE sys_recycle_bin (
  id              varchar(32)  PRIMARY KEY,
  table_name      varchar(64)  NOT NULL,      -- 如 sys_org / sys_user / sys_role
  record_id       varchar(32)  NOT NULL,      -- 原表主键
  record_name     varchar(200),               -- 展示名（机构名/用户名等）
  org_id          varchar(32),                -- 所属机构（便于过滤）
  cascade_group   varchar(32),                -- 同一次删除操作的批次号（级联可一起还原）
  deleted_by      varchar(32)  NOT NULL,      -- 操作人 userId
  deleted_by_name varchar(50),                -- 操作人姓名（冗余，防用户改名）
  deleted_at      timestamptz  NOT NULL DEFAULT now(),
  expire_at       timestamptz  NOT NULL,      -- deleted_at + retain-days
  status          smallint     NOT NULL DEFAULT 0, -- 0 回收站中 1 已还原 2 已归档
  snapshot_json   jsonb        NOT NULL,      -- 删除当时整行快照（还原用）
  extra_json      jsonb,                      -- 级联子项摘要等
  create_time     timestamptz  NOT NULL DEFAULT now()
);

CREATE INDEX idx_recycle_bin_table ON sys_recycle_bin(table_name, status);
CREATE INDEX idx_recycle_bin_expire ON sys_recycle_bin(expire_at, status);
CREATE INDEX idx_recycle_bin_org ON sys_recycle_bin(org_id);
CREATE INDEX idx_recycle_bin_group ON sys_recycle_bin(cascade_group);

-- 超期归档（业务表已物理删除后的可找回副本）
CREATE TABLE sys_recycle_archive (
  id              varchar(32)  PRIMARY KEY,
  recycle_bin_id  varchar(32),                -- 来源回收站记录
  table_name      varchar(64)  NOT NULL,
  record_id       varchar(32)  NOT NULL,
  record_name     varchar(200),
  org_id          varchar(32),
  cascade_group   varchar(32),
  deleted_by      varchar(32)  NOT NULL,
  deleted_by_name varchar(50),
  deleted_at      timestamptz  NOT NULL,
  archived_at     timestamptz  NOT NULL DEFAULT now(),
  snapshot_json   jsonb        NOT NULL,
  extra_json      jsonb,
  restored_at     timestamptz,                -- 若已从归档找回
  restored_by     varchar(32)
);

CREATE INDEX idx_recycle_archive_table ON sys_recycle_archive(table_name);
CREATE INDEX idx_recycle_archive_group ON sys_recycle_archive(cascade_group);
```

### 4.4 配置项

```yaml
system:
  recycle:
    retain-days: 60          # 逻辑删除后保留天数，可配置
    archive-enabled: true    # 超期是否归档并物理删业务行
    cron: "0 0 2 * * ?"      # 每天 2 点扫描超期
```

### 4.5 回收站接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/recycle/list` | 回收站分页（表名/操作人/时间/机构） |
| POST | `/sys/recycle/restore` | 按 id 或 cascade_group 还原 |
| DELETE | `/sys/recycle/purge` | 手动提前归档+物理删（仅超管） |
| GET | `/sys/recycle/archive/list` | 归档库列表 |
| POST | `/sys/recycle/archive/restore` | 从归档找回 |

---

## 5. 数据库表（本期）

### 5.1 字典

```sql
CREATE TABLE sys_dict (
  id            varchar(32)  PRIMARY KEY,
  dict_name     varchar(50)  NOT NULL,
  dict_code     varchar(64)  NOT NULL,
  description   varchar(255),
  type          smallint     DEFAULT 0,
  del_flag      smallint     NOT NULL DEFAULT 0,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz,
  CONSTRAINT uk_sys_dict_code UNIQUE (dict_code)
);

CREATE TABLE sys_dict_item (
  id            varchar(32)  PRIMARY KEY,
  dict_id       varchar(32)  NOT NULL,
  item_text     varchar(100) NOT NULL,
  item_value    varchar(100) NOT NULL,
  description   varchar(255),
  sort_order    int          DEFAULT 0,
  status        smallint     NOT NULL DEFAULT 1,
  org_id        varchar(32),                 -- 空=全局；非空=机构私有项（可选）
  del_flag      smallint     NOT NULL DEFAULT 0,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz
);

CREATE UNIQUE INDEX uk_sys_dict_item
  ON sys_dict_item (dict_id, item_value, COALESCE(org_id, ''));
```

**初始化字典：**

| dict_code | 项 |
|-----------|-----|
| `org_category` | hospital=医院, department=科室, ward=病区 |
| `app_type` | all=通用, web=前台, web_admin=管理后台, mobile=手机端（预留） |
| `user_status` | 1=正常, 2=冻结 |
| `menu_type` | catalog=一级菜单, menu=子菜单, button=按钮, tab=页面内 Tab, group=分组 |
| `sex` | 1=男, 2=女 |
| `enable_status` | 1=启用, 0=停用 |
| `user_type` | doctor=医生, therapist=治疗师, nurse=护士, admin=管理员 |

### 5.2 机构

```sql
CREATE TABLE sys_org (
  id              varchar(32)  PRIMARY KEY,
  parent_id       varchar(32),
  org_name        varchar(100) NOT NULL,
  org_name_abbr   varchar(50),
  org_category    varchar(50)  NOT NULL,      -- 字典 org_category
  org_code        varchar(64),
  code            varchar(64),
  sort_order      int          DEFAULT 0,
  address         varchar(255),
  mobile          varchar(20),
  memo            varchar(255),
  status          smallint     NOT NULL DEFAULT 1,
  del_flag        smallint     NOT NULL DEFAULT 0,
  create_by       varchar(32),
  create_time     timestamptz  NOT NULL DEFAULT now(),
  update_by       varchar(32),
  update_time     timestamptz
);

CREATE INDEX idx_sys_org_parent ON sys_org(parent_id);
CREATE INDEX idx_sys_org_code ON sys_org(org_code);
```

> 已去掉 `independent`：一律按机构独立隔离。

### 5.3 用户 / 用户机构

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
  org_id          varchar(32),               -- 当前登录机构
  status          smallint     NOT NULL DEFAULT 1,
  del_flag        smallint     NOT NULL DEFAULT 0,
  user_type       varchar(30),
  work_no         varchar(32),
  post            varchar(50),
  user_identity   smallint     DEFAULT 1,
  fail_times      int          DEFAULT 0,
  create_by       varchar(32),
  create_time     timestamptz  NOT NULL DEFAULT now(),
  update_by       varchar(32),
  update_time     timestamptz,
  CONSTRAINT uk_sys_user_username UNIQUE (username)
);

CREATE TABLE sys_user_org (
  id            varchar(32)  PRIMARY KEY,
  user_id       varchar(32)  NOT NULL,
  org_id        varchar(32)  NOT NULL,
  active        smallint     NOT NULL DEFAULT 0,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz,
  CONSTRAINT uk_sys_user_org UNIQUE (user_id, org_id)
);
```

### 5.4 角色 / 用户角色

```sql
CREATE TABLE sys_role (
  id            varchar(32)  PRIMARY KEY,
  role_name     varchar(50)  NOT NULL,
  role_code     varchar(64)  NOT NULL,
  description   varchar(255),
  org_id        varchar(32),                 -- 空=平台角色；非空=机构角色(sys_role维度)
  scope_type    smallint     NOT NULL DEFAULT 1, -- 0 平台 1 机构
  del_flag      smallint     NOT NULL DEFAULT 0,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz
);

CREATE UNIQUE INDEX uk_sys_role_code_org
  ON sys_role (role_code, COALESCE(org_id, ''));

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

**种子数据（开箱用，超管仍以配置为准）：**

| 项 | 值 |
|----|-----|
| 用户 | `admin` / 初始密码默认 `Admin@123`（可改） |
| 角色 | `ROLE_ADMIN`，`scope_type=0`，`org_id` 空（便于挂全量菜单） |
| 绑定 | admin ↔ ROLE_ADMIN |
| 配置 | `system.security.super-admins: [admin]` |

### 5.5 权限菜单 / 角色权限 / 数据规则

```sql
CREATE TABLE sys_permission (
  id                    varchar(32)  PRIMARY KEY,
  parent_id             varchar(32),
  name                  varchar(50)  NOT NULL,
  perms                 varchar(255),
  perms_type            varchar(5),
  icon                  varchar(100),
  component             varchar(200),
  component_name        varchar(100),
  url                   varchar(255),
  redirect              varchar(255),
  sort_no               numeric(10,2) DEFAULT 0,
  menu_type             varchar(32)  NOT NULL,
  target_app            varchar(32)  DEFAULT 'all', -- 归属端：all/web/web_admin/mobile
  is_leaf               boolean      DEFAULT false,
  is_route              boolean      DEFAULT true,
  keep_alive            boolean      DEFAULT true,
  hidden                boolean      DEFAULT false,
  hide_tab              boolean      DEFAULT false,
  always_show           boolean      DEFAULT true,
  internal_or_external  boolean      DEFAULT false, -- true=外链新窗口；false + url 为 http + component=system/Iframe → 内嵌
  description           varchar(255),
  rule_flag             smallint     DEFAULT 0,
  status                smallint     DEFAULT 1,
  del_flag              smallint     NOT NULL DEFAULT 0,
  create_by             varchar(32),
  create_time           timestamptz  NOT NULL DEFAULT now(),
  update_by             varchar(32),
  update_time           timestamptz
);
-- 打开方式约定见 docs/guide-dev.md「菜单打开方式」

#### 端 × 元素类型显示模型

权限项的显示由「归属端 + 元素类型 + 隐藏标志」共同决定：

```
是否显示 = (target_app = 当前端 或 all) AND hidden = false
呈现形式 = menu_type
```

| menu_type | 类型 | 后端分流去向 | 前端处理 |
|-----------|------|--------------|----------|
| catalog / menu | 一级菜单 / 子菜单 | `menu` 树 | 侧边栏 / 顶部导航 + 动态路由 |
| button | 按钮 | `auth` 权限码 | `hasAuth(perms)` 控制操作按钮 |
| tab | 页面内 Tab | `menu` 树 **且** `auth` 权限码 | `hasAuth(perms)` 控制页签显隐，不进导航 |
| group | 分组 | 不参与分流 | 仅作权限树中的逻辑分组 |

约定：

- `target_app` 属于权限项自身；`sys_role_permission.target_app` 仍用于角色授权的多端隔离，两者职责独立。
- `getUserPermissionByToken` 先按 JWT 中的 `targetApp`（缺省 `web_admin`）裁剪：保留 `all` 与当前端；`target_app` 为空的旧数据一律保留，兼容尚未迁移的库。
- 超管不查角色授权行，但仍走这一步裁剪，因此 web 菜单不会被带到 web_admin。
- web 端菜单统一挂在隐藏父级「前端系统」（`w00frontsys000000000000000000000`，`menu_type=catalog`、`hidden=true`、`target_app='web'`）下：该父级在**后台权限树可见**（供授权管理），但 **web 顶部导航不显示父级本身**，前端导航递归扁平化其子项（首页、患者管理）。多端隔离仍由 `target_app` 字段承担，不依赖此父级。
- 页面内 Tab 的权限码形如 `sys:patient:tab:inpatient`（早期设计）；**现行实现**中患者管理已改为 Tab 容器 + 逻辑菜单，三个页签是 `logic` 子菜单，权限码 `sys:logic:patientInpatient/patientOutpatient/patientClinic`，靠逻辑菜单的 `fixed_filter` 按 `patient_type` 隔离数据。前端据权限码控制页签显隐，权限未加载时兜底显示全部页签。详见 [guide-dev.md 患者管理（逻辑菜单示例）](guide-dev.md)。

CREATE TABLE sys_role_permission (
  id              varchar(32)  PRIMARY KEY,
  role_id         varchar(32)  NOT NULL,
  permission_id   varchar(32)  NOT NULL,
  data_rule_ids   varchar(500),
  target_app      varchar(64),               -- 角色授权归属端；空=web_admin 默认端
  operate_date    timestamptz,
  operate_ip      varchar(64),
  create_by       varchar(32),
  create_time     timestamptz  NOT NULL DEFAULT now(),
  update_by       varchar(32),
  update_time     timestamptz
);

CREATE UNIQUE INDEX uk_sys_role_perm_app
  ON sys_role_permission (role_id, permission_id, COALESCE(target_app, ''));

CREATE TABLE sys_permission_data_rule (
  id               varchar(32)  PRIMARY KEY,
  permission_id    varchar(32)  NOT NULL,
  rule_name        varchar(50)  NOT NULL,
  rule_column      varchar(64),
  rule_conditions  varchar(32),
  rule_value       varchar(500),
  status           smallint     NOT NULL DEFAULT 1,
  del_flag         smallint     NOT NULL DEFAULT 0,
  create_by        varchar(32),
  create_time      timestamptz  NOT NULL DEFAULT now(),
  update_by        varchar(32),
  update_time      timestamptz
);
```

### 5.6 机构权限池 / 机构角色

```sql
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

CREATE TABLE sys_org_role (
  id            varchar(32)  PRIMARY KEY,
  org_id        varchar(32)  NOT NULL,
  role_name     varchar(50)  NOT NULL,
  role_code     varchar(64)  NOT NULL,
  description   varchar(255),
  del_flag      smallint     NOT NULL DEFAULT 0,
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

### 5.7 本期表清单

| 表 | 说明 |
|----|------|
| `sys_dict` / `sys_dict_item` | 字典管理 |
| `sys_org` | 机构 |
| `sys_user` / `sys_user_org` | 用户 |
| `sys_role` / `sys_user_role` | 角色 |
| `sys_permission` | 菜单+按钮 |
| `sys_role_permission` | 角色授权（多端） |
| `sys_permission_data_rule` | 数据规则 |
| `sys_org_permission` | 机构权限池 |
| `sys_org_role` / `sys_org_role_user` / `sys_org_role_permission` | 机构角色 |
| `sys_recycle_bin` / `sys_recycle_archive` | 回收站与归档 |

**已移除：** `sys_business_module` / `sys_business_permission`

---

## 6. 接口清单（本期）

统一前缀 `/api`，头 `Authorization: Bearer <token>`，分页 `pageNo`/`pageSize`。

### 6.1 认证 `/sys`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/sys/login` | 登录（`targetApp`/`targetOrg`） |
| POST | `/sys/logout` | 登出 |
| GET | `/sys/token/refresh` | 刷新 Token |
| GET | `/sys/user/getUserInfo` | 当前用户 |
| POST | `/sys/change/org` | 切换机构 |
| PUT | `/sys/selectOrg` | 设置默认机构 |
| GET | `/sys/randomImage/{key}` | 验证码 |
| GET | `/sys/login/config` | 登录配置 |

### 6.2 当前权限

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/permission/getUserPermissionByToken` | 按 JWT 的 `targetApp` 裁剪后返回 `{ menu, auth, allAuth }`，分流规则见 5.5 |
| GET | `/sys/permission/getPermCode` | 权限码 |

返回 `menu` 节点形如：

```json
{ "id": "...", "name": "患者管理", "path": "/patient", "component": "patient/PatientList",
  "meta": { "title": "患者管理", "hidden": false, "elementType": 1, "targetApp": "web", "perms": null } }
```

前端 `generateRoutes` 据此注入动态路由，`toMenuItems` 据此渲染导航（过滤 `hidden` 与 `elementType=3` 的 Tab）。

### 6.3 用户 `/sys/user`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/user/list` | 分页（按当前机构；超管可传 orgId） |
| GET | `/sys/user/queryById` | 详情 |
| POST | `/sys/user/add` | 新增 |
| PUT | `/sys/user/edit` | 编辑 |
| DELETE | `/sys/user/delete` | 逻辑删除→回收站 |
| DELETE | `/sys/user/deleteBatch` | 批量逻辑删除 |
| PUT | `/sys/user/frozenBatch` | 冻结/解冻 |
| PUT | `/sys/user/changePassword` | 管理员改密码 |
| PUT | `/sys/user/updatePassword` | 本人改密码 |
| GET | `/sys/user/checkOnlyUser` | 用户名唯一 |
| GET | `/sys/user/queryUserRole` | 已绑角色 |
| GET | `/sys/user/userOrgList` | 所属机构 |
| POST | `/sys/user/addUserRole` | 角色加人 |
| DELETE | `/sys/user/deleteUserRole` | 解除角色 |
| DELETE | `/sys/user/deleteUserRoleBatch` | 批量解除 |
| GET | `/sys/user/userRoleList` | 角色下用户 |
| POST | `/sys/user/editUserOrg` | 绑定机构 |
| DELETE | `/sys/user/deleteUserInOrg` | 从机构移除 |
| GET | `/sys/user/orgUserList` | 机构用户 |

> 原「用户回收站」并入统一 `/sys/recycle/*`。

### 6.4 角色 `/sys/role`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/role/list` | 分页 |
| GET | `/sys/role/usable/list` | 当前机构可用 |
| GET | `/sys/role/queryById` | 详情 |
| GET | `/sys/role/queryall` | 列表 |
| GET | `/sys/role/checkRoleCode` | 编码唯一 |
| POST | `/sys/role/add` | 新增 |
| PUT | `/sys/role/edit` | 编辑 |
| DELETE | `/sys/role/delete` | 逻辑删除 |
| DELETE | `/sys/role/deleteBatch` | 批量 |
| GET | `/sys/role/queryTreeList` | 授权树 |
| GET | `/sys/role/datarule/{permissionId}/{roleId}` | 查数据规则 |
| POST | `/sys/role/datarule` | 存数据规则 |

### 6.5 菜单权限 `/sys/permission`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/permission/list` | 全量树 |
| GET | `/sys/permission/queryTreeList` | 管理树 |
| GET | `/sys/permission/queryListAsync` | 异步树 |
| POST | `/sys/permission/add` | 新增 |
| PUT | `/sys/permission/edit` | 编辑 |
| DELETE | `/sys/permission/delete` | 逻辑删除 |
| DELETE | `/sys/permission/deleteBatch` | 批量 |
| GET | `/sys/permission/queryRolePermission` | 角色已授权 |
| POST | `/sys/permission/saveRolePermission` | 保存授权（含 `targetApp`） |
| GET | `/sys/permission/appTree` | 多端授权树 |
| GET | `/sys/permission/getPermRuleListByPermId` | 数据规则列表 |
| POST | `/sys/permission/addPermissionRule` | 加规则 |
| PUT | `/sys/permission/editPermissionRule` | 改规则 |
| DELETE | `/sys/permission/deletePermissionRule` | 删规则 |
| GET | `/sys/permission/queryPermissionRule` | 查规则 |
| GET | `/sys/permission/queryOrgPermission` | 机构权限池 |
| POST | `/sys/permission/saveOrgPermission` | 保存机构权限池 |

### 6.6 机构 `/sys/org`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/org/queryTreeList` | 机构树 |
| GET | `/sys/org/queryMyOrgTreeList` | 我的机构树 |
| GET | `/sys/org/queryOrgTreeSync` | 懒加载 |
| GET | `/sys/org/queryById` | 详情 |
| POST | `/sys/org/add` | 新增 |
| PUT | `/sys/org/edit` | 编辑 |
| PUT | `/sys/org/move` | 移动 |
| DELETE | `/sys/org/delete` | 逻辑删除；**有子机构返回错误**；无子则级联关联数据进回收站 |
| DELETE | `/sys/org/deleteBatch` | 批量（同样校验） |
| GET | `/sys/org/searchBy` | 搜索 |
| GET | `/sys/org/listAll` | 平坦列表 |

### 6.7 机构权限 / 机构角色

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/orgPermission/datarule/{permissionId}/{orgId}` | 机构数据规则 |
| POST | `/sys/orgPermission/datarule` | 保存 |
| GET | `/sys/orgPermission/queryOrgRolePermission` | 机构角色已授权 |
| POST | `/sys/orgPermission/saveOrgRolePermission` | 保存 |
| GET | `/sys/orgPermission/queryTreeListForOrgRole` | 池内授权树 |
| GET | `/sys/orgRole/list` | 机构角色分页 |
| POST | `/sys/orgRole/add` | 新增 |
| PUT | `/sys/orgRole/edit` | 编辑 |
| DELETE | `/sys/orgRole/delete` | 逻辑删除 |
| DELETE | `/sys/orgRole/deleteBatch` | 批量 |
| GET | `/sys/orgRole/queryById` | 详情 |
| GET | `/sys/orgRole/getOrgRoleList` | 某机构角色 |
| POST | `/sys/orgRole/orgRoleUserAdd` | 分配用户 |
| GET | `/sys/orgRole/getOrgRoleByUserId` | 用户的机构角色 |
| GET | `/sys/orgRole/datarule/{permissionId}/{orgId}/{orgRoleId}` | 数据规则 |
| POST | `/sys/orgRole/datarule` | 保存 |

### 6.8 字典管理 `/sys/dict`、`/sys/dictItem`（必做）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/sys/dict/list` | 字典分页 |
| GET | `/sys/dict/queryAllDictItems` | 全量（登录缓存） |
| GET | `/sys/dict/getDictItems/{dictCode}` | 按 code 取项 |
| GET | `/sys/dict/getDictText/{dictCode}/{key}` | 取值文本 |
| POST | `/sys/dict/add` | 新增字典 |
| PUT | `/sys/dict/edit` | 编辑 |
| DELETE | `/sys/dict/delete` | 逻辑删除 |
| DELETE | `/sys/dict/deleteBatch` | 批量 |
| POST | `/sys/dict/refleshCache` | 刷新 Redis 缓存 |
| GET | `/sys/dictItem/list` | 字典项分页 |
| POST | `/sys/dictItem/add` | 新增项 |
| PUT | `/sys/dictItem/edit` | 编辑项 |
| DELETE | `/sys/dictItem/delete` | 逻辑删除项 |
| DELETE | `/sys/dictItem/deleteBatch` | 批量 |
| GET | `/sys/dictItem/dictItemCheck` | 唯一校验 |

### 6.9 回收站 `/sys/recycle`

见 §4.5。

---

## 7. 前端页面（本期，Ant Design Vue）

| 页面 | 能力 |
|------|------|
| 登录 | 验证码、选机构（多机构时） |
| 机构管理 | 树 CRUD；删前校验子节点 |
| 用户管理 | 机构上下文列表；角色/机构绑定 |
| 角色管理 | CRUD；菜单授权；多端授权；数据规则 |
| 菜单权限 | 树 CRUD；打开方式：内部页 / 外链跳转 / 内嵌 iframe；数据规则 |
| 机构角色 | 机构下角色 + 池内授权 + 用户分配 |
| **字典管理** | 字典 + 字典项 CRUD；刷新缓存 |
| **数据回收站** | 按表/人/时间筛选；还原；归档库找回 |
| 个人中心 | 改密码、切机构 |

---

## 8. 默认约定（未再反对则按此实现）

1. 开箱用户 `admin` 初始密码 `Admin@123`；超管名单以配置 `system.security.super-admins` 为准。  
2. 删机构时，**仅属于该机构**的用户一并逻辑删除进回收站；还属于其他机构的只解绑。  
3. 首次登录强制改密码：本期不做（后续可加）。

设计已可进入实现：`init_rbac.sql` + `backend/` + `web-front-admin/` 骨架。
