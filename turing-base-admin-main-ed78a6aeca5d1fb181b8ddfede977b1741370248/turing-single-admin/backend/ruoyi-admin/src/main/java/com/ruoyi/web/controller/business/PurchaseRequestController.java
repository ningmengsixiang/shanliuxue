package com.ruoyi.web.controller.business;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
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

import com.ruoyi.business.domain.PurchaseRequest;
import com.ruoyi.business.service.IPurchaseRequestService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.flowable.dto.FlowInstanceStartDto;
import com.ruoyi.flowable.dto.FlowTaskCompleteDto;
import com.ruoyi.flowable.service.FlowInstanceService;
import com.ruoyi.flowable.service.FlowTaskService;

/**
 * 采购申请(业务单据驱动流程:提交发起、驳回修改重提、撤回、审批进度查看)
 */
@RestController
@RequestMapping("/business/purchase")
public class PurchaseRequestController extends BaseController
{
    /** 采购审批流程定义 key(与演示流程一致) */
    private static final String PROCESS_KEY = "purchase_approval";

    /** 发起人节点(驳回/撤回的停靠节点) */
    private static final String SUBMIT_NODE = "submitApply";

    @Autowired
    private IPurchaseRequestService purchaseService;
    @Autowired
    private FlowInstanceService flowInstanceService;
    @Autowired
    private FlowTaskService flowTaskService;
    @Autowired
    private RepositoryService repositoryService;

    /** 采购申请列表(审批中单据附带当前流程节点,待办单据附带"处理"任务ID) */
    @PreAuthorize("@ss.hasPermi('business:purchase:list')")
    @GetMapping("/list")
    public TableDataInfo list(PurchaseRequest query)
    {
        startPage();
        List<PurchaseRequest> list = purchaseService.selectPurchaseRequestList(query);
        markHandleable(list);
        markCurrentNode(list);
        return getDataTable(list);
    }

    /** 按单号查询(流程任务详情业务页签加载单据,退回至发起人时带可编辑标记) */
    @PreAuthorize("@ss.hasAnyPermi('business:purchase:query,flow:task:todo')")
    @GetMapping("/by-no/{requestNo}")
    public AjaxResult getByNo(@PathVariable String requestNo)
    {
        PurchaseRequest purchaseRequest = purchaseService.selectPurchaseRequestByRequestNo(requestNo);
        if (purchaseRequest == null)
        {
            return AjaxResult.error("单据不存在");
        }
        purchaseRequest.setEditable(isEditable(purchaseRequest)
                && (SecurityUtils.getLoginUser().getUser().isAdmin()
                        || SecurityUtils.getUsername().equals(purchaseRequest.getCreateBy())));
        return AjaxResult.success(purchaseRequest);
    }

    /** 新建采购申请(草稿) */
    @PreAuthorize("@ss.hasPermi('business:purchase:add')")
    @Log(title = "采购申请", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody PurchaseRequest purchaseRequest)
    {
        purchaseService.insertPurchaseRequest(purchaseRequest);
        return AjaxResult.success("采购申请已创建", purchaseRequest);
    }

    /** 修改采购申请(草稿或流程停在发起人节点) */
    @PreAuthorize("@ss.hasPermi('business:purchase:edit')")
    @Log(title = "采购申请", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody PurchaseRequest purchaseRequest)
    {
        PurchaseRequest existing = purchaseService.selectPurchaseRequestById(purchaseRequest.getId());
        if (existing == null)
        {
            return AjaxResult.error("采购申请不存在");
        }
        if (!isEditable(existing))
        {
            return AjaxResult.error("当前状态不可修改,仅草稿或驳回至发起人时可编辑");
        }
        requireCreator(existing);
        purchaseService.updatePurchaseRequest(purchaseRequest);
        if (StringUtils.isNotEmpty(existing.getProcessInstanceId()))
        {
            flowInstanceService.syncVariables(existing.getProcessInstanceId(), buildVariables(purchaseRequest));
        }
        return AjaxResult.success("采购申请已更新");
    }

    /** 删除采购申请(仅草稿,申请人本人或管理员) */
    @PreAuthorize("@ss.hasPermi('business:purchase:remove')")
    @Log(title = "采购申请", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        for (Long id : ids)
        {
            PurchaseRequest purchaseRequest = purchaseService.selectPurchaseRequestById(id);
            if (purchaseRequest == null || !"0".equals(purchaseRequest.getStatus()))
            {
                return AjaxResult.error("仅草稿状态的采购申请可删除");
            }
            requireCreator(purchaseRequest);
        }
        return toAjax(purchaseService.deletePurchaseRequestByIds(ids));
    }

    /** 提交采购申请:发起流程并把发起人节点自动提交到部门经理审批 */
    @PreAuthorize("@ss.hasPermi('business:purchase:submit')")
    @Log(title = "采购申请", businessType = BusinessType.UPDATE)
    @PostMapping("/submit/{id}")
    public AjaxResult submit(@PathVariable Long id)
    {
        PurchaseRequest purchaseRequest = purchaseService.selectPurchaseRequestById(id);
        if (purchaseRequest == null)
        {
            return AjaxResult.error("采购申请不存在");
        }
        if (!"0".equals(purchaseRequest.getStatus()))
        {
            return AjaxResult.error("仅草稿状态可提交");
        }
        requireCreator(purchaseRequest);
        ProcessDefinition definition = latestDefinition();
        FlowInstanceStartDto startDto = new FlowInstanceStartDto();
        startDto.setBusinessKey(purchaseRequest.getRequestNo());
        startDto.setName(purchaseRequest.getTitle());
        startDto.setVariables(buildVariables(purchaseRequest));
        ProcessInstance instance = flowInstanceService.start(definition.getId(), startDto);
        Task submitTask = flowTaskService.activeTaskOf(instance.getId(), SUBMIT_NODE);
        if (submitTask != null)
        {
            FlowTaskCompleteDto completeDto = new FlowTaskCompleteDto();
            completeDto.setComment("提交采购申请");
            flowTaskService.complete(submitTask.getId(), completeDto);
        }
        PurchaseRequest update = new PurchaseRequest();
        update.setId(purchaseRequest.getId());
        update.setProcessInstanceId(instance.getId());
        update.setStatus("1");
        purchaseService.updatePurchaseRequest(update);
        return AjaxResult.success("已提交,进入审批流程", instance.getId());
    }

    /** 重新提交:流程停在发起人节点时,保存修改并把最新数据提交回审批链 */
    @PreAuthorize("@ss.hasPermi('business:purchase:submit')")
    @Log(title = "采购申请", businessType = BusinessType.UPDATE)
    @PostMapping("/resubmit/{id}")
    public AjaxResult resubmit(@PathVariable Long id, @Validated @RequestBody PurchaseRequest purchaseRequest)
    {
        PurchaseRequest existing = purchaseService.selectPurchaseRequestById(id);
        if (existing == null || StringUtils.isEmpty(existing.getProcessInstanceId()))
        {
            return AjaxResult.error("采购申请不存在或尚未提交");
        }
        Task submitTask = flowTaskService.activeTaskOf(existing.getProcessInstanceId(), SUBMIT_NODE);
        if (submitTask == null || !SecurityUtils.getUsername().equals(submitTask.getAssignee()))
        {
            return AjaxResult.error("流程当前不在发起人修改环节");
        }
        purchaseRequest.setId(id);
        purchaseService.updatePurchaseRequest(purchaseRequest);
        PurchaseRequest latest = purchaseService.selectPurchaseRequestById(id);
        flowInstanceService.syncVariables(existing.getProcessInstanceId(), buildVariables(latest));
        FlowTaskCompleteDto completeDto = new FlowTaskCompleteDto();
        completeDto.setComment(StringUtils.isNotEmpty(purchaseRequest.getRemark())
                ? purchaseRequest.getRemark() : "重新提交采购申请");
        flowTaskService.complete(submitTask.getId(), completeDto);
        return AjaxResult.success("已重新提交");
    }

    /** 保存预算核减意见:预算校验页签对当前办理节点可写时才放行,并写入审批记录 */
    @PreAuthorize("@ss.hasAnyPermi('flow:task:todo,business:purchase:edit')")
    @Log(title = "采购申请-预算校验", businessType = BusinessType.UPDATE)
    @PutMapping("/budget/{id}")
    public AjaxResult saveBudget(@PathVariable Long id, @RequestBody PurchaseRequest purchaseRequest)
    {
        PurchaseRequest existing = purchaseService.selectPurchaseRequestById(id);
        if (existing == null || StringUtils.isEmpty(existing.getProcessInstanceId()))
        {
            return AjaxResult.error("采购申请不存在或尚未提交");
        }
        String opinion = StringUtils.trim(purchaseRequest.getBudgetOpinion());
        if (StringUtils.isEmpty(opinion))
        {
            return AjaxResult.error("请填写预算核减意见");
        }
        Task task = flowTaskService.requireEditableTabTask(existing.getProcessInstanceId(), "budget");
        purchaseService.updatePurchaseBudget(id, opinion, String.valueOf(SecurityUtils.getUserId()));
        flowTaskService.addComment(task.getId(), task.getProcessInstanceId(),
                FlowTaskService.COMMENT_BUDGET, "预算校验:" + opinion);
        return AjaxResult.success("预算核减意见已保存");
    }

    /* ------------------------------ 内部方法 ------------------------------ */

    /** 批量标记当前登录人可办理的审批任务(业务列表"处理"入口,发起人节点除外) */
    private void markHandleable(List<PurchaseRequest> list)
    {
        Set<String> processInstanceIds = list.stream()
                .map(PurchaseRequest::getProcessInstanceId)
                .filter(StringUtils::isNotEmpty)
                .collect(Collectors.toSet());
        Map<String, String> handleTasks = flowTaskService.operableTaskMapOf(processInstanceIds, SUBMIT_NODE);
        for (PurchaseRequest row : list)
        {
            row.setHandleTaskId(StringUtils.isEmpty(row.getProcessInstanceId())
                    ? null : handleTasks.get(row.getProcessInstanceId()));
        }
    }

    /** 批量标记审批中单据的当前流程节点名称(列表状态列展示审批进度) */
    private void markCurrentNode(List<PurchaseRequest> list)
    {
        Set<String> processInstanceIds = list.stream()
                .filter(row -> "1".equals(row.getStatus()))
                .map(PurchaseRequest::getProcessInstanceId)
                .filter(StringUtils::isNotEmpty)
                .collect(Collectors.toSet());
        Map<String, String> nodeNames = flowTaskService.activeNodeNameMapOf(processInstanceIds);
        for (PurchaseRequest row : list)
        {
            if ("1".equals(row.getStatus()) && StringUtils.isNotEmpty(row.getProcessInstanceId()))
            {
                row.setCurrentNodeName(nodeNames.get(row.getProcessInstanceId()));
            }
        }
    }

    private boolean isEditable(PurchaseRequest purchaseRequest)
    {
        if ("0".equals(purchaseRequest.getStatus()))
        {
            return true;
        }
        if (StringUtils.isEmpty(purchaseRequest.getProcessInstanceId()))
        {
            return false;
        }
        Task submitTask = flowTaskService.activeTaskOf(purchaseRequest.getProcessInstanceId(), SUBMIT_NODE);
        return submitTask != null && SecurityUtils.getUsername().equals(submitTask.getAssignee());
    }

    private void requireCreator(PurchaseRequest purchaseRequest)
    {
        boolean admin = SecurityUtils.getLoginUser().getUser().isAdmin();
        if (!admin && !SecurityUtils.getUsername().equals(purchaseRequest.getCreateBy()))
        {
            throw new ServiceException("仅申请人本人可操作该采购申请");
        }
    }

    private ProcessDefinition latestDefinition()
    {
        ProcessDefinition definition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionKey(PROCESS_KEY)
                .latestVersion()
                .singleResult();
        if (definition == null)
        {
            throw new ServiceException("采购审批流程未部署,请先在「流程管理-流程模型」中部署");
        }
        if (definition.isSuspended())
        {
            throw new ServiceException("采购审批流程已挂起,暂不可提交");
        }
        return definition;
    }

    /** 业务字段 → 流程变量(网关条件与节点指派依赖这些变量) */
    private Map<String, Object> buildVariables(PurchaseRequest purchaseRequest)
    {
        Map<String, Object> variables = new HashMap<>();
        variables.put("requestNo", purchaseRequest.getRequestNo());
        variables.put("title", purchaseRequest.getTitle());
        variables.put("category", purchaseRequest.getCategory());
        variables.put("amount", purchaseRequest.getAmount() == null ? 0D : purchaseRequest.getAmount().doubleValue());
        variables.put("applicant", purchaseRequest.getApplicantName());
        variables.put("deptName", purchaseRequest.getDeptName());
        return variables;
    }
}
