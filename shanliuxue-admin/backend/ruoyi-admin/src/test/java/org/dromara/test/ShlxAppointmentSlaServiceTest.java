package org.dromara.test;

import org.dromara.system.service.ShlxAppointmentSlaService;
import org.dromara.system.service.ShlxAppointmentSlaService.AppointmentSlaSnapshot;
import org.dromara.system.service.ShlxSystemParamService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("dev")
class ShlxAppointmentSlaServiceTest {
    @Test
    void snapshot_usesCurrentResponseHours() {
        ShlxSystemParamService params = mock(ShlxSystemParamService.class);
        when(params.getRequiredPositiveLong("appointment_response_hours")).thenReturn(24L);
        ShlxAppointmentSlaService service = new ShlxAppointmentSlaService(params);
        LocalDateTime t = LocalDateTime.of(2026, 12, 17, 10, 0);
        AppointmentSlaSnapshot s = service.snapshotAt(t);
        assertEquals(24L, s.responseHours());
        assertEquals(t.plusHours(24), s.responseDueAt());
    }

    @Test
    void changingParamDoesNotChangeExistingSnapshot() {
        ShlxSystemParamService params = mock(ShlxSystemParamService.class);
        when(params.getRequiredPositiveLong("appointment_response_hours")).thenReturn(24L, 12L);
        ShlxAppointmentSlaService service = new ShlxAppointmentSlaService(params);
        LocalDateTime t = LocalDateTime.of(2026, 12, 17, 10, 0);
        AppointmentSlaSnapshot old = service.snapshotAt(t);
        AppointmentSlaSnapshot newer = service.snapshotAt(t.plusMinutes(1));
        assertEquals(24, old.responseHours());
        assertEquals(12, newer.responseHours());
        assertEquals(t.plusHours(24), old.responseDueAt());
        assertEquals(t.plusMinutes(1).plusHours(12), newer.responseDueAt());
    }

    @Test
    void overdueUsesSnapshotNotLiveConfig() {
        ShlxSystemParamService params = mock(ShlxSystemParamService.class);
        when(params.getRequiredPositiveLong("appointment_response_hours")).thenReturn(24L);
        ShlxAppointmentSlaService service = new ShlxAppointmentSlaService(params);
        LocalDateTime t = LocalDateTime.of(2026, 12, 17, 10, 0);
        AppointmentSlaSnapshot s = service.snapshotAt(t);
        assertFalse(service.isOverdue(s, t.plusHours(23), null));
        assertTrue(service.isOverdue(s, t.plusHours(25), null));
        assertFalse(service.isOverdue(s, t.plusHours(100), t.plusHours(20)));
    }

    @Test
    void escalateUsesEscalateHoursAndStopsAfterResponse() {
        ShlxSystemParamService params = mock(ShlxSystemParamService.class);
        when(params.getRequiredPositiveLong("appointment_response_hours")).thenReturn(24L);
        when(params.getRequiredPositiveLong("appointment_escalate_hours")).thenReturn(48L);
        ShlxAppointmentSlaService service = new ShlxAppointmentSlaService(params);
        LocalDateTime t = LocalDateTime.of(2026, 12, 17, 10, 0);
        AppointmentSlaSnapshot s = service.snapshotAt(t);
        assertFalse(service.shouldEscalate(s, t.plusHours(47), null));
        assertTrue(service.shouldEscalate(s, t.plusHours(48), null));
        assertFalse(service.shouldEscalate(s, t.plusHours(50), t.plusHours(20)));
    }
}