package com.hsrg.system.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.system.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_org_role_user")
public class SysOrgRoleUser extends BaseEntity {
    private String userId;
    private String orgRoleId;
}
