package org.dromara.system.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Map;

/**
 * API-SYS-DICT-ITEM-CREATE 请求体（API-001-FIELDS-002 §5.7）。
 */
@Data
public class ShlxDictItemCreateBo {

    @NotBlank(message = "dictId 不能为空")
    @Pattern(regexp = "^[0-9]+$", message = "dictId 必须为数字字符串")
    private String dictId;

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
}
