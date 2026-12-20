package com.hsrg.system.modules.logicmenu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.system.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 逻辑菜单定义：配置驱动的通用 CRUD 列表（菜单本体在 sys_permission）。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_logic_menu")
@Schema(description = "逻辑菜单数据配置")
public class LogicMenu extends BaseLogicEntity {

    @Schema(description = "关联 sys_permission.id（菜单本体）")
    private String menuId;

    @Schema(description = "菜单编码（唯一，大小写敏感）")
    private String code;

    @Schema(description = "数据来源 schema")
    private String tableSchema;

    @Schema(description = "数据来源表名")
    private String tableName;

    @Schema(description = "主键字段名")
    private String pkColumn;

    @Schema(description = "状态：1 启用，0 停用")
    private Integer status;

    @Schema(description = "按钮配置JSON：query/reset/add/batchDelete 的显示与文本，add 含 position")
    private String buttons;

    @Schema(description = "固定过滤条件JSON：查询时强制注入WHERE、新增/编辑时强制写入。形如 {\"patient_type\":\"inpatient\"}，用于同一张表按固定维度拆成多个逻辑菜单（如住院/出院/门诊）")
    private String fixedFilter;
}
