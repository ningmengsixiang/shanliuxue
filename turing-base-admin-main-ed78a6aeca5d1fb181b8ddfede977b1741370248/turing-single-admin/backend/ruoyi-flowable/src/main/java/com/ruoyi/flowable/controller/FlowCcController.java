package com.ruoyi.flowable.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.flowable.service.FlowCcService;

/**
 * 流程抄送(我的抄送 / 已读标记)
 */
@RestController
@RequestMapping("/flow/cc")
public class FlowCcController extends BaseController
{
    @Autowired
    private FlowCcService flowCcService;

    /** 我的抄送列表(按接收人) */
    @PreAuthorize("@ss.hasPermi('flow:cc:list')")
    @GetMapping("/my")
    public TableDataInfo my(@RequestParam(required = false) String readFlag)
    {
        startPage();
        return getDataTable(flowCcService.myList(readFlag));
    }

    /** 未读抄送数量 */
    @PreAuthorize("@ss.hasPermi('flow:cc:list')")
    @GetMapping("/unreadCount")
    public AjaxResult unreadCount()
    {
        return AjaxResult.success().put("count", flowCcService.unreadCount());
    }

    /** 标记已读 */
    @PreAuthorize("@ss.hasPermi('flow:cc:list')")
    @PutMapping("/read/{ids}")
    public AjaxResult read(@PathVariable Long[] ids)
    {
        flowCcService.markRead(ids);
        return AjaxResult.success();
    }
}
