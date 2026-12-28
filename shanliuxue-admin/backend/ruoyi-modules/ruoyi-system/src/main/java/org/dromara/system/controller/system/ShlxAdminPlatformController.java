package org.dromara.system.controller.system;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.system.service.ShlxAdminPlatformService;
import org.dromara.system.service.ShlxContentSupport;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** 管理端消息/协议/App配置/数据分析/系统管理接口（API-001 message-*、config-*、analytics-*、sys-*）。 */
@RestController
@RequestMapping("/shlx")
@RequiredArgsConstructor
public class ShlxAdminPlatformController {

    private final ShlxAdminPlatformService svc;

    @SaCheckPermission("message:template:view")
    @GetMapping("/message-templates")
    public TableDataInfo<Map<String, Object>> msgTplList(@RequestParam Map<String, String> q) { return svc.msgTplList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("message:template:edit")
    @PostMapping("/message-templates")
    public R<Map<String, Object>> msgTplCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.msgTplCreate(body)); }
    @SaCheckPermission("message:template:view")
    @GetMapping("/message-templates/{id}")
    public R<Map<String, Object>> msgTplGet(@PathVariable String id) { return R.ok(svc.msgTplGet(id)); }
    @SaCheckPermission("message:template:edit")
    @PutMapping("/message-templates/{id}")
    public R<Map<String, Object>> msgTplUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.msgTplUpdate(id, body)); }
    @SaCheckPermission("message:template:edit")
    @PostMapping("/message-templates/{id}/publish")
    public R<Map<String, Object>> msgTplPublish(@PathVariable String id) { return R.ok(svc.msgTplPublish(id)); }

    @SaCheckPermission("message:push:view")
    @GetMapping("/push-tasks")
    public TableDataInfo<Map<String, Object>> pushList(@RequestParam Map<String, String> q) { return svc.pushList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("message:push:edit")
    @PostMapping("/push-tasks")
    public R<Map<String, Object>> pushCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.pushCreate(body)); }
    @SaCheckPermission("message:push:view")
    @GetMapping("/push-tasks/{id}")
    public R<Map<String, Object>> pushGet(@PathVariable String id) { return R.ok(svc.pushGet(id)); }
    @SaCheckPermission("message:push:edit")
    @PostMapping("/push-tasks/{id}/send")
    public R<Map<String, Object>> pushSend(@PathVariable String id) { return R.ok(svc.pushSend(id)); }
    @SaCheckPermission("message:push:edit")
    @PostMapping("/push-tasks/{id}/cancel")
    public R<Map<String, Object>> pushCancel(@PathVariable String id) { return R.ok(svc.pushCancel(id)); }
    @SaCheckPermission("message:record:view")
    @GetMapping("/message-records")
    public TableDataInfo<Map<String, Object>> msgRecordList(@RequestParam Map<String, String> q) { return svc.msgRecordList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }

    @SaCheckPermission("message:cs:view")
    @GetMapping("/customer-service/config")
    public R<Map<String, Object>> csGet() { return R.ok(svc.csGet()); }
    @SaCheckPermission("message:cs:edit")
    @PutMapping("/customer-service/config")
    public R<Map<String, Object>> csSave(@RequestBody Map<String, Object> body) { return R.ok(svc.csSave(body)); }

    @SaCheckPermission("message:agreement:view")
    @GetMapping("/agreements")
    public TableDataInfo<Map<String, Object>> agreementList(@RequestParam Map<String, String> q) { return svc.agreementList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("message:agreement:edit")
    @PostMapping("/agreements")
    public R<Map<String, Object>> agreementCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.agreementCreate(body)); }
    @SaCheckPermission("message:agreement:edit")
    @PostMapping("/agreements/{id}/publish")
    public R<Map<String, Object>> agreementPublish(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) { return R.ok(svc.agreementPublish(id, body)); }

    @SaCheckPermission("config:home:view")
    @GetMapping("/app-config/home/{identity}")
    public R<Map<String, Object>> homeGet(@PathVariable String identity) { return R.ok(svc.homeGet(identity)); }
    @SaCheckPermission("config:home:edit")
    @PutMapping("/app-config/home/{identity}")
    public R<Map<String, Object>> homeUpdate(@PathVariable String identity, @RequestBody Map<String, Object> body) { return R.ok(svc.homeUpdate(identity, body)); }
    @SaCheckPermission("config:home:publish")
    @PostMapping("/app-config/home/{identity}/publish")
    public R<Map<String, Object>> homePublish(@PathVariable String identity, @RequestBody Map<String, Object> body) { return R.ok(svc.homePublish(identity, body)); }
    @SaCheckPermission("config:home:view")
    @GetMapping("/app-config/home/{identity}/versions")
    public TableDataInfo<Map<String, Object>> homeVersions(@PathVariable String identity, @RequestParam Map<String, String> q) { return svc.homeVersions(identity, q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("config:home:publish")
    @PostMapping("/app-config/home/{identity}/rollback")
    public R<Map<String, Object>> homeRollback(@PathVariable String identity, @RequestBody Map<String, Object> body) { return R.ok(svc.homeRollback(identity, body)); }
    @SaCheckPermission("config:search:view")
    @GetMapping("/app-config/search")
    public R<Map<String, Object>> searchGet() { return R.ok(svc.searchGet()); }
    @SaCheckPermission("config:search:edit")
    @PutMapping("/app-config/search")
    public R<Map<String, Object>> searchUpdate(@RequestBody Map<String, Object> body) { return R.ok(svc.searchUpdate(body)); }
    @SaCheckPermission("config:switch:view")
    @GetMapping("/app-config/switches")
    public R<Map<String, Object>> switchesGet() { return R.ok(svc.switchesGet()); }
    @SaCheckPermission("config:switch:edit")
    @PutMapping("/app-config/switches")
    public R<Map<String, Object>> switchesUpdate(@RequestBody Map<String, Object> body) { return R.ok(svc.switchesUpdate(body)); }
    @SaCheckPermission("config:invite:view")
    @GetMapping("/app-config/invite")
    public R<Map<String, Object>> inviteGet() { return R.ok(svc.inviteGet()); }
    @SaCheckPermission("config:invite:edit")
    @PutMapping("/app-config/invite")
    public R<Map<String, Object>> inviteUpdate(@RequestBody Map<String, Object> body) { return R.ok(svc.inviteUpdate(body)); }
    @SaCheckPermission("config:about:view")
    @GetMapping("/app-config/about")
    public R<Map<String, Object>> aboutGet() { return R.ok(svc.aboutGet()); }
    @SaCheckPermission("config:about:edit")
    @PutMapping("/app-config/about")
    public R<Map<String, Object>> aboutUpdate(@RequestBody Map<String, Object> body) { return R.ok(svc.aboutUpdate(body)); }

    @SaCheckPermission("analytics:view")
    @GetMapping("/analytics/overview")
    public R<Map<String, Object>> analyticsOverview(@RequestParam Map<String, String> q) { return R.ok(svc.analyticsOverview(q)); }
    @SaCheckPermission("analytics:view")
    @GetMapping("/analytics/users")
    public R<Map<String, Object>> analyticsUsers(@RequestParam Map<String, String> q) { return R.ok(svc.analyticsUsers(q)); }
    @SaCheckPermission("analytics:view")
    @GetMapping("/analytics/content")
    public R<Map<String, Object>> analyticsContent(@RequestParam Map<String, String> q) { return R.ok(svc.analyticsContent(q)); }
    @SaCheckPermission("analytics:view")
    @GetMapping("/analytics/appointments")
    public R<Map<String, Object>> analyticsAppointments(@RequestParam Map<String, String> q) { return R.ok(svc.analyticsAppointments(q)); }
    @SaCheckPermission("analytics:view")
    @GetMapping("/analytics/trade")
    public R<Map<String, Object>> analyticsTrade(@RequestParam Map<String, String> q) { return R.ok(svc.analyticsTrade(q)); }
    @SaCheckPermission("analytics:view")
    @GetMapping("/analytics/community")
    public R<Map<String, Object>> analyticsCommunity(@RequestParam Map<String, String> q) { return R.ok(svc.analyticsCommunity(q)); }
    @SaCheckPermission("analytics:view")
    @GetMapping("/analytics/remittance")
    public R<Map<String, Object>> analyticsRemittance(@RequestParam Map<String, String> q) { return R.ok(svc.analyticsRemittance(q)); }
    @SaCheckPermission("analytics:view")
    @GetMapping("/analytics/teachers")
    public R<Map<String, Object>> analyticsTeachers(@RequestParam Map<String, String> q) { return R.ok(svc.analyticsTeachers(q)); }
    @SaCheckPermission("analytics:view")
    @GetMapping("/analytics/metric-definitions")
    public TableDataInfo<Map<String, Object>> metricDefinitions(@RequestParam Map<String, String> q) { return svc.metricDefinitions(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("analytics:export")
    @PostMapping("/analytics/exports")
    public R<Map<String, Object>> analyticsExportCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.analyticsExportCreate(body)); }

    @SaCheckPermission("sys:role:view")
    @GetMapping("/sys/roles")
    public TableDataInfo<Map<String, Object>> roleList(@RequestParam Map<String, String> q) { return svc.sysRoleList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("sys:role:edit")
    @PostMapping("/sys/roles")
    public R<Map<String, Object>> roleCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.sysRoleCreate(body)); }
    @SaCheckPermission("sys:role:view")
    @GetMapping("/sys/roles/{id}")
    public R<Map<String, Object>> roleGet(@PathVariable String id) { return R.ok(svc.sysRoleGet(id)); }
    @SaCheckPermission("sys:role:edit")
    @PutMapping("/sys/roles/{id}")
    public R<Map<String, Object>> roleUpdate(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.sysRoleUpdate(id, body)); }
    @SaCheckPermission("sys:role:edit")
    @PutMapping("/sys/roles/{id}/permissions")
    public R<Map<String, Object>> rolePermissions(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.sysRolePermissionsUpdate(id, body)); }
    @SaCheckPermission("sys:permission:view")
    @GetMapping("/sys/permissions")
    public TableDataInfo<Map<String, Object>> permissionList(@RequestParam Map<String, String> q) { return svc.sysPermissionList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("sys:log:view")
    @GetMapping("/sys/login-logs")
    public TableDataInfo<Map<String, Object>> loginLogs(@RequestParam Map<String, String> q) { return svc.loginLogList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("sys:log:view")
    @GetMapping("/sys/sensitive-access-logs")
    public TableDataInfo<Map<String, Object>> sensitiveLogs(@RequestParam Map<String, String> q) { return svc.sensitiveLogList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("sys:export:view")
    @GetMapping("/sys/export-tasks")
    public TableDataInfo<Map<String, Object>> exportTaskList(@RequestParam Map<String, String> q) { return svc.exportTaskList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("sys:export:view")
    @PostMapping("/sys/export-tasks")
    public R<Map<String, Object>> exportTaskCreate(@RequestBody Map<String, Object> body) { return R.ok(svc.exportTaskCreate(body)); }
    @SaCheckPermission("sys:export:view")
    @GetMapping("/sys/export-tasks/{id}/download")
    public R<Map<String, Object>> exportTaskDownload(@PathVariable String id) { return R.ok(svc.exportTaskDownload(id)); }
    @SaCheckPermission("sys:export:approve")
    @PostMapping("/sys/export-tasks/{id}/approve")
    public R<Map<String, Object>> exportTaskApprove(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) { return R.ok(svc.exportTaskApprove(id, body)); }
    @SaCheckPermission("sys:export:approve")
    @PostMapping("/sys/export-tasks/{id}/reject")
    public R<Map<String, Object>> exportTaskReject(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) { return R.ok(svc.exportTaskReject(id, body)); }
    @SaCheckPermission("sys:approval:view")
    @GetMapping("/sys/approvals")
    public TableDataInfo<Map<String, Object>> approvalList(@RequestParam Map<String, String> q) { return svc.approvalList(q, ShlxContentSupport.page(q.get("page")), ShlxContentSupport.pageSize(q.get("pageSize"))); }
    @SaCheckPermission("sys:approval:approve")
    @PostMapping("/sys/approvals/{id}/decision")
    public R<Map<String, Object>> approvalDecision(@PathVariable String id, @RequestBody Map<String, Object> body) { return R.ok(svc.approvalDecision(id, body)); }
}
