package com.ruoyi.flowable.service;

import java.io.IOException;
import java.util.List;

import org.flowable.engine.HistoryService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.task.api.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ruoyi.common.config.RuoYiConfig;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.exception.file.InvalidExtensionException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.file.FileUploadUtils;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.flowable.domain.FlowAttachment;
import com.ruoyi.flowable.mapper.FlowAttachmentMapper;

/**
 * 流程审批附件:任务办理人/发起人/管理员可上传,加入审批记录;实例可见人可下载
 */
@Service
public class FlowAttachmentService
{
    /** 允许的附件类型(图片/文档/压缩包) */
    private static final String[] ALLOWED_EXTENSIONS = {
            "jpg", "jpeg", "png", "gif", "bmp", "webp",
            "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt",
            "zip", "rar", "7z" };

    @Autowired
    private HistoryService historyService;
    @Autowired
    private FlowTaskService flowTaskService;
    @Autowired
    private FlowAttachmentMapper attachmentMapper;

    /** 上传附件(校验审核权限与文件类型,写入审批记录) */
    public FlowAttachment upload(String taskId, MultipartFile file) throws IOException, InvalidExtensionException
    {
        Task task = flowTaskService.requireExistingTask(taskId);
        requireUploadPermission(task);
        if (file == null || file.isEmpty())
        {
            throw new ServiceException("请选择要上传的文件");
        }
        String originalName = StringUtils.isNotEmpty(file.getOriginalFilename())
                ? file.getOriginalFilename() : "附件";
        String pathFileName = FileUploadUtils.upload(RuoYiConfig.getProfile() + "/flow", file, ALLOWED_EXTENSIONS);
        HistoricProcessInstance instance = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(task.getProcessInstanceId()).singleResult();
        String username = SecurityUtils.getUsername();
        FlowAttachment attachment = new FlowAttachment();
        attachment.setInstanceId(task.getProcessInstanceId());
        attachment.setTaskId(taskId);
        attachment.setProcessName(instance == null ? null : instance.getProcessDefinitionName());
        attachment.setBusinessKey(instance == null ? null : instance.getBusinessKey());
        attachment.setNodeName(task.getName());
        attachment.setFileName(originalName);
        attachment.setFilePath(pathFileName);
        attachment.setFileSize(file.getSize());
        attachment.setContentType(file.getContentType());
        attachment.setUploader(username);
        attachment.setCreateBy(username);
        attachmentMapper.insertFlowAttachment(attachment);
        flowTaskService.addComment(taskId, task.getProcessInstanceId(),
                FlowTaskService.COMMENT_ATTACH, "上传附件:" + originalName);
        return attachment;
    }

    /** 实例附件列表(实例可见人) */
    public List<FlowAttachment> list(String instanceId)
    {
        flowTaskService.assertViewable(instanceId);
        return attachmentMapper.selectAttachmentList(instanceId);
    }

    /** 下载前校验:附件存在且当前登录人可查看所属实例 */
    public FlowAttachment requireViewable(Long id)
    {
        FlowAttachment attachment = attachmentMapper.selectAttachmentById(id);
        if (attachment == null)
        {
            throw new ServiceException("附件不存在或已删除");
        }
        flowTaskService.assertViewable(attachment.getInstanceId());
        return attachment;
    }

    /** 删除附件(上传人本人或管理员),同时清理磁盘文件 */
    public void delete(Long[] ids)
    {
        if (ids == null)
        {
            return;
        }
        String username = SecurityUtils.getUsername();
        boolean admin = SecurityUtils.getLoginUser().getUser().isAdmin();
        for (Long id : ids)
        {
            FlowAttachment attachment = attachmentMapper.selectAttachmentById(id);
            if (attachment == null)
            {
                continue;
            }
            if (!admin && !username.equals(attachment.getUploader()))
            {
                throw new ServiceException("仅上传人或管理员可删除附件");
            }
            attachmentMapper.deleteAttachmentByIds(new Long[] { id });
            deleteDiskFile(attachment.getFilePath());
        }
    }

    /** 附件磁盘路径(/profile/... 映射到 profile 目录) */
    public String diskPath(FlowAttachment attachment)
    {
        String pathFileName = attachment.getFilePath();
        if (StringUtils.isEmpty(pathFileName) || !pathFileName.startsWith(Constants.RESOURCE_PREFIX))
        {
            throw new ServiceException("附件路径无效");
        }
        return RuoYiConfig.getProfile() + StringUtils.substringAfter(pathFileName, Constants.RESOURCE_PREFIX);
    }

    private void requireUploadPermission(Task task)
    {
        String username = SecurityUtils.getUsername();
        boolean admin = SecurityUtils.getLoginUser().getUser().isAdmin();
        if (admin || flowTaskService.isOperable(task))
        {
            return;
        }
        HistoricProcessInstance instance = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(task.getProcessInstanceId()).singleResult();
        if (instance != null && username.equals(instance.getStartUserId()))
        {
            return;
        }
        throw new ServiceException("仅任务办理人、发起人或管理员可上传附件");
    }

    private void deleteDiskFile(String pathFileName)
    {
        if (StringUtils.isEmpty(pathFileName) || !pathFileName.startsWith(Constants.RESOURCE_PREFIX))
        {
            return;
        }
        FileUtils.deleteFile(RuoYiConfig.getProfile()
                + StringUtils.substringAfter(pathFileName, Constants.RESOURCE_PREFIX));
    }
}
