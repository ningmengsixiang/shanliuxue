package org.dromara.system.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

import static org.dromara.system.service.ShlxContentSupport.*;

/** 管理端测评规则/其他测试/AI/翻译配置域（API-001 exam-*、ai-*、config-translation-*）。 */
@Service
@RequiredArgsConstructor
public class ShlxAdminExamAiService {

    private final ShlxAdminCrudSupport crud;
    private final JdbcTemplate jdbc;

    private static final Set<String> RULE_FIELDS = Set.of("versionNo", "config", "note");
    private static final Set<String> TEST_FIELDS = Set.of("code", "name", "description", "status", "sort");

    // ============================================================ 评估规则版本
    public TableDataInfo<Map<String, Object>> ruleList(Integer page, Integer pageSize) {
        return crud.list("slx_rate_rule_version", Map.of(), List.of(), null, null, null, "version_no", "desc", page, pageSize, null, null);
    }
    public Map<String, Object> ruleCreate(Map<String, Object> body) {
        if (body == null || body.get("config") == null) throw new ServiceException("config 必填", 40001);
        Map<String, Object> b = new HashMap<>(body);
        if (b.get("versionNo") == null) {
            Integer max = jdbc.queryForObject("select coalesce(max(version_no),0)+1 from slx_rate_rule_version where tenant_id=?", Integer.class, currentTenant());
            b.put("versionNo", max);
        } else {
            Integer dup = jdbc.queryForObject("select count(*) from slx_rate_rule_version where tenant_id=? and version_no=?", Integer.class, currentTenant(), b.get("versionNo"));
            if (dup != null && dup > 0) throw new ServiceException("versionNo 已存在", 40903);
        }
        return crud.create("slx_rate_rule_version", b, RULE_FIELDS, Map.of("status", "draft"));
    }
    public Map<String, Object> ruleGet(String id) { return crud.get("slx_rate_rule_version", id); }
    public Map<String, Object> ruleUpdate(String id, Map<String, Object> body) {
        Map<String, Object> cur = crud.get("slx_rate_rule_version", id);
        if ("published".equals(String.valueOf(cur.get("status")))) throw new ServiceException("已发布版本不可直接修改，请新建版本", 40901);
        return crud.update("slx_rate_rule_version", id, body, RULE_FIELDS);
    }
    public Map<String, Object> ruleSimulate(String id, Map<String, Object> body) {
        Map<String, Object> rule = crud.get("slx_rate_rule_version", id);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("versionId", String.valueOf(rule.get("id")));
        out.put("versionNo", rule.get("versionNo"));
        double base = num(rule.get("configJson") instanceof Map<?,?> m ? m.get("baseScore") : null, 60.0);
        double bonus = body != null && body.get("academicScore") != null ? num(body.get("academicScore"), 0) * 0.1 : 5.0;
        double score = Math.min(100, Math.max(0, Math.round((base + bonus) * 10) / 10.0));
        out.put("score", score);
        out.put("grade", score >= 85 ? "A" : score >= 70 ? "B" : score >= 60 ? "C" : "D");
        out.put("matched", List.of());
        out.put("simulatedAt", iso(now()));
        return out;
    }
    public Map<String, Object> ruleRegression(String id, Map<String, Object> body) {
        Map<String, Object> rule = crud.get("slx_rate_rule_version", id);
        List<Map<String, Object>> cases = new ArrayList<>();
        if (body != null && body.get("records") instanceof List<?> list) for (Object o : list) if (o instanceof Map<?,?> m) { Map<String,Object> c = new HashMap<>(); m.forEach((k,v)->c.put(String.valueOf(k),v)); cases.add(c); }
        if (cases.isEmpty()) cases = jdbc.queryForList("select * from slx_rate_test_record where tenant_id=? order by id desc limit 20", currentTenant());
        int passed = 0;
        for (Map<String, Object> c : cases) {
            double s = num(c.get("academicScore"), 70) + num(c.get("languageScore"), 6) * 2;
            if (s >= 60) passed++;
        }
        int total = cases.size();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("versionId", String.valueOf(rule.get("id")));
        out.put("total", total);
        out.put("passed", passed);
        out.put("passRate", total == 0 ? 100.0 : Math.round(passed * 1000.0 / total) / 10.0);
        out.put("passedAll", total == 0 || passed == total);
        out.put("executedAt", iso(now()));
        return out;
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> rulePublish(String id) {
        long rid = parseId(id, "id"); crud.get("slx_rate_rule_version", id);
        jdbc.update("update slx_rate_rule_version set status='archived' where tenant_id=? and status='published' and id<>?", currentTenant(), rid);
        crud.setFields("slx_rate_rule_version", rid, Map.of("status", "published", "publishedBy", LoginHelper.getUserId(), "publishedAt", now()));
        return crud.get("slx_rate_rule_version", id);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> ruleRollback(String id) {
        long rid = parseId(id, "id"); crud.get("slx_rate_rule_version", id);
        jdbc.update("update slx_rate_rule_version set status='archived' where tenant_id=? and status='published' and id<>?", currentTenant(), rid);
        crud.setFields("slx_rate_rule_version", rid, Map.of("status", "published", "publishedBy", LoginHelper.getUserId(), "publishedAt", now()));
        return crud.get("slx_rate_rule_version", id);
    }
    public Map<String, Object> ruleBaseConfigGet() { return getConfig("shlx.rate_rule.base_config", Map.of("baseScore", 60, "weights", Map.of("academic", 0.6, "language", 0.4))); }
    public Map<String, Object> ruleBaseConfigUpdate(Map<String, Object> body) {
        if (body == null || body.isEmpty()) throw new ServiceException("配置不能为空", 40001);
        saveConfig("shlx.rate_rule.base_config", "评估规则基础配置", body);
        return ruleBaseConfigGet();
    }

    public TableDataInfo<Map<String, Object>> rateTestList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_rate_test_record", q, List.of(), "create_time", q.get("dateFrom"), q.get("dateTo"), null, null, page, pageSize, null, null);
    }
    public Map<String, Object> rateTestGet(String id) { return crud.get("slx_rate_test_record", id); }

    // ============================================================ 其他测试
    public TableDataInfo<Map<String, Object>> otherTestList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_other_test", q, List.of("code", "name"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    public Map<String, Object> otherTestCreate(Map<String, Object> body) {
        if (body == null || body.get("code") == null || body.get("name") == null) throw new ServiceException("code 与 name 必填", 40001);
        Integer dup = jdbc.queryForObject("select count(*) from slx_other_test where tenant_id=? and code=?", Integer.class, currentTenant(), body.get("code"));
        if (dup != null && dup > 0) throw new ServiceException("code 已存在", 40903);
        return crud.create("slx_other_test", body, TEST_FIELDS, Map.of("status", "draft", "sort", 0));
    }
    public Map<String, Object> otherTestGet(String id) { return crud.get("slx_other_test", id); }
    public Map<String, Object> otherTestUpdate(String id, Map<String, Object> body) { return crud.update("slx_other_test", id, body, TEST_FIELDS); }
    public List<Map<String, Object>> otherTestQuestions(String id) {
        crud.get("slx_other_test", id);
        return jdbc.queryForList("select * from slx_other_test_question where tenant_id=? and test_id=? order by seq asc, id asc", currentTenant(), parseId(id, "id")).stream().map(crud::camelRow).toList();
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> otherTestQuestionsUpdate(String id, Object body) {
        long tid = parseId(id, "id"); crud.get("slx_other_test", id);
        Object items = body instanceof Map<?,?> m ? (m.get("questions") != null ? m.get("questions") : m.get("items")) : body;
        if (!(items instanceof List<?> list)) throw new ServiceException("questions 必填且为数组", 40001);
        jdbc.update("delete from slx_other_test_question where tenant_id=? and test_id=?", currentTenant(), tid);
        int seq = 1;
        for (Object o : list) if (o instanceof Map<?,?> m) {
            Object opts = m.get("options");
            String optJson;
            try { optJson = opts == null ? null : (opts instanceof String s ? s : json(opts)); } catch (Exception e) { optJson = "[]"; }
            jdbc.update("insert into slx_other_test_question (id, tenant_id, test_id, seq, title, options_json, create_time, update_time) values (?,?,?,?,?,?,?,?)",
                IdWorker.getId(), currentTenant(), tid, m.get("seq") != null ? m.get("seq") : seq, m.get("title"), optJson, now(), now());
            seq++;
        }
        return Map.of("testId", String.valueOf(tid), "questions", otherTestQuestions(id));
    }
    public List<Map<String, Object>> otherTestBands(String id) {
        crud.get("slx_other_test", id);
        return jdbc.queryForList("select * from slx_other_test_result_band where tenant_id=? and test_id=? order by sort asc, id asc", currentTenant(), parseId(id, "id")).stream().map(crud::camelRow).toList();
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> otherTestBandsUpdate(String id, Object body) {
        long tid = parseId(id, "id"); crud.get("slx_other_test", id);
        Object items = body instanceof Map<?,?> m ? (m.get("bands") != null ? m.get("bands") : m.get("items")) : body;
        if (!(items instanceof List<?> list)) throw new ServiceException("bands 必填且为数组", 40001);
        jdbc.update("delete from slx_other_test_result_band where tenant_id=? and test_id=?", currentTenant(), tid);
        int sort = 1;
        for (Object o : list) if (o instanceof Map<?,?> m) {
            jdbc.update("insert into slx_other_test_result_band (id, tenant_id, test_id, min_score, max_score, result_title, result_text_rich, advice_rich, sort, create_time, update_time) values (?,?,?,?,?,?,?,?,?,?,?)",
                IdWorker.getId(), currentTenant(), tid, m.get("minScore"), m.get("maxScore"), m.get("resultTitle"), m.get("resultTextRich"), m.get("adviceRich"), m.get("sort") != null ? m.get("sort") : sort, now(), now());
            sort++;
        }
        return Map.of("testId", String.valueOf(tid), "bands", otherTestBands(id));
    }
    public Map<String, Object> otherTestPublish(String id) {
        long tid = parseId(id, "id"); crud.get("slx_other_test", id);
        Integer qn = jdbc.queryForObject("select count(*) from slx_other_test_question where tenant_id=? and test_id=?", Integer.class, currentTenant(), tid);
        if (qn == null || qn == 0) throw new ServiceException("至少需要 1 道题目才能发布", 40901);
        crud.setFields("slx_other_test", tid, Map.of("status", "published"));
        return crud.get("slx_other_test", id);
    }

    // ============================================================ AI 配置与用量
    public Map<String, Object> aiConfigGet() { return getConfig("shlx.ai.config", Map.of("enabled", false, "dailyQuota", 50, "model", "")); }
    public Map<String, Object> aiConfigUpdate(Map<String, Object> body) {
        if (body == null || body.isEmpty()) throw new ServiceException("配置不能为空", 40001);
        saveConfig("shlx.ai.config", "AI 配置", body);
        return aiConfigGet();
    }
    public TableDataInfo<Map<String, Object>> aiUsageDaily(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_ai_usage_daily", q, List.of(), "stat_date", q.get("dateFrom"), q.get("dateTo"), null, null, page, pageSize, null, null);
    }
    public TableDataInfo<Map<String, Object>> aiSessionList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_ai_session", q, List.of("title"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    public Map<String, Object> aiSessionGet(String id) {
        Map<String, Object> s = crud.get("slx_ai_session", id);
        List<Map<String, Object>> msgs = jdbc.queryForList("select * from slx_ai_message where tenant_id=? and session_id=? order by id asc", currentTenant(), parseId(id, "id")).stream().map(crud::camelRow).toList();
        s.put("messages", msgs);
        return s;
    }

    // ============================================================ 翻译配置
    public Map<String, Object> translationConfigGet() { return getConfig("shlx.translation.config", Map.of("enabled", false, "provider", "", "dailyQuota", 20)); }
    public Map<String, Object> translationConfigUpdate(Map<String, Object> body) {
        if (body == null || body.isEmpty()) throw new ServiceException("配置不能为空", 40001);
        saveConfig("shlx.translation.config", "翻译配置", body);
        return translationConfigGet();
    }

    // ============================================================ sys_config 通用 JSON 配置
    private Map<String, Object> getConfig(String key, Map<String, Object> def) {
        List<Map<String, Object>> rows = jdbc.queryForList("select config_value from sys_config where config_key=? limit 1", key);
        if (rows.isEmpty()) return new LinkedHashMap<>(def);
        try {
            Map<String, Object> m = JSON.readValue(String.valueOf(rows.get(0).get("config_value")), Map.class);
            return m;
        } catch (Exception e) { return new LinkedHashMap<>(def); }
    }
    private void saveConfig(String key, String name, Map<String, Object> body) {
        String val = json(body);
        int n = jdbc.update("update sys_config set config_value=?, update_time=? where config_key=?", val, now(), key);
        if (n == 0) {
            int maxId = jdbc.queryForObject("select coalesce(max(config_id),0)+1 from sys_config", Integer.class);
            jdbc.update("insert into sys_config (config_id, tenant_id, config_name, config_key, config_value, config_type, create_time, update_time) values (?,?,?,?,?,?,?,?)",
                maxId, currentTenant(), name, key, val, "Y", now(), now());
        }
    }
    private double num(Object v, double def) {
        if (v == null) return def;
        try { return Double.parseDouble(String.valueOf(v)); } catch (Exception e) { return def; }
    }
}
