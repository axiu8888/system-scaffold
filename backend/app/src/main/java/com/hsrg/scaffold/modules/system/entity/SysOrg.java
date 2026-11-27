package com.hsrg.scaffold.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.scaffold.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_org")
@Schema(description = "组织机构")
public class SysOrg extends BaseLogicEntity {

    @Schema(description = "父机构 ID；根节点为空或 0")
    private String parentId;

    @Schema(description = "机构名称")
    private String orgName;

    @Schema(description = "机构简称")
    private String orgNameAbbr;

    @Schema(description = "机构类别")
    private String orgCategory;

    @Schema(description = "机构编码")
    private String orgCode;

    @Schema(description = "业务编码/树编码")
    private String code;

    @Schema(description = "排序号，数值越小越靠前")
    private Integer sortOrder;

    @Schema(description = "地址")
    private String address;

    @Schema(description = "联系电话")
    private String mobile;

    @Schema(description = "备注")
    private String memo;

    @Schema(description = "机构状态：1 正常，0 停用")
    private Integer status;

    /** 机构图标（Ant Design 图标名，如 bank / cluster / home） */
    @Schema(description = "机构图标（Ant Design 图标名，如 bank / cluster / home）")
    private String icon;

    @Schema(description = "子机构列表（树形查询时填充）")
    @TableField(exist = false)
    private List<SysOrg> children;
}
