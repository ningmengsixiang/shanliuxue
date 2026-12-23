package org.dromara.system.domain.bo;

import org.dromara.common.log.event.OperLogEvent;
import org.dromara.system.domain.SysOperLog;
import io.github.linpeilie.annotations.AutoMapper;
import io.github.linpeilie.annotations.AutoMappers;
import lombok.Data;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志记录业务对象 sys_oper_log
 *
 * @author Michelle.Chung
 * @date 2023-02-07
 */

@Data
@AutoMappers({
    @AutoMapper(target = SysOperLog.class, reverseConvertGenerate = false),
    @AutoMapper(target = OperLogEvent.class)
})
public class SysOperLogBo {

    /**
     * 日志主键
     */
    private Long operId;

    /**
     * 租户编号
     */
    private String tenantId;

    /**
     * 模块标题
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
     * 方法名称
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
     * 请求URL
     */
    private String operUrl;

    /**
     * 主机地址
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
     * 操作人用户 ID
     */
    private Long operatorId;

    /**
     * 操作模块
     */
    private String module;

    /**
     * 动作枚举名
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
     * 权限码
     */
    private String permissionCode;

    /**
     * 请求 ID
     */
    private String requestId;

    /**
     * 变更前快照 JSON
     */
    private String beforeJson;

    /**
     * 变更后快照 JSON
     */
    private String afterJson;

    /**
     * 字段级差异 JSON
     */
    private String diffJson;

    /**
     * User-Agent
     */
    private String userAgent;

    /**
     * 耗时毫秒
     */
    private Long durationMs;

    /**
     * 请求参数
     */
    private Map<String, Object> params = new HashMap<>();

}
