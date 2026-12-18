package com.hsrg.system.modules.logicmenu.dto;

import com.hsrg.system.modules.logicmenu.entity.LogicMenu;
import com.hsrg.system.modules.logicmenu.entity.LogicMenuColumn;
import com.hsrg.system.modules.logicmenu.entity.LogicMenuQuery;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 逻辑菜单配置聚合：一个菜单 + 它的列/搜索/关联配置，供配置向导整体读写。 */
@Data
public class LogicMenuConfigVO {
    private LogicMenu menu;
    private List<LogicMenuColumn> columns = new ArrayList<>();
    private List<LogicMenuQuery> queries = new ArrayList<>();
}
