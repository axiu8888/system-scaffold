package com.hsrg.scaffold.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.scaffold.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_permission")
@Schema(description = "菜单/权限资源")
public class SysPermission extends BaseLogicEntity {

    @Schema(description = "父菜单/权限 ID")
    private String parentId;

    @Schema(description = "菜单/权限名称")
    private String name;

    @Schema(description = "权限标识（按钮权限码等）")
    private String perms;

    @Schema(description = "权限类型")
    private String permsType;

    @Schema(description = "菜单图标")
    private String icon;

    @Schema(description = "前端组件路径")
    private String component;

    @Schema(description = "前端组件名称")
    private String componentName;

    @Schema(description = "路由地址/URL")
    private String url;

    @Schema(description = "重定向地址")
    private String redirect;

    @Schema(description = "排序号")
    private BigDecimal sortNo;

    @Schema(description = "菜单类型：catalog 一级菜单，menu 子菜单，button 按钮/权限，tab 页面内 Tab，group 分组")
    private String menuType;

    @Schema(description = "归属端：all/web/web_admin/mobile")
    private String targetApp;

    @Schema(description = "是否叶子节点")
    private Boolean isLeaf;

    @Schema(description = "是否路由菜单")
    private Boolean isRoute;

    @Schema(description = "是否缓存页面")
    private Boolean keepAlive;

    @Schema(description = "是否在菜单中隐藏")
    private Boolean hidden;

    @Schema(description = "是否隐藏页签")
    private Boolean hideTab;

    @Schema(description = "是否始终显示根路由")
    private Boolean alwaysShow;

    @Schema(description = "是否外链：true 外链，false 内部")
    private Boolean internalOrExternal;

    @Schema(description = "描述说明")
    private String description;

    @Schema(description = "是否配置数据规则：0 否，1 是")
    private Integer ruleFlag;

    @Schema(description = "状态：1 有效，0 无效")
    private Integer status;

    @Schema(description = "子节点列表（树形查询时填充）")
    @TableField(exist = false)
    private List<SysPermission> children;
}
