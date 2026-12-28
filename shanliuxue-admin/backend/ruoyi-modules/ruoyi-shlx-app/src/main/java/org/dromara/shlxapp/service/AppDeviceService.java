package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * App 推送设备服务：API-APP-MSG-005/006（slx_app_device_token，push_token 租户内唯一）。
 */
@Service
@RequiredArgsConstructor
public class AppDeviceService {

    private static final String TENANT = "000000";
    private static final Set<String> PLATFORMS = Set.of("IOS", "ANDROID");

    private final JdbcTemplate jdbc;

    /** API-APP-MSG-005：注册/刷新推送设备（同 pushToken 幂等更新并置 ACTIVE）。 */
    public Map<String, Object> register(long userId, Map<String, Object> body) {
        String platform = AppView.upper(body.get("platform"));
        if (platform == null || !PLATFORMS.contains(platform)) {
            throw new ServiceException("platform 仅支持 IOS 或 ANDROID", 400);
        }
        String pushToken = body.get("pushToken") == null ? "" : String.valueOf(body.get("pushToken")).trim();
        if (pushToken.isEmpty()) {
            throw new ServiceException("pushToken 不能为空", 400);
        }
        if (pushToken.length() > 255) {
            throw new ServiceException("pushToken 过长", 400);
        }
        String appVersion = body.get("appVersion") == null ? null : trim(String.valueOf(body.get("appVersion")), 50);
        String deviceModel = body.get("deviceModel") == null ? null : trim(String.valueOf(body.get("deviceModel")), 100);
        String clientDeviceId = body.get("deviceId") == null ? null : trim(String.valueOf(body.get("deviceId")), 64);

        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, create_time from slx_app_device_token where tenant_id = ? and push_token = ? limit 1", TENANT, pushToken);
        long deviceId;
        String createdAt;
        if (rows.isEmpty()) {
            deviceId = IdWorker.getId();
            jdbc.update("""
                    insert into slx_app_device_token (id, tenant_id, user_id, platform, push_token, device_id, device_model,
                        app_version, status, last_active_at, create_time, update_time)
                    values (?, ?, ?, ?, ?, ?, ?, ?, 'ACTIVE', now(3), now(3), now(3))
                    """, deviceId, TENANT, userId, platform, pushToken, clientDeviceId, deviceModel, appVersion);
            createdAt = AppView.iso(LocalDateTime.now());
        } else {
            Map<String, Object> row = rows.get(0);
            deviceId = AppView.longVal(row.get("id"));
            jdbc.update("""
                    update slx_app_device_token set user_id = ?, platform = ?, device_id = coalesce(?, device_id),
                        device_model = coalesce(?, device_model), app_version = coalesce(?, app_version),
                        status = 'ACTIVE', last_active_at = now(3), update_time = now(3)
                    where tenant_id = ? and id = ?
                    """, userId, platform, clientDeviceId, deviceModel, appVersion, TENANT, deviceId);
            createdAt = AppView.iso(row.get("create_time"));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("deviceId", String.valueOf(deviceId));
        out.put("platform", platform);
        out.put("createdAt", createdAt);
        return out;
    }

    /** API-APP-MSG-006：解绑/失效推送设备（置 INVALID）。 */
    public Map<String, Object> unregister(long userId, String deviceIdRaw) {
        Long deviceId = AppView.longVal(deviceIdRaw);
        if (deviceId == null) {
            throw new ServiceException("设备不存在", 404);
        }
        Integer n = jdbc.queryForObject(
            "select count(*) from slx_app_device_token where tenant_id = ? and id = ? and user_id = ?",
            Integer.class, TENANT, deviceId, userId);
        if (n == null || n == 0) {
            throw new ServiceException("设备不存在", 404);
        }
        jdbc.update("update slx_app_device_token set status = 'INVALID', update_time = now(3) where tenant_id = ? and id = ?",
            TENANT, deviceId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "设备已解绑");
        return out;
    }

    private static String trim(String value, int max) {
        if (value == null) {
            return null;
        }
        return value.length() > max ? value.substring(0, max) : value;
    }
}