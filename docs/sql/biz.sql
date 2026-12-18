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

 Date: 18/12/2026 15:43:00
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
-- Primary Key structure for table biz_devices
-- ----------------------------
ALTER TABLE "biz"."biz_devices" ADD CONSTRAINT "biz_devices_pkey" PRIMARY KEY ("id");
