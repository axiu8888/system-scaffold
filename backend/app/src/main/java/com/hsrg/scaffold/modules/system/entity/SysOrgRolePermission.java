package com.hsrg.scaffold.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.scaffold.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.OffsetDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_org_role_permission")
public class SysOrgRolePermission extends BaseEntity {
    private String orgId;
    private String orgRoleId;
    private String permissionId;
    private String dataRuleIds;
    private OffsetDateTime operateDate;
    private String operateIp;
}
