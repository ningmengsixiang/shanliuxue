package org.dromara.test;

import cn.dev33.satoken.annotation.SaCheckPermission;
import org.dromara.common.idempotent.annotation.RepeatSubmit;
import org.dromara.common.log.annotation.Log;
import org.dromara.system.controller.system.ShlxSysDictController;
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
 * I1-03 数据字典 7 个 operation 的接口契约静态校验：
 * 权限码 sys:dict:view/edit、写操作 @Log + @RepeatSubmit、路径与 HTTP 方法。
 */
@Tag("dev")
class ShlxSysDictContractTest {

    private static final Map<String, String> PERMISSIONS = Map.of(
        "list", "sys:dict:view",
        "get", "sys:dict:view",
        "getItem", "sys:dict:view",
        "create", "sys:dict:edit",
        "update", "sys:dict:edit",
        "updateItem", "sys:dict:edit",
        "createItem", "sys:dict:edit"
    );

    private static Method method(String name) {
        return Arrays.stream(ShlxSysDictController.class.getDeclaredMethods())
            .filter(m -> m.getName().equals(name))
            .findFirst()
            .orElseThrow(() -> new AssertionError("missing controller method: " + name));
    }

    @Test
    void sevenOperationsExposeExpectedPermissionsPathsAndWriteGuards() throws Exception {
        RequestMapping base = ShlxSysDictController.class.getAnnotation(RequestMapping.class);
        assertNotNull(base);
        assertEquals("/shlx/sys", base.value()[0]);

        assertEquals(7, Arrays.stream(ShlxSysDictController.class.getDeclaredMethods())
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

        assertEquals("/dicts", method("list").getAnnotation(GetMapping.class).value()[0]);
        assertEquals("/dicts/{id}", method("get").getAnnotation(GetMapping.class).value()[0]);
        assertEquals("/dict-items/{id}", method("getItem").getAnnotation(GetMapping.class).value()[0]);
        assertEquals("/dicts", method("create").getAnnotation(PostMapping.class).value()[0]);
        assertEquals("/dicts/{id}", method("update").getAnnotation(PutMapping.class).value()[0]);
        assertEquals("/dict-items", method("createItem").getAnnotation(PostMapping.class).value()[0]);
        assertEquals("/dict-items/{id}", method("updateItem").getAnnotation(PutMapping.class).value()[0]);
    }
}
