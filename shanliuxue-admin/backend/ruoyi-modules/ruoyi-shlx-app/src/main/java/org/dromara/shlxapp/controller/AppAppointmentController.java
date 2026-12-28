package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppBookingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * App 名师预约接口（API-APP-APPT-001..005）。
 */
@RestController
@RequestMapping("/app/appointments")
@RequiredArgsConstructor
public class AppAppointmentController {

    private final AppBookingService bookingService;

    /** API-APP-APPT-001 预约表单配置。 */
    @GetMapping("/form-config")
    public R<Map<String, Object>> formConfig() {
        return R.ok(bookingService.formConfig());
    }

    /** API-APP-APPT-002 提交名师预约（需已实名；SLA 由 ShlxAppointmentService 快照）。 */
    @PostMapping
    public R<Map<String, Object>> create(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(bookingService.create(userId, body));
    }

    /** API-APP-APPT-003 我的咨询记录列表。 */
    @GetMapping
    public R<Map<String, Object>> list(@RequestParam(required = false) String status,
                                       @RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) Integer limit,
                                       HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        return R.ok(bookingService.listMine(userId, status, cursor, limit));
    }

    /** API-APP-APPT-004 咨询记录详情。 */
    @GetMapping("/{appointmentId}")
    public R<Map<String, Object>> detail(@PathVariable String appointmentId, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        Long id = parseId(appointmentId);
        if (id == null) {
            return R.fail("预约不存在");
        }
        return R.ok(bookingService.detail(userId, id));
    }

    /** API-APP-APPT-005 取消预约（老师响应前）。 */
    @PostMapping("/{appointmentId}/cancel")
    public R<Map<String, Object>> cancel(@PathVariable String appointmentId, HttpServletRequest request) {
        long userId = AppAuth.requireUserId(request);
        Long id = parseId(appointmentId);
        if (id == null) {
            return R.fail("预约不存在");
        }
        return R.ok(bookingService.cancel(userId, id));
    }

    private static Long parseId(String raw) {
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}