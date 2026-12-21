package org.dromara.system.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Map;

/**
 * API-SYS-DICT-ITEM-UPDATE 请求体（API-001-FIELDS-002 §5.6）。
 * dictId 不可修改；若请求体携带 dictId 且与当前所属字典不同则拒绝。
 */
@Data
public class ShlxDictItemUpdateBo {

    @NotBlank(message = "itemKey 不能为空")
    @Size(max = 50, message = "itemKey 不能超过 50 个字符")
    private String itemKey;

    @NotBlank(message = "itemValue 不能为空")
    @Size(max = 100, message = "itemValue 不能超过 100 个字符")
    private String itemValue;

    private Integer sort;

    @Pattern(regexp = "enabled|disabled", message = "status 只能为 enabled 或 disabled")
    private String status;

    private Map<String, Object> extJson;

    /** 仅用于“不可改 dictId”校验：省略或等于当前 dictId 允许，否则拒绝。 */
    @Pattern(regexp = "^[0-9]+$", message = "dictId 必须为数字字符串")
    private String dictId;
}
