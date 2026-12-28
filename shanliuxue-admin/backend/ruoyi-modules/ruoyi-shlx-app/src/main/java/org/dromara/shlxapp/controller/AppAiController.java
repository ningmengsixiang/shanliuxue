package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppAiService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App AI 小闪接口（API-APP-AI-001..006）。
 */
@RestController
@RequiredArgsConstructor
public class AppAiController {

    private final AppAiService aiService;

    @GetMapping("/app/ai/home")
    public R<Map<String, Object>> home(HttpServletRequest request) {
        return R.ok(aiService.home(AppAuth.requireUserId(request)));
    }

    @GetMapping("/app/ai/sessions")
    public R<Map<String, Object>> sessions(@RequestParam(required = false) String cursor,
                                           @RequestParam(required = false) String limit,
                                           HttpServletRequest request) {
        return R.ok(aiService.sessions(AppAuth.requireUserId(request), cursor, limit));
    }

    @PostMapping("/app/ai/sessions")
    public R<Map<String, Object>> createSession(@RequestBody(required = false) Map<String, Object> body,
                                                HttpServletRequest request) {
        return R.ok(aiService.createSession(AppAuth.requireUserId(request), body));
    }

    @GetMapping("/app/ai/sessions/{sessionId}/messages")
    public R<Map<String, Object>> messages(@PathVariable String sessionId,
                                           @RequestParam(required = false) String cursor,
                                           @RequestParam(required = false) String limit,
                                           HttpServletRequest request) {
        return R.ok(aiService.messages(AppAuth.requireUserId(request), sessionId, cursor, limit));
    }

    @PostMapping("/app/ai/sessions/{sessionId}/messages")
    public R<Map<String, Object>> send(@PathVariable String sessionId,
                                       @RequestBody(required = false) Map<String, Object> body,
                                       HttpServletRequest request) {
        return R.ok(aiService.send(AppAuth.requireUserId(request), sessionId, request.getHeader("Idempotency-Key"), body));
    }

    @DeleteMapping("/app/ai/sessions/{sessionId}")
    public R<Map<String, Object>> deleteSession(@PathVariable String sessionId, HttpServletRequest request) {
        return R.ok(aiService.deleteSession(AppAuth.requireUserId(request), sessionId));
    }
}
