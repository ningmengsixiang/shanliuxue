package com.ruoyi.flowable.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.flowable.dto.FlowCcSendDto;
import com.ruoyi.flowable.dto.FlowTaskAddSignDto;
import com.ruoyi.flowable.dto.FlowTaskCompleteDto;
import com.ruoyi.flowable.dto.FlowTaskRejectDto;
import com.ruoyi.flowable.dto.FlowTaskUserDto;
import com.ruoyi.flowable.service.FlowCcService;
import com.ruoyi.flowable.service.FlowTaskService;

/**
 * 流程任务(待办 / 已办 / 办理 / 指派 / 转办 / 委派 / 加签 / 驳回)
 */
@RestController
@RequestMapping("/flow/task")
public class FlowTaskController extends BaseController
{
    @Autowired
    private FlowTaskService flowTaskService;

    @Autowired
    private FlowCcService flowCcService;

    /** 待办任务(免领取:候选人可直接办理;含业务标识;支持流程名称/发起人/业务单号筛选) */
    @PreAuthorize("@ss.hasPermi('flow:task:todo')")
    @GetMapping("/todo")
    public TableDataInfo todo(@RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String processName,
            @RequestParam(required = false) String startUser,
            @RequestParam(required = false) String businessKey)
    {
        return flowTaskService.todo(pageNum, pageSize, processName, startUser, businessKey);
    }

    /** 已办任务(支持流程名称/发起人/业务单号筛选) */
    @PreAuthorize("@ss.hasPermi('flow:task:done')")
    @GetMapping("/done")
    public TableDataInfo done(@RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String processName,
            @RequestParam(required = false) String startUser,
            @RequestParam(required = false) String businessKey)
    {
        return flowTaskService.done(pageNum, pageSize, processName, startUser, businessKey);
    }

    /** 任务详情(活动任务办理模式 / 历史任务只读;taskId 与 instanceId 二选一) */
    @PreAuthorize("@ss.hasAnyPermi('flow:task:todo,flow:task:done,flow:task:my,flow:instance:list')")
    @GetMapping("/detail")
    public AjaxResult detail(@RequestParam(required = false) String taskId,
            @RequestParam(required = false) String instanceId)
    {
        if (StringUtils.isEmpty(taskId) && StringUtils.isEmpty(instanceId))
        {
            return AjaxResult.error("缺少任务或实例标识");
        }
        return AjaxResult.success(flowTaskService.detail(taskId, instanceId));
    }

    /** 转办/加签选人 */
    @PreAuthorize("@ss.hasPermi('flow:task:todo')")
    @GetMapping("/users")
    public AjaxResult users(@RequestParam(required = false) String keyword)
    {
        return AjaxResult.success().put("rows", flowTaskService.users(keyword));
    }

    /** 办理任务(候选任务免签收直接办理,意见写入审批记录) */
    @PreAuthorize("@ss.hasPermi('flow:task:todo')")
    @PostMapping("/complete/{taskId}")
    public AjaxResult complete(@PathVariable String taskId,
            @RequestBody(required = false) FlowTaskCompleteDto dto)
    {
        flowTaskService.complete(taskId, dto);
        return AjaxResult.success("办理完成");
    }

    /** 指派(管理员直接分配任务,无需对方领取) */
    @PreAuthorize("@ss.hasPermi('flow:task:assign')")
    @PostMapping("/assign/{taskId}")
    public AjaxResult assign(@PathVariable String taskId, @RequestBody FlowTaskUserDto dto)
    {
        flowTaskService.assign(taskId, dto);
        return AjaxResult.success("已指派");
    }

    /** 转办 */
    @PreAuthorize("@ss.hasPermi('flow:task:transfer')")
    @PostMapping("/transfer/{taskId}")
    public AjaxResult transfer(@PathVariable String taskId, @RequestBody FlowTaskUserDto dto)
    {
        flowTaskService.transfer(taskId, dto);
        return AjaxResult.success("已转办");
    }

    /** 委派(处理后退回本人确认) */
    @PreAuthorize("@ss.hasPermi('flow:task:delegate')")
    @PostMapping("/delegate/{taskId}")
    public AjaxResult delegate(@PathVariable String taskId, @RequestBody FlowTaskUserDto dto)
    {
        flowTaskService.delegate(taskId, dto);
        return AjaxResult.success("已委派");
    }

    /** 加签(前加签/后加签;会签节点动态追加会签人) */
    @PreAuthorize("@ss.hasPermi('flow:task:addsign')")
    @PostMapping("/addSign/{taskId}")
    public AjaxResult addSign(@PathVariable String taskId, @RequestBody FlowTaskAddSignDto dto)
    {
        flowTaskService.addSign(taskId, dto);
        return AjaxResult.success("已加签");
    }

    /** 减签(会签节点动态移除参与人) */
    @PreAuthorize("@ss.hasPermi('flow:task:removesign')")
    @PostMapping("/removeSign/{taskId}")
    public AjaxResult removeSign(@PathVariable String taskId, @RequestBody FlowTaskUserDto dto)
    {
        flowTaskService.removeSign(taskId, dto);
        return AjaxResult.success("已减签");
    }

    /** 抄送(办理人/发起人/管理员把当前任务抄送给其他人) */
    @PreAuthorize("@ss.hasPermi('flow:task:cc')")
    @PostMapping("/cc/{taskId}")
    public AjaxResult cc(@PathVariable String taskId, @RequestBody FlowCcSendDto dto)
    {
        flowCcService.send(taskId, dto);
        return AjaxResult.success("已抄送");
    }

    /** 可驳回的目标节点(本人已办理过的历史节点) */
    @PreAuthorize("@ss.hasPermi('flow:task:reject')")
    @GetMapping("/rejectNodes/{taskId}")
    public AjaxResult rejectNodes(@PathVariable String taskId)
    {
        return AjaxResult.success().put("rows", flowTaskService.rejectNodes(taskId));
    }

    /** 驳回(拉回目标节点,并行分支一并收回) */
    @PreAuthorize("@ss.hasPermi('flow:task:reject')")
    @PostMapping("/reject/{taskId}")
    public AjaxResult reject(@PathVariable String taskId, @RequestBody FlowTaskRejectDto dto)
    {
        flowTaskService.reject(taskId, dto);
        return AjaxResult.success("已驳回");
    }
}
