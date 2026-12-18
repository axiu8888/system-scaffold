package com.hsrg.system.modules.logicmenu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.system.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** 逻辑菜单-列显示配置。 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_logic_menu_column")
@Schema(description = "逻辑菜单-列显示配置")
public class LogicMenuColumn extends BaseLogicEntity {

    @Schema(description = "逻辑菜单ID")
    private String menuId;

    @Schema(description = "物理字段名")
    private String columnName;

    @Schema(description = "表头显示名")
    private String label;

    @Schema(description = "列宽")
    private Integer width;

    @Schema(description = "内容对齐方式：left/center/right")
    private String align;

    @Schema(description = "表头对齐方式：left/center/right（留空则跟随 align）")
    private String headerAlign;

    @Schema(description = "列表显示样式：text/tag/dot/link")
    private String displayStyle;

    @Schema(description = "显示样式配置JSON：{mapping:[{value,text,color}],defaultColor}")
    private String styleConfig;

    @Schema(description = "渲染类型：text/number/date/datetime/dict/image/tag")
    private String renderType;

    @Schema(description = "字典编码（render_type=dict 时）")
    private String dictCode;

    @Schema(description = "关联表 schema（本字段作为外键时）")
    private String refSchema;

    @Schema(description = "关联表名")
    private String refTable;

    @Schema(description = "关联键字段")
    private String refKey;

    @Schema(description = "关联显示的字段")
    private String refDisplay;

    @Schema(description = "是否虚拟列（关联名称列，数据取自 关联列__label）")
    private Boolean virtual;

    @Schema(description = "虚拟列关联的源真实列名（如 org_id）")
    private String refColumn;

    @Schema(description = "是否出现在新增/编辑表单")
    private Boolean editable;

    @Schema(description = "表单是否必填")
    private Boolean required;

    @Schema(description = "表单组件：input/textarea/number/select/date/datetime/switch")
    private String formWidget;

    @Schema(description = "基本校验：mobile/email/digits/url 或留空")
    private String validateRule;

    @Schema(description = "表单最大长度（默认取数据库字段长度）")
    private Integer formMaxLength;

    @Schema(description = "自定义选项JSON：[{label,value}]")
    private String customOptions;

    @Schema(description = "表单默认值（新增时预填）")
    private String defaultValue;

    @Schema(description = "新增时值生成策略：none/identity/uuid/snowflake")
    private String valueGenerate;

    @Schema(description = "是否显示")
    private Boolean visible;

    @Schema(description = "排序号")
    private java.math.BigDecimal sortNo;
}
