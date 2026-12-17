package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.TestContract;

/**
 * 测试复杂表单(合同)Service接口
 */
public interface ITestContractService
{
    List<TestContract> selectTestContractList(TestContract testContract);

    TestContract selectTestContractById(Long id);

    int insertTestContract(TestContract testContract);

    int updateTestContract(TestContract testContract);

    int deleteTestContractByIds(Long[] ids);
}
