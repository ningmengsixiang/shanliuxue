package com.ruoyi.flowable.controller;

import java.io.IOException;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.exception.file.InvalidExtensionException;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.flowable.domain.FlowAttachment;
import com.ruoyi.flowable.service.FlowAttachmentService;

/**
 * 流程审批附件(上传/列表/下载/删除)
 */
@RestController
@RequestMapping("/flow/attachment")
public class FlowAttachmentController extends BaseController
{
    private static final String VIEW_PERMISSIONS =
            "'flow:task:todo,flow:task:done,flow:task:my,flow:instance:list,flow:cc:list,flow:notify:list'";

    @Autowired
    private FlowAttachmentService flowAttachmentService;

    /** 上传附件到当前任务(写入审批记录) */
    @PreAuthorize("@ss.hasAnyPermi(" + VIEW_PERMISSIONS + ")")
    @Log(title = "流程附件", businessType = BusinessType.INSERT)
    @PostMapping("/upload/{taskId}")
    public AjaxResult upload(@PathVariable String taskId, @RequestParam("file") MultipartFile file)
            throws IOException, InvalidExtensionException
    {
        return AjaxResult.success("上传成功", flowAttachmentService.upload(taskId, file));
    }

    /** 实例附件列表 */
    @PreAuthorize("@ss.hasAnyPermi(" + VIEW_PERMISSIONS + ")")
    @GetMapping("/list/{instanceId}")
    public AjaxResult list(@PathVariable String instanceId)
    {
        return AjaxResult.success().put("rows", flowAttachmentService.list(instanceId));
    }

    /** 下载附件(流式,附件存在且实例可见) */
    @PreAuthorize("@ss.hasAnyPermi(" + VIEW_PERMISSIONS + ")")
    @GetMapping("/download/{id}")
    public void download(@PathVariable Long id, HttpServletResponse response) throws IOException
    {
        FlowAttachment attachment = flowAttachmentService.requireViewable(id);
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        FileUtils.setAttachmentResponseHeader(response, attachment.getFileName());
        FileUtils.writeBytes(flowAttachmentService.diskPath(attachment), response.getOutputStream());
    }

    /** 删除附件(上传人或管理员) */
    @PreAuthorize("@ss.hasAnyPermi(" + VIEW_PERMISSIONS + ")")
    @Log(title = "流程附件", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        flowAttachmentService.delete(ids);
        return AjaxResult.success("附件已删除");
    }
}
