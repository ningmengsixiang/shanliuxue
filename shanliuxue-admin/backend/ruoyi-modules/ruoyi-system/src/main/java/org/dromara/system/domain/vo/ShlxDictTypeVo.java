package org.dromara.system.domain.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 闪留学数据字典类型响应（API-001-FIELDS-002 §2.18 DictTypeItem）。
 * GET /shlx/sys/dicts/{id} 额外返回 items（按 sort 升序）。
 */
@Data
public class ShlxDictTypeVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String dictId;

    /** sys_dict_type.dict_type */
    private String code;

    /** sys_dict_type.dict_name */
    private String name;

    /** enabled / disabled；存量 NULL 兼容读作 enabled */
    private String status;

    private String remark;

    /** 字典项数量（派生） */
    private Integer itemCount;

    private String createdAt;

    private String updatedAt;

    /** 仅 GET 字典类型详情返回；list/create/update 不返回该键。 */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<ShlxDictItemVo> items;
}
