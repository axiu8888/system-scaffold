package com.hsrg.system.modules.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hsrg.system.modules.system.entity.SysPermissionDataRule;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysPermissionDataRuleMapper extends BaseMapper<SysPermissionDataRule> {
    /** 菜单删除时物理清理数据规则，避免逻辑删除行残留 */
    @Delete("DELETE FROM sys_permission_data_rule WHERE permission_id = #{permissionId}")
    void deleteByPermissionIdPhysical(@Param("permissionId") String permissionId);
}
