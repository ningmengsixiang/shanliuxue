package org.dromara.system.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * API-SYS-USER-DISABLE 响应（API-001-FIELDS-002 §4.5）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShlxSysUserDisableVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String userId;

    private String status;

    private Integer sessionVersion;

    private String disabledAt;
}