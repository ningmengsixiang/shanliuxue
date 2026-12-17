package com.ruoyi.flowable.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.flowable.domain.FlowAttachment;

/**
 * 流程审批附件 数据层
 */
public interface FlowAttachmentMapper
{
    int insertFlowAttachment(FlowAttachment attachment);

    List<FlowAttachment> selectAttachmentList(@Param("instanceId") String instanceId);

    FlowAttachment selectAttachmentById(Long id);

    int deleteAttachmentByIds(@Param("ids") Long[] ids);
}
