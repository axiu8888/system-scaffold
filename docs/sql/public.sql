/*
 Navicat Premium Data Transfer

 Source Server         : 127.0.0.1
 Source Server Type    : PostgreSQL
 Source Server Version : 170011 (170011)
 Source Host           : 127.0.0.1:5432
 Source Catalog        : scaffold
 Source Schema         : public

 Target Server Type    : PostgreSQL
 Target Server Version : 170011 (170011)
 File Encoding         : 65001

 Date: 20/12/2026 12:24:31
*/


-- ----------------------------
-- Table structure for hs_download_key
-- ----------------------------
DROP TABLE IF EXISTS "public"."hs_download_key";
CREATE TABLE "public"."hs_download_key" (
  "download_key" varchar(128) COLLATE "pg_catalog"."default" NOT NULL,
  "file_id" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "created_at" timestamptz(6) NOT NULL DEFAULT now(),
  "expire_at" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."hs_download_key"."download_key" IS '下载密钥';
COMMENT ON COLUMN "public"."hs_download_key"."file_id" IS '文件ID';
COMMENT ON COLUMN "public"."hs_download_key"."created_at" IS '创建时间';
COMMENT ON COLUMN "public"."hs_download_key"."expire_at" IS '过期时间';
COMMENT ON TABLE "public"."hs_download_key" IS '文件下载链接';

-- ----------------------------
-- Records of hs_download_key
-- ----------------------------

-- ----------------------------
-- Table structure for hs_file
-- ----------------------------
DROP TABLE IF EXISTS "public"."hs_file";
CREATE TABLE "public"."hs_file" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "org_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "folder_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "size" int8 NOT NULL DEFAULT 0,
  "storage_key" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."hs_file"."id" IS '主键ID';
COMMENT ON COLUMN "public"."hs_file"."org_id" IS '所属机构ID';
COMMENT ON COLUMN "public"."hs_file"."folder_id" IS '所属文件夹ID';
COMMENT ON COLUMN "public"."hs_file"."name" IS '文件名';
COMMENT ON COLUMN "public"."hs_file"."size" IS '文件大小（字节）';
COMMENT ON COLUMN "public"."hs_file"."storage_key" IS '存储键/路径';
COMMENT ON COLUMN "public"."hs_file"."del_flag" IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN "public"."hs_file"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."hs_file"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."hs_file"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."hs_file"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."hs_file" IS '文件（网盘文件主表）';

-- ----------------------------
-- Records of hs_file
-- ----------------------------
INSERT INTO "public"."hs_file" VALUES ('e2d5799b1cc54d4c982b5816e0b792f3', 'o01platform00000000000000000001', '51818e8ccbed49c5b37634cf89994938', '易经六十四卦解读.epub', 1261554, 'ef544184d181494b85cd44e0b798d3a3', 0, 'admin', '2026-12-09 22:01:59.426603+08', 'admin', '2026-12-09 22:01:59.426603+08');

-- ----------------------------
-- Table structure for hs_file_chain
-- ----------------------------
DROP TABLE IF EXISTS "public"."hs_file_chain";
CREATE TABLE "public"."hs_file_chain" (
  "chain_key" varchar(128) COLLATE "pg_catalog"."default" NOT NULL,
  "file_id" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "created_at" timestamptz(6) NOT NULL DEFAULT now(),
  "expire_at" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."hs_file_chain"."chain_key" IS '分享链密钥';
COMMENT ON COLUMN "public"."hs_file_chain"."file_id" IS '文件ID';
COMMENT ON COLUMN "public"."hs_file_chain"."created_at" IS '创建时间';
COMMENT ON COLUMN "public"."hs_file_chain"."expire_at" IS '过期时间';
COMMENT ON TABLE "public"."hs_file_chain" IS '文件分享链';

-- ----------------------------
-- Records of hs_file_chain
-- ----------------------------
INSERT INTO "public"."hs_file_chain" VALUES ('7dfae03414d847808210d3189438e5a0', '12a11d3a8c704d03a87914f7fae28d63', '2026-12-10 21:55:36.049564+08', '2027-01-09 21:55:36.050564+08');

-- ----------------------------
-- Table structure for hs_file_node
-- ----------------------------
DROP TABLE IF EXISTS "public"."hs_file_node";
CREATE TABLE "public"."hs_file_node" (
  "file_id" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "file_name" varchar(512) COLLATE "pg_catalog"."default" NOT NULL,
  "file_size" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "file_parent_folder" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "file_creation_date" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "file_creator" varchar(128) COLLATE "pg_catalog"."default" NOT NULL,
  "file_path" varchar(512) COLLATE "pg_catalog"."default" NOT NULL,
  "org_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL
)
;
COMMENT ON COLUMN "public"."hs_file_node"."file_id" IS '文件ID';
COMMENT ON COLUMN "public"."hs_file_node"."file_name" IS '文件名';
COMMENT ON COLUMN "public"."hs_file_node"."file_size" IS '文件大小';
COMMENT ON COLUMN "public"."hs_file_node"."file_parent_folder" IS '父文件夹';
COMMENT ON COLUMN "public"."hs_file_node"."file_creation_date" IS '创建日期';
COMMENT ON COLUMN "public"."hs_file_node"."file_creator" IS '创建人';
COMMENT ON COLUMN "public"."hs_file_node"."file_path" IS '文件路径';
COMMENT ON COLUMN "public"."hs_file_node"."org_id" IS '所属机构ID';
COMMENT ON TABLE "public"."hs_file_node" IS '文件节点';

-- ----------------------------
-- Records of hs_file_node
-- ----------------------------
INSERT INTO "public"."hs_file_node" VALUES ('d6325496e12b414b929d9f1ef8226da4', 'tubiao-devices.png', '7689', '25faeef6a8ec427d9b5362d2cfce9a81', '2026-12-18 21:48:48', 'admin', 'cfcea4900ae94b0b9c93a90d66c3b8e5', 'o01platform00000000000000000001');

-- ----------------------------
-- Table structure for hs_file_property
-- ----------------------------
DROP TABLE IF EXISTS "public"."hs_file_property";
CREATE TABLE "public"."hs_file_property" (
  "propertie_key" varchar(128) COLLATE "pg_catalog"."default" NOT NULL,
  "propertie_value" text COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."hs_file_property"."propertie_key" IS '属性键';
COMMENT ON COLUMN "public"."hs_file_property"."propertie_value" IS '属性值';
COMMENT ON TABLE "public"."hs_file_property" IS '文件属性';

-- ----------------------------
-- Records of hs_file_property
-- ----------------------------

-- ----------------------------
-- Table structure for hs_folder
-- ----------------------------
DROP TABLE IF EXISTS "public"."hs_folder";
CREATE TABLE "public"."hs_folder" (
  "folder_id" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "folder_name" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "folder_creation_date" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "folder_creator" varchar(128) COLLATE "pg_catalog"."default" NOT NULL,
  "folder_parent" varchar(64) COLLATE "pg_catalog"."default",
  "folder_constraint" int4 NOT NULL DEFAULT 0,
  "org_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL
)
;
COMMENT ON COLUMN "public"."hs_folder"."folder_id" IS '文件夹ID';
COMMENT ON COLUMN "public"."hs_folder"."folder_name" IS '文件夹名';
COMMENT ON COLUMN "public"."hs_folder"."folder_creation_date" IS '创建日期';
COMMENT ON COLUMN "public"."hs_folder"."folder_creator" IS '创建人';
COMMENT ON COLUMN "public"."hs_folder"."folder_parent" IS '父文件夹';
COMMENT ON COLUMN "public"."hs_folder"."folder_constraint" IS '约束';
COMMENT ON COLUMN "public"."hs_folder"."org_id" IS '所属机构ID';
COMMENT ON TABLE "public"."hs_folder" IS '文件夹';

-- ----------------------------
-- Records of hs_folder
-- ----------------------------
INSERT INTO "public"."hs_folder" VALUES ('0f82d65c660542d99d52de55ef9c9908', '根目录', '2026-12-09 22:32:00', 'admin', NULL, 0, 'o01platform00000000000000000001');
INSERT INTO "public"."hs_folder" VALUES ('25faeef6a8ec427d9b5362d2cfce9a81', '系统图标', '2026-12-18 17:18:43', 'system', '0f82d65c660542d99d52de55ef9c9908', 0, 'o01platform00000000000000000001');

-- ----------------------------
-- Table structure for hs_patient
-- ----------------------------
DROP TABLE IF EXISTS "public"."hs_patient";
CREATE TABLE "public"."hs_patient" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "patient_type" varchar(20) COLLATE "pg_catalog"."default" NOT NULL,
  "name" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "gender" varchar(10) COLLATE "pg_catalog"."default",
  "age" int2,
  "medical_no" varchar(64) COLLATE "pg_catalog"."default",
  "dept" varchar(100) COLLATE "pg_catalog"."default",
  "bed" varchar(32) COLLATE "pg_catalog"."default",
  "status" varchar(50) COLLATE "pg_catalog"."default",
  "admit_date" date,
  "remark" varchar(500) COLLATE "pg_catalog"."default",
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."hs_patient"."id" IS '主键ID';
COMMENT ON COLUMN "public"."hs_patient"."patient_type" IS '患者类型';
COMMENT ON COLUMN "public"."hs_patient"."name" IS '姓名';
COMMENT ON COLUMN "public"."hs_patient"."gender" IS '性别';
COMMENT ON COLUMN "public"."hs_patient"."age" IS '年龄';
COMMENT ON COLUMN "public"."hs_patient"."medical_no" IS '就诊号/病历号';
COMMENT ON COLUMN "public"."hs_patient"."dept" IS '科室';
COMMENT ON COLUMN "public"."hs_patient"."bed" IS '床位';
COMMENT ON COLUMN "public"."hs_patient"."status" IS '状态（1启用 0停用）';
COMMENT ON COLUMN "public"."hs_patient"."admit_date" IS '入院日期';
COMMENT ON COLUMN "public"."hs_patient"."remark" IS '备注';
COMMENT ON COLUMN "public"."hs_patient"."del_flag" IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN "public"."hs_patient"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."hs_patient"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."hs_patient"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."hs_patient"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."hs_patient" IS '患者信息';

-- ----------------------------
-- Records of hs_patient
-- ----------------------------
INSERT INTO "public"."hs_patient" VALUES ('p01zy2026110010000000000000001', 'inpatient', '张建国', '男', 68, 'ZY202611001', '呼吸内科', '301-1', '住院中', '2026-11-20', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."hs_patient" VALUES ('p02zy2026110020000000000000001', 'inpatient', '李秀兰', '女', 72, 'ZY202611002', '心内科', '305-2', '住院中', '2026-11-18', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."hs_patient" VALUES ('p03zy2026110030000000000000001', 'inpatient', '王志强', '男', 55, 'ZY202611003', '骨科', '402-3', '待手术', '2026-11-22', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."hs_patient" VALUES ('p04zy2026110040000000000000001', 'inpatient', '陈静', '女', 43, 'ZY202611004', '神经内科', '208-1', '住院中', '2026-11-15', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."hs_patient" VALUES ('p05zy2026100880000000000000001', 'outpatient', '刘芳', '女', 61, 'ZY202610088', '呼吸内科', '-', '已出院', '2026-10-28', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."hs_patient" VALUES ('p06zy2026100920000000000000001', 'outpatient', '赵明', '男', 49, 'ZY202610092', '普外科', '-', '已出院', '2026-10-30', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."hs_patient" VALUES ('p07zy2026110100000000000000001', 'outpatient', '孙丽', '女', 36, 'ZY202611010', '康复科', '-', '已出院', '2026-11-02', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."hs_patient" VALUES ('p08mz2026112010000000000000001', 'clinic', '周杰', '男', 29, 'MZ202611201', '门诊内科', '-', '已接诊', '2026-11-25', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."hs_patient" VALUES ('p09mz2026112050000000000000001', 'clinic', '吴婷', '女', 34, 'MZ202611205', '门诊外科', '-', '待接诊', '2026-11-26', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);

-- ----------------------------
-- Table structure for sys_audit_log
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_audit_log";
CREATE TABLE "public"."sys_audit_log" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "log_type" varchar(16) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'oper'::character varying,
  "title" varchar(100) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "business_type" varchar(20) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'OTHER'::character varying,
  "method" varchar(200) COLLATE "pg_catalog"."default",
  "request_method" varchar(10) COLLATE "pg_catalog"."default",
  "request_url" varchar(500) COLLATE "pg_catalog"."default",
  "request_param" text COLLATE "pg_catalog"."default",
  "response_body" text COLLATE "pg_catalog"."default",
  "status" int2 NOT NULL DEFAULT 0,
  "error_msg" text COLLATE "pg_catalog"."default",
  "cost_time" int8,
  "user_id" varchar(32) COLLATE "pg_catalog"."default",
  "username" varchar(64) COLLATE "pg_catalog"."default",
  "real_name" varchar(64) COLLATE "pg_catalog"."default",
  "org_id" varchar(32) COLLATE "pg_catalog"."default",
  "ip" varchar(64) COLLATE "pg_catalog"."default",
  "location" varchar(100) COLLATE "pg_catalog"."default",
  "browser" varchar(64) COLLATE "pg_catalog"."default",
  "os" varchar(64) COLLATE "pg_catalog"."default",
  "user_agent" varchar(500) COLLATE "pg_catalog"."default",
  "msg" varchar(500) COLLATE "pg_catalog"."default",
  "trace_id" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now()
)
;
COMMENT ON COLUMN "public"."sys_audit_log"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_audit_log"."log_type" IS '日志类型（oper操作/login登录）';
COMMENT ON COLUMN "public"."sys_audit_log"."title" IS '操作标题';
COMMENT ON COLUMN "public"."sys_audit_log"."business_type" IS '业务类型';
COMMENT ON COLUMN "public"."sys_audit_log"."method" IS '方法名';
COMMENT ON COLUMN "public"."sys_audit_log"."request_method" IS '请求方式';
COMMENT ON COLUMN "public"."sys_audit_log"."request_url" IS '请求地址';
COMMENT ON COLUMN "public"."sys_audit_log"."request_param" IS '请求参数';
COMMENT ON COLUMN "public"."sys_audit_log"."response_body" IS '响应内容';
COMMENT ON COLUMN "public"."sys_audit_log"."status" IS '状态（1启用 0停用）';
COMMENT ON COLUMN "public"."sys_audit_log"."error_msg" IS '错误信息';
COMMENT ON COLUMN "public"."sys_audit_log"."cost_time" IS '耗时（毫秒）';
COMMENT ON COLUMN "public"."sys_audit_log"."user_id" IS '用户ID';
COMMENT ON COLUMN "public"."sys_audit_log"."username" IS '账号';
COMMENT ON COLUMN "public"."sys_audit_log"."real_name" IS '真实姓名';
COMMENT ON COLUMN "public"."sys_audit_log"."org_id" IS '所属机构ID';
COMMENT ON COLUMN "public"."sys_audit_log"."ip" IS 'IP地址';
COMMENT ON COLUMN "public"."sys_audit_log"."location" IS '地理位置';
COMMENT ON COLUMN "public"."sys_audit_log"."browser" IS '浏览器';
COMMENT ON COLUMN "public"."sys_audit_log"."os" IS '操作系统';
COMMENT ON COLUMN "public"."sys_audit_log"."user_agent" IS 'User-Agent';
COMMENT ON COLUMN "public"."sys_audit_log"."msg" IS '消息';
COMMENT ON COLUMN "public"."sys_audit_log"."trace_id" IS '链路追踪ID';
COMMENT ON COLUMN "public"."sys_audit_log"."create_time" IS '创建时间';
COMMENT ON TABLE "public"."sys_audit_log" IS '审计日志（操作/登录）';

-- ----------------------------
-- Records of sys_audit_log
-- ----------------------------
INSERT INTO "public"."sys_audit_log" VALUES ('678c8fbd8022d692ed2d77dfa69903e0', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, '4b416db59873444c8c82eb5853539ce5', 'xtys', '系统演示', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', '登录成功', '5c5da8ea721c4687', '2026-12-19 17:23:14.121313+08');
INSERT INTO "public"."sys_audit_log" VALUES ('6a0aaa9df4d8999a850d6c51ef4e594b', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 8, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '286aa889bc904582', '2026-12-19 17:23:16.092727+08');
INSERT INTO "public"."sys_audit_log" VALUES ('281c19ecf6978f42118314dd0584e949', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'cd90190af7334bc0', '2026-12-19 17:23:33.153719+08');
INSERT INTO "public"."sys_audit_log" VALUES ('8f0941e0aad13331a73f02151c4f4d8c', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'e89a41e02c274538', '2026-12-19 17:23:35.576104+08');
INSERT INTO "public"."sys_audit_log" VALUES ('eada5283d80dc48342f380ca3eec73f3', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '8ed226a87d0c4f17', '2026-12-19 17:23:36.001192+08');
INSERT INTO "public"."sys_audit_log" VALUES ('0dd3a66955dbe60997fea0bc76463c0a', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'a22de83ee4244ce4', '2026-12-19 17:23:39.287866+08');
INSERT INTO "public"."sys_audit_log" VALUES ('27136cd9d3381de45beaa60b69873c27', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 14, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '2ca1620ca70d484c', '2026-12-19 17:23:53.180226+08');
INSERT INTO "public"."sys_audit_log" VALUES ('84a982dc80e03b262ad8d883a6888b49', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '60a970ebfd6b461d', '2026-12-19 17:23:53.794911+08');
INSERT INTO "public"."sys_audit_log" VALUES ('7ed3541c75262cc53ccba108c603fe9c', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 9, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '66f36945b8f641d6', '2026-12-19 17:23:54.533923+08');
INSERT INTO "public"."sys_audit_log" VALUES ('3ab02e37d6c0fe5c3071eb2c63681183', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '81679130276342c0', '2026-12-19 17:23:54.99737+08');
INSERT INTO "public"."sys_audit_log" VALUES ('e190b4d4e18e356ffa78d5cc6beb5a90', 'oper', '清空审计日志', 'DELETE', 'LogController.clean', 'DELETE', '/api/sys/log/clean', NULL, NULL, 0, NULL, 17, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '846e83df8d724acc', '2026-12-19 14:01:44.885735+08');
INSERT INTO "public"."sys_audit_log" VALUES ('bf99ed1e25593b45ceaabbf25db244eb', 'oper', '编辑菜单权限', 'UPDATE', 'SysPermissionController.edit', 'PUT', '/api/sys/permission/edit', '{"permission":{"id":"w02patabin0000000000000000000000","createBy":null,"createTime":null,"updateBy":"admin","updateTime":"2026-12-19 14:32:06","delFlag":null,"parentId":"w02patient0000000000000000000000","name":"住院患者","perms":"sys:logic:patientInpatient","permsType":null,"icon":null,"component":"logic/LogicDataView","componentName":null,"url":"/logic/patientInpatient","redirect":null,"sortNo":1,"menuType":"logic","targetApp":"web","isLeaf":null,"isRoute":true,"keepAlive":null,"hidden":false,"hideTab":null,"alwaysShow":true,"internalOrExternal":false,"description":null,"ruleFlag":null,"status":null,"children":null}}', NULL, 0, NULL, 15, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '14098a74df9446e3', '2026-12-19 14:32:06.866919+08');
INSERT INTO "public"."sys_audit_log" VALUES ('d738fce3c280ec42fa7b9cd72dd02efe', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 14, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '25baf6865c104597', '2026-12-19 14:37:17.223992+08');
INSERT INTO "public"."sys_audit_log" VALUES ('9dd83d0f2120bc3c8de2973f90895d7a', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'acb39e345a9f4d30', '2026-12-19 14:37:23.905861+08');
INSERT INTO "public"."sys_audit_log" VALUES ('da17649462d9878300e4006478c9c709', 'oper', '保存数据配置（菜单管理页联动调用）', 'INSERT', 'LogicMenuController.saveByMenuId', 'POST', '/api/sys/logicMenu/configByMenuId', '{"config":{"menu":{"id":"67628d7b4eed509f24a65a7bcb156633","createBy":null,"createTime":null,"updateBy":"admin","updateTime":"2026-12-19 14:32:06","delFlag":null,"menuId":"w02patabin0000000000000000000000","code":"patientInpatient","tableSchema":"biz","tableName":"biz_patients","pkColumn":"id","status":null,"buttons":null,"fixedFilter":null},"columns":[{"id":"bc2bcf7c2857412c9630d68ec1606c31","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"id","label":"id","width":120,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"number","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":false,"required":false,"formWidget":"number","validateRule":"","formMaxLength":64,"customOptions":null,"defaultValue":null,"valueGenerate":"snowflake","visible":false,"sortNo":1},{"id":"914b53e08341459c83660d2c4b628599","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"name","label":"姓名","width":110,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"input","validateRule":"","formMaxLength":50,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":true,"sortNo":2},{"id":"dfa0953b19a24ef2b6609d4ecf373404","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"gender","label":"性别","width":80,"align":"center","headerAlign":null,"displayStyle":"tag","styleConfig":"{\"mapping\":[{\"value\":\"男\",\"text\":\"男\",\"color\":\"blue\"},{\"value\":\"女\",\"text\":\"女\",\"color\":\"pink\"}]}","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"select","validateRule":"","formMaxLength":10,"customOptions":"[{\"label\":\"男\",\"value\":\"男\"},{\"label\":\"女\",\"value\":\"女\"}]","defaultValue":null,"valueGenerate":"custom","visible":true,"sortNo":3},{"id":"c854750713b345248466c45b9f48c11e","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"age","label":"年龄","width":70,"align":"center","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"number","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"number","validateRule":"digits","formMaxLength":null,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":true,"sortNo":4},{"id":"f7b2b3d3b5444b2f8f8dcd70a6dc0363","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"medical_no","label":"病历号","width":150,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":false,"formWidget":"input","validateRule":"","formMaxLength":64,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":true,"sortNo":5},{"id":"d2de71d249234dfbb08754511a89603b","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"dep...(已截断)', NULL, 0, NULL, 51, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '180d3147b7ba4b32', '2026-12-19 14:32:06.935194+08');
INSERT INTO "public"."sys_audit_log" VALUES ('f254ae1507db95d4c3b52250967a9ebc', 'oper', '编辑菜单权限', 'UPDATE', 'SysPermissionController.edit', 'PUT', '/api/sys/permission/edit', '{"permission":{"id":"w02patabcl0000000000000000000000","createBy":null,"createTime":null,"updateBy":"admin","updateTime":"2026-12-19 14:35:34","delFlag":null,"parentId":"w02patient0000000000000000000000","name":"门诊患者","perms":"sys:logic:patientClinic","permsType":null,"icon":null,"component":"logic/LogicDataView","componentName":null,"url":"/logic/patientClinic","redirect":null,"sortNo":3,"menuType":"logic","targetApp":"web","isLeaf":null,"isRoute":true,"keepAlive":null,"hidden":false,"hideTab":null,"alwaysShow":true,"internalOrExternal":false,"description":null,"ruleFlag":null,"status":null,"children":null}}', NULL, 0, NULL, 16, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'c98781dbb2a04b6d', '2026-12-19 14:35:34.965649+08');
INSERT INTO "public"."sys_audit_log" VALUES ('38784be22db8b1383482cee72342b650', 'oper', '保存数据配置（菜单管理页联动调用）', 'INSERT', 'LogicMenuController.saveByMenuId', 'POST', '/api/sys/logicMenu/configByMenuId', '{"config":{"menu":{"id":"cff332d2a93681aaf2af4fb2260396ae","createBy":null,"createTime":null,"updateBy":"admin","updateTime":"2026-12-19 14:35:34","delFlag":null,"menuId":"w02patabcl0000000000000000000000","code":"patientClinic","tableSchema":"biz","tableName":"biz_patients","pkColumn":"id","status":null,"buttons":null,"fixedFilter":null},"columns":[{"id":"d427967627914a9eac1e9ab8611ed3ce","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"cff332d2a93681aaf2af4fb2260396ae","columnName":"id","label":"id","width":120,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"number","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":false,"required":false,"formWidget":"number","validateRule":"","formMaxLength":64,"customOptions":null,"defaultValue":null,"valueGenerate":"snowflake","visible":false,"sortNo":1},{"id":"8154b93f187c4c1c9add8b958738b14a","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"cff332d2a93681aaf2af4fb2260396ae","columnName":"name","label":"姓名","width":110,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"input","validateRule":"","formMaxLength":50,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":true,"sortNo":2},{"id":"e88d796df621457db525ee2cb2d06992","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"cff332d2a93681aaf2af4fb2260396ae","columnName":"gender","label":"性别","width":80,"align":"center","headerAlign":null,"displayStyle":"tag","styleConfig":"{\"mapping\":[{\"value\":\"男\",\"text\":\"男\",\"color\":\"blue\"},{\"value\":\"女\",\"text\":\"女\",\"color\":\"pink\"}]}","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"select","validateRule":"","formMaxLength":10,"customOptions":"[{\"label\":\"男\",\"value\":\"男\"},{\"label\":\"女\",\"value\":\"女\"}]","defaultValue":null,"valueGenerate":"custom","visible":true,"sortNo":3},{"id":"7207cfd3d35e40d7b7dc80c249f15c1d","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"cff332d2a93681aaf2af4fb2260396ae","columnName":"age","label":"年龄","width":70,"align":"center","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"number","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"number","validateRule":"digits","formMaxLength":null,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":true,"sortNo":4},{"id":"41e62aac4d074302b24f676e44bc390d","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"cff332d2a93681aaf2af4fb2260396ae","columnName":"medical_no","label":"病历号","width":150,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":false,"formWidget":"input","validateRule":"","formMaxLength":64,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":true,"sortNo":5},{"id":"89c03d9e631f496cbe1d2b6c8c2f57e6","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"cff332d2a93681aaf2af4fb2260396ae","columnName":"dept",...(已截断)', NULL, 0, NULL, 36, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '5c0fab0e39ef4e5d', '2026-12-19 14:35:35.021901+08');
INSERT INTO "public"."sys_audit_log" VALUES ('57db3a4b650c52acded2e2f233fd7c3f', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"deviceManager","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'c2ea871f1a1d4fb6', '2026-12-19 14:35:40.534659+08');
INSERT INTO "public"."sys_audit_log" VALUES ('4d5ef0b99aa5644da170a416d7ee9fb6', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '6a2f1cc80bb84842', '2026-12-19 14:35:40.833095+08');
INSERT INTO "public"."sys_audit_log" VALUES ('290e9f3ccd3ba859d1eb6655bf6144c0', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 13, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '0e23ea1f50864c0e', '2026-12-19 14:35:46.280019+08');
INSERT INTO "public"."sys_audit_log" VALUES ('9cb8eef6a9854974846eb1b7bbcc338e', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '7416f0ba526f4360', '2026-12-19 14:35:48.592064+08');
INSERT INTO "public"."sys_audit_log" VALUES ('8a70a20a19566be6eb6b76e97274e6c4', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '18267c9f7411449c', '2026-12-19 14:35:49.115827+08');
INSERT INTO "public"."sys_audit_log" VALUES ('d843eee2dac18f33a62874ff5227c716', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"deviceManager","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '0d113d8c6df94cad', '2026-12-19 14:35:49.570313+08');
INSERT INTO "public"."sys_audit_log" VALUES ('27187f31f4fca58bf71e4bb8f9999226', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 14, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'fd44c60069074e31', '2026-12-19 14:35:49.960891+08');
INSERT INTO "public"."sys_audit_log" VALUES ('59c7d9c182a5aef451c3c5a71aa11a58', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 15, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'b17d70ec9ec24397', '2026-12-19 14:37:47.83321+08');
INSERT INTO "public"."sys_audit_log" VALUES ('224994f7e429acd9e993849a042c283f', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', '登录成功', 'da81671d133545c4', '2026-12-19 14:39:12.401962+08');
INSERT INTO "public"."sys_audit_log" VALUES ('e74bd1b888be183acaaecbc1cc53e749', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', '登录成功', 'e83aff551ce94e5d', '2026-12-19 14:39:31.632601+08');
INSERT INTO "public"."sys_audit_log" VALUES ('ef0a983c46688a898c40fce7d66c05a4', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 16, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, '2ccd049073b94825', '2026-12-19 14:39:32.020441+08');
INSERT INTO "public"."sys_audit_log" VALUES ('6e939f7edeeb1a5df65015c768858049', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, '77e0275a29a444ec', '2026-12-19 14:39:40.315897+08');
INSERT INTO "public"."sys_audit_log" VALUES ('281e91977ec37fe8796073fcf5540933', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 13, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, 'ea2b27f965ac4c37', '2026-12-19 14:39:46.438241+08');
INSERT INTO "public"."sys_audit_log" VALUES ('3c06f53bf0fdff1785d49fefc70c20a3', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, '205f371b4b864f49', '2026-12-19 14:39:50.978152+08');
INSERT INTO "public"."sys_audit_log" VALUES ('616a0ed8f0fc123e0cbce2bf7b458855', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 18, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, '439ba30f69204012', '2026-12-19 14:40:00.684038+08');
INSERT INTO "public"."sys_audit_log" VALUES ('f893206b40351ccbe2546f08d7736ace', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 16, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'b5e1f3df753d4d01', '2026-12-19 14:40:00.804905+08');
INSERT INTO "public"."sys_audit_log" VALUES ('a4d6c866a4f102d19433769fc6906af9', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, 'f7c9f87e48b64d2a', '2026-12-19 14:40:13.583269+08');
INSERT INTO "public"."sys_audit_log" VALUES ('5144a8901c6303456834762c5d631212', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '1f1555e49be548df', '2026-12-19 14:42:45.647176+08');
INSERT INTO "public"."sys_audit_log" VALUES ('2b8ede9c7a7da232e526a010cf017c71', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '438b1b22ce6746d3', '2026-12-19 14:42:48.236188+08');
INSERT INTO "public"."sys_audit_log" VALUES ('5d9c5c9c06f97f90b90d9f75e945049b', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"deviceManager","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 19, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '456e66f97e7546aa', '2026-12-19 14:42:48.663456+08');
INSERT INTO "public"."sys_audit_log" VALUES ('8b685c2e64d05d5f5702a1f9336bc13e', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'fb49d223e85d498c', '2026-12-19 14:42:50.267277+08');
INSERT INTO "public"."sys_audit_log" VALUES ('1f742cdb7d625638d0b8264f71a4517b', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '72bcd7767b814f05', '2026-12-19 14:42:52.685461+08');
INSERT INTO "public"."sys_audit_log" VALUES ('7f5a74bbe93691f8fcf7d2b3eb5231be', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 15, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '8f6cdbf7c5b64314', '2026-12-19 14:48:36.574076+08');
INSERT INTO "public"."sys_audit_log" VALUES ('81a5784f571da2184bb65dffe8e1e89b', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 15, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'a6a6356407e34310', '2026-12-19 14:48:46.962637+08');
INSERT INTO "public"."sys_audit_log" VALUES ('10782dcec1d963abe97d85fc05c8aae2', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'ba765e4bdbd74d6f', '2026-12-19 14:48:55.084298+08');
INSERT INTO "public"."sys_audit_log" VALUES ('75f446df00a59b21f113a31c7c555741', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'bc44c7ca35c24c93', '2026-12-19 14:49:05.256401+08');
INSERT INTO "public"."sys_audit_log" VALUES ('ff6997470b989157edf274f72c5f56dc', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 17, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'd267e1d175c747f1', '2026-12-19 14:49:12.205268+08');
INSERT INTO "public"."sys_audit_log" VALUES ('884982f33c663cf217dc72e57689ae45', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', '登录成功', '568d7c98c8fa48ff', '2026-12-19 14:50:08.838055+08');
INSERT INTO "public"."sys_audit_log" VALUES ('efc7763ba02ca3a26e4276391ec2a874', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '3331532e8f8f4c56', '2026-12-19 17:21:40.546048+08');
INSERT INTO "public"."sys_audit_log" VALUES ('23a0087e3f23cf3b57bc62c95b21adef', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"deviceManager","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 8, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'c6a56963c9cf442b', '2026-12-19 17:21:43.236553+08');
INSERT INTO "public"."sys_audit_log" VALUES ('87fc50c5798e110b6668b6dff64c56b4', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '67a1606e5ced440f', '2026-12-19 17:21:46.510483+08');
INSERT INTO "public"."sys_audit_log" VALUES ('c35f67afb0b22f00a68b856821354aa4', 'oper', '编辑菜单权限', 'UPDATE', 'SysPermissionController.edit', 'PUT', '/api/sys/permission/edit', '{"permission":{"id":"w02patient0000000000000000000000","createBy":null,"createTime":null,"updateBy":"admin","updateTime":"2026-12-19 17:22:14","delFlag":null,"parentId":"w00frontsys000000000000000000000","name":"患者管理","perms":null,"permsType":null,"icon":"user","component":"system/TabGroupView","componentName":null,"url":"/patientManager","redirect":null,"sortNo":2,"menuType":"tabgroup","targetApp":"web","isLeaf":null,"isRoute":true,"keepAlive":null,"hidden":false,"hideTab":null,"alwaysShow":true,"internalOrExternal":false,"description":null,"ruleFlag":null,"status":null,"children":null}}', NULL, 0, NULL, 8, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '3e74c95c77a2489f', '2026-12-19 17:22:14.894605+08');
INSERT INTO "public"."sys_audit_log" VALUES ('8bedd165f97dad97d66cf62e32831ebe', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 9, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '97e96911de034ec7', '2026-12-19 17:22:21.466007+08');
INSERT INTO "public"."sys_audit_log" VALUES ('04ba6caede330f19c093f240986d5118', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '4d05e16e8436483b', '2026-12-19 17:22:23.604308+08');
INSERT INTO "public"."sys_audit_log" VALUES ('33b7f606b8ffa5ff5b7ec8f2ba461c66', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '2d748dc46d6b45ac', '2026-12-19 17:23:02.798963+08');
INSERT INTO "public"."sys_audit_log" VALUES ('ad96ca1ec29d0659b046ea1ab854ca48', 'login', '退出登录', 'LOGOUT', NULL, 'POST', '/api/sys/logout', NULL, NULL, 0, NULL, NULL, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', '退出登录', '6f38c63832684b71', '2026-12-19 17:23:05.693509+08');
INSERT INTO "public"."sys_audit_log" VALUES ('40c1c79a9a32f3392364534d58b33f0c', 'oper', '退出登录', 'INSERT', 'LoginController.logout', 'POST', '/api/sys/logout', NULL, NULL, 0, NULL, 1, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '6f38c63832684b71', '2026-12-19 17:23:05.70051+08');
INSERT INTO "public"."sys_audit_log" VALUES ('af9c3b6953d016033734198c2ac150c2', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 15, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'dfe0733b637c4d97', '2026-12-19 18:02:21.972202+08');
INSERT INTO "public"."sys_audit_log" VALUES ('d707aa526482aee68998f582d37841b0', 'oper', '编辑菜单权限', 'UPDATE', 'SysPermissionController.edit', 'PUT', '/api/sys/permission/edit', '{"permission":{"id":"w02patabin0000000000000000000000","createBy":null,"createTime":null,"updateBy":"admin","updateTime":"2026-12-19 18:02:54","delFlag":null,"parentId":"w02patient0000000000000000000000","name":"住院患者","perms":"sys:logic:patient/inHospital","permsType":null,"icon":null,"component":"logic/LogicDataView","componentName":null,"url":"/logic/patient/inHospital","redirect":null,"sortNo":1,"menuType":"logic","targetApp":"web","isLeaf":null,"isRoute":true,"keepAlive":null,"hidden":false,"hideTab":null,"alwaysShow":true,"internalOrExternal":false,"description":null,"ruleFlag":null,"status":null,"children":null}}', NULL, 0, NULL, 5, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '7fd50e56297c444d', '2026-12-19 18:02:54.595135+08');
INSERT INTO "public"."sys_audit_log" VALUES ('f76feb8c390e5be6a6bbb5f06423f4ec', 'oper', '保存数据配置（菜单管理页联动调用）', 'INSERT', 'LogicMenuController.saveByMenuId', 'POST', '/api/sys/logicMenu/configByMenuId', '{"config":{"menu":{"id":null,"createBy":null,"createTime":null,"updateBy":null,"updateTime":null,"delFlag":null,"menuId":"w02patabin0000000000000000000000","code":"patient/inHospital","tableSchema":"biz","tableName":"biz_patients","pkColumn":"id","status":null,"buttons":null,"fixedFilter":null},"columns":[{"id":"bc2bcf7c2857412c9630d68ec1606c31","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"id","label":"id","width":120,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"number","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":false,"required":false,"formWidget":"number","validateRule":"","formMaxLength":64,"customOptions":null,"defaultValue":null,"valueGenerate":"snowflake","visible":false,"sortNo":1},{"id":"914b53e08341459c83660d2c4b628599","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"name","label":"姓名","width":110,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"input","validateRule":"","formMaxLength":50,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":true,"sortNo":2},{"id":"23f49a3e9fe648ed82a3bccf294c2758","createBy":"admin","createTime":"2026-12-19 14:32:06","updateBy":"admin","updateTime":"2026-12-19 14:32:06","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"patient_type","label":"患者类型","width":120,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":false,"required":false,"formWidget":"input","validateRule":"","formMaxLength":20,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":false,"sortNo":2},{"id":"dfa0953b19a24ef2b6609d4ecf373404","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"gender","label":"性别","width":80,"align":"center","headerAlign":null,"displayStyle":"tag","styleConfig":"{\"mapping\":[{\"value\":\"男\",\"text\":\"男\",\"color\":\"blue\"},{\"value\":\"女\",\"text\":\"女\",\"color\":\"pink\"}]}","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"select","validateRule":"","formMaxLength":10,"customOptions":"[{\"label\":\"男\",\"value\":\"男\"},{\"label\":\"女\",\"value\":\"女\"}]","defaultValue":null,"valueGenerate":"custom","visible":true,"sortNo":3},{"id":"c854750713b345248466c45b9f48c11e","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"age","label":"年龄","width":70,"align":"center","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"number","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"number","validateRule":"digits","formMaxLength":null,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":true,"sortNo":4},{"id":"f7b2b3d3b5444b2f8f8dcd70a6dc0363","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"medical_no","label":"病历号","width":150,"align":...(已截断)', NULL, 1, 'BizException: 菜单编码不合法：只允许字母、数字、下划线
com.hsrg.system.common.exception.BizException: 菜单编码不合法：只允许字母、数字、下划线
	at com.hsrg.system.modules.logicmenu.service.impl.LogicMenuServiceImpl.validateMenu(LogicMenuServiceImpl.java:157)
	at com.hsrg.system.modules.logicmenu.service.impl.LogicMenuServiceImpl.saveByMenuId(LogicMenuServiceImpl.java:78)
	at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:103)
	at java.base/java.lang.reflect.Method.invoke(Method.java:580)
	at org.springframework.aop.support.AopUtils.invokeJoinpointUsingReflection(AopUtils.java:354)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.invokeJoinpoint(ReflectiveMethodInvocation.java:196)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:163)
	at org.springframework.aop.framework.CglibAopProxy$CglibMethodInvocation.proceed(CglibAopProxy.java:768)
	at org.springframework.transaction.interceptor.TransactionInterceptor$1.proceedWithInvocation(TransactionInterceptor.java:123)
	at org.springframework.transaction.interceptor.TransactionAspectSupport.invokeWithinTransaction(TransactionAspectSupport.java:392)
	at org.springframework.transaction.interceptor.TransactionInterceptor.invoke(TransactionInterceptor.java:119)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:184)
	at org.springframework.aop.framework.CglibAopProxy$CglibMethodInvocation.proceed(CglibAopProxy.java:768)
	at org.springframework.aop.framework.CglibAopProxy$DynamicAdvisedInterceptor.intercept(CglibAopProxy.java:720)
	at com.hsrg.system.modules.logicmenu.service.impl.LogicMenuServiceImpl$$SpringCGLIB$$0.saveByMenuId(<generated>)
	at com.hsrg.system.modules.logicmenu.controller.LogicMenuController.saveByMenuId(LogicMenuController.java:45)
	at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:103)
	at java.base/java.lang.reflect.Method.invoke(Method.java:580)
	at org.springframework.aop.support.AopUtils.invokeJoinpointUsingReflection(AopUtils.java:354)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.invokeJoinpoint(ReflectiveMethodInvocation.java:196)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:163)
	at org.springframework.aop.framework.CglibAopProxy$CglibMethodInvocation.proceed(CglibAopProxy.java:768)
	at org.springframework.aop.aspectj.MethodInvocationProceedingJoinPoint.proceed(MethodInvocationProceedingJoinPoint.java:102)
	at com.hsrg.spring.aop.AdviceImpl.doAround(AdviceImpl.java:65)
	at com.hsrg.spring.aop.web.WebRequestAdvice.doAround(WebRequestAdvice.java:59)
	at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:103)
	at java.base/java.lang.reflect.Method.invoke(Method.java:580)
	at org.springframework.aop.aspectj.AbstractAspectJAdvice.invokeAdviceMethodWithGivenArgs(AbstractAspectJAdvice.java:637)
	at org.springframework.aop.aspectj.AbstractAspectJAdvice.invokeAdviceMethod(AbstractAspectJAdvice.java:627)
	at org.springframework.aop.aspectj.AspectJAroundAdvice.invoke(AspectJAroundAdvice.java:71)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:173)
	at org.springframework.aop.framework.CglibAopProxy$CglibMethodInvocation.proceed(CglibAopProxy.java:768)
	at org.springframework.aop.aspectj.MethodInvocationProceedingJoinPoint.proceed(MethodInvocationProceedingJoinPoint.java:89)
	at com.hsrg.system.modules.log.aspect.OperLogAspect.around(OperLogAspect.java:59)
	at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:103)
	at java.base/java.lang.reflect.Method.invoke(Method.java:580)
	at org.springframework.aop.aspectj.AbstractAspectJAdvice.invokeAdviceMethodWithGivenArgs(AbstractAspectJAdvice.java:637)
	at org.springframework.aop.asp...(已截断)', 8, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '1176066b31524e61', '2026-12-19 18:02:54.624619+08');
INSERT INTO "public"."sys_audit_log" VALUES ('c289c47baa3803cb3427e1d4553073f3', 'oper', '编辑菜单权限', 'UPDATE', 'SysPermissionController.edit', 'PUT', '/api/sys/permission/edit', '{"permission":{"id":"w02patabin0000000000000000000000","createBy":null,"createTime":null,"updateBy":"admin","updateTime":"2026-12-19 18:03:09","delFlag":null,"parentId":"w02patient0000000000000000000000","name":"住院患者","perms":"sys:logic:patient_inHospital","permsType":null,"icon":null,"component":"logic/LogicDataView","componentName":null,"url":"/logic/patient_inHospital","redirect":null,"sortNo":1,"menuType":"logic","targetApp":"web","isLeaf":null,"isRoute":true,"keepAlive":null,"hidden":false,"hideTab":null,"alwaysShow":true,"internalOrExternal":false,"description":null,"ruleFlag":null,"status":null,"children":null}}', NULL, 0, NULL, 16, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'a1902d35e69f4d07', '2026-12-19 18:03:09.726054+08');
INSERT INTO "public"."sys_audit_log" VALUES ('ad5f13f467d24a088c6b1e3151a8d585', 'oper', '保存数据配置（菜单管理页联动调用）', 'INSERT', 'LogicMenuController.saveByMenuId', 'POST', '/api/sys/logicMenu/configByMenuId', '{"config":{"menu":{"id":"67628d7b4eed509f24a65a7bcb156633","createBy":null,"createTime":null,"updateBy":"admin","updateTime":"2026-12-19 18:03:09","delFlag":null,"menuId":"w02patabin0000000000000000000000","code":"patient_inHospital","tableSchema":"biz","tableName":"biz_patients","pkColumn":"id","status":null,"buttons":null,"fixedFilter":null},"columns":[{"id":"3b97ce390eb9487897f630b9bc1582e0","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"id","label":"id","width":120,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"number","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":false,"required":false,"formWidget":"number","validateRule":"","formMaxLength":64,"customOptions":null,"defaultValue":null,"valueGenerate":"snowflake","visible":false,"sortNo":1},{"id":"9847ffaf8ce841fea014198c2a2913d0","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"name","label":"姓名","width":110,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"input","validateRule":"","formMaxLength":50,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":true,"sortNo":2},{"id":"81fdd6a0772a4a31ac14574372b66e71","createBy":"admin","createTime":"2026-12-19 14:32:06","updateBy":"admin","updateTime":"2026-12-19 14:32:06","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"patient_type","label":"患者类型","width":120,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":false,"required":false,"formWidget":"input","validateRule":"","formMaxLength":20,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":false,"sortNo":2},{"id":"60b1fed6f7a04953893f3ce901765ed7","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"gender","label":"性别","width":80,"align":"center","headerAlign":null,"displayStyle":"tag","styleConfig":"{\"mapping\":[{\"value\":\"男\",\"text\":\"男\",\"color\":\"blue\"},{\"value\":\"女\",\"text\":\"女\",\"color\":\"pink\"}]}","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"select","validateRule":"","formMaxLength":10,"customOptions":"[{\"label\":\"男\",\"value\":\"男\"},{\"label\":\"女\",\"value\":\"女\"}]","defaultValue":null,"valueGenerate":"custom","visible":true,"sortNo":3},{"id":"f9fa8a481e8648e39b2034f550f9f312","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"age","label":"年龄","width":70,"align":"center","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"number","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"number","validateRule":"digits","formMaxLength":null,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":true,"sortNo":4},{"id":"d894c87ee9a44f9998c2e02b21198ce0","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnNam...(已截断)', NULL, 0, NULL, 41, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '9c9cf2063702468a', '2026-12-19 18:03:09.779856+08');
INSERT INTO "public"."sys_audit_log" VALUES ('31f74180153b7b86b0366f3203764d49', 'oper', '编辑菜单权限', 'UPDATE', 'SysPermissionController.edit', 'PUT', '/api/sys/permission/edit', '{"permission":{"id":"w02patabin0000000000000000000000","createBy":null,"createTime":null,"updateBy":"admin","updateTime":"2026-12-19 18:03:41","delFlag":null,"parentId":"w02patient0000000000000000000000","name":"住院患者","perms":"sys:logic:patientInpatient","permsType":null,"icon":null,"component":"logic/LogicDataView","componentName":null,"url":"/logic/patientInpatient","redirect":null,"sortNo":1,"menuType":"logic","targetApp":"web","isLeaf":null,"isRoute":true,"keepAlive":null,"hidden":false,"hideTab":null,"alwaysShow":true,"internalOrExternal":false,"description":null,"ruleFlag":null,"status":null,"children":null}}', NULL, 0, NULL, 16, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'bad6392cd01345f6', '2026-12-19 18:03:41.243545+08');
INSERT INTO "public"."sys_audit_log" VALUES ('8a87562238d0555061f08b6fb21796c2', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'fb1cd15d8de840af', '2026-12-19 21:29:22.210445+08');
INSERT INTO "public"."sys_audit_log" VALUES ('6e1caaa93b3d0fb6a93a1774ea61dfd6', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'c2af3661816d41b1', '2026-12-19 21:29:24.333325+08');
INSERT INTO "public"."sys_audit_log" VALUES ('682392b2a4d6cdf702344d89e6b48d98', 'oper', '保存数据配置（菜单管理页联动调用）', 'INSERT', 'LogicMenuController.saveByMenuId', 'POST', '/api/sys/logicMenu/configByMenuId', '{"config":{"menu":{"id":"67628d7b4eed509f24a65a7bcb156633","createBy":null,"createTime":null,"updateBy":"admin","updateTime":"2026-12-19 18:03:41","delFlag":null,"menuId":"w02patabin0000000000000000000000","code":"patientInpatient","tableSchema":"biz","tableName":"biz_patients","pkColumn":"id","status":null,"buttons":null,"fixedFilter":null},"columns":[{"id":"9ed5706ebdcf4b6b8a5e3fc0ccb02eba","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"id","label":"id","width":120,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"number","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":false,"required":false,"formWidget":"number","validateRule":"","formMaxLength":64,"customOptions":null,"defaultValue":null,"valueGenerate":"snowflake","visible":false,"sortNo":1},{"id":"244e405751b44a4b902af9c6886f189f","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"name","label":"姓名","width":110,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"input","validateRule":"","formMaxLength":50,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":true,"sortNo":2},{"id":"d265c37451204a2c8c07333f7274c1c0","createBy":"admin","createTime":"2026-12-19 14:32:06","updateBy":"admin","updateTime":"2026-12-19 14:32:06","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"patient_type","label":"患者类型","width":120,"align":"left","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":false,"required":false,"formWidget":"input","validateRule":"","formMaxLength":20,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":false,"sortNo":2},{"id":"89048483959b44d1a69985282eb94cde","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"gender","label":"性别","width":80,"align":"center","headerAlign":null,"displayStyle":"tag","styleConfig":"{\"mapping\":[{\"value\":\"男\",\"text\":\"男\",\"color\":\"blue\"},{\"value\":\"女\",\"text\":\"女\",\"color\":\"pink\"}]}","renderType":"text","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"select","validateRule":"","formMaxLength":10,"customOptions":"[{\"label\":\"男\",\"value\":\"男\"},{\"label\":\"女\",\"value\":\"女\"}]","defaultValue":null,"valueGenerate":"custom","visible":true,"sortNo":3},{"id":"c444965a2d9b4e1da07ed7382e5af570","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName":"age","label":"年龄","width":70,"align":"center","headerAlign":null,"displayStyle":"text","styleConfig":"[]","renderType":"number","dictCode":null,"refSchema":null,"refTable":null,"refKey":null,"refDisplay":null,"virtual":false,"refColumn":null,"editable":true,"required":true,"formWidget":"number","validateRule":"digits","formMaxLength":null,"customOptions":null,"defaultValue":null,"valueGenerate":"manual","visible":true,"sortNo":4},{"id":"492c3f1d95d744b2a3a39236321abbb4","createBy":"admin","createTime":"2026-12-18 19:40:00","updateBy":"admin","updateTime":"2026-12-18 19:40:00","delFlag":0,"menuId":"67628d7b4eed509f24a65a7bcb156633","columnName"...(已截断)', NULL, 0, NULL, 36, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'c69114a318e64815', '2026-12-19 18:03:41.296195+08');
INSERT INTO "public"."sys_audit_log" VALUES ('5c260c400eaf442de74993e6ecb4acd9', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 68, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'f4d2d208a4f14636', '2026-12-19 18:57:15.399411+08');
INSERT INTO "public"."sys_audit_log" VALUES ('1f69d621b6d6aab7b47f285f5a3d0550', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 20, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '8e71894f1624491c', '2026-12-19 18:57:17.83452+08');
INSERT INTO "public"."sys_audit_log" VALUES ('81fcf4dfffe0671eaaa65d04e64e6d14', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 19, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '42fa99390c3b4ec5', '2026-12-19 18:57:35.291471+08');
INSERT INTO "public"."sys_audit_log" VALUES ('5cbe1f88d1a13d67ed5dc1c8f56bbce4', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 17, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '15e18d4d009547e0', '2026-12-19 18:57:35.682798+08');
INSERT INTO "public"."sys_audit_log" VALUES ('b5c1f48f6c17c2b35b7a06accf9d77be', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"deviceManager","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 15, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'a252165fa700408d', '2026-12-19 21:29:06.035871+08');
INSERT INTO "public"."sys_audit_log" VALUES ('71b730217fcef17b32ee4ddb8662cfdf', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 17, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'a780fd18ab00408e', '2026-12-19 21:29:06.715516+08');
INSERT INTO "public"."sys_audit_log" VALUES ('35bf92bf7c990864577eb175e2c877e3', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '8dcc50e24555428c', '2026-12-19 21:29:11.904477+08');
INSERT INTO "public"."sys_audit_log" VALUES ('00d763a9e9af947e5f0d7bfc5e042512', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 20, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '64b18d61c0704056', '2026-12-19 21:29:12.368603+08');
INSERT INTO "public"."sys_audit_log" VALUES ('bd8870363c57c554f4e510746c4ee1b1', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 14, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '44fdf02ed429460a', '2026-12-19 21:29:14.564497+08');
INSERT INTO "public"."sys_audit_log" VALUES ('c8188f56ca3325c001c9c9b00f167055', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 13, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '502d35e759654648', '2026-12-19 21:29:15.324667+08');
INSERT INTO "public"."sys_audit_log" VALUES ('0d9f2f71c0b052c444583b6de42f3e7b', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 13, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'ce1386d137194681', '2026-12-19 21:29:16.082842+08');
INSERT INTO "public"."sys_audit_log" VALUES ('cdf37c1c292090c8f1283ba80fba64f1', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'caa96340cb5048b9', '2026-12-19 21:29:21.273803+08');
INSERT INTO "public"."sys_audit_log" VALUES ('383d362bef90fe1ae4b4c4f4391e19f8', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 14, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'e227fc04ab2b4655', '2026-12-19 21:29:25.131203+08');
INSERT INTO "public"."sys_audit_log" VALUES ('5ff6a202147ede002154c4823d1e10bf', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"deviceManager","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'cae974d2f50f4eed', '2026-12-19 21:29:26.022044+08');
INSERT INTO "public"."sys_audit_log" VALUES ('529c9b9e76cae851c94d1b948f136889', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '02331c888e4148d5', '2026-12-19 21:29:27.350565+08');
INSERT INTO "public"."sys_audit_log" VALUES ('e1c685ce77f4ad1f0193caf9bc17e620', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"deviceManager","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '26c85cc8c26d4f36', '2026-12-19 21:29:28.296153+08');
INSERT INTO "public"."sys_audit_log" VALUES ('a46eef03275a005e9f2087b5f8cdaf5d', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"deviceManager","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 14, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '7efcb96ede57433f', '2026-12-19 21:37:04.562048+08');
INSERT INTO "public"."sys_audit_log" VALUES ('abb7208a98afd54a9573e492324470bb', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', '其它', '其它', 'Python-urllib/3.13', '登录成功', 'c7e441a34641445f', '2026-12-19 21:40:58.996861+08');
INSERT INTO "public"."sys_audit_log" VALUES ('efbb4eb45e06c8e65e3af822c7bea7d2', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', '其它', '其它', 'Python-urllib/3.13', '登录成功', '21425267bd3344d2', '2026-12-19 21:41:03.695499+08');
INSERT INTO "public"."sys_audit_log" VALUES ('d362888eb17bd296be431af49d93164f', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', '其它', '其它', 'Python-urllib/3.13', '登录成功', 'b31c1365712046ae', '2026-12-19 21:41:13.032465+08');
INSERT INTO "public"."sys_audit_log" VALUES ('3429bac72c3f2e889a135c98a38aebf0', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', '登录成功', 'ca65217a01d748bf', '2026-12-19 21:42:03.124635+08');
INSERT INTO "public"."sys_audit_log" VALUES ('daf2ef5bd4b9c9e9ae54c77319153945', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 28, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, '384e309491ae41d3', '2026-12-19 21:42:04.191254+08');
INSERT INTO "public"."sys_audit_log" VALUES ('84cecd676de2bd9a104314d56eb73c22', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 20, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, 'a9534a29427e4fe6', '2026-12-19 21:42:16.366237+08');
INSERT INTO "public"."sys_audit_log" VALUES ('2d70cc2d871defe82876a1fd6f51b14b', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 14, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, '0c0c53947c554ec8', '2026-12-19 21:42:22.775757+08');
INSERT INTO "public"."sys_audit_log" VALUES ('d6a7b56fa875f3e6e8f559d2609b65c9', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 13, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, 'f909227cd27745f1', '2026-12-19 21:42:32.820182+08');
INSERT INTO "public"."sys_audit_log" VALUES ('86c483372fee66b1db2440bfd63eae5d', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', '其它', '其它', 'Python-urllib/3.13', '登录成功', 'c1c12b6e9d5b4945', '2026-12-19 21:44:40.645485+08');
INSERT INTO "public"."sys_audit_log" VALUES ('c6d5541a38da2513774338159ee8f65c', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"deviceManager","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 25, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '31fe0e60290a4693', '2026-12-19 21:47:16.493764+08');
INSERT INTO "public"."sys_audit_log" VALUES ('e701eb9e39c5103fcd3f27a3432f8852', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 17, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '4e4d56e18b254e2d', '2026-12-19 21:47:20.097733+08');
INSERT INTO "public"."sys_audit_log" VALUES ('f4cdd3428f826b12c17d73183d02f3f2', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 17, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '9f8abc35b6b44587', '2026-12-19 21:47:22.457635+08');
INSERT INTO "public"."sys_audit_log" VALUES ('e62835a5d2ba1343a0e447fae5315900', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 23, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '3994df0827b64cfb', '2026-12-19 21:47:24.037701+08');
INSERT INTO "public"."sys_audit_log" VALUES ('036bc2cb1f0c3a06a4ef6469a41757d7', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 15, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '4bf34b514f77460c', '2026-12-19 21:47:24.555776+08');
INSERT INTO "public"."sys_audit_log" VALUES ('1bff26eb22db6b7b045923e338317493', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 15, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'd5bd669f582d483d', '2026-12-19 21:47:25.421422+08');
INSERT INTO "public"."sys_audit_log" VALUES ('82f294ecdfc1beb49a566de3351bd2e5', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 13, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'ad09bf1499e448db', '2026-12-19 21:47:26.891399+08');
INSERT INTO "public"."sys_audit_log" VALUES ('5045fd240f78a6956e31a6472f7a598a', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', '其它', '其它', 'Python-urllib/3.13', '登录成功', '5a356bb5e87349ed', '2026-12-19 22:08:45.578603+08');
INSERT INTO "public"."sys_audit_log" VALUES ('1b1e0614c452b48eb82515f6f05bcd59', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 17, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, 'c1dd77aab0d44941', '2026-12-19 22:08:55.129998+08');
INSERT INTO "public"."sys_audit_log" VALUES ('325aea7b02305629f8c84c426f5eee08', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 17, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, '5735e73c03cf48e3', '2026-12-19 22:09:07.400529+08');
INSERT INTO "public"."sys_audit_log" VALUES ('b255f2a9f2d37c635f3603bc71a91098', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 16, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, '1d4a1388fac84e61', '2026-12-19 22:09:14.000258+08');
INSERT INTO "public"."sys_audit_log" VALUES ('711c8857473970d433136c03583b2722', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 20, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '1ef75bb5e2c6468d', '2026-12-19 23:11:19.515498+08');
INSERT INTO "public"."sys_audit_log" VALUES ('14552494c9a9289e087db22ac33c51b4', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 19, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'af7d34a94f424ba4', '2026-12-19 23:11:22.121222+08');
INSERT INTO "public"."sys_audit_log" VALUES ('a226af5f1e97f3787c713eb87dcc4631', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 16, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '5ee905b1e7104820', '2026-12-19 23:11:22.570673+08');
INSERT INTO "public"."sys_audit_log" VALUES ('9a67c149512c55b5123bf58f9821a5d2', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 16, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '459fb74a03a1491e', '2026-12-19 23:11:24.374597+08');
INSERT INTO "public"."sys_audit_log" VALUES ('d765f6ab392bcce7940e0ee033955cd8', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '0c0d2557948f4144', '2026-12-19 23:11:25.64466+08');
INSERT INTO "public"."sys_audit_log" VALUES ('0f672b2bb3a0bd8e0fe350580911163b', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 18, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'db0f24d054484abb', '2026-12-19 23:11:27.56018+08');
INSERT INTO "public"."sys_audit_log" VALUES ('affa3c6ee7843589f5351c2e8b3836b7', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '96a81f08d8a8414c', '2026-12-19 23:11:38.675935+08');
INSERT INTO "public"."sys_audit_log" VALUES ('9e15435074d1c396948f8decee0b4f1b', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 14, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'bfbc4f3abc714932', '2026-12-19 23:11:39.323293+08');
INSERT INTO "public"."sys_audit_log" VALUES ('14950f80357e8edf668ec53c82552067', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 17, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'f107fb131ea246eb', '2026-12-19 23:11:45.102231+08');
INSERT INTO "public"."sys_audit_log" VALUES ('1dd9e855ac347cb10ff363507cb41d14', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', '其它', '其它', 'Python-urllib/3.13', '登录成功', 'b60610b28ee140bd', '2026-12-19 23:14:02.775199+08');
INSERT INTO "public"."sys_audit_log" VALUES ('c8f5cb0d98f2b181bf333c95f539fffe', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":2,"params":null,"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 6, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', '其它', '其它', 'Python-urllib/3.13', NULL, '59bbe073e99f4e67', '2026-12-19 23:14:02.796772+08');
INSERT INTO "public"."sys_audit_log" VALUES ('2322ba7e151d152a9166f05e753dc99a', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', '其它', '其它', 'Python-urllib/3.13', '登录成功', '3b3035b73d9149fe', '2026-12-19 23:14:34.129998+08');
INSERT INTO "public"."sys_audit_log" VALUES ('cace8dabbc7656b903574aa423c53a22', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 9, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, '9eef00452cb44220', '2026-12-19 23:15:09.845155+08');
INSERT INTO "public"."sys_audit_log" VALUES ('72f34c60cbd3c602a8ea703fbcc8f8fb', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', '其它', '其它', 'Python-urllib/3.13', '登录成功', '27fd69cb79f147df', '2026-12-19 23:15:30.952998+08');
INSERT INTO "public"."sys_audit_log" VALUES ('d7031ed5657c5c60a435df941eaa7a0a', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, '878d6da424b44335', '2026-12-19 23:15:44.045522+08');
INSERT INTO "public"."sys_audit_log" VALUES ('22f42867a745cace4841bbb23b97c9e9', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'fb04292284194aa1', '2026-12-19 23:15:44.147991+08');
INSERT INTO "public"."sys_audit_log" VALUES ('27ae3f5cf14708ce3614e6f43e62d62d', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 7, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, '5e4a3832986646bf', '2026-12-19 23:15:58.636732+08');
INSERT INTO "public"."sys_audit_log" VALUES ('d04a1bcaddd76d1714cf0e9056a7a501', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 14, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'cc1c5fd35ba3417c', '2026-12-20 11:34:21.928773+08');
INSERT INTO "public"."sys_audit_log" VALUES ('ffb0a1f930b5b74e920f501be2a6ece8', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '5491ef08c70a4228', '2026-12-20 11:34:23.197747+08');
INSERT INTO "public"."sys_audit_log" VALUES ('f09a3f21320b1a85bd8fbecf4eda89f6', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 17, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'ded7e44301544972', '2026-12-20 11:34:49.141392+08');
INSERT INTO "public"."sys_audit_log" VALUES ('dcf1ce9865c2a4e19b06ccf4fed7c4d4', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 13, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'ed1440d823de4c6f', '2026-12-20 11:34:50.630805+08');
INSERT INTO "public"."sys_audit_log" VALUES ('7472324e5d0475b2c2c2d2d945b29aeb', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'fd8ed65b6b494c68', '2026-12-20 11:34:59.238108+08');
INSERT INTO "public"."sys_audit_log" VALUES ('0dfa0627d6db4ae3521c1837e290cdb1', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '3f302bad08524ab6', '2026-12-20 11:35:00.360259+08');
INSERT INTO "public"."sys_audit_log" VALUES ('41733589c775f76fa89a87cf7d75588d', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'fae08dfc9d324db3', '2026-12-20 11:35:05.296029+08');
INSERT INTO "public"."sys_audit_log" VALUES ('56a2b888136012b2a7b10267a8622828', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 17, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'adc96e11d16e49c5', '2026-12-20 11:35:06.803157+08');
INSERT INTO "public"."sys_audit_log" VALUES ('3122b61174467cb3954cddbbfb651175', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'a6197a880938466d', '2026-12-20 11:35:07.430642+08');
INSERT INTO "public"."sys_audit_log" VALUES ('3cac4b82c43cdb06b1f9bb9051504e32', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'e7655d42428442bb', '2026-12-20 11:35:08.259043+08');
INSERT INTO "public"."sys_audit_log" VALUES ('bbdd0d354bb4dd8a23911092a4d12f81', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'b114c01fdeac4200', '2026-12-20 11:35:08.619323+08');
INSERT INTO "public"."sys_audit_log" VALUES ('7277c10cca8cc73b0b6e87f059234b98', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 8, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Loomy/2.0.2 Chrome/144.0.7559.236 Electron/40.8.2 Safari/537.36', NULL, '3ccf54b93a3043f4', '2026-12-20 11:42:00.156739+08');
INSERT INTO "public"."sys_audit_log" VALUES ('68786eb6bf275b9ee41bba6b8e038de3', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"deviceManager","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '806d1997f6e2497f', '2026-12-20 11:51:31.109813+08');
INSERT INTO "public"."sys_audit_log" VALUES ('43dc809681bb6107489e43605c8bfbaa', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'd2c53e2fe16643a0', '2026-12-20 11:51:32.418893+08');
INSERT INTO "public"."sys_audit_log" VALUES ('adf4b3525b2bdff1e1c4e235bdd8165f', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 15, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'c92548448e7e4446', '2026-12-20 11:51:35.967274+08');
INSERT INTO "public"."sys_audit_log" VALUES ('3f9fb2f369fafffe6d31f93196ceb4e6', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientClinic","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 18, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '2131b236cb264764', '2026-12-20 11:51:36.898026+08');
INSERT INTO "public"."sys_audit_log" VALUES ('2c6c869221a1749a8a700c3da6f28052', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '5a5f4b6f36974ba9', '2026-12-20 11:51:38.25682+08');
INSERT INTO "public"."sys_audit_log" VALUES ('c15d329240a03210497a19b46ed444b0', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '88c8eae34dc3416d', '2026-12-20 11:51:39.443251+08');
INSERT INTO "public"."sys_audit_log" VALUES ('f3baa6bed36e5024534e12eb592dea26', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '67c4000427e34992', '2026-12-20 11:51:40.11547+08');
INSERT INTO "public"."sys_audit_log" VALUES ('66ec61f4995ad4f4914c58b5befbe40c', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientOutpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 10, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'd8396969beb04625', '2026-12-20 11:51:40.922167+08');
INSERT INTO "public"."sys_audit_log" VALUES ('713eb2d7494a3d3ee7878963775214c9', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 13, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '063a752e7cfb404f', '2026-12-20 11:51:41.508462+08');
INSERT INTO "public"."sys_audit_log" VALUES ('54372859a29c859ea4c120e5716528ed', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{"name":"z"},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 25, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '372f356263cc4837', '2026-12-20 12:23:40.369923+08');
INSERT INTO "public"."sys_audit_log" VALUES ('9216f5fc08552c2accf40a32306ea7be', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{"name":"zh"},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 11, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, 'dfb098c4d66d41e5', '2026-12-20 12:23:40.724985+08');
INSERT INTO "public"."sys_audit_log" VALUES ('1f903d7f2cd83c6663bd37298bb9ee99', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 14, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '948592a053304060', '2026-12-20 12:23:42.047004+08');
INSERT INTO "public"."sys_audit_log" VALUES ('6bf6afd6f6770774906461d3409d5ac5', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{"name":"张"},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 20, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '48b944d896f84931', '2026-12-20 12:23:48.242089+08');
INSERT INTO "public"."sys_audit_log" VALUES ('f267ea266faa73398c01d5a869c90780', 'oper', '分页查询', 'INSERT', 'LogicDataController.list', 'POST', '/api/sys/logicData/list', '{"req":{"code":"patientInpatient","pageNo":1,"pageSize":20,"params":{},"orderColumn":null,"orderDirection":null}}', NULL, 0, NULL, 12, '4b416db59873444c8c82eb5853539ce5', 'xtys', 'xtys', '7602aadd5f8a4f5fa64bb99c41f87611', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/159.0.0.0 Safari/537.36', NULL, '701418012ecd4b6c', '2026-12-20 12:23:50.394368+08');

-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_dict";
CREATE TABLE "public"."sys_dict" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "dict_name" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "dict_code" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "description" varchar(255) COLLATE "pg_catalog"."default",
  "type" int2 DEFAULT 0,
  "status" int2 NOT NULL DEFAULT 1,
  "default_item_id" varchar(32) COLLATE "pg_catalog"."default",
  "use_default" bool NOT NULL DEFAULT false,
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_dict"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_dict"."dict_name" IS '字典名称';
COMMENT ON COLUMN "public"."sys_dict"."dict_code" IS '字典编码';
COMMENT ON COLUMN "public"."sys_dict"."description" IS '描述/备注';
COMMENT ON COLUMN "public"."sys_dict"."type" IS '字典类型';
COMMENT ON COLUMN "public"."sys_dict"."status" IS '状态（1启用 0停用）';
COMMENT ON COLUMN "public"."sys_dict"."default_item_id" IS '默认项ID';
COMMENT ON COLUMN "public"."sys_dict"."use_default" IS '是否启用默认项';
COMMENT ON COLUMN "public"."sys_dict"."del_flag" IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN "public"."sys_dict"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_dict"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_dict"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_dict"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_dict" IS '数据字典';

-- ----------------------------
-- Records of sys_dict
-- ----------------------------
INSERT INTO "public"."sys_dict" VALUES ('d01orgcategory00000000000000001', '机构类型', 'org_category', '根机构/医院/科室/病区', 0, 1, NULL, 'f', 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict" VALUES ('d02apptype000000000000000000001', '应用端类型', 'app_type', '多端授权', 0, 1, NULL, 'f', 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict" VALUES ('d03userstatus000000000000000001', '用户状态', 'user_status', NULL, 0, 1, NULL, 'f', 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict" VALUES ('d04menutype00000000000000000001', '菜单类型', 'menu_type', NULL, 0, 1, NULL, 'f', 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict" VALUES ('d05sex0000000000000000000000001', '性别', 'sex', NULL, 0, 1, NULL, 'f', 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict" VALUES ('d06enablestatus0000000000000001', '启用状态', 'enable_status', NULL, 0, 1, NULL, 'f', 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict" VALUES ('d07usertype00000000000000000001', '用户类型', 'user_type', '如医生/治疗师/护士', 0, 1, NULL, 'f', 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict" VALUES ('d260c2f9ce4742d09070f84a4f1137c1', '设备类型', 'deviceType', '设备的类型', 0, 1, NULL, 'f', 0, 'admin', '2026-12-17 23:38:39.680626+08', 'admin', '2026-12-17 23:38:39.680626+08');

-- ----------------------------
-- Table structure for sys_dict_item
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_dict_item";
CREATE TABLE "public"."sys_dict_item" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "dict_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "item_text" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "item_value" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "description" varchar(255) COLLATE "pg_catalog"."default",
  "sort_order" int4 DEFAULT 0,
  "status" int2 NOT NULL DEFAULT 1,
  "org_id" varchar(32) COLLATE "pg_catalog"."default",
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_dict_item"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_dict_item"."dict_id" IS '字典ID';
COMMENT ON COLUMN "public"."sys_dict_item"."item_text" IS '显示文本';
COMMENT ON COLUMN "public"."sys_dict_item"."item_value" IS '存储值';
COMMENT ON COLUMN "public"."sys_dict_item"."description" IS '描述/备注';
COMMENT ON COLUMN "public"."sys_dict_item"."sort_order" IS '排序';
COMMENT ON COLUMN "public"."sys_dict_item"."status" IS '状态（1启用 0停用）';
COMMENT ON COLUMN "public"."sys_dict_item"."org_id" IS '所属机构ID';
COMMENT ON COLUMN "public"."sys_dict_item"."del_flag" IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN "public"."sys_dict_item"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_dict_item"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_dict_item"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_dict_item"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_dict_item" IS '数据字典项';

-- ----------------------------
-- Records of sys_dict_item
-- ----------------------------
INSERT INTO "public"."sys_dict_item" VALUES ('di00root000000000000000000000001', 'd01orgcategory00000000000000001', '根机构', 'root', NULL, 0, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di01hospital0000000000000000001', 'd01orgcategory00000000000000001', '医院', 'hospital', NULL, 1, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di02department00000000000000001', 'd01orgcategory00000000000000001', '科室', 'department', NULL, 2, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di03ward00000000000000000000001', 'd01orgcategory00000000000000001', '病区', 'ward', NULL, 3, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di05status100000000000000000001', 'd03userstatus000000000000000001', '正常', '1', NULL, 1, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di06status200000000000000000001', 'd03userstatus000000000000000001', '冻结', '2', NULL, 2, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di07menu00000000000000000000001', 'd04menutype00000000000000000001', '一级菜单', 'catalog', NULL, 1, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di08menu10000000000000000000001', 'd04menutype00000000000000000001', '子菜单', 'menu', NULL, 2, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di09menu20000000000000000000001', 'd04menutype00000000000000000001', '按钮', 'button', NULL, 3, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di10menu30000000000000000000001', 'd04menutype00000000000000000001', 'Tab', 'tab', NULL, 4, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di11menu100m0000000000000000001', 'd04menutype00000000000000000001', '分组', 'group', NULL, 5, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di15menulog00000000000000000001', 'd04menutype00000000000000000001', '逻辑菜单', 'logic', NULL, 6, 1, NULL, 0, 'system', '2026-12-17 17:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di12sex100000000000000000000001', 'd05sex0000000000000000000000001', '男', '1', NULL, 1, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di13sex200000000000000000000001', 'd05sex0000000000000000000000001', '女', '2', NULL, 2, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di14enable100000000000000000001', 'd06enablestatus0000000000000001', '启用', '1', NULL, 1, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di15enable000000000000000000001', 'd06enablestatus0000000000000001', '停用', '0', NULL, 2, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di16doctor000000000000000000001', 'd07usertype00000000000000000001', '医生', 'doctor', NULL, 1, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di17therapist000000000000000001', 'd07usertype00000000000000000001', '治疗师', 'therapist', NULL, 2, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di18nurse0000000000000000000001', 'd07usertype00000000000000000001', '护士', 'nurse', NULL, 3, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di19admin0000000000000000000001', 'd07usertype00000000000000000001', '管理员', 'admin', NULL, 4, 1, NULL, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_dict_item" VALUES ('di04webadmin0000000000000000001', 'd02apptype000000000000000000001', '后台管理', 'web_admin', NULL, 1, 1, NULL, 0, 'system', '2026-11-25 23:45:24+08', 'admin', '2026-12-10 21:52:35.012859+08');
INSERT INTO "public"."sys_dict_item" VALUES ('4433032623de4d6bbc7fb321bff0b03a', 'd02apptype000000000000000000001', '前台系统', 'web', NULL, 2, 1, NULL, 0, 'system', '2026-11-25 23:45:24+08', 'admin', '2026-12-10 21:52:51.654779+08');
INSERT INTO "public"."sys_dict_item" VALUES ('08c4da4bcb084a2795fcc6dc4872434e', 'd260c2f9ce4742d09070f84a4f1137c1', '采集器', 'collector', NULL, 0, 1, NULL, 0, 'admin', '2026-12-17 23:39:01.935459+08', 'admin', '2026-12-17 23:39:01.935459+08');
INSERT INTO "public"."sys_dict_item" VALUES ('1ad1e8008ff54a858840664a21e737bc', 'd260c2f9ce4742d09070f84a4f1137c1', '床垫', 'mattress', NULL, 0, 1, NULL, 0, 'admin', '2026-12-17 23:39:27.015417+08', 'admin', '2026-12-17 23:39:27.015417+08');
INSERT INTO "public"."sys_dict_item" VALUES ('di16menutabg0000000000000000001', 'd04menutype00000000000000000001', 'Tab容器', 'tabgroup', NULL, 7, 1, NULL, 0, 'system', '2026-12-18 11:23:10.728106+08', NULL, NULL);

-- ----------------------------
-- Table structure for sys_logic_menu
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_logic_menu";
CREATE TABLE "public"."sys_logic_menu" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "menu_id" varchar(32) COLLATE "pg_catalog"."default",
  "code" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "table_schema" varchar(63) COLLATE "pg_catalog"."default" NOT NULL,
  "table_name" varchar(63) COLLATE "pg_catalog"."default" NOT NULL,
  "pk_column" varchar(63) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'id'::character varying,
  "status" int2 NOT NULL DEFAULT 1,
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6),
  "buttons" text COLLATE "pg_catalog"."default",
  "fixed_filter" text COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."sys_logic_menu"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_logic_menu"."code" IS '菜单编码（唯一）';
COMMENT ON COLUMN "public"."sys_logic_menu"."table_schema" IS '数据来源schema';
COMMENT ON COLUMN "public"."sys_logic_menu"."table_name" IS '数据来源表名';
COMMENT ON COLUMN "public"."sys_logic_menu"."pk_column" IS '主键字段名';
COMMENT ON COLUMN "public"."sys_logic_menu"."status" IS '状态：1启用0停用';
COMMENT ON COLUMN "public"."sys_logic_menu"."buttons" IS '按钮配置JSON：查询/重置/新增/批量删除的显示与文本';
COMMENT ON COLUMN "public"."sys_logic_menu"."fixed_filter" IS '固定过滤条件JSON：查询/新增/编辑时强制注入，用于按固定维度拆分逻辑菜单';
COMMENT ON TABLE "public"."sys_logic_menu" IS '逻辑菜单定义（配置驱动的通用CRUD列表）';

-- ----------------------------
-- Records of sys_logic_menu
-- ----------------------------
INSERT INTO "public"."sys_logic_menu" VALUES ('a01logiccfg00000000000000000001', 'a01logicdev00000000000000000001', 'deviceManagerAdmin', 'biz', 'biz_devices', 'id', 1, 1, 'admin', '2026-12-18 16:12:43.2964+08', 'admin', '2026-12-18 17:51:13.692615+08', NULL, NULL);
INSERT INTO "public"."sys_logic_menu" VALUES ('8fcb5e0862b44f796632b8ff674dbc24', 'w02patabot0000000000000000000000', 'patientOutpatient', 'biz', 'biz_patients', 'id', 1, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', NULL, '{"patient_type":"outpatient"}');
INSERT INTO "public"."sys_logic_menu" VALUES ('f8156fe6380f4cf0a74f88daeb8fd655', '20ab455237c341cf824bf62725727e71', 'deviceManager', 'biz', 'biz_devices', 'id', 1, 0, 'admin', '2026-12-17 18:58:06.727023+08', 'admin', '2026-12-18 21:48:53.61173+08', NULL, NULL);
INSERT INTO "public"."sys_logic_menu" VALUES ('cff332d2a93681aaf2af4fb2260396ae', 'w02patabcl0000000000000000000000', 'patientClinic', 'biz', 'biz_patients', 'id', 1, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-19 14:35:34.99186+08', NULL, '{"patient_type":"clinic"}');
INSERT INTO "public"."sys_logic_menu" VALUES ('67628d7b4eed509f24a65a7bcb156633', 'w02patabin0000000000000000000000', 'patientInpatient', 'biz', 'biz_patients', 'id', 1, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-19 18:03:41.266179+08', NULL, '{"patient_type":"inpatient"}');

-- ----------------------------
-- Table structure for sys_logic_menu_column
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_logic_menu_column";
CREATE TABLE "public"."sys_logic_menu_column" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "menu_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "column_name" varchar(63) COLLATE "pg_catalog"."default" NOT NULL,
  "label" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "width" int4 DEFAULT 120,
  "align" varchar(16) COLLATE "pg_catalog"."default" DEFAULT 'left'::character varying,
  "render_type" varchar(24) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'text'::character varying,
  "dict_code" varchar(64) COLLATE "pg_catalog"."default",
  "relation_id" varchar(32) COLLATE "pg_catalog"."default",
  "visible" bool NOT NULL DEFAULT true,
  "sort_no" numeric(10,2) DEFAULT 0,
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6),
  "editable" bool NOT NULL DEFAULT false,
  "required" bool NOT NULL DEFAULT false,
  "form_widget" varchar(24) COLLATE "pg_catalog"."default" DEFAULT 'input'::character varying,
  "validate_rule" varchar(32) COLLATE "pg_catalog"."default",
  "form_max_length" int4,
  "custom_options" text COLLATE "pg_catalog"."default",
  "default_value" varchar(255) COLLATE "pg_catalog"."default",
  "value_generate" varchar(16) COLLATE "pg_catalog"."default" DEFAULT 'none'::character varying,
  "ref_schema" varchar(63) COLLATE "pg_catalog"."default",
  "ref_table" varchar(63) COLLATE "pg_catalog"."default",
  "ref_key" varchar(63) COLLATE "pg_catalog"."default",
  "ref_display" varchar(63) COLLATE "pg_catalog"."default",
  "virtual" bool NOT NULL DEFAULT false,
  "ref_column" varchar(63) COLLATE "pg_catalog"."default",
  "header_align" varchar(16) COLLATE "pg_catalog"."default",
  "display_style" varchar(16) COLLATE "pg_catalog"."default" DEFAULT 'text'::character varying,
  "style_config" text COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."sys_logic_menu_column"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."menu_id" IS '逻辑菜单ID';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."column_name" IS '物理字段名';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."label" IS '表头显示名';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."width" IS '列宽';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."align" IS '对齐方式';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."render_type" IS '渲染类型：text/number/date/datetime/dict/relation/image/tag';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."dict_code" IS '字典编码（render_type=dict时）';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."relation_id" IS '关联配置ID（关联表显示时）';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."visible" IS '是否显示';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."sort_no" IS '排序号';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."form_max_length" IS '表单最大长度（默认取数据库字段长度）';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."custom_options" IS '自定义选项JSON：[{label,value}]';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."default_value" IS '表单默认值（新增时预填）';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."value_generate" IS '新增时值生成策略：none/identity/uuid/snowflake';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."virtual" IS '是否虚拟列(关联名称列)';
COMMENT ON COLUMN "public"."sys_logic_menu_column"."ref_column" IS '虚拟列关联的源真实列名';
COMMENT ON TABLE "public"."sys_logic_menu_column" IS '逻辑菜单-列显示配置';

-- ----------------------------
-- Records of sys_logic_menu_column
-- ----------------------------
INSERT INTO "public"."sys_logic_menu_column" VALUES ('04c0c409b86cfae767e0257dd1d54a11', '8fcb5e0862b44f796632b8ff674dbc24', 'id', 'id', 120, 'left', 'number', NULL, NULL, 'f', 1.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'number', '', 64, NULL, NULL, 'snowflake', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('662996961cd7c7df73c25e61d12f00bc', '8fcb5e0862b44f796632b8ff674dbc24', 'name', '姓名', 110, 'left', 'text', NULL, NULL, 't', 2.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'input', '', 50, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('d1b261bc2c1ad3c1c5beae5eda1b5277', '8fcb5e0862b44f796632b8ff674dbc24', 'gender', '性别', 80, 'center', 'text', NULL, NULL, 't', 3.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'select', '', 10, '[{"label":"男","value":"男"},{"label":"女","value":"女"}]', NULL, 'custom', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'tag', '{"mapping":[{"value":"男","text":"男","color":"blue"},{"value":"女","text":"女","color":"pink"}]}');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('7bb4ce58e74ab063af69b562aa8be2e3', '8fcb5e0862b44f796632b8ff674dbc24', 'age', '年龄', 70, 'center', 'number', NULL, NULL, 't', 4.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'number', 'digits', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('7a55b616c961fd58599eb105d567bc26', '8fcb5e0862b44f796632b8ff674dbc24', 'medical_no', '病历号', 150, 'left', 'text', NULL, NULL, 't', 5.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 64, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('344a1f8078ce2c7037a240bb233559ac', '8fcb5e0862b44f796632b8ff674dbc24', 'dept', '科室', 120, 'left', 'text', NULL, NULL, 't', 6.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 100, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('42fb585a637c7fd4996a14662446a0b9', '8fcb5e0862b44f796632b8ff674dbc24', 'bed', '床位', 90, 'center', 'text', NULL, NULL, 't', 7.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('9ea20026a7584d2dae6f24ff9553fb2b', '8fcb5e0862b44f796632b8ff674dbc24', 'status', '状态', 100, 'center', 'text', NULL, NULL, 't', 8.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'select', '', 50, '[{"label":"住院中","value":"住院中"},{"label":"待手术","value":"待手术"},{"label":"已出院","value":"已出院"},{"label":"已接诊","value":"已接诊"},{"label":"待接诊","value":"待接诊"}]', NULL, 'custom', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'tag', '{"mapping":[{"value":"住院中","text":"住院中","color":"blue"},{"value":"待手术","text":"待手术","color":"orange"},{"value":"待接诊","text":"待接诊","color":"orange"},{"value":"已出院","text":"已出院","color":"green"},{"value":"已接诊","text":"已接诊","color":"green"}]}');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('4f13d07a4e16f2cd9fd952980d5a67fe', '8fcb5e0862b44f796632b8ff674dbc24', 'admit_date', '入院日期', 120, 'center', 'date', NULL, NULL, 't', 9.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'date', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('f45feaf1e1e23a841456e0b1cd0eb879', '8fcb5e0862b44f796632b8ff674dbc24', 'remark', '备注', 200, 'left', 'text', NULL, NULL, 'f', 10.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'textarea', '', 500, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('502977ad4d0cf93af1a832781bf043a9', '8fcb5e0862b44f796632b8ff674dbc24', 'create_by', '创建人', 120, 'left', 'text', NULL, NULL, 'f', 11.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('1dc0b07dd73e152c5430e74620822a17', '8fcb5e0862b44f796632b8ff674dbc24', 'create_time', '创建时间', 120, 'left', 'text', NULL, NULL, 'f', 12.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('1fb2ae8189e4e5075592726e5fbc275c', '8fcb5e0862b44f796632b8ff674dbc24', 'update_by', '更新人', 120, 'left', 'text', NULL, NULL, 'f', 13.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('f81806bd699f75bec964b3f23e97d1b5', '8fcb5e0862b44f796632b8ff674dbc24', 'update_time', '更新时间', 120, 'left', 'text', NULL, NULL, 'f', 14.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('97410ad00d9941c5a905323feda4f947', 'f8156fe6380f4cf0a74f88daeb8fd655', 'id', 'id', 120, 'left', 'number', NULL, NULL, 'f', 1.00, 0, 'admin', '2026-12-18 15:08:12+08', 'admin', '2026-12-18 15:08:12+08', 'f', 'f', 'number', '', 64, NULL, NULL, 'snowflake', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('e7de1b34daee40619c687deb1f5f019b', 'f8156fe6380f4cf0a74f88daeb8fd655', 'name', '设备名', 120, 'left', 'text', NULL, NULL, 't', 2.00, 0, 'admin', '2026-12-18 15:08:12+08', 'admin', '2026-12-18 15:08:12+08', 't', 'f', 'input', '', 64, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('7a3807975383449a93caa155d7a17e03', 'f8156fe6380f4cf0a74f88daeb8fd655', 'sn', '设备ID', 120, 'left', 'text', NULL, NULL, 't', 3.00, 0, 'admin', '2026-12-18 15:08:12+08', 'admin', '2026-12-18 15:08:12+08', 't', 't', 'input', '', 35, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('5d2f707870c94f6e80e674f28420ce74', 'f8156fe6380f4cf0a74f88daeb8fd655', 'type', '类型', 120, 'left', 'text', 'deviceType', NULL, 't', 4.00, 0, 'admin', '2026-12-18 15:08:12+08', 'admin', '2026-12-18 15:08:12+08', 't', 't', 'input', '', 100, NULL, NULL, 'dict', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('955368529dab465c80362cfa29afcd12', 'f8156fe6380f4cf0a74f88daeb8fd655', 'org_id', '机构ID', 120, 'left', 'text', NULL, NULL, 'f', 5.00, 0, 'admin', '2026-12-18 15:08:12+08', 'admin', '2026-12-18 15:08:12+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'current_org_id', 'public', 'sys_org', 'id', 'org_name', 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('e01eacf00f23455baf95c68448ee64f9', 'f8156fe6380f4cf0a74f88daeb8fd655', 'mac', 'MAC地址', 120, 'left', 'text', NULL, NULL, 't', 6.00, 0, 'admin', '2026-12-18 15:08:12+08', 'admin', '2026-12-18 15:08:12+08', 't', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('917f00dadf544ec7bba0711253c1f822', 'f8156fe6380f4cf0a74f88daeb8fd655', 'org_id__label', '机构名', 160, 'left', 'text', NULL, NULL, 't', 7.00, 0, 'admin', '2026-12-18 15:08:12+08', 'admin', '2026-12-18 15:08:12+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 't', 'org_id', NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('87257270f8e3464eac908c3184d1a4bd', 'f8156fe6380f4cf0a74f88daeb8fd655', 'extras', '额外信息', 120, 'left', 'text', NULL, NULL, 't', 8.00, 0, 'admin', '2026-12-18 15:08:12+08', 'admin', '2026-12-18 15:08:12+08', 't', 'f', 'textarea', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('276a8489f10f4c26b31cc3e1b5d51d61', 'f8156fe6380f4cf0a74f88daeb8fd655', 'create_by', '创建人', 120, 'left', 'text', NULL, NULL, 'f', 9.00, 0, 'admin', '2026-12-18 15:08:12+08', 'admin', '2026-12-18 15:08:12+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('c15420e4f99442fe878735f995bff264', 'f8156fe6380f4cf0a74f88daeb8fd655', 'create_time', '创建时间', 120, 'left', 'text', NULL, NULL, 't', 10.00, 0, 'admin', '2026-12-18 15:08:12+08', 'admin', '2026-12-18 15:08:12+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('6f694fae53e448d3b1d64045c94eee20', 'f8156fe6380f4cf0a74f88daeb8fd655', 'update_by', '更新人', 120, 'left', 'text', NULL, NULL, 'f', 11.00, 0, 'admin', '2026-12-18 15:08:12+08', 'admin', '2026-12-18 15:08:12+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('af943b28b92544d6b201401d57db1148', 'f8156fe6380f4cf0a74f88daeb8fd655', 'update_time', '更新时间', 120, 'left', 'text', NULL, NULL, 'f', 12.00, 0, 'admin', '2026-12-18 15:08:12+08', 'admin', '2026-12-18 15:08:12+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('d427967627914a9eac1e9ab8611ed3ce', 'cff332d2a93681aaf2af4fb2260396ae', 'id', 'id', 120, 'left', 'number', NULL, NULL, 'f', 1.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'number', '', 64, NULL, NULL, 'snowflake', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('8154b93f187c4c1c9add8b958738b14a', 'cff332d2a93681aaf2af4fb2260396ae', 'name', '姓名', 110, 'left', 'text', NULL, NULL, 't', 2.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'input', '', 50, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('e88d796df621457db525ee2cb2d06992', 'cff332d2a93681aaf2af4fb2260396ae', 'gender', '性别', 80, 'center', 'text', NULL, NULL, 't', 3.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'select', '', 10, '[{"label":"男","value":"男"},{"label":"女","value":"女"}]', NULL, 'custom', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'tag', '{"mapping":[{"value":"男","text":"男","color":"blue"},{"value":"女","text":"女","color":"pink"}]}');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('7207cfd3d35e40d7b7dc80c249f15c1d', 'cff332d2a93681aaf2af4fb2260396ae', 'age', '年龄', 70, 'center', 'number', NULL, NULL, 't', 4.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'number', 'digits', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('41e62aac4d074302b24f676e44bc390d', 'cff332d2a93681aaf2af4fb2260396ae', 'medical_no', '病历号', 150, 'left', 'text', NULL, NULL, 't', 5.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 64, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('89c03d9e631f496cbe1d2b6c8c2f57e6', 'cff332d2a93681aaf2af4fb2260396ae', 'dept', '科室', 120, 'left', 'text', NULL, NULL, 't', 6.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 100, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('d073a5d9877646099e2908e0f173da80', 'cff332d2a93681aaf2af4fb2260396ae', 'bed', '床位', 90, 'center', 'text', NULL, NULL, 't', 7.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('a12a3047df054153be775b38c2e980cf', 'cff332d2a93681aaf2af4fb2260396ae', 'status', '状态', 100, 'center', 'text', NULL, NULL, 't', 8.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'select', '', 50, '[{"label":"住院中","value":"住院中"},{"label":"待手术","value":"待手术"},{"label":"已出院","value":"已出院"},{"label":"已接诊","value":"已接诊"},{"label":"待接诊","value":"待接诊"}]', NULL, 'custom', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'tag', '{"mapping":[{"value":"住院中","text":"住院中","color":"blue"},{"value":"待手术","text":"待手术","color":"orange"},{"value":"待接诊","text":"待接诊","color":"orange"},{"value":"已出院","text":"已出院","color":"green"},{"value":"已接诊","text":"已接诊","color":"green"}]}');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('8f54a124432046078b15eeb4d95d553c', 'cff332d2a93681aaf2af4fb2260396ae', 'admit_date', '入院日期', 120, 'center', 'date', NULL, NULL, 't', 9.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'date', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('b003f76ea71c484dae01da172f0013c3', 'cff332d2a93681aaf2af4fb2260396ae', 'remark', '备注', 200, 'left', 'text', NULL, NULL, 'f', 10.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'textarea', '', 500, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('bd323f76a79743029e18451c382f92c2', 'cff332d2a93681aaf2af4fb2260396ae', 'create_by', '创建人', 120, 'left', 'text', NULL, NULL, 'f', 11.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('e512deada56a461188c6e24ff1f865f4', 'cff332d2a93681aaf2af4fb2260396ae', 'create_time', '创建时间', 120, 'left', 'text', NULL, NULL, 't', 12.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('51d5868ca467490d9d9d1779a0901e0b', 'cff332d2a93681aaf2af4fb2260396ae', 'update_by', '更新人', 120, 'left', 'text', NULL, NULL, 'f', 13.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('cd42a3dfa7b74e79ac9835e8352e5f5d', 'cff332d2a93681aaf2af4fb2260396ae', 'update_time', '更新时间', 120, 'left', 'text', NULL, NULL, 'f', 14.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('aebc930ffffc4b958edd102178129d0e', 'cff332d2a93681aaf2af4fb2260396ae', 'patient_type', '患者类型', 120, 'left', 'text', NULL, NULL, 'f', 2.00, 0, 'admin', '2026-12-19 14:35:35.011547+08', 'admin', '2026-12-19 14:35:35.011547+08', 'f', 'f', 'input', '', 20, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('c60e587e789448b796394f579b3bac93', 'cff332d2a93681aaf2af4fb2260396ae', 'del_flag', '删除标记（0正常 1删除）', 120, 'left', 'number', NULL, NULL, 'f', 12.00, 0, 'admin', '2026-12-19 14:35:35.012548+08', 'admin', '2026-12-19 14:35:35.012548+08', 'f', 'f', 'number', '', 16, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('9ed5706ebdcf4b6b8a5e3fc0ccb02eba', '67628d7b4eed509f24a65a7bcb156633', 'id', 'id', 120, 'left', 'number', NULL, NULL, 'f', 1.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'number', '', 64, NULL, NULL, 'snowflake', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('244e405751b44a4b902af9c6886f189f', '67628d7b4eed509f24a65a7bcb156633', 'name', '姓名', 110, 'left', 'text', NULL, NULL, 't', 2.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'input', '', 50, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('d265c37451204a2c8c07333f7274c1c0', '67628d7b4eed509f24a65a7bcb156633', 'patient_type', '患者类型', 120, 'left', 'text', NULL, NULL, 'f', 2.00, 0, 'admin', '2026-12-19 14:32:06+08', 'admin', '2026-12-19 14:32:06+08', 'f', 'f', 'input', '', 20, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('89048483959b44d1a69985282eb94cde', '67628d7b4eed509f24a65a7bcb156633', 'gender', '性别', 80, 'center', 'text', NULL, NULL, 't', 3.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'select', '', 10, '[{"label":"男","value":"男"},{"label":"女","value":"女"}]', NULL, 'custom', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'tag', '{"mapping":[{"value":"男","text":"男","color":"blue"},{"value":"女","text":"女","color":"pink"}]}');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('c444965a2d9b4e1da07ed7382e5af570', '67628d7b4eed509f24a65a7bcb156633', 'age', '年龄', 70, 'center', 'number', NULL, NULL, 't', 4.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 't', 'number', 'digits', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('492c3f1d95d744b2a3a39236321abbb4', '67628d7b4eed509f24a65a7bcb156633', 'medical_no', '病历号', 150, 'left', 'text', NULL, NULL, 't', 5.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 64, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('a91b0736786c40cdb4aeb16c21d82324', '67628d7b4eed509f24a65a7bcb156633', 'dept', '科室', 120, 'left', 'text', NULL, NULL, 't', 6.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 100, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('db3bd1ad4025457a97c3049b26a6e002', '67628d7b4eed509f24a65a7bcb156633', 'bed', '床位', 90, 'center', 'text', NULL, NULL, 't', 7.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('3cb3c25f20d7400089c3853be492ba60', '67628d7b4eed509f24a65a7bcb156633', 'status', '状态', 100, 'center', 'text', NULL, NULL, 't', 8.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'select', '', 50, '[{"label":"住院中","value":"住院中"},{"label":"待手术","value":"待手术"},{"label":"已出院","value":"已出院"},{"label":"已接诊","value":"已接诊"},{"label":"待接诊","value":"待接诊"}]', NULL, 'custom', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'tag', '{"mapping":[{"value":"住院中","text":"住院中","color":"blue"},{"value":"待手术","text":"待手术","color":"orange"},{"value":"待接诊","text":"待接诊","color":"orange"},{"value":"已出院","text":"已出院","color":"green"},{"value":"已接诊","text":"已接诊","color":"green"}]}');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('1851b9b28e6f40f6b1b98027d4367b57', '67628d7b4eed509f24a65a7bcb156633', 'admit_date', '入院日期', 120, 'center', 'date', NULL, NULL, 't', 9.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'date', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('bfcc31fa0a33487eba1f0475ffc07158', '67628d7b4eed509f24a65a7bcb156633', 'remark', '备注', 200, 'left', 'text', NULL, NULL, 'f', 10.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 't', 'f', 'textarea', '', 500, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('9cd934a0ee8549ae96f7812cc814ec42', '67628d7b4eed509f24a65a7bcb156633', 'create_by', '创建人', 120, 'left', 'text', NULL, NULL, 'f', 11.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('35128ea7e35b4fd1b1f7ca8ef6b013b1', '67628d7b4eed509f24a65a7bcb156633', 'create_time', '创建时间', 120, 'left', 'text', NULL, NULL, 't', 12.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('817d281efb474fd7aba208274238fa0b', '67628d7b4eed509f24a65a7bcb156633', 'del_flag', '删除标记（0正常 1删除）', 120, 'left', 'number', NULL, NULL, 'f', 12.00, 0, 'admin', '2026-12-19 14:32:06+08', 'admin', '2026-12-19 14:32:06+08', 'f', 'f', 'number', '', 16, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('5c864e329a7540e0a90ca6a1002aa434', '67628d7b4eed509f24a65a7bcb156633', 'update_by', '更新人', 120, 'left', 'text', NULL, NULL, 'f', 13.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', 32, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');
INSERT INTO "public"."sys_logic_menu_column" VALUES ('ce81891da2064fd4af11c1b154c98a71', '67628d7b4eed509f24a65a7bcb156633', 'update_time', '更新时间', 120, 'left', 'text', NULL, NULL, 'f', 14.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08', 'f', 'f', 'input', '', NULL, NULL, NULL, 'manual', NULL, NULL, NULL, NULL, 'f', NULL, NULL, 'text', '[]');

-- ----------------------------
-- Table structure for sys_logic_menu_query
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_logic_menu_query";
CREATE TABLE "public"."sys_logic_menu_query" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "menu_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "column_name" varchar(63) COLLATE "pg_catalog"."default" NOT NULL,
  "label" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "widget" varchar(24) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'input'::character varying,
  "match_type" varchar(16) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'like'::character varying,
  "dict_code" varchar(64) COLLATE "pg_catalog"."default",
  "sort_no" numeric(10,2) DEFAULT 0,
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_logic_menu_query"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_logic_menu_query"."menu_id" IS '逻辑菜单ID';
COMMENT ON COLUMN "public"."sys_logic_menu_query"."column_name" IS '物理字段名';
COMMENT ON COLUMN "public"."sys_logic_menu_query"."label" IS '搜索框标签';
COMMENT ON COLUMN "public"."sys_logic_menu_query"."widget" IS '控件：input/select/date/date-range';
COMMENT ON COLUMN "public"."sys_logic_menu_query"."match_type" IS '匹配：like/eq/gt/gte/lt/lte/range';
COMMENT ON COLUMN "public"."sys_logic_menu_query"."dict_code" IS '字典编码（widget=select时）';
COMMENT ON COLUMN "public"."sys_logic_menu_query"."sort_no" IS '排序号';
COMMENT ON TABLE "public"."sys_logic_menu_query" IS '逻辑菜单-搜索条件配置';

-- ----------------------------
-- Records of sys_logic_menu_query
-- ----------------------------
INSERT INTO "public"."sys_logic_menu_query" VALUES ('38bdc96958ba41b44eada769d611c639', '8fcb5e0862b44f796632b8ff674dbc24', 'name', '姓名', 'input', 'like', NULL, 0.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08');
INSERT INTO "public"."sys_logic_menu_query" VALUES ('02dc1f209cc8da34ca634a5eeece7e62', '8fcb5e0862b44f796632b8ff674dbc24', 'medical_no', '病历号', 'input', 'like', NULL, 1.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08');
INSERT INTO "public"."sys_logic_menu_query" VALUES ('c82cc7781e4fb7ea69aae2304f799952', '8fcb5e0862b44f796632b8ff674dbc24', 'dept', '科室', 'input', 'like', NULL, 2.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08');
INSERT INTO "public"."sys_logic_menu_query" VALUES ('addc955ae2374915af50985870e5426a', 'f8156fe6380f4cf0a74f88daeb8fd655', 'sn', '设备ID', 'input', 'like', NULL, 0.00, 0, 'admin', '2026-12-17 23:47:25+08', 'admin', '2026-12-17 23:47:25+08');
INSERT INTO "public"."sys_logic_menu_query" VALUES ('f114cbcfc302439086993c14bd54781a', 'f8156fe6380f4cf0a74f88daeb8fd655', 'name', '设备名', 'input', 'like', NULL, 0.00, 0, 'admin', '2026-12-17 19:16:54+08', 'admin', '2026-12-17 19:16:54+08');
INSERT INTO "public"."sys_logic_menu_query" VALUES ('cc058a1173104f22ae82bc0a54eb2aef', 'f8156fe6380f4cf0a74f88daeb8fd655', 'type', '设备类型', 'select', 'eq', 'deviceType', 0.00, 0, 'admin', '2026-12-17 19:16:54+08', 'admin', '2026-12-17 19:16:54+08');
INSERT INTO "public"."sys_logic_menu_query" VALUES ('803ed22085e2476392743393d14c32f7', 'cff332d2a93681aaf2af4fb2260396ae', 'name', '姓名', 'input', 'like', NULL, 0.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08');
INSERT INTO "public"."sys_logic_menu_query" VALUES ('1e4eb17901ae4343bf0aff6a76f406a9', 'cff332d2a93681aaf2af4fb2260396ae', 'medical_no', '病历号', 'input', 'like', NULL, 1.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08');
INSERT INTO "public"."sys_logic_menu_query" VALUES ('ca105d2e63504d3fba65588ba2576e45', 'cff332d2a93681aaf2af4fb2260396ae', 'dept', '科室', 'input', 'like', NULL, 2.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08');
INSERT INTO "public"."sys_logic_menu_query" VALUES ('aa3a44b1a5984c7a8ef53638e195a61b', '67628d7b4eed509f24a65a7bcb156633', 'name', '姓名', 'input', 'like', NULL, 0.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08');
INSERT INTO "public"."sys_logic_menu_query" VALUES ('6fe56dfe66aa41afbd09b658509781ef', '67628d7b4eed509f24a65a7bcb156633', 'medical_no', '病历号', 'input', 'like', NULL, 1.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08');
INSERT INTO "public"."sys_logic_menu_query" VALUES ('f63e22c73faa404fa47e32501d6d6a05', '67628d7b4eed509f24a65a7bcb156633', 'dept', '科室', 'input', 'like', NULL, 2.00, 0, 'admin', '2026-12-18 19:40:00+08', 'admin', '2026-12-18 19:40:00+08');

-- ----------------------------
-- Table structure for sys_login_log
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_login_log";
CREATE TABLE "public"."sys_login_log" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "username" varchar(64) COLLATE "pg_catalog"."default",
  "ip" varchar(64) COLLATE "pg_catalog"."default",
  "location" varchar(100) COLLATE "pg_catalog"."default",
  "browser" varchar(64) COLLATE "pg_catalog"."default",
  "os" varchar(64) COLLATE "pg_catalog"."default",
  "login_type" varchar(16) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'login'::character varying,
  "status" int2 NOT NULL DEFAULT 0,
  "msg" varchar(500) COLLATE "pg_catalog"."default",
  "trace_id" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now()
)
;

-- ----------------------------
-- Records of sys_login_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_oper_log
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_oper_log";
CREATE TABLE "public"."sys_oper_log" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "title" varchar(100) COLLATE "pg_catalog"."default" NOT NULL DEFAULT ''::character varying,
  "business_type" varchar(20) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'OTHER'::character varying,
  "method" varchar(200) COLLATE "pg_catalog"."default",
  "request_method" varchar(10) COLLATE "pg_catalog"."default",
  "oper_url" varchar(500) COLLATE "pg_catalog"."default",
  "oper_ip" varchar(64) COLLATE "pg_catalog"."default",
  "oper_location" varchar(100) COLLATE "pg_catalog"."default",
  "oper_param" text COLLATE "pg_catalog"."default",
  "json_result" text COLLATE "pg_catalog"."default",
  "status" int2 NOT NULL DEFAULT 0,
  "error_msg" text COLLATE "pg_catalog"."default",
  "cost_time" int8 NOT NULL DEFAULT 0,
  "oper_id" varchar(32) COLLATE "pg_catalog"."default",
  "oper_name" varchar(50) COLLATE "pg_catalog"."default",
  "org_id" varchar(32) COLLATE "pg_catalog"."default",
  "user_agent" varchar(500) COLLATE "pg_catalog"."default",
  "trace_id" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now()
)
;

-- ----------------------------
-- Records of sys_oper_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_org
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_org";
CREATE TABLE "public"."sys_org" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "parent_id" varchar(32) COLLATE "pg_catalog"."default",
  "org_name" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "org_name_abbr" varchar(50) COLLATE "pg_catalog"."default",
  "org_category" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "org_code" varchar(64) COLLATE "pg_catalog"."default",
  "code" varchar(64) COLLATE "pg_catalog"."default",
  "sort_order" int4 DEFAULT 0,
  "address" varchar(255) COLLATE "pg_catalog"."default",
  "mobile" varchar(20) COLLATE "pg_catalog"."default",
  "memo" varchar(255) COLLATE "pg_catalog"."default",
  "icon" varchar(255) COLLATE "pg_catalog"."default",
  "status" int2 NOT NULL DEFAULT 1,
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_org"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_org"."parent_id" IS '父机构ID';
COMMENT ON COLUMN "public"."sys_org"."org_name" IS '机构名称';
COMMENT ON COLUMN "public"."sys_org"."org_name_abbr" IS '机构简称';
COMMENT ON COLUMN "public"."sys_org"."org_category" IS '机构类型（字典）';
COMMENT ON COLUMN "public"."sys_org"."org_code" IS '机构编码';
COMMENT ON COLUMN "public"."sys_org"."code" IS '编码';
COMMENT ON COLUMN "public"."sys_org"."sort_order" IS '排序';
COMMENT ON COLUMN "public"."sys_org"."address" IS '地址';
COMMENT ON COLUMN "public"."sys_org"."mobile" IS '联系电话';
COMMENT ON COLUMN "public"."sys_org"."memo" IS '备注';
COMMENT ON COLUMN "public"."sys_org"."icon" IS '图标';
COMMENT ON COLUMN "public"."sys_org"."status" IS '状态（1启用 0停用）';
COMMENT ON COLUMN "public"."sys_org"."del_flag" IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN "public"."sys_org"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_org"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_org"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_org"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_org" IS '组织机构';

-- ----------------------------
-- Records of sys_org
-- ----------------------------
INSERT INTO "public"."sys_org" VALUES ('o01platform00000000000000000001', '0', '平台根机构', NULL, 'root', 'A001', NULL, 1, NULL, NULL, NULL, 'TeamOutlined', 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_org" VALUES ('33cea9dc5b6c44888b221d29dbddff36', 'o01platform00000000000000000001', '北京301医院', NULL, 'hospital', NULL, NULL, 0, NULL, NULL, NULL, 'MedicineBoxOutlined', 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_org" VALUES ('7602aadd5f8a4f5fa64bb99c41f87611', '33cea9dc5b6c44888b221d29dbddff36', '呼吸科', NULL, 'department', NULL, NULL, 0, NULL, NULL, NULL, 'ApartmentOutlined', 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_org" VALUES ('48c19cecb2f54126852fb6ccbb50e1e2', '7602aadd5f8a4f5fa64bb99c41f87611', '病区1', NULL, 'ward', NULL, NULL, 0, NULL, NULL, NULL, 'ApartmentOutlined', 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_org" VALUES ('ef5b17dbb7fe4d1a97403d520e82221d', 'o01platform00000000000000000001', '北京协和医院', '', 'hospital', 'B001', NULL, 0, '', '', '', 'MedicineBoxOutlined', 1, 0, 'admin', '2026-11-25 23:58:20.069387+08', 'admin', '2026-11-25 23:58:20.069387+08');
INSERT INTO "public"."sys_org" VALUES ('77439bd165fc4bdd9b0bafe11f138e60', 'ef5b17dbb7fe4d1a97403d520e82221d', '呼吸科', '', 'department', '', NULL, 0, '', '', '', 'ApartmentOutlined', 1, 0, 'admin', '2026-11-25 23:59:01.830012+08', 'admin', '2026-11-25 23:59:01.830012+08');

-- ----------------------------
-- Table structure for sys_org_permission
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_org_permission";
CREATE TABLE "public"."sys_org_permission" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "org_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "permission_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "data_rule_ids" varchar(500) COLLATE "pg_catalog"."default",
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_org_permission"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_org_permission"."org_id" IS '所属机构ID';
COMMENT ON COLUMN "public"."sys_org_permission"."permission_id" IS '权限ID';
COMMENT ON COLUMN "public"."sys_org_permission"."data_rule_ids" IS '数据规则ID集合';
COMMENT ON COLUMN "public"."sys_org_permission"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_org_permission"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_org_permission"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_org_permission"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_org_permission" IS '机构-权限授权';

-- ----------------------------
-- Records of sys_org_permission
-- ----------------------------

-- ----------------------------
-- Table structure for sys_org_role
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_org_role";
CREATE TABLE "public"."sys_org_role" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "org_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "role_name" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "role_code" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "description" varchar(255) COLLATE "pg_catalog"."default",
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_org_role"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_org_role"."org_id" IS '所属机构ID';
COMMENT ON COLUMN "public"."sys_org_role"."role_name" IS '角色名称';
COMMENT ON COLUMN "public"."sys_org_role"."role_code" IS '角色编码';
COMMENT ON COLUMN "public"."sys_org_role"."description" IS '描述/备注';
COMMENT ON COLUMN "public"."sys_org_role"."del_flag" IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN "public"."sys_org_role"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_org_role"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_org_role"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_org_role"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_org_role" IS '机构角色';

-- ----------------------------
-- Records of sys_org_role
-- ----------------------------

-- ----------------------------
-- Table structure for sys_org_role_permission
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_org_role_permission";
CREATE TABLE "public"."sys_org_role_permission" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "org_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "org_role_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "permission_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "data_rule_ids" varchar(500) COLLATE "pg_catalog"."default",
  "operate_date" timestamptz(6),
  "operate_ip" varchar(64) COLLATE "pg_catalog"."default",
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_org_role_permission"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_org_role_permission"."org_id" IS '所属机构ID';
COMMENT ON COLUMN "public"."sys_org_role_permission"."org_role_id" IS '机构角色ID';
COMMENT ON COLUMN "public"."sys_org_role_permission"."permission_id" IS '权限ID';
COMMENT ON COLUMN "public"."sys_org_role_permission"."data_rule_ids" IS '数据规则ID集合';
COMMENT ON COLUMN "public"."sys_org_role_permission"."operate_date" IS '操作时间';
COMMENT ON COLUMN "public"."sys_org_role_permission"."operate_ip" IS '操作IP';
COMMENT ON COLUMN "public"."sys_org_role_permission"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_org_role_permission"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_org_role_permission"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_org_role_permission"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_org_role_permission" IS '机构角色-权限授权';

-- ----------------------------
-- Records of sys_org_role_permission
-- ----------------------------

-- ----------------------------
-- Table structure for sys_org_role_user
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_org_role_user";
CREATE TABLE "public"."sys_org_role_user" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "user_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "org_role_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_org_role_user"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_org_role_user"."user_id" IS '用户ID';
COMMENT ON COLUMN "public"."sys_org_role_user"."org_role_id" IS '机构角色ID';
COMMENT ON COLUMN "public"."sys_org_role_user"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_org_role_user"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_org_role_user"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_org_role_user"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_org_role_user" IS '机构角色-用户关联';

-- ----------------------------
-- Records of sys_org_role_user
-- ----------------------------

-- ----------------------------
-- Table structure for sys_permission
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_permission";
CREATE TABLE "public"."sys_permission" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "parent_id" varchar(32) COLLATE "pg_catalog"."default",
  "name" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "perms" varchar(255) COLLATE "pg_catalog"."default",
  "perms_type" varchar(5) COLLATE "pg_catalog"."default",
  "icon" varchar(255) COLLATE "pg_catalog"."default",
  "component" varchar(200) COLLATE "pg_catalog"."default",
  "component_name" varchar(100) COLLATE "pg_catalog"."default",
  "url" varchar(255) COLLATE "pg_catalog"."default",
  "redirect" varchar(255) COLLATE "pg_catalog"."default",
  "sort_no" numeric(10,2) DEFAULT 0,
  "menu_type" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "target_app" varchar(32) COLLATE "pg_catalog"."default" DEFAULT 'all'::character varying,
  "is_leaf" bool DEFAULT false,
  "is_route" bool DEFAULT true,
  "keep_alive" bool DEFAULT true,
  "hidden" bool DEFAULT false,
  "hide_tab" bool DEFAULT false,
  "always_show" bool DEFAULT true,
  "internal_or_external" bool DEFAULT false,
  "description" varchar(255) COLLATE "pg_catalog"."default",
  "rule_flag" int2 DEFAULT 0,
  "status" int2 DEFAULT 1,
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_permission"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_permission"."parent_id" IS '父级ID';
COMMENT ON COLUMN "public"."sys_permission"."name" IS '名称';
COMMENT ON COLUMN "public"."sys_permission"."perms" IS '权限标识';
COMMENT ON COLUMN "public"."sys_permission"."perms_type" IS '权限类型';
COMMENT ON COLUMN "public"."sys_permission"."icon" IS '图标';
COMMENT ON COLUMN "public"."sys_permission"."component" IS '前端组件';
COMMENT ON COLUMN "public"."sys_permission"."component_name" IS '组件名称';
COMMENT ON COLUMN "public"."sys_permission"."url" IS '路由地址';
COMMENT ON COLUMN "public"."sys_permission"."redirect" IS '重定向';
COMMENT ON COLUMN "public"."sys_permission"."sort_no" IS '排序';
COMMENT ON COLUMN "public"."sys_permission"."menu_type" IS '菜单类型（目录/菜单/按钮/页签）';
COMMENT ON COLUMN "public"."sys_permission"."target_app" IS '归属端';
COMMENT ON COLUMN "public"."sys_permission"."is_leaf" IS '是否叶子节点';
COMMENT ON COLUMN "public"."sys_permission"."is_route" IS '是否路由';
COMMENT ON COLUMN "public"."sys_permission"."keep_alive" IS '是否缓存';
COMMENT ON COLUMN "public"."sys_permission"."hidden" IS '是否隐藏';
COMMENT ON COLUMN "public"."sys_permission"."hide_tab" IS '是否隐藏标签';
COMMENT ON COLUMN "public"."sys_permission"."always_show" IS '是否常显';
COMMENT ON COLUMN "public"."sys_permission"."internal_or_external" IS '内外部（内链/外链/iframe）';
COMMENT ON COLUMN "public"."sys_permission"."description" IS '描述/备注';
COMMENT ON COLUMN "public"."sys_permission"."rule_flag" IS '是否数据规则';
COMMENT ON COLUMN "public"."sys_permission"."status" IS '状态（1启用 0停用）';
COMMENT ON COLUMN "public"."sys_permission"."del_flag" IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN "public"."sys_permission"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_permission"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_permission"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_permission"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_permission" IS '菜单/权限（含按钮、页签）';

-- ----------------------------
-- Records of sys_permission
-- ----------------------------
INSERT INTO "public"."sys_permission" VALUES ('p02org0000000000000000000000001', 'p01system0000000000000000000001', '机构管理', NULL, NULL, 'cluster', 'system/OrgList', NULL, '/system/org', NULL, 1.00, 'menu', 'web_admin', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p03user000000000000000000000001', 'p01system0000000000000000000001', '用户管理', NULL, NULL, 'user', 'system/UserList', NULL, '/system/user', NULL, 2.00, 'menu', 'web_admin', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p04role000000000000000000000001', 'p01system0000000000000000000001', '角色管理', NULL, NULL, 'team', 'system/RoleList', NULL, '/system/role', NULL, 3.00, 'menu', 'web_admin', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p05menu000000000000000000000001', 'p01system0000000000000000000001', '菜单管理', NULL, NULL, 'menu', 'system/PermissionList', NULL, '/system/permission', NULL, 4.00, 'menu', 'web_admin', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p06dict000000000000000000000001', 'p01system0000000000000000000001', '字典管理', NULL, NULL, 'book', 'system/DictList', NULL, '/system/dict', NULL, 5.00, 'menu', 'web_admin', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p08job0000000000000000000000001', 'p01system0000000000000000000001', '调度任务', NULL, NULL, 'schedule', 'system/JobList', NULL, '/system/job', NULL, 6.00, 'menu', 'web_admin', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p07recycle000000000000000000001', 'p01system0000000000000000000001', '数据回收站', NULL, NULL, 'delete', 'system/RecycleList', NULL, '/system/recycle', NULL, 100.00, 'menu', 'web_admin', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p03useradd000000000000000000001', 'p03user000000000000000000000001', '新增用户', 'sys:user:add', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p03useredit00000000000000000001', 'p03user000000000000000000000001', '编辑用户', 'sys:user:edit', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p03userdel000000000000000000001', 'p03user000000000000000000000001', '删除用户', 'sys:user:delete', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p04roleauth00000000000000000001', 'p04role000000000000000000000001', '角色授权', 'sys:role:auth', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p06dictadd000000000000000000001', 'p06dict000000000000000000000001', '新增字典', 'sys:dict:add', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p06dictedit00000000000000000001', 'p06dict000000000000000000000001', '编辑字典', 'sys:dict:edit', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p06dictdel000000000000000000001', 'p06dict000000000000000000000001', '删除字典', 'sys:dict:delete', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p06dictdefault000000000000000001', 'p06dict000000000000000000000001', '设置默认项', 'sys:dict:default', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-12-16 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p07restore000000000000000000001', 'p07recycle000000000000000000001', '还原数据', 'sys:recycle:restore', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p08jobadd0000000000000000000001', 'p08job0000000000000000000000001', '新增任务', 'sys:job:add', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p08jobedit000000000000000000001', 'p08job0000000000000000000000001', '编辑任务', 'sys:job:edit', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p08jobdel0000000000000000000001', 'p08job0000000000000000000000001', '删除任务', 'sys:job:delete', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p08jobrun0000000000000000000001', 'p08job0000000000000000000000001', '执行一次', 'sys:job:run', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p08jobpause00000000000000000001', 'p08job0000000000000000000000001', '启停任务', 'sys:job:status', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('w00frontsys000000000000000000000', NULL, '前端系统', NULL, NULL, 'appstore', 'RouteView', NULL, '/web', NULL, 0.00, 'catalog', 'web', 'f', 'f', 't', 't', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('w01home0000000000000000000000000', 'w00frontsys000000000000000000000', '首页', NULL, NULL, 'home', 'home/Home', NULL, '/', NULL, 1.00, 'menu', 'web', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('w02patabot0000000000000000000000', 'w02patient0000000000000000000000', '出院患者', 'sys:logic:patientOutpatient', NULL, NULL, 'logic/LogicDataView', NULL, '/logic/patientOutpatient', NULL, 2.00, 'logic', 'web', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-27 00:00:00+08', 'admin', '2026-12-18 19:40:00+08');
INSERT INTO "public"."sys_permission" VALUES ('p01system0000000000000000000001', NULL, '系统管理', NULL, NULL, 'setting', 'RouteView', NULL, '/system', NULL, 1.00, 'catalog', 'web_admin', 'f', 'f', 't', 't', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p09file0000000000000000000000001', 'p01system0000000000000000000001', '文件管理', NULL, NULL, 'folder', 'file/FileManager', NULL, '/file', NULL, 7.00, 'menu', 'web_admin', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-12-10 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p09auditlog000000000000000000000', 'p01system0000000000000000000001', '审计日志', NULL, NULL, 'file-search', 'system/AuditLogList', NULL, '/system/log', NULL, 8.00, 'menu', 'web_admin', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-12-11 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p10table000000000000000000000001', 'p01system0000000000000000000001', '数据库管理', NULL, NULL, 'DatabaseOutlined', 'system/DatabaseManager', NULL, '/system/database', NULL, 9.00, 'menu', 'web_admin', 't', 't', 't', 'f', 'f', 't', 'f', '数据库与数据表管理（当前：数据表 Tab）', 0, 1, 0, 'system', '2026-12-17 13:43:25+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p11fieldpreset000000000000000000', 'p10table000000000000000000000001', '新建表默认字段', 'sys:dyntable:tab:fieldpreset', NULL, NULL, NULL, NULL, '/system/database?tab=field-presets', NULL, 1.00, 'tab', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', '新建表默认字段 Tab（可单独授权）', 0, 1, 0, 'system', '2026-12-17 15:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p12datatable00000000000000000000', 'p10table000000000000000000000001', '数据表', 'sys:dyntable:tab:table', NULL, NULL, NULL, NULL, '/system/database?tab=tables', NULL, 0.00, 'tab', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', '数据表 Tab（可单独授权）', 0, 1, 0, 'system', '2026-12-17 15:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p09auditdel000000000000000000000', 'p09auditlog000000000000000000000', '删除审计日志', 'sys:log:remove', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-12-11 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p09auditcln000000000000000000000', 'p09auditlog000000000000000000000', '清空审计日志', 'sys:log:clean', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-12-11 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('a01logicdev00000000000000000001', 'p01system0000000000000000000001', '设备管理', 'sys:logic:deviceManagerAdmin', NULL, 'filedesk:898aa4cda03440f1bd02e35eee3c252a', 'logic/LogicDataView', NULL, '/logic/deviceManagerAdmin', NULL, 3.00, 'logic', 'web_admin', 'f', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 1, 'admin', '2026-12-18 16:12:43.2964+08', 'admin', '2026-12-18 17:51:13.591179+08');
INSERT INTO "public"."sys_permission" VALUES ('w02patient0000000000000000000000', 'w00frontsys000000000000000000000', '患者管理', NULL, NULL, 'user', 'system/TabGroupView', NULL, 'patient', NULL, 2.00, 'tabgroup', 'web', 'f', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-27 00:00:00+08', 'admin', '2026-12-19 21:37:47.957085+08');
INSERT INTO "public"."sys_permission" VALUES ('w02patabcl0000000000000000000000', 'w02patient0000000000000000000000', '门诊患者', 'sys:logic:patientClinic', NULL, NULL, 'logic/LogicDataView', NULL, '/logic/patientClinic', NULL, 3.00, 'logic', 'web', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-27 00:00:00+08', 'admin', '2026-12-19 14:35:34.947846+08');
INSERT INTO "public"."sys_permission" VALUES ('w02patabin0000000000000000000000', 'w02patient0000000000000000000000', '住院患者', 'sys:logic:patientInpatient', NULL, NULL, 'logic/LogicDataView', NULL, '/logic/patientInpatient', NULL, 1.00, 'logic', 'web', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-27 00:00:00+08', 'admin', '2026-12-19 18:03:41.228166+08');
INSERT INTO "public"."sys_permission" VALUES ('20ab455237c341cf824bf62725727e71', 'w00frontsys000000000000000000000', '设备管理', 'sys:logic:deviceManager', NULL, 'filedesk:d6325496e12b414b929d9f1ef8226da4', 'logic/LogicDataView', NULL, '/logic/deviceManager', NULL, 3.00, 'logic', 'web', 'f', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'admin', '2026-12-17 18:58:06.676409+08', 'admin', '2026-12-18 21:48:53.52764+08');

-- ----------------------------
-- Table structure for sys_permission_data_rule
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_permission_data_rule";
CREATE TABLE "public"."sys_permission_data_rule" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "permission_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "rule_name" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "rule_column" varchar(64) COLLATE "pg_catalog"."default",
  "rule_conditions" varchar(32) COLLATE "pg_catalog"."default",
  "rule_value" varchar(500) COLLATE "pg_catalog"."default",
  "status" int2 NOT NULL DEFAULT 1,
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_permission_data_rule"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_permission_data_rule"."permission_id" IS '权限ID';
COMMENT ON COLUMN "public"."sys_permission_data_rule"."rule_name" IS '规则名称';
COMMENT ON COLUMN "public"."sys_permission_data_rule"."rule_column" IS '规则字段';
COMMENT ON COLUMN "public"."sys_permission_data_rule"."rule_conditions" IS '规则条件';
COMMENT ON COLUMN "public"."sys_permission_data_rule"."rule_value" IS '规则值';
COMMENT ON COLUMN "public"."sys_permission_data_rule"."status" IS '状态（1启用 0停用）';
COMMENT ON COLUMN "public"."sys_permission_data_rule"."del_flag" IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN "public"."sys_permission_data_rule"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_permission_data_rule"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_permission_data_rule"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_permission_data_rule"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_permission_data_rule" IS '权限数据规则';

-- ----------------------------
-- Records of sys_permission_data_rule
-- ----------------------------

-- ----------------------------
-- Table structure for sys_quartz_job
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_quartz_job";
CREATE TABLE "public"."sys_quartz_job" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "job_name" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "job_group" varchar(64) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'DEFAULT'::character varying,
  "invoke_target" varchar(500) COLLATE "pg_catalog"."default" NOT NULL,
  "cron_expression" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "misfire_policy" int2 NOT NULL DEFAULT 0,
  "concurrent" int2 NOT NULL DEFAULT 1,
  "status" int2 NOT NULL DEFAULT 0,
  "parameter" varchar(500) COLLATE "pg_catalog"."default",
  "description" varchar(255) COLLATE "pg_catalog"."default",
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_quartz_job"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_quartz_job"."job_name" IS '任务名称';
COMMENT ON COLUMN "public"."sys_quartz_job"."job_group" IS '任务组';
COMMENT ON COLUMN "public"."sys_quartz_job"."invoke_target" IS '调用目标';
COMMENT ON COLUMN "public"."sys_quartz_job"."cron_expression" IS 'Cron表达式';
COMMENT ON COLUMN "public"."sys_quartz_job"."misfire_policy" IS '错过执行策略';
COMMENT ON COLUMN "public"."sys_quartz_job"."concurrent" IS '是否并发';
COMMENT ON COLUMN "public"."sys_quartz_job"."status" IS '状态（1启用 0停用）';
COMMENT ON COLUMN "public"."sys_quartz_job"."parameter" IS '参数';
COMMENT ON COLUMN "public"."sys_quartz_job"."description" IS '描述/备注';
COMMENT ON COLUMN "public"."sys_quartz_job"."del_flag" IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN "public"."sys_quartz_job"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_quartz_job"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_quartz_job"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_quartz_job"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_quartz_job" IS '定时任务';

-- ----------------------------
-- Records of sys_quartz_job
-- ----------------------------
INSERT INTO "public"."sys_quartz_job" VALUES ('998a1e8670a244faad003254a7810d0b', 'heartbeat', 'DEFAULT', 'sampleQuartzTask.heartbeat', '0/5 * * * * ?', 0, 1, 0, '', '', 1, 'admin', '2026-11-25 23:49:42.78177+08', 'admin', '2026-11-25 23:49:42.78177+08');
INSERT INTO "public"."sys_quartz_job" VALUES ('j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '0/5 * * * * ?', 0, 1, -1, NULL, '每10分钟打印一条日志，默认暂停', 0, 'system', '2026-11-25 23:45:24+08', 'admin', '2026-11-25 23:50:03.719756+08');

-- ----------------------------
-- Table structure for sys_quartz_job_log
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_quartz_job_log";
CREATE TABLE "public"."sys_quartz_job_log" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "job_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "job_name" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "job_group" varchar(64) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'DEFAULT'::character varying,
  "invoke_target" varchar(500) COLLATE "pg_catalog"."default" NOT NULL,
  "job_message" varchar(500) COLLATE "pg_catalog"."default",
  "status" int2 NOT NULL DEFAULT 0,
  "exception_info" text COLLATE "pg_catalog"."default",
  "start_time" timestamptz(6) NOT NULL,
  "end_time" timestamptz(6),
  "create_time" timestamptz(6) NOT NULL DEFAULT now()
)
;
COMMENT ON COLUMN "public"."sys_quartz_job_log"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_quartz_job_log"."job_id" IS '任务ID';
COMMENT ON COLUMN "public"."sys_quartz_job_log"."job_name" IS '任务名称';
COMMENT ON COLUMN "public"."sys_quartz_job_log"."job_group" IS '任务组';
COMMENT ON COLUMN "public"."sys_quartz_job_log"."invoke_target" IS '调用目标';
COMMENT ON COLUMN "public"."sys_quartz_job_log"."job_message" IS '执行消息';
COMMENT ON COLUMN "public"."sys_quartz_job_log"."status" IS '状态（1启用 0停用）';
COMMENT ON COLUMN "public"."sys_quartz_job_log"."exception_info" IS '异常信息';
COMMENT ON COLUMN "public"."sys_quartz_job_log"."start_time" IS '开始时间';
COMMENT ON COLUMN "public"."sys_quartz_job_log"."end_time" IS '结束时间';
COMMENT ON COLUMN "public"."sys_quartz_job_log"."create_time" IS '创建时间';
COMMENT ON TABLE "public"."sys_quartz_job_log" IS '定时任务执行日志';

-- ----------------------------
-- Records of sys_quartz_job_log
-- ----------------------------
INSERT INTO "public"."sys_quartz_job_log" VALUES ('26e8f0d080514a1eaf62ca24721c7af3', '998a1e8670a244faad003254a7810d0b', 'heartbeat', 'DEFAULT', 'sampleQuartzTask.heartbeat', 'heartbeat 执行成功，耗时 2 ms', 0, NULL, '2026-11-25 23:49:45.039302+08', '2026-11-25 23:49:45.041302+08', '2026-11-25 23:49:45.041302+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('c90c0e3b977546e49ccca96e2675d554', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:50:06.036066+08', '2026-11-25 23:50:06.036066+08', '2026-11-25 23:50:06.036066+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('816efc34f0994004ac506d6775ee5ef8', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:50:10.011795+08', '2026-11-25 23:50:10.011795+08', '2026-11-25 23:50:10.011795+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('22a35f4585884f688d3bf647e9f143b4', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:50:15.000917+08', '2026-11-25 23:50:15.001914+08', '2026-11-25 23:50:15.001914+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('256d16f8efac4d29900591d1f5e1db7f', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:50:20.001852+08', '2026-11-25 23:50:20.001852+08', '2026-11-25 23:50:20.001852+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('99bc38e123504107bbd46bf746a166be', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:50:25.001626+08', '2026-11-25 23:50:25.001626+08', '2026-11-25 23:50:25.001626+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('d09159bb000a45a49b7705bb5b9b965d', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:50:30.001293+08', '2026-11-25 23:50:30.001293+08', '2026-11-25 23:50:30.001293+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('71da1efcb437461da24a999b0a0604ce', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:50:35.000869+08', '2026-11-25 23:50:35.000869+08', '2026-11-25 23:50:35.000869+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('114a475fadd1480fae86e3b470adaf1a', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 2 ms', 0, NULL, '2026-11-25 23:51:10.009173+08', '2026-11-25 23:51:10.011173+08', '2026-11-25 23:51:10.011173+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('8bdd5f052d2f44baa5457a4288f581de', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:51:15.00205+08', '2026-11-25 23:51:15.00205+08', '2026-11-25 23:51:15.00205+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('698445e536e0462bbc48fe80d29aa3fc', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 6 ms', 0, NULL, '2026-11-25 23:51:20.004343+08', '2026-11-25 23:51:20.010344+08', '2026-11-25 23:51:20.010344+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('7f113bd143124bb4b5758a2e1c64a4cb', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 1 ms', 0, NULL, '2026-11-25 23:51:25.018113+08', '2026-11-25 23:51:25.019123+08', '2026-11-25 23:51:25.019123+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('b01077e0a0504aa29c302263bd0f051d', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:51:30.011234+08', '2026-11-25 23:51:30.011234+08', '2026-11-25 23:51:30.011234+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('b815c9dd794d42f0b3eec653f78e3bb8', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:51:35.017236+08', '2026-11-25 23:51:35.018236+08', '2026-11-25 23:51:35.018236+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('287129de566246b891cd17e0d901cfe1', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:51:40.005161+08', '2026-11-25 23:51:40.005161+08', '2026-11-25 23:51:40.006408+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('0207b9b1bc714fc39a9dc619b799d2e9', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:51:45.019581+08', '2026-11-25 23:51:45.019581+08', '2026-11-25 23:51:45.019581+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('b322a28b96e547adae073bfb45424d43', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:51:50.008154+08', '2026-11-25 23:51:50.009109+08', '2026-11-25 23:51:50.009109+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('3512eaaa665644e080e7ba33461f945d', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 1 ms', 0, NULL, '2026-11-25 23:51:55.003633+08', '2026-11-25 23:51:55.004922+08', '2026-11-25 23:51:55.004922+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('ff86eca3d9c34f3ca3b9998615b37c80', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:52:00.007243+08', '2026-11-25 23:52:00.007243+08', '2026-11-25 23:52:00.007243+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('bab6c10f83c94fbab5c67de50318e8de', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 1 ms', 0, NULL, '2026-11-25 23:52:05.013412+08', '2026-11-25 23:52:05.014413+08', '2026-11-25 23:52:05.014413+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('e13f8e8355a541cb8b152a817a1d5990', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:52:10.001271+08', '2026-11-25 23:52:10.001271+08', '2026-11-25 23:52:10.001271+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('47ec88d2896a489cb94dc3ec4a9dbaa1', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 1 ms', 0, NULL, '2026-11-25 23:52:15.000581+08', '2026-11-25 23:52:15.001583+08', '2026-11-25 23:52:15.001583+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('e007961b16984e9c8f5e2172ffb20cef', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:52:20.001128+08', '2026-11-25 23:52:20.001128+08', '2026-11-25 23:52:20.001128+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('e31fdb539e4342f2b1240190d3d12b1a', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:52:25.000304+08', '2026-11-25 23:52:25.000304+08', '2026-11-25 23:52:25.000304+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('dd1cb78ca04e4049aa6292d1461fd2fb', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 1 ms', 0, NULL, '2026-11-25 23:52:30.010366+08', '2026-11-25 23:52:30.011373+08', '2026-11-25 23:52:30.011373+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('00c5ba74681e4745a7732083dd9ff548', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:52:35.009189+08', '2026-11-25 23:52:35.009189+08', '2026-11-25 23:52:35.009189+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('e38e529aae9d4bbc96389ec4810e59fb', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:52:40.00077+08', '2026-11-25 23:52:40.00077+08', '2026-11-25 23:52:40.00077+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('4ed5425ee62b4fcd8855697cba3a1c97', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:52:45.004263+08', '2026-11-25 23:52:45.004263+08', '2026-11-25 23:52:45.004263+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('81e65b5f765e44f8b1463bcce2e4fbf3', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:52:50.001207+08', '2026-11-25 23:52:50.001207+08', '2026-11-25 23:52:50.001207+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('1391bea1c34e436aa6d6841db0e155f8', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:52:55.000226+08', '2026-11-25 23:52:55.000226+08', '2026-11-25 23:52:55.000226+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('98a6a4c735594905ab2ba5c1ad60c61c', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:53:00.014721+08', '2026-11-25 23:53:00.014721+08', '2026-11-25 23:53:00.014721+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('70635efefef04bf49d97aee714d9c1a1', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:53:05.001579+08', '2026-11-25 23:53:05.001579+08', '2026-11-25 23:53:05.001579+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('071c6c29509944c6b58125147028f806', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:53:10.000678+08', '2026-11-25 23:53:10.000678+08', '2026-11-25 23:53:10.000678+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('ffc2286e2e3a42a388081f58bd47c070', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:53:15.006524+08', '2026-11-25 23:53:15.006524+08', '2026-11-25 23:53:15.006524+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('e18758d6feeb43e8aa3e6306325edfa0', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:53:20.001015+08', '2026-11-25 23:53:20.001015+08', '2026-11-25 23:53:20.001015+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('2e946c08d4154783be90c1c9be4c0a46', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:53:25.000796+08', '2026-11-25 23:53:25.000796+08', '2026-11-25 23:53:25.000796+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('94ca646fc3d3460b80c07d7e11d84bd6', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 1 ms', 0, NULL, '2026-11-25 23:53:30.009606+08', '2026-11-25 23:53:30.010617+08', '2026-11-25 23:53:30.010617+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('02a912caaa6548fdafa3819b7237a91a', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:53:35.001577+08', '2026-11-25 23:53:35.001577+08', '2026-11-25 23:53:35.001577+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('2cffacf35c5541789c359ecc926cd704', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:53:40.001767+08', '2026-11-25 23:53:40.001767+08', '2026-11-25 23:53:40.001767+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('1a525f3cad6b4369818d7dbd5f619f78', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:53:45.001634+08', '2026-11-25 23:53:45.001634+08', '2026-11-25 23:53:45.001634+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('3704214bcc93443daef719c2cfee6c4a', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:53:50.001641+08', '2026-11-25 23:53:50.001641+08', '2026-11-25 23:53:50.001641+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('7600a937658849179a3972654512780d', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:53:55.001779+08', '2026-11-25 23:53:55.001779+08', '2026-11-25 23:53:55.001779+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('b1d167383c594acea1e0b945be06cbcd', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:54:00.002532+08', '2026-11-25 23:54:00.002532+08', '2026-11-25 23:54:00.002532+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('00de845f31604a3e9412794fefd2e16b', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 0 ms', 0, NULL, '2026-11-25 23:54:05.000442+08', '2026-11-25 23:54:05.000442+08', '2026-11-25 23:54:05.000442+08');
INSERT INTO "public"."sys_quartz_job_log" VALUES ('1abee46f8544457987d4fcba2ddd34be', 'j01sample00000000000000000000001', '示例心跳任务', 'DEFAULT', 'sampleQuartzTask.heartbeat', '示例心跳任务 执行成功，耗时 1 ms', 0, NULL, '2026-11-25 23:54:10.01278+08', '2026-11-25 23:54:10.013867+08', '2026-11-25 23:54:10.013867+08');

-- ----------------------------
-- Table structure for sys_recycle_archive
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_recycle_archive";
CREATE TABLE "public"."sys_recycle_archive" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "recycle_bin_id" varchar(32) COLLATE "pg_catalog"."default",
  "table_name" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "record_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "record_name" varchar(200) COLLATE "pg_catalog"."default",
  "org_id" varchar(32) COLLATE "pg_catalog"."default",
  "cascade_group" varchar(32) COLLATE "pg_catalog"."default",
  "deleted_by" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "deleted_by_name" varchar(50) COLLATE "pg_catalog"."default",
  "deleted_at" timestamptz(6) NOT NULL,
  "archived_at" timestamptz(6) NOT NULL DEFAULT now(),
  "snapshot_json" jsonb NOT NULL,
  "extra_json" jsonb,
  "restored_at" timestamptz(6),
  "restored_by" varchar(32) COLLATE "pg_catalog"."default"
)
;
COMMENT ON COLUMN "public"."sys_recycle_archive"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_recycle_archive"."recycle_bin_id" IS '回收站记录ID';
COMMENT ON COLUMN "public"."sys_recycle_archive"."table_name" IS '原表名';
COMMENT ON COLUMN "public"."sys_recycle_archive"."record_id" IS '原记录ID';
COMMENT ON COLUMN "public"."sys_recycle_archive"."record_name" IS '记录名称';
COMMENT ON COLUMN "public"."sys_recycle_archive"."org_id" IS '所属机构ID';
COMMENT ON COLUMN "public"."sys_recycle_archive"."cascade_group" IS '级联组';
COMMENT ON COLUMN "public"."sys_recycle_archive"."deleted_by" IS '删除人';
COMMENT ON COLUMN "public"."sys_recycle_archive"."deleted_by_name" IS '删除人名称';
COMMENT ON COLUMN "public"."sys_recycle_archive"."deleted_at" IS '删除时间';
COMMENT ON COLUMN "public"."sys_recycle_archive"."archived_at" IS '归档时间';
COMMENT ON COLUMN "public"."sys_recycle_archive"."snapshot_json" IS '数据快照';
COMMENT ON COLUMN "public"."sys_recycle_archive"."extra_json" IS '附加数据（JSON）';
COMMENT ON COLUMN "public"."sys_recycle_archive"."restored_at" IS '恢复时间';
COMMENT ON COLUMN "public"."sys_recycle_archive"."restored_by" IS '恢复人';
COMMENT ON TABLE "public"."sys_recycle_archive" IS '回收站超期归档';

-- ----------------------------
-- Records of sys_recycle_archive
-- ----------------------------

-- ----------------------------
-- Table structure for sys_recycle_bin
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_recycle_bin";
CREATE TABLE "public"."sys_recycle_bin" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "table_name" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "record_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "record_name" varchar(200) COLLATE "pg_catalog"."default",
  "org_id" varchar(32) COLLATE "pg_catalog"."default",
  "cascade_group" varchar(32) COLLATE "pg_catalog"."default",
  "deleted_by" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "deleted_by_name" varchar(50) COLLATE "pg_catalog"."default",
  "deleted_at" timestamptz(6) NOT NULL DEFAULT now(),
  "expire_at" timestamptz(6) NOT NULL,
  "status" int2 NOT NULL DEFAULT 0,
  "snapshot_json" jsonb NOT NULL,
  "extra_json" jsonb,
  "create_time" timestamptz(6) NOT NULL DEFAULT now()
)
;
COMMENT ON COLUMN "public"."sys_recycle_bin"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_recycle_bin"."table_name" IS '原表名';
COMMENT ON COLUMN "public"."sys_recycle_bin"."record_id" IS '原记录ID';
COMMENT ON COLUMN "public"."sys_recycle_bin"."record_name" IS '记录名称';
COMMENT ON COLUMN "public"."sys_recycle_bin"."org_id" IS '所属机构ID';
COMMENT ON COLUMN "public"."sys_recycle_bin"."cascade_group" IS '级联组';
COMMENT ON COLUMN "public"."sys_recycle_bin"."deleted_by" IS '删除人';
COMMENT ON COLUMN "public"."sys_recycle_bin"."deleted_by_name" IS '删除人名称';
COMMENT ON COLUMN "public"."sys_recycle_bin"."deleted_at" IS '删除时间';
COMMENT ON COLUMN "public"."sys_recycle_bin"."expire_at" IS '过期时间';
COMMENT ON COLUMN "public"."sys_recycle_bin"."status" IS '状态（1启用 0停用）';
COMMENT ON COLUMN "public"."sys_recycle_bin"."snapshot_json" IS '数据快照';
COMMENT ON COLUMN "public"."sys_recycle_bin"."extra_json" IS '附加数据（JSON）';
COMMENT ON COLUMN "public"."sys_recycle_bin"."create_time" IS '创建时间';
COMMENT ON TABLE "public"."sys_recycle_bin" IS '回收站';

-- ----------------------------
-- Records of sys_recycle_bin
-- ----------------------------
INSERT INTO "public"."sys_recycle_bin" VALUES ('622526417a0c432d8d508c8502e50247', 'sys_quartz_job', '998a1e8670a244faad003254a7810d0b', 'heartbeat', NULL, '9ef7384d832044d8a8575c5df8b22d73', 'u01admin00000000000000000000001', 'admin', '2026-11-25 23:49:48.395675+08', '2027-01-24 23:49:48.395675+08', 0, '{"id": "998a1e8670a244faad003254a7810d0b", "status": 0, "delFlag": 0, "jobName": "heartbeat", "createBy": "admin", "jobGroup": "DEFAULT", "updateBy": "admin", "parameter": "", "concurrent": 1, "createTime": "2026-11-25 23:49:42", "updateTime": "2026-11-25 23:49:42", "description": "", "invokeTarget": "sampleQuartzTask.heartbeat", "misfirePolicy": 0, "cronExpression": "0/5 * * * * ?"}', NULL, '2026-11-25 23:49:48.395675+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('27a198962f93436f9069e95e82b6b877', 'sys_permission', 'a01logicdev00000000000000000001', '设备管理', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.255387+08', '2027-02-16 18:17:11.255387+08', 0, '{"id": "a01logicdev00000000000000000001", "url": "/logic/deviceManagerAdmin", "icon": "filedesk:898aa4cda03440f1bd02e35eee3c252a", "name": "设备管理", "perms": "sys:logic:deviceManagerAdmin", "hidden": false, "isLeaf": false, "sortNo": 3.00, "status": 1, "delFlag": 0, "hideTab": false, "isRoute": true, "children": null, "createBy": "admin", "menuType": "logic", "parentId": "p01system0000000000000000000001", "redirect": null, "ruleFlag": 0, "updateBy": "admin", "component": "logic/LogicDataView", "keepAlive": true, "permsType": null, "targetApp": "web_admin", "alwaysShow": true, "createTime": "2026-12-18 16:12:43", "updateTime": "2026-12-18 17:51:13", "description": null, "componentName": null, "internalOrExternal": false}', NULL, '2026-12-18 18:17:11.255387+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('ff4877af550c4bd0bb03a0b56c4ecec3', 'sys_logic_menu', 'a01logiccfg00000000000000000001', '设备管理（数据配置）', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.263488+08', '2027-02-16 18:17:11.263488+08', 0, '{"id": "a01logiccfg00000000000000000001", "code": "deviceManagerAdmin", "menuId": "a01logicdev00000000000000000001", "status": 1, "buttons": null, "delFlag": 0, "createBy": "admin", "pkColumn": "id", "updateBy": "admin", "tableName": "biz_devices", "createTime": "2026-12-18 16:12:43", "updateTime": "2026-12-18 17:51:13", "tableSchema": "biz"}', NULL, '2026-12-18 18:17:11.263488+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('aa97a53c87914cf38309725ace645819', 'sys_logic_menu_column', '11d0fdd9574d4a24900c521a578a6b9a', 'id', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.265495+08', '2027-02-16 18:17:11.265495+08', 0, '{"id": "11d0fdd9574d4a24900c521a578a6b9a", "align": "left", "label": "id", "width": 120, "menuId": "a01logiccfg00000000000000000001", "refKey": null, "sortNo": 1.00, "delFlag": 0, "virtual": false, "visible": false, "createBy": "admin", "dictCode": null, "editable": false, "refTable": null, "required": false, "updateBy": "admin", "refColumn": null, "refSchema": null, "columnName": "id", "createTime": "2026-12-18 16:12:43", "formWidget": "number", "refDisplay": null, "renderType": "number", "updateTime": "2026-12-18 15:08:12", "headerAlign": null, "styleConfig": "[]", "defaultValue": null, "displayStyle": "text", "validateRule": "", "customOptions": null, "formMaxLength": 64, "valueGenerate": "snowflake"}', NULL, '2026-12-18 18:17:11.265495+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('ca23586866dd4d579286bb3bcf155193', 'sys_logic_menu_column', 'b0c163a729294889802a88141a7a3700', '设备名', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.268503+08', '2027-02-16 18:17:11.268503+08', 0, '{"id": "b0c163a729294889802a88141a7a3700", "align": "left", "label": "设备名", "width": 120, "menuId": "a01logiccfg00000000000000000001", "refKey": null, "sortNo": 2.00, "delFlag": 0, "virtual": false, "visible": true, "createBy": "admin", "dictCode": null, "editable": true, "refTable": null, "required": false, "updateBy": "admin", "refColumn": null, "refSchema": null, "columnName": "name", "createTime": "2026-12-18 16:12:43", "formWidget": "input", "refDisplay": null, "renderType": "text", "updateTime": "2026-12-18 15:08:12", "headerAlign": null, "styleConfig": "[]", "defaultValue": null, "displayStyle": "text", "validateRule": "", "customOptions": null, "formMaxLength": 64, "valueGenerate": "manual"}', NULL, '2026-12-18 18:17:11.268503+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('ef8c7083f3dc4f1cb6041e8a092aef79', 'sys_logic_menu_column', '6e96cc2879ee46e392b0c330fd95f2bf', '设备ID', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.270498+08', '2027-02-16 18:17:11.270498+08', 0, '{"id": "6e96cc2879ee46e392b0c330fd95f2bf", "align": "left", "label": "设备ID", "width": 120, "menuId": "a01logiccfg00000000000000000001", "refKey": null, "sortNo": 3.00, "delFlag": 0, "virtual": false, "visible": true, "createBy": "admin", "dictCode": null, "editable": true, "refTable": null, "required": true, "updateBy": "admin", "refColumn": null, "refSchema": null, "columnName": "sn", "createTime": "2026-12-18 16:12:43", "formWidget": "input", "refDisplay": null, "renderType": "text", "updateTime": "2026-12-18 15:08:12", "headerAlign": null, "styleConfig": "[]", "defaultValue": null, "displayStyle": "text", "validateRule": "", "customOptions": null, "formMaxLength": 35, "valueGenerate": "manual"}', NULL, '2026-12-18 18:17:11.270498+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('d0762b44597e4ffbae64f398381dd57d', 'sys_logic_menu_column', '6114d605020b4be59658da7375713294', '类型', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.273882+08', '2027-02-16 18:17:11.273882+08', 0, '{"id": "6114d605020b4be59658da7375713294", "align": "left", "label": "类型", "width": 120, "menuId": "a01logiccfg00000000000000000001", "refKey": null, "sortNo": 4.00, "delFlag": 0, "virtual": false, "visible": true, "createBy": "admin", "dictCode": "deviceType", "editable": true, "refTable": null, "required": true, "updateBy": "admin", "refColumn": null, "refSchema": null, "columnName": "type", "createTime": "2026-12-18 16:12:43", "formWidget": "input", "refDisplay": null, "renderType": "text", "updateTime": "2026-12-18 15:08:12", "headerAlign": null, "styleConfig": "[]", "defaultValue": null, "displayStyle": "text", "validateRule": "", "customOptions": null, "formMaxLength": 100, "valueGenerate": "dict"}', NULL, '2026-12-18 18:17:11.273882+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('5b12494bb1624f6b912bc02dfab5ce75', 'sys_logic_menu_column', '86581f3b4e5b44f18840c274bcfa24f9', '机构ID', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.2769+08', '2027-02-16 18:17:11.2769+08', 0, '{"id": "86581f3b4e5b44f18840c274bcfa24f9", "align": "left", "label": "机构ID", "width": 120, "menuId": "a01logiccfg00000000000000000001", "refKey": "id", "sortNo": 5.00, "delFlag": 0, "virtual": false, "visible": false, "createBy": "admin", "dictCode": null, "editable": false, "refTable": "sys_org", "required": false, "updateBy": "admin", "refColumn": null, "refSchema": "public", "columnName": "org_id", "createTime": "2026-12-18 16:12:43", "formWidget": "input", "refDisplay": "org_name", "renderType": "text", "updateTime": "2026-12-18 15:08:12", "headerAlign": null, "styleConfig": "[]", "defaultValue": null, "displayStyle": "text", "validateRule": "", "customOptions": null, "formMaxLength": 32, "valueGenerate": "current_org_id"}', NULL, '2026-12-18 18:17:11.2769+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('f8c4b18aa24d40d999674e07b7cf5f33', 'sys_logic_menu_column', '945befac59d34b4dbaf4963990cb5cb4', 'MAC地址', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.279889+08', '2027-02-16 18:17:11.279889+08', 0, '{"id": "945befac59d34b4dbaf4963990cb5cb4", "align": "left", "label": "MAC地址", "width": 120, "menuId": "a01logiccfg00000000000000000001", "refKey": null, "sortNo": 6.00, "delFlag": 0, "virtual": false, "visible": true, "createBy": "admin", "dictCode": null, "editable": true, "refTable": null, "required": false, "updateBy": "admin", "refColumn": null, "refSchema": null, "columnName": "mac", "createTime": "2026-12-18 16:12:43", "formWidget": "input", "refDisplay": null, "renderType": "text", "updateTime": "2026-12-18 15:08:12", "headerAlign": null, "styleConfig": "[]", "defaultValue": null, "displayStyle": "text", "validateRule": "", "customOptions": null, "formMaxLength": 32, "valueGenerate": "manual"}', NULL, '2026-12-18 18:17:11.279889+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('469424cbf1af4c4b81382d0cd88b7c8a', 'sys_logic_menu_column', '4cf967ac238442faba595c00df63ee52', '机构名', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.281901+08', '2027-02-16 18:17:11.281901+08', 0, '{"id": "4cf967ac238442faba595c00df63ee52", "align": "left", "label": "机构名", "width": 160, "menuId": "a01logiccfg00000000000000000001", "refKey": null, "sortNo": 7.00, "delFlag": 0, "virtual": true, "visible": true, "createBy": "admin", "dictCode": null, "editable": false, "refTable": null, "required": false, "updateBy": "admin", "refColumn": "org_id", "refSchema": null, "columnName": "org_id__label", "createTime": "2026-12-18 16:12:43", "formWidget": "input", "refDisplay": null, "renderType": "text", "updateTime": "2026-12-18 15:08:12", "headerAlign": null, "styleConfig": "[]", "defaultValue": null, "displayStyle": "text", "validateRule": "", "customOptions": null, "formMaxLength": null, "valueGenerate": "manual"}', NULL, '2026-12-18 18:17:11.281901+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('30041523521f45c0adbe494f6ea48364', 'sys_logic_menu_column', 'da5b82fbbcd44e4e8cda03cd2399d1b1', '额外信息', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.285892+08', '2027-02-16 18:17:11.285892+08', 0, '{"id": "da5b82fbbcd44e4e8cda03cd2399d1b1", "align": "left", "label": "额外信息", "width": 120, "menuId": "a01logiccfg00000000000000000001", "refKey": null, "sortNo": 8.00, "delFlag": 0, "virtual": false, "visible": true, "createBy": "admin", "dictCode": null, "editable": true, "refTable": null, "required": false, "updateBy": "admin", "refColumn": null, "refSchema": null, "columnName": "extras", "createTime": "2026-12-18 16:12:43", "formWidget": "textarea", "refDisplay": null, "renderType": "text", "updateTime": "2026-12-18 15:08:12", "headerAlign": null, "styleConfig": "[]", "defaultValue": null, "displayStyle": "text", "validateRule": "", "customOptions": null, "formMaxLength": null, "valueGenerate": "manual"}', NULL, '2026-12-18 18:17:11.285892+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('cf660e4c4f3540d68bf5a35ee7205018', 'sys_logic_menu_column', 'bc11f563d60f413b9e1f41278541786f', '创建人', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.288901+08', '2027-02-16 18:17:11.288901+08', 0, '{"id": "bc11f563d60f413b9e1f41278541786f", "align": "left", "label": "创建人", "width": 120, "menuId": "a01logiccfg00000000000000000001", "refKey": null, "sortNo": 9.00, "delFlag": 0, "virtual": false, "visible": false, "createBy": "admin", "dictCode": null, "editable": false, "refTable": null, "required": false, "updateBy": "admin", "refColumn": null, "refSchema": null, "columnName": "create_by", "createTime": "2026-12-18 16:12:43", "formWidget": "input", "refDisplay": null, "renderType": "text", "updateTime": "2026-12-18 15:08:12", "headerAlign": null, "styleConfig": "[]", "defaultValue": null, "displayStyle": "text", "validateRule": "", "customOptions": null, "formMaxLength": 32, "valueGenerate": "manual"}', NULL, '2026-12-18 18:17:11.288901+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('a59120ad30ee410bb7b9de3f87bf7083', 'sys_logic_menu_column', 'b392b279fc864a69a5ae20306a2dc86d', '创建时间', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.29089+08', '2027-02-16 18:17:11.29089+08', 0, '{"id": "b392b279fc864a69a5ae20306a2dc86d", "align": "left", "label": "创建时间", "width": 120, "menuId": "a01logiccfg00000000000000000001", "refKey": null, "sortNo": 10.00, "delFlag": 0, "virtual": false, "visible": true, "createBy": "admin", "dictCode": null, "editable": false, "refTable": null, "required": false, "updateBy": "admin", "refColumn": null, "refSchema": null, "columnName": "create_time", "createTime": "2026-12-18 16:12:43", "formWidget": "input", "refDisplay": null, "renderType": "text", "updateTime": "2026-12-18 15:08:12", "headerAlign": null, "styleConfig": "[]", "defaultValue": null, "displayStyle": "text", "validateRule": "", "customOptions": null, "formMaxLength": null, "valueGenerate": "manual"}', NULL, '2026-12-18 18:17:11.29089+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('0e71fa8c21f84dcd947d751ad2d58387', 'sys_logic_menu_column', 'eef0ac1040d1467b981507214e65fc18', '更新人', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.292891+08', '2027-02-16 18:17:11.292891+08', 0, '{"id": "eef0ac1040d1467b981507214e65fc18", "align": "left", "label": "更新人", "width": 120, "menuId": "a01logiccfg00000000000000000001", "refKey": null, "sortNo": 11.00, "delFlag": 0, "virtual": false, "visible": false, "createBy": "admin", "dictCode": null, "editable": false, "refTable": null, "required": false, "updateBy": "admin", "refColumn": null, "refSchema": null, "columnName": "update_by", "createTime": "2026-12-18 16:12:43", "formWidget": "input", "refDisplay": null, "renderType": "text", "updateTime": "2026-12-18 15:08:12", "headerAlign": null, "styleConfig": "[]", "defaultValue": null, "displayStyle": "text", "validateRule": "", "customOptions": null, "formMaxLength": 32, "valueGenerate": "manual"}', NULL, '2026-12-18 18:17:11.292891+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('079b6c838e5844dfaf0b1edc04a8a39c', 'sys_logic_menu_column', '6d46af7a6e8b46f5b1456877313b02f7', '更新时间', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.294905+08', '2027-02-16 18:17:11.294905+08', 0, '{"id": "6d46af7a6e8b46f5b1456877313b02f7", "align": "left", "label": "更新时间", "width": 120, "menuId": "a01logiccfg00000000000000000001", "refKey": null, "sortNo": 12.00, "delFlag": 0, "virtual": false, "visible": false, "createBy": "admin", "dictCode": null, "editable": false, "refTable": null, "required": false, "updateBy": "admin", "refColumn": null, "refSchema": null, "columnName": "update_time", "createTime": "2026-12-18 16:12:43", "formWidget": "input", "refDisplay": null, "renderType": "text", "updateTime": "2026-12-18 15:08:12", "headerAlign": null, "styleConfig": "[]", "defaultValue": null, "displayStyle": "text", "validateRule": "", "customOptions": null, "formMaxLength": null, "valueGenerate": "manual"}', NULL, '2026-12-18 18:17:11.294905+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('74f611cde612476cae24cc363142bcdf', 'sys_logic_menu_query', '6b1a3eb6f0a74b9199e8c7c37d147c43', '设备ID', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.29789+08', '2027-02-16 18:17:11.29789+08', 0, '{"id": "6b1a3eb6f0a74b9199e8c7c37d147c43", "label": "设备ID", "menuId": "a01logiccfg00000000000000000001", "sortNo": 0.00, "widget": "input", "delFlag": 0, "createBy": "admin", "dictCode": null, "updateBy": "admin", "matchType": "like", "columnName": "sn", "createTime": "2026-12-18 16:12:43", "updateTime": "2026-12-18 17:27:57"}', NULL, '2026-12-18 18:17:11.29789+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('5fd10811c20f47739c883ef5770fb67b', 'sys_logic_menu_query', '55e225266bec4b2d93737fe520369d33', '设备名', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.299892+08', '2027-02-16 18:17:11.299892+08', 0, '{"id": "55e225266bec4b2d93737fe520369d33", "label": "设备名", "menuId": "a01logiccfg00000000000000000001", "sortNo": 0.00, "widget": "input", "delFlag": 0, "createBy": "admin", "dictCode": null, "updateBy": "admin", "matchType": "like", "columnName": "name", "createTime": "2026-12-18 16:12:43", "updateTime": "2026-12-18 17:27:57"}', NULL, '2026-12-18 18:17:11.299892+08');
INSERT INTO "public"."sys_recycle_bin" VALUES ('a644152979f64b7380365eb7c2c6d467', 'sys_logic_menu_query', '5c92f4f2b1c74ffc845f1a2465b328cd', '设备类型', NULL, 'e3f3a8da6d3b42f396daa72015ad25da', 'u01admin00000000000000000000001', 'admin', '2026-12-18 18:17:11.302891+08', '2027-02-16 18:17:11.302891+08', 0, '{"id": "5c92f4f2b1c74ffc845f1a2465b328cd", "label": "设备类型", "menuId": "a01logiccfg00000000000000000001", "sortNo": 0.00, "widget": "select", "delFlag": 0, "createBy": "admin", "dictCode": "deviceType", "updateBy": "admin", "matchType": "eq", "columnName": "type", "createTime": "2026-12-18 16:12:43", "updateTime": "2026-12-18 17:27:57"}', NULL, '2026-12-18 18:17:11.302891+08');

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_role";
CREATE TABLE "public"."sys_role" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "role_name" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "role_code" varchar(64) COLLATE "pg_catalog"."default" NOT NULL,
  "description" varchar(255) COLLATE "pg_catalog"."default",
  "org_id" varchar(32) COLLATE "pg_catalog"."default",
  "scope_type" int2 NOT NULL DEFAULT 1,
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_role"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_role"."role_name" IS '角色名称';
COMMENT ON COLUMN "public"."sys_role"."role_code" IS '角色编码';
COMMENT ON COLUMN "public"."sys_role"."description" IS '描述/备注';
COMMENT ON COLUMN "public"."sys_role"."org_id" IS '所属机构ID';
COMMENT ON COLUMN "public"."sys_role"."scope_type" IS '作用范围';
COMMENT ON COLUMN "public"."sys_role"."del_flag" IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN "public"."sys_role"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_role"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_role"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_role"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_role" IS '角色';

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO "public"."sys_role" VALUES ('r01admin00000000000000000000001', '超级管理员', 'ROLE_ADMIN', '平台超级管理员角色', NULL, 0, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_role" VALUES ('e3ff123c48ae43b9a8f19e01cbcc0a3d', '前台角色', 'ROLE_WEB', '前台系统的角色', NULL, 0, 0, 'admin', '2026-12-10 22:00:53+08', 'admin', '2026-12-10 22:00:53+08');

-- ----------------------------
-- Table structure for sys_role_permission
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_role_permission";
CREATE TABLE "public"."sys_role_permission" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "role_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "permission_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "data_rule_ids" varchar(500) COLLATE "pg_catalog"."default",
  "target_app" varchar(64) COLLATE "pg_catalog"."default",
  "operate_date" timestamptz(6),
  "operate_ip" varchar(64) COLLATE "pg_catalog"."default",
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_role_permission"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_role_permission"."role_id" IS '角色ID';
COMMENT ON COLUMN "public"."sys_role_permission"."permission_id" IS '权限ID';
COMMENT ON COLUMN "public"."sys_role_permission"."data_rule_ids" IS '数据规则ID集合';
COMMENT ON COLUMN "public"."sys_role_permission"."target_app" IS '归属端';
COMMENT ON COLUMN "public"."sys_role_permission"."operate_date" IS '操作时间';
COMMENT ON COLUMN "public"."sys_role_permission"."operate_ip" IS '操作IP';
COMMENT ON COLUMN "public"."sys_role_permission"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_role_permission"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_role_permission"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_role_permission"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_role_permission" IS '角色-权限授权';

-- ----------------------------
-- Records of sys_role_permission
-- ----------------------------
INSERT INTO "public"."sys_role_permission" VALUES ('bca2c4948cd37a4a077db8fb04b32e01', 'r01admin00000000000000000000001', 'w00frontsys000000000000000000000', NULL, 'web', NULL, NULL, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('a84a9cd0e1fe93af341da8a90c7db613', 'r01admin00000000000000000000001', 'w01home0000000000000000000000000', NULL, 'web', NULL, NULL, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('fdf1143f34acec6016b78dd032ead6d4', 'r01admin00000000000000000000001', 'w02patient0000000000000000000000', NULL, 'web', NULL, NULL, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('f050d832527d7ad34daa641f4dc45b12', 'r01admin00000000000000000000001', 'w02patabin0000000000000000000000', NULL, 'web', NULL, NULL, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('2fdffd03ac5344075f25fe9039bbb40b', 'r01admin00000000000000000000001', 'w02patabot0000000000000000000000', NULL, 'web', NULL, NULL, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('72d834a5b5f18f3b7cb1afecb9e91455', 'r01admin00000000000000000000001', 'w02patabcl0000000000000000000000', NULL, 'web', NULL, NULL, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('9ea30f9c3a8b49aaa19b38382573600d', 'r01admin00000000000000000000001', 'w00frontsys000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.818512+08', 'admin', '2026-12-17 18:22:01.818512+08');
INSERT INTO "public"."sys_role_permission" VALUES ('8e9d4add493f4198818220e6d99b46e9', 'r01admin00000000000000000000001', 'w01home0000000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.818512+08', 'admin', '2026-12-17 18:22:01.818512+08');
INSERT INTO "public"."sys_role_permission" VALUES ('8c7a32f371614b4b9127453246835bf1', 'r01admin00000000000000000000001', 'w02patient0000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.818512+08', 'admin', '2026-12-17 18:22:01.818512+08');
INSERT INTO "public"."sys_role_permission" VALUES ('682a91d2058c444bae1ce0212d5d49a3', 'r01admin00000000000000000000001', 'w02patabin0000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.818512+08', 'admin', '2026-12-17 18:22:01.818512+08');
INSERT INTO "public"."sys_role_permission" VALUES ('ca43d6e9591148208e614d93d3e329b6', 'r01admin00000000000000000000001', 'w02patabot0000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.83364+08', 'admin', '2026-12-17 18:22:01.83364+08');
INSERT INTO "public"."sys_role_permission" VALUES ('6534fa2da9ef4a929a68f1235efccca8', 'r01admin00000000000000000000001', 'w02patabcl0000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.835138+08', 'admin', '2026-12-17 18:22:01.835138+08');
INSERT INTO "public"."sys_role_permission" VALUES ('b03e679967b148a58a3b1e0c645641aa', 'r01admin00000000000000000000001', 'p01system0000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.835138+08', 'admin', '2026-12-17 18:22:01.835138+08');
INSERT INTO "public"."sys_role_permission" VALUES ('99dc8e917c454a35addce25185720af3', 'r01admin00000000000000000000001', 'p02org0000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.835138+08', 'admin', '2026-12-17 18:22:01.835138+08');
INSERT INTO "public"."sys_role_permission" VALUES ('841d8e3a7ed242a18247974a83cca287', 'r01admin00000000000000000000001', 'p03user000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.835138+08', 'admin', '2026-12-17 18:22:01.835138+08');
INSERT INTO "public"."sys_role_permission" VALUES ('21d8686b6e1e4410b99a8b8998d93838', 'r01admin00000000000000000000001', 'p04role000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.835138+08', 'admin', '2026-12-17 18:22:01.835138+08');
INSERT INTO "public"."sys_role_permission" VALUES ('376cecfefbd34849a6de89aaa56bfd57', 'r01admin00000000000000000000001', 'p05menu000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.835138+08', 'admin', '2026-12-17 18:22:01.835138+08');
INSERT INTO "public"."sys_role_permission" VALUES ('f22ee4bd3b4b4bf482bc0d8be1076b70', 'r01admin00000000000000000000001', 'p06dict000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.835138+08', 'admin', '2026-12-17 18:22:01.835138+08');
INSERT INTO "public"."sys_role_permission" VALUES ('be411c3a32b94f7a888c0a936984dbc2', 'r01admin00000000000000000000001', 'p08job0000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.835138+08', 'admin', '2026-12-17 18:22:01.835138+08');
INSERT INTO "public"."sys_role_permission" VALUES ('77e8ea1d6bf34555b2b612831e8be83c', 'r01admin00000000000000000000001', 'p07recycle000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.850259+08', 'admin', '2026-12-17 18:22:01.850259+08');
INSERT INTO "public"."sys_role_permission" VALUES ('4b45bbf3af2b4bf8af5437f05026d5d9', 'r01admin00000000000000000000001', 'p03useradd000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.851897+08', 'admin', '2026-12-17 18:22:01.851897+08');
INSERT INTO "public"."sys_role_permission" VALUES ('cd54b2a518ca43cb8e28d0893b0641e1', 'r01admin00000000000000000000001', 'p03useredit00000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.851897+08', 'admin', '2026-12-17 18:22:01.851897+08');
INSERT INTO "public"."sys_role_permission" VALUES ('337a7bd1d60b4f539538ff4490a77e27', 'r01admin00000000000000000000001', 'p03userdel000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.851897+08', 'admin', '2026-12-17 18:22:01.851897+08');
INSERT INTO "public"."sys_role_permission" VALUES ('5c57655991994c839435601f8e3b38a7', 'r01admin00000000000000000000001', 'p04roleauth00000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.851897+08', 'admin', '2026-12-17 18:22:01.851897+08');
INSERT INTO "public"."sys_role_permission" VALUES ('73575ded2ee844ffaf73ef04fb7519dc', 'r01admin00000000000000000000001', 'p06dictadd000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.851897+08', 'admin', '2026-12-17 18:22:01.851897+08');
INSERT INTO "public"."sys_role_permission" VALUES ('47970980e91f4c2891f226759b3b3372', 'r01admin00000000000000000000001', 'p06dictedit00000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.851897+08', 'admin', '2026-12-17 18:22:01.851897+08');
INSERT INTO "public"."sys_role_permission" VALUES ('c5a5b88fd3be4406ae69344926d55414', 'r01admin00000000000000000000001', 'p06dictdel000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.851897+08', 'admin', '2026-12-17 18:22:01.851897+08');
INSERT INTO "public"."sys_role_permission" VALUES ('e0303b28044a4085958ea96dce542c29', 'r01admin00000000000000000000001', 'p06dictdefault000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.866956+08', 'admin', '2026-12-17 18:22:01.866956+08');
INSERT INTO "public"."sys_role_permission" VALUES ('d44c9462e6a44e0cbca4334a52846110', 'r01admin00000000000000000000001', 'p07restore000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.868542+08', 'admin', '2026-12-17 18:22:01.868542+08');
INSERT INTO "public"."sys_role_permission" VALUES ('7b6bd41dcce14c6bafba806d8fd0766e', 'r01admin00000000000000000000001', 'p08jobadd0000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.868542+08', 'admin', '2026-12-17 18:22:01.868542+08');
INSERT INTO "public"."sys_role_permission" VALUES ('f7aa34726f774f078974edeef53ef536', 'r01admin00000000000000000000001', 'p08jobedit000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.868542+08', 'admin', '2026-12-17 18:22:01.868542+08');
INSERT INTO "public"."sys_role_permission" VALUES ('6fb3227274324d28ae04561740f377fa', 'r01admin00000000000000000000001', 'p08jobdel0000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.868542+08', 'admin', '2026-12-17 18:22:01.868542+08');
INSERT INTO "public"."sys_role_permission" VALUES ('0c31d0efb24345d59ba005ca4f50ed2d', 'r01admin00000000000000000000001', 'p08jobrun0000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.868542+08', 'admin', '2026-12-17 18:22:01.868542+08');
INSERT INTO "public"."sys_role_permission" VALUES ('333ad413439747918e3ff5bbd825cb90', 'r01admin00000000000000000000001', 'p08jobpause00000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.868542+08', 'admin', '2026-12-17 18:22:01.868542+08');
INSERT INTO "public"."sys_role_permission" VALUES ('b47cac872201460ea77b828fd3437a6c', 'r01admin00000000000000000000001', 'p09file0000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.868542+08', 'admin', '2026-12-17 18:22:01.868542+08');
INSERT INTO "public"."sys_role_permission" VALUES ('799864a5c90d45b39d68077377f30911', 'r01admin00000000000000000000001', 'p09auditlog000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.868542+08', 'admin', '2026-12-17 18:22:01.868542+08');
INSERT INTO "public"."sys_role_permission" VALUES ('0e00459bdcb0465798b410061a0983a9', 'r01admin00000000000000000000001', 'p09auditdel000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.868542+08', 'admin', '2026-12-17 18:22:01.868542+08');
INSERT INTO "public"."sys_role_permission" VALUES ('f4b3b82d6ba74263a92fdf9f9b08e6ee', 'r01admin00000000000000000000001', 'p09auditcln000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.868542+08', 'admin', '2026-12-17 18:22:01.868542+08');
INSERT INTO "public"."sys_role_permission" VALUES ('88b68e5cfc8241edb01e8d2b048fb20d', 'r01admin00000000000000000000001', 'p10table000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.868542+08', 'admin', '2026-12-17 18:22:01.868542+08');
INSERT INTO "public"."sys_role_permission" VALUES ('14caf9479745497a94197dfdca2d48ec', 'r01admin00000000000000000000001', 'p11fieldpreset000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.884614+08', 'admin', '2026-12-17 18:22:01.884614+08');
INSERT INTO "public"."sys_role_permission" VALUES ('c619259d6ca0499d8d29fe2451c75e18', 'r01admin00000000000000000000001', 'p12datatable00000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 18:22:01.885274+08', 'admin', '2026-12-17 18:22:01.885274+08');
INSERT INTO "public"."sys_role_permission" VALUES ('5698a61beab446058228a6d53dbebbbc', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w00frontsys000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 19:18:17.90465+08', 'admin', '2026-12-17 19:18:17.90465+08');
INSERT INTO "public"."sys_role_permission" VALUES ('6adadcdd6c61430e81d0a67baca7d05f', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w01home0000000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 19:18:17.906955+08', 'admin', '2026-12-17 19:18:17.906955+08');
INSERT INTO "public"."sys_role_permission" VALUES ('8cdab09619ae4aa7b13da330c8b8a453', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w02patient0000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 19:18:17.906955+08', 'admin', '2026-12-17 19:18:17.906955+08');
INSERT INTO "public"."sys_role_permission" VALUES ('6b64f2f69839489e9553c7912702f55f', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w02patabcl0000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 19:18:17.906955+08', 'admin', '2026-12-17 19:18:17.906955+08');
INSERT INTO "public"."sys_role_permission" VALUES ('62600f2c92784880bc0c8725b3fbd7bf', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w02patabot0000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 19:18:17.906955+08', 'admin', '2026-12-17 19:18:17.906955+08');
INSERT INTO "public"."sys_role_permission" VALUES ('a2ff911b04d64f5095b80d03ce908424', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w02patabin0000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 19:18:17.919681+08', 'admin', '2026-12-17 19:18:17.919681+08');
INSERT INTO "public"."sys_role_permission" VALUES ('46cfbdc1ae08f16608eb53c8fd186f45', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', '20ab455237c341cf824bf62725727e71', NULL, NULL, NULL, NULL, 'admin', '2026-12-17 20:19:07.249371+08', NULL, NULL);

-- ----------------------------
-- Table structure for sys_table_field_preset
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_table_field_preset";
CREATE TABLE "public"."sys_table_field_preset" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "column_name" varchar(63) COLLATE "pg_catalog"."default" NOT NULL,
  "data_type" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "length" int4,
  "precision" int4,
  "scale" int4,
  "nullable" bool NOT NULL DEFAULT true,
  "default_value" varchar(255) COLLATE "pg_catalog"."default",
  "comment" varchar(255) COLLATE "pg_catalog"."default",
  "default_selected" bool NOT NULL DEFAULT false,
  "sort_no" int4 NOT NULL DEFAULT 0,
  "status" int2 NOT NULL DEFAULT 1,
  "del_flag" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_table_field_preset"."column_name" IS '字段名';
COMMENT ON COLUMN "public"."sys_table_field_preset"."data_type" IS '逻辑类型：varchar/char/text/int2/int4/int8/numeric/bool/date/timestamp/timestamptz/jsonb/uuid';
COMMENT ON COLUMN "public"."sys_table_field_preset"."length" IS '长度（varchar/char）';
COMMENT ON COLUMN "public"."sys_table_field_preset"."precision" IS '精度（numeric）';
COMMENT ON COLUMN "public"."sys_table_field_preset"."scale" IS '小数位（numeric）';
COMMENT ON COLUMN "public"."sys_table_field_preset"."nullable" IS '是否可空';
COMMENT ON COLUMN "public"."sys_table_field_preset"."default_value" IS '默认值表达式，如 now()';
COMMENT ON COLUMN "public"."sys_table_field_preset"."comment" IS '字段中文描述';
COMMENT ON COLUMN "public"."sys_table_field_preset"."default_selected" IS '新建表时是否默认选中';
COMMENT ON COLUMN "public"."sys_table_field_preset"."sort_no" IS '排序号';
COMMENT ON COLUMN "public"."sys_table_field_preset"."status" IS '状态：1 启用，0 停用';
COMMENT ON TABLE "public"."sys_table_field_preset" IS '建表预设字段配置';

-- ----------------------------
-- Records of sys_table_field_preset
-- ----------------------------
INSERT INTO "public"."sys_table_field_preset" VALUES ('fp_create_by', 'create_by', 'varchar', 32, NULL, NULL, 't', NULL, '创建人', 't', 1, 1, 0, 'system', '2026-12-17 15:17:45.849903+08', NULL, NULL);
INSERT INTO "public"."sys_table_field_preset" VALUES ('fp_create_time', 'create_time', 'timestamptz', NULL, NULL, NULL, 'f', 'now()', '创建时间', 't', 2, 1, 0, 'system', '2026-12-17 15:17:45.849903+08', NULL, NULL);
INSERT INTO "public"."sys_table_field_preset" VALUES ('fp_update_by', 'update_by', 'varchar', 32, NULL, NULL, 't', NULL, '更新人', 't', 3, 1, 0, 'system', '2026-12-17 15:17:45.849903+08', NULL, NULL);
INSERT INTO "public"."sys_table_field_preset" VALUES ('fp_update_time', 'update_time', 'timestamptz', NULL, NULL, NULL, 't', NULL, '更新时间', 't', 4, 1, 0, 'system', '2026-12-17 15:17:45.849903+08', NULL, NULL);

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_user";
CREATE TABLE "public"."sys_user" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "username" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "realname" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "password" varchar(128) COLLATE "pg_catalog"."default" NOT NULL,
  "salt" varchar(50) COLLATE "pg_catalog"."default",
  "avatar" text COLLATE "pg_catalog"."default",
  "birthday" date,
  "sex" int2,
  "email" varchar(80) COLLATE "pg_catalog"."default",
  "phone" varchar(20) COLLATE "pg_catalog"."default",
  "org_id" varchar(32) COLLATE "pg_catalog"."default",
  "status" int2 NOT NULL DEFAULT 1,
  "del_flag" int2 NOT NULL DEFAULT 0,
  "user_type" varchar(30) COLLATE "pg_catalog"."default",
  "work_no" varchar(32) COLLATE "pg_catalog"."default",
  "post" varchar(50) COLLATE "pg_catalog"."default",
  "user_identity" int2 DEFAULT 1,
  "fail_times" int4 DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_user"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_user"."username" IS '登录账号';
COMMENT ON COLUMN "public"."sys_user"."realname" IS '真实姓名';
COMMENT ON COLUMN "public"."sys_user"."password" IS '密码';
COMMENT ON COLUMN "public"."sys_user"."salt" IS '加密盐';
COMMENT ON COLUMN "public"."sys_user"."avatar" IS '头像';
COMMENT ON COLUMN "public"."sys_user"."birthday" IS '生日';
COMMENT ON COLUMN "public"."sys_user"."sex" IS '性别';
COMMENT ON COLUMN "public"."sys_user"."email" IS '邮箱';
COMMENT ON COLUMN "public"."sys_user"."phone" IS '手机号';
COMMENT ON COLUMN "public"."sys_user"."org_id" IS '所属机构ID';
COMMENT ON COLUMN "public"."sys_user"."status" IS '状态（1启用 0停用）';
COMMENT ON COLUMN "public"."sys_user"."del_flag" IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN "public"."sys_user"."user_type" IS '用户类型';
COMMENT ON COLUMN "public"."sys_user"."work_no" IS '工号';
COMMENT ON COLUMN "public"."sys_user"."post" IS '岗位';
COMMENT ON COLUMN "public"."sys_user"."user_identity" IS '用户身份';
COMMENT ON COLUMN "public"."sys_user"."fail_times" IS '登录失败次数';
COMMENT ON COLUMN "public"."sys_user"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_user"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_user"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_user"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_user" IS '用户';

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO "public"."sys_user" VALUES ('u01admin00000000000000000000001', 'admin', '超级管理员', '$2b$10$43BHO48RVwfCb.F8Fbcgk.ZnMjUsbSqMFYhDHqahjaZowgvKWVXpe', NULL, '', '2026-01-01', 1, '', '', 'o01platform00000000000000000001', 1, 0, 'admin', '', '', 1, 0, 'system', '2026-11-25 23:45:24.252107+08', 'admin', '2026-11-26 00:09:12.060979+08');
INSERT INTO "public"."sys_user" VALUES ('4b416db59873444c8c82eb5853539ce5', 'xtys', '系统演示', '$2a$10$qWTe5DBVzdqzui8RzhRx1eApsZa7RAZraiiHHNLcgD97QQpZFS6HC', NULL, '', NULL, 1, '', '', '7602aadd5f8a4f5fa64bb99c41f87611', 1, 0, 'doctor', '', '', 1, 0, 'admin', '2026-12-17 19:17:50.230722+08', 'admin', '2026-12-17 19:17:50.230722+08');

-- ----------------------------
-- Table structure for sys_user_org
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_user_org";
CREATE TABLE "public"."sys_user_org" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "user_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "org_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "active" int2 NOT NULL DEFAULT 0,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_user_org"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_user_org"."user_id" IS '用户ID';
COMMENT ON COLUMN "public"."sys_user_org"."org_id" IS '所属机构ID';
COMMENT ON COLUMN "public"."sys_user_org"."active" IS '是否启用';
COMMENT ON COLUMN "public"."sys_user_org"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_user_org"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_user_org"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_user_org"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_user_org" IS '用户-机构关联';

-- ----------------------------
-- Records of sys_user_org
-- ----------------------------
INSERT INTO "public"."sys_user_org" VALUES ('3ff8eaacc86748bfaeca310c74dc0a19', 'u01admin00000000000000000000001', 'o01platform00000000000000000001', 1, 'admin', '2026-11-26 00:09:12.067128+08', 'admin', '2026-11-26 00:09:12.067128+08');
INSERT INTO "public"."sys_user_org" VALUES ('cc600665a78747dabe8b92e86fe7699e', '4b416db59873444c8c82eb5853539ce5', '7602aadd5f8a4f5fa64bb99c41f87611', 1, 'admin', '2026-12-17 19:17:50.231481+08', 'admin', '2026-12-17 19:17:50.231481+08');

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS "public"."sys_user_role";
CREATE TABLE "public"."sys_user_role" (
  "id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "user_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "role_id" varchar(32) COLLATE "pg_catalog"."default" NOT NULL,
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "public"."sys_user_role"."id" IS '主键ID';
COMMENT ON COLUMN "public"."sys_user_role"."user_id" IS '用户ID';
COMMENT ON COLUMN "public"."sys_user_role"."role_id" IS '角色ID';
COMMENT ON COLUMN "public"."sys_user_role"."create_by" IS '创建人';
COMMENT ON COLUMN "public"."sys_user_role"."create_time" IS '创建时间';
COMMENT ON COLUMN "public"."sys_user_role"."update_by" IS '更新人';
COMMENT ON COLUMN "public"."sys_user_role"."update_time" IS '更新时间';
COMMENT ON TABLE "public"."sys_user_role" IS '用户-角色关联';

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO "public"."sys_user_role" VALUES ('f83c2bca4d0c463ab935378ae604c5d9', 'u01admin00000000000000000000001', 'r01admin00000000000000000000001', 'admin', '2026-11-26 00:09:12.064685+08', 'admin', '2026-11-26 00:09:12.064685+08');
INSERT INTO "public"."sys_user_role" VALUES ('c22a23545ea747409f378fdee7bcfeaf', '4b416db59873444c8c82eb5853539ce5', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'admin', '2026-12-17 19:17:50.231481+08', 'admin', '2026-12-17 19:17:50.231481+08');

-- ----------------------------
-- Primary Key structure for table hs_download_key
-- ----------------------------
ALTER TABLE "public"."hs_download_key" ADD CONSTRAINT "hs_download_key_pkey" PRIMARY KEY ("download_key");

-- ----------------------------
-- Indexes structure for table hs_file
-- ----------------------------
CREATE INDEX "idx_hs_file_org_folder" ON "public"."hs_file" USING btree (
  "org_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "folder_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE UNIQUE INDEX "uk_hs_file_folder_name" ON "public"."hs_file" USING btree (
  "org_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "folder_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "name" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
) WHERE del_flag = 0;

-- ----------------------------
-- Primary Key structure for table hs_file
-- ----------------------------
ALTER TABLE "public"."hs_file" ADD CONSTRAINT "hs_file_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table hs_file_chain
-- ----------------------------
ALTER TABLE "public"."hs_file_chain" ADD CONSTRAINT "hs_file_chain_pkey" PRIMARY KEY ("chain_key");

-- ----------------------------
-- Indexes structure for table hs_file_node
-- ----------------------------
CREATE INDEX "idx_hs_file_name" ON "public"."hs_file_node" USING btree (
  "file_name" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_hs_file_org" ON "public"."hs_file_node" USING btree (
  "org_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_hs_file_parent" ON "public"."hs_file_node" USING btree (
  "file_parent_folder" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table hs_file_node
-- ----------------------------
ALTER TABLE "public"."hs_file_node" ADD CONSTRAINT "hs_file_node_pkey" PRIMARY KEY ("file_id");

-- ----------------------------
-- Primary Key structure for table hs_file_property
-- ----------------------------
ALTER TABLE "public"."hs_file_property" ADD CONSTRAINT "hs_file_property_pkey" PRIMARY KEY ("propertie_key");

-- ----------------------------
-- Indexes structure for table hs_folder
-- ----------------------------
CREATE INDEX "idx_hs_folder_org" ON "public"."hs_folder" USING btree (
  "org_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE UNIQUE INDEX "uk_hs_folder_org_root" ON "public"."hs_folder" USING btree (
  "org_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
) WHERE folder_parent IS NULL;
CREATE UNIQUE INDEX "uk_hs_folder_parent_name" ON "public"."hs_folder" USING btree (
  "folder_parent" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "folder_name" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table hs_folder
-- ----------------------------
ALTER TABLE "public"."hs_folder" ADD CONSTRAINT "hs_folder_pkey" PRIMARY KEY ("folder_id");

-- ----------------------------
-- Indexes structure for table hs_patient
-- ----------------------------
CREATE INDEX "idx_hs_patient_medical_no" ON "public"."hs_patient" USING btree (
  "medical_no" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_hs_patient_type" ON "public"."hs_patient" USING btree (
  "patient_type" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table hs_patient
-- ----------------------------
ALTER TABLE "public"."hs_patient" ADD CONSTRAINT "hs_patient_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_audit_log
-- ----------------------------
CREATE INDEX "idx_sys_audit_log_org" ON "public"."sys_audit_log" USING btree (
  "org_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "create_time" "pg_catalog"."timestamptz_ops" DESC NULLS FIRST
);
CREATE INDEX "idx_sys_audit_log_time" ON "public"."sys_audit_log" USING btree (
  "create_time" "pg_catalog"."timestamptz_ops" DESC NULLS FIRST
);
CREATE INDEX "idx_sys_audit_log_type_time" ON "public"."sys_audit_log" USING btree (
  "log_type" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "create_time" "pg_catalog"."timestamptz_ops" DESC NULLS FIRST
);
CREATE INDEX "idx_sys_audit_log_user" ON "public"."sys_audit_log" USING btree (
  "username" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "create_time" "pg_catalog"."timestamptz_ops" DESC NULLS FIRST
);

-- ----------------------------
-- Primary Key structure for table sys_audit_log
-- ----------------------------
ALTER TABLE "public"."sys_audit_log" ADD CONSTRAINT "sys_audit_log_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Uniques structure for table sys_dict
-- ----------------------------
ALTER TABLE "public"."sys_dict" ADD CONSTRAINT "uk_sys_dict_code" UNIQUE ("dict_code");

-- ----------------------------
-- Primary Key structure for table sys_dict
-- ----------------------------
ALTER TABLE "public"."sys_dict" ADD CONSTRAINT "sys_dict_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_dict_item
-- ----------------------------
CREATE UNIQUE INDEX "uk_sys_dict_item" ON "public"."sys_dict_item" USING btree (
  "dict_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "item_value" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  COALESCE(org_id, ''::character varying) COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table sys_dict_item
-- ----------------------------
ALTER TABLE "public"."sys_dict_item" ADD CONSTRAINT "sys_dict_item_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_logic_menu
-- ----------------------------
CREATE UNIQUE INDEX "uk_logic_menu_code" ON "public"."sys_logic_menu" USING btree (
  "code" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
) WHERE del_flag = 0;
CREATE UNIQUE INDEX "uk_logic_menu_menuid" ON "public"."sys_logic_menu" USING btree (
  "menu_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
) WHERE del_flag = 0;

-- ----------------------------
-- Primary Key structure for table sys_logic_menu
-- ----------------------------
ALTER TABLE "public"."sys_logic_menu" ADD CONSTRAINT "sys_logic_menu_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_logic_menu_column
-- ----------------------------
CREATE INDEX "idx_logic_menu_column_menu" ON "public"."sys_logic_menu_column" USING btree (
  "menu_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table sys_logic_menu_column
-- ----------------------------
ALTER TABLE "public"."sys_logic_menu_column" ADD CONSTRAINT "sys_logic_menu_column_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_logic_menu_query
-- ----------------------------
CREATE INDEX "idx_logic_menu_query_menu" ON "public"."sys_logic_menu_query" USING btree (
  "menu_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table sys_logic_menu_query
-- ----------------------------
ALTER TABLE "public"."sys_logic_menu_query" ADD CONSTRAINT "sys_logic_menu_query_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_login_log
-- ----------------------------
CREATE INDEX "idx_sys_login_log_time" ON "public"."sys_login_log" USING btree (
  "create_time" "pg_catalog"."timestamptz_ops" DESC NULLS FIRST
);
CREATE INDEX "idx_sys_login_log_user" ON "public"."sys_login_log" USING btree (
  "username" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "create_time" "pg_catalog"."timestamptz_ops" DESC NULLS FIRST
);

-- ----------------------------
-- Primary Key structure for table sys_login_log
-- ----------------------------
ALTER TABLE "public"."sys_login_log" ADD CONSTRAINT "sys_login_log_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_oper_log
-- ----------------------------
CREATE INDEX "idx_sys_oper_log_oper" ON "public"."sys_oper_log" USING btree (
  "oper_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "create_time" "pg_catalog"."timestamptz_ops" DESC NULLS FIRST
);
CREATE INDEX "idx_sys_oper_log_org" ON "public"."sys_oper_log" USING btree (
  "org_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "create_time" "pg_catalog"."timestamptz_ops" DESC NULLS FIRST
);
CREATE INDEX "idx_sys_oper_log_time" ON "public"."sys_oper_log" USING btree (
  "create_time" "pg_catalog"."timestamptz_ops" DESC NULLS FIRST
);

-- ----------------------------
-- Primary Key structure for table sys_oper_log
-- ----------------------------
ALTER TABLE "public"."sys_oper_log" ADD CONSTRAINT "sys_oper_log_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_org
-- ----------------------------
CREATE INDEX "idx_sys_org_code" ON "public"."sys_org" USING btree (
  "org_code" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_sys_org_parent" ON "public"."sys_org" USING btree (
  "parent_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table sys_org
-- ----------------------------
ALTER TABLE "public"."sys_org" ADD CONSTRAINT "sys_org_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Uniques structure for table sys_org_permission
-- ----------------------------
ALTER TABLE "public"."sys_org_permission" ADD CONSTRAINT "uk_sys_org_permission" UNIQUE ("org_id", "permission_id");

-- ----------------------------
-- Primary Key structure for table sys_org_permission
-- ----------------------------
ALTER TABLE "public"."sys_org_permission" ADD CONSTRAINT "sys_org_permission_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Uniques structure for table sys_org_role
-- ----------------------------
ALTER TABLE "public"."sys_org_role" ADD CONSTRAINT "uk_sys_org_role" UNIQUE ("org_id", "role_code");

-- ----------------------------
-- Primary Key structure for table sys_org_role
-- ----------------------------
ALTER TABLE "public"."sys_org_role" ADD CONSTRAINT "sys_org_role_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_org_role_permission
-- ----------------------------
CREATE UNIQUE INDEX "uk_sys_org_role_perm" ON "public"."sys_org_role_permission" USING btree (
  "org_role_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "permission_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table sys_org_role_permission
-- ----------------------------
ALTER TABLE "public"."sys_org_role_permission" ADD CONSTRAINT "sys_org_role_permission_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Uniques structure for table sys_org_role_user
-- ----------------------------
ALTER TABLE "public"."sys_org_role_user" ADD CONSTRAINT "uk_sys_org_role_user" UNIQUE ("user_id", "org_role_id");

-- ----------------------------
-- Primary Key structure for table sys_org_role_user
-- ----------------------------
ALTER TABLE "public"."sys_org_role_user" ADD CONSTRAINT "sys_org_role_user_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_permission
-- ----------------------------
CREATE INDEX "idx_sys_permission_parent" ON "public"."sys_permission" USING btree (
  "parent_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table sys_permission
-- ----------------------------
ALTER TABLE "public"."sys_permission" ADD CONSTRAINT "sys_permission_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table sys_permission_data_rule
-- ----------------------------
ALTER TABLE "public"."sys_permission_data_rule" ADD CONSTRAINT "sys_permission_data_rule_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_quartz_job
-- ----------------------------
CREATE UNIQUE INDEX "uk_sys_quartz_job_name" ON "public"."sys_quartz_job" USING btree (
  "job_name" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "job_group" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
) WHERE del_flag = 0;

-- ----------------------------
-- Primary Key structure for table sys_quartz_job
-- ----------------------------
ALTER TABLE "public"."sys_quartz_job" ADD CONSTRAINT "sys_quartz_job_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_quartz_job_log
-- ----------------------------
CREATE INDEX "idx_sys_quartz_job_log_job" ON "public"."sys_quartz_job_log" USING btree (
  "job_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "create_time" "pg_catalog"."timestamptz_ops" DESC NULLS FIRST
);

-- ----------------------------
-- Primary Key structure for table sys_quartz_job_log
-- ----------------------------
ALTER TABLE "public"."sys_quartz_job_log" ADD CONSTRAINT "sys_quartz_job_log_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Primary Key structure for table sys_recycle_archive
-- ----------------------------
ALTER TABLE "public"."sys_recycle_archive" ADD CONSTRAINT "sys_recycle_archive_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_recycle_bin
-- ----------------------------
CREATE INDEX "idx_recycle_bin_expire" ON "public"."sys_recycle_bin" USING btree (
  "expire_at" "pg_catalog"."timestamptz_ops" ASC NULLS LAST,
  "status" "pg_catalog"."int2_ops" ASC NULLS LAST
);
CREATE INDEX "idx_recycle_bin_table" ON "public"."sys_recycle_bin" USING btree (
  "table_name" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "status" "pg_catalog"."int2_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table sys_recycle_bin
-- ----------------------------
ALTER TABLE "public"."sys_recycle_bin" ADD CONSTRAINT "sys_recycle_bin_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_role
-- ----------------------------
CREATE UNIQUE INDEX "uk_sys_role_code_org" ON "public"."sys_role" USING btree (
  "role_code" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  COALESCE(org_id, ''::character varying) COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table sys_role
-- ----------------------------
ALTER TABLE "public"."sys_role" ADD CONSTRAINT "sys_role_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_role_permission
-- ----------------------------
CREATE UNIQUE INDEX "uk_sys_role_perm_app" ON "public"."sys_role_permission" USING btree (
  "role_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "permission_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  COALESCE(target_app, ''::character varying) COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table sys_role_permission
-- ----------------------------
ALTER TABLE "public"."sys_role_permission" ADD CONSTRAINT "sys_role_permission_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_table_field_preset
-- ----------------------------
CREATE UNIQUE INDEX "uk_sys_table_field_preset_name" ON "public"."sys_table_field_preset" USING btree (
  "column_name" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
) WHERE del_flag = 0;

-- ----------------------------
-- Primary Key structure for table sys_table_field_preset
-- ----------------------------
ALTER TABLE "public"."sys_table_field_preset" ADD CONSTRAINT "sys_table_field_preset_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table sys_user
-- ----------------------------
CREATE INDEX "idx_sys_user_org" ON "public"."sys_user" USING btree (
  "org_id" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Uniques structure for table sys_user
-- ----------------------------
ALTER TABLE "public"."sys_user" ADD CONSTRAINT "uk_sys_user_username" UNIQUE ("username");

-- ----------------------------
-- Primary Key structure for table sys_user
-- ----------------------------
ALTER TABLE "public"."sys_user" ADD CONSTRAINT "sys_user_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Uniques structure for table sys_user_org
-- ----------------------------
ALTER TABLE "public"."sys_user_org" ADD CONSTRAINT "uk_sys_user_org" UNIQUE ("user_id", "org_id");

-- ----------------------------
-- Primary Key structure for table sys_user_org
-- ----------------------------
ALTER TABLE "public"."sys_user_org" ADD CONSTRAINT "sys_user_org_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Uniques structure for table sys_user_role
-- ----------------------------
ALTER TABLE "public"."sys_user_role" ADD CONSTRAINT "uk_sys_user_role" UNIQUE ("user_id", "role_id");

-- ----------------------------
-- Primary Key structure for table sys_user_role
-- ----------------------------
ALTER TABLE "public"."sys_user_role" ADD CONSTRAINT "sys_user_role_pkey" PRIMARY KEY ("id");
