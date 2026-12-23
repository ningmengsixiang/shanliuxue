package org.dromara.system.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * API-SYS-USER-RESET-PASSWORD 请求体（API-001-FIELDS-002 §4.6）。
 */
@Data
public class ShlxSysUserResetPasswordBo {

    @NotBlank(message = "newPassword 不能为空")
    @Size(min = 8, max = 64, message = "newPassword 长度需在 8-64 之间")
    private String newPassword;

    /** 下次登录强制改密，默认 true */
    private Boolean forceChangeOnNextLogin;

    /** 重置原因，≤255 */
    @Size(max = 255, message = "reason 不能超过 255 个字符")
    private String reason;
}