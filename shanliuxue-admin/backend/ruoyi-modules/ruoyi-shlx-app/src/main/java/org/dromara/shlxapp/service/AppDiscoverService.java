package org.dromara.shlxapp.service;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * App 发现服务：首页（API-APP-HOME-001）、综合搜索（API-APP-SEARCH-001）、热门搜索（API-APP-SEARCH-002）。
 *
 * <p>只读已发布内容（status=published）；无内容的区块/栏目隐藏，不返回空白占位。</p>
 */
@Service
@RequiredArgsConstructor
public class AppDiscoverService {

    private static final String TENANT = "000000";
    private static final Set<String> IDENTITIES = Set.of(
        "HIGH_SCHOOL", "UNDERGRADUATE", "OVERSEAS_STUDENT", "EMPLOYED", "OTHER", "EDUCATOR");
    private static final Set<String> SCOPES = Set.of(
        "all", "university", "major", "case", "program", "teacher", "community", "mall");
    private static final Set<String> SCENES = Set.of("global", "community", "mall");

    private final JdbcTemplate jdbc;
    private final AppContentService contentService;
    private final AppMessageService messageService;
    private final AppFileUrlResolver fileUrlResolver;

    // ---------------------------------------------------------------- API-APP-SEARCH-002

    /** 热门搜索（运营配置于 slx_hot_search，scene=global|community|mall，仅生效时间内的 published）。 */
    public Map<String, Object> hotSearch(String scene) {
        String s = scene == null || scene.isBlank() ? "global" : scene.trim().toLowerCase(Locale.ROOT);
        if (!SCENES.contains(s)) {
            throw new ServiceException("场景仅支持 global/community/mall", 400);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select keyword, scene from slx_hot_search where tenant_id = ? and scene = ? and status = 'published' "
                + "and (start_at is null or start_at <= now(3)) and (end_at is null or end_at >= now(3)) "
                + "order by sort asc, id asc limit 20", TENANT, s);
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("keyword", AppView.str(row.get("keyword")));
            item.put("heat", null);
            item.put("kind", AppView.str(row.get("scene")));
            items.add(item);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        return out;
    }

    // ---------------------------------------------------------------- API-APP-SEARCH-001

    /** 综合搜索/列表内搜索（按 scope；all 聚合院校/名师/圈子并给出各域总数）。 */
    public Map<String, Object> search(String q, String scope, String cursor, Integer limit, Long viewerId) {
        if (q == null || q.trim().isEmpty()) {
            throw new ServiceException("请输入搜索关键词", 400);
        }
        String kw = q.trim();
        if (kw.length() > 50) {
            throw new ServiceException("搜索关键词不能超过 50 个字符", 400);
        }
        String sc = scope == null || scope.isBlank() ? "all" : scope.trim().toLowerCase(Locale.ROOT);
        if (!SCOPES.contains(sc)) {
            throw new ServiceException("搜索范围不合法", 400);
        }
        boolean all = "all".equals(sc);
        int size = limit == null ? (all ? 10 : 20) : Math.max(1, Math.min(limit, 50));
        String like = "%" + escapeLike(kw) + "%";

        List<Map<String, Object>> universities = new ArrayList<>();
        List<Map<String, Object>> teachers = new ArrayList<>();
        List<Map<String, Object>> posts = new ArrayList<>();
        Map<String, Object> totals = new LinkedHashMap<>();

        if (all || "university".equals(sc)) {
            String where = " tenant_id = ? and status = 'published' "
                + "and (cn_name like ? or en_name like ? or abbreviation like ? or aliases like ?) ";
            Integer total = jdbc.queryForObject("select count(*) from slx_university where " + where, Integer.class,
                TENANT, like, like, like, like);
            totals.put("university", total == null ? 0 : total);
            List<Map<String, Object>> rows = jdbc.queryForList(
                "select * from slx_university where " + where + " order by sort_weight asc, id asc limit ?",
                TENANT, like, like, like, like, size);
            for (Map<String, Object> row : rows) {
                universities.add(contentService.universitySummary(row));
            }
        }
        if (all || "teacher".equals(sc)) {
            String where = " p.tenant_id = ? and u.identity = 'educator' and u.status = 'normal' "
                + "and exists (select 1 from slx_teacher_certification c where c.tenant_id = p.tenant_id and c.user_id = p.user_id and c.status = 'approved') "
                + "and (p.real_name like ? or p.intro like ? or p.expert_business like ? or p.city like ?) ";
            String base = " from slx_teacher_profile p join slx_app_user u on u.id = p.user_id and u.tenant_id = p.tenant_id where " + where;
            Integer total = jdbc.queryForObject("select count(*) " + base, Integer.class, TENANT, like, like, like, like);
            totals.put("teacher", total == null ? 0 : total);
            List<Map<String, Object>> rows = jdbc.queryForList(
                "select p.*, u.nickname, u.avatar_file_id, u.points_balance " + base
                    + " order by p.certified_at desc, p.id desc limit ?", TENANT, like, like, like, like, size);
            for (Map<String, Object> row : rows) {
                teachers.add(contentService.teacherSummary(row));
            }
        }
        if (all || "community".equals(sc)) {
            String where = " tenant_id = ? and status = 'published' and (title like ? or content like ?) ";
            Integer total = jdbc.queryForObject("select count(*) from slx_post where " + where, Integer.class, TENANT, like, like);
            totals.put("post", total == null ? 0 : total);
            List<Map<String, Object>> rows = jdbc.queryForList(
                "select * from slx_post where " + where + " order by published_at desc, id desc limit ?", TENANT, like, like, size);
            for (Map<String, Object> row : rows) {
                posts.add(postSummary(row, viewerId));
            }
        }
        if (all || "major".equals(sc)) {
            Integer total = jdbc.queryForObject(
                "select count(*) from slx_major where tenant_id = ? and status = 'published' and (cn_name like ? or en_name like ?)",
                Integer.class, TENANT, like, like);
            totals.put("major", total == null ? 0 : total);
        }
        if (all || "case".equals(sc)) {
            Integer total = jdbc.queryForObject(
                "select count(*) from slx_global_case where tenant_id = ? and status = 'published' and title like ?",
                Integer.class, TENANT, like);
            totals.put("case", total == null ? 0 : total);
        }
        if (all || "program".equals(sc)) {
            Integer total = jdbc.queryForObject(
                "select count(*) from slx_university_program where tenant_id = ? and status = 'published' and name like ?",
                Integer.class, TENANT, like);
            totals.put("program", total == null ? 0 : total);
        }
        if (all || "mall".equals(sc)) {
            Integer total = jdbc.queryForObject(
                "select count(*) from slx_goods where tenant_id = ? and status = 'published' and name like ?",
                Integer.class, TENANT, like);
            totals.put("mall", total == null ? 0 : total);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("query", kw);
        out.put("scope", sc);
        out.put("universities", universities);
        out.put("teachers", teachers);
        out.put("posts", posts);
        out.put("totals", totals);
        return out;
    }

    // ---------------------------------------------------------------- API-APP-HOME-001

    /** 学生端首页（按身份配置的区块；游客可用，已登录以服务端当前身份为准并返回未读数）。 */
    public Map<String, Object> home(String identityParam, Long userId) {
        String identity = null;
        int unread = 0;
        if (userId != null) {
            List<Map<String, Object>> rows = jdbc.queryForList(
                "select identity from slx_app_user where tenant_id = ? and id = ?", TENANT, userId);
            if (rows.isEmpty()) {
                throw new ServiceException("用户不存在或已注销", 401);
            }
            identity = AppView.upper(rows.get(0).get("identity"));
            Object total = messageService.unreadSummary(userId).get("total");
            unread = total instanceof Number n ? n.intValue() : 0;
        }
        if (identity == null || identity.isBlank()) {
            identity = identityParam == null || identityParam.isBlank() ? "HIGH_SCHOOL" : AppView.upper(identityParam);
        }
        if (!IDENTITIES.contains(identity)) {
            throw new ServiceException("身份类型不合法", 400);
        }

        List<Map<String, Object>> blocks = new ArrayList<>();
        // 1. 品牌区
        List<Map<String, Object>> brandItems = new ArrayList<>();
        Map<String, Object> brand = new LinkedHashMap<>();
        brand.put("name", "闪留学");
        brand.put("logoUrl", null);
        brandItems.add(brand);
        blocks.add(block("brand", "brand", "闪留学", 1, true, null, null, brandItems));

        // 2. 搜索区（热门搜索词来自运营配置 global 场景）
        List<String> hotKeywords = new ArrayList<>();
        for (Map<String, Object> row : jdbc.queryForList(
            "select keyword from slx_hot_search where tenant_id = ? and scene = 'global' and status = 'published' "
                + "and (start_at is null or start_at <= now(3)) and (end_at is null or end_at >= now(3)) order by sort asc, id asc limit 5", TENANT)) {
            hotKeywords.add(AppView.str(row.get("keyword")));
        }
        Map<String, Object> searchItem = new LinkedHashMap<>();
        searchItem.put("placeholder", "搜索院校、专业、案例、名师");
        searchItem.put("hotKeywords", hotKeywords);
        List<Map<String, Object>> searchItems = new ArrayList<>();
        searchItems.add(searchItem);
        blocks.add(block("search", "search", null, 2, true, null, null, searchItems));

        // 3. 双卡（按身份 Q2）
        blocks.add(block("dual_cards", "dual_cards", null, 3, true, 2, null, dualCards(identity)));

        // 4. 金刚区（固定 7 个入口，按身份排序；未上架服务方案时隐藏「解决方案」）
        blocks.add(block("kingkong", "kingkong", null, 4, true, 7, null, kingkong(identity)));

        // 5. Banner（暂无 Banner 数据源 → 隐藏）
        blocks.add(block("banner", "banner", null, 5, false, 2, null, new ArrayList<>()));

        // 6. 热门排名
        List<Map<String, Object>> rankingItems = new ArrayList<>();
        for (Map<String, Object> row : jdbc.queryForList(
            "select id, name, publisher, year from slx_ranking_board where tenant_id = ? and status = 'published' order by sort asc, id asc limit 3", TENANT)) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("boardId", String.valueOf(AppView.longVal(row.get("id"))));
            item.put("name", AppView.str(row.get("name")));
            item.put("publisher", AppView.str(row.get("publisher")));
            item.put("year", AppView.intVal(row.get("year")));
            rankingItems.add(item);
        }
        blocks.add(block("hot_rankings", "ranking", "热门排名", 6, !rankingItems.isEmpty(), 3, "/rankings", rankingItems));

        // 7. 热门院校
        List<Map<String, Object>> universityItems = new ArrayList<>();
        for (Map<String, Object> row : jdbc.queryForList(
            "select * from slx_university where tenant_id = ? and status = 'published' order by sort_weight asc, id asc limit 4", TENANT)) {
            universityItems.add(contentService.universitySummary(row));
        }
        blocks.add(block("hot_universities", "university", "热门院校", 7, !universityItems.isEmpty(), 4, "/universities", universityItems));

        // 8. 推荐案例
        List<Map<String, Object>> caseItems = new ArrayList<>();
        for (Map<String, Object> row : jdbc.queryForList(
            "select id, title, cover_file_id, tag_codes, published_at from slx_global_case where tenant_id = ? and status = 'published' order by published_at desc, id desc limit 3", TENANT)) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("caseId", String.valueOf(AppView.longVal(row.get("id"))));
            item.put("title", AppView.str(row.get("title")));
            item.put("coverUrl", fileUrlResolver.url(row.get("cover_file_id"), false));
            item.put("tags", AppView.stringList(row.get("tag_codes")));
            item.put("publishedAt", AppView.iso(row.get("published_at")));
            caseItems.add(item);
        }
        blocks.add(block("recommended_cases", "case", "推荐案例", 8, !caseItems.isEmpty(), 3, "/cases", caseItems));

        // 9. 科研讲座
        List<Map<String, Object>> lectureItems = new ArrayList<>();
        for (Map<String, Object> row : jdbc.queryForList(
            "select id, title, cover_file_id, duration_seconds, play_count, published_at from slx_lecture where tenant_id = ? and status = 'published' order by sort asc, id desc limit 3", TENANT)) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("lectureId", String.valueOf(AppView.longVal(row.get("id"))));
            item.put("title", AppView.str(row.get("title")));
            item.put("coverUrl", fileUrlResolver.url(row.get("cover_file_id"), false));
            item.put("durationSeconds", AppView.intVal(row.get("duration_seconds")));
            item.put("playCount", AppView.intVal(row.get("play_count")) == null ? 0 : AppView.intVal(row.get("play_count")));
            item.put("publishedAt", AppView.iso(row.get("published_at")));
            lectureItems.add(item);
        }
        blocks.add(block("lectures", "lecture", "科研讲座", 9, !lectureItems.isEmpty(), 3, "/lectures", lectureItems));

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("identity", identity);
        out.put("generatedAt", AppView.iso(LocalDateTime.now()));
        out.put("blocks", blocks);
        out.put("unreadCount", unread);
        return out;
    }

    // ---------------------------------------------------------------- 首页区块构造

    private Map<String, Object> block(String blockId, String type, String title, int order, boolean visible,
                                      Integer limit, String morePath, List<Map<String, Object>> items) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("blockId", blockId);
        out.put("type", type);
        out.put("title", title);
        out.put("order", order);
        out.put("visible", visible);
        out.put("limit", limit);
        out.put("morePath", morePath);
        out.put("items", items);
        return out;
    }

    /** Q2：首页双卡按身份（高中生→院校库+成功案例；大学生/留学生→院校库+学分转化；在职/其他→院校库+学历提升）。 */
    private List<Map<String, Object>> dualCards(String identity) {
        List<Map<String, Object>> items = new ArrayList<>();
        items.add(card("universities", "院校库", "查院校排名与录取要求", "/universities"));
        switch (identity) {
            case "UNDERGRADUATE":
            case "OVERSEAS_STUDENT":
                items.add(card("credit-transfer", "学分转化", "了解学分转化项目与流程", "/credit-transfer"));
                break;
            case "EMPLOYED":
            case "OTHER":
                items.add(card("degree-upgrade", "学历提升", "学历提升与移民评估测试", "/other-tests"));
                break;
            case "HIGH_SCHOOL":
            case "EDUCATOR":
            default:
                items.add(card("cases", "成功案例", "看看学长学姐的录取故事", "/cases"));
                break;
        }
        return items;
    }

    private Map<String, Object> card(String cardId, String title, String subtitle, String target) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("cardId", cardId);
        item.put("title", title);
        item.put("subtitle", subtitle);
        item.put("target", target);
        return item;
    }

    /** Q3：金刚区固定 7 个入口，不分页，按身份调整顺序；未上架任何服务方案时隐藏「解决方案」（REQ-APP-031）。 */
    private List<Map<String, Object>> kingkong(String identity) {
        Map<String, String[]> entries = new LinkedHashMap<>();
        entries.put("universities", new String[]{"院校库", "/universities"});
        entries.put("majors", new String[]{"专业库", "/majors"});
        entries.put("rankings", new String[]{"排名榜", "/rankings"});
        entries.put("cases", new String[]{"成功案例", "/cases"});
        entries.put("lectures", new String[]{"科研讲座", "/lectures"});
        entries.put("solutions", new String[]{"解决方案", "/service-plans"});
        entries.put("ai", new String[]{"AI 小闪", "/ai"});

        List<String> order;
        switch (identity) {
            case "UNDERGRADUATE":
            case "OVERSEAS_STUDENT":
                order = List.of("universities", "majors", "rankings", "lectures", "cases", "solutions", "ai");
                break;
            case "EMPLOYED":
            case "OTHER":
                order = List.of("universities", "majors", "solutions", "lectures", "cases", "rankings", "ai");
                break;
            case "EDUCATOR":
                order = List.of("universities", "majors", "cases", "rankings", "lectures", "solutions", "ai");
                break;
            case "HIGH_SCHOOL":
            default:
                order = List.of("universities", "rankings", "cases", "majors", "lectures", "solutions", "ai");
                break;
        }
        Integer plans = jdbc.queryForObject(
            "select count(*) from slx_service_plan where tenant_id = ? and status = 'published'", Integer.class, TENANT);
        boolean hasSolutions = plans != null && plans > 0;
        List<Map<String, Object>> items = new ArrayList<>();
        int seq = 0;
        for (String id : order) {
            if ("solutions".equals(id) && !hasSolutions) {
                continue;
            }
            String[] meta = entries.get(id);
            Map<String, Object> item = new LinkedHashMap<>();
            seq++;
            item.put("entryId", id);
            item.put("title", meta[0]);
            item.put("icon", null);
            item.put("target", meta[1]);
            item.put("order", seq);
            items.add(item);
        }
        return items;
    }

    // ---------------------------------------------------------------- 搜索辅助

    private Map<String, Object> postSummary(Map<String, Object> row, Long viewerId) {
        long postId = AppView.longVal(row.get("id"));
        Long authorId = AppView.longVal(row.get("author_id"));
        String authorName = null;
        if (authorId != null) {
            List<Map<String, Object>> authors = jdbc.queryForList(
                "select nickname from slx_app_user where tenant_id = ? and id = ?", TENANT, authorId);
            if (!authors.isEmpty()) {
                authorName = AppView.str(authors.get(0).get("nickname"));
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
        out.put("authorAvatarUrl", null);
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
        for (Map<String, Object> row : jdbc.queryForList(
            "select name from slx_topic where tenant_id = ? and id in (" + in + ")", args.toArray())) {
            names.add(AppView.str(row.get("name")));
        }
        return names;
    }

    private static String escapeLike(String kw) {
        return kw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}