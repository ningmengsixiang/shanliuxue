package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppDeviceService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 推送设备接口：API-APP-MSG-005/006。
 */
@RestController
@RequestMapping("/app/devices")
@RequiredArgsConstructor
public class AppDeviceController {

    private final AppDeviceService deviceService;

    /** API-APP-MSG-005 注册推送设备。 */
    @PostMapping
    public R<Map<String, Object>> register(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(deviceService.register(userId, body));
    }

    /** API-APP-MSG-006 解绑推送设备。 */
    @DeleteMapping("/{deviceId}")
    public R<Map<String, Object>> unregister(@PathVariable("deviceId") String deviceId, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(deviceService.unregister(userId, deviceId));
    }
}