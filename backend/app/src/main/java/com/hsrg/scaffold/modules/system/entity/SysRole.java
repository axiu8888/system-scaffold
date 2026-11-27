package com.hsrg.scaffold.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.scaffold.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role")
@Schema(description = "系统角色")
public class SysRole extends BaseLogicEntity {

    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "角色编码（同机构下唯一）")
    private String roleCode;

    @Schema(description = "角色描述")
    private String description;

    @Schema(description = "所属机构 ID；为空表示全局角色")
    private String orgId;

    @Schema(description = "数据范围类型")
    private Integer scopeType;
}
