package com.ruoyi.system.domain;

import java.util.List;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import jakarta.validation.constraints.NotBlank;

/**
 * 测试树表对象 test_tree
 */
public class TestTree extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long parentId;

    @Excel(name = "归属部门")
    private Long deptId;

    @Excel(name = "用户")
    private Long userId;

    @Excel(name = "树节点名")
    private String treeName;

    private List<TestTree> children;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getParentId()
    {
        return parentId;
    }

    public void setParentId(Long parentId)
    {
        this.parentId = parentId;
    }

    public Long getDeptId()
    {
        return deptId;
    }

    public void setDeptId(Long deptId)
    {
        this.deptId = deptId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    @NotBlank(message = "树节点名不能为空")
    public String getTreeName()
    {
        return treeName;
    }

    public void setTreeName(String treeName)
    {
        this.treeName = treeName;
    }

    public List<TestTree> getChildren()
    {
        return children;
    }

    public void setChildren(List<TestTree> children)
    {
        this.children = children;
    }
}
