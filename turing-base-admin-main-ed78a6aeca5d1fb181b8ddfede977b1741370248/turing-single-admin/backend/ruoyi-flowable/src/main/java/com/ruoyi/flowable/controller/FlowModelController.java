package com.ruoyi.flowable.controller;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.Model;
import org.flowable.engine.repository.ModelQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;

/**
 * 流程模型(Flowable Model 的增删改查与部署)
 */
@RestController
@RequestMapping("/flow/model")
public class FlowModelController extends BaseController
{
    @Autowired
    private RepositoryService repositoryService;

    /** 新模型的初始 BPMN(开始 → 审批(admin) → 结束,含图形坐标,可直接在设计器打开) */
    private static final String DEFAULT_BPMN = """
            <?xml version="1.0" encoding="UTF-8"?>
            <definitions xmlns="http://www.omg.org/spec/BPMN/20100524/MODEL"
              xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
              xmlns:flowable="http://flowable.org/bpmn"
              xmlns:bpmndi="http://www.omg.org/spec/BPMN/20100524/DI"
              xmlns:omgdc="http://www.omg.org/spec/DD/20100524/DC"
              xmlns:omgdi="http://www.omg.org/spec/DD/20100524/DI"
              targetNamespace="http://flowable.org/bpmn">
              <process id="%s" name="%s" isExecutable="true">
                <startEvent id="startEvent1" name="开始"/>
                <userTask id="task1" name="审批" flowable:assignee="admin"/>
                <endEvent id="endEvent1" name="结束"/>
                <sequenceFlow id="flow1" sourceRef="startEvent1" targetRef="task1"/>
                <sequenceFlow id="flow2" sourceRef="task1" targetRef="endEvent1"/>
              </process>
              <bpmndi:BPMNDiagram id="BPMNDiagram_1">
                <bpmndi:BPMNPlane id="BPMNPlane_1" bpmnElement="%s">
                  <bpmndi:BPMNShape id="startEvent1_di" bpmnElement="startEvent1"><omgdc:Bounds x="172" y="102" width="36" height="36"/></bpmndi:BPMNShape>
                  <bpmndi:BPMNShape id="task1_di" bpmnElement="task1"><omgdc:Bounds x="290" y="80" width="100" height="80"/></bpmndi:BPMNShape>
                  <bpmndi:BPMNShape id="endEvent1_di" bpmnElement="endEvent1"><omgdc:Bounds x="472" y="102" width="36" height="36"/></bpmndi:BPMNShape>
                  <bpmndi:BPMNEdge id="flow1_di" bpmnElement="flow1"><omgdi:waypoint x="208" y="120"/><omgdi:waypoint x="290" y="120"/></bpmndi:BPMNEdge>
                  <bpmndi:BPMNEdge id="flow2_di" bpmnElement="flow2"><omgdi:waypoint x="390" y="120"/><omgdi:waypoint x="472" y="120"/></bpmndi:BPMNEdge>
                </bpmndi:BPMNPlane>
              </bpmndi:BPMNDiagram>
            </definitions>
            """;

    @PreAuthorize("@ss.hasPermi('flow:model:list')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String name,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize)
    {
        ModelQuery query = repositoryService.createModelQuery().orderByCreateTime().desc();
        if (StringUtils.isNotEmpty(name))
        {
            query.modelNameLike("%" + name + "%");
        }
        long total = query.count();
        List<Model> models = query.listPage((pageNum - 1) * pageSize, pageSize);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Model m : models)
        {
            Map<String, Object> row = new HashMap<>();
            row.put("id", m.getId());
            row.put("name", m.getName());
            row.put("key", m.getKey());
            row.put("category", m.getCategory());
            row.put("version", m.getVersion());
            row.put("createTime", m.getCreateTime());
            row.put("lastUpdateTime", m.getLastUpdateTime());
            // 是否已部署过
            row.put("deployed", repositoryService.createProcessDefinitionQuery()
                    .processDefinitionKey(m.getKey()).count() > 0);
            rows.add(row);
        }
        return buildTable(rows, total);
    }

    /** 模型详情(含 BPMN XML,设计器回显用) */
    @PreAuthorize("@ss.hasPermi('flow:model:query')")
    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable String id)
    {
        Model model = repositoryService.getModel(id);
        if (model == null)
        {
            return AjaxResult.error("模型不存在");
        }
        byte[] source = repositoryService.getModelEditorSource(id);
        return AjaxResult.success()
                .put("id", model.getId())
                .put("name", model.getName())
                .put("key", model.getKey())
                .put("category", model.getCategory())
                .put("xml", source == null ? "" : new String(source, StandardCharsets.UTF_8));
    }

    @PreAuthorize("@ss.hasPermi('flow:model:add')")
    @PostMapping
    public AjaxResult create(@RequestBody Map<String, String> body)
    {
        String name = body.get("name");
        String key = body.get("key");
        if (StringUtils.isEmpty(name) || StringUtils.isEmpty(key))
        {
            return AjaxResult.error("模型名称与标识不能为空");
        }
        if (!key.matches("[a-zA-Z][a-zA-Z0-9_]*"))
        {
            return AjaxResult.error("模型标识须以字母开头,仅含字母数字下划线");
        }
        Model model = repositoryService.newModel();
        model.setName(name);
        model.setKey(key);
        model.setCategory(body.get("category"));
        repositoryService.saveModel(model);
        String xml = DEFAULT_BPMN.formatted(key, name, key);
        repositoryService.addModelEditorSource(model.getId(), xml.getBytes(StandardCharsets.UTF_8));
        return AjaxResult.success(model.getId());
    }

    /** 保存设计器导出的 BPMN XML */
    @PreAuthorize("@ss.hasPermi('flow:model:edit')")
    @PutMapping
    public AjaxResult save(@RequestBody Map<String, String> body)
    {
        String id = body.get("id");
        String xml = body.get("xml");
        Model model = repositoryService.getModel(id);
        if (model == null)
        {
            return AjaxResult.error("模型不存在");
        }
        repositoryService.saveModel(model);
        repositoryService.addModelEditorSource(id, xml.getBytes(StandardCharsets.UTF_8));
        return AjaxResult.success();
    }

    /** 部署模型(生成流程定义,XML 非法时 Flowable 会抛错) */
    @PreAuthorize("@ss.hasPermi('flow:model:deploy')")
    @PostMapping("/deploy/{id}")
    public AjaxResult deploy(@PathVariable String id)
    {
        Model model = repositoryService.getModel(id);
        if (model == null)
        {
            return AjaxResult.error("模型不存在");
        }
        byte[] source = repositoryService.getModelEditorSource(id);
        if (source == null || source.length == 0)
        {
            return AjaxResult.error("模型尚未设计流程,请先保存流程图");
        }
        // Spring Boot 可执行 jar 内 XSD 相对 include 处于 jar:nested: 协议下无法解析,
        // 部署跳过 Flowable 的 XML Schema 校验(仍会做 BPMN 结构与语义解析)
        Deployment deployment = repositoryService.createDeployment()
                .name(model.getName())
                .key(model.getKey())
                .addBytes(model.getKey() + ".bpmn20.xml", source)
                .disableSchemaValidation()
                .deploy();
        return AjaxResult.success("部署成功", deployment.getId());
    }

    @PreAuthorize("@ss.hasPermi('flow:model:remove')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable String id)
    {
        repositoryService.deleteModel(id);
        return AjaxResult.success();
    }

    private TableDataInfo buildTable(List<?> rows, long total)
    {
        TableDataInfo table = new TableDataInfo();
        table.setRows(rows);
        table.setTotal(total);
        table.setCode(200);
        table.setMsg("查询成功");
        return table;
    }

}
