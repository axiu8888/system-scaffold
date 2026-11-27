package com.hsrg.scaffold.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.scaffold.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_org_role")
@Schema(description = "机构角色")
public class SysOrgRole extends BaseLogicEntity {

    @Schema(description = "所属机构 ID")
    private String orgId;

    @Schema(description = "机构角色名称")
    private String roleName;

    @Schema(description = "机构角色编码")
    private String roleCode;

    @Schema(description = "角色描述")
    private String description;
}
