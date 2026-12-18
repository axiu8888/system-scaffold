package com.hsrg.system.modules.logicmenu.service.impl;

import com.hsrg.system.common.exception.BizException;
import com.hsrg.system.common.utils.IdUtils;
import com.hsrg.system.config.DynTableProperties;
import com.hsrg.system.modules.dyntable.mapper.DynTableMapper;
import com.hsrg.system.modules.logicmenu.dto.LogicMenuConfigVO;
import com.hsrg.system.modules.logicmenu.entity.LogicMenu;
import com.hsrg.system.modules.logicmenu.entity.LogicMenuColumn;
import com.hsrg.system.modules.logicmenu.entity.LogicMenuQuery;
import com.hsrg.system.modules.logicmenu.mapper.LogicMenuColumnMapper;
import com.hsrg.system.modules.logicmenu.mapper.LogicMenuMapper;
import com.hsrg.system.modules.logicmenu.mapper.LogicMenuQueryMapper;
import com.hsrg.system.modules.logicmenu.service.LogicMenuService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 逻辑菜单数据配置服务。
 * 菜单本体（名称/图标/父级/排序/归属端/授权）由 sys_permission 维护，
 * 本服务只管「数据配置」（数据源/列/搜索/关联），通过 menu_id 关联到菜单本体。
 */
@Service
@RequiredArgsConstructor
public class LogicMenuServiceImpl implements LogicMenuService {

    private static final Pattern IDENTIFIER = Pattern.compile("^[A-Za-z_][A-Za-z0-9_]*$");
    private static final Set<String> RENDER_TYPES = Set.of(
            "text", "number", "date", "datetime", "dict", "image", "tag");
    private static final Set<String> WIDGETS = Set.of("input", "select", "date", "date-range");
    private static final Set<String> MATCH_TYPES = Set.of("like", "eq", "gt", "gte", "lt", "lte", "range");

    private final LogicMenuMapper menuMapper;
    private final LogicMenuColumnMapper columnMapper;
    private final LogicMenuQueryMapper queryMapper;
    private final DynTableMapper dynTableMapper;
    private final DynTableProperties properties;

    @Override
    public LogicMenuConfigVO getByMenuId(String menuId) {
        if (!StringUtils.hasText(menuId)) throw new BizException("菜单ID不能为空");
        LogicMenu menu = menuMapper.selectOne(new LambdaQueryWrapper<LogicMenu>()
                .eq(LogicMenu::getMenuId, menuId).last("limit 1"));
        if (menu == null) return null; // 该 logic 菜单尚未配置数据
        return assemble(menu);
    }

    @Override
    public LogicMenuConfigVO getConfigByCode(String code) {
        if (!StringUtils.hasText(code)) throw new BizException("菜单编码不能为空");
        LogicMenu menu = menuMapper.selectOne(new LambdaQueryWrapper<LogicMenu>()
                .eq(LogicMenu::getCode, code)
                .eq(LogicMenu::getStatus, 1)
                .last("limit 1"));
        if (menu == null) {
            throw new BizException("逻辑菜单配置不存在或未启用：" + code);
        }
        return assemble(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveByMenuId(LogicMenuConfigVO config) {
        if (config == null || config.getMenu() == null) {
            throw new BizException("配置不能为空");
        }
        LogicMenu menu = config.getMenu();
        if (!StringUtils.hasText(menu.getMenuId())) {
            throw new BizException("菜单ID不能为空（请先保存菜单本体）");
        }
        validateMenu(menu);

        // 按 menuId 找已有配置
        LogicMenu existing = menuMapper.selectOne(new LambdaQueryWrapper<LogicMenu>()
                .eq(LogicMenu::getMenuId, menu.getMenuId()).last("limit 1"));
        // code 唯一校验（排除自己）
        Long dup = menuMapper.selectCount(new LambdaQueryWrapper<LogicMenu>()
                .eq(LogicMenu::getCode, menu.getCode())
                .ne(existing != null, LogicMenu::getId, existing == null ? "" : existing.getId()));
        if (dup != null && dup > 0) {
            throw new BizException("菜单编码已存在：" + menu.getCode());
        }

        if (existing != null) {
            menu.setId(existing.getId());
            menuMapper.updateById(menu);
        } else {
            menu.setId(IdUtils.simpleUuid());
            if (menu.getStatus() == null) menu.setStatus(1);
            menuMapper.insert(menu);
        }

        replaceChildren(menu.getId(), config);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByMenuId(String menuId) {
        LogicMenu menu = menuMapper.selectOne(new LambdaQueryWrapper<LogicMenu>()
                .eq(LogicMenu::getMenuId, menuId).last("limit 1"));
        if (menu == null) return;
        deleteChildren(menu.getId());
        menuMapper.deleteById(menu.getId());
    }

    // ============ 内部工具 ============

    private LogicMenuConfigVO assemble(LogicMenu menu) {
        LogicMenuConfigVO vo = new LogicMenuConfigVO();
        vo.setMenu(menu);
        vo.setColumns(columnMapper.selectList(new LambdaQueryWrapper<LogicMenuColumn>()
                .eq(LogicMenuColumn::getMenuId, menu.getId())
                .orderByAsc(LogicMenuColumn::getSortNo)));
        vo.setQueries(queryMapper.selectList(new LambdaQueryWrapper<LogicMenuQuery>()
                .eq(LogicMenuQuery::getMenuId, menu.getId())
                .orderByAsc(LogicMenuQuery::getSortNo)));
        return vo;
    }

    private void replaceChildren(String menuId, LogicMenuConfigVO config) {
        deleteChildren(menuId);
        if (config.getColumns() != null) {
            for (LogicMenuColumn c : config.getColumns()) {
                validateColumn(c);
                c.setId(IdUtils.simpleUuid());
                c.setMenuId(menuId);
                columnMapper.insert(c);
            }
        }
        if (config.getQueries() != null) {
            for (LogicMenuQuery q : config.getQueries()) {
                validateQuery(q);
                q.setId(IdUtils.simpleUuid());
                q.setMenuId(menuId);
                queryMapper.insert(q);
            }
        }
    }

    private void deleteChildren(String configId) {
        // 配置子表整体覆盖：必须物理删除，否则逻辑删除的行仍占主键，重新插入会主键冲突
        columnMapper.deleteByMenuIdPhysical(configId);
        queryMapper.deleteByMenuIdPhysical(configId);
    }

    private void validateMenu(LogicMenu m) {
        if (!StringUtils.hasText(m.getCode())) throw new BizException("菜单编码不能为空");
        String code = m.getCode().trim();
        if (code.length() > 64 || !IDENTIFIER.matcher(code).matches()) {
            throw new BizException("菜单编码不合法：只允许字母、数字、下划线");
        }
        // 保留用户输入的大小写（如 deviceManager），不再强制转小写
        m.setCode(code);
        requireTableAllowed(m.getTableSchema(), m.getTableName());
        if (!StringUtils.hasText(m.getPkColumn())) m.setPkColumn("id");
        if (!IDENTIFIER.matcher(m.getPkColumn().trim()).matches()) {
            throw new BizException("主键字段名不合法");
        }
    }

    private void validateColumn(LogicMenuColumn c) {
        if (!StringUtils.hasText(c.getColumnName()) || !IDENTIFIER.matcher(c.getColumnName().trim()).matches()) {
            throw new BizException("列名不合法：" + c.getColumnName());
        }
        if (!StringUtils.hasText(c.getLabel())) throw new BizException("表头名不能为空");
        String type = c.getRenderType() == null ? "text" : c.getRenderType().trim().toLowerCase(Locale.ROOT);
        if (!RENDER_TYPES.contains(type)) throw new BizException("不支持的渲染类型：" + c.getRenderType());
        c.setRenderType(type);
        if (c.getVisible() == null) c.setVisible(true);
        // 关联配置已内聚到列：refTable 非空时校验关联标识并补默认值
        if (StringUtils.hasText(c.getRefTable())) {
            if (!IDENTIFIER.matcher(c.getRefTable().trim()).matches()) throw new BizException("关联表名不合法：" + c.getRefTable());
            if (StringUtils.hasText(c.getRefSchema()) && !IDENTIFIER.matcher(c.getRefSchema().trim()).matches()) {
                throw new BizException("关联schema不合法：" + c.getRefSchema());
            }
            if (StringUtils.hasText(c.getRefKey()) && !IDENTIFIER.matcher(c.getRefKey().trim()).matches()) {
                throw new BizException("关联键不合法：" + c.getRefKey());
            }
            if (StringUtils.hasText(c.getRefDisplay()) && !IDENTIFIER.matcher(c.getRefDisplay().trim()).matches()) {
                throw new BizException("关联显示字段不合法：" + c.getRefDisplay());
            }
            if (!StringUtils.hasText(c.getRefSchema())) c.setRefSchema("public");
            if (!StringUtils.hasText(c.getRefKey())) c.setRefKey("id");
        }
    }

    private void validateQuery(LogicMenuQuery q) {
        if (!StringUtils.hasText(q.getColumnName()) || !IDENTIFIER.matcher(q.getColumnName().trim()).matches()) {
            throw new BizException("搜索字段名不合法：" + q.getColumnName());
        }
        if (!StringUtils.hasText(q.getLabel())) throw new BizException("搜索框标签不能为空");
        String widget = q.getWidget() == null ? "input" : q.getWidget().trim().toLowerCase(Locale.ROOT);
        if (!WIDGETS.contains(widget)) throw new BizException("不支持的控件类型：" + q.getWidget());
        String match = q.getMatchType() == null ? "like" : q.getMatchType().trim().toLowerCase(Locale.ROOT);
        if (!MATCH_TYPES.contains(match)) throw new BizException("不支持的匹配方式：" + q.getMatchType());
        q.setWidget(widget);
        q.setMatchType(match);
    }

    private void requireTableAllowed(String schema, String table) {
        if (!StringUtils.hasText(schema) || !StringUtils.hasText(table)) {
            throw new BizException("数据源 schema 和表名不能为空");
        }
        String s = schema.trim().toLowerCase(Locale.ROOT);
        String t = table.trim().toLowerCase(Locale.ROOT);
        if (!IDENTIFIER.matcher(s).matches() || !IDENTIFIER.matcher(t).matches()) {
            throw new BizException("schema 或表名不合法");
        }
        if ("public".equals(s) && !properties.isAllowPublicAsSource()) {
            throw new BizException("public 作为数据源未开启，请联系超级管理员");
        }
        if (!dynTableMapper.existsTable(s, t)) {
            throw new BizException("数据表不存在：" + s + "." + t);
        }
    }
}
