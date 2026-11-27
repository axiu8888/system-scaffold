package com.hsrg.scaffold.modules.recycle.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.hsrg.scaffold.common.mybatis.JsonbTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.OffsetDateTime;

@Data
@TableName(value = "sys_recycle_bin", autoResultMap = true)
@Schema(description = "回收站记录")
public class SysRecycleBin implements Serializable {

    @Schema(description = "回收站记录 ID")
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    @Schema(description = "原数据表名")
    private String tableName;

    @Schema(description = "原记录主键 ID")
    private String recordId;

    @Schema(description = "原记录显示名称")
    private String recordName;

    @Schema(description = "所属机构 ID")
    private String orgId;

    @Schema(description = "级联删除分组标识，同组可一并还原")
    private String cascadeGroup;

    @Schema(description = "删除人用户 ID")
    private String deletedBy;

    @Schema(description = "删除人姓名")
    private String deletedByName;

    @Schema(description = "删除时间")
    private OffsetDateTime deletedAt;

    @Schema(description = "过期时间，到期后可归档或清理")
    private OffsetDateTime expireAt;

    @Schema(description = "状态：0 在回收站，其它为业务扩展状态")
    private Integer status;

    @Schema(description = "删除前数据快照（JSON）")
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String snapshotJson;

    @Schema(description = "扩展信息（JSON）")
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String extraJson;

    @Schema(description = "创建时间")
    private OffsetDateTime createTime;
}
