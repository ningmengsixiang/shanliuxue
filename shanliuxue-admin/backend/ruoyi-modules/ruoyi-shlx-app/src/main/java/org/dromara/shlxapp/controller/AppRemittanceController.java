package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppRemittanceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 汇款（凭证模式）接口（API-APP-REMIT-001..004）。
 */
@RestController
@RequiredArgsConstructor
public class AppRemittanceController {

    private final AppRemittanceService remittanceService;

    /** API-APP-REMIT-001 汇款指引/收款账户（无启用默认账户 → 40401）。 */
    @GetMapping("/app/remittance/overview")
    public R<Map<String, Object>> overview(HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(remittanceService.overview(userId));
    }

    /** API-APP-REMIT-002 提交汇款凭证。 */
    @PostMapping("/app/remittance/records")
    public R<Map<String, Object>> create(@RequestBody(required = false) Map<String, Object> body,
                                         HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        String idemKey = request.getHeader("Idempotency-Key");
        return R.ok(remittanceService.create(userId, idemKey, body));
    }

    /** API-APP-REMIT-003 我的汇款记录。 */
    @GetMapping("/app/remittance/records")
    public R<Map<String, Object>> list(@RequestParam(required = false) String range,
                                       @RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) String limit,
                                       HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(remittanceService.list(userId, range, cursor, limit));
    }

    /** API-APP-REMIT-004 汇款记录详情。 */
    @GetMapping("/app/remittance/records/{recordId}")
    public R<Map<String, Object>> detail(@PathVariable String recordId, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(remittanceService.detail(userId, recordId));
    }
}