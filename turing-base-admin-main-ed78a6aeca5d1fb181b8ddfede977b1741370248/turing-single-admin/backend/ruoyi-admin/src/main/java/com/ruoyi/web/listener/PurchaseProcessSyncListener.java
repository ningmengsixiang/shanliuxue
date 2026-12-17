package com.ruoyi.web.listener;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import com.ruoyi.business.service.IPurchaseRequestService;
import com.ruoyi.flowable.event.FlowProcessFinishedEvent;

/**
 * 流程结束回写采购申请状态:正常完成→已通过(2),终止→已终止(3)
 */
@Component
public class PurchaseProcessSyncListener
{
    @Autowired
    private IPurchaseRequestService purchaseService;

    @EventListener
    public void onProcessFinished(FlowProcessFinishedEvent event)
    {
        purchaseService.updateStatusByProcessInstanceId(event.getProcessInstanceId(),
                event.isTerminated() ? "3" : "2");
    }
}
