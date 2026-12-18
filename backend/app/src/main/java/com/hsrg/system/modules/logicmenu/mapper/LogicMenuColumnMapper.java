package com.hsrg.system.modules.logicmenu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hsrg.system.modules.logicmenu.entity.LogicMenuColumn;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LogicMenuColumnMapper extends BaseMapper<LogicMenuColumn> {
    /** 物理删除：配置子表整体覆盖，不走逻辑删除以免主键残留 */
    @Delete("DELETE FROM sys_logic_menu_column WHERE menu_id = #{menuId}")
    void deleteByMenuIdPhysical(@Param("menuId") String menuId);
}
