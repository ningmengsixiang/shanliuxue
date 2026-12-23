package org.dromara.common.log.event;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 操作日志事件
 *
 * @author Lion Li
 */

@Data
public class OperLogEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 日志主键
     */
    private Long operId;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 操作模块
     */
    private String title;

    /**
     * 业务类型（0其它 1新增 2修改 3删除）
     */
    private Integer businessType;

    /**
     * 业务类型数组
     */
    private Integer[] businessTypes;

    /**
     * 请求方法
     */
    private String method;

    /**
     * 请求方式
     */
    private String requestMethod;

    /**
     * 操作类别（0其它 1后台用户 2手机端用户）
     */
    private Integer operatorType;

    /**
     * 操作人员
     */
    private String operName;

    /**
     * 部门名称
     */
    private String deptName;

    /**
     * 请求url
     */
    private String operUrl;

    /**
     * 操作地址
     */
    private String operIp;

    /**
     * 操作地点
     */
    private String operLocation;

    /**
     * 请求参数
     */
    private String operParam;

    /**
     * 返回参数
     */
    private String jsonResult;

    /**
     * 操作状态（0正常 1异常）
     */
    private Integer status;

    /**
     * 错误消息
     */
    private String errorMsg;

    /**
     * 操作时间
     */
    private Date operTime;

    /**
     * 消耗时间
     */
    private Long costTime;

    // ------------------------------------------------------------------ I1-05 审计留痕扩展（REQ-ADM-077 / SC-044）

    /**
     * 操作人用户 ID（登录用户 userId）
     */
    private Long operatorId;

    /**
     * 操作模块（@Log.title）
     */
    private String module;

    /**
     * 动作枚举名（@Log.businessType().name()）
     */
    private String action;

    /**
     * 业务对象类型
     */
    private String bizType;

    /**
     * 业务对象 ID
     */
    private Long bizId;

    /**
     * 目标方法权限码（@SaCheckPermission）
     */
    private String permissionCode;

    /**
     * 请求 ID（X-Request-Id，截断 64）
     */
    private String requestId;

    /**
     * 变更前快照 JSON（写入前脱敏，DATA-001 §6.1）
     */
    private String beforeJson;

    /**
     * 变更后快照 JSON（写入前脱敏，DATA-001 §6.1）
     */
    private String afterJson;

    /**
     * 字段级差异 JSON（写入前脱敏，DATA-001 §6.1）
     */
    private String diffJson;

    /**
     * User-Agent（截断 255）
     */
    private String userAgent;

    /**
     * 耗时毫秒（与 costTime 同源）
     */
    private Long durationMs;
}
