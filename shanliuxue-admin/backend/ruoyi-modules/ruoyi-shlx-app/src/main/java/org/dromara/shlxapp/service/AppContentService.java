package org.dromara.shlxapp.service;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * App 内容读取服务（API-APP-UNIV-001/002、API-APP-TEACHER-001/002）。
 *
 * <p>只读取已发布内容；返回结构对齐 API-002 2.0.0 的 UniversitySummary/UniversityDetail/TeacherSummary/TeacherDetail。</p>
 */
@Service
@RequiredArgsConstructor
public class AppContentService {

    private static final String TENANT = "000000";

    private final JdbcTemplate jdbc;
    private final AppFileUrlResolver fileUrlResolver;

    // ---------------------------------------------------------------- 院校库

    public Map<String, Object> universities(String keyword, String country, String cursor, Integer limit) {
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        StringBuilder where = new StringBuilder(" tenant_id = ? and status = 'published' ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        if (keyword != null && !keyword.isBlank()) {
            where.append(" and (cn_name like ? or en_name like ? or abbreviation like ?) ");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (country != null && !country.isBlank()) {
            where.append(" and country_code = ? ");
            args.add(country.trim());
        }
        Integer total = jdbc.queryForObject("select count(*) from slx_university where " + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_university where " + where + " order by sort_weight asc, id asc limit ? offset ?", qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(universitySummary(row));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("hasMore", hasMore);
        out.put("nextCursor", hasMore ? String.valueOf(offset + size) : null);
        out.put("total", total);
        return out;
    }

    public Map<String, Object> universityDetail(long universityId) {
        return universityDetail(universityId, true);
    }

    /** 院校详情（不累加浏览量；供「我的选校对比」等聚合接口复用）。 */
    public Map<String, Object> universityDetailForCompare(long universityId) {
        return universityDetail(universityId, false);
    }

    private Map<String, Object> universityDetail(long universityId, boolean countBrowse) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_university where tenant_id = ? and id = ? and status = 'published'", TENANT, universityId);
        if (rows.isEmpty()) {
            throw new ServiceException("院校不存在或已下架", 404);
        }
        Map<String, Object> row = rows.get(0);
        Map<String, Object> out = new LinkedHashMap<>(universitySummary(row));
        out.put("aliases", aliases(row.get("aliases")));
        out.put("heroImageUrl", fileUrlResolver.url(row.get("cover_file_id"), false));
        out.put("viewCount", AppView.intVal(row.get("browse_count")) == null ? 0 : AppView.intVal(row.get("browse_count")));
        out.put("intro", AppView.str(row.get("intro_rich")));
        out.put("history", null);
        out.put("location", location(row));
        out.put("examEnvironment", null);
        out.put("acceptanceRate", null);
        out.put("rankingEntries", rankingEntries(universityId));
        out.put("media", new ArrayList<>());
        out.put("admission", admissionProfiles(universityId));
        out.put("facultyCounts", facultyCounts(universityId));
        if (countBrowse) {
            jdbc.update("update slx_university set browse_count = coalesce(browse_count, 0) + 1 where id = ?", universityId);
        }
        return out;
    }

    public Map<String, Object> universitySummaryById(long universityId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_university where tenant_id = ? and id = ? and status = 'published'", TENANT, universityId);
        return rows.isEmpty() ? null : universitySummary(rows.get(0));
    }

    public Map<String, Object> universitySummary(Map<String, Object> row) {
        long id = AppView.longVal(row.get("id"));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("universityId", String.valueOf(id));
        out.put("nameZh", AppView.str(row.get("cn_name")));
        out.put("nameEn", AppView.str(row.get("en_name")));
        out.put("abbreviation", AppView.str(row.get("abbreviation")));
        out.put("logoUrl", fileUrlResolver.url(row.get("logo_file_id"), false));
        out.put("country", AppView.str(row.get("country_code")));
        out.put("region", AppView.str(row.get("region_code")));
        Map<String, Object> world = latestRanking(id, "world");
        out.put("worldRank", world == null ? null : AppView.intVal(world.get("rank_no")));
        out.put("worldRankSource", world == null ? null : AppView.upper(world.get("source")));
        out.put("worldRankYear", world == null ? null : AppView.intVal(world.get("year")));
        Map<String, Object> region = latestRanking(id, "region");
        out.put("regionRank", region == null ? null : AppView.intVal(region.get("rank_no")));
        out.put("regionRankSource", region == null ? null : AppView.upper(region.get("source")));
        out.put("regionRankYear", region == null ? null : AppView.intVal(region.get("year")));
        return out;
    }

    private Map<String, Object> latestRanking(long universityId, String scope) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select source, rank_no, year from slx_university_ranking where tenant_id = ? and university_id = ? and scope = ? "
                + "order by year desc, id desc limit 1", TENANT, universityId, scope);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private List<Map<String, Object>> rankingEntries(long universityId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select scope, source, year, rank_no, source_id from slx_university_ranking where tenant_id = ? and university_id = ? "
                + "order by scope asc, source asc, year desc", TENANT, universityId);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("scope", AppView.upper(row.get("scope")));
            item.put("source", AppView.upper(row.get("source")));
            item.put("year", AppView.intVal(row.get("year")));
            item.put("rank", AppView.intVal(row.get("rank_no")));
            item.put("sourceName", null);
            out.add(item);
        }
        return out;
    }

    private Map<String, Object> admissionProfiles(long universityId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_university_admission_profile where tenant_id = ? and university_id = ?", TENANT, universityId);
        Map<String, Object> out = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("stage", AppView.upper(row.get("stage")));
            item.put("intro", row.get("intro_rich"));
            item.put("acceptanceRateMin", row.get("admission_rate_min"));
            item.put("acceptanceRateMax", row.get("admission_rate_max"));
            item.put("deadlineText", row.get("deadline_text"));
            item.put("termText", row.get("term_text"));
            item.put("totalCostMinUsd", row.get("total_cost_min_usd"));
            item.put("totalCostMaxUsd", row.get("total_cost_max_usd"));
            item.put("applicationFeeUsd", row.get("application_fee_usd"));
            item.put("tuitionMinUsd", row.get("tuition_min_usd"));
            item.put("tuitionMaxUsd", row.get("tuition_max_usd"));
            item.put("accommodationMinUsd", row.get("accommodation_min_usd"));
            item.put("accommodationMaxUsd", row.get("accommodation_max_usd"));
            item.put("livingMinUsd", row.get("living_min_usd"));
            item.put("livingMaxUsd", row.get("living_max_usd"));
            item.put("examRequirement", row.get("exam_requirement_rich"));
            item.put("materials", row.get("materials_rich"));
            item.put("process", row.get("process_rich"));
            item.put("sourceNote", row.get("source_note"));
            item.put("dataUpdatedAt", AppView.iso(row.get("data_updated_at")));
            out.put(AppView.upper(row.get("stage")), item);
        }
        return out;
    }

    private Map<String, Object> facultyCounts(long universityId) {
        Integer programCount = jdbc.queryForObject(
            "select count(*) from slx_university_program where tenant_id = ? and university_id = ?", Integer.class, TENANT, universityId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("programCount", programCount == null ? 0 : programCount);
        return out;
    }

    private List<String> aliases(Object value) {
        List<String> out = new ArrayList<>();
        if (value == null) {
            return out;
        }
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) {
            return out;
        }
        for (String part : text.split("[,，]")) {
            String item = part.trim();
            if (!item.isEmpty()) {
                out.add(item);
            }
        }
        return out;
    }

    private String location(Map<String, Object> row) {
        String province = AppView.str(row.get("province"));
        String city = AppView.str(row.get("city"));
        if (province == null && city == null) {
            return null;
        }
        if (province == null) {
            return city;
        }
        if (city == null || city.equals(province)) {
            return province;
        }
        return province + " " + city;
    }

    // ---------------------------------------------------------------- 名师

    public Map<String, Object> teachers(String keyword, String stage, String country, String business,
                                        String cursor, Integer limit) {
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        StringBuilder where = new StringBuilder(" p.tenant_id = ? and u.identity = 'educator' and u.status = 'normal' "
            + " and exists (select 1 from slx_teacher_certification c where c.user_id = p.user_id and c.status = 'approved') ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        if (keyword != null && !keyword.isBlank()) {
            where.append(" and p.real_name like ? ");
            args.add("%" + keyword.trim() + "%");
        }
        if (stage != null && !stage.isBlank()) {
            where.append(" and json_contains(p.expert_stages, json_quote(?)) ");
            args.add(stage.trim());
        }
        if (country != null && !country.isBlank()) {
            where.append(" and json_contains(p.expert_countries, json_quote(?)) ");
            args.add(country.trim());
        }
        if (business != null && !business.isBlank()) {
            where.append(" and json_contains(p.expert_business, json_quote(?)) ");
            args.add(business.trim());
        }
        String base = " from slx_teacher_profile p join slx_app_user u on u.id = p.user_id where " + where;
        Integer total = jdbc.queryForObject("select count(*)" + base, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select p.*, u.nickname, u.avatar_file_id, u.points_balance" + base + " order by p.certified_at desc, p.id desc limit ? offset ?",
            qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(teacherSummary(row));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("hasMore", hasMore);
        out.put("nextCursor", hasMore ? String.valueOf(offset + size) : null);
        out.put("total", total);
        return out;
    }

    public Map<String, Object> teacherDetail(long teacherId, Long viewerId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select p.*, u.nickname, u.avatar_file_id, u.points_balance from slx_teacher_profile p "
                + "join slx_app_user u on u.id = p.user_id where p.tenant_id = ? and p.user_id = ? "
                + "and u.identity = 'educator' limit 1", TENANT, teacherId);
        if (rows.isEmpty()) {
            throw new ServiceException("名师不存在", 404);
        }
        Map<String, Object> row = rows.get(0);
        Map<String, Object> out = new LinkedHashMap<>(teacherSummary(row));
        out.put("bio", AppView.str(row.get("intro")));
        out.put("education", AppView.str(row.get("education_experience")));
        Integer startYear = AppView.intVal(row.get("work_start_year"));
        out.put("years", startYear == null ? null : Math.max(0, java.time.Year.now().getValue() - startYear));
        List<String> titles = AppView.stringList(row.get("title_codes"));
        out.put("title", titles.isEmpty() ? null : titles.get(0));
        Integer followingCount = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and follower_id = ?", Integer.class, TENANT, teacherId);
        out.put("followingCount", followingCount == null ? 0 : followingCount);
        boolean following = false;
        if (viewerId != null) {
            Integer n = jdbc.queryForObject(
                "select count(*) from slx_app_follow where tenant_id = ? and follower_id = ? and target_type = 'teacher' and target_id = ?",
                Integer.class, TENANT, viewerId, teacherId);
            following = n != null && n > 0;
        }
        out.put("following", following);
        out.put("offers", offers(teacherId));
        out.put("recentAppointmentHint", null);
        out.put("expertiseStages", AppView.stringList(row.get("expert_stages")));
        out.put("communityPosts", new ArrayList<>());
        return out;
    }

    public Map<String, Object> teacherSummary(Map<String, Object> row) {
        long teacherId = AppView.longVal(row.get("user_id"));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("teacherId", String.valueOf(teacherId));
        out.put("name", AppView.str(row.get("real_name")));
        out.put("avatarUrl", avatarUrlForUser(teacherId));
        out.put("city", AppView.str(row.get("city")));
        out.put("verified", true);
        out.put("tags", AppView.stringList(row.get("tag_codes")));
        out.put("expertiseCountries", AppView.stringList(row.get("expert_countries")));
        out.put("expertiseBusiness", AppView.stringList(row.get("expert_business")));
        Integer followers = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and target_type = 'teacher' and target_id = ?",
            Integer.class, TENANT, teacherId);
        out.put("followerCount", followers == null ? 0 : followers);
        return out;
    }

    private List<Map<String, Object>> offers(long teacherId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_offer_wall_item where tenant_id = ? and teacher_id = ? and status = 'approved' order by admission_year desc, id desc",
            TENANT, teacherId);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("offerId", String.valueOf(row.get("id")));
            item.put("universityId", row.get("university_id") == null ? null : String.valueOf(row.get("university_id")));
            item.put("universityName", AppView.str(row.get("university_name")));
            item.put("offerCount", AppView.intVal(row.get("offer_count")) == null ? 1 : AppView.intVal(row.get("offer_count")));
            item.put("admissionYear", AppView.intVal(row.get("admission_year")));
            item.put("imageUrl", fileUrlResolver.url(row.get("proof_file_id"), true));
            item.put("status", AppView.upper(row.get("status")));
            item.put("rejectReason", row.get("reject_reason"));
            out.add(item);
        }
        return out;
    }

    /** 用户头像（slx_app_user.avatar_file_id）→ URL；无头像或未上传完成返回 null。 */
    private String avatarUrlForUser(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select avatar_file_id from slx_app_user where tenant_id = ? and id = ? limit 1", TENANT, userId);
        return rows.isEmpty() ? null : fileUrlResolver.url(rows.get(0).get("avatar_file_id"), false);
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