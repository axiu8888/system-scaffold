package com.hsrg.system.modules.logicmenu.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.common.utils.SecurityUtils;
import com.hsrg.system.modules.logicmenu.generator.ValueGeneratorRegistry;
import com.hsrg.system.modules.dyntable.dto.DynTableDtos.ColumnVO;
import com.hsrg.system.modules.dyntable.mapper.DynTableMapper;
import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.BatchRequest;
import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.DataListRequest;
import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.DataListVO;
import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.KeyRequest;
import com.hsrg.system.modules.logicmenu.dto.LogicDataDtos.RowRequest;
import com.hsrg.system.modules.logicmenu.dto.LogicMenuConfigVO;
import com.hsrg.system.modules.logicmenu.entity.LogicMenu;
import com.hsrg.system.modules.logicmenu.entity.LogicMenuColumn;
import com.hsrg.system.modules.logicmenu.entity.LogicMenuQuery;
import com.hsrg.system.modules.logicmenu.mapper.LogicDataMapper;
import com.hsrg.system.modules.logicmenu.service.LogicDataService;
import com.hsrg.system.modules.logicmenu.service.LogicMenuService;
import com.hsrg.system.modules.system.entity.SysPermission;
import com.hsrg.system.modules.system.mapper.SysPermissionMapper;
import com.hsrg.system.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 逻辑菜单通用数据服务：动态 SQL CRUD。
 *
 * <p>安全模型：标识符（schema/表/列）经正则白名单校验后内联；所有值通过预编译参数绑定，
 * 不做字符串拼接，从根源杜绝注入与转义边界问题。</p>
 */
@Service
@RequiredArgsConstructor
public class LogicDataServiceImpl implements LogicDataService {

    private static final String LABEL_SUFFIX = "__label";

    private final LogicDataMapper dataMapper;
    private final LogicMenuService menuService;
    private final DynTableMapper dynTableMapper;
    private final SysPermissionMapper permissionMapper;
    private final ObjectMapper objectMapper;

    @Override
    public DataListVO list(DataListRequest req) {
        LogicMenuConfigVO cfg = load(req.getCode());
        LogicMenu menu = cfg.getMenu();
        String table = qualified(menu);
        SqlArgs args = new SqlArgs();

        // SELECT：可见真实列 + 关联显示列（别名 列名__label）。
        // 虚拟列（关联名称列）不对应真实字段，跳过 t. 列生成；它的数据取自下面 JOIN 生成的 列__label。
        // 主表列必须带 t. 前缀，否则 JOIN 关联表后同名字段（如 create_time/name）会歧义。
        List<String> selectParts = new ArrayList<>();
        for (LogicMenuColumn c : cfg.getColumns()) {
            if (Boolean.TRUE.equals(c.getVirtual()) || Boolean.FALSE.equals(c.getVisible())) continue;
            ident(c.getColumnName());
            selectParts.add("t." + col(c.getColumnName()));
        }
        if (selectParts.isEmpty()) selectParts.add("t.*");

        List<String> joins = new ArrayList<>();
        int joinIdx = 0;
        for (LogicMenuColumn c : cfg.getColumns()) {
            // 虚拟列不参与 JOIN。
            // 真实列只要配了关联就 JOIN 生成 列__label（不要求它 visible：
            // 用户可能隐藏 org_id 本身、只显示它的关联名称虚拟列）。
            if (Boolean.TRUE.equals(c.getVirtual()) || !StringUtils.hasText(c.getRefTable())) continue;
            String refSchema = StringUtils.hasText(c.getRefSchema()) ? c.getRefSchema() : "public";
            String refKey = StringUtils.hasText(c.getRefKey()) ? c.getRefKey() : "id";
            String refDisplay = StringUtils.hasText(c.getRefDisplay()) ? c.getRefDisplay() : c.getColumnName();
            String alias = "r" + joinIdx++;
            ident(refSchema); ident(c.getRefTable()); ident(refKey);
            ident(refDisplay); ident(c.getColumnName());
            selectParts.add(alias + "." + col(refDisplay) + " AS " + col(c.getColumnName() + LABEL_SUFFIX));
            joins.add(" LEFT JOIN " + q(refSchema) + "." + q(c.getRefTable()) + " " + alias
                    + " ON " + alias + "." + col(refKey) + " = t." + col(c.getColumnName()));
        }

        // WHERE：仅对配置了搜索条件的字段生效（白名单），值全部参数绑定
        List<String> where = new ArrayList<>();
        Map<String, Object> params = req.getParams() == null ? Map.of() : req.getParams();
        Map<String, LogicMenuQuery> queryCfg = cfg.getQueries().stream()
                .filter(q -> StringUtils.hasText(q.getColumnName()))
                .collect(Collectors.toMap(LogicMenuQuery::getColumnName, q -> q, (a, b) -> a));
        for (Map.Entry<String, Object> e : params.entrySet()) {
            String column = e.getKey();
            Object value = e.getValue();
            if (value == null || (value instanceof String s && s.isEmpty())) continue;
            LogicMenuQuery q = queryCfg.get(column);
            // 未在搜索配置里的字段直接忽略，不拼进 SQL
            if (q == null) continue;
            ident(column);
            where.add(buildCondition("t." + col(column), q.getMatchType(), value, args));
        }
        // 固定过滤条件：强制叠加到 WHERE（等值、参数绑定）；用于同一张表按固定维度拆成
        // 多个逻辑菜单，如三个 Tab 分别只看 inpatient/outpatient/clinic。用户无法通过前端绕过。
        for (Map.Entry<String, Object> e : fixedFilter(menu).entrySet()) {
            ident(e.getKey());
            where.add("t." + col(e.getKey()) + " = " + args.add(e.getValue()));
        }

        // count 不需要关联列，去掉 LEFT JOIN（无重复行风险：只按主表列过滤）
        StringBuilder countSql = new StringBuilder("SELECT count(*) FROM ").append(table).append(" t");
        if (!where.isEmpty()) countSql.append(" WHERE ").append(String.join(" AND ", where));

        String orderCol = StringUtils.hasText(req.getOrderColumn()) ? req.getOrderColumn() : menu.getPkColumn();
        ident(orderCol);
        String dir = "desc".equalsIgnoreCase(req.getOrderDirection()) ? "DESC" : "ASC";

        long pageNo = Math.max(1, req.getPageNo());
        long pageSize = Math.min(500, Math.max(1, req.getPageSize()));

        StringBuilder selectSql = new StringBuilder("SELECT ").append(String.join(", ", selectParts))
                .append(" FROM ").append(table).append(" t");
        for (String j : joins) selectSql.append(j);
        if (!where.isEmpty()) selectSql.append(" WHERE ").append(String.join(" AND ", where));
        selectSql.append(" ORDER BY t.").append(col(orderCol)).append(" ").append(dir)
                .append(" LIMIT #{params.__limit} OFFSET #{params.__offset}");
        Map<String, Object> pageArgs = new HashMap<>(args.params);
        pageArgs.put("__limit", pageSize);
        pageArgs.put("__offset", (pageNo - 1) * pageSize);

        DataListVO vo = new DataListVO();
        vo.setRecords(dataMapper.selectRows(selectSql.toString(), pageArgs));
        vo.setTotal(dataMapper.selectCount(countSql.toString(), args.params));
        vo.setPageNo(pageNo);
        vo.setPageSize(pageSize);
        return vo;
    }

    @Override
    public Map<String, Object> getById(KeyRequest req) {
        LogicMenuConfigVO cfg = load(req.getCode());
        LogicMenu menu = cfg.getMenu();
        ident(menu.getPkColumn());
        SqlArgs args = new SqlArgs();
        String ph = args.add(req.getId());
        String sql = "SELECT * FROM " + qualified(menu) + " WHERE " + col(menu.getPkColumn())
                + " = " + ph + " LIMIT 1";
        List<Map<String, Object>> rows = dataMapper.selectRows(sql, args.params);
        if (rows.isEmpty()) throw new BizException("记录不存在");
        return rows.get(0);
    }

    @Override
    public void add(RowRequest req) {
        LogicMenuConfigVO cfg = load(req.getCode());
        LogicMenu menu = cfg.getMenu();
        Map<String, Object> row = allowedRow(cfg, req.getRow());
        applyValueGeneration(cfg, row);   // 自动生成值（uuid/雪花等）
        row.putAll(fixedFilter(menu));    // 固定列强制写入（忽略用户提交的同名值）
        if (row.isEmpty()) throw new BizException("没有可写入的字段");
        validateRequiredColumns(menu, row);

        SqlArgs args = new SqlArgs();
        List<String> cols = new ArrayList<>(), phs = new ArrayList<>();
        for (Map.Entry<String, Object> e : row.entrySet()) {
            ident(e.getKey());
            cols.add(col(e.getKey()));
            phs.add(args.add(e.getValue()));
        }
        String sql = "INSERT INTO " + qualified(menu) + " (" + String.join(", ", cols)
                + ") VALUES (" + String.join(", ", phs) + ")";
        dataMapper.execute(sql, args.params);
    }

    @Override
    public void edit(RowRequest req) {
        LogicMenuConfigVO cfg = load(req.getCode());
        LogicMenu menu = cfg.getMenu();
        Map<String, Object> row = allowedRow(cfg, req.getRow());
        // 只读列（值来源=系统生成）不允许被编辑篡改
        Set<String> readOnly = cfg.getColumns().stream()
                .filter(c -> c.getValueGenerate() != null
                        && !"none".equals(c.getValueGenerate())
                        && !"manual".equals(c.getValueGenerate()))
                .map(LogicMenuColumn::getColumnName).collect(Collectors.toSet());
        // 固定列同样禁止编辑篡改（与系统生成列一致，提交值会被移除后重新覆盖）
        readOnly.addAll(fixedFilter(menu).keySet());
        row.keySet().removeIf(readOnly::contains);
        row.putAll(fixedFilter(menu));    // 固定列强制覆盖为配置值，防止把住院患者改成门诊患者

        ident(menu.getPkColumn());
        Object id = row.remove(menu.getPkColumn());
        if (id == null) throw new BizException("缺少主键值：" + menu.getPkColumn());
        if (row.isEmpty()) throw new BizException("没有可更新的字段");

        SqlArgs args = new SqlArgs();
        List<String> sets = new ArrayList<>();
        for (Map.Entry<String, Object> e : row.entrySet()) {
            sets.add(col(e.getKey()) + " = " + args.add(e.getValue()));
        }
        String idPh = args.add(id);
        String sql = "UPDATE " + qualified(menu) + " SET " + String.join(", ", sets)
                + " WHERE " + col(menu.getPkColumn()) + " = " + idPh;
        dataMapper.execute(sql, args.params);
    }

    @Override
    public void delete(KeyRequest req) {
        LogicMenuConfigVO cfg = load(req.getCode());
        LogicMenu menu = cfg.getMenu();
        ident(menu.getPkColumn());
        SqlArgs args = new SqlArgs();
        String sql = "DELETE FROM " + qualified(menu) + " WHERE "
                + col(menu.getPkColumn()) + " = " + args.add(req.getId());
        dataMapper.execute(sql, args.params);
    }

    @Override
    public void deleteBatch(BatchRequest req) {
        if (req.getIds() == null || req.getIds().isEmpty()) throw new BizException("ID 列表不能为空");
        LogicMenuConfigVO cfg = load(req.getCode());
        LogicMenu menu = cfg.getMenu();
        ident(menu.getPkColumn());
        SqlArgs args = new SqlArgs();
        List<String> phs = req.getIds().stream().map(args::add).collect(Collectors.toList());
        String sql = "DELETE FROM " + qualified(menu) + " WHERE "
                + col(menu.getPkColumn()) + " IN (" + String.join(", ", phs) + ")";
        dataMapper.execute(sql, args.params);
    }

    @Override
    public List<Map<String, Object>> relationOptions(String code, String columnName, String keyword) {
        LogicMenuConfigVO cfg = load(code);
        LogicMenuColumn colCfg = cfg.getColumns().stream()
                .filter(c -> Objects.equals(c.getColumnName(), columnName) && StringUtils.hasText(c.getRefTable()))
                .findFirst().orElseThrow(() -> new BizException("关联配置不存在"));
        String refSchema = StringUtils.hasText(colCfg.getRefSchema()) ? colCfg.getRefSchema() : "public";
        String refKey = StringUtils.hasText(colCfg.getRefKey()) ? colCfg.getRefKey() : "id";
        String refDisplay = StringUtils.hasText(colCfg.getRefDisplay()) ? colCfg.getRefDisplay() : colCfg.getColumnName();
        ident(refSchema); ident(colCfg.getRefTable()); ident(refKey); ident(refDisplay);
        SqlArgs args = new SqlArgs();
        String sql = "SELECT " + col(refKey) + " AS \"key\", " + col(refDisplay)
                + " AS \"label\" FROM " + q(refSchema) + "." + q(colCfg.getRefTable());
        if (StringUtils.hasText(keyword)) {
            String kwPh = args.add("%" + keyword.trim() + "%");
            sql += " WHERE " + col(refDisplay) + "::text ILIKE " + kwPh;
        }
        sql += " ORDER BY " + col(refDisplay) + " LIMIT 1000";
        return dataMapper.selectRows(sql, args.params);
    }

    // ============ 内部工具 ============

    /** 加载配置并校验当前用户是否有权访问该逻辑菜单（perms=sys:logic:{code}） */
    private LogicMenuConfigVO load(String code) {
        if (!StringUtils.hasText(code)) throw new BizException("菜单编码不能为空");
        requireAccess(code);
        return menuService.getConfigByCode(code);
    }

    /** 权限校验：超管放行；否则用户权限集必须含该逻辑菜单的权限码 */
    private void requireAccess(String code) {
        if (SecurityUtils.isSuperAdmin()) return;
        LoginUser user = SecurityUtils.getLoginUser();
        if (user == null) throw new BizException("未登录");
        String perm = "sys:logic:" + code;
        String targetApp = StringUtils.hasText(user.getTargetApp()) ? user.getTargetApp() : "web_admin";
        List<SysPermission> perms = permissionMapper.queryByUser(user.getUsername(), user.getOrgId(), targetApp);
        boolean allowed = perms != null && perms.stream()
                .anyMatch(p -> perm.equalsIgnoreCase(p.getPerms()));
        if (!allowed) throw new BizException("没有访问该逻辑菜单的权限");
    }

    /**
     * 新增前校验必填列：NOT NULL 且无默认值、非自增、非主键、非值生成列的字段必须提供值。
     * 缺失时用字段注释（中文名）给出提示。
     */
    private void validateRequiredColumns(LogicMenu menu, Map<String, Object> row) {
        List<ColumnVO> columns = dynTableMapper.listColumns(menu.getTableSchema(), menu.getTableName());
        List<String> missing = new ArrayList<>();
        for (ColumnVO c : columns) {
            if (c.isNullable()) continue;
            if (StringUtils.hasText(c.getDefaultValue())) continue;
            if (c.isAutoIncrement()) continue;
            if (c.getName().equalsIgnoreCase(menu.getPkColumn())) continue;
            Object v = row.get(c.getName());
            if (v == null || (v instanceof String s && !StringUtils.hasText(s))) {
                String label = StringUtils.hasText(c.getComment()) ? c.getComment() : c.getName();
                missing.add(label.equals(c.getName()) ? c.getName() : (label + "（" + c.getName() + "）"));
            }
        }
        if (!missing.isEmpty()) throw new BizException("以下必填字段不能为空：" + String.join("、", missing));
    }

    /** 按值来源生成新增行的字段值；identity 排除该列，其余系统生成类在未提供时填值 */
    private void applyValueGeneration(LogicMenuConfigVO cfg, Map<String, Object> row) {
        for (LogicMenuColumn c : cfg.getColumns()) {
            if (!StringUtils.hasText(c.getValueGenerate()) || !StringUtils.hasText(c.getColumnName())) continue;
            String key = c.getValueGenerate();
            if (ValueGeneratorRegistry.isDatabaseGenerated(key)) {
                row.remove(c.getColumnName());
            } else if (!row.containsKey(c.getColumnName()) || row.get(c.getColumnName()) == null) {
                Object generated = ValueGeneratorRegistry.generate(key);
                if (generated != null) row.put(c.getColumnName(), generated);
            }
        }
    }

    /** 只保留配置里出现过的列（写操作字段白名单） */
    private Map<String, Object> allowedRow(LogicMenuConfigVO cfg, Map<String, Object> row) {
        if (row == null) return new LinkedHashMap<>();
        Set<String> allowed = cfg.getColumns().stream()
                .map(LogicMenuColumn::getColumnName).filter(StringUtils::hasText).collect(Collectors.toSet());
        allowed.add(cfg.getMenu().getPkColumn());
        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : row.entrySet()) {
            if (allowed.contains(e.getKey())) result.put(e.getKey(), e.getValue());
        }
        return result;
    }

    /**
     * 构造 WHERE 条件，值通过 SqlArgs 预编译绑定。
     * LIKE 会转义 % 和 _，避免通配符导致匹配异常。
     */
    private String buildCondition(String expr, String match, Object value, SqlArgs args) {
        String m = match == null ? "eq" : match;
        switch (m) {
            case "like":
                String escaped = String.valueOf(value).replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
                return expr + "::text ILIKE " + args.add("%" + escaped + "%") + " ESCAPE '\\'";
            case "gt":  return expr + " > " + args.add(value);
            case "gte": return expr + " >= " + args.add(value);
            case "lt":  return expr + " < " + args.add(value);
            case "lte": return expr + " <= " + args.add(value);
            case "range":
                List<?> bounds = toList(value);
                if (bounds != null && bounds.size() == 2) {
                    return expr + " BETWEEN " + args.add(bounds.get(0)) + " AND " + args.add(bounds.get(1));
                }
                return expr + " = " + args.add(value);
            case "eq":
            default:    return expr + " = " + args.add(value);
        }
    }

    /** 兼容 List / 数组（前端 JSON 数组反序列化为 List） */
    private List<?> toList(Object value) {
        if (value instanceof List<?> l) return l;
        if (value != null && value.getClass().isArray()) {
            return Arrays.asList((Object[]) value);
        }
        return null;
    }

    /**
     * 解析逻辑菜单的固定过滤条件（JSON 对象 -> Map）。空/null 返回空 Map。
     * <p>形如 {"patient_type":"inpatient"}：list 时强制叠加到 WHERE，add/edit 时强制写入，
     * 从而支持「同一张表按固定维度拆成多个逻辑菜单」。值统一按字符串等值处理，键仍走 ident 校验。</p>
     */
    private Map<String, Object> fixedFilter(LogicMenu menu) {
        String json = menu == null ? null : menu.getFixedFilter();
        if (!StringUtils.hasText(json)) return Map.of();
        try {
            Map<String, Object> map = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
            Map<String, Object> result = new LinkedHashMap<>();
            for (Map.Entry<String, Object> e : map.entrySet()) {
                String key = e.getKey() == null ? "" : e.getKey().trim();
                if (!key.isEmpty() && e.getValue() != null) {
                    ident(key);
                    result.put(key, String.valueOf(e.getValue()));
                }
            }
            return result;
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException("固定过滤条件配置不是合法的 JSON 对象：" + e.getMessage());
        }
    }

    private String qualified(LogicMenu menu) {
        ident(menu.getTableSchema());
        ident(menu.getTableName());
        return q(menu.getTableSchema()) + "." + q(menu.getTableName());
    }

    /** 标识符校验：只允许字母数字下划线，最长 63 */
    private static void ident(String s) {
        if (s == null || !s.matches("^[A-Za-z_][A-Za-z0-9_]*$") || s.length() > 63) {
            throw new BizException("非法标识符：" + s);
        }
    }

    /** 双引号包裹标识符（内部已校验） */
    private static String col(String s) { return "\"" + s.replace("\"", "\"\"") + "\""; }
    private static String q(String s) { return col(s); }

    /** 预编译参数收集器：值生成 #{pN} 占位符 + 具名绑定 Map */
    private static final class SqlArgs {
        private final Map<String, Object> params = new HashMap<>();
        private int seq = 0;
        String add(Object value) {
            String key = "p" + (seq++);
            params.put(key, value);
            // Mapper 以 @Param("params") 传入，占位符须带 params. 前缀
            return "#{params." + key + "}";
        }
    }
}
