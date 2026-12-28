package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppLegalService;
import org.dromara.shlxapp.support.AppView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 协议接口：API-APP-LEGAL-001/002/003。
 */
@RestController
@RequestMapping("/app/agreements")
@RequiredArgsConstructor
public class AppAgreementController {

    private final AppLegalService legalService;

    /** API-APP-LEGAL-001 当前生效协议列表。 */
    @GetMapping
    public R<Map<String, Object>> list() {
        return R.ok(legalService.listAgreements());
    }

    /** API-APP-LEGAL-002 协议详情。 */
    @GetMapping("/{agreementCode}")
    public R<Map<String, Object>> detail(@PathVariable("agreementCode") String agreementCode) {
        return R.ok(legalService.agreementDetail(agreementCode));
    }

    /** API-APP-LEGAL-003 记录协议同意（登录态）。 */
    @PostMapping("/consents")
    public R<Map<String, Object>> consents(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank()) {
            ip = request.getRemoteAddr();
        }
        return R.ok(legalService.recordConsents(userId, AppView.stringList(body.get("agreementVersionIds")), ip,
            request.getHeader("User-Agent")));
    }
}