package com.hsrg.scaffold.modules.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hsrg.scaffold.modules.system.entity.SysPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    List<SysPermission> queryByUser(@Param("username") String username,
                                    @Param("orgId") String orgId,
                                    @Param("targetApp") String targetApp);
}
