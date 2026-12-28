package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.redis.utils.RedisUtils;
import org.dromara.shlxapp.support.AppView;
import org.dromara.system.service.ShlxPhoneCrypto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * App 院校 / 联盟 / 院系 / 排名 / 专业 / 学分转化 / 留资服务
 * （API-APP-UNIV-003..008、RANK-001/002、MAJOR-001/002、CT-001/002、LEAD-001）。
 *
 * <p>只读取 status=published 的内容；游标统一为 offset 数字；列表 size 上限 50。</p>
 */
@Service
@RequiredArgsConstructor
public class AppCatalogService {

    private static final String TENANT = "000000";
    private static final Set<String> DEGREE_LEVELS = Set.of("bachelor", "master", "doctorate");
    private static final Pattern PHONE = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern TUITION_NUM = Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*(万)?");
    private static final String LEAD_IDEM_PREFIX = "shlx:app:lead:idem:";

    private final JdbcTemplate jdbc;
    private final AppContentService contentService;
    private final AppFileUrlResolver fileUrlResolver;
    private final ShlxPhoneCrypto phoneCrypto;

    // ---------------------------------------------------------------- API-APP-UNIV-003/004

    /** API-APP-UNIV-003：院校院系列表（含院系数/专业数/本硕博项目数；stage 可选筛选）。 */
    public Map<String, Object> faculties(String universityIdRaw, String stageRaw) {
        long universityId = requirePublishedUniversity(universityIdRaw, "院校不存在或已下架");
        String stage = null;
        if (stageRaw != null && !stageRaw.isBlank()) {
            stage = stageRaw.trim().toLowerCase(Locale.ROOT);
            if (!DEGREE_LEVELS.contains(stage)) {
                throw new ServiceException("stage 参数不合法", 400);
            }
        }
        List<Map<String, Object>> facultyRows = jdbc.queryForList(
            "select * from slx_faculty where tenant_id = ? and university_id = ? and status = 'published' "
                + "order by sort asc, id asc", TENANT, universityId);
        List<Map<String, Object>> items = new ArrayList<>();
        int allMajors = 0;
        int allBachelor = 0;
        int allMaster = 0;
        int allDoctorate = 0;
        for (Map<String, Object> faculty : facultyRows) {
            long facultyId = AppView.longVal(faculty.get("id"));
            int majorCount = majorCount(facultyId);
            int bachelor = programCount(facultyId, "bachelor");
            int master = programCount(facultyId, "master");
            int doctorate = programCount(facultyId, "doctorate");
            if (stage != null) {
                int match = switch (stage) {
                    case "bachelor" -> bachelor;
                    case "master" -> master;
                    default -> doctorate;
                };
                if (match == 0) {
                    continue;
                }
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("facultyId", String.valueOf(facultyId));
            item.put("nameZh", AppView.str(faculty.get("name")));
            item.put("nameEn", AppView.str(faculty.get("en_name")));
            item.put("majorCount", majorCount);
            item.put("bachelorProgramCount", bachelor);
            item.put("masterProgramCount", master);
            item.put("doctorateProgramCount", doctorate);
            items.add(item);
            allMajors += majorCount;
            allBachelor += bachelor;
            allMaster += master;
            allDoctorate += doctorate;
        }
        Map<String, Object> counts = new LinkedHashMap<>();
        counts.put("facultyCount", items.size());
        counts.put("majorCount", allMajors);
        counts.put("bachelorProgramCount", allBachelor);
        counts.put("masterProgramCount", allMaster);
        counts.put("doctorateProgramCount", allDoctorate);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("counts", counts);
        return out;
    }

    /** API-APP-UNIV-004：院系详情（本科/硕士/博士项目列表）。 */
    public Map<String, Object> facultyDetail(String facultyIdRaw) {
        Long facultyId = AppView.longVal(facultyIdRaw);
        if (facultyId == null) {
            throw new ServiceException("院系不存在", 404);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select f.*, u.cn_name as university_name from slx_faculty f "
                + "join slx_university u on u.id = f.university_id and u.tenant_id = f.tenant_id and u.status = 'published' "
                + "where f.tenant_id = ? and f.id = ? and f.status = 'published'", TENANT, facultyId);
        if (rows.isEmpty()) {
            throw new ServiceException("院系不存在", 404);
        }
        Map<String, Object> row = rows.get(0);
        int bachelor = programCount(facultyId, "bachelor");
        int master = programCount(facultyId, "master");
        int doctorate = programCount(facultyId, "doctorate");
        Map<String, Object> counts = new LinkedHashMap<>();
        counts.put("majorCount", majorCount(facultyId));
        counts.put("bachelorProgramCount", bachelor);
        counts.put("masterProgramCount", master);
        counts.put("doctorateProgramCount", doctorate);

        List<Map<String, Object>> programRows = jdbc.queryForList(
            "select p.*, u.cn_name as university_name from slx_university_program p "
                + "join slx_university u on u.id = p.university_id and u.tenant_id = p.tenant_id and u.status = 'published' "
                + "where p.tenant_id = ? and p.faculty_id = ? and p.status = 'published' "
                + "order by p.sort asc, p.id asc", TENANT, facultyId);
        List<Map<String, Object>> programs = new ArrayList<>();
        for (Map<String, Object> p : programRows) {
            String tuitionText = AppView.str(p.get("tuition_text"));
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("programId", String.valueOf(AppView.longVal(p.get("id"))));
            item.put("name", AppView.str(p.get("name")));
            item.put("universityName", AppView.str(p.get("university_name")));
            item.put("tags", AppView.stringList(p.get("tag_codes")));
            item.put("duration", AppView.str(p.get("duration")));
            item.put("tuition", parseTuition(tuitionText));
            item.put("tuitionText", tuitionText);
            item.put("degreeLevel", AppView.str(p.get("degree_level")) == null
                ? null : AppView.str(p.get("degree_level")).toLowerCase(Locale.ROOT));
            programs.add(item);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("facultyId", String.valueOf(facultyId));
        out.put("nameZh", AppView.str(row.get("name")));
        out.put("nameEn", AppView.str(row.get("en_name")));
        out.put("intro", AppView.str(row.get("intro_rich")));
        out.put("universityId", row.get("university_id") == null ? null : String.valueOf(AppView.longVal(row.get("university_id"))));
        out.put("universityName", AppView.str(row.get("university_name")));
        out.put("counts", counts);
        out.put("programs", programs);
        return out;
    }

    // ---------------------------------------------------------------- API-APP-UNIV-005/006

    /** API-APP-UNIV-005：院校联盟列表（固定展示后台已发布的联盟，按 sort 升序）。 */
    public Map<String, Object> leagues() {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select l.*, (select count(*) from slx_league_university lu join slx_university u "
                + "on u.id = lu.university_id and u.tenant_id = lu.tenant_id and u.status = 'published' "
                + "where lu.tenant_id = l.tenant_id and lu.league_id = l.id) as member_count "
                + "from slx_league l where l.tenant_id = ? and l.status = 'published' order by l.sort asc, l.id asc",
            TENANT);
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(leagueSummary(row));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        return out;
    }

    /** API-APP-UNIV-006：联盟详情（成员院校按配置顺序）。 */
    public Map<String, Object> leagueDetail(String leagueIdRaw) {
        Long leagueId = AppView.longVal(leagueIdRaw);
        if (leagueId == null) {
            throw new ServiceException("联盟不存在", 404);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select l.*, (select count(*) from slx_league_university lu join slx_university u "
                + "on u.id = lu.university_id and u.tenant_id = lu.tenant_id and u.status = 'published' "
                + "where lu.tenant_id = l.tenant_id and lu.league_id = l.id) as member_count "
                + "from slx_league l where l.tenant_id = ? and l.id = ? and l.status = 'published'", TENANT, leagueId);
        if (rows.isEmpty()) {
            throw new ServiceException("联盟不存在", 404);
        }
        Map<String, Object> out = new LinkedHashMap<>(leagueSummary(rows.get(0)));
        List<Map<String, Object>> memberRows = jdbc.queryForList(
            "select u.* from slx_league_university lu join slx_university u "
                + "on u.id = lu.university_id and u.tenant_id = lu.tenant_id and u.status = 'published' "
                + "where lu.tenant_id = ? and lu.league_id = ? order by lu.sort asc, u.id asc", TENANT, leagueId);
        List<Map<String, Object>> members = new ArrayList<>();
        for (Map<String, Object> university : memberRows) {
            members.add(contentService.universitySummary(university));
        }
        out.put("members", members);
        return out;
    }

    private Map<String, Object> leagueSummary(Map<String, Object> row) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("leagueId", String.valueOf(AppView.longVal(row.get("id"))));
        item.put("nameZh", AppView.str(row.get("name")));
        item.put("nameEn", AppView.str(row.get("en_name")));
        item.put("logoUrl", fileUrlResolver.url(row.get("logo_file_id"), false));
        item.put("intro", AppView.str(row.get("intro_rich")));
        item.put("memberCount", AppView.intVal(row.get("member_count")) == null ? 0 : AppView.intVal(row.get("member_count")));
        return item;
    }

    // ---------------------------------------------------------------- API-APP-UNIV-007/008

    /** API-APP-UNIV-007：院校讨论列表（归属当前院校的已发布已过审帖子，综合/最新排序）。 */
    public Map<String, Object> discussions(String universityIdRaw, String sort, String cursor, Integer limit, Long viewerId) {
        long universityId = requirePublishedUniversity(universityIdRaw, "院校不存在或已下架");
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        String sortKey = sort == null ? "" : sort.trim().toLowerCase(Locale.ROOT);
        String order = ("latest".equals(sortKey) || "newest".equals(sortKey) || "最新".equals(sort))
            ? "published_at desc, create_time desc, id desc"
            : "is_featured desc, like_count desc, published_at desc, id desc";
        String where = " where tenant_id = ? and university_id = ? and status = 'published' and review_status = 'approved' ";
        Integer total = jdbc.queryForObject("select count(*) from slx_post" + where, Integer.class, TENANT, universityId);
        List<Object> qargs = new ArrayList<>();
        qargs.add(TENANT);
        qargs.add(universityId);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_post" + where + " order by " + order + " limit ? offset ?", qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(postSummary(row, viewerId));
        }
        return page(items, hasMore, offset + size, total);
    }

    /** API-APP-UNIV-008：院校关联名师（认证通过名师的擅长院校包含该院校名）。 */
    public Map<String, Object> universityTeachers(String universityIdRaw, String cursor, Integer limit) {
        long universityId = requirePublishedUniversity(universityIdRaw, "院校不存在或已下架");
        List<Map<String, Object>> univRows = jdbc.queryForList(
            "select cn_name, en_name from slx_university where tenant_id = ? and id = ?", TENANT, universityId);
        String cnName = AppView.str(univRows.get(0).get("cn_name"));
        String enName = AppView.str(univRows.get(0).get("en_name"));
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        StringBuilder where = new StringBuilder(
            "where p.tenant_id = ? and u.identity = 'educator' and u.status = 'normal' "
                + "and exists (select 1 from slx_teacher_certification c where c.user_id = p.user_id and c.status = 'approved') "
                + "and (json_contains(p.expert_universities, json_quote(?)) ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        args.add(cnName);
        if (enName != null && !enName.isBlank()) {
            where.append(" or json_contains(p.expert_universities, json_quote(?)) ");
            args.add(enName);
        }
        where.append(") ");
        String base = " from slx_teacher_profile p join slx_app_user u on u.id = p.user_id " + where;
        Integer total = jdbc.queryForObject("select count(*)" + base, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select p.*, u.nickname, u.avatar_file_id, u.points_balance" + base
                + " order by p.certified_at desc, p.id desc limit ? offset ?", qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(contentService.teacherSummary(row));
        }
        return page(items, hasMore, offset + size, total);
    }

    private Map<String, Object> postSummary(Map<String, Object> row, Long viewerId) {
        long postId = AppView.longVal(row.get("id"));
        Long authorId = AppView.longVal(row.get("author_id"));
        String authorName = null;
        String authorAvatarUrl = null;
        if (authorId != null) {
            List<Map<String, Object>> authors = jdbc.queryForList(
                "select nickname, avatar_file_id from slx_app_user where tenant_id = ? and id = ?", TENANT, authorId);
            if (!authors.isEmpty()) {
                authorName = AppView.str(authors.get(0).get("nickname"));
                authorAvatarUrl = fileUrlResolver.url(authors.get(0).get("avatar_file_id"), false);
            }
        }
        boolean liked = false;
        boolean favorited = false;
        if (viewerId != null) {
            liked = interactionExists(viewerId, "LIKE", "post", postId);
            favorited = interactionExists(viewerId, "FAVORITE", "post", postId);
        }
        String status = AppView.upper(row.get("status"));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("postId", String.valueOf(postId));
        out.put("title", row.get("title"));
        out.put("coverUrl", null);
        out.put("authorId", authorId == null ? null : String.valueOf(authorId));
        out.put("authorName", authorName);
        out.put("authorAvatarUrl", authorAvatarUrl);
        out.put("likeCount", AppView.intVal(row.get("like_count")) == null ? 0 : AppView.intVal(row.get("like_count")));
        out.put("commentCount", AppView.intVal(row.get("comment_count")) == null ? 0 : AppView.intVal(row.get("comment_count")));
        out.put("favoriteCount", AppView.intVal(row.get("favorite_count")) == null ? 0 : AppView.intVal(row.get("favorite_count")));
        out.put("contentStatus", status == null || status.isBlank() ? "PUBLISHED" : status);
        out.put("publishedAt", AppView.iso(row.get("published_at") != null ? row.get("published_at") : row.get("create_time")));
        out.put("region", null);
        out.put("category", row.get("category_code"));
        out.put("topicTags", topicNames(row.get("topic_ids")));
        out.put("liked", liked);
        out.put("favorited", favorited);
        return out;
    }

    private boolean interactionExists(long userId, String actionType, String targetType, long targetId) {
        Integer n = jdbc.queryForObject(
            "select count(*) from slx_app_interaction where tenant_id = ? and user_id = ? and action_type = ? and target_type = ? and target_id = ?",
            Integer.class, TENANT, userId, actionType, targetType, targetId);
        return n != null && n > 0;
    }

    private List<String> topicNames(Object topicIdsRaw) {
        List<String> names = new ArrayList<>();
        List<String> ids = AppView.stringList(topicIdsRaw);
        if (ids.isEmpty()) {
            return names;
        }
        StringBuilder in = new StringBuilder();
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        for (String id : ids) {
            Long v = AppView.longVal(id);
            if (v == null) {
                continue;
            }
            if (in.length() > 0) {
                in.append(',');
            }
            in.append('?');
            args.add(v);
        }
        if (in.length() == 0) {
            return names;
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select name from slx_topic where tenant_id = ? and status = 'published' and id in (" + in + ") order by id asc",
            args.toArray());
        for (Map<String, Object> row : rows) {
            names.add(AppView.str(row.get("name")));
        }
        return names;
    }

    // ---------------------------------------------------------------- API-APP-RANK-001/002

    /** API-APP-RANK-001：排名榜单列表（搜索/类型/年份，分页）。 */
    public Map<String, Object> rankingBoards(String keyword, String type, Integer year, String cursor, Integer limit) {
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        StringBuilder where = new StringBuilder(" where b.tenant_id = ? and b.status = 'published' ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        if (keyword != null && !keyword.isBlank()) {
            where.append(" and (b.name like ? or b.publisher like ?) ");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
        }
        if (year != null) {
            where.append(" and b.year = ? ");
            args.add(year);
        }
        if (type != null && !type.isBlank()) {
            String t = type.trim();
            String lower = t.toLowerCase(Locale.ROOT);
            if ("大学".equals(t) || "university".equals(lower)) {
                where.append(" and b.category = 'university' ");
            } else if ("综合排名".equals(t) || "综合".equals(t) || "comprehensive".equals(lower)) {
                where.append(" and b.category = 'comprehensive' ");
            } else if ("世界".equals(t) || "world".equals(lower)) {
                where.append(" and b.scope = 'WORLD' ");
            } else if ("区域".equals(t) || "region".equals(lower)) {
                where.append(" and b.scope = 'REGION' ");
            } else if ("专业".equals(t) || "major".equals(lower)) {
                where.append(" and b.category = 'major' ");
            } else {
                where.append(" and (lower(b.category) = ? or upper(b.scope) = ?) ");
                args.add(lower);
                args.add(t.toUpperCase(Locale.ROOT));
            }
        }
        Integer total = jdbc.queryForObject("select count(*) from slx_ranking_board b" + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select b.* from slx_ranking_board b" + where + " order by b.year desc, b.sort asc, b.id desc limit ? offset ?",
            qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(rankingBoardSummary(row));
        }
        return page(items, hasMore, offset + size, total);
    }

    /** API-APP-RANK-002：榜单详情（院校名次列表，可选分页）。 */
    public Map<String, Object> rankingBoardDetail(String boardIdRaw, String cursor, Integer limit) {
        Long boardId = AppView.longVal(boardIdRaw);
        if (boardId == null) {
            throw new ServiceException("榜单不存在或已下架", 404);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_ranking_board where tenant_id = ? and id = ? and status = 'published'", TENANT, boardId);
        if (rows.isEmpty()) {
            throw new ServiceException("榜单不存在或已下架", 404);
        }
        Map<String, Object> row = rows.get(0);
        Map<String, Object> out = new LinkedHashMap<>(rankingBoardSummary(row));
        Map<String, Object> intro = new LinkedHashMap<>();
        intro.put("introRich", AppView.str(row.get("intro_rich")));
        intro.put("source", AppView.str(row.get("source")));
        intro.put("category", AppView.str(row.get("category")));
        intro.put("scope", AppView.upper(row.get("scope")));
        intro.put("publisher", AppView.str(row.get("publisher")));
        intro.put("year", AppView.intVal(row.get("year")));
        out.put("intro", intro);

        List<Map<String, Object>> itemRows = jdbc.queryForList(
            "select i.rank_no, i.university_id, i.university_name, u.cn_name, u.en_name, u.logo_file_id, u.country_code "
                + "from slx_ranking_board_item i join slx_university u on u.id = i.university_id "
                + "and u.tenant_id = i.tenant_id and u.status = 'published' "
                + "where i.tenant_id = ? and i.board_id = ? order by i.rank_no asc, i.id asc", TENANT, boardId);
        int total = itemRows.size();
        boolean paged = limit != null;
        if (paged) {
            int size = normalizeLimit(limit);
            int offset = parseCursor(cursor);
            int from = Math.min(offset, total);
            int to = Math.min(from + size, total);
            itemRows = new ArrayList<>(itemRows.subList(from, to));
            out.put("hasMore", to < total);
            out.put("nextCursor", to < total ? String.valueOf(to) : null);
            out.put("total", total);
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> itemRow : itemRows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("rank", AppView.intVal(itemRow.get("rank_no")));
            item.put("universityId", String.valueOf(AppView.longVal(itemRow.get("university_id"))));
            String cn = AppView.str(itemRow.get("cn_name"));
            item.put("nameZh", cn != null ? cn : AppView.str(itemRow.get("university_name")));
            item.put("nameEn", AppView.str(itemRow.get("en_name")));
            item.put("logoUrl", fileUrlResolver.url(itemRow.get("logo_file_id"), false));
            item.put("country", AppView.str(itemRow.get("country_code")));
            items.add(item);
        }
        out.put("items", items);
        return out;
    }

    private Map<String, Object> rankingBoardSummary(Map<String, Object> row) {
        long boardId = AppView.longVal(row.get("id"));
        Integer universityCount = jdbc.queryForObject(
            "select count(*) from slx_ranking_board_item i join slx_university u on u.id = i.university_id "
                + "and u.tenant_id = i.tenant_id and u.status = 'published' "
                + "where i.tenant_id = ? and i.board_id = ?", Integer.class, TENANT, boardId);
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("boardId", String.valueOf(boardId));
        item.put("name", AppView.str(row.get("name")));
        item.put("institutionName", AppView.str(row.get("publisher")));
        item.put("institutionLogoUrl", fileUrlResolver.url(row.get("publisher_logo_file_id"), false));
        item.put("year", AppView.intVal(row.get("year")) == null ? 0 : AppView.intVal(row.get("year")));
        item.put("universityCount", universityCount == null ? 0 : universityCount);
        return item;
    }

    // ---------------------------------------------------------------- API-APP-MAJOR-001/002

    /** API-APP-MAJOR-001：专业列表（搜索/门类/学科，分页）。 */
    public Map<String, Object> majors(String keyword, String category, String discipline, String cursor, Integer limit) {
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        StringBuilder where = new StringBuilder(" where tenant_id = ? and status = 'published' ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        if (keyword != null && !keyword.isBlank()) {
            where.append(" and (cn_name like ? or en_name like ?) ");
            String like = "%" + keyword.trim() + "%";
            args.add(like);
            args.add(like);
        }
        if (category != null && !category.isBlank()) {
            where.append(" and upper(category_code) = upper(?) ");
            args.add(category.trim());
        }
        if (discipline != null && !discipline.isBlank()) {
            where.append(" and upper(discipline_code) = upper(?) ");
            args.add(discipline.trim());
        }
        Integer total = jdbc.queryForObject("select count(*) from slx_major" + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_major" + where + " order by sort asc, id asc limit ? offset ?", qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(majorSummary(row));
        }
        return page(items, hasMore, offset + size, total);
    }

    /** API-APP-MAJOR-002：专业详情（定义/分支/课程/就业/岗位薪资）。 */
    public Map<String, Object> majorDetail(String majorIdRaw) {
        Long majorId = AppView.longVal(majorIdRaw);
        if (majorId == null) {
            throw new ServiceException("专业不存在或已下架", 404);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_major where tenant_id = ? and id = ? and status = 'published'", TENANT, majorId);
        if (rows.isEmpty()) {
            throw new ServiceException("专业不存在或已下架", 404);
        }
        Map<String, Object> row = rows.get(0);
        Map<String, Object> out = new LinkedHashMap<>(majorSummary(row));
        out.put("definition", AppView.str(row.get("definition_rich")));
        out.put("branches", AppView.stringList(row.get("branches_json")));
        out.put("classicCourses", AppView.stringList(row.get("courses_json")));
        out.put("employment", AppView.str(row.get("employment_rich")));

        List<Map<String, Object>> careerRows = jdbc.queryForList(
            "select c.* from slx_major_career c where c.tenant_id = ? and c.major_id = ? "
                + "and (c.source_id is null or exists (select 1 from slx_content_source s where s.tenant_id = c.tenant_id "
                + "and s.id = c.source_id and s.auth_status = 'confirmed' and s.enabled = 1)) "
                + "order by c.sort asc, c.id asc", TENANT, majorId);
        List<Map<String, Object>> careers = new ArrayList<>();
        for (Map<String, Object> c : careerRows) {
            BigDecimal salary = decimal(c.get("avg_salary_usd"));
            Map<String, Object> money = money(salary, "USD");
            if (money != null) {
                money.put("sourceName", AppView.str(c.get("source")));
                money.put("sourceYear", AppView.intVal(c.get("salary_year")));
            }
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("title", AppView.str(c.get("job_name")));
            item.put("titleEn", AppView.str(c.get("job_en_name")));
            item.put("averageSalary", money);
            item.put("sourceName", AppView.str(c.get("source")));
            item.put("sourceYear", AppView.intVal(c.get("salary_year")));
            careers.add(item);
        }
        out.put("careers", careers);
        return out;
    }

    private Map<String, Object> majorSummary(Map<String, Object> row) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("majorId", String.valueOf(AppView.longVal(row.get("id"))));
        item.put("nameZh", AppView.str(row.get("cn_name")));
        item.put("nameEn", AppView.str(row.get("en_name")));
        item.put("category", AppView.str(row.get("category_code")));
        item.put("discipline", AppView.str(row.get("discipline_code")));
        return item;
    }

    // ---------------------------------------------------------------- API-APP-CT-001/002

    /** API-APP-CT-001：学分转化项目列表（国家/专业/排序，分页）。 */
    public Map<String, Object> creditProjects(String country, String major, String sort, String cursor, Integer limit) {
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        StringBuilder where = new StringBuilder(" where p.tenant_id = ? and p.status = 'published' ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        if (country != null && !country.isBlank()) {
            where.append(" and upper(p.country_code) = upper(?) ");
            args.add(country.trim());
        }
        if (major != null && !major.isBlank()) {
            String like = "%" + major.trim() + "%";
            where.append(" and (p.name like ? or u.cn_name like ? or exists (select 1 from slx_university_program up "
                + "where up.tenant_id = p.tenant_id and up.university_id = p.university_id and up.status = 'published' "
                + "and up.name like ?)) ");
            args.add(like);
            args.add(like);
            args.add(like);
        }
        String base = " from slx_credit_project p left join slx_university u on u.id = p.university_id and u.tenant_id = p.tenant_id ";
        Integer total = jdbc.queryForObject("select count(*)" + base + where, Integer.class, args.toArray());
        String sortKey = sort == null ? "" : sort.trim().toLowerCase(Locale.ROOT);
        String order;
        if (sortKey.contains("fee") || sortKey.contains("price") || sortKey.contains("费用") || sortKey.contains("价格")) {
            boolean desc = sortKey.contains("desc") || sortKey.contains("降");
            order = " (p.service_fee_cny is null) asc, p.service_fee_cny " + (desc ? "desc" : "asc") + ", p.id desc ";
        } else {
            order = " p.sort asc, p.id desc ";
        }
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select p.*, u.cn_name as university_name" + base + where + " order by " + order + " limit ? offset ?",
            qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(creditProjectSummary(row));
        }
        return page(items, hasMore, offset + size, total);
    }

    /** API-APP-CT-002：学分转化项目详情。 */
    public Map<String, Object> creditProjectDetail(String projectIdRaw) {
        Long projectId = AppView.longVal(projectIdRaw);
        if (projectId == null) {
            throw new ServiceException("学分转化项目不存在或已下架", 404);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select p.*, u.cn_name as university_name from slx_credit_project p "
                + "left join slx_university u on u.id = p.university_id and u.tenant_id = p.tenant_id "
                + "where p.tenant_id = ? and p.id = ? and p.status = 'published'", TENANT, projectId);
        if (rows.isEmpty()) {
            throw new ServiceException("学分转化项目不存在或已下架", 404);
        }
        Map<String, Object> row = rows.get(0);
        Map<String, Object> out = new LinkedHashMap<>(creditProjectSummary(row));
        out.put("intro", AppView.str(row.get("intro_rich")));
        out.put("universityId", row.get("university_id") == null ? null : String.valueOf(AppView.longVal(row.get("university_id"))));
        out.put("serviceQrAvailable", serviceQrAvailable());
        return out;
    }

    private Map<String, Object> creditProjectSummary(Map<String, Object> row) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("projectId", String.valueOf(AppView.longVal(row.get("id"))));
        item.put("name", AppView.str(row.get("name")));
        item.put("universityName", AppView.str(row.get("university_name")));
        String nature = AppView.upper(row.get("nature"));
        item.put("ownership", "PUBLIC".equals(nature) ? "PUBLIC" : "PRIVATE");
        item.put("serviceFee", money(decimal(row.get("service_fee_cny")), "CNY"));
        String countryCode = AppView.str(row.get("country_code"));
        item.put("country", countryCode);
        item.put("region", countryCode);
        return item;
    }

    private boolean serviceQrAvailable() {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select service_qr_file_id from slx_institution where tenant_id = ? and status = 'enabled' "
                + "and service_qr_file_id is not null limit 10", TENANT);
        for (Map<String, Object> row : rows) {
            if (fileUrlResolver.url(row.get("service_qr_file_id"), false) != null) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------- API-APP-LEAD-001

    /** API-APP-LEAD-001：提交留资（学分转化/服务方案/招生项目；Idempotency-Key 24h 幂等）。 */
    @Transactional
    public Map<String, Object> createLead(long userId, String idempotencyKey, Map<String, Object> body) {
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.trim().length() > 128) {
            throw new ServiceException("缺少幂等键 Idempotency-Key", 400);
        }
        String key = idempotencyKey.trim();
        String cacheKey = LEAD_IDEM_PREFIX + userId + ":" + key;
        Object cached = RedisUtils.getCacheObject(cacheKey);
        if (cached != null) {
            Map<String, Object> hit = new LinkedHashMap<>();
            hit.put("leadId", String.valueOf(cached));
            hit.put("success", true);
            return hit;
        }
        String name = trimToNull(body.get("name"));
        if (name == null || name.length() > 50) {
            throw new ServiceException("请填写姓名（不超过 50 字）", 400);
        }
        String phone = trimToNull(body.get("phone"));
        if (phone == null || !PHONE.matcher(phone).matches()) {
            throw new ServiceException("请填写正确的手机号", 400);
        }
        String sourceType = AppView.upper(body.get("sourceType"));
        if (sourceType == null || !Set.of("CREDIT_TRANSFER", "SERVICE_PLAN", "ENROLLMENT_PROJECT").contains(sourceType)) {
            throw new ServiceException("来源类型不合法", 400);
        }
        String note = trimToNull(body.get("note"));
        if (note != null && note.length() > 500) {
            throw new ServiceException("备注不超过 500 字", 400);
        }
        Long sourceId = AppView.longVal(body.get("sourceId"));
        if (body.get("sourceId") != null && trimToNull(body.get("sourceId")) != null && sourceId == null) {
            throw new ServiceException("来源标识不合法", 400);
        }
        String derivedUniversity = null;
        if (sourceId != null) {
            if ("CREDIT_TRANSFER".equals(sourceType)) {
                List<Map<String, Object>> rows = jdbc.queryForList(
                    "select u.cn_name as university_name from slx_credit_project p left join slx_university u "
                        + "on u.id = p.university_id and u.tenant_id = p.tenant_id "
                        + "where p.tenant_id = ? and p.id = ? and p.status = 'published'", TENANT, sourceId);
                if (rows.isEmpty()) {
                    throw new ServiceException("学分转化项目不存在或已下架", 400);
                }
                derivedUniversity = AppView.str(rows.get(0).get("university_name"));
            } else if ("SERVICE_PLAN".equals(sourceType)) {
                Integer n = jdbc.queryForObject(
                    "select count(*) from slx_service_plan where tenant_id = ? and id = ? and status = 'published'",
                    Integer.class, TENANT, sourceId);
                if (n == null || n == 0) {
                    throw new ServiceException("服务方案不存在或已下架", 400);
                }
            } else {
                List<Map<String, Object>> rows = jdbc.queryForList(
                    "select u.cn_name as university_name from slx_enrollment_project p left join slx_university u "
                        + "on u.id = p.university_id and u.tenant_id = p.tenant_id "
                        + "where p.tenant_id = ? and p.id = ? and p.status = 'published'", TENANT, sourceId);
                if (rows.isEmpty()) {
                    throw new ServiceException("招生项目不存在或已下架", 400);
                }
                derivedUniversity = AppView.str(rows.get(0).get("university_name"));
            }
        }
        String targetUniversity = trimToNull(body.get("targetUniversityName"));
        Long targetUniversityId = AppView.longVal(body.get("targetUniversityId"));
        if (targetUniversity == null && targetUniversityId != null) {
            List<Map<String, Object>> rows = jdbc.queryForList(
                "select cn_name from slx_university where tenant_id = ? and id = ?", TENANT, targetUniversityId);
            if (!rows.isEmpty()) {
                targetUniversity = AppView.str(rows.get(0).get("cn_name"));
            }
        }
        if (targetUniversity == null) {
            targetUniversity = derivedUniversity;
        }
        if (targetUniversity != null && targetUniversity.length() > 150) {
            throw new ServiceException("目标院校不超过 150 字", 400);
        }
        String source = switch (sourceType) {
            case "CREDIT_TRANSFER" -> "credit_project";
            case "SERVICE_PLAN" -> "service_plan";
            default -> "enrollment_project_cs";
        };
        long leadId = IdWorker.getId();
        LocalDateTime now = LocalDateTime.now();
        jdbc.update("""
                insert into slx_lead (id, tenant_id, name, phone_cipher, phone_mask, phone_hash, target_university,
                    source, source_id, remark, status, create_by, update_by, create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'pending', ?, ?, ?, ?)
                """,
            leadId, TENANT, name, phoneCrypto.encrypt(phone), phoneCrypto.mask(phone), phoneCrypto.hmac(phone),
            targetUniversity, source, sourceId, note, userId, userId, now, now);
        RedisUtils.setCacheObject(cacheKey, String.valueOf(leadId), Duration.ofHours(24));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("leadId", String.valueOf(leadId));
        out.put("success", true);
        return out;
    }

    // ---------------------------------------------------------------- 辅助

    private long requirePublishedUniversity(String raw, String message) {
        Long universityId = AppView.longVal(raw);
        if (universityId == null || contentService.universitySummaryById(universityId) == null) {
            throw new ServiceException(message, 404);
        }
        return universityId;
    }

    private int majorCount(long facultyId) {
        Integer n = jdbc.queryForObject(
            "select count(distinct major_id) from slx_faculty_major where tenant_id = ? and faculty_id = ? and major_id is not null",
            Integer.class, TENANT, facultyId);
        return n == null ? 0 : n;
    }

    private int programCount(long facultyId, String degreeLevel) {
        Integer n = jdbc.queryForObject(
            "select count(*) from slx_university_program where tenant_id = ? and faculty_id = ? and status = 'published' "
                + "and lower(degree_level) = ?", Integer.class, TENANT, facultyId, degreeLevel);
        return n == null ? 0 : n;
    }

    /** 学费文本 → Money（仅可识别 USD/CNY 时返回，其他币种/文本返回 null，原文另由 tuitionText 透出）。 */
    private static Map<String, Object> parseTuition(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String currency;
        if (text.contains("美元") || text.contains("USD") || text.contains("$")) {
            currency = "USD";
        } else if (text.contains("人民币") || text.contains("CNY") || text.contains("¥")) {
            currency = "CNY";
        } else {
            return null;
        }
        Matcher m = TUITION_NUM.matcher(text.replace(",", ""));
        if (!m.find()) {
            return null;
        }
        BigDecimal amount = new BigDecimal(m.group(1));
        if (m.group(2) != null) {
            amount = amount.multiply(BigDecimal.valueOf(10000));
        }
        return money(amount, currency);
    }

    private static Map<String, Object> money(BigDecimal amount, String currency) {
        if (amount == null) {
            return null;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("amount", amount.setScale(2, RoundingMode.HALF_UP).toPlainString());
        out.put("currency", currency);
        return out;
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

    private static String trimToNull(Object value) {
        if (value == null) {
            return null;
        }
        String s = String.valueOf(value).trim();
        return s.isEmpty() ? null : s;
    }

    private static Map<String, Object> page(List<Map<String, Object>> items, boolean hasMore, int nextOffset, Integer total) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("hasMore", hasMore);
        out.put("nextCursor", hasMore ? String.valueOf(nextOffset) : null);
        out.put("total", total);
        return out;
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