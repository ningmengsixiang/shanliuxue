package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.TestSearch;

/**
 * 测试搜索Service接口
 */
public interface ITestSearchService
{
    List<TestSearch> selectTestSearchList(TestSearch testSearch);

    TestSearch selectTestSearchById(Long id);

    int insertTestSearch(TestSearch testSearch);

    int updateTestSearch(TestSearch testSearch);

    int deleteTestSearchByIds(Long[] ids);
}
