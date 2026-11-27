package com.hsrg.scaffold.common.base;

import com.baomidou.mybatisplus.annotation.TableLogic;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "支持逻辑删除的实体基类")
public abstract class BaseLogicEntity extends BaseEntity {

    @Schema(description = "逻辑删除标记：0 未删除，1 已删除")
    @TableLogic
    private Integer delFlag;
}
