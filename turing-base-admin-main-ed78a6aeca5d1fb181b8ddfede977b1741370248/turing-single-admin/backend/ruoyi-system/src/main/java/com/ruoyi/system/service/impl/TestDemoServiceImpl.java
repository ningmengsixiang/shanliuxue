package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.TestDemo;
import com.ruoyi.system.mapper.TestDemoMapper;
import com.ruoyi.system.service.ITestDemoService;

/**
 * 测试单表Service业务层处理
 */
@Service
public class TestDemoServiceImpl implements ITestDemoService
{
    @Autowired
    private TestDemoMapper testDemoMapper;

    @Override
    public List<TestDemo> selectTestDemoList(TestDemo testDemo)
    {
        return testDemoMapper.selectTestDemoList(testDemo);
    }

    @Override
    public TestDemo selectTestDemoById(Long id)
    {
        return testDemoMapper.selectTestDemoById(id);
    }

    @Override
    public int insertTestDemo(TestDemo testDemo)
    {
        return testDemoMapper.insertTestDemo(testDemo);
    }

    @Override
    public int updateTestDemo(TestDemo testDemo)
    {
        return testDemoMapper.updateTestDemo(testDemo);
    }

    @Override
    public int deleteTestDemoByIds(Long[] ids)
    {
        return testDemoMapper.deleteTestDemoByIds(ids);
    }

    @Override
    public int deleteTestDemoById(Long id)
    {
        return testDemoMapper.deleteTestDemoByIds(new Long[] { id });
    }
}
