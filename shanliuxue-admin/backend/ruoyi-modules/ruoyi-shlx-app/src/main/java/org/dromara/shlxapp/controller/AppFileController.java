package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppFileService;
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
 * App 文件上传（API-002-app 2.0.0）：API-APP-FILE-001 / API-APP-FILE-002，
 * 以及 uploadUrl / 私有签名 URL 指向的 `/app/files/{fileId}/content` 直传与读取端点（由签名/公开属性自行鉴权）。
 */
@RestController
@RequestMapping("/app/files")
@RequiredArgsConstructor
public class AppFileController {

    private final AppFileService fileService;

    /** API-APP-FILE-001 获取短时签名上传 URL。 */
    @PostMapping("/upload-url")
    public R<Map<String, Object>> uploadUrl(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(fileService.createUploadTicket(userId, body));
    }

    /** API-APP-FILE-002 确认文件上传完成。 */
    @PostMapping("/{fileId}/complete")
    public R<Map<String, Object>> complete(@PathVariable String fileId,
                                           @RequestBody(required = false) Map<String, Object> body,
                                           HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(fileService.complete(userId, fileId, body == null ? Map.of() : body));
    }

    /** 签名直传目标（uploadUrl）：PUT 原始字节。 */
    @PutMapping("/{fileId}/content")
    public R<Map<String, Object>> putContent(@PathVariable String fileId,
                                             @RequestParam(required = false) Long expires,
                                             @RequestParam(required = false) String sig,
                                             @RequestHeader(value = "Content-Type", required = false) String contentType,
                                             HttpServletRequest request) throws IOException {
        return R.ok(fileService.putContent(fileId, expires, sig, contentType, request.getInputStream()));
    }

    /** 读取文件：公开文件直读；私有文件需短时签名（expires + sig）。 */
    @GetMapping("/{fileId}/content")
    public void getContent(@PathVariable String fileId,
                           @RequestParam(required = false) Long expires,
                           @RequestParam(required = false) String sig,
                           @RequestParam(required = false) String wm,
                           HttpServletResponse response) {
        fileService.getContent(fileId, expires, sig, wm, response);
    }
}