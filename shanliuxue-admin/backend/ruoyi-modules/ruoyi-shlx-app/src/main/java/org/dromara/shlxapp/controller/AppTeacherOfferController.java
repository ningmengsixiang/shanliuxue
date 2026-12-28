package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppTeacherService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 老师端「offer 墙」接口（API-002 TCH 域 API-APP-TCH-008..010，需已认证老师）。
 */
@RestController
@RequestMapping("/app/teacher/offers")
@RequiredArgsConstructor
public class AppTeacherOfferController {

    private final AppTeacherService teacherService;

    /** API-APP-TCH-008 老师 offer 墙（含审核状态）。 */
    @GetMapping
    public R<Map<String, Object>> list(@RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) Integer limit,
                                       HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(teacherService.offers(userId, cursor, limit));
    }

    /** API-APP-TCH-009 上传 offer 墙条目（送审）。 */
    @PostMapping
    public R<Map<String, Object>> create(@RequestBody(required = false) Map<String, Object> body,
                                         HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(teacherService.createOffer(userId, body == null ? Map.of() : body));
    }

    /** API-APP-TCH-010 删除自己的 offer 墙条目。 */
    @DeleteMapping("/{offerId}")
    public R<Map<String, Object>> delete(@PathVariable String offerId, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        Long id = parseId(offerId);
        if (id == null) {
            return R.fail("offer 条目不存在");
        }
        return R.ok(teacherService.deleteOffer(userId, id));
    }

    private static Long parseId(String raw) {
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}