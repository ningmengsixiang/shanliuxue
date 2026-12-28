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

/** 管理端内容/院校域：院校 17、内容源 4、联盟 4、专业 7、榜单 7、案例 5、招生项目 6、机构 4、学分转化 6+2、热点院校 2。 */
@Service
@RequiredArgsConstructor
public class ShlxAdminCatalogService {

    private final ShlxAdminCrudSupport crud;
    private final JdbcTemplate jdbc;

    private static final Set<String> UNIV = Set.of("cnName", "enName", "abbreviation", "aliases", "logoFileId", "coverFileId", "countryCode", "regionCode", "province", "city", "introRich", "leagueIds", "status", "sortWeight", "sourceId");
    private static final Set<String> SOURCE = Set.of("name", "scope", "authStatus", "authProofFileId", "updateFrequency", "ownerName", "enabled", "remark");
    private static final Set<String> LEAGUE = Set.of("name", "enName", "introRich", "logoFileId", "sort", "status", "universityIds");
    private static final Set<String> MAJOR = Set.of("cnName", "enName", "categoryCode", "disciplineCode", "definitionRich", "branches", "courses", "employmentRich", "status", "sort");
    private static final Set<String> BOARD = Set.of("name", "publisher", "publisherLogoFileId", "year", "category", "scope", "introRich", "source", "sourceId", "status", "sort");
    private static final Set<String> CASE = Set.of("title", "coverFileId", "tagCodes", "authorTeacherId", "source", "applyInfo", "backgroundInfo", "storyRich", "analysisRich", "status", "rejectReason");
    private static final Set<String> ENROLL = Set.of("name", "universityId", "institutionId", "majorTags", "duration", "tuitionText", "admissionRateMin", "admissionRateMax", "deadlineText", "termText", "introRich", "totalCostMinUsd", "totalCostMaxUsd", "applicationFeeUsd", "status", "sort");
    private static final Set<String> INST = Set.of("name", "serviceQrFileId", "contactName", "status");
    private static final Set<String> CREDIT = Set.of("name", "universityId", "nature", "serviceFeeCny", "countryCode", "introRich", "status", "sort");

    private Map<String, String> f(String... kv) {
        Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) m.put(kv[i], kv[i + 1]);
        return m;
    }

    // ============================================================ Universities
    public TableDataInfo<Map<String, Object>> universityList(Map<String, String> filters, String dateFrom, String dateTo, String sortBy, String sortOrder, Integer page, Integer pageSize) {
        return crud.list("slx_university", filters, List.of("cn_name", "en_name", "abbreviation"), "create_time", dateFrom, dateTo, sortBy, sortOrder, page, pageSize, null, null);
    }

    public Map<String, Object> universityCreate(Map<String, Object> body) {
        if (body == null || body.get("cnName") == null || String.valueOf(body.get("cnName")).isBlank()) throw new ServiceException("cnName 必填", 40001);
        return crud.create("slx_university", body, UNIV, Map.of("status", "draft"));
    }

    public Map<String, Object> universityGet(String id) {
        Map<String, Object> u = crud.get("slx_university", id);
        u.put("faculties", faculties(id));
        u.put("rankings", jdbc.queryForList("select * from slx_university_ranking where tenant_id=? and university_id=? order by year desc, rank_no asc", currentTenant(), parseId(id, "id")).stream().map(crud::camelRow).toList());
        u.put("admissions", jdbc.queryForList("select * from slx_university_admission_profile where tenant_id=? and university_id=? order by id asc", currentTenant(), parseId(id, "id")).stream().map(crud::camelRow).toList());
        return u;
    }

    public Map<String, Object> universityUpdate(String id, Map<String, Object> body) { return crud.update("slx_university", id, body, UNIV); }

    public Map<String, Object> universityPublish(String id) {
        Map<String, Object> u = crud.get("slx_university", id);
        long uid = parseId(id, "id");
        LocalDateTime now = now();
        long verId = IdWorker.getId();
        int nextNo = jdbc.queryForObject("select coalesce(max(version_no),0)+1 from slx_content_version where tenant_id=? and biz_type='university' and biz_id=?", Integer.class, currentTenant(), uid);
        try {
            jdbc.update("update slx_content_version set is_current=0 where tenant_id=? and biz_type='university' and biz_id=?", currentTenant(), uid);
        } catch (Exception ignored) {}
        jdbc.update("insert into slx_content_version (id, tenant_id, biz_type, biz_id, version_no, snapshot_json, is_current, create_time, update_time) values (?,?,?,?,?,?,?,?,?)",
            verId, currentTenant(), "university", uid, nextNo, writeJson(u), 1, now, now);
        crud.setFields("slx_university", uid, Map.of("status", "published", "published_version_id", verId));
        Map<String, Object> out = crud.get("slx_university", id);
        out.put("versionId", String.valueOf(verId));
        out.put("versionNo", nextNo);
        return out;
    }

    public Map<String, Object> universityOffline(String id) {
        long uid = parseId(id, "id");
        crud.get("slx_university", id);
        try { jdbc.update("update slx_content_version set is_current=0 where tenant_id=? and biz_type='university' and biz_id=?", currentTenant(), uid); } catch (Exception ignored) {}
        crud.setFields("slx_university", uid, Map.of("status", "offline"));
        return crud.get("slx_university", id);
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> universityImport(Map<String, Object> body) {
        Object items = body == null ? null : body.get("items");
        if (!(items instanceof List<?> list) || list.isEmpty()) throw new ServiceException("items 必填且非空", 40001);
        int ok = 0, fail = 0;
        List<Map<String, Object>> errors = new ArrayList<>();
        int row = 1;
        for (Object o : list) {
            try {
                if (!(o instanceof Map<?, ?> m)) throw new ServiceException("行格式错误", 40001);
                Map<String, Object> mm = new HashMap<>();
                m.forEach((k, v) -> mm.put(String.valueOf(k), v));
                Object cn = mm.get("cnName") != null ? mm.get("cnName") : mm.get("cn_name");
                Object en = mm.get("enName") != null ? mm.get("enName") : mm.get("en_name");
                if (cn == null || String.valueOf(cn).isBlank()) throw new ServiceException("cnName 必填", 40001);
                Map<String, Object> b = new HashMap<>(mm);
                b.put("cnName", cn); if (en != null) b.put("enName", en);
                crud.create("slx_university", b, UNIV, Map.of("status", "draft"));
                ok++;
            } catch (Exception e) {
                fail++;
                errors.add(Map.of("rowNo", row, "message", String.valueOf(e.getMessage())));
            }
            row++;
        }
        return Map.of("total", list.size(), "inserted", ok, "failed", fail, "errors", errors);
    }

    public Map<String, Object> universityExport(Map<String, Object> body) {
        LocalDateTime now = now();
        long id = IdWorker.getId();
        int total = count("select count(*) from slx_university where tenant_id=?", currentTenant());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("taskId", String.valueOf(id));
        out.put("status", "success");
        out.put("totalRows", total);
        out.put("fileName", "universities-" + System.currentTimeMillis() + ".xlsx");
        out.put("createdAt", iso(now));
        return out;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> universityRankingSave(String id, Map<String, Object> body) {
        long uid = parseId(id, "id");
        crud.get("slx_university", id);
        Object items = body == null ? null : (body.get("items") != null ? body.get("items") : body.get("rankings"));
        if (!(items instanceof List<?> list)) throw new ServiceException("items 必填且为数组", 40001);
        jdbc.update("delete from slx_university_ranking where tenant_id=? and university_id=?", currentTenant(), uid);
        LocalDateTime now = now();
        for (Object o : list) {
            if (!(o instanceof Map<?, ?> m)) continue;
            Long sourceId = null;
            if (m.get("sourceId") != null && String.valueOf(m.get("sourceId")).matches("\\d+")) {
                sourceId = Long.parseLong(String.valueOf(m.get("sourceId")));
            }
            jdbc.update("insert into slx_university_ranking (id, tenant_id, university_id, source, source_id, scope, region_name, rank_no, year, create_time, update_time) values (?,?,?,?,?,?,?,?,?,?,?)",
                IdWorker.getId(), currentTenant(), uid, m.get("source"), sourceId, m.get("scope"), m.get("regionName"), m.get("rankNo"), m.get("year"), now, now);
        }
        return Map.of("universityId", String.valueOf(uid), "count", list.size(), "updatedAt", iso(now));
    }

    public List<Map<String, Object>> admissions(String id) {
        crud.get("slx_university", id);
        return jdbc.queryForList("select * from slx_university_admission_profile where tenant_id=? and university_id=? order by id asc", currentTenant(), parseId(id, "id")).stream().map(crud::camelRow).toList();
    }

    public Map<String, Object> admissionsSave(String id, Map<String, Object> body) {
        long uid = parseId(id, "id");
        crud.get("slx_university", id);
        Object items = body == null ? null : body.get("items");
        if (items instanceof List<?> list) {
            for (Object o : list) if (o instanceof Map<?, ?> m) {
                Map<String, Object> mm = new HashMap<>(); m.forEach((k, v) -> mm.put(String.valueOf(k), v));
                admissionSave(id, String.valueOf(mm.getOrDefault("stage", "bachelor")), mm);
            }
            return Map.of("universityId", String.valueOf(uid), "admissions", admissions(id));
        }
        throw new ServiceException("items 必填且为数组", 40001);
    }

    public Map<String, Object> admissionGet(String id, String stage) {
        long uid = parseId(id, "id");
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_university_admission_profile where tenant_id=? and university_id=? and stage=? limit 1", currentTenant(), uid, stage);
        if (rows.isEmpty()) throw new ServiceException("录取要求不存在", 40401);
        return crud.camelRow(rows.get(0));
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> admissionSave(String id, String stage, Map<String, Object> body) {
        long uid = parseId(id, "id");
        crud.get("slx_university", id);
        Set<String> fields = Set.of("introRich", "admissionRateMin", "admissionRateMax", "deadlineText", "termText", "totalCostMinUsd", "totalCostMaxUsd", "applicationFeeUsd", "tuitionMinUsd", "tuitionMaxUsd", "accommodationMinUsd", "accommodationMaxUsd", "livingMinUsd", "livingMaxUsd", "examRequirementRich", "materialsRich", "processRich", "sourceNote", "dataUpdatedAt");
        List<Map<String, Object>> rows = jdbc.queryForList("select id from slx_university_admission_profile where tenant_id=? and university_id=? and stage=? limit 1", currentTenant(), uid, stage);
        Map<String, Object> b = body == null ? new HashMap<>() : new HashMap<>(body);
        b.put("universityId", String.valueOf(uid)); b.put("stage", stage);
        if (rows.isEmpty()) {
            Set<String> all = new HashSet<>(fields); all.addAll(Set.of("universityId", "stage"));
            return crud.create("slx_university_admission_profile", b, all, null);
        }
        Map<String, Object> out = crud.update("slx_university_admission_profile", String.valueOf(rows.get(0).get("id")), b, fields);
        out.put("stage", stage);
        return out;
    }

    public List<Map<String, Object>> faculties(String id) {
        return jdbc.queryForList("select * from slx_faculty where tenant_id=? and university_id=? order by sort asc, id asc", currentTenant(), parseId(id, "id")).stream().map(crud::camelRow).toList();
    }

    public Map<String, Object> facultyCreate(String id, Map<String, Object> body) {
        if (body == null || body.get("name") == null || String.valueOf(body.get("name")).isBlank()) throw new ServiceException("name 必填", 40001);
        Map<String, Object> b = new HashMap<>(body);
        b.put("universityId", String.valueOf(parseId(id, "id")));
        return crud.create("slx_faculty", b, Set.of("universityId", "name", "enName", "introRich", "sort", "status"), Map.of("status", "published"));
    }

    public Map<String, Object> facultyUpdate(String id, String facultyId, Map<String, Object> body) {
        long uid = parseId(id, "id"); long fid = parseId(facultyId, "facultyId");
        if (jdbc.queryForList("select id from slx_faculty where tenant_id=? and id=? and university_id=?", currentTenant(), fid, uid).isEmpty()) throw new ServiceException("院系不存在", 40401);
        return crud.update("slx_faculty", facultyId, body, Set.of("name", "enName", "introRich", "sort", "status"));
    }

    public Map<String, Object> facultyDelete(String id, String facultyId) {
        long uid = parseId(id, "id"); long fid = parseId(facultyId, "facultyId");
        if (jdbc.queryForList("select id from slx_faculty where tenant_id=? and id=? and university_id=?", currentTenant(), fid, uid).isEmpty()) throw new ServiceException("院系不存在", 40401);
        return crud.delete("slx_faculty", facultyId);
    }

    // ============================================================ 通用简单资源
    public TableDataInfo<Map<String, Object>> contentSourceList(Map<String, String> filters, Integer page, Integer pageSize) {
        return crud.list("slx_content_source", filters, List.of("name", "owner_name"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    public Map<String, Object> contentSourceCreate(Map<String, Object> body) {
        if (body == null || body.get("name") == null) throw new ServiceException("name 必填", 40001);
        return crud.create("slx_content_source", body, SOURCE, Map.of("enabled", 1, "authStatus", "none"));
    }
    public Map<String, Object> contentSourceGet(String id) { return crud.get("slx_content_source", id); }
    public Map<String, Object> contentSourceUpdate(String id, Map<String, Object> body) { return crud.update("slx_content_source", id, body, SOURCE); }

    public TableDataInfo<Map<String, Object>> leagueList(Map<String, String> filters, Integer page, Integer pageSize) {
        return crud.list("slx_league", filters, List.of("name", "en_name"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> leagueCreate(Map<String, Object> body) {
        if (body == null || body.get("name") == null) throw new ServiceException("name 必填", 40001);
        Map<String, Object> row = crud.create("slx_league", body, LEAGUE, Map.of("status", "published", "sort", 0));
        saveLeagueUniversities(row.get("id").toString(), body.get("universityIds"));
        return leagueGet(row.get("id").toString());
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> leagueUpdate(String id, Map<String, Object> body) {
        crud.update("slx_league", id, body, LEAGUE);
        if (body != null && body.containsKey("universityIds")) saveLeagueUniversities(id, body.get("universityIds"));
        return leagueGet(id);
    }
    private void saveLeagueUniversities(String leagueId, Object ids) {
        if (!(ids instanceof List<?> list)) return;
        long lid = parseId(leagueId, "id");
        jdbc.update("delete from slx_league_university where tenant_id=? and league_id=?", currentTenant(), lid);
        int s = 1;
        for (Object o : list) {
            long uid = parseId(String.valueOf(o), "universityIds");
            jdbc.update("insert into slx_league_university (tenant_id, league_id, university_id, sort, create_time, update_time) values (?,?,?,?,?,?)", currentTenant(), lid, uid, s++, now(), now());
        }
    }
    public Map<String, Object> leagueGet(String id) {
        Map<String, Object> l = crud.get("slx_league", id);
        List<Map<String, Object>> us = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select lu.university_id, lu.sort, u.cn_name, u.en_name from slx_league_university lu left join slx_university u on u.id=lu.university_id where lu.tenant_id=? and lu.league_id=? order by lu.sort asc", currentTenant(), parseId(id, "id"))) {
            Map<String, Object> it = crud.camelRow(r); us.add(it);
        }
        l.put("universities", us);
        l.put("universityIds", us.stream().map(x -> String.valueOf(x.get("universityId"))).toList());
        return l;
    }

    public TableDataInfo<Map<String, Object>> majorList(Map<String, String> filters, Integer page, Integer pageSize) {
        return crud.list("slx_major", filters, List.of("cn_name", "en_name"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    public Map<String, Object> majorCreate(Map<String, Object> body) {
        if (body == null || body.get("cnName") == null) throw new ServiceException("cnName 必填", 40001);
        return crud.create("slx_major", body, MAJOR, Map.of("status", "draft", "sort", 0));
    }
    public Map<String, Object> majorGet(String id) {
        Map<String, Object> m = crud.get("slx_major", id);
        m.put("careers", jdbc.queryForList("select * from slx_major_career where tenant_id=? and major_id=? order by sort asc, id asc", currentTenant(), parseId(id, "id")).stream().map(crud::camelRow).toList());
        return m;
    }
    public Map<String, Object> majorUpdate(String id, Map<String, Object> body) { return crud.update("slx_major", id, body, MAJOR); }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> majorCareersSave(String id, Map<String, Object> body) {
        long mid = parseId(id, "id"); crud.get("slx_major", id);
        Object items = body == null ? null : body.get("careers") != null ? body.get("careers") : body.get("items");
        if (!(items instanceof List<?> list)) throw new ServiceException("careers 必填且为数组", 40001);
        jdbc.update("delete from slx_major_career where tenant_id=? and major_id=?", currentTenant(), mid);
        int sort = 1;
        for (Object o : list) if (o instanceof Map<?, ?> m) {
            jdbc.update("insert into slx_major_career (id, tenant_id, major_id, job_name, job_en_name, avg_salary_usd, salary_year, source, source_id, sort, create_time, update_time) values (?,?,?,?,?,?,?,?,?,?,?,?)",
                IdWorker.getId(), currentTenant(), mid, m.get("jobName"), m.get("jobEnName"), m.get("avgSalaryUsd"), m.get("salaryYear"), m.get("source"), m.get("sourceId"), m.get("sort") != null ? m.get("sort") : sort, now(), now());
            sort++;
        }
        return majorGet(id);
    }
    public Map<String, Object> majorPublish(String id) { crud.get("slx_major", id); crud.setFields("slx_major", parseId(id, "id"), Map.of("status", "published")); return crud.get("slx_major", id); }
    public Map<String, Object> majorOffline(String id) { crud.get("slx_major", id); crud.setFields("slx_major", parseId(id, "id"), Map.of("status", "offline")); return crud.get("slx_major", id); }

    public TableDataInfo<Map<String, Object>> boardList(Map<String, String> filters, Integer page, Integer pageSize) {
        return crud.list("slx_ranking_board", filters, List.of("name", "publisher"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    public Map<String, Object> boardCreate(Map<String, Object> body) {
        if (body == null || body.get("name") == null) throw new ServiceException("name 必填", 40001);
        return crud.create("slx_ranking_board", body, BOARD, Map.of("status", "draft", "sort", 0));
    }
    public Map<String, Object> boardGet(String id) {
        Map<String, Object> b = crud.get("slx_ranking_board", id);
        b.put("itemCount", count("select count(*) from slx_ranking_board_item where tenant_id=? and board_id=?", currentTenant(), parseId(id, "id")));
        return b;
    }
    public Map<String, Object> boardUpdate(String id, Map<String, Object> body) { return crud.update("slx_ranking_board", id, body, BOARD); }
    public TableDataInfo<Map<String, Object>> boardItems(String id, Integer page, Integer pageSize) {
        long bid = parseId(id, "id"); crud.get("slx_ranking_board", id);
        return crud.list("slx_ranking_board_item", Map.of("boardId", String.valueOf(bid)), List.of("university_name"), null, null, null, "rankNo", "asc", page, pageSize, null, null);
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> boardItemsImport(String id, Map<String, Object> body) {
        long bid = parseId(id, "id"); crud.get("slx_ranking_board", id);
        Object items = body == null ? null : body.get("items");
        if (!(items instanceof List<?> list) || list.isEmpty()) throw new ServiceException("items 必填且非空", 40001);
        int ok = 0, fail = 0; List<Map<String, Object>> errors = new ArrayList<>(); int rowNo = 1;
        for (Object o : list) {
            try {
                if (!(o instanceof Map<?, ?> m)) throw new ServiceException("行格式错误", 40001);
                Map<String, Object> mm = new HashMap<>(); m.forEach((k, v) -> mm.put(String.valueOf(k), v));
                mm.put("boardId", String.valueOf(bid));
                crud.create("slx_ranking_board_item", mm, Set.of("boardId", "universityId", "universityName", "rankNo", "matchStatus"), null);
                ok++;
            } catch (Exception e) { fail++; errors.add(Map.of("rowNo", rowNo, "message", String.valueOf(e.getMessage()))); }
            rowNo++;
        }
        return Map.of("total", list.size(), "inserted", ok, "failed", fail, "errors", errors);
    }
    public Map<String, Object> boardPublish(String id) { crud.get("slx_ranking_board", id); crud.setFields("slx_ranking_board", parseId(id, "id"), Map.of("status", "published")); return crud.get("slx_ranking_board", id); }

    public TableDataInfo<Map<String, Object>> caseList(Map<String, String> filters, Integer page, Integer pageSize) {
        return crud.list("slx_global_case", filters, List.of("title"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    public Map<String, Object> caseCreate(Map<String, Object> body) {
        if (body == null || body.get("title") == null) throw new ServiceException("title 必填", 40001);
        return crud.create("slx_global_case", body, CASE, Map.of("status", "pending"));
    }
    public Map<String, Object> caseGet(String id) { return crud.get("slx_global_case", id); }
    public Map<String, Object> caseUpdate(String id, Map<String, Object> body) { return crud.update("slx_global_case", id, body, CASE); }
    public Map<String, Object> caseReview(String id, Map<String, Object> body) {
        long cid = parseId(id, "id"); crud.get("slx_global_case", id);
        String action = body == null || body.get("action") == null ? "" : String.valueOf(body.get("action"));
        String status;
        if (List.of("approve", "pass").contains(action)) status = "published";
        else if (List.of("reject", "reject").contains(action)) status = "rejected";
        else throw new ServiceException("action 仅支持 approve/reject", 40001);
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("status", status); fields.put("reviewerId", LoginHelper.getUserId());
        if (body.containsKey("reason")) fields.put("rejectReason", body.get("reason"));
        if (body.containsKey("rejectReason")) fields.put("rejectReason", body.get("rejectReason"));
        if ("published".equals(status)) fields.put("publishedAt", now());
        crud.setFields("slx_global_case", cid, fields);
        return crud.get("slx_global_case", id);
    }

    public TableDataInfo<Map<String, Object>> enrollList(Map<String, String> filters, Integer page, Integer pageSize) {
        return crud.list("slx_enrollment_project", filters, List.of("name"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    public Map<String, Object> enrollCreate(Map<String, Object> body) {
        if (body == null || body.get("name") == null) throw new ServiceException("name 必填", 40001);
        return crud.create("slx_enrollment_project", body, ENROLL, Map.of("status", "draft", "sort", 0));
    }
    public Map<String, Object> enrollGet(String id) { return crud.get("slx_enrollment_project", id); }
    public Map<String, Object> enrollUpdate(String id, Map<String, Object> body) { return crud.update("slx_enrollment_project", id, body, ENROLL); }
    public Map<String, Object> enrollPublish(String id) { crud.get("slx_enrollment_project", id); crud.setFields("slx_enrollment_project", parseId(id, "id"), Map.of("status", "published")); return crud.get("slx_enrollment_project", id); }
    public Map<String, Object> enrollOffline(String id) { crud.get("slx_enrollment_project", id); crud.setFields("slx_enrollment_project", parseId(id, "id"), Map.of("status", "offline")); return crud.get("slx_enrollment_project", id); }

    public TableDataInfo<Map<String, Object>> institutionList(Map<String, String> filters, Integer page, Integer pageSize) {
        return crud.list("slx_institution", filters, List.of("name", "contact_name"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    public Map<String, Object> institutionCreate(Map<String, Object> body) {
        if (body == null || body.get("name") == null) throw new ServiceException("name 必填", 40001);
        return crud.create("slx_institution", body, INST, Map.of("status", "published"));
    }
    public Map<String, Object> institutionGet(String id) { return crud.get("slx_institution", id); }
    public Map<String, Object> institutionUpdate(String id, Map<String, Object> body) { return crud.update("slx_institution", id, body, INST); }

    public TableDataInfo<Map<String, Object>> creditList(Map<String, String> filters, Integer page, Integer pageSize) {
        return crud.list("slx_credit_project", filters, List.of("name"), "create_time", null, null, null, null, page, pageSize, null, null);
    }
    public Map<String, Object> creditCreate(Map<String, Object> body) {
        if (body == null || body.get("name") == null) throw new ServiceException("name 必填", 40001);
        return crud.create("slx_credit_project", body, CREDIT, Map.of("status", "draft", "sort", 0));
    }
    public Map<String, Object> creditGet(String id) { return crud.get("slx_credit_project", id); }
    public Map<String, Object> creditUpdate(String id, Map<String, Object> body) { return crud.update("slx_credit_project", id, body, CREDIT); }
    public Map<String, Object> creditPublish(String id) { crud.get("slx_credit_project", id); crud.setFields("slx_credit_project", parseId(id, "id"), Map.of("status", "published")); return crud.get("slx_credit_project", id); }
    public Map<String, Object> creditOffline(String id) { crud.get("slx_credit_project", id); crud.setFields("slx_credit_project", parseId(id, "id"), Map.of("status", "offline")); return crud.get("slx_credit_project", id); }

    public Map<String, Object> creditIntroGet(String code) {
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_credit_intro_page where tenant_id=? and code=?", currentTenant(), code);
        if (rows.isEmpty()) throw new ServiceException("说明页不存在", 40401);
        return crud.camelRow(rows.get(0));
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> creditIntroUpdate(String code, Map<String, Object> body) {
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_credit_intro_page where tenant_id=? and code=?", currentTenant(), code);
        Map<String, Object> b = body == null ? new HashMap<>() : new HashMap<>(body);
        b.put("code", code);
        if (rows.isEmpty()) return crud.create("slx_credit_intro_page", b, Set.of("code", "title", "contentRich", "status"), Map.of("status", "published"));
        return crud.update("slx_credit_intro_page", String.valueOf(rows.get(0).get("id")), b, Set.of("title", "contentRich", "status"));
    }

    // ============================================================ 热点院校 / 城市配置
    public Map<String, Object> rateHotGet() {
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select rh.*, u.cn_name from slx_rate_hot_university rh left join slx_university u on u.id=rh.university_id where rh.tenant_id=? order by rh.sort asc, rh.id asc", currentTenant())) {
            Map<String, Object> it = crud.camelRow(r); items.add(it);
        }
        return Map.of("items", items, "updatedAt", iso(now()));
    }
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> rateHotSave(Map<String, Object> body) {
        Object items = body == null ? null : body.get("items");
        if (!(items instanceof List<?> list)) throw new ServiceException("items 必填且为数组", 40001);
        jdbc.update("delete from slx_rate_hot_university where tenant_id=?", currentTenant());
        int sort = 1; Set<String> seen = new HashSet<>();
        for (Object o : list) if (o instanceof Map<?, ?> m) {
            Object uidRaw = m.get("universityId");
            if (uidRaw == null) throw new ServiceException("universityId 必填", 40001);
            String uid = String.valueOf(uidRaw);
            if (!seen.add(uid)) throw new ServiceException("universityId 不能重复", 40001);
            jdbc.update("insert into slx_rate_hot_university (id, tenant_id, university_id, sort, status, create_time, update_time) values (?,?,?,?,?,?,?)",
                IdWorker.getId(), currentTenant(), parseId(uid, "universityId"), m.get("sort") != null ? m.get("sort") : sort, m.get("status") != null ? m.get("status") : "published", now(), now());
            sort++;
        }
        return rateHotGet();
    }

    public Map<String, Object> cityConfigGet() {
        List<Map<String, Object>> rows = jdbc.queryForList("select config_value from sys_config where config_key='shlx.ugc.city_config' limit 1");
        if (rows.isEmpty()) return Map.of("cityFirstSort", false, "cities", List.of(), "updatedBy", null, "updatedAt", null);
        try {
            Map<String, Object> m = JSON.readValue(String.valueOf(rows.get(0).get("config_value")), Map.class);
            return m;
        } catch (Exception e) { return Map.of("cityFirstSort", false, "cities", List.of()); }
    }
    public Map<String, Object> cityConfigUpdate(Map<String, Object> body) {
        if (body == null || !(body.get("cityFirstSort") instanceof Boolean) || !(body.get("cities") instanceof List<?>)) throw new ServiceException("cityFirstSort 与 cities 必填", 40001);
        Map<String, Object> cfg = new LinkedHashMap<>(body);
        cfg.put("updatedBy", String.valueOf(LoginHelper.getUserId()));
        cfg.put("updatedAt", iso(now()));
        String json = writeJson(cfg);
        int n = jdbc.update("update sys_config set config_value=?, update_time=? where config_key='shlx.ugc.city_config'", json, now());
        if (n == 0) {
            int maxId = jdbc.queryForObject("select coalesce(max(config_id),0)+1 from sys_config", Integer.class);
            jdbc.update("insert into sys_config (config_id, tenant_id, config_name, config_key, config_value, config_type, create_time, update_time) values (?,?,?,?,?,?,?,?)",
                maxId, currentTenant(), "UGC 城市分发配置", "shlx.ugc.city_config", json, "Y", now(), now());
        }
        return cfg;
    }

    private String writeJson(Object v) { try { return JSON.writeValueAsString(v); } catch (Exception e) { return "{}"; } }
    private int count(String sql, Object... args) { Integer n = jdbc.queryForObject(sql, Integer.class, args); return n == null ? 0 : n; }
}
