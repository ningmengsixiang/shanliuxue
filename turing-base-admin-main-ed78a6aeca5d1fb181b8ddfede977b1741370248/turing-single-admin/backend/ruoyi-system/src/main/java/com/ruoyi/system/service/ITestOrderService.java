package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.TestOrder;

/**
 * 测试主从(订单)Service接口
 */
public interface ITestOrderService
{
    List<TestOrder> selectTestOrderList(TestOrder testOrder);

    TestOrder selectTestOrderById(Long id);

    int insertTestOrder(TestOrder testOrder);

    int updateTestOrder(TestOrder testOrder);

    int deleteTestOrderByIds(Long[] ids);

    int deleteTestOrderById(Long id);
}
