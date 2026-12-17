package com.hsrg.system.modules.dyntable.service.impl;

import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.config.DynTableProperties;
import com.hsrg.system.modules.dyntable.dialect.MetadataDialect;
import com.hsrg.system.modules.dyntable.dialect.MetadataDialectResolver;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.AlterTableRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ColumnDef;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ColumnVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.CreateTableRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ForeignKeyVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.IndexDef;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.IndexVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ParsedTableVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.SchemaVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.SqlPreviewVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TableDetailVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TableVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TypeOptionVO;
import com.hsrg.system.modules.dyntable.mapper.DynTableMapper;
import com.hsrg.system.modules.dyntable.service.DynTableService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 动态数据表服务（纯业务编排）。
 *
 * <p>只负责：功能开关 / schema 权限 / 标识符校验、结果组装；
 * 元数据查询与 DDL 生成执行全部委托 {@link MetadataDialect}。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DynTableServiceImpl implements DynTableService {

    private static final Pattern IDENTIFIER = Pattern.compile("^[A-Za-z_][A-Za-z0-9_]*$");

    private final MetadataDialectResolver dialectResolver;
    private final DynTableProperties properties;
    private final DynTableMapper dynTableMapper;

    // ============ 只读 ============

    @Override
    public List<SchemaVO> listSchemas() {
        requireEnabled();
        List<SchemaVO> raw = dynTableMapper.listAllSchemas();
        List<SchemaVO> result = new ArrayList<>();
        if (raw != null) {
            for (SchemaVO s : raw) {
                s.setEditable(!properties.isProtected(s.getName()));
                result.add(s);
            }
        }
        return result;
    }

    @Override
    public List<TableVO> listTables(String schema, String keyword) {
        requireSchemaViewable(schema);
        return dialectResolver.current().listTables(schema, keyword);
    }

    @Override
    public TableDetailVO getTableDetail(String schema, String table) {
        requireSchemaViewable(schema);
        requireIdentifier(table, "表名");

        MetadataDialect dialect = dialectResolver.current();
        if (!dialect.existsTable(schema, table)) {
            throw new BizException("表不存在：" + schema + "." + table);
        }
        List<ColumnVO> columns = dialect.listColumns(schema, table);
        List<IndexVO> indexes = dialect.listIndexes(schema, table);
        List<ForeignKeyVO> foreignKeys = dialect.listForeignKeys(schema, table);
        String comment = dialect.tableComment(schema, table);

        TableDetailVO detail = new TableDetailVO();
        detail.setSchema(schema);
        detail.setTableName(table);
        detail.setComment(comment == null ? "" : comment);
        detail.setColumns(columns);
        detail.setIndexes(indexes);
        detail.setForeignKeys(foreignKeys);
        detail.setCreateSql(dialect.buildCreateSql(schema, table, detail.getComment(), columns, indexes, foreignKeys));
        return detail;
    }

    @Override
    public List<TypeOptionVO> listColumnTypes() {
        requireEnabled();
        return dialectResolver.current().supportedTypes();
    }

    @Override
    public ParsedTableVO parseCreateSql(String sql) {
        requireEnabled();
        return dialectResolver.current().parseCreateSql(sql);
    }

    // ============ 写操作 ============

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createSchema(String name) {
        requireWritable();
        requireIdentifier(name, "schema 名称");
        if (dynTableMapper.existsSchema(name)) {
            throw new BizException("schema 已存在：" + name);
        }
        if (properties.isProtected(name)) {
            throw new BizException("该 schema 名称受保护，不可创建：" + name);
        }
        MetadataDialect dialect = dialectResolver.current();
        dialect.execute(dialect.buildCreateSchemaSql(name));
        log.info("动态数据表：创建 schema {}", name);
    }

    @Override
    public SqlPreviewVO previewCreateTable(CreateTableRequest req) {
        requireEditableSchema(req.getSchema());
        validateCreateRequest(req);
        MetadataDialect dialect = dialectResolver.current();
        String sql = dialect.buildCreateTableSql(req);
        String reverse = dialect.buildCreateTableReverseSql(req.getSchema(), req.getTableName());
        return new SqlPreviewVO(sql, reverse, "建表操作将在 " + req.getSchema() + " 下创建新表。");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createTable(CreateTableRequest req) {
        requireWritable();
        requireEditableSchema(req.getSchema());
        validateCreateRequest(req);
        MetadataDialect dialect = dialectResolver.current();
        if (dialect.existsTable(req.getSchema(), req.getTableName())) {
            throw new BizException("表已存在：" + req.getSchema() + "." + req.getTableName());
        }
        dialect.execute(dialect.buildCreateTableSql(req));
        log.info("动态数据表：创建表 {}.{}", req.getSchema(), req.getTableName());
    }

    @Override
    public SqlPreviewVO previewAlterTable(AlterTableRequest req) {
        requireEditableSchema(req.getSchema());
        validateAlterRequest(req);
        MetadataDialect dialect = dialectResolver.current();
        if (!dialect.existsTable(req.getSchema(), req.getTableName())) {
            throw new BizException("表不存在：" + req.getSchema() + "." + req.getTableName());
        }
        String sql = dialect.buildAlterTableSql(req);
        String reverse = dialect.buildAlterTableReverseSql(req);
        boolean destructive = (req.getDropColumns() != null && !req.getDropColumns().isEmpty())
                || (req.getDropIndexes() != null && !req.getDropIndexes().isEmpty());
        String warning = destructive
                ? "⚠ 该变更包含删除字段/索引操作，删除的数据不可恢复，请谨慎执行并备份。"
                : "变更将在事务内执行，出错自动回滚。";
        return new SqlPreviewVO(sql, reverse, warning);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void alterTable(AlterTableRequest req) {
        requireWritable();
        requireEditableSchema(req.getSchema());
        validateAlterRequest(req);
        MetadataDialect dialect = dialectResolver.current();
        if (!dialect.existsTable(req.getSchema(), req.getTableName())) {
            throw new BizException("表不存在：" + req.getSchema() + "." + req.getTableName());
        }
        dialect.execute(dialect.buildAlterTableSql(req));
        log.info("动态数据表：编辑表 {}.{}", req.getSchema(), req.getTableName());
    }

    // ============ 校验 ============

    private void requireEnabled() {
        if (!properties.isEnabled()) {
            throw new BizException("数据表管理功能已关闭");
        }
    }

    private void requireWritable() {
        requireEnabled();
        if (properties.isReadOnly()) {
            throw new BizException("当前为只读模式，禁止建表/改表，请在配置中开启写入");
        }
    }

    /** 查看：功能开启 + schema 非空 + 合法标识符（受保护 schema 也可查看） */
    private void requireSchemaViewable(String schema) {
        requireEnabled();
        requireIdentifier(schema, "schema");
    }

    /** 编辑：在查看基础上，额外禁止受保护 schema */
    private void requireEditableSchema(String schema) {
        requireSchemaViewable(schema);
        if (properties.isProtected(schema)) {
            throw new BizException("schema「" + schema + "」为受保护模式，仅可查看，不可编辑");
        }
    }

    private void validateCreateRequest(CreateTableRequest req) {
        if (req == null) {
            throw new BizException("请求为空");
        }
        requireIdentifier(req.getTableName(), "表名");
        List<ColumnDef> cols = req.getColumns();
        if (cols == null || cols.isEmpty()) {
            throw new BizException("至少需要定义一个字段");
        }
        Set<String> names = new HashSet<>();
        int pkCount = 0;
        for (ColumnDef col : cols) {
            requireIdentifier(col.getName(), "字段名");
            String lower = col.getName().toLowerCase(Locale.ROOT);
            if (!names.add(lower)) {
                throw new BizException("字段名重复：" + col.getName());
            }
            if (col.isPrimaryKey()) {
                pkCount++;
            }
        }
        if (pkCount == 0) {
            throw new BizException("至少需要指定一个主键字段");
        }
        if (pkCount > 1) {
            throw new BizException("当前仅支持单字段主键");
        }
        Set<String> idxNames = new HashSet<>();
        if (req.getIndexes() != null) {
            for (IndexDef idx : req.getIndexes()) {
                if (StringUtils.hasText(idx.getName())) {
                    requireIdentifier(idx.getName(), "索引名");
                    if (!idxNames.add(idx.getName().toLowerCase(Locale.ROOT))) {
                        throw new BizException("索引名重复：" + idx.getName());
                    }
                }
                if (idx.getColumns() == null || idx.getColumns().isEmpty()) {
                    throw new BizException("索引至少需要一个字段");
                }
                for (String c : idx.getColumns()) {
                    requireIdentifier(c, "索引字段");
                }
            }
        }
    }

    private void validateAlterRequest(AlterTableRequest req) {
        if (req == null) {
            throw new BizException("请求为空");
        }
        requireIdentifier(req.getTableName(), "表名");
        boolean hasChange = (req.getAddColumns() != null && !req.getAddColumns().isEmpty())
                || (req.getDropColumns() != null && !req.getDropColumns().isEmpty())
                || (req.getAddIndexes() != null && !req.getAddIndexes().isEmpty())
                || (req.getDropIndexes() != null && !req.getDropIndexes().isEmpty())
                || req.isCommentChanged();
        if (!hasChange) {
            throw new BizException("没有任何变更");
        }
        if (req.getAddColumns() != null) {
            for (ColumnDef col : req.getAddColumns()) {
                requireIdentifier(col.getName(), "字段名");
            }
        }
        for (String col : nullSafe(req.getDropColumns())) {
            requireIdentifier(col, "待删除字段名");
        }
        for (String idx : nullSafe(req.getDropIndexes())) {
            requireIdentifier(idx, "待删除索引名");
        }
        if (req.getAddIndexes() != null) {
            for (IndexDef idx : req.getAddIndexes()) {
                if (StringUtils.hasText(idx.getName())) {
                    requireIdentifier(idx.getName(), "索引名");
                }
                for (String c : nullSafe(idx.getColumns())) {
                    requireIdentifier(c, "索引字段");
                }
            }
        }
    }

    private void requireIdentifier(String value, String label) {
        if (!StringUtils.hasText(value) || !IDENTIFIER.matcher(value).matches()) {
            throw new BizException(label + "不合法，只允许字母、数字、下划线，且以字母或下划线开头：" + value);
        }
        if (value.length() > 63) {
            throw new BizException(label + "过长，PostgreSQL 标识符最长 63 字符");
        }
    }

    private <T> List<T> nullSafe(List<T> list) {
        return list == null ? java.util.Collections.emptyList() : list;
    }
}
