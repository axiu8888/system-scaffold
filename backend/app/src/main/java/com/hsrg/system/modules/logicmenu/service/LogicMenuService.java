package com.hsrg.system.modules.logicmenu.service;

import com.hsrg.system.modules.logicmenu.dto.LogicMenuConfigVO;

/** 逻辑菜单数据配置服务（菜单本体由 sys_permission / PermissionService 维护）。 */
public interface LogicMenuService {

    /** 按关联的菜单本体 ID 取完整配置（菜单管理页编辑 logic 菜单时用） */
    LogicMenuConfigVO getByMenuId(String menuId);

    /** 按编码取启用配置（通用数据渲染页用） */
    LogicMenuConfigVO getConfigByCode(String code);

    /** 保存数据配置（config.menu.menuId 必须指向已存在的 sys_permission 菜单） */
    void saveByMenuId(LogicMenuConfigVO config);

    /** 按菜单本体 ID 删除数据配置（删除 logic 菜单时级联调用） */
    void deleteByMenuId(String menuId);
}
