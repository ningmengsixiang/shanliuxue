package org.dromara.system.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static org.dromara.system.service.ShlxContentSupport.*;

/**
 * 闪留学管理端-搜索热词配置（API-001-FIELDS-004 §2.10 / §3.36–3.37：
 * API-HOT-SEARCH-GET / API-HOT-SEARCH-UPDATE）。
 *
 * <p>PUT 为全量覆盖：items 中带 id 的更新、无 id 的新增、未出现的旧行删除。
 * 管理端 status 用 enabled / disabled（enabled ↔ 库内 published，disabled ↔ 库内 offline），
 * 与 App `/app/search/hot`（status=published + 生效时间窗）读取口径一致。</p>
 */
@Service
@RequiredArgsConstructor
public class ShlxHotSearchService {

    private static final Set<String> SCENES = Set.of("global", "community", "mall");

    private final JdbcTemplate jdbc;

    /** API-HOT-SEARCH-GET 查询搜索热词配置（scene 可选）。 */
    public Map<String, Object> get(String scene) {
        String tenant = currentTenant();
        String sc = null;
        if (scene != null && !scene.isBlank()) {
            sc = scene.trim().toLowerCase(Locale.ROOT);
            if (!SCENES.contains(sc)) {
                throw new ServiceException("scene 必须为 global/community/mall", 40001);
            }
        }
        return config(tenant, sc);
    }

    /** API-HOT-SEARCH-UPDATE 全量覆盖保存搜索热词配置。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> update(Map<String, Object> body) {
        String tenant = currentTenant();
        Object rawItems = body.get("items");
        if (!(rawItems instanceof List<?> list)) {
            throw new ServiceException("items 必须为数组", 40001);
        }
        checkExpectedUpdatedAt(body.get("expectedUpdatedAt"), maxUpdatedAt(tenant));
        Map<Long, Map<String, Object>> existing = new HashMap<>();
        for (Map<String, Object> row : jdbc.queryForList("select * from slx_hot_search where tenant_id = ?", tenant)) {
            existing.put(longVal(row.get("id")), row);
        }
        Set<Long> kept = new HashSet<>();
        List<Map<String, Object>> parsed = new ArrayList<>();
        for (Object o : list) {
            if (!(o instanceof Map<?, ?> m)) {
                throw new ServiceException("items 元素必须为对象", 40001);
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> item = (Map<String, Object>) m;
            Map<String, Object> v = new LinkedHashMap<>();
            Long id = null;
            Object rawId = item.get("id");
            if (rawId != null && !String.valueOf(rawId).isBlank()) {
                id = parseId(String.valueOf(rawId), "热词 id");
                if (!existing.containsKey(id)) {
                    throw new ServiceException("热词配置不存在：" + id, 40401);
                }
                if (!kept.add(id)) {
                    throw new ServiceException("items 中 id 重复：" + id, 40001);
                }
            }
            String scene = reqStr(item, "scene", "scene", 20).toLowerCase(Locale.ROOT);
            if (!SCENES.contains(scene)) {
                throw new ServiceException("scene 必须为 global/community/mall", 40001);
            }
            String keyword = reqStr(item, "keyword", "热词", 100);
            Integer sort = optInt(item, "sort", "sort", 0);
            String statusDb = "published";
            Object rawStatus = item.get("status");
            if (rawStatus != null && !String.valueOf(rawStatus).isBlank()) {
                String st = String.valueOf(rawStatus).trim().toLowerCase(Locale.ROOT);
                if ("enabled".equals(st) || "published".equals(st)) {
                    statusDb = "published";
                } else if ("disabled".equals(st) || "offline".equals(st)) {
                    statusDb = "offline";
                } else {
                    throw new ServiceException("status 必须为 enabled 或 disabled", 40001);
                }
            }
            Object sa = item.get("startAt");
            Object ea = item.get("endAt");
            LocalDateTime startAt = sa == null || String.valueOf(sa).isBlank() ? null : parseDateTime(String.valueOf(sa), "startAt");
            LocalDateTime endAt = ea == null || String.valueOf(ea).isBlank() ? null : parseDateTime(String.valueOf(ea), "endAt");
            if (startAt != null && endAt != null && startAt.isAfter(endAt)) {
                throw new ServiceException("生效开始时间不能晚于结束时间", 40001);
            }
            v.put("id", id);
            v.put("scene", scene);
            v.put("keyword", keyword);
            v.put("sort", sort == null ? 0 : sort);
            v.put("status", statusDb);
            v.put("startAt", startAt);
            v.put("endAt", endAt);
            parsed.add(v);
        }

        LocalDateTime now = now();
        long uid = LoginHelper.getUserId();
        if (kept.isEmpty()) {
            jdbc.update("delete from slx_hot_search where tenant_id = ?", tenant);
        } else {
            StringBuilder in = new StringBuilder();
            List<Object> args = new ArrayList<>();
            args.add(tenant);
            for (Long id : kept) {
                in.append(in.length() == 0 ? "?" : ",?");
                args.add(id);
            }
            jdbc.update("delete from slx_hot_search where tenant_id = ? and id not in (" + in + ")", args.toArray());
        }
        for (Map<String, Object> v : parsed) {
            Long id = (Long) v.get("id");
            if (id == null) {
                jdbc.update("""
                        insert into slx_hot_search (id, tenant_id, scene, keyword, sort, status, start_at, end_at,
                            create_by, create_time, update_by, update_time)
                        values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                        """, IdWorker.getId(), tenant, v.get("scene"), v.get("keyword"), v.get("sort"), v.get("status"),
                    v.get("startAt"), v.get("endAt"), uid, now, uid, now);
            } else {
                jdbc.update("""
                        update slx_hot_search set scene = ?, keyword = ?, sort = ?, status = ?, start_at = ?, end_at = ?,
                            update_by = ?, update_time = ?
                        where tenant_id = ? and id = ?
                        """, v.get("scene"), v.get("keyword"), v.get("sort"), v.get("status"), v.get("startAt"), v.get("endAt"),
                    uid, now, tenant, id);
            }
        }
        return config(tenant, null);
    }

    // ---------------------------------------------------------------- 内部

    private Map<String, Object> config(String tenant, String scene) {
        List<Map<String, Object>> rows = scene == null
            ? jdbc.queryForList("select * from slx_hot_search where tenant_id = ? order by scene asc, sort asc, id asc", tenant)
            : jdbc.queryForList("select * from slx_hot_search where tenant_id = ? and scene = ? order by sort asc, id asc", tenant, scene);
        List<Map<String, Object>> items = new ArrayList<>();
        LocalDateTime maxUpdated = null;
        for (Map<String, Object> row : rows) {
            items.add(view(row));
            LocalDateTime ut = toLdt(row.get("update_time"));
            if (ut != null && (maxUpdated == null || ut.isAfter(maxUpdated))) {
                maxUpdated = ut;
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("updatedAt", iso(maxUpdated));
        return out;
    }

    private LocalDateTime maxUpdatedAt(String tenant) {
        List<Map<String, Object>> rows = jdbc.queryForList("select max(update_time) as ut from slx_hot_search where tenant_id = ?", tenant);
        if (rows.isEmpty()) {
            return null;
        }
        return toLdt(rows.get(0).get("ut"));
    }

    private Map<String, Object> view(Map<String, Object> row) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", strVal(row.get("id")));
        m.put("scene", row.get("scene"));
        m.put("keyword", row.get("keyword"));
        m.put("sort", intVal(row.get("sort")) == null ? 0 : intVal(row.get("sort")));
        String st = row.get("status") == null ? "" : String.valueOf(row.get("status")).toLowerCase(Locale.ROOT);
        m.put("status", "published".equals(st) ? "enabled" : "disabled");
        m.put("startAt", isoRow(row.get("start_at")));
        m.put("endAt", isoRow(row.get("end_at")));
        m.put("createdAt", isoRow(row.get("create_time")));
        m.put("updatedAt", isoRow(row.get("update_time")));
        return m;
    }
}