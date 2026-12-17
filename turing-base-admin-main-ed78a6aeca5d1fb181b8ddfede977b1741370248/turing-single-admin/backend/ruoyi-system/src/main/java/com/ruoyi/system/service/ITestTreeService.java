package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.TestTree;

/**
 * 测试树表Service接口
 */
public interface ITestTreeService
{
    List<TestTree> selectTestTreeList(TestTree testTree);

    TestTree selectTestTreeById(Long id);

    int insertTestTree(TestTree testTree);

    int updateTestTree(TestTree testTree);

    int deleteTestTreeByIds(Long[] ids);

    int deleteTestTreeById(Long id);
}
