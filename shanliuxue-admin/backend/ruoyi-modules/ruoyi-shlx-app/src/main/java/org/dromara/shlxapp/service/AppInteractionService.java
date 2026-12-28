package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * App 互动关系服务：我的收藏（API-APP-ME-007/008/009）与关注（API-APP-ME-011/014、API-APP-TEACHER-003）。
 *
 * <p>收藏落 {@code slx_app_interaction}（action_type=FAVORITE，target_type 六类 lowercase）；
 * 关注落 {@code slx_app_follow}（用户 target_type=USER，名师 target_type=teacher，与名师主页计数口径一致）。</p>
 */
@Service
@RequiredArgsConstructor
public class AppInteractionService {

    private static final String TENANT = "000000";
    private static final Set<String> KINDS = Set.of("university", "major", "case", "teacher", "post", "topic");

    private final JdbcTemplate jdbc;
    private final AppFileUrlResolver fileUrlResolver;

    // ---------------------------------------------------------------- 收藏

    /** API-APP-ME-007：我的收藏（六类，kind 可选；游标=offset 数字）。 */
    public Map<String, Object> collections(long userId, String kind, String cursor, Integer limit) {
        String k = normalizeKind(kind, true);
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        StringBuilder where = new StringBuilder(
            " tenant_id = ? and user_id = ? and action_type = 'FAVORITE' ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        args.add(userId);
        if (k != null) {
            where.append(" and target_type = ? ");
            args.add(k);
        }
        Integer total = jdbc.queryForObject(
            "select count(*) from slx_app_interaction where " + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select target_type, target_id, target_title, target_subtitle, create_time from slx_app_interaction where "
                + where + " order by create_time desc, id desc limit ? offset ?", qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("kind", AppView.str(row.get("target_type")));
            item.put("targetId", String.valueOf(AppView.longVal(row.get("target_id"))));
            item.put("title", AppView.str(row.get("target_title")));
            item.put("subtitle", row.get("target_subtitle"));
            item.put("imageUrl", null);
            item.put("savedAt", AppView.iso(row.get("create_time")));
            items.add(item);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("nextCursor", hasMore ? String.valueOf(offset + size) : null);
        out.put("hasMore", hasMore);
        out.put("total", total == null ? 0 : total);
        return out;
    }

    /** API-APP-ME-008：收藏对象（幂等：已收藏返回原 savedAt；对象不存在/未发布 404）。 */
    public Map<String, Object> collect(long userId, String kindRaw, String targetIdRaw) {
        String kind = normalizeKind(kindRaw, false);
        Long targetId = AppView.longVal(targetIdRaw);
        Snapshot snap = targetId == null ? null : resolveTarget(kind, targetId);
        if (snap == null) {
            throw new ServiceException("收藏对象不存在或已下架", 404);
        }
        List<Map<String, Object>> existing = jdbc.queryForList(
            "select create_time from slx_app_interaction where tenant_id = ? and user_id = ? and action_type = 'FAVORITE' "
                + "and target_type = ? and target_id = ?", TENANT, userId, kind, targetId);
        Map<String, Object> out = new LinkedHashMap<>();
        if (!existing.isEmpty()) {
            out.put("saved", true);
            out.put("savedAt", AppView.iso(existing.get(0).get("create_time")));
            return out;
        }
        long id = IdWorker.getId();
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        jdbc.update("insert into slx_app_interaction (id, tenant_id, user_id, action_type, target_type, target_id, target_title, "
                + "target_subtitle, target_cover_file_id, create_time, update_time, create_by, update_by) "
                + "values (?, ?, ?, 'FAVORITE', ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            id, TENANT, userId, kind, targetId, snap.title, snap.subtitle, snap.coverFileId, now, now, userId, userId);
        out.put("saved", true);
        out.put("savedAt", AppView.iso(now));
        return out;
    }

    /** API-APP-ME-009：取消收藏（幂等成功）。 */
    public Map<String, Object> uncollect(long userId, String kindRaw, String targetIdRaw) {
        String kind = normalizeKind(kindRaw, false);
        Long targetId = AppView.longVal(targetIdRaw);
        if (targetId == null) {
            throw new ServiceException("收藏对象不存在", 404);
        }
        jdbc.update("delete from slx_app_interaction where tenant_id = ? and user_id = ? and action_type = 'FAVORITE' "
            + "and target_type = ? and target_id = ?", TENANT, userId, kind, targetId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "已取消收藏");
        return out;
    }

    // ---------------------------------------------------------------- 关注

    /** API-APP-ME-011：我的关注/粉丝列表（type=followers|following，默认 following；游标=offset）。 */
    public Map<String, Object> follows(long userId, String type, String cursor, Integer limit) {
        String t = type == null || type.isBlank() ? "following" : type.trim().toLowerCase();
        if (!"followers".equals(t) && !"following".equals(t)) {
            throw new ServiceException("仅支持 followers/following", 400);
        }
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        String select;
        String base;
        Object[] args;
        if ("followers".equals(t)) {
            base = " from slx_app_follow f join slx_app_user u on u.id = f.follower_id and u.tenant_id = f.tenant_id and u.status = 'normal' "
                + "where f.tenant_id = ? and f.target_type = 'USER' and f.target_id = ? ";
            select = "select u.*, (select c.status from slx_teacher_certification c where c.tenant_id = u.tenant_id and c.user_id = u.id "
                + "order by c.id desc limit 1) as teacher_cert_status ";
            args = new Object[]{TENANT, userId};
        } else {
            base = " from slx_app_follow f join slx_app_user u on u.id = f.target_id and u.tenant_id = f.tenant_id and u.status = 'normal' "
                + "where f.tenant_id = ? and f.follower_id = ? and f.target_type in ('USER', 'teacher') ";
            select = "select u.*, (select c.status from slx_teacher_certification c where c.tenant_id = u.tenant_id and c.user_id = u.id "
                + "order by c.id desc limit 1) as teacher_cert_status ";
            args = new Object[]{TENANT, userId};
        }
        Integer total = jdbc.queryForObject("select count(*) " + base, Integer.class, args);
        List<Object> qargs = new ArrayList<>(List.of(args));
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            select + base + " order by f.create_time desc, f.id desc limit ? offset ?", qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(publicUserSummary(row));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("nextCursor", hasMore ? String.valueOf(offset + size) : null);
        out.put("hasMore", hasMore);
        out.put("total", total == null ? 0 : total);
        return out;
    }

    /** API-APP-ME-014：关注/取关用户。 */
    public Map<String, Object> followUser(long userId, String targetIdRaw, Map<String, Object> body) {
        boolean following = requireFollowing(body);
        Long targetId = AppView.longVal(targetIdRaw);
        if (targetId == null) {
            throw new ServiceException("用户不存在", 404);
        }
        if (targetId == userId) {
            throw new ServiceException("不能关注自己", 400);
        }
        List<Map<String, Object>> users = jdbc.queryForList(
            "select id from slx_app_user where tenant_id = ? and id = ? and status = 'normal'", TENANT, targetId);
        if (users.isEmpty()) {
            throw new ServiceException("用户不存在", 404);
        }
        if (following) {
            ensureFollow(userId, "USER", targetId);
        } else {
            removeFollow(userId, "USER", targetId);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("following", following);
        out.put("followerCount", followerCount("USER", targetId));
        return out;
    }

    /** API-APP-TEACHER-003：关注/取关名师（与名师主页 following / followerCount 同口径）。 */
    public Map<String, Object> followTeacher(long userId, String teacherIdRaw, Map<String, Object> body) {
        boolean following = requireFollowing(body);
        Long teacherId = AppView.longVal(teacherIdRaw);
        if (teacherId == null) {
            throw new ServiceException("名师不存在", 404);
        }
        if (teacherId == userId) {
            throw new ServiceException("不能关注自己", 400);
        }
        Integer exists = jdbc.queryForObject(
            "select count(*) from slx_teacher_profile p join slx_app_user u on u.id = p.user_id and u.tenant_id = p.tenant_id "
                + "where p.tenant_id = ? and p.user_id = ? and u.identity = 'educator' and u.status = 'normal' "
                + "and exists (select 1 from slx_teacher_certification c where c.tenant_id = p.tenant_id and c.user_id = p.user_id and c.status = 'approved')",
            Integer.class, TENANT, teacherId);
        if (exists == null || exists == 0) {
            throw new ServiceException("名师不存在", 404);
        }
        if (following) {
            ensureFollow(userId, "teacher", teacherId);
        } else {
            removeFollow(userId, "teacher", teacherId);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("following", following);
        out.put("followerCount", followerCount("teacher", teacherId));
        return out;
    }

    // ---------------------------------------------------------------- 内部

    private void ensureFollow(long followerId, String targetType, long targetId) {
        Integer n = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and follower_id = ? and target_type = ? and target_id = ?",
            Integer.class, TENANT, followerId, targetType, targetId);
        if (n != null && n > 0) {
            return;
        }
        jdbc.update("insert into slx_app_follow (id, tenant_id, follower_id, target_type, target_id, create_time, update_time, create_by, update_by) "
                + "values (?, ?, ?, ?, ?, now(3), now(3), ?, ?)",
            IdWorker.getId(), TENANT, followerId, targetType, targetId, followerId, followerId);
    }

    private void removeFollow(long followerId, String targetType, long targetId) {
        jdbc.update("delete from slx_app_follow where tenant_id = ? and follower_id = ? and target_type = ? and target_id = ?",
            TENANT, followerId, targetType, targetId);
    }

    private int followerCount(String targetType, long targetId) {
        Integer n = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and target_type = ? and target_id = ?",
            Integer.class, TENANT, targetType, targetId);
        return n == null ? 0 : n;
    }

    private Map<String, Object> publicUserSummary(Map<String, Object> u) {
        long uid = AppView.longVal(u.get("id"));
        String cert = AppView.upper(u.get("cert_status"));
        String teacherCert = AppView.upper(u.get("teacher_cert_status"));
        Integer followers = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and target_type in ('USER', 'teacher') and target_id = ?",
            Integer.class, TENANT, uid);
        Integer following = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and follower_id = ?", Integer.class, TENANT, uid);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("userId", String.valueOf(uid));
        out.put("nickname", AppView.str(u.get("nickname")));
        out.put("avatarUrl", fileUrlResolver.url(u.get("avatar_file_id"), false));
        out.put("identity", AppView.upper(u.get("identity")));
        out.put("studentCertStatus", cert == null || cert.isBlank() ? "NONE" : cert);
        out.put("teacherCertStatus", teacherCert == null || teacherCert.isBlank() ? "NONE" : teacherCert);
        out.put("followerCount", followers == null ? 0 : followers);
        out.put("followingCount", following == null ? 0 : following);
        out.put("pointsBalance", AppView.intVal(u.get("points_balance")) == null ? 0 : AppView.intVal(u.get("points_balance")));
        out.put("bio", u.get("signature"));
        // 他人列表不回显手机号/邮箱（C3 字段级可见）
        out.put("phoneMasked", null);
        out.put("emailMasked", null);
        return out;
    }

    private boolean requireFollowing(Map<String, Object> body) {
        if (body == null || !body.containsKey("following") || body.get("following") == null) {
            throw new ServiceException("缺少 following 参数", 400);
        }
        Object raw = body.get("following");
        if (raw instanceof Boolean b) {
            return b;
        }
        String text = String.valueOf(raw).trim();
        if ("true".equalsIgnoreCase(text) || "1".equals(text)) {
            return true;
        }
        if ("false".equalsIgnoreCase(text) || "0".equals(text)) {
            return false;
        }
        throw new ServiceException("following 参数不合法", 400);
    }

    private String normalizeKind(String kind, boolean optional) {
        if (kind == null || kind.isBlank()) {
            if (optional) {
                return null;
            }
            throw new ServiceException("收藏类型不合法", 400);
        }
        String k = kind.trim().toLowerCase();
        if (!KINDS.contains(k)) {
            throw new ServiceException("收藏类型不合法", 400);
        }
        return k;
    }

    private Snapshot resolveTarget(String kind, long targetId) {
        switch (kind) {
            case "university": {
                List<Map<String, Object>> rows = jdbc.queryForList(
                    "select cn_name, country_code, city, logo_file_id from slx_university where tenant_id = ? and id = ? and status = 'published'",
                    TENANT, targetId);
                if (rows.isEmpty()) {
                    return null;
                }
                Map<String, Object> r = rows.get(0);
                String subtitle = AppView.str(r.get("country_code"));
                String city = AppView.str(r.get("city"));
                if (city != null && !city.isBlank()) {
                    subtitle = subtitle == null ? city : subtitle + " · " + city;
                }
                return new Snapshot(AppView.str(r.get("cn_name")), subtitle, AppView.longVal(r.get("logo_file_id")));
            }
            case "major": {
                List<Map<String, Object>> rows = jdbc.queryForList(
                    "select cn_name, category_code from slx_major where tenant_id = ? and id = ? and status = 'published'", TENANT, targetId);
                if (rows.isEmpty()) {
                    return null;
                }
                Map<String, Object> r = rows.get(0);
                return new Snapshot(AppView.str(r.get("cn_name")), AppView.str(r.get("category_code")), null);
            }
            case "case": {
                List<Map<String, Object>> rows = jdbc.queryForList(
                    "select title, cover_file_id from slx_global_case where tenant_id = ? and id = ? and status = 'published'", TENANT, targetId);
                if (rows.isEmpty()) {
                    return null;
                }
                Map<String, Object> r = rows.get(0);
                return new Snapshot(AppView.str(r.get("title")), null, AppView.longVal(r.get("cover_file_id")));
            }
            case "teacher": {
                List<Map<String, Object>> rows = jdbc.queryForList(
                    "select p.real_name, p.city, u.avatar_file_id from slx_teacher_profile p join slx_app_user u on u.id = p.user_id and u.tenant_id = p.tenant_id "
                        + "where p.tenant_id = ? and p.user_id = ? and u.identity = 'educator' and u.status = 'normal' "
                        + "and exists (select 1 from slx_teacher_certification c where c.tenant_id = p.tenant_id and c.user_id = p.user_id and c.status = 'approved')",
                    TENANT, targetId);
                if (rows.isEmpty()) {
                    return null;
                }
                Map<String, Object> r = rows.get(0);
                return new Snapshot(AppView.str(r.get("real_name")), AppView.str(r.get("city")), AppView.longVal(r.get("avatar_file_id")));
            }
            case "post": {
                List<Map<String, Object>> rows = jdbc.queryForList(
                    "select title, content from slx_post where tenant_id = ? and id = ? and status = 'published'", TENANT, targetId);
                if (rows.isEmpty()) {
                    return null;
                }
                Map<String, Object> r = rows.get(0);
                String title = AppView.str(r.get("title"));
                if (title == null || title.isBlank()) {
                    String content = AppView.str(r.get("content"));
                    title = content == null ? "" : content.length() > 40 ? content.substring(0, 40) : content;
                }
                return new Snapshot(title, null, null);
            }
            case "topic": {
                List<Map<String, Object>> rows = jdbc.queryForList(
                    "select name, description, cover_file_id from slx_topic where tenant_id = ? and id = ? and status = 'published'", TENANT, targetId);
                if (rows.isEmpty()) {
                    return null;
                }
                Map<String, Object> r = rows.get(0);
                String desc = AppView.str(r.get("description"));
                if (desc != null && desc.length() > 60) {
                    desc = desc.substring(0, 60);
                }
                return new Snapshot(AppView.str(r.get("name")), desc, AppView.longVal(r.get("cover_file_id")));
            }
            default:
                return null;
        }
    }

    private record Snapshot(String title, String subtitle, Long coverFileId) {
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