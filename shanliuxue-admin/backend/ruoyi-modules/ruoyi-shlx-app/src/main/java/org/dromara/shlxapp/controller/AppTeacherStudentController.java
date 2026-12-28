package org.dromara.shlxapp.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.shlxapp.auth.AppAuth;
import org.dromara.shlxapp.service.AppBookingService;
import org.dromara.shlxapp.support.AppView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 老师端「我的学生」接口（API-APP-TCH-011..015）。
 */
@RestController
@RequestMapping("/app/teacher/students")
@RequiredArgsConstructor
public class AppTeacherStudentController {

    private final AppBookingService bookingService;

    /** API-APP-TCH-011 我的学生列表（按状态筛选）。 */
    @GetMapping
    public R<Map<String, Object>> list(@RequestParam(required = false) String status,
                                       @RequestParam(required = false) String cursor,
                                       @RequestParam(required = false) Integer limit,
                                       HttpServletRequest request) {
        long teacherId = AppAuth.requireUserId(request);
        return R.ok(bookingService.teacherStudents(teacherId, status, cursor, limit));
    }

    /** API-APP-TCH-012 我的学生详情（预约表单内容）。 */
    @GetMapping("/{appointmentId}")
    public R<Map<String, Object>> detail(@PathVariable String appointmentId, HttpServletRequest request) {
        long teacherId = AppAuth.requireUserId(request);
        Long id = parseId(appointmentId);
        if (id == null) {
            return R.fail("预约不存在");
        }
        return R.ok(bookingService.teacherStudentDetail(teacherId, id));
    }

    /** API-APP-TCH-013 接受预约（24h 内）。 */
    @PostMapping("/{appointmentId}/accept")
    public R<Map<String, Object>> accept(@PathVariable String appointmentId, HttpServletRequest request) {
        long teacherId = AppAuth.requireUserId(request);
        Long id = parseId(appointmentId);
        if (id == null) {
            return R.fail("预约不存在");
        }
        return R.ok(bookingService.accept(teacherId, id));
    }

    /** API-APP-TCH-014 拒绝预约（填写原因）。 */
    @PostMapping("/{appointmentId}/reject")
    public R<Map<String, Object>> reject(@PathVariable String appointmentId,
                                         @RequestBody(required = false) Map<String, Object> body,
                                         HttpServletRequest request) {
        long teacherId = AppAuth.requireUserId(request);
        Long id = parseId(appointmentId);
        if (id == null) {
            return R.fail("预约不存在");
        }
        String reason = body == null ? null : AppView.str(body.get("reason"));
        return R.ok(bookingService.reject(teacherId, id, reason));
    }

    /** API-APP-TCH-015 标记预约完成。 */
    @PostMapping("/{appointmentId}/complete")
    public R<Map<String, Object>> complete(@PathVariable String appointmentId, HttpServletRequest request) {
        long teacherId = AppAuth.requireUserId(request);
        Long id = parseId(appointmentId);
        if (id == null) {
            return R.fail("预约不存在");
        }
        return R.ok(bookingService.complete(teacherId, id));
    }

    private static Long parseId(String raw) {
        try {
            return Long.parseLong(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}