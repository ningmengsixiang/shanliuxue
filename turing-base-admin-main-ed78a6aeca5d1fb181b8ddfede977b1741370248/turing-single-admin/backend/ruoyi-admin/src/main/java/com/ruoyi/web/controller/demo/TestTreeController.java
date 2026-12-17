package com.ruoyi.web.controller.demo;

import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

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
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.domain.TestTree;
import com.ruoyi.system.service.ITestTreeService;

/**
 * 测试树表Controller
 */
@RestController
@RequestMapping("/demo/tree")
public class TestTreeController extends BaseController
{
    @Autowired
    private ITestTreeService testTreeService;

    @PreAuthorize("@ss.hasPermi('demo:tree:list')")
    @GetMapping("/list")
    public TableDataInfo list(TestTree testTree)
    {
        startPage();
        List<TestTree> list = testTreeService.selectTestTreeList(testTree);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('demo:tree:export')")
    @Log(title = "测试树表", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TestTree testTree)
    {
        List<TestTree> list = testTreeService.selectTestTreeList(testTree);
        ExcelUtil<TestTree> util = new ExcelUtil<TestTree>(TestTree.class);
        util.exportExcel(response, list, "测试树表数据");
    }

    @PreAuthorize("@ss.hasPermi('demo:tree:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(testTreeService.selectTestTreeById(id));
    }

    @PreAuthorize("@ss.hasPermi('demo:tree:add')")
    @Log(title = "测试树表", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody TestTree testTree)
    {
        testTree.setCreateBy(getUsername());
        return toAjax(testTreeService.insertTestTree(testTree));
    }

    @PreAuthorize("@ss.hasPermi('demo:tree:edit')")
    @Log(title = "测试树表", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody TestTree testTree)
    {
        testTree.setUpdateBy(getUsername());
        return toAjax(testTreeService.updateTestTree(testTree));
    }

    @PreAuthorize("@ss.hasPermi('demo:tree:remove')")
    @Log(title = "测试树表", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(testTreeService.deleteTestTreeByIds(ids));
    }
}
