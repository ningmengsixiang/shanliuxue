package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.redis.utils.RedisUtils;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * App AI 小闪服务（API-APP-AI-001..006）。
 *
 * <p>开发期走 Mock AiProvider（固定回复），不调用外部模型；总开关 slx_ai_config(ai_enabled) 关闭返回 40302；
 * 初始额度 8000 字符（slx_app_user.ai_quota_total），按输入+输出字符合计、回答完成后一次性原子扣减；
 * 额度不足返回 42210 且不落消息不扣额度；发送接口 Idempotency-Key 24h 幂等；内容过敏感词表。</p>
 */
@Service
@RequiredArgsConstructor
public class AppAiService {

    private static final String TENANT = "000000";
    private static final String IDEM_PREFIX = "shlx:app:ai:idem:";
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final JdbcTemplate jdbc;
    private final AppFileUrlResolver fileUrlResolver;

    // ---------------------------------------------------------------- AI-001

    /** API-APP-AI-001：AI 小闪首页（额度/快捷提问/推荐院校）。 */
    public Map<String, Object> home(long userId) {
        requireEnabled();
        int[] q = ensureQuota(userId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("quotaRemaining", Math.max(0, q[0] - q[1]));
        out.put("quotaTotal", q[0]);
        out.put("quickPrompts", stringListConfig("ai_quick_prompts"));
        out.put("guessedQuestions", stringListConfig("ai_guessed_questions"));
        out.put("recommendedUniversities", recommendedUniversities());
        out.put("disclaimer", disclaimer());
        out.put("enabled", true);
        return out;
    }

    // ---------------------------------------------------------------- AI-002

    /** API-APP-AI-002：AI 会话历史列表（游标分页）。 */
    public Map<String, Object> sessions(long userId, String cursor, String limitRaw) {
        requireEnabled();
        int offset = parseOffset(cursor);
        int limit = parseLimit(limitRaw, 20, 50);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_ai_session where tenant_id = ? and user_id = ? order by update_time desc, id desc limit ? offset ?",
            TENANT, userId, limit + 1, offset);
        boolean hasMore = rows.size() > limit;
        if (hasMore) {
            rows = rows.subList(0, limit);
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("sessionId", String.valueOf(r.get("id")));
            it.put("title", AppView.str(r.get("title")));
            it.put("lastMessageAt", AppView.iso(r.get("update_time")));
            Integer mc = AppView.intVal(r.get("message_count"));
            it.put("messageCount", mc == null ? 0 : mc);
            items.add(it);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("nextCursor", hasMore ? String.valueOf(offset + limit) : null);
        out.put("hasMore", hasMore);
        return out;
    }

    // ---------------------------------------------------------------- AI-003

    /** API-APP-AI-003：新建 AI 会话。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createSession(long userId, Map<String, Object> body) {
        requireEnabled();
        String title = body == null || body.get("title") == null ? "新对话" : String.valueOf(body.get("title")).trim();
        if (title.isEmpty()) {
            title = "新对话";
        }
        if (title.length() > 200) {
            throw new ServiceException("标题不超过 200 字", 400);
        }
        long id = IdWorker.getId();
        jdbc.update("insert into slx_ai_session (id, tenant_id, user_id, title, message_count, total_chars, sensitive_hit_count, create_time, update_time) "
            + "values (?, ?, ?, ?, 0, 0, 0, now(3), now(3))", id, TENANT, userId, title);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("sessionId", String.valueOf(id));
        out.put("title", title);
        out.put("createdAt", AppView.iso(LocalDateTime.now()));
        return out;
    }

    // ---------------------------------------------------------------- AI-004

    /** API-APP-AI-004：AI 会话消息列表（游标分页，返回 quotaRemaining）。 */
    public Map<String, Object> messages(long userId, String sessionIdRaw, String cursor, String limitRaw) {
        requireEnabled();
        long sessionId = requireOwnedSession(userId, sessionIdRaw);
        int offset = parseOffset(cursor);
        int limit = parseLimit(limitRaw, 50, 100);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_ai_message where tenant_id = ? and session_id = ? order by create_time asc, id asc limit ? offset ?",
            TENANT, sessionId, limit + 1, offset);
        boolean hasMore = rows.size() > limit;
        if (hasMore) {
            rows = rows.subList(0, limit);
        }
        List<Map<String, Object>> items = new ArrayList<>();
        String disc = disclaimer();
        for (Map<String, Object> r : rows) {
            items.add(messageView(r, disc, null, null));
        }
        int[] q = ensureQuota(userId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("nextCursor", hasMore ? String.valueOf(offset + limit) : null);
        out.put("hasMore", hasMore);
        out.put("quotaRemaining", Math.max(0, q[0] - q[1]));
        return out;
    }

    // ---------------------------------------------------------------- AI-005

    /** API-APP-AI-005：发送 AI 消息（服务端内容安全/原子扣额度/幂等）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> send(long userId, String sessionIdRaw, String idempotencyKey, Map<String, Object> body) {
        requireEnabled();
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.trim().length() > 128) {
            throw new ServiceException("缺少幂等键 Idempotency-Key", 400);
        }
        long sessionId = requireOwnedSession(userId, sessionIdRaw);
        String cacheKey = IDEM_PREFIX + userId + ":" + idempotencyKey.trim();
        Object cached = RedisUtils.getCacheObject(cacheKey);
        if (cached != null) {
            String[] parts = String.valueOf(cached).split(":");
            if (parts.length == 2) {
                Long um = AppView.longVal(parts[0]);
                Long am = AppView.longVal(parts[1]);
                if (um != null && am != null) {
                    return rebuildResult(userId, sessionId, um, am);
                }
            }
        }
        if (body == null) {
            throw new ServiceException("请求体不能为空", 400);
        }
        String content = body.get("content") == null ? "" : String.valueOf(body.get("content")).trim();
        if (content.isEmpty()) {
            throw new ServiceException("消息内容不能为空", 400);
        }
        if (content.length() > 2000) {
            throw new ServiceException("消息内容不超过 2000 字", 400);
        }
        String capability = body.get("capability") == null ? "TEXT" : AppView.upper(body.get("capability"));
        if (!List.of("TEXT", "PHOTO", "WRITE", "VOICE").contains(capability)) {
            throw new ServiceException("capability 不合法", 400);
        }
        Long imageFileId = null;
        if (body.get("imageFileId") != null && !String.valueOf(body.get("imageFileId")).isBlank()) {
            imageFileId = AppView.longVal(body.get("imageFileId"));
            if (imageFileId == null) {
                throw new ServiceException("imageFileId 不合法", 400);
            }
            Integer n = jdbc.queryForObject("select count(*) from slx_file where tenant_id = ? and id = ? and create_by = ? and sha256 is not null",
                Integer.class, TENANT, imageFileId, userId);
            if (n == null || n == 0) {
                throw new ServiceException("图片文件不存在或未上传完成", 400);
            }
        }
        if ("PHOTO".equals(capability) && imageFileId == null) {
            throw new ServiceException("拍照提问需提供 imageFileId", 400);
        }
        checkSensitive(content);
        int[] q = ensureQuota(userId);
        int remaining = Math.max(0, q[0] - q[1]);
        if (remaining <= 0) {
            throw new ServiceException("AI 额度已用完，可通过积分任务兑换额度", 42210);
        }
        String reply = mockReply(content, capability);
        int need = content.length() + reply.length();
        if (need > remaining) {
            throw new ServiceException("AI 额度不足（需 " + need + " 字符，剩余 " + remaining + "）", 42210);
        }
        int updated = jdbc.update("update slx_app_user set ai_quota_used = ai_quota_used + ?, update_time = now(3) "
            + "where tenant_id = ? and id = ? and ai_quota_used + ? <= ai_quota_total", need, TENANT, userId, need);
        if (updated == 0) {
            throw new ServiceException("AI 额度不足", 42210);
        }
        long userMsgId = IdWorker.getId();
        long asstMsgId = IdWorker.getId();
        jdbc.update("insert into slx_ai_message (id, tenant_id, session_id, role, content_masked, char_count, sensitive_hit, create_time, update_time) "
            + "values (?, ?, ?, 'user', ?, ?, 0, now(3), now(3))", userMsgId, TENANT, sessionId, content, content.length());
        jdbc.update("insert into slx_ai_message (id, tenant_id, session_id, role, content_masked, char_count, sensitive_hit, create_time, update_time) "
            + "values (?, ?, ?, 'assistant', ?, ?, 0, now(3), now(3))", asstMsgId, TENANT, sessionId, reply, reply.length());
        jdbc.update("update slx_ai_session set message_count = message_count + 2, total_chars = total_chars + ?, "
            + "title = case when (title is null or title = '' or title = '新对话') then ? else title end, update_time = now(3) where id = ?",
            need, snippet(content, 20), sessionId);
        RedisUtils.setCacheObject(cacheKey, userMsgId + ":" + asstMsgId, Duration.ofHours(24));
        return rebuildResult(userId, sessionId, userMsgId, asstMsgId);
    }

    // ---------------------------------------------------------------- AI-006

    /** API-APP-AI-006：删除 AI 会话（连同消息）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> deleteSession(long userId, String sessionIdRaw) {
        long sessionId = requireOwnedSession(userId, sessionIdRaw);
        jdbc.update("delete from slx_ai_message where tenant_id = ? and session_id = ?", TENANT, sessionId);
        jdbc.update("delete from slx_ai_session where tenant_id = ? and id = ? and user_id = ?", TENANT, sessionId, userId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "已删除");
        return out;
    }

    // ---------------------------------------------------------------- helpers

    private Map<String, Object> rebuildResult(long userId, long sessionId, long userMsgId, long asstMsgId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_ai_message where tenant_id = ? and id in (?, ?) order by create_time asc, id asc",
            TENANT, userMsgId, asstMsgId);
        int inputChars = 0;
        int outputChars = 0;
        for (Map<String, Object> r : rows) {
            int c = AppView.intVal(r.get("char_count")) == null ? 0 : AppView.intVal(r.get("char_count"));
            if ("user".equalsIgnoreCase(AppView.str(r.get("role")))) {
                inputChars += c;
            } else {
                outputChars += c;
            }
        }
        int[] q = ensureQuota(userId);
        int remaining = Math.max(0, q[0] - q[1]);
        String disc = disclaimer();
        List<Map<String, Object>> messages = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            boolean assistant = "assistant".equalsIgnoreCase(AppView.str(r.get("role")));
            messages.add(messageView(r, disc, assistant ? Map.of("inputChars", inputChars, "outputChars", outputChars) : null,
                assistant ? remaining : null));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("messages", messages);
        out.put("quotaRemaining", remaining);
        out.put("quotaDeducted", inputChars + outputChars);
        out.put("disclaimer", disc);
        return out;
    }

    private Map<String, Object> messageView(Map<String, Object> r, String disc, Map<String, Integer> usage, Integer quotaAfter) {
        Map<String, Object> it = new LinkedHashMap<>();
        boolean assistant = "assistant".equalsIgnoreCase(AppView.str(r.get("role")));
        it.put("messageId", String.valueOf(r.get("id")));
        it.put("sessionId", String.valueOf(r.get("session_id")));
        it.put("role", assistant ? "ASSISTANT" : "USER");
        it.put("content", AppView.str(r.get("content_masked")));
        it.put("createdAt", AppView.iso(r.get("create_time")));
        it.put("disclaimer", assistant ? disc : null);
        if (usage != null) {
            it.put("usage", usage);
        }
        if (quotaAfter != null) {
            it.put("quotaAfter", quotaAfter);
        }
        return it;
    }

    private String mockReply(String prompt, String capability) {
        String q = snippet(prompt, 40);
        if ("PHOTO".equals(capability)) {
            return "小闪（演示版）已收到你上传的图片与问题「" + q + "」。建议先核对图片中的院校/项目名称与申请轮次，再按目标专业要求准备材料；如需进一步分析，可补充目标国家与均分。";
        }
        return "小闪（演示版）已收到你的问题：「" + q + "」。建议：① 先确认目标国家、院校与专业方向；② 对照官网核对申请时间线与语言/文书要求；③ 结合自身均分与背景做冲刺/核心/保底组合。以上为演示环境固定回复，不构成录取承诺或专业建议。";
    }

    private void checkSensitive(String content) {
        List<Map<String, Object>> words = jdbc.queryForList(
            "select word from slx_sensitive_word where tenant_id = ? and (status is null or status <> 'disabled')", TENANT);
        for (Map<String, Object> w : words) {
            String word = AppView.str(w.get("word"));
            if (word != null && !word.isBlank() && content.contains(word)) {
                throw new ServiceException("内容包含敏感词，请修改后重试", 400);
            }
        }
    }

    private long requireOwnedSession(long userId, String sessionIdRaw) {
        Long id = AppView.longVal(sessionIdRaw == null ? null : sessionIdRaw.trim());
        if (id == null || id <= 0) {
            throw new ServiceException("会话不存在", 404);
        }
        Integer n = jdbc.queryForObject("select count(*) from slx_ai_session where tenant_id = ? and id = ? and user_id = ?",
            Integer.class, TENANT, id, userId);
        if (n == null || n == 0) {
            throw new ServiceException("会话不存在", 404);
        }
        return id;
    }

    private void requireEnabled() {
        if (!boolConfig("ai_enabled", true)) {
            throw new ServiceException("功能未开放", 40302);
        }
    }

    /** 返回 [total, used]；初始额度为 0 时按配置默认额度（8000）初始化。 */
    private int[] ensureQuota(long userId) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select ai_quota_total, ai_quota_used from slx_app_user where tenant_id = ? and id = ?", TENANT, userId);
        if (rows.isEmpty()) {
            throw new ServiceException("用户不存在或已注销", 401);
        }
        Integer total = AppView.intVal(rows.get(0).get("ai_quota_total"));
        Integer used = AppView.intVal(rows.get(0).get("ai_quota_used"));
        int t = total == null ? 0 : total;
        int u = used == null ? 0 : used;
        if (t <= 0) {
            Integer def = AppView.intVal(getConfig("ai_default_quota"));
            t = def == null || def <= 0 ? 8000 : def;
            jdbc.update("update slx_app_user set ai_quota_total = ?, ai_quota_used = 0, update_time = now(3) "
                + "where tenant_id = ? and id = ? and (ai_quota_total is null or ai_quota_total <= 0)", t, TENANT, userId);
            u = 0;
        }
        return new int[]{t, u};
    }

    private List<Map<String, Object>> recommendedUniversities() {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_university where tenant_id = ? and status = 'published' order by sort_weight asc, id asc limit 3", TENANT);
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> u : rows) {
            Map<String, Object> it = new LinkedHashMap<>();
            it.put("universityId", String.valueOf(u.get("id")));
            it.put("nameZh", AppView.str(u.get("cn_name")));
            it.put("nameEn", AppView.str(u.get("en_name")));
            it.put("abbreviation", AppView.str(u.get("abbreviation")));
            it.put("logoUrl", fileUrlResolver.url(u.get("logo_file_id"), false));
            it.put("country", AppView.str(u.get("country_code")));
            it.put("region", AppView.str(u.get("region_code")));
            it.put("worldRank", null);
            it.put("worldRankSource", null);
            it.put("worldRankYear", null);
            it.put("regionRank", null);
            it.put("regionRankSource", null);
            it.put("regionRankYear", null);
            out.add(it);
        }
        return out;
    }

    private String disclaimer() {
        Object raw = getConfig("ai_disclaimer");
        if (raw == null) {
            return "以上内容由 AI 生成，仅供参考，不构成录取承诺或专业建议。";
        }
        String s = String.valueOf(raw).trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    private List<String> stringListConfig(String key) {
        Object raw = getConfig(key);
        return raw == null ? new ArrayList<>() : AppView.stringList(raw);
    }

    private boolean boolConfig(String key, boolean def) {
        Object raw = getConfig(key);
        if (raw == null) {
            return def;
        }
        return Boolean.parseBoolean(String.valueOf(raw).trim());
    }

    private Object getConfig(String key) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select config_value from slx_ai_config where tenant_id = ? and config_key = ? order by id desc limit 1", TENANT, key);
        if (rows.isEmpty()) {
            return null;
        }
        Object v = rows.get(0).get("config_value");
        if (v == null) {
            return null;
        }
        String s = String.valueOf(v).trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            return s.substring(1, s.length() - 1);
        }
        return v;
    }

    private static String snippet(String text, int max) {
        if (text == null) {
            return "";
        }
        String t = text.replaceAll("\\s+", " ").trim();
        return t.length() <= max ? t : t.substring(0, max) + "…";
    }

    private static int parseOffset(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        Integer n = AppView.intVal(raw);
        if (n == null || n < 0) {
            throw new ServiceException("cursor 不合法", 400);
        }
        return n;
    }

    private static int parseLimit(String raw, int def, int max) {
        if (raw == null || raw.isBlank()) {
            return def;
        }
        Integer n = AppView.intVal(raw);
        if (n == null || n < 1) {
            throw new ServiceException("limit 不合法", 400);
        }
        return Math.min(n, max);
    }
}
