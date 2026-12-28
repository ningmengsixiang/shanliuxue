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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static org.dromara.system.service.ShlxContentSupport.*;

/**
 * 闪留学管理端-话题运营（API-001-FIELDS-004 §2.9 / §3.31–3.35：
 * API-TOPIC-LIST / CREATE / GET / UPDATE / RECOMMEND）。
 *
 * <p>新建 draft，name 唯一（重名 40903）；recommend 动作承接「推荐 / 置顶（sort 极值语义）/ 停用启用」。</p>
 */
@Service
@RequiredArgsConstructor
public class ShlxTopicService {

    private static final Set<String> STATUSES = Set.of("draft", "published", "offline");
    private static final Set<String> ACTIONS = Set.of("recommend", "unrecommend", "top", "untop", "disable", "enable");

    private final JdbcTemplate jdbc;

    /** API-TOPIC-LIST 话题列表。 */
    public TableDataInfo<Map<String, Object>> list(String keyword, String status, Boolean isOfficial, Boolean isRecommended,
                                                    String sortBy, String sortOrder, Integer page, Integer pageSize) {
        String tenant = currentTenant();
        int pageNum = pageNum(page);
        int size = pageSize(pageSize);
        StringBuilder where = new StringBuilder(" where tenant_id = ? ");
        List<Object> args = new ArrayList<>();
        args.add(tenant);
        if (keyword != null && !keyword.isBlank()) {
            where.append(" and name like ? ");
            args.add(like(keyword));
        }
        if (status != null && !status.isBlank()) {
            String s = status.trim().toLowerCase(Locale.ROOT);
            if (!STATUSES.contains(s)) {
                throw new ServiceException("status 必须为 draft/published/offline", 40001);
            }
            where.append(" and status = ? ");
            args.add(s);
        }
        if (isOfficial != null) {
            where.append(" and is_official = ? ");
            args.add(isOfficial ? 1 : 0);
        }
        if (isRecommended != null) {
            where.append(" and is_recommended = ? ");
            args.add(isRecommended ? 1 : 0);
        }
        String col;
        String defOrder;
        String sb = sortBy == null || sortBy.isBlank() ? "sort" : sortBy.trim();
        switch (sb) {
            case "sort" -> { col = "sort"; defOrder = "asc"; }
            case "createdAt" -> { col = "create_time"; defOrder = "desc"; }
            case "updatedAt" -> { col = "update_time"; defOrder = "desc"; }
            case "browseCount" -> { col = "browse_count"; defOrder = "desc"; }
            case "postCount" -> { col = "post_count"; defOrder = "desc"; }
            default -> throw new ServiceException("sortBy 仅支持 sort/createdAt/updatedAt/browseCount/postCount", 40001);
        }
        String ord = order(sortOrder, defOrder);
        Integer total = jdbc.queryForObject("select count(*) from slx_topic " + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size);
        qargs.add((pageNum - 1) * size);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_topic " + where + " order by " + col + " " + ord + ", id desc limit ? offset ?", qargs.toArray());
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(view(row));
        }
        return new TableDataInfo<>(items, total == null ? 0 : total);
    }

    /** API-TOPIC-CREATE 新建话题（status=draft，name 唯一）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> create(Map<String, Object> body) {
        String tenant = currentTenant();
        Map<String, Object> v = validateSave(body);
        checkNameUnique(tenant, (String) v.get("name"), null);
        long id = IdWorker.getId();
        LocalDateTime now = now();
        long uid = LoginHelper.getUserId();
        jdbc.update("""
                insert into slx_topic (id, tenant_id, name, description, cover_file_id, browse_count, post_count,
                    is_official, is_recommended, sort, status, create_by, create_time, update_by, update_time)
                values (?, ?, ?, ?, ?, 0, 0, ?, ?, ?, 'draft', ?, ?, ?, ?)
                """, id, tenant, v.get("name"), v.get("description"), v.get("coverFileId"),
            Boolean.TRUE.equals(v.get("isOfficial")) ? 1 : 0, Boolean.TRUE.equals(v.get("isRecommended")) ? 1 : 0,
            v.get("sort"), uid, now, uid, now);
        return writeResult(id, "draft", now);
    }

    /** API-TOPIC-GET 话题详情。 */
    public Map<String, Object> get(String idRaw) {
        return view(findRow(currentTenant(), parseId(idRaw, "话题 id")));
    }

    /** API-TOPIC-UPDATE 编辑话题（name 唯一，保留原状态）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> update(String idRaw, Map<String, Object> body) {
        String tenant = currentTenant();
        long id = parseId(idRaw, "话题 id");
        Map<String, Object> row = findRow(tenant, id);
        Map<String, Object> v = validateSave(body);
        checkNameUnique(tenant, (String) v.get("name"), id);
        LocalDateTime now = now();
        jdbc.update("""
                update slx_topic set name = ?, description = ?, cover_file_id = ?, is_official = ?, is_recommended = ?, sort = ?,
                    update_by = ?, update_time = ?
                where tenant_id = ? and id = ?
                """, v.get("name"), v.get("description"), v.get("coverFileId"),
            Boolean.TRUE.equals(v.get("isOfficial")) ? 1 : 0, Boolean.TRUE.equals(v.get("isRecommended")) ? 1 : 0,
            v.get("sort"), LoginHelper.getUserId(), now, tenant, id);
        return writeResult(id, String.valueOf(row.get("status")).toLowerCase(Locale.ROOT), now);
    }

    /** API-TOPIC-RECOMMEND 话题推荐 / 置顶（sort 极值）/ 停用启用。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> recommend(String idRaw, Map<String, Object> body) {
        String tenant = currentTenant();
        long id = parseId(idRaw, "话题 id");
        Map<String, Object> row = findRow(tenant, id);
        String action = body.get("action") == null ? null : String.valueOf(body.get("action")).trim().toLowerCase(Locale.ROOT);
        if (action == null || !ACTIONS.contains(action)) {
            throw new ServiceException("action 必须为 recommend/unrecommend/top/untop/disable/enable", 40001);
        }
        checkExpectedUpdatedAt(body.get("expectedUpdatedAt"), toLdt(row.get("update_time")));
        optStr(body, "remark", "remark", 255);
        Integer sort = optInt(body, "sort", "sort", null);
        LocalDateTime now = now();
        long uid = LoginHelper.getUserId();
        switch (action) {
            case "recommend" -> jdbc.update("update slx_topic set is_recommended = 1, sort = coalesce(?, sort), update_by = ?, update_time = ? where tenant_id = ? and id = ?",
                sort, uid, now, tenant, id);
            case "unrecommend" -> jdbc.update("update slx_topic set is_recommended = 0, update_by = ?, update_time = ? where tenant_id = ? and id = ?",
                uid, now, tenant, id);
            case "top" -> {
                Integer min = jdbc.queryForObject("select min(sort) from slx_topic where tenant_id = ? and id <> ?", Integer.class, tenant, id);
                int newSort = (min == null ? 0 : min) - 1;
                jdbc.update("update slx_topic set sort = ?, update_by = ?, update_time = ? where tenant_id = ? and id = ?",
                    newSort, uid, now, tenant, id);
            }
            case "untop" -> {
                Integer max = jdbc.queryForObject("select max(sort) from slx_topic where tenant_id = ? and id <> ?", Integer.class, tenant, id);
                int newSort = (max == null ? 0 : max) + 1;
                jdbc.update("update slx_topic set sort = ?, update_by = ?, update_time = ? where tenant_id = ? and id = ?",
                    newSort, uid, now, tenant, id);
            }
            case "disable" -> jdbc.update("update slx_topic set status = 'offline', update_by = ?, update_time = ? where tenant_id = ? and id = ?",
                uid, now, tenant, id);
            default -> jdbc.update("update slx_topic set status = 'published', update_by = ?, update_time = ? where tenant_id = ? and id = ?",
                uid, now, tenant, id);
        }
        return view(findRow(tenant, id));
    }

    // ---------------------------------------------------------------- 内部

    private Map<String, Object> validateSave(Map<String, Object> body) {
        Map<String, Object> v = new LinkedHashMap<>();
        v.put("name", reqStr(body, "name", "话题名", 100));
        v.put("description", optStr(body, "description", "话题简介", 500));
        v.put("coverFileId", parseNullableId(body.get("coverFileId"), "coverFileId"));
        v.put("isOfficial", optBool(body, "isOfficial", "是否官方话题", Boolean.FALSE));
        v.put("isRecommended", optBool(body, "isRecommended", "是否推荐", Boolean.FALSE));
        Integer sort = optInt(body, "sort", "sort", 0);
        v.put("sort", sort == null ? 0 : sort);
        return v;
    }

    private void checkNameUnique(String tenant, String name, Long selfId) {
        List<Map<String, Object>> rows = selfId == null
            ? jdbc.queryForList("select id from slx_topic where tenant_id = ? and name = ?", tenant, name)
            : jdbc.queryForList("select id from slx_topic where tenant_id = ? and name = ? and id <> ?", tenant, name, selfId);
        if (!rows.isEmpty()) {
            throw new ServiceException("话题名已存在", 40903);
        }
    }

    private Map<String, Object> findRow(String tenant, long id) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_topic where tenant_id = ? and id = ?", tenant, id);
        if (rows.isEmpty()) {
            throw new ServiceException("话题不存在", 40401);
        }
        return rows.get(0);
    }

    private Map<String, Object> view(Map<String, Object> row) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", strVal(row.get("id")));
        m.put("name", row.get("name"));
        m.put("description", row.get("description"));
        m.put("coverFileId", row.get("cover_file_id") == null ? null : strVal(row.get("cover_file_id")));
        m.put("browseCount", intVal(row.get("browse_count")) == null ? 0 : intVal(row.get("browse_count")));
        m.put("postCount", intVal(row.get("post_count")) == null ? 0 : intVal(row.get("post_count")));
        m.put("isOfficial", intVal(row.get("is_official")) != null && intVal(row.get("is_official")) != 0);
        m.put("isRecommended", intVal(row.get("is_recommended")) != null && intVal(row.get("is_recommended")) != 0);
        m.put("sort", intVal(row.get("sort")) == null ? 0 : intVal(row.get("sort")));
        m.put("status", row.get("status") == null ? null : String.valueOf(row.get("status")).toLowerCase(Locale.ROOT));
        m.put("createdAt", isoRow(row.get("create_time")));
        m.put("updatedAt", isoRow(row.get("update_time")));
        return m;
    }

    private Map<String, Object> writeResult(long id, String status, LocalDateTime updatedAt) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", String.valueOf(id));
        out.put("status", status);
        out.put("updatedAt", iso(updatedAt));
        return out;
    }
}