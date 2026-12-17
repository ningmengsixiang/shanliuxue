package org.dromara.system.service;

import lombok.RequiredArgsConstructor;
import org.dromara.system.domain.SlxAppointment;
import org.dromara.system.mapper.SlxAppointmentMapper;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class MybatisAppointmentRepository implements AppointmentRepository {
    private final SlxAppointmentMapper mapper;

    @Override
    public int insert(SlxAppointment appointment) {
        return mapper.insert(appointment);
    }
}