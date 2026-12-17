package org.dromara.system.service;

import org.dromara.system.domain.SlxAppointment;

/** 预约持久化端口（测试可 mock，不直接依赖 MyBatis Mapper 类型）。 */
public interface AppointmentRepository {
    int insert(SlxAppointment appointment);
}