package com.hsrg.system.modules.dyntable.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 数据库视图（普通/物化）与函数管理相关 VO / DTO。 */
public final class DynDbObjectDtos {

    private DynDbObjectDtos() {
    }

    /** 视图 / 物化视图元数据 */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ViewVO {
        private String schema;
        private String name;
        /** VIEW / MATERIALIZED_VIEW */
        private String kind;
        /** pg_get_viewdef 反推的查询定义 */
        private String definition;
        private String comment;
        private int columnCount;
        /** 物化视图的估算行数；普通视图为 0 */
        private long estimatedRows;
    }

    /** 函数元数据 */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FunctionVO {
        private String schema;
        private String name;
        /** 参数签名（不含函数名），例如 p_id bigint */
        private String arguments;
        /** 返回类型，例如 text / SETOF record */
        private String returnType;
        private String language;
        /** IMMUTABLE / STABLE / VOLATILE */
        private String volatility;
        /** pg_get_functiondef 反推的完整定义 */
        private String definition;
        private String comment;
    }

    /** 新建 / 修改视图请求 */
    @Data
    @NoArgsConstructor
    public static class ViewSaveRequest {
        private String schema;
        private String name;
        /** VIEW / MATERIALIZED_VIEW */
        private String kind;
        /** 单条只读 SELECT 查询（禁止分号与写操作） */
        private String sql;
        /** 是否使用 CREATE OR REPLACE（物化视图不支持，会先 DROP 再 CREATE） */
        private boolean replace;
        /** 仅物化视图生效：是否 WITH DATA，false 则 WITH NO DATA */
        private boolean withData = true;
        private String comment;
    }

    /** 视图刷新 / 删除请求 */
    @Data
    @NoArgsConstructor
    public static class ViewOpRequest {
        private String schema;
        private String name;
        /** VIEW / MATERIALIZED_VIEW */
        private String kind;
        /** 仅 REFRESH MATERIALIZED VIEW 生效：是否 CONCURRENTLY */
        private boolean concurrently;
    }

    /** 新建函数请求（仅允许 LANGUAGE sql + STABLE/IMMUTABLE + 单条只读 SELECT） */
    @Data
    @NoArgsConstructor
    public static class FunctionSaveRequest {
        private String schema;
        private String name;
        /** 参数列表，例如 p_id bigint, p_type varchar(32)；无参可留空 */
        private String arguments;
        /** 返回类型，例如 text / boolean / TABLE(id bigint, name text) */
        private String returnType;
        /** IMMUTABLE / STABLE */
        private String volatility;
        /** 函数体：单条只读 SELECT 查询 */
        private String body;
        private String comment;
    }

    /** 删除函数请求 */
    @Data
    @NoArgsConstructor
    public static class FunctionOpRequest {
        private String schema;
        private String name;
        /** 参数签名，无参留空；必须与 pg_get_function_identity_arguments 一致 */
        private String arguments;
    }
}
