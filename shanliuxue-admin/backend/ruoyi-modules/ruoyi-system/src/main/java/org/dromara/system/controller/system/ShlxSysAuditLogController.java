package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.domain.vo.ShlxAuditLogItemVo;
import org.dromara.system.service.ShlxSysAuditLogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 操作日志（审计留痕）查询接口（I1-05 / REQ-ADM-077 / SC-044 / TC-044）。
 *
 * <p>仅提供只读分页查询；不提供任何新增、修改、删除、清空日志的端点（DATA-001 §6.2）。
 * 权限码 {@code sys:audit:view}（菜单 3034，I1-02 已种子化）。</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/shlx/sys/audit-logs")
public class ShlxSysAuditLogController {

    private final ShlxSysAuditLogService auditLogService;

    /**
     * GET /shlx/sys/audit-logs：按 API-001-FIELDS-002 §6.1 过滤、分页、排序。
     */
    @SaCheckPermission("sys:audit:view")
    @GetMapping
    public TableDataInfo<ShlxAuditLogItemVo> list(
        @RequestParam(required = false) String operatorId,
        @RequestParam(required = false) String operatorName,
        @RequestParam(required = false) String module,
        @RequestParam(required = false) String action,
        @RequestParam(required = false) String bizType,
        @RequestParam(required = false) String bizId,
        @RequestParam(required = false) String permissionCode,
        @RequestParam(required = false) String requestId,
        @RequestParam(required = false) String success,
        @RequestParam(required = false) String createdAtFrom,
        @RequestParam(required = false) String createdAtTo,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String page,
        @RequestParam(required = false) String pageSize,
        @RequestParam(required = false) String sortBy,
        @RequestParam(required = false) String sortOrder) {
        return auditLogService.queryPage(operatorId, operatorName, module, action, bizType, bizId,
            permissionCode, requestId, success, createdAtFrom, createdAtTo, keyword,
            page, pageSize, sortBy, sortOrder);
    }
}
