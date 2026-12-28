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

/** 管理端 UGC 审核域：帖子/评论/院校讨论审核、审核日志、举报、申诉、敏感词、UGC 热点配置。 */
@Service
@RequiredArgsConstructor
public class ShlxAdminUgcService {

    private final JdbcTemplate jdbc;

    // ============================================================ 热点配置
    public Map<String, Object> hotSpotsGet() {
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select * from slx_ugc_hot_spot where tenant_id=? order by sort asc, id asc", currentTenant())) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("id", String.valueOf(r.get("id")));
            it.put("title", str(r.get("title")));
            it.put("heatValue", str(r.get("heat_value")));
            it.put("topicId", r.get("topic_id") == null ? null : String.valueOf(r.get("topic_id")));
            it.put("sort", intVal(r.get("sort")));
            it.put("status", str(r.get("status")));
            items.add(it);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("updatedAt", iso(now()));
        return out;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> hotSpotsSave(Map<String, Object> body) {
        String t = currentTenant();
        Object itemsObj = body == null ? null : body.get("items");
        if (!(itemsObj instanceof List<?> list)) {
            throw new ServiceException("items 必填且为数组", 40001);
        }
        jdbc.update("delete from slx_ugc_hot_spot where tenant_id=?", t);
        LocalDateTime now = now();
        int sort = 1;
        for (Object o : list) {
            if (!(o instanceof Map<?, ?> m)) continue;
            String title = m.get("title") == null ? "" : String.valueOf(m.get("title")).trim();
            if (title.isEmpty()) throw new ServiceException("热点 title 不能为空", 40001);
            Long topicId = m.get("topicId") == null || String.valueOf(m.get("topicId")).isBlank() ? null : parseId(String.valueOf(m.get("topicId")), "topicId");
            long id = m.get("id") == null || String.valueOf(m.get("id")).isBlank() ? IdWorker.getId() : parseId(String.valueOf(m.get("id")), "id");
            jdbc.update("insert into slx_ugc_hot_spot (id, tenant_id, title, heat_value, topic_id, sort, status, create_time, update_time) values (?,?,?,?,?,?,?,?,?)",
                id, t, title, m.get("heatValue") == null ? null : String.valueOf(m.get("heatValue")), topicId,
                m.get("sort") == null ? sort : intVal(m.get("sort")), m.get("status") == null ? "published" : String.valueOf(m.get("status")), now, now);
            sort++;
        }
        return hotSpotsGet();
    }

    // ============================================================ 帖子
    public TableDataInfo<Map<String, Object>> postList(String reviewStatus, String categoryCode, String authorId, String keyword,
                                                       String queueSource, String isFeatured, String cityCode,
                                                       String dateFrom, String dateTo, Integer page, Integer pageSize) {
        String t = currentTenant();
        StringBuilder w = new StringBuilder(" where p.tenant_id=? ");
        List<Object> a = new ArrayList<>(List.of(t));
        if (notBlank(reviewStatus)) { w.append(" and p.review_status=? "); a.add(reviewStatus.trim()); }
        if (notBlank(categoryCode)) { w.append(" and p.category_code=? "); a.add(categoryCode.trim()); }
        if (notBlank(authorId)) { w.append(" and p.author_id=? "); a.add(parseId(authorId, "authorId")); }
        if (notBlank(keyword)) { w.append(" and (p.title like ? or p.content like ?) "); a.add("%" + keyword.trim() + "%"); a.add("%" + keyword.trim() + "%"); }
        if (notBlank(isFeatured)) { w.append(" and p.is_featured=? "); a.add(bool(isFeatured) ? 1 : 0); }
        if (notBlank(cityCode)) { w.append(" and p.city_code=? "); a.add(cityCode.trim()); }
        if (notBlank(queueSource)) {
            if ("machine_suspected".equals(queueSource)) w.append(" and p.review_status='suspected' ");
            else if ("user_report".equals(queueSource)) w.append(" and exists (select 1 from slx_report rp where rp.tenant_id=p.tenant_id and rp.target_type='post' and rp.target_id=p.id) ");
        }
        LocalDateTime df = parseDateTime(dateFrom, "dateFrom"), dt = parseDateTime(dateTo, "dateTo");
        if (df != null) { w.append(" and p.create_time>=? "); a.add(df); }
        if (dt != null) { w.append(" and p.create_time<=? "); a.add(dt); }
        int p = pageNum(page), size = pageSize(pageSize);
        Long total = jdbc.queryForObject("select count(*) from slx_post p " + w, Long.class, a.toArray());
        List<Object> q = new ArrayList<>(a); q.add(size); q.add((p - 1) * size);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select p.* from slx_post p " + w + " order by p.create_time desc, p.id desc limit ? offset ?", q.toArray())) {
            rows.add(postSummary(r));
        }
        return new TableDataInfo<>(rows, total == null ? 0 : total);
    }

    private Map<String, Object> postSummary(Map<String, Object> r) {
        Map<String, Object> it = new LinkedHashMap<>();
        it.put("postId", String.valueOf(r.get("id")));
        it.put("author", brief(r.get("author_id")));
        it.put("title", str(r.get("title")));
        it.put("categoryCode", str(r.get("category_code")));
        it.put("reviewStatus", str(r.get("review_status")));
        it.put("status", str(r.get("status")));
        it.put("isFeatured", boolVal(r.get("is_featured")));
        it.put("machineScore", r.get("machine_score"));
        it.put("publishedAt", isoRow(r.get("published_at")));
        it.put("createdAt", isoRow(r.get("create_time")));
        it.put("cityCode", str(r.get("city_code")));
        it.put("likeCount", intVal(r.get("like_count")));
        it.put("commentCount", intVal(r.get("comment_count")));
        it.put("browseCount", intVal(r.get("browse_count")));
        return it;
    }

    public Map<String, Object> postDetail(String idRaw) {
        String t = currentTenant();
        long id = parseId(idRaw, "id");
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_post where tenant_id=? and id=?", t, id);
        if (rows.isEmpty()) throw new ServiceException("帖子不存在", 40401);
        Map<String, Object> r = rows.get(0);
        Map<String, Object> out = postSummary(r);
        out.put("content", str(r.get("content")));
        out.put("images", parseList(r.get("images_json")));
        out.put("topicIds", parseList(r.get("topic_ids")));
        List<Map<String, Object>> topics = new ArrayList<>();
        for (Object tid : parseList(r.get("topic_ids"))) {
            List<Map<String, Object>> tr = jdbc.queryForList("select id, name from slx_topic where tenant_id=? and id=?", t, String.valueOf(tid));
            if (!tr.isEmpty()) {
                Map<String, Object> x = new LinkedHashMap<>();
                x.put("topicId", String.valueOf(tr.get(0).get("id")));
                x.put("name", str(tr.get(0).get("name")));
                topics.add(x);
            }
        }
        out.put("topics", topics);
        out.put("mentionUserIds", parseList(r.get("mention_user_ids")));
        out.put("location", parseObj(r.get("location_json")));
        out.put("machineResult", parseObj(r.get("machine_result_json")));
        List<Map<String, Object>> logs = new ArrayList<>();
        for (Map<String, Object> lr : jdbc.queryForList("select * from slx_post_review_log where tenant_id=? and content_type='post' and content_id=? order by create_time desc", t, id)) {
            logs.add(reviewLog(lr));
        }
        out.put("reviewLogs", logs);
        List<Map<String, Object>> comments = new ArrayList<>();
        for (Map<String, Object> cr : jdbc.queryForList("select * from slx_comment where tenant_id=? and post_id=? order by create_time desc limit 50", t, id)) {
            comments.add(commentSummary(cr));
        }
        out.put("comments", comments);
        return out;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> postModerate(String idRaw, Map<String, Object> body) {
        long id = parseId(idRaw, "id");
        Map<String, Object> out = moderate("post", id, body, "postId");
        return out;
    }

    private Map<String, Object> moderate(String contentType, long id, Map<String, Object> body, String idField) {
        String t = currentTenant();
        String table = switch (contentType) { case "post" -> "slx_post"; case "comment" -> "slx_comment"; default -> "slx_discussion"; };
        List<Map<String, Object>> rows = jdbc.queryForList("select * from " + table + " where tenant_id=? and id=?", t, id);
        if (rows.isEmpty()) throw new ServiceException(contentType + " 不存在", 40401);
        Map<String, Object> r = rows.get(0);
        if (body == null) throw new ServiceException("请求体不能为空", 40001);
        String action = str(body.get("action")) == null ? "" : str(body.get("action")).trim().toLowerCase(Locale.ROOT);
        if (!List.of("pass", "take_down", "restore").contains(action)) throw new ServiceException("action 仅支持 pass/take_down/restore", 40001);
        String expected = str(body.get("expectedReviewStatus"));
        if (notBlank(expected) && !expected.equals(str(r.get("review_status")))) {
            throw new ServiceException("审核状态已变化，请刷新后重试", 40901);
        }
        String reasonCode = str(body.get("reasonCode"));
        if ("take_down".equals(action) && !notBlank(reasonCode)) throw new ServiceException("下架必须填写 reasonCode", 40001);
        if (notBlank(reasonCode) && reasonCode.length() > 32) throw new ServiceException("reasonCode 不超过 32 字", 40001);
        String remark = str(body.get("remark"));
        if (remark != null && remark.length() > 255) throw new ServiceException("remark 不超过 255 字", 40001);
        String status, reviewStatus;
        if ("pass".equals(action)) { status = "published"; reviewStatus = "passed"; }
        else if ("take_down".equals(action)) { status = "offline"; reviewStatus = "taken_down"; }
        else { status = "published"; reviewStatus = "restored"; }
        LocalDateTime now = now();
        jdbc.update("update " + table + " set status=?, review_status=?, update_time=? where tenant_id=? and id=?", status, reviewStatus, now, t, id);
        long logId = insertReviewLog(contentType, id, "manual", action, reasonCode, remark, now);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put(idField, String.valueOf(id));
        out.put("status", status);
        out.put("reviewStatus", reviewStatus);
        out.put("reviewLogId", String.valueOf(logId));
        out.put("operatedAt", iso(now));
        return out;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> postBatchModerate(Map<String, Object> body) {
        Object idsObj = body == null ? null : body.get("postIds");
        if (!(idsObj instanceof List<?> list) || list.isEmpty()) throw new ServiceException("postIds 必填且非空", 40001);
        if (list.size() > 100) throw new ServiceException("postIds 单次最多 100 条", 40001);
        Set<String> uniq = new LinkedHashSet<>();
        for (Object o : list) uniq.add(String.valueOf(o));
        if (uniq.size() != list.size()) throw new ServiceException("postIds 不允许重复", 40001);
        List<Map<String, Object>> results = new ArrayList<>();
        int ok = 0;
        for (String pid : uniq) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("postId", pid);
            try {
                Map<String, Object> r = moderate("post", parseId(pid, "postId"), body, "postId");
                item.put("success", true);
                item.put("reviewStatus", r.get("reviewStatus"));
                item.put("reviewLogId", r.get("reviewLogId"));
                item.put("errorCode", null); item.put("message", null);
                ok++;
            } catch (Exception e) {
                item.put("success", false);
                item.put("reviewStatus", null); item.put("reviewLogId", null);
                item.put("errorCode", e instanceof ServiceException se ? "40001" : "50000");
                item.put("message", e.getMessage());
            }
            results.add(item);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("total", uniq.size());
        out.put("succeeded", ok);
        out.put("failed", uniq.size() - ok);
        out.put("results", results);
        return out;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> postFeature(String idRaw, Map<String, Object> body) {
        String t = currentTenant();
        long id = parseId(idRaw, "id");
        if (jdbc.queryForList("select id from slx_post where tenant_id=? and id=?", t, id).isEmpty()) throw new ServiceException("帖子不存在", 40401);
        if (body == null || !(body.get("isFeatured") instanceof Boolean b)) throw new ServiceException("isFeatured 必填", 40001);
        LocalDateTime now = now();
        jdbc.update("update slx_post set is_featured=?, update_time=? where tenant_id=? and id=?", b ? 1 : 0, now, t, id);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("postId", String.valueOf(id));
        out.put("isFeatured", b);
        out.put("updatedAt", iso(now));
        return out;
    }

    // ============================================================ 评论
    public TableDataInfo<Map<String, Object>> commentList(String postId, String authorId, String reviewStatus, String keyword,
                                                           String dateFrom, String dateTo, Integer page, Integer pageSize) {
        String t = currentTenant();
        StringBuilder w = new StringBuilder(" where c.tenant_id=? ");
        List<Object> a = new ArrayList<>(List.of(t));
        if (notBlank(postId)) { w.append(" and c.post_id=? "); a.add(parseId(postId, "postId")); }
        if (notBlank(authorId)) { w.append(" and c.author_id=? "); a.add(parseId(authorId, "authorId")); }
        if (notBlank(reviewStatus)) { w.append(" and c.review_status=? "); a.add(reviewStatus.trim()); }
        if (notBlank(keyword)) { w.append(" and c.content like ? "); a.add("%" + keyword.trim() + "%"); }
        LocalDateTime df = parseDateTime(dateFrom, "dateFrom"), dt = parseDateTime(dateTo, "dateTo");
        if (df != null) { w.append(" and c.create_time>=? "); a.add(df); }
        if (dt != null) { w.append(" and c.create_time<=? "); a.add(dt); }
        int p = pageNum(page), size = pageSize(pageSize);
        Long total = jdbc.queryForObject("select count(*) from slx_comment c " + w, Long.class, a.toArray());
        List<Object> q = new ArrayList<>(a); q.add(size); q.add((p - 1) * size);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select c.*, p.title as post_title from slx_comment c left join slx_post p on p.id=c.post_id " + w + " order by c.create_time desc, c.id desc limit ? offset ?", q.toArray())) {
            Map<String, Object> it = commentSummary(r);
            it.put("postTitle", str(r.get("post_title")));
            rows.add(it);
        }
        return new TableDataInfo<>(rows, total == null ? 0 : total);
    }

    private Map<String, Object> commentSummary(Map<String, Object> r) {
        Map<String, Object> it = new LinkedHashMap<>();
        it.put("commentId", String.valueOf(r.get("id")));
        it.put("postId", String.valueOf(r.get("post_id")));
        it.put("postTitle", null);
        it.put("author", brief(r.get("author_id")));
        it.put("parentId", r.get("parent_id") == null ? null : String.valueOf(r.get("parent_id")));
        it.put("replyToUserId", r.get("reply_to_user_id") == null ? null : String.valueOf(r.get("reply_to_user_id")));
        it.put("content", str(r.get("content")));
        it.put("images", parseList(r.get("images_json")));
        it.put("likeCount", intVal(r.get("like_count")));
        it.put("reviewStatus", str(r.get("review_status")));
        it.put("status", str(r.get("status")));
        it.put("createdAt", isoRow(r.get("create_time")));
        return it;
    }

    public Map<String, Object> commentModerate(String idRaw, Map<String, Object> body) {
        return moderate("comment", parseId(idRaw, "id"), body, "commentId");
    }

    // ============================================================ 院校讨论
    public TableDataInfo<Map<String, Object>> discussionList(String universityId, String categoryCode, String authorId, String reviewStatus,
                                                              String keyword, String dateFrom, String dateTo, Integer page, Integer pageSize) {
        String t = currentTenant();
        StringBuilder w = new StringBuilder(" where d.tenant_id=? ");
        List<Object> a = new ArrayList<>(List.of(t));
        if (notBlank(universityId)) { w.append(" and d.university_id=? "); a.add(parseId(universityId, "universityId")); }
        if (notBlank(categoryCode)) { w.append(" and d.category_code=? "); a.add(categoryCode.trim()); }
        if (notBlank(authorId)) { w.append(" and d.author_id=? "); a.add(parseId(authorId, "authorId")); }
        if (notBlank(reviewStatus)) { w.append(" and d.review_status=? "); a.add(reviewStatus.trim()); }
        if (notBlank(keyword)) { w.append(" and (d.title like ? or d.content like ?) "); a.add("%" + keyword.trim() + "%"); a.add("%" + keyword.trim() + "%"); }
        LocalDateTime df = parseDateTime(dateFrom, "dateFrom"), dt = parseDateTime(dateTo, "dateTo");
        if (df != null) { w.append(" and d.create_time>=? "); a.add(df); }
        if (dt != null) { w.append(" and d.create_time<=? "); a.add(dt); }
        int p = pageNum(page), size = pageSize(pageSize);
        Long total = jdbc.queryForObject("select count(*) from slx_discussion d " + w, Long.class, a.toArray());
        List<Object> q = new ArrayList<>(a); q.add(size); q.add((p - 1) * size);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select d.*, u.cn_name as uni_name from slx_discussion d left join slx_university u on u.id=d.university_id " + w + " order by d.create_time desc, d.id desc limit ? offset ?", q.toArray())) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("discussionId", String.valueOf(r.get("id")));
            it.put("universityId", String.valueOf(r.get("university_id")));
            it.put("universityName", str(r.get("uni_name")));
            it.put("author", brief(r.get("author_id")));
            it.put("title", str(r.get("title")));
            it.put("content", str(r.get("content")));
            it.put("categoryCode", str(r.get("category_code")));
            it.put("likeCount", intVal(r.get("like_count")));
            it.put("commentCount", intVal(r.get("comment_count")));
            it.put("reviewStatus", str(r.get("review_status")));
            it.put("status", str(r.get("status")));
            it.put("createdAt", isoRow(r.get("create_time")));
            rows.add(it);
        }
        return new TableDataInfo<>(rows, total == null ? 0 : total);
    }

    public Map<String, Object> discussionModerate(String idRaw, Map<String, Object> body) {
        return moderate("discussion", parseId(idRaw, "id"), body, "discussionId");
    }

    // ============================================================ 敏感词
    public TableDataInfo<Map<String, Object>> sensitiveList(String keyword, String level, String category, String status,
                                                             String dateFrom, String dateTo, Integer page, Integer pageSize) {
        String t = currentTenant();
        StringBuilder w = new StringBuilder(" where tenant_id=? ");
        List<Object> a = new ArrayList<>(List.of(t));
        if (notBlank(keyword)) { w.append(" and word like ? "); a.add("%" + keyword.trim() + "%"); }
        if (notBlank(level)) { w.append(" and level=? "); a.add(level.trim()); }
        if (notBlank(category)) { w.append(" and category=? "); a.add(category.trim()); }
        if (notBlank(status)) { w.append(" and status=? "); a.add(status.trim()); }
        LocalDateTime df = parseDateTime(dateFrom, "dateFrom"), dt = parseDateTime(dateTo, "dateTo");
        if (df != null) { w.append(" and create_time>=? "); a.add(df); }
        if (dt != null) { w.append(" and create_time<=? "); a.add(dt); }
        int p = pageNum(page), size = pageSize(pageSize);
        Long total = jdbc.queryForObject("select count(*) from slx_sensitive_word " + w, Long.class, a.toArray());
        List<Object> q = new ArrayList<>(a); q.add(size); q.add((p - 1) * size);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select * from slx_sensitive_word " + w + " order by create_time desc, id desc limit ? offset ?", q.toArray())) {
            rows.add(wordVo(r));
        }
        return new TableDataInfo<>(rows, total == null ? 0 : total);
    }

    private Map<String, Object> wordVo(Map<String, Object> r) {
        Map<String, Object> it = new LinkedHashMap<>();
        it.put("wordId", String.valueOf(r.get("id")));
        it.put("word", str(r.get("word")));
        it.put("level", str(r.get("level")));
        it.put("category", str(r.get("category")));
        it.put("status", str(r.get("status")));
        it.put("createdBy", r.get("create_by") == null ? null : String.valueOf(r.get("create_by")));
        it.put("createdAt", isoRow(r.get("create_time")));
        it.put("updatedAt", isoRow(r.get("update_time")));
        return it;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> sensitiveCreate(Map<String, Object> body) {
        String t = currentTenant();
        if (body == null) throw new ServiceException("请求体不能为空", 40001);
        String word = validateWord(body.get("word"), body.get("level"), body.get("category"));
        if (existsWord(t, word, null)) throw new ServiceException("敏感词已存在", 40903);
        String status = notBlank(str(body.get("status"))) ? str(body.get("status")).trim() : "enabled";
        if (!List.of("enabled", "disabled").contains(status)) throw new ServiceException("status 仅支持 enabled/disabled", 40001);
        long id = IdWorker.getId();
        LocalDateTime now = now();
        jdbc.update("insert into slx_sensitive_word (id, tenant_id, word, level, category, status, create_by, create_time, update_time) values (?,?,?,?,?,?,?,?,?)",
            id, t, word, str(body.get("level")).trim(), str(body.get("category")).trim(), status, LoginHelper.getUserId(), now, now);
        return wordVo(jdbc.queryForMap("select * from slx_sensitive_word where id=?", id));
    }

    private String validateWord(Object w, Object lv, Object cat) {
        String word = w == null ? "" : String.valueOf(w).trim();
        if (word.isEmpty() || word.length() > 100) throw new ServiceException("word 必填且不超过 100 字", 40001);
        String level = lv == null ? "" : String.valueOf(lv).trim();
        if (!List.of("block", "review", "replace").contains(level)) throw new ServiceException("level 仅支持 block/review/replace", 40001);
        String category = cat == null ? "" : String.valueOf(cat).trim();
        if (category.isEmpty() || category.length() > 32) throw new ServiceException("category 必填且不超过 32 字", 40001);
        return word;
    }

    private boolean existsWord(String t, String word, Long excludeId) {
        int n = excludeId == null
            ? jdbc.queryForObject("select count(*) from slx_sensitive_word where tenant_id=? and word=?", Integer.class, t, word)
            : jdbc.queryForObject("select count(*) from slx_sensitive_word where tenant_id=? and word=? and id<>?", Integer.class, t, word, excludeId);
        return n > 0;
    }

    public Map<String, Object> sensitiveGet(String idRaw) {
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_sensitive_word where tenant_id=? and id=?", currentTenant(), parseId(idRaw, "id"));
        if (rows.isEmpty()) throw new ServiceException("敏感词不存在", 40401);
        return wordVo(rows.get(0));
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> sensitiveUpdate(String idRaw, Map<String, Object> body) {
        String t = currentTenant();
        long id = parseId(idRaw, "id");
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_sensitive_word where tenant_id=? and id=?", t, id);
        if (rows.isEmpty()) throw new ServiceException("敏感词不存在", 40401);
        if (body == null) throw new ServiceException("请求体不能为空", 40001);
        Map<String, Object> cur = rows.get(0);
        String word = body.containsKey("word") ? str(body.get("word")).trim() : str(cur.get("word"));
        if (word.isEmpty() || word.length() > 100) throw new ServiceException("word 不超过 100 字", 40001);
        if (existsWord(t, word, id)) throw new ServiceException("敏感词已存在", 40903);
        String level = body.containsKey("level") ? str(body.get("level")).trim() : str(cur.get("level"));
        if (!List.of("block", "review", "replace").contains(level)) throw new ServiceException("level 仅支持 block/review/replace", 40001);
        String category = body.containsKey("category") ? str(body.get("category")).trim() : str(cur.get("category"));
        if (category.isEmpty() || category.length() > 32) throw new ServiceException("category 不超过 32 字", 40001);
        String status = body.containsKey("status") ? str(body.get("status")).trim() : str(cur.get("status"));
        if (!List.of("enabled", "disabled").contains(status)) throw new ServiceException("status 仅支持 enabled/disabled", 40001);
        jdbc.update("update slx_sensitive_word set word=?, level=?, category=?, status=?, update_time=? where tenant_id=? and id=?", word, level, category, status, now(), t, id);
        return wordVo(jdbc.queryForMap("select * from slx_sensitive_word where id=?", id));
    }

    public Map<String, Object> sensitiveDelete(String idRaw) {
        String t = currentTenant();
        long id = parseId(idRaw, "id");
        int n = jdbc.update("delete from slx_sensitive_word where tenant_id=? and id=?", t, id);
        if (n == 0) throw new ServiceException("敏感词不存在", 40401);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("wordId", String.valueOf(id));
        out.put("deleted", true);
        return out;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> sensitiveImport(Map<String, Object> body) {
        String t = currentTenant();
        if (body == null) throw new ServiceException("请求体不能为空", 40001);
        Object itemsObj = body.get("items");
        if (!(itemsObj instanceof List<?> items) || items.isEmpty()) throw new ServiceException("items 必填且非空", 40001);
        String strategy = notBlank(str(body.get("duplicateStrategy"))) ? str(body.get("duplicateStrategy")).trim() : "skip";
        if (!List.of("skip", "overwrite").contains(strategy)) throw new ServiceException("duplicateStrategy 仅支持 skip/overwrite", 40001);
        int inserted = 0, updated = 0, skipped = 0, failed = 0;
        List<Map<String, Object>> errors = new ArrayList<>();
        int rowNo = 1;
        for (Object o : items) {
            try {
                if (!(o instanceof Map<?, ?> m)) throw new ServiceException("行格式错误", 40001);
                Map<String, Object> mm = new HashMap<>();
                m.forEach((k, v) -> mm.put(String.valueOf(k), v));
                String word = validateWord(mm.get("word"), mm.get("level"), mm.get("category"));
                String status = notBlank(str(mm.get("status"))) ? str(mm.get("status")).trim() : "enabled";
                if (!List.of("enabled", "disabled").contains(status)) throw new ServiceException("status 仅支持 enabled/disabled", 40001);
                List<Map<String, Object>> ex = jdbc.queryForList("select * from slx_sensitive_word where tenant_id=? and word=?", t, word);
                if (!ex.isEmpty()) {
                    if ("overwrite".equals(strategy)) {
                        jdbc.update("update slx_sensitive_word set level=?, category=?, status=?, update_time=? where id=?", str(mm.get("level")).trim(), str(mm.get("category")).trim(), status, now(), ex.get(0).get("id"));
                        updated++;
                    } else skipped++;
                } else {
                    LocalDateTime now = now();
                    jdbc.update("insert into slx_sensitive_word (id, tenant_id, word, level, category, status, create_by, create_time, update_time) values (?,?,?,?,?,?,?,?,?)",
                        IdWorker.getId(), t, word, str(mm.get("level")).trim(), str(mm.get("category")).trim(), status, LoginHelper.getUserId(), now, now);
                    inserted++;
                }
            } catch (Exception e) {
                failed++;
                Map<String, Object> err = new LinkedHashMap<>();
                err.put("rowNo", rowNo);
                err.put("word", o instanceof Map<?, ?> mm ? mm.get("word") : null);
                err.put("message", e.getMessage());
                errors.add(err);
            }
            rowNo++;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("total", items.size());
        out.put("inserted", inserted);
        out.put("updated", updated);
        out.put("skipped", skipped);
        out.put("failed", failed);
        out.put("errors", errors);
        return out;
    }

    // ============================================================ 举报
    public TableDataInfo<Map<String, Object>> reportList(String status, String targetType, String targetId, String reporterId,
                                                           String reasonCode, String dateFrom, String dateTo, Integer page, Integer pageSize) {
        String t = currentTenant();
        StringBuilder w = new StringBuilder(" where tenant_id=? ");
        List<Object> a = new ArrayList<>(List.of(t));
        if (notBlank(status)) { w.append(" and status=? "); a.add(status.trim()); }
        if (notBlank(targetType)) { w.append(" and target_type=? "); a.add(targetType.trim()); }
        if (notBlank(targetId)) { w.append(" and target_id=? "); a.add(parseId(targetId, "targetId")); }
        if (notBlank(reporterId)) { w.append(" and reporter_id=? "); a.add(parseId(reporterId, "reporterId")); }
        if (notBlank(reasonCode)) { w.append(" and reason_code=? "); a.add(reasonCode.trim()); }
        LocalDateTime df = parseDateTime(dateFrom, "dateFrom"), dt = parseDateTime(dateTo, "dateTo");
        if (df != null) { w.append(" and create_time>=? "); a.add(df); }
        if (dt != null) { w.append(" and create_time<=? "); a.add(dt); }
        int p = pageNum(page), size = pageSize(pageSize);
        Long total = jdbc.queryForObject("select count(*) from slx_report " + w, Long.class, a.toArray());
        List<Object> q = new ArrayList<>(a); q.add(size); q.add((p - 1) * size);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select * from slx_report " + w + " order by create_time desc, id desc limit ? offset ?", q.toArray())) {
            rows.add(reportSummary(r));
        }
        return new TableDataInfo<>(rows, total == null ? 0 : total);
    }

    private Map<String, Object> reportSummary(Map<String, Object> r) {
        Map<String, Object> it = new LinkedHashMap<>();
        it.put("reportId", String.valueOf(r.get("id")));
        it.put("targetType", str(r.get("target_type")));
        it.put("targetId", String.valueOf(r.get("target_id")));
        it.put("targetSummary", targetSummary(str(r.get("target_type")), r.get("target_id")));
        it.put("reporter", brief(r.get("reporter_id")));
        it.put("reasonCode", str(r.get("reason_code")));
        it.put("description", str(r.get("description")));
        it.put("status", str(r.get("status")));
        it.put("createdAt", isoRow(r.get("create_time")));
        it.put("handlerId", r.get("handler_id") == null ? null : String.valueOf(r.get("handler_id")));
        it.put("handlerName", operatorName(r.get("handler_id")));
        it.put("handledAt", isoRow(r.get("handled_at")));
        return it;
    }

    public Map<String, Object> reportGet(String idRaw) {
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_report where tenant_id=? and id=?", currentTenant(), parseId(idRaw, "id"));
        if (rows.isEmpty()) throw new ServiceException("举报单不存在", 40401);
        Map<String, Object> r = rows.get(0);
        Map<String, Object> out = reportSummary(r);
        out.put("evidenceFiles", parseList(r.get("evidence_files")));
        out.put("handleRemark", str(r.get("handle_remark")));
        Map<String, Object> td = new LinkedHashMap<>();
        td.put("targetType", str(r.get("target_type")));
        td.put("targetId", String.valueOf(r.get("target_id")));
        td.put("summary", targetSummary(str(r.get("target_type")), r.get("target_id")));
        out.put("targetDetail", td);
        return out;
    }

    private String targetSummary(String type, Object id) {
        if (type == null || id == null) return null;
        try {
            if ("post".equals(type)) {
                List<Map<String, Object>> x = jdbc.queryForList("select title from slx_post where id=?", id);
                return x.isEmpty() ? null : str(x.get(0).get("title"));
            }
            if ("comment".equals(type) || "discussion".equals(type)) {
                String table = "comment".equals(type) ? "slx_comment" : "slx_discussion";
                List<Map<String, Object>> x = jdbc.queryForList("select title, content from " + table + " where id=?", id);
                if (x.isEmpty()) return null;
                return x.get(0).get("title") != null ? str(x.get(0).get("title")) : str(x.get(0).get("content"));
            }
            if ("user".equals(type)) {
                List<Map<String, Object>> x = jdbc.queryForList("select nickname from slx_app_user where id=?", id);
                return x.isEmpty() ? null : str(x.get(0).get("nickname"));
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> reportHandle(String idRaw, Map<String, Object> body) {
        String t = currentTenant();
        long id = parseId(idRaw, "id");
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_report where tenant_id=? and id=?", t, id);
        if (rows.isEmpty()) throw new ServiceException("举报单不存在", 40401);
        Map<String, Object> r = rows.get(0);
        if (!"pending".equals(str(r.get("status")))) throw new ServiceException("举报单已处理", 40901);
        if (body == null) throw new ServiceException("请求体不能为空", 40001);
        String decision = notBlank(str(body.get("decision"))) ? str(body.get("decision")).trim() : "";
        if (!List.of("valid", "invalid").contains(decision)) throw new ServiceException("decision 仅支持 valid/invalid", 40001);
        String remark = str(body.get("handleRemark"));
        if (remark != null && remark.length() > 255) throw new ServiceException("handleRemark 不超过 255 字", 40001);
        LocalDateTime now = now();
        long handler = LoginHelper.getUserId();
        jdbc.update("update slx_report set status=?, handler_id=?, handle_remark=?, handled_at=?, update_time=? where tenant_id=? and id=?", decision, handler, remark, now, now, t, id);
        Map<String, Object> linked = null;
        if ("valid".equals(decision)) {
            String targetType = str(r.get("target_type"));
            Object targetId = r.get("target_id");
            boolean linkTakedown = Boolean.TRUE.equals(body.get("linkTakedown"));
            String targetStatus = null;
            String penaltyType = str(body.get("penaltyType"));
            Integer penaltyDays = body.get("penaltyDays") == null ? null : intVal(body.get("penaltyDays"));
            boolean penaltyPermanent = Boolean.TRUE.equals(body.get("penaltyPermanent"));
            if (linkTakedown && List.of("post", "comment", "discussion").contains(targetType)) {
                Map<String, Object> mb = new HashMap<>();
                mb.put("action", "take_down");
                mb.put("reasonCode", "report_valid");
                mb.put("remark", "举报成立联动下架");
                Map<String, Object> res = moderate(targetType, parseId(String.valueOf(targetId), "targetId"), mb, "id");
                targetStatus = str(res.get("status"));
            }
            if (penaltyType != null && List.of("warning", "mute", "ban").contains(penaltyType)) {
                Long uid = null;
                if ("user".equals(targetType)) uid = parseId(String.valueOf(targetId), "targetId");
                else if (List.of("post", "comment", "discussion").contains(targetType)) {
                    String table = "post".equals(targetType) ? "slx_post" : ("comment".equals(targetType) ? "slx_comment" : "slx_discussion");
                    List<Map<String, Object>> x = jdbc.queryForList("select author_id from " + table + " where id=?", targetId);
                    if (!x.isEmpty() && x.get(0).get("author_id") != null) uid = ((Number) x.get(0).get("author_id")).longValue();
                }
                if (uid != null) {
                    if ("mute".equals(penaltyType)) {
                        int days = penaltyDays == null ? 1 : penaltyDays;
                        if (!List.of(1, 7, 30).contains(days)) throw new ServiceException("penaltyDays 仅支持 1/7/30", 40001);
                        jdbc.update("update slx_app_user set status='muted', muted_until=?, update_time=? where tenant_id=? and id=?", now.plusDays(days), now, t, uid);
                    } else if ("ban".equals(penaltyType)) {
                        LocalDateTime until = penaltyPermanent ? null : now.plusDays(penaltyDays == null ? 1 : penaltyDays);
                        jdbc.update("update slx_app_user set status='banned', banned_until=?, update_time=? where tenant_id=? and id=?", until, now, t, uid);
                    }
                }
            }
            linked = new LinkedHashMap<>();
            linked.put("targetType", targetType);
            linked.put("targetId", String.valueOf(targetId));
            linked.put("targetStatus", targetStatus);
            linked.put("penaltyType", penaltyType);
            linked.put("penaltyDays", penaltyDays);
            linked.put("penaltyPermanent", penaltyPermanent);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("reportId", String.valueOf(id));
        out.put("status", decision);
        out.put("handledAt", iso(now));
        out.put("handlerId", String.valueOf(handler));
        out.put("linkedResult", linked);
        return out;
    }

    // ============================================================ 申诉
    public TableDataInfo<Map<String, Object>> appealList(String status, String contentType, String appellantId, String dateFrom, String dateTo,
                                                          String keyword, Integer page, Integer pageSize) {
        String t = currentTenant();
        StringBuilder w = new StringBuilder(" where a.tenant_id=? ");
        List<Object> a = new ArrayList<>(List.of(t));
        if (notBlank(status)) { w.append(" and a.status=? "); a.add(status.trim()); }
        if (notBlank(contentType)) { w.append(" and a.content_type=? "); a.add(contentType.trim()); }
        if (notBlank(appellantId)) { w.append(" and a.appellant_id=? "); a.add(parseId(appellantId, "appellantId")); }
        LocalDateTime df = parseDateTime(dateFrom, "dateFrom"), dt = parseDateTime(dateTo, "dateTo");
        if (df != null) { w.append(" and a.create_time>=? "); a.add(df); }
        if (dt != null) { w.append(" and a.create_time<=? "); a.add(dt); }
        if (notBlank(keyword)) { w.append(" and a.reason like ? "); a.add("%" + keyword.trim() + "%"); }
        int p = pageNum(page), size = pageSize(pageSize);
        Long total = jdbc.queryForObject("select count(*) from slx_appeal a " + w, Long.class, a.toArray());
        List<Object> q = new ArrayList<>(a); q.add(size); q.add((p - 1) * size);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select a.* from slx_appeal a " + w + " order by a.create_time desc, a.id desc limit ? offset ?", q.toArray())) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("appealId", String.valueOf(r.get("id")));
            it.put("contentType", str(r.get("content_type")));
            it.put("contentId", String.valueOf(r.get("content_id")));
            it.put("contentSummary", targetSummary(str(r.get("content_type")), r.get("content_id")));
            it.put("appellant", brief(r.get("appellant_id")));
            it.put("reason", str(r.get("reason")));
            it.put("takedownReason", null);
            it.put("status", str(r.get("status")));
            it.put("reviewerId", r.get("reviewer_id") == null ? null : String.valueOf(r.get("reviewer_id")));
            it.put("reviewerName", operatorName(r.get("reviewer_id")));
            it.put("reviewRemark", str(r.get("review_remark")));
            it.put("reviewedAt", isoRow(r.get("reviewed_at")));
            it.put("createdAt", isoRow(r.get("create_time")));
            rows.add(it);
        }
        return new TableDataInfo<>(rows, total == null ? 0 : total);
    }

    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> appealReview(String idRaw, Map<String, Object> body) {
        String t = currentTenant();
        long id = parseId(idRaw, "id");
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_appeal where tenant_id=? and id=?", t, id);
        if (rows.isEmpty()) throw new ServiceException("申诉单不存在", 40401);
        Map<String, Object> r = rows.get(0);
        if (!"pending".equals(str(r.get("status")))) throw new ServiceException("申诉单已复核", 40901);
        if (body == null) throw new ServiceException("请求体不能为空", 40001);
        String decision = notBlank(str(body.get("decision"))) ? str(body.get("decision")).trim() : "";
        if (!List.of("approve", "reject").contains(decision)) throw new ServiceException("decision 仅支持 approve/reject", 40001);
        String remark = str(body.get("reviewRemark"));
        if (remark != null && remark.length() > 255) throw new ServiceException("reviewRemark 不超过 255 字", 40001);
        String newStatus = "approve".equals(decision) ? "approved" : "rejected";
        long reviewer = LoginHelper.getUserId();
        LocalDateTime now = now();
        jdbc.update("update slx_appeal set status=?, reviewer_id=?, review_remark=?, reviewed_at=?, update_time=? where tenant_id=? and id=?", newStatus, reviewer, remark, now, now, t, id);
        String contentType = str(r.get("content_type"));
        long contentId = ((Number) r.get("content_id")).longValue();
        String contentStatus = null;
        if ("approve".equals(decision)) {
            if ("post".equals(contentType) || "comment".equals(contentType) || "discussion".equals(contentType)) {
                Map<String, Object> mb = new HashMap<>();
                mb.put("action", "restore");
                mb.put("remark", "申诉复核通过恢复");
                moderate(contentType, contentId, mb, "id");
            }
            contentStatus = "restored";
        } else {
            contentStatus = "taken_down";
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("appealId", String.valueOf(id));
        out.put("status", newStatus);
        out.put("reviewerId", String.valueOf(reviewer));
        out.put("reviewedAt", iso(now));
        out.put("contentStatus", contentStatus);
        return out;
    }

    // ============================================================ helpers
    private long insertReviewLog(String contentType, long contentId, String stage, String action, String reasonCode, String remark, LocalDateTime now) {
        String t = currentTenant();
        long id = IdWorker.getId();
        jdbc.update("insert into slx_post_review_log (id, tenant_id, content_type, content_id, stage, action, reason_code, remark, operator_id, create_time, update_time) values (?,?,?,?,?,?,?,?,?,?,?)",
            id, t, contentType, contentId, stage, action, reasonCode, remark, LoginHelper.getUserId(), now, now);
        return id;
    }

    private Map<String, Object> reviewLog(Map<String, Object> r) {
        Map<String, Object> it = new LinkedHashMap<>();
        it.put("logId", String.valueOf(r.get("id")));
        it.put("contentType", str(r.get("content_type")));
        it.put("contentId", String.valueOf(r.get("content_id")));
        it.put("stage", str(r.get("stage")));
        it.put("action", str(r.get("action")));
        it.put("reasonCode", str(r.get("reason_code")));
        it.put("remark", str(r.get("remark")));
        it.put("operatorId", r.get("operator_id") == null ? null : String.valueOf(r.get("operator_id")));
        it.put("operatorName", operatorName(r.get("operator_id")));
        it.put("createdAt", isoRow(r.get("create_time")));
        return it;
    }

    private String operatorName(Object opId) {
        if (opId == null) return null;
        try {
            List<Map<String, Object>> x = jdbc.queryForList("select nick_name from sys_user where user_id=?", opId);
            return x.isEmpty() ? null : str(x.get(0).get("nick_name"));
        } catch (Exception e) { return null; }
    }

    private Map<String, Object> brief(Object uid) {
        Map<String, Object> it = new LinkedHashMap<>();
        it.put("userId", uid == null ? null : String.valueOf(uid));
        it.put("nickname", null);
        it.put("avatarUrl", null);
        it.put("phoneMasked", null);
        if (uid == null) return it;
        List<Map<String, Object>> x = jdbc.queryForList("select nickname, phone_mask from slx_app_user where id=?", uid);
        if (!x.isEmpty()) {
            it.put("nickname", str(x.get(0).get("nickname")));
            it.put("phoneMasked", str(x.get(0).get("phone_mask")));
        }
        return it;
    }

    @SuppressWarnings("unchecked")
    private List<Object> parseList(Object v) {
        if (v == null) return new ArrayList<>();
        if (v instanceof List<?> l) return new ArrayList<>(l);
        try {
            Object r = JSON.readValue(String.valueOf(v), List.class);
            return r instanceof List<?> l ? new ArrayList<>(l) : new ArrayList<>();
        } catch (Exception e) { return new ArrayList<>(); }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseObj(Object v) {
        if (v == null) return null;
        if (v instanceof Map<?, ?> m) return new LinkedHashMap<>((Map<String, Object>) m);
        try {
            Object r = JSON.readValue(String.valueOf(v), Map.class);
            return r instanceof Map<?, ?> m ? new LinkedHashMap<>((Map<String, Object>) m) : null;
        } catch (Exception e) { return null; }
    }

    private static boolean notBlank(String s) { return s != null && !s.isBlank(); }
    private static String str(Object v) { return v == null ? null : String.valueOf(v); }
    private static Integer intVal(Object v) {
        if (v == null) return 0;
        if (v instanceof Number n) return n.intValue();
        try { return Integer.valueOf(String.valueOf(v)); } catch (Exception e) { return 0; }
    }
    private static boolean boolVal(Object v) {
        if (v == null) return false;
        if (v instanceof Boolean b) return b;
        return "1".equals(String.valueOf(v)) || "true".equalsIgnoreCase(String.valueOf(v));
    }
    private static boolean bool(String v) { return "true".equalsIgnoreCase(v) || "1".equals(v); }
}
