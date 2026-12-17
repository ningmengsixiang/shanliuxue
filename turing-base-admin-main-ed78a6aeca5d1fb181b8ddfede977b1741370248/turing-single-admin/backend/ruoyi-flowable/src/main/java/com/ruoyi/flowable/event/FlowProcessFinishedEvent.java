package com.ruoyi.flowable.event;

import org.springframework.context.ApplicationEvent;

/**
 * 流程实例结束事件(正常完成或终止),用于业务单据回写状态
 */
public class FlowProcessFinishedEvent extends ApplicationEvent
{
    private static final long serialVersionUID = 1L;

    private final String processInstanceId;

    private final boolean terminated;

    public FlowProcessFinishedEvent(Object source, String processInstanceId, boolean terminated)
    {
        super(source);
        this.processInstanceId = processInstanceId;
        this.terminated = terminated;
    }

    public String getProcessInstanceId()
    {
        return processInstanceId;
    }

    public boolean isTerminated()
    {
        return terminated;
    }
}
