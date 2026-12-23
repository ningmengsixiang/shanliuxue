package org.dromara.common.log.context;

import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * 审计快照上下文（I1-05 / REQ-ADM-077 / SC-044）。
 *
 * <p>由 Shlx 业务服务在写操作前后把业务对象类型、ID 与变更前后快照写入当前线程；
 * {@code LogAspect} 在同一请求线程内读取、脱敏并序列化到 {@code OperLogEvent}，
 * 随后在 finally 中 {@link #clear()}。异步落库的是已序列化的事件字段，不依赖本 ThreadLocal。</p>
 *
 * <p>脱敏口径（DATA-001 §6.1）：键名命中密码/手机号/证件号/银行卡/邮箱等敏感模式时，
 * 非空且尚未掩码（不含 {@code *}）的字符串值统一替换为 {@code ***}；嵌套 Map 递归处理。
 * 已由业务层掩码的值（如 {@code 138****5678}）保留，避免二次掩码丢失可读性。
 * 密码等字段业务层可不放入快照；本类仅为最后一道防线，不替代 {@code @Log(excludeParamNames)}。</p>
 *
 * @author shanliuxue
 */
public final class AuditLogContext {

    /**
     * 敏感键名片段（小写包含匹配）。
     */
    private static final Set<String> SENSITIVE_KEY_PARTS = Set.of(
        "password", "passwd", "pwd", "secret", "token", "apikey", "api_key",
        "phone", "mobile", "tel", "idcard", "id_no", "idno", "cert_no", "certno",
        "bank", "cardno", "card_no", "account_no", "email", "mail"
    );

    /**
     * 已掩码值标记：业务层产出的掩码串包含 {@code *}，不再覆盖。
     */
    private static final String MASKED_MARK = "*";

    private static final ThreadLocal<AuditSnapshot> HOLDER = new ThreadLocal<>();

    private AuditLogContext() {
    }

    /**
     * 记录一次业务变更快照（before/after 为 null 时按空 Map 处理）。
     *
     * @param bizType 业务对象类型，如 sys_user / sys_dict_type / sys_config
     * @param bizId   业务对象 ID；批量变更（如系统参数）无单一 ID 时为 null
     * @param before  变更前快照（字段名 -> 值），创建场景为 null
     * @param after   变更后快照（字段名 -> 值），删除/失败场景可为 null
     */
    public static void record(String bizType, Long bizId, Map<String, Object> before, Map<String, Object> after) {
        AuditSnapshot snapshot = new AuditSnapshot();
        snapshot.setBizType(bizType);
        snapshot.setBizId(bizId);
        Map<String, Object> safeBefore = maskMap(before);
        Map<String, Object> safeAfter = maskMap(after);
        snapshot.setBefore(safeBefore.isEmpty() ? null : safeBefore);
        snapshot.setAfter(safeAfter.isEmpty() ? null : safeAfter);
        Map<String, Object> diff = diff(safeBefore, safeAfter);
        snapshot.setDiff(diff.isEmpty() ? null : diff);
        HOLDER.set(snapshot);
    }

    /**
     * 仅设置业务对象类型与 ID（用于变更前快照尚不可得的场景；快照可随后补充）。
     */
    public static void setBiz(String bizType, Long bizId) {
        AuditSnapshot snapshot = HOLDER.get();
        if (snapshot == null) {
            snapshot = new AuditSnapshot();
            HOLDER.set(snapshot);
        }
        snapshot.setBizType(bizType);
        snapshot.setBizId(bizId);
    }

    /**
     * 当前线程的审计快照；无则 null。
     */
    public static AuditSnapshot get() {
        return HOLDER.get();
    }

    /**
     * 清理当前线程上下文（LogAspect finally 必须调用）。
     */
    public static void clear() {
        HOLDER.remove();
    }

    /**
     * 计算字段级差异：仅保留 before/after 不一致的键，值结构为 {@code {before, after}}。
     * 创建场景 before 为空，所有 after 字段的 before 为 null。
     */
    public static Map<String, Object> diff(Map<String, Object> before, Map<String, Object> after) {
        Map<String, Object> oldMap = before == null ? Map.of() : before;
        Map<String, Object> newMap = after == null ? Map.of() : after;
        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : newMap.entrySet()) {
            Object oldVal = oldMap.get(e.getKey());
            Object newVal = e.getValue();
            if (!java.util.Objects.equals(oldVal, newVal)) {
                Map<String, Object> change = new LinkedHashMap<>(2);
                change.put("before", oldVal);
                change.put("after", newVal);
                result.put(e.getKey(), change);
            }
        }
        // 变更后缺失但变更前存在的键（如清空字段）
        for (Map.Entry<String, Object> e : oldMap.entrySet()) {
            if (!newMap.containsKey(e.getKey())) {
                Map<String, Object> change = new LinkedHashMap<>(2);
                change.put("before", e.getValue());
                change.put("after", null);
                result.put(e.getKey(), change);
            }
        }
        return result;
    }

    /**
     * 递归脱敏 Map：敏感键的原始字符串值替换为 {@code ***}；嵌套 Map/List 递归。
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> maskMap(Map<String, ?> source) {
        if (source == null) {
            return new LinkedHashMap<>();
        }
        Map<String, Object> result = new LinkedHashMap<>();
        for (Map.Entry<String, ?> e : source.entrySet()) {
            result.put(e.getKey(), maskValue(e.getKey(), e.getValue()));
        }
        return result;
    }

    /**
     * 对单个值脱敏。
     */
    @SuppressWarnings("unchecked")
    public static Object maskValue(String key, Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Map<?, ?> map) {
            return maskMap((Map<String, ?>) map);
        }
        if (value instanceof Iterable<?> iterable) {
            java.util.List<Object> list = new java.util.ArrayList<>();
            for (Object item : iterable) {
                list.add(maskValue(key, item));
            }
            return list;
        }
        if (key != null && isSensitiveKey(key) && value instanceof String text) {
            if (text.isEmpty() || text.contains(MASKED_MARK)) {
                // 空串或业务层已掩码（如 138****5678）：保留，避免二次掩码。
                return text;
            }
            return "***";
        }
        return value;
    }

    private static boolean isSensitiveKey(String key) {
        String lower = key.toLowerCase();
        for (String part : SENSITIVE_KEY_PARTS) {
            if (lower.contains(part)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 一次操作的审计快照。
     */
    @Data
    public static class AuditSnapshot {
        /**
         * 业务对象类型。
         */
        private String bizType;

        /**
         * 业务对象 ID。
         */
        private Long bizId;

        /**
         * 变更前快照（已脱敏）。
         */
        private Map<String, Object> before;

        /**
         * 变更后快照（已脱敏）。
         */
        private Map<String, Object> after;

        /**
         * 字段级差异（已脱敏）。
         */
        private Map<String, Object> diff;
    }
}
