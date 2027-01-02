package org.dromara.system.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.json.utils.JsonUtils;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.dromara.system.service.ShlxContentSupport.*;

/** 管理端消息/协议/App配置/数据分析/系统管理域（message-*、config-*、analytics-*、sys-*）。 */
@Service
@RequiredArgsConstructor
public class ShlxAdminPlatformService {

    private final ShlxAdminCrudSupport crud;
    private final JdbcTemplate jdbc;

    private static final Set<String> MSG_TPL = Set.of("code", "category", "titleTpl", "subTitleTpl", "contentTpl", "variables", "channels", "status");
    private static final Set<String> PUSH = Set.of("title", "content", "targetType", "target", "linkType", "linkValue", "scheduleAt");
    private static final Set<String> CS = Set.of("channel", "entryUrl", "qrFileId", "phone", "workHours", "status");
    private static final Set<String> AGREEMENT = Set.of("type", "version", "contentRich", "effectiveAt");

    // ============================================================ 消息模板
    public TableDataInfo<Map<String, Object>> msgTplList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_message_template", q, List.of("code", "title_tpl"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    public Map<String, Object> msgTplCreate(Map<String, Object> body) {
        if (body == null || body.get("code") == null || body.get("titleTpl") == null || body.get("contentTpl") == null) throw new ServiceException("code、titleTpl、contentTpl 必填", 40001);
        Integer dup = jdbc.queryForObject("select count(*) from slx_message_template where tenant_id=? and code=?", Integer.class, currentTenant(), body.get("code"));
        if (dup != null && dup > 0) throw new ServiceException("code 已存在", 40903);
        return crud.create("slx_message_template", body, MSG_TPL, Map.of("status", "draft"));
    }
    public Map<String, Object> msgTplGet(String id) { return crud.get("slx_message_template", id); }
    public Map<String, Object> msgTplUpdate(String id, Map<String, Object> body) { return crud.update("slx_message_template", id, body, MSG_TPL); }
    public Map<String, Object> msgTplPublish(String id) { long tid = parseId(id, "id"); crud.get("slx_message_template", id); crud.setFields("slx_message_template", tid, Map.of("status", "published")); return crud.get("slx_message_template", id); }

    // ============================================================ 推送任务
    public TableDataInfo<Map<String, Object>> pushList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_push_task", q, List.of("title", "content"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    public Map<String, Object> pushCreate(Map<String, Object> body) {
        if (body == null || body.get("title") == null || body.get("content") == null || body.get("targetType") == null) throw new ServiceException("title、content、targetType 必填", 40001);
        return crud.create("slx_push_task", body, PUSH, Map.of("status", body.get("scheduleAt") != null ? "scheduled" : "draft", "sentCount", 0, "failedCount", 0));
    }
    public Map<String, Object> pushGet(String id) { return crud.get("slx_push_task", id); }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> pushSend(String id) {
        long tid = parseId(id, "id"); Map<String, Object> t = crud.get("slx_push_task", id);
        String st = String.valueOf(t.get("status"));
        if (List.of("sent", "cancelled").contains(st)) throw new ServiceException("当前状态不可发送", 40901);
        int sentCount = switch (String.valueOf(t.get("targetType"))) {
            case "all" -> count("select count(*) from slx_app_user where tenant_id=? and status='active'", currentTenant());
            case "identity" -> count("select count(*) from slx_app_user where tenant_id=? and status='active' and identity=?", currentTenant(), targetValue(t.get("targetJson"), "identity"));
            default -> 1;
        };
        crud.setFields("slx_push_task", tid, Map.of("status", "sent", "sentCount", sentCount, "sentAt", now()));
        return crud.get("slx_push_task", id);
    }
    public Map<String, Object> pushCancel(String id) {
        long tid = parseId(id, "id"); Map<String, Object> t = crud.get("slx_push_task", id);
        if ("sent".equals(String.valueOf(t.get("status")))) throw new ServiceException("已发送任务不可取消", 40901);
        crud.setFields("slx_push_task", tid, Map.of("status", "cancelled"));
        return crud.get("slx_push_task", id);
    }
    public TableDataInfo<Map<String, Object>> msgRecordList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_message_record", q, List.of("title", "content"), "create_time", q.get("createdAtFrom"), q.get("createdAtTo"), null, null, page, pageSize, null, null);
    }

    // ============================================================ 客服配置
    public Map<String, Object> csGet() {
        List<Map<String,Object>> rows = jdbc.queryForList("select * from slx_customer_service_config where tenant_id=? order by id asc limit 1", currentTenant());
        if (rows.isEmpty()) return Map.of("channel", "wecom", "status", "disabled");
        return crud.camelRow(rows.get(0));
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> csSave(Map<String, Object> body) {
        if (body == null || body.get("channel") == null || body.get("status") == null) throw new ServiceException("channel 与 status 必填", 40001);
        List<Map<String,Object>> rows = jdbc.queryForList("select id from slx_customer_service_config where tenant_id=? order by id asc limit 1", currentTenant());
        Map<String, Object> out;
        if (rows.isEmpty()) out = crud.create("slx_customer_service_config", body, CS, null);
        else out = crud.update("slx_customer_service_config", String.valueOf(rows.get(0).get("id")), body, CS);
        return out;
    }

    // ============================================================ 协议
    public TableDataInfo<Map<String, Object>> agreementList(Map<String, String> q, Integer page, Integer pageSize) {
        Map<String, String> f = new LinkedHashMap<>(q);
        if (q.get("keyword") != null) { /* keyword handled by crud */ }
        return crud.list("slx_agreement", f, List.of("version", "content_rich"), "effective_at", q.get("effectiveFrom"), q.get("effectiveTo"), null, null, page, pageSize, null, null);
    }
    public Map<String, Object> agreementCreate(Map<String, Object> body) {
        if (body == null || body.get("type") == null || body.get("version") == null || body.get("contentRich") == null || body.get("effectiveAt") == null) throw new ServiceException("type、version、contentRich、effectiveAt 必填", 40001);
        Integer dup = jdbc.queryForObject("select count(*) from slx_agreement where tenant_id=? and type=? and version=?", Integer.class, currentTenant(), body.get("type"), body.get("version"));
        if (dup != null && dup > 0) throw new ServiceException("同类型下版本号已存在", 40903);
        return crud.create("slx_agreement", body, AGREEMENT, Map.of("status", "draft"));
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> agreementPublish(String id, Map<String, Object> body) {
        long aid = parseId(id, "id"); Map<String, Object> a = crud.get("slx_agreement", id);
        if (!"draft".equals(String.valueOf(a.get("status")))) throw new ServiceException("仅草稿协议可发布", 40901);
        jdbc.update("update slx_agreement set status='archived', update_time=? where tenant_id=? and type=? and status='published'", now(), currentTenant(), a.get("type"));
        Map<String, Object> f = new LinkedHashMap<>(); f.put("status", "published"); f.put("publishedBy", LoginHelper.getUserId()); f.put("publishedAt", now());
        if (body != null && body.get("effectiveAt") != null) f.put("effectiveAt", parseDateTime(String.valueOf(body.get("effectiveAt")), "effectiveAt"));
        crud.setFields("slx_agreement", aid, f);
        return crud.camelRow(crud.getRaw("slx_agreement", aid));
    }

    // ============================================================ App 首页配置版本
    public Map<String, Object> homeGet(String identity) {
        Map<String, Object> out = new LinkedHashMap<>(); out.put("identity", identity);
        List<Map<String,Object>> drafts = jdbc.queryForList("select * from slx_app_config_version where tenant_id=? and config_type='home' and identity_scope=? and status='draft' order by version_no desc limit 1", currentTenant(), identity);
        List<Map<String,Object>> published = jdbc.queryForList("select * from slx_app_config_version where tenant_id=? and config_type='home' and identity_scope=? and status='published' order by version_no desc limit 1", currentTenant(), identity);
        out.put("draft", drafts.isEmpty() ? null : homeVersionView(drafts.get(0)));
        out.put("published", published.isEmpty() ? null : homeVersionView(published.get(0)));
        return out;
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> homeUpdate(String identity, Map<String, Object> body) {
        if (body == null || body.get("config") == null) throw new ServiceException("config 必填", 40001);
        if (body.get("baseVersionId") != null) {
            List<Map<String,Object>> cur = jdbc.queryForList("select id from slx_app_config_version where tenant_id=? and config_type='home' and identity_scope=? and status='draft' order by version_no desc limit 1", currentTenant(), identity);
            String curId = cur.isEmpty() ? null : String.valueOf(cur.get(0).get("id"));
            if (curId != null && !curId.equals(String.valueOf(body.get("baseVersionId")))) throw new ServiceException("草稿已被他人更新，请刷新后重试", 40902);
        }
        int nextNo = nextConfigVersion("home", identity);
        LocalDateTime now = now();
        Map<String, Object> f = new LinkedHashMap<>();
        f.put("configJson", body.get("config")); f.put("changeSummary", body.get("changeSummary")); f.put("effectiveAt", body.get("effectiveAt"));
        Map<String, Object> row = insertConfigVersion("home", identity, nextNo, "draft", body.get("config"), str(body.get("changeSummary")), parseDateTime(str(body.get("effectiveAt")), "effectiveAt"), null, null);
        return homeVersionView(jdbc.queryForMap("select * from slx_app_config_version where id=?", row.get("id")));
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> homePublish(String identity, Map<String, Object> body) {
        if (body == null || body.get("versionId") == null) throw new ServiceException("versionId 必填", 40001);
        if (!Boolean.TRUE.equals(body.get("previewConfirmed"))) throw new ServiceException("发布前必须 previewConfirmed=true", 40001);
        String mode = body.get("publishMode") == null ? "" : String.valueOf(body.get("publishMode"));
        if (!List.of("IMMEDIATE", "SCHEDULED").contains(mode)) throw new ServiceException("publishMode 仅支持 IMMEDIATE/SCHEDULED", 40001);
        LocalDateTime eff = parseDateTime(str(body.get("effectiveAt")), "effectiveAt");
        if ("SCHEDULED".equals(mode) && eff == null) throw new ServiceException("定时发布必须提供 effectiveAt", 40001);
        long vid = parseId(String.valueOf(body.get("versionId")), "versionId");
        Map<String,Object> v = one("select * from slx_app_config_version where tenant_id=? and id=? and config_type='home' and identity_scope=?", currentTenant(), vid, identity);
        if (!"draft".equals(String.valueOf(v.get("status")))) throw new ServiceException("仅草稿版本可发布", 40901);
        long me = LoginHelper.getUserId();
        String targetStatus = "IMMEDIATE".equals(mode) ? "published" : "scheduled";
        if ("published".equals(targetStatus)) {
            jdbc.update("update slx_app_config_version set status='archived', update_time=? where tenant_id=? and config_type='home' and identity_scope=? and status='published' and id<>?", now(), currentTenant(), identity, vid);
        }
        Map<String,Object> defs = new LinkedHashMap<>();
        defs.put("status", targetStatus); defs.put("effective_at", "IMMEDIATE".equals(mode) ? now() : eff); defs.put("published_by", me);
        if ("IMMEDIATE".equals(mode)) defs.put("published_at", now());
        crud.setFields("slx_app_config_version", vid, toCamelMap(defs));
        Map<String,Object> out = new LinkedHashMap<>();
        Map<String,Object> after = one("select * from slx_app_config_version where tenant_id=? and id=?", currentTenant(), vid);
        out.put("versionId", String.valueOf(vid)); out.put("versionNo", after.get("version_no")); out.put("status", targetStatus);
        out.put("effectiveAt", iso(toLdt(after.get("effective_at")))); out.put("publishedAt", iso(toLdt(after.get("published_at"))));
        return out;
    }
    public TableDataInfo<Map<String, Object>> homeVersions(String identity, Map<String, String> q, Integer page, Integer pageSize) {
        String status = q.get("status");
        if (status != null && !status.isBlank()) {
            return crud.list("slx_app_config_version", Map.of("status", status), List.of("change_summary"), "create_time", null, null, "version_no", "desc", page, pageSize, "config_type='home' and identity_scope=?", List.of(identity));
        }
        return crud.list("slx_app_config_version", Map.of(), List.of("change_summary"), "create_time", null, null, "version_no", "desc", page, pageSize, "config_type='home' and identity_scope=?", List.of(identity));
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> homeRollback(String identity, Map<String, Object> body) {
        if (body == null || body.get("versionId") == null) throw new ServiceException("versionId 必填", 40001);
        if (!Boolean.TRUE.equals(body.get("previewConfirmed"))) throw new ServiceException("回滚前必须 previewConfirmed=true", 40001);
        long sourceId = parseId(String.valueOf(body.get("versionId")), "versionId");
        Map<String,Object> src = one("select * from slx_app_config_version where tenant_id=? and id=? and config_type='home' and identity_scope=?", currentTenant(), sourceId, identity);
        int nextNo = nextConfigVersion("home", identity);
        long me = LoginHelper.getUserId();
        LocalDateTime eff = parseDateTime(str(body.get("effectiveAt")), "effectiveAt");
        jdbc.update("update slx_app_config_version set status='archived', update_time=? where tenant_id=? and config_type='home' and identity_scope=? and status='published'", now(), currentTenant(), identity);
        Object config = parseJsonObj(str(src.get("config_json")));
        Map<String,Object> task = insertConfigVersion("home", identity, nextNo, "published", config,
            str(body.get("changeSummary")) != null ? str(body.get("changeSummary")) : "回滚至版本 v" + src.get("version_no"), eff != null ? eff : now(), me, now());
        long newId = Long.parseLong(String.valueOf(task.get("id")));
        Map<String,Object> after = one("select * from slx_app_config_version where tenant_id=? and id=?", currentTenant(), newId);
        Map<String,Object> out = new LinkedHashMap<>();
        out.put("versionId", String.valueOf(newId)); out.put("versionNo", nextNo); out.put("sourceVersionId", String.valueOf(sourceId));
        out.put("status", "published"); out.put("effectiveAt", iso(toLdt(after.get("effective_at"))));
        out.put("publishedAt", iso(toLdt(after.get("published_at")))); out.put("createdAt", iso(toLdt(after.get("create_time"))));
        return out;
    }
    // ============================================================ App 搜索/开关/邀请/关于
    public Map<String, Object> searchGet() {
        Map<String, Object> merged = new LinkedHashMap<>(getConfig("shlx.app.search_config", Map.of()));
        merged.putIfAbsent("hotSearchWords", List.of());
        merged.putIfAbsent("hotSpots", List.of());
        merged.putIfAbsent("rateHotUniversities", List.of());
        return merged;
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> searchUpdate(Map<String, Object> body) {
        if (body == null || !(body.get("hotSearchWords") instanceof List<?>) || !(body.get("hotSpots") instanceof List<?>) || !(body.get("rateHotUniversities") instanceof List<?>)) throw new ServiceException("hotSearchWords、hotSpots、rateHotUniversities 必填", 40001);
        saveConfig("shlx.app.search_config", "App 搜索配置", body);
        // 同步热词与热点到运行表
        if (body.get("hotSearchWords") instanceof List<?> words) {
            for (Object o : words) if (o instanceof Map<?,?> m) {
                String scene = m.get("scene") != null ? String.valueOf(m.get("scene")) : "global";
                String kw = m.get("keyword") != null ? String.valueOf(m.get("keyword")) : null;
                if (kw == null) continue;
                Integer exists = jdbc.queryForObject("select count(*) from slx_hot_search where tenant_id=? and scene=? and keyword=?", Integer.class, currentTenant(), scene, kw);
                if (exists == null || exists == 0) {
                    jdbc.update("insert into slx_hot_search (id, tenant_id, scene, keyword, sort, status, start_at, end_at, create_time, update_time) values (?,?,?,?,?,?,?,?,?,?)",
                        IdWorker.getId(), currentTenant(), scene, kw, m.get("sort") != null ? m.get("sort") : 0, m.get("status") != null ? m.get("status") : "published", m.get("startAt"), m.get("endAt"), now(), now());
                } else {
                    jdbc.update("update slx_hot_search set sort=?, status=?, update_time=? where tenant_id=? and scene=? and keyword=?", m.get("sort") != null ? m.get("sort") : 0, m.get("status") != null ? m.get("status") : "published", now(), currentTenant(), scene, kw);
                }
            }
        }
        return searchGet();
    }
    public Map<String, Object> switchesGet() {
        List<Map<String,Object>> items = jdbc.queryForList("select * from slx_feature_switch where tenant_id=? order by id asc", currentTenant()).stream().map(crud::camelRow).toList();
        return Map.of("items", items);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> switchesUpdate(Map<String, Object> body) {
        if (body == null || !(body.get("items") instanceof List<?> list)) throw new ServiceException("items 必填且为数组", 40001);
        for (Object o : list) if (o instanceof Map<?,?> m) {
            if (m.get("switchKey") == null) throw new ServiceException("switchKey 必填", 40001);
            Object enabled = m.get("enabled") instanceof Boolean b ? (b ? 1 : 0) : m.get("enabled");
            Object scope = m.get("identityScope");
            String scopeJson = scope == null ? null : (scope instanceof String str && str.startsWith("[") ? str : JsonUtils.toJsonString(scope));
            Integer exists = jdbc.queryForObject("select count(*) from slx_feature_switch where tenant_id=? and switch_key=?", Integer.class, currentTenant(), m.get("switchKey"));
            if (exists != null && exists > 0) {
                jdbc.update("update slx_feature_switch set name=coalesce(?,name), enabled=coalesce(?,enabled), identity_scope=coalesce(?,identity_scope), update_time=? where tenant_id=? and switch_key=?",
                    m.get("name"), enabled, scopeJson, now(), currentTenant(), m.get("switchKey"));
            } else {
                jdbc.update("insert into slx_feature_switch (id, tenant_id, switch_key, name, enabled, identity_scope, create_time, update_time) values (?,?,?,?,?,?,?,?)",
                    IdWorker.getId(), currentTenant(), m.get("switchKey"), m.get("name") != null ? m.get("name") : m.get("switchKey"), enabled != null ? enabled : 0, scopeJson, now(), now());
            }
        }
        return switchesGet();
    }
    public Map<String, Object> inviteGet() { return getConfig("shlx.app.invite_config", Map.of("enabled", false, "rules", List.of(), "posterTemplate", "")); }
    public Map<String, Object> inviteUpdate(Map<String, Object> body) { if (body == null || body.isEmpty()) throw new ServiceException("配置不能为空", 40001); saveConfig("shlx.app.invite_config", "邀请配置", body); return inviteGet(); }
    public Map<String, Object> aboutGet() { return getConfig("shlx.app.about_config", Map.of("appName", "闪留学", "version", "2.0.0", "intro", "", "contacts", List.of())); }
    public Map<String, Object> aboutUpdate(Map<String, Object> body) { if (body == null || body.isEmpty()) throw new ServiceException("配置不能为空", 40001); saveConfig("shlx.app.about_config", "关于我们配置", body); return aboutGet(); }

    private int nextConfigVersion(String type, String identity) {
        Integer n = jdbc.queryForObject("select coalesce(max(version_no),0)+1 from slx_app_config_version where tenant_id=? and config_type=? and identity_scope=?", Integer.class, currentTenant(), type, identity);
        return n == null ? 1 : n;
    }
    private Map<String, Object> insertConfigVersion(String type, String identity, int versionNo, String status, Object config, String summary, LocalDateTime eff, Long publishedBy, LocalDateTime publishedAt) {
        long id = IdWorker.getId(); LocalDateTime now = now();
        Object json = config instanceof String s ? s : json(config);
        jdbc.update("insert into slx_app_config_version (id, tenant_id, config_type, identity_scope, version_no, status, config_json, change_summary, effective_at, published_by, published_at, create_time, update_time) values (?,?,?,?,?,?,?,?,?,?,?,?,?)",
            id, currentTenant(), type, identity, versionNo, status, json, summary, eff, publishedBy, publishedAt, now, now);
        Map<String, Object> out = new LinkedHashMap<>(); out.put("id", id); return out;
    }
    private Map<String, Object> homeVersionView(Map<String,Object> raw) {
        Map<String,Object> v = crud.camelRow(raw);
        Object cfg = v.get("configJson");
        if (cfg == null && raw.get("config_json") != null) cfg = parseJsonObj(String.valueOf(raw.get("config_json")));
        v.put("config", cfg);
        v.remove("configJson");
        // 保留 summary 字段，兼容 camelCase 与契约命名
        v.putIfAbsent("configType", raw.get("config_type"));
        return v;
    }
    private Map<String,Object> one(String sql, Object... args) {
        List<Map<String,Object>> rows = jdbc.queryForList(sql, args);
        if (rows.isEmpty()) throw new ServiceException("记录不存在", 40401);
        return rows.get(0);
    }
    private Object parseJsonObj(String s) { try { return JSON.readValue(s, Object.class); } catch (Exception e) { return s; } }
    private LocalDateTime toLdt(Object v) {
        if (v == null) return null;
        if (v instanceof LocalDateTime l) return l;
        if (v instanceof java.sql.Timestamp t) return t.toLocalDateTime();
        try { return LocalDateTime.parse(String.valueOf(v).replace(' ', 'T')); } catch (Exception e) { return null; }
    }
    private Map<String,Object> toCamelMap(Map<String,Object> snake) {
        Map<String,Object> m = new LinkedHashMap<>();
        snake.forEach((k,v) -> m.put(ShlxAdminCrudSupport.snakeToCamel(k), v));
        return m;
    }
    private String str(Object v) { return v == null ? null : String.valueOf(v); }
    private String targetValue(Object targetJson, String key) {
        if (targetJson == null) return "";
        try { Object o = JSON.readValue(String.valueOf(targetJson), Map.class); if (o instanceof Map<?,?> m && m.get(key) != null) return String.valueOf(m.get(key)); } catch (Exception ignored) {}
        return "";
    }

    // ============================================================ 数据分析
    public Map<String, Object> analyticsOverview(Map<String, String> q) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("users", userStats(q));
        out.put("content", contentStats(q));
        out.put("appointments", appointmentStats(q));
        out.put("trade", tradeStats(q));
        out.put("community", communityStats(q));
        out.put("remittance", remittanceStats(q));
        out.put("teachers", teacherStats(q));
        out.put("generatedAt", iso(now()));
        return out;
    }
    public Map<String, Object> analyticsUsers(Map<String, String> q) {
        Map<String, Object> out = userStats(q);
        List<Map<String,Object>> byIdentity = jdbc.queryForList("select coalesce(identity,'unknown') identity, count(*) cnt from slx_app_user where tenant_id=? group by identity", currentTenant()).stream().map(crud::camelRow).toList();
        out.put("byIdentity", byIdentity);
        return out;
    }
    private Map<String, Object> userStats(Map<String,String> q) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("total", count("select count(*) from slx_app_user where tenant_id=?", currentTenant()));
        m.put("active", count("select count(*) from slx_app_user where tenant_id=? and status='active'", currentTenant()));
        m.put("newInRange", countRange("slx_app_user", q));
        m.put("todayNew", count("select count(*) from slx_app_user where tenant_id=? and date(create_time)=curdate()", currentTenant()));
        return m;
    }
    public Map<String, Object> analyticsContent(Map<String, String> q) {
        Map<String,Object> m = contentStats(q);
        m.put("topPosts", jdbc.queryForList("select id, title, like_count, comment_count, browse_count from slx_post where tenant_id=? order by browse_count desc limit 10", currentTenant()).stream().map(crud::camelRow).toList());
        return m;
    }
    private Map<String, Object> contentStats(Map<String,String> q) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("posts", countRange("slx_post", q)); m.put("comments", count("select count(*) from slx_comment where tenant_id=?", currentTenant()));
        m.put("discussions", count("select count(*) from slx_discussion where tenant_id=?", currentTenant()));
        m.put("universities", count("select count(*) from slx_university where tenant_id=?", currentTenant()));
        m.put("majors", count("select count(*) from slx_major where tenant_id=?", currentTenant()));
        return m;
    }
    public Map<String, Object> analyticsAppointments(Map<String, String> q) {
        Map<String,Object> m = appointmentStats(q);
        m.put("byStatus", jdbc.queryForList("select status, count(*) cnt from slx_appointment where tenant_id=? group by status", currentTenant()).stream().map(crud::camelRow).toList());
        m.put("byIdentity", jdbc.queryForList("select coalesce(identity_type,'unknown') identity_type, count(*) cnt from slx_appointment where tenant_id=? group by identity_type", currentTenant()).stream().map(crud::camelRow).toList());
        return m;
    }
    private Map<String, Object> appointmentStats(Map<String,String> q) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("total", countRange("slx_appointment", q));
        m.put("completed", count("select count(*) from slx_appointment where tenant_id=? and status='completed'", currentTenant()));
        m.put("pending", count("select count(*) from slx_appointment where tenant_id=? and status in ('pending','pending_response','accepted')", currentTenant()));
        return m;
    }
    public Map<String, Object> analyticsTrade(Map<String, String> q) {
        Map<String,Object> m = tradeStats(q);
        m.put("byStatus", jdbc.queryForList("select status, count(*) cnt, coalesce(sum(paid_amount),0) amount from slx_order where tenant_id=? group by status", currentTenant()).stream().map(crud::camelRow).toList());
        return m;
    }
    private Map<String, Object> tradeStats(Map<String,String> q) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("orderCount", countRange("slx_order", q));
        m.put("paidCount", count("select count(*) from slx_order where tenant_id=? and paid_at is not null", currentTenant()));
        m.put("gmv", scalarDecimal("select coalesce(sum(paid_amount),0) from slx_order where tenant_id=?", currentTenant()));
        m.put("refundCount", count("select count(*) from slx_order where tenant_id=? and status='refunded'", currentTenant()));
        return m;
    }
    public Map<String, Object> analyticsCommunity(Map<String, String> q) {
        Map<String,Object> m = communityStats(q);
        m.put("byReportStatus", jdbc.queryForList("select status, count(*) cnt from slx_report where tenant_id=? group by status", currentTenant()).stream().map(crud::camelRow).toList());
        return m;
    }
    private Map<String, Object> communityStats(Map<String,String> q) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("posts", countRange("slx_post", q)); m.put("comments", count("select count(*) from slx_comment where tenant_id=?", currentTenant()));
        m.put("reports", count("select count(*) from slx_report where tenant_id=?", currentTenant()));
        m.put("appeals", count("select count(*) from slx_appeal where tenant_id=?", currentTenant()));
        return m;
    }
    public Map<String, Object> analyticsRemittance(Map<String, String> q) {
        Map<String,Object> m = remittanceStats(q);
        m.put("byStatus", jdbc.queryForList("select status, count(*) cnt, coalesce(sum(amount),0) amount from slx_remittance_record where tenant_id=? group by status", currentTenant()).stream().map(crud::camelRow).toList());
        return m;
    }
    private Map<String, Object> remittanceStats(Map<String,String> q) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("count", countRange("slx_remittance_record", q));
        m.put("amount", scalarDecimal("select coalesce(sum(amount),0) from slx_remittance_record where tenant_id=?", currentTenant()));
        m.put("approved", count("select count(*) from slx_remittance_record where tenant_id=? and status='approved'", currentTenant()));
        m.put("pending", count("select count(*) from slx_remittance_record where tenant_id=? and status in ('pending','submitted','pending_review','pending_recheck')", currentTenant()));
        return m;
    }
    public Map<String, Object> analyticsTeachers(Map<String, String> q) {
        Map<String,Object> m = teacherStats(q);
        m.put("byStatus", jdbc.queryForList("select status, count(*) cnt from slx_teacher_certification where tenant_id=? group by status", currentTenant()).stream().map(crud::camelRow).toList());
        return m;
    }
    private Map<String, Object> teacherStats(Map<String,String> q) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("profileCount", count("select count(*) from slx_teacher_profile where tenant_id=?", currentTenant()));
        m.put("certified", count("select count(*) from slx_teacher_certification where tenant_id=? and status='approved'", currentTenant()));
        m.put("pendingCert", count("select count(*) from slx_teacher_certification where tenant_id=? and status='pending'", currentTenant()));
        return m;
    }
    public TableDataInfo<Map<String, Object>> metricDefinitions(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_metric_def", q, List.of("metric_key", "name"), null, null, null, "metric_key", "asc", page, pageSize, null, null);
    }
    public Map<String, Object> analyticsExportCreate(Map<String, Object> body) {
        if (body == null || body.get("module") == null) throw new ServiceException("module 必填", 40001);
        Map<String, Object> b = new HashMap<>(body);
        b.put("status", "pending_approval"); b.put("applicantId", String.valueOf(LoginHelper.getUserId()));
        Map<String, Object> task = crud.create("slx_export_task", b, Set.of("module", "query", "fields", "status", "applicantId", "remark"), null);
        return task;
    }
    public Map<String, Object> analyticsExportCreate(String module, Map<String, Object> body) {
        if (body == null) body = new HashMap<>();
        Map<String, Object> b = new HashMap<>(body); b.put("module", module);
        return analyticsExportCreate(b);
    }

    private int count(String sql, Object... args) { Integer n = jdbc.queryForObject(sql, Integer.class, args); return n == null ? 0 : n; }
    private int countRange(String table, Map<String,String> q) {
        StringBuilder w = new StringBuilder(" where tenant_id=? "); List<Object> args = new ArrayList<>(); args.add(currentTenant());
        String from = q == null ? null : (q.get("dateFrom") != null ? q.get("dateFrom") : q.get("createdAtFrom"));
        String to = q == null ? null : (q.get("dateTo") != null ? q.get("dateTo") : q.get("createdAtTo"));
        LocalDateTime df = parseDateTime(from, "dateFrom"), dt = parseDateTime(to, "dateTo");
        if (df != null) { w.append(" and create_time>=? "); args.add(df); }
        if (dt != null) { w.append(" and create_time<=? "); args.add(dt); }
        Integer n = jdbc.queryForObject("select count(*) from " + table + w, Integer.class, args.toArray());
        return n == null ? 0 : n;
    }
    private BigDecimal scalarDecimal(String sql, Object... args) { BigDecimal v = jdbc.queryForObject(sql, BigDecimal.class, args); return v == null ? BigDecimal.ZERO : v; }

    // ============================================================ 系统管理：角色/权限/日志/导出/审批
    public TableDataInfo<Map<String, Object>> sysRoleList(Map<String, String> q, Integer page, Integer pageSize) {
        StringBuilder w = new StringBuilder(" where tenant_id=? and del_flag='0' "); List<Object> args = new ArrayList<>(); args.add(currentTenant());
        if (q.get("keyword") != null && !q.get("keyword").isBlank()) { w.append(" and (role_name like ? or role_key like ?) "); args.add("%" + q.get("keyword").trim() + "%"); args.add("%" + q.get("keyword").trim() + "%"); }
        if (q.get("status") != null && !q.get("status").isBlank()) { w.append(" and status=? "); args.add(q.get("status")); }
        int p = page == null ? 1 : page, s = pageSize == null ? 20 : pageSize;
        Integer total = jdbc.queryForObject("select count(*) from sys_role" + w, Integer.class, args.toArray());
        List<Object> a2 = new ArrayList<>(args); a2.add(s); a2.add((p - 1) * s);
        List<Map<String,Object>> rows = new ArrayList<>();
        for (Map<String,Object> r : jdbc.queryForList("select * from sys_role" + w + " order by role_sort asc, role_id asc limit ? offset ?", a2.toArray())) {
            Map<String,Object> m = crud.camelRow(r);
            m.put("id", String.valueOf(r.get("role_id"))); m.put("roleId", String.valueOf(r.get("role_id")));
            m.put("permissionIds", jdbc.queryForList("select menu_id from sys_role_menu where role_id=?", String.class, r.get("role_id")));
            rows.add(m);
        }
        return new TableDataInfo<>(rows, total == null ? 0 : total);
    }
    public Map<String, Object> sysRoleGet(String id) {
        long rid = parseId(id, "roleId");
        Map<String,Object> r = one("select * from sys_role where tenant_id=? and role_id=?", currentTenant(), rid);
        Map<String,Object> m = crud.camelRow(r);
        m.put("id", String.valueOf(rid)); m.put("roleId", String.valueOf(rid));
        List<String> perms = jdbc.queryForList("select rm.menu_id from sys_role_menu rm join sys_menu mn on mn.menu_id=rm.menu_id where rm.role_id=? and mn.status='0'", String.class, rid);
        m.put("permissionIds", perms); m.put("permissions", perms);
        return m;
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> sysRoleCreate(Map<String, Object> body) {
        if (body == null || body.get("roleName") == null || body.get("roleKey") == null) throw new ServiceException("roleName 与 roleKey 必填", 40001);
        Integer dup = jdbc.queryForObject("select count(*) from sys_role where tenant_id=? and role_key=? and del_flag='0'", Integer.class, currentTenant(), body.get("roleKey"));
        if (dup != null && dup > 0) throw new ServiceException("roleKey 已存在", 40903);
        int id = jdbc.queryForObject("select coalesce(max(role_id),0)+1 from sys_role", Integer.class);
        jdbc.update("insert into sys_role (role_id, tenant_id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status, del_flag, create_time, update_time, remark, biz_data_scope, is_builtin) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
            id, currentTenant(), body.get("roleName"), body.get("roleKey"), body.get("roleSort") != null ? body.get("roleSort") : 0,
            body.get("dataScope") != null ? body.get("dataScope") : "1", 1, 1, body.get("status") != null ? body.get("status") : "0", "0", now(), now(), body.get("remark"), body.get("bizDataScope") != null ? body.get("bizDataScope") : "all", 0);
        return sysRoleGet(String.valueOf(id));
    }
    public Map<String, Object> sysRoleUpdate(String id, Map<String, Object> body) {
        long rid = parseId(id, "roleId");
        one("select role_id from sys_role where tenant_id=? and role_id=?", currentTenant(), rid);
        if (body == null) body = new HashMap<>();
        Set<String> allowed = Set.of("roleName", "roleKey", "roleSort", "status", "remark", "dataScope", "bizDataScope");
        List<String> sets = new ArrayList<>(); List<Object> args = new ArrayList<>();
        for (String k : allowed) if (body.containsKey(k)) { sets.add(ShlxAdminCrudSupport.camelToSnake(k) + "=?"); args.add(body.get(k)); }
        if (sets.isEmpty()) throw new ServiceException("没有可更新字段", 40001);
        sets.add("update_time=?"); args.add(now()); args.add(currentTenant()); args.add(rid);
        jdbc.update("update sys_role set " + String.join(",", sets) + " where tenant_id=? and role_id=?", args.toArray());
        return sysRoleGet(id);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> sysRolePermissionsUpdate(String id, Map<String, Object> body) {
        long rid = parseId(id, "roleId"); one("select role_id from sys_role where tenant_id=? and role_id=?", currentTenant(), rid);
        Object ids = body == null ? null : (body.get("permissionIds") != null ? body.get("permissionIds") : body.get("menuIds"));
        if (!(ids instanceof List<?> list)) throw new ServiceException("permissionIds 必填且为数组", 40001);
        jdbc.update("delete from sys_role_menu where role_id=?", rid);
        for (Object o : list) jdbc.update("insert ignore into sys_role_menu (role_id, menu_id) values (?,?)", rid, parseId(String.valueOf(o), "permissionId"));
        return sysRoleGet(id);
    }
    public TableDataInfo<Map<String, Object>> sysPermissionList(Map<String, String> q, Integer page, Integer pageSize) {
        StringBuilder w = new StringBuilder(" where status='0' "); List<Object> args = new ArrayList<>();
        if (q.get("keyword") != null && !q.get("keyword").isBlank()) { w.append(" and (menu_name like ? or perms like ?) "); args.add("%" + q.get("keyword").trim() + "%"); args.add("%" + q.get("keyword").trim() + "%"); }
        int p = page == null ? 1 : page, s = pageSize == null ? 200 : pageSize;
        Integer total = jdbc.queryForObject("select count(*) from sys_menu" + w, Integer.class, args.toArray());
        List<Object> a2 = new ArrayList<>(args); a2.add(s); a2.add((p - 1) * s);
        List<Map<String,Object>> rows = new ArrayList<>();
        for (Map<String,Object> r : jdbc.queryForList("select * from sys_menu" + w + " order by parent_id asc, order_num asc, menu_id asc limit ? offset ?", a2.toArray())) {
            Map<String,Object> m = crud.camelRow(r);
            m.put("id", String.valueOf(r.get("menu_id"))); m.put("permissionId", String.valueOf(r.get("menu_id")));
            rows.add(m);
        }
        return new TableDataInfo<>(rows, total == null ? 0 : total);
    }
    public TableDataInfo<Map<String, Object>> loginLogList(Map<String, String> q, Integer page, Integer pageSize) {
        StringBuilder w = new StringBuilder(" where tenant_id=? "); List<Object> args = new ArrayList<>(); args.add(currentTenant());
        if (q.get("keyword") != null && !q.get("keyword").isBlank()) { w.append(" and user_name like ? "); args.add("%" + q.get("keyword").trim() + "%"); }
        if (q.get("username") != null && !q.get("username").isBlank()) { w.append(" and user_name=? "); args.add(q.get("username")); }
        if (q.get("status") != null && !q.get("status").isBlank()) { w.append(" and status=? "); args.add(q.get("status")); }
        LocalDateTime df = parseDateTime(q.get("dateFrom") != null ? q.get("dateFrom") : q.get("createdAtFrom"), "dateFrom");
        LocalDateTime dt = parseDateTime(q.get("dateTo") != null ? q.get("dateTo") : q.get("createdAtTo"), "dateTo");
        if (df != null) { w.append(" and login_time>=? "); args.add(df); }
        if (dt != null) { w.append(" and login_time<=? "); args.add(dt); }
        int p = page == null ? 1 : page, s = pageSize == null ? 20 : pageSize;
        Integer total = jdbc.queryForObject("select count(*) from sys_logininfor" + w, Integer.class, args.toArray());
        List<Object> a2 = new ArrayList<>(args); a2.add(s); a2.add((p - 1) * s);
        List<Map<String,Object>> rows = jdbc.queryForList("select * from sys_logininfor" + w + " order by login_time desc, info_id desc limit ? offset ?", a2.toArray()).stream().map(crud::camelRow).toList();
        return new TableDataInfo<>(rows, total == null ? 0 : total);
    }
    public TableDataInfo<Map<String, Object>> sensitiveLogList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_sensitive_access_log", q, List.of("scene", "reason"), "create_time", q.get("createdAtFrom"), q.get("createdAtTo"), null, null, page, pageSize, null, null);
    }
    public TableDataInfo<Map<String, Object>> exportTaskList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_export_task", q, List.of("module", "file_name"), "create_time", q.get("createdAtFrom"), q.get("createdAtTo"), null, null, page, pageSize, null, null);
    }
    public Map<String, Object> exportTaskCreate(Map<String, Object> body) {
        if (body == null || body.get("module") == null) throw new ServiceException("module 必填", 40001);
        Map<String, Object> b = new HashMap<>(body);
        b.put("status", "pending_approval"); b.put("applicantId", String.valueOf(LoginHelper.getUserId())); b.put("downloadCount", 0);
        return crud.create("slx_export_task", b, Set.of("module", "query", "fields", "status", "applicantId", "remark", "downloadCount"), null);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> exportTaskApprove(String id, Map<String, Object> body) {
        long tid = parseId(id, "id"); Map<String,Object> t = crud.get("slx_export_task", id);
        if (!"pending_approval".equals(String.valueOf(t.get("status")))) throw new ServiceException("仅待审批导出任务可审批", 40901);
        long me = LoginHelper.getUserId();
        if (String.valueOf(me).equals(String.valueOf(t.get("applicantId")))) throw new ServiceException("申请人与审批人不得相同", 40901);
        LocalDateTime expires = now().plusHours(24);
        String fileName = t.get("fileName") != null ? String.valueOf(t.get("fileName")) : t.get("module") + "-" + System.currentTimeMillis() + ".xlsx";
        crud.setFields("slx_export_task", tid, Map.of("status", "approved", "approverId", me, "fileId", String.valueOf(IdWorker.getId()), "fileName", fileName, "expiresAt", expires));
        return crud.get("slx_export_task", id);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> exportTaskReject(String id, Map<String, Object> body) {
        long tid = parseId(id, "id"); Map<String,Object> t = crud.get("slx_export_task", id);
        if (!"pending_approval".equals(String.valueOf(t.get("status")))) throw new ServiceException("仅待审批导出任务可拒绝", 40901);
        crud.setFields("slx_export_task", tid, Map.of("status", "rejected", "approverId", LoginHelper.getUserId(), "remark", body != null && body.get("remark") != null ? String.valueOf(body.get("remark")) : "拒绝导出"));
        return crud.get("slx_export_task", id);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> exportTaskDownload(String id) {
        long tid = parseId(id, "id"); Map<String,Object> t = crud.get("slx_export_task", id);
        if (!List.of("approved", "success", "completed").contains(String.valueOf(t.get("status")))) throw new ServiceException("导出任务未通过审批，不可下载", 40901);
        LocalDateTime exp = toLdt(t.get("expiresAt"));
        if (exp != null && exp.isBefore(now())) throw new ServiceException("下载链接已过期", 40901);
        int dc = ((Number) t.getOrDefault("downloadCount", 0)).intValue() + 1;
        crud.setFields("slx_export_task", tid, Map.of("downloadCount", dc));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("taskId", String.valueOf(tid));
        out.put("downloadUrl", "/shlx/sys/export-tasks/" + tid + "/file?token=" + IdWorker.getId());
        out.put("fileName", t.get("fileName"));
        out.put("expiresAt", iso(exp != null ? exp : now().plusHours(24)));
        out.put("watermarked", true);
        out.put("downloadCount", dc);
        return out;
    }
    public TableDataInfo<Map<String, Object>> approvalList(Map<String, String> q, Integer page, Integer pageSize) {
        return crud.list("slx_approval", q, List.of("title", "biz_type"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    public Map<String, Object> approvalDecision(String id, Map<String, Object> body) {
        long aid = parseId(id, "id"); Map<String,Object> ap = crud.get("slx_approval", id);
        if (!"pending".equals(String.valueOf(ap.get("status")))) throw new ServiceException("仅待审批记录可处理", 40901);
        String action = body == null || body.get("action") == null ? "" : String.valueOf(body.get("action"));
        String to;
        if (List.of("approve", "approved", "pass").contains(action)) to = "approved";
        else if (List.of("reject", "rejected").contains(action)) to = "rejected";
        else throw new ServiceException("action 仅支持 approve/reject", 40001);
        Map<String,Object> f = new LinkedHashMap<>(); f.put("status", to); f.put("approvedBy", LoginHelper.getUserId()); f.put("approvedAt", now());
        if (body.get("remark") != null) f.put("resultRemark", body.get("remark"));
        if (body.get("resultRemark") != null) f.put("resultRemark", body.get("resultRemark"));
        crud.setFields("slx_approval", aid, f);
        return crud.get("slx_approval", id);
    }

    // ============================================================ sys_config helper
    private Map<String, Object> getConfig(String key, Map<String, Object> def) {
        List<Map<String, Object>> rows = jdbc.queryForList("select config_value from sys_config where config_key=? limit 1", key);
        if (rows.isEmpty()) return new LinkedHashMap<>(def);
        try { return JSON.readValue(String.valueOf(rows.get(0).get("config_value")), Map.class); }
        catch (Exception e) { return new LinkedHashMap<>(def); }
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
}
