package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.TestTree;
import com.ruoyi.system.mapper.TestTreeMapper;
import com.ruoyi.system.service.ITestTreeService;

/**
 * 测试树表Service业务层处理
 */
@Service
public class TestTreeServiceImpl implements ITestTreeService
{
    @Autowired
    private TestTreeMapper testTreeMapper;

    @Override
    public List<TestTree> selectTestTreeList(TestTree testTree)
    {
        return testTreeMapper.selectTestTreeList(testTree);
    }

    @Override
    public TestTree selectTestTreeById(Long id)
    {
        return testTreeMapper.selectTestTreeById(id);
    }

    @Override
    public int insertTestTree(TestTree testTree)
    {
        return testTreeMapper.insertTestTree(testTree);
    }

    @Override
    public int updateTestTree(TestTree testTree)
    {
        return testTreeMapper.updateTestTree(testTree);
    }

    @Override
    public int deleteTestTreeByIds(Long[] ids)
    {
        return testTreeMapper.deleteTestTreeByIds(ids);
    }

    @Override
    public int deleteTestTreeById(Long id)
    {
        return testTreeMapper.deleteTestTreeByIds(new Long[] { id });
    }
}
