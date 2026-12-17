package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.TestContract;

/**
 * 测试复杂表单(合同)Mapper接口
 */
public interface TestContractMapper
{
    List<TestContract> selectTestContractList(TestContract testContract);

    TestContract selectTestContractById(Long id);

    int insertTestContract(TestContract testContract);

    int updateTestContract(TestContract testContract);

    int deleteTestContractByIds(Long[] ids);
}
