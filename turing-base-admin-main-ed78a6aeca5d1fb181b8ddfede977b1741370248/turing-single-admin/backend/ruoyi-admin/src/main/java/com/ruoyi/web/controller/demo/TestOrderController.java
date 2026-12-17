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
import com.ruoyi.system.domain.TestOrder;
import com.ruoyi.system.service.ITestOrderService;

/**
 * 测试主从(订单)Controller
 */
@RestController
@RequestMapping("/demo/order")
public class TestOrderController extends BaseController
{
    @Autowired
    private ITestOrderService testOrderService;

    @PreAuthorize("@ss.hasPermi('demo:order:list')")
    @GetMapping("/list")
    public TableDataInfo list(TestOrder testOrder)
    {
        startPage();
        List<TestOrder> list = testOrderService.selectTestOrderList(testOrder);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('demo:order:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(testOrderService.selectTestOrderById(id));
    }

    @PreAuthorize("@ss.hasPermi('demo:order:add')")
    @Log(title = "测试主从订单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody TestOrder testOrder)
    {
        testOrder.setCreateBy(getUsername());
        return toAjax(testOrderService.insertTestOrder(testOrder));
    }

    @PreAuthorize("@ss.hasPermi('demo:order:edit')")
    @Log(title = "测试主从订单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody TestOrder testOrder)
    {
        testOrder.setUpdateBy(getUsername());
        return toAjax(testOrderService.updateTestOrder(testOrder));
    }

    @PreAuthorize("@ss.hasPermi('demo:order:remove')")
    @Log(title = "测试主从订单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(testOrderService.deleteTestOrderByIds(ids));
    }
}
