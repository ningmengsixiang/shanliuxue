package org.dromara.system.domain.vo;

import lombok.Data;

import java.util.Map;

/**
 * 操作日志（审计留痕）列表项（I1-05 / REQ-ADM-077 / SC-044）。
 *
 * <p>字段对齐 API-001-FIELDS-002 §2.20 AuditLogItem；ID 类字段按契约以字符串返回。
 * beforeJson/afterJson/diffJson 为脱敏后的对象（Map），无快照时为 null。</p>
 *
 * <p>与冻结文档的映射差异（见 I1-05 报告“契约/口径缺口”）：文档写的
 * {@code logId←sys_operation_log.id、createdAt←created_at、success←result}，
 * 经 DDL-REVIEW-001 R-07 采纳为模板表 {@code sys_oper_log}，实际映射为
 * {@code oper_id / oper_time / status}（status=0 即成功）。</p>
 */
@Data
public class ShlxAuditLogItemVo {

    /** 日志 ID（sys_oper_log.oper_id） */
    private String logId;

    /** 操作人用户 ID（operator_id）；历史模板日志可能为 null */
    private String operatorId;

    /** 操作人姓名（oper_name） */
    private String operatorName;

    /** 操作模块（@Log.title） */
    private String module;

    /** 动作枚举名（@Log.businessType.name） */
    private String action;

    /** 业务对象类型 */
    private String bizType;

    /** 业务对象 ID */
    private String bizId;

    /** 权限码（@SaCheckPermission） */
    private String permissionCode;

    /** 请求方法 */
    private String requestMethod;

    /** 请求路径（oper_url） */
    private String requestPath;

    /** 请求 ID（X-Request-Id） */
    private String requestId;

    /** 变更前快照（脱敏后对象） */
    private Map<String, Object> beforeJson;

    /** 变更后快照（脱敏后对象） */
    private Map<String, Object> afterJson;

    /** 字段级差异（脱敏后对象） */
    private Map<String, Object> diffJson;

    /** 操作 IP */
    private String ip;

    /** User-Agent */
    private String userAgent;

    /** 是否成功：status=0 为 true，其余为 false */
    private Boolean success;

    /** 错误信息 */
    private String errorMsg;

    /** 耗时毫秒（duration_ms，缺省回退 cost_time，再缺省为 0） */
    private Long durationMs;

    /** 操作时间（oper_time，ISO-8601） */
    private String createdAt;
}
