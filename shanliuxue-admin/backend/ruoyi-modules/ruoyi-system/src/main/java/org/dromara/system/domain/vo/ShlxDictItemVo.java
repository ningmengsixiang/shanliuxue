package org.dromara.system.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 闪留学字典项响应（API-001-FIELDS-002 §2.19 DictItemDetail）。
 */
@Data
public class ShlxDictItemVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String dictItemId;

    private String dictId;

    /** 所属字典类型 code（派生） */
    private String dictCode;

    /** 所属字典类型 name（派生） */
    private String dictName;

    /** sys_dict_data.dict_value */
    private String itemKey;

    /** sys_dict_data.dict_label */
    private String itemValue;

    private Integer sort;

    private String status;

    /** JSON object，解析自 sys_dict_data.ext_json；可为 null。 */
    private Object extJson;

    private String createdAt;

    private String updatedAt;
}
