package org.dromara.system.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 后台账号列表项（API-001-FIELDS-002 §2.13 SysUserItem）。
 */
@Data
public class ShlxSysUserItemVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String userId;

    /** sys_user.user_name */
    private String username;

    /** sys_user.nick_name */
    private String realName;

    /** sys_user.phone_mask；存量明文 phonenumber 仅回掩码 */
    private String phoneMasked;

    private String email;

    /** enabled / disabled（模板 status 0/1 映射） */
    private String status;

    private Boolean mfaEnabled;

    private List<ShlxRoleBriefVo> roles = new ArrayList<>();

    private String lastLoginAt;

    private String createdAt;

    private String updatedAt;
}