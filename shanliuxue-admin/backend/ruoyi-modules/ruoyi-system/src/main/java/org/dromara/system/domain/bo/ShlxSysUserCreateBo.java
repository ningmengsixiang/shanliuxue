package org.dromara.system.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * API-SYS-USER-CREATE 请求体（API-001-FIELDS-002 §4.2）。
 */
@Data
public class ShlxSysUserCreateBo {

    @NotBlank(message = "username 不能为空")
    @Size(max = 50, message = "username 不能超过 50 个字符")
    private String username;

    @NotBlank(message = "realName 不能为空")
    @Size(max = 50, message = "realName 不能超过 50 个字符")
    private String realName;

    @Size(max = 20, message = "phone 不能超过 20 个字符")
    private String phone;

    @Size(max = 100, message = "email 不能超过 100 个字符")
    private String email;

    @NotEmpty(message = "roleIds 至少需要 1 个角色")
    private List<String> roleIds;

    private Boolean mfaEnabled;

    /** enabled / disabled，默认 enabled */
    private String status;

    /** 初始密码（writeOnly）；不传由系统生成，不返回明文 */
    @Size(min = 8, max = 64, message = "initialPassword 长度需在 8-64 之间")
    private String initialPassword;
}