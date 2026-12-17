package com.ruoyi.business.domain;

import java.math.BigDecimal;
import java.util.Date;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 采购申请 biz_purchase_request(业务单据,经 businessKey 与流程关联)
 */
public class PurchaseRequest extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 申请ID */
    private Long id;

    /** 申请单号(业务标识,流程 businessKey) */
    private String requestNo;

    /** 申请标题 */
    @NotBlank(message = "申请标题不能为空")
    @Size(max = 100, message = "申请标题不能超过100个字符")
    private String title;

    /** 采购类别 */
    @Size(max = 20, message = "采购类别不能超过20个字符")
    private String category;

    /** 采购金额 */
    @NotNull(message = "采购金额不能为空")
    @DecimalMin(value = "0.01", message = "采购金额必须大于0")
    private BigDecimal amount;

    /** 建议供应商 */
    @Size(max = 100, message = "建议供应商不能超过100个字符")
    private String supplier;

    /** 用途说明 */
    @Size(max = 500, message = "用途说明不能超过500个字符")
    private String reason;

    /** 申请人ID */
    private Long applicantId;

    /** 申请人姓名 */
    private String applicantName;

    /** 申请人部门 */
    private String deptName;

    /** 流程实例ID */
    private String processInstanceId;

    /** 状态(0草稿 1审批中 2已通过 3已终止) */
    private String status;

    /** 预算核减意见(财务节点在预算校验页签填写) */
    @Size(max = 500, message = "预算核减意见不能超过500个字符")
    private String budgetOpinion;

    /** 预算校对人(用户ID) */
    private String budgetCheckBy;

    /** 预算校对人昵称(非持久化字段:按用户ID解析供展示) */
    private String budgetCheckName;

    /** 预算校对时间 */
    private Date budgetCheckTime;

    /** 当前是否可编辑(非持久化字段:草稿或流程停在发起人节点) */
    private Boolean editable;

    /** 当前登录人可办理的任务ID(非持久化字段:业务列表"处理"入口) */
    private String handleTaskId;

    /** 当前流程节点名称(非持久化字段:审批中单据的状态列展示) */
    private String currentNodeName;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getRequestNo()
    {
        return requestNo;
    }

    public void setRequestNo(String requestNo)
    {
        this.requestNo = requestNo;
    }

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getCategory()
    {
        return category;
    }

    public void setCategory(String category)
    {
        this.category = category;
    }

    public BigDecimal getAmount()
    {
        return amount;
    }

    public void setAmount(BigDecimal amount)
    {
        this.amount = amount;
    }

    public String getSupplier()
    {
        return supplier;
    }

    public void setSupplier(String supplier)
    {
        this.supplier = supplier;
    }

    public String getReason()
    {
        return reason;
    }

    public void setReason(String reason)
    {
        this.reason = reason;
    }

    public Long getApplicantId()
    {
        return applicantId;
    }

    public void setApplicantId(Long applicantId)
    {
        this.applicantId = applicantId;
    }

    public String getApplicantName()
    {
        return applicantName;
    }

    public void setApplicantName(String applicantName)
    {
        this.applicantName = applicantName;
    }

    public String getDeptName()
    {
        return deptName;
    }

    public void setDeptName(String deptName)
    {
        this.deptName = deptName;
    }

    public String getProcessInstanceId()
    {
        return processInstanceId;
    }

    public void setProcessInstanceId(String processInstanceId)
    {
        this.processInstanceId = processInstanceId;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getBudgetOpinion()
    {
        return budgetOpinion;
    }

    public void setBudgetOpinion(String budgetOpinion)
    {
        this.budgetOpinion = budgetOpinion;
    }

    public String getBudgetCheckBy()
    {
        return budgetCheckBy;
    }

    public void setBudgetCheckBy(String budgetCheckBy)
    {
        this.budgetCheckBy = budgetCheckBy;
    }

    public String getBudgetCheckName()
    {
        return budgetCheckName;
    }

    public void setBudgetCheckName(String budgetCheckName)
    {
        this.budgetCheckName = budgetCheckName;
    }

    public Date getBudgetCheckTime()
    {
        return budgetCheckTime;
    }

    public void setBudgetCheckTime(Date budgetCheckTime)
    {
        this.budgetCheckTime = budgetCheckTime;
    }

    public Boolean getEditable()
    {
        return editable;
    }

    public void setEditable(Boolean editable)
    {
        this.editable = editable;
    }

    public String getHandleTaskId()
    {
        return handleTaskId;
    }

    public void setHandleTaskId(String handleTaskId)
    {
        this.handleTaskId = handleTaskId;
    }

    public String getCurrentNodeName()
    {
        return currentNodeName;
    }

    public void setCurrentNodeName(String currentNodeName)
    {
        this.currentNodeName = currentNodeName;
    }
}
