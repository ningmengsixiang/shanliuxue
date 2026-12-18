package org.dromara.test;

import org.dromara.common.tenant.helper.TenantHelper;
import org.dromara.system.domain.SlxAppointment;
import org.dromara.system.service.ShlxAppointmentService;
import org.dromara.system.service.ShlxSystemParamService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** I1-01 / SC-089 真实 DB 集成：保存参数12→新预约按12，旧预约不回溯。 */
@Tag("dev")
@SpringBootTest
class ShlxAppointmentIntegrationTest {
    @Autowired ShlxAppointmentService appointmentService;
    @Autowired ShlxSystemParamService paramService;
    @Autowired JdbcTemplate jdbc;

    private LocalDateTime asDateTime(Object v) {
        if (v instanceof LocalDateTime ldt) return ldt;
        return ((Timestamp) v).toLocalDateTime();
    }

    @Test
    void updateParamThenSubmitPersistsSlaWithoutChangingOldAppointment() {
        String original = paramService.getValue("appointment_response_hours");
        List<Long> ids = new ArrayList<>();
        TenantHelper.setDynamic("000000");
        try {
            paramService.updateAll(Map.of("appointment_response_hours", "24"));
            LocalDateTime at = LocalDateTime.now().withNano(0);
            SlxAppointment old = appointmentService.submit(900001L, 900002L, "it", at);
            ids.add(old.getId());
            assertNotNull(old.getId());

            paramService.updateAll(Map.of("appointment_response_hours", "12"));
            SlxAppointment newer = appointmentService.submit(900001L, 900002L, "it", at.plusMinutes(1));
            ids.add(newer.getId());

            Map<String, Object> oldRow = jdbc.queryForMap(
                "select response_sla_hours, response_due_at from slx_appointment where id = ?", old.getId());
            Map<String, Object> newRow = jdbc.queryForMap(
                "select response_sla_hours, response_due_at from slx_appointment where id = ?", newer.getId());
            assertEquals(24, ((Number) oldRow.get("response_sla_hours")).intValue());
            assertEquals(12, ((Number) newRow.get("response_sla_hours")).intValue());
            assertEquals(at.plusHours(24), asDateTime(oldRow.get("response_due_at")));
            assertEquals(at.plusMinutes(1).plusHours(12), asDateTime(newRow.get("response_due_at")));
            assertEquals("pending", jdbc.queryForObject("select status from slx_appointment where id = ?", String.class, newer.getId()));
        } finally {
            try { paramService.updateAll(Map.of("appointment_response_hours", original.isBlank() ? "24" : original)); } catch (Exception ignored) { }
            for (Long id : ids) { try { jdbc.update("delete from slx_appointment where id = ?", id); } catch (Exception ignored) { } }
            TenantHelper.clearDynamic();
        }
    }
}