package org.dromara.shlxapp.service;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.shlxapp.support.AppView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * App 翻译服务（API-APP-TRANS-001..006）。
 *
 * <p>开发期走 Mock TranslateProvider / OcrProvider（固定译文/固定 OCR 原文，不调用第三方）；首期仅中英互译；
 * 文本上限 2000 字（超长 42901）；历史服务端保留 30 天（expire_at = 创建 + 30 天），支持时间筛选/单删/清空。</p>
 */
@Service
@RequiredArgsConstructor
public class AppTranslationService {

    private static final String TENANT = "000000";
    private static final int RETAIN_DAYS = 30;
    private static final int TEXT_MAX = 2000;

    private final JdbcTemplate jdbc;

    // ---------------------------------------------------------------- TRANS-001

    /** API-APP-TRANS-001：翻译语言/场景配置。 */
    public Map<String, Object> config() {
        List<Map<String, Object>> languages = new ArrayList<>();
        languages.add(lang("zh", "中文"));
        languages.add(lang("en", "英文"));
        List<Map<String, Object>> pairs = new ArrayList<>();
        pairs.add(pair("zh", "en"));
        pairs.add(pair("en", "zh"));
        List<Map<String, Object>> scenes = new ArrayList<>();
        scenes.add(scene("GENERAL", "通用"));
        scenes.add(scene("APPLICATION", "留学申请"));
        scenes.add(scene("DOCUMENT", "证件文书"));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("languages", languages);
        out.put("pairs", pairs);
        out.put("scenes", scenes);
        out.put("textMaxLength", TEXT_MAX);
        return out;
    }

    // ---------------------------------------------------------------- TRANS-002

    /** API-APP-TRANS-002：文本翻译。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> translateText(long userId, Map<String, Object> body) {
        if (body == null) {
            throw new ServiceException("请求体不能为空", 400);
        }
        String text = body.get("text") == null ? "" : String.valueOf(body.get("text")).trim();
        if (text.isEmpty()) {
            throw new ServiceException("翻译文本不能为空", 400);
        }
        if (text.length() > TEXT_MAX) {
            throw new ServiceException("翻译文本超过上限 " + TEXT_MAX + " 字", 42901);
        }
        String target = AppView.upper(body.get("targetLang"));
        if (!"ZH".equals(target) && !"EN".equals(target)) {
            throw new ServiceException("targetLang 仅支持 zh/en", 400);
        }
        target = target.toLowerCase();
        String sourceRaw = body.get("sourceLang") == null ? "auto" : String.valueOf(body.get("sourceLang")).trim().toLowerCase();
        if (!List.of("auto", "zh", "en").contains(sourceRaw)) {
            throw new ServiceException("sourceLang 仅支持 auto/zh/en", 400);
        }
        String scene = normalizeScene(body.get("scene"));
        String detected = containsCjk(text) ? "zh" : "en";
        String source;
        if ("auto".equals(sourceRaw)) {
            source = detected.equals(target) ? ("zh".equals(target) ? "en" : "zh") : detected;
        } else {
            source = sourceRaw;
            if (source.equals(target)) {
                throw new ServiceException("源语言与目标语言不能相同", 400);
            }
        }
        String translated = mockTranslate(text, source, target, scene);
        return saveHistory(userId, text, translated, source, target, "auto".equals(sourceRaw) ? detected : source, scene, "TEXT", null);
    }

    // ---------------------------------------------------------------- TRANS-003

    /** API-APP-TRANS-003：图片 OCR 翻译（FILE-001 上传取 fileId）。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> translateOcr(long userId, Map<String, Object> body) {
        if (body == null) {
            throw new ServiceException("请求体不能为空", 400);
        }
        Long fileId = AppView.longVal(body.get("fileId"));
        if (fileId == null || fileId <= 0) {
            throw new ServiceException("缺少图片 fileId", 400);
        }
        Integer n = jdbc.queryForObject(
            "select count(*) from slx_file where tenant_id = ? and id = ? and create_by = ? and sha256 is not null",
            Integer.class, TENANT, fileId, userId);
        if (n == null || n == 0) {
            throw new ServiceException("图片文件不存在或未上传完成", 400);
        }
        String target = AppView.upper(body.get("targetLang"));
        if (!"ZH".equals(target) && !"EN".equals(target)) {
            throw new ServiceException("targetLang 仅支持 zh/en", 400);
        }
        target = target.toLowerCase();
        String sourceRaw = body.get("sourceLang") == null ? "auto" : String.valueOf(body.get("sourceLang")).trim().toLowerCase();
        if (!List.of("auto", "zh", "en").contains(sourceRaw)) {
            throw new ServiceException("sourceLang 仅支持 auto/zh/en", 400);
        }
        String scene = normalizeScene(body.get("scene"));
        // Mock OcrProvider：固定识别结果（演示环境）
        String recognized = "This is a sample OCR text for application documents.";
        String detected = "en";
        String source;
        if ("auto".equals(sourceRaw)) {
            source = detected.equals(target) ? "zh" : detected;
        } else {
            source = sourceRaw;
            if (source.equals(target)) {
                throw new ServiceException("源语言与目标语言不能相同", 400);
            }
        }
        String translated = mockTranslate(recognized, source, target, scene);
        return saveHistory(userId, recognized, translated, source, target, "auto".equals(sourceRaw) ? detected : source, scene, "OCR", fileId);
    }

    // ---------------------------------------------------------------- TRANS-004

    /** API-APP-TRANS-004：翻译历史（30 天保留 + 时间筛选 + 游标分页）。 */
    public Map<String, Object> history(long userId, String range, String cursor, String limitRaw) {
        int offset = parseOffset(cursor);
        int limit = parseLimit(limitRaw);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime since = rangeSince(range, now);
        StringBuilder where = new StringBuilder("where tenant_id = ? and user_id = ? and (expire_at is null or expire_at > ?)");
        List<Object> args = new ArrayList<>();
        args.add(TENANT);
        args.add(userId);
        args.add(now);
        if (since != null) {
            where.append(" and create_time >= ?");
            args.add(since);
        }
        Integer total = jdbc.queryForObject("select count(*) from slx_app_translation_history " + where, Integer.class, args.toArray());
        List<Object> qargs = new ArrayList<>(args);
        qargs.add(limit + 1);
        qargs.add(offset);
        List<Map<String, Object>> rows = jdbc.queryForList(
            "select * from slx_app_translation_history " + where + " order by create_time desc, id desc limit ? offset ?", qargs.toArray());
        boolean hasMore = rows.size() > limit;
        if (hasMore) {
            rows = rows.subList(0, limit);
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Map<String, Object> r : rows) {
            items.add(view(r));
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("nextCursor", hasMore ? String.valueOf(offset + limit) : null);
        out.put("hasMore", hasMore);
        out.put("total", total == null ? 0 : total);
        return out;
    }

    // ---------------------------------------------------------------- TRANS-005

    /** API-APP-TRANS-005：删除单条翻译历史。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> deleteOne(long userId, String translationIdRaw) {
        Long id = AppView.longVal(translationIdRaw == null ? null : translationIdRaw.trim());
        if (id == null || id <= 0) {
            throw new ServiceException("翻译记录不存在", 404);
        }
        int n = jdbc.update("delete from slx_app_translation_history where tenant_id = ? and id = ? and user_id = ?", TENANT, id, userId);
        if (n == 0) {
            throw new ServiceException("翻译记录不存在", 404);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "已删除");
        return out;
    }

    // ---------------------------------------------------------------- TRANS-006

    /** API-APP-TRANS-006：清空翻译历史。 */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> clear(long userId) {
        int n = jdbc.update("delete from slx_app_translation_history where tenant_id = ? and user_id = ?", TENANT, userId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("success", true);
        out.put("message", "已清空 " + n + " 条记录");
        return out;
    }

    // ---------------------------------------------------------------- helpers

    private Map<String, Object> saveHistory(long userId, String sourceText, String translatedText, String sourceLang, String targetLang,
                                            String detectedLang, String scene, String sourceType, Long ocrFileId) {
        long id = IdWorker.getId();
        LocalDateTime now = LocalDateTime.now();
        jdbc.update("insert into slx_app_translation_history (id, tenant_id, user_id, source_text, translated_text, source_lang, target_lang, detected_lang, "
                + "scene, source_type, ocr_file_id, expire_at, create_time, update_time) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            id, TENANT, userId, sourceText, translatedText, sourceLang, targetLang, detectedLang, scene, sourceType, ocrFileId,
            now.plusDays(RETAIN_DAYS), now, now);
        List<Map<String, Object>> rows = jdbc.queryForList("select * from slx_app_translation_history where tenant_id = ? and id = ?", TENANT, id);
        return view(rows.get(0));
    }

    private Map<String, Object> view(Map<String, Object> r) {
        Map<String, Object> it = new LinkedHashMap<>();
        it.put("translationId", String.valueOf(r.get("id")));
        it.put("sourceText", AppView.str(r.get("source_text")));
        it.put("translatedText", AppView.str(r.get("translated_text")));
        it.put("sourceLang", AppView.str(r.get("source_lang")));
        it.put("targetLang", AppView.str(r.get("target_lang")));
        it.put("detectedLang", AppView.str(r.get("detected_lang")));
        it.put("scene", AppView.str(r.get("scene")));
        it.put("createdAt", AppView.iso(r.get("create_time")));
        it.put("canSpeak", false);
        return it;
    }

    private String mockTranslate(String text, String source, String target, String scene) {
        // Mock TranslateProvider：常见短语词典 + 固定模板译文（演示环境，不调用第三方）
        if ("zh".equals(source) && "en".equals(target)) {
            String t = text.trim();
            switch (t) {
                case "你好": return "Hello";
                case "谢谢": return "Thank you";
                case "我想申请留学": return "I want to apply to study abroad";
                case "请帮我检查个人陈述": return "Please help me review my personal statement";
                default: break;
            }
            return "[Mock EN] " + text;
        }
        if ("en".equals(source) && "zh".equals(target)) {
            String t = text.trim();
            switch (t.toLowerCase()) {
                case "hello": return "你好";
                case "thank you": return "谢谢";
                case "i want to apply to study abroad": return "我想申请留学";
                case "this is a sample ocr text for application documents.": return "这是一段用于申请文书的示例 OCR 文本。";
                default: break;
            }
            return "[Mock ZH] " + text;
        }
        return text;
    }

    private static boolean containsCjk(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0x4E00 && c <= 0x9FFF) {
                return true;
            }
        }
        return false;
    }

    private static String normalizeScene(Object raw) {
        if (raw == null || String.valueOf(raw).isBlank()) {
            return "GENERAL";
        }
        String s = AppView.upper(raw);
        if (!List.of("GENERAL", "APPLICATION", "DOCUMENT").contains(s)) {
            throw new ServiceException("scene 不合法", 400);
        }
        return s;
    }

    private static LocalDateTime rangeSince(String range, LocalDateTime now) {
        if (range == null || range.isBlank()) {
            return null;
        }
        String r = range.trim().toLowerCase();
        if ("3d".equals(r) || "近3天".equals(r) || "3".equals(r)) {
            return now.minusDays(3);
        }
        if ("7d".equals(r) || "近7天".equals(r) || "7".equals(r)) {
            return now.minusDays(7);
        }
        if ("30d".equals(r) || "近30天".equals(r) || "30".equals(r) || "all".equals(r)) {
            return null;
        }
        throw new ServiceException("range 不合法", 400);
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

    private static int parseLimit(String raw) {
        if (raw == null || raw.isBlank()) {
            return 20;
        }
        Integer n = AppView.intVal(raw);
        if (n == null || n < 1) {
            throw new ServiceException("limit 不合法", 400);
        }
        return Math.min(n, 50);
    }

    private static Map<String, Object> lang(String code, String name) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("code", code);
        m.put("name", name);
        return m;
    }

    private static Map<String, Object> pair(String from, String to) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("from", from);
        m.put("to", to);
        return m;
    }

    private static Map<String, Object> scene(String code, String name) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("code", code);
        m.put("name", name);
        return m;
    }
}
