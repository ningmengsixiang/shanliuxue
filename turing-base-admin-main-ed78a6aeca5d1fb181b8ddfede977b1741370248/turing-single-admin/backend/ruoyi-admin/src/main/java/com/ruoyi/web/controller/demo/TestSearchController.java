package com.ruoyi.web.controller.demo;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.TestSearch;
import com.ruoyi.system.service.ITestSearchService;

/**
 * 测试搜索Controller
 */
@RestController
@RequestMapping("/demo/search")
public class TestSearchController extends BaseController
{
    @Autowired
    private ITestSearchService testSearchService;

    @PreAuthorize("@ss.hasPermi('demo:search:list')")
    @GetMapping("/list")
    public TableDataInfo list(TestSearch testSearch)
    {
        startPage();
        List<TestSearch> list = testSearchService.selectTestSearchList(testSearch);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('demo:search:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(testSearchService.selectTestSearchById(id));
    }

    @PreAuthorize("@ss.hasPermi('demo:search:add')")
    @Log(title = "测试搜索", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody TestSearch testSearch)
    {
        testSearch.setCreateBy(getUsername());
        return toAjax(testSearchService.insertTestSearch(testSearch));
    }

    @PreAuthorize("@ss.hasPermi('demo:search:edit')")
    @Log(title = "测试搜索", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody TestSearch testSearch)
    {
        testSearch.setUpdateBy(getUsername());
        return toAjax(testSearchService.updateTestSearch(testSearch));
    }

    @PreAuthorize("@ss.hasPermi('demo:search:remove')")
    @Log(title = "测试搜索", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(testSearchService.deleteTestSearchByIds(ids));
    }
}
