package com.hsrg.system.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.system.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict")
@Schema(description = "数据字典")
public class SysDict extends BaseLogicEntity {

    @Schema(description = "字典名称")
    private String dictName;

    @Schema(description = "字典编码（唯一）")
    private String dictCode;

    @Schema(description = "字典描述")
    private String description;

    @Schema(description = "字典类型：0 字符串，1 数字等")
    private Integer type;

    @Schema(description = "状态：1 启用，0 停用；停用后该字典所有项不进入缓存")
    private Integer status;
}
