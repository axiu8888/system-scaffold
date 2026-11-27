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
@TableName(value = "sys_recycle_archive", autoResultMap = true)
@Schema(description = "回收站归档记录")
public class SysRecycleArchive implements Serializable {

    @Schema(description = "归档记录 ID")
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    @Schema(description = "原回收站记录 ID")
    private String recycleBinId;

    @Schema(description = "原数据表名")
    private String tableName;

    @Schema(description = "原记录主键 ID")
    private String recordId;

    @Schema(description = "原记录显示名称")
    private String recordName;

    @Schema(description = "所属机构 ID")
    private String orgId;

    @Schema(description = "级联分组标识")
    private String cascadeGroup;

    @Schema(description = "删除人用户 ID")
    private String deletedBy;

    @Schema(description = "删除人姓名")
    private String deletedByName;

    @Schema(description = "原删除时间")
    private OffsetDateTime deletedAt;

    @Schema(description = "归档时间")
    private OffsetDateTime archivedAt;

    @Schema(description = "数据快照（JSON）")
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String snapshotJson;

    @Schema(description = "扩展信息（JSON）")
    @TableField(typeHandler = JsonbTypeHandler.class)
    private String extraJson;

    @Schema(description = "从归档还原的时间；未还原为空")
    private OffsetDateTime restoredAt;

    @Schema(description = "从归档还原操作人")
    private String restoredBy;
}
