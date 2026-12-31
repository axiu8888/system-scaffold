package com.hsrg.system.modules.dyntable.service.impl;

import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.config.DynTableProperties;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.FunctionOpRequest;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.FunctionSaveRequest;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.FunctionVO;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.ViewOpRequest;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.ViewSaveRequest;
import com.hsrg.system.modules.dyntable.dto.DynDbObjectDtos.ViewVO;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.SqlPreviewVO;
import com.hsrg.system.modules.dyntable.mapper.DynTableMapper;
import com.hsrg.system.modules.dyntable.service.DynDbObjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.Select;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 视图（普通 / 物化）与函数管理实现。
 *
 * <p>安全边界：所有写操作复用动态数据表的总开关、只读模式与受保护 schema 规则；
 * 视图与函数体仅允许单条只读 SELECT 查询（JSqlParser 校验 + 危险调用拦截），
 * 函数仅允许 LANGUAGE sql 且必须为 STABLE / IMMUTABLE，杜绝任意 PL/pgSQL 执行。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DynDbObjectServiceImpl implements DynDbObjectService {

    private static final String VIEW = "VIEW";
    private static final String MATERIALIZED_VIEW = "MATERIALIZED_VIEW";

    private static final Pattern IDENTIFIER = Pattern.compile("^[A-Za-z_][A-Za-z0-9_]*$");
    /** 参数 / 返回类型白名单：禁止引号、分号、$、点号与注释符 */
    private static final Pattern TYPE_SIGNATURE = Pattern.compile("^[A-Za-z_][A-Za-z0-9_ ,()]*$");
    /** 禁止通过 SELECT 调用高权限或易失系统函数 */
    private static final Pattern DANGEROUS_CALL = Pattern.compile(
            "(?i)\\b(pg_(sleep|read_file|read_binary_file|stat_file|ls_dir|execute_server_program|"
                    + "terminate_backend|cancel_backend|reload_conf|rotate_logfile)|dblink|"
                    + "lo_import|lo_export|set_config|nextval|setval)\\b");
    /** 禁止 SELECT INTO 建表等语法 */
    private static final Pattern SELECT_INTO = Pattern.compile("(?i)\\bINTO\\b");
    private static final Pattern LINE_COMMENT = Pattern.compile("--[^\\r\\n]*");
    private static final Pattern BLOCK_COMMENT = Pattern.compile("/\\*[\\s\\S]*?\\*/");
    private static final int MAX_SQL_LENGTH = 20000;

    /** 完整 DDL 粘贴识别：CREATE [OR REPLACE] [MATERIALIZED] VIEW ... */
    private static final Pattern VIEW_HEAD = Pattern.compile(
            "(?is)^CREATE\\s+(OR\\s+REPLACE\\s+)?(MATERIALIZED\\s+)?VIEW\\s+"
                    + "((?:\"[^\"]+\"|[A-Za-z_][A-Za-z0-9_]*)(?:\\s*\\.\\s*(?:\"[^\"]+\"|[A-Za-z_][A-Za-z0-9_]*))?)");
    /** 完整 DDL 粘贴识别：CREATE [OR REPLACE] FUNCTION name( */
    private static final Pattern FUNCTION_HEAD = Pattern.compile(
            "(?is)^CREATE\\s+(?:OR\\s+REPLACE\\s+)?FUNCTION\\s+"
                    + "((?:\"[^\"]+\"|[A-Za-z_][A-Za-z0-9_]*)(?:\\s*\\.\\s*(?:\"[^\"]+\"|[A-Za-z_][A-Za-z0-9_]*))?)\\s*\\(");
    private static final Pattern FUNCTION_RETURNS = Pattern.compile("(?is)^RETURNS\\s+");
    /** 返回类型之后的属性关键字，用于切分 RETURNS 类型与后续子句 */
    private static final Pattern FUNCTION_ATTR_KEYWORD = Pattern.compile(
            "(?i)(?:LANGUAGE|IMMUTABLE|STABLE|VOLATILE|AS|STRICT|SECURITY|COST|ROWS|PARALLEL|SET|WINDOW|LEAKPROOF|CALLED|RETURNS)\\b");
    private static final Pattern FUNCTION_LANGUAGE = Pattern.compile("(?is)^LANGUAGE\\s+([A-Za-z_][A-Za-z0-9_]*)\\b");
    private static final Pattern FUNCTION_VOLATILITY = Pattern.compile("(?is)^(IMMUTABLE|STABLE|VOLATILE)\\b");
    private static final Pattern FUNCTION_AS = Pattern.compile("(?is)^AS\\s+\\$([A-Za-z_][A-Za-z0-9_]*)?\\$");
    private static final Pattern VIEW_AS = Pattern.compile("(?is)^AS\\b");
    private static final Pattern VIEW_WITH_DATA = Pattern.compile("(?is)\\s+WITH\\s+(NO\\s+)?DATA\\s*$");

    private final DynTableMapper dynTableMapper;
    private final DynTableProperties properties;

    // ============ 视图 ============

    @Override
    public List<ViewVO> listViews(String schema, String keyword, String kind) {
        requireEnabled();
        requireIdentifier(schema, "schema");
        String relkind = null;
        if (StringUtils.hasText(kind)) {
            if (VIEW.equalsIgnoreCase(kind)) {
                relkind = "v";
            } else if (MATERIALIZED_VIEW.equalsIgnoreCase(kind)) {
                relkind = "m";
            } else {
                throw new BizException("视图类型不合法：" + kind);
            }
        }
        return dynTableMapper.listViews(schema, likeKeyword(keyword), relkind);
    }

    @Override
    public SqlPreviewVO previewSaveView(ViewSaveRequest req) {
        ViewPrepared p = prepareView(req);
        String warning = MATERIALIZED_VIEW.equals(p.kind)
                ? (p.replace && p.exists
                        ? "⚠ 物化视图不支持 OR REPLACE，将先删除旧视图再重建，依赖对象、索引与原有数据会丢失。\n"
                        : "")
                + (p.withData ? "创建物化视图时会立即执行查询并占用存储空间，大表请谨慎。"
                        : "使用 WITH NO DATA 创建，需后续点击「刷新数据」才能查询。")
                : "视图仅保存查询定义，不保存数据；依赖的基表或字段发生变化可能导致视图失效。";
        return new SqlPreviewVO(p.sql, p.reverseSql, warning);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveView(ViewSaveRequest req) {
        requireWritable();
        ViewPrepared p = prepareView(req);
        dynTableMapper.executeDdl(p.sql);
        if (StringUtils.hasText(req.getComment())) {
            dynTableMapper.executeDdl(buildCommentSql(p.kind, p.schema, p.name, req.getComment()));
        }
        log.info("数据库对象：保存视图 {}.{} ({})", p.schema, p.name, p.kind);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refreshView(ViewOpRequest req) {
        requireWritable();
        requireViewOp(req, MATERIALIZED_VIEW);
        String sql = "REFRESH MATERIALIZED VIEW "
                + (req.isConcurrently() ? "CONCURRENTLY " : "")
                + quote(req.getSchema()) + "." + quote(req.getName()) + ";";
        dynTableMapper.executeDdl(sql);
        log.info("数据库对象：刷新物化视图 {}.{}", req.getSchema(), req.getName());
    }

    @Override
    public SqlPreviewVO previewDropView(ViewOpRequest req) {
        requireViewOp(req, null);
        String qn = quote(req.getSchema()) + "." + quote(req.getName());
        String sql = "DROP " + objectType(req.getKind()) + " IF EXISTS " + qn + ";";
        List<ViewVO> views = dynTableMapper.listViews(req.getSchema(), null,
                MATERIALIZED_VIEW.equals(req.getKind()) ? "m" : "v");
        String reverse = "";
        for (ViewVO v : views) {
            if (req.getName().equals(v.getName())) {
                reverse = "CREATE " + objectType(req.getKind()) + " " + qn + " AS "
                        + stripTrailingSemicolon(v.getDefinition()) + ";";
                break;
            }
        }
        return new SqlPreviewVO(sql, reverse,
                "⚠ 将删除" + (MATERIALIZED_VIEW.equals(req.getKind()) ? "物化视图" : "视图") + " "
                        + req.getSchema() + "." + req.getName() + "。默认不使用 CASCADE，存在依赖对象时会失败。");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dropView(ViewOpRequest req) {
        requireWritable();
        requireViewOp(req, null);
        dynTableMapper.executeDdl("DROP " + objectType(req.getKind()) + " IF EXISTS "
                + quote(req.getSchema()) + "." + quote(req.getName()) + ";");
        log.info("数据库对象：删除视图 {}.{} ({})", req.getSchema(), req.getName(), req.getKind());
    }

    // ============ 函数 ============

    @Override
    public List<FunctionVO> listFunctions(String schema, String keyword) {
        requireEnabled();
        requireIdentifier(schema, "schema");
        return dynTableMapper.listFunctions(schema, likeKeyword(keyword));
    }

    @Override
    public SqlPreviewVO previewSaveFunction(FunctionSaveRequest req) {
        FunctionPrepared p = prepareFunction(req);
        String warning = "仅允许创建 LANGUAGE sql、STABLE/IMMUTABLE 的只读函数，"
                + "函数体必须是单条无副作用的 SELECT 查询；不能执行动态 SQL、写表或调用高权限系统函数。";
        return new SqlPreviewVO(p.sql, p.reverseSql, warning);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveFunction(FunctionSaveRequest req) {
        requireWritable();
        FunctionPrepared p = prepareFunction(req);
        dynTableMapper.executeDdl(p.sql);
        if (StringUtils.hasText(req.getComment())) {
            dynTableMapper.executeDdl("COMMENT ON FUNCTION "
                    + quote(p.schema) + "." + quote(p.name) + "(" + p.arguments + ") IS '"
                    + escapeLiteral(req.getComment()) + "';");
        }
        log.info("数据库对象：保存函数 {}.{}({})", p.schema, p.name, p.arguments);
    }

    @Override
    public SqlPreviewVO previewDropFunction(FunctionOpRequest req) {
        requireFunctionOp(req);
        String args = nullSafeArgs(req.getArguments());
        String signature = quote(req.getSchema()) + "." + quote(req.getName()) + "(" + args + ")";
        String sql = "DROP FUNCTION IF EXISTS " + signature + ";";
        String reverse = dynTableMapper.functionDefinition(req.getSchema(), req.getName(), args);
        if (!StringUtils.hasText(reverse)) {
            reverse = "";
        }
        return new SqlPreviewVO(sql, reverse,
                "⚠ 将删除函数 " + signature + "。默认不使用 CASCADE，若被视图或其他函数依赖会失败。");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dropFunction(FunctionOpRequest req) {
        requireWritable();
        requireFunctionOp(req);
        dynTableMapper.executeDdl("DROP FUNCTION IF EXISTS " + quote(req.getSchema()) + "."
                + quote(req.getName()) + "(" + nullSafeArgs(req.getArguments()) + ");");
        log.info("数据库对象：删除函数 {}.{}({})", req.getSchema(), req.getName(), nullSafeArgs(req.getArguments()));
    }

    // ============ 准备与校验 ============

    private static class ViewPrepared {
        String schema;
        String name;
        String kind;
        String sql;
        String reverseSql;
        boolean exists;
        boolean replace;
        boolean withData;
    }

    private ViewPrepared prepareView(ViewSaveRequest req) {
        if (req == null) throw new BizException("请求为空");
        String schema = trimToEmpty(req.getSchema());
        String name = trimToEmpty(req.getName());
        String kindInput = trimToEmpty(req.getKind());
        String sqlInput = trimToEmpty(req.getSql());
        boolean replace = req.isReplace();
        boolean withData = req.isWithData();

        // 支持直接粘贴完整的 CREATE [OR REPLACE] [MATERIALIZED] VIEW 语句
        if (looksLikeCreateStatement(sqlInput)) {
            ParsedView ddl = parseCreateView(sqlInput);
            if (StringUtils.hasText(ddl.schema)) {
                schema = ddl.schema;
            }
            name = ddl.name;
            kindInput = ddl.kind;
            sqlInput = ddl.query;
            if (ddl.replace) {
                replace = true;
            }
            if (ddl.withData != null) {
                withData = ddl.withData;
            }
        }

        requireEditableSchema(schema);
        requireIdentifier(name, "视图名称");
        String kind = normalizeViewKind(kindInput);
        String cleanSql = validateReadOnlySelect(sqlInput, "视图查询");
        validateComment(req.getComment());

        String qn = quote(schema) + "." + quote(name);
        boolean exists = dynTableMapper.existsView(schema, name);
        if (exists && !replace) {
            throw new BizException("视图已存在：" + schema + "." + name
                    + "，如需覆盖请在 SQL 中使用 CREATE OR REPLACE，或在表单中开启「替换已有」");
        }

        StringBuilder sb = new StringBuilder();
        if (exists && MATERIALIZED_VIEW.equals(kind)) {
            sb.append("DROP MATERIALIZED VIEW IF EXISTS ").append(qn).append(";\n");
        }
        sb.append("CREATE ");
        if (exists && VIEW.equals(kind)) {
            sb.append("OR REPLACE ");
        }
        sb.append(objectType(kind)).append(" ").append(qn).append(" AS\n").append(cleanSql);
        if (MATERIALIZED_VIEW.equals(kind)) {
            sb.append(withData ? "\nWITH DATA" : "\nWITH NO DATA");
        }
        sb.append(";");

        ViewPrepared p = new ViewPrepared();
        p.schema = schema;
        p.name = name;
        p.kind = kind;
        p.sql = sb.toString();
        p.reverseSql = "DROP " + objectType(kind) + " IF EXISTS " + qn + ";";
        p.exists = exists;
        p.replace = replace;
        p.withData = withData;
        return p;
    }

    private static class FunctionPrepared {
        String schema;
        String name;
        String sql;
        String reverseSql;
        String arguments;
    }

    private FunctionPrepared prepareFunction(FunctionSaveRequest req) {
        if (req == null) throw new BizException("请求为空");
        String schema = trimToEmpty(req.getSchema());
        String name = trimToEmpty(req.getName());
        String argsInput = trimToEmpty(req.getArguments());
        String returnTypeInput = trimToEmpty(req.getReturnType());
        String volatilityInput = trimToEmpty(req.getVolatility());
        String bodyInput = trimToEmpty(req.getBody());

        // 支持直接粘贴完整的 CREATE [OR REPLACE] FUNCTION 语句
        if (looksLikeCreateStatement(bodyInput)) {
            ParsedFunction ddl = parseCreateFunction(bodyInput);
            if (StringUtils.hasText(ddl.schema)) {
                schema = ddl.schema;
            }
            name = ddl.name;
            argsInput = ddl.arguments;
            returnTypeInput = ddl.returnType;
            volatilityInput = ddl.volatility;
            bodyInput = ddl.body;
        }

        requireEditableSchema(schema);
        requireIdentifier(name, "函数名称");
        String args = validateSignature(argsInput, "函数参数", true);
        String returnType = validateSignature(returnTypeInput, "返回类型", false);
        String volatility = normalizeVolatility(volatilityInput);
        String cleanBody = validateReadOnlySelect(bodyInput, "函数体");
        validateComment(req.getComment());

        String qn = quote(schema) + "." + quote(name);
        boolean exists = dynTableMapper.existsFunction(schema, name, args);
        String sql = "CREATE OR REPLACE FUNCTION " + qn + "(" + args + ")\n"
                + "RETURNS " + returnType + "\n"
                + "LANGUAGE sql " + volatility + "\n"
                + "AS $$\n" + cleanBody + "\n$$;";

        FunctionPrepared p = new FunctionPrepared();
        p.schema = schema;
        p.name = name;
        p.arguments = args;
        p.sql = sql;
        p.reverseSql = exists
                ? nullDefault(dynTableMapper.functionDefinition(schema, name, args))
                : "DROP FUNCTION IF EXISTS " + qn + "(" + args + ");";
        return p;
    }

    // ============ 完整 DDL 解析（只接受受限子集，安全校验仍由 validateReadOnlySelect 复核） ============

    private static class ParsedView {
        String schema;
        String name;
        String kind;
        String query;
        boolean replace;
        Boolean withData;
    }

    private static class ParsedFunction {
        String schema;
        String name;
        String arguments;
        String returnType;
        String volatility;
        String body;
    }

    /** 去除开头的注释后判断是否为完整 CREATE 语句 */
    private boolean looksLikeCreateStatement(String sql) {
        if (!StringUtils.hasText(sql)) {
            return false;
        }
        String s = stripLeadingComments(sql.trim());
        if (s.length() < 6 || !s.regionMatches(true, 0, "CREATE", 0, 6)) {
            return false;
        }
        return s.length() == 6 || (!Character.isLetterOrDigit(s.charAt(6)) && s.charAt(6) != '_');
    }

    private String stripLeadingComments(String s) {
        String cur = s.trim();
        while (true) {
            if (cur.startsWith("--")) {
                int nl = cur.indexOf('\n');
                cur = nl < 0 ? "" : cur.substring(nl + 1).trim();
            } else if (cur.startsWith("/*")) {
                int end = cur.indexOf("*/");
                cur = end < 0 ? "" : cur.substring(end + 2).trim();
            } else {
                return cur;
            }
        }
    }

    private ParsedView parseCreateView(String rawSql) {
        String s = stripTrailingSemicolon(rawSql.trim());
        Matcher m = VIEW_HEAD.matcher(s);
        if (!m.find()) {
            throw new BizException("无法识别视图定义，仅支持 CREATE [OR REPLACE] [MATERIALIZED] VIEW schema.view AS SELECT ... 结构");
        }
        boolean replace = m.group(1) != null;
        boolean materialized = m.group(2) != null;
        String[] qualified = parseQualifiedName(m.group(3));
        String rest = s.substring(m.end()).trim();
        if (rest.startsWith("(")) {
            throw new BizException("暂不支持带列别名列表的视图定义，请移除视图名后的 (...) 列列表");
        }
        Matcher asMatcher = VIEW_AS.matcher(rest);
        if (!asMatcher.find()) {
            throw new BizException("视图定义缺少 AS 查询语句");
        }
        rest = rest.substring(asMatcher.end()).trim();

        Boolean withData = null;
        Matcher wd = VIEW_WITH_DATA.matcher(rest);
        if (wd.find()) {
            withData = wd.group(1) == null;
            rest = rest.substring(0, wd.start()).trim();
        }
        if (!StringUtils.hasText(rest)) {
            throw new BizException("视图定义缺少 SELECT 查询");
        }
        if (materialized && replace) {
            throw new BizException("物化视图不支持 CREATE OR REPLACE，请改用 CREATE MATERIALIZED VIEW");
        }

        ParsedView p = new ParsedView();
        p.schema = qualified[0];
        p.name = qualified[1];
        p.kind = materialized ? MATERIALIZED_VIEW : VIEW;
        p.query = rest;
        p.replace = replace;
        p.withData = withData;
        return p;
    }

    private ParsedFunction parseCreateFunction(String rawSql) {
        String s = stripTrailingSemicolon(rawSql.trim());
        Matcher head = FUNCTION_HEAD.matcher(s);
        if (!head.find()) {
            throw new BizException("无法识别函数定义，仅支持 CREATE [OR REPLACE] FUNCTION schema.func(参数) RETURNS 类型 LANGUAGE sql STABLE|IMMUTABLE AS $$ SELECT ... $$ 结构");
        }
        String[] qualified = parseQualifiedName(head.group(1));
        int openIdx = head.end() - 1;
        int closeIdx = findMatchingParen(s, openIdx);
        String arguments = s.substring(openIdx + 1, closeIdx).trim();

        String rest = s.substring(closeIdx + 1).trim();
        Matcher returnsMatcher = FUNCTION_RETURNS.matcher(rest);
        if (!returnsMatcher.find()) {
            throw new BizException("函数定义缺少 RETURNS 返回类型");
        }
        rest = rest.substring(returnsMatcher.end()).trim();

        int cut = findAttrStart(rest);
        if (cut < 0) {
            throw new BizException("函数定义缺少 LANGUAGE sql 与 AS $$...$$ 子句");
        }
        String returnType = rest.substring(0, cut).trim();
        String attrs = rest.substring(cut).trim();
        if (!StringUtils.hasText(returnType)) {
            throw new BizException("函数定义缺少返回类型");
        }

        String language = null;
        String volatility = null;
        String body = null;
        String remain = attrs;
        while (StringUtils.hasText(remain)) {
            Matcher langMatcher = FUNCTION_LANGUAGE.matcher(remain);
            if (langMatcher.find()) {
                if (language != null) throw new BizException("函数定义中 LANGUAGE 重复");
                language = langMatcher.group(1);
                remain = remain.substring(langMatcher.end()).trim();
                continue;
            }
            Matcher volMatcher = FUNCTION_VOLATILITY.matcher(remain);
            if (volMatcher.find()) {
                if (volatility != null) throw new BizException("函数定义中易失性重复声明");
                volatility = volMatcher.group(1).toUpperCase(Locale.ROOT);
                remain = remain.substring(volMatcher.end()).trim();
                continue;
            }
            Matcher asMatcher = FUNCTION_AS.matcher(remain);
            if (asMatcher.find()) {
                if (body != null) throw new BizException("函数定义中函数体重复");
                String tag = "$" + nullDefault(asMatcher.group(1)) + "$";
                int bodyStart = asMatcher.end();
                int bodyEnd = remain.indexOf(tag, bodyStart);
                if (bodyEnd < 0) {
                    throw new BizException("函数体缺少结束标记 " + tag);
                }
                body = remain.substring(bodyStart, bodyEnd).trim();
                remain = remain.substring(bodyEnd + tag.length()).trim();
                if (remain.startsWith(";")) {
                    remain = remain.substring(1).trim();
                }
                continue;
            }
            String token = remain.split("\\s+", 2)[0];
            throw new BizException("仅支持 LANGUAGE sql、STABLE/IMMUTABLE 与 AS $$...$$ 写法，不支持的属性：" + token);
        }

        if (language == null) {
            throw new BizException("函数定义缺少 LANGUAGE sql");
        }
        if (!"sql".equalsIgnoreCase(language)) {
            throw new BizException("仅允许 LANGUAGE sql 函数，禁止 " + language);
        }
        if (volatility == null) {
            throw new BizException("函数定义必须显式声明 STABLE 或 IMMUTABLE（PostgreSQL 默认 VOLATILE，不允许）");
        }
        if (!StringUtils.hasText(body)) {
            throw new BizException("函数体不能为空");
        }

        ParsedFunction p = new ParsedFunction();
        p.schema = qualified[0];
        p.name = qualified[1];
        p.arguments = arguments;
        p.returnType = returnType;
        p.volatility = volatility;
        p.body = body;
        return p;
    }

    /** 返回类型后第一个属性关键字的位置（忽略括号内与引号内内容），找不到返回 -1 */
    private int findAttrStart(String text) {
        int depth = 0;
        boolean inSingle = false;
        boolean inDouble = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (inSingle) {
                if (c == '\'') {
                    if (i + 1 < text.length() && text.charAt(i + 1) == '\'') {
                        i++;
                    } else {
                        inSingle = false;
                    }
                }
                continue;
            }
            if (inDouble) {
                if (c == '"') inDouble = false;
                continue;
            }
            if (c == '\'') {
                inSingle = true;
                continue;
            }
            if (c == '"') {
                inDouble = true;
                continue;
            }
            if (c == '(') {
                depth++;
                continue;
            }
            if (c == ')') {
                depth = Math.max(0, depth - 1);
                continue;
            }
            if (depth == 0 && Character.isLetter(c)) {
                boolean prevIdentifierChar = i > 0
                        && (Character.isLetterOrDigit(text.charAt(i - 1)) || text.charAt(i - 1) == '_');
                if (!prevIdentifierChar) {
                    Matcher km = FUNCTION_ATTR_KEYWORD.matcher(text);
                    km.region(i, text.length());
                    if (km.lookingAt()) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    /** 从 openIdx 处的 '(' 开始匹配对应的 ')'，跳过引号与嵌套括号 */
    private int findMatchingParen(String s, int openIdx) {
        int depth = 0;
        boolean inSingle = false;
        for (int i = openIdx; i < s.length(); i++) {
            char c = s.charAt(i);
            if (inSingle) {
                if (c == '\'') {
                    if (i + 1 < s.length() && s.charAt(i + 1) == '\'') {
                        i++;
                    } else {
                        inSingle = false;
                    }
                }
                continue;
            }
            if (c == '\'') {
                inSingle = true;
                continue;
            }
            if (c == '"') {
                int j = i + 1;
                while (j < s.length()) {
                    if (s.charAt(j) == '"') {
                        if (j + 1 < s.length() && s.charAt(j + 1) == '"') {
                            j += 2;
                            continue;
                        }
                        break;
                    }
                    j++;
                }
                if (j >= s.length()) {
                    throw new BizException("函数参数中的双引号未闭合");
                }
                i = j;
                continue;
            }
            if (c == '(') {
                depth++;
            } else if (c == ')') {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }
        throw new BizException("函数定义的参数括号未闭合");
    }

    /** 解析 [schema.]name（支持双引号标识符），返回 {schema 或 null, name} */
    private String[] parseQualifiedName(String raw) {
        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuote = false;
        int i = 0;
        while (i < raw.length()) {
            char c = raw.charAt(i);
            if (inQuote) {
                if (c == '"') {
                    if (i + 1 < raw.length() && raw.charAt(i + 1) == '"') {
                        cur.append('"');
                        i += 2;
                        continue;
                    }
                    inQuote = false;
                } else {
                    cur.append(c);
                }
                i++;
                continue;
            }
            if (c == '"') {
                inQuote = true;
            } else if (c == '.') {
                parts.add(cur.toString().trim());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
            i++;
        }
        if (inQuote) {
            throw new BizException("名称中的双引号未闭合");
        }
        parts.add(cur.toString().trim());
        if (parts.size() == 1) {
            return new String[]{null, parts.get(0)};
        }
        if (parts.size() == 2) {
            return new String[]{parts.get(0), parts.get(1)};
        }
        throw new BizException("名称格式不合法，仅支持 schema.name：" + raw);
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    /** 仅允许单条只读 SELECT 查询，返回去掉末尾分号后的标准 SQL */
    private String validateReadOnlySelect(String rawSql, String label) {
        if (!StringUtils.hasText(rawSql)) {
            throw new BizException(label + "不能为空");
        }
        if (rawSql.length() > MAX_SQL_LENGTH) {
            throw new BizException(label + "过长，最多 " + MAX_SQL_LENGTH + " 个字符");
        }
        if (rawSql.contains("$$")) {
            throw new BizException(label + "不允许包含 dollar-quoted 字符串");
        }
        String cleaned = BLOCK_COMMENT.matcher(rawSql).replaceAll(" ");
        cleaned = LINE_COMMENT.matcher(cleaned).replaceAll(" ");
        String noTail = stripTrailingSemicolon(cleaned.trim());
        if (noTail.contains(";")) {
            throw new BizException(label + "只允许一条 SELECT 语句，不支持多语句执行");
        }
        if (DANGEROUS_CALL.matcher(noTail).find()) {
            throw new BizException(label + "包含禁止调用的系统/易失函数，请移除后重试");
        }
        if (SELECT_INTO.matcher(noTail).find()) {
            throw new BizException(label + "不允许使用 INTO（SELECT INTO 会创建表）");
        }
        try {
            List<Statement> statements = CCJSqlParserUtil.parseStatements(noTail).getStatements();
            if (statements.size() != 1 || !(statements.get(0) instanceof Select)) {
                throw new BizException(label + "必须是单条只读 SELECT 查询");
            }
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException(label + "无法解析为标准的 SELECT 查询：" + e.getMessage());
        }
        return noTail;
    }

    /** 参数与返回类型签名白名单 */
    private String validateSignature(String input, String label, boolean allowEmpty) {
        String val = input == null ? "" : input.trim();
        if (!StringUtils.hasText(val)) {
            if (allowEmpty) return "";
            throw new BizException(label + "不能为空");
        }
        if (val.length() > 500 || !TYPE_SIGNATURE.matcher(val).matches()
                || DANGEROUS_CALL.matcher(val).find()
                || SELECT_INTO.matcher(val).find()) {
            throw new BizException(label + "不合法，仅允许类型名、空格、逗号与括号");
        }
        return val;
    }

    private void requireViewOp(ViewOpRequest req, String requiredKind) {
        if (req == null) throw new BizException("请求为空");
        requireEditableSchema(req.getSchema());
        requireIdentifier(req.getName(), "视图名称");
        String kind = normalizeViewKind(req.getKind());
        if (requiredKind != null && !requiredKind.equals(kind)) {
            throw new BizException("该操作仅支持物化视图");
        }
        if (!dynTableMapper.existsView(req.getSchema(), req.getName())) {
            throw new BizException("视图不存在：" + req.getSchema() + "." + req.getName());
        }
        if (requiredKind != null) {
            boolean isMat = false;
            for (ViewVO v : dynTableMapper.listViews(req.getSchema(), null, "m")) {
                if (req.getName().equals(v.getName())) {
                    isMat = true;
                    break;
                }
            }
            if (!isMat) {
                throw new BizException("该对象为普通视图，只有物化视图支持刷新数据");
            }
        }
    }

    private void requireFunctionOp(FunctionOpRequest req) {
        if (req == null) throw new BizException("请求为空");
        requireEditableSchema(req.getSchema());
        requireIdentifier(req.getName(), "函数名称");
        String args = validateSignature(req.getArguments(), "函数参数", true);
        if (!dynTableMapper.existsFunction(req.getSchema(), req.getName(), args)) {
            throw new BizException("函数不存在：" + req.getSchema() + "." + req.getName() + "(" + args + ")");
        }
    }

    private String normalizeViewKind(String kind) {
        if (!StringUtils.hasText(kind)) {
            return VIEW;
        }
        if (VIEW.equalsIgnoreCase(kind)) return VIEW;
        if (MATERIALIZED_VIEW.equalsIgnoreCase(kind)) return MATERIALIZED_VIEW;
        throw new BizException("视图类型不合法：" + kind);
    }

    private String normalizeVolatility(String volatility) {
        if (!StringUtils.hasText(volatility)) {
            return "IMMUTABLE";
        }
        String v = volatility.trim().toUpperCase(Locale.ROOT);
        if ("IMMUTABLE".equals(v) || "STABLE".equals(v)) {
            return v;
        }
        throw new BizException("仅允许 IMMUTABLE 或 STABLE 函数，禁止 VOLATILE 函数");
    }

    private String objectType(String kind) {
        return MATERIALIZED_VIEW.equals(kind) ? "MATERIALIZED VIEW" : "VIEW";
    }

    private String buildCommentSql(String kind, String schema, String name, String comment) {
        return "COMMENT ON " + objectType(kind) + " " + quote(schema) + "." + quote(name)
                + " IS '" + escapeLiteral(comment) + "';";
    }

    private void validateComment(String comment) {
        if (StringUtils.hasText(comment) && comment.length() > 500) {
            throw new BizException("描述不能超过 500 个字符");
        }
    }

    private String likeKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) return null;
        return "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
    }

    private String stripTrailingSemicolon(String sql) {
        String s = sql.trim();
        while (s.endsWith(";")) {
            s = s.substring(0, s.length() - 1).trim();
        }
        return s;
    }

    private String nullSafeArgs(String args) {
        return args == null ? "" : args.trim();
    }

    private String nullDefault(String value) {
        return value == null ? "" : value;
    }

    /** 标识符严格白名单校验后再加双引号 */
    private String quote(String identifier) {
        requireIdentifier(identifier, "标识符");
        return "\"" + identifier + "\"";
    }

    private String escapeLiteral(String text) {
        return text.replace("'", "''");
    }

    // ============ 复用动态数据表权限规则 ============

    private void requireEnabled() {
        if (!properties.isEnabled()) {
            throw new BizException("数据库管理功能已关闭");
        }
    }

    private void requireWritable() {
        requireEnabled();
        if (properties.isReadOnly()) {
            throw new BizException("当前为只读模式，禁止创建/修改/删除视图与函数，请在配置中开启写入");
        }
    }

    private void requireEditableSchema(String schema) {
        requireEnabled();
        requireIdentifier(schema, "schema");
        if (properties.isProtected(schema)) {
            throw new BizException("schema「" + schema + "」为受保护模式，仅可查看，不可编辑");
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
}
