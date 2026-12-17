package com.hsrg.system.modules.dyntable.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** 动态数据表管理相关 VO / DTO，集中在内部类，避免文件过碎。 */
public final class DynTableDtos {

    private DynTableDtos() {
    }

    // ============ 查询返回 VO ============

    /** 建表弹窗用的预设字段 VO（字段结构 + 是否默认选中） */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TableFieldPresetVO {
        private String columnName;
        private String dataType;
        private Integer length;
        private Integer precision;
        private Integer scale;
        private boolean nullable;
        private String defaultValue;
        private String comment;
        private boolean defaultSelected;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SchemaVO {
        private String name;
        private int tableCount;
        /** 是否可编辑（受保护 schema 为 false，只能查看） */
        private boolean editable;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TableVO {
        private String schema;
        private String tableName;
        private String comment;
        private int columnCount;
        private long estimatedRows;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ColumnVO {
        private String name;
        /** information_schema 原始 data_type */
        private String dataType;
        /** 可直接放进 DDL 的类型，例如 varchar(64)、numeric(10,2) */
        private String fullType;
        private Integer maxLength;
        private Integer precision;
        private Integer scale;
        private boolean nullable;
        private String defaultValue;
        private String comment;
        private boolean primaryKey;
        private boolean autoIncrement;
        private int ordinalPosition;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class IndexVO {
        private String name;
        private boolean unique;
        private String columns;
        private String method;
        private String definition;
    }

    /** 外键约束 */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ForeignKeyVO {
        /** 约束名 */
        private String name;
        /** 本表列（逗号分隔，按位置顺序） */
        private String columns;
        /** 引用的 schema */
        private String refSchema;
        /** 引用的表 */
        private String refTable;
        /** 引用的列（逗号分隔，按位置顺序） */
        private String refColumns;
        /** 删除规则：NO ACTION / RESTRICT / CASCADE / SET NULL / SET DEFAULT */
        private String onDelete;
        /** 更新规则 */
        private String onUpdate;
        /** 完整定义（可直接执行的 ALTER 语句片段） */
        private String definition;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TableDetailVO {
        private String schema;
        private String tableName;
        private String comment;
        private List<ColumnVO> columns;
        private List<IndexVO> indexes;
        private List<ForeignKeyVO> foreignKeys;
        /** 由当前结构反推的建表 + 注释 + 索引 + 外键 SQL，供拷贝 */
        private String createSql;
    }

    /** 可选字段类型下拉项 */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TypeOptionVO {
        private String value;
        private String label;
    }

    /** 粘贴 DDL 解析结果：结构可直接回填建表表单 */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ParsedTableVO {
        private String schema;
        private String tableName;
        private String comment;
        private List<ColumnDef> columns;
        private List<IndexDef> indexes;
    }

    /** SQL 预览结果 */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SqlPreviewVO {
        /** 正向 SQL（可执行） */
        private String sql;
        /** 反向回滚 SQL（提示用，部分操作不可回滚则为空串） */
        private String reverseSql;
        /** 风险提示 */
        private String warning;
    }

    // ============ 写操作输入 DTO ============

    @Data
    @NoArgsConstructor
    public static class SchemaCreateRequest {
        private String name;
    }

    /** 粘贴 DDL 解析请求 */
    @Data
    @NoArgsConstructor
    public static class ParseSqlRequest {
        private String sql;
    }

    /** 字段定义（建表 / 加字段共用） */
    @Data
    @NoArgsConstructor
    public static class ColumnDef {
        private String name;
        /** 逻辑类型：varchar / char / text / int2 / int4 / int8 / numeric / bool / date / timestamp / timestamptz / jsonb / uuid */
        private String dataType;
        private Integer length;
        private Integer precision;
        private Integer scale;
        private boolean nullable = true;
        private boolean primaryKey = false;
        private boolean autoIncrement = false;
        private String defaultValue;
        private String comment;
    }

    /** 索引定义 */
    @Data
    @NoArgsConstructor
    public static class IndexDef {
        /** 索引名，为空则自动生成 */
        private String name;
        private boolean unique = false;
        /** 索引列（按顺序） */
        private List<String> columns;
        /** 索引方法：btree / hash / gin / gist，默认 btree */
        private String method;
    }

    @Data
    @NoArgsConstructor
    public static class CreateTableRequest {
        private String schema;
        private String tableName;
        private String comment;
        private List<ColumnDef> columns;
        private List<IndexDef> indexes;
    }

    @Data
    @NoArgsConstructor
    public static class AlterTableRequest {
        private String schema;
        private String tableName;
        /** 表注释；为 null 表示不修改 */
        private String comment;
        /** 是否修改表注释（用于区分"不改"与"清空"） */
        private boolean commentChanged = false;
        private List<ColumnDef> addColumns;
        private List<String> dropColumns;
        private List<IndexDef> addIndexes;
        private List<String> dropIndexes;
    }
}
