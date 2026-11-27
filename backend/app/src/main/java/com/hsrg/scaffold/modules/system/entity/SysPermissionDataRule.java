package com.hsrg.scaffold.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.scaffold.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission_data_rule")
@Schema(description = "菜单权限数据规则")
public class SysPermissionDataRule extends BaseLogicEntity {

    @Schema(description = "关联权限/菜单 ID")
    private String permissionId;

    @Schema(description = "规则名称")
    private String ruleName;

    @Schema(description = "规则对应字段名")
    private String ruleColumn;

    @Schema(description = "条件运算符，如 =、!=、>、<、LIKE、IN 等")
    private String ruleConditions;

    @Schema(description = "规则匹配值")
    private String ruleValue;

    @Schema(description = "状态：1 有效，0 无效")
    private Integer status;
}
