package com.hsrg.system.modules.dyntable.mapper;

import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.FunctionVO;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.ViewVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ColumnVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ForeignKeyVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.IndexVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.SchemaVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TableVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 动态数据表元数据 Mapper。
 *
 * <p>查询对象为 PostgreSQL 系统目录（information_schema / pg_catalog），
 * 不对应业务实体，因此不使用 BaseMapper，直接以 VO 承载结果。</p>
 *
 * <p>DDL 执行统一走 {@link #executeDdl(String)}，SQL 由方言层生成、service 层校验
 * 标识符后拼接，禁止直接透传用户输入。</p>
 */
@Mapper
public interface DynTableMapper {

    // ---- 元数据查询 ----

    /** 统计指定 schema 下的基表数量 */
    int countTables(@Param("schema") String schema);

    /** 列出数据库中全部非系统 schema（含每个 schema 的表数量） */
    List<SchemaVO> listAllSchemas();

    /** 判断 schema 是否存在 */
    boolean existsSchema(@Param("schema") String schema);

    /** 判断表是否存在 */
    boolean existsTable(@Param("schema") String schema, @Param("table") String table);

    /** 表列表，keyword 为空返回全部 */
    List<TableVO> listTables(@Param("schema") String schema, @Param("kw") String kw);

    /** 字段列表 */
    List<ColumnVO> listColumns(@Param("schema") String schema, @Param("table") String table);

    /** 索引列表 */
    List<IndexVO> listIndexes(@Param("schema") String schema, @Param("table") String table);

    /** 外键约束列表 */
    List<ForeignKeyVO> listForeignKeys(@Param("schema") String schema, @Param("table") String table);

    /** 表注释 */
    String tableComment(@Param("schema") String schema, @Param("table") String table);

    /** 查表的主键约束名（无主键返回 null） */
    String primaryKeyName(@Param("schema") String schema, @Param("table") String table);

    // ---- 视图 / 物化视图 / 函数元数据 ----

    /** 视图与物化视图列表；relkind 为 v / m / null（全部） */
    List<ViewVO> listViews(@Param("schema") String schema,
                           @Param("kw") String kw,
                           @Param("relkind") String relkind);

    /** 判断同 schema 下是否已存在同名视图或物化视图 */
    boolean existsView(@Param("schema") String schema, @Param("name") String name);

    /** 函数列表（按参数签名区分同名重载） */
    List<FunctionVO> listFunctions(@Param("schema") String schema, @Param("kw") String kw);

    /** 判断指定签名的函数是否已存在 */
    boolean existsFunction(@Param("schema") String schema,
                           @Param("name") String name,
                           @Param("arguments") String arguments);

    /** 按完整签名反查函数定义，用于生成回滚 SQL */
    String functionDefinition(@Param("schema") String schema,
                              @Param("name") String name,
                              @Param("arguments") String arguments);

    // ---- DDL 执行 ----

    /**
     * 执行一条 DDL（CREATE / ALTER / COMMENT / DROP 等）。
     * 注意：{@code ${sql}} 为字符串替换，调用方必须保证 SQL 来自方言生成且标识符已校验。
     */
    @Update("${sql}")
    @Options(useGeneratedKeys = false)
    int executeDdl(@Param("sql") String sql);
}
