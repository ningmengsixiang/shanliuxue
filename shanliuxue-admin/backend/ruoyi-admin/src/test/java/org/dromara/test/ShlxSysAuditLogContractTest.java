package org.dromara.test;

import cn.dev33.satoken.annotation.SaCheckPermission;
import org.dromara.system.controller.system.ShlxSysAuditLogController;
import org.dromara.system.domain.vo.ShlxAuditLogItemVo;
import org.dromara.system.service.ShlxSysAuditLogService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * I1-05 操作日志（审计留痕）接口契约静态校验（REQ-ADM-077 / SC-044 / TC-044）。
 *
 * <p>覆盖：路径与 GET 方法、权限码 sys:audit:view、AuditLogItem 20 个字段齐备，
 * 以及“不存在删除/修改日志端点”的不可变约束（DATA-001 §6.2）。</p>
 */
@Tag("dev")
class ShlxSysAuditLogContractTest {

    /** API-001-FIELDS-002 §2.20 AuditLogItem 全部字段。 */
    private static final Set<String> AUDIT_ITEM_FIELDS = Set.of(
        "logId", "operatorId", "operatorName", "module", "action", "bizType", "bizId",
        "permissionCode", "requestMethod", "requestPath", "requestId",
        "beforeJson", "afterJson", "diffJson", "ip", "userAgent", "success",
        "errorMsg", "durationMs", "createdAt"
    );

    @Test
    void listEndpointExposesExpectedPathAndPermission() throws Exception {
        RequestMapping base = ShlxSysAuditLogController.class.getAnnotation(RequestMapping.class);
        assertNotNull(base);
        assertEquals("/shlx/sys/audit-logs", base.value()[0]);

        Method list = Arrays.stream(ShlxSysAuditLogController.class.getDeclaredMethods())
            .filter(m -> "list".equals(m.getName()))
            .findFirst()
            .orElseThrow(() -> new AssertionError("missing list method"));

        assertNotNull(list.getAnnotation(GetMapping.class), "list 必须是 GET");
        SaCheckPermission permission = list.getAnnotation(SaCheckPermission.class);
        assertNotNull(permission, "list 必须标注 @SaCheckPermission");
        assertEquals("sys:audit:view", permission.value()[0]);
    }

    @Test
    void noWriteOrDeleteOrUpdateEndpointsExist() {
        Method[] methods = ShlxSysAuditLogController.class.getDeclaredMethods();
        for (Method m : methods) {
            assertFalse(m.isAnnotationPresent(PostMapping.class),
                "审计日志只读，不允许 POST：" + m.getName());
            assertFalse(m.isAnnotationPresent(PutMapping.class),
                "审计日志只读，不允许 PUT：" + m.getName());
            assertFalse(m.isAnnotationPresent(DeleteMapping.class),
                "审计日志不可删除，不允许 DELETE：" + m.getName());
            assertFalse(m.isAnnotationPresent(PatchMapping.class),
                "审计日志只读，不允许 PATCH：" + m.getName());

            String name = m.getName().toLowerCase();
            assertFalse(name.contains("delete") || name.contains("remove") || name.contains("clean")
                    || name.contains("update") || name.contains("edit") || name.contains("create")
                    || name.contains("add") || name.contains("export"),
                "不得出现删除/修改/导出日志的方法：" + m.getName());
        }

        // Service 层同样不得暴露写/删/清方法（DATA-001 §6.2）。
        for (Method m : ShlxSysAuditLogService.class.getDeclaredMethods()) {
            String name = m.getName().toLowerCase();
            assertFalse(name.contains("delete") || name.contains("remove") || name.contains("clean")
                    || name.contains("update") || name.contains("save") || name.contains("insert")
                    || name.contains("create"),
                "审计 Service 不得提供写方法：" + m.getName());
        }
    }

    @Test
    void auditLogItemHasAllTwentyContractFields() {
        Set<String> actual = Arrays.stream(ShlxAuditLogItemVo.class.getDeclaredFields())
            .map(Field::getName)
            .collect(Collectors.toSet());
        for (String expected : AUDIT_ITEM_FIELDS) {
            assertTrue(actual.contains(expected), "AuditLogItem 缺少字段：" + expected);
        }
        assertEquals(AUDIT_ITEM_FIELDS.size(), actual.size(),
            "AuditLogItem 字段数应为 20，实际：" + actual);
    }
}
