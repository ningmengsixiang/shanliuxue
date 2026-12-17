package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.domain.TestOrder;
import com.ruoyi.system.domain.TestOrderItem;
import com.ruoyi.system.mapper.TestOrderMapper;
import com.ruoyi.system.service.ITestOrderService;

/**
 * 测试主从(订单)Service业务层处理
 */
@Service
public class TestOrderServiceImpl implements ITestOrderService
{
    @Autowired
    private TestOrderMapper testOrderMapper;

    @Override
    public List<TestOrder> selectTestOrderList(TestOrder testOrder)
    {
        return testOrderMapper.selectTestOrderList(testOrder);
    }

    @Override
    public TestOrder selectTestOrderById(Long id)
    {
        TestOrder testOrder = testOrderMapper.selectTestOrderById(id);
        if (testOrder != null)
        {
            testOrder.setItems(testOrderMapper.selectItemsByOrderId(id));
        }
        return testOrder;
    }

    @Override
    @Transactional
    public int insertTestOrder(TestOrder testOrder)
    {
        validateAndCompute(testOrder);
        int rows = testOrderMapper.insertTestOrder(testOrder);
        insertItems(testOrder);
        return rows;
    }

    @Override
    @Transactional
    public int updateTestOrder(TestOrder testOrder)
    {
        validateAndCompute(testOrder);
        testOrderMapper.deleteItemsByOrderIds(new Long[] { testOrder.getId() });
        int rows = testOrderMapper.updateTestOrder(testOrder);
        insertItems(testOrder);
        return rows;
    }

    @Override
    @Transactional
    public int deleteTestOrderByIds(Long[] ids)
    {
        testOrderMapper.deleteItemsByOrderIds(ids);
        return testOrderMapper.deleteTestOrderByIds(ids);
    }

    @Override
    @Transactional
    public int deleteTestOrderById(Long id)
    {
        return deleteTestOrderByIds(new Long[] { id });
    }

    /** 校验明细并计算金额合计 */
    private void validateAndCompute(TestOrder testOrder)
    {
        List<TestOrderItem> items = testOrder.getItems();
        if (items == null || items.isEmpty())
        {
            throw new ServiceException("订单明细不能为空");
        }
        BigDecimal total = BigDecimal.ZERO;
        int sort = 0;
        for (TestOrderItem item : items)
        {
            if (StringUtils.isEmpty(item.getProductName()))
            {
                throw new ServiceException("商品名称不能为空");
            }
            if (item.getQuantity() == null || item.getQuantity() <= 0)
            {
                throw new ServiceException("商品数量必须大于0");
            }
            if (item.getPrice() == null || item.getPrice().compareTo(BigDecimal.ZERO) < 0)
            {
                throw new ServiceException("商品单价不能小于0");
            }
            BigDecimal amount = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            item.setAmount(amount);
            item.setSort(++sort);
            total = total.add(amount);
        }
        testOrder.setTotalAmount(total);
        if (StringUtils.isEmpty(testOrder.getStatus()))
        {
            testOrder.setStatus("0");
        }
    }

    private void insertItems(TestOrder testOrder)
    {
        for (TestOrderItem item : testOrder.getItems())
        {
            item.setOrderId(testOrder.getId());
            item.setCreateBy(testOrder.getCreateBy());
            testOrderMapper.insertTestOrderItem(item);
        }
    }
}
