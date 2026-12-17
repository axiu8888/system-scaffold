package com.hsrg.system.modules.dyntable.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.system.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 建表预设字段配置：管理员可增删「新建表时的可选字段」，并配置是否默认选中。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_table_field_preset")
@Schema(description = "建表预设字段配置")
public class TableFieldPreset extends BaseLogicEntity {

    @Schema(description = "字段名")
    private String columnName;

    @Schema(description = "逻辑类型：varchar/char/text/int2/int4/int8/numeric/bool/date/timestamp/timestamptz/jsonb/uuid")
    private String dataType;

    @Schema(description = "长度（varchar/char）")
    private Integer length;

    @Schema(description = "精度（numeric）")
    private Integer precision;

    @Schema(description = "小数位（numeric）")
    private Integer scale;

    @Schema(description = "是否可空")
    private Boolean nullable;

    @Schema(description = "默认值表达式，如 now()")
    private String defaultValue;

    @Schema(description = "字段中文描述")
    private String comment;

    @Schema(description = "新建表时是否默认选中")
    private Boolean defaultSelected;

    @Schema(description = "排序号")
    private Integer sortNo;

    @Schema(description = "状态：1 启用，0 停用")
    private Integer status;
}
