package org.dromara.test;

import org.dromara.common.core.exception.ServiceException;
import org.dromara.system.domain.SlxAppointment;
import org.dromara.system.service.AppointmentRepository;
import org.dromara.system.service.ShlxAppointmentService;
import org.dromara.system.service.ShlxAppointmentSlaService;
import org.dromara.system.service.ShlxSystemParamService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Tag("dev")
class ShlxAppointmentServiceTest {

    @Test
    void submit_persistsSnapshotAndDoesNotRetroactivelyChangeOldRow() {
        ShlxSystemParamService params = mock(ShlxSystemParamService.class);
        when(params.getRequiredPositiveLong("appointment_response_hours")).thenReturn(24L, 12L);
        AppointmentRepository mapper = mock(AppointmentRepository.class);
        when(mapper.insert(any(SlxAppointment.class))).thenReturn(1);
        ShlxAppointmentSlaService sla = new ShlxAppointmentSlaService(params);
        ShlxAppointmentService service = new ShlxAppointmentService(mapper, sla);
        LocalDateTime at = LocalDateTime.of(2026, 12, 17, 10, 0);
        SlxAppointment old = service.submit(101L, 201L, "report", at);
        SlxAppointment newer = service.submit(102L, 201L, "teacher", at.plusHours(1));
        assertEquals(24, old.getResponseSlaHours());
        assertEquals(at.plusHours(24), old.getResponseDueAt());
        assertEquals(12, newer.getResponseSlaHours());
        assertEquals(at.plusHours(1).plusHours(12), newer.getResponseDueAt());
        assertEquals(24, old.getResponseSlaHours());
        assertEquals("pending", old.getStatus());
        assertEquals(0, old.getReassignCount());
        ArgumentCaptor<SlxAppointment> cap = ArgumentCaptor.forClass(SlxAppointment.class);
        verify(mapper, times(2)).insert(cap.capture());
        assertEquals(101L, cap.getAllValues().get(0).getStudentId());
        assertEquals(102L, cap.getAllValues().get(1).getStudentId());
    }

    @Test
    void submit_rejectsMissingStudentOrTeacher() {
        AppointmentRepository mapper = mock(AppointmentRepository.class);
        ShlxAppointmentSlaService sla = mock(ShlxAppointmentSlaService.class);
        ShlxAppointmentService service = new ShlxAppointmentService(mapper, sla);
        assertThrows(ServiceException.class, () -> service.submit(null, 2L, "report", LocalDateTime.now()));
        assertThrows(ServiceException.class, () -> service.submit(1L, null, "report", LocalDateTime.now()));
        verify(mapper, never()).insert(any());
    }
}