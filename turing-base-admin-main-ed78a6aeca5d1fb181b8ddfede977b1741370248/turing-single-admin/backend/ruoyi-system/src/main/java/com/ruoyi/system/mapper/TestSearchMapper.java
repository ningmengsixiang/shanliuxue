package com.ruoyi.system.mapper;

import java.util.List;
import com.ruoyi.system.domain.TestSearch;

/**
 * 测试搜索Mapper接口
 */
public interface TestSearchMapper
{
    List<TestSearch> selectTestSearchList(TestSearch testSearch);

    TestSearch selectTestSearchById(Long id);

    int insertTestSearch(TestSearch testSearch);

    int updateTestSearch(TestSearch testSearch);

    int deleteTestSearchByIds(Long[] ids);
}
