package com.hsrg.system.modules.logicmenu.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/** 逻辑菜单通用数据接口 DTO。 */
public final class LogicDataDtos {

    private LogicDataDtos() {
    }

    /** 分页查询请求 */
    @Data
    public static class DataListRequest {
        /** 逻辑菜单编码 */
        private String code;
        private long pageNo = 1;
        private long pageSize = 20;
        /** 搜索条件：字段名 -> 值；range 类型值为 [start, end] */
        private Map<String, Object> params;
        /** 排序：字段名 + asc/desc，可选 */
        private String orderColumn;
        private String orderDirection;
    }

    /** 分页结果 */
    @Data
    public static class DataListVO {
        private List<Map<String, Object>> records;
        private long total;
        private long pageNo;
        private long pageSize;
    }

    /** 行数据请求（新增/编辑） */
    @Data
    public static class RowRequest {
        private String code;
        /** 行字段 -> 值 */
        private Map<String, Object> row;
    }

    /** 按主键请求 */
    @Data
    public static class KeyRequest {
        private String code;
        private Object id;
    }

    /** 批量删除请求 */
    @Data
    public static class BatchRequest {
        private String code;
        private List<Object> ids;
    }
}
