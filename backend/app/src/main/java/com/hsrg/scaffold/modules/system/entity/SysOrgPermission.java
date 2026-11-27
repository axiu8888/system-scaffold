package com.hsrg.scaffold.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.scaffold.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_org_permission")
public class SysOrgPermission extends BaseEntity {
    private String orgId;
    private String permissionId;
    private String dataRuleIds;
}
