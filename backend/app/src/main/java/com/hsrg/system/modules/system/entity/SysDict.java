package com.hsrg.system.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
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

    @Schema(description = "默认字典项 ID，指向 sys_dict_item.id")
    private String defaultItemId;

    @Schema(description = "是否启用默认项：开启后使用该字典时默认选中 default_item_id 指向的项")
    private Boolean useDefault;

    @Schema(description = "默认项显示文本（列表查询时填充，不落库）")
    @TableField(exist = false)
    private String defaultText;
}
