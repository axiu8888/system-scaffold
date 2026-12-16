package com.hsrg.system.modules.system.dto;

import com.hsrg.system.modules.system.entity.SysDictItem;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 字典项查询结果：字典项列表 + 该字典的默认项信息。
 *
 * <p>前端用它渲染下拉框；{@code useDefault} 为 true 时，
 * {@code defaultValue} 就是新建表单应当预填的默认值。</p>
 */
@Data
@Schema(description = "字典项及默认项")
public class DictItemsVO {

    @Schema(description = "启用的字典项列表")
    private List<SysDictItem> items;

    @Schema(description = "是否启用默认项")
    private Boolean useDefault = false;

    @Schema(description = "默认字典项 ID")
    private String defaultItemId;

    @Schema(description = "默认项的存库值；未启用或未设置时为 null")
    private String defaultValue;

    @Schema(description = "默认项的显示文本；未启用或未设置时为 null")
    private String defaultText;

    public static DictItemsVO of(List<SysDictItem> items, boolean useDefault,
                                 String defaultItemId, String defaultValue, String defaultText) {
        DictItemsVO vo = new DictItemsVO();
        vo.setItems(items);
        vo.setUseDefault(useDefault);
        vo.setDefaultItemId(defaultItemId);
        vo.setDefaultValue(defaultValue);
        vo.setDefaultText(defaultText);
        return vo;
    }
}
