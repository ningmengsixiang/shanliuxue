package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * App「我的选校」服务（API-APP-SCHOOL-001..005）。
 *
 * <p>持久化于 {@code slx_app_school_choice}（DATA-001-DDL-002 0.2.0 §4.12 表 3）：
 * 同一用户同一院校唯一，上限 20，档位 tier = SPRINT/CORE/SAFETY。加入选校不会自动收藏。</p>
 */
@Service
@RequiredArgsConstructor
public class AppSchoolService {

    private static final String TENANT = "000000";
    private static final Set<String> TIERS = Set.of("SPRINT", "CORE", "SAFETY");
    private static final int MAX_CHOICES = 20;

    private final JdbcTemplate jdbc;
    private final AppContentService contentService;

    // ---------------------------------------------------------------- API-APP-SCHOOL-001

    /** 我的选校列表（游标=offset；只列已发布院校；总数 total 为全部选校数）。 */
    public Map<String, Object> list(long userId, String cursor, Integer limit) {
        requireStudent(userId);
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        Integer total = jdbc.queryForObject(
            "select count(*) from slx_app_school_choice sc join slx_university u on u.id = sc.university_id "
                + "and u.tenant_id = sc.tenant_id and u.status = 'published' where sc.tenant_id = ? and sc.user_id = ?",
            Integer.class, TENANT, userId);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select sc.id as item_id, sc.university_id, sc.tier, sc.create_time as added_at from slx_app_school_choice sc "
                + "join slx_university u on u.id = sc.university_id and u.tenant_id = sc.tenant_id and u.status = 'published' "
                + "where sc.tenant_id = ? and sc.user_id = ? order by sc.create_time desc, sc.id desc limit ? offset ?",
            TENANT, userId, size, offset);
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = toItem(row);
            if (item != null) {
                items.add(item);
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("total", total == null ? 0 : total);
        return out;
    }

    // ---------------------------------------------------------------- API-APP-SCHOOL-002

    /** 添加院校到我的选校（上限 20 → 42215；已存在幂等返回现有条目，带 tier 时顺带更新档位）。 */
    public Map<String, Object> add(long userId, Map<String, Object> body) {
        requireStudent(userId);
        Long universityId = AppView.longVal(body.get("universityId"));
        if (universityId == null) {
            throw new ServiceException("请选择院校", 400);
        }
        String tier = parseTier(body.get("tier"), false);
        if (contentService.universitySummaryById(universityId) == null) {
            throw new ServiceException("院校不存在或已下架", 404);
        }
        List<Map<String, Object>> existing = jdbc.queryForList(
            "select id as item_id, university_id, tier, create_time as added_at from slx_app_school_choice "
                + "where tenant_id = ? and user_id = ? and university_id = ?", TENANT, userId, universityId);
        if (!existing.isEmpty()) {
            Map<String, Object> row = existing.get(0);
            if (tier != null && !tier.equals(AppView.upper(row.get("tier")))) {
                jdbc.update("update slx_app_school_choice set tier = ?, update_time = now(3) where tenant_id = ? and id = ?",
                    tier, TENANT, row.get("item_id"));
                row.put("tier", tier);
            }
            return toItem(row);
        }
        Integer count = jdbc.queryForObject(
            "select count(*) from slx_app_school_choice where tenant_id = ? and user_id = ?", Integer.class, TENANT, userId);
        if (count != null && count >= MAX_CHOICES) {
            throw new ServiceException("选校数量已达上限（20）", 42215);
        }
        long id = IdWorker.getId();
        jdbc.update("insert into slx_app_school_choice (id, tenant_id, user_id, university_id, tier, sort_no, create_time, update_time, create_by, update_by) "
                + "values (?, ?, ?, ?, ?, null, now(3), now(3), ?, ?)",
            id, TENANT, userId, universityId, tier, userId, userId);
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("item_id", id);
        row.put("university_id", universityId);
        row.put("tier", tier);
        row.put("added_at", java.time.LocalDateTime.now());
        return toItem(row);
    }

    // ---------------------------------------------------------------- API-APP-SCHOOL-003

    /** 设置选校标签（冲刺/核心/保底；tier 传 null 表示清空档位）。 */
    public Map<String, Object> updateTier(long userId, String itemIdRaw, Map<String, Object> body) {
        requireStudent(userId);
        Long itemId = AppView.longVal(itemIdRaw);
        if (itemId == null) {
            throw new ServiceException("选校项不存在", 404);
        }
        if (!body.containsKey("tier")) {
            throw new ServiceException("请选择选校标签", 400);
        }
        String tier = parseTier(body.get("tier"), true);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id as item_id, university_id, tier, create_time as added_at from slx_app_school_choice "
                + "where tenant_id = ? and id = ? and user_id = ?", TENANT, itemId, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("选校项不存在", 404);
        }
        jdbc.update("update slx_app_school_choice set tier = ?, update_time = now(3) where tenant_id = ? and id = ?",
            tier, TENANT, itemId);
        Map<String, Object> row = rows.get(0);
        row.put("tier", tier);
        return toItem(row);
    }

    // ---------------------------------------------------------------- API-APP-SCHOOL-004

    /** 删除我的选校。 */
    public Map<String, Object> remove(long userId, String itemIdRaw) {
        requireStudent(userId);
        Long itemId = AppView.longVal(itemIdRaw);
        if (itemId == null) {
            throw new ServiceException("选校项不存在", 404);
        }
        int n = jdbc.update("delete from slx_app_school_choice where tenant_id = ? and id = ? and user_id = ?",
            TENANT, itemId, userId);
        if (n == 0) {
            throw new ServiceException("选校项不存在", 404);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "已删除选校");
        return out;
    }

    // ---------------------------------------------------------------- API-APP-SCHOOL-005

    /** 两所院校对比（固定 2 所；均为本人选校项；不累加院校浏览量）。 */
    public Map<String, Object> compare(long userId, String leftItemIdRaw, String rightItemIdRaw) {
        requireStudent(userId);
        Long leftId = AppView.longVal(leftItemIdRaw);
        Long rightId = AppView.longVal(rightItemIdRaw);
        if (leftId == null || rightId == null) {
            throw new ServiceException("请选择两所院校进行对比", 400);
        }
        if (leftId.equals(rightId)) {
            throw new ServiceException("请选择两所不同的院校进行对比", 400);
        }
        Map<String, Object> leftChoice = mine(userId, leftId);
        Map<String, Object> rightChoice = mine(userId, rightId);
        if (leftChoice == null || rightChoice == null) {
            throw new ServiceException("选校项不存在", 404);
        }
        Map<String, Object> left = safeDetail(AppView.longVal(leftChoice.get("university_id")));
        Map<String, Object> right = safeDetail(AppView.longVal(rightChoice.get("university_id")));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("left", left);
        out.put("right", right);
        out.put("rows", compareRows(left, right));
        return out;
    }

    // ---------------------------------------------------------------- 内部

    private Map<String, Object> mine(long userId, long itemId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, university_id, tier, create_time as added_at from slx_app_school_choice "
                + "where tenant_id = ? and id = ? and user_id = ?", TENANT, itemId, userId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private Map<String, Object> safeDetail(Long universityId) {
        if (universityId == null) {
            return null;
        }
        try {
            return contentService.universityDetailForCompare(universityId);
        } catch (ServiceException e) {
            return null;
        }
    }

    /** 由选校行 + 院校摘要拼装 SchoolListItem；院校已下架时返回 null。 */
    private Map<String, Object> toItem(Map<String, Object> row) {
        long universityId = AppView.longVal(row.get("university_id"));
        Map<String, Object> summary = contentService.universitySummaryById(universityId);
        if (summary == null) {
            return null;
        }
        Integer chosen = jdbc.queryForObject(
            "select count(*) from slx_app_school_choice where tenant_id = ? and university_id = ?", Integer.class, TENANT, universityId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("itemId", String.valueOf(AppView.longVal(row.get("item_id"))));
        out.put("universityId", String.valueOf(universityId));
        out.put("nameZh", summary.get("nameZh"));
        out.put("nameEn", summary.get("nameEn"));
        out.put("logoUrl", summary.get("logoUrl"));
        out.put("country", summary.get("country"));
        out.put("tier", parseTierOrNull(row.get("tier")));
        out.put("worldRank", summary.get("worldRank"));
        out.put("regionRank", summary.get("regionRank"));
        out.put("chosenCount", chosen == null ? 0 : chosen);
        out.put("addedAt", AppView.iso(row.get("added_at")));
        return out;
    }

    /** 对比行：录取率、总花费、学费、住宿费、生活费、世界排名、地区排名；缺失为 null（客户端显示「—」）。 */
    private List<Map<String, Object>> compareRows(Map<String, Object> left, Map<String, Object> right) {
        Map<String, Object> l = admission(left);
        Map<String, Object> r = admission(right);
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(row("worldRank", "世界排名",
            left == null ? null : AppView.intVal(left.get("worldRank")),
            right == null ? null : AppView.intVal(right.get("worldRank"))));
        rows.add(row("regionRank", "地区排名",
            left == null ? null : AppView.intVal(left.get("regionRank")),
            right == null ? null : AppView.intVal(right.get("regionRank"))));
        rows.add(row("acceptanceRate", "录取率", rate(l), rate(r)));
        rows.add(row("totalCostUsd", "总花费（美元/年）", moneyRange(l, "totalCostMinUsd", "totalCostMaxUsd"), moneyRange(r, "totalCostMinUsd", "totalCostMaxUsd")));
        rows.add(row("tuitionUsd", "学费（美元/年）", moneyRange(l, "tuitionMinUsd", "tuitionMaxUsd"), moneyRange(r, "tuitionMinUsd", "tuitionMaxUsd")));
        rows.add(row("accommodationUsd", "住宿费（美元/年）", moneyRange(l, "accommodationMinUsd", "accommodationMaxUsd"), moneyRange(r, "accommodationMinUsd", "accommodationMaxUsd")));
        rows.add(row("livingUsd", "生活费（美元/年）", moneyRange(l, "livingMinUsd", "livingMaxUsd"), moneyRange(r, "livingMinUsd", "livingMaxUsd")));
        return rows;
    }

    private Map<String, Object> row(String key, String label, Object leftValue, Object rightValue) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("key", key);
        out.put("label", label);
        out.put("leftValue", leftValue);
        out.put("rightValue", rightValue);
        return out;
    }

    /** 取硕士招生面板；缺失时退到本科，再退到第一条。 */
    @SuppressWarnings("unchecked")
    private Map<String, Object> admission(Map<String, Object> detail) {
        if (detail == null) {
            return null;
        }
        Object raw = detail.get("admission");
        if (!(raw instanceof Map<?, ?> map) || map.isEmpty()) {
            return null;
        }
        Map<String, Object> adm = (Map<String, Object>) map;
        Object master = adm.get("MASTER");
        if (master instanceof Map<?, ?> m && !m.isEmpty()) {
            return (Map<String, Object>) m;
        }
        Object bachelor = adm.get("BACHELOR");
        if (bachelor instanceof Map<?, ?> b && !b.isEmpty()) {
            return (Map<String, Object>) b;
        }
        for (Object value : adm.values()) {
            if (value instanceof Map<?, ?> v && !v.isEmpty()) {
                return (Map<String, Object>) v;
            }
        }
        return null;
    }

    private String rate(Map<String, Object> profile) {
        if (profile == null) {
            return null;
        }
        String min = percent(profile.get("acceptanceRateMin"));
        String max = percent(profile.get("acceptanceRateMax"));
        return range(min, max);
    }

    private String percent(Object value) {
        if (value == null) {
            return null;
        }
        try {
            BigDecimal p = new BigDecimal(String.valueOf(value)).multiply(BigDecimal.valueOf(100));
            return p.stripTrailingZeros().toPlainString() + "%";
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String moneyRange(Map<String, Object> profile, String minKey, String maxKey) {
        if (profile == null) {
            return null;
        }
        return range(number(profile.get(minKey)), number(profile.get(maxKey)));
    }

    private String number(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(String.valueOf(value)).stripTrailingZeros().toPlainString();
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String range(String min, String max) {
        if (min == null && max == null) {
            return null;
        }
        if (min != null && max != null) {
            return min.equals(max) ? min : min + "-" + max;
        }
        return min != null ? min : max;
    }

    private String parseTier(Object raw, boolean nullable) {
        if (raw == null || String.valueOf(raw).isBlank() || "null".equals(String.valueOf(raw))) {
            if (nullable) {
                return null;
            }
            return null;
        }
        String tier = AppView.upper(raw);
        if (!TIERS.contains(tier)) {
            throw new ServiceException("选校档位仅支持 SPRINT/CORE/SAFETY", 400);
        }
        return tier;
    }

    private String parseTierOrNull(Object raw) {
        if (raw == null) {
            return null;
        }
        String tier = AppView.upper(raw);
        return tier == null || tier.isBlank() ? null : tier;
    }

    private void requireStudent(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select identity, status from slx_app_user where tenant_id = ? and id = ?", TENANT, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在或已注销", 401);
        }
        String identity = AppView.upper(rows.get(0).get("identity"));
        if (identity == null || identity.isBlank() || "EDUCATOR".equals(identity)) {
            throw new ServiceException("请先选择学生身份", 40311);
        }
    }

    private static int normalizeLimit(Integer limit) {
        if (limit == null) {
            return 20;
        }
        return Math.max(1, Math.min(limit, 50));
    }

    private static int parseCursor(String cursor) {
        if (cursor == null || cursor.isBlank()) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(cursor.trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}