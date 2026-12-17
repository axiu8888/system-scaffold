/*
 Navicat Premium Data Transfer

 Source Server         : pg__192.168.1.92
 Source Server Type    : PostgreSQL
 Source Server Version : 150003 (150003)
 Source Host           : 192.168.1.92:55432
 Source Catalog        : scaffold
 Source Schema         : public

 Target Server Type    : PostgreSQL
 Target Server Version : 150003 (150003)
 File Encoding         : 65001

 Date: 17/12/2026 16:33:24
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
INSERT INTO "public"."sys_audit_log" VALUES ('7b5d526bb861e87470cad231a995fc7f', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', '登录成功', '702f2057d46e46eb', '2026-12-17 14:38:30.171159+08');
INSERT INTO "public"."sys_audit_log" VALUES ('44d20fde0ad011e8877d6ef252cf13b6', 'oper', '新建 schema', 'INSERT', 'DynTableController.createSchema', 'POST', '/api/sys/dyntable/schema', '{"req":{"name":"biz"}}', NULL, 0, NULL, 66, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', NULL, 'd522d05b84504ab7', '2026-12-17 14:54:39.539113+08');
INSERT INTO "public"."sys_audit_log" VALUES ('b8a179c68ae6dd746a7753b2c17c6f58', 'oper', '预览建表 SQL', 'INSERT', 'DynTableController.previewCreateTable', 'POST', '/api/sys/dyntable/table/preview', '{"req":{"schema":"biz","tableName":"biz_demo","comment":"demo测试","columns":[{"name":"id","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":false,"primaryKey":true,"autoIncrement":true,"defaultValue":"","comment":"主键"},{"name":"name","dataType":"varchar","length":64,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"姓名"},{"name":"sex","dataType":"int2","length":64,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"性别：1-男、2-女"},{"name":"birthday","dataType":"date","length":64,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"出生日期"}],"indexes":[]}}', NULL, 0, NULL, 0, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', NULL, 'f47e0ed73fcd4337', '2026-12-17 15:00:43.260336+08');
INSERT INTO "public"."sys_audit_log" VALUES ('8c5ac23f6193c4ed323bafd76f12e69c', 'oper', '创建表', 'INSERT', 'DynTableController.createTable', 'POST', '/api/sys/dyntable/table', '{"req":{"schema":"biz","tableName":"biz_demo","comment":"demo测试","columns":[{"name":"id","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":false,"primaryKey":true,"autoIncrement":true,"defaultValue":"","comment":"主键"},{"name":"name","dataType":"varchar","length":64,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"姓名"},{"name":"sex","dataType":"int2","length":64,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"性别：1-男、2-女"},{"name":"birthday","dataType":"date","length":64,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"出生日期"}],"indexes":[]}}', NULL, 1, 'DataIntegrityViolationException: 
### Error updating database.  Cause: org.postgresql.util.PSQLException: ERROR: identity column type must be smallint, integer, or bigint
### The error may exist in com/hsrg/system/modules/dyntable/mapper/DynTableMapper.java (best guess)
### The error may involve com.hsrg.system.modules.dyntable.mapper.DynTableMapper.executeDdl-Inline
### The error occurred while setting parameters
### SQL: CREATE TABLE "biz"."biz_demo" (   "id" varchar(32) NOT NULL GENERATED BY DEFAULT AS IDENTITY,   "name" varchar(64),   "sex" int2,   "birthday" date,   PRIMARY KEY ("id") )
### Cause: org.postgresql.util.PSQLException: ERROR: identity column type must be smallint, integer, or bigint
; ERROR: identity column type must be smallint, integer, or bigint
org.springframework.dao.DataIntegrityViolationException: 
### Error updating database.  Cause: org.postgresql.util.PSQLException: ERROR: identity column type must be smallint, integer, or bigint
### The error may exist in com/hsrg/system/modules/dyntable/mapper/DynTableMapper.java (best guess)
### The error may involve com.hsrg.system.modules.dyntable.mapper.DynTableMapper.executeDdl-Inline
### The error occurred while setting parameters
### SQL: CREATE TABLE "biz"."biz_demo" (   "id" varchar(32) NOT NULL GENERATED BY DEFAULT AS IDENTITY,   "name" varchar(64),   "sex" int2,   "birthday" date,   PRIMARY KEY ("id") )
### Cause: org.postgresql.util.PSQLException: ERROR: identity column type must be smallint, integer, or bigint
; ERROR: identity column type must be smallint, integer, or bigint
	at org.springframework.jdbc.support.SQLStateSQLExceptionTranslator.doTranslate(SQLStateSQLExceptionTranslator.java:118)
	at org.springframework.jdbc.support.AbstractFallbackSQLExceptionTranslator.translate(AbstractFallbackSQLExceptionTranslator.java:107)
	at org.springframework.jdbc.support.AbstractFallbackSQLExceptionTranslator.translate(AbstractFallbackSQLExceptionTranslator.java:116)
	at org.springframework.jdbc.support.AbstractFallbackSQLExceptionTranslator.translate(AbstractFallbackSQLExceptionTranslator.java:116)
	at org.mybatis.spring.MyBatisExceptionTranslator.translateExceptionIfPossible(MyBatisExceptionTranslator.java:92)
	at org.mybatis.spring.SqlSessionTemplate$SqlSessionInterceptor.invoke(SqlSessionTemplate.java:439)
	at jdk.proxy2/jdk.proxy2.$Proxy160.update(Unknown Source)
	at org.mybatis.spring.SqlSessionTemplate.update(SqlSessionTemplate.java:288)
	at com.baomidou.mybatisplus.core.override.MybatisMapperMethod.execute(MybatisMapperMethod.java:64)
	at com.baomidou.mybatisplus.core.override.MybatisMapperProxy$PlainMethodInvoker.invoke(MybatisMapperProxy.java:152)
	at com.baomidou.mybatisplus.core.override.MybatisMapperProxy.invoke(MybatisMapperProxy.java:89)
	at jdk.proxy2/jdk.proxy2.$Proxy190.executeDdl(Unknown Source)
	at com.hsrg.system.modules.dyntable.dialect.PostgreSqlMetadataDialect.execute(PostgreSqlMetadataDialect.java:434)
	at com.hsrg.system.modules.dyntable.service.impl.DynTableServiceImpl.createTable(DynTableServiceImpl.java:142)
	at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:103)
	at java.base/java.lang.reflect.Method.invoke(Method.java:580)
	at org.springframework.aop.support.AopUtils.invokeJoinpointUsingReflection(AopUtils.java:354)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.invokeJoinpoint(ReflectiveMethodInvocation.java:196)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:163)
	at org.springframework.aop.framework.CglibAopProxy$CglibMethodInvocation.proceed(CglibAopProxy.java:768)
	at org.springframework.transaction.interceptor.TransactionInterceptor$1.proceedWithInvocation(TransactionInterceptor.java:123)
	at org.springframework.transaction.interceptor.TransactionAspectSupport.invokeWithinTransaction(TransactionAspectSupport.java:392)
	at org.springframework.transaction.interceptor...(已截断)', 148, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', NULL, 'eb8476fc5c044bc6', '2026-12-17 15:03:03.189254+08');
INSERT INTO "public"."sys_audit_log" VALUES ('864db5aaeca7e2dcef25132911fbca89', 'oper', '解析建表 SQL', 'INSERT', 'DynTableController.parseCreateTable', 'POST', '/api/sys/dyntable/table/parse', '{"req":{"sql":"CREATE TABLE \"biz\".\"biz_demo\" (\n  \"id\" varchar(32) NOT NULL GENERATED BY DEFAULT AS IDENTITY,\n  \"name\" varchar(64),\n  \"sex\" int2,\n  \"birthday\" date,\n  PRIMARY KEY (\"id\")\n);\nCOMMENT ON TABLE \"biz\".\"biz_demo\" IS ''demo测试'';\nCOMMENT ON COLUMN \"biz\".\"biz_demo\".\"id\" IS ''主键'';\nCOMMENT ON COLUMN \"biz\".\"biz_demo\".\"name\" IS ''姓名'';\nCOMMENT ON COLUMN \"biz\".\"biz_demo\".\"sex\" IS ''性别：1-男、2-女'';\nCOMMENT ON COLUMN \"biz\".\"biz_demo\".\"birthday\" IS ''出生日期'';"}}', NULL, 0, NULL, 101, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', NULL, 'a6f9fcfbd4d74345', '2026-12-17 16:09:02.714389+08');
INSERT INTO "public"."sys_audit_log" VALUES ('5b1bd87fb4ce7201444dabbccbf0d736', 'oper', '预览建表 SQL', 'INSERT', 'DynTableController.previewCreateTable', 'POST', '/api/sys/dyntable/table/preview', '{"req":{"schema":"biz","tableName":"biz_demo","comment":"demo测试","columns":[{"name":"id","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":false,"primaryKey":true,"autoIncrement":true,"defaultValue":"","comment":"主键"},{"name":"name","dataType":"varchar","length":64,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"姓名"},{"name":"sex","dataType":"int2","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"性别：1-男、2-女"},{"name":"birthday","dataType":"date","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"出生日期"},{"name":"create_by","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"创建人"},{"name":"create_time","dataType":"timestamptz","length":null,"precision":null,"scale":null,"nullable":false,"primaryKey":false,"autoIncrement":false,"defaultValue":"now()","comment":"创建时间"},{"name":"update_by","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"更新人"},{"name":"update_time","dataType":"timestamptz","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"更新时间"}],"indexes":[]}}', NULL, 0, NULL, 3, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', NULL, '779e31961c524aeb', '2026-12-17 16:09:07.498837+08');
INSERT INTO "public"."sys_audit_log" VALUES ('791af5969e98ffae3a35911d9a91b625', 'oper', '创建表', 'INSERT', 'DynTableController.createTable', 'POST', '/api/sys/dyntable/table', '{"req":{"schema":"biz","tableName":"biz_demo","comment":"demo测试","columns":[{"name":"id","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":false,"primaryKey":true,"autoIncrement":true,"defaultValue":"","comment":"主键"},{"name":"name","dataType":"varchar","length":64,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"姓名"},{"name":"sex","dataType":"int2","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"性别：1-男、2-女"},{"name":"birthday","dataType":"date","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"出生日期"},{"name":"create_by","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"创建人"},{"name":"create_time","dataType":"timestamptz","length":null,"precision":null,"scale":null,"nullable":false,"primaryKey":false,"autoIncrement":false,"defaultValue":"now()","comment":"创建时间"},{"name":"update_by","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"更新人"},{"name":"update_time","dataType":"timestamptz","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"更新时间"}],"indexes":[]}}', NULL, 1, 'DataIntegrityViolationException: 
### Error updating database.  Cause: org.postgresql.util.PSQLException: ERROR: identity column type must be smallint, integer, or bigint
### The error may exist in com/hsrg/system/modules/dyntable/mapper/DynTableMapper.java (best guess)
### The error may involve com.hsrg.system.modules.dyntable.mapper.DynTableMapper.executeDdl-Inline
### The error occurred while setting parameters
### SQL: CREATE TABLE "biz"."biz_demo" (   "id" varchar(32) NOT NULL GENERATED BY DEFAULT AS IDENTITY,   "name" varchar(64),   "sex" int2,   "birthday" date,   "create_by" varchar(32),   "create_time" timestamptz NOT NULL DEFAULT now(),   "update_by" varchar(32),   "update_time" timestamptz,   PRIMARY KEY ("id") )
### Cause: org.postgresql.util.PSQLException: ERROR: identity column type must be smallint, integer, or bigint
; ERROR: identity column type must be smallint, integer, or bigint
org.springframework.dao.DataIntegrityViolationException: 
### Error updating database.  Cause: org.postgresql.util.PSQLException: ERROR: identity column type must be smallint, integer, or bigint
### The error may exist in com/hsrg/system/modules/dyntable/mapper/DynTableMapper.java (best guess)
### The error may involve com.hsrg.system.modules.dyntable.mapper.DynTableMapper.executeDdl-Inline
### The error occurred while setting parameters
### SQL: CREATE TABLE "biz"."biz_demo" (   "id" varchar(32) NOT NULL GENERATED BY DEFAULT AS IDENTITY,   "name" varchar(64),   "sex" int2,   "birthday" date,   "create_by" varchar(32),   "create_time" timestamptz NOT NULL DEFAULT now(),   "update_by" varchar(32),   "update_time" timestamptz,   PRIMARY KEY ("id") )
### Cause: org.postgresql.util.PSQLException: ERROR: identity column type must be smallint, integer, or bigint
; ERROR: identity column type must be smallint, integer, or bigint
	at org.springframework.jdbc.support.SQLStateSQLExceptionTranslator.doTranslate(SQLStateSQLExceptionTranslator.java:118)
	at org.springframework.jdbc.support.AbstractFallbackSQLExceptionTranslator.translate(AbstractFallbackSQLExceptionTranslator.java:107)
	at org.springframework.jdbc.support.AbstractFallbackSQLExceptionTranslator.translate(AbstractFallbackSQLExceptionTranslator.java:116)
	at org.springframework.jdbc.support.AbstractFallbackSQLExceptionTranslator.translate(AbstractFallbackSQLExceptionTranslator.java:116)
	at org.mybatis.spring.MyBatisExceptionTranslator.translateExceptionIfPossible(MyBatisExceptionTranslator.java:92)
	at org.mybatis.spring.SqlSessionTemplate$SqlSessionInterceptor.invoke(SqlSessionTemplate.java:439)
	at jdk.proxy2/jdk.proxy2.$Proxy160.update(Unknown Source)
	at org.mybatis.spring.SqlSessionTemplate.update(SqlSessionTemplate.java:288)
	at com.baomidou.mybatisplus.core.override.MybatisMapperMethod.execute(MybatisMapperMethod.java:64)
	at com.baomidou.mybatisplus.core.override.MybatisMapperProxy$PlainMethodInvoker.invoke(MybatisMapperProxy.java:152)
	at com.baomidou.mybatisplus.core.override.MybatisMapperProxy.invoke(MybatisMapperProxy.java:89)
	at jdk.proxy2/jdk.proxy2.$Proxy190.executeDdl(Unknown Source)
	at com.hsrg.system.modules.dyntable.dialect.PostgreSqlMetadataDialect.execute(PostgreSqlMetadataDialect.java:604)
	at com.hsrg.system.modules.dyntable.service.impl.DynTableServiceImpl.createTable(DynTableServiceImpl.java:149)
	at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:103)
	at java.base/java.lang.reflect.Method.invoke(Method.java:580)
	at org.springframework.aop.support.AopUtils.invokeJoinpointUsingReflection(AopUtils.java:354)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.invokeJoinpoint(ReflectiveMethodInvocation.java:196)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:163)
	at org.springframework.aop.framework.CglibAopProxy$CglibMethodInvocation.proceed(CglibAopProxy.java:768)
	at org.springframework.transaction.int...(已截断)', 133, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', NULL, '7fd267e4a4364ef2', '2026-12-17 16:09:30.450764+08');
INSERT INTO "public"."sys_audit_log" VALUES ('6943996c5c87f1926248216f08944a40', 'oper', '创建表', 'INSERT', 'DynTableController.createTable', 'POST', '/api/sys/dyntable/table', '{"req":{"schema":"biz","tableName":"biz_demo","comment":"demo测试","columns":[{"name":"id","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":false,"primaryKey":true,"autoIncrement":true,"defaultValue":"","comment":"主键"},{"name":"name","dataType":"varchar","length":64,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"姓名"},{"name":"sex","dataType":"int2","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"性别：1-男、2-女"},{"name":"birthday","dataType":"date","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"出生日期"},{"name":"create_by","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"创建人"},{"name":"create_time","dataType":"timestamptz","length":null,"precision":null,"scale":null,"nullable":false,"primaryKey":false,"autoIncrement":false,"defaultValue":"now()","comment":"创建时间"},{"name":"update_by","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"更新人"},{"name":"update_time","dataType":"timestamptz","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"更新时间"}],"indexes":[]}}', NULL, 1, 'DataIntegrityViolationException: 
### Error updating database.  Cause: org.postgresql.util.PSQLException: ERROR: identity column type must be smallint, integer, or bigint
### The error may exist in com/hsrg/system/modules/dyntable/mapper/DynTableMapper.java (best guess)
### The error may involve com.hsrg.system.modules.dyntable.mapper.DynTableMapper.executeDdl-Inline
### The error occurred while setting parameters
### SQL: CREATE TABLE "biz"."biz_demo" (   "id" varchar(32) NOT NULL GENERATED BY DEFAULT AS IDENTITY,   "name" varchar(64),   "sex" int2,   "birthday" date,   "create_by" varchar(32),   "create_time" timestamptz NOT NULL DEFAULT now(),   "update_by" varchar(32),   "update_time" timestamptz,   PRIMARY KEY ("id") )
### Cause: org.postgresql.util.PSQLException: ERROR: identity column type must be smallint, integer, or bigint
; ERROR: identity column type must be smallint, integer, or bigint
org.springframework.dao.DataIntegrityViolationException: 
### Error updating database.  Cause: org.postgresql.util.PSQLException: ERROR: identity column type must be smallint, integer, or bigint
### The error may exist in com/hsrg/system/modules/dyntable/mapper/DynTableMapper.java (best guess)
### The error may involve com.hsrg.system.modules.dyntable.mapper.DynTableMapper.executeDdl-Inline
### The error occurred while setting parameters
### SQL: CREATE TABLE "biz"."biz_demo" (   "id" varchar(32) NOT NULL GENERATED BY DEFAULT AS IDENTITY,   "name" varchar(64),   "sex" int2,   "birthday" date,   "create_by" varchar(32),   "create_time" timestamptz NOT NULL DEFAULT now(),   "update_by" varchar(32),   "update_time" timestamptz,   PRIMARY KEY ("id") )
### Cause: org.postgresql.util.PSQLException: ERROR: identity column type must be smallint, integer, or bigint
; ERROR: identity column type must be smallint, integer, or bigint
	at org.springframework.jdbc.support.SQLStateSQLExceptionTranslator.doTranslate(SQLStateSQLExceptionTranslator.java:118)
	at org.springframework.jdbc.support.AbstractFallbackSQLExceptionTranslator.translate(AbstractFallbackSQLExceptionTranslator.java:107)
	at org.springframework.jdbc.support.AbstractFallbackSQLExceptionTranslator.translate(AbstractFallbackSQLExceptionTranslator.java:116)
	at org.springframework.jdbc.support.AbstractFallbackSQLExceptionTranslator.translate(AbstractFallbackSQLExceptionTranslator.java:116)
	at org.mybatis.spring.MyBatisExceptionTranslator.translateExceptionIfPossible(MyBatisExceptionTranslator.java:92)
	at org.mybatis.spring.SqlSessionTemplate$SqlSessionInterceptor.invoke(SqlSessionTemplate.java:439)
	at jdk.proxy2/jdk.proxy2.$Proxy160.update(Unknown Source)
	at org.mybatis.spring.SqlSessionTemplate.update(SqlSessionTemplate.java:288)
	at com.baomidou.mybatisplus.core.override.MybatisMapperMethod.execute(MybatisMapperMethod.java:64)
	at com.baomidou.mybatisplus.core.override.MybatisMapperProxy$PlainMethodInvoker.invoke(MybatisMapperProxy.java:152)
	at com.baomidou.mybatisplus.core.override.MybatisMapperProxy.invoke(MybatisMapperProxy.java:89)
	at jdk.proxy2/jdk.proxy2.$Proxy190.executeDdl(Unknown Source)
	at com.hsrg.system.modules.dyntable.dialect.PostgreSqlMetadataDialect.execute(PostgreSqlMetadataDialect.java:604)
	at com.hsrg.system.modules.dyntable.service.impl.DynTableServiceImpl.createTable(DynTableServiceImpl.java:149)
	at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:103)
	at java.base/java.lang.reflect.Method.invoke(Method.java:580)
	at org.springframework.aop.support.AopUtils.invokeJoinpointUsingReflection(AopUtils.java:354)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.invokeJoinpoint(ReflectiveMethodInvocation.java:196)
	at org.springframework.aop.framework.ReflectiveMethodInvocation.proceed(ReflectiveMethodInvocation.java:163)
	at org.springframework.aop.framework.CglibAopProxy$CglibMethodInvocation.proceed(CglibAopProxy.java:768)
	at org.springframework.transaction.int...(已截断)', 17, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', NULL, '8eb7f0a05e2141b8', '2026-12-17 16:09:41.671002+08');
INSERT INTO "public"."sys_audit_log" VALUES ('3d2c2d290c94ab9c2ea56a69ab9aacf8', 'login', '登录成功', 'LOGIN', NULL, 'POST', '/api/sys/login', NULL, NULL, 0, NULL, NULL, 'u01admin00000000000000000000001', 'admin', '超级管理员', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', '登录成功', '13b801db675245e9', '2026-12-17 16:31:49.989467+08');
INSERT INTO "public"."sys_audit_log" VALUES ('f92bbfd9188a205d28352695b052064a', 'oper', '解析建表 SQL', 'INSERT', 'DynTableController.parseCreateTable', 'POST', '/api/sys/dyntable/table/parse', '{"req":{"sql":"CREATE TABLE \"biz\".\"biz_demo\" (\n  \"id\" varchar(32) NOT NULL GENERATED BY DEFAULT AS IDENTITY,\n  \"name\" varchar(64),\n  \"sex\" int2,\n  \"birthday\" date,\n  PRIMARY KEY (\"id\")\n);\nCOMMENT ON TABLE \"biz\".\"biz_demo\" IS ''demo测试'';\nCOMMENT ON COLUMN \"biz\".\"biz_demo\".\"id\" IS ''主键'';\nCOMMENT ON COLUMN \"biz\".\"biz_demo\".\"name\" IS ''姓名'';\nCOMMENT ON COLUMN \"biz\".\"biz_demo\".\"sex\" IS ''性别：1-男、2-女'';\nCOMMENT ON COLUMN \"biz\".\"biz_demo\".\"birthday\" IS ''出生日期'';"}}', NULL, 0, NULL, 79, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', NULL, 'c3c56e6afe3045f8', '2026-12-17 16:13:37.067028+08');
INSERT INTO "public"."sys_audit_log" VALUES ('96bba62cc0072764911a3060544e7c4f', 'oper', '预览建表 SQL', 'INSERT', 'DynTableController.previewCreateTable', 'POST', '/api/sys/dyntable/table/preview', '{"req":{"schema":"biz","tableName":"biz_demo","comment":"demo测试","columns":[{"name":"id","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":false,"primaryKey":true,"autoIncrement":false,"defaultValue":"","comment":"主键"},{"name":"name","dataType":"varchar","length":64,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"姓名"},{"name":"sex","dataType":"int2","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"性别：1-男、2-女"},{"name":"birthday","dataType":"date","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"出生日期"},{"name":"create_by","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"创建人"},{"name":"create_time","dataType":"timestamptz","length":null,"precision":null,"scale":null,"nullable":false,"primaryKey":false,"autoIncrement":false,"defaultValue":"now()","comment":"创建时间"},{"name":"update_by","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"更新人"},{"name":"update_time","dataType":"timestamptz","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"更新时间"}],"indexes":[]}}', NULL, 0, NULL, 11, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', NULL, '781a2db2f6134b14', '2026-12-17 16:14:56.322636+08');
INSERT INTO "public"."sys_audit_log" VALUES ('044e76bea2c242476bb78e1d3fcad520', 'oper', '解析建表 SQL', 'INSERT', 'DynTableController.parseCreateTable', 'POST', '/api/sys/dyntable/table/parse', '{"req":{"sql":"CREATE TABLE \"biz\".\"biz_demo\" (\n  \"id\" varchar(32) NOT NULL GENERATED BY DEFAULT AS IDENTITY,\n  \"name\" varchar(64),\n  \"sex\" int2,\n  \"birthday\" date,\n  PRIMARY KEY (\"id\")\n);\nCOMMENT ON TABLE \"biz\".\"biz_demo\" IS ''demo测试'';\nCOMMENT ON COLUMN \"biz\".\"biz_demo\".\"id\" IS ''主键'';\nCOMMENT ON COLUMN \"biz\".\"biz_demo\".\"name\" IS ''姓名'';\nCOMMENT ON COLUMN \"biz\".\"biz_demo\".\"sex\" IS ''性别：1-男、2-女'';\nCOMMENT ON COLUMN \"biz\".\"biz_demo\".\"birthday\" IS ''出生日期'';"}}', NULL, 0, NULL, 67, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', NULL, 'c6665bf195ef451f', '2026-12-17 16:17:57.04723+08');
INSERT INTO "public"."sys_audit_log" VALUES ('b314a5c15015b832eb04872edfc4d1e9', 'oper', '预览建表 SQL', 'INSERT', 'DynTableController.previewCreateTable', 'POST', '/api/sys/dyntable/table/preview', '{"req":{"schema":"biz","tableName":"biz_demo","comment":"demo测试","columns":[{"name":"id","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":false,"primaryKey":true,"autoIncrement":false,"defaultValue":"","comment":"主键"},{"name":"name","dataType":"varchar","length":64,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"姓名"},{"name":"sex","dataType":"int2","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"性别：1-男、2-女"},{"name":"birthday","dataType":"date","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"出生日期"},{"name":"create_by","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"创建人"},{"name":"create_time","dataType":"timestamptz","length":null,"precision":null,"scale":null,"nullable":false,"primaryKey":false,"autoIncrement":false,"defaultValue":"now()","comment":"创建时间"},{"name":"update_by","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"更新人"},{"name":"update_time","dataType":"timestamptz","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"更新时间"}],"indexes":[]}}', NULL, 0, NULL, 1, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', NULL, 'df874f4804774bd4', '2026-12-17 16:18:23.636572+08');
INSERT INTO "public"."sys_audit_log" VALUES ('e39ea0f1beeea6d73b102a6b4ecc3b35', 'oper', '创建表', 'INSERT', 'DynTableController.createTable', 'POST', '/api/sys/dyntable/table', '{"req":{"schema":"biz","tableName":"biz_demo","comment":"demo测试","columns":[{"name":"id","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":false,"primaryKey":true,"autoIncrement":false,"defaultValue":"","comment":"主键"},{"name":"name","dataType":"varchar","length":64,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"姓名"},{"name":"sex","dataType":"int2","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"性别：1-男、2-女"},{"name":"birthday","dataType":"date","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"出生日期"},{"name":"create_by","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"创建人"},{"name":"create_time","dataType":"timestamptz","length":null,"precision":null,"scale":null,"nullable":false,"primaryKey":false,"autoIncrement":false,"defaultValue":"now()","comment":"创建时间"},{"name":"update_by","dataType":"varchar","length":32,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"更新人"},{"name":"update_time","dataType":"timestamptz","length":null,"precision":null,"scale":null,"nullable":true,"primaryKey":false,"autoIncrement":false,"defaultValue":"","comment":"更新时间"}],"indexes":[]}}', NULL, 0, NULL, 36, 'u01admin00000000000000000000001', 'admin', 'admin', 'o01platform00000000000000000001', '127.0.0.1', '本机', 'Chrome', 'Windows', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36', NULL, '58fd97fd87544a2f', '2026-12-17 16:18:30.075793+08');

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
INSERT INTO "public"."sys_permission" VALUES ('w02patient0000000000000000000000', 'w00frontsys000000000000000000000', '患者管理', NULL, NULL, 'user', 'patient/PatientList', NULL, '/patient', NULL, 2.00, 'menu', 'web', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('w02patabin0000000000000000000000', 'w02patient0000000000000000000000', '住院患者Tab', 'sys:patient:tab:inpatient', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'tab', 'web', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('w02patabot0000000000000000000000', 'w02patient0000000000000000000000', '出院患者Tab', 'sys:patient:tab:outpatient', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'tab', 'web', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('w02patabcl0000000000000000000000', 'w02patient0000000000000000000000', '门诊患者Tab', 'sys:patient:tab:clinic', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'tab', 'web', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('w02patadd00000000000000000000000', 'w02patient0000000000000000000000', '新增患者', 'sys:patient:add', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('w02patedt00000000000000000000000', 'w02patient0000000000000000000000', '编辑患者', 'sys:patient:edit', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('w02patdel00000000000000000000000', 'w02patient0000000000000000000000', '删除患者', 'sys:patient:delete', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p01system0000000000000000000001', NULL, '系统管理', NULL, NULL, 'setting', 'RouteView', NULL, '/system', NULL, 1.00, 'catalog', 'web_admin', 'f', 'f', 't', 't', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-11-25 23:45:24.252107+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p09file0000000000000000000000001', 'p01system0000000000000000000001', '文件管理', NULL, NULL, 'folder', 'file/FileManager', NULL, '/file', NULL, 7.00, 'menu', 'web_admin', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-12-10 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p09auditlog000000000000000000000', 'p01system0000000000000000000001', '审计日志', NULL, NULL, 'file-search', 'system/AuditLogList', NULL, '/system/log', NULL, 8.00, 'menu', 'web_admin', 't', 't', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-12-11 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p10table000000000000000000000001', 'p01system0000000000000000000001', '数据库管理', NULL, NULL, 'DatabaseOutlined', 'system/DatabaseManager', NULL, '/system/database', NULL, 9.00, 'menu', 'web_admin', 't', 't', 't', 'f', 'f', 't', 'f', '数据库与数据表管理（当前：数据表 Tab）', 0, 1, 0, 'system', '2026-12-17 13:43:25+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p11fieldpreset000000000000000000', 'p10table000000000000000000000001', '新建表默认字段', 'sys:dyntable:tab:fieldpreset', NULL, NULL, NULL, NULL, '/system/database?tab=field-presets', NULL, 1.00, 'tab', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', '新建表默认字段 Tab（可单独授权）', 0, 1, 0, 'system', '2026-12-17 15:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p12datatable00000000000000000000', 'p10table000000000000000000000001', '数据表', 'sys:dyntable:tab:table', NULL, NULL, NULL, NULL, '/system/database?tab=tables', NULL, 0.00, 'tab', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', '数据表 Tab（可单独授权）', 0, 1, 0, 'system', '2026-12-17 15:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p09auditdel000000000000000000000', 'p09auditlog000000000000000000000', '删除审计日志', 'sys:log:remove', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-12-11 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_permission" VALUES ('p09auditcln000000000000000000000', 'p09auditlog000000000000000000000', '清空审计日志', 'sys:log:clean', NULL, NULL, NULL, NULL, NULL, NULL, 0.00, 'button', 'web_admin', 't', 'f', 't', 'f', 'f', 't', 'f', NULL, 0, 1, 0, 'system', '2026-12-11 00:00:00+08', NULL, NULL);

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
INSERT INTO "public"."sys_role_permission" VALUES ('aab9ca065412a92af69559018527d602', 'r01admin00000000000000000000001', 'w02patadd00000000000000000000000', NULL, 'web', NULL, NULL, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('ec92f020e63d2d8350e02c1d56a95b6f', 'r01admin00000000000000000000001', 'w02patedt00000000000000000000000', NULL, 'web', NULL, NULL, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('63c5606991ca634e98c3fd5fc273cc28', 'r01admin00000000000000000000001', 'w02patdel00000000000000000000000', NULL, 'web', NULL, NULL, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('f050d832527d7ad34daa641f4dc45b12', 'r01admin00000000000000000000001', 'w02patabin0000000000000000000000', NULL, 'web', NULL, NULL, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('2fdffd03ac5344075f25fe9039bbb40b', 'r01admin00000000000000000000001', 'w02patabot0000000000000000000000', NULL, 'web', NULL, NULL, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('72d834a5b5f18f3b7cb1afecb9e91455', 'r01admin00000000000000000000001', 'w02patabcl0000000000000000000000', NULL, 'web', NULL, NULL, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('b9931423a9084c82ad2841c50ee49ff3', 'r01admin00000000000000000000001', 'p01system0000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.213723+08', 'admin', '2026-12-10 22:00:14.213723+08');
INSERT INTO "public"."sys_role_permission" VALUES ('674736fc31804b3f996af1cc2d5fd1f6', 'r01admin00000000000000000000001', 'p02org0000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.216409+08', 'admin', '2026-12-10 22:00:14.216409+08');
INSERT INTO "public"."sys_role_permission" VALUES ('93971548368a4a31979215cf9fd3febe', 'r01admin00000000000000000000001', 'p03user000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.216968+08', 'admin', '2026-12-10 22:00:14.216968+08');
INSERT INTO "public"."sys_role_permission" VALUES ('14a94b3a238d42d9959cb7c9effa94bd', 'r01admin00000000000000000000001', 'p04role000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.218075+08', 'admin', '2026-12-10 22:00:14.218075+08');
INSERT INTO "public"."sys_role_permission" VALUES ('4aef276df3cd408590f125b9db36da85', 'r01admin00000000000000000000001', 'p05menu000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.219089+08', 'admin', '2026-12-10 22:00:14.219089+08');
INSERT INTO "public"."sys_role_permission" VALUES ('aea96bf282e247c7a40cf50f216703c9', 'r01admin00000000000000000000001', 'p06dict000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.22068+08', 'admin', '2026-12-10 22:00:14.22068+08');
INSERT INTO "public"."sys_role_permission" VALUES ('3cca47da077e41a5b7cc28f8fca1b61c', 'r01admin00000000000000000000001', 'p08job0000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.221685+08', 'admin', '2026-12-10 22:00:14.221685+08');
INSERT INTO "public"."sys_role_permission" VALUES ('7afb40a22d724450b6fc561ba244b361', 'r01admin00000000000000000000001', 'p07recycle000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.222847+08', 'admin', '2026-12-10 22:00:14.222847+08');
INSERT INTO "public"."sys_role_permission" VALUES ('99bdb75950d6445186464d26026b406d', 'r01admin00000000000000000000001', 'p03useradd000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.223853+08', 'admin', '2026-12-10 22:00:14.223853+08');
INSERT INTO "public"."sys_role_permission" VALUES ('74e2e768714c46ddbbac30db4d6f8808', 'r01admin00000000000000000000001', 'p03useredit00000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.223853+08', 'admin', '2026-12-10 22:00:14.223853+08');
INSERT INTO "public"."sys_role_permission" VALUES ('4354c7cc065646589fa6effbd140ede6', 'r01admin00000000000000000000001', 'p03userdel000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.225101+08', 'admin', '2026-12-10 22:00:14.225101+08');
INSERT INTO "public"."sys_role_permission" VALUES ('574aae758a65442092aebb348fdf22d5', 'r01admin00000000000000000000001', 'p04roleauth00000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.226691+08', 'admin', '2026-12-10 22:00:14.226691+08');
INSERT INTO "public"."sys_role_permission" VALUES ('b93841efc71845eebb1ff7cf52988c2e', 'r01admin00000000000000000000001', 'p06dictadd000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.227792+08', 'admin', '2026-12-10 22:00:14.227792+08');
INSERT INTO "public"."sys_role_permission" VALUES ('2273d0c6471c45e6941b46df5edb3d8d', 'r01admin00000000000000000000001', 'p06dictedit00000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.228793+08', 'admin', '2026-12-10 22:00:14.228793+08');
INSERT INTO "public"."sys_role_permission" VALUES ('3e3720ba42424313b8b15cec0283f27d', 'r01admin00000000000000000000001', 'p06dictdel000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.231213+08', 'admin', '2026-12-10 22:00:14.231213+08');
INSERT INTO "public"."sys_role_permission" VALUES ('425bfc64911b2435b24704cc38a36ecc', 'r01admin00000000000000000000001', 'p06dictdefault000000000000000001', NULL, NULL, NULL, NULL, 'system', '2026-12-16 00:00:00+08', 'system', '2026-12-16 00:00:00+08');
INSERT INTO "public"."sys_role_permission" VALUES ('c3bb955a95b14ccda55131c3b20d116b', 'r01admin00000000000000000000001', 'p07restore000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.232337+08', 'admin', '2026-12-10 22:00:14.232337+08');
INSERT INTO "public"."sys_role_permission" VALUES ('2eb81b3a6f414d83990401917dc8e056', 'r01admin00000000000000000000001', 'p08jobadd0000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.233409+08', 'admin', '2026-12-10 22:00:14.233409+08');
INSERT INTO "public"."sys_role_permission" VALUES ('dc723b55e2b445a58128445caa09ca4c', 'r01admin00000000000000000000001', 'p08jobedit000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.234159+08', 'admin', '2026-12-10 22:00:14.234159+08');
INSERT INTO "public"."sys_role_permission" VALUES ('ec4cf88dd78d45748032a286688fe6fa', 'r01admin00000000000000000000001', 'p08jobdel0000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.235154+08', 'admin', '2026-12-10 22:00:14.235154+08');
INSERT INTO "public"."sys_role_permission" VALUES ('2b8ef93636af4432805ba0811f832684', 'r01admin00000000000000000000001', 'p08jobrun0000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.236196+08', 'admin', '2026-12-10 22:00:14.236196+08');
INSERT INTO "public"."sys_role_permission" VALUES ('9c59ce2cd1e34a23bec4a1be1d10ff84', 'r01admin00000000000000000000001', 'p08jobpause00000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.238524+08', 'admin', '2026-12-10 22:00:14.238524+08');
INSERT INTO "public"."sys_role_permission" VALUES ('566a385105084bb5860fbf38cc7b2f5e', 'r01admin00000000000000000000001', 'p09file0000000000000000000000001', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:00:14.23961+08', 'admin', '2026-12-10 22:00:14.23961+08');
INSERT INTO "public"."sys_role_permission" VALUES ('fb5f3c3d50004c0f8e20f0fab1d54243', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w00frontsys000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:01:21.670624+08', 'admin', '2026-12-10 22:01:21.670624+08');
INSERT INTO "public"."sys_role_permission" VALUES ('d1952a3cff664e7f86e592fd785cf11e', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w01home0000000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:01:21.672981+08', 'admin', '2026-12-10 22:01:21.672981+08');
INSERT INTO "public"."sys_role_permission" VALUES ('2bc9a4507d89455199bbf2947c6d7767', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w02patient0000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:01:21.674102+08', 'admin', '2026-12-10 22:01:21.674102+08');
INSERT INTO "public"."sys_role_permission" VALUES ('4306e225cfb6443eadd2cb6d2af62c01', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w02patdel00000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:01:21.674635+08', 'admin', '2026-12-10 22:01:21.674635+08');
INSERT INTO "public"."sys_role_permission" VALUES ('66e9bf9112b149e7a23e5ce6aa1fcb80', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w02patedt00000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:01:21.675821+08', 'admin', '2026-12-10 22:01:21.675821+08');
INSERT INTO "public"."sys_role_permission" VALUES ('4e8a2f22abd64159b0df431bce42c295', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w02patadd00000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:01:21.677072+08', 'admin', '2026-12-10 22:01:21.677072+08');
INSERT INTO "public"."sys_role_permission" VALUES ('84d8f21aadae4d058ce51592722b4dbb', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w02patabcl0000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:01:21.678074+08', 'admin', '2026-12-10 22:01:21.678074+08');
INSERT INTO "public"."sys_role_permission" VALUES ('ac0ac3be29804ca49acaf89e4ef7dae5', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w02patabot0000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:01:21.679083+08', 'admin', '2026-12-10 22:01:21.679083+08');
INSERT INTO "public"."sys_role_permission" VALUES ('acfeaa812ad94c52af262a26b6f4d9ca', 'e3ff123c48ae43b9a8f19e01cbcc0a3d', 'w02patabin0000000000000000000000', NULL, NULL, NULL, NULL, 'admin', '2026-12-10 22:01:21.680079+08', 'admin', '2026-12-10 22:01:21.680079+08');
INSERT INTO "public"."sys_role_permission" VALUES ('76ca7d2d7a84fc923d4a2ab9bf9b212d', 'r01admin00000000000000000000001', 'p09auditlog000000000000000000000', NULL, NULL, NULL, NULL, 'system', '2026-12-11 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('c0540069b9fcd13fcd9a63c513315865', 'r01admin00000000000000000000001', 'p09auditdel000000000000000000000', NULL, NULL, NULL, NULL, 'system', '2026-12-11 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('deaf8437cdd0f39d0ef7a85c3d27160f', 'r01admin00000000000000000000001', 'p09auditcln000000000000000000000', NULL, NULL, NULL, NULL, 'system', '2026-12-11 00:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('65c23078c8abf4611c270011aa86f8c9', 'r01admin00000000000000000000001', 'p10table000000000000000000000001', NULL, NULL, NULL, NULL, 'system', '2026-12-17 13:43:25+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('1d598d8ba8134d219574f93428031b77', 'r01admin00000000000000000000001', 'p11fieldpreset000000000000000000', NULL, NULL, NULL, NULL, 'system', '2026-12-17 15:00:00+08', NULL, NULL);
INSERT INTO "public"."sys_role_permission" VALUES ('8cc024bef3dd30a245740747b03c0a36', 'r01admin00000000000000000000001', 'p12datatable00000000000000000000', NULL, NULL, NULL, NULL, 'system', '2026-12-17 15:00:00+08', NULL, NULL);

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
