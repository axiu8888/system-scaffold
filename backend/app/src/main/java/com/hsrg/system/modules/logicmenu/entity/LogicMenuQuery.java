package com.hsrg.system.modules.logicmenu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.system.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 逻辑菜单-搜索条件配置。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_logic_menu_query")
@Schema(description = "逻辑菜单-搜索条件配置")
public class LogicMenuQuery extends BaseLogicEntity {

    @Schema(description = "逻辑菜单ID")
    private String menuId;

    @Schema(description = "物理字段名")
    private String columnName;

    @Schema(description = "搜索框标签")
    private String label;

    @Schema(description = "控件：input/select/date/date-range")
    private String widget;

    @Schema(description = "匹配：like/eq/gt/gte/lt/lte/range")
    private String matchType;

    @Schema(description = "字典编码（widget=select 时）")
    private String dictCode;

    @Schema(description = "排序号")
    private java.math.BigDecimal sortNo;
}
