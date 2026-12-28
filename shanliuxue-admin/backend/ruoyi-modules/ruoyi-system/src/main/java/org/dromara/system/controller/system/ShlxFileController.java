package org.dromara.system.controller.system;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.log.annotation.Log;
import org.dromara.common.log.enums.BusinessType;
import org.dromara.system.service.ShlxFileService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Map;

/**
 * 闪留学管理端-文件接口（API-001-FIELDS-004 §2.13 / §3.42–3.43）：
 * API-FILE-UPLOAD-TOKEN（POST /shlx/files/upload-token，登录即可）、
 * API-FILE-PREVIEW（GET /shlx/files/{id}/preview，登录即可；私有文件需 X-Sensitive-Token）。
 *
 * <p>另承载 uploadUrl / previewUrl 指向的签名直传（PUT）与签名读取（GET）端点
 * `/shlx/files/{id}/content`：该路径已在 security.excludes 排除管理端登录拦截，由 HMAC 短时签名自行鉴权。</p>
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/shlx/files")
public class ShlxFileController {

    private final ShlxFileService service;

    /** API-FILE-UPLOAD-TOKEN 获取文件直传凭证。 */
    @Log(title = "文件直传凭证", businessType = BusinessType.INSERT)
    @PostMapping("/upload-token")
    public R<Map<String, Object>> uploadToken(@RequestBody Map<String, Object> body) {
        return R.ok(service.createUploadToken(body));
    }

    /** API-FILE-PREVIEW 生成带水印的预览地址（私有文件需 X-Sensitive-Token）。 */
    @GetMapping("/{id}/preview")
    public R<Map<String, Object>> preview(@PathVariable String id,
                                          @RequestHeader(value = "X-Sensitive-Token", required = false) String sensitiveToken,
                                          HttpServletRequest request) {
        return R.ok(service.preview(id, sensitiveToken, clientIp(request)));
    }

    /** 签名直传目标（uploadUrl）：PUT 原始字节。 */
    @PutMapping("/{id}/content")
    public R<Map<String, Object>> putContent(@PathVariable String id,
                                             @RequestParam(required = false) Long expires,
                                             @RequestParam(required = false) String sig,
                                             @RequestParam(value = "sha256", required = false) String sha256,
                                             @RequestHeader(value = "Content-Type", required = false) String contentType,
                                             HttpServletRequest request) throws IOException {
        return R.ok(service.putContent(id, expires, sig, sha256, contentType, request.getInputStream()));
    }

    /** 签名读取目标（previewUrl）：GET 原始字节（wm 非空时图片实时叠加水印）。 */
    @GetMapping("/{id}/content")
    public void getContent(@PathVariable String id,
                           @RequestParam(required = false) Long expires,
                           @RequestParam(required = false) String sig,
                           @RequestParam(required = false) String wm,
                           HttpServletResponse response) {
        service.getContent(id, expires, sig, wm, response);
    }

    private static String clientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isBlank()) {
            int i = ip.indexOf(',');
            return (i > 0 ? ip.substring(0, i) : ip).trim();
        }
        return request.getRemoteAddr();
    }
}