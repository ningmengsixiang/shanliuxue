package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * App 内容消费服务：服务方案（API-APP-PLAN-001/002）、科研讲座（API-APP-LECTURE-001/002/003）、
 * 全球案例（API-APP-CASE-001/002/003）、招生项目（API-APP-PROGRAM-001/002/003）。
 *
 * <p>只读取已发布内容（status=published）；游标统一为 offset 数字；列表 size 上限 50。</p>
 */
@Service
@RequiredArgsConstructor
public class AppLibraryService {

    private static final String TENANT = "000000";

    private static final String CASE_FROM =
        " from slx_global_case c left join slx_teacher_profile tp on tp.tenant_id = c.tenant_id and tp.user_id = c.author_teacher_id ";
    private static final String CASE_COLS =
        "select c.*, tp.real_name as author_name, "
            + "(select count(*) from slx_teacher_certification tc where tc.tenant_id = tp.tenant_id and tc.user_id = tp.user_id and tc.status = 'approved') as author_cert_n ";

    private static final String PROGRAM_FROM =
        " from slx_enrollment_project p left join slx_university u on u.id = p.university_id and u.tenant_id = p.tenant_id ";
    private static final String PROGRAM_COLS =
        "select p.*, u.cn_name as university_name_zh, u.en_name as university_name_en, u.country_code as university_country ";

    private final JdbcTemplate jdbc;
    private final AppContentService contentService;
    private final AppFileUrlResolver fileUrlResolver;

    // ---------------------------------------------------------------- API-APP-PLAN-001/002

    /** 服务方案列表（按国家/申请阶段筛选；只返回已发布）。 */
    public Map<String, Object> servicePlans(String country, String stage, String cursor, Integer limit) {
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        StringBuilder where = new StringBuilder(" tenant_id = ? and status = 'published' ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        if (country != null && !country.isBlank()) {
            where.append(" and country_code = ? ");
            args.add(country.trim());
        }
        if (stage != null && !stage.isBlank()) {
            where.append(" and upper(apply_stage) = upper(?) ");
            args.add(stage.trim());
        }
        Integer total = jdbc.queryForObject(
            "select count(*) from slx_service_plan where " + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_service_plan where " + where + " order by sort asc, id desc limit ? offset ?", qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(servicePlanSummary(row));
        }
        return page(items, hasMore, offset + size, total);
    }

    /** 服务方案详情（未发布/不存在 404）。 */
    public Map<String, Object> servicePlanDetail(String planIdRaw) {
        long id = parseId(planIdRaw, "服务方案不存在或已下架");
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_service_plan where tenant_id = ? and id = ? and status = 'published'", TENANT, id);
        if (rows.isEmpty()) {
            throw new ServiceException("服务方案不存在或已下架", 404);
        }
        Map<String, Object> row = rows.get(0);
        Map<String, Object> out = new LinkedHashMap<>(servicePlanSummary(row));
        out.put("intro", AppView.str(row.get("intro_rich")));
        out.put("includedServices", AppView.stringList(row.get("included_services")));
        out.put("priceRange", priceRange(row));
        out.put("audienceDetail", AppView.str(row.get("target_audience")));
        return out;
    }

    private Map<String, Object> servicePlanSummary(Map<String, Object> row) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("planId", String.valueOf(AppView.longVal(row.get("id"))));
        out.put("name", AppView.str(row.get("name")));
        out.put("audience", AppView.str(row.get("target_audience")));
        out.put("services", AppView.stringList(row.get("included_services")));
        out.put("priceRange", priceRange(row));
        out.put("country", AppView.str(row.get("country_code")));
        out.put("stage", AppView.upper(row.get("apply_stage")));
        return out;
    }

    /** 价格区间文案：priceMin-priceMax priceUnit（仅一端时「起 / 最高」；均无 → null）。 */
    private static String priceRange(Map<String, Object> row) {
        BigDecimal min = decimal(row.get("price_min"));
        BigDecimal max = decimal(row.get("price_max"));
        if (min == null && max == null) {
            return null;
        }
        String core;
        if (min != null && max != null) {
            core = min.compareTo(max) == 0 ? plain(min) : plain(min) + "-" + plain(max);
        } else if (min != null) {
            core = plain(min) + "起";
        } else {
            core = "最高" + plain(max);
        }
        String unit = AppView.str(row.get("price_unit"));
        return unit == null || unit.isBlank() ? core : core + " " + unit.trim();
    }

    // ---------------------------------------------------------------- API-APP-LECTURE-001/002/003

    /** 科研讲座列表（只返回已发布）。 */
    public Map<String, Object> lectures(String cursor, Integer limit) {
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        Integer total = jdbc.queryForObject(
            "select count(*) from slx_lecture where tenant_id = ? and status = 'published'", Integer.class, TENANT);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_lecture where tenant_id = ? and status = 'published' order by sort asc, id desc limit ? offset ?",
            TENANT, size + 1, offset);
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(lectureSummary(row));
        }
        return page(items, hasMore, offset + size, total);
    }

    /** 科研讲座详情与播放信息（详情访问 play_count +1；已登录返回本人观播进度）。 */
    public Map<String, Object> lectureDetail(String lectureIdRaw, Long viewerId) {
        long id = parseId(lectureIdRaw, "讲座不存在或已下架");
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_lecture where tenant_id = ? and id = ? and status = 'published'", TENANT, id);
        if (rows.isEmpty()) {
            throw new ServiceException("讲座不存在或已下架", 404);
        }
        Map<String, Object> row = rows.get(0);
        jdbc.update("update slx_lecture set play_count = coalesce(play_count, 0) + 1 where tenant_id = ? and id = ?", TENANT, id);
        Map<String, Object> out = new LinkedHashMap<>(lectureSummary(row));
        int views = AppView.intVal(row.get("play_count")) == null ? 0 : AppView.intVal(row.get("play_count"));
        out.put("viewCount", views + 1);
        out.put("intro", AppView.str(row.get("intro_rich")));
        out.put("relatedUniversities", relatedUniversities(row.get("university_ids")));
        out.put("relatedTeachers", relatedTeachers(row.get("teacher_ids")));
        List<Map<String, Object>> recommendations = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList(
            "select * from slx_lecture where tenant_id = ? and status = 'published' and id <> ? order by sort asc, id desc limit 3",
            TENANT, id)) {
            recommendations.add(lectureSummary(r));
        }
        out.put("recommendations", recommendations);
        int progress = 0;
        if (viewerId != null) {
            List<Map<String, Object>> p = jdbc.queryForList(
                "select position_seconds from slx_app_lecture_progress where tenant_id = ? and user_id = ? and lecture_id = ?",
                TENANT, viewerId, id);
            if (!p.isEmpty() && AppView.intVal(p.get(0).get("position_seconds")) != null) {
                progress = AppView.intVal(p.get(0).get("position_seconds"));
            }
        }
        out.put("progressSeconds", progress);
        out.put("streamUrl", fileUrlResolver.url(row.get("video_file_id"), false));
        out.put("playbackType", "RECORDED");
        return out;
    }

    /** 保存观播进度（按用户+讲座幂等 upsert；位置不得小于 0 且不得超过讲座时长）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> saveLectureProgress(long userId, String lectureIdRaw, Map<String, Object> body) {
        long id = parseId(lectureIdRaw, "讲座不存在或已下架");
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, duration_seconds from slx_lecture where tenant_id = ? and id = ? and status = 'published'", TENANT, id);
        if (rows.isEmpty()) {
            throw new ServiceException("讲座不存在或已下架", 404);
        }
        if (body == null || !body.containsKey("positionSeconds") || body.get("positionSeconds") == null) {
            throw new ServiceException("缺少 positionSeconds 参数", 400);
        }
        Integer position = parseIntValue(body.get("positionSeconds"));
        if (position == null || position < 0) {
            throw new ServiceException("positionSeconds 必须为不小于 0 的整数", 400);
        }
        Integer duration = AppView.intVal(rows.get(0).get("duration_seconds"));
        if (duration != null && duration > 0 && position > duration) {
            throw new ServiceException("播放位置不能超过讲座时长", 400);
        }
        Boolean completed = optBool(body.get("completed"), "completed 参数不合法");
        boolean done = completed != null ? completed : (duration != null && duration > 0 && position >= duration);
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        List<Map<String, Object>> existing = jdbc.queryForList(
            "select id from slx_app_lecture_progress where tenant_id = ? and user_id = ? and lecture_id = ?", TENANT, userId, id);
        if (existing.isEmpty()) {
            jdbc.update("insert into slx_app_lecture_progress (id, tenant_id, user_id, lecture_id, position_seconds, completed, "
                    + "last_played_at, create_by, create_time, update_by, update_time) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                IdWorker.getId(), TENANT, userId, id, position, done ? 1 : 0, now, userId, now, userId, now);
        } else {
            jdbc.update("update slx_app_lecture_progress set position_seconds = ?, completed = ?, last_played_at = ?, update_by = ?, "
                    + "update_time = ? where tenant_id = ? and user_id = ? and lecture_id = ?",
                position, done ? 1 : 0, now, userId, now, TENANT, userId, id);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "观播进度已保存");
        return out;
    }

    private List<Map<String, Object>> relatedUniversities(Object universityIdsRaw) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (String uidRaw : AppView.stringList(universityIdsRaw)) {
            Long uid = AppView.longVal(uidRaw);
            if (uid == null) {
                continue;
            }
            Map<String, Object> summary = contentService.universitySummaryById(uid);
            if (summary != null) {
                out.add(summary);
            }
        }
        return out;
    }

    private List<Map<String, Object>> relatedTeachers(Object teacherIdsRaw) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (String tidRaw : AppView.stringList(teacherIdsRaw)) {
            Long tid = AppView.longVal(tidRaw);
            if (tid == null) {
                continue;
            }
            Map<String, Object> summary = teacherSummaryById(tid);
            if (summary != null) {
                out.add(summary);
            }
        }
        return out;
    }

    private Map<String, Object> lectureSummary(Map<String, Object> row) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("lectureId", String.valueOf(AppView.longVal(row.get("id"))));
        out.put("title", AppView.str(row.get("title")));
        out.put("coverUrl", fileUrlResolver.url(row.get("cover_file_id"), false));
        Integer duration = AppView.intVal(row.get("duration_seconds"));
        out.put("durationSeconds", duration == null ? 0 : duration);
        Integer play = AppView.intVal(row.get("play_count"));
        out.put("viewCount", play == null ? 0 : play);
        out.put("publishedAt", AppView.iso(row.get("published_at")));
        return out;
    }

    // ---------------------------------------------------------------- API-APP-CASE-001/002/003

    /**
     * 全球案例列表（筛选：keyword→标题；stage→apply_info_json.applyStage/stage；
     * country→apply_info_json.targetCountries/country；majorDirection→tag_codes 或 targetMajor）。
     */
    public Map<String, Object> cases(String keyword, String stage, String country, String majorDirection,
                                     String cursor, Integer limit) {
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        StringBuilder where = new StringBuilder(" c.tenant_id = ? and c.status = 'published' ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        if (keyword != null && !keyword.isBlank()) {
            where.append(" and c.title like ? ");
            args.add("%" + keyword.trim() + "%");
        }
        if (stage != null && !stage.isBlank()) {
            where.append(" and (json_unquote(json_extract(c.apply_info_json, '$.applyStage')) = ? "
                + "or json_unquote(json_extract(c.apply_info_json, '$.stage')) = ?) ");
            args.add(stage.trim());
            args.add(stage.trim());
        }
        if (country != null && !country.isBlank()) {
            where.append(" and (json_contains(json_extract(c.apply_info_json, '$.targetCountries'), json_quote(?)) = 1 "
                + "or json_unquote(json_extract(c.apply_info_json, '$.country')) = ?) ");
            args.add(country.trim());
            args.add(country.trim());
        }
        if (majorDirection != null && !majorDirection.isBlank()) {
            where.append(" and (json_contains(c.tag_codes, json_quote(?)) = 1 "
                + "or json_unquote(json_extract(c.apply_info_json, '$.targetMajor')) like ?) ");
            args.add(majorDirection.trim());
            args.add("%" + majorDirection.trim() + "%");
        }
        Integer total = jdbc.queryForObject(
            "select count(*) " + CASE_FROM + " where " + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            CASE_COLS + CASE_FROM + " where " + where + " order by c.published_at desc, c.id desc limit ? offset ?",
            qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(caseSummary(row));
        }
        return page(items, hasMore, offset + size, total);
    }

    /** 案例详情（游客可读；已登录返回 liked/followed）。 */
    public Map<String, Object> caseDetail(String caseIdRaw, Long viewerId) {
        long id = parseId(caseIdRaw, "案例不存在或已下架");
        List<Map<String, Object>> rows = jdbc.queryForList(
            CASE_COLS + CASE_FROM + " where c.tenant_id = ? and c.id = ? and c.status = 'published'", TENANT, id);
        if (rows.isEmpty()) {
            throw new ServiceException("案例不存在或已下架", 404);
        }
        Map<String, Object> row = rows.get(0);
        Map<String, Object> out = new LinkedHashMap<>(caseSummary(row));
        Long authorId = AppView.longVal(row.get("author_teacher_id"));
        out.put("author", teacherSummaryById(authorId));
        out.put("story", AppView.str(row.get("story_rich")));
        out.put("analysis", AppView.str(row.get("analysis_rich")));
        out.put("applicationIntention", new LinkedHashMap<>(AppView.map(row.get("apply_info_json"))));
        out.put("background", new LinkedHashMap<>(AppView.map(row.get("background_info_json"))));
        boolean liked = false;
        boolean followed = false;
        if (viewerId != null) {
            liked = interactionExists(viewerId, "LIKE", "case", id);
            if (authorId != null) {
                followed = followExists(viewerId, "teacher", authorId);
            }
        }
        out.put("liked", liked);
        out.put("followed", followed);
        List<Map<String, Object>> related = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList(
            CASE_COLS + CASE_FROM + " where c.tenant_id = ? and c.status = 'published' and c.id <> ? "
                + "order by c.published_at desc, c.id desc limit 3", TENANT, id)) {
            related.add(caseSummary(r));
        }
        out.put("relatedCases", related);
        return out;
    }

    /** 案例点赞/取消点赞（幂等；like_count 同步增减，最低 0）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> likeCase(long userId, String caseIdRaw, Map<String, Object> body) {
        if (body == null || !body.containsKey("liked") || body.get("liked") == null) {
            throw new ServiceException("缺少 liked 参数", 400);
        }
        boolean liked = requireBool(body.get("liked"), "liked 参数不合法");
        long id = parseId(caseIdRaw, "案例不存在或已下架");
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select id, title from slx_global_case where tenant_id = ? and id = ? and status = 'published'", TENANT, id);
        if (rows.isEmpty()) {
            throw new ServiceException("案例不存在或已下架", 404);
        }
        String title = AppView.str(rows.get(0).get("title"));
        boolean exists = interactionExists(userId, "LIKE", "case", id);
        if (liked && !exists) {
            LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
            jdbc.update("insert into slx_app_interaction (id, tenant_id, user_id, action_type, target_type, target_id, target_title, "
                    + "create_time, update_time, create_by, update_by) values (?, ?, ?, 'LIKE', 'case', ?, ?, ?, ?, ?, ?)",
                IdWorker.getId(), TENANT, userId, id, title, now, now, userId, userId);
            jdbc.update("update slx_global_case set like_count = coalesce(like_count, 0) + 1 where tenant_id = ? and id = ?",
                TENANT, id);
        } else if (!liked && exists) {
            int deleted = jdbc.update("delete from slx_app_interaction where tenant_id = ? and user_id = ? and action_type = 'LIKE' "
                + "and target_type = 'case' and target_id = ?", TENANT, userId, id);
            if (deleted > 0) {
                jdbc.update("update slx_global_case set like_count = greatest(coalesce(like_count, 0) - 1, 0) "
                    + "where tenant_id = ? and id = ?", TENANT, id);
            }
        }
        Integer likeCount = jdbc.queryForObject(
            "select like_count from slx_global_case where tenant_id = ? and id = ?", Integer.class, TENANT, id);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("liked", liked);
        out.put("likeCount", likeCount == null ? 0 : likeCount);
        return out;
    }

    private Map<String, Object> caseSummary(Map<String, Object> row) {
        Map<String, Object> apply = AppView.map(row.get("apply_info_json"));
        Map<String, Object> bg = AppView.map(row.get("background_info_json"));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("caseId", String.valueOf(AppView.longVal(row.get("id"))));
        out.put("title", AppView.str(row.get("title")));
        out.put("tags", AppView.stringList(row.get("tag_codes")));
        Integer likes = AppView.intVal(row.get("like_count"));
        out.put("likeCount", likes == null ? 0 : likes);
        out.put("gpa", firstText(bg, "gpa", "GPA"));
        out.put("ielts", firstText(bg, "ielts", "IELTS"));
        out.put("admissionUniversityName", firstText(apply, "universityName", "admissionUniversityName"));
        out.put("admissionStage", firstText(apply, "applyStage", "stage", "admissionStage"));
        out.put("authorName", AppView.str(row.get("author_name")));
        Integer certN = AppView.intVal(row.get("author_cert_n"));
        out.put("authorCertified", certN != null && certN > 0);
        return out;
    }

    // ---------------------------------------------------------------- API-APP-PROGRAM-001/002/003

    /**
     * 招生项目列表（筛选：keyword→项目名/院校名；stage→major_tags/项目名/学期文案包含；
     * country→院校 country_code；universityRank→世界排名名次上限，如 100 或 top100）。
     */
    public Map<String, Object> enrollmentProjects(String keyword, String stage, String country, String universityRank,
                                                  String cursor, Integer limit) {
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        StringBuilder where = new StringBuilder(" p.tenant_id = ? and p.status = 'published' ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        if (keyword != null && !keyword.isBlank()) {
            String like = "%" + keyword.trim() + "%";
            where.append(" and (p.name like ? or u.cn_name like ? or u.en_name like ?) ");
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (stage != null && !stage.isBlank()) {
            String s = stage.trim();
            where.append(" and (json_contains(p.major_tags, json_quote(?)) = 1 or p.name like ? or p.term_text like ?) ");
            args.add(s);
            args.add("%" + s + "%");
            args.add("%" + s + "%");
        }
        if (country != null && !country.isBlank()) {
            where.append(" and u.country_code = ? ");
            args.add(country.trim());
        }
        if (universityRank != null && !universityRank.isBlank()) {
            Integer maxRank = parseRank(universityRank);
            where.append(" and exists (select 1 from slx_university_ranking r where r.tenant_id = p.tenant_id "
                + "and r.university_id = p.university_id and r.scope = 'world' and r.rank_no <= ?) ");
            args.add(maxRank);
        }
        Integer total = jdbc.queryForObject(
            "select count(*) " + PROGRAM_FROM + " where " + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            PROGRAM_COLS + PROGRAM_FROM + " where " + where + " order by p.sort asc, p.id desc limit ? offset ?",
            qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(programSummary(row));
        }
        return page(items, hasMore, offset + size, total);
    }

    /** 招生项目详情。 */
    public Map<String, Object> enrollmentProjectDetail(String projectIdRaw) {
        long id = parseId(projectIdRaw, "招生项目不存在或已下架");
        Map<String, Object> row = findProgram(id);
        Map<String, Object> out = new LinkedHashMap<>(programSummary(row));
        Long universityId = AppView.longVal(row.get("university_id"));
        out.put("universityId", universityId == null ? null : String.valueOf(universityId));
        BigDecimal rate = decimal(row.get("admission_rate_max"));
        out.put("acceptanceRate", rate == null ? null : rate.doubleValue());
        out.put("applicationDeadline", AppView.str(row.get("deadline_text")));
        out.put("applicationTerm", AppView.str(row.get("term_text")));
        out.put("majorIntro", AppView.str(row.get("intro_rich")));
        out.put("totalCost", money(decimal(row.get("total_cost_max_usd")), "USD"));
        out.put("applicationFee", money(decimal(row.get("application_fee_usd")), "USD"));
        out.put("serviceQrAvailable", resolveServiceQr(row) != null);
        return out;
    }

    /** 按项目所属机构分配的客服二维码（机构未配置时回退全局客服配置；均未配置 404）。 */
    public Map<String, Object> enrollmentProjectServiceQr(String projectIdRaw) {
        long id = parseId(projectIdRaw, "招生项目不存在或已下架");
        Map<String, Object> row = findProgram(id);
        Map<String, Object> qr = resolveServiceQr(row);
        if (qr == null) {
            throw new ServiceException("暂未配置客服二维码", 404);
        }
        return qr;
    }

    private Map<String, Object> findProgram(long id) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            PROGRAM_COLS + PROGRAM_FROM + " where p.tenant_id = ? and p.id = ? and p.status = 'published'", TENANT, id);
        if (rows.isEmpty()) {
            throw new ServiceException("招生项目不存在或已下架", 404);
        }
        return rows.get(0);
    }

    private Map<String, Object> programSummary(Map<String, Object> row) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("projectId", String.valueOf(AppView.longVal(row.get("id"))));
        out.put("name", AppView.str(row.get("name")));
        out.put("universityNameZh", AppView.str(row.get("university_name_zh")));
        out.put("universityNameEn", AppView.str(row.get("university_name_en")));
        out.put("tags", AppView.stringList(row.get("major_tags")));
        out.put("duration", AppView.str(row.get("duration")));
        out.put("tuition", money(decimal(row.get("total_cost_max_usd")), "USD"));
        return out;
    }

    /** 客服二维码解析：项目所属机构（enabled 且二维码文件已就绪）优先，其次全局客服配置。 */
    private Map<String, Object> resolveServiceQr(Map<String, Object> projectRow) {
        Long institutionId = AppView.longVal(projectRow.get("institution_id"));
        if (institutionId != null) {
            List<Map<String, Object>> inst = jdbc.queryForList(
                "select name, service_qr_file_id, status from slx_institution where tenant_id = ? and id = ?", TENANT, institutionId);
            if (!inst.isEmpty()) {
                Map<String, Object> row = inst.get(0);
                String status = AppView.str(row.get("status"));
                boolean enabled = status == null || status.isBlank() || "enabled".equalsIgnoreCase(status);
                if (enabled) {
                    String url = fileUrlResolver.url(row.get("service_qr_file_id"), false);
                    if (url != null) {
                        Map<String, Object> out = new LinkedHashMap<>();
                        out.put("qrImageUrl", url);
                        out.put("institutionName", AppView.str(row.get("name")));
                        out.put("institutionLogoUrl", null);
                        out.put("expiresAt", null);
                        return out;
                    }
                }
            }
        }
        for (Map<String, Object> row : jdbc.queryForList(
            "select qr_file_id from slx_customer_service_config where tenant_id = ? and status = 'enabled' order by id asc", TENANT)) {
            String url = fileUrlResolver.url(row.get("qr_file_id"), false);
            if (url != null) {
                Map<String, Object> out = new LinkedHashMap<>();
                out.put("qrImageUrl", url);
                out.put("institutionName", null);
                out.put("institutionLogoUrl", null);
                out.put("expiresAt", null);
                return out;
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- 通用

    private Map<String, Object> teacherSummaryById(Long teacherId) {
        if (teacherId == null) {
            return null;
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select p.*, u.nickname, u.avatar_file_id, u.points_balance from slx_teacher_profile p "
                + "join slx_app_user u on u.id = p.user_id and u.tenant_id = p.tenant_id "
                + "where p.tenant_id = ? and p.user_id = ? and u.identity = 'educator' and u.status = 'normal' "
                + "and exists (select 1 from slx_teacher_certification c where c.tenant_id = p.tenant_id and c.user_id = p.user_id and c.status = 'approved') "
                + "limit 1", TENANT, teacherId);
        return rows.isEmpty() ? null : contentService.teacherSummary(rows.get(0));
    }

    private boolean interactionExists(long userId, String actionType, String targetType, long targetId) {
        Integer n = jdbc.queryForObject(
            "select count(*) from slx_app_interaction where tenant_id = ? and user_id = ? and action_type = ? and target_type = ? and target_id = ?",
            Integer.class, TENANT, userId, actionType, targetType, targetId);
        return n != null && n > 0;
    }

    private boolean followExists(long userId, String targetType, long targetId) {
        Integer n = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and follower_id = ? and target_type = ? and target_id = ?",
            Integer.class, TENANT, userId, targetType, targetId);
        return n != null && n > 0;
    }

    private static Map<String, Object> page(List<Map<String, Object>> items, boolean hasMore, int nextOffset, Integer total) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("hasMore", hasMore);
        out.put("nextCursor", hasMore ? String.valueOf(nextOffset) : null);
        out.put("total", total);
        return out;
    }

    private static long parseId(String raw, String message) {
        Long id = AppView.longVal(raw);
        if (id == null || id <= 0) {
            throw new ServiceException(message, 404);
        }
        return id;
    }

    private static Integer parseRank(String raw) {
        String t = raw.trim().toLowerCase(Locale.ROOT);
        if (t.startsWith("top")) {
            t = t.substring(3).trim();
        }
        try {
            int n = Integer.parseInt(t);
            if (n < 1 || n > 2000) {
                throw new NumberFormatException("out of range");
            }
            return n;
        } catch (NumberFormatException e) {
            throw new ServiceException("universityRank 必须为排名名次上限数字（如 100 或 top100）", 400);
        }
    }

    private static Map<String, Object> money(BigDecimal amount, String currency) {
        if (amount == null) {
            return null;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("amount", plain(amount));
        out.put("currency", currency);
        out.put("exchangeRateDate", null);
        out.put("sourceName", null);
        out.put("sourceYear", null);
        return out;
    }

    private static String firstText(Map<String, Object> map, String... keys) {
        for (String k : keys) {
            Object v = map.get(k);
            if (v != null) {
                String t = String.valueOf(v).trim();
                if (!t.isEmpty()) {
                    return t;
                }
            }
        }
        return null;
    }

    private static Boolean optBool(Object raw, String errorMessage) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Boolean b) {
            return b;
        }
        String t = String.valueOf(raw).trim();
        if ("true".equalsIgnoreCase(t) || "1".equals(t)) {
            return true;
        }
        if ("false".equalsIgnoreCase(t) || "0".equals(t)) {
            return false;
        }
        throw new ServiceException(errorMessage, 400);
    }

    private static boolean requireBool(Object raw, String errorMessage) {
        Boolean b = optBool(raw, errorMessage);
        if (b == null) {
            throw new ServiceException(errorMessage, 400);
        }
        return b;
    }

    private static Integer parseIntValue(Object raw) {
        if (raw == null) {
            return null;
        }
        if (raw instanceof Number n) {
            double d = n.doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d) || d != Math.floor(d)) {
                return null;
            }
            if (d < Integer.MIN_VALUE || d > Integer.MAX_VALUE) {
                return null;
            }
            return n.intValue();
        }
        try {
            return Integer.valueOf(String.valueOf(raw).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static BigDecimal decimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal bd) {
            return bd;
        }
        try {
            return new BigDecimal(String.valueOf(value));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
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