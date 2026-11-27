package com.hsrg.scaffold.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.scaffold.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_dict_item")
@Schema(description = "数据字典项")
public class SysDictItem extends BaseLogicEntity {

    @Schema(description = "所属字典 ID")
    private String dictId;

    @Schema(description = "字典项显示文本")
    private String itemText;

    @Schema(description = "字典项存储值")
    private String itemValue;

    @Schema(description = "字典项描述")
    private String description;

    @Schema(description = "排序号，数值越小越靠前")
    private Integer sortOrder;

    @Schema(description = "状态：1 启用，0 停用")
    private Integer status;

    @Schema(description = "所属机构 ID；为空表示全局字典项")
    private String orgId;
}
