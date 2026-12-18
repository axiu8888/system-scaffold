package com.hsrg.system.modules.dyntable.dialect;

import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.AlterTableRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ColumnDef;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ColumnVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.CreateTableRequest;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ForeignKeyVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.IndexDef;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.IndexVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ModifiedColumn;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ParsedTableVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TableVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.TypeOptionVO;
import com.hsrg.system.modules.dyntable.mapper.DynTableMapper;
import lombok.RequiredArgsConstructor;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Table;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.comment.Comment;
import net.sf.jsqlparser.statement.create.table.ColDataType;
import net.sf.jsqlparser.statement.create.table.ColumnDefinition;
import net.sf.jsqlparser.statement.create.table.CreateTable;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * PostgreSQL 元数据方言。
 *
 * <p>系统目录查询走 {@link DynTableMapper}；类型映射、DDL 语法、标识符引用
 * 均为 PG 特有实现，集中在此，便于将来替换其他数据库方言。</p>
 */
@Component
@RequiredArgsConstructor
public class PostgreSqlMetadataDialect implements MetadataDialect {

    public static final String ID = "postgresql";

    private static final Pattern IDENTIFIER = Pattern.compile("^[A-Za-z_][A-Za-z0-9_]*$");
    /** 允许的逻辑字段类型 */
    private static final Set<String> LOGICAL_TYPES = Set.of(
            "varchar", "char", "text", "int2", "int4", "int8", "numeric",
            "bool", "date", "timestamp", "timestamptz", "jsonb", "uuid");
    /** PostgreSQL 只有整数类型支持 GENERATED ... AS IDENTITY 自增 */
    private static final Set<String> INTEGER_TYPES = Set.of("int2", "int4", "int8", "smallint", "integer", "bigint");
    /** 外键 ON DELETE / ON UPDATE 规则白名单 */
    private static final Set<String> FK_RULES = Set.of(
            "NO ACTION", "RESTRICT", "CASCADE", "SET NULL", "SET DEFAULT");

    private final DynTableMapper dynTableMapper;

    @Override
    public String id() {
        return ID;
    }

    // ============ 粘贴 DDL 解析（基于 JSqlParser） ============

    @Override
    public ParsedTableVO parseCreateSql(String sql) {
        if (!StringUtils.hasText(sql)) {
            throw new BizException("SQL 不能为空");
        }
        try {
            // 1. 拆成多条语句，分别交给 JSqlParser 解析
            List<Statement> statements = CCJSqlParserUtil.parseStatements(sql).getStatements();
            CreateTable create = null;
            String tableComment = null;
            Map<String, String> colComments = new LinkedHashMap<>();

            for (Statement st : statements) {
                if (st instanceof CreateTable ct) {
                    create = ct;
                } else if (st instanceof Comment comment) {
                    String value = comment.getComment() != null ? comment.getComment().getValue() : null;
                    if (comment.getTable() != null && comment.getColumn() == null) {
                        tableComment = value;
                    } else if (comment.getColumn() != null) {
                        String colName = unquote(comment.getColumn().getColumnName());
                        colComments.put(colName.toLowerCase(Locale.ROOT), value);
                    }
                }
            }
            if (create == null) {
                throw new BizException("未找到 CREATE TABLE 语句");
            }

            // 2. schema / 表名
            Table table = create.getTable();
            String schema = unquote(table.getSchemaName());
            String tableName = unquote(table.getName());
            if (!tableName.isEmpty() && !IDENTIFIER.matcher(tableName).matches()) {
                throw new BizException("表名不合法：" + tableName);
            }

            // 3. 表级主键：JSqlParser 把 PRIMARY KEY(...) 放进 getIndexes() 的字符串
            Set<String> tablePk = new LinkedHashSet<>();
            for (Object idx : create.getIndexes()) {
                String idxStr = String.valueOf(idx);
                Matcher pk = Pattern.compile("PRIMARY\\s+KEY\\s*\\(([^)]*)\\)", Pattern.CASE_INSENSITIVE).matcher(idxStr);
                if (pk.find()) {
                    for (String c : pk.group(1).split(",")) {
                        String cn = unquote(c.trim());
                        if (!cn.isEmpty()) tablePk.add(cn.toLowerCase(Locale.ROOT));
                    }
                }
            }

            // 4. 字段
            List<ColumnDef> columns = new ArrayList<>();
            for (Object obj : create.getColumnDefinitions()) {
                if (!(obj instanceof ColumnDefinition cdef)) continue;
                ColumnDef col = new ColumnDef();
                col.setName(unquote(cdef.getColumnName()));
                col.setNullable(true);

                // 类型 + 参数
                ColDataType dataType = cdef.getColDataType();
                if (dataType != null) {
                    col.setDataType(normalizeType(dataType.getDataType()));
                    List<String> args = dataType.getArgumentsStringList();
                    if ("numeric".equals(col.getDataType()) && args != null && !args.isEmpty()) {
                        try {
                            col.setPrecision(Integer.parseInt(args.get(0).trim()));
                            if (args.size() > 1) col.setScale(Integer.parseInt(args.get(1).trim()));
                        } catch (NumberFormatException ignored) {
                            // 忽略非数字参数
                        }
                    } else if (("varchar".equals(col.getDataType()) || "char".equals(col.getDataType()))
                            && args != null && !args.isEmpty()) {
                        try {
                            col.setLength(Integer.parseInt(args.get(0).trim()));
                        } catch (NumberFormatException ignored) {
                            // 忽略非数字参数
                        }
                    }
                } else {
                    col.setDataType("text");
                }

                // 约束：NOT NULL / PRIMARY KEY / DEFAULT / IDENTITY
                List<String> specs = cdef.getColumnSpecs();
                if (specs != null) {
                    String upper = String.join(" ", specs).toUpperCase(Locale.ROOT);
                    if (upper.contains("NOT NULL")) col.setNullable(false);
                    if (upper.contains("PRIMARY KEY")) { col.setPrimaryKey(true); col.setNullable(false); }
                    boolean identity = upper.contains("IDENTITY") || upper.contains("AUTOINCREMENT") || upper.contains("SERIAL");
                    if (identity) col.setAutoIncrement(true);
                    // GENERATED ... AS IDENTITY 里也含 DEFAULT，需跳过，避免把 "AS" 当默认值
                    if (!identity) {
                        for (int i = 0; i < specs.size(); i++) {
                            if ("DEFAULT".equalsIgnoreCase(specs.get(i)) && i + 1 < specs.size()) {
                                col.setDefaultValue(specs.get(i + 1));
                                break;
                            }
                        }
                    }
                }
                // 表级主键合并
                if (tablePk.contains(col.getName().toLowerCase(Locale.ROOT))) {
                    col.setPrimaryKey(true);
                    col.setNullable(false);
                }
                // 字段注释
                String cm = colComments.get(col.getName().toLowerCase(Locale.ROOT));
                if (cm != null) col.setComment(cm);
                columns.add(col);
            }
            if (columns.isEmpty()) {
                throw new BizException("未解析到任何字段");
            }

            return ParsedTableVO.builder()
                    .schema(schema)
                    .tableName(tableName)
                    .comment(tableComment)
                    .columns(columns)
                    .indexes(new ArrayList<>())
                    .build();
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException("SQL 解析失败：" + e.getMessage());
        }
    }

    /** PG 类型别名 → 项目逻辑类型 */
    private String normalizeType(String raw) {
        if (raw == null) return "text";
        String type = raw.toLowerCase(Locale.ROOT);
        switch (type) {
            case "character varying": case "varchar": return "varchar";
            case "character": case "char": return "char";
            case "smallint": case "int2": return "int2";
            case "integer": case "int": case "int4": return "int4";
            case "bigint": case "int8": return "int8";
            case "decimal": return "numeric";
            case "boolean": case "bool": return "bool";
            case "timestamp with time zone": return "timestamptz";
            case "timestamp without time zone": return "timestamp";
            default: return LOGICAL_TYPES.contains(type) ? type : "text";
        }
    }

    /** 去掉标识符外层的双引号 */
    private String unquote(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }


    // ============ 元数据查询 ============

    @Override
    public int countTables(String schema) {
        return dynTableMapper.countTables(schema);
    }

    @Override
    public boolean existsTable(String schema, String table) {
        return dynTableMapper.existsTable(schema, table);
    }

    @Override
    public List<TableVO> listTables(String schema, String keyword) {
        String kw = StringUtils.hasText(keyword)
                ? "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%"
                : null;
        return dynTableMapper.listTables(schema, kw);
    }

    @Override
    public List<ForeignKeyVO> listForeignKeys(String schema, String table) {
        return dynTableMapper.listForeignKeys(schema, table);
    }

    @Override
    public List<ColumnVO> listColumns(String schema, String table) {
        List<ColumnVO> columns = dynTableMapper.listColumns(schema, table);
        for (ColumnVO col : columns) {
            col.setFullType(toDdlType(col));
        }
        return columns;
    }

    @Override
    public List<IndexVO> listIndexes(String schema, String table) {
        List<IndexVO> indexes = dynTableMapper.listIndexes(schema, table);
        for (IndexVO idx : indexes) {
            idx.setColumns(parseIndexColumns(idx));
        }
        return indexes;
    }

    @Override
    public String tableComment(String schema, String table) {
        return dynTableMapper.tableComment(schema, table);
    }

    // ============ 类型与标识符 ============

    @Override
    public String toDdlType(ColumnVO column) {
        String type = column.getDataType();
        if (type == null) {
            return "text";
        }
        String lower = type.toLowerCase(Locale.ROOT);
        if (lower.contains("character varying") || lower.contains("varchar")) {
            return column.getMaxLength() != null
                    ? "varchar(" + column.getMaxLength() + ")"
                    : "varchar";
        }
        if (lower.contains("character") && !lower.contains("varying")) {
            return column.getMaxLength() != null
                    ? "char(" + column.getMaxLength() + ")"
                    : "char";
        }
        if (lower.contains("numeric") || lower.contains("decimal")) {
            if (column.getPrecision() != null && column.getScale() != null) {
                return "numeric(" + column.getPrecision() + "," + column.getScale() + ")";
            }
            if (column.getPrecision() != null) {
                return "numeric(" + column.getPrecision() + ")";
            }
            return "numeric";
        }
        return type;
    }

    @Override
    public List<TypeOptionVO> supportedTypes() {
        List<TypeOptionVO> list = new ArrayList<>();
        list.add(new TypeOptionVO("varchar", "varchar(n) 变长字符串"));
        list.add(new TypeOptionVO("char", "char(n) 定长字符串"));
        list.add(new TypeOptionVO("text", "text 长文本"));
        list.add(new TypeOptionVO("int2", "smallint 短整型"));
        list.add(new TypeOptionVO("int4", "integer 整型"));
        list.add(new TypeOptionVO("int8", "bigint 长整型"));
        list.add(new TypeOptionVO("numeric", "numeric(p,s) 精确数值"));
        list.add(new TypeOptionVO("bool", "boolean 布尔"));
        list.add(new TypeOptionVO("date", "date 日期"));
        list.add(new TypeOptionVO("timestamp", "timestamp 时间戳"));
        list.add(new TypeOptionVO("timestamptz", "timestamptz 带时区时间戳"));
        list.add(new TypeOptionVO("jsonb", "jsonb JSON"));
        list.add(new TypeOptionVO("uuid", "uuid"));
        return list;
    }

    @Override
    public String quote(String identifier) {
        return "\"" + (identifier == null ? "" : identifier.replace("\"", "\"\"")) + "\"";
    }

    // ============ 反推建表 SQL（只读展示） ============

    @Override
    public String buildCreateSql(String schema, String table, String comment,
                                 List<ColumnVO> columns, List<IndexVO> indexes,
                                 List<ForeignKeyVO> foreignKeys) {
        StringBuilder sb = new StringBuilder();
        String qualified = quote(schema) + '.' + quote(table);

        // 顶部说明注释
        sb.append("-- ------------------------------------------------------------\n");
        sb.append("-- 表：").append(qualified).append('\n');
        if (StringUtils.hasText(comment)) {
            sb.append("-- 说明：").append(inlineComment(comment)).append('\n');
        }
        sb.append("-- 由「数据库管理」根据当前结构反推生成，仅供参考\n");
        sb.append("-- ------------------------------------------------------------\n\n");

        sb.append("CREATE TABLE ").append(qualified).append(" (\n");

        Set<String> pkColumns = new LinkedHashSet<>();
        for (ColumnVO col : columns) {
            if (col.isPrimaryKey()) {
                pkColumns.add(col.getName());
            }
            sb.append("  ").append(quote(col.getName())).append(' ').append(toDdlType(col));
            if (!col.isNullable()) {
                sb.append(" NOT NULL");
            }
            if (col.getDefaultValue() != null) {
                sb.append(" DEFAULT ").append(col.getDefaultValue());
            }
            sb.append(",\n");
        }
        if (!pkColumns.isEmpty()) {
            sb.append("  PRIMARY KEY (");
            int i = 0;
            for (String pk : pkColumns) {
                if (i++ > 0) {
                    sb.append(", ");
                }
                sb.append(quote(pk));
            }
            sb.append("),\n");
        }
        int len = sb.length();
        if (len >= 2 && sb.charAt(len - 2) == ',') {
            sb.delete(len - 2, len);
        }
        sb.append("\n);\n");

        // 注释段：COMMENT ON 语句
        boolean hasTableComment = StringUtils.hasText(comment);
        boolean hasAnyColumnComment = columns.stream().anyMatch(c -> StringUtils.hasText(c.getComment()));
        if (hasTableComment || hasAnyColumnComment) {
            sb.append("\n-- 表 / 字段注释\n");
            if (hasTableComment) {
                sb.append("COMMENT ON TABLE ").append(qualified)
                        .append(" IS '").append(escapeLiteral(comment)).append("';\n");
            }
            for (ColumnVO col : columns) {
                if (StringUtils.hasText(col.getComment())) {
                    sb.append("COMMENT ON COLUMN ").append(qualified).append('.').append(quote(col.getName()))
                            .append(" IS '").append(escapeLiteral(col.getComment())).append("';\n");
                }
            }
        }

        // 索引段：主键索引（*_pkey）跳过，因为 CREATE TABLE 里已有 PRIMARY KEY
        List<String> indexDdls = new ArrayList<>();
        for (IndexVO idx : indexes) {
            if (idx.getName() != null && idx.getName().endsWith("_pkey")) {
                continue;
            }
            indexDdls.add(buildIndexDdl(qualified, idx));
        }
        if (!indexDdls.isEmpty()) {
            sb.append("\n-- 索引\n");
            for (String ddl : indexDdls) {
                sb.append(ddl).append('\n');
            }
        }

        // 外键段：以 ALTER TABLE ... ADD CONSTRAINT 形式输出，跨 schema 引用也能正确还原
        if (foreignKeys != null && !foreignKeys.isEmpty()) {
            sb.append("\n-- 外键约束\n");
            for (ForeignKeyVO fk : foreignKeys) {
                sb.append(buildForeignKeyDdl(qualified, fk)).append('\n');
            }
        }
        return sb.toString();
    }

    /** 由索引 VO 结构化生成 CREATE INDEX，避免依赖 indexdef 且保证一定有输出 */
    private String buildIndexDdl(String qualified, IndexVO idx) {
        String method = StringUtils.hasText(idx.getMethod()) ? idx.getMethod().toLowerCase(Locale.ROOT) : "btree";
        String cols = idx.getColumns();
        if (!StringUtils.hasText(cols) && idx.getDefinition() != null) {
            // 兜底：VO 没有解析出列时直接用原始定义
            return ensureSemicolon(idx.getDefinition());
        }
        StringBuilder sb = new StringBuilder();
        sb.append("CREATE ").append(idx.isUnique() ? "UNIQUE " : "").append("INDEX ");
        sb.append(idx.getName() == null ? "" : quote(idx.getName())).append(" ON ")
                .append(qualified).append(" USING ").append(method)
                .append(" (").append(cols).append(");");
        return sb.toString();
    }

    /** 校验外键定义的各标识符与规则，防注入 */
    private void validateForeignKey(ForeignKeyVO fk) {
        if (fk == null) throw new BizException("外键定义不能为空");
        requireIdentifier(fk.getName(), "外键约束名");
        for (String c : splitIdentList(fk.getColumns())) requireIdentifier(c, "外键本表列");
        requireIdentifier(fk.getRefTable(), "外键引用表");
        for (String c : splitIdentList(fk.getRefColumns())) requireIdentifier(c, "外键引用列");
        validateFkRule(fk.getOnDelete(), "ON DELETE");
        validateFkRule(fk.getOnUpdate(), "ON UPDATE");
    }

    private List<String> splitIdentList(String s) {
        List<String> out = new ArrayList<>();
        if (!StringUtils.hasText(s)) return out;
        for (String part : s.split(",")) {
            String p = part.trim();
            if (!p.isEmpty()) out.add(p);
        }
        if (out.isEmpty()) throw new BizException("外键列不能为空");
        return out;
    }

    private void validateFkRule(String rule, String label) {
        if (!StringUtils.hasText(rule)) return;
        if (!FK_RULES.contains(rule.trim().toUpperCase(Locale.ROOT))) {
            throw new BizException("外键 " + label + " 规则不合法：" + rule);
        }
    }

    /** 由外键 VO 生成 ADD CONSTRAINT ... FOREIGN KEY ... REFERENCES ... */
    private String buildForeignKeyDdl(String qualified, ForeignKeyVO fk) {
        StringBuilder sb = new StringBuilder();
        sb.append("ALTER TABLE ").append(qualified).append(" ADD CONSTRAINT ")
                .append(quote(fk.getName())).append(" FOREIGN KEY (").append(fk.getColumns())
                .append(") REFERENCES ");
        String refSchema = StringUtils.hasText(fk.getRefSchema()) ? fk.getRefSchema() : "public";
        sb.append(quote(refSchema)).append('.').append(quote(fk.getRefTable()))
                .append(" (").append(fk.getRefColumns()).append(")");
        if (StringUtils.hasText(fk.getOnDelete()) && !"NO ACTION".equalsIgnoreCase(fk.getOnDelete())) {
            sb.append(" ON DELETE ").append(fk.getOnDelete());
        }
        if (StringUtils.hasText(fk.getOnUpdate()) && !"NO ACTION".equalsIgnoreCase(fk.getOnUpdate())) {
            sb.append(" ON UPDATE ").append(fk.getOnUpdate());
        }
        sb.append(";");
        return sb.toString();
    }

    // ============ DDL 生成（写操作） ============

    @Override
    public String buildCreateSchemaSql(String schema) {
        return "CREATE SCHEMA " + quote(schema) + ";";
    }

    @Override
    public String buildCreateTableSql(CreateTableRequest req) {
        String schema = req.getSchema();
        String table = req.getTableName();
        StringBuilder sb = new StringBuilder();
        sb.append("CREATE TABLE ").append(quote(schema)).append('.').append(quote(table)).append(" (\n");

        List<String> pkParts = new ArrayList<>();
        List<ColumnDef> defs = nonNull(req.getColumns());
        for (ColumnDef col : defs) {
            sb.append("  ").append(quote(col.getName())).append(' ').append(columnType(col));
            if (!col.isNullable() || col.isPrimaryKey()) {
                sb.append(" NOT NULL");
            }
            if (col.isAutoIncrement()) {
                validateAutoIncrement(col);
                sb.append(" GENERATED BY DEFAULT AS IDENTITY");
            }
            if (StringUtils.hasText(col.getDefaultValue()) && !col.isAutoIncrement()) {
                sb.append(" DEFAULT ").append(sanitizeExpression(col.getDefaultValue()));
            }
            sb.append(",\n");
            if (col.isPrimaryKey()) {
                pkParts.add(quote(col.getName()));
            }
        }
        if (!pkParts.isEmpty()) {
            sb.append("  PRIMARY KEY (").append(String.join(", ", pkParts)).append("),\n");
        }
        int len = sb.length();
        if (len >= 2 && sb.charAt(len - 2) == ',') {
            sb.delete(len - 2, len);
        }
        sb.append("\n);\n");

        if (StringUtils.hasText(req.getComment())) {
            sb.append("COMMENT ON TABLE ").append(quote(schema)).append('.').append(quote(table))
                    .append(" IS '").append(escapeLiteral(req.getComment())).append("';\n");
        }
        for (ColumnDef col : defs) {
            if (StringUtils.hasText(col.getComment())) {
                sb.append("COMMENT ON COLUMN ").append(quote(schema)).append('.').append(quote(table))
                        .append('.').append(quote(col.getName()))
                        .append(" IS '").append(escapeLiteral(col.getComment())).append("';\n");
            }
        }
        for (IndexDef idx : nonNull(req.getIndexes())) {
            sb.append(buildIndexSql(schema, table, idx)).append('\n');
        }
        return sb.toString();
    }

    @Override
    public String buildCreateTableReverseSql(String schema, String table) {
        return "DROP TABLE IF EXISTS " + quote(schema) + '.' + quote(table) + " CASCADE;";
    }

    @Override
    public String buildAlterTableSql(AlterTableRequest req) {
        String schema = req.getSchema();
        String table = req.getTableName();
        StringBuilder sb = new StringBuilder();
        String qualified = quote(schema) + '.' + quote(table);

        // 加字段
        for (ColumnDef col : nonNull(req.getAddColumns())) {
            sb.append("ALTER TABLE ").append(qualified)
                    .append(" ADD COLUMN ").append(quote(col.getName())).append(' ').append(columnType(col));
            if (!col.isNullable() || col.isPrimaryKey()) {
                sb.append(" NOT NULL");
            }
            if (col.isAutoIncrement()) {
                validateAutoIncrement(col);
                sb.append(" GENERATED BY DEFAULT AS IDENTITY");
            }
            if (StringUtils.hasText(col.getDefaultValue()) && !col.isAutoIncrement()) {
                sb.append(" DEFAULT ").append(sanitizeExpression(col.getDefaultValue()));
            }
            sb.append(";\n");
            if (StringUtils.hasText(col.getComment())) {
                sb.append("COMMENT ON COLUMN ").append(qualified).append('.').append(quote(col.getName()))
                        .append(" IS '").append(escapeLiteral(col.getComment())).append("';\n");
            }
        }

        // 改字段（仅前端对比出的变化属性生成 ALTER；null 表示未改）
        for (ModifiedColumn col : nonNull(req.getModifyColumns())) {
            requireIdentifier(col.getName(), "字段名");
            String cn = quote(col.getName());
            if (StringUtils.hasText(col.getDataType())) {
                String ddlType = columnTypeString(col.getDataType(), col.getLength(), col.getPrecision(), col.getScale());
                // USING 显式转换，避免 PG 报「无法自动转换」
                sb.append("ALTER TABLE ").append(qualified)
                        .append(" ALTER COLUMN ").append(cn).append(" TYPE ").append(ddlType)
                        .append(" USING ").append(cn).append("::").append(ddlType).append(";\n");
            }
            if (col.getNullable() != null) {
                sb.append("ALTER TABLE ").append(qualified).append(" ALTER COLUMN ").append(cn)
                        .append(col.getNullable() ? " DROP NOT NULL;\n" : " SET NOT NULL;\n");
            }
            if (col.getDefaultValue() != null) {
                sb.append("ALTER TABLE ").append(qualified).append(" ALTER COLUMN ").append(cn);
                sb.append(StringUtils.hasText(col.getDefaultValue())
                        ? " SET DEFAULT " + sanitizeExpression(col.getDefaultValue())
                        : " DROP DEFAULT");
                sb.append(";\n");
            }
            if (col.getComment() != null) {
                sb.append("COMMENT ON COLUMN ").append(qualified).append('.').append(cn).append(" IS ")
                        .append(StringUtils.hasText(col.getComment()) ? "'" + escapeLiteral(col.getComment()) + "'" : "NULL")
                        .append(";\n");
            }
        }

        // 改主键：先 DROP 旧约束（存在才删），再按目标列重建（支持联合主键；空集合=去掉主键）
        if (req.getPrimaryKeys() != null) {
            if (StringUtils.hasText(req.getCurrentPrimaryKeyName())) {
                requireIdentifier(req.getCurrentPrimaryKeyName(), "主键约束名");
                sb.append("ALTER TABLE ").append(qualified).append(" DROP CONSTRAINT ")
                        .append(quote(req.getCurrentPrimaryKeyName())).append(";\n");
            }
            List<String> pks = req.getPrimaryKeys();
            if (!pks.isEmpty()) {
                List<String> pkParts = new ArrayList<>();
                for (String pk : pks) {
                    requireIdentifier(pk, "主键字段");
                    pkParts.add(quote(pk));
                }
                sb.append("ALTER TABLE ").append(qualified).append(" ADD PRIMARY KEY (")
                        .append(String.join(", ", pkParts)).append(");\n");
            }
        }

        // 删字段
        for (String col : nonNull(req.getDropColumns())) {
            sb.append("ALTER TABLE ").append(qualified)
                    .append(" DROP COLUMN ").append(quote(col)).append(";\n");
        }

        // 加索引
        for (IndexDef idx : nonNull(req.getAddIndexes())) {
            sb.append(buildIndexSql(schema, table, idx)).append('\n');
        }

        // 删索引
        for (String idxName : nonNull(req.getDropIndexes())) {
            sb.append("DROP INDEX IF EXISTS ").append(quote(schema)).append('.').append(quote(idxName)).append(";\n");
        }

        // 删外键
        for (String fkName : nonNull(req.getDropForeignKeys())) {
            requireIdentifier(fkName, "待删除外键名");
            sb.append("ALTER TABLE ").append(qualified).append(" DROP CONSTRAINT IF EXISTS ")
                    .append(quote(fkName)).append(";\n");
        }

        // 加外键
        for (ForeignKeyVO fk : nonNull(req.getAddForeignKeys())) {
            validateForeignKey(fk);
            sb.append(buildForeignKeyDdl(qualified, fk)).append('\n');
        }

        // 改表注释
        if (req.isCommentChanged()) {
            String comment = req.getComment();
            sb.append("COMMENT ON TABLE ").append(qualified).append(" IS ")
                    .append(StringUtils.hasText(comment) ? "'" + escapeLiteral(comment) + "'" : "NULL")
                    .append(";\n");
        }

        // 改名放最后：上面的 ALTER 都基于旧表名，全部完成后再改名
        String newTable = req.getNewTableName();
        if (StringUtils.hasText(newTable) && !newTable.equals(table)) {
            requireIdentifier(newTable, "新表名");
            sb.append(buildRenameTableSql(schema, table, newTable)).append('\n');
        }
        return sb.length() == 0 ? "-- 无变更" : sb.toString();
    }

    @Override
    public String buildAlterTableReverseSql(AlterTableRequest req) {
        String schema = req.getSchema();
        String table = req.getTableName();
        StringBuilder sb = new StringBuilder();
        String qualified = quote(schema) + '.' + quote(table);

        // 回滚：若改了表名，先把名字改回来
        String newTable = req.getNewTableName();
        if (StringUtils.hasText(newTable) && !newTable.equals(table)) {
            sb.append(buildRenameTableSql(schema, newTable, table)).append('\n');
        }

        // 回滚：删除新增的字段
        for (ColumnDef col : nonNull(req.getAddColumns())) {
            sb.append("ALTER TABLE ").append(qualified)
                    .append(" DROP COLUMN ").append(quote(col.getName())).append(";\n");
        }
        // 回滚：恢复被删字段需要原始定义，这里只给出提示（无法自动还原）
        for (String col : nonNull(req.getDropColumns())) {
            sb.append("-- 需手动恢复字段 ").append(col).append("（原定义未随请求保存）\n");
        }
        // 回滚：改字段无法自动还原原定义，给出提示
        for (ModifiedColumn col : nonNull(req.getModifyColumns())) {
            sb.append("-- 需手动还原字段 ").append(col.getName()).append(" 的原类型/默认值/注释（原定义未随请求保存）\n");
        }
        // 回滚：删除新增索引
        for (IndexDef idx : nonNull(req.getAddIndexes())) {
            String name = StringUtils.hasText(idx.getName()) ? idx.getName() : generatedIndexName(table, idx);
            sb.append("DROP INDEX IF EXISTS ").append(quote(schema)).append('.').append(quote(name)).append(";\n");
        }
        for (String idxName : nonNull(req.getDropIndexes())) {
            sb.append("-- 需手动恢复索引 ").append(idxName).append("（原定义未随请求保存）\n");
        }
        return sb.length() == 0 ? "" : sb.toString();
    }

    @Override
    public String buildDropTableSql(String schema, String table) {
        return "DROP TABLE IF EXISTS " + quote(schema) + '.' + quote(table) + " CASCADE;";
    }

    @Override
    public String buildRenameTableSql(String schema, String oldTable, String newTable) {
        return "ALTER TABLE " + quote(schema) + '.' + quote(oldTable)
                + " RENAME TO " + quote(newTable) + ";";
    }

    @Override
    public void execute(String sql) {
        if (!StringUtils.hasText(sql)) {
            return;
        }
        for (String statement : splitStatements(sql)) {
            String trimmed = statement.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                continue;
            }
            dynTableMapper.executeDdl(trimmed);
        }
    }

    // ============ 内部工具 ============

    /** PostgreSQL 自增列必须是整数类型，否则给出友好提示（对应 ERROR: identity column type must be ...） */
    private void validateAutoIncrement(ColumnDef col) {
        String type = col.getDataType() == null ? "" : col.getDataType().toLowerCase(Locale.ROOT);
        if (!INTEGER_TYPES.contains(type)) {
            throw new BizException(
                    "字段「" + col.getName() + "」的类型 " + type + " 不支持自增；"
                            + "PostgreSQL 自增列只能用整数类型（int2 / int4 / int8）。"
                            + "请把类型改为 int8，或取消勾选自增。");
        }
    }

    /** 逻辑类型 + 参数 → PG DDL 类型串 */
    private String columnType(ColumnDef col) {
        return columnTypeString(col.getDataType(), col.getLength(), col.getPrecision(), col.getScale(), col.getName());
    }

    /** 逻辑类型 + 参数 → PG DDL 类型串（建表/加字段/改字段共用） */
    private String columnTypeString(String rawType, Integer length, Integer precision, Integer scale, String label) {
        String type = rawType == null ? "text" : rawType.toLowerCase(Locale.ROOT);
        if (!LOGICAL_TYPES.contains(type)) {
            throw new BizException("不支持的字段类型：" + rawType);
        }
        switch (type) {
            case "varchar":
            case "char":
                int len = length == null ? 255 : length;
                if (len < 1 || len > 10000) {
                    throw new BizException("字段长度须在 1~10000 之间：" + label);
                }
                return type + "(" + len + ")";
            case "numeric":
                if (precision == null) return "numeric";
                if (scale == null) return "numeric(" + precision + ")";
                return "numeric(" + precision + "," + scale + ")";
            default:
                return type;
        }
    }

    /** 改字段场景的便捷重载（无字段名做标签） */
    private String columnTypeString(String rawType, Integer length, Integer precision, Integer scale) {
        return columnTypeString(rawType, length, precision, scale, rawType);
    }

    private String buildIndexSql(String schema, String table, IndexDef idx) {
        List<String> cols = nonNull(idx.getColumns());
        if (cols.isEmpty()) {
            throw new BizException("索引至少需要一个字段");
        }
        for (String col : cols) {
            requireIdentifier(col, "索引字段");
        }
        String name = StringUtils.hasText(idx.getName()) ? idx.getName() : generatedIndexName(table, idx);
        requireIdentifier(name, "索引名");
        String method = StringUtils.hasText(idx.getMethod()) ? idx.getMethod().toLowerCase(Locale.ROOT) : "btree";
        if (!Set.of("btree", "hash", "gin", "gist").contains(method)) {
            throw new BizException("不支持的索引方法：" + method);
        }
        StringBuilder sb = new StringBuilder();
        sb.append("CREATE ");
        if (idx.isUnique()) {
            sb.append("UNIQUE ");
        }
        sb.append("INDEX ").append(quote(name)).append(" ON ").append(quote(schema)).append('.').append(quote(table))
                .append(" USING ").append(method).append(" (");
        List<String> quoted = new ArrayList<>();
        for (String col : cols) {
            quoted.add(quote(col));
        }
        sb.append(String.join(", ", quoted)).append(");");
        return sb.toString();
    }

    private String generatedIndexName(String table, IndexDef idx) {
        String suffix = idx.isUnique() ? "uk" : "idx";
        String cols = String.join("_", nonNull(idx.getColumns()));
        String raw = (suffix + "_" + table + "_" + cols).toLowerCase(Locale.ROOT);
        return raw.replaceAll("[^a-z0-9_]", "_");
    }

    /** 标识符校验：建表/改表的所有名称都经过这里 */
    public void requireIdentifier(String value, String label) {
        if (!StringUtils.hasText(value) || !IDENTIFIER.matcher(value).matches()) {
            throw new BizException(label + "不合法，只允许字母、数字、下划线，且以字母或下划线开头：" + value);
        }
        if (value.length() > 63) {
            throw new BizException(label + "过长，PostgreSQL 标识符最长 63 字符");
        }
    }

    /** 简单表达式净化：默认值不接受分号，避免注入多条语句 */
    private String sanitizeExpression(String expr) {
        if (expr.contains(";") || expr.contains("--") || expr.contains("/*")) {
            throw new BizException("默认值包含非法字符");
        }
        return expr.trim();
    }

    private String escapeLiteral(String text) {
        return text == null ? "" : text.replace("'", "''");
    }

    /** 把描述压成单行，用于 -- 行内注释，避免其中的换行把 SQL 注释切断 */
    private String inlineComment(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\r", " ").replace("\n", " ").replace("\t", " ").trim();
    }

    private String ensureSemicolon(String sql) {
        String s = sql.trim();
        return s.endsWith(";") ? s : s + ";";
    }

    private String parseIndexColumns(IndexVO index) {
        String def = index == null ? null : index.getDefinition();
        if (!StringUtils.hasText(def)) {
            return "";
        }
        int open = def.indexOf('(');
        int close = def.lastIndexOf(')');
        if (open < 0 || close <= open) {
            return "";
        }
        return def.substring(open + 1, close).trim();
    }

    /**
     * 按分号拆分多语句，感知单引号字符串字面量（PG 内用 '' 转义引号），
     * 避免注释/默认值里的分号把语句切断。
     *
     * <p>此处不改用 JSqlParser 的 parseStatements + toString() 重新序列化：
     * toString() 会改写原始 DDL（如 varchar(64) → varchar (64)）且可能破坏非 ASCII 注释，
     * 执行 DDL 必须原样保留我们生成的 SQL，故仅按分隔符切分、不改写内容。
     * （DDL「解析」已在 parseCreateSql 中使用 JSqlParser。）
     */
    private List<String> splitStatements(String sql) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inLiteral = false;
        for (int i = 0; i < sql.length(); i++) {
            char c = sql.charAt(i);
            if (c == '\'') {
                current.append(c);
                if (inLiteral && i + 1 < sql.length() && sql.charAt(i + 1) == '\'') {
                    current.append(sql.charAt(++i)); // 成对引号，整体仍在字面量内
                } else {
                    inLiteral = !inLiteral;
                }
            } else if (c == ';' && !inLiteral) {
                if (StringUtils.hasText(current.toString())) {
                    result.add(current.toString());
                }
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (StringUtils.hasText(current.toString())) {
            result.add(current.toString());
        }
        return result;
    }

    private <T> List<T> nonNull(List<T> list) {
        return list == null ? java.util.Collections.emptyList() : list;
    }
}
