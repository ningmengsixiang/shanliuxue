package org.dromara.shlxapp.service;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.auth.AppAuthService;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * App 他人主页服务：API-APP-ME-010（公开资料 + 是否已关注 + 档案摘要 + 已发布动态）。
 *
 * <p>隐私口径：查看他人主页不回显手机号/邮箱掩码；查看自己复用登录态 UserSummary。</p>
 */
@Service
@RequiredArgsConstructor
public class AppProfileService {

    private static final String TENANT = "000000";

    private final JdbcTemplate jdbc;
    private final AppAuthService authService;
    private final AppFileUrlResolver fileUrlResolver;

    public Map<String, Object> publicProfile(String userIdRaw, Long viewerId) {
        Long targetId = AppView.longVal(userIdRaw);
        if (targetId == null) {
            throw new ServiceException("用户不存在", 404);
        }
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_app_user where tenant_id = ? and id = ? limit 1", TENANT, targetId);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在", 404);
        }
        Map<String, Object> row = rows.get(0);
        String deletionStatus = AppView.str(row.get("deletion_status"));
        if ("closed".equalsIgnoreCase(deletionStatus)) {
            throw new ServiceException("用户不存在", 404);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        if (viewerId != null && viewerId.equals(targetId)) {
            out.putAll(authService.loadUserSummary(targetId));
        } else {
            out.putAll(publicSummary(row, targetId));
        }
        boolean isFollowing = false;
        if (viewerId != null && !viewerId.equals(targetId)) {
            Integer n = jdbc.queryForObject(
                "select count(*) from slx_app_follow where tenant_id = ? and follower_id = ? and target_type = 'USER' and target_id = ?",
                Integer.class, TENANT, viewerId, targetId);
            isFollowing = n != null && n > 0;
        }
        out.put("isFollowing", isFollowing);

        Map<String, Object> archived = new LinkedHashMap<>();
        archived.put("identity", AppView.upper(row.get("identity")));
        archived.put("joinedAt", AppView.iso(row.get("create_time")));
        out.put("archived", archived);

        List<Map<String, Object>> posts = new ArrayList<>();
        List<Map<String, Object>> postRows = jdbc.queryForList(
            "select * from slx_post where tenant_id = ? and author_id = ? and status = 'published' "
                + "and review_status = 'approved' order by published_at desc, create_time desc limit 20", TENANT, targetId);
        for (Map<String, Object> post : postRows) {
            posts.add(postSummary(post, viewerId));
        }
        out.put("posts", posts);
        return out;
    }

    private Map<String, Object> publicSummary(Map<String, Object> row, long uid) {
        Integer followers = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and target_type = 'USER' and target_id = ?",
            Integer.class, TENANT, uid);
        Integer following = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and follower_id = ?", Integer.class, TENANT, uid);
        String cert = AppView.upper(row.get("cert_status"));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("userId", String.valueOf(uid));
        out.put("nickname", AppView.str(row.get("nickname")));
        out.put("avatarUrl", fileUrlResolver.url(row.get("avatar_file_id"), false));
        out.put("identity", AppView.upper(row.get("identity")));
        out.put("studentCertStatus", cert == null || cert.isBlank() ? "NONE" : cert);
        out.put("teacherCertStatus", authService.teacherCertStatus(uid));
        out.put("followerCount", followers == null ? 0 : followers);
        out.put("followingCount", following == null ? 0 : following);
        out.put("pointsBalance", 0);
        out.put("bio", row.get("signature"));
        out.put("phoneMasked", null);
        out.put("emailMasked", null);
        return out;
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
        for (Map<String, Object> row : jdbc.queryForList(
            "select name from slx_topic where tenant_id = ? and id in (" + in + ") order by sort, id", args.toArray())) {
            names.add(AppView.str(row.get("name")));
        }
        return names;
    }
}