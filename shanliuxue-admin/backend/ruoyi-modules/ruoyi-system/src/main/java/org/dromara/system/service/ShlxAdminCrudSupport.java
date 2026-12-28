package org.dromara.system.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.common.satoken.utils.LoginHelper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.dromara.system.service.ShlxContentSupport.*;

/** 管理端通用 CRUD 支撑：基于 information_schema 白名单列做列表/详情/创建/更新/删除与 camelCase 视图转换。 */
@Service
@RequiredArgsConstructor
public class ShlxAdminCrudSupport {

    private final JdbcTemplate jdbc;
    private final Map<String, Set<String>> columnCache = new ConcurrentHashMap<>();

    public Set<String> columns(String table) {
        return columnCache.computeIfAbsent(table, t -> {
            List<String> cols = jdbc.queryForList("select column_name from information_schema.columns where table_schema=database() and table_name=?", String.class, t);
            Set<String> s = new LinkedHashSet<>();
            for (String c : cols) s.add(c.toLowerCase(Locale.ROOT));
            if (s.isEmpty()) throw new ServiceException("数据表不存在: " + t, 500);
            return s;
        });
    }

    public TableDataInfo<Map<String, Object>> list(String table, Map<String, String> filters, List<String> keywordCols,
                                                    String dateCol, String dateFrom, String dateTo, String sortBy, String sortOrder,
                                                    Integer page, Integer pageSize, String extraWhere, List<Object> extraArgs) {
        String t = currentTenant();
        Set<String> cols = columns(table);
        StringBuilder w = new StringBuilder(" where tenant_id=? ");
        List<Object> a = new ArrayList<>();
        a.add(t);
        if (filters != null) {
            for (Map.Entry<String, String> e : filters.entrySet()) {
                if (e.getValue() == null || e.getValue().isBlank()) continue;
                String col = camelToSnake(e.getKey());
                if (!cols.contains(col)) continue;
                w.append(" and ").append(col).append("=? ");
                a.add(coerce(col, e.getValue()));
            }
        }
        if (keywordCols != null && !keywordCols.isEmpty() && filters != null && filters.get("keyword") != null && !filters.get("keyword").isBlank()) {
            String kw = filters.get("keyword").trim();
            w.append(" and (");
            for (int i = 0; i < keywordCols.size(); i++) {
                if (i > 0) w.append(" or ");
                w.append(keywordCols.get(i)).append(" like ? ");
                a.add("%" + kw + "%");
            }
            w.append(") ");
        }
        if (extraWhere != null && !extraWhere.isBlank()) {
            w.append(" and (").append(extraWhere).append(") ");
            if (extraArgs != null) a.addAll(extraArgs);
        }
        if (dateCol != null && cols.contains(dateCol)) {
            LocalDateTime df = parseDateTime(dateFrom, "dateFrom");
            LocalDateTime dt = parseDateTime(dateTo, "dateTo");
            if (df != null) { w.append(" and ").append(dateCol).append(">=? "); a.add(df); }
            if (dt != null) { w.append(" and ").append(dateCol).append("<=? "); a.add(dt); }
        }
        int p = pageNum(page), size = pageSize(pageSize);
        Long total = jdbc.queryForObject("select count(*) from " + table + w, Long.class, a.toArray());
        String order = " order by id desc ";
        if (sortBy != null && !sortBy.isBlank()) {
            String sc = camelToSnake(sortBy);
            if (cols.contains(sc)) order = " order by " + sc + ("asc".equalsIgnoreCase(sortOrder) ? " asc " : " desc ") + ", id desc ";
        } else if (cols.contains("create_time")) {
            order = " order by create_time desc, id desc ";
        } else if (cols.contains("sort")) {
            order = " order by sort asc, id desc ";
        }
        List<Object> q = new ArrayList<>(a);
        q.add(size);
        q.add((p - 1) * size);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList("select * from " + table + w + order + " limit ? offset ?", q.toArray())) {
            rows.add(camelRow(r));
        }
        return new TableDataInfo<>(rows, total == null ? 0 : total);
    }

    public Map<String, Object> get(String table, String idRaw) {
        long id = parseId(idRaw, "id");
        List<Map<String, Object>> rows = jdbc.queryForList("select * from " + table + " where tenant_id=? and id=?", currentTenant(), id);
        if (rows.isEmpty()) throw new ServiceException("记录不存在", 40401);
        return camelRow(rows.get(0));
    }

    public Map<String, Object> getRaw(String table, Object id) {
        List<Map<String, Object>> rows = jdbc.queryForList("select * from " + table + " where tenant_id=? and id=?", currentTenant(), id);
        if (rows.isEmpty()) throw new ServiceException("记录不存在", 40401);
        return rows.get(0);
    }

    public Map<String, Object> create(String table, Map<String, Object> body, Set<String> allowed, Map<String, Object> defaults) {
        if (body == null) body = new HashMap<>();
        Set<String> cols = columns(table);
        Map<String, Object> vals = new LinkedHashMap<>();
        LocalDateTime now = now();
        if (cols.contains("id")) vals.put("id", IdWorker.getId());
        if (cols.contains("tenant_id")) vals.put("tenant_id", currentTenant());
        for (String k : allowed) {
            if (!body.containsKey(k)) continue;
            String col = camelToSnake(k);
            if (!cols.contains(col)) continue;
            Object v = convert(col, body.get(k));
            if (v != null) vals.put(col, v);
        }
        if (defaults != null) {
            for (Map.Entry<String, Object> e : defaults.entrySet()) {
                if (cols.contains(e.getKey()) && !vals.containsKey(e.getKey())) vals.put(e.getKey(), convert(e.getKey(), e.getValue()));
            }
        }
        if (cols.contains("create_time") && !vals.containsKey("create_time")) vals.put("create_time", now);
        if (cols.contains("update_time") && !vals.containsKey("update_time")) vals.put("update_time", now);
        if (cols.contains("create_by") && !vals.containsKey("create_by")) vals.put("create_by", LoginHelper.getUserId());
        StringJoiner colSql = new StringJoiner(","), qSql = new StringJoiner(",");
        for (String c : vals.keySet()) { colSql.add(c); qSql.add("?"); }
        jdbc.update("insert into " + table + " (" + colSql + ") values (" + qSql + ")", vals.values().toArray());
        if (vals.containsKey("id")) return get(table, String.valueOf(vals.get("id")));
        return camelRow(jdbc.queryForMap("select * from " + table + " where tenant_id=? order by id desc limit 1", currentTenant()));
    }

    public Map<String, Object> update(String table, String idRaw, Map<String, Object> body, Set<String> allowed) {
        long id = parseId(idRaw, "id");
        if (jdbc.queryForList("select id from " + table + " where tenant_id=? and id=?", currentTenant(), id).isEmpty()) throw new ServiceException("记录不存在", 40401);
        if (body == null) body = new HashMap<>();
        Set<String> cols = columns(table);
        List<String> sets = new ArrayList<>();
        List<Object> args = new ArrayList<>();
        for (String k : allowed) {
            if (!body.containsKey(k)) continue;
            String col = camelToSnake(k);
            if (!cols.contains(col)) continue;
            sets.add(col + "=?");
            args.add(convert(col, body.get(k)));
        }
        if (cols.contains("update_time")) { sets.add("update_time=?"); args.add(now()); }
        if (sets.isEmpty()) throw new ServiceException("没有可更新字段", 40001);
        args.add(currentTenant()); args.add(id);
        jdbc.update("update " + table + " set " + String.join(",", sets) + " where tenant_id=? and id=?", args.toArray());
        return get(table, idRaw);
    }

    public Map<String, Object> delete(String table, String idRaw) {
        long id = parseId(idRaw, "id");
        int n = jdbc.update("delete from " + table + " where tenant_id=? and id=?", currentTenant(), id);
        if (n == 0) throw new ServiceException("记录不存在", 40401);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", String.valueOf(id));
        out.put("deleted", true);
        return out;
    }

    public void setFields(String table, Object id, Map<String, Object> fields) {
        Set<String> cols = columns(table);
        List<String> sets = new ArrayList<>();
        List<Object> args = new ArrayList<>();
        for (Map.Entry<String, Object> e : fields.entrySet()) {
            String col = camelToSnake(e.getKey());
            if (!cols.contains(col)) continue;
            sets.add(col + "=?");
            args.add(convert(col, e.getValue()));
        }
        if (sets.isEmpty()) return;
        args.add(currentTenant()); args.add(id);
        jdbc.update("update " + table + " set " + String.join(",", sets) + " where tenant_id=? and id=?", args.toArray());
    }

    public Map<String, Object> camelRow(Map<String, Object> r) {
        Map<String, Object> out = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : r.entrySet()) {
            String k = snakeToCamel(e.getKey());
            Object v = e.getValue();
            if (v instanceof Timestamp ts) v = iso(ts.toLocalDateTime());
            else if (v instanceof LocalDateTime l) v = iso(l);
            else if (v instanceof byte[] b) v = new String(b);
            else if (v instanceof String s && (s.startsWith("[") || s.startsWith("{"))) {
                try { v = JSON.readValue(s, Object.class); } catch (Exception ignored) {}
            }
            out.put(k, v);
        }
        return out;
    }

    public static String snakeToCamel(String s) {
        StringBuilder b = new StringBuilder();
        boolean up = false;
        for (char c : s.toCharArray()) {
            if (c == '_') { up = true; continue; }
            b.append(up ? Character.toUpperCase(c) : c);
            up = false;
        }
        return b.toString();
    }

    public static String camelToSnake(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (Character.isUpperCase(c)) { b.append('_').append(Character.toLowerCase(c)); }
            else b.append(c);
        }
        return b.toString();
    }

    private Object convert(String col, Object v) {
        if (v == null) return null;
        if (v instanceof Map || v instanceof List) {
            try { return JSON.writeValueAsString(v); } catch (Exception e) { return String.valueOf(v); }
        }
        if (v instanceof Boolean b) return b ? 1 : 0;
        return v;
    }

    private Object coerce(String col, String v) {
        if ("1".equals(v) || "true".equalsIgnoreCase(v)) return 1;
        if ("0".equals(v) || "false".equalsIgnoreCase(v)) return 0;
        return v.trim();
    }
}
