package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.TestOrder;
import com.ruoyi.system.domain.TestOrderItem;

/**
 * 测试主从(订单)Mapper接口
 */
public interface TestOrderMapper
{
    List<TestOrder> selectTestOrderList(TestOrder testOrder);

    TestOrder selectTestOrderById(Long id);

    int insertTestOrder(TestOrder testOrder);

    int updateTestOrder(TestOrder testOrder);

    int deleteTestOrderByIds(Long[] ids);

    List<TestOrderItem> selectItemsByOrderId(Long orderId);

    int insertTestOrderItem(TestOrderItem item);

    int deleteItemsByOrderIds(Long[] ids);
}
