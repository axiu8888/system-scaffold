-- 前后端管理系统 RBAC init (PostgreSQL)
-- 默认账号：admin / Admin@123  (BCrypt)

BEGIN;

-- ========== biz schema ==========
CREATE SCHEMA IF NOT EXISTS biz;

-- ========== dict ==========
CREATE TABLE IF NOT EXISTS sys_dict (
  id            varchar(32)  PRIMARY KEY,
  dict_name     varchar(50)  NOT NULL,
  dict_code     varchar(64)  NOT NULL,
  description   varchar(255),
  type          smallint     DEFAULT 0,
  status        smallint     NOT NULL DEFAULT 1,
  default_item_id varchar(32),               -- 默认字典项（sys_dict_item.id）
  use_default   boolean      NOT NULL DEFAULT false,  -- 是否启用「默认项」
  del_flag      smallint     NOT NULL DEFAULT 0,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz,
  CONSTRAINT uk_sys_dict_code UNIQUE (dict_code)
);

-- 存量库补列（幂等）
ALTER TABLE sys_dict ADD COLUMN IF NOT EXISTS default_item_id varchar(32);
ALTER TABLE sys_dict ADD COLUMN IF NOT EXISTS use_default boolean NOT NULL DEFAULT false;

CREATE TABLE IF NOT EXISTS sys_dict_item (
  id            varchar(32)  PRIMARY KEY,
  dict_id       varchar(32)  NOT NULL,
  item_text     varchar(100) NOT NULL,
  item_value    varchar(100) NOT NULL,
  description   varchar(255),
  sort_order    int          DEFAULT 0,
  status        smallint     NOT NULL DEFAULT 1,
  org_id        varchar(32),  -- NULL=公共项(仅管理员维护)，非空=该机构私有项
  del_flag      smallint     NOT NULL DEFAULT 0,
  create_by     varchar(32),
  create_time   timestamptz  NOT NULL DEFAULT now(),
  update_by     varchar(32),
  update_time   timestamptz
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_dict_item
  ON sys_dict_item (dict_id, item_value, COALESCE(org_id, ''));

-- ========== patient ==========
CREATE TABLE IF NOT EXISTS biz.biz_patients (
  id              varchar(32)  PRIMARY KEY,
  patient_type    varchar(20)  NOT NULL,             -- inpatient 住院 / outpatient 出院 / clinic 门诊
  name            varchar(50)  NOT NULL,
  gender          varchar(10),
  age             smallint,
  medical_no      varchar(64),
  dept            varchar(100),
  bed             varchar(32),
  status          varchar(50),
  admit_date      date,
  remark          varchar(500),
  del_flag        smallint     NOT NULL DEFAULT 0,
  create_by       varchar(32),
  create_time     timestamptz  NOT NULL DEFAULT now(),
  update_by       varchar(32),
  update_time     timestamptz
);
CREATE INDEX IF NOT EXISTS idx_biz_patients_type ON biz.biz_patients(patient_type);
CREATE INDEX IF NOT EXISTS idx_biz_patients_medical_no ON biz.biz_patients(medical_no);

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
  buttons         text,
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
  menu_type             varchar(32)  NOT NULL,
  target_app            varchar(32)  DEFAULT 'all',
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

-- ========== table field preset（建表预设字段） ==========
CREATE TABLE IF NOT EXISTS sys_table_field_preset (
  id               varchar(32)  PRIMARY KEY,
  column_name      varchar(63)  NOT NULL,
  data_type        varchar(32)  NOT NULL,
  length           int4,
  precision        int4,
  scale            int4,
  nullable         boolean      NOT NULL DEFAULT true,
  default_value    varchar(255),
  comment          varchar(255),
  default_selected boolean      NOT NULL DEFAULT false,
  sort_no          int4         NOT NULL DEFAULT 0,
  status           smallint     NOT NULL DEFAULT 1,
  del_flag         smallint     NOT NULL DEFAULT 0,
  create_by        varchar(32),
  create_time      timestamptz  NOT NULL DEFAULT now(),
  update_by        varchar(32),
  update_time      timestamptz
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_table_field_preset_name
  ON sys_table_field_preset(column_name) WHERE del_flag = 0;

-- ========== 逻辑菜单配置（4 张表） ==========
CREATE TABLE IF NOT EXISTS sys_logic_menu (
  id              varchar(32) PRIMARY KEY,
  menu_id         varchar(32),
  code            varchar(64)  NOT NULL,
  table_schema    varchar(63)  NOT NULL,
  table_name      varchar(63)  NOT NULL,
  pk_column       varchar(63)  NOT NULL DEFAULT 'id',
  status          smallint     NOT NULL DEFAULT 1,
  del_flag        smallint     NOT NULL DEFAULT 0,
  create_by       varchar(32),
  create_time     timestamptz  NOT NULL DEFAULT now(),
  update_by       varchar(32),
  update_time     timestamptz,
  buttons         text,
  fixed_filter    text
);
ALTER TABLE sys_logic_menu ADD COLUMN IF NOT EXISTS buttons text;
ALTER TABLE sys_logic_menu ADD COLUMN IF NOT EXISTS fixed_filter text;
CREATE UNIQUE INDEX IF NOT EXISTS uk_logic_menu_menuid
  ON sys_logic_menu(menu_id) WHERE menu_id IS NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS uk_logic_menu_code ON sys_logic_menu(code) WHERE del_flag = 0;

CREATE TABLE IF NOT EXISTS sys_logic_menu_column (
  id           varchar(32) PRIMARY KEY,
  menu_id      varchar(32)  NOT NULL,
  column_name  varchar(63)  NOT NULL,
  label        varchar(100) NOT NULL,
  width        integer      DEFAULT 120,
  align        varchar(16)  DEFAULT 'left',
  render_type  varchar(24)  NOT NULL DEFAULT 'text',
  dict_code    varchar(64),
  relation_id  varchar(32),
  editable     boolean      NOT NULL DEFAULT false,
  required     boolean      NOT NULL DEFAULT false,
  form_widget  varchar(24)  DEFAULT 'input',
  validate_rule varchar(32),
  form_max_length int4,
  custom_options text,
  default_value varchar(255),
  value_generate varchar(16) DEFAULT 'none',
  ref_schema   varchar(63),
  ref_table    varchar(63),
  ref_key      varchar(63),
  ref_display  varchar(63),
  virtual      boolean      NOT NULL DEFAULT false,
  ref_column   varchar(63),
  header_align varchar(16),
  display_style varchar(16)  DEFAULT 'text',
  style_config text,
  visible      boolean      NOT NULL DEFAULT true,
  sort_no      numeric(10,2) DEFAULT 0,
  del_flag     smallint     NOT NULL DEFAULT 0,
  create_by    varchar(32),
  create_time  timestamptz  NOT NULL DEFAULT now(),
  update_by    varchar(32),
  update_time  timestamptz
);
CREATE INDEX IF NOT EXISTS idx_logic_menu_column_menu ON sys_logic_menu_column(menu_id);

CREATE TABLE IF NOT EXISTS sys_logic_menu_query (
  id          varchar(32) PRIMARY KEY,
  menu_id     varchar(32)  NOT NULL,
  column_name varchar(63)  NOT NULL,
  label       varchar(100) NOT NULL,
  widget      varchar(24)  NOT NULL DEFAULT 'input',
  match_type  varchar(16)  NOT NULL DEFAULT 'like',
  dict_code   varchar(64),
  sort_no     numeric(10,2) DEFAULT 0,
  del_flag    smallint     NOT NULL DEFAULT 0,
  create_by   varchar(32),
  create_time timestamptz  NOT NULL DEFAULT now(),
  update_by   varchar(32),
  update_time timestamptz
);
CREATE INDEX IF NOT EXISTS idx_logic_menu_query_menu ON sys_logic_menu_query(menu_id);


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

-- ========== log ==========
-- 审计日志：操作日志（log_type=oper）与登录日志（log_type=login）合并为一张表
-- 操作日志只记写请求；登录日志记登录、登出与失败原因，用于排查暴力破解；异步落库，不做逻辑删除
CREATE TABLE IF NOT EXISTS sys_audit_log (
  id              varchar(32)  PRIMARY KEY,
  log_type        varchar(16)  NOT NULL DEFAULT 'oper',
  title           varchar(100) NOT NULL DEFAULT '',
  business_type   varchar(20)  NOT NULL DEFAULT 'OTHER',
  method          varchar(200),
  request_method  varchar(10),
  request_url     varchar(500),
  request_param   text,
  response_body   text,
  status          smallint     NOT NULL DEFAULT 0,
  error_msg       text,
  cost_time       bigint,
  user_id         varchar(32),
  username        varchar(64),
  real_name       varchar(64),
  org_id          varchar(32),
  ip              varchar(64),
  location        varchar(100),
  browser         varchar(64),
  os              varchar(64),
  user_agent      varchar(500),
  msg             varchar(500),
  trace_id        varchar(32),
  create_time     timestamptz  NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_sys_audit_log_time ON sys_audit_log(create_time DESC);
CREATE INDEX IF NOT EXISTS idx_sys_audit_log_type_time ON sys_audit_log(log_type, create_time DESC);
CREATE INDEX IF NOT EXISTS idx_sys_audit_log_org ON sys_audit_log(org_id, create_time DESC);
CREATE INDEX IF NOT EXISTS idx_sys_audit_log_user ON sys_audit_log(username, create_time DESC);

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
('di07menu00000000000000000000001', 'd04menutype00000000000000000001', '一级菜单', 'catalog', 1, 'system'),
('di08menu10000000000000000000001', 'd04menutype00000000000000000001', '子菜单', 'menu', 2, 'system'),
('di09menu20000000000000000000001', 'd04menutype00000000000000000001', '按钮', 'button', 3, 'system'),
('di10menu30000000000000000000001', 'd04menutype00000000000000000001', 'Tab', 'tab', 4, 'system'),
('di11menu100m0000000000000000001', 'd04menutype00000000000000000001', '分组', 'group', 5, 'system'),
('di15menulog00000000000000000001', 'd04menutype00000000000000000001', '逻辑菜单', 'logic', 6, 'system'),
('di16menutabg0000000000000000001', 'd04menutype00000000000000000001', 'Tab容器', 'tabgroup', 7, 'system'),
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

-- ========== seed: patients ==========
INSERT INTO biz.biz_patients (id, patient_type, name, gender, age, medical_no, dept, bed, status, admit_date, remark, create_by) VALUES
('p01zy2026110010000000000000001', 'inpatient', '张建国', '男', 68, 'ZY202611001', '呼吸内科', '301-1', '住院中', '2026-11-20', '', 'system'),
('p02zy2026110020000000000000001', 'inpatient', '李秀兰', '女', 72, 'ZY202611002', '心内科', '305-2', '住院中', '2026-11-18', '', 'system'),
('p03zy2026110030000000000000001', 'inpatient', '王志强', '男', 55, 'ZY202611003', '骨科', '402-3', '待手术', '2026-11-22', '', 'system'),
('p04zy2026110040000000000000001', 'inpatient', '陈静', '女', 43, 'ZY202611004', '神经内科', '208-1', '住院中', '2026-11-15', '', 'system'),
('p05zy2026100880000000000000001', 'outpatient', '刘芳', '女', 61, 'ZY202610088', '呼吸内科', '-', '已出院', '2026-10-28', '', 'system'),
('p06zy2026100920000000000000001', 'outpatient', '赵明', '男', 49, 'ZY202610092', '普外科', '-', '已出院', '2026-10-30', '', 'system'),
('p07zy2026110100000000000000001', 'outpatient', '孙丽', '女', 36, 'ZY202611010', '康复科', '-', '已出院', '2026-11-02', '', 'system'),
('p08mz2026112010000000000000001', 'clinic', '周杰', '男', 29, 'MZ202611201', '门诊内科', '-', '已接诊', '2026-11-25', '', 'system'),
('p09mz2026112050000000000000001', 'clinic', '吴婷', '女', 34, 'MZ202611205', '门诊外科', '-', '待接诊', '2026-11-26', '', 'system')
ON CONFLICT (id) DO NOTHING;

-- ========== seed: table field presets ==========
INSERT INTO sys_table_field_preset
  (id, column_name, data_type, length, nullable, default_value, comment, default_selected, sort_no, status, create_by)
VALUES
  ('fp_create_by',   'create_by',   'varchar',     32, true,  NULL,    '创建人',   true, 1, 1, 'system'),
  ('fp_create_time', 'create_time', 'timestamptz', NULL, false, 'now()', '创建时间', true, 2, 1, 'system'),
  ('fp_update_by',   'update_by',   'varchar',     32, true,  NULL,    '更新人',   true, 3, 1, 'system'),
  ('fp_update_time', 'update_time', 'timestamptz', NULL, true,  NULL,    '更新时间', true, 4, 1, 'system')
ON CONFLICT (id) DO NOTHING;

-- ========== seed: menus ==========
INSERT INTO sys_permission (id, parent_id, name, perms, icon, component, url, sort_no, menu_type, is_leaf, is_route, create_by) VALUES
('p01system0000000000000000000001', NULL, '系统管理', NULL, 'setting', 'RouteView', '/system', 1, 'catalog', false, false, 'system'),
('p02org0000000000000000000000001', 'p01system0000000000000000000001', '机构管理', NULL, 'cluster', 'system/OrgList', '/system/org', 1, 'menu', true, true, 'system'),
('p03user000000000000000000000001', 'p01system0000000000000000000001', '用户管理', NULL, 'user', 'system/UserList', '/system/user', 2, 'menu', true, true, 'system'),
('p04role000000000000000000000001', 'p01system0000000000000000000001', '角色管理', NULL, 'team', 'system/RoleList', '/system/role', 3, 'menu', true, true, 'system'),
('p05menu000000000000000000000001', 'p01system0000000000000000000001', '菜单管理', NULL, 'menu', 'system/PermissionList', '/system/permission', 4, 'menu', true, true, 'system'),
('p06dict000000000000000000000001', 'p01system0000000000000000000001', '字典管理', NULL, 'book', 'system/DictList', '/system/dict', 5, 'menu', true, true, 'system'),
('p08job0000000000000000000000001', 'p01system0000000000000000000001', '调度任务', NULL, 'schedule', 'system/JobList', '/system/job', 6, 'menu', true, true, 'system'),
('p07recycle000000000000000000001', 'p01system0000000000000000000001', '数据回收站', NULL, 'delete', 'system/RecycleList', '/system/recycle', 100, 'menu', true, true, 'system'),
('p09auditlog000000000000000000000', 'p01system0000000000000000000001', '审计日志', NULL, 'file-search', 'system/AuditLogList', '/system/log', 7, 'menu', true, true, 'system'),
('p10table000000000000000000000001', 'p01system0000000000000000000001', '数据库管理', NULL, 'DatabaseOutlined', 'system/DatabaseManager', '/system/database', 9, 'menu', true, true, 'system')
ON CONFLICT (id) DO NOTHING;

-- 「新建表默认字段」Tab 元素权限：可单独授权，进 auth 权限码供前端 v-auth 控制显隐，不进侧边栏导航
INSERT INTO sys_permission (id, parent_id, name, perms, url, menu_type, target_app, is_leaf, is_route, hidden, description, create_by)
VALUES ('p11fieldpreset000000000000000000', 'p10table000000000000000000000001', '新建表默认字段', 'sys:dyntable:tab:fieldpreset', '/system/database?tab=field-presets', 'tab', 'web_admin', true, false, false, '新建表默认字段 Tab（可单独授权）', 'system'),
       ('p12datatable00000000000000000000', 'p10table000000000000000000000001', '数据表', 'sys:dyntable:tab:table', '/system/database?tab=tables', 'tab', 'web_admin', true, false, false, '数据表 Tab（可单独授权）', 'system'),
       ('p13dbview00000000000000000000001', 'p10table000000000000000000000001', '视图', 'sys:dyntable:tab:view', '/system/database?tab=views', 'tab', 'web_admin', true, false, false, '视图 Tab（普通视图与物化视图，可单独授权）', 'system'),
       ('p14dbfunc00000000000000000000001', 'p10table000000000000000000000001', '函数', 'sys:dyntable:tab:function', '/system/database?tab=functions', 'tab', 'web_admin', true, false, false, '函数 Tab（只读 SQL 函数，可单独授权）', 'system')
ON CONFLICT (id) DO NOTHING;

-- buttons
INSERT INTO sys_permission (id, parent_id, name, perms, menu_type, is_leaf, is_route, status, create_by) VALUES
('p03useradd000000000000000000001', 'p03user000000000000000000000001', '新增用户', 'sys:user:add', 'button', true, false, 1, 'system'),
('p03useredit00000000000000000001', 'p03user000000000000000000000001', '编辑用户', 'sys:user:edit', 'button', true, false, 1, 'system'),
('p03userdel000000000000000000001', 'p03user000000000000000000000001', '删除用户', 'sys:user:delete', 'button', true, false, 1, 'system'),
('p04roleauth00000000000000000001', 'p04role000000000000000000000001', '角色授权', 'sys:role:auth', 'button', true, false, 1, 'system'),
('p06dictadd000000000000000000001', 'p06dict000000000000000000000001', '新增字典', 'sys:dict:add', 'button', true, false, 1, 'system'),
('p06dictedit00000000000000000001', 'p06dict000000000000000000000001', '编辑字典', 'sys:dict:edit', 'button', true, false, 1, 'system'),
('p06dictdel000000000000000000001', 'p06dict000000000000000000000001', '删除字典', 'sys:dict:delete', 'button', true, false, 1, 'system'),
('p06dictdefault000000000000000001', 'p06dict000000000000000000000001', '设置默认项', 'sys:dict:default', 'button', true, false, 1, 'system'),
('p07restore000000000000000000001', 'p07recycle000000000000000000001', '还原数据', 'sys:recycle:restore', 'button', true, false, 1, 'system'),
('p08jobadd0000000000000000000001', 'p08job0000000000000000000000001', '新增任务', 'sys:job:add', 'button', true, false, 1, 'system'),
('p08jobedit000000000000000000001', 'p08job0000000000000000000000001', '编辑任务', 'sys:job:edit', 'button', true, false, 1, 'system'),
('p08jobdel0000000000000000000001', 'p08job0000000000000000000000001', '删除任务', 'sys:job:delete', 'button', true, false, 1, 'system'),
('p08jobrun0000000000000000000001', 'p08job0000000000000000000000001', '执行一次', 'sys:job:run', 'button', true, false, 1, 'system'),
('p08jobpause00000000000000000001', 'p08job0000000000000000000000001', '启停任务', 'sys:job:status', 'button', true, false, 1, 'system'),
('p09auditdel000000000000000000000', 'p09auditlog000000000000000000000', '删除审计日志', 'sys:log:remove', 'button', true, false, 1, 'system'),
('p09auditcln000000000000000000000', 'p09auditlog000000000000000000000', '清空审计日志', 'sys:log:clean', 'button', true, false, 1, 'system')
ON CONFLICT (id) DO NOTHING;

-- ========== seed: web-front menus (target_app = web) ==========
-- 「前端系统」为 web 菜单的统一父级（hidden=true）：后台权限树可见、web 顶部导航不显示父级本身，
-- 前端导航会递归扁平化其子项；多端隔离仍由 target_app 字段承担。
INSERT INTO sys_permission (id, parent_id, name, icon, component, url, sort_no, menu_type, is_leaf, is_route, hidden, target_app, status, create_by) VALUES
('w00frontsys000000000000000000000', NULL, '前端系统', 'appstore', 'RouteView', '/web', 0, 'catalog', false, false, true, 'web', 1, 'system'),
('w01home0000000000000000000000000', 'w00frontsys000000000000000000000', '首页', 'home', 'home/Home', '/', 1, 'menu', true, true, false, 'web', 1, 'system'),
('w02patient0000000000000000000000', 'w00frontsys000000000000000000000', '患者管理', 'user', 'system/TabGroupView', 'patient', 2, 'tabgroup', false, true, false, 'web', 1, 'system')
ON CONFLICT (id) DO UPDATE SET
  parent_id = EXCLUDED.parent_id,
  icon = EXCLUDED.icon,
  component = EXCLUDED.component,
  url = EXCLUDED.url,
  sort_no = EXCLUDED.sort_no,
  menu_type = EXCLUDED.menu_type,
  is_leaf = EXCLUDED.is_leaf,
  is_route = EXCLUDED.is_route,
  hidden = EXCLUDED.hidden,
  target_app = EXCLUDED.target_app,
  status = EXCLUDED.status;

-- web-front buttons：患者管理的 sys:patient:add/edit/delete 已随逻辑菜单改造移除
-- （按钮显隐由逻辑菜单 buttons 配置控制，接口鉴权走 sys:logic:{code}）

-- 患者管理的三个逻辑菜单 Tab：menu_type='logic'，按 patient_type 固定过滤
INSERT INTO sys_permission (id, parent_id, name, perms, menu_type, is_leaf, is_route, hidden, target_app, status, create_by, component, url) VALUES
('w02patabin0000000000000000000000', 'w02patient0000000000000000000000', '住院患者', 'sys:logic:patientInpatient', 'logic', true, true, false, 'web', 1, 'system', 'logic/LogicDataView', '/logic/patientInpatient'),
('w02patabot0000000000000000000000', 'w02patient0000000000000000000000', '出院患者', 'sys:logic:patientOutpatient', 'logic', true, true, false, 'web', 1, 'system', 'logic/LogicDataView', '/logic/patientOutpatient'),
('w02patabcl0000000000000000000000', 'w02patient0000000000000000000000', '门诊患者', 'sys:logic:patientClinic', 'logic', true, true, false, 'web', 1, 'system', 'logic/LogicDataView', '/logic/patientClinic')
ON CONFLICT (id) DO UPDATE SET
  name = EXCLUDED.name,
  perms = EXCLUDED.perms,
  menu_type = EXCLUDED.menu_type,
  is_leaf = EXCLUDED.is_leaf,
  is_route = EXCLUDED.is_route,
  target_app = EXCLUDED.target_app,
  hidden = EXCLUDED.hidden,
  component = EXCLUDED.component,
  url = EXCLUDED.url;

-- ========== file desk (admin) ==========
DO $$
BEGIN
  IF EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = 'public' AND table_name = 'fs_folder' AND column_name = 'parent_id'
  ) AND NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = 'public' AND table_name = 'fs_folder' AND column_name = 'folder_id'
  ) THEN
    DROP TABLE fs_folder;
  END IF;
END $$;

CREATE TABLE IF NOT EXISTS fs_folder (
  folder_id             varchar(64)  PRIMARY KEY,
  folder_name           varchar(255) NOT NULL,
  folder_creation_date  varchar(32)  NOT NULL,
  folder_creator        varchar(128) NOT NULL,
  folder_parent         varchar(64),
  folder_constraint     integer      NOT NULL DEFAULT 0,
  org_id                varchar(32)  NOT NULL
);
CREATE UNIQUE INDEX IF NOT EXISTS uk_fs_folder_parent_name ON fs_folder (folder_parent, folder_name);
CREATE UNIQUE INDEX IF NOT EXISTS uk_fs_folder_org_root ON fs_folder (org_id) WHERE folder_parent IS NULL;
CREATE INDEX IF NOT EXISTS idx_fs_folder_org ON fs_folder (org_id);

CREATE TABLE IF NOT EXISTS fs_file_node (
  file_id               varchar(64)  PRIMARY KEY,
  file_name             varchar(512) NOT NULL,
  file_size             varchar(64)  NOT NULL,
  file_parent_folder    varchar(64)  NOT NULL,
  file_creation_date    varchar(32)  NOT NULL,
  file_creator          varchar(128) NOT NULL,
  file_path             varchar(512) NOT NULL,
  org_id                varchar(32)  NOT NULL
);
CREATE INDEX IF NOT EXISTS idx_fs_file_parent ON fs_file_node (file_parent_folder);
CREATE INDEX IF NOT EXISTS idx_fs_file_org ON fs_file_node (org_id);
CREATE INDEX IF NOT EXISTS idx_fs_file_name ON fs_file_node (file_name);

CREATE TABLE IF NOT EXISTS fs_file_chain (
  chain_key   varchar(128) PRIMARY KEY,
  file_id     varchar(64)  NOT NULL,
  created_at  timestamptz  NOT NULL DEFAULT now(),
  expire_at   timestamptz
);

CREATE TABLE IF NOT EXISTS fs_download_key (
  download_key varchar(128) PRIMARY KEY,
  file_id      varchar(64)  NOT NULL,
  created_at   timestamptz  NOT NULL DEFAULT now(),
  expire_at    timestamptz
);

CREATE TABLE IF NOT EXISTS fs_file_property (
  propertie_key   varchar(128) PRIMARY KEY,
  propertie_value text
);

INSERT INTO sys_permission (id, parent_id, name, icon, component, url, sort_no, menu_type, is_leaf, is_route, hidden, target_app, status, create_by) VALUES
('p09file0000000000000000000000001', 'p01system0000000000000000000001', '文件管理', 'folder', 'file/FileManager', '/file', 7, 'menu', true, true, false, 'web_admin', 1, 'system')
ON CONFLICT (id) DO UPDATE SET
  parent_id = EXCLUDED.parent_id,
  name = EXCLUDED.name,
  icon = EXCLUDED.icon,
  component = EXCLUDED.component,
  url = EXCLUDED.url,
  sort_no = EXCLUDED.sort_no,
  menu_type = EXCLUDED.menu_type,
  is_leaf = EXCLUDED.is_leaf,
  is_route = EXCLUDED.is_route,
  hidden = EXCLUDED.hidden,
  target_app = EXCLUDED.target_app,
  status = EXCLUDED.status;

INSERT INTO sys_permission (id, parent_id, name, perms, menu_type, is_leaf, is_route, hidden, target_app, status, create_by) VALUES
('p09fldadd00000000000000000000001', 'p09file0000000000000000000000001', '新建文件夹', 'file:folder:add', 'button', true, false, false, 'web_admin', 1, 'system'),
('p09upload00000000000000000000001', 'p09file0000000000000000000000001', '上传文件', 'file:upload', 'button', true, false, false, 'web_admin', 1, 'system'),
('p09rename00000000000000000000001', 'p09file0000000000000000000000001', '重命名', 'file:rename', 'button', true, false, false, 'web_admin', 1, 'system'),
('p09delete00000000000000000000001', 'p09file0000000000000000000000001', '删除', 'file:delete', 'button', true, false, false, 'web_admin', 1, 'system'),
('p09downld00000000000000000000001', 'p09file0000000000000000000000001', '下载', 'file:download', 'button', true, false, false, 'web_admin', 1, 'system'),
('p09movecp00000000000000000000001', 'p09file0000000000000000000000001', '移动复制', 'file:move', 'button', true, false, false, 'web_admin', 1, 'system')
ON CONFLICT (id) DO UPDATE SET
  parent_id = EXCLUDED.parent_id,
  name = EXCLUDED.name,
  perms = EXCLUDED.perms,
  menu_type = EXCLUDED.menu_type,
  target_app = EXCLUDED.target_app,
  status = EXCLUDED.status;

-- 归属端：未显式指定的权限项按 id 前缀补齐（w% = 前台 web，其余 = 后台 web_admin）
UPDATE sys_permission SET target_app = 'web'
WHERE id LIKE 'w%' AND (target_app IS NULL OR target_app = 'all');
UPDATE sys_permission SET target_app = 'web_admin'
WHERE id NOT LIKE 'w%' AND (target_app IS NULL OR target_app = 'all');

-- grant all menus to ROLE_ADMIN (web_admin default = null target_app)
-- 排除 w 开头的 web 端菜单，避免串到 web_admin；web 菜单单独按 target_app='web' 授权
INSERT INTO sys_role_permission (id, role_id, permission_id, create_by)
SELECT substr(md5(id || 'r01admin'), 1, 32), 'r01admin00000000000000000000001', id, 'system'
FROM sys_permission
WHERE del_flag = 0
  AND id NOT LIKE 'w%'
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_permission rp
    WHERE rp.role_id = 'r01admin00000000000000000000001'
      AND rp.permission_id = sys_permission.id
      AND rp.target_app IS NULL
  );

-- grant web menus to ROLE_ADMIN for target_app='web'
INSERT INTO sys_role_permission (id, role_id, permission_id, target_app, create_by)
SELECT substr(md5(id || 'r01admin-web'), 1, 32), 'r01admin00000000000000000000001', id, 'web', 'system'
FROM sys_permission
WHERE del_flag = 0
  AND id LIKE 'w%'
  AND NOT EXISTS (
    SELECT 1 FROM sys_role_permission rp
    WHERE rp.role_id = 'r01admin00000000000000000000001'
      AND rp.permission_id = sys_permission.id
      AND rp.target_app = 'web'
  );

INSERT INTO sys_quartz_job (id, job_name, job_group, invoke_target, cron_expression, misfire_policy, concurrent, status, description, create_by)
VALUES
('j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '0 0/10 * * * ?', 0, 1, -1, '每10分钟打印一条日志，默认暂停', 'system')
ON CONFLICT (id) DO NOTHING;

-- 旧库升级：移除已废弃的 web 隐藏父级「前端门户」（隔离已改由 target_app 字段承担）
DELETE FROM sys_role_permission WHERE permission_id = 'w00portal00000000000000000000000';
DELETE FROM sys_permission WHERE id = 'w00portal00000000000000000000000';
-- 旧库升级：清理已废弃的患者按钮权限及其授权（逻辑菜单改造后不再使用）
DELETE FROM sys_role_permission WHERE permission_id IN ('w02patadd00000000000000000000000', 'w02patedt00000000000000000000000', 'w02patdel00000000000000000000000');
DELETE FROM sys_permission WHERE id IN ('w02patadd00000000000000000000000', 'w02patedt00000000000000000000000', 'w02patdel00000000000000000000000');

-- 系统管理与「前端系统」相同：隐藏的一级目录，只作为 RouteView，侧边栏只展示子菜单
UPDATE sys_permission
SET hidden = true, is_route = false, is_leaf = false, component = 'RouteView', menu_type = 'catalog'
WHERE id = 'p01system0000000000000000000001';

-- ============================================================
-- 表/字段中文注释（COMMENT ON，与 public.sql 保持一致）
-- ============================================================
-- fs_download_key: 文件下载链接
-- sys_table_field_preset: 建表预设字段配置
COMMENT ON TABLE public.sys_table_field_preset IS '建表预设字段配置';
-- sys_logic_menu: 逻辑菜单定义
COMMENT ON TABLE public.sys_logic_menu IS '逻辑菜单定义';
COMMENT ON COLUMN public.sys_logic_menu.name IS '菜单显示名称';
COMMENT ON COLUMN public.sys_logic_menu.code IS '菜单编码';
COMMENT ON COLUMN public.sys_logic_menu.table_schema IS '数据来源schema';
COMMENT ON COLUMN public.sys_logic_menu.table_name IS '数据来源表名';
COMMENT ON COLUMN public.sys_logic_menu.fixed_filter IS '固定过滤条件JSON：按固定维度拆分逻辑菜单';
COMMENT ON COLUMN public.sys_logic_menu.target_app IS '显示位置web/admin/both';
-- sys_logic_menu_column: 列显示配置
COMMENT ON TABLE public.sys_logic_menu_column IS '逻辑菜单-列显示配置';
COMMENT ON COLUMN public.sys_logic_menu_column.column_name IS '物理字段名';
COMMENT ON COLUMN public.sys_logic_menu_column.label IS '表头显示名';
COMMENT ON COLUMN public.sys_logic_menu_column.render_type IS '渲染类型';
COMMENT ON COLUMN public.sys_logic_menu_column.editable IS '是否出现在表单';
COMMENT ON COLUMN public.sys_logic_menu_column.required IS '表单是否必填';
COMMENT ON COLUMN public.sys_logic_menu_column.form_widget IS '表单组件类型';
COMMENT ON COLUMN public.sys_logic_menu_column.validate_rule IS '基本校验规则';
COMMENT ON COLUMN public.sys_logic_menu_column.form_max_length IS '表单最大长度';
-- sys_logic_menu_query: 搜索条件配置
COMMENT ON TABLE public.sys_logic_menu_query IS '逻辑菜单-搜索条件配置';
COMMENT ON COLUMN public.sys_logic_menu_query.widget IS '控件类型';
COMMENT ON COLUMN public.sys_logic_menu_query.match_type IS '匹配方式';
COMMENT ON COLUMN public.sys_table_field_preset.column_name IS '字段名';
COMMENT ON COLUMN public.sys_table_field_preset.data_type IS '逻辑类型';
COMMENT ON COLUMN public.sys_table_field_preset.length IS '长度（varchar/char）';
COMMENT ON COLUMN public.sys_table_field_preset.precision IS '精度（numeric）';
COMMENT ON COLUMN public.sys_table_field_preset.scale IS '小数位（numeric）';
COMMENT ON COLUMN public.sys_table_field_preset.nullable IS '是否可空';
COMMENT ON COLUMN public.sys_table_field_preset.default_value IS '默认值表达式，如 now()';
COMMENT ON COLUMN public.sys_table_field_preset.comment IS '字段中文描述';
COMMENT ON COLUMN public.sys_table_field_preset.default_selected IS '新建表时是否默认选中';
COMMENT ON COLUMN public.sys_table_field_preset.sort_no IS '排序号';
COMMENT ON COLUMN public.sys_table_field_preset.status IS '状态：1 启用，0 停用';

COMMENT ON TABLE public.fs_download_key IS '文件下载链接';
COMMENT ON COLUMN public.fs_download_key.download_key IS '下载密钥';
COMMENT ON COLUMN public.fs_download_key.file_id IS '文件ID';
COMMENT ON COLUMN public.fs_download_key.created_at IS '创建时间';
COMMENT ON COLUMN public.fs_download_key.expire_at IS '过期时间';
-- fs_file: 文件（网盘文件主表）
COMMENT ON TABLE public.fs_file IS '文件（网盘文件主表）';
COMMENT ON COLUMN public.fs_file.id IS '主键ID';
COMMENT ON COLUMN public.fs_file.org_id IS '所属机构ID';
COMMENT ON COLUMN public.fs_file.folder_id IS '所属文件夹ID';
COMMENT ON COLUMN public.fs_file.name IS '文件名';
COMMENT ON COLUMN public.fs_file.size IS '文件大小（字节）';
COMMENT ON COLUMN public.fs_file.storage_key IS '存储键/路径';
COMMENT ON COLUMN public.fs_file.del_flag IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN public.fs_file.create_by IS '创建人';
COMMENT ON COLUMN public.fs_file.create_time IS '创建时间';
COMMENT ON COLUMN public.fs_file.update_by IS '更新人';
COMMENT ON COLUMN public.fs_file.update_time IS '更新时间';
-- fs_file_chain: 文件分享链
COMMENT ON TABLE public.fs_file_chain IS '文件分享链';
COMMENT ON COLUMN public.fs_file_chain.chain_key IS '分享链密钥';
COMMENT ON COLUMN public.fs_file_chain.file_id IS '文件ID';
COMMENT ON COLUMN public.fs_file_chain.created_at IS '创建时间';
COMMENT ON COLUMN public.fs_file_chain.expire_at IS '过期时间';
-- fs_file_node: 文件节点
COMMENT ON TABLE public.fs_file_node IS '文件节点';
COMMENT ON COLUMN public.fs_file_node.file_id IS '文件ID';
COMMENT ON COLUMN public.fs_file_node.file_name IS '文件名';
COMMENT ON COLUMN public.fs_file_node.file_size IS '文件大小';
COMMENT ON COLUMN public.fs_file_node.file_parent_folder IS '父文件夹';
COMMENT ON COLUMN public.fs_file_node.file_creation_date IS '创建日期';
COMMENT ON COLUMN public.fs_file_node.file_creator IS '创建人';
COMMENT ON COLUMN public.fs_file_node.file_path IS '文件路径';
COMMENT ON COLUMN public.fs_file_node.org_id IS '所属机构ID';
-- fs_file_property: 文件属性
COMMENT ON TABLE public.fs_file_property IS '文件属性';
COMMENT ON COLUMN public.fs_file_property.propertie_key IS '属性键';
COMMENT ON COLUMN public.fs_file_property.propertie_value IS '属性值';
-- fs_folder: 文件夹
COMMENT ON TABLE public.fs_folder IS '文件夹';
COMMENT ON COLUMN public.fs_folder.folder_id IS '文件夹ID';
COMMENT ON COLUMN public.fs_folder.folder_name IS '文件夹名';
COMMENT ON COLUMN public.fs_folder.folder_creation_date IS '创建日期';
COMMENT ON COLUMN public.fs_folder.folder_creator IS '创建人';
COMMENT ON COLUMN public.fs_folder.folder_parent IS '父文件夹';
COMMENT ON COLUMN public.fs_folder.folder_constraint IS '约束';
COMMENT ON COLUMN public.fs_folder.org_id IS '所属机构ID';
-- biz_patients: 患者信息
COMMENT ON TABLE biz.biz_patients IS '患者信息';
COMMENT ON COLUMN biz.biz_patients.id IS '主键ID';
COMMENT ON COLUMN biz.biz_patients.patient_type IS '患者类型';
COMMENT ON COLUMN biz.biz_patients.name IS '姓名';
COMMENT ON COLUMN biz.biz_patients.gender IS '性别';
COMMENT ON COLUMN biz.biz_patients.age IS '年龄';
COMMENT ON COLUMN biz.biz_patients.medical_no IS '就诊号/病历号';
COMMENT ON COLUMN biz.biz_patients.dept IS '科室';
COMMENT ON COLUMN biz.biz_patients.bed IS '床位';
COMMENT ON COLUMN biz.biz_patients.status IS '状态（1启用 0停用）';
COMMENT ON COLUMN biz.biz_patients.admit_date IS '入院日期';
COMMENT ON COLUMN biz.biz_patients.remark IS '备注';
COMMENT ON COLUMN biz.biz_patients.del_flag IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN biz.biz_patients.create_by IS '创建人';
COMMENT ON COLUMN biz.biz_patients.create_time IS '创建时间';
COMMENT ON COLUMN biz.biz_patients.update_by IS '更新人';
COMMENT ON COLUMN biz.biz_patients.update_time IS '更新时间';
-- sys_audit_log: 审计日志（操作/登录）
COMMENT ON TABLE public.sys_audit_log IS '审计日志（操作/登录）';
COMMENT ON COLUMN public.sys_audit_log.id IS '主键ID';
COMMENT ON COLUMN public.sys_audit_log.log_type IS '日志类型（oper操作/login登录）';
COMMENT ON COLUMN public.sys_audit_log.title IS '操作标题';
COMMENT ON COLUMN public.sys_audit_log.business_type IS '业务类型';
COMMENT ON COLUMN public.sys_audit_log.method IS '方法名';
COMMENT ON COLUMN public.sys_audit_log.request_method IS '请求方式';
COMMENT ON COLUMN public.sys_audit_log.request_url IS '请求地址';
COMMENT ON COLUMN public.sys_audit_log.request_param IS '请求参数';
COMMENT ON COLUMN public.sys_audit_log.response_body IS '响应内容';
COMMENT ON COLUMN public.sys_audit_log.status IS '状态（1启用 0停用）';
COMMENT ON COLUMN public.sys_audit_log.error_msg IS '错误信息';
COMMENT ON COLUMN public.sys_audit_log.cost_time IS '耗时（毫秒）';
COMMENT ON COLUMN public.sys_audit_log.user_id IS '用户ID';
COMMENT ON COLUMN public.sys_audit_log.username IS '账号';
COMMENT ON COLUMN public.sys_audit_log.real_name IS '真实姓名';
COMMENT ON COLUMN public.sys_audit_log.org_id IS '所属机构ID';
COMMENT ON COLUMN public.sys_audit_log.ip IS 'IP地址';
COMMENT ON COLUMN public.sys_audit_log.location IS '地理位置';
COMMENT ON COLUMN public.sys_audit_log.browser IS '浏览器';
COMMENT ON COLUMN public.sys_audit_log.os IS '操作系统';
COMMENT ON COLUMN public.sys_audit_log.user_agent IS 'User-Agent';
COMMENT ON COLUMN public.sys_audit_log.msg IS '消息';
COMMENT ON COLUMN public.sys_audit_log.trace_id IS '链路追踪ID';
COMMENT ON COLUMN public.sys_audit_log.create_time IS '创建时间';
-- sys_dict: 数据字典
COMMENT ON TABLE public.sys_dict IS '数据字典';
COMMENT ON COLUMN public.sys_dict.id IS '主键ID';
COMMENT ON COLUMN public.sys_dict.dict_name IS '字典名称';
COMMENT ON COLUMN public.sys_dict.dict_code IS '字典编码';
COMMENT ON COLUMN public.sys_dict.description IS '描述/备注';
COMMENT ON COLUMN public.sys_dict.type IS '字典类型';
COMMENT ON COLUMN public.sys_dict.status IS '状态（1启用 0停用）';
COMMENT ON COLUMN public.sys_dict.default_item_id IS '默认项ID';
COMMENT ON COLUMN public.sys_dict.use_default IS '是否启用默认项';
COMMENT ON COLUMN public.sys_dict.del_flag IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN public.sys_dict.create_by IS '创建人';
COMMENT ON COLUMN public.sys_dict.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_dict.update_by IS '更新人';
COMMENT ON COLUMN public.sys_dict.update_time IS '更新时间';
-- sys_dict_item: 数据字典项
COMMENT ON TABLE public.sys_dict_item IS '数据字典项';
COMMENT ON COLUMN public.sys_dict_item.id IS '主键ID';
COMMENT ON COLUMN public.sys_dict_item.dict_id IS '字典ID';
COMMENT ON COLUMN public.sys_dict_item.item_text IS '显示文本';
COMMENT ON COLUMN public.sys_dict_item.item_value IS '存储值';
COMMENT ON COLUMN public.sys_dict_item.description IS '描述/备注';
COMMENT ON COLUMN public.sys_dict_item.sort_order IS '排序';
COMMENT ON COLUMN public.sys_dict_item.status IS '状态（1启用 0停用）';
COMMENT ON COLUMN public.sys_dict_item.org_id IS '所属机构ID';
COMMENT ON COLUMN public.sys_dict_item.del_flag IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN public.sys_dict_item.create_by IS '创建人';
COMMENT ON COLUMN public.sys_dict_item.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_dict_item.update_by IS '更新人';
COMMENT ON COLUMN public.sys_dict_item.update_time IS '更新时间';
-- sys_org: 组织机构
COMMENT ON TABLE public.sys_org IS '组织机构';
COMMENT ON COLUMN public.sys_org.id IS '主键ID';
COMMENT ON COLUMN public.sys_org.parent_id IS '父机构ID';
COMMENT ON COLUMN public.sys_org.org_name IS '机构名称';
COMMENT ON COLUMN public.sys_org.org_name_abbr IS '机构简称';
COMMENT ON COLUMN public.sys_org.org_category IS '机构类型（字典）';
COMMENT ON COLUMN public.sys_org.org_code IS '机构编码';
COMMENT ON COLUMN public.sys_org.code IS '编码';
COMMENT ON COLUMN public.sys_org.sort_order IS '排序';
COMMENT ON COLUMN public.sys_org.address IS '地址';
COMMENT ON COLUMN public.sys_org.mobile IS '联系电话';
COMMENT ON COLUMN public.sys_org.memo IS '备注';
COMMENT ON COLUMN public.sys_org.icon IS '图标';
COMMENT ON COLUMN public.sys_org.status IS '状态（1启用 0停用）';
COMMENT ON COLUMN public.sys_org.del_flag IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN public.sys_org.create_by IS '创建人';
COMMENT ON COLUMN public.sys_org.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_org.update_by IS '更新人';
COMMENT ON COLUMN public.sys_org.update_time IS '更新时间';
-- sys_org_permission: 机构-权限授权
COMMENT ON TABLE public.sys_org_permission IS '机构-权限授权';
COMMENT ON COLUMN public.sys_org_permission.id IS '主键ID';
COMMENT ON COLUMN public.sys_org_permission.org_id IS '所属机构ID';
COMMENT ON COLUMN public.sys_org_permission.permission_id IS '权限ID';
COMMENT ON COLUMN public.sys_org_permission.data_rule_ids IS '数据规则ID集合';
COMMENT ON COLUMN public.sys_org_permission.create_by IS '创建人';
COMMENT ON COLUMN public.sys_org_permission.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_org_permission.update_by IS '更新人';
COMMENT ON COLUMN public.sys_org_permission.update_time IS '更新时间';
-- sys_org_role: 机构角色
COMMENT ON TABLE public.sys_org_role IS '机构角色';
COMMENT ON COLUMN public.sys_org_role.id IS '主键ID';
COMMENT ON COLUMN public.sys_org_role.org_id IS '所属机构ID';
COMMENT ON COLUMN public.sys_org_role.role_name IS '角色名称';
COMMENT ON COLUMN public.sys_org_role.role_code IS '角色编码';
COMMENT ON COLUMN public.sys_org_role.description IS '描述/备注';
COMMENT ON COLUMN public.sys_org_role.del_flag IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN public.sys_org_role.create_by IS '创建人';
COMMENT ON COLUMN public.sys_org_role.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_org_role.update_by IS '更新人';
COMMENT ON COLUMN public.sys_org_role.update_time IS '更新时间';
-- sys_org_role_permission: 机构角色-权限授权
COMMENT ON TABLE public.sys_org_role_permission IS '机构角色-权限授权';
COMMENT ON COLUMN public.sys_org_role_permission.id IS '主键ID';
COMMENT ON COLUMN public.sys_org_role_permission.org_id IS '所属机构ID';
COMMENT ON COLUMN public.sys_org_role_permission.org_role_id IS '机构角色ID';
COMMENT ON COLUMN public.sys_org_role_permission.permission_id IS '权限ID';
COMMENT ON COLUMN public.sys_org_role_permission.data_rule_ids IS '数据规则ID集合';
COMMENT ON COLUMN public.sys_org_role_permission.operate_date IS '操作时间';
COMMENT ON COLUMN public.sys_org_role_permission.operate_ip IS '操作IP';
COMMENT ON COLUMN public.sys_org_role_permission.create_by IS '创建人';
COMMENT ON COLUMN public.sys_org_role_permission.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_org_role_permission.update_by IS '更新人';
COMMENT ON COLUMN public.sys_org_role_permission.update_time IS '更新时间';
-- sys_org_role_user: 机构角色-用户关联
COMMENT ON TABLE public.sys_org_role_user IS '机构角色-用户关联';
COMMENT ON COLUMN public.sys_org_role_user.id IS '主键ID';
COMMENT ON COLUMN public.sys_org_role_user.user_id IS '用户ID';
COMMENT ON COLUMN public.sys_org_role_user.org_role_id IS '机构角色ID';
COMMENT ON COLUMN public.sys_org_role_user.create_by IS '创建人';
COMMENT ON COLUMN public.sys_org_role_user.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_org_role_user.update_by IS '更新人';
COMMENT ON COLUMN public.sys_org_role_user.update_time IS '更新时间';
-- sys_permission: 菜单/权限（含按钮、页签）
COMMENT ON TABLE public.sys_permission IS '菜单/权限（含按钮、页签）';
COMMENT ON COLUMN public.sys_permission.id IS '主键ID';
COMMENT ON COLUMN public.sys_permission.parent_id IS '父级ID';
COMMENT ON COLUMN public.sys_permission.name IS '名称';
COMMENT ON COLUMN public.sys_permission.perms IS '权限标识';
COMMENT ON COLUMN public.sys_permission.perms_type IS '权限类型';
COMMENT ON COLUMN public.sys_permission.icon IS '图标';
COMMENT ON COLUMN public.sys_permission.component IS '前端组件';
COMMENT ON COLUMN public.sys_permission.component_name IS '组件名称';
COMMENT ON COLUMN public.sys_permission.url IS '路由地址';
COMMENT ON COLUMN public.sys_permission.redirect IS '重定向';
COMMENT ON COLUMN public.sys_permission.sort_no IS '排序';
COMMENT ON COLUMN public.sys_permission.menu_type IS '菜单类型（目录/菜单/按钮/页签）';
COMMENT ON COLUMN public.sys_permission.target_app IS '归属端';
COMMENT ON COLUMN public.sys_permission.is_leaf IS '是否叶子节点';
COMMENT ON COLUMN public.sys_permission.is_route IS '是否路由';
COMMENT ON COLUMN public.sys_permission.keep_alive IS '是否缓存';
COMMENT ON COLUMN public.sys_permission.hidden IS '是否隐藏';
COMMENT ON COLUMN public.sys_permission.hide_tab IS '是否隐藏标签';
COMMENT ON COLUMN public.sys_permission.always_show IS '是否常显';
COMMENT ON COLUMN public.sys_permission.internal_or_external IS '内外部（内链/外链/iframe）';
COMMENT ON COLUMN public.sys_permission.description IS '描述/备注';
COMMENT ON COLUMN public.sys_permission.rule_flag IS '是否数据规则';
COMMENT ON COLUMN public.sys_permission.status IS '状态（1启用 0停用）';
COMMENT ON COLUMN public.sys_permission.del_flag IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN public.sys_permission.create_by IS '创建人';
COMMENT ON COLUMN public.sys_permission.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_permission.update_by IS '更新人';
COMMENT ON COLUMN public.sys_permission.update_time IS '更新时间';
-- sys_permission_data_rule: 权限数据规则
COMMENT ON TABLE public.sys_permission_data_rule IS '权限数据规则';
COMMENT ON COLUMN public.sys_permission_data_rule.id IS '主键ID';
COMMENT ON COLUMN public.sys_permission_data_rule.permission_id IS '权限ID';
COMMENT ON COLUMN public.sys_permission_data_rule.rule_name IS '规则名称';
COMMENT ON COLUMN public.sys_permission_data_rule.rule_column IS '规则字段';
COMMENT ON COLUMN public.sys_permission_data_rule.rule_conditions IS '规则条件';
COMMENT ON COLUMN public.sys_permission_data_rule.rule_value IS '规则值';
COMMENT ON COLUMN public.sys_permission_data_rule.status IS '状态（1启用 0停用）';
COMMENT ON COLUMN public.sys_permission_data_rule.del_flag IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN public.sys_permission_data_rule.create_by IS '创建人';
COMMENT ON COLUMN public.sys_permission_data_rule.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_permission_data_rule.update_by IS '更新人';
COMMENT ON COLUMN public.sys_permission_data_rule.update_time IS '更新时间';
-- sys_quartz_job: 定时任务
COMMENT ON TABLE public.sys_quartz_job IS '定时任务';
COMMENT ON COLUMN public.sys_quartz_job.id IS '主键ID';
COMMENT ON COLUMN public.sys_quartz_job.job_name IS '任务名称';
COMMENT ON COLUMN public.sys_quartz_job.job_group IS '任务组';
COMMENT ON COLUMN public.sys_quartz_job.invoke_target IS '调用目标';
COMMENT ON COLUMN public.sys_quartz_job.cron_expression IS 'Cron表达式';
COMMENT ON COLUMN public.sys_quartz_job.misfire_policy IS '错过执行策略';
COMMENT ON COLUMN public.sys_quartz_job.concurrent IS '是否并发';
COMMENT ON COLUMN public.sys_quartz_job.status IS '状态（1启用 0停用）';
COMMENT ON COLUMN public.sys_quartz_job.parameter IS '参数';
COMMENT ON COLUMN public.sys_quartz_job.description IS '描述/备注';
COMMENT ON COLUMN public.sys_quartz_job.del_flag IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN public.sys_quartz_job.create_by IS '创建人';
COMMENT ON COLUMN public.sys_quartz_job.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_quartz_job.update_by IS '更新人';
COMMENT ON COLUMN public.sys_quartz_job.update_time IS '更新时间';
-- sys_quartz_job_log: 定时任务执行日志
COMMENT ON TABLE public.sys_quartz_job_log IS '定时任务执行日志';
COMMENT ON COLUMN public.sys_quartz_job_log.id IS '主键ID';
COMMENT ON COLUMN public.sys_quartz_job_log.job_id IS '任务ID';
COMMENT ON COLUMN public.sys_quartz_job_log.job_name IS '任务名称';
COMMENT ON COLUMN public.sys_quartz_job_log.job_group IS '任务组';
COMMENT ON COLUMN public.sys_quartz_job_log.invoke_target IS '调用目标';
COMMENT ON COLUMN public.sys_quartz_job_log.job_message IS '执行消息';
COMMENT ON COLUMN public.sys_quartz_job_log.status IS '状态（1启用 0停用）';
COMMENT ON COLUMN public.sys_quartz_job_log.exception_info IS '异常信息';
COMMENT ON COLUMN public.sys_quartz_job_log.start_time IS '开始时间';
COMMENT ON COLUMN public.sys_quartz_job_log.end_time IS '结束时间';
COMMENT ON COLUMN public.sys_quartz_job_log.create_time IS '创建时间';
-- sys_recycle_archive: 回收站超期归档
COMMENT ON TABLE public.sys_recycle_archive IS '回收站超期归档';
COMMENT ON COLUMN public.sys_recycle_archive.id IS '主键ID';
COMMENT ON COLUMN public.sys_recycle_archive.recycle_bin_id IS '回收站记录ID';
COMMENT ON COLUMN public.sys_recycle_archive.table_name IS '原表名';
COMMENT ON COLUMN public.sys_recycle_archive.record_id IS '原记录ID';
COMMENT ON COLUMN public.sys_recycle_archive.record_name IS '记录名称';
COMMENT ON COLUMN public.sys_recycle_archive.org_id IS '所属机构ID';
COMMENT ON COLUMN public.sys_recycle_archive.cascade_group IS '级联组';
COMMENT ON COLUMN public.sys_recycle_archive.deleted_by IS '删除人';
COMMENT ON COLUMN public.sys_recycle_archive.deleted_by_name IS '删除人名称';
COMMENT ON COLUMN public.sys_recycle_archive.deleted_at IS '删除时间';
COMMENT ON COLUMN public.sys_recycle_archive.archived_at IS '归档时间';
COMMENT ON COLUMN public.sys_recycle_archive.snapshot_json IS '数据快照';
COMMENT ON COLUMN public.sys_recycle_archive.extra_json IS '附加数据（JSON）';
COMMENT ON COLUMN public.sys_recycle_archive.restored_at IS '恢复时间';
COMMENT ON COLUMN public.sys_recycle_archive.restored_by IS '恢复人';
-- sys_recycle_bin: 回收站
COMMENT ON TABLE public.sys_recycle_bin IS '回收站';
COMMENT ON COLUMN public.sys_recycle_bin.id IS '主键ID';
COMMENT ON COLUMN public.sys_recycle_bin.table_name IS '原表名';
COMMENT ON COLUMN public.sys_recycle_bin.record_id IS '原记录ID';
COMMENT ON COLUMN public.sys_recycle_bin.record_name IS '记录名称';
COMMENT ON COLUMN public.sys_recycle_bin.org_id IS '所属机构ID';
COMMENT ON COLUMN public.sys_recycle_bin.cascade_group IS '级联组';
COMMENT ON COLUMN public.sys_recycle_bin.deleted_by IS '删除人';
COMMENT ON COLUMN public.sys_recycle_bin.deleted_by_name IS '删除人名称';
COMMENT ON COLUMN public.sys_recycle_bin.deleted_at IS '删除时间';
COMMENT ON COLUMN public.sys_recycle_bin.expire_at IS '过期时间';
COMMENT ON COLUMN public.sys_recycle_bin.status IS '状态（1启用 0停用）';
COMMENT ON COLUMN public.sys_recycle_bin.snapshot_json IS '数据快照';
COMMENT ON COLUMN public.sys_recycle_bin.extra_json IS '附加数据（JSON）';
COMMENT ON COLUMN public.sys_recycle_bin.create_time IS '创建时间';
-- sys_role: 角色
COMMENT ON TABLE public.sys_role IS '角色';
COMMENT ON COLUMN public.sys_role.id IS '主键ID';
COMMENT ON COLUMN public.sys_role.role_name IS '角色名称';
COMMENT ON COLUMN public.sys_role.role_code IS '角色编码';
COMMENT ON COLUMN public.sys_role.description IS '描述/备注';
COMMENT ON COLUMN public.sys_role.org_id IS '所属机构ID';
COMMENT ON COLUMN public.sys_role.scope_type IS '作用范围';
COMMENT ON COLUMN public.sys_role.del_flag IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN public.sys_role.create_by IS '创建人';
COMMENT ON COLUMN public.sys_role.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_role.update_by IS '更新人';
COMMENT ON COLUMN public.sys_role.update_time IS '更新时间';
-- sys_role_permission: 角色-权限授权
COMMENT ON TABLE public.sys_role_permission IS '角色-权限授权';
COMMENT ON COLUMN public.sys_role_permission.id IS '主键ID';
COMMENT ON COLUMN public.sys_role_permission.role_id IS '角色ID';
COMMENT ON COLUMN public.sys_role_permission.permission_id IS '权限ID';
COMMENT ON COLUMN public.sys_role_permission.data_rule_ids IS '数据规则ID集合';
COMMENT ON COLUMN public.sys_role_permission.target_app IS '归属端';
COMMENT ON COLUMN public.sys_role_permission.operate_date IS '操作时间';
COMMENT ON COLUMN public.sys_role_permission.operate_ip IS '操作IP';
COMMENT ON COLUMN public.sys_role_permission.create_by IS '创建人';
COMMENT ON COLUMN public.sys_role_permission.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_role_permission.update_by IS '更新人';
COMMENT ON COLUMN public.sys_role_permission.update_time IS '更新时间';
-- sys_user: 用户
COMMENT ON TABLE public.sys_user IS '用户';
COMMENT ON COLUMN public.sys_user.id IS '主键ID';
COMMENT ON COLUMN public.sys_user.username IS '登录账号';
COMMENT ON COLUMN public.sys_user.realname IS '真实姓名';
COMMENT ON COLUMN public.sys_user.password IS '密码';
COMMENT ON COLUMN public.sys_user.salt IS '加密盐';
COMMENT ON COLUMN public.sys_user.avatar IS '头像';
COMMENT ON COLUMN public.sys_user.birthday IS '生日';
COMMENT ON COLUMN public.sys_user.sex IS '性别';
COMMENT ON COLUMN public.sys_user.email IS '邮箱';
COMMENT ON COLUMN public.sys_user.phone IS '手机号';
COMMENT ON COLUMN public.sys_user.org_id IS '所属机构ID';
COMMENT ON COLUMN public.sys_user.status IS '状态（1启用 0停用）';
COMMENT ON COLUMN public.sys_user.del_flag IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN public.sys_user.user_type IS '用户类型';
COMMENT ON COLUMN public.sys_user.work_no IS '工号';
COMMENT ON COLUMN public.sys_user.post IS '岗位';
COMMENT ON COLUMN public.sys_user.user_identity IS '用户身份';
COMMENT ON COLUMN public.sys_user.fail_times IS '登录失败次数';
COMMENT ON COLUMN public.sys_user.create_by IS '创建人';
COMMENT ON COLUMN public.sys_user.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_user.update_by IS '更新人';
COMMENT ON COLUMN public.sys_user.update_time IS '更新时间';
-- sys_user_org: 用户-机构关联
COMMENT ON TABLE public.sys_user_org IS '用户-机构关联';
COMMENT ON COLUMN public.sys_user_org.id IS '主键ID';
COMMENT ON COLUMN public.sys_user_org.user_id IS '用户ID';
COMMENT ON COLUMN public.sys_user_org.org_id IS '所属机构ID';
COMMENT ON COLUMN public.sys_user_org.active IS '是否启用';
COMMENT ON COLUMN public.sys_user_org.create_by IS '创建人';
COMMENT ON COLUMN public.sys_user_org.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_user_org.update_by IS '更新人';
COMMENT ON COLUMN public.sys_user_org.update_time IS '更新时间';
-- sys_user_role: 用户-角色关联
COMMENT ON TABLE public.sys_user_role IS '用户-角色关联';
COMMENT ON COLUMN public.sys_user_role.id IS '主键ID';
COMMENT ON COLUMN public.sys_user_role.user_id IS '用户ID';
COMMENT ON COLUMN public.sys_user_role.role_id IS '角色ID';
COMMENT ON COLUMN public.sys_user_role.create_by IS '创建人';
COMMENT ON COLUMN public.sys_user_role.create_time IS '创建时间';
COMMENT ON COLUMN public.sys_user_role.update_by IS '更新人';
COMMENT ON COLUMN public.sys_user_role.update_time IS '更新时间';
COMMENT ON COLUMN public.sys_user_role.org_id IS '所属机构ID';
COMMENT ON COLUMN public.sys_user_role.folder_id IS '文件夹ID';

-- ========== 患者管理逻辑菜单配置（三个 Tab，按 patient_type 固定过滤） ==========
INSERT INTO sys_logic_menu (id, menu_id, code, table_schema, table_name, pk_column, status, del_flag, create_by, create_time, update_by, update_time, buttons, fixed_filter) VALUES ('67628d7b4eed509f24a65a7bcb156633', 'w02patabin0000000000000000000000', 'patientInpatient', 'biz', 'biz_patients', 'id', 1, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', NULL, '{"patient_type":"inpatient"}') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu (id, menu_id, code, table_schema, table_name, pk_column, status, del_flag, create_by, create_time, update_by, update_time, buttons, fixed_filter) VALUES ('8fcb5e0862b44f796632b8ff674dbc24', 'w02patabot0000000000000000000000', 'patientOutpatient', 'biz', 'biz_patients', 'id', 1, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', NULL, '{"patient_type":"outpatient"}') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu (id, menu_id, code, table_schema, table_name, pk_column, status, del_flag, create_by, create_time, update_by, update_time, buttons, fixed_filter) VALUES ('cff332d2a93681aaf2af4fb2260396ae', 'w02patabcl0000000000000000000000', 'patientClinic', 'biz', 'biz_patients', 'id', 1, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', NULL, '{"patient_type":"clinic"}') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('937eb9355c87d79268c4160fd8150440', '67628d7b4eed509f24a65a7bcb156633', 'id', 'id', 120, 'left', 'number', NULL, NULL, 'f', '1.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'number', '', 64, NULL, NULL, 'snowflake', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('21dde731a68c7db0542512cfd39eb726', '67628d7b4eed509f24a65a7bcb156633', 'name', '姓名', 110, 'left', 'text', NULL, NULL, 't', '2.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'input', '', 50, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('62db11787d281971ede9d6af5538bc25', '67628d7b4eed509f24a65a7bcb156633', 'gender', '性别', 80, 'center', 'text', NULL, NULL, 't', '3.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'select', '', 10, '[{"label":"男","value":"男"},{"label":"女","value":"女"}]', NULL, 'custom', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'tag', '{"mapping":[{"value":"男","text":"男","color":"blue"},{"value":"女","text":"女","color":"pink"}]}') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('9ff77efc392dafa02c575a43c06e76da', '67628d7b4eed509f24a65a7bcb156633', 'age', '年龄', 70, 'center', 'number', NULL, NULL, 't', '4.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'number', 'digits', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('851a971f4d172491c262abcc64b26b2a', '67628d7b4eed509f24a65a7bcb156633', 'medical_no', '病历号', 150, 'left', 'text', NULL, NULL, 't', '5.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 64, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('6ac52435503be424bbfb7884433a27ac', '67628d7b4eed509f24a65a7bcb156633', 'dept', '科室', 120, 'left', 'text', NULL, NULL, 't', '6.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 100, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('e1e7afc5dd2d6ca5a5bcc0ff40020b81', '67628d7b4eed509f24a65a7bcb156633', 'bed', '床位', 90, 'center', 'text', NULL, NULL, 't', '7.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('82469e4f294fe9d9e3ad3124152c40dd', '67628d7b4eed509f24a65a7bcb156633', 'status', '状态', 100, 'center', 'text', NULL, NULL, 't', '8.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'select', '', 50, '[{"label":"住院中","value":"住院中"},{"label":"待手术","value":"待手术"},{"label":"已出院","value":"已出院"},{"label":"已接诊","value":"已接诊"},{"label":"待接诊","value":"待接诊"}]', NULL, 'custom', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'tag', '{"mapping":[{"value":"住院中","text":"住院中","color":"blue"},{"value":"待手术","text":"待手术","color":"orange"},{"value":"待接诊","text":"待接诊","color":"orange"},{"value":"已出院","text":"已出院","color":"green"},{"value":"已接诊","text":"已接诊","color":"green"}]}') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('bdf0c08ff1252afc6c7eb533a7894cc3', '67628d7b4eed509f24a65a7bcb156633', 'admit_date', '入院日期', 120, 'center', 'date', NULL, NULL, 't', '9.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'date', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('5c2030ab18e92b40bc0832963368d23b', '67628d7b4eed509f24a65a7bcb156633', 'remark', '备注', 200, 'left', 'text', NULL, NULL, 'f', '10.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'textarea', '', 500, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('09e63b813b1eda5baf9b2a21c9db311f', '67628d7b4eed509f24a65a7bcb156633', 'create_by', '创建人', 120, 'left', 'text', NULL, NULL, 'f', '11.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('ee43114d73c2130df98eeb100f599e1d', '67628d7b4eed509f24a65a7bcb156633', 'create_time', '创建时间', 120, 'left', 'text', NULL, NULL, 'f', '12.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('9e74037f030735079a873eaf8664f693', '67628d7b4eed509f24a65a7bcb156633', 'update_by', '更新人', 120, 'left', 'text', NULL, NULL, 'f', '13.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('76b3470c5d47484d58b3f388e19919d1', '67628d7b4eed509f24a65a7bcb156633', 'update_time', '更新时间', 120, 'left', 'text', NULL, NULL, 'f', '14.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('04c0c409b86cfae767e0257dd1d54a11', '8fcb5e0862b44f796632b8ff674dbc24', 'id', 'id', 120, 'left', 'number', NULL, NULL, 'f', '1.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'number', '', 64, NULL, NULL, 'snowflake', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('662996961cd7c7df73c25e61d12f00bc', '8fcb5e0862b44f796632b8ff674dbc24', 'name', '姓名', 110, 'left', 'text', NULL, NULL, 't', '2.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'input', '', 50, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('d1b261bc2c1ad3c1c5beae5eda1b5277', '8fcb5e0862b44f796632b8ff674dbc24', 'gender', '性别', 80, 'center', 'text', NULL, NULL, 't', '3.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'select', '', 10, '[{"label":"男","value":"男"},{"label":"女","value":"女"}]', NULL, 'custom', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'tag', '{"mapping":[{"value":"男","text":"男","color":"blue"},{"value":"女","text":"女","color":"pink"}]}') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('7bb4ce58e74ab063af69b562aa8be2e3', '8fcb5e0862b44f796632b8ff674dbc24', 'age', '年龄', 70, 'center', 'number', NULL, NULL, 't', '4.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'number', 'digits', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('7a55b616c961fd58599eb105d567bc26', '8fcb5e0862b44f796632b8ff674dbc24', 'medical_no', '病历号', 150, 'left', 'text', NULL, NULL, 't', '5.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 64, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('344a1f8078ce2c7037a240bb233559ac', '8fcb5e0862b44f796632b8ff674dbc24', 'dept', '科室', 120, 'left', 'text', NULL, NULL, 't', '6.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 100, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('42fb585a637c7fd4996a14662446a0b9', '8fcb5e0862b44f796632b8ff674dbc24', 'bed', '床位', 90, 'center', 'text', NULL, NULL, 't', '7.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('9ea20026a7584d2dae6f24ff9553fb2b', '8fcb5e0862b44f796632b8ff674dbc24', 'status', '状态', 100, 'center', 'text', NULL, NULL, 't', '8.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'select', '', 50, '[{"label":"住院中","value":"住院中"},{"label":"待手术","value":"待手术"},{"label":"已出院","value":"已出院"},{"label":"已接诊","value":"已接诊"},{"label":"待接诊","value":"待接诊"}]', NULL, 'custom', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'tag', '{"mapping":[{"value":"住院中","text":"住院中","color":"blue"},{"value":"待手术","text":"待手术","color":"orange"},{"value":"待接诊","text":"待接诊","color":"orange"},{"value":"已出院","text":"已出院","color":"green"},{"value":"已接诊","text":"已接诊","color":"green"}]}') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('4f13d07a4e16f2cd9fd952980d5a67fe', '8fcb5e0862b44f796632b8ff674dbc24', 'admit_date', '入院日期', 120, 'center', 'date', NULL, NULL, 't', '9.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'date', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('f45feaf1e1e23a841456e0b1cd0eb879', '8fcb5e0862b44f796632b8ff674dbc24', 'remark', '备注', 200, 'left', 'text', NULL, NULL, 'f', '10.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'textarea', '', 500, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('502977ad4d0cf93af1a832781bf043a9', '8fcb5e0862b44f796632b8ff674dbc24', 'create_by', '创建人', 120, 'left', 'text', NULL, NULL, 'f', '11.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('1dc0b07dd73e152c5430e74620822a17', '8fcb5e0862b44f796632b8ff674dbc24', 'create_time', '创建时间', 120, 'left', 'text', NULL, NULL, 'f', '12.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('1fb2ae8189e4e5075592726e5fbc275c', '8fcb5e0862b44f796632b8ff674dbc24', 'update_by', '更新人', 120, 'left', 'text', NULL, NULL, 'f', '13.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('f81806bd699f75bec964b3f23e97d1b5', '8fcb5e0862b44f796632b8ff674dbc24', 'update_time', '更新时间', 120, 'left', 'text', NULL, NULL, 'f', '14.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('e9406354169775e777b3716221511a95', 'cff332d2a93681aaf2af4fb2260396ae', 'id', 'id', 120, 'left', 'number', NULL, NULL, 'f', '1.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'number', '', 64, NULL, NULL, 'snowflake', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('11914b7009a21366cf44b72c2b4571a4', 'cff332d2a93681aaf2af4fb2260396ae', 'name', '姓名', 110, 'left', 'text', NULL, NULL, 't', '2.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'input', '', 50, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('a9305975a499f8812bd93abbc6330577', 'cff332d2a93681aaf2af4fb2260396ae', 'gender', '性别', 80, 'center', 'text', NULL, NULL, 't', '3.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'select', '', 10, '[{"label":"男","value":"男"},{"label":"女","value":"女"}]', NULL, 'custom', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'tag', '{"mapping":[{"value":"男","text":"男","color":"blue"},{"value":"女","text":"女","color":"pink"}]}') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('d712b6b0e005b88332ea550a3c935b9c', 'cff332d2a93681aaf2af4fb2260396ae', 'age', '年龄', 70, 'center', 'number', NULL, NULL, 't', '4.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'number', 'digits', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('0764d2eb853696ffe86528ac1692ebaa', 'cff332d2a93681aaf2af4fb2260396ae', 'medical_no', '病历号', 150, 'left', 'text', NULL, NULL, 't', '5.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 64, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('4b8cb0f8b8ee5d848bb3c97b7651d43c', 'cff332d2a93681aaf2af4fb2260396ae', 'dept', '科室', 120, 'left', 'text', NULL, NULL, 't', '6.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 100, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('89a654bdc7bbda0758da2980de67ddc6', 'cff332d2a93681aaf2af4fb2260396ae', 'bed', '床位', 90, 'center', 'text', NULL, NULL, 't', '7.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('89a235b50212675e9cd0a5455644dfb3', 'cff332d2a93681aaf2af4fb2260396ae', 'status', '状态', 100, 'center', 'text', NULL, NULL, 't', '8.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'select', '', 50, '[{"label":"住院中","value":"住院中"},{"label":"待手术","value":"待手术"},{"label":"已出院","value":"已出院"},{"label":"已接诊","value":"已接诊"},{"label":"待接诊","value":"待接诊"}]', NULL, 'custom', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'tag', '{"mapping":[{"value":"住院中","text":"住院中","color":"blue"},{"value":"待手术","text":"待手术","color":"orange"},{"value":"待接诊","text":"待接诊","color":"orange"},{"value":"已出院","text":"已出院","color":"green"},{"value":"已接诊","text":"已接诊","color":"green"}]}') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('f796a0853a5bd945cc262ce7d658dc8e', 'cff332d2a93681aaf2af4fb2260396ae', 'admit_date', '入院日期', 120, 'center', 'date', NULL, NULL, 't', '9.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'date', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('de2f9d42df2553b52592d751a697c844', 'cff332d2a93681aaf2af4fb2260396ae', 'remark', '备注', 200, 'left', 'text', NULL, NULL, 'f', '10.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'textarea', '', 500, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('b98367f2967800db33559e4b17174f1d', 'cff332d2a93681aaf2af4fb2260396ae', 'create_by', '创建人', 120, 'left', 'text', NULL, NULL, 'f', '11.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('c2da0d0b8666246580ec7610b79ef26e', 'cff332d2a93681aaf2af4fb2260396ae', 'create_time', '创建时间', 120, 'left', 'text', NULL, NULL, 'f', '12.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('1d694827cca2685d9405d7b6f74ac7e8', 'cff332d2a93681aaf2af4fb2260396ae', 'update_by', '更新人', 120, 'left', 'text', NULL, NULL, 'f', '13.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_column (id, menu_id, column_name, label, width, align, render_type, dict_code, relation_id, visible, sort_no, del_flag, create_by, create_time, update_by, update_time, editable, required, form_widget, validate_rule, form_max_length, custom_options, default_value, value_generate, ref_schema, ref_table, ref_key, ref_display, virtual, ref_column, header_align, display_style, style_config) VALUES ('03b3f7926f7820b6107a234adab98767', 'cff332d2a93681aaf2af4fb2260396ae', 'update_time', '更新时间', 120, 'left', 'text', NULL, NULL, 'f', '14.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_query (id, menu_id, column_name, label, widget, match_type, dict_code, sort_no, del_flag, create_by, create_time, update_by, update_time) VALUES ('547ac12ffcb3c97920585dd67c8ab445', '67628d7b4eed509f24a65a7bcb156633', 'name', '姓名', 'input', 'like', NULL, '0.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_query (id, menu_id, column_name, label, widget, match_type, dict_code, sort_no, del_flag, create_by, create_time, update_by, update_time) VALUES ('26e81864151f3a932500c49d3fe00dfd', '67628d7b4eed509f24a65a7bcb156633', 'medical_no', '病历号', 'input', 'like', NULL, '1.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_query (id, menu_id, column_name, label, widget, match_type, dict_code, sort_no, del_flag, create_by, create_time, update_by, update_time) VALUES ('50e6ccd638f63c5a5eb8034961eafc9e', '67628d7b4eed509f24a65a7bcb156633', 'dept', '科室', 'input', 'like', NULL, '2.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_query (id, menu_id, column_name, label, widget, match_type, dict_code, sort_no, del_flag, create_by, create_time, update_by, update_time) VALUES ('38bdc96958ba41b44eada769d611c639', '8fcb5e0862b44f796632b8ff674dbc24', 'name', '姓名', 'input', 'like', NULL, '0.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_query (id, menu_id, column_name, label, widget, match_type, dict_code, sort_no, del_flag, create_by, create_time, update_by, update_time) VALUES ('02dc1f209cc8da34ca634a5eeece7e62', '8fcb5e0862b44f796632b8ff674dbc24', 'medical_no', '病历号', 'input', 'like', NULL, '1.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_query (id, menu_id, column_name, label, widget, match_type, dict_code, sort_no, del_flag, create_by, create_time, update_by, update_time) VALUES ('c82cc7781e4fb7ea69aae2304f799952', '8fcb5e0862b44f796632b8ff674dbc24', 'dept', '科室', 'input', 'like', NULL, '2.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_query (id, menu_id, column_name, label, widget, match_type, dict_code, sort_no, del_flag, create_by, create_time, update_by, update_time) VALUES ('c16e81c9df0bd7a25afd96070f93f1d4', 'cff332d2a93681aaf2af4fb2260396ae', 'name', '姓名', 'input', 'like', NULL, '0.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_query (id, menu_id, column_name, label, widget, match_type, dict_code, sort_no, del_flag, create_by, create_time, update_by, update_time) VALUES ('e36c5cf23b16959934d7a5f08e47fcd3', 'cff332d2a93681aaf2af4fb2260396ae', 'medical_no', '病历号', 'input', 'like', NULL, '1.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08') ON CONFLICT (id) DO NOTHING;
INSERT INTO sys_logic_menu_query (id, menu_id, column_name, label, widget, match_type, dict_code, sort_no, del_flag, create_by, create_time, update_by, update_time) VALUES ('b948a151ca44f8f287e6eb18645c6a1e', 'cff332d2a93681aaf2af4fb2260396ae', 'dept', '科室', 'input', 'like', NULL, '2.00', 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08') ON CONFLICT (id) DO NOTHING;

COMMIT;
