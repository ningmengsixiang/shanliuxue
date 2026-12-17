package org.dromara.system.service;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.system.domain.SlxAppointment;
import org.dromara.system.service.ShlxAppointmentSlaService.AppointmentSlaSnapshot;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 闪留学-预约提交核心服务（I1-01 / SC-089）。
 * 提交时读取 appointment_response_hours 并固化 response_sla_hours / response_due_at；
 * 后续系统参数变化不会改变已有预约。
 * 当前只实现提交持久化核心路径，App 认证链路、表单校验、通知与取消等另行补齐。
 */
@Service
@RequiredArgsConstructor
public class ShlxAppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final ShlxAppointmentSlaService slaService;

    @Transactional(rollbackFor = Exception.class)
    public SlxAppointment submit(Long studentId, Long teacherId, String source, LocalDateTime submittedAt) {
        if (studentId == null || teacherId == null) {
            throw new ServiceException("预约缺少学生或老师");
        }
        LocalDateTime at = submittedAt == null ? LocalDateTime.now() : submittedAt;
        AppointmentSlaSnapshot sla = slaService.snapshotAt(at);
        SlxAppointment a = new SlxAppointment();
        a.setStudentId(studentId);
        a.setTeacherId(teacherId);
        a.setSource(source == null ? "admin_manual" : source);
        a.setStatus("pending");
        a.setSubmittedAt(at);
        a.setReassignCount(0);
        a.setResponseSlaHours((int) sla.responseHours());
        a.setResponseDueAt(sla.responseDueAt());
        appointmentRepository.insert(a);
        return a;
    }
}