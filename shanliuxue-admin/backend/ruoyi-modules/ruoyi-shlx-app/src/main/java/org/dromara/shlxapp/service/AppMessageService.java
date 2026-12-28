package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * App 消息中心服务（API-APP-MSG-001..004）。
 *
 * <p>数据源为 slx_message_record：category 存 SYSTEM/APPOINTMENT/ORDER/INTERACTION；
 * 业务事件（预约状态变化、实名审核结果）通过 {@link #send} 写入站内信，
 * 列表/未读汇总/已读均按 user_id 隔离。</p>
 */
@Service
@RequiredArgsConstructor
public class AppMessageService {

    private static final String TENANT = "000000";
    private static final Set<String> TYPES = Set.of("SYSTEM", "APPOINTMENT", "ORDER", "INTERACTION");

    private final JdbcTemplate jdbc;

    /** API-APP-MSG-001：消息列表（type 可选，游标为偏移量，按时间倒序）。 */
    public Map<String, Object> list(long userId, String type, String cursor, Integer limit) {
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        String filterType = normalizeType(type, false);
        StringBuilder where = new StringBuilder(" tenant_id = ? and user_id = ? ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        args.add(userId);
        if (filterType != null) {
            where.append(" and category = ? ");
            args.add(filterType);
        }
        Integer total = jdbc.queryForObject("select count(*) from slx_message_record where " + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_message_record where " + where + " order by create_time desc, id desc limit ? offset ?",
            qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(itemView(row));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("hasMore", hasMore);
        out.put("nextCursor", hasMore ? String.valueOf(offset + size) : null);
        out.put("total", total);
        return out;
    }

    /** API-APP-MSG-002：未读汇总（首页红点）。 */
    public Map<String, Object> unreadSummary(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select category, count(*) as cnt from slx_message_record where tenant_id = ? and user_id = ? "
                + "and (is_read = 0 or is_read is null) group by category", TENANT, userId);
        int total = 0;
        Map<String, Object> byType = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            int cnt = AppView.intVal(row.get("cnt")) == null ? 0 : AppView.intVal(row.get("cnt"));
            total += cnt;
            String category = AppView.upper(row.get("category"));
            byType.put(category == null ? "SYSTEM" : category, cnt);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("total", total);
        out.put("byType", byType);
        out.put("hasUnread", total > 0);
        return out;
    }

    /** API-APP-MSG-003：单条标记已读（不存在或非本人消息返回 404）。 */
    public Map<String, Object> markRead(long userId, long messageId) {
        int updated = jdbc.update(
            "update slx_message_record set is_read = 1, read_at = coalesce(read_at, now(3)), update_time = now(3) "
                + "where tenant_id = ? and id = ? and user_id = ?", TENANT, messageId, userId);
        if (updated == 0) {
            throw new ServiceException("消息不存在", 404);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        return out;
    }

    /** API-APP-MSG-004：全部（或某类）标记已读。 */
    public Map<String, Object> readAll(long userId, String type) {
        String filterType = normalizeType(type, false);
        int updated;
        if (filterType == null) {
            updated = jdbc.update(
                "update slx_message_record set is_read = 1, read_at = coalesce(read_at, now(3)), update_time = now(3) "
                    + "where tenant_id = ? and user_id = ? and (is_read = 0 or is_read is null)", TENANT, userId);
        } else {
            updated = jdbc.update(
                "update slx_message_record set is_read = 1, read_at = coalesce(read_at, now(3)), update_time = now(3) "
                    + "where tenant_id = ? and user_id = ? and category = ? and (is_read = 0 or is_read is null)", TENANT, userId, filterType);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "已标记 " + updated + " 条消息为已读");
        return out;
    }

    /**
     * 写入一条站内信（业务事件调用）。
     *
     * @param userId       接收人
     * @param templateCode 模板编码（如 APPT_SUBMITTED / CERT_APPROVED）
     * @param category     SYSTEM / APPOINTMENT / ORDER / INTERACTION
     * @param title        标题
     * @param subTitle     副标题（可空）
     * @param content      正文（可空）
     * @param bizType      关联业务类型（如 APPOINTMENT / STUDENT_CERT）
     * @param bizId        关联业务 ID
     */
    public long send(long userId, String templateCode, String category, String title, String subTitle,
                     String content, String bizType, Long bizId) {
        long id = IdWorker.getId();
        String useCategory = normalizeType(category, true);
        jdbc.update("""
                insert into slx_message_record (id, tenant_id, user_id, template_code, category, title, sub_title,
                    content, biz_type, biz_id, is_read, create_time, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, now(3), now(3))
                """,
            id, TENANT, userId, templateCode, useCategory, title, subTitle, content, bizType, bizId);
        return id;
    }

    private Map<String, Object> itemView(Map<String, Object> row) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("messageId", String.valueOf(AppView.longVal(row.get("id"))));
        String category = AppView.upper(row.get("category"));
        item.put("type", category == null ? "SYSTEM" : category);
        item.put("title", AppView.str(row.get("title")));
        item.put("subtitle", AppView.str(row.get("sub_title")));
        item.put("body", AppView.str(row.get("content")));
        Integer read = AppView.intVal(row.get("is_read"));
        item.put("read", read != null && read == 1);
        item.put("createdAt", AppView.iso(row.get("create_time")));
        item.put("relatedType", AppView.str(row.get("biz_type")));
        item.put("relatedId", row.get("biz_id") == null ? null : String.valueOf(AppView.longVal(row.get("biz_id"))));
        return item;
    }

    private static String normalizeType(String type, boolean required) {
        if (type == null || type.isBlank()) {
            if (required) {
                throw new ServiceException("消息类型不能为空", 400);
            }
            return null;
        }
        String value = type.trim().toUpperCase(Locale.ROOT);
        if (!TYPES.contains(value)) {
            throw new ServiceException("消息类型不合法", 400);
        }
        return value;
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