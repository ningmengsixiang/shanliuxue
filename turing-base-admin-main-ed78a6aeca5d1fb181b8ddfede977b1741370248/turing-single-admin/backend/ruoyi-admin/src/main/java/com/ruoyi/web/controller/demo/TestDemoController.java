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
import com.ruoyi.system.domain.TestDemo;
import com.ruoyi.system.service.ITestDemoService;

/**
 * 测试单表Controller
 */
@RestController
@RequestMapping("/demo/demo")
public class TestDemoController extends BaseController
{
    @Autowired
    private ITestDemoService testDemoService;

    @PreAuthorize("@ss.hasPermi('demo:demo:list')")
    @GetMapping("/list")
    public TableDataInfo list(TestDemo testDemo)
    {
        startPage();
        List<TestDemo> list = testDemoService.selectTestDemoList(testDemo);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('demo:demo:export')")
    @Log(title = "测试单表", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, TestDemo testDemo)
    {
        List<TestDemo> list = testDemoService.selectTestDemoList(testDemo);
        ExcelUtil<TestDemo> util = new ExcelUtil<TestDemo>(TestDemo.class);
        util.exportExcel(response, list, "测试单表数据");
    }

    @PreAuthorize("@ss.hasPermi('demo:demo:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(testDemoService.selectTestDemoById(id));
    }

    @PreAuthorize("@ss.hasPermi('demo:demo:add')")
    @Log(title = "测试单表", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody TestDemo testDemo)
    {
        testDemo.setCreateBy(getUsername());
        return toAjax(testDemoService.insertTestDemo(testDemo));
    }

    @PreAuthorize("@ss.hasPermi('demo:demo:edit')")
    @Log(title = "测试单表", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody TestDemo testDemo)
    {
        testDemo.setUpdateBy(getUsername());
        return toAjax(testDemoService.updateTestDemo(testDemo));
    }

    @PreAuthorize("@ss.hasPermi('demo:demo:remove')")
    @Log(title = "测试单表", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(testDemoService.deleteTestDemoByIds(ids));
    }
}
