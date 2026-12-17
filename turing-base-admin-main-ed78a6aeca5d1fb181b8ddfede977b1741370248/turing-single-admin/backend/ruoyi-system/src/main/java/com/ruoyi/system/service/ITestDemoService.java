package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.TestDemo;

/**
 * 测试单表Service接口
 */
public interface ITestDemoService
{
    List<TestDemo> selectTestDemoList(TestDemo testDemo);

    TestDemo selectTestDemoById(Long id);

    int insertTestDemo(TestDemo testDemo);

    int updateTestDemo(TestDemo testDemo);

    int deleteTestDemoByIds(Long[] ids);

    int deleteTestDemoById(Long id);
}
