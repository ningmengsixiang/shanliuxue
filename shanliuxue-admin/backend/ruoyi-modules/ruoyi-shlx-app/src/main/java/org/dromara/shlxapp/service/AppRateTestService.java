package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 录取率测试服务（API-APP-RATE-002/003/004）。
 *
 * <p>可解释规则：成绩 → 学术 B1–B5 / 语言 L1–L10 → 按当前已发布规则版本（slx_rate_rule_version）
 * 的阈值计算综合分并映射 冲刺/核心/保底；不输出精确成功率，不构成录取承诺（R-01）。</p>
 */
@Service
@RequiredArgsConstructor
public class AppRateTestService {

    private static final String TENANT = "000000";
    private static final String DISCLAIMER = "仅供初步评估，不构成录取承诺";
    private static final Set<String> STAGES = Set.of("BACHELOR", "MASTER", "PHD");
    private static final Set<String> LANGUAGE_TYPES = Set.of("TOEFL", "IELTS", "NONE");

    private final JdbcTemplate jdbc;
    private final AppContentService contentService;
    private final AppFileUrlResolver fileUrlResolver;

    /** API-APP-RATE-002：录取率测试动态表单配置（固定四字段：申请项目/学术成绩/语言成绩/留学预算）。 */
    public Map<String, Object> formConfig() {
        List<Map<String, Object>> stages = new ArrayList<>();
        stages.add(stage("BACHELOR", "本科",
            List.of(field("gaokao", "高考总分", 750), field("highSchoolAvg", "高中均分", 100)),
            languageFields(), budgetRanges()));
        stages.add(stage("MASTER", "硕士",
            List.of(field("undergraduateAvg", "本科均分", 100), field("gpa", "GPA（4 分制）", 4)),
            languageFields(), budgetRanges()));
        stages.add(stage("PHD", "博士",
            List.of(field("undergraduateAvg", "本科均分", 100), field("gpa", "GPA（4 分制）", 4)),
            languageFields(), budgetRanges()));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("applicationStages", stages);
        out.put("disclaimer", DISCLAIMER);
        return out;
    }

    /** API-APP-RATE-003：提交录取率测试并生成报告（12 种 / 规则版本化）。 */
    public Map<String, Object> submit(long userId, Map<String, Object> body) {
        Long universityId = AppView.longVal(body.get("universityId"));
        if (universityId == null) {
            throw new ServiceException("请选择目标院校", 400);
        }
        String stage = AppView.upper(body.get("applicationStage"));
        if (stage == null || !STAGES.contains(stage)) {
            throw new ServiceException("申请项目不合法", 400);
        }
        Map<String, Object> academic = AppView.map(body.get("academic"));
        String academicType = AppView.str(academic.get("type"));
        BigDecimal academicValue = decimal(academic.get("value"));
        if (academicType == null || academicType.isBlank() || academicValue == null) {
            throw new ServiceException("请填写学术成绩", 400);
        }
        Map<String, Object> language = AppView.map(body.get("language"));
        String languageType = AppView.upper(language.get("type"));
        if (languageType == null || !LANGUAGE_TYPES.contains(languageType)) {
            throw new ServiceException("语言成绩类型不合法", 400);
        }
        BigDecimal languageValue = decimal(language.get("value"));
        if (!"NONE".equals(languageType) && languageValue == null) {
            throw new ServiceException("请填写语言成绩", 400);
        }
        String budgetRange = AppView.str(body.get("budgetRange"));
        if (budgetRange == null || budgetRange.isBlank()) {
            throw new ServiceException("请选择留学预算", 400);
        }
        if (contentService.universitySummaryById(universityId) == null) {
            throw new ServiceException("院校不存在或已下架", 404);
        }
        Map<String, Object> rule = latestPublishedRule();
        Map<String, Object> config = AppView.map(rule.get("config_json"));
        String academicLevel = academicLevel(config, academicValue);
        String languageLevel = languageLevel(config, languageType, languageValue);
        int score = score(academicLevel, languageLevel);
        int coreMin = intFrom(config.get("coreMinScore"), 15);
        int safetyMin = intFrom(config.get("safetyMinScore"), 20);
        String tier = score >= safetyMin ? "SAFETY" : (score >= coreMin ? "CORE" : "SPRINT");
        String tierLabel = switch (tier) {
            case "SAFETY" -> "保底";
            case "CORE" -> "核心";
            default -> "冲刺";
        };
        String evaluation = "综合你的学术档位（" + academicLevel + "）与语言档位（" + languageLevel + "），当前匹配档位为「"
            + tierLabel + "」。本结果仅供初步评估，不构成录取承诺。";
        List<String> suggestions = new ArrayList<>();
        suggestions.add("对照目标院校申请要求补齐背景材料");
        suggestions.add("可预约老师做进一步评估与规划");
        if ("NONE".equals(languageType)) {
            suggestions.add("尚未准备语言成绩，建议先完成语言考试规划");
        }
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("evaluation", evaluation);
        report.put("suggestions", suggestions);
        report.put("disclaimer", DISCLAIMER);
        report.put("matchTier", tier);
        report.put("ruleVersion", AppView.str(rule.get("version_no")));

        long id = IdWorker.getId();
        jdbc.update("""
                insert into slx_rate_test_record (id, tenant_id, user_id, university_id, project_stage, academic_type,
                    academic_score, language_type, language_score, budget_code, academic_grade, language_level,
                    match_category, rule_version_id, report_json, create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, now(3), now(3))
                """,
            id, TENANT, userId, universityId, stage.toLowerCase(Locale.ROOT), academicType, academicValue,
            languageType.toLowerCase(Locale.ROOT), "NONE".equals(languageType) ? null : languageValue,
            budgetRange, academicLevel, languageLevel, tier.toLowerCase(Locale.ROOT),
            AppView.longVal(rule.get("id")), AppView.mapper().valueToTree(report).toString());
        return record(userId, id);
    }

    /** API-APP-RATE-004：报告详情（仅本人）。 */
    public Map<String, Object> record(long userId, long recordId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_rate_test_record where tenant_id = ? and id = ?", TENANT, recordId);
        if (rows.isEmpty()) {
            throw new ServiceException("测试报告不存在", 404);
        }
        Map<String, Object> row = rows.get(0);
        Long owner = AppView.longVal(row.get("user_id"));
        if (owner == null || owner != userId) {
            throw new ServiceException("无权查看该测试报告", 403);
        }
        Map<String, Object> report = AppView.map(row.get("report_json"));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("recordId", String.valueOf(recordId));
        out.put("university", contentService.universitySummaryById(AppView.longVal(row.get("university_id"))));
        out.put("applicationStage", AppView.upper(row.get("project_stage")));
        out.put("academicLevel", AppView.str(row.get("academic_grade")));
        out.put("languageLevel", AppView.str(row.get("language_level")));
        out.put("matchTier", AppView.upper(row.get("match_category")));
        out.put("evaluation", report.get("evaluation"));
        out.put("suggestions", report.get("suggestions") instanceof List<?> l ? l : new ArrayList<>());
        out.put("recommendedTeachers", recommendedTeachers());
        out.put("disclaimer", DISCLAIMER);
        out.put("ruleVersion", report.get("ruleVersion"));
        out.put("createdAt", AppView.iso(row.get("create_time")));
        return out;
    }

    /** API-APP-RATE-001：录取率测试入口（参与人数 / 滚动播报 / 大家都在测 / 免责声明）。 */
    public Map<String, Object> entry() {
        Integer participantCount = jdbc.queryForObject(
            "select count(distinct user_id) from slx_rate_test_record where tenant_id = ?", Integer.class, TENANT);

        List<Map<String, Object>> hotRows = jdbc.queryForList(
            "select rh.university_id from slx_rate_hot_university rh join slx_university u "
                + "on u.id = rh.university_id and u.tenant_id = rh.tenant_id and u.status = 'published' "
                + "where rh.tenant_id = ? and rh.status = 'enabled' order by rh.sort asc, rh.id asc", TENANT);
        List<Map<String, Object>> hotUniversities = new ArrayList<>();
        for (Map<String, Object> hot : hotRows) {
            Map<String, Object> summary = contentService.universitySummaryById(AppView.longVal(hot.get("university_id")));
            if (summary != null) {
                hotUniversities.add(summary);
            }
        }

        List<Map<String, Object>> recent = jdbc.queryForList(
            "select r.university_id, r.match_category, u.cn_name from slx_rate_test_record r "
                + "left join slx_university u on u.id = r.university_id and u.tenant_id = r.tenant_id "
                + "where r.tenant_id = ? order by r.create_time desc limit 10", TENANT);
        List<String> tickerItems = new ArrayList<>();
        for (Map<String, Object> r : recent) {
            String uniName = AppView.str(r.get("cn_name"));
            if (uniName == null || uniName.isBlank()) {
                continue;
            }
            String item = "有同学刚刚测了「" + uniName + "」，匹配档位：" + tierLabel(AppView.upper(r.get("match_category")));
            if (!tickerItems.contains(item)) {
                tickerItems.add(item);
            }
        }
        if (tickerItems.isEmpty()) {
            tickerItems.add("录取率测试开放中，快来测测你的目标院校");
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("participantCount", participantCount == null ? 0 : participantCount);
        out.put("tickerItems", tickerItems);
        out.put("hotUniversities", hotUniversities);
        out.put("disclaimer", DISCLAIMER);
        return out;
    }

    /** API-APP-RATE-005：脱敏分享内容（仅本人记录；不包含姓名与成绩明细）。 */
    public Map<String, Object> share(long userId, long recordId) {
        requireStudent(userId);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_rate_test_record where tenant_id = ? and id = ?", TENANT, recordId);
        if (rows.isEmpty()) {
            throw new ServiceException("测试报告不存在", 404);
        }
        Map<String, Object> row = rows.get(0);
        Long owner = AppView.longVal(row.get("user_id"));
        if (owner == null || owner != userId) {
            throw new ServiceException("无权查看该测试报告", 403);
        }
        Map<String, Object> report = AppView.map(row.get("report_json"));
        String tier = AppView.upper(report.get("matchTier"));
        if (tier == null || !Set.of("SPRINT", "CORE", "SAFETY").contains(tier)) {
            tier = AppView.upper(row.get("match_category"));
        }
        if (tier == null || !Set.of("SPRINT", "CORE", "SAFETY").contains(tier)) {
            tier = "CORE";
        }
        Map<String, Object> university = contentService.universitySummaryById(AppView.longVal(row.get("university_id")));
        String universityName = university == null ? "目标院校" : AppView.str(university.get("nameZh"));
        if (universityName == null || universityName.isBlank()) {
            universityName = "目标院校";
        }
        String label = tierLabel(tier);
        String disclaimer = AppView.str(report.get("disclaimer"));
        if (disclaimer == null || disclaimer.isBlank()) {
            disclaimer = DISCLAIMER;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("recordId", String.valueOf(recordId));
        out.put("universityName", universityName);
        out.put("matchTier", tier);
        out.put("summary", "我的「" + universityName + "」录取率测试匹配档位为：" + label + "档");
        out.put("createdAt", AppView.iso(row.get("create_time")));
        out.put("shareText", "我在闪留学完成了「" + universityName + "」录取率测试，匹配档位：" + label + "。" + disclaimer);
        out.put("disclaimer", disclaimer);
        return out;
    }

    private static String tierLabel(String tier) {
        if (tier == null) {
            return "核心";
        }
        return switch (tier) {
            case "SAFETY" -> "保底";
            case "SPRINT" -> "冲刺";
            default -> "核心";
        };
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

    private List<Map<String, Object>> recommendedTeachers() {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select p.*, u.avatar_file_id as avatar_file_id from slx_teacher_profile p join slx_app_user u on u.id = p.user_id "
                + "where p.tenant_id = ? and u.identity = 'educator' and u.status = 'normal' "
                + "and exists (select 1 from slx_teacher_certification c where c.user_id = p.user_id and c.status = 'approved') "
                + "order by p.certified_at desc, p.id desc limit 3", TENANT);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("teacherId", String.valueOf(AppView.longVal(row.get("user_id"))));
            item.put("name", AppView.str(row.get("real_name")));
            item.put("avatarUrl", fileUrlResolver.url(row.get("avatar_file_id"), false));
            item.put("city", AppView.str(row.get("city")));
            item.put("verified", true);
            item.put("tags", AppView.stringList(row.get("tag_codes")));
            item.put("expertiseCountries", AppView.stringList(row.get("expert_countries")));
            item.put("expertiseBusiness", AppView.stringList(row.get("expert_business")));
            item.put("followerCount", 0);
            out.add(item);
        }
        return out;
    }

    private Map<String, Object> latestPublishedRule() {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_rate_rule_version where tenant_id = ? and status = 'published' "
                + "order by published_at desc, id desc limit 1", TENANT);
        if (rows.isEmpty()) {
            throw new ServiceException("录取率测试规则尚未发布", 503);
        }
        return rows.get(0);
    }

    private String academicLevel(Map<String, Object> config, BigDecimal value) {
        List<Map<String, Object>> bands = list(config.get("academicBands"));
        for (Map<String, Object> band : bands) {
            BigDecimal min = decimal(band.get("min"));
            BigDecimal max = decimal(band.get("max"));
            if (value.compareTo(min) >= 0 && value.compareTo(max) <= 0) {
                return AppView.str(band.get("level"));
            }
        }
        // 超出所有档位：落在最低/最高档
        BigDecimal top = decimal(config.get("academicMax"));
        if (top != null && value.compareTo(top) > 0 && !bands.isEmpty()) {
            return AppView.str(bands.get(bands.size() - 1).get("level"));
        }
        return bands.isEmpty() ? "B1" : AppView.str(bands.get(0).get("level"));
    }

    private String languageLevel(Map<String, Object> config, String type, BigDecimal value) {
        if ("NONE".equals(type)) {
            return "L1";
        }
        Map<String, Object> bandsByType = AppView.map(config.get("languageBands"));
        List<Map<String, Object>> bands = list(bandsByType.get(type));
        if (bands.isEmpty()) {
            return "L1";
        }
        for (Map<String, Object> band : bands) {
            BigDecimal min = decimal(band.get("min"));
            BigDecimal max = decimal(band.get("max"));
            if (value.compareTo(min) >= 0 && value.compareTo(max) <= 0) {
                return AppView.str(band.get("level"));
            }
        }
        return value.compareTo(decimal(bands.get(bands.size() - 1).get("max"))) > 0
            ? AppView.str(bands.get(bands.size() - 1).get("level")) : AppView.str(bands.get(0).get("level"));
    }

    private static int score(String academicLevel, String languageLevel) {
        int a = parseIndex(academicLevel, 'B', 5);
        int l = parseIndex(languageLevel, 'L', 10);
        return a * 2 + l;
    }

    private static int parseIndex(String level, char prefix, int max) {
        if (level == null || level.length() < 2 || level.charAt(0) != prefix) {
            return 1;
        }
        try {
            return Math.max(1, Math.min(max, Integer.parseInt(level.substring(1))));
        } catch (NumberFormatException e) {
            return 1;
        }
    }

    private static Map<String, Object> stage(String key, String label, List<Map<String, Object>> academicFields,
                                             List<Map<String, Object>> languageFields, List<Map<String, Object>> budgetRanges) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("key", key);
        m.put("label", label);
        m.put("academicFields", academicFields);
        m.put("languageFields", languageFields);
        m.put("budgetRanges", budgetRanges);
        return m;
    }

    private static List<Map<String, Object>> languageFields() {
        List<Map<String, Object>> out = new ArrayList<>();
        out.add(field("TOEFL", "TOEFL", 120));
        out.add(field("IELTS", "IELTS", 9));
        out.add(field("NONE", "暂无语言成绩", 0));
        return out;
    }

    private static List<Map<String, Object>> budgetRanges() {
        List<Map<String, Object>> out = new ArrayList<>();
        out.add(option("B10", "10 万以下"));
        out.add(option("B20", "10–20 万"));
        out.add(option("B30", "20–30 万"));
        out.add(option("B50", "30–50 万"));
        out.add(option("B50P", "50 万以上"));
        return out;
    }

    private static Map<String, Object> field(String key, String label, int max) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("key", key);
        m.put("label", label);
        m.put("type", "number");
        m.put("max", max);
        return m;
    }

    private static Map<String, Object> option(String key, String label) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("key", key);
        m.put("label", label);
        return m;
    }

    private static List<Map<String, Object>> list(Object value) {
        if (value instanceof List<?> raw) {
            List<Map<String, Object>> out = new ArrayList<>();
            for (Object item : raw) {
                if (item instanceof Map<?, ?> map) {
                    out.add(AppView.map(map));
                }
            }
            return out;
        }
        return new ArrayList<>();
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

    private static int intFrom(Object value, int defaultValue) {
        if (value instanceof Number n) {
            return n.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (Exception e) {
            return defaultValue;
        }
    }
}