package com.ruoyi.flowable.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.history.HistoricProcessInstanceQuery;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.flowable.dto.FlowInstanceStartDto;
import com.ruoyi.flowable.service.FlowInstanceService;
import com.ruoyi.flowable.service.FlowTaskService;

/**
 * 流程实例(发起、查询、撤回、催办、流程图、审批记录、终止)
 */
@RestController
@RequestMapping("/flow/instance")
public class FlowInstanceController extends BaseController
{
    @Autowired
    private RuntimeService runtimeService;
    @Autowired
    private HistoryService historyService;
    @Autowired
    private FlowInstanceService flowInstanceService;
    @Autowired
    private FlowTaskService flowTaskService;

    @PreAuthorize("@ss.hasPermi('flow:instance:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) Boolean finished,
            @RequestParam(required = false) Boolean myOnly,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize)
    {
        HistoricProcessInstanceQuery query = historyService.createHistoricProcessInstanceQuery()
                .orderByProcessInstanceStartTime().desc();
        if (Boolean.TRUE.equals(myOnly))
        {
            // 已发任务:仅当前登录人发起的实例
            query.startedBy(SecurityUtils.getUsername());
        }
        if (Boolean.TRUE.equals(finished))
        {
            query.finished();
        }
        else if (Boolean.FALSE.equals(finished))
        {
            query.unfinished();
        }
        long total = query.count();
        List<HistoricProcessInstance> list = query.listPage((pageNum - 1) * pageSize, pageSize);
        List<Map<String, Object>> rows = new ArrayList<>();
        List<String> runningIds = new ArrayList<>();
        for (HistoricProcessInstance hi : list)
        {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", hi.getId());
            row.put("name", hi.getName());
            row.put("businessKey", hi.getBusinessKey());
            row.put("processDefinitionName", hi.getProcessDefinitionName());
            row.put("processDefinitionKey", hi.getProcessDefinitionKey());
            row.put("processDefinitionVersion", hi.getProcessDefinitionVersion());
            row.put("startUserId", hi.getStartUserId());
            row.put("startTime", hi.getStartTime());
            row.put("endTime", hi.getEndTime());
            row.put("deleteReason", hi.getDeleteReason());
            rows.add(row);
            if (hi.getEndTime() == null)
            {
                runningIds.add(hi.getId());
            }
        }
        // 运行中实例回填当前流程节点(状态列展示审批进度)
        Map<String, String> nodeNames = flowTaskService.activeNodeNameMapOf(runningIds);
        for (Map<String, Object> row : rows)
        {
            String nodeName = nodeNames.get((String) row.get("id"));
            if (nodeName != null)
            {
                row.put("currentNodeName", nodeName);
            }
        }
        TableDataInfo table = new TableDataInfo();
        table.setRows(rows);
        table.setTotal(total);
        table.setCode(200);
        table.setMsg("查询成功");
        return table;
    }

    /** 发起流程实例(支持 businessKey/名称/变量,业务单据经 businessKey 关联流程) */
    @PreAuthorize("@ss.hasPermi('flow:instance:start')")
    @PostMapping("/start/{definitionId}")
    public AjaxResult start(@PathVariable String definitionId,
            @RequestBody(required = false) FlowInstanceStartDto dto)
    {
        ProcessInstance instance = flowInstanceService.start(definitionId, dto);
        return AjaxResult.success("流程已发起", instance.getId());
    }

    /** 实例详情(含任务节点与业务标识) */
    @PreAuthorize("@ss.hasPermi('flow:instance:query')")
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable String id)
    {
        HistoricProcessInstance hi = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(id).singleResult();
        if (hi == null)
        {
            return AjaxResult.error("流程实例不存在");
        }
        List<HistoricTaskInstance> tasks = historyService.createHistoricTaskInstanceQuery()
                .processInstanceId(id).orderByHistoricTaskInstanceStartTime().asc().list();
        List<Map<String, Object>> taskRows = new ArrayList<>();
        for (HistoricTaskInstance t : tasks)
        {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", t.getId());
            row.put("name", t.getName());
            row.put("taskDefinitionKey", t.getTaskDefinitionKey());
            row.put("assignee", t.getAssignee());
            row.put("startTime", t.getCreateTime());
            row.put("endTime", t.getEndTime());
            row.put("deleteReason", t.getDeleteReason());
            taskRows.add(row);
        }
        return AjaxResult.success()
                .put("id", hi.getId())
                .put("name", hi.getName())
                .put("businessKey", hi.getBusinessKey())
                .put("processDefinitionName", hi.getProcessDefinitionName())
                .put("startUserId", hi.getStartUserId())
                .put("startTime", hi.getStartTime())
                .put("endTime", hi.getEndTime())
                .put("deleteReason", hi.getDeleteReason())
                .put("tasks", taskRows);
    }

    /** 撤回:发起人将运行中流程拉回发起人节点,修改后可重新提交 */
    @PreAuthorize("@ss.hasPermi('flow:task:withdraw')")
    @PostMapping("/withdraw/{id}")
    public AjaxResult withdraw(@PathVariable String id,
            @RequestParam(required = false) String comment)
    {
        flowInstanceService.withdraw(id, comment);
        return AjaxResult.success("已撤回");
    }

    /** 催办:发起人或管理员提醒当前办理人(写入审批记录) */
    @PreAuthorize("@ss.hasPermi('flow:task:remind')")
    @PostMapping("/remind/{id}")
    public AjaxResult remind(@PathVariable String id,
            @RequestParam(required = false) String message)
    {
        flowInstanceService.remind(id, message);
        return AjaxResult.success("已催办");
    }

    /** 运行态流程图(定义 XML + 已完成/进行中节点) */
    @PreAuthorize("@ss.hasAnyPermi('flow:instance:query,flow:task:todo')")
    @GetMapping("/diagram/{id}")
    public AjaxResult diagram(@PathVariable String id)
    {
        return AjaxResult.success().put("diagram", flowInstanceService.diagram(id));
    }

    /** 审批记录(按任务节点聚合的意见时间线) */
    @PreAuthorize("@ss.hasAnyPermi('flow:instance:query,flow:task:todo')")
    @GetMapping("/timeline/{id}")
    public AjaxResult timeline(@PathVariable String id)
    {
        return AjaxResult.success().put("rows", flowTaskService.timeline(id));
    }

    /** 终止运行中的实例(保留历史,流程图与审批记录可继续查看) */
    @PreAuthorize("@ss.hasPermi('flow:instance:remove')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable String id)
    {
        ProcessInstance instance = runtimeService.createProcessInstanceQuery()
                .processInstanceId(id).singleResult();
        if (instance == null)
        {
            return AjaxResult.error("流程不存在或已结束");
        }
        runtimeService.deleteProcessInstance(id, "管理员终止");
        return AjaxResult.success();
    }
}
