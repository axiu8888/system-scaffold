package com.hsrg.system.modules.dyntable.dialect;

import com.hsrg.system.modules.dyntable.dto.DynTableDtos.AlterTableRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ColumnVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ForeignKeyVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.CreateTableRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.IndexVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ParsedTableVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TableVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TypeOptionVO;

import java.util.List;

/**
 * 数据表方言：封装「元数据查询」「字段类型映射」「DDL 语法」「标识符引用」等数据库差异。
 * {@code DynTableService} 只面向本接口编排，不感知底层是哪种数据库。
 *
 * <p>新增数据库时新增实现类 + 对应 Mapper XML，配置 {@code system.dyntable.dialect} 即可，
 * service 与前端无需改动。
 */
public interface MetadataDialect {

    /** 方言唯一标识，与配置 system.dyntable.dialect 对应，如 postgresql / mysql */
    String id();

    // ---- 元数据查询 ----

    /** 统计指定 schema 下的表数量 */
    int countTables(String schema);

    /** 判断表是否存在 */
    boolean existsTable(String schema, String table);

    /** 表列表；实现内部负责把关键字包装成对应数据库的 LIKE 形式 */
    List<TableVO> listTables(String schema, String keyword);

    /** 字段列表；实现内部负责回填 {@link ColumnVO#getFullType()} 等派生字段 */
    List<ColumnVO> listColumns(String schema, String table);

    /** 索引列表；实现内部负责回填 {@link IndexVO#getColumns()} 等派生字段 */
    List<IndexVO> listIndexes(String schema, String table);

    /** 外键约束列表 */
    List<ForeignKeyVO> listForeignKeys(String schema, String table);

    /** 表注释 */
    String tableComment(String schema, String table);

    // ---- 类型与标识符 ----

    /** 字段类型 → DDL 类型串，如 varchar(64)、numeric(10,2) */
    String toDdlType(ColumnVO column);

    /** 前端可选字段类型下拉项 */
    List<TypeOptionVO> supportedTypes();

    /** 标识符引用（PostgreSQL 双引号 / MySQL 反引号） */
    String quote(String identifier);

    /** 解析粘贴的 CREATE TABLE ... + COMMENT ON ... 语句为可回填表单的结构（不执行） */
    ParsedTableVO parseCreateSql(String sql);

    /** 根据当前结构生成可拷贝的建表 SQL（含注释、索引、外键） */
    String buildCreateSql(String schema, String table, String comment,
                          List<ColumnVO> columns, List<IndexVO> indexes,
                          List<ForeignKeyVO> foreignKeys);

    // ---- DDL 生成（写操作） ----

    /** 生成 CREATE SCHEMA 语句 */
    String buildCreateSchemaSql(String schema);

    /** 生成建表完整 SQL（含主键、注释、索引），可预览也可执行 */
    String buildCreateTableSql(CreateTableRequest request);

    /** 生成建表的回滚 SQL（DROP TABLE） */
    String buildCreateTableReverseSql(String schema, String table);

    /** 生成改表完整 SQL（加/删字段、加/删索引、改注释） */
    String buildAlterTableSql(AlterTableRequest request);

    /** 生成改表的回滚 SQL；无法自动回滚的操作返回空串并在 service 侧给出提示 */
    String buildAlterTableReverseSql(AlterTableRequest request);

    /** 生成删除表的 DDL（危险操作） */
    String buildDropTableSql(String schema, String table);

    /** 生成表改名的 DDL */
    String buildRenameTableSql(String schema, String oldTable, String newTable);

    /** 将一条或多条 DDL 按语句拆分并逐条执行 */
    void execute(String sql);
}
