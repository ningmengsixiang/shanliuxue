package org.dromara.system.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.tenant.helper.TenantHelper;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 闪留学管理端-内容中心运营后台公共工具（服务方案 / 科研讲座 / 话题 / 搜索热词）：
 * 统一租户、ID/时间/布尔解析、参数校验（40001）、内容版本（content_version）写入与下线。
 */
public final class ShlxContentSupport {

    public static final ZoneOffset CN = ZoneOffset.ofHours(8);
    public static final ObjectMapper JSON = new ObjectMapper();

    private ShlxContentSupport() {
    }

    public static String currentTenant() {
        String tenant = TenantHelper.getTenantId();
        return tenant == null || tenant.isBlank() ? "000000" : tenant;
    }

    public static LocalDateTime now() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
    }

    // ---------------------------------------------------------------- 解析

    public static long parseId(String raw, String label) {
        if (raw == null || !raw.trim().matches("\\d{1,19}")) {
            throw new ServiceException(label + " 必须为数字字符串", 40001);
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            throw new ServiceException(label + " 必须为数字字符串", 40001);
        }
    }

    public static Long parseNullableId(Object raw, String label) {
        if (raw == null) {
            return null;
        }
        String s = String.valueOf(raw).trim();
        if (s.isEmpty()) {
            return null;
        }
        return parseId(s, label);
    }

    public static LocalDateTime parseDateTime(String raw, String label) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(raw.trim()).withOffsetSameInstant(CN).toLocalDateTime();
        } catch (Exception ignored) {
            // try local date-time
        }
        try {
            return LocalDateTime.parse(raw.trim());
        } catch (Exception e) {
            throw new ServiceException(label + " 时间格式不正确（需 ISO 8601）", 40001);
        }
    }

    /** 比较 expectedUpdatedAt 与当前 updatedAt，不一致返回 40902。expected 为空不校验。 */
    public static void checkExpectedUpdatedAt(Object expected, LocalDateTime current) {
        if (expected == null || String.valueOf(expected).isBlank()) {
            return;
        }
        LocalDateTime exp = parseDateTime(String.valueOf(expected), "expectedUpdatedAt");
        if (current == null || !current.truncatedTo(ChronoUnit.MILLIS).equals(exp.truncatedTo(ChronoUnit.MILLIS))) {
            throw new ServiceException("内容已被他人修改，请刷新后重试", 40902);
        }
    }

    public static String iso(LocalDateTime value) {
        return value == null ? null : value.atOffset(CN).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    public static String isoRow(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDateTime ldt) {
            return iso(ldt);
        }
        if (value instanceof java.sql.Timestamp ts) {
            return iso(ts.toLocalDateTime());
        }
        return String.valueOf(value);
    }

    public static Long longVal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer intVal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number n) {
            return n.intValue();
        }
        try {
            return Integer.valueOf(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String strVal(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    // ---------------------------------------------------------------- 请求体字段

    public static String optStr(Map<String, Object> body, String key, String label, int maxLen) {
        Object raw = body.get(key);
        if (raw == null) {
            return null;
        }
        String s = String.valueOf(raw).trim();
        if (s.isEmpty()) {
            return null;
        }
        if (s.length() > maxLen) {
            throw new ServiceException(label + " 不能超过 " + maxLen + " 个字符", 40001);
        }
        return s;
    }

    public static String reqStr(Map<String, Object> body, String key, String label, int maxLen) {
        String s = optStr(body, key, label, maxLen);
        if (s == null) {
            throw new ServiceException(label + " 不能为空", 40001);
        }
        return s;
    }

    public static Boolean optBool(Map<String, Object> body, String key, String label, Boolean defVal) {
        Object raw = body.get(key);
        if (raw == null) {
            return defVal;
        }
        if (raw instanceof Boolean b) {
            return b;
        }
        if (raw instanceof Number n) {
            return n.intValue() != 0;
        }
        String s = String.valueOf(raw).trim().toLowerCase();
        if ("true".equals(s) || "1".equals(s)) {
            return true;
        }
        if ("false".equals(s) || "0".equals(s)) {
            return false;
        }
        throw new ServiceException(label + " 必须为布尔值", 40001);
    }

    public static Integer optInt(Map<String, Object> body, String key, String label, Integer defVal) {
        Object raw = body.get(key);
        if (raw == null) {
            return defVal;
        }
        if (raw instanceof Number n) {
            return n.intValue();
        }
        try {
            return Integer.valueOf(String.valueOf(raw).trim());
        } catch (NumberFormatException e) {
            throw new ServiceException(label + " 必须为整数", 40001);
        }
    }

    public static Integer reqInt(Map<String, Object> body, String key, String label) {
        Integer v = optInt(body, key, label, null);
        if (v == null) {
            throw new ServiceException(label + " 不能为空", 40001);
        }
        return v;
    }

    /** 金额字符串校验（最多 2 位小数，非负）；空返回 null。 */
    public static BigDecimal optDecimal(Map<String, Object> body, String key, String label) {
        Object raw = body.get(key);
        if (raw == null) {
            return null;
        }
        String s = String.valueOf(raw).trim();
        if (s.isEmpty()) {
            return null;
        }
        BigDecimal v;
        try {
            v = new BigDecimal(s);
        } catch (NumberFormatException e) {
            throw new ServiceException(label + " 必须为数字", 40001);
        }
        if (v.signum() < 0) {
            throw new ServiceException(label + " 不能为负数", 40001);
        }
        if (v.scale() > 2) {
            throw new ServiceException(label + " 最多 2 位小数", 40001);
        }
        return v.setScale(2, java.math.RoundingMode.UNNECESSARY);
    }

    public static String decimalStr(Object dbVal) {
        if (dbVal == null) {
            return null;
        }
        BigDecimal v;
        if (dbVal instanceof BigDecimal bd) {
            v = bd;
        } else {
            v = new BigDecimal(String.valueOf(dbVal));
        }
        return v.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    /** 字符串数组（请求体）→ List&lt;String&gt;；null → 空数组。 */
    public static List<String> optStrList(Map<String, Object> body, String key, String label) {
        Object raw = body.get(key);
        if (raw == null) {
            return new ArrayList<>();
        }
        if (!(raw instanceof List<?> list)) {
            throw new ServiceException(label + " 必须为数组", 40001);
        }
        List<String> out = new ArrayList<>();
        for (Object o : list) {
            if (o == null) {
                continue;
            }
            out.add(String.valueOf(o).trim());
        }
        return out;
    }

    /** 解析 DB JSON 列中的字符串/数字数组 → List&lt;String&gt;。 */
    public static List<String> jsonStrList(Object dbVal) {
        List<String> out = new ArrayList<>();
        if (dbVal == null) {
            return out;
        }
        try {
            Object parsed = JSON.readValue(String.valueOf(dbVal), Object.class);
            if (parsed instanceof List<?> list) {
                for (Object o : list) {
                    if (o != null) {
                        out.add(String.valueOf(o));
                    }
                }
            }
        } catch (Exception ignored) {
            // 非法 JSON 按空数组处理
        }
        return out;
    }

    /** ID 字符串数组 → 数值 JSON 数组（与 App 侧读取口径一致：JSON 数字数组）。 */
    public static String idJsonArray(List<String> ids, String label) {
        List<Long> nums = new ArrayList<>();
        for (String s : ids) {
            if (s == null || s.isBlank()) {
                continue;
            }
            nums.add(parseId(s, label));
        }
        return json(nums);
    }

    public static String json(Object value) {
        try {
            return JSON.writeValueAsString(value);
        } catch (Exception e) {
            throw new ServiceException("序列化失败", 500);
        }
    }

    public static Integer page(String raw) {
        if (raw == null || raw.isBlank()) return 1;
        try { return Integer.parseInt(raw.trim()); } catch (Exception e) { throw new ServiceException("page 必须为整数", 40001); }
    }

    public static Integer pageSize(String raw) {
        if (raw == null || raw.isBlank()) return 20;
        try { return Integer.parseInt(raw.trim()); } catch (Exception e) { throw new ServiceException("pageSize 必须为整数", 40001); }
    }

    public static int pageNum(Integer page) {
        int p = page == null ? 1 : page;
        if (p < 1) {
            throw new ServiceException("page 必须 >= 1", 40001);
        }
        return p;
    }

    public static int pageSize(Integer pageSize) {
        int s = pageSize == null ? 20 : pageSize;
        if (s < 1 || s > 100) {
            throw new ServiceException("pageSize 必须在 1-100 之间", 40001);
        }
        return s;
    }

    /** sortOrder：asc / desc，默认 defaultOrder。 */
    public static String order( String sortOrder, String defaultOrder) {
        if (sortOrder == null || sortOrder.isBlank()) {
            return defaultOrder;
        }
        String s = sortOrder.trim().toLowerCase();
        if (!"asc".equals(s) && !"desc".equals(s)) {
            throw new ServiceException("sortOrder 必须为 asc 或 desc", 40001);
        }
        return s;
    }

    public static String like(String keyword) {
        return "%" + keyword.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }

    // ---------------------------------------------------------------- 内容版本

    /** 发布：旧版本 is_current=0，插入新 content_version（version_no 递增）。返回 [versionId, versionNo]。 */
    public static long[] publishVersion(JdbcTemplate jdbc, String tenant, String bizType, long bizId,
                                 Map<String, Object> snapshot, String remark) {
        Integer max = jdbc.queryForObject(
            "select coalesce(max(version_no), 0) from slx_content_version where tenant_id = ? and biz_type = ? and biz_id = ?",
            Integer.class, tenant, bizType, bizId);
        int versionNo = (max == null ? 0 : max) + 1;
        jdbc.update("update slx_content_version set is_current = 0, update_time = now(3) where tenant_id = ? and biz_type = ? and biz_id = ? and is_current = 1",
            tenant, bizType, bizId);
        long versionId = IdWorker.getId();
        jdbc.update("""
                insert into slx_content_version (id, tenant_id, biz_type, biz_id, version_no, snapshot_json, is_current,
                    remark, create_by, create_time, update_by, update_time)
                values (?, ?, ?, ?, ?, ?, 1, ?, ?, now(3), ?, now(3))
                """, versionId, tenant, bizType, bizId, versionNo, json(snapshot), remark,
            LoginHelper.getUserId(), LoginHelper.getUserId());
        return new long[]{versionId, versionNo};
    }

    public static LocalDateTime toLdt(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDateTime ldt) {
            return ldt;
        }
        if (value instanceof java.sql.Timestamp ts) {
            return ts.toLocalDateTime();
        }
        return null;
    }

    public static BigDecimal toDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal bd) {
            return bd;
        }
        return new BigDecimal(String.valueOf(value));
    }

    /** 下线：当前版本 is_current=0。 */
    public static void offlineVersion(JdbcTemplate jdbc, String tenant, String bizType, long bizId) {
        jdbc.update("update slx_content_version set is_current = 0, update_time = now(3) where tenant_id = ? and biz_type = ? and biz_id = ? and is_current = 1",
            tenant, bizType, bizId);
    }
}