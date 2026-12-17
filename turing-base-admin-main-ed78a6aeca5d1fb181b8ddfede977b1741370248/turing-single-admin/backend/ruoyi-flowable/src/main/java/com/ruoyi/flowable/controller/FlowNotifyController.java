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
import com.ruoyi.flowable.service.FlowNotifyService;

/**
 * 流程通知(催办消息中心)
 */
@RestController
@RequestMapping("/flow/notify")
public class FlowNotifyController extends BaseController
{
    @Autowired
    private FlowNotifyService flowNotifyService;

    /** 我的消息列表(按接收人) */
    @PreAuthorize("@ss.hasPermi('flow:notify:list')")
    @GetMapping("/my")
    public TableDataInfo my(@RequestParam(required = false) String readFlag)
    {
        startPage();
        return getDataTable(flowNotifyService.myList(readFlag));
    }

    /** 未读消息数量 */
    @PreAuthorize("@ss.hasPermi('flow:notify:list')")
    @GetMapping("/unreadCount")
    public AjaxResult unreadCount()
    {
        return AjaxResult.success().put("count", flowNotifyService.unreadCount());
    }

    /** 标记已读 */
    @PreAuthorize("@ss.hasPermi('flow:notify:list')")
    @PutMapping("/read/{ids}")
    public AjaxResult read(@PathVariable Long[] ids)
    {
        flowNotifyService.markRead(ids);
        return AjaxResult.success();
    }
}
