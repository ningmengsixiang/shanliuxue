package org.dromara.system.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * API-SYS-USER-RESET-PASSWORD 响应（API-001-FIELDS-002 §4.6）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShlxSysUserResetPasswordVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String userId;

    private String resetAt;

    private Integer sessionVersion;

    private Boolean forceChangeOnNextLogin;
}