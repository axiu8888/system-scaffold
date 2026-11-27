package com.hsrg.scaffold.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.scaffold.common.base.BaseLogicEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
@Schema(description = "系统用户")
public class SysUser extends BaseLogicEntity {

    @Schema(description = "登录用户名（唯一）")
    private String username;

    @Schema(description = "真实姓名")
    private String realname;

    @Schema(description = "登录密码（新增时可传明文，库中存加密值；查询一般不返回）")
    private String password;

    @Schema(description = "密码盐值（内部使用）")
    private String salt;

    @Schema(description = "头像 URL")
    private String avatar;

    @Schema(description = "生日")
    private LocalDate birthday;

    @Schema(description = "性别：1 男，2 女")
    private Integer sex;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "当前/默认所属机构 ID")
    private String orgId;

    @Schema(description = "账号状态：1 正常，2 冻结")
    private Integer status;

    @Schema(description = "用户类型")
    private String userType;

    @Schema(description = "工号")
    private String workNo;

    @Schema(description = "岗位")
    private String post;

    @Schema(description = "用户身份标识")
    private Integer userIdentity;

    @Schema(description = "连续登录失败次数")
    private Integer failTimes;

    /** comma-separated role ids for add/edit */
    @Schema(description = "角色 ID 列表，逗号分隔（新增/编辑时使用）")
    @TableField(exist = false)
    private String roleIds;

    /** comma-separated org ids for add/edit */
    @Schema(description = "机构 ID 列表，逗号分隔（新增/编辑时使用）")
    @TableField(exist = false)
    private String orgIds;

    @Schema(description = "已选角色（兼容字段，同 roleIds）")
    @TableField(exist = false)
    private String selectedroles;

    @Schema(description = "已选部门/机构（兼容字段，同 orgIds）")
    @TableField(exist = false)
    private String selecteddeparts;
}
