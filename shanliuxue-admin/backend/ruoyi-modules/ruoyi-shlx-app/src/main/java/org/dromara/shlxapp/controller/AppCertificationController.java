package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppMeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 学生实名认证接口（API-APP-CERT-001 / 002 / 003）。
 */
@RestController
@RequestMapping("/app/certifications/student")
@RequiredArgsConstructor
public class AppCertificationController {

    private final AppMeService meService;

    /** API-APP-CERT-001 学生实名认证状态。 */
    @GetMapping
    public R<Map<String, Object>> status(HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(meService.certificationStatus(userId));
    }

    /** API-APP-CERT-002 提交学生实名认证（Idempotency-Key 请求头必填）。 */
    @PostMapping
    public R<Map<String, Object>> submit(@RequestHeader(value = "Idempotency-Key", required = false) String idemKey,
                                         @RequestBody Map<String, Object> body,
                                         HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(meService.submitCertification(userId, idemKey, body));
    }

    /** API-APP-CERT-003 身份证 OCR 预填（未接入供应商时返回明确错误，客户端走手填）。 */
    @PostMapping("/ocr")
    public R<Map<String, Object>> ocr(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(meService.ocr(userId, body));
    }
}