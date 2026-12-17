package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.TestSearch;
import com.ruoyi.system.mapper.TestSearchMapper;
import com.ruoyi.system.service.ITestSearchService;

/**
 * 测试搜索Service业务层处理
 */
@Service
public class TestSearchServiceImpl implements ITestSearchService
{
    @Autowired
    private TestSearchMapper testSearchMapper;

    @Override
    public List<TestSearch> selectTestSearchList(TestSearch testSearch)
    {
        return testSearchMapper.selectTestSearchList(testSearch);
    }

    @Override
    public TestSearch selectTestSearchById(Long id)
    {
        return testSearchMapper.selectTestSearchById(id);
    }

    @Override
    public int insertTestSearch(TestSearch testSearch)
    {
        return testSearchMapper.insertTestSearch(testSearch);
    }

    @Override
    public int updateTestSearch(TestSearch testSearch)
    {
        return testSearchMapper.updateTestSearch(testSearch);
    }

    @Override
    public int deleteTestSearchByIds(Long[] ids)
    {
        return testSearchMapper.deleteTestSearchByIds(ids);
    }
}
