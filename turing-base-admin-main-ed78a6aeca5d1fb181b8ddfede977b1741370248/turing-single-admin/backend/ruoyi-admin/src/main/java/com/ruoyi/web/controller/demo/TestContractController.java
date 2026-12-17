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
import com.ruoyi.system.domain.TestContract;
import com.ruoyi.system.service.ITestContractService;

/**
 * 测试复杂表单(合同)Controller
 */
@RestController
@RequestMapping("/demo/contract")
public class TestContractController extends BaseController
{
    @Autowired
    private ITestContractService testContractService;

    @PreAuthorize("@ss.hasPermi('demo:contract:list')")
    @GetMapping("/list")
    public TableDataInfo list(TestContract testContract)
    {
        startPage();
        List<TestContract> list = testContractService.selectTestContractList(testContract);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('demo:contract:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(testContractService.selectTestContractById(id));
    }

    @PreAuthorize("@ss.hasPermi('demo:contract:add')")
    @Log(title = "测试合同", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody TestContract testContract)
    {
        testContract.setCreateBy(getUsername());
        return toAjax(testContractService.insertTestContract(testContract));
    }

    @PreAuthorize("@ss.hasPermi('demo:contract:edit')")
    @Log(title = "测试合同", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody TestContract testContract)
    {
        testContract.setUpdateBy(getUsername());
        return toAjax(testContractService.updateTestContract(testContract));
    }

    @PreAuthorize("@ss.hasPermi('demo:contract:remove')")
    @Log(title = "测试合同", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(testContractService.deleteTestContractByIds(ids));
    }
}
