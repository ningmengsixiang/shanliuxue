package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.TestDemo;

/**
 * 测试单表Mapper接口
 */
public interface TestDemoMapper
{
    List<TestDemo> selectTestDemoList(TestDemo testDemo);

    TestDemo selectTestDemoById(Long id);

    int insertTestDemo(TestDemo testDemo);

    int updateTestDemo(TestDemo testDemo);

    int deleteTestDemoByIds(Long[] ids);
}
