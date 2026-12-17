package com.ruoyi.flowable.controller;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.repository.ProcessDefinitionQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;

/**
 * 流程定义(已部署的流程)
 */
@RestController
@RequestMapping("/flow/definition")
public class FlowDefinitionController extends BaseController
{
    @Autowired
    private RepositoryService repositoryService;

    @PreAuthorize("@ss.hasPermi('flow:definition:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String name,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize)
    {
        ProcessDefinitionQuery query = repositoryService.createProcessDefinitionQuery()
                .latestVersion().orderByProcessDefinitionKey().asc();
        if (StringUtils.isNotEmpty(name))
        {
            query.processDefinitionNameLike("%" + name + "%");
        }
        long total = query.count();
        List<ProcessDefinition> list = query.listPage((pageNum - 1) * pageSize, pageSize);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (ProcessDefinition pd : list)
        {
            Map<String, Object> row = new HashMap<>();
            row.put("id", pd.getId());
            row.put("name", pd.getName());
            row.put("key", pd.getKey());
            row.put("version", pd.getVersion());
            row.put("category", pd.getCategory());
            row.put("deploymentId", pd.getDeploymentId());
            row.put("suspended", pd.isSuspended());
            rows.add(row);
        }
        TableDataInfo table = new TableDataInfo();
        table.setRows(rows);
        table.setTotal(total);
        table.setCode(200);
        table.setMsg("查询成功");
        return table;
    }

    /** 查看流程定义 XML */
    @PreAuthorize("@ss.hasPermi('flow:definition:query')")
    @GetMapping("/xml/{id}")
    public AjaxResult xml(@PathVariable String id) throws Exception
    {
        ProcessDefinition pd = repositoryService.getProcessDefinition(id);
        if (pd == null)
        {
            return AjaxResult.error("流程定义不存在");
        }
        try (InputStream in = repositoryService.getProcessModel(id))
        {
            return AjaxResult.success()
                    .put("id", id)
                    .put("name", pd.getName())
                    .put("xml", new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    /** 挂起/激活 */
    @PreAuthorize("@ss.hasPermi('flow:definition:edit')")
    @PutMapping("/state/{id}")
    public AjaxResult state(@PathVariable String id, @RequestParam boolean active)
    {
        if (active)
        {
            repositoryService.activateProcessDefinitionById(id, true, null);
        }
        else
        {
            repositoryService.suspendProcessDefinitionById(id, true, null);
        }
        return AjaxResult.success();
    }

    /** 删除流程定义(按部署 ID,级联删除历史) */
    @PreAuthorize("@ss.hasPermi('flow:definition:remove')")
    @DeleteMapping("/deployment/{deploymentId}")
    public AjaxResult remove(@PathVariable String deploymentId)
    {
        repositoryService.deleteDeployment(deploymentId, true);
        return AjaxResult.success();
    }
}
