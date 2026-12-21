package org.dromara.system.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * API-SYS-DICT-UPDATE 请求体（API-001-FIELDS-002 §5.4）。
 * code 不是可修改字段；若请求体携带 code 且与当前值不同则拒绝。
 */
@Data
public class ShlxDictTypeUpdateBo {

    @NotBlank(message = "字典名称不能为空")
    @Size(max = 100, message = "字典名称不能超过 100 个字符")
    private String name;

    @Pattern(regexp = "enabled|disabled", message = "status 只能为 enabled 或 disabled")
    private String status;

    @Size(max = 255, message = "remark 不能超过 255 个字符")
    private String remark;

    /** 仅用于“不可改 code”校验：省略或等于当前 code 允许，否则拒绝。 */
    @Size(max = 50, message = "字典 code 不能超过 50 个字符")
    private String code;
}
