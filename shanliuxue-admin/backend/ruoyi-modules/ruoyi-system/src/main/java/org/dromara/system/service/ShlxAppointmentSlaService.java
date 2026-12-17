package org.dromara.system.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 预约响应 SLA 快照计算（REQ-ADM-080 / SC-089）。
 * 提交预约时快照 response_hours 与 response_due_at；后续 params 变化不回溯。
 * 注意：当前尚未接数据库/预约提交 API，仅提供可被预约服务调用的策略对象。
 */
@Service
@RequiredArgsConstructor
public class ShlxAppointmentSlaService {

    private final ShlxSystemParamService paramService;

    /** 提交时固化 SLA：该对象写入预约后，即使系统参数改变也不回收。 */
    public AppointmentSlaSnapshot snapshotAt(LocalDateTime submittedAt) {
        long responseHours = paramService.getRequiredPositiveLong("appointment_response_hours");
        return new AppointmentSlaSnapshot(submittedAt, responseHours, submittedAt.plusHours(responseHours));
    }

    /** 以快照判断是否超过响应时限（不读取最新 config）。 */
    public boolean isOverdue(AppointmentSlaSnapshot snapshot, LocalDateTime now, LocalDateTime firstResponseAt) {
        return firstResponseAt == null && now.isAfter(snapshot.responseDueAt());
    }

    /** 是否达到升级阈值（以提交时快照的 responseHours + 配置增量；用于后续待办/催办）。 */
    public boolean shouldEscalate(AppointmentSlaSnapshot snapshot, LocalDateTime now, LocalDateTime firstResponseAt) {
        if (firstResponseAt != null) return false;
        long extra = paramService.getRequiredPositiveLong("appointment_escalate_hours");
        return !now.isBefore(snapshot.submittedAt().plusHours(extra));
    }

    /** 预约提交时的 SLA 不可变快照（建议持久化 response_sla_hours / response_due_at）。 */
    public record AppointmentSlaSnapshot(LocalDateTime submittedAt, long responseHours, LocalDateTime responseDueAt) {}
}