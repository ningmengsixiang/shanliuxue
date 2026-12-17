package com.ruoyi.system.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.TestContract;
import com.ruoyi.system.mapper.TestContractMapper;
import com.ruoyi.system.service.ITestContractService;

/**
 * 测试复杂表单(合同)Service业务层处理
 */
@Service
public class TestContractServiceImpl implements ITestContractService
{
    @Autowired
    private TestContractMapper testContractMapper;

    @Override
    public List<TestContract> selectTestContractList(TestContract testContract)
    {
        return testContractMapper.selectTestContractList(testContract);
    }

    @Override
    public TestContract selectTestContractById(Long id)
    {
        return testContractMapper.selectTestContractById(id);
    }

    @Override
    public int insertTestContract(TestContract testContract)
    {
        computeTaxAmount(testContract);
        return testContractMapper.insertTestContract(testContract);
    }

    @Override
    public int updateTestContract(TestContract testContract)
    {
        computeTaxAmount(testContract);
        return testContractMapper.updateTestContract(testContract);
    }

    @Override
    public int deleteTestContractByIds(Long[] ids)
    {
        return testContractMapper.deleteTestContractByIds(ids);
    }

    /** 含税金额 = 合同金额 × (1 + 税率%) */
    private void computeTaxAmount(TestContract testContract)
    {
        BigDecimal amount = testContract.getAmount();
        BigDecimal taxRate = testContract.getTaxRate();
        if (amount == null)
        {
            testContract.setTaxAmount(BigDecimal.ZERO);
            return;
        }
        if (taxRate == null)
        {
            taxRate = BigDecimal.ZERO;
        }
        BigDecimal taxAmount = amount.multiply(BigDecimal.ONE.add(taxRate.divide(BigDecimal.valueOf(100))))
                .setScale(2, RoundingMode.HALF_UP);
        testContract.setTaxAmount(taxAmount);
    }
}
