package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.redis.utils.RedisUtils;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * App 社区服务（API-APP-COMM-001..013）：帖子流/详情/发布/编辑/评论/互动/城市/话题/热点/举报/申诉。
 *
 * <p>先发后审：新发布帖子 status=published、review_status=pending（内容状态 UNDER_REVIEW，仍进入可见流）；
 * 违规下架 status=removed → 作者 7 天内可申诉（status=appeal_pending）。游标统一为 offset 数字。</p>
 */
@Service
@RequiredArgsConstructor
public class AppCommunityService {

    private static final String TENANT = "000000";
    private static final Map<String, String> CATEGORY = Map.of(
        "留学准备", "PREPARE", "相关专业", "MAJOR", "兴趣爱好", "HOBBY", "八卦吐槽", "GOSSIP",
        "PREPARE", "PREPARE", "MAJOR", "MAJOR", "HOBBY", "HOBBY", "GOSSIP", "GOSSIP");
    private static final Set<String> REPORT_TARGETS = Set.of("POST", "COMMENT", "USER", "TOPIC");
    private static final Set<String> REPORT_REASONS = Set.of("SPAM", "FALSE_INFO", "INFRINGEMENT", "HARASSMENT", "OTHER");
    private static final List<String[]> CITIES = List.of(
        new String[]{"北京", "beijing"}, new String[]{"上海", "shanghai"}, new String[]{"广州", "guangzhou"},
        new String[]{"深圳", "shenzhen"}, new String[]{"杭州", "hangzhou"}, new String[]{"南京", "nanjing"},
        new String[]{"成都", "chengdu"}, new String[]{"武汉", "wuhan"}, new String[]{"西安", "xian"},
        new String[]{"重庆", "chongqing"}, new String[]{"天津", "tianjin"}, new String[]{"苏州", "suzhou"},
        new String[]{"青岛", "qingdao"}, new String[]{"济南", "jinan"}, new String[]{"临沂", "linyi"},
        new String[]{"济宁", "jining"}, new String[]{"香港", "hongkong"}, new String[]{"墨尔本", "melbourne"},
        new String[]{"悉尼", "sydney"}, new String[]{"伦敦", "london"}, new String[]{"纽约", "newyork"},
        new String[]{"多伦多", "toronto"}, new String[]{"新加坡", "singapore"});
    private static final List<String> HOT_CITIES = List.of("北京", "上海", "广州", "深圳", "香港", "墨尔本", "悉尼");
    private static final String POST_IDEM_PREFIX = "shlx:app:post:idem:";

    private final JdbcTemplate jdbc;
    private final AppFileUrlResolver fileUrlResolver;

    // ---------------------------------------------------------------- COMM-001 帖子流

    public Map<String, Object> posts(String tabRaw, String city, String topicIdRaw, String universityIdRaw,
                                     String cursor, Integer limit, Long viewerId) {
        String tab = tabRaw == null || tabRaw.isBlank() ? "discover" : tabRaw.trim().toLowerCase(Locale.ROOT);
        if (!Set.of("discover", "follow", "city", "topic", "university").contains(tab)) {
            throw new ServiceException("tab 参数不合法", 400);
        }
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        StringBuilder where = new StringBuilder(" from slx_post p where p.tenant_id = ? and p.status = 'published' ");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        String order = " order by p.is_featured desc, p.like_count desc, p.published_at desc, p.id desc ";
        switch (tab) {
            case "follow" -> {
                if (viewerId == null) {
                    return page(List.of(), false, 0, 0);
                }
                where.append(" and ( p.author_id in (select f.target_id from slx_app_follow f where f.tenant_id = ? "
                    + "and f.follower_id = ? and f.target_type in ('USER','teacher')) ");
                args.add(TENANT);
                args.add(viewerId);
                List<Map<String, Object>> topics = jdbc.queryForList(
                    "select target_id from slx_app_follow where tenant_id = ? and follower_id = ? and target_type = 'TOPIC'",
                    TENANT, viewerId);
                if (!topics.isEmpty()) {
                    where.append(" or ");
                    for (int i = 0; i < topics.size(); i++) {
                        if (i > 0) {
                            where.append(" or ");
                        }
                        where.append(" (json_contains(p.topic_ids, ?) or json_contains(p.topic_ids, json_quote(?))) ");
                        String tidStr = String.valueOf(AppView.longVal(topics.get(i).get("target_id")));
                        args.add(tidStr);
                        args.add(tidStr);
                    }
                }
                where.append(" ) ");
                order = " order by p.published_at desc, p.id desc ";
            }
            case "city" -> {
                String c = trimToNull(city);
                if (c != null) {
                    where.append(" and (p.city_code = ? or json_unquote(json_extract(p.location_json, '$.name')) = ?) ");
                    args.add(c);
                    args.add(c);
                }
                order = " order by p.published_at desc, p.id desc ";
            }
            case "topic" -> {
                Long tid = AppView.longVal(topicIdRaw);
                if (tid == null) {
                    throw new ServiceException("topicId 不能为空", 400);
                }
                where.append(" and (json_contains(p.topic_ids, ?) or json_contains(p.topic_ids, json_quote(?))) ");
                args.add(String.valueOf(tid));
                args.add(String.valueOf(tid));
                order = " order by p.published_at desc, p.id desc ";
            }
            case "university" -> {
                Long uid = AppView.longVal(universityIdRaw);
                if (uid == null) {
                    throw new ServiceException("universityId 不能为空", 400);
                }
                Integer n = jdbc.queryForObject(
                    "select count(*) from slx_university where tenant_id = ? and id = ? and status = 'published'",
                    Integer.class, TENANT, uid);
                if (n == null || n == 0) {
                    throw new ServiceException("院校不存在或已下架", 404);
                }
                where.append(" and p.university_id = ? ");
                args.add(uid);
                order = " order by p.is_featured desc, p.like_count desc, p.published_at desc, p.id desc ";
            }
            default -> {
            }
        }
        Integer total = jdbc.queryForObject("select count(*) " + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(size + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select p.* " + where + order + " limit ? offset ?", qargs.toArray());
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            items.add(postSummary(row, viewerId));
        }
        return page(items, hasMore, offset + size, total == null ? 0 : total);
    }

    // ---------------------------------------------------------------- COMM-002 详情

    public Map<String, Object> postDetail(String postIdRaw, Long viewerId) {
        long postId = requirePostId(postIdRaw);
        Map<String, Object> row = loadPost(postId);
        if (row == null) {
            throw new ServiceException("帖子不存在或已下架", 404);
        }
        if (!"published".equalsIgnoreCase(AppView.str(row.get("status")))
            && (viewerId == null || !viewerId.equals(AppView.longVal(row.get("author_id"))))) {
            throw new ServiceException("帖子不存在或已下架", 404);
        }
        Map<String, Object> out = postDetailView(row, viewerId, true);
        // 评论首屏：前 3 条一级评论（含楼中楼）
        List<Map<String, Object>> first = jdbc.queryForList(
            "select * from slx_comment where tenant_id = ? and post_id = ? and parent_id is null and status in ('published','appeal_pending') "
                + "order by create_time asc, id asc limit 3", TENANT, postId);
        List<Map<String, Object>> comments = new ArrayList<>();
        for (Map<String, Object> c : first) {
            comments.add(commentView(c, viewerId, true));
        }
        out.put("comments", comments);
        return out;
    }

    // ---------------------------------------------------------------- COMM-003 发布

    public Map<String, Object> createPost(long userId, String idemKey, Map<String, Object> body) {
        String key = trimToNull(idemKey);
        if (key == null || key.length() > 128) {
            throw new ServiceException("缺少幂等键 Idempotency-Key", 400);
        }
        String cacheKey = POST_IDEM_PREFIX + userId + ":" + key;
        Object cached = RedisUtils.getCacheObject(cacheKey);
        if (cached != null) {
            Long existingId = AppView.longVal(cached);
            Map<String, Object> row = existingId == null ? null : loadPost(existingId);
            if (row != null) {
                return postDetailView(row, userId, true);
            }
        }
        Map<String, Object> b = body == null ? Map.of() : body;
        String title = trimToNull(b.get("title"));
        if (title == null || title.length() > 100) {
            throw new ServiceException("请填写标题（不超过 100 字）", 400);
        }
        String content = trimToNull(b.get("body"));
        if (content == null || content.length() > 5000) {
            throw new ServiceException("请填写正文（不超过 5000 字）", 400);
        }
        String category = resolveCategory(b.get("category"));
        if (category == null) {
            throw new ServiceException("分类不合法", 400);
        }
        List<String> topicIds = validateTopicIds(b.get("topicIds"));
        List<String> mentions = validateMentions(b.get("mentionedUserIds"));
        List<String> images = validateImages(b.get("imageFileIds"));
        String locationName = trimToNull(b.get("locationName"));
        if (locationName != null && locationName.length() > 100) {
            throw new ServiceException("地点不超过 100 字", 400);
        }
        Long universityId = null;
        if (trimToNull(b.get("universityId")) != null) {
            universityId = AppView.longVal(b.get("universityId"));
            if (universityId == null) {
                throw new ServiceException("院校不合法", 400);
            }
            Integer n = jdbc.queryForObject(
                "select count(*) from slx_university where tenant_id = ? and id = ? and status = 'published'",
                Integer.class, TENANT, universityId);
            if (n == null || n == 0) {
                throw new ServiceException("院校不存在或已下架", 400);
            }
        }
        long postId = IdWorker.getId();
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        String locationJson = locationName == null ? null : json(Map.of("name", locationName));
        String cityCode = resolveCityCode(locationName);
        jdbc.update("""
                insert into slx_post (id, tenant_id, author_id, title, content, images_json, category_code, topic_ids,
                    mention_user_ids, location_json, city_code, status, review_status, like_count, comment_count,
                    favorite_count, browse_count, is_featured, published_at, create_by, create_time, update_by, update_time, university_id)
                values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'published', 'pending', 0, 0, 0, 0, 0, ?, ?, ?, ?, ?, ?)
                """,
            postId, TENANT, userId, title, content, jsonOrNull(images), category, jsonOrNull(topicIds), jsonOrNull(mentions),
            locationJson, cityCode, now, userId, now, userId, now, universityId);
        for (String tid : topicIds) {
            jdbc.update("update slx_topic set post_count = coalesce(post_count, 0) + 1 where tenant_id = ? and id = ?",
                TENANT, Long.valueOf(tid));
        }
        RedisUtils.setCacheObject(cacheKey, String.valueOf(postId), Duration.ofHours(24));
        return postDetailView(loadPost(postId), userId, true);
    }

    // ---------------------------------------------------------------- COMM-004 编辑

    public Map<String, Object> updatePost(long userId, String postIdRaw, Map<String, Object> body) {
        long postId = requirePostId(postIdRaw);
        Map<String, Object> row = loadPost(postId);
        if (row == null) {
            throw new ServiceException("帖子不存在", 404);
        }
        if (!userIdEquals(userId, row.get("author_id"))) {
            throw new ServiceException("仅作者可编辑帖子", 403);
        }
        if (!"published".equalsIgnoreCase(AppView.str(row.get("status")))
            && !"draft".equalsIgnoreCase(AppView.str(row.get("status")))) {
            throw new ServiceException("当前状态不可编辑", 400);
        }
        Map<String, Object> b = body == null ? Map.of() : body;
        String title = row.get("title") == null ? null : String.valueOf(row.get("title"));
        if (b.containsKey("title")) {
            title = trimToNull(b.get("title"));
            if (title == null || title.length() > 100) {
                throw new ServiceException("请填写标题（不超过 100 字）", 400);
            }
        }
        String content = row.get("content") == null ? null : String.valueOf(row.get("content"));
        if (b.containsKey("body")) {
            content = trimToNull(b.get("body"));
            if (content == null || content.length() > 5000) {
                throw new ServiceException("请填写正文（不超过 5000 字）", 400);
            }
        }
        String category = row.get("category_code") == null ? null : String.valueOf(row.get("category_code"));
        if (b.containsKey("category")) {
            category = resolveCategory(b.get("category"));
            if (category == null) {
                throw new ServiceException("分类不合法", 400);
            }
        }
        String topicJson = null;
        if (b.containsKey("topicIds")) {
            topicJson = json(validateTopicIds(b.get("topicIds")));
        }
        String imagesJson = null;
        if (b.containsKey("imageFileIds")) {
            imagesJson = json(validateImages(b.get("imageFileIds")));
        }
        String locationJson = null;
        String cityCode = row.get("city_code") == null ? null : String.valueOf(row.get("city_code"));
        if (b.containsKey("locationName")) {
            String loc = trimToNull(b.get("locationName"));
            if (loc != null && loc.length() > 100) {
                throw new ServiceException("地点不超过 100 字", 400);
            }
            locationJson = loc == null ? null : json(Map.of("name", loc));
            cityCode = resolveCityCode(loc);
        }
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        jdbc.update("""
                update slx_post set title = ?, content = ?, category_code = ?, topic_ids = coalesce(?, topic_ids),
                    images_json = coalesce(?, images_json), location_json = coalesce(?, location_json), city_code = ?,
                    update_by = ?, update_time = ? where tenant_id = ? and id = ?
                """,
            title, content, category, topicJson, imagesJson, locationJson, cityCode, userId, now, TENANT, postId);
        return postDetailView(loadPost(postId), userId, true);
    }

    // ---------------------------------------------------------------- COMM-005 评论列表

    public Map<String, Object> comments(String postIdRaw, String cursor, Integer limit, Long viewerId) {
        long postId = requirePostId(postIdRaw);
        Map<String, Object> post = loadPost(postId);
        if (post == null) {
            throw new ServiceException("帖子不存在或已下架", 404);
        }
        if (!"published".equalsIgnoreCase(AppView.str(post.get("status")))
            && (viewerId == null || !viewerId.equals(AppView.longVal(post.get("author_id"))))) {
            throw new ServiceException("帖子不存在或已下架", 404);
        }
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        Integer total = jdbc.queryForObject(
            "select count(*) from slx_comment where tenant_id = ? and post_id = ? and parent_id is null and status in ('published','appeal_pending')",
            Integer.class, TENANT, postId);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_comment where tenant_id = ? and post_id = ? and parent_id is null and status in ('published','appeal_pending') "
                + "order by like_count desc, create_time asc, id asc limit ? offset ?", TENANT, postId, size + 1, offset);
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> c : rows) {
            items.add(commentView(c, viewerId, true));
        }
        return page(items, hasMore, offset + size, total == null ? 0 : total);
    }

    // ---------------------------------------------------------------- COMM-006 发表评论

    public Map<String, Object> createComment(long userId, String postIdRaw, Map<String, Object> body) {
        long postId = requirePostId(postIdRaw);
        Map<String, Object> post = loadPost(postId);
        if (post == null || !"published".equalsIgnoreCase(AppView.str(post.get("status")))) {
            throw new ServiceException("帖子不存在或已下架", 404);
        }
        Map<String, Object> b = body == null ? Map.of() : body;
        String content = trimToNull(b.get("content"));
        if (content == null || content.length() > 500) {
            throw new ServiceException("请填写评论内容（不超过 500 字）", 400);
        }
        Long parentId = null;
        Long replyToUserId = null;
        if (trimToNull(b.get("parentCommentId")) != null) {
            Long pid = AppView.longVal(b.get("parentCommentId"));
            if (pid == null) {
                throw new ServiceException("回复的评论不存在", 400);
            }
            List<Map<String, Object>> parents = jdbc.queryForList(
                "select * from slx_comment where tenant_id = ? and id = ? and post_id = ?", TENANT, pid, postId);
            if (parents.isEmpty() || !"published".equalsIgnoreCase(AppView.str(parents.get(0).get("status")))) {
                throw new ServiceException("回复的评论不存在", 400);
            }
            Map<String, Object> parent = parents.get(0);
            Long root = AppView.longVal(parent.get("parent_id"));
            if (root == null) {
                parentId = pid;
                replyToUserId = AppView.longVal(parent.get("author_id"));
            } else {
                parentId = root;
                replyToUserId = AppView.longVal(parent.get("author_id"));
            }
        }
        validateMentions(b.get("mentionedUserIds"));
        List<String> images = validateImages(b.get("imageFileIds"));
        long commentId = IdWorker.getId();
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        jdbc.update("""
                insert into slx_comment (id, tenant_id, post_id, author_id, parent_id, reply_to_user_id, content, images_json,
                    like_count, status, review_status, create_by, create_time, update_by, update_time)
                values (?, ?, ?, ?, ?, ?, ?, ?, 0, 'published', 'pending', ?, ?, ?, ?)
                """,
            commentId, TENANT, postId, userId, parentId, replyToUserId, content, jsonOrNull(images), userId, now, userId, now);
        jdbc.update("update slx_post set comment_count = coalesce(comment_count, 0) + 1 where tenant_id = ? and id = ?",
            TENANT, postId);
        Map<String, Object> row = jdbc.queryForMap(
            "select * from slx_comment where tenant_id = ? and id = ?", TENANT, commentId);
        return commentView(row, userId, false);
    }

    // ---------------------------------------------------------------- COMM-007 点赞/收藏

    public Map<String, Object> react(long userId, String postIdRaw, Map<String, Object> body) {
        long postId = requirePostId(postIdRaw);
        Map<String, Object> post = loadPost(postId);
        if (post == null || !"published".equalsIgnoreCase(AppView.str(post.get("status")))) {
            throw new ServiceException("帖子不存在或已下架", 404);
        }
        Map<String, Object> b = body == null ? Map.of() : body;
        String title = AppView.str(post.get("title"));
        if (b.get("liked") instanceof Boolean liked) {
            boolean changed = toggleInteraction(userId, "LIKE", "post", postId, title, liked);
            if (changed) {
                jdbc.update("update slx_post set like_count = greatest(coalesce(like_count, 0) + ?, 0) where tenant_id = ? and id = ?",
                    liked ? 1 : -1, TENANT, postId);
            }
        }
        if (b.get("favorited") instanceof Boolean fav) {
            boolean changed = toggleInteraction(userId, "FAVORITE", "post", postId, title, fav);
            if (changed) {
                jdbc.update("update slx_post set favorite_count = greatest(coalesce(favorite_count, 0) + ?, 0) where tenant_id = ? and id = ?",
                    fav ? 1 : -1, TENANT, postId);
            }
        }
        Long authorId = AppView.longVal(post.get("author_id"));
        if (b.get("followingAuthor") instanceof Boolean following) {
            if (authorId != null && authorId != userId) {
                int exists = countFollow(userId, "USER", authorId);
                if (following && exists == 0) {
                    jdbc.update("insert into slx_app_follow (id, tenant_id, follower_id, target_type, target_id, create_by, create_time, update_by, update_time) "
                            + "values (?, ?, ?, 'USER', ?, ?, now(3), ?, now(3))",
                        IdWorker.getId(), TENANT, userId, authorId, userId, userId);
                } else if (!following && exists > 0) {
                    jdbc.update("delete from slx_app_follow where tenant_id = ? and follower_id = ? and target_type = 'USER' and target_id = ?",
                        TENANT, userId, authorId);
                }
            }
        }
        Map<String, Object> fresh = loadPost(postId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("liked", interactionExists(userId, "LIKE", "post", postId));
        out.put("favorited", interactionExists(userId, "FAVORITE", "post", postId));
        out.put("followingAuthor", authorId != null && countFollow(userId, "USER", authorId) > 0);
        out.put("likeCount", intOrZero(fresh == null ? null : fresh.get("like_count")));
        out.put("favoriteCount", intOrZero(fresh == null ? null : fresh.get("favorite_count")));
        return out;
    }

    // ---------------------------------------------------------------- COMM-008 城市

    public Map<String, Object> cities() {
        List<Map<String, Object>> cities = new ArrayList<>();
        for (String[] c : CITIES) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", c[0]);
            item.put("pinyin", c[1]);
            cities.add(item);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("currentCity", null);
        out.put("hotCities", HOT_CITIES);
        out.put("cities", cities);
        return out;
    }

    // ---------------------------------------------------------------- COMM-009/010 话题

    public Map<String, Object> topicDetail(String topicIdRaw, String sortRaw, String cursor, Integer limit, Long viewerId) {
        long topicId = requireTopicId(topicIdRaw);
        Map<String, Object> topic = loadPublishedTopic(topicId);
        if (topic == null) {
            throw new ServiceException("话题不存在或已下架", 404);
        }
        int size = normalizeLimit(limit);
        int offset = parseCursor(cursor);
        String sort = sortRaw == null || sortRaw.isBlank() ? "综合" : sortRaw.trim();
        String order;
        if ("最新".equals(sort) || "latest".equalsIgnoreCase(sort)) {
            order = " order by p.published_at desc, p.id desc ";
        } else if ("最热".equals(sort) || "hot".equalsIgnoreCase(sort)) {
            order = " order by p.like_count desc, p.published_at desc, p.id desc ";
        } else {
            order = " order by p.is_featured desc, p.like_count desc, p.published_at desc, p.id desc ";
        }
        Integer total = jdbc.queryForObject(
            "select count(*) from slx_post p where p.tenant_id = ? and p.status = 'published' and (json_contains(p.topic_ids, ?) or json_contains(p.topic_ids, json_quote(?)))",
            Integer.class, TENANT, String.valueOf(topicId), String.valueOf(topicId));
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select p.* from slx_post p where p.tenant_id = ? and p.status = 'published' and (json_contains(p.topic_ids, ?) or json_contains(p.topic_ids, json_quote(?))) "
                + order + " limit ? offset ?", TENANT, String.valueOf(topicId), String.valueOf(topicId), size + 1, offset);
        boolean hasMore = rows.size() > size;
        if (hasMore) {
            rows = new ArrayList<>(rows.subList(0, size));
        }
        List<Map<String, Object>> posts = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            posts.add(postSummary(row, viewerId));
        }
        jdbc.update("update slx_topic set browse_count = coalesce(browse_count, 0) + 1 where tenant_id = ? and id = ?", TENANT, topicId);
        Integer followCount = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and target_type = 'TOPIC' and target_id = ?",
            Integer.class, TENANT, topicId);
        boolean following = viewerId != null && countFollow(viewerId, "TOPIC", topicId) > 0;
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("topicId", String.valueOf(topicId));
        out.put("name", AppView.str(topic.get("name")));
        out.put("intro", AppView.str(topic.get("description")));
        out.put("viewCount", intOrZero(topic.get("browse_count")) + 1);
        out.put("postCount", total == null ? 0 : total);
        out.put("followCount", followCount == null ? 0 : followCount);
        out.put("following", following);
        out.put("posts", posts);
        out.put("nextCursor", hasMore ? String.valueOf(offset + size) : null);
        out.put("hasMore", hasMore);
        out.put("total", total == null ? 0 : total);
        return out;
    }

    public Map<String, Object> followTopic(long userId, String topicIdRaw, Map<String, Object> body) {
        long topicId = requireTopicId(topicIdRaw);
        if (loadPublishedTopic(topicId) == null) {
            throw new ServiceException("话题不存在或已下架", 404);
        }
        if (body == null || !(body.get("following") instanceof Boolean following)) {
            throw new ServiceException("缺少 following 参数", 400);
        }
        int exists = countFollow(userId, "TOPIC", topicId);
        if (following && exists == 0) {
            jdbc.update("insert into slx_app_follow (id, tenant_id, follower_id, target_type, target_id, create_by, create_time, update_by, update_time) "
                    + "values (?, ?, ?, 'TOPIC', ?, ?, now(3), ?, now(3))",
                IdWorker.getId(), TENANT, userId, topicId, userId, userId);
        } else if (!following && exists > 0) {
            jdbc.update("delete from slx_app_follow where tenant_id = ? and follower_id = ? and target_type = 'TOPIC' and target_id = ?",
                TENANT, userId, topicId);
        }
        Integer cnt = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and target_type = 'TOPIC' and target_id = ?",
            Integer.class, TENANT, topicId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("following", following);
        out.put("followerCount", cnt == null ? 0 : cnt);
        return out;
    }

    // ---------------------------------------------------------------- COMM-011 热点

    public Map<String, Object> hot() {
        List<String> searches = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList(
            "select keyword from slx_hot_search where tenant_id = ? and status = 'published' order by sort asc, id asc limit 10", TENANT)) {
            if (r.get("keyword") != null) {
                searches.add(String.valueOf(r.get("keyword")));
            }
        }
        List<Map<String, Object>> spots = new ArrayList<>();
        for (Map<String, Object> r : jdbc.queryForList(
            "select * from slx_ugc_hot_spot where tenant_id = ? and status = 'published' order by sort asc, id asc limit 10", TENANT)) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("title", AppView.str(r.get("title")));
            item.put("heat", AppView.str(r.get("heat_value")));
            Long tid = AppView.longVal(r.get("topic_id"));
            item.put("topicId", tid == null ? null : String.valueOf(tid));
            spots.add(item);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("hotSearches", searches);
        out.put("hotSpots", spots);
        return out;
    }

    // ---------------------------------------------------------------- COMM-012 举报

    public Map<String, Object> report(long userId, Map<String, Object> body) {
        Map<String, Object> b = body == null ? Map.of() : body;
        String targetType = AppView.upper(b.get("targetType"));
        if (targetType == null || !REPORT_TARGETS.contains(targetType)) {
            throw new ServiceException("举报对象类型不合法", 400);
        }
        Long targetId = AppView.longVal(b.get("targetId"));
        if (targetId == null) {
            throw new ServiceException("举报对象不能为空", 400);
        }
        String reason = AppView.upper(b.get("reason"));
        if (reason == null || !REPORT_REASONS.contains(reason)) {
            throw new ServiceException("举报原因不合法", 400);
        }
        String detail = trimToNull(b.get("detail"));
        if (detail != null && detail.length() > 500) {
            throw new ServiceException("补充说明不超过 500 字", 400);
        }
        String table = switch (targetType) {
            case "POST" -> "slx_post";
            case "COMMENT" -> "slx_comment";
            case "USER" -> "slx_app_user";
            default -> "slx_topic";
        };
        Integer exists = jdbc.queryForObject(
            "select count(*) from " + table + " where tenant_id = ? and id = ?", Integer.class, TENANT, targetId);
        if (exists == null || exists == 0) {
            throw new ServiceException("举报对象不存在", 404);
        }
        List<Map<String, Object>> dup = jdbc.queryForList(
            "select id from slx_report where tenant_id = ? and reporter_id = ? and target_type = ? and target_id = ? and status = 'pending' limit 1",
            TENANT, userId, targetType, targetId);
        long reportId;
        if (!dup.isEmpty()) {
            reportId = AppView.longVal(dup.get(0).get("id"));
        } else {
            reportId = IdWorker.getId();
            LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
            jdbc.update("""
                    insert into slx_report (id, tenant_id, reporter_id, target_type, target_id, reason_code, description,
                        status, create_by, create_time, update_by, update_time)
                    values (?, ?, ?, ?, ?, ?, ?, 'pending', ?, ?, ?, ?)
                    """,
                reportId, TENANT, userId, targetType, targetId, reason, detail, userId, now, userId, now);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("reportId", String.valueOf(reportId));
        out.put("success", true);
        return out;
    }

    // ---------------------------------------------------------------- COMM-013 申诉

    public Map<String, Object> appeal(long userId, Map<String, Object> body) {
        Map<String, Object> b = body == null ? Map.of() : body;
        String targetType = AppView.upper(b.get("targetType"));
        if (targetType == null || !Set.of("POST", "COMMENT").contains(targetType)) {
            throw new ServiceException("申诉对象类型不合法", 400);
        }
        Long targetId = AppView.longVal(b.get("targetId"));
        if (targetId == null) {
            throw new ServiceException("申诉对象不能为空", 400);
        }
        String reason = trimToNull(b.get("reason"));
        if (reason == null || reason.length() > 500) {
            throw new ServiceException("请填写申诉理由（不超过 500 字）", 400);
        }
        String table = "POST".equals(targetType) ? "slx_post" : "slx_comment";
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from " + table + " where tenant_id = ? and id = ?", TENANT, targetId);
        if (rows.isEmpty()) {
            throw new ServiceException("申诉内容不存在", 404);
        }
        Map<String, Object> target = rows.get(0);
        Long owner = AppView.longVal("POST".equals(targetType) ? target.get("author_id") : target.get("author_id"));
        if (owner == null || owner != userId) {
            throw new ServiceException("仅作者可申诉", 403);
        }
        String status = AppView.upper(target.get("status"));
        if ("APPEAL_PENDING".equals(status)) {
            throw new ServiceException("已有申诉正在处理中", 400);
        }
        if (!Set.of("REMOVED", "TAKEN_DOWN", "OFFLINE").contains(status)) {
            throw new ServiceException("当前状态无需申诉", 400);
        }
        Object baseTime = target.get("update_time") != null ? target.get("update_time") : target.get("create_time");
        LocalDateTime removedAt = toLocalDateTime(baseTime);
        LocalDateTime now = LocalDateTime.now();
        if (removedAt != null && now.isAfter(removedAt.plusDays(7))) {
            throw new ServiceException("已超过 7 天申诉期限", 400);
        }
        Integer dup = jdbc.queryForObject(
            "select count(*) from slx_appeal where tenant_id = ? and content_type = ? and content_id = ? and appellant_id = ? and status = 'pending'",
            Integer.class, TENANT, targetType, targetId, userId);
        if (dup != null && dup > 0) {
            throw new ServiceException("已有申诉正在处理中", 400);
        }
        long appealId = IdWorker.getId();
        jdbc.update("""
                insert into slx_appeal (id, tenant_id, content_type, content_id, appellant_id, reason, status,
                    create_by, create_time, update_by, update_time)
                values (?, ?, ?, ?, ?, ?, 'pending', ?, ?, ?, ?)
                """,
            appealId, TENANT, targetType, targetId, userId, reason, userId, now, userId, now);
        jdbc.update("update " + table + " set status = 'appeal_pending', update_by = ?, update_time = ? where tenant_id = ? and id = ?",
            userId, now, TENANT, targetId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("appealId", String.valueOf(appealId));
        out.put("success", true);
        return out;
    }

    // ---------------------------------------------------------------- 视图与辅助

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
        List<String> imgIds = imageIds(row.get("images_json"));
        String coverUrl = imgIds.isEmpty() ? null : fileUrlResolver.url(imgIds.get(0), false);
        boolean liked = viewerId != null && interactionExists(viewerId, "LIKE", "post", postId);
        boolean favorited = viewerId != null && interactionExists(viewerId, "FAVORITE", "post", postId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("postId", String.valueOf(postId));
        out.put("title", row.get("title"));
        out.put("coverUrl", coverUrl);
        out.put("authorId", authorId == null ? null : String.valueOf(authorId));
        out.put("authorName", authorName);
        out.put("authorAvatarUrl", authorAvatarUrl);
        out.put("likeCount", intOrZero(row.get("like_count")));
        out.put("commentCount", intOrZero(row.get("comment_count")));
        out.put("favoriteCount", intOrZero(row.get("favorite_count")));
        out.put("contentStatus", contentStatus(row));
        out.put("publishedAt", AppView.iso(row.get("published_at") != null ? row.get("published_at") : row.get("create_time")));
        out.put("region", region(row));
        out.put("category", AppView.str(row.get("category_code")));
        out.put("topicTags", topicNames(row.get("topic_ids")));
        out.put("liked", liked);
        out.put("favorited", favorited);
        return out;
    }

    private Map<String, Object> postDetailView(Map<String, Object> row, Long viewerId, boolean withBody) {
        Map<String, Object> out = postSummary(row, viewerId);
        if (withBody) {
            out.put("body", AppView.str(row.get("content")));
            out.put("images", mediaList(row.get("images_json")));
            out.put("mentions", AppView.stringList(row.get("mention_user_ids")));
            Map<String, Object> loc = AppView.map(row.get("location_json"));
            String locName = loc.get("name") == null ? AppView.str(row.get("city_code")) : String.valueOf(loc.get("name"));
            out.put("locationName", locName);
            Long uid = AppView.longVal(row.get("university_id"));
            out.put("universityId", uid == null ? null : String.valueOf(uid));
            boolean removed = "REMOVED".equals(contentStatus(row));
            out.put("removedReason", removed ? removedReason(row) : null);
            if (removed) {
                LocalDateTime base = toLocalDateTime(row.get("update_time") != null ? row.get("update_time") : row.get("create_time"));
                out.put("appealDeadlineAt", base == null ? null : AppView.iso(base.plusDays(7)));
                Integer appeals = jdbc.queryForObject(
                    "select count(*) from slx_appeal where tenant_id = ? and content_type = 'POST' and content_id = ? "
                        + "and status in ('pending','approved')", Integer.class, TENANT, AppView.longVal(row.get("id")));
                out.put("canAppeal", base != null && LocalDateTime.now().isBefore(base.plusDays(7)) && (appeals == null || appeals == 0));
            } else {
                out.put("appealDeadlineAt", null);
                out.put("canAppeal", false);
            }
        }
        return out;
    }

    private Map<String, Object> commentView(Map<String, Object> row, Long viewerId, boolean withReplies) {
        long commentId = AppView.longVal(row.get("id"));
        Long authorId = AppView.longVal(row.get("author_id"));
        String authorName = null;
        String avatarUrl = null;
        if (authorId != null) {
            List<Map<String, Object>> authors = jdbc.queryForList(
                "select nickname, avatar_file_id from slx_app_user where tenant_id = ? and id = ?", TENANT, authorId);
            if (!authors.isEmpty()) {
                authorName = AppView.str(authors.get(0).get("nickname"));
                avatarUrl = fileUrlResolver.url(authors.get(0).get("avatar_file_id"), false);
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("commentId", String.valueOf(commentId));
        out.put("postId", String.valueOf(AppView.longVal(row.get("post_id"))));
        Long parentId = AppView.longVal(row.get("parent_id"));
        out.put("parentCommentId", parentId == null ? null : String.valueOf(parentId));
        out.put("authorId", authorId == null ? null : String.valueOf(authorId));
        out.put("authorName", authorName);
        out.put("authorAvatarUrl", avatarUrl);
        out.put("content", AppView.str(row.get("content")));
        out.put("images", mediaList(row.get("images_json")));
        out.put("likeCount", intOrZero(row.get("like_count")));
        out.put("liked", viewerId != null && interactionExists(viewerId, "LIKE", "comment", commentId));
        out.put("region", null);
        out.put("contentStatus", contentStatus(row));
        out.put("createdAt", AppView.iso(row.get("create_time")));
        Long replyTo = AppView.longVal(row.get("reply_to_user_id"));
        if (replyTo != null) {
            out.put("replyToUserId", String.valueOf(replyTo));
            List<Map<String, Object>> target = jdbc.queryForList(
                "select nickname from slx_app_user where tenant_id = ? and id = ?", TENANT, replyTo);
            out.put("replyToName", target.isEmpty() ? null : AppView.str(target.get(0).get("nickname")));
        }
        if (withReplies) {
            List<Map<String, Object>> children = jdbc.queryForList(
                "select * from slx_comment where tenant_id = ? and post_id = ? and parent_id = ? and status in ('published','appeal_pending') "
                    + "order by create_time asc, id asc limit 5",
                TENANT, AppView.longVal(row.get("post_id")), commentId);
            List<Map<String, Object>> replies = new ArrayList<>();
            for (Map<String, Object> child : children) {
                replies.add(commentView(child, viewerId, false));
            }
            out.put("replies", replies);
        }
        return out;
    }

    private String contentStatus(Map<String, Object> row) {
        String status = AppView.upper(row.get("status"));
        if ("REMOVED".equals(status) || "TAKEN_DOWN".equals(status) || "OFFLINE".equals(status)) {
            return "REMOVED";
        }
        if ("APPEAL_PENDING".equals(status)) {
            return "APPEAL_PENDING";
        }
        if ("RESTORED".equals(status)) {
            return "RESTORED";
        }
        if ("PUBLISHED".equals(status) && "APPROVED".equals(AppView.upper(row.get("review_status")))) {
            return "PUBLISHED";
        }
        return "UNDER_REVIEW";
    }

    private String removedReason(Map<String, Object> row) {
        Map<String, Object> result = AppView.map(row.get("machine_result_json"));
        for (String key : List.of("reason", "reasonText", "message")) {
            if (result.get(key) != null && !String.valueOf(result.get(key)).isBlank()) {
                return String.valueOf(result.get(key));
            }
        }
        return "内容违规已下架";
    }

    private String region(Map<String, Object> row) {
        Map<String, Object> loc = AppView.map(row.get("location_json"));
        if (loc.get("name") != null) {
            return String.valueOf(loc.get("name"));
        }
        return AppView.str(row.get("city_code"));
    }

    private List<String> topicNames(Object raw) {
        List<String> ids = AppView.stringList(raw);
        List<String> names = new ArrayList<>();
        for (String id : ids) {
            Long tid = AppView.longVal(id);
            if (tid == null) {
                continue;
            }
            List<Map<String, Object>> rows = jdbc.queryForList(
                "select name from slx_topic where tenant_id = ? and id = ?", TENANT, tid);
            if (!rows.isEmpty() && rows.get(0).get("name") != null) {
                names.add(String.valueOf(rows.get(0).get("name")));
            }
        }
        return names;
    }

    private List<Map<String, Object>> mediaList(Object raw) {
        List<Map<String, Object>> out = new ArrayList<>();
        if (raw == null) {
            return out;
        }
        List<Object> items = new ArrayList<>();
        try {
            items = AppView.mapper().readValue(String.valueOf(raw), new com.fasterxml.jackson.core.type.TypeReference<List<Object>>() {
            });
        } catch (Exception ignored) {
            return out;
        }
        for (Object item : items) {
            String fileId = null;
            if (item instanceof Map<?, ?> m) {
                Object f = m.get("fileId") != null ? m.get("fileId") : m.get("file_id");
                fileId = f == null ? null : String.valueOf(f);
            } else if (item != null) {
                fileId = String.valueOf(item);
            }
            if (fileId == null || fileId.isBlank()) {
                continue;
            }
            Map<String, Object> media = new LinkedHashMap<>();
            media.put("fileId", fileId);
            media.put("url", fileUrlResolver.url(fileId, false));
            media.put("width", null);
            media.put("height", null);
            media.put("alt", null);
            media.put("expiresAt", null);
            out.add(media);
        }
        return out;
    }

    private List<String> imageIds(Object raw) {
        List<String> out = new ArrayList<>();
        for (Map<String, Object> m : mediaList(raw)) {
            out.add(String.valueOf(m.get("fileId")));
        }
        return out;
    }

    private boolean toggleInteraction(long userId, String action, String targetType, long targetId, String title, boolean on) {
        int exists = interactionExists(userId, action, targetType, targetId) ? 1 : 0;
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.MILLIS);
        if (on && exists == 0) {
            jdbc.update("""
                    insert into slx_app_interaction (id, tenant_id, user_id, action_type, target_type, target_id, target_title,
                        create_by, create_time, update_by, update_time)
                    values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                IdWorker.getId(), TENANT, userId, action, targetType, targetId, title, userId, now, userId, now);
            return true;
        }
        if (!on && exists > 0) {
            jdbc.update("delete from slx_app_interaction where tenant_id = ? and user_id = ? and action_type = ? and target_type = ? and target_id = ?",
                TENANT, userId, action, targetType, targetId);
            return true;
        }
        return false;
    }

    private boolean interactionExists(long userId, String action, String targetType, long targetId) {
        Integer n = jdbc.queryForObject(
            "select count(*) from slx_app_interaction where tenant_id = ? and user_id = ? and action_type = ? and target_type = ? and target_id = ?",
            Integer.class, TENANT, userId, action, targetType, targetId);
        return n != null && n > 0;
    }

    private int countFollow(long followerId, String targetType, long targetId) {
        Integer n = jdbc.queryForObject(
            "select count(*) from slx_app_follow where tenant_id = ? and follower_id = ? and target_type = ? and target_id = ?",
            Integer.class, TENANT, followerId, targetType, targetId);
        return n == null ? 0 : n;
    }

    private Map<String, Object> loadPost(long postId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_post where tenant_id = ? and id = ?", TENANT, postId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private Map<String, Object> loadPublishedTopic(long topicId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_topic where tenant_id = ? and id = ? and status = 'published'", TENANT, topicId);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private long requirePostId(String raw) {
        Long id = AppView.longVal(raw);
        if (id == null) {
            throw new ServiceException("帖子不存在或已下架", 404);
        }
        return id;
    }

    private long requireTopicId(String raw) {
        Long id = AppView.longVal(raw);
        if (id == null) {
            throw new ServiceException("话题不存在或已下架", 404);
        }
        return id;
    }

    /** 地点名形如「济宁·龙贵购物广场」时，city_code 落城市名「济宁」，便于同城流按城市命中；无分隔符时保持原值。 */
    private String resolveCityCode(String locationName) {
        String name = trimToNull(locationName);
        if (name == null) {
            return null;
        }
        for (String[] c : CITIES) {
            String city = c[0];
            if (name.equals(city) || name.startsWith(city + "·") || name.startsWith(city + " ") || name.startsWith(city + "-")) {
                return city;
            }
        }
        return name;
    }

    private String resolveCategory(Object raw) {
        String key = trimToNull(raw);
        return key == null ? null : CATEGORY.get(key.toUpperCase(Locale.ROOT)) != null
            ? CATEGORY.get(key.toUpperCase(Locale.ROOT)) : CATEGORY.get(key);
    }

    private List<String> validateTopicIds(Object raw) {
        List<String> out = new ArrayList<>();
        if (raw == null) {
            return out;
        }
        if (!(raw instanceof List<?> list)) {
            throw new ServiceException("话题参数不合法", 400);
        }
        if (list.size() > 5) {
            throw new ServiceException("最多选择 5 个话题", 400);
        }
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        for (Object item : list) {
            Long tid = AppView.longVal(item);
            if (tid == null) {
                throw new ServiceException("话题不合法", 400);
            }
            Integer n = jdbc.queryForObject(
                "select count(*) from slx_topic where tenant_id = ? and id = ? and status = 'published'",
                Integer.class, TENANT, tid);
            if (n == null || n == 0) {
                throw new ServiceException("话题不存在或已下架", 400);
            }
            seen.add(String.valueOf(tid));
        }
        out.addAll(seen);
        return out;
    }

    private List<String> validateMentions(Object raw) {
        List<String> out = new ArrayList<>();
        if (raw == null) {
            return out;
        }
        if (!(raw instanceof List<?> list)) {
            throw new ServiceException("提及用户参数不合法", 400);
        }
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        for (Object item : list) {
            Long uid = AppView.longVal(item);
            if (uid == null) {
                throw new ServiceException("提及用户不合法", 400);
            }
            Integer n = jdbc.queryForObject(
                "select count(*) from slx_app_user where tenant_id = ? and id = ?", Integer.class, TENANT, uid);
            if (n == null || n == 0) {
                throw new ServiceException("提及用户不存在", 400);
            }
            seen.add(String.valueOf(uid));
        }
        out.addAll(seen);
        return out;
    }

    private List<String> validateImages(Object raw) {
        List<String> out = new ArrayList<>();
        if (raw == null) {
            return out;
        }
        if (!(raw instanceof List<?> list)) {
            throw new ServiceException("图片参数不合法", 400);
        }
        if (list.size() > 9) {
            throw new ServiceException("最多上传 9 张图片", 400);
        }
        for (Object item : list) {
            if (item == null || String.valueOf(item).isBlank()) {
                throw new ServiceException("图片标识不合法", 400);
            }
            out.add(String.valueOf(item));
        }
        return out;
    }

    private Map<String, Object> page(List<Map<String, Object>> items, boolean hasMore, int next, int total) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("nextCursor", hasMore ? String.valueOf(next) : null);
        out.put("hasMore", hasMore);
        out.put("total", total);
        return out;
    }

    private String json(Object value) {
        try {
            return AppView.mapper().writeValueAsString(value);
        } catch (Exception e) {
            throw new ServiceException("参数序列化失败", 400);
        }
    }

    private String jsonOrNull(Object value) {
        if (value == null || (value instanceof List<?> l && l.isEmpty())) {
            return null;
        }
        return json(value);
    }

    private static LocalDateTime toLocalDateTime(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDateTime ldt) {
            return ldt;
        }
        if (value instanceof java.sql.Timestamp ts) {
            return ts.toLocalDateTime();
        }
        if (value instanceof java.util.Date d) {
            return new java.sql.Timestamp(d.getTime()).toLocalDateTime();
        }
        return null;
    }

    private static boolean userIdEquals(long userId, Object owner) {
        Long o = AppView.longVal(owner);
        return o != null && o == userId;
    }

    private static int intOrZero(Object v) {
        Integer n = AppView.intVal(v);
        return n == null ? 0 : n;
    }

    private static int normalizeLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return 20;
        }
        return Math.min(limit, 50);
    }

    private static int parseCursor(String cursor) {
        if (cursor == null || cursor.isBlank()) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(cursor.trim()));
        } catch (NumberFormatException e) {
            throw new ServiceException("游标不合法", 400);
        }
    }

    private static String trimToNull(Object value) {
        if (value == null) {
            return null;
        }
        String s = String.valueOf(value).trim();
        return s.isEmpty() ? null : s;
    }
}