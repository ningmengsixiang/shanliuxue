package org.dromara.system.service;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.log.context.AuditLogContext;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 闪留学系统参数（REQ-ADM-080 / API-SYS-PARAM-GET,UPDATE）。
 * 参数种子见 sys_config(config_id 101-112)；本类只暴露白名单内的闪留学参数。
 */
@Service
@RequiredArgsConstructor
public class ShlxSystemParamService {

    public static final List<String> PARAM_KEYS = List.of(
        "appointment_response_hours",
        "appointment_escalate_hours",
        "order_pay_timeout_minutes",
        "order_auto_confirm_days",
        "order_auto_review_days",
        "push_daily_limit",
        "login_fail_lock_count",
        "login_fail_lock_minutes",
        "export_max_rows",
        "remittance_recheck_threshold",
        "remittance_review_sla_workdays",
        "ai_daily_cost_alert"
    );

    public static final Set<String> PARAM_KEY_SET = Set.copyOf(PARAM_KEYS);

    private final ISysConfigService configService;

    /** 读取白名单内的所有系统参数（缺失或空值按空字符串返回）。 */
    public Map<String, String> readAll() {
        Map<String, String> result = new LinkedHashMap<>();
        for (String key : PARAM_KEYS) {
            String value = configService.selectConfigByKey(key);
            result.put(key, value == null ? "" : value.trim());
        }
        return result;
    }

    /** 读取单个参数，空值返回空字符串。 */
    public String getValue(String key) {
        requireAllowedKey(key);
        String value = configService.selectConfigByKey(key);
        return value == null ? "" : value.trim();
    }

    /** 读取正整数参数；参数未配置或非法时抛业务异常，避免使用错误阈值静默计算。 */
    public long getRequiredPositiveLong(String key) {
        String value = getValue(key);
        if (value.isBlank()) {
            throw new ServiceException("系统参数未配置：" + key);
        }
        try {
            long n = Long.parseLong(value);
            if (n <= 0) {
                throw new ServiceException("系统参数必须为正整数：" + key);
            }
            return n;
        } catch (NumberFormatException e) {
            throw new ServiceException("系统参数不是合法整数：" + key);
        }
    }

    /**
     * 批量更新白名单内参数：先全量校验，再逐项写 configService。
     * 空字符串仅允许 ai_daily_cost_alert（未配置=不告警）；其余必须为非负整数。
     */
    public void updateAll(Map<String, String> items) {
        if (items == null || items.isEmpty()) {
            throw new ServiceException("系统参数不能为空");
        }
        for (Map.Entry<String, String> e : items.entrySet()) {
            requireAllowedKey(e.getKey());
            String v = e.getValue() == null ? "" : e.getValue().trim();
            if (v.length() > 500) {
                throw new ServiceException("系统参数值过长：" + e.getKey());
            }
            if (v.isEmpty()) {
                if (!"ai_daily_cost_alert".equals(e.getKey())) {
                    throw new ServiceException("系统参数不能为空：" + e.getKey());
                }
                continue;
            }
            try {
                long n = Long.parseLong(v);
                if (n < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                throw new ServiceException("系统参数必须为非负整数：" + e.getKey());
            }
        }
        // I1-05：写入前记录每个请求参数的旧值（批量更新无单一 bizId，bizType=sys_config，差异按 configKey 展开）。
        Map<String, Object> before = new LinkedHashMap<>();
        for (String key : items.keySet()) {
            String oldValue = configService.selectConfigByKey(key);
            before.put(key, oldValue == null ? "" : oldValue.trim());
        }
        for (Map.Entry<String, String> e : items.entrySet()) {
            String v = e.getValue() == null ? "" : e.getValue().trim();
            org.dromara.system.domain.bo.SysConfigBo bo = new org.dromara.system.domain.bo.SysConfigBo();
            bo.setConfigKey(e.getKey());
            bo.setConfigValue(v);
            configService.updateConfig(bo);
        }
        Map<String, Object> after = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : items.entrySet()) {
            after.put(e.getKey(), e.getValue() == null ? "" : e.getValue().trim());
        }
        AuditLogContext.record("sys_config", null, before, after);
    }

    private void requireAllowedKey(String key) {
        if (key == null || !PARAM_KEY_SET.contains(key)) {
            throw new ServiceException("非法的系统参数键：" + key);
        }
    }
}