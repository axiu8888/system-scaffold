package com.hsrg.scaffold.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.scaffold.common.base.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user_org")
public class SysUserOrg extends BaseEntity {
    private String userId;
    private String orgId;
    private Integer active;
}
