-- 前后端管理系统 RBAC init (PostgreSQL)
-- 默认账号：admin / Admin@123  (BCrypt)

BEGIN;

-- ========== dict ==========
CREATE TABLE IF NOT EXISTS sys_dict (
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

CREATE TABLE IF NOT EXISTS sys_dict_item (
  id            varchar(32)  PRIMARY KEY,
  dict_id       varchar(32)  NOT NULL,
  item_text     varchar(100) NOT NULL,
  item_value    varchar(100) NOT NULL,
  description   varchar(255),
  sort_order    int          DEFAULT 0,
  status        smallint     NOT NULL DEFAULT 1,
  org_id        varchar(32),
  del_flag      smallint     NOT NULL DEFAULT 0,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_dict_item
  ON sys_dict_item (dict_id, item_value, COALESCE(org_id, ''));

-- ========== org ==========
CREATE TABLE IF NOT EXISTS sys_org (
  id              varchar(32)  PRIMARY KEY,
  parent_id       varchar(32),
  org_name        varchar(100) NOT NULL,
  org_name_abbr   varchar(50),
  org_category    varchar(50)  NOT NULL,
  org_code        varchar(64),
  code            varchar(64),
  sort_order      int          DEFAULT 0,
  address         varchar(255),
  mobile          varchar(20),
  memo            varchar(255),
  icon            varchar(255),
  status          smallint     NOT NULL DEFAULT 1,
  del_flag        smallint     NOT NULL DEFAULT 0,
  create_by       varchar(32),
  create_time     timestamptz  NOT NULL DEFAULT now(),
  update_by       varchar(32),
  update_time     timestamptz
);
CREATE INDEX IF NOT EXISTS idx_sys_org_parent ON sys_org(parent_id);
CREATE INDEX IF NOT EXISTS idx_sys_org_code ON sys_org(org_code);

-- ========== user ==========
CREATE TABLE IF NOT EXISTS sys_user (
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
  org_id          varchar(32),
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
CREATE INDEX IF NOT EXISTS idx_sys_user_org ON sys_user(org_id);

CREATE TABLE IF NOT EXISTS sys_user_org (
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

-- ========== role ==========
CREATE TABLE IF NOT EXISTS sys_role (
  id            varchar(32)  PRIMARY KEY,
  role_name     varchar(50)  NOT NULL,
  role_code     varchar(64)  NOT NULL,
  description   varchar(255),
  org_id        varchar(32),
  scope_type    smallint     NOT NULL DEFAULT 1,
  del_flag      smallint     NOT NULL DEFAULT 0,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_role_code_org
  ON sys_role (role_code, COALESCE(org_id, ''));

CREATE TABLE IF NOT EXISTS sys_user_role (
  id            varchar(32)  PRIMARY KEY,
  user_id       varchar(32)  NOT NULL,
  role_id       varchar(32)  NOT NULL,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz,
  CONSTRAINT uk_sys_user_role UNIQUE (user_id, role_id)
);

-- ========== permission ==========
CREATE TABLE IF NOT EXISTS sys_permission (
  id                    varchar(32)  PRIMARY KEY,
  parent_id             varchar(32),
  name                  varchar(50)  NOT NULL,
  perms                 varchar(255),
  perms_type            varchar(5),
  icon                  varchar(255),
  component             varchar(200),
  component_name        varchar(100),
  url                   varchar(255),
  redirect              varchar(255),
  sort_no               numeric(10,2) DEFAULT 0,
  menu_type             smallint     NOT NULL,
  is_leaf               boolean      DEFAULT false,
  is_route              boolean      DEFAULT true,
  keep_alive            boolean      DEFAULT true,
  hidden                boolean      DEFAULT false,
  hide_tab              boolean      DEFAULT false,
  always_show           boolean      DEFAULT true,
  internal_or_external  boolean      DEFAULT false,
  description           varchar(255),
  rule_flag             smallint     DEFAULT 0,
  status                smallint     DEFAULT 1,
  del_flag              smallint     NOT NULL DEFAULT 0,
  create_by             varchar(32),
  create_time           timestamptz  NOT NULL DEFAULT now(),
  update_by             varchar(32),
  update_time           timestamptz
);
CREATE INDEX IF NOT EXISTS idx_sys_permission_parent ON sys_permission(parent_id);

CREATE TABLE IF NOT EXISTS sys_role_permission (
  id              varchar(32)  PRIMARY KEY,
  role_id         varchar(32)  NOT NULL,
  permission_id   varchar(32)  NOT NULL,
  data_rule_ids   varchar(500),
  target_app      varchar(64),
  operate_date    timestamptz,
  operate_ip      varchar(64),
  create_by       varchar(32),
  create_time     timestamptz  NOT NULL DEFAULT now(),
  update_by       varchar(32),
  update_time     timestamptz
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_role_perm_app
  ON sys_role_permission (role_id, permission_id, COALESCE(target_app, ''));

CREATE TABLE IF NOT EXISTS sys_permission_data_rule (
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

-- ========== org permission / org role ==========
CREATE TABLE IF NOT EXISTS sys_org_permission (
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

CREATE TABLE IF NOT EXISTS sys_org_role (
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

CREATE TABLE IF NOT EXISTS sys_org_role_user (
  id            varchar(32)  PRIMARY KEY,
  user_id       varchar(32)  NOT NULL,
  org_role_id   varchar(32)  NOT NULL,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz,
  CONSTRAINT uk_sys_org_role_user UNIQUE (user_id, org_role_id)
);

CREATE TABLE IF NOT EXISTS sys_org_role_permission (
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
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_org_role_perm
  ON sys_org_role_permission (org_role_id, permission_id);

-- ========== quartz job ==========
CREATE TABLE IF NOT EXISTS sys_quartz_job (
  id               varchar(32)  PRIMARY KEY,
  job_name         varchar(100) NOT NULL,
  job_group        varchar(64)  NOT NULL DEFAULT 'DEFAULT',
  invoke_target    varchar(500) NOT NULL,
  cron_expression  varchar(100) NOT NULL,
  misfire_policy   smallint     NOT NULL DEFAULT 0,
  concurrent       smallint     NOT NULL DEFAULT 1,
  status           smallint     NOT NULL DEFAULT 0,
  parameter        varchar(500),
  description      varchar(255),
  del_flag         smallint     NOT NULL DEFAULT 0,
  create_by        varchar(32),
  create_time      timestamptz  NOT NULL DEFAULT now(),
  update_by        varchar(32),
  update_time      timestamptz
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_quartz_job_name
  ON sys_quartz_job (job_name, job_group) WHERE del_flag = 0;

CREATE TABLE IF NOT EXISTS sys_quartz_job_log (
  id              varchar(32)  PRIMARY KEY,
  job_id          varchar(32)  NOT NULL,
  job_name        varchar(100) NOT NULL,
  job_group       varchar(64)  NOT NULL DEFAULT 'DEFAULT',
  invoke_target   varchar(500) NOT NULL,
  job_message     varchar(500),
  status          smallint     NOT NULL DEFAULT 0,
  exception_info  text,
  start_time      timestamptz  NOT NULL,
  end_time        timestamptz,
  create_time     timestamptz  NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_sys_quartz_job_log_job ON sys_quartz_job_log(job_id, create_time DESC);

-- ========== recycle ==========
CREATE TABLE IF NOT EXISTS sys_recycle_bin (
  id              varchar(32)  PRIMARY KEY,
  table_name      varchar(64)  NOT NULL,
  record_id       varchar(32)  NOT NULL,
  record_name     varchar(200),
  org_id          varchar(32),
  cascade_group   varchar(32),
  deleted_by      varchar(32)  NOT NULL,
  deleted_by_name varchar(50),
  deleted_at      timestamptz  NOT NULL DEFAULT now(),
  expire_at       timestamptz  NOT NULL,
  status          smallint     NOT NULL DEFAULT 0,
  snapshot_json   jsonb        NOT NULL,
  extra_json      jsonb,
  create_time     timestamptz  NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_recycle_bin_table ON sys_recycle_bin(table_name, status);
CREATE INDEX IF NOT EXISTS idx_recycle_bin_expire ON sys_recycle_bin(expire_at, status);

CREATE TABLE IF NOT EXISTS sys_recycle_archive (
  id              varchar(32)  PRIMARY KEY,
  recycle_bin_id  varchar(32),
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
  restored_at     timestamptz,
  restored_by     varchar(32)
);

-- ========== seed: dict ==========
INSERT INTO sys_dict (id, dict_name, dict_code, description, create_by) VALUES
('d01orgcategory00000000000000001', '机构类型', 'org_category', '根机构/医院/科室/病区', 'system'),
('d02apptype000000000000000000001', '应用端类型', 'app_type', '多端授权', 'system'),
('d03userstatus000000000000000001', '用户状态', 'user_status', NULL, 'system'),
('d04menutype00000000000000000001', '菜单类型', 'menu_type', NULL, 'system'),
('d05sex0000000000000000000000001', '性别', 'sex', NULL, 'system'),
('d06enablestatus0000000000000001', '启用状态', 'enable_status', NULL, 'system'),
('d07usertype00000000000000000001', '用户类型', 'user_type', '如医生/治疗师/护士', 'system')
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_dict_item (id, dict_id, item_text, item_value, sort_order, create_by) VALUES
('di00root000000000000000000000001', 'd01orgcategory00000000000000001', '根机构', 'root', 0, 'system'),
('di01hospital0000000000000000001', 'd01orgcategory00000000000000001', '医院', 'hospital', 1, 'system'),
('di02department00000000000000001', 'd01orgcategory00000000000000001', '科室', 'department', 2, 'system'),
('di03ward00000000000000000000001', 'd01orgcategory00000000000000001', '病区', 'ward', 3, 'system'),
('di04webadmin0000000000000000001', 'd02apptype000000000000000000001', '管理后台', 'web_admin', 1, 'system'),
('di05status100000000000000000001', 'd03userstatus000000000000000001', '正常', '1', 1, 'system'),
('di06status200000000000000000001', 'd03userstatus000000000000000001', '冻结', '2', 2, 'system'),
('di07menu00000000000000000000001', 'd04menutype00000000000000000001', '一级菜单', '0', 1, 'system'),
('di08menu10000000000000000000001', 'd04menutype00000000000000000001', '子菜单', '1', 2, 'system'),
('di09menu20000000000000000000001', 'd04menutype00000000000000000001', '按钮', '2', 3, 'system'),
('di10menu30000000000000000000001', 'd04menutype00000000000000000001', 'Tab', '3', 4, 'system'),
('di11menu100m0000000000000000001', 'd04menutype00000000000000000001', '分组', '100', 5, 'system'),
('di12sex100000000000000000000001', 'd05sex0000000000000000000000001', '男', '1', 1, 'system'),
('di13sex200000000000000000000001', 'd05sex0000000000000000000000001', '女', '2', 2, 'system'),
('di14enable100000000000000000001', 'd06enablestatus0000000000000001', '启用', '1', 1, 'system'),
('di15enable000000000000000000001', 'd06enablestatus0000000000000001', '停用', '0', 2, 'system'),
('di16doctor000000000000000000001', 'd07usertype00000000000000000001', '医生', 'doctor', 1, 'system'),
('di17therapist000000000000000001', 'd07usertype00000000000000000001', '治疗师', 'therapist', 2, 'system'),
('di18nurse0000000000000000000001', 'd07usertype00000000000000000001', '护士', 'nurse', 3, 'system'),
('di19admin0000000000000000000001', 'd07usertype00000000000000000001', '管理员', 'admin', 4, 'system')
ON CONFLICT (id) DO NOTHING;

-- ========== seed: root org + demo org tree ==========
-- parent_id='0' 与后端 SysOrgServiceImpl 约定一致；org_category=root
INSERT INTO sys_org (id, parent_id, org_name, org_category, org_code, sort_order, icon, status, create_by) VALUES
('o01platform00000000000000000001', '0', '平台根机构', 'root', 'A001', 1, 'TeamOutlined', 1, 'system'),
('33cea9dc5b6c44888b221d29dbddff36', 'o01platform00000000000000000001', '北京301医院', 'hospital', NULL, 0, 'MedicineBoxOutlined', 1, 'system'),
('7602aadd5f8a4f5fa64bb99c41f87611', '33cea9dc5b6c44888b221d29dbddff36', '呼吸科', 'department', NULL, 0, 'ApartmentOutlined', 1, 'system'),
('48c19cecb2f54126852fb6ccbb50e1e2', '7602aadd5f8a4f5fa64bb99c41f87611', '病区1', 'ward', NULL, 0, 'ApartmentOutlined', 1, 'system')
ON CONFLICT (id) DO NOTHING;

-- ========== seed: admin user / role ==========
-- password: Admin@123
INSERT INTO sys_user (id, username, realname, password, org_id, status, create_by) VALUES
('u01admin00000000000000000000001', 'admin', '超级管理员',
 '$2b$10$43BHO48RVwfCb.F8Fbcgk.ZnMjUsbSqMFYhDHqahjaZowgvKWVXpe',
 'o01platform00000000000000000001', 1, 'system')
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_user_org (id, user_id, org_id, active, create_by) VALUES
('uo01admin0000000000000000000001', 'u01admin00000000000000000000001', 'o01platform00000000000000000001', 1, 'system')
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_role (id, role_name, role_code, description, org_id, scope_type, create_by) VALUES
('r01admin00000000000000000000001', '超级管理员', 'ROLE_ADMIN', '平台超级管理员角色', NULL, 0, 'system')
ON CONFLICT (id) DO NOTHING;

INSERT INTO sys_user_role (id, user_id, role_id, create_by) VALUES
('ur01admin0000000000000000000001', 'u01admin00000000000000000000001', 'r01admin00000000000000000000001', 'system')
ON CONFLICT (id) DO NOTHING;

-- ========== seed: menus ==========
INSERT INTO sys_permission (id, parent_id, name, perms, icon, component, url, sort_no, menu_type, is_leaf, is_route, create_by) VALUES
('p01system0000000000000000000001', NULL, '系统管理', NULL, 'setting', 'layouts/RouteView', '/system', 1, 0, false, true, 'system'),
('p02org0000000000000000000000001', 'p01system0000000000000000000001', '机构管理', NULL, 'cluster', 'system/OrgList', '/system/org', 1, 1, true, true, 'system'),
('p03user000000000000000000000001', 'p01system0000000000000000000001', '用户管理', NULL, 'user', 'system/UserList', '/system/user', 2, 1, true, true, 'system'),
('p04role000000000000000000000001', 'p01system0000000000000000000001', '角色管理', NULL, 'team', 'system/RoleList', '/system/role', 3, 1, true, true, 'system'),
('p05menu000000000000000000000001', 'p01system0000000000000000000001', '菜单管理', NULL, 'menu', 'system/PermissionList', '/system/permission', 4, 1, true, true, 'system'),
('p06dict000000000000000000000001', 'p01system0000000000000000000001', '字典管理', NULL, 'book', 'system/DictList', '/system/dict', 5, 1, true, true, 'system'),
('p08job0000000000000000000000001', 'p01system0000000000000000000001', '调度任务', NULL, 'schedule', 'system/JobList', '/system/job', 6, 1, true, true, 'system'),
('p07recycle000000000000000000001', 'p01system0000000000000000000001', '数据回收站', NULL, 'delete', 'system/RecycleList', '/system/recycle', 100, 1, true, true, 'system')
ON CONFLICT (id) DO NOTHING;

-- buttons
INSERT INTO sys_permission (id, parent_id, name, perms, menu_type, is_leaf, is_route, status, create_by) VALUES
('p03useradd000000000000000000001', 'p03user000000000000000000000001', '新增用户', 'sys:user:add', 2, true, false, 1, 'system'),
('p03useredit00000000000000000001', 'p03user000000000000000000000001', '编辑用户', 'sys:user:edit', 2, true, false, 1, 'system'),
('p03userdel000000000000000000001', 'p03user000000000000000000000001', '删除用户', 'sys:user:delete', 2, true, false, 1, 'system'),
('p04roleauth00000000000000000001', 'p04role000000000000000000000001', '角色授权', 'sys:role:auth', 2, true, false, 1, 'system'),
('p06dictadd000000000000000000001', 'p06dict000000000000000000000001', '新增字典', 'sys:dict:add', 2, true, false, 1, 'system'),
('p06dictedit00000000000000000001', 'p06dict000000000000000000000001', '编辑字典', 'sys:dict:edit', 2, true, false, 1, 'system'),
('p06dictdel000000000000000000001', 'p06dict000000000000000000000001', '删除字典', 'sys:dict:delete', 2, true, false, 1, 'system'),
('p07restore000000000000000000001', 'p07recycle000000000000000000001', '还原数据', 'sys:recycle:restore', 2, true, false, 1, 'system'),
('p08jobadd0000000000000000000001', 'p08job0000000000000000000000001', '新增任务', 'sys:job:add', 2, true, false, 1, 'system'),
('p08jobedit000000000000000000001', 'p08job0000000000000000000000001', '编辑任务', 'sys:job:edit', 2, true, false, 1, 'system'),
('p08jobdel0000000000000000000001', 'p08job0000000000000000000000001', '删除任务', 'sys:job:delete', 2, true, false, 1, 'system'),
('p08jobrun0000000000000000000001', 'p08job0000000000000000000000001', '执行一次', 'sys:job:run', 2, true, false, 1, 'system'),
('p08jobpause00000000000000000001', 'p08job0000000000000000000000001', '启停任务', 'sys:job:status', 2, true, false, 1, 'system')
ON CONFLICT (id) DO NOTHING;

-- grant all menus to ROLE_ADMIN (web_admin default = null target_app)
INSERT INTO sys_role_permission (id, role_id, permission_id, create_by)
SELECT substr(md5(id || 'r01admin'), 1, 32), 'r01admin00000000000000000000001', id, 'system'
FROM sys_permission
WHERE del_flag = 0
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_permission rp
    WHERE rp.role_id = 'r01admin00000000000000000000001'
      AND rp.permission_id = sys_permission.id
      AND rp.target_app IS NULL
  );

INSERT INTO sys_quartz_job (id, job_name, job_group, invoke_target, cron_expression, misfire_policy, concurrent, status, description, create_by)
VALUES
('j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '0 0/10 * * * ?', 0, 1, -1, '每10分钟打印一条日志，默认暂停', 'system')
ON CONFLICT (id) DO NOTHING;

COMMIT;
