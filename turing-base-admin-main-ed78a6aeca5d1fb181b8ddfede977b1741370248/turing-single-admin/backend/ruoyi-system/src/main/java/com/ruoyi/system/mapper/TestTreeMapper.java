package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.TestTree;

/**
 * 测试树表Mapper接口
 */
public interface TestTreeMapper
{
    List<TestTree> selectTestTreeList(TestTree testTree);

    TestTree selectTestTreeById(Long id);

    int insertTestTree(TestTree testTree);

    int updateTestTree(TestTree testTree);

    int deleteTestTreeByIds(Long[] ids);
}
