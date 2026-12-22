package org.dromara.system.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * API-SYS-USER-UPDATE 请求体（API-001-FIELDS-002 §4.4）。
 * 整体保存：realName 必传，其余省略（null）视为不变。
 */
@Data
public class ShlxSysUserUpdateBo {

    @Size(max = 50, message = "username 不能超过 50 个字符")
    private String username;

    @NotBlank(message = "realName 不能为空")
    @Size(max = 50, message = "realName 不能超过 50 个字符")
    private String realName;

    @Size(max = 20, message = "phone 不能超过 20 个字符")
    private String phone;

    @Size(max = 100, message = "email 不能超过 100 个字符")
    private String email;

    /** 若传则全量覆盖绑定角色；空数组=清空 */
    private List<String> roleIds;

    private Boolean mfaEnabled;

    /** enabled / disabled；停用建议走 /disable 以便留痕 */
    private String status;
}