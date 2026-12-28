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
 * 闪留学管理端-科研讲座运营（API-001-FIELDS-004 §2.8 / §3.25–3.30：
 * API-LECTURE-LIST / CREATE / GET / UPDATE / PUBLISH / OFFLINE）。
 *
 * <p>状态：新建 draft；发布写 content_version 并置 published（published_at 为空时写当前时间）；下线置 offline 且 is_current=0。</p>
 */
@Service
@RequiredArgsConstructor
public class ShlxLectureService {

    private static final String BIZ_TYPE = "lecture";
    private static final Set<String> STATUSES = Set.of("draft", "published", "offline");

    private final JdbcTemplate jdbc;

    /** API-LECTURE-LIST 科研讲座列表。 */
    public TableDataInfo<Map<String, Object>> list(String keyword, String universityId, String teacherId, String status,
                                                    String publishedFrom, String publishedTo,
                                                    String sortBy, String sortOrder, Integer page, Integer pageSize) {
        String tenant = currentTenant();
        int pageNum = pageNum(page);
        int size = pageSize(pageSize);
        StringBuilder where = new StringBuilder(" where tenant_id = ? ");
        List<Object> args = new ArrayList<>();
        args.add(tenant);
        if (keyword != null && !keyword.isBlank()) {
            where.append(" and title like ? ");
            args.add(like(keyword));
        }
        if (universityId != null && !universityId.isBlank()) {
            where.append(" and json_contains(university_ids, ?) ");
            args.add(String.valueOf(parseId(universityId, "universityId")));
        }
        if (teacherId != null && !teacherId.isBlank()) {
            where.append(" and json_contains(teacher_ids, ?) ");
            args.add(String.valueOf(parseId(teacherId, "teacherId")));
        }
        if (status != null && !status.isBlank()) {
            String s = status.trim().toLowerCase(Locale.ROOT);
            if (!STATUSES.contains(s)) {
                throw new ServiceException("status 必须为 draft/published/offline", 40001);
            }
            where.append(" and status = ? ");
            args.add(s);
        }
        if (publishedFrom != null && !publishedFrom.isBlank()) {
            where.append(" and published_at >= ? ");
            args.add(parseDateTime(publishedFrom, "publishedFrom"));
        }
        if (publishedTo != null && !publishedTo.isBlank()) {
            where.append(" and published_at <= ? ");
            args.add(parseDateTime(publishedTo, "publishedTo"));
        }
        String col;
        String defOrder;
        String sb = sortBy == null || sortBy.isBlank() ? "sort" : sortBy.trim();
        switch (sb) {
            case "sort" -> { col = "sort"; defOrder = "asc"; }
            case "publishedAt" -> { col = "published_at"; defOrder = "desc"; }
            case "playCount" -> { col = "play_count"; defOrder = "desc"; }
            case "createdAt" -> { col = "create_time"; defOrder = "desc"; }
            case "updatedAt" -> { col = "update_time"; defOrder = "desc"; }
            default -> throw new ServiceException("sortBy 仅支持 sort/publishedAt/playCount/createdAt/updatedAt", 40001);
        }
        String ord = order(sortOrder, defOrder);
        Integer total = jdbc.queryForObject("select count(*) from slx_lecture " + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size);
        qargs.add((pageNum - 1) * size);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_lecture " + where + " order by " + col + " " + ord + ", id desc limit ? offset ?", qargs.toArray());
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(view(row));
        }
        return new TableDataInfo<>(items, total == null ? 0 : total);
    }

    /** API-LECTURE-CREATE 新建科研讲座（status=draft）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> create(Map<String, Object> body) {
        String tenant = currentTenant();
        Map<String, Object> v = validateSave(body);
        long id = IdWorker.getId();
        LocalDateTime now = now();
        long uid = LoginHelper.getUserId();
        jdbc.update("""
                insert into slx_lecture (id, tenant_id, title, cover_file_id, duration_seconds, play_count, published_at,
                    intro_rich, video_file_id, university_ids, teacher_ids, status, sort, create_by, create_time, update_by, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'draft', ?, ?, ?, ?, ?)
                """, id, tenant, v.get("title"), v.get("coverFileId"), v.get("durationSeconds"), v.get("playCount"),
            v.get("publishedAt"), v.get("introRich"), v.get("videoFileId"), v.get("universityIds"), v.get("teacherIds"),
            v.get("sort"), uid, now, uid, now);
        return writeResult(id, "draft", now);
    }

    /** API-LECTURE-GET 科研讲座详情。 */
    public Map<String, Object> get(String idRaw) {
        return view(findRow(currentTenant(), parseId(idRaw, "讲座 id")));
    }

    /** API-LECTURE-UPDATE 编辑科研讲座（保留原状态）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> update(String idRaw, Map<String, Object> body) {
        String tenant = currentTenant();
        long id = parseId(idRaw, "讲座 id");
        Map<String, Object> row = findRow(tenant, id);
        Map<String, Object> v = validateSave(body);
        LocalDateTime now = now();
        jdbc.update("""
                update slx_lecture set title = ?, cover_file_id = ?, duration_seconds = ?, play_count = ?, published_at = ?,
                    intro_rich = ?, video_file_id = ?, university_ids = ?, teacher_ids = ?, sort = ?, update_by = ?, update_time = ?
                where tenant_id = ? and id = ?
                """, v.get("title"), v.get("coverFileId"), v.get("durationSeconds"), v.get("playCount"), v.get("publishedAt"),
            v.get("introRich"), v.get("videoFileId"), v.get("universityIds"), v.get("teacherIds"), v.get("sort"),
            LoginHelper.getUserId(), now, tenant, id);
        return writeResult(id, String.valueOf(row.get("status")).toLowerCase(Locale.ROOT), now);
    }

    /** API-LECTURE-PUBLISH 发布科研讲座（校验必填项，写 content_version）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> publish(String idRaw, Map<String, Object> body) {
        String tenant = currentTenant();
        long id = parseId(idRaw, "讲座 id");
        Map<String, Object> row = findRow(tenant, id);
        checkExpectedUpdatedAt(body.get("expectedUpdatedAt"), toLdt(row.get("update_time")));
        String remark = optStr(body, "remark", "remark", 255);
        String title = row.get("title") == null ? "" : String.valueOf(row.get("title")).trim();
        if (title.isEmpty()) {
            throw new ServiceException("发布校验失败：标题不能为空", 40002);
        }
        if (title.length() > 200) {
            throw new ServiceException("发布校验失败：标题不能超过 200 个字符", 40002);
        }
        Integer duration = intVal(row.get("duration_seconds"));
        if (duration == null || duration < 0) {
            throw new ServiceException("发布校验失败：时长（秒）必填且不能为负数", 40002);
        }
        LocalDateTime now = now();
        LocalDateTime publishedAt = toLdt(row.get("published_at"));
        jdbc.update("update slx_lecture set status = 'published', published_at = ?, update_by = ?, update_time = ? where tenant_id = ? and id = ?",
            publishedAt == null ? now : publishedAt, LoginHelper.getUserId(), now, tenant, id);
        Map<String, Object> snapshot = view(findRow(tenant, id));
        long[] ver = publishVersion(jdbc, tenant, BIZ_TYPE, id, snapshot, remark);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", String.valueOf(id));
        out.put("status", "published");
        out.put("versionId", String.valueOf(ver[0]));
        out.put("versionNo", (int) ver[1]);
        out.put("updatedAt", iso(now));
        return out;
    }

    /** API-LECTURE-OFFLINE 下线科研讲座（is_current=0，status=offline）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> offline(String idRaw, Map<String, Object> body) {
        String tenant = currentTenant();
        long id = parseId(idRaw, "讲座 id");
        Map<String, Object> row = findRow(tenant, id);
        checkExpectedUpdatedAt(body.get("expectedUpdatedAt"), toLdt(row.get("update_time")));
        optStr(body, "remark", "remark", 255);
        String status = String.valueOf(row.get("status")).toLowerCase(Locale.ROOT);
        if (!"published".equals(status)) {
            throw new ServiceException("仅已发布的科研讲座可下线", 40901);
        }
        LocalDateTime now = now();
        offlineVersion(jdbc, tenant, BIZ_TYPE, id);
        jdbc.update("update slx_lecture set status = 'offline', update_by = ?, update_time = ? where tenant_id = ? and id = ?",
            LoginHelper.getUserId(), now, tenant, id);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", String.valueOf(id));
        out.put("status", "offline");
        out.put("updatedAt", iso(now));
        return out;
    }

    // ---------------------------------------------------------------- 内部

    private Map<String, Object> validateSave(Map<String, Object> body) {
        Map<String, Object> v = new LinkedHashMap<>();
        v.put("title", reqStr(body, "title", "标题", 200));
        v.put("coverFileId", parseNullableId(body.get("coverFileId"), "coverFileId"));
        Integer duration = reqInt(body, "durationSeconds", "时长（秒）");
        if (duration < 0) {
            throw new ServiceException("时长（秒）不能为负数", 40001);
        }
        v.put("durationSeconds", duration);
        Integer playCount = optInt(body, "playCount", "播放量", 0);
        if (playCount == null) {
            playCount = 0;
        }
        if (playCount < 0) {
            throw new ServiceException("播放量不能为负数", 40001);
        }
        v.put("playCount", playCount);
        Object pa = body.get("publishedAt");
        v.put("publishedAt", pa == null || String.valueOf(pa).isBlank() ? null : parseDateTime(String.valueOf(pa), "发布日期"));
        v.put("introRich", optStr(body, "introRich", "简介", 60000));
        v.put("videoFileId", parseNullableId(body.get("videoFileId"), "videoFileId"));
        v.put("universityIds", idJsonArray(optStrList(body, "universityIds", "相关院校 ID"), "universityId"));
        v.put("teacherIds", idJsonArray(optStrList(body, "teacherIds", "相关老师 ID"), "teacherId"));
        Integer sort = optInt(body, "sort", "sort", 0);
        v.put("sort", sort == null ? 0 : sort);
        return v;
    }

    private Map<String, Object> findRow(String tenant, long id) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_lecture where tenant_id = ? and id = ?", tenant, id);
        if (rows.isEmpty()) {
            throw new ServiceException("科研讲座不存在", 40401);
        }
        return rows.get(0);
    }

    private Map<String, Object> view(Map<String, Object> row) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", strVal(row.get("id")));
        m.put("title", row.get("title"));
        m.put("coverFileId", row.get("cover_file_id") == null ? null : strVal(row.get("cover_file_id")));
        m.put("durationSeconds", intVal(row.get("duration_seconds")) == null ? 0 : intVal(row.get("duration_seconds")));
        m.put("playCount", intVal(row.get("play_count")) == null ? 0 : intVal(row.get("play_count")));
        m.put("publishedAt", isoRow(row.get("published_at")));
        m.put("introRich", row.get("intro_rich"));
        m.put("videoFileId", row.get("video_file_id") == null ? null : strVal(row.get("video_file_id")));
        m.put("universityIds", jsonStrList(row.get("university_ids")));
        m.put("teacherIds", jsonStrList(row.get("teacher_ids")));
        m.put("status", row.get("status") == null ? null : String.valueOf(row.get("status")).toLowerCase(Locale.ROOT));
        m.put("sort", intVal(row.get("sort")) == null ? 0 : intVal(row.get("sort")));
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