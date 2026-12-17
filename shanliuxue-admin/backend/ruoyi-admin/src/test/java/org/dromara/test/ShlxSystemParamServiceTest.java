package org.dromara.test;

import org.dromara.common.core.exception.ServiceException;
import org.dromara.system.domain.bo.SysConfigBo;
import org.dromara.system.service.ISysConfigService;
import org.dromara.system.service.ShlxSystemParamService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@Tag("dev")
class ShlxSystemParamServiceTest {

    @Test
    void readAll_returnsWhitelistAndNormalizesNull() {
        ISysConfigService config = mock(ISysConfigService.class);
        when(config.selectConfigByKey("appointment_response_hours")).thenReturn(" 24 ");
        when(config.selectConfigByKey("ai_daily_cost_alert")).thenReturn(null);
        ShlxSystemParamService service = new ShlxSystemParamService(config);
        Map<String, String> all = service.readAll();
        assertEquals(ShlxSystemParamService.PARAM_KEYS.size(), all.size());
        assertEquals("24", all.get("appointment_response_hours"));
        assertEquals("", all.get("ai_daily_cost_alert"));
    }

    @Test
    void updateAll_rejectsUnknownKeyBeforeAnyWrite() {
        ISysConfigService config = mock(ISysConfigService.class);
        ShlxSystemParamService service = new ShlxSystemParamService(config);
        Map<String, String> body = new LinkedHashMap<>();
        body.put("appointment_response_hours", "12");
        body.put("not_allowed", "1");
        assertThrows(ServiceException.class, () -> service.updateAll(body));
        verify(config, never()).updateConfig(any());
    }

    @Test
    void updateAll_writesEachAllowedNumericValue() {
        ISysConfigService config = mock(ISysConfigService.class);
        when(config.updateConfig(any(SysConfigBo.class))).thenReturn("12");
        ShlxSystemParamService service = new ShlxSystemParamService(config);
        Map<String, String> body = new LinkedHashMap<>();
        body.put("appointment_response_hours", "12");
        body.put("ai_daily_cost_alert", "");
        service.updateAll(body);
        ArgumentCaptor<SysConfigBo> cap = ArgumentCaptor.forClass(SysConfigBo.class);
        verify(config, times(2)).updateConfig(cap.capture());
        List<SysConfigBo> bos = cap.getAllValues();
        assertEquals("appointment_response_hours", bos.get(0).getConfigKey());
        assertEquals("12", bos.get(0).getConfigValue());
        assertEquals("ai_daily_cost_alert", bos.get(1).getConfigKey());
        assertEquals("", bos.get(1).getConfigValue());
    }

    @Test
    void updateAll_rejectsNegativeOrNonNumeric() {
        ISysConfigService config = mock(ISysConfigService.class);
        ShlxSystemParamService service = new ShlxSystemParamService(config);
        Map<String, String> neg = Map.of("appointment_response_hours", "-1");
        assertThrows(ServiceException.class, () -> service.updateAll(neg));
        Map<String, String> text = Map.of("appointment_response_hours", "abc");
        assertThrows(ServiceException.class, () -> service.updateAll(text));
        verify(config, never()).updateConfig(any());
    }

    @Test
    void getRequiredPositiveLong_returnsParsedValue() {
        ISysConfigService config = mock(ISysConfigService.class);
        when(config.selectConfigByKey("appointment_response_hours")).thenReturn("12");
        ShlxSystemParamService service = new ShlxSystemParamService(config);
        assertEquals(12L, service.getRequiredPositiveLong("appointment_response_hours"));
    }
}