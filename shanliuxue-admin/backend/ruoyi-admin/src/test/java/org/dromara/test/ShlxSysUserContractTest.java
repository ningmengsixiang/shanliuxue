package org.dromara.test;

import cn.dev33.satoken.annotation.SaCheckPermission;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.system.controller.system.ShlxSysUserController;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * I1-04 后台账号 6 个 operation 的接口契约静态校验：
 * 权限码 sys:user:view/edit、写操作 @Log + @RepeatSubmit、路径与 HTTP 方法、
 * @Log 排除密码/手机号明文（NFR-006 / D-09）。
 */
@Tag("dev")
class ShlxSysUserContractTest {

    private static final Map<String, String> PERMISSIONS = Map.of(
        "list", "sys:user:view",
        "get", "sys:user:view",
        "create", "sys:user:edit",
        "update", "sys:user:edit",
        "disable", "sys:user:edit",
        "resetPassword", "sys:user:edit"
    );

    private static Method method(String name) {
        return Arrays.stream(ShlxSysUserController.class.getDeclaredMethods())
            .filter(m -> m.getName().equals(name))
            .findFirst()
            .orElseThrow(() -> new AssertionError("missing controller method: " + name));
    }

    @Test
    void sixOperationsExposeExpectedPermissionsPathsAndWriteGuards() {
        RequestMapping base = ShlxSysUserController.class.getAnnotation(RequestMapping.class);
        assertNotNull(base);
        assertEquals("/shlx/sys", base.value()[0]);

        assertEquals(6, Arrays.stream(ShlxSysUserController.class.getDeclaredMethods())
            .filter(m -> m.getAnnotation(SaCheckPermission.class) != null).count());

        for (Map.Entry<String, String> e : PERMISSIONS.entrySet()) {
            Method m = method(e.getKey());
            SaCheckPermission permission = m.getAnnotation(SaCheckPermission.class);
            assertNotNull(permission, e.getKey() + " missing @SaCheckPermission");
            assertEquals(e.getValue(), permission.value()[0], e.getKey() + " permission");
            assertTrue(m.isAnnotationPresent(RepeatSubmit.class) == e.getValue().endsWith(":edit"),
                e.getKey() + " @RepeatSubmit must be on all and only write operations");
            assertTrue(m.isAnnotationPresent(Log.class) == e.getValue().endsWith(":edit"),
                e.getKey() + " @Log must be on all and only write operations");
        }

        assertEquals("/users", method("list").getAnnotation(GetMapping.class).value()[0]);
        assertEquals("/users/{id}", method("get").getAnnotation(GetMapping.class).value()[0]);
        assertEquals("/users", method("create").getAnnotation(PostMapping.class).value()[0]);
        assertEquals("/users/{id}", method("update").getAnnotation(PutMapping.class).value()[0]);
        assertEquals("/users/{id}/disable", method("disable").getAnnotation(PostMapping.class).value()[0]);
        assertEquals("/users/{id}/reset-password",
            method("resetPassword").getAnnotation(PostMapping.class).value()[0]);
    }

    @Test
    void writeOperationsExcludeSecretsAndPhoneFromOperationLog() {
        assertTrue(Arrays.asList(method("create").getAnnotation(Log.class).excludeParamNames())
            .containsAll(Arrays.asList("initialPassword", "phone")));
        assertTrue(Arrays.asList(method("update").getAnnotation(Log.class).excludeParamNames())
            .contains("phone"));
        assertTrue(Arrays.asList(method("resetPassword").getAnnotation(Log.class).excludeParamNames())
            .contains("newPassword"));
    }
}