package org.dromara.shlxapp.service;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.auth.AppAuthService;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * App 协议、关于我们、邀请配置服务：API-APP-LEGAL-001/002/003、API-APP-ABOUT-001、API-APP-INVITE-001。
 *
 * <p>数据来源：协议 = slx_agreement（status=published）；关于我们 = slx_app_config_version（config_type=about，最新
 * published）+ slx_customer_service_config 兜底；邀请配置 = slx_app_config_version（config_type=invite，最新 published）
 * + 功能开关 invite_friend，未配置或不在活动期即不开放。</p>
 */
@Service
@RequiredArgsConstructor
public class AppLegalService {

    private static final String TENANT = "000000";

    private final JdbcTemplate jdbc;
    private final AppAuthService authService;

    /** API-APP-LEGAL-001：当前生效协议列表。 */
    public Map<String, Object> listAgreements() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", authService.loadPublishedAgreements());
        return out;
    }

    /** API-APP-LEGAL-002：协议详情（agreementCode 为 slx_agreement.id 字符串）。 */
    public Map<String, Object> agreementDetail(String agreementCode) {
        if (agreementCode == null || agreementCode.isBlank()) {
            throw new ServiceException("协议不存在", 404);
        }
        long id;
        try {
            id = Long.parseLong(agreementCode.trim());
        } catch (NumberFormatException e) {
            throw new ServiceException("协议不存在", 404);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, type, version, effective_at, content_rich from slx_agreement "
                + "where tenant_id = ? and id = ? and status = 'published'", TENANT, id);
        if (rows.isEmpty()) {
            throw new ServiceException("协议不存在", 404);
        }
        Map<String, Object> row = rows.get(0);
        Map<String, Object> out = new LinkedHashMap<>(authService.agreementSummary(row));
        out.put("contentMarkdown", row.get("content_rich") == null ? "" : AppView.str(row.get("content_rich")));
        return out;
    }

    /** API-APP-LEGAL-003：登录态记录协议同意（幂等 upsert）。 */
    public Map<String, Object> recordConsents(long userId, List<String> agreementVersionIds, String clientIp, String userAgent) {
        authService.recordConsents(userId, agreementVersionIds, clientIp, userAgent);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "协议同意已记录");
        return out;
    }

    /** API-APP-ABOUT-001：关于我们（版本号、客服电话、工作时间、当前生效协议）。 */
    public Map<String, Object> about() {
        Map<String, Object> config = latestPublishedConfig("about");
        String appVersion = config == null ? null : AppView.str(config.get("appVersion"));
        if (appVersion == null || appVersion.isBlank()) {
            appVersion = "1.0.0";
        }
        Integer versionCode = config == null ? null : AppView.intVal(config.get("versionCode"));
        if (versionCode == null) {
            versionCode = parseVersionCode(appVersion);
        }
        String phone = config == null ? null : AppView.str(config.get("servicePhone"));
        String workHours = config == null ? null : AppView.str(config.get("workHours"));
        if (phone == null || phone.isBlank() || workHours == null || workHours.isBlank()) {
            List<Map<String, Object>> cs = jdbc.queryForList(
                "select phone, work_hours from slx_customer_service_config where tenant_id = ? and status = 'enabled' "
                    + "order by id limit 1", TENANT);
            if (!cs.isEmpty()) {
                if (phone == null || phone.isBlank()) {
                    phone = AppView.str(cs.get(0).get("phone"));
                }
                if (workHours == null || workHours.isBlank()) {
                    workHours = AppView.str(cs.get(0).get("work_hours"));
                }
            }
        }
        List<Map<String, Object>> agreements;
        List<String> configuredIds = config == null ? new ArrayList<>() : AppView.stringList(config.get("agreementVersionIds"));
        if (configuredIds.isEmpty()) {
            agreements = authService.loadPublishedAgreements();
        } else {
            agreements = new ArrayList<>();
            for (Map<String, Object> item : authService.loadPublishedAgreements()) {
                if (configuredIds.contains(AppView.str(item.get("agreementCode")))) {
                    agreements.add(item);
                }
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("versionName", appVersion);
        out.put("versionCode", versionCode);
        out.put("customerServicePhone", blankToNull(phone));
        out.put("workingHours", blankToNull(workHours));
        out.put("agreements", agreements);
        return out;
    }

    /** API-APP-INVITE-001：邀请好友活动配置；未配置、开关关闭或超出活动时间返回 enabled=false。 */
    public Map<String, Object> invitationConfig() {
        Map<String, Object> config = latestPublishedConfig("invite");
        Map<String, Object> out = new LinkedHashMap<>();
        if (config == null) {
            out.put("enabled", false);
            out.put("title", "邀请好友");
            out.put("description", "");
            out.put("couponAmount", null);
            out.put("rules", new ArrayList<>());
            out.put("expiresAt", null);
            return out;
        }
        boolean enabled = isTrue(config.get("enabled"));
        Boolean switchOn = authService.loadFeatureSwitches().get("invite_friend");
        if (switchOn != null && !switchOn) {
            enabled = false;
        }
        OffsetDateTime now = OffsetDateTime.now(AppView.CN);
        OffsetDateTime startAt = parseOffset(config.get("startAt"));
        OffsetDateTime endAt = parseOffset(config.get("endAt"));
        if (enabled && startAt != null && now.isBefore(startAt)) {
            enabled = false;
        }
        if (enabled && endAt != null && now.isAfter(endAt)) {
            enabled = false;
        }
        String title = AppView.str(config.get("title"));
        if (title == null || title.isBlank()) {
            title = "邀请好友";
        }
        String description = AppView.str(config.get("cashbackText"));
        if (description == null || description.isBlank()) {
            description = AppView.str(config.get("description"));
        }
        out.put("enabled", enabled);
        out.put("title", title);
        out.put("description", description == null ? "" : description);
        out.put("couponAmount", formatAmount(config.get("couponAmount")));
        out.put("rules", toStringList(config.get("rules")));
        out.put("expiresAt", endAt == null ? null : endAt.format(java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME));
        return out;
    }

    /** 读取指定 config_type 最新 published 版本的 config_json。 */
    private Map<String, Object> latestPublishedConfig(String configType) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select config_json from slx_app_config_version where tenant_id = ? and config_type = ? and status = 'published' "
                + "order by version_no desc, id desc limit 1", TENANT, configType);
        if (rows.isEmpty()) {
            return null;
        }
        Object raw = rows.get(0).get("config_json");
        if (raw == null) {
            return null;
        }
        return AppView.map(raw);
    }

    private static OffsetDateTime parseOffset(Object value) {
        if (value == null || String.valueOf(value).isBlank()) {
            return null;
        }
        String text = String.valueOf(value).trim();
        try {
            return OffsetDateTime.parse(text);
        } catch (Exception ignored) {
            // 尝试本地时间
        }
        try {
            return LocalDateTime.parse(text.replace(' ', 'T')).atOffset(AppView.CN);
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean isTrue(Object value) {
        if (value instanceof Boolean b) {
            return b;
        }
        return value != null && ("true".equalsIgnoreCase(String.valueOf(value).trim()) || "1".equals(String.valueOf(value).trim()));
    }

    private static String formatAmount(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(text).setScale(2, RoundingMode.HALF_UP).toPlainString();
        } catch (NumberFormatException e) {
            return text;
        }
    }

    private static List<String> toStringList(Object value) {
        List<String> out = new ArrayList<>();
        if (value == null) {
            return out;
        }
        if (value instanceof List<?> list) {
            for (Object item : list) {
                if (item != null && !String.valueOf(item).isBlank()) {
                    out.add(String.valueOf(item).trim());
                }
            }
            return out;
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return out;
        }
        if (text.startsWith("[")) {
            List<String> parsed = AppView.stringList(text);
            if (!parsed.isEmpty()) {
                return parsed;
            }
        }
        for (String line : text.split("\\r?\\n")) {
            if (!line.isBlank()) {
                out.add(line.trim());
            }
        }
        return out;
    }

    /** "1.2.3" → 10203（major*10000 + minor*100 + patch）；解析失败返回 10000。 */
    static int parseVersionCode(String versionName) {
        try {
            String[] parts = versionName.split("\\.");
            int major = Integer.parseInt(parts[0].replaceAll("\\D", ""));
            int minor = parts.length > 1 ? Integer.parseInt(parts[1].replaceAll("\\D", "")) : 0;
            int patch = parts.length > 2 ? Integer.parseInt(parts[2].replaceAll("\\D", "")) : 0;
            return major * 10000 + minor * 100 + patch;
        } catch (RuntimeException e) {
            return 10000;
        }
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}