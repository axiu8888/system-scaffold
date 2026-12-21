/*
 Navicat Premium Data Transfer

 Source Server         : pg__192.168.1.92
 Source Server Type    : PostgreSQL
 Source Server Version : 150003 (150003)
 Source Host           : 192.168.1.92:55432
 Source Catalog        : scaffold
 Source Schema         : biz

 Target Server Type    : PostgreSQL
 Target Server Version : 150003 (150003)
 File Encoding         : 65001

 Date: 21/12/2026 12:14:39
*/


-- ----------------------------
-- Table structure for biz_devices
-- ----------------------------
DROP TABLE IF EXISTS "biz"."biz_devices";
CREATE TABLE "biz"."biz_devices" (
  "id" int8 NOT NULL,
  "name" varchar(64) COLLATE "pg_catalog"."default",
  "sn" varchar(35) COLLATE "pg_catalog"."default",
  "type" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "org_id" varchar(32) COLLATE "pg_catalog"."default",
  "mac" varchar(32) COLLATE "pg_catalog"."default",
  "extras" text COLLATE "pg_catalog"."default",
  "create_by" varchar(32) COLLATE "pg_catalog"."default",
  "create_time" timestamptz(6) NOT NULL DEFAULT now(),
  "update_by" varchar(32) COLLATE "pg_catalog"."default",
  "update_time" timestamptz(6)
)
;
COMMENT ON COLUMN "biz"."biz_devices"."name" IS '设备名';
COMMENT ON COLUMN "biz"."biz_devices"."sn" IS '设备ID或序号';
COMMENT ON COLUMN "biz"."biz_devices"."type" IS '类型';
COMMENT ON COLUMN "biz"."biz_devices"."org_id" IS '机构ID';
COMMENT ON COLUMN "biz"."biz_devices"."mac" IS 'MAC地址';
COMMENT ON COLUMN "biz"."biz_devices"."extras" IS '额外信息';
COMMENT ON COLUMN "biz"."biz_devices"."create_by" IS '创建人';
COMMENT ON COLUMN "biz"."biz_devices"."create_time" IS '创建时间';
COMMENT ON COLUMN "biz"."biz_devices"."update_by" IS '更新人';
COMMENT ON COLUMN "biz"."biz_devices"."update_time" IS '更新时间';
COMMENT ON TABLE "biz"."biz_devices" IS '设备表';

-- ----------------------------
-- Records of biz_devices
-- ----------------------------
INSERT INTO "biz"."biz_devices" VALUES (921588811094294528, '01001234', '01001234', 'collector', '7602aadd5f8a4f5fa64bb99c41f87611', NULL, NULL, NULL, '2026-12-18 10:24:57.568448+08', NULL, NULL);

-- ----------------------------
-- Table structure for biz_patients
-- ----------------------------
DROP TABLE IF EXISTS "biz"."biz_patients";
CREATE TABLE "biz"."biz_patients" (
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
COMMENT ON COLUMN "biz"."biz_patients"."id" IS '主键ID';
COMMENT ON COLUMN "biz"."biz_patients"."patient_type" IS '患者类型';
COMMENT ON COLUMN "biz"."biz_patients"."name" IS '姓名';
COMMENT ON COLUMN "biz"."biz_patients"."gender" IS '性别';
COMMENT ON COLUMN "biz"."biz_patients"."age" IS '年龄';
COMMENT ON COLUMN "biz"."biz_patients"."medical_no" IS '就诊号/病历号';
COMMENT ON COLUMN "biz"."biz_patients"."dept" IS '科室';
COMMENT ON COLUMN "biz"."biz_patients"."bed" IS '床位';
COMMENT ON COLUMN "biz"."biz_patients"."status" IS '状态（1启用 0停用）';
COMMENT ON COLUMN "biz"."biz_patients"."admit_date" IS '入院日期';
COMMENT ON COLUMN "biz"."biz_patients"."remark" IS '备注';
COMMENT ON COLUMN "biz"."biz_patients"."del_flag" IS '删除标记（0正常 1删除）';
COMMENT ON COLUMN "biz"."biz_patients"."create_by" IS '创建人';
COMMENT ON COLUMN "biz"."biz_patients"."create_time" IS '创建时间';
COMMENT ON COLUMN "biz"."biz_patients"."update_by" IS '更新人';
COMMENT ON COLUMN "biz"."biz_patients"."update_time" IS '更新时间';
COMMENT ON TABLE "biz"."biz_patients" IS '患者信息';

-- ----------------------------
-- Records of biz_patients
-- ----------------------------
INSERT INTO "biz"."biz_patients" VALUES ('p01zy2026110010000000000000001', 'inpatient', '张建国', '男', 68, 'ZY202611001', '呼吸内科', '301-1', '住院中', '2026-11-20', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "biz"."biz_patients" VALUES ('p02zy2026110020000000000000001', 'inpatient', '李秀兰', '女', 72, 'ZY202611002', '心内科', '305-2', '住院中', '2026-11-18', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "biz"."biz_patients" VALUES ('p03zy2026110030000000000000001', 'inpatient', '王志强', '男', 55, 'ZY202611003', '骨科', '402-3', '待手术', '2026-11-22', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "biz"."biz_patients" VALUES ('p04zy2026110040000000000000001', 'inpatient', '陈静', '女', 43, 'ZY202611004', '神经内科', '208-1', '住院中', '2026-11-15', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "biz"."biz_patients" VALUES ('p05zy2026100880000000000000001', 'outpatient', '刘芳', '女', 61, 'ZY202610088', '呼吸内科', '-', '已出院', '2026-10-28', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "biz"."biz_patients" VALUES ('p06zy2026100920000000000000001', 'outpatient', '赵明', '男', 49, 'ZY202610092', '普外科', '-', '已出院', '2026-10-30', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "biz"."biz_patients" VALUES ('p07zy2026110100000000000000001', 'outpatient', '孙丽', '女', 36, 'ZY202611010', '康复科', '-', '已出院', '2026-11-02', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "biz"."biz_patients" VALUES ('p08mz2026112010000000000000001', 'clinic', '周杰', '男', 29, 'MZ202611201', '门诊内科', '-', '已接诊', '2026-11-25', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);
INSERT INTO "biz"."biz_patients" VALUES ('p09mz2026112050000000000000001', 'clinic', '吴婷', '女', 34, 'MZ202611205', '门诊外科', '-', '待接诊', '2026-11-26', '', 0, 'system', '2026-11-27 00:00:00+08', NULL, NULL);

-- ----------------------------
-- Primary Key structure for table biz_devices
-- ----------------------------
ALTER TABLE "biz"."biz_devices" ADD CONSTRAINT "biz_devices_pkey" PRIMARY KEY ("id");

-- ----------------------------
-- Indexes structure for table biz_patients
-- ----------------------------
CREATE INDEX "idx_biz_patients_medical_no" ON "biz"."biz_patients" USING btree (
  "medical_no" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_biz_patients_type" ON "biz"."biz_patients" USING btree (
  "patient_type" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Primary Key structure for table biz_patients
-- ----------------------------
ALTER TABLE "biz"."biz_patients" ADD CONSTRAINT "biz_patients_pkey" PRIMARY KEY ("id");
