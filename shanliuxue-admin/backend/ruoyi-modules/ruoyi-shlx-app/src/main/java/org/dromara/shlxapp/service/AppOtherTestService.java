package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * App 其他测试服务（API-APP-OTHER-001..004）：学历提升评估 / 移民评估（同一答题与结果模板）。
 *
 * <p>开放门槛：功能开关 other_test 开启 + 测试 status=published + 至少 1 题 + 至少 1 个结果区间；
 * 题目/选项/分值/结果区间全部来自后台配置表（other_test / question / result_band）。</p>
 */
@Service
@RequiredArgsConstructor
public class AppOtherTestService {

    private static final String TENANT = "000000";

    private final JdbcTemplate jdbc;

    /** API-APP-OTHER-001：其他测试列表（enabled 表示当前是否满足开放门槛）。 */
    public Map<String, Object> list(long userId) {
        requireStudent(userId);
        boolean moduleOn = switchEnabled("other_test");
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select t.*, (select count(*) from slx_other_test_question q where q.tenant_id = t.tenant_id and q.test_id = t.id) as question_count, "
                + "(select count(*) from slx_other_test_result_band b where b.tenant_id = t.tenant_id and b.test_id = t.id) as band_count "
                + "from slx_other_test t where t.tenant_id = ? and t.status = 'published' order by t.sort asc, t.id asc", TENANT);
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(summary(row, moduleOn));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        return out;
    }

    /** API-APP-OTHER-002：其他测试题目（进度/题干/选项，不含分值）。 */
    public Map<String, Object> questions(long userId, String testIdRaw) {
        requireStudent(userId);
        Map<String, Object> test = requireOpenTest(testIdRaw);
        long testId = AppView.longVal(test.get("id"));
        List<Map<String, Object>> questionRows = jdbc.queryForList(
            "select * from slx_other_test_question where tenant_id = ? and test_id = ? order by seq asc, id asc",
            TENANT, testId);
        List<Map<String, Object>> questions = new ArrayList<>();
        int order = 1;
        for (Map<String, Object> q : questionRows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("questionId", String.valueOf(AppView.longVal(q.get("id"))));
            Integer seq = AppView.intVal(q.get("seq"));
            item.put("order", seq == null ? order : seq);
            item.put("title", AppView.str(q.get("title")));
            List<Map<String, Object>> options = new ArrayList<>();
            for (Map<String, Object> option : options(q.get("options_json"))) {
                Map<String, Object> opt = new LinkedHashMap<>();
                opt.put("optionId", optionId(option));
                opt.put("label", label(option));
                options.add(opt);
            }
            item.put("options", options);
            questions.add(item);
            order++;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("testId", String.valueOf(testId));
        out.put("questions", questions);
        return out;
    }

    /** API-APP-OTHER-003：提交答案并出结果（按选项分值求和 → 命中结果区间 → 落库）。 */
    @Transactional
    public Map<String, Object> submit(long userId, String testIdRaw, Map<String, Object> body) {
        requireStudent(userId);
        Map<String, Object> test = requireOpenTest(testIdRaw);
        long testId = AppView.longVal(test.get("id"));
        List<Map<String, Object>> questionRows = jdbc.queryForList(
            "select * from slx_other_test_question where tenant_id = ? and test_id = ? order by seq asc, id asc",
            TENANT, testId);
        Map<String, List<Map<String, Object>>> optionsByQuestion = new LinkedHashMap<>();
        for (Map<String, Object> q : questionRows) {
            optionsByQuestion.put(String.valueOf(AppView.longVal(q.get("id"))), options(q.get("options_json")));
        }
        Object rawAnswers = body.get("answers");
        if (!(rawAnswers instanceof List<?> answerList) || answerList.isEmpty()) {
            throw new ServiceException("请提交答案", 400);
        }
        Map<String, String> picked = new LinkedHashMap<>();
        for (Object raw : answerList) {
            if (!(raw instanceof Map<?, ?> rawMap)) {
                throw new ServiceException("答案格式不正确", 400);
            }
            Map<String, Object> answer = AppView.map(rawMap);
            String questionId = answer.get("questionId") == null ? null : String.valueOf(answer.get("questionId")).trim();
            String optionId = answer.get("optionId") == null ? null : String.valueOf(answer.get("optionId")).trim();
            if (questionId == null || optionId == null || !optionsByQuestion.containsKey(questionId)) {
                throw new ServiceException("答案包含未知题目", 400);
            }
            picked.put(questionId, optionId);
        }
        if (picked.size() < optionsByQuestion.size()) {
            throw new ServiceException("请完成所有题目", 400);
        }
        BigDecimal total = BigDecimal.ZERO;
        List<Map<String, Object>> normalizedAnswers = new ArrayList<>();
        for (Map.Entry<String, List<Map<String, Object>>> e : optionsByQuestion.entrySet()) {
            String questionId = e.getKey();
            String optionId = picked.get(questionId);
            Map<String, Object> matched = null;
            for (Map<String, Object> option : e.getValue()) {
                if (optionId.equals(optionId(option))) {
                    matched = option;
                    break;
                }
            }
            if (matched == null) {
                throw new ServiceException("选项不合法", 400);
            }
            total = total.add(score(matched));
            Map<String, Object> ans = new LinkedHashMap<>();
            ans.put("questionId", questionId);
            ans.put("optionId", optionId);
            normalizedAnswers.add(ans);
        }
        int finalScore = total.setScale(0, RoundingMode.HALF_UP).intValue();
        List<Map<String, Object>> bands = jdbc.queryForList(
            "select * from slx_other_test_result_band where tenant_id = ? and test_id = ? order by sort asc, id asc",
            TENANT, testId);
        if (bands.isEmpty()) {
            throw new ServiceException("测试结果区间未配置", 400);
        }
        Map<String, Object> band = pickBand(bands, finalScore);
        long recordId = IdWorker.getId();
        LocalDateTime now = LocalDateTime.now();
        String answersJson;
        try {
            answersJson = AppView.mapper().writeValueAsString(normalizedAnswers);
        } catch (Exception e) {
            throw new IllegalStateException("答案序列化失败", e);
        }
        jdbc.update("""
                insert into slx_other_test_record (id, tenant_id, user_id, test_id, answers_json, score,
                    result_band_id, create_by, update_by, create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
            recordId, TENANT, userId, testId, answersJson, finalScore, AppView.longVal(band.get("id")),
            userId, userId, now, now);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("recordId", String.valueOf(recordId));
        out.put("testId", String.valueOf(testId));
        out.put("score", finalScore);
        out.put("resultTitle", AppView.str(band.get("result_title")));
        out.put("resultText", AppView.str(band.get("result_text_rich")));
        out.put("otherSuggestions", suggestions(band.get("advice_rich")));
        out.put("otherTests", otherEnabledTests(testId));
        out.put("createdAt", AppView.iso(now));
        return out;
    }

    /** API-APP-OTHER-004：历史测试结果（仅本人）。 */
    public Map<String, Object> record(long userId, String recordIdRaw) {
        requireStudent(userId);
        Long recordId = AppView.longVal(recordIdRaw);
        if (recordId == null) {
            throw new ServiceException("测试记录不存在", 404);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select r.*, b.result_title, b.result_text_rich, b.advice_rich from slx_other_test_record r "
                + "left join slx_other_test_result_band b on b.id = r.result_band_id and b.tenant_id = r.tenant_id "
                + "where r.tenant_id = ? and r.id = ? and r.user_id = ?", TENANT, recordId, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("测试记录不存在", 404);
        }
        Map<String, Object> row = rows.get(0);
        BigDecimal scoreValue = decimal(row.get("score"));
        int score = scoreValue == null ? 0 : scoreValue.setScale(0, RoundingMode.HALF_UP).intValue();
        long testId = AppView.longVal(row.get("test_id"));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("recordId", String.valueOf(recordId));
        out.put("testId", String.valueOf(testId));
        out.put("score", score);
        out.put("resultTitle", AppView.str(row.get("result_title")));
        out.put("resultText", AppView.str(row.get("result_text_rich")));
        out.put("otherSuggestions", suggestions(row.get("advice_rich")));
        out.put("otherTests", otherEnabledTests(testId));
        out.put("createdAt", AppView.iso(row.get("create_time")));
        return out;
    }

    // ---------------------------------------------------------------- 辅助

    private Map<String, Object> requireOpenTest(String testIdRaw) {
        Long testId = AppView.longVal(testIdRaw);
        if (testId == null) {
            throw new ServiceException("测试不存在或未开放", 404);
        }
        if (!switchEnabled("other_test")) {
            throw new ServiceException("测试模块暂未开放", 404);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select t.*, (select count(*) from slx_other_test_question q where q.tenant_id = t.tenant_id and q.test_id = t.id) as question_count, "
                + "(select count(*) from slx_other_test_result_band b where b.tenant_id = t.tenant_id and b.test_id = t.id) as band_count "
                + "from slx_other_test t where t.tenant_id = ? and t.id = ? and t.status = 'published'", TENANT, testId);
        if (rows.isEmpty()) {
            throw new ServiceException("测试不存在或未开放", 404);
        }
        Map<String, Object> row = rows.get(0);
        if (AppView.intVal(row.get("question_count")) == null || AppView.intVal(row.get("question_count")) == 0
            || AppView.intVal(row.get("band_count")) == null || AppView.intVal(row.get("band_count")) == 0) {
            throw new ServiceException("测试配置未完成，暂未开放", 404);
        }
        return row;
    }

    private List<Map<String, Object>> otherEnabledTests(long excludeTestId) {
        boolean moduleOn = switchEnabled("other_test");
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select t.*, (select count(*) from slx_other_test_question q where q.tenant_id = t.tenant_id and q.test_id = t.id) as question_count, "
                + "(select count(*) from slx_other_test_result_band b where b.tenant_id = t.tenant_id and b.test_id = t.id) as band_count "
                + "from slx_other_test t where t.tenant_id = ? and t.status = 'published' and t.id <> ? order by t.sort asc, t.id asc",
            TENANT, excludeTestId);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> summary = summary(row, moduleOn);
            if (Boolean.TRUE.equals(summary.get("enabled"))) {
                out.add(summary);
            }
        }
        return out;
    }

    private Map<String, Object> summary(Map<String, Object> row, boolean moduleOn) {
        int qc = AppView.intVal(row.get("question_count")) == null ? 0 : AppView.intVal(row.get("question_count"));
        int bc = AppView.intVal(row.get("band_count")) == null ? 0 : AppView.intVal(row.get("band_count"));
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("testId", String.valueOf(AppView.longVal(row.get("id"))));
        item.put("name", AppView.str(row.get("name")));
        item.put("description", AppView.str(row.get("description")));
        item.put("enabled", moduleOn && qc > 0 && bc > 0);
        return item;
    }

    private static Map<String, Object> pickBand(List<Map<String, Object>> bands, int score) {
        for (Map<String, Object> band : bands) {
            BigDecimal min = decimal(band.get("min_score"));
            BigDecimal max = decimal(band.get("max_score"));
            if (min != null && max != null && BigDecimal.valueOf(score).compareTo(min) >= 0
                && BigDecimal.valueOf(score).compareTo(max) <= 0) {
                return band;
            }
        }
        BigDecimal firstMin = decimal(bands.get(0).get("min_score"));
        if (firstMin != null && BigDecimal.valueOf(score).compareTo(firstMin) < 0) {
            return bands.get(0);
        }
        return bands.get(bands.size() - 1);
    }

    private boolean switchEnabled(String switchKey) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select enabled from slx_feature_switch where tenant_id = ? and switch_key = ? limit 1", TENANT, switchKey);
        if (rows.isEmpty()) {
            return false;
        }
        Integer enabled = AppView.intVal(rows.get(0).get("enabled"));
        return enabled != null && enabled == 1;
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

    private static List<Map<String, Object>> options(Object raw) {
        List<Map<String, Object>> out = new ArrayList<>();
        Object parsed = raw;
        if (raw instanceof String text) {
            if (text.isBlank()) {
                return out;
            }
            try {
                parsed = AppView.mapper().readValue(text, Object.class);
            } catch (Exception e) {
                return out;
            }
        }
        if (parsed instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Map<?, ?> map) {
                    Map<String, Object> option = AppView.map(map);
                    if (optionId(option) != null) {
                        out.add(option);
                    }
                }
            }
        }
        return out;
    }

    private static String optionId(Map<String, Object> option) {
        Object value = option.get("optionId");
        if (value == null) {
            value = option.get("id");
        }
        if (value == null) {
            return null;
        }
        String s = String.valueOf(value).trim();
        return s.isEmpty() ? null : s;
    }

    private static String label(Map<String, Object> option) {
        Object value = option.get("label");
        if (value == null) {
            value = option.get("text");
        }
        return value == null ? "" : String.valueOf(value);
    }

    private static BigDecimal score(Map<String, Object> option) {
        BigDecimal s = decimal(option.get("score"));
        return s == null ? BigDecimal.ZERO : s;
    }

    private static BigDecimal decimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal bd) {
            return bd;
        }
        if (value instanceof Number n) {
            return new BigDecimal(n.toString());
        }
        try {
            return new BigDecimal(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static List<String> suggestions(Object raw) {
        if (raw == null) {
            return new ArrayList<>();
        }
        String text = String.valueOf(raw).trim();
        if (text.isEmpty() || "null".equals(text)) {
            return new ArrayList<>();
        }
        if (text.startsWith("[")) {
            List<String> parsed = AppView.stringList(text);
            if (!parsed.isEmpty()) {
                return parsed;
            }
        }
        Set<String> out = new LinkedHashSet<>();
        for (String part : text.split("\\r?\\n|；|;")) {
            String item = part.trim();
            while (item.startsWith("-") || item.startsWith("•")) {
                item = item.substring(1).trim();
            }
            if (!item.isEmpty()) {
                out.add(item);
            }
        }
        return new ArrayList<>(out);
    }
}