package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppTranslationService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 翻译接口（API-APP-TRANS-001..006）。
 */
@RestController
@RequiredArgsConstructor
public class AppTranslationController {

    private final AppTranslationService translationService;

    @GetMapping("/app/translations/config")
    public R<Map<String, Object>> config(HttpServletRequest request) {
        AppAuth.requireUserId(request);
        return R.ok(translationService.config());
    }

    @PostMapping("/app/translations")
    public R<Map<String, Object>> translate(@RequestBody(required = false) Map<String, Object> body, HttpServletRequest request) {
        return R.ok(translationService.translateText(AppAuth.requireUserId(request), body));
    }

    @PostMapping("/app/translations/ocr")
    public R<Map<String, Object>> ocr(@RequestBody(required = false) Map<String, Object> body, HttpServletRequest request) {
        return R.ok(translationService.translateOcr(AppAuth.requireUserId(request), body));
    }

    @GetMapping("/app/translations/history")
    public R<Map<String, Object>> history(@RequestParam(required = false) String range,
                                          @RequestParam(required = false) String cursor,
                                          @RequestParam(required = false) String limit,
                                          HttpServletRequest request) {
        return R.ok(translationService.history(AppAuth.requireUserId(request), range, cursor, limit));
    }

    @DeleteMapping("/app/translations/{translationId}")
    public R<Map<String, Object>> deleteOne(@PathVariable String translationId, HttpServletRequest request) {
        return R.ok(translationService.deleteOne(AppAuth.requireUserId(request), translationId));
    }

    @DeleteMapping("/app/translations/history")
    public R<Map<String, Object>> clear(HttpServletRequest request) {
        return R.ok(translationService.clear(AppAuth.requireUserId(request)));
    }
}
