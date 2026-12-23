package org.dromara.system.domain.bo;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * API-SYS-USER-DISABLE 请求体（API-001-FIELDS-002 §4.5）。
 */
@Data
public class ShlxSysUserDisableBo {

    /** 停用原因，≤255（记操作日志） */
    @Size(max = 255, message = "reason 不能超过 255 个字符")
    private String reason;
}