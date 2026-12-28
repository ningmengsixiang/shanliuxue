package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * App 积分与签到服务：API-APP-POINTS-001..004。
 *
 * <p>7 日签到奖励默认 +1/+1/+3/+6/+8/+10/+20（REQ-APP-060），读取 slx_points_rule（rule_type=CHECKIN，
 * rule_key=day_1..day_7，status=enabled），未配置时回退默认值；每日任务读取 slx_points_rule（rule_type=TASK，
 * config_json.metric 决定进度口径：favorite/follow_teacher/school_choice），未配置时回退默认三项任务。
 * 积分变动同时写 slx_points_ledger（change_type：sign_in / task），同一任务当日仅发放一次
 * （slx_user_task_progress uk + rewarded_at，BDD SC-074/SC-075）。</p>
 */
@Service
@RequiredArgsConstructor
public class AppPointsService {

    private static final String TENANT = "000000";
    private static final int[] DEFAULT_CHECKIN_REWARDS = {1, 1, 3, 6, 8, 10, 20};
    private static final List<Map<String, Object>> DEFAULT_TASKS = List.of(
        defaultTask("favorite", "收藏一所院校", 1, "favorite"),
        defaultTask("follow_teacher", "关注一位名师", 1, "follow_teacher"),
        defaultTask("school_choice", "添加选校方案", 2, "school_choice"));

    private final JdbcTemplate jdbc;

    // ---------------------------------------------------------------- POINTS-001

    /** API-APP-POINTS-001：我的积分概览（余额、连续签到、7 日奖励状态、每日任务）。 */
    public Map<String, Object> summary(long userId) {
        int[] balanceAndFrozen = balanceAndFrozen(userId);
        int balance = balanceAndFrozen[0];
        int frozen = balanceAndFrozen[1];

        LocalDate today = LocalDate.now();
        CheckinState state = checkinState(userId, today);

        int[] rewards = loadCheckinRewards();
        List<Map<String, Object>> rewardList = new ArrayList<>();
        for (int day = 1; day <= 7; day++) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("day", day);
            item.put("points", rewards[day - 1]);
            String st;
            if (state.todayCheckedIn) {
                st = day <= state.cycleDay ? "CLAIMED" : "PENDING";
            } else {
                st = day < state.nextDay ? "CLAIMED" : (day == state.nextDay ? "TODAY" : "PENDING");
            }
            item.put("state", st);
            rewardList.add(item);
        }

        List<Map<String, Object>> tasks = new ArrayList<>();
        LocalDateTime dayStart = today.atStartOfDay();
        for (Map<String, Object> rule : loadTaskRules()) {
            String taskKey = AppView.str(rule.get("task_key"));
            int target = AppView.intVal(rule.get("target")) == null ? 1 : Math.max(1, AppView.intVal(rule.get("target")));
            int rawProgress = taskProgress(userId, AppView.str(rule.get("metric")), dayStart);
            int progress = Math.min(rawProgress, target);
            boolean completed = rawProgress >= target;
            Map<String, Object> prog = progressRow(userId, taskKey, today);
            boolean claimed = prog != null && prog.get("rewarded_at") != null;
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("taskId", taskKey);
            item.put("title", AppView.str(rule.get("name")));
            item.put("rewardPoints", AppView.intVal(rule.get("reward_points")) == null ? 0 : AppView.intVal(rule.get("reward_points")));
            item.put("progress", progress);
            item.put("target", target);
            item.put("completed", completed);
            item.put("claimed", claimed);
            tasks.add(item);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("balance", balance);
        out.put("available", Math.max(0, balance - frozen));
        out.put("frozen", frozen);
        out.put("pending", 0);
        out.put("consecutiveCheckinDays", state.effectiveConsecutive);
        out.put("todayCheckedIn", state.todayCheckedIn);
        out.put("checkinRewards", rewardList);
        out.put("tasks", tasks);
        return out;
    }

    // ---------------------------------------------------------------- POINTS-002

    /** API-APP-POINTS-002：每日签到（同日重复签到不重复发放积分，返回 success=false）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> checkin(long userId) {
        LocalDate today = LocalDate.now();
        CheckinState state = checkinState(userId, today);
        int[] balanceAndFrozen = balanceAndFrozen(userId);
        if (state.todayCheckedIn) {
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("success", false);
            out.put("awardedPoints", 0);
            out.put("consecutiveCheckinDays", state.effectiveConsecutive);
            out.put("balance", balanceAndFrozen[0]);
            return out;
        }
        int consecutive = state.yesterdayCheckedIn ? state.lastConsecutive + 1 : 1;
        int cycleDay = ((consecutive - 1) % 7) + 1;
        int reward = loadCheckinRewards()[cycleDay - 1];

        long checkinId = IdWorker.getId();
        jdbc.update("""
                insert into slx_app_checkin (id, tenant_id, user_id, checkin_date, consecutive_days, awarded_points,
                    create_time, update_time)
                values (?, ?, ?, ?, ?, ?, now(3), now(3))
                """, checkinId, TENANT, userId, today, consecutive, reward);
        int balance = addPoints(userId, reward, "sign_in", "app_checkin", checkinId,
            "每日签到（连续 " + consecutive + " 天）");
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("awardedPoints", reward);
        out.put("consecutiveCheckinDays", consecutive);
        out.put("balance", balance);
        return out;
    }

    // ---------------------------------------------------------------- POINTS-003

    /** API-APP-POINTS-003：领取每日任务奖励（未完成拒绝；当日已领取不再重复发放）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> claimTask(long userId, String taskIdRaw) {
        if (taskIdRaw == null || taskIdRaw.isBlank()) {
            throw new ServiceException("任务不存在", 404);
        }
        String key = taskIdRaw.trim();
        Map<String, Object> rule = findTaskRule(key);
        if (rule == null) {
            throw new ServiceException("任务不存在", 404);
        }
        String taskKey = AppView.str(rule.get("task_key"));
        int target = AppView.intVal(rule.get("target")) == null ? 1 : Math.max(1, AppView.intVal(rule.get("target")));
        int reward = AppView.intVal(rule.get("reward_points")) == null ? 0 : AppView.intVal(rule.get("reward_points"));

        LocalDate today = LocalDate.now();
        LocalDateTime dayStart = today.atStartOfDay();
        int rawProgress = taskProgress(userId, AppView.str(rule.get("metric")), dayStart);
        if (rawProgress < target) {
            throw new ServiceException("任务尚未完成，暂不可领取", 400);
        }
        Map<String, Object> prog = progressRow(userId, taskKey, today);
        if (prog != null && prog.get("rewarded_at") != null) {
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("success", false);
            out.put("awardedPoints", 0);
            return out;
        }
        if (prog == null) {
            jdbc.update("""
                    insert into slx_user_task_progress (id, tenant_id, user_id, task_key, progress, completed,
                        rewarded_at, stat_date, create_time, update_time)
                    values (?, ?, ?, ?, ?, 1, now(3), ?, now(3), now(3))
                    """, IdWorker.getId(), TENANT, userId, taskKey, Math.min(rawProgress, target), today);
        } else {
            jdbc.update("""
                    update slx_user_task_progress set progress = ?, completed = 1, rewarded_at = now(3), update_time = now(3)
                    where tenant_id = ? and user_id = ? and task_key = ? and stat_date = ?
                    """, Math.min(rawProgress, target), TENANT, userId, taskKey, today);
        }
        Long bizId = AppView.longVal(rule.get("id"));
        addPoints(userId, reward, "task", "user_task", bizId, "每日任务：" + AppView.str(rule.get("name")));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("awardedPoints", reward);
        return out;
    }

    // ---------------------------------------------------------------- POINTS-004

    /** API-APP-POINTS-004：积分流水（游标分页，按 id 倒序；type 可选）。 */
    public Map<String, Object> ledger(long userId, String type, String cursor, Integer limitRaw) {
        int limit = limitRaw == null ? 20 : Math.min(Math.max(limitRaw, 1), 100);
        StringBuilder sql = new StringBuilder(
            "select id, change_type, change_amount, balance_after, biz_type, biz_id, remark, create_time "
                + "from slx_points_ledger where tenant_id = ? and user_id = ?");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        args.add(userId);
        if (type != null && !type.isBlank()) {
            sql.append(" and lower(change_type) = ?");
            args.add(type.trim().toLowerCase());
        }
        if (cursor != null && !cursor.isBlank()) {
            Long c = AppView.longVal(cursor.trim());
            if (c != null) {
                sql.append(" and id < ?");
                args.add(c);
            }
        }
        sql.append(" order by id desc limit ").append(limit + 1);
        List<Map<String, Object>> rows = jdbc.queryForList(sql.toString(), args.toArray());
        boolean hasMore = rows.size() > limit;
        if (hasMore) {
            rows = rows.subList(0, limit);
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("ledgerId", String.valueOf(row.get("id")));
            item.put("type", AppView.str(row.get("change_type")));
            item.put("change", AppView.intVal(row.get("change_amount")) == null ? 0 : AppView.intVal(row.get("change_amount")));
            item.put("balanceAfter", AppView.intVal(row.get("balance_after")) == null ? 0 : AppView.intVal(row.get("balance_after")));
            String reference = AppView.str(row.get("remark"));
            if (reference == null || reference.isBlank()) {
                String bizType = AppView.str(row.get("biz_type"));
                Long bizId = AppView.longVal(row.get("biz_id"));
                reference = bizType == null ? null : (bizId == null ? bizType : bizType + "#" + bizId);
            }
            item.put("reference", reference);
            item.put("createdAt", AppView.iso(row.get("create_time")));
            item.put("status", null);
            items.add(item);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("nextCursor", hasMore && !items.isEmpty() ? AppView.str(items.get(items.size() - 1).get("ledgerId")) : null);
        out.put("hasMore", hasMore);
        return out;
    }

    // ---------------------------------------------------------------- 内部

    /** 加积分并写流水，返回最新余额（clamp >= 0）。 */
    private int addPoints(long userId, int amount, String changeType, String bizType, Long bizId, String remark) {
        if (amount > 0) {
            jdbc.update("update slx_app_user set points_balance = points_balance + ?, update_time = now(3) "
                + "where tenant_id = ? and id = ?", amount, TENANT, userId);
        }
        int balance = balanceAndFrozen(userId)[0];
        jdbc.update("""
                insert into slx_points_ledger (id, tenant_id, user_id, change_type, change_amount, balance_after,
                    biz_type, biz_id, remark, operator_id, create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, now(3), now(3))
                """, IdWorker.getId(), TENANT, userId, changeType, amount, balance, bizType, bizId, remark, userId);
        return balance;
    }

    private int[] balanceAndFrozen(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select points_balance, points_frozen from slx_app_user where tenant_id = ? and id = ?", TENANT, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在或已注销", 401);
        }
        Integer b = AppView.intVal(rows.get(0).get("points_balance"));
        Integer f = AppView.intVal(rows.get(0).get("points_frozen"));
        return new int[]{b == null ? 0 : b, f == null ? 0 : f};
    }

    private CheckinState checkinState(long userId, LocalDate today) {
        CheckinState st = new CheckinState();
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select checkin_date, consecutive_days, awarded_points from slx_app_checkin where tenant_id = ? and user_id = ? "
                + "order by checkin_date desc limit 1", TENANT, userId);
        if (!rows.isEmpty()) {
            LocalDate lastDate = toLocalDate(rows.get(0).get("checkin_date"));
            Integer days = AppView.intVal(rows.get(0).get("consecutive_days"));
            st.lastConsecutive = days == null ? 0 : days;
            st.todayCheckedIn = today.equals(lastDate);
            st.yesterdayCheckedIn = today.minusDays(1).equals(lastDate);
        }
        if (st.todayCheckedIn) {
            st.effectiveConsecutive = st.lastConsecutive;
            st.cycleDay = st.lastConsecutive <= 0 ? 1 : ((st.lastConsecutive - 1) % 7) + 1;
            st.nextDay = 0;
        } else if (st.yesterdayCheckedIn) {
            st.effectiveConsecutive = st.lastConsecutive;
            st.nextDay = (st.lastConsecutive % 7) + 1;
        } else {
            st.effectiveConsecutive = 0;
            st.nextDay = 1;
        }
        return st;
    }

    private int[] loadCheckinRewards() {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select rule_key, reward_points from slx_points_rule where tenant_id = ? and rule_type = 'CHECKIN' and status = 'enabled'",
            TENANT);
        int[] rewards = new int[7];
        boolean[] seen = new boolean[7];
        int count = 0;
        for (Map<String, Object> row : rows) {
            Integer day = parseDay(AppView.str(row.get("rule_key")));
            Integer pts = AppView.intVal(row.get("reward_points"));
            if (day != null && day >= 1 && day <= 7 && pts != null) {
                if (!seen[day - 1]) {
                    count++;
                }
                rewards[day - 1] = Math.max(pts, 0);
                seen[day - 1] = true;
            }
        }
        if (count == 7) {
            return rewards;
        }
        return DEFAULT_CHECKIN_REWARDS.clone();
    }

    private static Integer parseDay(String ruleKey) {
        if (ruleKey == null) {
            return null;
        }
        try {
            if (ruleKey.startsWith("day_")) {
                return Integer.parseInt(ruleKey.substring(4));
            }
            return Integer.parseInt(ruleKey);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** 每日任务规则（DB 优先，缺失回退默认三项）。统一字段：id、task_key、name、reward_points、metric、target。 */
    private List<Map<String, Object>> loadTaskRules() {
        List<Map<String, Object>> dbRows = jdbc.queryForList(
            "select id, rule_key, name, reward_points, config_json from slx_points_rule "
                + "where tenant_id = ? and rule_type = 'TASK' and status = 'enabled' order by id", TENANT);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> row : dbRows) {
            Map<String, Object> cfg = AppView.map(row.get("config_json"));
            String key = AppView.str(row.get("rule_key"));
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", row.get("id"));
            item.put("task_key", key);
            item.put("name", AppView.str(row.get("name")));
            item.put("reward_points", AppView.intVal(row.get("reward_points")));
            String metric = AppView.str(cfg.get("metric"));
            item.put("metric", (metric == null || metric.isBlank()) ? key : metric);
            Integer target = AppView.intVal(cfg.get("target"));
            item.put("target", target == null ? 1 : target);
            out.add(item);
        }
        if (out.isEmpty()) {
            out.addAll(DEFAULT_TASKS);
        }
        return out;
    }

    private Map<String, Object> findTaskRule(String key) {
        boolean numeric = key.chars().allMatch(Character::isDigit);
        if (numeric) {
            List<Map<String, Object>> rows = jdbc.queryForList(
                "select id, rule_key, name, reward_points, config_json from slx_points_rule "
                    + "where tenant_id = ? and id = ? and rule_type = 'TASK' and status = 'enabled'", TENANT, Long.parseLong(key));
            if (!rows.isEmpty()) {
                return normalizeTaskRule(rows.get(0));
            }
        }
        for (Map<String, Object> rule : loadTaskRules()) {
            if (key.equals(AppView.str(rule.get("task_key")))) {
                return rule;
            }
        }
        return null;
    }

    private Map<String, Object> normalizeTaskRule(Map<String, Object> row) {
        Map<String, Object> cfg = AppView.map(row.get("config_json"));
        String key = AppView.str(row.get("rule_key"));
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", row.get("id"));
        item.put("task_key", key);
        item.put("name", AppView.str(row.get("name")));
        item.put("reward_points", AppView.intVal(row.get("reward_points")));
        String metric = AppView.str(cfg.get("metric"));
        item.put("metric", (metric == null || metric.isBlank()) ? key : metric);
        Integer target = AppView.intVal(cfg.get("target"));
        item.put("target", target == null ? 1 : target);
        return item;
    }

    private Map<String, Object> progressRow(long userId, String taskKey, LocalDate today) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, progress, completed, rewarded_at from slx_user_task_progress "
                + "where tenant_id = ? and user_id = ? and task_key = ? and stat_date = ?", TENANT, userId, taskKey, today);
        return rows.isEmpty() ? null : rows.get(0);
    }

    /** 当日任务进度（按 metric 口径实时统计，不依赖异步埋点）。 */
    private int taskProgress(long userId, String metric, LocalDateTime dayStart) {
        if (metric == null) {
            return 0;
        }
        Integer n = switch (metric) {
            case "favorite" -> jdbc.queryForObject(
                "select count(*) from slx_app_interaction where tenant_id = ? and user_id = ? "
                    + "and action_type = 'FAVORITE' and create_time >= ?", Integer.class, TENANT, userId, dayStart);
            case "follow_teacher" -> jdbc.queryForObject(
                "select count(*) from slx_app_follow where tenant_id = ? and follower_id = ? "
                    + "and lower(target_type) = 'teacher' and create_time >= ?", Integer.class, TENANT, userId, dayStart);
            case "school_choice" -> jdbc.queryForObject(
                "select count(*) from slx_app_school_choice where tenant_id = ? and user_id = ? and create_time >= ?",
                Integer.class, TENANT, userId, dayStart);
            default -> 0;
        };
        return n == null ? 0 : n;
    }

    private static Map<String, Object> defaultTask(String key, String title, int reward, String metric) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", null);
        item.put("task_key", key);
        item.put("name", title);
        item.put("reward_points", reward);
        item.put("metric", metric);
        item.put("target", 1);
        return item;
    }

    private static LocalDate toLocalDate(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDate d) {
            return d;
        }
        if (value instanceof java.sql.Date d) {
            return d.toLocalDate();
        }
        if (value instanceof LocalDateTime dt) {
            return dt.toLocalDate();
        }
        try {
            return LocalDate.parse(String.valueOf(value).substring(0, 10));
        } catch (Exception e) {
            return null;
        }
    }

    private static final class CheckinState {
        int lastConsecutive;
        boolean todayCheckedIn;
        boolean yesterdayCheckedIn;
        int effectiveConsecutive;
        int cycleDay;
        int nextDay;
    }
}