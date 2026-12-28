package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppMessageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 消息中心接口（API-APP-MSG-001..004）。
 */
@RestController
@RequestMapping("/app/messages")
@RequiredArgsConstructor
public class AppMessageController {

    private final AppMessageService messageService;

    /** API-APP-MSG-001 消息列表（四类消息，按时间倒序）。 */
    @GetMapping
    public R<Map<String, Object>> list(@RequestParam(required = false) String type,
                                       @RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) Integer limit,
                                       HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(messageService.list(userId, type, cursor, limit));
    }

    /** API-APP-MSG-002 未读汇总（首页红点）。 */
    @GetMapping("/unread-summary")
    public R<Map<String, Object>> unreadSummary(HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(messageService.unreadSummary(userId));
    }

    /** API-APP-MSG-003 单条标记已读。 */
    @PostMapping("/{messageId}/read")
    public R<Map<String, Object>> markRead(@PathVariable String messageId, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        Long id;
        try {
            id = Long.parseLong(messageId);
        } catch (NumberFormatException e) {
            return R.fail("消息不存在");
        }
        return R.ok(messageService.markRead(userId, id));
    }

    /** API-APP-MSG-004 全部（可按类型）标记已读。 */
    @PostMapping("/read-all")
    public R<Map<String, Object>> readAll(@RequestParam(required = false) String type, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(messageService.readAll(userId, type));
    }
}