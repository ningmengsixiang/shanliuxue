package org.dromara.system.service;

import jakarta.annotation.PostConstruct;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.Locale;

/**
 * 闪留学-文件本地签名存储（App 与管理端共用）。
 *
 * <p>本机环境未部署对象存储（sys_oss_config 指向的 MinIO 127.0.0.1:9000 未运行），
 * 因此用「本地磁盘 + HMAC-SHA256 短时签名 URL」承载签名直传（PUT）与签名读取（GET），
 * 接口契约（FILE-001 上传凭证 / FILE-002 完成确认 / API-FILE-UPLOAD-TOKEN / API-FILE-PREVIEW）
 * 语义不变；若后续接入真实 OSS，只需替换本类的 URL 生成与读写实现。</p>
 *
 * <p>签名串：{@code METHOD|fileId|expires}，Hex(HMAC-SHA256(sign-secret))；过期或签名不符一律拒绝。</p>
 */
@Component
public class ShlxFileStorage {

    private static final ZoneOffset CN = ZoneOffset.ofHours(8);
    private static final String HMAC = "HmacSHA256";

    @Value("${shlx.file.storage-dir:./data/shlx-files}")
    private String storageDir;

    @Value("${shlx.file.base-url:http://127.0.0.1:8086}")
    private String baseUrl;

    @Value("${shlx.file.upload-expire-seconds:600}")
    private long uploadExpireSeconds;

    @Value("${shlx.file.preview-expire-seconds:300}")
    private long previewExpireSeconds;

    @Value("${shlx.file.sign-secret:shanliuxue-dev-file-sign-secret-2026}")
    private String signSecret;

    @PostConstruct
    void init() {
        try {
            Files.createDirectories(root());
        } catch (IOException e) {
            throw new IllegalStateException("无法创建文件存储目录：" + storageDir, e);
        }
    }

    public Path root() {
        return Paths.get(storageDir).toAbsolutePath().normalize();
    }

    public String baseUrl() {
        String b = baseUrl == null ? "" : baseUrl.trim();
        while (b.endsWith("/")) {
            b = b.substring(0, b.length() - 1);
        }
        return b;
    }

    public long uploadExpireSeconds() {
        return uploadExpireSeconds;
    }

    public long previewExpireSeconds() {
        return previewExpireSeconds;
    }

    // ---------------------------------------------------------------- 签名

    public long expiresAtEpoch(long ttlSeconds) {
        return Instant.now().getEpochSecond() + ttlSeconds;
    }

    public String isoFromEpoch(long epochSeconds) {
        return Instant.ofEpochSecond(epochSeconds).atOffset(CN).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    public String sign(String fileId, String method, long expires) {
        try {
            Mac mac = Mac.getInstance(HMAC);
            mac.init(new SecretKeySpec(signSecret.getBytes(StandardCharsets.UTF_8), HMAC));
            byte[] out = mac.doFinal((method.toUpperCase(Locale.ROOT) + "|" + fileId + "|" + expires)
                .getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(out);
        } catch (Exception e) {
            throw new IllegalStateException("文件签名失败", e);
        }
    }

    public boolean verify(String fileId, String method, Long expires, String sig) {
        if (expires == null || sig == null || sig.isBlank()) {
            return false;
        }
        if (expires < Instant.now().getEpochSecond()) {
            return false;
        }
        String expect = sign(fileId, method, expires);
        return MessageDigest.isEqual(expect.getBytes(StandardCharsets.UTF_8),
            sig.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8));
    }

    /** 签名上传 URL（PUT）；declaredSha256 非空时作为查询参数带给上传端点做校验和核对。 */
    public String uploadUrl(String pathPrefix, long fileId, String declaredSha256) {
        long exp = expiresAtEpoch(uploadExpireSeconds);
        StringBuilder sb = new StringBuilder(baseUrl())
            .append(pathPrefix).append('/').append(fileId).append("/content?expires=").append(exp)
            .append("&sig=").append(sign(String.valueOf(fileId), "PUT", exp));
        if (declaredSha256 != null && !declaredSha256.isBlank()) {
            sb.append("&sha256=").append(declaredSha256.trim().toLowerCase(Locale.ROOT));
        }
        return sb.toString();
    }

    /** 公开读取 URL（非私有且已上传完成的文件）。 */
    public String publicUrl(String pathPrefix, long fileId) {
        return baseUrl() + pathPrefix + "/" + fileId + "/content";
    }

    /** 短时签名读取 URL（GET）；watermark 非空时带 wm 参数，图片类文件读取时实时叠加水印。 */
    public String signedUrl(String pathPrefix, long fileId, long ttlSeconds, String watermark) {
        long exp = expiresAtEpoch(ttlSeconds);
        String url = baseUrl() + pathPrefix + "/" + fileId + "/content?expires=" + exp
            + "&sig=" + sign(String.valueOf(fileId), "GET", exp);
        if (watermark != null && !watermark.isBlank()) {
            url += "&wm=" + URLEncoder.encode(watermark, StandardCharsets.UTF_8);
        }
        return url;
    }

    // ---------------------------------------------------------------- 存储

    /** 逻辑存储键：{biz}/{yyyyMMdd}/{fileId}。 */
    public String logicalKey(String biz, long fileId) {
        String b = (biz == null || biz.isBlank() ? "misc" : biz.trim().toLowerCase(Locale.ROOT))
            .replaceAll("[^a-z0-9_\\-]", "_");
        if (b.length() > 30) {
            b = b.substring(0, 30);
        }
        return b + "/" + LocalDate.now(CN).format(DateTimeFormatter.BASIC_ISO_DATE) + "/" + fileId;
    }

    public Path path(String ossKey) {
        if (ossKey == null || ossKey.isBlank()) {
            throw new ServiceException("文件存储键为空", 500);
        }
        Path p = root().resolve(ossKey).normalize();
        if (!p.startsWith(root())) {
            throw new ServiceException("非法文件存储键", 40002);
        }
        return p;
    }

    public record Stored(long size, String sha256) {
    }

    /**
     * 把输入流写入逻辑键对应路径：边写边算 SHA-256 并计数；超过 maxBytes 立即中止并清理临时文件。
     */
    public Stored store(String ossKey, InputStream in, long maxBytes) {
        Path target = path(ossKey);
        Path tmpDir = root().resolve(".tmp");
        Path tmp = null;
        try {
            Files.createDirectories(tmpDir);
            Files.createDirectories(target.getParent());
            tmp = Files.createTempFile(tmpDir, "up-", ".part");
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            long total = 0;
            byte[] buf = new byte[64 * 1024];
            try (OutputStream out = Files.newOutputStream(tmp)) {
                int n;
                while ((n = in.read(buf)) != -1) {
                    total += n;
                    if (total > maxBytes) {
                        throw new ServiceException("文件大小超过声明（" + maxBytes + " 字节）", 40002);
                    }
                    md.update(buf, 0, n);
                    out.write(buf, 0, n);
                }
            }
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            tmp = null;
            return new Stored(total, HexFormat.of().formatHex(md.digest()));
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("文件写入失败", 500);
        } finally {
            if (tmp != null) {
                try {
                    Files.deleteIfExists(tmp);
                } catch (IOException ignored) {
                    // ignore
                }
            }
        }
    }

    public boolean exists(String ossKey) {
        return Files.isRegularFile(path(ossKey));
    }

    public byte[] readAll(String ossKey) {
        try {
            return Files.readAllBytes(path(ossKey));
        } catch (IOException e) {
            throw new ServiceException("文件不存在或不可读", 40401);
        }
    }

    public void delete(String ossKey) {
        try {
            Files.deleteIfExists(path(ossKey));
        } catch (IOException ignored) {
            // ignore
        }
    }

    // ---------------------------------------------------------------- 水印

    /**
     * 图片类文件实时叠加斜向平铺水印（当前登录人姓名 + 时间）；非图片或无法解码时原样返回。
     */
    public byte[] watermarkIfImage(byte[] bytes, String mime, String text) {
        if (bytes == null || text == null || text.isBlank() || mime == null) {
            return bytes;
        }
        String m = mime.toLowerCase(Locale.ROOT);
        if (!m.startsWith("image/") || m.contains("webp") || m.contains("gif")) {
            return bytes;
        }
        try {
            BufferedImage src = ImageIO.read(new ByteArrayInputStream(bytes));
            if (src == null) {
                return bytes;
            }
            boolean alpha = src.getColorModel().hasAlpha();
            BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(),
                alpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
            Graphics2D g = out.createGraphics();
            g.drawImage(src, 0, 0, null);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = src.getWidth();
            int h = src.getHeight();
            int fontSize = Math.max(14, Math.min(w, h) / 22);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f));
            g.setColor(Color.DARK_GRAY);
            AffineTransform origin = g.getTransform();
            g.rotate(Math.toRadians(-24), w / 2.0, h / 2.0);
            FontMetrics fm = g.getFontMetrics();
            int tw = fm.stringWidth(text);
            int stepX = Math.max(1, tw + fontSize * 3);
            int stepY = fontSize * 5;
            for (int y = -h; y < h * 2; y += stepY) {
                for (int x = -w; x < w * 2; x += stepX) {
                    g.drawString(text, x, y);
                }
            }
            g.setTransform(origin);
            g.dispose();
            String fmt = m.contains("png") ? "png" : "jpg";
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            if (!ImageIO.write(out, fmt, bos)) {
                return bytes;
            }
            return bos.toByteArray();
        } catch (Exception e) {
            return bytes;
        }
    }
}