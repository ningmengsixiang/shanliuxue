package com.ruoyi.business.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.business.domain.PurchaseRequest;
import com.ruoyi.business.mapper.PurchaseRequestMapper;
import com.ruoyi.business.service.IPurchaseRequestService;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.service.ISysUserService;

/**
 * 采购申请 服务实现
 */
@Service
public class PurchaseRequestServiceImpl implements IPurchaseRequestService
{
    @Autowired
    private PurchaseRequestMapper purchaseRequestMapper;

    @Autowired
    private ISysUserService userService;

    @Override
    public List<PurchaseRequest> selectPurchaseRequestList(PurchaseRequest query)
    {
        return purchaseRequestMapper.selectPurchaseRequestList(query);
    }

    @Override
    public PurchaseRequest selectPurchaseRequestById(Long id)
    {
        return purchaseRequestMapper.selectPurchaseRequestById(id);
    }

    @Override
    public PurchaseRequest selectPurchaseRequestByRequestNo(String requestNo)
    {
        PurchaseRequest purchaseRequest = purchaseRequestMapper.selectPurchaseRequestByRequestNo(requestNo);
        fillBudgetCheckName(purchaseRequest);
        return purchaseRequest;
    }

    @Override
    public int insertPurchaseRequest(PurchaseRequest purchaseRequest)
    {
        SysUser user = SecurityUtils.getLoginUser().getUser();
        purchaseRequest.setApplicantId(user.getUserId());
        purchaseRequest.setApplicantName(user.getNickName());
        if (user.getDept() != null)
        {
            purchaseRequest.setDeptName(user.getDept().getDeptName());
        }
        purchaseRequest.setRequestNo(nextRequestNo());
        purchaseRequest.setStatus("0");
        purchaseRequest.setCreateBy(SecurityUtils.getUsername());
        return purchaseRequestMapper.insertPurchaseRequest(purchaseRequest);
    }

    @Override
    public int updatePurchaseRequest(PurchaseRequest purchaseRequest)
    {
        purchaseRequest.setUpdateBy(SecurityUtils.getUsername());
        return purchaseRequestMapper.updatePurchaseRequest(purchaseRequest);
    }

    @Override
    public int deletePurchaseRequestByIds(Long[] ids)
    {
        return purchaseRequestMapper.deletePurchaseRequestByIds(ids);
    }

    @Override
    public void updateStatusByProcessInstanceId(String processInstanceId, String status)
    {
        if (StringUtils.isEmpty(processInstanceId))
        {
            return;
        }
        purchaseRequestMapper.updateStatusByProcessInstanceId(processInstanceId, status);
    }

    @Override
    public void updatePurchaseBudget(Long id, String opinion, String checkBy)
    {
        purchaseRequestMapper.updatePurchaseBudget(id, opinion, checkBy);
    }

    /** 校对人持久化用户ID,返回时解析昵称供前端展示 */
    private void fillBudgetCheckName(PurchaseRequest purchaseRequest)
    {
        if (purchaseRequest == null || StringUtils.isEmpty(purchaseRequest.getBudgetCheckBy())
                || !StringUtils.isNumeric(purchaseRequest.getBudgetCheckBy()))
        {
            return;
        }
        SysUser user = userService.selectUserById(Long.parseLong(purchaseRequest.getBudgetCheckBy()));
        if (user != null)
        {
            purchaseRequest.setBudgetCheckName(user.getNickName());
        }
    }

    /** 单号:PR + 日期 + 当日流水(如 PR20261208-0001) */
    private String nextRequestNo()
    {
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        return "PR" + date + "-" + String.format("%04d", purchaseRequestMapper.countToday() + 1);
    }
}
